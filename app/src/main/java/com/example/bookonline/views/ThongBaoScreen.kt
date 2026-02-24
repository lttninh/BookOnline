package com.example.bookonline.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.bookonline.models.SachDangThueRepository
import com.example.bookonline.models.ThongBao
import com.example.bookonline.models.ThongBaoRepository
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.DanhSachSachDangThueViewModel
import com.example.bookonline.viewmodel.DanhSachSachDangThueViewModelFactory
import com.example.bookonline.viewmodel.ThongBaoViewModel
import com.example.bookonline.viewmodel.ThongBaoViewModelFactory

@Composable
fun ThongBaoScreen (
    navHostController: NavHostController,
    maNguoiDung: String? = "000",
    viewModel: ThongBaoViewModel = viewModel (
        factory = ThongBaoViewModelFactory (repository = ThongBaoRepository())
    )
){
    val listTB by viewModel.dsThongBaoState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    if(maNguoiDung != null && maNguoiDung != "000") {

        LaunchedEffect(Unit) {
            viewModel.getThongBao(maNguoiDung)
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
            listTB == null -> {
                // Dữ liệu chưa load xong
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Đang tải dữ liệu...")
                }
            }
            listTB?.status == true && !listTB?.data.isNullOrEmpty() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                    ) {
                        items(listTB!!.data!!.size) { index ->
                            val noti = listTB!!.data!![index]
                            NotificationsCard(noti = noti)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                }
            }

            listTB?.status == false || listTB?.data.isNullOrEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = listTB!!.message,
                        fontSize = 16.sp
                    )
                }
            }
        }

    }else{
        NotiCard(navHostController)
    }
}

@Composable
fun NotificationsCard(noti: ThongBao) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end= 8.dp),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = noti.tieu_de,
                color = Color(0xFF008000),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )
            Spacer(modifier = Modifier.height(6.dp)) // Khoảng cách giữa tiêu đề và nội dung
            Text(text = noti.noi_dung, fontSize = 16.sp)
        }
    }
}
