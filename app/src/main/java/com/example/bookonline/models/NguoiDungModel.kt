package com.example.bookonline.models

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


@Serializable
data class NguoiDung(
    val ma_nguoi_dung: String,
    val hinh_anh: String?,
    val ho_ten: String,
    val email: String
)


@Serializable
data class DataRespone<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)

class ThongTinNGuoiDungRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getThongTinNguoiDung(maNguoiDung: String): DataRespone<NguoiDung> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}nguoidung/$maNguoiDung")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext DataRespone(false, "Không có dữ liệu trả về", null)
                    }

                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString(DataRespone.serializer(NguoiDung.serializer()), jsonText)
                } else {
                    DataRespone(false, "Lỗi kết nối: ${response.status.value}", null)
                }
            } catch (e: Exception) {
                DataRespone(false, "Đã xảy ra lỗi: ${e.message}", null)
            }
        }
    }
}