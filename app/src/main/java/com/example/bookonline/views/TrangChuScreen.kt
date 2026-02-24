package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.bookonline.models.DanhSachSachRepository
import com.example.bookonline.models.Sach
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.DanhSachSachViewModel
import com.example.bookonline.viewmodel.DanhSachSachViewModelFactory

@Composable
fun TrangChuScreen (
    navHostController: NavHostController,
    maNguoiDung: String? = "000",
    viewModel: DanhSachSachViewModel = viewModel (
        factory = DanhSachSachViewModelFactory (repository = DanhSachSachRepository())
    )
){
    val listSach by viewModel.dsSachState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getDSSach()
    }

    when {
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

        listSach?.status == false || listSach?.data.isNullOrEmpty() -> {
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
    }

}

@Composable
fun CardBook(sach: Sach, onClickSach: () -> Unit) {

    Card (
        modifier = Modifier.padding(4.dp).size(180.dp, 305.dp).clickable {onClickSach()}, elevation = 3.dp
    ) {
        Column (
            modifier = Modifier.background(Color(0xFFFFFFFF)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            AsyncImage(
                model = sach.anh_bia,
                contentDescription = null,
                modifier = Modifier
                    .size(185.dp, 220.dp)
                    .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 5.dp),
                contentScale = ContentScale.Crop
            )
            val shortTitle = if (sach.ten_sach.length > 30)
            sach.ten_sach.take(30) + "..."
            else
            sach.ten_sach
            Text(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp),
                text = shortTitle,
                fontSize = 16.sp,
                color = Color.Black
            )
            Text(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.End,
                text = sach.tac_gia,
                fontSize = 12.sp,
                color = Color.Black,
            )
        }

    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardListBook(listBook: List<Sach>, navHostController: NavHostController, maNguoiDung: String? = "000"){//

    LazyVerticalGrid(
        columns = GridCells.Fixed(2), // Hiển thị 2 cột
        modifier = Modifier.height(700.dp)
    ) {
        items(listBook.size) { index ->
            val book = listBook[index]

            CardBook(book){
                navHostController.navigate(Screen.ChiTietSachScreen.route + "/${book.ma_sach}/${maNguoiDung}")
            }

        }
    }
}
