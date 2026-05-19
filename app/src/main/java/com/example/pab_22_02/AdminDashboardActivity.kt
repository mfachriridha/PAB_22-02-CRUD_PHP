package com.example.pab_22_02

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class AdminDashboardActivity : AppCompatActivity() {

    private val readUrl = "http://192.168.50.20/PAB_2026_CRUD/read.php"
    private val dataList = mutableListOf<JSONObject>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val listview = findViewById<ListView>(R.id.list_mahasiswa)
        findViewById<Button>(R.id.btn_tambah).setOnClickListener {
            startActivity(Intent(this, AddActivity::class.java))
        }
        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finishAffinity()
        }

        listview.setOnItemClickListener { _, _, position, _ ->
            val item = dataList[position]
            val i = Intent(this, AdminEditStudentActivity::class.java)
            i.putExtra("id", item.getString("id"))
            i.putExtra("nama", item.getString("nama"))
            i.putExtra("nim", item.getString("nim"))
            i.putExtra("jurusan", item.getString("jurusan"))
            startActivity(i)
        }

        loadData(listview)
    }

    override fun onResume() {
        super.onResume()
        loadData(findViewById(R.id.list_mahasiswa))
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
                } catch (_: Exception) {}
            },
            { error ->
                Toast.makeText(this, "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(request)
    }
}
