package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.DataRespone
import com.example.bookonline.models.GiaThue
import com.example.bookonline.models.GiaThueSachRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GiaThueSachViewModel(private val repository: GiaThueSachRepository) : ViewModel() {

    private val _dsGTState = MutableStateFlow<DataRespone<List<GiaThue>>?>(null)
    val dsGTState: StateFlow<DataRespone<List<GiaThue>>?> = _dsGTState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getGiaThueSach(maSach: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getGiaThueSach(maSach)
            _dsGTState.value = response
            _isLoading.value = false
        }
    }
}

class GiaThueSachViewModelFactory(
    private val repository: GiaThueSachRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GiaThueSachViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GiaThueSachViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}