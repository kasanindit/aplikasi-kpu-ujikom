package com.example.kpu_ujikom

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.kpu_ujikom.databinding.ActivityInformasiPemilihanUmumBinding

class InformasiPemilihanUmumActivity : ComponentActivity() {
    private lateinit var binding: ActivityInformasiPemilihanUmumBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInformasiPemilihanUmumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}