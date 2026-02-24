package com.example.bookonline.views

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.bookonline.models.ChiTietNoiDungSach
import com.example.bookonline.models.NoiDungSachRepository
import com.example.bookonline.viewmodel.NoiDungSachViewModel
import com.example.bookonline.viewmodel.NoiDungSachViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocSachScreen(
    navHostController: NavHostController,
    tenSach: String,
    maNguoiDung: String,
    maSach: String,
    viewModelNDS: NoiDungSachViewModel  = viewModel(
        factory = NoiDungSachViewModelFactory (repository = NoiDungSachRepository())
    )
){

    val ndSachState by viewModelNDS.ndSachState.collectAsState()
    val ndisLoading by viewModelNDS.isLoading.collectAsState()
    var noiDungSach: List<ChiTietNoiDungSach> = ndSachState?.data ?: emptyList()

    LaunchedEffect(Unit) {
        viewModelNDS.getnoiDungSach(maNguoiDung, maSach)
    }

    when {
        ndisLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00FF00))
            }
        }
        ndSachState == null -> {
            // Dữ liệu chưa load xong
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Đang tải dữ liệu...")
            }
        }
        ndSachState?.status == true && ndSachState?.data != null -> {
            noiDungSach = ndSachState!!.data!!
        }
        ndSachState?.status == false -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ndSachState!!.message,
                    fontSize = 16.sp
                )
            }
        }
        ndSachState != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ndSachState!!.message,
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    var expanded by remember { mutableStateOf(false) }

    var selectedChuong by remember(noiDungSach) {
        mutableStateOf(noiDungSach.firstOrNull() ?: ChiTietNoiDungSach("", "", "", ""))
    }

    val shortTitle = if (tenSach.length > 15)
        tenSach.take(15) + "..."
    else
        tenSach

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Text(
                        text = shortTitle,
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
        Column (modifier = Modifier.fillMaxWidth().padding(8.dp).padding(paddingValues)){
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp).padding(paddingValues),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.weight(1f) // Cho Box chiếm hết không gian còn lại
                ) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(), // Cho Button chiếm hết chiều rộng của Box
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween, // Đẩy Text và Icon ra 2 phía
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                selectedChuong.ten_chuong,
                                color = Color.Black
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Expand",
                                tint = Color.Black
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        noiDungSach.forEach { chuong ->
                            DropdownMenuItem(
                                onClick = {
                                    selectedChuong = chuong
                                    expanded = false
                                }
                            ) {
                                Text(
                                    chuong.ten_chuong,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
            LazyColumn (
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp).navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        selectedChuong.noi_dung,
                        color = Color.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

