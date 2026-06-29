package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val recoveryKey: String
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val nationalId: String,
    val address: String,
    val occupation: String,
    val businessName: String,
    val photoUri: String? = null,
    val dateAdded: Long = System.currentTimeMillis(),
    val notes: String
)

@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey val id: String, // e.g., LN-10024
    val customerId: Long,
    val customerName: String, // cached for easier join-free rendering
    val purpose: String,
    val principalAmount: Double,
    val interestRate: Double,
    val interestType: String, // "Flat", "Percentage"
    val interestAmount: Double,
    val totalAmount: Double,
    val dateGiven: Long,
    val dueDate: Long,
    val status: String, // "Active", "Paid", "Overdue", "Cancelled"
    val paymentFrequency: String, // "Daily", "Weekly", "Monthly", "Custom"
    val notes: String
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: String,
    val paymentDate: Long,
    val amountPaid: Double,
    val paymentMethod: String, // "Cash", "Mobile Money", "Bank Transfer"
    val receivedBy: String,
    val notes: String
)

@Entity(tableName = "transactions")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val user: String,
    val description: String
)

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val currency: String = "$",
    val defaultInterestRate: Double = 10.0,
    val defaultInterestType: String = "Percentage", // "Flat", "Percentage"
    val themeMode: String = "Dark" // "Dark", "Light"
)
