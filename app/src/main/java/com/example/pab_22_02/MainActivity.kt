package com.example.pab_22_02

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private val loginUrl = "http://192.168.50.20/PAB_2026_CRUD/login.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username & password harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Login..."

            val queue = Volley.newRequestQueue(this)
            val request = object : StringRequest(Request.Method.POST, loginUrl,
                { response ->
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"
                    try {
                        val obj = JSONObject(response)
                        if (obj.getString("status") == "success") {
                            when (obj.getString("role")) {
                                "admin" -> startActivity(Intent(this, AdminDashboardActivity::class.java))
                                "mahasiswa" -> {
                                    val i = Intent(this, StudentDashboardActivity::class.java)
                                    i.putExtra("id", obj.getString("id"))
                                    i.putExtra("nama", obj.getString("nama"))
                                    startActivity(i)
                                }
                            }
                            finish()
                        } else {
                            Toast.makeText(this, "Username atau password salah", Toast.LENGTH_SHORT).show()
                        }
                    } catch (_: Exception) {
                        Toast.makeText(this, "Error response", Toast.LENGTH_SHORT).show()
                    }
                },
                { error ->
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"
                    Toast.makeText(this, "Gagal: ${error.message ?: "Network error"}", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): Map<String, String> {
                    return mapOf("username" to username, "password" to password)
                }
            }
            queue.add(request)
        }
    }
}
