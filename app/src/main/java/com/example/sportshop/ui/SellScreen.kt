package com.example.sportshop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.database.Product
import com.example.sportshop.ui.theme.*
import com.example.sportshop.viewmodel.ShopViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun SellScreen(
    viewModel: ShopViewModel,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    val products by viewModel.products.collectAsState()
    var sellingProduct by remember { mutableStateOf<Product?>(null) }

    // Chỉ hiện sản phẩm còn hàng
    val available = products.filter { it.quantity > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Sản phẩm còn hàng (${available.size})",
            color = TextGray,
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        if (available.isEmpty()) {
            Text("Không có sản phẩm nào còn hàng.", color = TextGray)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(available, key = { it.id }) { product ->
                    AppCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductImage(72.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            ProductInfo(product, Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { sellingProduct = product },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bán", fontSize = 16.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    sellingProduct?.let { p ->
        SellDialog(
            product = p,
            onDismiss = { sellingProduct = null },
            onConfirm = { qty, customer ->
                sellingProduct = null
                viewModel.sell(p, qty, customer) { success ->
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (success) "Đã bán $qty x ${p.name}" else "Không đủ hàng trong kho!"
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun SellDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var customer by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    val qtyValue = qty.toIntOrNull() ?: 0

    AppDialog(
        onDismiss = onDismiss,
        title = { Text("Bán sản phẩm") },
        confirmText = "Xác nhận bán",
        onConfirm = {
            when {
                customer.isBlank() -> error = "Vui lòng nhập tên khách hàng"
                qtyValue <= 0 -> error = "Số lượng phải lớn hơn 0"
                qtyValue > product.quantity -> error = "Chỉ còn ${product.quantity} sản phẩm trong kho"
                else -> onConfirm(qtyValue, customer.trim())
            }
        }
    ) {
        Column {
            // Hộp thông tin sản phẩm màu đào
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PeachBg)
                    .padding(16.dp)
            ) {
                Text(product.name, fontSize = 20.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Đơn giá: ${formatMoney(product.price)}",
                        color = Orange,
                        fontWeight = FontWeight.Medium
                    )
                    Text("Tồn kho: ${product.quantity}", color = TextGray)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = customer,
                onValueChange = { customer = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = "Tên khách hàng *"
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Số lượng với nút - và +
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppTextField(
                    value = qty,
                    onValueChange = { qty = it.filter { c -> c.isDigit() }; error = null },
                    modifier = Modifier.weight(1f),
                    label = "Số lượng mua *",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                IconButton(onClick = {
                    qty = maxOf(qtyValue - 1, 1).toString()
                    error = null
                }) { Icon(Icons.Default.Remove, "Giảm", tint = Orange) }
                IconButton(onClick = {
                    qty = minOf(qtyValue + 1, product.quantity).toString()
                    error = null
                }) { Icon(Icons.Default.Add, "Tăng", tint = Orange) }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Thành tiền:", color = TextGray, fontSize = 17.sp)
                Text(formatMoney(product.price * qtyValue), color = Orange, fontSize = 26.sp)
            }

            error?.let {
                Spacer(modifier = Modifier.height(12.dp))
                ErrorBox(it)
            }
        }
    }
}