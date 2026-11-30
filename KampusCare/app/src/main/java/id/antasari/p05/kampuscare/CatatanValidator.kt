package id.antasari.p05.kampuscare

/** Aturan input yang digunakan sebelum catatan disimpan. */
object CatatanValidator {
    val kategori = listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")

    fun validate(judul: String, kategori: String, lokasi: String, deskripsi: String): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (judul.trim().length !in 5..100) errors["judul"] = "Judul harus 5–100 karakter."
        if (kategori !in this.kategori) errors["kategori"] = "Pilih kategori."
        if (lokasi.trim().length !in 3..80) errors["lokasi"] = "Lokasi harus 3–80 karakter."
        if (deskripsi.trim().length !in 20..500) errors["deskripsi"] = "Deskripsi harus 20–500 karakter."
        return errors
    }
}
