package com.example.pab_22_02

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class AddActivity : AppCompatActivity() {
    private val url = "http://192.168.50.20/PAB_2026_CRUD/create.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)

        val etNama = findViewById<EditText>(R.id.et_nama)
        val etNim = findViewById<EditText>(R.id.et_nim)
        val etJurusan = findViewById<EditText>(R.id.et_jurusan)
        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnSimpan = findViewById<Button>(R.id.btn_simpan)

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()
            val jurusan = etJurusan.text.toString()
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (nama.isEmpty() || nim.isEmpty() || jurusan.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSimpan.isEnabled = false
            btnSimpan.text = "Menyimpan..."

            val queue = Volley.newRequestQueue(this)
            val request = object : StringRequest(Request.Method.POST, url,
                { response ->
                    btnSimpan.isEnabled = true
                    btnSimpan.text = "Simpan"
                    if (response.contains("success")) {
                        AlertDialog.Builder(this)
                            .setTitle("Sukses")
                            .setMessage("Data berhasil disimpan")
                            .setPositiveButton("OK") { _, _ -> finish() }
                            .show()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("Gagal: username mungkin sudah digunakan")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                },
                { error ->
                    btnSimpan.isEnabled = true
                    btnSimpan.text = "Simpan"
                    val msg = error.message ?: "Network error"
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("Gagal: $msg")
                        .setPositiveButton("OK", null)
                        .show()
                }
            ) {
                override fun getParams(): Map<String, String> {
                    return mapOf("nama" to nama, "nim" to nim, "jurusan" to jurusan, "username" to username, "password" to password)
                }
            }
            queue.add(request)
        }
    }
}
