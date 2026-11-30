package id.antasari.p05.kampuscare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.antasari.p05.kampuscare.databinding.ActivityMainBinding
import id.antasari.p05.kampuscare.databinding.FragmentContentBinding
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater); setContentView(binding.root)
        binding.home.setOnClickListener { show(HomeFragment()) }
        binding.list.setOnClickListener { show(ListFragment()) }
        binding.settings.setOnClickListener { show(SettingsFragment()) }
        if (savedInstanceState == null) show(HomeFragment())
        Log.d("KampusCare", "MainActivity onCreate")
    }
    fun show(f: Fragment, back: Boolean = false) {
        val tx = supportFragmentManager.beginTransaction().replace(binding.content.id, f)
        if (back) tx.addToBackStack(null) else supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
        tx.commit()
    }
    fun form(id: Long = 0) { startActivity(Intent(this, FormActivity::class.java).putExtra("id", id)) }
    override fun onStart() { super.onStart(); Log.d("KampusCare", "MainActivity onStart") }
    override fun onStop() { super.onStop(); Log.d("KampusCare", "MainActivity onStop") }
}

abstract class ContentFragment : Fragment() {
    private var _binding: FragmentContentBinding? = null
    protected val b get() = _binding!!
    protected val model: CatatanViewModel by activityViewModels()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentContentBinding.inflate(inflater, container, false); return b.root
    }
    override fun onDestroyView() { _binding = null; super.onDestroyView() }
    protected fun observe(block: suspend () -> Unit) { viewLifecycleOwner.lifecycleScope.launch { viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { block() } } }
    protected fun main() = requireActivity() as MainActivity
}
class HomeFragment : ContentFragment() {
    override fun onViewCreated(view: View, state: Bundle?) {
        b.title.text = "KampusCare"; b.action.text = "Tambah Catatan"; b.secondary.visibility = View.GONE; b.recycler.visibility = View.GONE
        b.action.setOnClickListener { main().form() }
        observe { model.catatan.collect { state -> b.info.text = when (state) { DaftarState.Loading -> "Memuat catatan..."; DaftarState.Error -> "Gagal memuat catatan."; is DaftarState.Ready -> "Catat dan kelola temuan fasilitas kampus.\n\nJumlah catatan: ${state.items.size}" } } }
    }
}
class ListFragment : ContentFragment() {
    override fun onViewCreated(view: View, state: Bundle?) {
        b.title.text = "Daftar Catatan"; b.action.text = "Tambah Catatan"; b.secondary.visibility = View.GONE
        b.action.setOnClickListener { main().form() }
        val adapter = NotesAdapter { main().show(DetailFragment.create(it), true) }
        b.recycler.layoutManager = LinearLayoutManager(requireContext()); b.recycler.adapter = adapter
        observe { model.catatan.collect { state -> when (state) { DaftarState.Loading -> b.info.text = "Memuat catatan..."; DaftarState.Error -> b.info.text = "Gagal memuat catatan."; is DaftarState.Ready -> { b.info.text = if (state.items.isEmpty()) "Belum ada catatan. Tambahkan catatan pertama Anda." else "Pilih catatan untuk melihat rincian."; adapter.items = state.items; adapter.notifyDataSetChanged() } } } }
    }
}
class NotesAdapter(private val select: (Long) -> Unit) : RecyclerView.Adapter<NotesAdapter.Holder>() {
    var items: List<Catatan> = emptyList()
    class Holder(val text: TextView) : RecyclerView.ViewHolder(text)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val text = TextView(parent.context); text.setPadding(20, 24, 20, 24); text.textSize = 17f; text.minHeight = 96
        return Holder(text)
    }
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: Holder, position: Int) { val c = items[position]; holder.text.text = "${c.judul}\n${c.kategori} · ${c.lokasi}\n${DateFormat.getDateTimeInstance().format(Date(c.waktuDibuat))}"; holder.text.setOnClickListener { select(c.id) } }
}
class DetailFragment : ContentFragment() {
    companion object { fun create(id: Long) = DetailFragment().apply { arguments = Bundle().apply { putLong("id", id) } } }
    override fun onViewCreated(view: View, state: Bundle?) {
        b.title.text = "Rincian Catatan"; b.action.text = "Ubah"; b.secondary.text = "Hapus"; b.secondary.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(160, 40, 40)); b.recycler.visibility = View.GONE
        observe { model.catatan.collect { state ->
            if (state !is DaftarState.Ready) { b.info.text = if (state is DaftarState.Error) "Gagal memuat catatan." else "Memuat catatan..."; b.action.visibility = View.GONE; b.secondary.visibility = View.GONE; return@collect }
            val c = state.items.find { it.id == requireArguments().getLong("id") }
            if (c == null) { b.info.text = "Catatan tidak ditemukan."; b.action.visibility = View.GONE; b.secondary.visibility = View.GONE }
            else { b.action.visibility = View.VISIBLE; b.secondary.visibility = View.VISIBLE
                b.info.text = "${c.judul}\n\nKategori: ${c.kategori}\nLokasi: ${c.lokasi}\nDibuat: ${DateFormat.getDateTimeInstance().format(Date(c.waktuDibuat))}\n\n${c.deskripsi}\n\nTersimpan di perangkat"
                b.action.setOnClickListener { main().form(c.id) }
                b.secondary.setOnClickListener { AlertDialog.Builder(requireContext()).setMessage("Hapus catatan ini?").setNegativeButton("Batal", null).setPositiveButton("Hapus") { _, _ -> model.hapus(c) { ok -> if (isAdded) { Toast.makeText(requireContext(), if (ok) "Catatan dihapus" else "Gagal menghapus", Toast.LENGTH_SHORT).show(); if (ok) main().supportFragmentManager.popBackStack() } } }.show() }
            }
        } }
    }
}
class SettingsFragment : ContentFragment() {
    override fun onViewCreated(view: View, state: Bundle?) {
        b.title.text = "Pengaturan"; b.recycler.visibility = View.GONE; b.action.text = "Terbaru"; b.secondary.text = "Terlama"
        b.action.setOnClickListener { model.setNewest(true) }; b.secondary.setOnClickListener { model.setNewest(false) }
        observe { model.isNewest.collect { b.info.text = "Urutan: ${if (it) "Terbaru" else "Terlama"}\n\nPengembang\nNama: [isi nama]\nNIM: [isi NIM]\nKelas: [isi kelas]" } }
    }
}
