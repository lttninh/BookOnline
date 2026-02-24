package com.example.bookonline.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookonline.models.ChiTietNoiDungSach
import com.example.bookonline.models.DSSachResponse
import com.example.bookonline.models.DanhSachSachRepository
import com.example.bookonline.models.NoiDungSachRepository
import com.example.bookonline.models.Sach
import com.example.bookonline.models.SachDangThueRepository
import com.example.bookonline.models.SachDangThueRespone
import com.example.bookonline.models.ThongTinSachRepository
import com.example.bookonline.models.ThongTinSachRespone
import com.example.bookonline.models.TimKiemSachRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class DanhSachSachViewModel(private val repository: DanhSachSachRepository) : ViewModel() {

    private val _dsSachState = MutableStateFlow<DSSachResponse<List<Sach>>?>(null)
    val dsSachState: StateFlow<DSSachResponse<List<Sach>>?> = _dsSachState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getDSSach() {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getDanhSachSach()
            _dsSachState.value = response
            _isLoading.value = false
        }
    }
}

class DanhSachSachViewModelFactory(
    private val repository: DanhSachSachRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DanhSachSachViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DanhSachSachViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class ThongTinSachViewModel(private val repository: ThongTinSachRepository) : ViewModel() {

    private val _ttSachState = MutableStateFlow<ThongTinSachRespone<Sach>?>(null)
    val ttSachState: StateFlow<ThongTinSachRespone<Sach>?> = _ttSachState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getThongTinSach(maSach: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getThongTinSach(maSach)
            _ttSachState.value = response
            _isLoading.value = false
        }
    }

}

class ThongTinSachViewModelFactory(
    private val repository: ThongTinSachRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThongTinSachViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThongTinSachViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TimKiemSachViewModel(private val repository: TimKiemSachRepository) : ViewModel() {

    private val _dsSachState = MutableStateFlow<DSSachResponse<List<Sach>>?>(null)
    val dsSachState: StateFlow<DSSachResponse<List<Sach>>?> = _dsSachState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getDSSachTK(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getDanhSachSachTK(query)
            _dsSachState.value = response
            _isLoading.value = false
        }
    }
}

class TimKiemSachViewModelFactory(
    private val repository: TimKiemSachRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimKiemSachViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimKiemSachViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class DanhSachSachDangThueViewModel(private val repository: SachDangThueRepository) : ViewModel() {

    private val _dsSachState = MutableStateFlow<SachDangThueRespone<List<Sach>>?>(null)
    val dsSachState: StateFlow<SachDangThueRespone<List<Sach>>?> = _dsSachState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getDSSachDangThue(maNguoiDung: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getDanhSachSachDangThue(maNguoiDung)
            _dsSachState.value = response
            _isLoading.value = false
        }
    }
}

class DanhSachSachDangThueViewModelFactory(
    private val repository: SachDangThueRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DanhSachSachDangThueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DanhSachSachDangThueViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


class NoiDungSachViewModel(private val repository: NoiDungSachRepository) : ViewModel() {

    private val _ndSachState = MutableStateFlow<SachDangThueRespone<List<ChiTietNoiDungSach>>?>(null)
    val ndSachState: StateFlow<SachDangThueRespone<List<ChiTietNoiDungSach>>?> = _ndSachState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    fun getnoiDungSach(maNguoiDung: String,maSach: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getNoiDungSachDangThue(maNguoiDung, maSach)
            _ndSachState.value = response
            _isLoading.value = false
        }
    }

}

class NoiDungSachViewModelFactory(
    private val repository: NoiDungSachRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoiDungSachViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoiDungSachViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}