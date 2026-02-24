package com.example.bookonline.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.bookonline.R
import com.example.bookonline.datastore.UserStore
import com.example.bookonline.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(
    navHostController: NavHostController
){
    val context = LocalContext.current
    val store = UserStore(context)
    val user = store.getUser().collectAsState(initial = null)

    LaunchedEffect(Unit) {
        delay(3000)
        val maNguoiDung = when {
            user.value != null && user.value!!.maNguoiDung != "000" -> user.value!!.maNguoiDung
            else -> "000"
        }
        navHostController.navigate(route = Screen.LayoutScreen.route + "/$maNguoiDung") {
            popUpTo(Screen.LoadingScreen.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFD6FCD6)).padding(bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.logoloading),
            contentDescription = "Ảnh logo",
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Rent. Read. Repeat.",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF004D40),
                fontSize = 30.sp
            ),
            modifier = Modifier.padding(bottom = 60.dp)
        )
    }
}
