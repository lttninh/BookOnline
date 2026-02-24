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
data class GiaThue(
    val ma_gia: String,
    val ma_sach: String,
    val goi_thue: String,
    val so_tien: Int
)


class GiaThueSachRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getGiaThueSach(maSach: String): DataRespone<List<GiaThue>> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}giathue/$maSach")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext DataRespone(false, "Không có dữ liệu trả về", emptyList())
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<DataRespone<List<GiaThue>>>(jsonText)
                }
                else {
                    DataRespone(false, "Lỗi kết nối: ${response.status.value}", emptyList())
                }
            }catch (e: Exception) {
                Log.e("DanhSachSachRepository", "Lỗi: ${e.message}", e)
                DataRespone(false, "Đã xảy ra lỗi: ${e.message}", emptyList())
            }
        }
    }
}