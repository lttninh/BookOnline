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
data class HoaDonRequest(
    val ma_nguoi_dung: String,
    val ma_sach: String,
    val ma_gia: String,
    val ma_chi_tiet_the: String
)

@Serializable
data class ChiTietTheRequest(
    val ma_nguoi_dung: String,
    val ma_the: String,
    val so_the: String,
    val ngay_het_han: String,
    val cvc_cvv: String,
    val ho_ten: String
)

@Serializable
data class ChiTietTheResponse(
    val ma_nguoi_dung: String,
    val ma_the: String,
    val so_the: String,
    val ngay_het_han: String,
    val cvc_cvv: String,
    val ho_ten: String,
    val ma_chi_tiet_the: String
)

@Serializable
data class HoaDonResponse(
    val status: Boolean,
    val message: String
)


class HoaDonRepository(private val client: HttpClient = KtorClient.httpClient) {

    suspend fun dangKyHoaDon(maNguoiDung: String, maSach: String, maGia: String, maChiTietThe: String): Result<HoaDonResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = HoaDonRequest(maNguoiDung, maSach, maGia, maChiTietThe)
                val response: HttpResponse = client.post("${KtorClient.getBaseUrl()}hoadonthuesach") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
                if (response.status.isSuccess()) {
                    val body: HoaDonResponse = response.body()
                    if (body.status) {
                        Result.success(body)
                    } else {
                        Result.failure(Exception(body.message))
                    }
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


class ChiTietTheRepository(private val client: HttpClient = KtorClient.httpClient) {

    suspend fun chiTietThe(maNguoiDung: String, maThe: String, soThe: String, ngayHetHan: String, cvcCvv: String, hoTen: String): Result<DataRespone<ChiTietTheResponse>> {
        return withContext(Dispatchers.IO) {

            try {
                val request = ChiTietTheRequest(maNguoiDung, maThe, soThe, ngayHetHan, cvcCvv, hoTen)
                val response: HttpResponse = client.post("${KtorClient.getBaseUrl()}chitietthethanhtoan") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
                if (response.status.isSuccess()) {
                    val body: DataRespone<ChiTietTheResponse> = response.body()
                    if (body.status) {
                        Result.success(body)
                    } else {
                        Result.failure(Exception(body.message))
                    }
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