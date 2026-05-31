package com.example.kpu_ujikom.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.kpu_ujikom.model.DataPemilih

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "PendataanDB.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_NAME = "data_pemilih"

        // field
        private const val COLUMN_NIK = "nik"
        private const val COLUMN_NAMA = "nama_lengkap"
        private const val COLUMN_NO_HP = "nomor_hp"
        private const val COLUMN_JENIS_KELAMIN = "jenis_kelamin"
        private const val COLUMN_TANGGAL = "tanggal_pendataan"
        private const val COLUMN_ALAMAT = "alamat_rumah"
        private const val COLUMN_GAMBAR_PATH = "gambar_path"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_NIK TEXT PRIMARY KEY, "
                + "$COLUMN_NAMA TEXT, "
                + "$COLUMN_NO_HP TEXT, "
                + "$COLUMN_JENIS_KELAMIN TEXT, "
                + "$COLUMN_TANGGAL TEXT, "
                + "$COLUMN_ALAMAT TEXT, "
                + "$COLUMN_GAMBAR_PATH TEXT)")

        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertData(
        nik: String,
        nama: String,
        noHp: String,
        jenisKelamin: String,
        tanggal: String,
        alamat: String,
        pathGambar: String
    ): Boolean {
        val db = this.writableDatabase

        val contentValues = ContentValues().apply {
            put(COLUMN_NIK, nik)
            put(COLUMN_NAMA, nama)
            put(COLUMN_NO_HP, noHp)
            put(COLUMN_JENIS_KELAMIN, jenisKelamin)
            put(COLUMN_TANGGAL, tanggal)
            put(COLUMN_ALAMAT, alamat)
            put(COLUMN_GAMBAR_PATH, pathGambar)
        }

        val result = db.insert(TABLE_NAME, null, contentValues)
        db.close()

        return result != -1L
    }

    fun isDataPemilihExists(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_NIK FROM $TABLE_NAME LIMIT 1", null)
        val exists = cursor.moveToFirst()

        cursor.close()
        db.close()

        return exists
    }

    fun getAllDataPemilih(): List<DataPemilih> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            arrayOf(
                COLUMN_NIK,
                COLUMN_NAMA,
                COLUMN_NO_HP,
                COLUMN_JENIS_KELAMIN,
                COLUMN_TANGGAL,
                COLUMN_ALAMAT,
                COLUMN_GAMBAR_PATH
            ),
            null,
            null,
            null,
            null,
//            "$COLUMN_NAMA ASC"
            "rowid DESC"
        )


        val pemilihList = mutableListOf<DataPemilih>()
        while (cursor.moveToNext()) {
            pemilihList.add(cursor.toDataPemilih())
        }

        cursor.close()
        db.close()

        return pemilihList
    }

    fun getDataPemilihByNik(nik: String): DataPemilih? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            arrayOf(
                COLUMN_NIK,
                COLUMN_NAMA,
                COLUMN_NO_HP,
                COLUMN_JENIS_KELAMIN,
                COLUMN_TANGGAL,
                COLUMN_ALAMAT,
                COLUMN_GAMBAR_PATH
            ),
            "$COLUMN_NIK = ?",
            arrayOf(nik),
            null,
            null,
            null,
            "1"
        )

        val dataPemilih = if (cursor.moveToFirst()) {
            cursor.toDataPemilih()
        } else {
            null
        }

        cursor.close()
        db.close()

        return dataPemilih
    }

    fun getDataPemilih(): DataPemilih? {
        return getAllDataPemilih().firstOrNull()
    }

    private fun android.database.Cursor.toDataPemilih(): DataPemilih {
        return DataPemilih(
            nik = getString(getColumnIndexOrThrow(COLUMN_NIK)),
            namaLengkap = getString(getColumnIndexOrThrow(COLUMN_NAMA)),
            nomorHandphone = getString(getColumnIndexOrThrow(COLUMN_NO_HP)),
            jenisKelamin = getString(getColumnIndexOrThrow(COLUMN_JENIS_KELAMIN)),
            tanggalPendataan = getString(getColumnIndexOrThrow(COLUMN_TANGGAL)),
            alamatRumah = getString(getColumnIndexOrThrow(COLUMN_ALAMAT)),
            gambarPendataan = getString(getColumnIndexOrThrow(COLUMN_GAMBAR_PATH))
        )
    }
}
