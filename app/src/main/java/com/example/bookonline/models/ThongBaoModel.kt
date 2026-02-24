package com.example.bookonline.models

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ThongBao(
    val ma_thong_bao: String,
    val ma_nguoi_dung: String,
    val ma_hoa_don: String,
    val ma_sach: String,
    val tieu_de: String,
    val noi_dung: String
)

@Serializable
data class DSThongBaoResponse<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)


class ThongBaoRepository(private val client: HttpClient = KtorClient.httpClient) {
    suspend fun getThongBao(maNguoiDung: String): DSThongBaoResponse<List<ThongBao>> {
        return withContext(Dispatchers.IO) {
            try {
                val response: HttpResponse = client.get("${KtorClient.getBaseUrl()}thongbaosach/$maNguoiDung")

                if (response.status.isSuccess()) {
                    val jsonText = response.bodyAsText()
                    if (jsonText.isEmpty()) {
                        return@withContext DSThongBaoResponse(false, "Không có dữ liệu trả về", emptyList())
                    }
                    val json = Json { ignoreUnknownKeys = true }
                    json.decodeFromString<DSThongBaoResponse<List<ThongBao>>>(jsonText)
                }
                else if(response.status.value == 404){
                    val errorBody: ErrorResponse = response.body()
                    DSThongBaoResponse(false, errorBody.message, emptyList())
                }
                else {
                    DSThongBaoResponse(false, "Lỗi kết nối: ${response.status.value}", emptyList())
                }
            }catch (e: Exception) {
                Log.e("Thong Bao Repository", "Lỗi: ${e.message}", e)
                DSThongBaoResponse(false, "Đã xảy ra lỗi: ${e.message}", emptyList())
            }
        }
    }
}