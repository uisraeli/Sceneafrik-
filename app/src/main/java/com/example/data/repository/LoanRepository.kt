package com.example.data.repository

import com.example.data.db.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class LoanRepository(private val appDao: AppDao) {

    // === Hashing Utility ===
    fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // === Authentication & Users ===
    suspend fun authenticateUser(username: String, passwordPlain: String): Boolean {
        val user = appDao.getUserByUsername(username) ?: return false
        val computedHash = hashPassword(passwordPlain)
        return user.passwordHash == computedHash
    }

    suspend fun hasAnyUser(): Boolean {
        return appDao.getUserCount() > 0
    }

    suspend fun registerUser(username: String, passwordPlain: String, recoveryKey: String) {
        val hash = hashPassword(passwordPlain)
        val user = User(username = username, passwordHash = hash, recoveryKey = recoveryKey)
        appDao.insertUser(user)
    }

    suspend fun getUserByUsername(username: String): User? {
        return appDao.getUserByUsername(username)
    }

    suspend fun updateUser(user: User) {
        appDao.updateUser(user)
    }

    // === Customers ===
    val allCustomers: Flow<List<Customer>> = appDao.getAllCustomersFlow()

    suspend fun getCustomerById(id: Long): Customer? {
        return appDao.getCustomerById(id)
    }

    suspend fun addCustomer(customer: Customer): Long {
        return appDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) {
        appDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        appDao.deleteCustomer(customer)
    }

    // === Loans ===
    val allLoans: Flow<List<Loan>> = appDao.getAllLoansFlow()

    suspend fun getLoanById(id: String): Loan? {
        return appDao.getLoanById(id)
    }

    suspend fun addLoan(loan: Loan) {
        appDao.insertLoan(loan)
    }

    suspend fun updateLoan(loan: Loan) {
        appDao.updateLoan(loan)
    }

    suspend fun deleteLoan(loan: Loan) {
        appDao.deleteLoan(loan)
    }

    fun getLoansByCustomerId(customerId: Long): Flow<List<Loan>> {
        return appDao.getLoansByCustomerIdFlow(customerId)
    }

    // === Payments ===
    val allPayments: Flow<List<Payment>> = appDao.getAllPaymentsFlow()

    fun getPaymentsByLoanId(loanId: String): Flow<List<Payment>> {
        return appDao.getPaymentsByLoanIdFlow(loanId)
    }

    suspend fun addPayment(payment: Payment): Long {
        return appDao.insertPayment(payment)
    }

    suspend fun deletePayment(payment: Payment) {
        appDao.deletePayment(payment)
    }

    // === Transactions ===
    val allTransactions: Flow<List<TransactionRecord>> = appDao.getAllTransactionsFlow()

    suspend fun addTransaction(user: String, description: String) {
        val tx = TransactionRecord(user = user, description = description)
        appDao.insertTransaction(tx)
    }

    // === Settings ===
    val appSettings: Flow<AppSettings?> = appDao.getSettingsFlow()

    suspend fun getSettingsDirect(): AppSettings {
        return appDao.getSettingsDirect() ?: AppSettings().also {
            appDao.saveSettings(it)
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        appDao.saveSettings(settings)
    }
}
