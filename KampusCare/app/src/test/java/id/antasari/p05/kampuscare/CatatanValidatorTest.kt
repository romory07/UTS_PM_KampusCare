package id.antasari.p05.kampuscare

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatatanValidatorTest {
    @Test fun emptyFieldsAreRejected() {
        assertTrue(CatatanValidator.validate("", "", "", "").keys.containsAll(listOf("judul", "kategori", "lokasi", "deskripsi")))
    }

    @Test fun validInputIsAccepted() {
        assertTrue(CatatanValidator.validate("Lampu padam", "Penerangan", "Ruang 1", "Lampu di ruang kelas tidak menyala.").isEmpty())
    }

    @Test fun whitespaceCannotSatisfyMinimumLength() {
        assertFalse(CatatanValidator.validate("  abc  ", "Penerangan", "Ruang 1", "Lampu di ruang kelas tidak menyala.")["judul"].isNullOrEmpty())
    }
}
