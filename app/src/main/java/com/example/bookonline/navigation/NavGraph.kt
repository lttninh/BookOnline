package com.example.bookonline.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.bookonline.datastore.UserStore
import com.example.bookonline.navigation.Screen.DangKyScreen
import com.example.bookonline.views.ChiTietSachScreen
import com.example.bookonline.views.DangKyDocSachScreen
import com.example.bookonline.views.DangKyScreen
import com.example.bookonline.views.DangNhapScreen
import com.example.bookonline.views.DocSachScreen
import com.example.bookonline.views.LoadingScreen
import com.example.bookonline.views.LayoutScreen
import com.example.bookonline.views.SachCuaToiScreen
import com.example.bookonline.views.SearchScreen
import com.example.bookonline.views.TaiKhoanScreen
import com.example.bookonline.views.ThongBaoScreen
import com.example.bookonline.views.ThongTinTheScreen
import com.example.bookonline.views.TrangChuScreen
import java.net.URLDecoder

sealed class Screen (val route: String) {
    data object LoadingScreen: Screen("loading_screen")
    data object LayoutScreen: Screen("layout_screen")
    data object SachCuaToiScreen: Screen("sach_cua_toi_screen")
    data object ThongBaoScreen: Screen("thong_bao_screen")
    data object TaiKhoanScreen: Screen("tai_khoan_screen")
    data object TrangChuScreen: Screen("trang_chu_screen")
    data object DangNhapScreen: Screen("dang_nhap_screen")
    data object DangKyScreen: Screen("dang_ky_screen")
    data object DangKyDocSachScreen: Screen("dang_ky_doc_sach_screen")
    data object ChiTietSachScreen: Screen("chi_tiet_sach_screen")
    data object DocSachScreen: Screen("doc_sach_screen")
    data object ThongTinTheScreen: Screen("thong_tin_the_screen")
    data object SearchScreen: Screen("search_screen")
}

@Composable
fun NavGraph (navHostController: NavHostController){

    val context = LocalContext.current
    val store = UserStore(context)
    val tokenText = store.getAccessToken.collectAsState(initial = "")

    NavHost(
        navHostController, Screen.LoadingScreen.route
    ) {
        composable(Screen.LoadingScreen.route) {
            LoadingScreen(navHostController)
        }
        composable(Screen.LayoutScreen.route  + "/{maNguoiDung}",
            arguments = listOf(
                navArgument("maNguoiDung"){
                    nullable = true
                    defaultValue = "000"
                }
            )
        ) {backStackEntry ->
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")
            val user = store.getUser().collectAsState(initial = null)

            val maNguoiDungFinal = when {
                maNguoiDung != null && maNguoiDung != "000" -> maNguoiDung
                user.value != null -> user.value!!.maNguoiDung
                else -> "000"
            }

            LayoutScreen(
                navHostController = navHostController,
                maNguoiDung = maNguoiDungFinal
            )
        }
        composable(Screen.TrangChuScreen.route) {
            TrangChuScreen(navHostController)
        }
        composable(Screen.SachCuaToiScreen.route) {
            SachCuaToiScreen(navHostController)
        }
        composable(Screen.ThongBaoScreen.route) {
            ThongBaoScreen(navHostController)
        }
        composable(Screen.TaiKhoanScreen.route) {
            TaiKhoanScreen(navHostController)
        }

        composable(Screen.DangNhapScreen.route) {
            DangNhapScreen(navHostController)
        }
        composable(Screen.DangKyScreen.route) {
            DangKyScreen(navHostController)
        }
        composable(Screen.DangKyDocSachScreen.route + "/{maSach}/{maNguoiDung}",
            arguments = listOf(
                navArgument("maSach"){nullable = true},
                navArgument("maNguoiDung"){nullable = true}
            )
        ) {backStackEntry ->
            var maSach = backStackEntry.arguments?.getString("maSach")
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")
            if (maSach != null && maNguoiDung != null) {
                DangKyDocSachScreen(navHostController, maSach, maNguoiDung)
            }
        }
        composable(Screen.ChiTietSachScreen.route + "/{maSach}/{maNguoiDung}",
            arguments = listOf(
                navArgument("maSach"){nullable = true},
                navArgument("maNguoiDung"){nullable = true}
            )
        ){backStackEntry ->
            var maSach = backStackEntry.arguments?.getString("maSach")
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")

            if (maSach != null && maNguoiDung != null) {
                ChiTietSachScreen(navHostController, maSach, maNguoiDung)
            }
        }
        composable(Screen.DocSachScreen.route + "/{tenSach}/{maNguoiDung}/{maSach}",
            arguments = listOf(
                navArgument("tenSach"){nullable = true},
                navArgument("maNguoiDung"){nullable = true},
                navArgument("maSach"){nullable = true}
            )
        ) { backStackEntry ->
            var tenSach = backStackEntry.arguments?.getString("tenSach")
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")
            var maSach = backStackEntry.arguments?.getString("maSach")
            if (tenSach != null && maNguoiDung != null && maSach != null) {
                DocSachScreen(navHostController, tenSach, maNguoiDung, maSach)
            }
        }
        composable(Screen.ThongTinTheScreen.route + "/{selectedMethod}/{maNguoiDung}/{maSach}/{maGiaTien}/{maThe}",
            arguments = listOf(
                navArgument("selectedMethod"){nullable = true},
                navArgument("maNguoiDung"){nullable = true},
                navArgument("maSach"){nullable = true},
                navArgument("maGiaTien"){nullable = true},
                navArgument("maThe"){nullable = true}
            )
        ) {
            backStackEntry ->
            var selectedMethod = backStackEntry.arguments?.getString("selectedMethod")
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")
            var maSach = backStackEntry.arguments?.getString("maSach")
            var maGiaTien = backStackEntry.arguments?.getString("maGiaTien")
            var maThe = backStackEntry.arguments?.getString("maThe")
            if (selectedMethod != null && maNguoiDung != null && maSach != null && maGiaTien != null && maThe != null) {
                ThongTinTheScreen(navHostController, selectedMethod, maNguoiDung, maSach, maGiaTien, maThe)
            }
        }
        composable(Screen.SearchScreen.route + "/{maNguoiDung}",
            arguments = listOf(
                navArgument("maNguoiDung"){
                    nullable = true
                    defaultValue = "000"
                }
            )
        ) {
            backStackEntry ->
            var maNguoiDung = backStackEntry.arguments?.getString("maNguoiDung")
            if (maNguoiDung != null) {
                SearchScreen(navHostController, maNguoiDung)
            }
        }
    }
}