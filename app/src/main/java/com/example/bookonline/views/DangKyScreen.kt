package com.example.bookonline.views

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.bookonline.R
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.DangKyViewModel
import com.example.bookonline.viewmodel.DangKyViewModellFactory
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DangKyScreen(
    navHostController: NavHostController
){

    val nameState = remember { mutableStateOf("") }
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    val repasswordState = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }

    val guiDKViewModel: DangKyViewModel = viewModel (
        factory = DangKyViewModellFactory()
    )

    val errorMessageDK = remember { mutableStateOf("") }
    val isLoadingDK = remember { mutableStateOf(false) }

    val dangKy = remember { mutableStateOf<String?>(null) }


    LaunchedEffect(guiDKViewModel.guiDKResult) {
        guiDKViewModel.guiDKResult.collectLatest { state ->
            when (state) {
                is DangKyViewModel.DangKyUiState.Loading -> {
                    isLoadingDK.value = true
                    errorMessageDK.value = ""
                }
                is DangKyViewModel.DangKyUiState.Success -> {
                    isLoadingDK.value = false
                    errorMessageDK.value = ""
                    dangKy.value = state.response.message
                    navHostController.navigate(Screen.DangNhapScreen.route)
                }
                is DangKyViewModel.DangKyUiState.Error -> {
                    isLoadingDK.value = false
                    errorMessageDK.value = state.message
                    errorMessage.value = state.message
                    dangKy.value = errorMessageDK.value
                }
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Text(
                        text = "Đăng ký",
                        color = Color(0xFF00FF00),
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navHostController.popBackStack() }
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
                modifier = Modifier.width(250.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nameState.value,
                onValueChange = { nameState.value = it },
                placeholder = { Text("Tên người dùng", color = Color.Gray) },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Person Icon", tint = Color(0xFF00FF00)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = emailState.value,
                onValueChange = { emailState.value = it },
                placeholder = { Text("Email", color = Color.Gray) },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Email,
                        contentDescription = "Email Icon", tint = Color(0xFF00FF00)
                    )
                },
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
                placeholder = { Text("Mật khẩu", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Password Icon", tint = Color(0xFF00FF00)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = repasswordState.value,
                onValueChange = { repasswordState.value = it },
                placeholder = { Text("Nhập lại mật khẩu", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Re-Password Icon", tint = Color(0xFF00FF00)
                    )
                },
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
                    guiDKViewModel.guiDangKy(
                        hoTen = nameState.value,
                        email = emailState.value,
                        matKhau = passwordState.value,
                        matKhauConfirmation = repasswordState.value
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(5.dp),
                colors = buttonColors(backgroundColor = Color(0xFF89FC89))
            ) {
                Text(
                    "Đăng ký",
                    color = Color(0xFF0A2E1F),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(6.dp)
                )
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}