package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserRole(val labelHindi: String, val descriptionHindi: String) {
    ADMIN("डिस्ट्रीब्यूटर (Admin)", "सभी अधिकार: प्रबंधन, शुल्क निर्धारण, खर्च दर्ज करना, रिपोर्ट एवं बकाया निगरानी"),
    COLLECTOR("कलेक्टर / रिटेलर", "केवल सीमित अधिकार: शुल्क जमा करना एवं रसीद जारी करना")
}

enum class BeneficiaryFilterTab(val labelHindi: String) {
    ALL("सभी (All)"),
    PENDING("बकायादार (Pending)"),
    PAID("चुकता (Paid)")
}

class NalJalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NalJalRepository(AppDatabase.getDatabase(application))

    // Current Active Role
    private val _currentRole = MutableStateFlow(UserRole.ADMIN)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Search and Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterTab = MutableStateFlow(BeneficiaryFilterTab.ALL)
    val filterTab: StateFlow<BeneficiaryFilterTab> = _filterTab.asStateFlow()

    // Selected Beneficiary for Detail / Payment Modal
    private val _selectedBeneficiaryId = MutableStateFlow<Long?>(null)
    val selectedBeneficiaryId: StateFlow<Long?> = _selectedBeneficiaryId.asStateFlow()

    // Last generated payment for Receipt Dialog
    private val _lastGeneratedPayment = MutableStateFlow<Payment?>(null)
    val lastGeneratedPayment: StateFlow<Payment?> = _lastGeneratedPayment.asStateFlow()

    private val _showReceiptDialog = MutableStateFlow(false)
    val showReceiptDialog: StateFlow<Boolean> = _showReceiptDialog.asStateFlow()

    // Snackbars / UI Messages
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    // Combine beneficiaries with bills to compute dues reactively
    val beneficiariesWithDues: StateFlow<List<BeneficiaryWithDues>> = combine(
        repository.allBeneficiaries,
        repository.billDao.getAllUnpaidBills(),
        _searchQuery,
        _filterTab
    ) { beneficiaries, unpaidBills, query, tab ->
        val unpaidMap = unpaidBills.groupBy { it.beneficiaryId }

        val withDues = beneficiaries.map { b ->
            val unpaid = unpaidMap[b.id] ?: emptyList()
            val totalDues = unpaid.sumOf { it.amount - it.paidAmount }
            val pendingSince = if (unpaid.isNotEmpty()) unpaid.first().monthLabel else "कोई बकाया नहीं"

            BeneficiaryWithDues(
                beneficiary = b,
                pendingDues = totalDues,
                pendingMonthsCount = unpaid.size,
                pendingSinceText = pendingSince,
                unpaidBills = unpaid
            )
        }

        // Apply Search Query (Name, Mobile, Consumer No)
        val filteredByQuery = if (query.isBlank()) {
            withDues
        } else {
            val q = query.trim().lowercase()
            withDues.filter {
                it.beneficiary.name.lowercase().contains(q) ||
                it.beneficiary.mobileNumber.contains(q) ||
                it.beneficiary.consumerNumber.lowercase().contains(q) ||
                it.beneficiary.wardOrAddress.lowercase().contains(q)
            }
        }

        // Apply Tab Filter
        when (tab) {
            BeneficiaryFilterTab.ALL -> filteredByQuery
            BeneficiaryFilterTab.PENDING -> filteredByQuery.filter { it.pendingDues > 0 }
            BeneficiaryFilterTab.PAID -> filteredByQuery.filter { it.pendingDues == 0.0 }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Financial Totals
    val totalCollected: StateFlow<Double> = repository.totalCollected
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalRemainingDues: StateFlow<Double> = repository.totalRemainingDues
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = repository.totalExpenses
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netBalance: StateFlow<Double> = combine(totalCollected, totalExpenses) { collected, expenses ->
        collected - expenses
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBeneficiaryDetails: StateFlow<BeneficiaryWithDues?> = combine(
        _selectedBeneficiaryId,
        beneficiariesWithDues
    ) { id, list ->
        if (id == null) null else list.find { it.beneficiary.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.initializeAndSeedIfNeeded()
        }
    }

    fun switchRole(newRole: UserRole) {
        _currentRole.value = newRole
        _uiMessage.value = "रोल बदलकर '${newRole.labelHindi}' कर दिया गया है।"
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilterTab(tab: BeneficiaryFilterTab) {
        _filterTab.value = tab
    }

    fun selectBeneficiary(beneficiaryId: Long?) {
        _selectedBeneficiaryId.value = beneficiaryId
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun dismissReceiptDialog() {
        _showReceiptDialog.value = false
    }

    fun processPayment(
        beneficiaryId: Long,
        amount: Double,
        paymentMethod: String,
        collectorName: String,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val payment = repository.processPayment(
                beneficiaryId = beneficiaryId,
                amountToPay = amount,
                paymentMethod = paymentMethod,
                collectorName = collectorName.ifBlank { "कलेक्टर संतोष कुमार" },
                collectorRole = _currentRole.value.name,
                notes = notes
            )

            if (payment != null) {
                _lastGeneratedPayment.value = payment
                _showReceiptDialog.value = true
                _uiMessage.value = "भुगतान ₹$amount सफलतापूर्वक दर्ज हुआ! रसीद जनरेट हो गई है।"
            } else {
                _uiMessage.value = "भुगतान दर्ज नहीं किया जा सका। कृपया राशि जांचें।"
            }
        }
    }

    fun addBeneficiary(
        name: String,
        mobileNumber: String,
        wardOrAddress: String,
        monthlyFeeStr: String
    ) {
        if (_currentRole.value != UserRole.ADMIN) {
            _uiMessage.value = "केवल डिस्ट्रीब्यूटर (Admin) नए हितग्राही जोड़ सकता है।"
            return
        }

        if (name.isBlank() || mobileNumber.isBlank()) {
            _uiMessage.value = "कृपया हितग्राही का नाम और मोबाइल नंबर दर्ज करें।"
            return
        }

        val fee = monthlyFeeStr.toDoubleOrNull() ?: 50.0

        viewModelScope.launch {
            val id = repository.addBeneficiary(
                name = name.trim(),
                mobileNumber = mobileNumber.trim(),
                wardOrAddress = wardOrAddress.trim().ifBlank { "वार्ड क्र. 01" },
                monthlyFee = fee
            )
            _uiMessage.value = "नया हितग्राही जोड़ दिया गया है!"
        }
    }

    fun addExpense(
        category: String,
        categoryLabel: String,
        title: String,
        amountStr: String,
        paidTo: String,
        notes: String? = null
    ) {
        if (_currentRole.value != UserRole.ADMIN) {
            _uiMessage.value = "केवल डिस्ट्रीब्यूटर (Admin) खर्च दर्ज कर सकता है।"
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (title.isBlank() || amount == null || amount <= 0) {
            _uiMessage.value = "कृपया खर्च विवरण एवं सही राशि दर्ज करें।"
            return
        }

        viewModelScope.launch {
            repository.addExpense(
                category = category,
                categoryLabel = categoryLabel,
                title = title.trim(),
                amount = amount,
                paidTo = paidTo.trim().ifBlank { "संबंधित विक्रेता" },
                notes = notes
            )
            _uiMessage.value = "खर्च ₹$amount दर्ज कर लिया गया है।"
        }
    }
}
