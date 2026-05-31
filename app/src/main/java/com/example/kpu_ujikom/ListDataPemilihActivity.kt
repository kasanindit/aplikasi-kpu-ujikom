package com.example.kpu_ujikom

import android.content.Intent
import android.os.Bundle
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.kpu_ujikom.database.DatabaseHelper
import com.example.kpu_ujikom.databinding.ActivityListDataPemilihBinding

class ListDataPemilihActivity : ComponentActivity() {
    private lateinit var binding: ActivityListDataPemilihBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListDataPemilihBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnBack.setOnClickListener {
            finish()
        }

        showDataList()
    }

    private fun showDataList() {
        val dataPemilihList = dbHelper.getAllDataPemilih()

        if (dataPemilihList.isEmpty()) {
            Toast.makeText(this, "Belum ada data pemilih. Silakan isi form terlebih dahulu.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, FormActivity::class.java))
            finish()
            return
        }

        val listItems = dataPemilihList.map { dataPemilih ->
            hashMapOf<String, String>(
                "nik" to dataPemilih.nik,
                "nama" to dataPemilih.namaLengkap,
                "detail" to "${dataPemilih.nomorHandphone} | ${dataPemilih.jenisKelamin}"
            )
        }

        val adapter = SimpleAdapter(
            this,
            listItems,
            R.layout.item_data_pemilih,
            arrayOf("nama", "nik", "detail"),
            intArrayOf(R.id.tvItemNama, R.id.tvItemNik, R.id.tvItemDetail)
        )

        binding.listDataPemilih.adapter = adapter
        binding.listDataPemilih.setOnItemClickListener { _, _, position, _ ->
            val selectedData = dataPemilihList[position]
            val intent = Intent(this, DetailPemilihActivity::class.java).apply {
                putExtra(DetailPemilihActivity.EXTRA_NIK, selectedData.nik)
            }
            startActivity(intent)
        }
    }
}
