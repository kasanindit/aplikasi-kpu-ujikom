package com.example.kpu_ujikom

import android.Manifest
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.kpu_ujikom.database.DatabaseHelper
import com.example.kpu_ujikom.databinding.ActivityFormBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Suppress("DEPRECATION")
class FormActivity : ComponentActivity() {
    private lateinit var binding: ActivityFormBinding
    private lateinit var dbHelper: DatabaseHelper

    private lateinit var edtTanggalPendataan: EditText
    private lateinit var edtAlamatRumah: EditText
    private lateinit var imgPendataan: ImageView
    private val selectedDate = Calendar.getInstance()
    private var fotoRumahPath = ""
    private var pendingCameraPhotoPath = ""

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (isGranted) {
            getUserLocation()
        } else {
            showMessage("Izin lokasi dibutuhkan untuk mengambil alamat rumah")
        }
    }

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { imageUri ->
        if (imageUri != null) {
            fotoRumahPath = saveImageUriToInternalStorage(imageUri) ?: imageUri.toString()
            imgPendataan.setImageURI(imageUri)
            imgPendataan.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { isSuccess ->
        if (isSuccess && pendingCameraPhotoPath.isNotBlank()) {
            fotoRumahPath = pendingCameraPhotoPath
            imgPendataan.setImageURI(Uri.fromFile(File(fotoRumahPath)))
            imgPendataan.scaleType = ImageView.ScaleType.CENTER_CROP
        } else {
            if (pendingCameraPhotoPath.isNotBlank()) {
                File(pendingCameraPhotoPath).delete()
                pendingCameraPhotoPath = ""
            }
            showMessage("Foto tidak jadi diambil")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        edtTanggalPendataan = binding.edtTanggalPendataan
        edtAlamatRumah = binding.edtAlamatRumah
        imgPendataan = binding.imgBuktiPendataan

        binding.btnBack.setOnClickListener {
            finish()
        }

        edtTanggalPendataan.setOnClickListener {
            showDatePicker()
        }

        binding.btnPilihGambar.setOnClickListener {
            showImageSourceDialog()
        }

        binding.btnOpenMap.setOnClickListener {
            checkLocationPermission()
        }

        binding.btnCekNik.setOnClickListener {
            cekNik()
        }

        binding.btnSimpan.setOnClickListener {
            validateForm()
        }
    }

    private fun cekNik(){
        val nik = binding.edtNik.text.toString().trim()

        if (nik.isBlank()) {
            binding.layoutHasilCekNik.visibility = View.GONE
            binding.edtNik.error = "NIK wajib diisi"
            return
        }

        val dataPemilih = dbHelper.getDataPemilihByNik(nik)

        if (dataPemilih == null) {
            binding.layoutHasilCekNik.visibility = View.GONE
            showMessage("NIK belum terdaftar")
            return
        }

        binding.tvCekNikNama.text = dataPemilih.namaLengkap
        binding.tvCekNikNomor.text = "NIK: ${dataPemilih.nik}"
        binding.tvCekNikDetail.text = "${dataPemilih.nomorHandphone} | ${dataPemilih.jenisKelamin}"
        binding.layoutHasilCekNik.visibility = View.VISIBLE

    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("id-ID"))
                edtTanggalPendataan.setText(formatter.format(selectedDate.time))
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Pilih dari Galeri", "Ambil Foto dengan Kamera")

        AlertDialog.Builder(this)
            .setTitle("Gambar Proses Pendataan")
            .setItems(options) { _, selectedIndex ->
                when (selectedIndex) {
                    0 -> imagePickerLauncher.launch("image/*")
                    1 -> openCameraForFullResolutionPhoto()
                }
            }
            .show()
    }

    private fun openCameraForFullResolutionPhoto() {
        val imageFile = createImageFile()
        pendingCameraPhotoPath = imageFile.absolutePath

        val imageUri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            imageFile
        )

        cameraLauncher.launch(imageUri)
    }

    private fun saveImageUriToInternalStorage(imageUri: Uri): String? {
        return try {
            val imageFile = createImageFile()
            contentResolver.openInputStream(imageUri)?.use { inputStream ->
                FileOutputStream(imageFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return null

            imageFile.absolutePath
        } catch (exception: IOException) {
            null
        }
    }

    private fun createImageFile(): File {
        val imageDirectory = File(filesDir, "foto_bukti")
        if (!imageDirectory.exists()) {
            imageDirectory.mkdirs()
        }

        return File(imageDirectory, "foto_bukti_${System.currentTimeMillis()}.jpg")
    }

    private fun checkLocationPermission() {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            getUserLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getUserLocation() {
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        val provider = getAvailableLocationProvider(locationManager)

        if (provider == null) {
            showMessage("Aktifkan GPS atau layanan lokasi terlebih dahulu")
            return
        }

        try {
            val lastLocation = getBestLastKnownLocation(locationManager)
            if (lastLocation != null) {
                showLocationResult(lastLocation)
            } else {
                requestSingleLocationUpdate(locationManager, provider)
            }
        } catch (exception: SecurityException) {
            showMessage("Izin lokasi belum diberikan")
        }
    }

    private fun getAvailableLocationProvider(locationManager: LocationManager): String? {
        return when {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> {
                LocationManager.GPS_PROVIDER
            }
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> {
                LocationManager.NETWORK_PROVIDER
            }
            else -> null
        }
    }

    private fun getBestLastKnownLocation(locationManager: LocationManager): Location? {
        val gpsLocation = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(this, "Izin lokasi dibutuhkan untuk fitur ini.", Toast.LENGTH_LONG).show()
                return null
            }
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } else {
            null
        }

        val networkLocation = if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } else {
            null
        }

        return when {
            gpsLocation == null -> networkLocation
            networkLocation == null -> gpsLocation
            gpsLocation.time >= networkLocation.time -> gpsLocation
            else -> networkLocation
        }
    }

    private fun requestSingleLocationUpdate(
        locationManager: LocationManager,
        provider: String
    ) {
        showMessage("Mengambil lokasi pengguna...")

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                showLocationResult(location)
            }

            override fun onProviderDisabled(provider: String) {
                showMessage("Provider lokasi tidak aktif")
            }
        }

        try {
            locationManager.requestSingleUpdate(provider, listener, mainLooper)
        } catch (exception: SecurityException) {
            showMessage("Izin lokasi belum diberikan")
        } catch (exception: IllegalArgumentException) {
            showMessage("Provider lokasi tidak tersedia")
        }
    }

    private fun showLocationResult(location: Location) {
        val latitude = location.latitude
        val longitude = location.longitude
        val coordinateText = formatCoordinate(latitude, longitude)
        val addressText = getAddressFromLocation(latitude, longitude)

        edtAlamatRumah.setText(
            if (addressText.isNotBlank()) {
                addressText
            } else {
                coordinateText
            }
        )

        showOpenNavigationDialog(latitude, longitude)
    }

    private fun formatCoordinate(latitude: Double, longitude: Double): String {
        return String.format(
            Locale.US,
            "Lat: %.6f\nLng: %.6f",
            latitude,
            longitude
        )
    }

    private fun getAddressFromLocation(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.forLanguageTag("id-ID"))
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            addresses?.firstOrNull()?.getAddressLine(0).orEmpty()
        } catch (exception: IOException) {
            ""
        } catch (exception: IllegalArgumentException) {
            ""
        }
    }

    private fun showOpenNavigationDialog(latitude: Double, longitude: Double) {
        AlertDialog.Builder(this)
            .setTitle("Lokasi berhasil diambil")
            .setMessage("Alamat sudah diisi. Buka navigasi di Google Maps?")
            .setPositiveButton("Buka Maps") { _, _ ->
                openGoogleMapsNavigation(latitude, longitude)
            }
            .setNegativeButton("Nanti", null)
            .show()
    }

    private fun openGoogleMapsNavigation(latitude: Double, longitude: Double) {
        val navigationUri = Uri.parse("google.navigation:q=$latitude,$longitude")
        val navigationIntent = Intent(Intent.ACTION_VIEW, navigationUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (navigationIntent.resolveActivity(packageManager) != null) {
            startActivity(navigationIntent)
        } else {
            val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
            startActivity(Intent(Intent.ACTION_VIEW, geoUri))
        }
    }

    private fun validateForm() {
        val edtNik = binding.edtNik
        val edtNamaLengkap = binding.edtNamaLengkap
        val edtNomorHandphone = binding.edtNomorHandphone
        val rgJenisKelamin = binding.rgJenisKelamin

        when {
            edtNik.text.isNullOrBlank() -> edtNik.error = "NIK wajib diisi"
            edtNamaLengkap.text.isNullOrBlank() -> edtNamaLengkap.error = "Nama lengkap wajib diisi"
            edtNomorHandphone.text.isNullOrBlank() -> edtNomorHandphone.error = "Nomor handphone wajib diisi"
            rgJenisKelamin.checkedRadioButtonId == -1 -> showMessage("Pilih jenis kelamin")
            edtTanggalPendataan.text.isNullOrBlank() -> edtTanggalPendataan.error = "Tanggal pendataan wajib diisi"
            edtAlamatRumah.text.isNullOrBlank() -> edtAlamatRumah.error = "Alamat rumah wajib diisi"
            else -> {
                 submitForm()
            }
        }
    }

    private fun submitForm(){
        val nik = binding.edtNik.text.toString().trim()
        val namaLengkap = binding.edtNamaLengkap.text.toString().trim()
        val nomorHandphone = binding.edtNomorHandphone.text.toString().trim()
        val tanggal = binding.edtTanggalPendataan.text.toString().trim()
        val alamat = binding.edtAlamatRumah.text.toString().trim()

        val selectedId = binding.rgJenisKelamin.checkedRadioButtonId
        val selectedRadioButton = findViewById<RadioButton>(selectedId)
        val jenisKelamin = selectedRadioButton.text.toString()

        val isInserted = dbHelper.insertData(
            nik = nik,
            nama = namaLengkap,
            noHp = nomorHandphone,
            jenisKelamin = jenisKelamin,
            tanggal = tanggal,
            alamat = alamat,
            pathGambar = fotoRumahPath
        )

        if (isInserted) {
            Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, DetailPemilihActivity::class.java).apply {
                putExtra(DetailPemilihActivity.EXTRA_NIK, nik)
            }

            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Gagal menyimpan data! NIK sudah terdaftar.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
