package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Payment
import com.example.ui.NalJalViewModel
import com.example.ui.UserRole
import com.example.ui.components.AddBeneficiaryDialog
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.RoleSwitchDialog
import com.example.ui.screens.BeneficiaryDetailScreen
import com.example.ui.screens.BeneficiariesScreen
import com.example.ui.screens.CollectFeeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpenseScreen
import com.example.ui.theme.NalJalTheme

enum class NavScreen(val labelHindi: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DASHBOARD("डैशबोर्ड", Icons.Default.Dashboard),
    BENEFICIARIES("हितग्राही", Icons.Default.People),
    COLLECT_FEE("शुल्क जमा", Icons.Default.Payments),
    EXPENSES("खर्च विवरण", Icons.Default.MonetizationOn),
    BENEFICIARY_DETAIL("विवरण", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NalJalTheme {
                NalJalApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NalJalApp(viewModel: NalJalViewModel = viewModel()) {
    var currentNavScreen by remember { mutableStateOf(NavScreen.DASHBOARD) }

    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeTab by viewModel.filterTab.collectAsStateWithLifecycle()
    val beneficiariesWithDues by viewModel.beneficiariesWithDues.collectAsStateWithLifecycle()

    val totalCollected by viewModel.totalCollected.collectAsStateWithLifecycle()
    val totalRemainingDues by viewModel.totalRemainingDues.collectAsStateWithLifecycle()
    val totalExpenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val netBalance by viewModel.netBalance.collectAsStateWithLifecycle()

    val recentPayments by viewModel.allPayments.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()

    val selectedBeneficiaryId by viewModel.selectedBeneficiaryId.collectAsStateWithLifecycle()
    val activeBeneficiaryDetails by viewModel.activeBeneficiaryDetails.collectAsStateWithLifecycle()

    val lastGeneratedPayment by viewModel.lastGeneratedPayment.collectAsStateWithLifecycle()
    val showReceiptDialog by viewModel.showReceiptDialog.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()

    // Dialog state controllers
    var showRoleSwitchDialog by remember { mutableStateOf(false) }
    var showAddBeneficiaryDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var selectedPaymentForReceiptModal by remember { mutableStateOf<Payment?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUiMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "नल-जल शुल्क",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "ग्राम पंचायत जल प्रबंधन",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Role Switcher Button
                    ElevatedButton(
                        onClick = { showRoleSwitchDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = if (currentRole == UserRole.ADMIN) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                            contentDescription = "रोल बदलें",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentRole == UserRole.ADMIN) "Admin" else "Collector",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                listOf(
                    NavScreen.DASHBOARD,
                    NavScreen.BENEFICIARIES,
                    NavScreen.COLLECT_FEE,
                    NavScreen.EXPENSES
                ).forEach { screen ->
                    NavigationBarItem(
                        selected = currentNavScreen == screen,
                        onClick = { currentNavScreen = screen },
                        icon = { Icon(screen.icon, contentDescription = screen.labelHindi) },
                        label = { Text(screen.labelHindi) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentNavScreen == NavScreen.BENEFICIARIES && currentRole == UserRole.ADMIN) {
                FloatingActionButton(
                    onClick = { showAddBeneficiaryDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "नया हितग्राही जोड़ें")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentNavScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    NavScreen.DASHBOARD -> {
                        DashboardScreen(
                            currentRole = currentRole,
                            totalCollected = totalCollected,
                            totalRemainingDues = totalRemainingDues,
                            totalExpenses = totalExpenses,
                            netBalance = netBalance,
                            recentPayments = recentPayments,
                            onNavigateToCollectFee = { currentNavScreen = NavScreen.COLLECT_FEE },
                            onNavigateToBeneficiaries = { currentNavScreen = NavScreen.BENEFICIARIES },
                            onNavigateToExpenses = { currentNavScreen = NavScreen.EXPENSES },
                            onOpenAddBeneficiary = { showAddBeneficiaryDialog = true },
                            onOpenAddExpense = { showAddExpenseDialog = true },
                            onSelectPaymentForReceipt = { payment ->
                                selectedPaymentForReceiptModal = payment
                            }
                        )
                    }

                    NavScreen.BENEFICIARIES -> {
                        BeneficiariesScreen(
                            currentRole = currentRole,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            activeTab = activeTab,
                            onTabSelected = { viewModel.selectFilterTab(it) },
                            beneficiaries = beneficiariesWithDues,
                            onSelectBeneficiaryForCollect = { id ->
                                viewModel.selectBeneficiary(id)
                                currentNavScreen = NavScreen.COLLECT_FEE
                            },
                            onSelectBeneficiaryDetail = { id ->
                                viewModel.selectBeneficiary(id)
                                currentNavScreen = NavScreen.BENEFICIARY_DETAIL
                            },
                            onOpenAddBeneficiary = { showAddBeneficiaryDialog = true }
                        )
                    }

                    NavScreen.COLLECT_FEE -> {
                        CollectFeeScreen(
                            currentRole = currentRole,
                            allBeneficiariesWithDues = beneficiariesWithDues,
                            preselectedBeneficiaryId = selectedBeneficiaryId,
                            onProcessPayment = { id, amount, method, collectorName ->
                                viewModel.processPayment(id, amount, method, collectorName)
                            }
                        )
                    }

                    NavScreen.EXPENSES -> {
                        ExpenseScreen(
                            currentRole = currentRole,
                            totalExpenses = totalExpenses,
                            expensesList = allExpenses,
                            onOpenAddExpense = { showAddExpenseDialog = true }
                        )
                    }

                    NavScreen.BENEFICIARY_DETAIL -> {
                        activeBeneficiaryDetails?.let { detail ->
                            val paymentHistory = recentPayments.filter { it.beneficiaryId == detail.beneficiary.id }
                            BeneficiaryDetailScreen(
                                currentRole = currentRole,
                                itemWithDues = detail,
                                paymentHistory = paymentHistory,
                                onBackClick = { currentNavScreen = NavScreen.BENEFICIARIES },
                                onCollectClick = { currentNavScreen = NavScreen.COLLECT_FEE },
                                onSelectPaymentForReceipt = { payment ->
                                    selectedPaymentForReceiptModal = payment
                                }
                            )
                        } ?: run {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("कोई विवरण नहीं चुना गया")
                            }
                        }
                    }
                }
            }
        }
    }

    // Role Switching Dialog Modal
    if (showRoleSwitchDialog) {
        RoleSwitchDialog(
            currentRole = currentRole,
            onRoleSelected = { role -> viewModel.switchRole(role) },
            onDismiss = { showRoleSwitchDialog = false }
        )
    }

    // Add New Beneficiary Modal
    if (showAddBeneficiaryDialog) {
        AddBeneficiaryDialog(
            onAdd = { name, mobile, ward, feeStr ->
                viewModel.addBeneficiary(name, mobile, ward, feeStr)
            },
            onDismiss = { showAddBeneficiaryDialog = false }
        )
    }

    // Add Expense Modal
    if (showAddExpenseDialog) {
        AddExpenseDialog(
            onAdd = { category, categoryLabel, title, amountStr, paidTo, notes ->
                viewModel.addExpense(category, categoryLabel, title, amountStr, paidTo, notes)
            },
            onDismiss = { showAddExpenseDialog = false }
        )
    }

    // Generated Receipt Dialog Modal (After payment)
    if (showReceiptDialog && lastGeneratedPayment != null) {
        ReceiptDialog(
            payment = lastGeneratedPayment!!,
            onDismiss = { viewModel.dismissReceiptDialog() }
        )
    }

    // Specific Payment Receipt Modal (When clicked from history)
    selectedPaymentForReceiptModal?.let { payment ->
        ReceiptDialog(
            payment = payment,
            onDismiss = { selectedPaymentForReceiptModal = null }
        )
    }
}
