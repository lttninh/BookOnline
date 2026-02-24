package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.RadioButton
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.bookonline.R
import com.example.bookonline.models.GiaThueSachRepository
import com.example.bookonline.models.ThongTinSachRepository
import com.example.bookonline.navigation.Screen
import com.example.bookonline.viewmodel.GiaThueSachViewModel
import com.example.bookonline.viewmodel.GiaThueSachViewModelFactory
import com.example.bookonline.viewmodel.ThongTinSachViewModel
import com.example.bookonline.viewmodel.ThongTinSachViewModelFactory
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DangKyDocSachScreen(
    navHostController: NavHostController,
    maSach: String,
    maNguoiDung: String,
    viewModel: ThongTinSachViewModel  = viewModel(
        factory = ThongTinSachViewModelFactory (repository = ThongTinSachRepository())
    ),
    viewModelGT: GiaThueSachViewModel  = viewModel(
        factory = GiaThueSachViewModelFactory (repository = GiaThueSachRepository())
    )
){
    val ttSachState by viewModel.ttSachState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getThongTinSach(maSach)
    }

    val gtSachState by viewModelGT.dsGTState.collectAsState()
    val gtisLoading by viewModelGT.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModelGT.getGiaThueSach(maSach)
    }

    var selectedOption by remember { mutableStateOf("1 ngày") }

    // State for the price (giaTien)
    var giaTien by remember { mutableStateOf<Int?>(null) }
    var maGiaTien by remember { mutableStateOf("") }

    // Set initial price and maGiaTien when data is loaded
    LaunchedEffect(gtSachState) {
        if (gtSachState?.status == true && !gtSachState?.data.isNullOrEmpty()) {
            giaTien = gtSachState!!.data!![0].so_tien
            maGiaTien = gtSachState!!.data!![0].ma_gia
        }
    }

    val gtformatter = DecimalFormat("#,###")
    var formattedGiaTien = giaTien?.let { gtformatter.format(it) } ?: "..."
    var selectedMethod by remember { mutableStateOf("Ví điện tử") }

    // --- Bắt đầu phần chỉnh sửa ---
    // Ngày thuê là ngày lập hóa đơn (hiện tại)
    val ngayThue = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val ngayThueFormatted = ngayThue.format(formatter)


    // Tính ngày hết hạn dựa vào gói thuê
    val ngayHetHan = remember(selectedOption) {
        val pattern = Pattern.compile("(\\d+)") // Tìm số trong chuỗi
        val matcher = pattern.matcher(selectedOption)
        val number = if (matcher.find()) matcher.group(1).toLong() else 1L

        when {
            "ngày" in selectedOption -> ngayThue.plusDays(number)
            "tháng" in selectedOption -> ngayThue.plusMonths(number)
            "năm" in selectedOption -> ngayThue.plusYears(number)
            else -> ngayThue.plusDays(1) // Mặc định nếu không khớp
        }
    }
    val ngayHetHanFormatted = ngayHetHan.format(formatter)
    // --- Kết thúc phần chỉnh sửa ---

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Text(
                        text = "Đăng ký đọc sách",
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
            ButtonBar(navHostController, "Thanh toán", selectedMethod, maNguoiDung, maSach, maGiaTien, "T01")
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp).padding(paddingValues)
        ) {
            item {
                Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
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
                            Row(modifier = Modifier.padding(16.dp)) {
                                AsyncImage(
                                    model = ttSachState!!.data!!.anh_bia,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(100.dp, 150.dp),
                                    contentScale = ContentScale.Crop
                                )

                                Column (
                                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp)
                                ){
                                    Text(
                                        text = ttSachState!!.data!!.ten_sach,
                                        color = Color(0xFF0A2E1F),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = ttSachState!!.data!!.tac_gia,
                                        color = Color(0xFF0A2E1F),
                                        fontSize = 12.sp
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
                Spacer(modifier = Modifier.height(16.dp))

                Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Thời gian đăng ký đọc:",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))

                        when {
                            gtisLoading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color(0xFF00FF00))
                                }
                            }
                            gtSachState?.status == true && gtSachState?.data != null -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    gtSachState!!.data!!.forEach { option ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable {
                                                selectedOption = option.goi_thue
                                                giaTien = option.so_tien
                                                maGiaTien = option.ma_gia
                                            }
                                        ) {
                                            RadioButton(
                                                selected = (option.goi_thue == selectedOption),
                                                onClick = {
                                                    selectedOption = option.goi_thue
                                                    giaTien = option.so_tien
                                                    maGiaTien = option.ma_gia
                                                }
                                            )
                                            Text(option.goi_thue)
                                        }
                                    }
                                }
                            }
                            gtSachState != null -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gtSachState!!.message,
                                        color = Color.Red,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Card 2: Phương thức thanh toán
                Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Phương thức thanh toán",
                            fontWeight = FontWeight.Bold
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        PaymentOption(
                            imageUrl = "https://vinadesign.vn/uploads/thumbnails/800/2023/05/vnpay-logo-vinadesign-25-12-59-16.jpg", // logo bạn thêm trong drawable
                            text = "Ví điện tử",
                            isSelected = selectedMethod == "Ví điện tử",
                            onClick = {
                                selectedMethod = "Ví điện tử"
                                navHostController.navigate(Screen.ThongTinTheScreen.route + "/${selectedMethod}/${maNguoiDung}/${maSach}/${maGiaTien}/T01")
                            }
                        )
                        PaymentOption(
                            imageUrl = "https://static.vecteezy.com/system/resources/previews/006/609/869/non_2x/credit-cards-flat-icon-of-atm-card-vector.jpg",
                            text = "Thẻ ATM và tài khoản ngân hàng",
                            isSelected = selectedMethod == "ATM",
                            onClick = {
                                selectedMethod = "ATM"
                                navHostController.navigate(Screen.ThongTinTheScreen.route + "/${selectedMethod}/${maNguoiDung}/${maSach}/${maGiaTien}/T02")
                            }
                        )
                        PaymentOption(
                            imageUrl = "https://st2.depositphotos.com/1102480/10686/i/450/depositphotos_106860552-stock-photo-collection-of-popular-payment-system.jpg",
                            text = "Thanh toán thẻ quốc tế",
                            isSelected = selectedMethod == "Thẻ quốc tế",
                            onClick = {
                                selectedMethod = "Thanh toán Thẻ quốc tế"
                                navHostController.navigate(Screen.ThongTinTheScreen.route + "/${selectedMethod}/${maNguoiDung}/${maSach}/${maGiaTien}/T03")
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Chi tiết thanh toán",
                            fontWeight = FontWeight.Bold
                        )
                        Row (
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Ngày đăng ký", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                            Text(text = ngayThueFormatted, color = Color(0xFF0A2E1F), fontSize = 16.sp)
                        }
                        Row (
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Hết hạn trước ngày", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                            Text(text = ngayHetHanFormatted, color = Color(0xFF0A2E1F), fontSize = 16.sp)
                        }
                        Row (
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Phí đọc", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                            Text(text = "$formattedGiaTien VNĐ", color = Color(0xFFFB3033), fontSize = 16.sp)
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Row (
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Tổng thanh toán: ", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                            Text(text = "$formattedGiaTien VNĐ", color = Color(0xFF0A2E1F), fontSize = 16.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}


@Composable
fun PaymentOption(imageUrl: String, text: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .size(40.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 16.sp)
    }
}

@Composable
fun ButtonBar(
    navHostController: NavHostController,
    text: String,
    selectedMethod: String,
    maNguoiDung: String,
    maSach: String,
    maGiaTien: String,
    maThe: String
){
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
                navHostController.navigate(Screen.ThongTinTheScreen.route + "/${selectedMethod}/${maNguoiDung}/${maSach}/${maGiaTien}/${maThe}")
            },
            colors = buttonColors(backgroundColor = Color(0xFF89FC89)),
            modifier = Modifier.weight(1f),
            shape = RectangleShape,
            elevation = null
        ) {
            Text(text = text, color = Color(0xFF004D40), modifier = Modifier.padding(4.dp))
        }
    }
}
