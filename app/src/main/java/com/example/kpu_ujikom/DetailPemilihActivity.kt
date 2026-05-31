package com.example.kpu_ujikom

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.kpu_ujikom.database.DatabaseHelper
import com.example.kpu_ujikom.databinding.ActivityDetailPemilihBinding
import java.io.File

class DetailPemilihActivity : ComponentActivity() {
    companion object {
        const val EXTRA_NIK = "extra_nik"
    }

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var binding: ActivityDetailPemilihBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailPemilihBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnBack.setOnClickListener {
            finish()
        }

        showDataPemilih()
    }

    private fun showDataPemilih() {
        val selectedNik = intent.getStringExtra(EXTRA_NIK)
        val dataPemilih = if (selectedNik.isNullOrBlank()) {
            dbHelper.getDataPemilih()
        } else {
            dbHelper.getDataPemilihByNik(selectedNik)
        }

        if (dataPemilih == null) {
            Toast.makeText(this, "Belum ada data pemilih. Silakan isi form terlebih dahulu.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, FormActivity::class.java))
            finish()
            return
        }

        binding.tvDetailNik.text = dataPemilih.nik
        binding.tvDetailNamaLengkap.text = dataPemilih.namaLengkap
        binding.tvDetailNomorHandphone.text = dataPemilih.nomorHandphone
        binding.tvDetailJenisKelamin.text = dataPemilih.jenisKelamin
        binding.tvDetailTanggalPendataan.text = dataPemilih.tanggalPendataan
        binding.tvDetailAlamatRumah.text = dataPemilih.alamatRumah

        if (dataPemilih.gambarPendataan.isNotBlank()) {
            val imageUri = if (
                dataPemilih.gambarPendataan.startsWith("content://") ||
                dataPemilih.gambarPendataan.startsWith("file://")
            ) {
                Uri.parse(dataPemilih.gambarPendataan)
            } else {
                Uri.fromFile(File(dataPemilih.gambarPendataan))
            }

            binding.imgBuktiPendataan.setImageURI(imageUri)
        }
    }
}
