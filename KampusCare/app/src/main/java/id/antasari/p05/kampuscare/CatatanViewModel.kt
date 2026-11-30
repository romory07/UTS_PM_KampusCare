package id.antasari.p05.kampuscare

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room3.Room
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface DaftarState {
    data object Loading : DaftarState
    data object Error : DaftarState
    data class Ready(val items: List<Catatan>) : DaftarState
}

class CatatanViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, KampusDatabase::class.java, "kampuscare.db").build()
    val repo = CatatanRepository(db.catatanDao())
    private val prefs = app.getSharedPreferences("pengaturan", 0)
    private val newest = MutableStateFlow(prefs.getBoolean("terbaru", true))
    val isNewest: StateFlow<Boolean> = newest
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val catatan: StateFlow<DaftarState> = newest.flatMapLatest { repo.daftar(it).map<List<Catatan>, DaftarState> { items -> DaftarState.Ready(items) }.onStart { emit(DaftarState.Loading) }.catch { emit(DaftarState.Error) } }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DaftarState.Loading)
    fun setNewest(value: Boolean) { prefs.edit().putBoolean("terbaru", value).apply(); newest.value = value }
    private val _saveState = MutableStateFlow("idle")
    val saveState: StateFlow<String> = _saveState
    fun save(c: Catatan) {
        if (_saveState.value == "saving" || _saveState.value == "success") return
        _saveState.value = "saving"
        viewModelScope.launch { _saveState.value = if (runCatching { repo.simpan(c) }.getOrDefault(false)) "success" else "error" }
    }
    fun hapus(c: Catatan, done: (Boolean) -> Unit) = viewModelScope.launch { done(runCatching { repo.hapus(c) }.getOrDefault(false)) }
    override fun onCleared() { db.close() }
}
