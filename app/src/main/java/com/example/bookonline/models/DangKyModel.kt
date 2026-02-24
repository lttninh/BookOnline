package com.example.bookonline.models

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class DangKyRequest(
    val ho_ten: String,
    val email: String,
    val mat_khau: String,
    val mat_khau_confirmation: String
)

@Serializable
data class DangKyResponse(
    val status: Boolean,
    val message: String
)


class DangKyRepository(private val client: HttpClient = KtorClient.httpClient) {

    suspend fun dangKyTaiKhoan(hoTen: String, email: String, matKhau: String, matKhauConfirmation: String): Result<DangKyResponse> {
        return withContext(Dispatchers.IO) {

            try {
                val request = DangKyRequest(hoTen, email, matKhau, matKhauConfirmation)
                val response: HttpResponse = client.post("${KtorClient.getBaseUrl()}dangky") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
                if (response.status.isSuccess()) {
                    val body: DangKyResponse = response.body()
                    if (body.status) {
                        Result.success(body)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                }
                else if (response.status.value == 422) {
                    val errorBody: ErrorResponse = response.body()
                    Result.failure(Exception(errorBody.message))
                }
                else {
                    Result.failure(Exception("Lỗi server: ${response.status.value} - ${response.status.description}"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Gửi yêu cầu thất bại: ${e.message ?: "Lỗi không xác định"}"))
            }
        }
    }

}