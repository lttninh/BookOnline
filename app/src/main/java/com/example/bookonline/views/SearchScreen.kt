package com.example.bookonline.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.bookonline.models.TimKiemSachRepository
import com.example.bookonline.viewmodel.TimKiemSachViewModel
import com.example.bookonline.viewmodel.TimKiemSachViewModelFactory
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen (
    navHostController: NavHostController,
    maNguoiDung: String
){
    var inputText by remember { mutableStateOf("")}
    var trangThai by remember { mutableStateOf(false) }
    val quanLiTrangThai = remember { FocusRequester() }

    val timKiemViewModel: TimKiemSachViewModel = viewModel (
        factory = TimKiemSachViewModelFactory(TimKiemSachRepository())
    )
    val listSach by timKiemViewModel.dsSachState.collectAsState()
    val isLoading by timKiemViewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {

                        BasicTextField(
                            value = inputText,
                            onValueChange = {
                                inputText = it
                                timKiemViewModel.getDSSachTK(inputText) },
                            modifier = Modifier
                                .height(40.dp)
                                .background(Color.White, shape = RoundedCornerShape(5.dp))
                                .focusRequester(quanLiTrangThai)
                                .onFocusChanged { trangThai = it.isFocused },
                            singleLine = true,
                            decorationBox = { innerTextField ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = {
                                            navHostController.popBackStack()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            tint = Color(0xFF004D40)
                                        )
                                    }

                                    if (!trangThai && inputText.isEmpty()) {
                                        Text(
                                            text = "Nhập nội dung tìm kiếm...",
                                            color = Color.Gray,
                                            fontSize = 16.sp
                                        )
                                    }
                                    innerTextField()

                                }
                            },
                            textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFD6FCD6),
                    titleContentColor = Color.White
                )
            )
        }
    ) {  innerPadding ->
        Box (modifier = Modifier.padding(innerPadding)) {
            when {
                inputText.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Hãy nhập nội dung tìm kiếm")
                    }
                }
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00FF00))
                    }
                }
                listSach == null -> {
                    // Dữ liệu chưa load xong
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Đang tải dữ liệu...")
                    }
                }
                listSach?.status == true && !listSach?.data.isNullOrEmpty() -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1), // Hiển thị cột
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Box (modifier = Modifier.padding(start = 8.dp, end= 8.dp, top = 8.dp)){
                                CardListBook(listSach!!.data!!,navHostController, maNguoiDung)
                            }
                        }
                    }
                }

                listSach?.status == false -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material.Text(
                            text = listSach!!.message,
                            fontSize = 16.sp
                        )
                    }
                }
                listSach?.data.isNullOrEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Không có kết quả nào",
                            fontSize = 16.sp
                        )
                    }
                }
            }

        }
    }
}