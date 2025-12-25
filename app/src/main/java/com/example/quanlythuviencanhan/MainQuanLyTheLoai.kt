package com.example.quanlythuviencanhan

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.MaterialToolbar

class MainQuanLyTheLoai : AppCompatActivity() {

    private lateinit var btnAdd: Button
    private lateinit var lvTheLoai: ListView

    private lateinit var db: AppDatabase
    private lateinit var theLoaiDao: TheLoaiDao
    private lateinit var adapter: AdapterTheLoai

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quan_ly_the_loai)

        db = AppDatabase.getInstance(this)
        theLoaiDao = db.theLoaiDao()

        setControl()
        setEvent()
        loadData()
    }

    private fun setControl() {
        btnAdd = findViewById(R.id.btnAdd)
        lvTheLoai = findViewById(R.id.lvTheLoai)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
    }

    private fun setEvent() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Quản lý thể loại"

        btnAdd.setOnClickListener {
            startActivity(Intent(this, MainCrudTheloai::class.java))
        }
    }

    private fun loadData() {
        val ds = theLoaiDao.getAll().toMutableList()
        adapter = AdapterTheLoai(this, R.layout.item_cate, ds)
        lvTheLoai.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadData() // reload sau khi thêm/sửa
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
