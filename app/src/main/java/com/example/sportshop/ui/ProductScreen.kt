package com.example.sportshop.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.ProductDetailActivity
import com.example.sportshop.database.Product
import com.example.sportshop.ui.theme.*
import com.example.sportshop.viewmodel.ShopViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

// Các cách sắp xếp danh sách
enum class SortOrder(val label: String) {
    NEWEST("Mới thêm"),
    NAME_ASC("Tên A → Z"),
    NAME_DESC("Tên Z → A")
}

@Composable
fun ProductScreen(
    viewModel: ShopViewModel,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()

    var keyword by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Tất cả") }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.NEWEST) }

    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    // Bộ so sánh chữ cái tiếng Việt, chỉ tạo một lần
    val collator = remember { Collator.getInstance(Locale.forLanguageTag("vi-VN")) }

    // Bước 1: lọc
    val filtered = products.filter { p ->
        val matchCategory = selectedCategory == "Tất cả" || p.category == selectedCategory
        val matchKeyword = p.name.contains(keyword, ignoreCase = true) ||
                p.brand.contains(keyword, ignoreCase = true)
        matchCategory && matchKeyword
    }
    // Bước 2: sắp xếp
    val sorted = when (sortOrder) {
        SortOrder.NEWEST -> filtered
        SortOrder.NAME_ASC -> filtered.sortedWith(Comparator { a, b -> collator.compare(a.name, b.name) })
        SortOrder.NAME_DESC -> filtered.sortedWith(Comparator { a, b -> collator.compare(b.name, a.name) })
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Ô tìm kiếm
            AppTextField(
                value = keyword,
                onValueChange = { keyword = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                placeholder = "Tìm kiếm theo tên sản phẩm...",
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Orange) },
                cornerRadius = 24.dp
            )

            // Chip danh mục
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("Tất cả") + CATEGORIES).forEach { c ->
                    CategoryChip(c, selectedCategory == c) { selectedCategory = c }
                }
            }

            // Dòng: số sản phẩm + sắp xếp + xóa tất cả
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sorted.size} sản phẩm",
                    color = TextGray,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    OutlinedButton(
                        onClick = { sortMenuExpanded = true },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = TextDark
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Sort, null, tint = Orange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(sortOrder.label)
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOrder.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(if (option == sortOrder) "✓ ${option.label}" else option.label)
                                },
                                onClick = {
                                    sortOrder = option
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                if (products.isNotEmpty()) {
                    TextButton(
                        onClick = { showDeleteAllDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = RedMain)
                    ) {
                        Icon(Icons.Default.DeleteSweep, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xóa tất cả")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (sorted.isEmpty()) {
                Text(
                    text = "Chưa có sản phẩm nào. Nhấn + để thêm.",
                    color = TextGray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sorted, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = {
                                val intent = Intent(context, ProductDetailActivity::class.java)
                                intent.putExtra("PRODUCT_ID", product.id)
                                context.startActivity(intent)
                            },
                            onEdit = { editingProduct = product },
                            onDelete = { deletingProduct = product }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = Orange,
            contentColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Thêm sản phẩm")
        }
    }

    // ----- Thêm -----
    if (showAddDialog) {
        ProductFormDialog(
            product = null,
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.addProduct(it)
                showAddDialog = false
                scope.launch { snackbarHostState.showSnackbar("Đã thêm sản phẩm") }
            }
        )
    }

    // ----- Sửa -----
    editingProduct?.let { p ->
        ProductFormDialog(
            product = p,
            onDismiss = { editingProduct = null },
            onSave = {
                viewModel.updateProduct(it)
                editingProduct = null
                scope.launch { snackbarHostState.showSnackbar("Đã cập nhật sản phẩm") }
            }
        )
    }

    // ----- Xóa một sản phẩm + HOÀN TÁC -----
    deletingProduct?.let { p ->
        AppDialog(
            onDismiss = { deletingProduct = null },
            title = { Text("Xóa sản phẩm") },
            confirmText = "Xóa",
            confirmColor = RedMain,
            outlinedDismiss = false,
            onConfirm = {
                viewModel.deleteProduct(p)
                deletingProduct = null
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Đã xóa ${p.name}",
                        actionLabel = "HOÀN TÁC"
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreProduct(p)
                    }
                }
            }
        ) {
            Text("Bạn có chắc muốn xóa ${p.name}?", fontSize = 17.sp)
        }
    }

    // ----- Xóa tất cả + HOÀN TÁC -----
    if (showDeleteAllDialog) {
        AppDialog(
            onDismiss = { showDeleteAllDialog = false },
            title = { Text("Xóa tất cả sản phẩm", color = RedMain) },
            confirmText = "Xóa tất cả",
            confirmColor = RedMain,
            outlinedDismiss = false,
            onConfirm = {
                val backup = products
                viewModel.deleteAllProducts()
                showDeleteAllDialog = false
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Đã xóa ${backup.size} sản phẩm",
                        actionLabel = "HOÀN TÁC"
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreProducts(backup)
                    }
                }
            }
        ) {
            Text(
                "Bạn có chắc muốn xóa toàn bộ ${products.size} sản phẩm? " +
                        "Các hóa đơn đã bán vẫn được giữ lại.",
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                ProductImage(110.dp)
                Spacer(modifier = Modifier.width(16.dp))
                ProductInfo(product, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Orange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Orange)
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sửa", fontSize = 17.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = RedMain)
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xóa", fontSize = 17.sp)
                }
            }
        }
    }
}

@Composable
fun ProductFormDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var category by remember { mutableStateOf(product?.category ?: CATEGORIES.first()) }
    var brand by remember { mutableStateOf(product?.brand ?: "") }
    var price by remember { mutableStateOf(product?.price?.toLong()?.toString() ?: "") }
    var quantity by remember { mutableStateOf(product?.quantity?.toString() ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val numberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

    AppDialog(
        onDismiss = onDismiss,
        title = { Text(if (product == null) "Thêm sản phẩm mới" else "Sửa sản phẩm") },
        confirmText = if (product == null) "Thêm mới" else "Lưu",
        onConfirm = {
            val priceValue = price.toDoubleOrNull()
            val quantityValue = quantity.toIntOrNull()
            when {
                name.isBlank() || brand.isBlank() || priceValue == null || quantityValue == null ->
                    error = "Vui lòng nhập đầy đủ thông tin"
                priceValue <= 0 ->
                    error = "Đơn giá phải lớn hơn 0"
                else -> onSave(
                    Product(
                        id = product?.id ?: 0,
                        name = name.trim(),
                        category = category,
                        brand = brand.trim(),
                        price = priceValue,
                        quantity = quantityValue
                    )
                )
            }
        }
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            AppTextField(
                value = name,
                onValueChange = { name = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = "Tên sản phẩm *"
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Ô chọn danh mục dạng dropdown
            Box {
                AppTextField(
                    value = category,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    label = "Danh mục *",
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
                )
                // Lớp trong suốt phủ lên để bắt cú bấm
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { categoryMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = categoryMenuExpanded,
                    onDismissRequest = { categoryMenuExpanded = false }
                ) {
                    CATEGORIES.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                category = c
                                categoryMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            AppTextField(
                value = brand,
                onValueChange = { brand = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = "Thương hiệu *"
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() }; error = null },
                    modifier = Modifier.weight(1f),
                    label = "Giá bán (VNĐ) *",
                    keyboardOptions = numberKeyboard
                )
                AppTextField(
                    value = quantity,
                    onValueChange = { quantity = it.filter { c -> c.isDigit() }; error = null },
                    modifier = Modifier.weight(1f),
                    label = "Tồn kho *",
                    keyboardOptions = numberKeyboard
                )
            }

            error?.let {
                Spacer(modifier = Modifier.height(12.dp))
                ErrorBox(it)
            }
        }
    }
}