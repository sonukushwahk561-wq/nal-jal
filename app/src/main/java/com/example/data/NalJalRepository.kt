package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class BeneficiaryWithDues(
    val beneficiary: Beneficiary,
    val pendingDues: Double,
    val pendingMonthsCount: Int,
    val pendingSinceText: String,
    val unpaidBills: List<MonthlyBill>
)

class NalJalRepository(
    private val db: AppDatabase
) {
    val beneficiaryDao = db.beneficiaryDao()
    val billDao = db.monthlyBillDao()
    val paymentDao = db.paymentDao()
    val expenseDao = db.expenseDao()

    val allBeneficiaries: Flow<List<Beneficiary>> = beneficiaryDao.getAllBeneficiaries()
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPayments()
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    val totalCollected: Flow<Double?> = paymentDao.getTotalCollectedAmount()
    val totalRemainingDues: Flow<Double?> = billDao.getTotalRemainingDues()
    val totalExpenses: Flow<Double?> = expenseDao.getTotalExpenseAmount()

    suspend fun initializeAndSeedIfNeeded() {
        val count = beneficiaryDao.getActiveBeneficiaryCount().first()
        if (count == 0) {
            seedSampleData()
        } else {
            generateMonthlyBillsForCurrentMonth()
        }
    }

    private suspend fun seedSampleData() {
        val b1 = Beneficiary(consumerNumber = "NJ-1001", name = "रमेश शर्मा", mobileNumber = "9876543210", wardOrAddress = "वार्ड क्र. 01, नया टोला", monthlyFee = 50.0)
        val b2 = Beneficiary(consumerNumber = "NJ-1002", name = "अनिता देवी", mobileNumber = "9123456789", wardOrAddress = "वार्ड क्र. 02, मंदिर चौक", monthlyFee = 50.0)
        val b3 = Beneficiary(consumerNumber = "NJ-1003", name = "सुरेश पटेल", mobileNumber = "9988776655", wardOrAddress = "वार्ड क्र. 01, मुख्य मार्ग", monthlyFee = 50.0)
        val b4 = Beneficiary(consumerNumber = "NJ-1004", name = "कविता सिंह", mobileNumber = "9811223344", wardOrAddress = "वार्ड क्र. 03, स्कूल के पास", monthlyFee = 50.0)
        val b5 = Beneficiary(consumerNumber = "NJ-1005", name = "राजेश यादव", mobileNumber = "9765432109", wardOrAddress = "वार्ड क्र. 02, नदी पार", monthlyFee = 50.0)
        val b6 = Beneficiary(consumerNumber = "NJ-1006", name = "संतोष प्रजापति", mobileNumber = "9654321098", wardOrAddress = "वार्ड क्र. 04, बाजार टोला", monthlyFee = 50.0)

        val id1 = beneficiaryDao.insertBeneficiary(b1)
        val id2 = beneficiaryDao.insertBeneficiary(b2)
        val id3 = beneficiaryDao.insertBeneficiary(b3)
        val id4 = beneficiaryDao.insertBeneficiary(b4)
        val id5 = beneficiaryDao.insertBeneficiary(b5)
        val id6 = beneficiaryDao.insertBeneficiary(b6)

        val months = listOf(
            Pair("2026-05", "मई 2026"),
            Pair("2026-06", "जून 2026"),
            Pair("2026-07", "जुलाई 2026"),
            Pair("2026-08", "अगस्त 2026")
        )

        val bills = mutableListOf<MonthlyBill>()

        // id1 (Ramesh): May, June paid; July, August unpaid (2 months due = ₹100)
        bills.add(MonthlyBill(beneficiaryId = id1, billMonth = "2026-05", monthLabel = "मई 2026", amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 60*86400000L))
        bills.add(MonthlyBill(beneficiaryId = id1, billMonth = "2026-06", monthLabel = "जून 2026", amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 30*86400000L))
        bills.add(MonthlyBill(beneficiaryId = id1, billMonth = "2026-07", monthLabel = "जुलाई 2026", amount = 50.0, isPaid = false))
        bills.add(MonthlyBill(beneficiaryId = id1, billMonth = "2026-08", monthLabel = "अगस्त 2026", amount = 50.0, isPaid = false))

        // id2 (Anita): All paid up to August (0 due)
        months.forEach { m ->
            bills.add(MonthlyBill(beneficiaryId = id2, billMonth = m.first, monthLabel = m.second, amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 5*86400000L))
        }

        // id3 (Suresh): May, June, July, Aug all unpaid (4 months due = ₹200)
        months.forEach { m ->
            bills.add(MonthlyBill(beneficiaryId = id3, billMonth = m.first, monthLabel = m.second, amount = 50.0, isPaid = false))
        }

        // id4 (Kavita): August unpaid (1 month due = ₹50)
        bills.add(MonthlyBill(beneficiaryId = id4, billMonth = "2026-05", monthLabel = "मई 2026", amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 60*86400000L))
        bills.add(MonthlyBill(beneficiaryId = id4, billMonth = "2026-06", monthLabel = "जून 2026", amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 30*86400000L))
        bills.add(MonthlyBill(beneficiaryId = id4, billMonth = "2026-07", monthLabel = "जुलाई 2026", amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 10*86400000L))
        bills.add(MonthlyBill(beneficiaryId = id4, billMonth = "2026-08", monthLabel = "अगस्त 2026", amount = 50.0, isPaid = false))

        // id5 (Rajesh): July, Aug unpaid (2 months = ₹100)
        bills.add(MonthlyBill(beneficiaryId = id5, billMonth = "2026-05", monthLabel = "मई 2026", amount = 50.0, isPaid = true, paidAmount = 50.0))
        bills.add(MonthlyBill(beneficiaryId = id5, billMonth = "2026-06", monthLabel = "जून 2026", amount = 50.0, isPaid = true, paidAmount = 50.0))
        bills.add(MonthlyBill(beneficiaryId = id5, billMonth = "2026-07", monthLabel = "जुलाई 2026", amount = 50.0, isPaid = false))
        bills.add(MonthlyBill(beneficiaryId = id5, billMonth = "2026-08", monthLabel = "अगस्त 2026", amount = 50.0, isPaid = false))

        // id6 (Santosh): All paid
        months.forEach { m ->
            bills.add(MonthlyBill(beneficiaryId = id6, billMonth = m.first, monthLabel = m.second, amount = 50.0, isPaid = true, paidAmount = 50.0, paidDate = System.currentTimeMillis() - 2*86400000L))
        }

        billDao.insertBills(bills)

        // Initial Payments
        paymentDao.insertPayment(Payment(
            receiptNumber = "NJ-REC-20260801-101",
            beneficiaryId = id1,
            beneficiaryName = "रमेश शर्मा",
            consumerNumber = "NJ-1001",
            amountPaid = 100.0,
            monthsPaidCount = 2,
            coveredMonthsText = "मई 2026, जून 2026",
            paymentDate = System.currentTimeMillis() - 30*86400000L,
            paymentMethod = "CASH",
            collectorName = "कलेक्टर संतोष कुमार",
            collectorRole = "COLLECTOR"
        ))

        paymentDao.insertPayment(Payment(
            receiptNumber = "NJ-REC-20260805-102",
            beneficiaryId = id2,
            beneficiaryName = "अनिता देवी",
            consumerNumber = "NJ-1002",
            amountPaid = 200.0,
            monthsPaidCount = 4,
            coveredMonthsText = "मई 2026 - अगस्त 2026",
            paymentDate = System.currentTimeMillis() - 5*86400000L,
            paymentMethod = "UPI",
            collectorName = "कलेक्टर संतोष कुमार",
            collectorRole = "COLLECTOR"
        ))

        // Initial Expenses
        expenseDao.insertExpense(Expense(
            category = "PIPE_REPAIR",
            categoryLabel = "पाइप मरम्मत",
            title = "वार्ड 2 मुख्य लीकेज पाइप मरम्मत व प्लंबिंग सामान",
            amount = 450.0,
            expenseDate = System.currentTimeMillis() - 12*86400000L,
            paidTo = "राजू हार्डवेयर व प्लंबिंग",
            notes = "जीआई सॉकेट व सॉल्वेंट खरीदा गया"
        ))

        expenseDao.insertExpense(Expense(
            category = "ELECTRICITY_BILL",
            categoryLabel = "बिजली बिल",
            title = "वाटर पंप मोटर बिजली बिल (जुलाई माह)",
            amount = 820.0,
            expenseDate = System.currentTimeMillis() - 7*86400000L,
            paidTo = "राज्य विद्युत वितरण कंपनी",
            notes = "ऑनलाइन बिजली बिल भुगतान किया गया"
        ))
    }

    suspend fun generateMonthlyBillsForCurrentMonth() {
        val beneficiaries = beneficiaryDao.getAllBeneficiaries().first()
        val cal = Calendar.getInstance()
        val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val monthLabelFormat = SimpleDateFormat("MMMM yyyy", Locale("hi", "IN"))

        val currentMonthStr = monthFormat.format(cal.time)
        val currentMonthLabel = monthLabelFormat.format(cal.time)

        val newBills = mutableListOf<MonthlyBill>()
        for (b in beneficiaries) {
            val existing = billDao.getBill(b.id, currentMonthStr)
            if (existing == null) {
                newBills.add(
                    MonthlyBill(
                        beneficiaryId = b.id,
                        billMonth = currentMonthStr,
                        monthLabel = currentMonthLabel,
                        amount = b.monthlyFee,
                        isPaid = false
                    )
                )
            }
        }
        if (newBills.isNotEmpty()) {
            billDao.insertBills(newBills)
        }
    }

    suspend fun getBeneficiaryWithDues(beneficiaryId: Long): BeneficiaryWithDues? {
        val b = beneficiaryDao.getBeneficiaryById(beneficiaryId) ?: return null
        val unpaid = billDao.getUnpaidBillsForBeneficiary(beneficiaryId)
        val totalDues = unpaid.sumOf { it.amount - it.paidAmount }
        val pendingSince = if (unpaid.isNotEmpty()) unpaid.first().monthLabel else "कोई बकाया नहीं"

        return BeneficiaryWithDues(
            beneficiary = b,
            pendingDues = totalDues,
            pendingMonthsCount = unpaid.size,
            pendingSinceText = pendingSince,
            unpaidBills = unpaid
        )
    }

    suspend fun processPayment(
        beneficiaryId: Long,
        amountToPay: Double,
        paymentMethod: String,
        collectorName: String,
        collectorRole: String,
        notes: String? = null
    ): Payment? {
        val b = beneficiaryDao.getBeneficiaryById(beneficiaryId) ?: return null
        val unpaidBills = billDao.getUnpaidBillsForBeneficiary(beneficiaryId)
        if (unpaidBills.isEmpty() || amountToPay <= 0) return null

        var remainingPayment = amountToPay
        val paidBills = mutableListOf<MonthlyBill>()
        val coveredMonths = mutableListOf<String>()

        for (bill in unpaidBills) {
            if (remainingPayment <= 0) break
            val dueForThisBill = bill.amount - bill.paidAmount
            if (remainingPayment >= dueForThisBill) {
                remainingPayment -= dueForThisBill
                val updatedBill = bill.copy(
                    isPaid = true,
                    paidAmount = bill.amount,
                    paidDate = System.currentTimeMillis()
                )
                paidBills.add(updatedBill)
                coveredMonths.add(bill.monthLabel)
            } else {
                val updatedBill = bill.copy(
                    paidAmount = bill.paidAmount + remainingPayment,
                    paidDate = System.currentTimeMillis()
                )
                remainingPayment = 0.0
                paidBills.add(updatedBill)
                coveredMonths.add("${bill.monthLabel} (आंशिक)")
            }
        }

        if (paidBills.isNotEmpty()) {
            billDao.updateBills(paidBills)
        }

        // Calculate remaining dues after this payment
        val updatedUnpaid = billDao.getUnpaidBillsForBeneficiary(beneficiaryId)
        val remainingDuesTotal = updatedUnpaid.sumOf { it.amount - it.paidAmount }

        // Generate receipt number e.g. NJ-REC-20260808-1002
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val randomSuffix = (1000..9999).random()
        val receiptNumber = "NJ-REC-$dateStr-$randomSuffix"

        val coveredText = coveredMonths.joinToString(", ")

        val payment = Payment(
            receiptNumber = receiptNumber,
            beneficiaryId = b.id,
            beneficiaryName = b.name,
            consumerNumber = b.consumerNumber,
            amountPaid = amountToPay,
            monthsPaidCount = coveredMonths.size,
            coveredMonthsText = coveredText,
            paymentDate = System.currentTimeMillis(),
            paymentMethod = paymentMethod,
            collectorName = collectorName,
            collectorRole = collectorRole,
            remainingDuesAfterPayment = remainingDuesTotal,
            notes = notes
        )

        val paymentId = paymentDao.insertPayment(payment)
        return payment.copy(id = paymentId)
    }

    suspend fun addBeneficiary(
        name: String,
        mobileNumber: String,
        wardOrAddress: String,
        monthlyFee: Double
    ): Long {
        // Generate consumer number NJ-100X
        val count = beneficiaryDao.getActiveBeneficiaryCount().first()
        val consumerNo = "NJ-${1001 + count}"
        val b = Beneficiary(
            consumerNumber = consumerNo,
            name = name,
            mobileNumber = mobileNumber,
            wardOrAddress = wardOrAddress,
            monthlyFee = monthlyFee
        )
        val id = beneficiaryDao.insertBeneficiary(b)

        // Create current month bill for new beneficiary
        val cal = Calendar.getInstance()
        val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val monthLabelFormat = SimpleDateFormat("MMMM yyyy", Locale("hi", "IN"))
        val currentMonthStr = monthFormat.format(cal.time)
        val currentMonthLabel = monthLabelFormat.format(cal.time)

        billDao.insertBills(listOf(
            MonthlyBill(
                beneficiaryId = id,
                billMonth = currentMonthStr,
                monthLabel = currentMonthLabel,
                amount = monthlyFee,
                isPaid = false
            )
        ))

        return id
    }

    suspend fun addExpense(
        category: String,
        categoryLabel: String,
        title: String,
        amount: Double,
        paidTo: String,
        notes: String? = null
    ): Long {
        val expense = Expense(
            category = category,
            categoryLabel = categoryLabel,
            title = title,
            amount = amount,
            expenseDate = System.currentTimeMillis(),
            paidTo = paidTo,
            notes = notes
        )
        return expenseDao.insertExpense(expense)
    }
}
