package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.bookonline.R
import com.example.bookonline.datastore.User
import com.example.bookonline.datastore.UserStore
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.DangNhapViewModel
import com.example.bookonline.viewmodel.DangNhapViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DangNhapScreen(
    navHostController: NavHostController,
    viewModel: DangNhapViewModel = viewModel(factory = DangNhapViewModelFactory())
){
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }

    val context = LocalContext.current
    val userStore = UserStore(context)
    val tokenText = userStore.getAccessToken.collectAsState(initial = "")

    // Quan sát trạng thái từ ViewModel
    LaunchedEffect(viewModel.dangNhapResult) {
        viewModel.dangNhapResult.collectLatest { state ->

            when (state) {
                is DangNhapViewModel.DangNhapUiState.Loading -> {
                    isLoading.value = true
                    errorMessage.value = ""
                }
                is DangNhapViewModel.DangNhapUiState.Success -> {
                    isLoading.value = false
                    errorMessage.value = ""
                    // Lấy ho_ten và hinh_anh từ response
                    val maNguoiDung = URLEncoder.encode(state.response.user?.ma_nguoi_dung ?: "Unknown", "UTF-8")
                    val hoTen = state.response.user?.ho_ten ?: "Unknown"
                    val email = state.response.user?.email ?: "Unknown"
                    val hinhAnh = URLEncoder.encode(state.response.user?.hinh_anh ?: "Unknown", "UTF-8")

                    CoroutineScope(Dispatchers.IO).launch {
                        userStore.saveUserInfor(
                            User(
                                maNguoiDung = maNguoiDung,
                                hoTen = hoTen,
                                email = email,
                                hinhAnh = hinhAnh,
                                user_token = state.response.token,
                            )
                        )
                    }

                    isLoading.value = true
                    navHostController.navigate(Screen.LayoutScreen.route + "/$maNguoiDung")

                }
                is DangNhapViewModel.DangNhapUiState.Error -> {
                    isLoading.value = false
                    errorMessage.value = state.message
                }
                null -> {
                    // Trạng thái ban đầu
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Text(
                        text = "Đăng nhập",
                        color = Color(0xFF00FF00),
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navHostController.navigate(Screen.LayoutScreen.route) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Color(0xFF0A2E1F)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp).padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logoloading),
                contentDescription = "Ảnh logo",
                modifier = Modifier.width(200.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = emailState.value,
                onValueChange = { emailState.value = it },
                placeholder = { Text("Email", color = Color.Gray)},
                leadingIcon = { Icon(Icons.Filled.Email,
                    contentDescription = "Email Icon", tint = Color(0xFF00FF00))},
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = passwordState.value,
                onValueChange = { passwordState.value = it },
                placeholder = { Text("Mật khẩu", color = Color.Gray)},
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Filled.Lock,
                    contentDescription = "Password Icon", tint = Color(0xFF00FF00))},
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                errorMessage.value,
                color = Color.Red,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (emailState.value.isNotEmpty() && passwordState.value.isNotEmpty()) {
                        viewModel.dangNhap(emailState.value, passwordState.value)
                    } else {
                        errorMessage.value = "Vui lòng nhập email và mật khẩu"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
                enabled = !isLoading.value
            ) {
                if (isLoading.value) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        "Đăng nhập",
                        color = Color(0xFF0A2E1F),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
            Text(
                modifier = Modifier.padding(10.dp)
                    .fillMaxWidth().clickable{
                        navHostController.navigate(Screen.DangKyScreen.route)
                    },
                textAlign = TextAlign.End,
                text = "Đăng ký tài khoản",
                fontSize = 14.sp,
                color = Color(0xFF7D9788),
                fontStyle = FontStyle.Italic,
                textDecoration = TextDecoration.Underline
            )
            Spacer(modifier = Modifier.height(160.dp))
        }
    }

}