package com.example.bookonline.models

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
data class Sach(
    val ma_sach: String,
    val ten_sach: String,
    val anh_bia: String,
    val the_loai: String,
    val tac_gia: String,
    val nha_xuat_ban: String,
    val nam_san_xuat: Int?,
    val mo_ta: String,
    val trang_thai: Int
)

@Serializable
data class ChiTietNoiDungSach(
    val ma_chi_tiet_sach: String,
    val ma_sach: String,
    val ten_chuong: String,
    val noi_dung: String
)

@Serializable
data class DSSachResponse<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)

@Serializable
data class ThongTinSachRespone<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)

@Serializable
data class ErrorResponse(
    val status: Boolean,
    val message: String
)

@Serializable
data class SachDangThueRespone<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)


class DanhSachSachRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getDanhSachSach(): DSSachResponse<List<Sach>> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}sach")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext DSSachResponse(false, "Không có dữ liệu trả về", emptyList())
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<DSSachResponse<List<Sach>>>(jsonText)
                }
                else {
                    DSSachResponse(false, "Lỗi kết nối: ${response.status.value}", emptyList())
                }
            }catch (e: Exception) {
                Log.e("DanhSachSachRepository", "Lỗi: ${e.message}", e)
                DSSachResponse(false, "Đã xảy ra lỗi: ${e.message}", emptyList())
            }
        }
    }
}


class ThongTinSachRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getThongTinSach(maSach: String): ThongTinSachRespone<Sach> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}sach/$maSach")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext ThongTinSachRespone(false, "Không có dữ liệu trả về", null)
                    }

                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString(ThongTinSachRespone.serializer(Sach.serializer()), jsonText)
                } else {
                    ThongTinSachRespone(false, "Lỗi kết nối: ${response.status.value}", null)
                }
            } catch (e: Exception) {
                Log.e("ThongTinGiangVienRepo", "Lỗi: ${e.message}", e)
                ThongTinSachRespone(false, "Đã xảy ra lỗi: ${e.message}", null)
            }
        }
    }
}

class SachDangThueRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getDanhSachSachDangThue(maNguoiDung: String): SachDangThueRespone<List<Sach>> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}thongbaohethan/$maNguoiDung")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext SachDangThueRespone(false, "Không có dữ liệu trả về", emptyList())
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<SachDangThueRespone<List<Sach>>>(jsonText)
                }
                else if(response.status.value == 404){
                    val errorBody: ErrorResponse = response.body()
                    SachDangThueRespone(false, errorBody.message, emptyList())
                }
                else {
                    SachDangThueRespone(false, "Lỗi kết nối: ${response.status.value}", emptyList())
                }
            }catch (e: Exception) {
                Log.e("DanhSachSachRepository", "Lỗi: ${e.message}", e)
                SachDangThueRespone(false, "Đã xảy ra lỗi: ${e.message}", emptyList())
            }
        }
    }
}

class TimKiemSachRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getDanhSachSachTK(query: String): DSSachResponse<List<Sach>> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "${KtorClient.getBaseUrl()}timkiemsach"
                val response: HttpResponse = client.get(url) {
                    parameter("query", query)
                }

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext DSSachResponse(false, "Không có dữ liệu trả về", emptyList())
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<DSSachResponse<List<Sach>>>(jsonText)
                }
                else {
                    DSSachResponse(false, "Lỗi kết nối: ${response.status.value}", emptyList())
                }
            } catch (e: Exception) {
                Log.e("TimKiemRepository", "Lỗi: ${e.message}", e)
                DSSachResponse(false, "Đã xảy ra lỗi: ${e.message}", emptyList())
            }
        }
    }
}

class NoiDungSachRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getNoiDungSachDangThue(maNguoiDung: String, maSach: String): SachDangThueRespone<List<ChiTietNoiDungSach>> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}chitietsach/$maNguoiDung/$maSach")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext SachDangThueRespone(false, "Không có dữ liệu trả về", null)
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<SachDangThueRespone<List<ChiTietNoiDungSach>>>(jsonText)
                }
                else if(response.status.value == 400){
                    val errorBody: ErrorResponse = response.body()
                    SachDangThueRespone(false, errorBody.message, null)
                }
                else {
                    SachDangThueRespone(false, "Lỗi kết nối: ${response.status.value}", null)
                }
            }catch (e: Exception) {
                Log.e("DanhSachSachRepository", "Lỗi: ${e.message}", e)
                SachDangThueRespone(false, "Đã xảy ra lỗi: ${e.message}", null)
            }
        }
    }
}
