package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.DataRespone
import com.example.bookonline.models.NguoiDung
import com.example.bookonline.models.ThongTinNGuoiDungRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ThongTinNguoiDungViewModel(private val repository: ThongTinNGuoiDungRepository) : ViewModel() {

    private val _nguoiDungState = MutableStateFlow<DataRespone<NguoiDung>?>(null)
    val nguoiDungState: StateFlow<DataRespone<NguoiDung>?> = _nguoiDungState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getNguoiDung(maNguoiDung: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getThongTinNguoiDung(maNguoiDung)
            _nguoiDungState.value = response
            _isLoading.value = false
        }
    }

}

class ThongTinNguoiDungViewModelFactory(
    private val repository: ThongTinNGuoiDungRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThongTinNguoiDungViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThongTinNguoiDungViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}