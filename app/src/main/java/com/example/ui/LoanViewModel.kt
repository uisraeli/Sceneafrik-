package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.LoanRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen {
    Login, Register, ForgotPassword, Dashboard, Customers, CustomerDetail, Loans, LoanDetail, Payments, Reports, TransactionHistory, Settings, Calculator
}

data class BackupData(
    val customers: List<Customer>,
    val loans: List<Loan>,
    val payments: List<Payment>,
    val transactions: List<TransactionRecord>,
    val settings: AppSettings
)

class LoanViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = LoanRepository(database.appDao())

    // === Navigation State ===
    private val _currentScreen = MutableStateFlow(AppScreen.Login)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val screenHistory = mutableListOf<AppScreen>()

    private val _selectedCustomerId = MutableStateFlow<Long?>(null)
    val selectedCustomerId: StateFlow<Long?> = _selectedCustomerId.asStateFlow()

    private val _selectedLoanId = MutableStateFlow<String?>(null)
    val selectedLoanId: StateFlow<String?> = _selectedLoanId.asStateFlow()

    // === Authentication State ===
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loggedInUser = MutableStateFlow("")
    val loggedInUser: StateFlow<String> = _loggedInUser.asStateFlow()

    private val _hasAnyUser = MutableStateFlow(false)
    val hasAnyUser: StateFlow<Boolean> = _hasAnyUser.asStateFlow()

    // === Global Search and Filters ===
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _loansFilter = MutableStateFlow("All") // "All", "Active", "Paid", "Overdue", "Cancelled", "This Week", "This Month", "This Year"
    val loansFilter: StateFlow<String> = _loansFilter.asStateFlow()

    // === Live Data Flows from Repository ===
    val customers: StateFlow<List<Customer>> = repository.allCustomers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val loans: StateFlow<List<Loan>> = repository.allLoans.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val payments: StateFlow<List<Payment>> = repository.allPayments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val transactions: StateFlow<List<TransactionRecord>> = repository.allTransactions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val settings: StateFlow<AppSettings> = repository.appSettings
        .map { it ?: AppSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    // === Toast & Notification State ===
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        checkUserExistence()
        viewModelScope.launch {
            // Pre-populate settings if needed
            repository.getSettingsDirect()
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun checkUserExistence() {
        viewModelScope.launch {
            _hasAnyUser.value = repository.hasAnyUser()
            if (!_hasAnyUser.value) {
                _currentScreen.value = AppScreen.Register
            }
        }
    }

    // === Navigation Methods ===
    fun navigateTo(screen: AppScreen, customerId: Long? = null, loanId: String? = null) {
        if (_currentScreen.value != screen) {
            screenHistory.add(_currentScreen.value)
        }
        _currentScreen.value = screen
        customerId?.let { _selectedCustomerId.value = it }
        loanId?.let { _selectedLoanId.value = it }
    }

    fun navigateBack() {
        if (screenHistory.isNotEmpty()) {
            val prev = screenHistory.removeAt(screenHistory.size - 1)
            _currentScreen.value = prev
        } else {
            // Default fallbacks
            if (_isLoggedIn.value) {
                _currentScreen.value = AppScreen.Dashboard
            } else {
                _currentScreen.value = if (_hasAnyUser.value) AppScreen.Login else AppScreen.Register
            }
        }
    }

    fun clearHistory() {
        screenHistory.clear()
    }

    // === Auth Functions ===
    fun login(username: String, passwordPlain: String): Boolean {
        var success = false
        viewModelScope.launch {
            val isAuth = repository.authenticateUser(username, passwordPlain)
            if (isAuth) {
                _loggedInUser.value = username
                _isLoggedIn.value = true
                success = true
                _currentScreen.value = AppScreen.Dashboard
                repository.addTransaction(username, "Logged in securely")
                showToast("Welcome back, $username!")
            } else {
                showToast("Invalid credentials. Please try again.")
            }
        }
        return success
    }

    fun register(username: String, passwordPlain: String, recoveryKey: String) {
        viewModelScope.launch {
            if (username.isBlank() || passwordPlain.isBlank()) {
                showToast("Username and password cannot be empty")
                return@launch
            }
            repository.registerUser(username, passwordPlain, recoveryKey)
            _loggedInUser.value = username
            _isLoggedIn.value = true
            _hasAnyUser.value = true
            _currentScreen.value = AppScreen.Dashboard
            repository.addTransaction(username, "Initial admin registration successful")
            showToast("Account registered successfully!")
        }
    }

    fun changePassword(oldPass: String, newPass: String): Boolean {
        if (newPass.isBlank()) {
            showToast("New password cannot be empty")
            return false
        }
        var success = false
        viewModelScope.launch {
            val user = repository.getUserByUsername(_loggedInUser.value)
            if (user != null && repository.hashPassword(oldPass) == user.passwordHash) {
                val updatedUser = user.copy(passwordHash = repository.hashPassword(newPass))
                repository.updateUser(updatedUser)
                success = true
                repository.addTransaction(_loggedInUser.value, "Password changed successfully")
                showToast("Password updated successfully!")
            } else {
                showToast("Incorrect current password")
            }
        }
        return success
    }

    fun recoverPassword(username: String, recoveryKey: String, newPass: String): Boolean {
        if (newPass.isBlank()) {
            showToast("Password cannot be empty")
            return false
        }
        var success = false
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null && user.recoveryKey == recoveryKey) {
                val updatedUser = user.copy(passwordHash = repository.hashPassword(newPass))
                repository.updateUser(updatedUser)
                success = true
                repository.addTransaction(username, "Password recovered using recovery key")
                showToast("Password reset successfully. Please log in.")
                _currentScreen.value = AppScreen.Login
            } else {
                showToast("Invalid recovery key or username")
            }
        }
        return success
    }

    fun logout() {
        viewModelScope.launch {
            repository.addTransaction(_loggedInUser.value, "Logged out")
            _isLoggedIn.value = false
            _loggedInUser.value = ""
            clearHistory()
            _currentScreen.value = AppScreen.Login
            showToast("Logged out successfully")
        }
    }

    // === Customers CRUD ===
    fun addCustomer(
        fullName: String, phone: String, whatsapp: String, email: String,
        nationalId: String, address: String, occupation: String, businessName: String, notes: String
    ) {
        viewModelScope.launch {
            if (fullName.isBlank()) {
                showToast("Customer name is required")
                return@launch
            }
            val customer = Customer(
                fullName = fullName, phone = phone, whatsapp = whatsapp, email = email,
                nationalId = nationalId, address = address, occupation = occupation,
                businessName = businessName, notes = notes
            )
            val newId = repository.addCustomer(customer)
            repository.addTransaction(_loggedInUser.value, "Added customer $fullName (ID: $newId)")
            showToast("Customer added successfully!")
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
            repository.addTransaction(_loggedInUser.value, "Updated customer ${customer.fullName}")
            showToast("Customer updated successfully!")
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            repository.addTransaction(_loggedInUser.value, "Deleted customer ${customer.fullName}")
            showToast("Customer deleted successfully")
            if (_selectedCustomerId.value == customer.id) {
                _selectedCustomerId.value = null
                navigateBack()
            }
        }
    }

    // === Loans CRUD ===
    fun addLoan(
        customerId: Long, purpose: String, principal: Double, rate: Double,
        interestType: String, paymentFrequency: String, notes: String, dateGiven: Long, dueDate: Long
    ) {
        viewModelScope.launch {
            val customer = repository.getCustomerById(customerId)
            if (customer == null) {
                showToast("Selected customer not found")
                return@launch
            }
            if (principal <= 0) {
                showToast("Principal amount must be greater than 0")
                return@launch
            }

            val interestAmount = if (interestType == "Percentage") {
                principal * (rate / 100)
            } else {
                rate // Treat as Flat interest amount
            }
            val totalAmount = principal + interestAmount

            val loanId = "LN-${10000 + (System.currentTimeMillis() % 100000).toInt()}"

            val loan = Loan(
                id = loanId,
                customerId = customerId,
                customerName = customer.fullName,
                purpose = purpose,
                principalAmount = principal,
                interestRate = rate,
                interestType = interestType,
                interestAmount = interestAmount,
                totalAmount = totalAmount,
                dateGiven = dateGiven,
                dueDate = dueDate,
                status = "Active",
                paymentFrequency = paymentFrequency,
                notes = notes
            )

            repository.addLoan(loan)
            repository.addTransaction(_loggedInUser.value, "Created loan $loanId for ${customer.fullName} of principal $principal")
            showToast("Loan $loanId created successfully!")
        }
    }

    fun updateLoanStatus(loanId: String, newStatus: String) {
        viewModelScope.launch {
            val loan = repository.getLoanById(loanId)
            if (loan != null) {
                val updated = loan.copy(status = newStatus)
                repository.updateLoan(updated)
                repository.addTransaction(_loggedInUser.value, "Updated status of loan $loanId to $newStatus")
                showToast("Loan status updated to $newStatus")
            }
        }
    }

    fun deleteLoan(loan: Loan) {
        viewModelScope.launch {
            repository.deleteLoan(loan)
            repository.addTransaction(_loggedInUser.value, "Deleted loan ${loan.id}")
            showToast("Loan deleted successfully")
            if (_selectedLoanId.value == loan.id) {
                _selectedLoanId.value = null
                navigateBack()
            }
        }
    }

    // === Payments ===
    fun addPayment(loanId: String, amount: Double, method: String, notes: String, paymentDate: Long) {
        viewModelScope.launch {
            if (amount <= 0) {
                showToast("Payment amount must be greater than 0")
                return@launch
            }
            val loan = repository.getLoanById(loanId)
            if (loan == null) {
                showToast("Loan not found")
                return@launch
            }

            // Get current payments to check remaining balance
            val currentPayments = database.appDao().getPaymentsByLoanIdFlow(loanId).firstOrNull() ?: emptyList()
            val totalPaidBefore = currentPayments.sumOf { it.amountPaid }
            val remaining = loan.totalAmount - totalPaidBefore

            if (amount > remaining + 0.01) {
                showToast("Payment amount exceeds remaining balance of ${loan.totalAmount - totalPaidBefore}")
                return@launch
            }

            val payment = Payment(
                loanId = loanId,
                paymentDate = paymentDate,
                amountPaid = amount,
                paymentMethod = method,
                receivedBy = _loggedInUser.value.ifEmpty { "Admin" },
                notes = notes
            )

            repository.addPayment(payment)

            // Recalculate status
            val totalPaidAfter = totalPaidBefore + amount
            val newStatus = if (totalPaidAfter >= loan.totalAmount - 0.01) {
                "Paid"
            } else {
                if (System.currentTimeMillis() > loan.dueDate) "Overdue" else "Active"
            }

            val updatedLoan = loan.copy(status = newStatus)
            repository.updateLoan(updatedLoan)

            repository.addTransaction(_loggedInUser.value, "Recorded payment of $amount for loan $loanId")
            showToast("Payment of $amount recorded successfully!")
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            val loan = repository.getLoanById(payment.loanId)
            repository.deletePayment(payment)

            if (loan != null) {
                // Re-evaluate status
                val currentPayments = database.appDao().getPaymentsByLoanIdFlow(loan.id).firstOrNull() ?: emptyList()
                val totalPaidAfter = currentPayments.sumOf { it.amountPaid }
                val newStatus = if (totalPaidAfter >= loan.totalAmount - 0.01) {
                    "Paid"
                } else {
                    if (System.currentTimeMillis() > loan.dueDate) "Overdue" else "Active"
                }
                repository.updateLoan(loan.copy(status = newStatus))
            }

            repository.addTransaction(_loggedInUser.value, "Deleted payment of ${payment.amountPaid} for loan ${payment.loanId}")
            showToast("Payment deleted successfully")
        }
    }

    // === Filter Settings ===
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLoansFilter(filter: String) {
        _loansFilter.value = filter
    }

    // === Settings ===
    fun updateAppSettings(currency: String, defaultRate: Double, defaultType: String, theme: String) {
        viewModelScope.launch {
            val currSettings = settings.value
            val newSettings = currSettings.copy(
                currency = currency,
                defaultInterestRate = defaultRate,
                defaultInterestType = defaultType,
                themeMode = theme
            )
            repository.saveSettings(newSettings)
            repository.addTransaction(_loggedInUser.value, "Updated app settings")
            showToast("Settings saved successfully!")
        }
    }

    // === Backup & Restore via JSON Sharing ===
    fun backupDataShare(context: Context) {
        viewModelScope.launch {
            try {
                val customersList = customers.value
                val loansList = loans.value
                val paymentsList = payments.value
                val transactionsList = transactions.value
                val currentSettings = settings.value

                val backup = BackupData(
                    customers = customersList,
                    loans = loansList,
                    payments = paymentsList,
                    transactions = transactionsList,
                    settings = currentSettings
                )

                val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                val adapter = moshi.adapter(BackupData::class.java)
                val jsonString = adapter.toJson(backup)

                // Save to local cache file
                val dir = File(context.cacheDir, "backups")
                if (!dir.exists()) dir.mkdirs()
                val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                val filename = "LoanManager_Backup_${sdf.format(Date())}.json"
                val file = File(dir, filename)
                file.writeText(jsonString)

                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_SUBJECT, "Loan Manager Database Backup")
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                context.startActivity(Intent.createChooser(intent, "Share/Export Backup"))
                repository.addTransaction(_loggedInUser.value, "Created and shared database backup")
            } catch (e: Exception) {
                showToast("Backup failed: ${e.localizedMessage}")
            }
        }
    }

    fun restoreData(jsonString: String): Boolean {
        try {
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val adapter = moshi.adapter(BackupData::class.java)
            val backup = adapter.fromJson(jsonString) ?: return false

            viewModelScope.launch {
                // Bulk insert/restore
                backup.customers.forEach { repository.addCustomer(it) }
                backup.loans.forEach { repository.addLoan(it) }
                backup.payments.forEach { repository.addPayment(it) }
                backup.transactions.forEach { database.appDao().insertTransaction(it) }
                repository.saveSettings(backup.settings)

                repository.addTransaction(_loggedInUser.value, "Restored database from JSON backup")
                showToast("Database restored successfully! ${backup.loans.size} loans, ${backup.customers.size} customers imported.")
            }
            return true
        } catch (e: Exception) {
            showToast("Restore failed: ${e.localizedMessage}")
            return false
        }
    }

    // === CSV Sharing for Reports ===
    fun exportReportToCSV(context: Context, title: String, content: String) {
        try {
            val dir = File(context.cacheDir, "reports")
            if (!dir.exists()) dir.mkdirs()
            val cleanTitle = title.replace(" ", "_")
            val filename = "${cleanTitle}_Report.csv"
            val file = File(dir, filename)
            file.writeText(content)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "$title Report")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share/Export CSV Report"))
            viewModelScope.launch {
                repository.addTransaction(_loggedInUser.value, "Exported $title Report to CSV")
            }
        } catch (e: Exception) {
            showToast("Failed to export CSV: ${e.localizedMessage}")
        }
    }
}
