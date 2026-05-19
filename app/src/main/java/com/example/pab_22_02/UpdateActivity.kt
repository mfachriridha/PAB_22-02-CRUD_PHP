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

class UpdateActivity : AppCompatActivity() {
    private val url = "http://192.168.50.20/PAB_2026_CRUD/update.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update)

        val etNama = findViewById<EditText>(R.id.et_nama)
        val etNim = findViewById<EditText>(R.id.et_nim)
        val etJurusan = findViewById<EditText>(R.id.et_jurusan)
        val btnUpdate = findViewById<Button>(R.id.btn_update)

        val id = intent.getStringExtra("id") ?: return
        etNama.setText(intent.getStringExtra("nama"))
        etNim.setText(intent.getStringExtra("nim"))
        etJurusan.setText(intent.getStringExtra("jurusan"))

        btnUpdate.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()
            val jurusan = etJurusan.text.toString()

            if (nama.isEmpty() || nim.isEmpty() || jurusan.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Semua field harus diisi!")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }

            btnUpdate.isEnabled = false
            btnUpdate.text = "Menyimpan..."

            val queue = Volley.newRequestQueue(this)
            val request = object : StringRequest(Request.Method.POST, url,
                { response ->
                    btnUpdate.isEnabled = true
                    btnUpdate.text = "Update"
                    if (response.contains("success")) {
                        AlertDialog.Builder(this)
                            .setTitle("Sukses")
                            .setMessage("Data berhasil diupdate")
                            .setPositiveButton("OK") { _, _ -> finish() }
                            .show()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("Gagal: $response")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                },
                { error ->
                    btnUpdate.isEnabled = true
                    btnUpdate.text = "Update"
                    val msg = if (error.networkResponse != null) {
                        "HTTP ${error.networkResponse.statusCode}: ${String(error.networkResponse.data)}"
                    } else {
                        error.message ?: "Tidak bisa reach server"
                    }
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("Gagal: $msg")
                        .setPositiveButton("OK", null)
                        .show()
                }
            ) {
                override fun getParams(): Map<String, String> {
                    return mapOf("id" to id, "nama" to nama, "nim" to nim, "jurusan" to jurusan)
                }
            }
            queue.add(request)
        }
    }
}
