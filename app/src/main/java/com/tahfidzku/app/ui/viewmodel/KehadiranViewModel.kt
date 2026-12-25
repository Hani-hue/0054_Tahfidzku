package com.tahfidzku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.repository.KehadiranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface KehadiranListUiState {
    object Loading : KehadiranListUiState
    data class Success(val list: List<Kehadiran>, val rekap: RekapKehadiran?) : KehadiranListUiState
    data class Error(val message: String) : KehadiranListUiState
}

class KehadiranViewModel(private val repository: KehadiranRepository) : ViewModel() {

    companion object {
        val SESI_SHOLAT_WAJIB = listOf(
            "Ba'da Subuh",
            "Ba'da Dzuhur",
            "Ba'da Ashar",
            "Ba'da Maghrib",
            "Ba'da Isya"
        )
    }

    private val _listState = MutableStateFlow<KehadiranListUiState>(KehadiranListUiState.Loading)
    val listState: StateFlow<KehadiranListUiState> = _listState.asStateFlow()

    private val _rekapListState = MutableStateFlow<KehadiranListUiState>(KehadiranListUiState.Loading)
    val rekapListState: StateFlow<KehadiranListUiState> = _rekapListState.asStateFlow()

    private val _actionState = MutableStateFlow<FormActionUiState>(FormActionUiState.Idle)
    val actionState: StateFlow<FormActionUiState> = _actionState.asStateFlow()

    private val _selectedTanggal = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    val selectedTanggal: StateFlow<String> = _selectedTanggal.asStateFlow()

    private val _selectedSesi = MutableStateFlow(SESI_SHOLAT_WAJIB.first())
    val selectedSesi: StateFlow<String> = _selectedSesi.asStateFlow()

    private val _selectedPeriode = MutableStateFlow("HARIAN") // HARIAN, MINGGUAN, BULANAN
    val selectedPeriode: StateFlow<String> = _selectedPeriode.asStateFlow()

    fun getPeriodeRange(tanggal: String = _selectedTanggal.value, periode: String = _selectedPeriode.value): Pair<String, String> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val baseDate = try { sdf.parse(tanggal) } catch (e: Exception) { null } ?: Date()
        val calStart = Calendar.getInstance().apply { time = baseDate }
        val calEnd = Calendar.getInstance().apply { time = baseDate }

        return when (periode) {
            "MINGGUAN" -> {
                calStart.add(Calendar.DAY_OF_YEAR, -6)
                sdf.format(calStart.time) to sdf.format(calEnd.time)
            }
            "BULANAN" -> {
                calStart.set(Calendar.DAY_OF_MONTH, 1)
                calEnd.set(Calendar.DAY_OF_MONTH, calEnd.getActualMaximum(Calendar.DAY_OF_MONTH))
                sdf.format(calStart.time) to sdf.format(calEnd.time)
            }
            else -> {
                val same = sdf.format(baseDate)
                same to same
            }
        }
    }

    // Muat presensi untuk sesi & tanggal tertentu (Tab Input Presensi Sesi)
    fun loadKehadiran(halaqahId: Int? = null, santriId: Int? = null) {
        viewModelScope.launch {
            _listState.value = KehadiranListUiState.Loading
            val listRes = repository.getKehadiranList(
                santriId = santriId,
                halaqahId = halaqahId,
                tanggal = _selectedTanggal.value,
                sesi = _selectedSesi.value
            )
            val rekapRes = repository.getRekapKehadiran(
                halaqahId = halaqahId,
                santriId = santriId,
                tanggal = _selectedTanggal.value,
                sesi = _selectedSesi.value
            )

            if (listRes.isSuccess) {
                _listState.value = KehadiranListUiState.Success(
                    list = listRes.getOrDefault(emptyList()),
                    rekap = rekapRes.getOrNull()
                )
            } else {
                _listState.value = KehadiranListUiState.Error(listRes.exceptionOrNull()?.message ?: "Gagal memuat presensi")
            }
        }
    }

    // Muat rekap kehadiran sesuai periode: HARIAN, MINGGUAN, atau BULANAN (Tab Rekap Kehadiran)
    fun loadRekapPeriode(halaqahId: Int? = null, santriId: Int? = null) {
        viewModelScope.launch {
            _rekapListState.value = KehadiranListUiState.Loading
            val (tglAwal, tglAkhir) = getPeriodeRange()
            val listRes = repository.getKehadiranList(
                santriId = santriId,
                halaqahId = halaqahId,
                tanggalAwal = tglAwal,
                tanggalAkhir = tglAkhir
            )
            val rekapRes = repository.getRekapKehadiran(
                halaqahId = halaqahId,
                santriId = santriId,
                tanggalAwal = tglAwal,
                tanggalAkhir = tglAkhir
            )

            if (listRes.isSuccess) {
                _rekapListState.value = KehadiranListUiState.Success(
                    list = listRes.getOrDefault(emptyList()),
                    rekap = rekapRes.getOrNull()
                )
            } else {
                _rekapListState.value = KehadiranListUiState.Error(listRes.exceptionOrNull()?.message ?: "Gagal memuat rekap kehadiran")
            }
        }
    }

    // Muat seluruh rekap & riwayat kehadiran pribadi untuk 1 santri (Role Santri / Wali)
    fun loadSantriKehadiran(santriId: Int) {
        viewModelScope.launch {
            _rekapListState.value = KehadiranListUiState.Loading
            val listRes = repository.getKehadiranList(santriId = santriId)
            val rekapRes = repository.getRekapKehadiran(santriId = santriId)
            if (listRes.isSuccess) {
                _rekapListState.value = KehadiranListUiState.Success(
                    list = listRes.getOrDefault(emptyList()),
                    rekap = rekapRes.getOrNull()
                )
            } else {
                _rekapListState.value = KehadiranListUiState.Error(
                    listRes.exceptionOrNull()?.message ?: "Gagal memuat presensi santri"
                )
            }
        }
    }

    fun setTanggal(newTanggal: String, halaqahId: Int? = null, santriId: Int? = null) {
        _selectedTanggal.value = newTanggal
        loadKehadiran(halaqahId, santriId)
        loadRekapPeriode(halaqahId, santriId)
    }

    fun setSesi(newSesi: String, halaqahId: Int? = null, santriId: Int? = null) {
        _selectedSesi.value = newSesi
        loadKehadiran(halaqahId, santriId)
    }

    fun setPeriode(newPeriode: String, halaqahId: Int? = null, santriId: Int? = null) {
        _selectedPeriode.value = newPeriode
        loadRekapPeriode(halaqahId, santriId)
    }

    fun recordPresensi(santriId: Int, halaqahId: Int, status: String, keterangan: String? = null) {
        viewModelScope.launch {
            val req = CreateKehadiranRequest(
                santriId = santriId,
                halaqahId = halaqahId,
                tanggal = _selectedTanggal.value,
                sesi = _selectedSesi.value,
                status = status,
                keterangan = keterangan
            )
            val result = repository.createKehadiran(req)
            result.onSuccess {
                loadKehadiran(halaqahId, null)
                loadRekapPeriode(halaqahId, null)
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal mencatat presensi")
            }
        }
    }

    fun recordBatchPresensi(halaqahId: Int, items: List<BatchPresensiItem>) {
        viewModelScope.launch {
            _actionState.value = FormActionUiState.Loading
            val req = BatchKehadiranRequest(
                halaqahId = halaqahId,
                tanggal = _selectedTanggal.value,
                sesi = _selectedSesi.value,
                presensiList = items
            )
            val result = repository.createBatchKehadiran(req)
            result.onSuccess {
                _actionState.value = FormActionUiState.Success("Presensi sesi ${_selectedSesi.value} berhasil disimpan")
                loadKehadiran(halaqahId, null)
                loadRekapPeriode(halaqahId, null)
            }.onFailure {
                _actionState.value = FormActionUiState.Error(it.message ?: "Gagal menyimpan presensi")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = FormActionUiState.Idle
    }
}
