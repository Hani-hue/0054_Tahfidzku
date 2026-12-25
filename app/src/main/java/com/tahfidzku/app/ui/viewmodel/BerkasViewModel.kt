package com.tahfidzku.app.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.local.FileStorageManager
import com.tahfidzku.app.data.local.LocalReportFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BerkasViewModel(private val fileStorageManager: FileStorageManager) : ViewModel() {

    private val _filesList = MutableStateFlow<List<LocalReportFile>>(emptyList())
    val filesList: StateFlow<List<LocalReportFile>> = _filesList.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadFiles()
    }

    fun setActiveOwner(ownerKey: String) {
        fileStorageManager.activeOwnerKey = ownerKey
        loadFiles(ownerKey)
    }

    fun loadFiles(ownerKey: String? = null) {
        viewModelScope.launch {
            _filesList.value = fileStorageManager.getSavedReportFiles(ownerKey)
        }
    }

    fun openFile(context: Context, filePath: String) {
        val intent = fileStorageManager.openFile(filePath)
        if (intent != null) {
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                _message.value = "Tidak ada aplikasi yang dapat membuka berkas ini"
            }
        } else {
            _message.value = "Berkas tidak ditemukan"
        }
    }

    fun shareFile(context: Context, filePath: String) {
        val intent = fileStorageManager.shareFile(filePath)
        if (intent != null) {
            context.startActivity(intent)
        } else {
            _message.value = "Berkas tidak ditemukan untuk dibagikan"
        }
    }

    fun deleteFile(filePath: String) {
        if (fileStorageManager.deleteFile(filePath)) {
            _message.value = "Berkas berhasil dihapus"
            loadFiles()
        } else {
            _message.value = "Gagal menghapus berkas"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
