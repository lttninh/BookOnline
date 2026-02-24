package com.example.bookonline.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.bookonline.models.ChiTietTheResponse
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.HoaDonViewModel
import com.example.bookonline.viewmodel.HoaDonViewModelFactory
import com.example.bookonline.viewmodel.ThanhToanViewModel
import com.example.bookonline.viewmodel.ThanhToanViewModelFactory
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThongTinTheScreen(
    navHostController: NavHostController,
    selectedMethod: String,
    maNguoiDung: String,
    maSach: String,
    maGiaTien: String,
    maThe: String,
    HDviewModel: HoaDonViewModel  = viewModel(
        factory = HoaDonViewModelFactory ()
    ),
    TTviewModel: ThanhToanViewModel  = viewModel(
        factory = ThanhToanViewModelFactory ()
    )
){
    val soTheState = remember { mutableStateOf("") }
    val ngayHHState = remember { mutableStateOf("") }
    val cvccvvState = remember { mutableStateOf("") }
    val hoTenKHState = remember { mutableStateOf("") }

    val errorMessage = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }
    var thongTinTT: ChiTietTheResponse ?= null

    val errorMessageHD = remember { mutableStateOf("") }
    val isLoadingHD = remember { mutableStateOf(false) }

    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(TTviewModel.ttResult) {
        TTviewModel.ttResult.collectLatest { state ->
            when (state) {
                is ThanhToanViewModel.ThanhToanUiState.Loading -> {
                    isLoading.value = true
                    errorMessage.value = ""
                }
                is ThanhToanViewModel.ThanhToanUiState.Success -> {
                    isLoading.value = false
                    errorMessage.value = ""
                    thongTinTT = state.response.data
                    HDviewModel.dangKyHoaDon(maNguoiDung, maSach, maGiaTien, thongTinTT!!.ma_chi_tiet_the)
                }
                is ThanhToanViewModel.ThanhToanUiState.Error -> {
                    isLoading.value = false
                    errorMessage.value = state.message
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(HDviewModel.guiHDResult) {
        HDviewModel.guiHDResult.collectLatest { state ->
            when (state) {
                is HoaDonViewModel.HoaDonUiState.Loading -> {
                    isLoadingHD.value = true
                    errorMessageHD.value = ""
                }
                is HoaDonViewModel.HoaDonUiState.Success -> {
                    isLoadingHD.value = false
                    errorMessageHD.value = ""
                    showLogoutDialog = true
                }
                is HoaDonViewModel.HoaDonUiState.Error -> {
                    isLoadingHD.value = false
                    errorMessageHD.value = state.message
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
                        text = "Thông tin thẻ",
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
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF89FC89))
                    .navigationBarsPadding()
                    .padding(0.dp).padding(top = 1.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        navHostController.popBackStack()
                    },
                    colors = buttonColors(backgroundColor = Color.White),
                    shape = RectangleShape, //Xóa border,
                    modifier = Modifier.weight(1f),
                    elevation = null
                ) {
                    Column(
                        modifier = Modifier.clickable {},
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = "Hủy", color = Color(0xFF004D40), modifier = Modifier.padding(4.dp))
                    }
                }
                Button(
                    onClick = {
                        TTviewModel.thanhToanHoaDon(maNguoiDung, maThe, soTheState.value, ngayHHState.value, cvccvvState.value, hoTenKHState.value)
                    },
                    colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
                    modifier = Modifier.weight(1f),
                    shape = RectangleShape,
                    elevation = null
                ) {
                    if (isLoading.value) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            "Xác nhận",
                            color = Color(0xFF004D40),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp).padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = "https://st2.depositphotos.com/1102480/10686/i/450/depositphotos_106860552-stock-photo-collection-of-popular-payment-system.jpg",
                contentDescription = null,
                modifier = Modifier
                    .size(250.dp, 200.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                selectedMethod,
                color = Color(0xFF0A2E1F),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = soTheState.value,
                onValueChange = { soTheState.value = it },
                placeholder = {
                    Text(
                        "Số thẻ",
                        color = Color.Gray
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
                value = ngayHHState.value,
                onValueChange = { ngayHHState.value = it },
                placeholder = { Text("Ngày hết hạn (DD/MM/YY)", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = cvccvvState.value,
                onValueChange = { cvccvvState.value = it },
                placeholder = { Text("CVC/CVV", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray,
                ),
                enabled = !isLoading.value
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = hoTenKHState.value,
                onValueChange = { hoTenKHState.value = it },
                placeholder = {
                    Text(
                        "Họ và tên",
                        color = Color.Gray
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
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Text(
                        "Thanh toán thành công!",
                        color = Color(0xFF89FC89),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = { Text("Bạn đã đăng ký thuê sách thành công!") },
                confirmButton = {
                    Button(
                        onClick = {
                            navHostController.navigate(Screen.ChiTietSachScreen.route + "/${maSach}/${maNguoiDung}") {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                            showLogoutDialog = false
                        },
                        shape = RoundedCornerShape(5.dp),
                        colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
                    ) {
                        Text(
                            "Xác nhận",
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    Button(
                        shape = RoundedCornerShape(5.dp),
                        colors = buttonColors(backgroundColor = Color(0xFFC5C8D0)),
                        onClick = {
                            showLogoutDialog = false
                            navHostController.navigate(Screen.LayoutScreen.route + "/${maNguoiDung}") {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text(
                            "Hủy",
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}