package com.example.sportshop

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sportshop.ui.AppTextField
import com.example.sportshop.ui.theme.*

// Tên "tệp" lưu trữ và khóa lưu tên người dùng (dùng chung với MainActivity)
const val PREFS_NAME = "sportshop_prefs"
const val KEY_USER = "logged_in_user"

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Đã ghi nhớ đăng nhập thì vào thẳng màn hình chính
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedUser = prefs.getString(KEY_USER, null)
        if (savedUser != null) {
            openMain(savedUser)
            return
        }

        enableEdgeToEdge()
        setContent {
            SportShopTheme {
                LoginScreen(
                    onLoginSuccess = { username, rememberMe ->
                        if (rememberMe) {
                            prefs.edit().putString(KEY_USER, username).apply()
                        }
                        openMain(username)
                    }
                )
            }
        }
    }

    private fun openMain(username: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("USERNAME", username)
        startActivity(intent)
        finish()
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    Scaffold(containerColor = AppBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ===== Phần đầu nền cam gradient =====
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Orange, OrangeDark)))
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.login_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
                // DỰ PHÒNG nếu chưa có ảnh: xóa khối Image ở trên và dùng khối Box này
                // Box(
                //     modifier = Modifier.fillMaxWidth().height(150.dp)
                //         .clip(RoundedCornerShape(28.dp)).background(Color.White),
                //     contentAlignment = Alignment.Center
                // ) { Text("👟  🏀  🏸  👕", fontSize = 44.sp) }

                Spacer(modifier = Modifier.height(16.dp))
                Text("🏪 SportShop", color = Color.White, fontSize = 32.sp)
                Text(
                    text = "Quản lý kho hàng, bán lẻ và doanh thu thông minh",
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            // ===== Thẻ trắng đè lên nền cam =====
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-24).dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Đăng nhập hệ thống", fontSize = 24.sp, color = TextDark)
                    Spacer(modifier = Modifier.height(24.dp))

                    AppTextField(
                        value = username,
                        onValueChange = { username = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "Tên đăng nhập",
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = Orange) },
                        cornerRadius = 28.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "Mật khẩu",
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Orange) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    contentDescription = "Hiện hoặc ẩn mật khẩu",
                                    tint = TextDark
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        cornerRadius = 28.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Orange,
                                uncheckedColor = TextGray
                            )
                        )
                        Text("Ghi nhớ đăng nhập", color = TextDark, fontSize = 17.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (username == "admin" && password == "123456") {
                                onLoginSuccess(username, rememberMe)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Sai tài khoản hoặc mật khẩu",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("Đăng nhập", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}