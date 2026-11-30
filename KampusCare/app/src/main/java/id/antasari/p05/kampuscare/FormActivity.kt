package id.antasari.p05.kampuscare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import id.antasari.p05.kampuscare.databinding.ActivityFormBinding
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {
    private lateinit var b: ActivityFormBinding
    private val model: CatatanViewModel by viewModels()
    private var original: Catatan? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFormBinding.inflate(layoutInflater); setContentView(b.root)
        val choices = listOf("Pilih kategori") + CatatanValidator.kategori
        b.kategori.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
        val id = intent.getLongExtra("id", 0L)
        b.title.text = if (id == 0L) "Tambah Catatan" else "Ubah Catatan"
        if (id != 0L) {
            b.save.isEnabled = false
            lifecycleScope.launch {
                val c = runCatching { model.repo.cari(id) }.getOrNull()
                if (c == null) { Toast.makeText(this@FormActivity, "Catatan tidak ditemukan", Toast.LENGTH_LONG).show(); finish(); return@launch }
                original = c
                if (savedInstanceState == null) { b.judul.setText(c.judul); b.kategori.setSelection(choices.indexOf(c.kategori).coerceAtLeast(0)); b.lokasi.setText(c.lokasi); b.deskripsi.setText(c.deskripsi) }
                b.save.isEnabled = true
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.saveState.collect { state ->
                    b.save.isEnabled = state != "saving" && (id == 0L || original != null)
                    if (state == "success") { Toast.makeText(this@FormActivity, "Catatan tersimpan", Toast.LENGTH_SHORT).show(); finish() }
                    if (state == "error") Toast.makeText(this@FormActivity, "Gagal menyimpan catatan", Toast.LENGTH_LONG).show()
                }
            }
        }
        b.save.setOnClickListener {
            val judul = b.judul.text.toString().trim(); val kategori = b.kategori.selectedItem.toString(); val lokasi = b.lokasi.text.toString().trim(); val deskripsi = b.deskripsi.text.toString().trim()
            val errors = CatatanValidator.validate(judul, kategori, lokasi, deskripsi)
            b.judulLayout.error = errors["judul"]; b.kategoriError.text = errors["kategori"] ?: ""; b.lokasiLayout.error = errors["lokasi"]; b.deskripsiLayout.error = errors["deskripsi"]
            if (errors.isNotEmpty()) return@setOnClickListener
            val old = original
            if (id != 0L && old == null) return@setOnClickListener
            val c = Catatan(id = old?.id ?: 0, judul = judul, kategori = kategori, lokasi = lokasi, deskripsi = deskripsi, waktuDibuat = old?.waktuDibuat ?: System.currentTimeMillis())
            model.save(c)
        }
    }
}
