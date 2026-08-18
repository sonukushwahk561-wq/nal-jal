package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BeneficiaryWithDues
import com.example.ui.UserRole
import com.example.ui.theme.PendingOrange
import com.example.ui.theme.PendingOrangeContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectFeeScreen(
    currentRole: UserRole,
    allBeneficiariesWithDues: List<BeneficiaryWithDues>,
    preselectedBeneficiaryId: Long?,
    onProcessPayment: (beneficiaryId: Long, amount: Double, method: String, collectorName: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBeneficiary by remember {
        mutableStateOf(
            allBeneficiariesWithDues.find { it.beneficiary.id == preselectedBeneficiaryId }
                ?: allBeneficiariesWithDues.firstOrNull { it.pendingDues > 0 }
                ?: allBeneficiariesWithDues.firstOrNull()
        )
    }

    LaunchedEffect(preselectedBeneficiaryId, allBeneficiariesWithDues) {
        if (preselectedBeneficiaryId != null) {
            val found = allBeneficiariesWithDues.find { it.beneficiary.id == preselectedBeneficiaryId }
            if (found != null) selectedBeneficiary = found
        }
    }

    var amountInput by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") } // CASH or UPI
    var collectorNameInput by remember { mutableStateOf("कलेक्टर संतोष कुमार") }

    // When selected beneficiary changes, auto fill full due amount
    LaunchedEffect(selectedBeneficiary) {
        selectedBeneficiary?.let {
            amountInput = it.pendingDues.toInt().toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "मासिक शुल्क जमा करें (Fee Collection)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "कलेक्टर / रिटेलर केवल शुल्क जमा कर रसीद दे सकते हैं (संशोधन वर्जित)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )

        // Select Consumer Card / Dropdown
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "हितग्राही चुनें (Select Consumer)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("उपभोक्ता नाम या नंबर से खोजें...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                val filtered = if (searchQuery.isBlank()) {
                    allBeneficiariesWithDues
                } else {
                    val q = searchQuery.lowercase()
                    allBeneficiariesWithDues.filter {
                        it.beneficiary.name.lowercase().contains(q) ||
                        it.beneficiary.consumerNumber.lowercase().contains(q) ||
                        it.beneficiary.mobileNumber.contains(q)
                    }
                }

                if (filtered.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        filtered.take(5).forEach { item ->
                            val isSelected = selectedBeneficiary?.beneficiary?.id == item.beneficiary.id
                            Surface(
                                onClick = {
                                    selectedBeneficiary = item
                                    searchQuery = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${item.beneficiary.name} (${item.beneficiary.consumerNumber})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = "${item.beneficiary.wardOrAddress} • ${item.beneficiary.mobileNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (item.pendingDues > 0) "बकाया: ₹${item.pendingDues.toInt()}" else "चुकता",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.pendingDues > 0) PendingOrange else SuccessGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Consumer Dues Summary
        selectedBeneficiary?.let { item ->
            val b = item.beneficiary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = b.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "उपभोक्ता क्रमांक: ${b.consumerNumber} • ${b.wardOrAddress}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (item.pendingDues > 0) PendingOrangeContainer else MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "कुल बकाया: ₹${item.pendingDues.toInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (item.pendingDues > 0) PendingOrange else SuccessGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (item.unpaidBills.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "बकाया महीनों की सूची (Unpaid Months):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.unpaidBills.forEach { bill ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Text(
                                        text = "${bill.monthLabel}: ₹${(bill.amount - bill.paidAmount).toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "जमा विवरण (Payment Details)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("प्राप्त राशि (Amount Paid) ₹ *") },
                        leadingIcon = { Icon(Icons.Default.Money, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Amount Chips
                    Text(
                        text = "त्वरित चयन (Quick Amount):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(
                            onClick = { amountInput = item.pendingDues.toInt().toString() },
                            label = { Text("पूरा बकाया (₹${item.pendingDues.toInt()})") }
                        )
                        if (item.pendingDues >= 50) {
                            SuggestionChip(
                                onClick = { amountInput = "50" },
                                label = { Text("1 माह (₹50)") }
                            )
                        }
                        if (item.pendingDues >= 100) {
                            SuggestionChip(
                                onClick = { amountInput = "100" },
                                label = { Text("2 माह (₹100)") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Payment Method Toggle
                    Text(
                        text = "भुगतान का प्रकार (Payment Method):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = paymentMethod == "CASH",
                            onClick = { paymentMethod = "CASH" },
                            label = { Text("नकद (Cash)") },
                            leadingIcon = { Icon(Icons.Default.Money, contentDescription = null) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = paymentMethod == "UPI",
                            onClick = { paymentMethod = "UPI" },
                            label = { Text("क्यूआर / UPI") },
                            leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = collectorNameInput,
                        onValueChange = { collectorNameInput = it },
                        label = { Text("संग्रहकर्ता नाम (Collector Name)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val amountVal = amountInput.toDoubleOrNull() ?: 0.0

                    Button(
                        onClick = {
                            if (selectedBeneficiary != null && amountVal > 0) {
                                onProcessPayment(
                                    selectedBeneficiary!!.beneficiary.id,
                                    amountVal,
                                    paymentMethod,
                                    collectorNameInput
                                )
                            }
                        },
                        enabled = selectedBeneficiary != null && amountVal > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "शुल्क जमा करें व रसीद जनरेट करें",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "कोई हितग्राही उपलब्ध नहीं है।")
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
