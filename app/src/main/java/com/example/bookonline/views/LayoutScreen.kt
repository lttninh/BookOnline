package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.bookonline.R
import com.example.bookonline.navigation.Screen

@Composable
fun LayoutScreen(
    navHostController: NavHostController,
    maNguoiDung: String? = "000"
){

    val selectedItem = remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.width(200.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Image(
                                painter = painterResource(id = R.drawable.logoloading),
                                contentDescription = "Ảnh logo",
                                modifier = Modifier.fillMaxHeight()
                            )
                            Text(
                                "REBO",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00FF00),
                                    fontSize = 28.sp
                                )
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Dropdown Menu",
                            tint = Color(0xFF004D40),
                            modifier = Modifier.size(36.dp).clickable{
                                navHostController.navigate(Screen.SearchScreen.route + "/${maNguoiDung}")
                            }
                        )
                    }
                },
                backgroundColor = Color.White, // Set your desired background color
                elevation = 4.dp // Add some elevation
            )
        },
        bottomBar = {
            BottomNavigation(
                backgroundColor = Color.White,
                contentColor = Color.Black,
                modifier = Modifier.navigationBarsPadding() // Thêm dòng này để tránh bị che bởi thanh điều hướng
            ) {
                BottomNavigationItem(
                    icon = {
                        if(selectedItem.value == 0)
                            Icon(painterResource(id = R.drawable.home1), contentDescription = "Trang chủ", tint = Color(0xFF00FF00), modifier = Modifier.size(24.dp))
                        else
                            Icon(painterResource(id = R.drawable.home), contentDescription = "Trang chủ", tint = Color.Black, modifier = Modifier.size(24.dp))
                    },
                    selected = selectedItem.value == 0,
                    onClick = { selectedItem.value = 0 },
                    label = { Text("Trang chủ") },
                    selectedContentColor = Color(0xFF00FF00),
                    unselectedContentColor = Color.Black
                )
                BottomNavigationItem(
                    icon = {
                        if(selectedItem.value == 1)
                            Icon(painterResource(id = R.drawable.openbook), contentDescription = "Sách của tôi", tint = Color(0xFF00FF00), modifier = Modifier.size(24.dp))
                        else
                            Icon(painterResource(id = R.drawable.openbook1), contentDescription = "Sách của tôi", tint = Color.Black, modifier = Modifier.size(24.dp))
                    },
                    selected = selectedItem.value == 1,
                    onClick = { selectedItem.value = 1 },
                    label = { Text("Sách của tôi") },
                    selectedContentColor = Color(0xFF00FF00),
                    unselectedContentColor = Color.Black
                )
                BottomNavigationItem(
                    icon = {
                        if(selectedItem.value == 2)
                            Icon(painterResource(id = R.drawable.bell), contentDescription = "Thông báo", tint = Color(0xFF00FF00), modifier = Modifier.size(24.dp))
                        else
                            Icon(painterResource(id = R.drawable.bell1), contentDescription = "Thông báo", tint = Color.Black, modifier = Modifier.size(24.dp))
                    },
                    selected = selectedItem.value == 2,
                    onClick = { selectedItem.value = 2 },
                    label = { Text("Thông báo") },
                    selectedContentColor = Color(0xFF00FF00),
                    unselectedContentColor = Color.Black
                )
                BottomNavigationItem(
                    icon = {
                        if(selectedItem.value == 3)
                            Icon(painterResource(id = R.drawable.user), contentDescription = "Tài khoản", tint = Color(0xFF00FF00), modifier = Modifier.size(24.dp))
                        else
                            Icon(painterResource(id = R.drawable.user1), contentDescription = "Tài khoản", tint = Color.Black, modifier = Modifier.size(24.dp))
                    },
                    selected = selectedItem.value == 3,
                    onClick = { selectedItem.value = 3 },
                    label = { Text("Tài khoản") },
                    selectedContentColor = Color(0xFF00FF00),
                    unselectedContentColor = Color.Black
                )
            }
        }
    ) { paddingValues ->
        // Content of your main screen goes here, respecting paddingValues
        Column(modifier = Modifier.padding(paddingValues)) {
            // Dựa vào selectedItem.value để hiển thị nội dung tương ứng
                when (selectedItem.value) {
                    0 -> TrangChuScreen(navHostController, maNguoiDung)
                    1 -> SachCuaToiScreen(navHostController, maNguoiDung)
                    2 -> ThongBaoScreen(navHostController, maNguoiDung)
                    3 -> TaiKhoanScreen(navHostController, maNguoiDung)
                }
        }
    }
}

