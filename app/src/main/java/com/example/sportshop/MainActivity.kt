package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.database.AppDatabase
import com.example.sportshop.ui.AppDialog
import com.example.sportshop.ui.InvoiceScreen
import com.example.sportshop.ui.ProductScreen
import com.example.sportshop.ui.SellScreen
import com.example.sportshop.ui.theme.*
import com.example.sportshop.viewmodel.ShopViewModel
import com.example.sportshop.viewmodel.ShopViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ShopViewModel by viewModels {
        ShopViewModelFactory(AppDatabase.getDatabase(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Thanh trạng thái trong suốt, biểu tượng màu trắng trên nền cam
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            SportShopTheme {
                MainScreen(
                    viewModel = viewModel,
                    onLogout = {
                        // Xóa "ghi nhớ đăng nhập" rồi quay về màn hình đăng nhập
                        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                            .edit().remove(KEY_USER).apply()
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ShopViewModel,
    onLogout: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Scope đặt ở đây để Snackbar HOÀN TÁC không biến mất khi chuyển tab
    val scope = rememberCoroutineScope()
    val invoices by viewModel.invoices.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val labels = listOf("📦 Sản phẩm", "🛒 Bán hàng", "🧾 Hóa đơn")

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🏪 SportShop - Quản lý cửa hàng thể thao",
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Orange,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.DeleteSweep, null, tint = RedMain) },
                                text = { Text("Xóa lịch sử hóa đơn") },
                                onClick = {
                                    menuExpanded = false
                                    showClearDialog = true
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Info, null, tint = Orange) },
                                text = { Text("Giới thiệu") },
                                onClick = {
                                    menuExpanded = false
                                    showAboutDialog = true
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = RedMain)
                                },
                                text = { Text("Đăng xuất", color = RedMain) },
                                onClick = {
                                    menuExpanded = false
                                    onLogout()
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = Orange,
                selectedTextColor = Orange,
                indicatorColor = Color(0xFFFFE8DE),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("📦", fontSize = 24.sp) },
                    label = { Text(labels[0]) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = null) },
                    label = { Text(labels[1]) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Outlined.Receipt, contentDescription = null) },
                    label = { Text(labels[2]) },
                    colors = navColors
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ProductScreen(viewModel, snackbarHostState, scope)
                1 -> SellScreen(viewModel, snackbarHostState, scope)
                2 -> InvoiceScreen(viewModel)
            }
        }
    }

    // ----- Dialog xóa lịch sử hóa đơn -----
    if (showClearDialog) {
        AppDialog(
            onDismiss = { showClearDialog = false },
            title = { Text("Xóa lịch sử hóa đơn", color = RedMain) },
            confirmText = "Xóa lịch sử",
            confirmColor = RedMain,
            outlinedDismiss = false,
            onConfirm = {
                viewModel.clearInvoices()
                showClearDialog = false
            }
        ) {
            Text(
                "Bạn có chắc chắn muốn xóa toàn bộ ${invoices.size} hóa đơn? " +
                        "Thao tác này không hoàn trả hàng về kho.",
                fontSize = 17.sp
            )
        }
    }

    // ----- Dialog giới thiệu -----
    if (showAboutDialog) {
        AppDialog(
            onDismiss = { showAboutDialog = false },
            title = { Text("🏪 SportShop", color = Orange) },
            confirmText = "Đóng",
            dismissText = null,
            onConfirm = { showAboutDialog = false }
        ) {
            Column {
                Text("Quản lý cửa hàng thể thao", fontSize = 18.sp, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Ứng dụng hỗ trợ chủ cửa hàng thể thao quản lý danh mục sản phẩm, " +
                            "theo dõi tồn kho, bán hàng nhanh chóng và thống kê doanh thu " +
                            "trực quan ngay trên thiết bị.",
                    color = TextGray,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Phiên bản: 1.0", color = TextGray, fontSize = 14.sp)
            }
        }
    }
}