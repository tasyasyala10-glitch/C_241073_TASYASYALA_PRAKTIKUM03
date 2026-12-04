package com.dipa.tugas3

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class MahasiswaAdapter(
    private val context: Context,
    private var daftarMahasiswa: List<Mahasiswa>
) : BaseAdapter() {

    override fun getCount(): Int {
        return daftarMahasiswa.size
    }

    override fun getItem(position: Int): Mahasiswa {
        return daftarMahasiswa[position]
    }

    override fun getItemId(position: Int): Long {
        return daftarMahasiswa[position].id.toLong()
    }

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup?
    ): View {

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_mahasiswa, parent, false)

        val mahasiswa = getItem(position)

        val tvNama = view.findViewById<TextView>(R.id.tvNama)
        val tvDetail = view.findViewById<TextView>(R.id.tvDetail)

        tvNama.text = mahasiswa.nama

        tvDetail.text = """
            NIM       : ${mahasiswa.nim}
            Jurusan   : ${mahasiswa.jurusan}
            Alamat    : ${mahasiswa.alamat}
            No. HP    : ${mahasiswa.nomorHp}
        """.trimIndent()

        return view
    }

    fun updateData(dataBaru: List<Mahasiswa>) {
        daftarMahasiswa = dataBaru
        notifyDataSetChanged()
    }
}
