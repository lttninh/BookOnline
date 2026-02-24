package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.bookonline.R
import com.example.bookonline.datastore.UserStore
import com.example.bookonline.models.ThongTinNGuoiDungRepository
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.ThongTinNguoiDungViewModel
import com.example.bookonline.viewmodel.ThongTinNguoiDungViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun TaiKhoanScreen (
    navHostController: NavHostController,
    maNguoiDung: String? = "000",
    viewModel: ThongTinNguoiDungViewModel  = viewModel(
        factory = ThongTinNguoiDungViewModelFactory (repository = ThongTinNGuoiDungRepository())
    )
){
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val userStore = UserStore(context)

    val nguoiDungState by viewModel.nguoiDungState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    if(maNguoiDung != null && maNguoiDung != "000"){

        LaunchedEffect(Unit) {
            viewModel.getNguoiDung(maNguoiDung)
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF89FC89))
                }
            }
            nguoiDungState?.status == true && nguoiDungState?.data != null -> {
                val nguoiDung = nguoiDungState!!.data

                Column(
                    modifier = Modifier.navigationBarsPadding().padding(top = 36.dp).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    if (!nguoiDung!!.hinh_anh.isNullOrBlank()) AsyncImage(
                        model = nguoiDung.hinh_anh,
                        contentDescription = "img user",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(200.dp).clip(CircleShape)
                    )
                    else Image(
                        painter = painterResource(id = R.drawable.logoapp),
                        contentScale = ContentScale.Crop,
                        contentDescription = "Ảnh mặc định",
                        modifier = Modifier.size(200.dp).clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    if (showLogoutDialog) {
                        AlertDialog(
                            onDismissRequest = { showLogoutDialog = false },
                            title = {
                                Text(
                                    "Xác nhận đăng xuất!",
                                    color = Color(0xFF89FC89),
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = { Text("Bạn có chắc chắn muốn đăng xuất không?") },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        CoroutineScope(Dispatchers.IO).launch {
                                            userStore.logoutUser()
                                        }
                                        navHostController.navigate(Screen.DangNhapScreen.route) {
                                            popUpTo(0) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                        showLogoutDialog = false
                                    },
                                    shape = RoundedCornerShape(5.dp),
                                    colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
                                ) {
                                    Text(
                                        "Đăng xuất",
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
                                    onClick = { showLogoutDialog = false }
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
                    Card(elevation = 4.dp) {
                        Column (
                            modifier = Modifier.background(Color(0xFFFFFFFF)).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ){
                            Row (
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Tên người dùng", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                                Text(text = nguoiDung.ho_ten, color = Color(0xFF7D9788), fontSize = 16.sp)
                            }
                            HorizontalDivider(thickness = 1.dp, color = Color.LightGray, modifier = Modifier.padding(start = 10.dp, end = 10.dp),)

                            Row (
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Mật khẩu", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                                Text(text = "******", color = Color(0xFF7D9788), fontSize = 16.sp)
                            }
                            HorizontalDivider(thickness = 1.dp, color = Color.LightGray, modifier = Modifier.padding(start = 10.dp, end = 10.dp),)
                            Row (
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Email", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                                Text(text = nguoiDung.email, color = Color(0xFF7D9788), fontSize = 16.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(elevation = 4.dp) {
                        Text(
                            text = "Book Blog",
                            color = Color(0xFF0A2E1F),
                            fontSize = 16.sp,
                            modifier = Modifier.padding(16.dp).fillMaxWidth().clickable{}
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            showLogoutDialog = true
                        },
                        shape = RoundedCornerShape(5.dp),
                        colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Đăng xuất",
                            color = Color(0xFF0A2E1F),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }
            }
            nguoiDungState != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nguoiDungState!!.message,
                        color = Color.Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    else{
        NotiCard(navHostController)
    }
}

@Composable
fun NotiCard(navHostController: NavHostController){
    Column(
        modifier = Modifier.navigationBarsPadding().padding(top = 36.dp).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){

        Image(
            painter = painterResource(id = R.drawable.logoapp),
            contentScale = ContentScale.Crop,
            contentDescription = "Ảnh mặc định",
            modifier = Modifier.size(200.dp).clip(CircleShape)
        )
        Spacer(modifier = Modifier.height(36.dp))
        Text(
            "Bạn chưa đăng nhập! \nHãy đăng nhập để sử dụng tính năng này!",
            modifier = Modifier.fillMaxWidth().padding(10.dp), textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                navHostController.navigate(Screen.DangNhapScreen.route)
            },
            shape = RoundedCornerShape(5.dp),
            colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Đăng nhập",
                color = Color(0xFF0A2E1F),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}