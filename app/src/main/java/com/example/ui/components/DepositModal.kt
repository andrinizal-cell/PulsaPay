package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DepositEntity
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.PrimaryBlue
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DepositModal(
    activeDeposit: DepositEntity?,
    onDismiss: () -> Unit,
    onRequestDeposit: (nominal: Long, paymentMethod: String) -> Unit
) {
    val context = LocalContext.current
    var selectedBank by remember { mutableStateOf("Bank BCA") }
    var nominalInput by remember { mutableStateOf("50000") }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    val nominalPresets = listOf(20000L, 50000L, 100000L, 250000L, 500000L, 1000000L)
    val paymentMethods = listOf(
        "Bank BCA", "Bank Mandiri", "Bank BRI", "Bank BNI", "QRIS Instant", "DANA Auto", "GoPay Auto"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Deposit",
                        tint = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (activeDeposit == null) "Deposit Saldo" else "Tiket Deposit Aktif",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkNavy
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }
        },
        text = {
            if (activeDeposit == null) {
                // FORM TO REQUEST DEPOSIT
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pilih Metode Pembayaran",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkNavy
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Bank Selection Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(110.dp)
                    ) {
                        items(paymentMethods) { method ->
                            val isSelected = selectedBank == method
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
                                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
                                modifier = Modifier.clickable { selectedBank = method }
                            ) {
                                Text(
                                    text = method,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else DarkNavy,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nominal Input
                    OutlinedTextField(
                        value = nominalInput,
                        onValueChange = { nominalInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal Deposit (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nominal Quick Presets
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(70.dp)
                    ) {
                        items(nominalPresets) { preset ->
                            OutlinedButton(
                                onClick = { nominalInput = preset.toString() },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(2.dp)
                            ) {
                                Text(
                                    text = currencyFormat.format(preset).replace(",00", "").replace("Rp", "Rp "),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                // TICKET DETAILS (AFTER DEPOSIT REQUESTED)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color(0xFFEFF6FF),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, PrimaryBlue.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TRANSFER SESUAI NOMINAL TEPAT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = currencyFormat.format(activeDeposit.totalAmount).replace(",00", ""),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryBlue
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Termasuk Kode Unik Tiga Digit: +Rp ${activeDeposit.uniqueCode}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFD97706)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Metode: ${activeDeposit.paymentMethod}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy
                            )

                            Text(
                                text = activeDeposit.accountNumber,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = DarkNavy,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("DepositAmount", activeDeposit.totalAmount.toString()))
                                    Toast.makeText(context, "Nominal Rp ${activeDeposit.totalAmount} disalin", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Salin Nominal Persis", fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "📌 Catatan: Transfer persis sampai digit terakhir agar sistem otomatis memverifikasi dan menambahkan saldo ke akun Anda tanpa perlu konfirmasi manual.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            if (activeDeposit == null) {
                Button(
                    onClick = {
                        val nom = nominalInput.toLongOrNull() ?: 0L
                        if (nom >= 10000L) {
                            onRequestDeposit(nom, selectedBank)
                        } else {
                            Toast.makeText(context, "Minimal deposit Rp 10.000", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Buat Tiket Deposit")
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Saya Sudah Transfer")
                }
            }
        },
        dismissButton = {
            if (activeDeposit == null) {
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        }
    )
}
