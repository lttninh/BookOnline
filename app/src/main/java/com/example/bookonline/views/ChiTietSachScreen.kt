package com.example.bookonline.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.bookonline.models.NoiDungSachRepository
import com.example.bookonline.models.ThongTinSachRepository
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.NoiDungSachViewModel
import com.example.bookonline.viewmodel.NoiDungSachViewModelFactory
import com.example.bookonline.viewmodel.ThongTinSachViewModel
import com.example.bookonline.viewmodel.ThongTinSachViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChiTietSachScreen(
    navHostController: NavHostController,
    maSach: String,
    maNguoiDung: String,
    viewModel: ThongTinSachViewModel  = viewModel(
        factory = ThongTinSachViewModelFactory (repository = ThongTinSachRepository())
    ),
    viewModelNDS: NoiDungSachViewModel  = viewModel(
        factory = NoiDungSachViewModelFactory (repository = NoiDungSachRepository())
    )
){

    val ttSachState by viewModel.ttSachState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var tenSach: String = ttSachState?.data?.ten_sach ?: ""
    LaunchedEffect(Unit) {
        viewModel.getThongTinSach(maSach)
    }

    val ndSachState by viewModelNDS.ndSachState.collectAsState()

    LaunchedEffect(Unit) {
        viewModelNDS.getnoiDungSach(maNguoiDung, maSach)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    androidx.compose.material.Text(
                        text = "Chi tiết sách",
                        color = Color(0xFF00FF00),
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navHostController.navigate(Screen.LayoutScreen.route + "/${maNguoiDung}"){
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        } }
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
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF00FF00))
                }
            }
            ttSachState?.status == true && ttSachState?.data != null -> {

                tenSach = ttSachState!!.data!!.ten_sach

                LazyColumn (
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues).padding(8.dp).navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        AsyncImage(
                            model = ttSachState!!.data!!.anh_bia,
                            contentDescription = null,
                            modifier = Modifier
                                .size(220.dp, 295.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    item {
                        when {
                            ndSachState?.status == true && ndSachState?.data != null -> {
                                ButtonReading{
                                    navHostController.navigate(Screen.DocSachScreen.route + "/${tenSach}/${maNguoiDung}/${maSach}")
                                }
                            }
                            ndSachState?.status == false && maNguoiDung != "000" -> {
                                ButtonReading { navHostController.navigate(Screen.DangKyDocSachScreen.route + "/${maSach}/${maNguoiDung}") }
                            }
                            maNguoiDung == "000" -> {
                                ButtonReading { navHostController.navigate(Screen.DangNhapScreen.route) }
                            }
                        }

                    }
                    item { Spacer(modifier = Modifier.height(24.dp))}
                    item {
                        Text(
                            ttSachState!!.data!!.ten_sach,
                            color = Color(0xFF0A2E1F),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item { Spacer(modifier = Modifier.height(4.dp))}
                    item {
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("Tác giả: ")
                                }
                                append(ttSachState!!.data!!.tac_gia)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 16.sp,
                        )
                    }
                    item { Spacer(modifier = Modifier.height(4.dp))}
                    item {
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("Thể loại: ")
                                }
                                append(ttSachState!!.data!!.the_loai)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 16.sp,
                        )
                    }
                    item {Spacer(modifier = Modifier.height(4.dp))}
                    item {
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("Mô tả: ")
                                }
                                append(ttSachState!!.data!!.mo_ta)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 16.sp,
                        )
                    }
                }
            }
            ttSachState != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ttSachState!!.message,
                        color = Color.Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ButtonReading(onClick: () -> Unit){
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(5.dp),
        colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
        modifier = Modifier.width(220.dp)
    ) {
        Text(
            "Đọc ngay",
            color = Color(0xFF0A2E1F),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(6.dp).fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}