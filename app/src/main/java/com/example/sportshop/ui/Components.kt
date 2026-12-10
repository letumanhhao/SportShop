package com.example.sportshop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.database.Product
import com.example.sportshop.ui.theme.*

// ---------- Ô nhập liệu bo tròn, viền cam khi focus ----------
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    readOnly: Boolean = false,
    cornerRadius: Dp = 20.dp
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        readOnly = readOnly,
        singleLine = true,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = TextGray) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(cornerRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Orange,
            unfocusedBorderColor = BorderGray,
            focusedLabelColor = Orange,
            cursorColor = Orange,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

// ---------- Dialog nền trắng, nút bo góc ----------
@Composable
fun AppDialog(
    onDismiss: () -> Unit,
    title: @Composable () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String? = "Hủy",
    confirmColor: Color = Orange,
    outlinedDismiss: Boolean = true,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = TextDark,
        textContentColor = TextDark,
        shape = RoundedCornerShape(28.dp),
        title = title,
        text = content,
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = confirmColor,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(48.dp)
            ) { Text(confirmText, fontSize = 17.sp) }
        },
        dismissButton = {
            if (dismissText != null) {
                if (outlinedDismiss) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.height(48.dp)
                    ) { Text(dismissText, color = TextGray, fontSize = 17.sp) }
                } else {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) { Text(dismissText, color = TextGray, fontSize = 17.sp) }
                }
            }
        }
    )
}

// ---------- Hộp báo lỗi đỏ nhạt ----------
@Composable
fun ErrorBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RedBg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(message, color = RedMain, fontSize = 16.sp)
    }
}

// ---------- Huy hiệu nhỏ (danh mục, tồn kho, mã hóa đơn) ----------
@Composable
fun InfoBadge(text: String, bg: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(text, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StockBadge(quantity: Int) {
    when {
        quantity == 0 -> InfoBadge("Hết hàng", RedBg, RedMain)
        quantity <= 5 -> InfoBadge("Tồn kho: $quantity - Sắp hết", PeachBg, OrangeDark)
        else -> InfoBadge("Tồn kho: $quantity", GreenBg, GreenText)
    }
}

// ---------- Chip danh mục dạng viên thuốc ----------
@Composable
fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Surface(
        modifier = Modifier
            .clip(shape)
            .clickable { onClick() },
        shape = shape,
        color = if (selected) Orange else Color.White,
        contentColor = if (selected) Color.White else TextGray,
        border = if (selected) null else BorderStroke(1.dp, BorderGray)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
    }
}

// ---------- Thẻ trắng viền mảnh ----------
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderGray),
        content = content
    )
}

// ---------- Hộp 📦 đại diện cho sản phẩm ----------
@Composable
fun ProductImage(size: Dp) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFF1F2F6))
            .border(1.dp, BorderGray, shape),
        contentAlignment = Alignment.Center
    ) {
        Text("📦", fontSize = (size.value * 0.4f).sp)
    }
}

// ---------- Cột thông tin sản phẩm (dùng ở tab Sản phẩm và Bán hàng) ----------
@Composable
fun ProductInfo(product: Product, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = product.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoBadge(product.category, BlueBg, BlueText)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                product.brand,
                color = TextGray,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formatMoney(product.price),
            color = Orange,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        StockBadge(product.quantity)
    }
}