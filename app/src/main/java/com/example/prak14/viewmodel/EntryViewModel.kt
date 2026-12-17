package com.example.prak14.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prak14.modeldata.DetailSiswa
import com.example.prak14.modeldata.UIStateSiswa
import com.example.prak14.modeldata.toDataSiswa
import com.example.prak14.repositori.RepositorySiswa
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

class EntryViewModel(private val repositorySiswa: RepositorySiswa): ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private  set

    /* Fungsi untuk memvalidasi input */
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa ): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan data yang di-entry.
     * Mengembalikan pesan error, atau null kalau berhasil.
     * Firestore terus mencoba ulang saat server menolak, jadi diberi batas waktu
     * supaya tombol Submit tidak menunggu selamanya. */
    suspend fun addSiswa(): String? {
        if (!validasiInput()) return "Data belum lengkap"
        return try {
            withTimeout(10_000) {
                repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            }
            null
        } catch (e: TimeoutCancellationException) {
            Log.e("EntryViewModel", "Simpan ke Firestore timeout", e)
            "Gagal menyimpan: tidak ada respon dari Firestore (cek koneksi & pengaturan Firebase)"
        } catch (e: Exception) {
            Log.e("EntryViewModel", "Gagal simpan ke Firestore", e)
            "Gagal menyimpan: ${e.message}"
        }
    }
}