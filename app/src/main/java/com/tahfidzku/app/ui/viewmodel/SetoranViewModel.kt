package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.repository.SetoranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface SetoranListUiState {
    object Loading : SetoranListUiState
    data class Success(val list: List<Setoran>) : SetoranListUiState
    data class Error(val message: String) : SetoranListUiState
}

data class InputSetoranFormState(
    val santriId: Int = 0,
    val tanggal: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val jenis: String = "ZIYADAH", // ZIYADAH, SABQI, MANZIL
    val surahAwal: Int = 78,
    val ayatAwal: Int = 1,
    val surahAkhir: Int = 78,
    val ayatAkhir: Int = 10,
    val nilaiKelancaran: Int = 0,
    val nilaiTajwid: Int = 0,
    val nilaiMakhraj: Int = 0,
    val jumlahKesalahan: Int = 0,
    val catatan: String = "",
    val errorAyat: String? = null
) {
    val nilaiRataRata: Float
        get() = Math.round(((nilaiKelancaran + nilaiTajwid + nilaiMakhraj) / 3f) * 10f) / 10f

    val predikat: String
        get() = when {
            nilaiRataRata >= 90 -> "Mumtaz"
            nilaiRataRata >= 80 -> "Jayyid Jiddan"
            nilaiRataRata >= 70 -> "Jayyid"
            nilaiRataRata >= 60 -> "Maqbul"
            else -> "Perlu Diulang"
        }

    val statusOtomatis: String
        get() = if (nilaiRataRata >= 60) "LULUS" else "ULANG"
}

class SetoranViewModel(private val repository: SetoranRepository) : ViewModel() {

    private val _listState = MutableStateFlow<SetoranListUiState>(SetoranListUiState.Loading)
    val listState: StateFlow<SetoranListUiState> = _listState.asStateFlow()

    private val _surahList = MutableStateFlow<List<Surah>>(emptyList())
    val surahList: StateFlow<List<Surah>> = _surahList.asStateFlow()

    private val _formState = MutableStateFlow(InputSetoranFormState())
    val formState: StateFlow<InputSetoranFormState> = _formState.asStateFlow()

    private val _actionState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val actionState: StateFlow<FormActionUiState> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterJenis = MutableStateFlow<String?>(null)
    val filterJenis: StateFlow<String?> = _filterJenis.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadSurah()
        loadSetoran()
    }

    fun loadSurah() {
        viewModelScope.launch {
            val result = repository.getAllSurah()
            result.onSuccess {
                _surahList.value = it
            }
        }
    }

    fun loadSetoran(santriId: Int? = null) {
        viewModelScope.launch {
            _listState.value = SetoranListUiState.Loading
            val result = repository.getSetoranList(
                santriId = santriId,
                jenis = _filterJenis.value,
                search = _searchQuery.value.ifBlank { null }
            )
            result.onSuccess {
                _listState.value = SetoranListUiState.Success(it)
            }.onFailure {
                _listState.value = SetoranListUiState.Error(it.message ?: "Gagal memuat setoran")
            }
        }
    }

    fun onSearchChange(newQuery: String, santriId: Int? = null) {
        _searchQuery.value = newQuery
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadSetoran(santriId)
        }
    }

    fun onFilterJenisChange(jenis: String?, santriId: Int? = null) {
        _filterJenis.value = jenis
        loadSetoran(santriId)
    }

    // Input form setters & validation (FR-23)
    fun updateForm(
        santriId: Int? = null,
        tanggal: String? = null,
        jenis: String? = null,
        surahAwal: Int? = null,
        ayatAwal: Int? = null,
        surahAkhir: Int? = null,
        ayatAkhir: Int? = null,
        nilaiKelancaran: Int? = null,
        nilaiTajwid: Int? = null,
        nilaiMakhraj: Int? = null,
        jumlahKesalahan: Int? = null,
        catatan: String? = null
    ) {
        val current = _formState.value
        val newSurah = surahAwal ?: current.surahAwal
        val newAyatAwal = ayatAwal ?: current.ayatAwal
        val newSurahAkhir = surahAkhir ?: (surahAwal ?: current.surahAkhir)
        val newAyatAkhir = ayatAkhir ?: current.ayatAkhir

        // Validasi rentang ayat terhadap data surah
        val surahRef = _surahList.value.find { it.nomor == newSurah }
        var errorMsg: String? = null
        if (surahRef != null) {
            if (newAyatAwal < 1 || newAyatAwal > surahRef.jumlahAyat) {
                errorMsg = "Ayat awal harus 1 - ${surahRef.jumlahAyat} untuk Surah ${surahRef.namaLatin}"
            } else if (newAyatAkhir < 1 || newAyatAkhir > surahRef.jumlahAyat) {
                errorMsg = "Ayat akhir harus 1 - ${surahRef.jumlahAyat} untuk Surah ${surahRef.namaLatin}"
            } else if (newAyatAwal > newAyatAkhir) {
                errorMsg = "Ayat awal tidak boleh lebih besar dari ayat akhir"
            }
        }

        _formState.value = current.copy(
            santriId = santriId ?: current.santriId,
            tanggal = tanggal ?: current.tanggal,
            jenis = jenis ?: current.jenis,
            surahAwal = newSurah,
            ayatAwal = newAyatAwal,
            surahAkhir = newSurahAkhir,
            ayatAkhir = newAyatAkhir,
            nilaiKelancaran = nilaiKelancaran ?: current.nilaiKelancaran,
            nilaiTajwid = nilaiTajwid ?: current.nilaiTajwid,
            nilaiMakhraj = nilaiMakhraj ?: current.nilaiMakhraj,
            jumlahKesalahan = jumlahKesalahan ?: current.jumlahKesalahan,
            catatan = catatan ?: current.catatan,
            errorAyat = errorMsg
        )
    }

    fun submitSetoran(onSuccess: () -> Unit) {
        val form = _formState.value
        if (form.santriId == 0) {
            _actionState.value = FormActionUiState.Error("Pilih santri terlebih dahulu")
            return
        }
        if (form.errorAyat != null) {
            _actionState.value = FormActionUiState.Error(form.errorAyat)
            return
        }

        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val request = CreateSetoranRequest(
                santriId = form.santriId,
                tanggal = form.tanggal,
                jenis = form.jenis,
                surahAwal = form.surahAwal,
                ayatAwal = form.ayatAwal,
                surahAkhir = form.surahAkhir,
                ayatAkhir = form.ayatAkhir,
                nilaiKelancaran = form.nilaiKelancaran,
                nilaiTajwid = form.nilaiTajwid,
                nilaiMakhraj = form.nilaiMakhraj,
                jumlahKesalahan = form.jumlahKesalahan,
                status = form.statusOtomatis,
                catatan = form.catatan.ifBlank { null }
            )
            val result = repository.createSetoran(request)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Setoran berhasil dicatat dengan predikat ${it.predikat}")
                loadSetoran()
                onSuccess()
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal mencatat setoran")
            }
        }
    }

    // Update keseluruhan data setoran (FR-26)
    fun updateSetoran(
        id: Int,
        jenis: String,
        surahAwal: Int,
        ayatAwal: Int,
        surahAkhir: Int,
        ayatAkhir: Int,
        nilaiKelancaran: Int,
        nilaiTajwid: Int,
        nilaiMakhraj: Int,
        jumlahKesalahan: Int,
        catatan: String?
    ) {
        val rataRata = (nilaiKelancaran + nilaiTajwid + nilaiMakhraj) / 3f
        val statusOtomatis = if (rataRata >= 60f) "LULUS" else "ULANG"
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val request = UpdateSetoranRequest(
                jenis = jenis,
                surahAwal = surahAwal,
                ayatAwal = ayatAwal,
                surahAkhir = surahAkhir,
                ayatAkhir = ayatAkhir,
                nilaiKelancaran = nilaiKelancaran,
                nilaiTajwid = nilaiTajwid,
                nilaiMakhraj = nilaiMakhraj,
                jumlahKesalahan = jumlahKesalahan,
                status = statusOtomatis,
                catatan = catatan?.ifBlank { null }
            )
            val result = repository.updateSetoran(id, request)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Setoran berhasil diperbarui (${it.predikat})")
                loadSetoran()
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal memperbarui setoran")
            }
        }
    }

    // Soft delete setoran (FR-26, BR-05)
    fun deleteSetoran(id: Int) {
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val result = repository.deleteSetoran(id)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Setoran berhasil dihapus")
                loadSetoran()
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal menghapus setoran")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = FormActionUiState.Idle
    }
}
