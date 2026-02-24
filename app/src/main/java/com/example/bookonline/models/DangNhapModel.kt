package com.example.bookonline.models

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class ThongTinNguoiDung(
    val ma_nguoi_dung: String,
    val ho_ten: String,
    val email: String,
    val hinh_anh: String?
)

@Serializable
data class NguoiDungResponse<T>(
    val status: Boolean,
    val message: String,
    val token: String,
    val user: T?
)

@Serializable
data class DangNhapRequest(
    val email: String,
    val mat_khau: String
)

class DangNhapRepository(private val client: HttpClient = KtorClient.httpClient) {

    suspend fun dangNhap(email: String, matKhau: String): Result<NguoiDungResponse<ThongTinNguoiDung>> {
        return withContext(Dispatchers.IO) {

            try {
                val request = DangNhapRequest(email, matKhau)
                val response: HttpResponse = client.post("${KtorClient.getBaseUrl()}dangnhap") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
                if (response.status.isSuccess()) {
                    val body: NguoiDungResponse<ThongTinNguoiDung> = response.body()
                    if (body.status) {
                        Result.success(body)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                }
                else if(response.status.value == 401){
                    val errorBody: ErrorResponse = response.body()
                    Result.failure(Exception(errorBody.message))
                }
                else {
                    Result.failure(Exception("Lỗi server: ${response.status.value} - ${response.status.description}"))
                }
            }catch (e: Exception) {
                Result.failure(Exception("Đăng nhập thất bại: ${e.message ?: "Lỗi không xác định"}"))
            }
        }
    }

}