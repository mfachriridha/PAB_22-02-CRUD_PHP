package com.example.pab_22_02

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class SecondActivity : AppCompatActivity() {
    private val readUrl = "http://192.168.50.20/PAB_2026_CRUD/read.php"
    private val deleteUrl = "http://192.168.50.20/PAB_2026_CRUD/delete.php"
    private val dataList = mutableListOf<JSONObject>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val listview = findViewById<ListView>(R.id.list_mhs)
        val btnTambah = findViewById<Button>(R.id.btn_tambah)

        btnTambah.setOnClickListener {
            startActivity(Intent(this, AddActivity::class.java))
        }

        listview.setOnItemClickListener { _, _, position, _ ->
            val item = dataList[position]
            val id = item.getString("id")
            val nama = item.getString("nama")
            val nim = item.getString("nim")
            val jurusan = item.getString("jurusan")

            AlertDialog.Builder(this)
                .setTitle("Pilih Aksi")
                .setMessage("$nama - $nim")
                .setPositiveButton("Edit") { _, _ ->
                    val intent = Intent(this, UpdateActivity::class.java)
                    intent.putExtra("id", id)
                    intent.putExtra("nama", nama)
                    intent.putExtra("nim", nim)
                    intent.putExtra("jurusan", jurusan)
                    startActivity(intent)
                }
                .setNegativeButton("Hapus") { _, _ ->
                    deleteData(id, position)
                }
                .show()
        }

        loadData(listview)
    }

    override fun onResume() {
        super.onResume()
        loadData(findViewById(R.id.list_mhs))
    }

    private fun loadData(listview: ListView) {
        val queue = Volley.newRequestQueue(this)
        val request = StringRequest(readUrl,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    dataList.clear()
                    val items = mutableListOf<String>()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        dataList.add(obj)
                        items.add("${obj.getString("nama")}\n${obj.getString("nim")} - ${obj.getString("jurusan")}")
                    }
                    listview.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
                } catch (e: Exception) {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                val msg = if (error.networkResponse != null) {
                    "HTTP ${error.networkResponse.statusCode}: ${String(error.networkResponse.data)}"
                } else {
                    error.message ?: "Tidak bisa reach server"
                }
                Toast.makeText(this, "Gagal: $msg", Toast.LENGTH_LONG).show()
            }
        )
        queue.add(request)
    }

    private fun deleteData(id: String, position: Int) {
        val queue = Volley.newRequestQueue(this)
        val request = object : StringRequest(Request.Method.POST, deleteUrl,
            { response ->
                if (response.contains("success")) {
                    Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
                    loadData(findViewById(R.id.list_mhs))
                } else {
                    Toast.makeText(this, "Gagal hapus: $response", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Gagal: ${error.message ?: "Network error"}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                return mapOf("id" to id)
            }
        }
        queue.add(request)
    }
}
