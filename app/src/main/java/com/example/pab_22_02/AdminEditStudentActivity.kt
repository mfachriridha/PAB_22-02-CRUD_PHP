package com.example.pab_22_02

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class AdminEditStudentActivity : AppCompatActivity() {

    private var mahasiswaId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_edit_student)

        mahasiswaId = intent.getStringExtra("id") ?: return

        val ivProfile = findViewById<ImageView>(R.id.iv_profile)
        val etNama = findViewById<EditText>(R.id.et_nama)
        val etNim = findViewById<EditText>(R.id.et_nim)
        val etJurusan = findViewById<EditText>(R.id.et_jurusan)
        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnCv = findViewById<Button>(R.id.btn_cv)
        val btnSimpan = findViewById<Button>(R.id.btn_simpan)
        val btnHapus = findViewById<Button>(R.id.btn_hapus)

        etNama.setText(intent.getStringExtra("nama"))
        etNim.setText(intent.getStringExtra("nim"))
        etJurusan.setText(intent.getStringExtra("jurusan"))

        val queue = Volley.newRequestQueue(this)

        val imgUrl = "http://192.168.50.20/PAB_2026_CRUD/get_file.php?type=photo&id=$mahasiswaId"
        com.android.volley.toolbox.ImageRequest(imgUrl,
            { bitmap -> ivProfile.setImageBitmap(bitmap) },
            300, 300, ImageView.ScaleType.CENTER_CROP, null,
            { }
        ).also { queue.add(it) }

        val profileUrl = "http://192.168.50.20/PAB_2026_CRUD/get_profile.php?id=$mahasiswaId"
        val profileReq = StringRequest(profileUrl,
            { response ->
                try {
                    val obj = org.json.JSONObject(response)
                    etUsername.setText(obj.optString("username", ""))
                } catch (_: Exception) {}
            }, { })
        queue.add(profileReq)

        btnCv.setOnClickListener {
            val url = android.net.Uri.parse("http://192.168.50.20/PAB_2026_CRUD/get_file.php?type=cv&id=$mahasiswaId")
            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url))
        }

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()
            val jurusan = etJurusan.text.toString()
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (nama.isEmpty() || nim.isEmpty() || jurusan.isEmpty() || username.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSimpan.isEnabled = false
            btnSimpan.text = "Menyimpan..."

            val request = object : StringRequest(Request.Method.POST,
                "http://192.168.50.20/PAB_2026_CRUD/admin_update_mahasiswa.php",
                { response ->
                    btnSimpan.isEnabled = true
                    btnSimpan.text = "Simpan"
                    if (response.contains("success")) {
                        AlertDialog.Builder(this)
                            .setTitle("Sukses")
                            .setMessage("Data diupdate")
                            .setPositiveButton("OK") { _, _ -> finish() }
                            .show()
                    } else {
                        Toast.makeText(this, "Gagal: username sudah digunakan", Toast.LENGTH_SHORT).show()
                    }
                },
                { error ->
                    btnSimpan.isEnabled = true
                    btnSimpan.text = "Simpan"
                    Toast.makeText(this, "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = mutableMapOf("id" to mahasiswaId, "nama" to nama, "nim" to nim, "jurusan" to jurusan, "username" to username)
                    if (password.isNotEmpty()) params["password"] = password
                    return params
                }
            }
            queue.add(request)
        }

        btnHapus.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Mahasiswa")
                .setMessage("Yakin ingin menghapus?")
                .setPositiveButton("Hapus") { _, _ ->
                    val req = object : StringRequest(Request.Method.POST,
                        "http://192.168.50.20/PAB_2026_CRUD/delete.php",
                        { response ->
                            if (response.contains("success")) {
                                AlertDialog.Builder(this)
                                    .setTitle("Sukses")
                                    .setMessage("Data dihapus")
                                    .setPositiveButton("OK") { _, _ -> finish() }
                                    .show()
                            } else {
                                Toast.makeText(this, "Gagal hapus", Toast.LENGTH_SHORT).show()
                            }
                        },
                        { error ->
                            Toast.makeText(this, "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        override fun getParams() = mapOf("id" to mahasiswaId)
                    }
                    queue.add(req)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
