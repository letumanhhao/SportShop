package com.example.sportshop

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.database.AppDatabase
import com.example.sportshop.database.Product
import com.example.sportshop.ui.formatMoney
import com.example.sportshop.ui.theme.SportShopTheme
import com.example.sportshop.viewmodel.ShopViewModel
import com.example.sportshop.viewmodel.ShopViewModelFactory

class ProductDetailActivity : ComponentActivity() {

    private val viewModel: ShopViewModel by viewModels {
        ShopViewModelFactory(AppDatabase.getDatabase(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Nhận id sản phẩm từ Intent (Buổi 4). Không có thì dùng -1
        val productId = intent.getIntExtra("PRODUCT_ID", -1)

        setContent {
            SportShopTheme {
                // Đọc sản phẩm theo id; Flow nên dữ liệu luôn là bản mới nhất
                val product by remember(productId) { viewModel.getProduct(productId) }
                    .collectAsState(initial = null)

                ProductDetailScreen(
                    product = product,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết sản phẩm") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", fontSize = 24.sp)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (product == null) {
                Text("Không tìm thấy sản phẩm.")
            } else {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Mã sản phẩm: ${product.id}")
                Text("Thương hiệu: ${product.brand}")
                Text("Danh mục: ${product.category}")
                Text("Đơn giá: ${formatMoney(product.price)}")
                Text("Tồn kho: ${product.quantity}")
                Text("Giá trị tồn kho: ${formatMoney(product.price * product.quantity)}")
                Spacer(modifier = Modifier.height(16.dp))

                // Implicit Intent: mở trình duyệt tìm sản phẩm (Buổi 4, bài tập 6)
                Button(
                    onClick = {
                        val url = "https://www.google.com/search?q=" + Uri.encode(product.name)
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tìm sản phẩm này trên Google")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Quay lại")
            }
        }
    }
}