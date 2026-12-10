package com.example.sportshop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.database.Invoice
import com.example.sportshop.ui.theme.*
import com.example.sportshop.viewmodel.ShopViewModel

@Composable
fun InvoiceScreen(viewModel: ShopViewModel) {
    val invoices by viewModel.invoices.collectAsState()
    var deletingInvoice by remember { mutableStateOf<Invoice?>(null) }

    val revenue = invoices.sumOf { it.total }
    val soldItems = invoices.sumOf { it.quantity }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { RevenueHeader(revenue, invoices.size, soldItems) }
        item {
            Text(
                text = "Lịch sử hóa đơn (${invoices.size})",
                color = TextGray,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (invoices.isEmpty()) {
            item { Text("Chưa có hóa đơn nào.", color = TextGray) }
        }
        items(invoices, key = { it.id }) { invoice ->
            InvoiceCard(invoice = invoice, onDelete = { deletingInvoice = invoice })
        }
    }

    deletingInvoice?.let { inv ->
        AppDialog(
            onDismiss = { deletingInvoice = null },
            title = { Text("Xác nhận xóa hóa đơn") },
            confirmText = "Xóa",
            confirmColor = RedMain,
            outlinedDismiss = false,
            onConfirm = {
                viewModel.deleteInvoice(inv)
                deletingInvoice = null
            }
        ) {
            Text(
                "Xóa hóa đơn ${invoiceCode(inv.id)} (${inv.productName})?\n" +
                        "Lưu ý: xóa hóa đơn sẽ không hoàn trả số lượng về kho.",
                fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun RevenueHeader(revenue: Double, invoiceCount: Int, soldItems: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Orange, OrangeDark)))
            .padding(24.dp)
    ) {
        Column {
            Text("Tổng doanh thu", color = Color.White.copy(alpha = 0.85f), fontSize = 18.sp)
            Text(formatMoney(revenue), color = Color.White, fontSize = 38.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox("Tổng số hóa đơn", invoiceCount.toString(), Modifier.weight(1f))
                StatBox("Sản phẩm đã bán", soldItems.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(16.dp)
    ) {
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
        Text(value, color = Color.White, fontSize = 28.sp)
    }
}

@Composable
private fun InvoiceCard(invoice: Invoice, onDelete: () -> Unit) {
    AppCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(invoiceCode(invoice.id), PeachBg, Orange)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = formatDate(invoice.createdAt),
                    color = TextGray,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Xóa hóa đơn", tint = RedMain)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(invoice.productName, fontSize = 20.sp, color = TextDark)
            Text("Khách hàng: ${invoice.customerName}", color = TextGray, fontSize = 16.sp)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderGray)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${invoice.quantity} × ${formatMoney(invoice.unitPrice)}",
                    color = TextGray,
                    fontSize = 16.sp
                )
                Text(
                    formatMoney(invoice.total),
                    color = Orange,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}