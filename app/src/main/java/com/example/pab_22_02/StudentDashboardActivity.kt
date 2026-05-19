package com.example.pab_22_02

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.ImageRequest
import com.android.volley.toolbox.Volley

class StudentDashboardActivity : AppCompatActivity() {

    private var mahasiswaId = ""
    private var nama = ""
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        mahasiswaId = intent.getStringExtra("id") ?: ""
        nama = intent.getStringExtra("nama") ?: ""

        val tvWelcome = findViewById<TextView>(R.id.tv_welcome)
        tvWelcome.text = "Selamat Datang, $nama!"

        loadProfilePhoto()

        findViewById<Button>(R.id.btn_edit_profile).setOnClickListener {
            val i = Intent(this, StudentProfileActivity::class.java)
            i.putExtra("id", mahasiswaId)
            startActivity(i)
        }

        findViewById<Button>(R.id.btn_upload_cv).setOnClickListener {
            val i = Intent(Intent.ACTION_GET_CONTENT)
            i.type = "application/pdf"
            startActivityForResult(Intent.createChooser(i, "Pilih CV"), 100)
        }

        findViewById<Button>(R.id.btn_view_cv).setOnClickListener {
            val url = "http://192.168.50.20/PAB_2026_CRUD/get_file.php?type=cv&id=$mahasiswaId"
            val i = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(i)
        }

        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }
    }

    private fun loadProfilePhoto() {
        val ivProfile = findViewById<ImageView>(R.id.iv_profile)
        val queue = Volley.newRequestQueue(this)
        val imgUrl = "http://192.168.50.20/PAB_2026_CRUD/get_file.php?type=photo&id=$mahasiswaId"
        val request = ImageRequest(imgUrl,
            { bitmap -> ivProfile.setImageBitmap(bitmap) },
            120, 120, ImageView.ScaleType.CENTER_CROP, null,
            { }
        )
        queue.add(request)
    }

    override fun onResume() {
        super.onResume()
        loadProfilePhoto()
    }

    @Deprecated("Use registerForActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data?.data != null) {
            uploadCv(data.data!!)
        }
    }

    private fun uploadCv(uri: Uri) {
        val pd = ProgressDialog(this)
        pd.setTitle("Upload CV")
        pd.setMessage("Sedang mengupload...")
        pd.setCancelable(false)
        pd.show()

        Thread {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@Thread
                inputStream.close()

                if (bytes.size > 2 * 1024 * 1024) {
                    mainHandler.post {
                        pd.dismiss()
                        Toast.makeText(this@StudentDashboardActivity, "File terlalu besar (max 2MB)", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                val boundary = "Boundary" + System.currentTimeMillis()
                val url = java.net.URL("http://192.168.50.20/PAB_2026_CRUD/upload_cv.php")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 30000
                conn.readTimeout = 30000
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

                val output = conn.outputStream
                val writer = java.io.OutputStreamWriter(output)

                writer.write("--$boundary\r\n")
                writer.write("Content-Disposition: form-data; name=\"id\"\r\n\r\n")
                writer.write("$mahasiswaId\r\n")

                writer.write("--$boundary\r\n")
                writer.write("Content-Disposition: form-data; name=\"cv_file\"; filename=\"cv.pdf\"\r\n")
                writer.write("Content-Type: application/pdf\r\n\r\n")
                writer.flush()
                output.write(bytes)
                output.write("\r\n--$boundary--\r\n".toByteArray())
                output.flush()
                output.close()

                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()

                mainHandler.post {
                    pd.dismiss()
                    if (response.contains("success")) {
                        AlertDialog.Builder(this@StudentDashboardActivity)
                            .setTitle("Sukses")
                            .setMessage("CV berhasil diupload")
                            .setPositiveButton("OK", null)
                            .show()
                    } else {
                        AlertDialog.Builder(this@StudentDashboardActivity)
                            .setTitle("Gagal")
                            .setMessage("Gagal upload CV. Pastikan file PDF valid.")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    pd.dismiss()
                    AlertDialog.Builder(this@StudentDashboardActivity)
                        .setTitle("Error")
                        .setMessage("Gagal: ${e.message}")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }.start()
    }
}
