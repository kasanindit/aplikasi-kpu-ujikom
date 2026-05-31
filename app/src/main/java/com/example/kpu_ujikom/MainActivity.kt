package com.example.kpu_ujikom

import android.content.Intent
import android.os.Bundle
import android.widget.SimpleAdapter
import androidx.activity.ComponentActivity
import com.example.kpu_ujikom.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private lateinit var binding: ActivityMainBinding

    private val menuNames = arrayOf(
        "Informasi Pemilihan Umum",
        "Form Entri Data Calon Pemilih",
        "Lihat Data",
//        "Keluar"
    )

    private val menuIcons = intArrayOf(
        android.R.drawable.ic_menu_info_details,
        android.R.drawable.ic_menu_edit,
        android.R.drawable.ic_menu_view,
//        R.drawable.ic_logout
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMenuList()
        setupLogoutButton()
    }

    private fun setupMenuList() {
        val listMenuDashboard = binding.listMenuDashboard
        val menuItems = ArrayList<HashMap<String, Any>>()

        for (index in menuNames.indices) {
            val item = HashMap<String, Any>()
            item["icon"] = menuIcons[index]
            item["name"] = menuNames[index]
            menuItems.add(item)
        }

        val adapter = SimpleAdapter(
            this,
            menuItems,
            R.layout.item_dashboard_menu,
            arrayOf("icon", "name"),
            intArrayOf(R.id.imgMenuIcon, R.id.tvMenuName)
        )

        listMenuDashboard.adapter = adapter
        listMenuDashboard.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> startActivity(Intent(this, InformasiPemilihanUmumActivity::class.java))
                1 -> startActivity(Intent(this, FormActivity::class.java))
                2 -> startActivity(Intent(this, ListDataPemilihActivity::class.java))
//                3 -> logout()
            }
        }
    }

    private fun setupLogoutButton() {
        binding.btnKeluar.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
