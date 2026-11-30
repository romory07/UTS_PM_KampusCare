package id.antasari.p05.kampuscare

import androidx.room3.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "catatan")
data class Catatan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long = System.currentTimeMillis()
)

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan ORDER BY waktuDibuat DESC, id DESC")
    fun terbaru(): Flow<List<Catatan>>
    @Query("SELECT * FROM catatan ORDER BY waktuDibuat ASC, id ASC")
    fun terlama(): Flow<List<Catatan>>
    @Query("SELECT * FROM catatan WHERE id = :id LIMIT 1")
    suspend fun cari(id: Long): Catatan?
    @Insert suspend fun tambah(catatan: Catatan): Long
    @Update suspend fun ubah(catatan: Catatan): Int
    @Delete suspend fun hapus(catatan: Catatan): Int
}

@Database(entities = [Catatan::class], version = 1, exportSchema = true)
abstract class KampusDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao
}

class CatatanRepository(private val dao: CatatanDao) {
    fun daftar(terbaru: Boolean) = if (terbaru) dao.terbaru() else dao.terlama()
    suspend fun cari(id: Long) = dao.cari(id)
    suspend fun simpan(catatan: Catatan): Boolean {
        require(CatatanValidator.validate(catatan.judul, catatan.kategori, catatan.lokasi, catatan.deskripsi).isEmpty())
        return if (catatan.id == 0L) dao.tambah(catatan) > 0 else dao.ubah(catatan) == 1
    }
    suspend fun hapus(catatan: Catatan) = dao.hapus(catatan) == 1
}
