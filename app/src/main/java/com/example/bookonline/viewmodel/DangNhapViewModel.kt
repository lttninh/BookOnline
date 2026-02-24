package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.DangNhapRepository
import com.example.bookonline.models.KtorClient
import com.example.bookonline.models.NguoiDungResponse
import com.example.bookonline.models.ThongTinNguoiDung
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class DangNhapViewModel(private val repository: DangNhapRepository) : ViewModel() {

    private val _dangNhapResult = MutableStateFlow<DangNhapUiState?>(null)
    val dangNhapResult: StateFlow<DangNhapUiState?> = _dangNhapResult

    sealed class DangNhapUiState {
        object Loading : DangNhapUiState()
        data class Success(val response: NguoiDungResponse<ThongTinNguoiDung>) : DangNhapUiState()
        data class Error(val message: String) : DangNhapUiState()
    }

    fun dangNhap(email: String, matKhau: String) {
        viewModelScope.launch {
            _dangNhapResult.value = DangNhapUiState.Loading

            val result = repository.dangNhap(email, matKhau)

            if (result.isSuccess) {
                val body = result.getOrNull()
                _dangNhapResult.value = DangNhapUiState.Success(body!!)
            } else {
                val error = result.exceptionOrNull()?.message ?: "Lỗi không xác định"
                _dangNhapResult.value = DangNhapUiState.Error(error)
            }
        }
    }
}

class DangNhapViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DangNhapViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DangNhapViewModel(DangNhapRepository(KtorClient.httpClient)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}