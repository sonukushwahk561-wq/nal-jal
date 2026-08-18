package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Payment
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceiptDialog(
    payment: Payment,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale("hi", "IN"))
    val dateText = dateFormat.format(Date(payment.paymentDate))

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with Success Badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SuccessGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "भुगतान सफल",
                        tint = SuccessGreen,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ग्राम पंचायत नल-जल योजना",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "डिजिटल भुगतान रसीद",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Amount Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SuccessGreenContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "प्राप्त राशि (Paid Amount)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen
                        )
                        Text(
                            text = "₹${payment.amountPaid.toInt()}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessGreen
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SuccessGreen,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "भुगतान माध्यम: ${if (payment.paymentMethod == "CASH") "नकद (Cash)" else "ऑनलाइन (UPI/QR)"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Receipt Details Table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    ReceiptRow(label = "रसीद संख्या (Receipt No):", value = payment.receiptNumber)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "उपभोक्ता क्रमांक (Consumer No):", value = payment.consumerNumber)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "हितग्राही का नाम (Name):", value = payment.beneficiaryName)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "भुगतान माह (Covered Months):", value = payment.coveredMonthsText)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "शेष बकाया राशि (Remaining Due):", value = "₹${payment.remainingDuesAfterPayment.toInt()}")
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "दिनांक व समय (Date/Time):", value = dateText)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReceiptRow(label = "संग्रहकर्ता (Collector):", value = payment.collectorName)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Embedded Verification QR Code
                Text(
                    text = "सत्यापन हेतु क्यूआर कोड (Digital Verification)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                QrCodeCanvas(
                    contentData = "NALJAL:${payment.receiptNumber}:${payment.consumerNumber}:${payment.amountPaid}",
                    sizeDp = 130.dp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Share via WhatsApp & Dismiss Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "बंद करें")
                    }

                    Button(
                        onClick = {
                            val shareText = """
                                🚰 *ग्राम नल-जल योजना - डिजिटल रसीद*
                                -----------------------------------
                                📄 *रसीद क्र:* ${payment.receiptNumber}
                                👤 *हितग्राही:* ${payment.beneficiaryName} (${payment.consumerNumber})
                                💰 *प्राप्त राशि:* ₹${payment.amountPaid.toInt()}
                                📅 *भुगतान माह:* ${payment.coveredMonthsText}
                                💳 *माध्यम:* ${payment.paymentMethod}
                                📊 *शेष बकाया:* ₹${payment.remainingDuesAfterPayment.toInt()}
                                🗓 *दिनांक:* $dateText
                                ✍️ *संग्रहकर्ता:* ${payment.collectorName}
                                -----------------------------------
                                ✅ धन्यवाद! नल-जल योजना से स्वच्छ पेयजल पाएं।
                            """.trimIndent()

                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "रसीद साझा करें"))
                        },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "WhatsApp / शेयर")
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.2f)
        )
    }
}
