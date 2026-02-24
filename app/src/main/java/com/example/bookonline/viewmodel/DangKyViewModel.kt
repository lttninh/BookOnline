package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.DangKyRepository
import com.example.bookonline.models.DangKyResponse
import com.example.bookonline.models.DangNhapRepository
import com.example.bookonline.models.KtorClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch


class DangKyViewModel(private val repository: DangKyRepository) : ViewModel() {

    private val _guiDKResult = MutableStateFlow<DangKyUiState?>(null)
    val guiDKResult: StateFlow<DangKyUiState?> = _guiDKResult

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    sealed class DangKyUiState {
        object Loading : DangKyUiState()
        data class Success(val response: DangKyResponse) : DangKyUiState()
        data class Error(val message: String) : DangKyUiState()
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
    }

    fun guiDangKy(hoTen: String, email: String, matKhau: String, matKhauConfirmation: String){
        viewModelScope.launch {
            _guiDKResult.value = DangKyUiState.Loading

            val result = repository.dangKyTaiKhoan(hoTen, email, matKhau, matKhauConfirmation)

            if (result.isSuccess) {
                val body = result.getOrNull()
                _guiDKResult.value = DangKyUiState.Success(body!!)
                _uiEvent.emit(UiEvent.ShowToast(body.message))
            } else {
                val error = result.exceptionOrNull()?.message ?: "Lỗi không xác định"
                _guiDKResult.value = DangKyUiState.Error(error)
                _uiEvent.emit(UiEvent.ShowToast(error))
            }
        }
    }
}

class DangKyViewModellFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DangKyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DangKyViewModel(DangKyRepository(KtorClient.httpClient)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}