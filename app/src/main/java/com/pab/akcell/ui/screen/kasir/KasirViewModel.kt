package com.pab.akcell.ui.screen.kasir

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pab.akcell.data.local.database.AppDatabase
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.data.local.entity.UserEntity
import com.pab.akcell.data.local.database.dao.TransactionWithUser
import com.pab.akcell.utils.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KasirViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val transactionDao = db.transactionDao()
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val notificationHelper = NotificationHelper(application)

    val transactions: StateFlow<List<TransactionWithUser>> = transactionDao.getAllWithUserFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products

    val customers: StateFlow<List<UserEntity>> = userDao.getUsersByRole("customer")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val validPrefixes = listOf(
        "0811", "0812", "0813", "0821", "0822", "0852", "0853", "0823",
        "0817", "0818", "0819", "0859", "0877", "0878", "0831", "0838",
        "0814", "0815", "0816", "0855", "0856", "0857", "0858",
        "0895", "0896", "0897", "0898", "0899",
        "0881", "0882", "0883", "0884", "0885", "0886", "0887", "0888", "0889"
    )

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _products.value = productDao.getAll()
        }
    }

    fun updateStatus(transactionId: Int, newStatus: String) {
        viewModelScope.launch {
            val transaction = transactionDao.getById(transactionId) ?: return@launch
            val currentTime = System.currentTimeMillis()
            
            if (newStatus == "REFUND" && transaction.status != "REFUND") {
                if (transaction.paymentMethod == "Saldo") {
                    userDao.topUp(transaction.userId, transaction.price)
                }
                transactionDao.update(transaction.copy(status = "REFUND", date = currentTime))
                notificationHelper.sendNotification(
                    "Transaksi Gagal/Batal",
                    "Pesanan ${transaction.productName} untuk ${transaction.phone} telah dibatalkan.",
                    notificationId = transactionId
                )
            } else if (newStatus == "SUCCESS" && transaction.status != "SUCCESS") {
                transactionDao.update(transaction.copy(status = "SUCCESS", date = currentTime))
                // Menggunakan ID yang sama agar notifikasi "Diproses" langsung berubah jadi "SUKSES"
                notificationHelper.sendNotification(
                    "Transaksi SUKSES!",
                    "Pesanan ${transaction.productName} untuk ${transaction.phone} telah BERHASIL/SUKSES diproses.",
                    notificationId = transactionId
                )
            } else {
                transactionDao.update(transaction.copy(status = newStatus))
            }
        }
    }

    fun processManualTransaction(product: ProductEntity, phone: String) {
        viewModelScope.launch {
            val prefix = phone.take(4)
            if (!validPrefixes.contains(prefix) || phone.length < 10 || phone.length > 14) {
                val newId = transactionDao.insert(TransactionEntity(userId = 0, productName = product.name, price = product.price, phone = phone, paymentMethod = "Tunai", status = "REFUND")).toInt()
                notificationHelper.sendNotification("Transaksi Gagal", "Nomor $phone tidak valid.", notificationId = newId)
            } else {
                val newId = transactionDao.insert(TransactionEntity(userId = 0, productName = product.name, price = product.price, phone = phone, paymentMethod = "Tunai", status = "SUCCESS")).toInt()
                notificationHelper.sendNotification("Transaksi SUKSES!", "Pengisian ${product.name} ke $phone telah BERHASIL/SUKSES!", notificationId = newId)
            }
        }
    }
}
