package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BeneficiaryDao {
    @Query("SELECT * FROM beneficiaries ORDER BY id ASC")
    fun getAllBeneficiaries(): Flow<List<Beneficiary>>

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    suspend fun getBeneficiaryById(id: Long): Beneficiary?

    @Query("SELECT * FROM beneficiaries WHERE consumerNumber = :consumerNo LIMIT 1")
    suspend fun getBeneficiaryByConsumerNumber(consumerNo: String): Beneficiary?

    @Query("""
        SELECT * FROM beneficiaries 
        WHERE name LIKE '%' || :query || '%' 
           OR mobileNumber LIKE '%' || :query || '%' 
           OR consumerNumber LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun searchBeneficiaries(query: String): Flow<List<Beneficiary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeneficiary(beneficiary: Beneficiary): Long

    @Update
    suspend fun updateBeneficiary(beneficiary: Beneficiary)

    @Delete
    suspend fun deleteBeneficiary(beneficiary: Beneficiary)

    @Query("SELECT COUNT(*) FROM beneficiaries WHERE isActive = 1")
    fun getActiveBeneficiaryCount(): Flow<Int>
}

@Dao
interface MonthlyBillDao {
    @Query("SELECT * FROM monthly_bills WHERE beneficiaryId = :beneficiaryId ORDER BY billMonth ASC")
    fun getBillsForBeneficiary(beneficiaryId: Long): Flow<List<MonthlyBill>>

    @Query("SELECT * FROM monthly_bills WHERE beneficiaryId = :beneficiaryId AND isPaid = 0 ORDER BY billMonth ASC")
    suspend fun getUnpaidBillsForBeneficiary(beneficiaryId: Long): List<MonthlyBill>

    @Query("SELECT * FROM monthly_bills WHERE isPaid = 0")
    fun getAllUnpaidBills(): Flow<List<MonthlyBill>>

    @Query("SELECT SUM(amount - paidAmount) FROM monthly_bills WHERE isPaid = 0")
    fun getTotalRemainingDues(): Flow<Double?>

    @Query("SELECT * FROM monthly_bills WHERE beneficiaryId = :beneficiaryId AND billMonth = :billMonth LIMIT 1")
    suspend fun getBill(beneficiaryId: Long, billMonth: String): MonthlyBill?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBills(bills: List<MonthlyBill>)

    @Update
    suspend fun updateBill(bill: MonthlyBill)

    @Update
    suspend fun updateBills(bills: List<MonthlyBill>)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE beneficiaryId = :beneficiaryId ORDER BY paymentDate DESC")
    fun getPaymentsForBeneficiary(beneficiaryId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE receiptNumber = :receiptNumber LIMIT 1")
    suspend fun getPaymentByReceipt(receiptNumber: String): Payment?

    @Query("SELECT SUM(amountPaid) FROM payments")
    fun getTotalCollectedAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses")
    fun getTotalExpenseAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)
}
