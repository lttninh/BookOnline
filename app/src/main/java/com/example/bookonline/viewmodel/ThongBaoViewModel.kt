package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.DSThongBaoResponse
import com.example.bookonline.models.ThongBao
import com.example.bookonline.models.ThongBaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ThongBaoViewModel(private val repository: ThongBaoRepository) : ViewModel() {

    private val _dsThongBaotate = MutableStateFlow<DSThongBaoResponse<List<ThongBao>>?>(null)
    val dsThongBaoState: StateFlow<DSThongBaoResponse<List<ThongBao>>?> = _dsThongBaotate

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getThongBao(maNguoiDung: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getThongBao(maNguoiDung)
            _dsThongBaotate.value = response
            _isLoading.value = false
        }
    }
}

class ThongBaoViewModelFactory(
    private val repository: ThongBaoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThongBaoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThongBaoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}