package com.pab.akcell.ui.screen.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pab.akcell.data.local.database.AppDatabase
import com.pab.akcell.data.local.database.dao.TopUpWithUser
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.data.local.entity.TopUpEntity
import com.pab.akcell.data.local.entity.UserEntity
import com.pab.akcell.utils.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productDao = db.productDao()
    private val topUpDao = db.topUpDao()
    private val userDao = db.userDao()
    private val transactionDao = db.transactionDao()
    private val notificationHelper = NotificationHelper(application)

    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products

    val pendingTopUps: Flow<List<TopUpWithUser>> = topUpDao.getPendingTopUpWithUser()
    
    val historyTopUps: Flow<List<TopUpWithUser>> = topUpDao.getHistoryTopUpWithUser()

    val allTopUps: StateFlow<List<TopUpEntity>> = topUpDao.getAllTopUp()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kasirs: StateFlow<List<UserEntity>> = userDao.getUsersByRole("kasir")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = transactionDao.getAllFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State untuk Filter Laporan ---
    private val _selectedMonth = MutableStateFlow(Calendar.getInstance())
    val selectedMonth: StateFlow<Calendar> = _selectedMonth

    fun changeMonth(delta: Int) {
        val newCal = _selectedMonth.value.clone() as Calendar
        newCal.add(Calendar.MONTH, delta)
        _selectedMonth.value = newCal
    }

    val filteredTransactions = combine(allTransactions, _selectedMonth) { list, cal ->
        list.filter { 
            val transCal = Calendar.getInstance().apply { timeInMillis = it.date }
            transCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
            transCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTopUps = combine(allTopUps, _selectedMonth) { list, cal ->
        list.filter { 
            val topCal = Calendar.getInstance().apply { timeInMillis = it.date }
            topCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
            topCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlySalesRevenue = filteredTransactions.map { list ->
        list.filter { it.status == "SUCCESS" }.sumOf { it.price }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val monthlyTopUpRevenue = filteredTopUps.map { list ->
        list.filter { it.status == "APPROVED" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val monthlyTotalRevenue = combine(monthlySalesRevenue, monthlyTopUpRevenue) { sales, topup ->
        sales + topup
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ---------------------------------

    val totalSalesRevenue: StateFlow<Int> = transactionDao.getAllFlow()
        .map { list -> list.filter { it.status == "SUCCESS" }.sumOf { it.price } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalTopUpRevenue: StateFlow<Int> = topUpDao.getAllTopUp()
        .map { list -> list.filter { it.status == "APPROVED" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalRevenue: StateFlow<Int> = combine(totalSalesRevenue, totalTopUpRevenue) { sales, topup ->
        sales + topup
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _selectedTopUp = MutableStateFlow<TopUpWithUser?>(null)
    val selectedTopUp: StateFlow<TopUpWithUser?> = _selectedTopUp

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _products.value = productDao.getAll()
        }
    }

    fun getTopUpById(id: Int) {
        viewModelScope.launch {
            _selectedTopUp.value = topUpDao.getTopUpWithUserById(id)
        }
    }

    fun insertProduct(name: String, price: Int, category: String, provider: String) {
        viewModelScope.launch {
            productDao.insert(ProductEntity(name = name, price = price, category = category, provider = provider))
            loadProducts()
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            productDao.deleteById(id)
            loadProducts()
        }
    }

    fun insertOrUpdateProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (product.id == 0) {
                productDao.insert(product)
            } else {
                productDao.update(product.id, product.name, product.price, product.category, product.provider)
            }
            loadProducts()
        }
    }

    fun updateProduct(id: Int, name: String, price: Int, category: String, provider: String) {
        viewModelScope.launch {
            productDao.update(id, name, price, category, provider)
            loadProducts()
        }
    }

    fun approveTopUp(topUp: TopUpWithUser) {
        viewModelScope.launch {
            topUpDao.updateStatus(topUp.id, "APPROVED")
            userDao.topUp(topUp.userId, topUp.amount)
            _message.value = "Top up ${topUp.username} berhasil di-approve"
            
            // Notifikasi untuk User (notificationId menggunakan offset 100000 agar tidak tabrakan dengan transaksi)
            notificationHelper.sendNotification(
                "Top Up Berhasil!", 
                "Saldo sebesar Rp ${topUp.amount} telah ditambahkan ke akun Anda.",
                notificationId = 100000 + topUp.id
            )
        }
    }

    fun rejectTopUp(topUp: TopUpWithUser) {
        viewModelScope.launch {
            topUpDao.updateStatus(topUp.id, "REJECTED")
            _message.value = "Top up ${topUp.username} ditolak"
            
            // Notifikasi untuk User
            notificationHelper.sendNotification(
                "Top Up Ditolak", 
                "Maaf, permintaan top up Anda sebesar Rp ${topUp.amount} tidak dapat diproses.",
                notificationId = 100000 + topUp.id
            )
        }
    }

    fun addKasir(username: String, email: String, pass: String) {
        viewModelScope.launch {
            val existing = userDao.getUserByUsername(username)
            if (existing == null) {
                userDao.insert(UserEntity(username = username, email = email, password = pass, role = "kasir", balance = 0, pin = "123456"))
                _message.value = "Kasir $username berhasil ditambahkan"
            } else {
                _message.value = "Username sudah digunakan"
            }
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            userDao.delete(user)
            _message.value = "User ${user.username} berhasil dihapus"
        }
    }
}
