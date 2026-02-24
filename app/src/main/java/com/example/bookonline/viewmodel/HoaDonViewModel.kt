package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.ChiTietTheRepository
import com.example.bookonline.models.ChiTietTheResponse
import com.example.bookonline.models.DangKyRepository
import com.example.bookonline.models.DangKyResponse
import com.example.bookonline.models.DataRespone
import com.example.bookonline.models.HoaDonRepository
import com.example.bookonline.models.HoaDonResponse
import com.example.bookonline.models.KtorClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch


class HoaDonViewModel(private val repository: HoaDonRepository) : ViewModel() {

    private val _guiHDResult = MutableStateFlow<HoaDonUiState?>(null)
    val guiHDResult: StateFlow<HoaDonUiState?> = _guiHDResult

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    sealed class HoaDonUiState {
        object Loading : HoaDonUiState()
        data class Success(val response: HoaDonResponse) : HoaDonUiState()
        data class Error(val message: String) : HoaDonUiState()
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
    }

    fun dangKyHoaDon(maNguoiDung: String, maSach: String, maGia: String, maChiTietThe: String){
        viewModelScope.launch {
            _guiHDResult.value = HoaDonUiState.Loading

            val result = repository.dangKyHoaDon(maNguoiDung, maSach, maGia, maChiTietThe)

            if (result.isSuccess) {
                val body = result.getOrNull()
                _guiHDResult.value = HoaDonUiState.Success(body!!)
                _uiEvent.emit(UiEvent.ShowToast(body.message))
            } else {
                val error = result.exceptionOrNull()?.message ?: "Lỗi không xác định"
                _guiHDResult.value = HoaDonUiState.Error(error)
                _uiEvent.emit(UiEvent.ShowToast(error))
            }
        }
    }
}

class HoaDonViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HoaDonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HoaDonViewModel(HoaDonRepository(KtorClient.httpClient)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


class ThanhToanViewModel(private val repository: ChiTietTheRepository) : ViewModel() {

    private val _ttResult = MutableStateFlow<ThanhToanUiState?>(null)
    val ttResult: StateFlow<ThanhToanUiState?> = _ttResult

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    sealed class ThanhToanUiState {
        object Loading : ThanhToanUiState()
        data class Success(val response: DataRespone<ChiTietTheResponse>) : ThanhToanUiState()
        data class Error(val message: String) : ThanhToanUiState()
    }

    sealed class UiEvent {
        data class ShowToast(val message: String) : UiEvent()
    }

    fun thanhToanHoaDon(maNguoiDung: String, maThe: String, soThe: String, ngayHetHan: String, cvcCvv: String, hoTen: String){
        viewModelScope.launch {
            _ttResult.value = ThanhToanUiState.Loading

            val result = repository.chiTietThe(maNguoiDung, maThe, soThe, ngayHetHan, cvcCvv, hoTen)

            if (result.isSuccess) {
                val body = result.getOrNull()
                _ttResult.value = ThanhToanUiState.Success(body!!)
                _uiEvent.emit(UiEvent.ShowToast(body.message))
            } else {
                val error = result.exceptionOrNull()?.message ?: "Lỗi không xác định"
                _ttResult.value = ThanhToanUiState.Error(error)
                _uiEvent.emit(UiEvent.ShowToast(error))
            }
        }
    }
}

class ThanhToanViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThanhToanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThanhToanViewModel(ChiTietTheRepository(KtorClient.httpClient)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}