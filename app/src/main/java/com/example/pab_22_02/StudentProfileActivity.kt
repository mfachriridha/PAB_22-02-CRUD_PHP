package com.example.pab_22_02

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import java.io.ByteArrayOutputStream

class StudentProfileActivity : AppCompatActivity() {

    private var mahasiswaId = ""
    private var selectedImage: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_profile)

        mahasiswaId = intent.getStringExtra("id") ?: return

        val ivProfile = findViewById<ImageView>(R.id.iv_profile)
        val etNama = findViewById<EditText>(R.id.et_nama)
        val etNim = findViewById<EditText>(R.id.et_nim)
        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnChangePhoto = findViewById<Button>(R.id.btn_change_photo)
        val btnSimpan = findViewById<Button>(R.id.btn_simpan)

        loadProfile(etNama, etNim, etUsername, ivProfile)

        btnChangePhoto.setOnClickListener {
            val i = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(i, 200)
        }

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (username.isEmpty()) {
                Toast.makeText(this, "Username harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSimpan.isEnabled = false
            btnSimpan.text = "Menyimpan..."

            val queue = Volley.newRequestQueue(this)
            val request = object : StringRequest(Request.Method.POST,
                "http://192.168.50.20/PAB_2026_CRUD/update_profile.php",
                { response ->
                    btnSimpan.isEnabled = true
                    btnSimpan.text = "Simpan"
                    if (response.contains("success")) {
                        AlertDialog.Builder(this)
                            .setTitle("Sukses")
                            .setMessage("Profil diperbarui")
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
                    val params = mutableMapOf<String, String>()
                    params["id"] = mahasiswaId
                    params["username"] = username
                    if (password.isNotEmpty()) params["password"] = password
                    if (selectedImage != null) {
                        val baos = ByteArrayOutputStream()
                        selectedImage!!.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                        params["profile_photo"] = android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.DEFAULT)
                    }
                    return params
                }
            }
            queue.add(request)
        }
    }

    @Deprecated("Use registerForActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 200 && resultCode == RESULT_OK && data?.data != null) {
            val inputStream = contentResolver.openInputStream(data.data!!)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            selectedImage = Bitmap.createScaledBitmap(bitmap, 512, 512, true)
            findViewById<ImageView>(R.id.iv_profile).setImageBitmap(selectedImage)
        }
    }

    private fun loadProfile(etNama: EditText, etNim: EditText, etUsername: EditText, ivProfile: ImageView) {
        val queue = Volley.newRequestQueue(this)
        val url = "http://192.168.50.20/PAB_2026_CRUD/get_profile.php?id=$mahasiswaId"
        val request = StringRequest(url,
            { response ->
                try {
                    val obj = org.json.JSONObject(response)
                    etNama.setText(obj.getString("nama"))
                    etNim.setText(obj.getString("nim"))
                    etUsername.setText(obj.getString("username"))
                    if (!obj.isNull("profile_photo") && obj.getString("profile_photo").isNotEmpty()) {
                        val imgUrl = "http://192.168.50.20/PAB_2026_CRUD/get_file.php?type=photo&id=$mahasiswaId"
                        com.android.volley.toolbox.ImageRequest(imgUrl,
                            { bitmap -> ivProfile.setImageBitmap(bitmap) },
                            0, 0, ImageView.ScaleType.CENTER_CROP, null,
                            { }
                        ).also { queue.add(it) }
                    }
                } catch (_: Exception) {}
            },
            { }
        )
        queue.add(request)
    }
}
