package com.dipa.tugas3

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: MahasiswaAdapter

    private val dataMahasiswa = mutableListOf<Mahasiswa>()

    private lateinit var etNim: EditText
    private lateinit var etNama: EditText
    private lateinit var etAlamat: EditText
    private lateinit var etJurusan: EditText
    private lateinit var etNomorHp: EditText

    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button

    private var editId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Menghubungkan komponen XML
        etNim = findViewById(R.id.etNim)
        etNama = findViewById(R.id.etNama)
        etAlamat = findViewById(R.id.etAlamat)
        etJurusan = findViewById(R.id.etJurusan)
        etNomorHp = findViewById(R.id.etNomorHp)

        btnSimpan = findViewById(R.id.btnSimpan)
        btnBatal = findViewById(R.id.btnBatal)

        val listView = findViewById<ListView>(R.id.listMahasiswa)

        // Membuat database
        db = DatabaseHelper(this)

        // Membuat adapter
        adapter = MahasiswaAdapter(this, dataMahasiswa)
        listView.adapter = adapter

        // Memuat data mahasiswa
        loadData()

        // Tombol Simpan
        btnSimpan.setOnClickListener {
            simpan()
        }

        // Tombol Batal
        btnBatal.setOnClickListener {
            resetForm()
        }

        // Ketuk baris untuk mengubah data
        listView.setOnItemClickListener { _, _, position, _ ->
            isiForm(dataMahasiswa[position])
        }

        // Tekan lama untuk menghapus data
        listView.setOnItemLongClickListener { _, _, position, _ ->
            konfirmasiHapus(dataMahasiswa[position])
            true
        }
    }

    // Memuat ulang daftar mahasiswa
    private fun loadData() {
        dataMahasiswa.clear()
        dataMahasiswa.addAll(db.getAllMahasiswa())
        adapter.notifyDataSetChanged()
    }

    // Fungsi menyimpan dan memperbarui data
    private fun simpan() {

        val nim = etNim.text.toString().trim()
        val nama = etNama.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()
        val jurusan = etJurusan.text.toString().trim()
        val nomorHp = etNomorHp.text.toString().trim()

        if (!validasi(nim, nama, nomorHp)) {
            return
        }

        val id = editId

        val mhs = Mahasiswa(
            id = id ?: 0,
            nim = nim,
            nama = nama,
            alamat = alamat,
            jurusan = jurusan,
            nomorHp = nomorHp
        )

        val berhasil = if (id == null) {
            db.insertMahasiswa(mhs) != -1L
        } else {
            db.updateMahasiswa(mhs) > 0
        }

        if (berhasil) {

            Toast.makeText(
                this,
                "Data berhasil ${if (id == null) "ditambahkan" else "diperbarui"}",
                Toast.LENGTH_SHORT
            ).show()

            resetForm()
            loadData()

        } else {

            Toast.makeText(
                this,
                "Gagal menyimpan data",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Validasi input
    private fun validasi(
        nim: String,
        nama: String,
        nomorHp: String
    ): Boolean {

        var valid = true

        // Validasi NIM
        if (nim.isEmpty()) {

            etNim.error = "NIM wajib diisi"
            valid = false

        } else if (nim.length < 5 || !nim.all { it.isDigit() }) {

            etNim.error = "NIM minimal 5 digit angka"
            valid = false

        } else if (db.isNimTerdaftar(nim, editId ?: -1)) {

            etNim.error = "NIM sudah terdaftar"
            valid = false
        }

        // Validasi nama
        if (nama.isEmpty()) {

            etNama.error = "Nama wajib diisi"
            valid = false
        }

        // Validasi nomor HP
        // Nomor HP boleh kosong.
        // Jika diisi harus 10-13 digit dan diawali 08.
        if (nomorHp.isNotEmpty() && !hpValid(nomorHp)) {

            etNomorHp.error =
                "Nomor HP tidak valid (contoh 081234567890)"

            valid = false
        }

        return valid
    }

    // Memeriksa format nomor HP
    private fun hpValid(hp: String): Boolean {

        return hp.startsWith("08") &&
                hp.length in 10..13 &&
                hp.all { it.isDigit() }
    }

    // Mengisi form untuk mode ubah
    private fun isiForm(mhs: Mahasiswa) {

        etNim.setText(mhs.nim)
        etNama.setText(mhs.nama)
        etAlamat.setText(mhs.alamat)
        etJurusan.setText(mhs.jurusan)
        etNomorHp.setText(mhs.nomorHp)

        editId = mhs.id

        btnSimpan.text = "Perbarui"
        btnBatal.visibility = View.VISIBLE
    }

    // Mengosongkan form
    private fun resetForm() {

        for (et in listOf(
            etNim,
            etNama,
            etAlamat,
            etJurusan,
            etNomorHp
        )) {
            et.text.clear()
            et.error = null
        }

        editId = null

        btnSimpan.text = "Simpan"
        btnBatal.visibility = View.GONE
    }

    // Konfirmasi penghapusan
    private fun konfirmasiHapus(mhs: Mahasiswa) {

        AlertDialog.Builder(this)
            .setTitle("Hapus data")
            .setMessage(
                "Hapus ${mhs.nama} (${mhs.nim})?"
            )
            .setPositiveButton("Hapus") { _, _ ->

                if (db.deleteMahasiswa(mhs.id) > 0) {

                    Toast.makeText(
                        this,
                        "Data berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    if (editId == mhs.id) {
                        resetForm()
                    }

                    loadData()

                } else {

                    Toast.makeText(
                        this,
                        "Gagal menghapus data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
