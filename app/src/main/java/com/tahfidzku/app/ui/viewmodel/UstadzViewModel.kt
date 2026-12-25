package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.CreateUstadzRequest
import com.tahfidzku.app.data.model.CsvUstadzItem
import com.tahfidzku.app.data.model.UpdateUstadzRequest
import com.tahfidzku.app.data.model.Ustadz
import com.tahfidzku.app.data.repository.UstadzRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UstadzListUiState {
    object Loading : UstadzListUiState
    data class Success(val list: List<Ustadz>) : UstadzListUiState
    data class Error(val message: String) : UstadzListUiState
}

class UstadzViewModel(private val repository: UstadzRepository) : ViewModel() {

    private val _listState = MutableStateFlow<UstadzListUiState>(UstadzListUiState.Loading)
    val listState: StateFlow<UstadzListUiState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val formState: StateFlow<FormActionUiState> = _formState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadUstadz()
    }

    fun loadUstadz() {
        viewModelScope.launch {
            _listState.value = UstadzListUiState.Loading
            val result = repository.getUstadzList(_searchQuery.value.ifBlank { null })
            result.onSuccess {
                _listState.value = UstadzListUiState.Success(it)
            }.onFailure {
                _listState.value = UstadzListUiState.Error(it.message ?: "Gagal memuat ustadz")
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadUstadz()
        }
    }

    fun createUstadz(request: CreateUstadzRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.createUstadz(request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Ustadz ${it.namaLengkap} berhasil ditambahkan")
                loadUstadz()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menambahkan ustadz")
            }
        }
    }

    fun updateUstadz(id: Int, request: UpdateUstadzRequest) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.updateUstadz(id, request)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Data ustadz berhasil diperbarui")
                loadUstadz()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal memperbarui ustadz")
            }
        }
    }

    fun deleteUstadz(id: Int) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.deleteUstadz(id)
            result.onSuccess {
                _formState.value = FormActionUiState.Success("Ustadz berhasil dihapus")
                loadUstadz()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal menghapus ustadz")
            }
        }
    }

    fun importCsv(items: List<CsvUstadzItem>) {
        viewModelScope.launch {
            _formState.value = FormActionUiState.Loading
            val result = repository.importCsvUstadz(items)
            result.onSuccess { msg ->
                _formState.value = FormActionUiState.Success(msg)
                loadUstadz()
            }.onFailure {
                _formState.value = FormActionUiState.Error(it.message ?: "Gagal mengimpor CSV ustadz")
            }
        }
    }

    fun resetFormState() {
        _formState.value = FormActionUiState.Idle
    }
}
