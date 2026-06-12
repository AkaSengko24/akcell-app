package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pab.akcell.data.local.database.AppDatabase
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.data.local.entity.TopUpEntity
import com.pab.akcell.utils.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CustomerViewModel(application: Application, val userId: Int) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productDao = db.productDao()
    private val userDao = db.userDao()
    private val transactionDao = db.transactionDao()
    private val topUpDao = db.topUpDao()
    private val notificationHelper = NotificationHelper(application)

    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products

    val user = userDao.getUserById(userId)
    
    val transactions = transactionDao.getAllWithUserFlow().map { list ->
        list.filter { it.userId == userId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topUpHistory = topUpDao.getTopUpByUser(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val validPrefixes = listOf(
        "0811", "0812", "0813", "0821", "0822", "0852", "0853", "0823",
        "0817", "0818", "0819", "0859", "0877", "0878", "0831", "0838",
        "0814", "0815", "0816", "0855", "0856", "0857", "0858",
        "0895", "0896", "0897", "0898", "0899",
        "0881", "0882", "0883", "0884", "0885", "0886", "0887", "0888", "0889"
    )

    private fun isValidPhoneNumber(phone: String): Boolean {
        if (phone.length < 10 || phone.length > 14) return false
        val prefix = phone.take(4)
        return validPrefixes.contains(prefix)
    }

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _products.value = productDao.getAll()
        }
    }

    suspend fun buyProduct(product: ProductEntity, phone: String, paymentMethod: String): Int? {
        val currentUser = userDao.getUserByIdOnce(userId)
        
        // Tentukan apakah produk ini membutuhkan validasi format nomor HP seluler
        val isCellularProduct = product.category.equals("Pulsa", ignoreCase = true) || 
                               product.category.equals("Data", ignoreCase = true)

        // Validasi input berdasarkan kategori
        val isInvalid = if (isCellularProduct) {
            !isValidPhoneNumber(phone)
        } else {
            // Untuk PLN atau E-wallet, cukup pastikan tidak kosong dan panjangnya wajar (misal ID PLN 11-12 digit)
            phone.isEmpty() || phone.length < 5
        }

        if (isInvalid) {
            val insertedIdLong = transactionDao.insert(
                TransactionEntity(
                    userId = userId,
                    productName = product.name,
                    price = product.price,
                    phone = phone,
                    paymentMethod = paymentMethod,
                    status = "REFUND"
                )
            )
            val newId = insertedIdLong.toInt()
            _error.value = if (isCellularProduct) "Format nomor HP tidak dikenali!" else "ID Pelanggan tidak valid!"
            notificationHelper.sendNotification("Transaksi Gagal", _error.value ?: "", notificationId = newId)
            return newId
        }

        if (paymentMethod == "Saldo") {
            if (currentUser.balance >= product.price) {
                userDao.deductBalance(userId, product.price)
                val insertedIdLong = transactionDao.insert(
                    TransactionEntity(
                        userId = userId,
                        productName = product.name,
                        price = product.price,
                        phone = phone,
                        paymentMethod = paymentMethod,
                        status = "PENDING"
                    )
                )
                val newId = insertedIdLong.toInt()
                _error.value = "Pesanan PENDING. Menunggu konfirmasi kasir."
                notificationHelper.sendNotification("Transaksi Baru", "Pesanan ${product.name} sedang diproses.", notificationId = newId)
                return newId
            } else {
                _error.value = "Saldo tidak cukup"
                return null
            }
        } else {
            val insertedIdLong = transactionDao.insert(
                TransactionEntity(
                    userId = userId,
                    productName = product.name,
                    price = product.price,
                    phone = phone,
                    paymentMethod = paymentMethod,
                    status = "PENDING"
                )
            )
            val newId = insertedIdLong.toInt()
            _error.value = "Pesanan dibuat. Silahkan bayar via $paymentMethod"
            notificationHelper.sendNotification("Transaksi Baru", "Pesanan ${product.name} menunggu pembayaran.", notificationId = newId)
            return newId
        }
    }

    fun requestTopUp(amount: Int, method: String, proofUri: String?) {
        viewModelScope.launch {
            if (amount > 0) {
                val insertedIdLong = topUpDao.insert(
                    TopUpEntity(
                        userId = userId,
                        amount = amount,
                        method = method,
                        proof = proofUri,
                        status = "PENDING"
                    )
                )
                val topUpId = insertedIdLong.toInt()
                _error.value = "Permintaan Top Up terkirim! Menunggu verifikasi admin."
                
                // Notifikasi untuk User
                notificationHelper.sendNotification("Top Up Berhasil Diajukan", "Permintaan Top Up sebesar Rp $amount sedang diverifikasi.", notificationId = 100000 + topUpId)
            }
        }
    }
    
    fun updatePin(newPin: String) {
        viewModelScope.launch {
            val currentUser = userDao.getUserByIdOnce(userId)
            userDao.insert(currentUser.copy(pin = newPin))
            _error.value = "PIN Transaksi berhasil diperbarui!"
        }
    }

    fun updateProfile(newUsername: String, newEmail: String) {
        viewModelScope.launch {
            val currentUser = userDao.getUserByIdOnce(userId)
            userDao.insert(currentUser.copy(username = newUsername, email = newEmail))
            _error.value = "Profil berhasil diperbarui!"
        }
    }

    fun updatePassword(oldPass: String, newPass: String) {
        viewModelScope.launch {
            val currentUser = userDao.getUserByIdOnce(userId)
            if (currentUser.password == oldPass) {
                userDao.insert(currentUser.copy(password = newPass))
                _error.value = "Kata sandi berhasil diubah!"
            } else {
                _error.value = "Kata sandi lama salah!"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
