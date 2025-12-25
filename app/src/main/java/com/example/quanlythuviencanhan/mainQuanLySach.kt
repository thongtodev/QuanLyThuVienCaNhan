package com.example.quanlythuviencanhan

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.MaterialToolbar

class mainQuanLySach : AppCompatActivity() {

    // ===== UI =====
    lateinit var txtFormTitle: TextView
    lateinit var btnAdd: Button
    lateinit var lvBooks: ListView

    // ===== Database =====
    lateinit var db: AppDatabase
    lateinit var bookDao: BookDao

    // ===== Data =====
    lateinit var adapterBook: AdapterBook


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quan_ly_sach)

        db = AppDatabase.getInstance(this)
        bookDao = db.bookDao()

        setControl()
        setEvent()
        loadData()
    }

    // ================= CONTROL =================
    private fun setControl() {
        btnAdd = findViewById(R.id.btnAdd)
        lvBooks = findViewById(R.id.lvBooks)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
    }

    // ================= LOAD DATA =================
    private fun loadData() {
        val dsBook = bookDao.getAllWithTheLoai()
        adapterBook = AdapterBook(this, R.layout.item_book_crud, dsBook.toMutableList())
        lvBooks.adapter = adapterBook
    }

    // ================= EVENT =================
    private fun setEvent() {


        // Hiển thị nút back
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Quản lý sách"


        // ===== ADD =====
        btnAdd.setOnClickListener {
            startActivity(Intent(this, MainCrudSach::class.java))
            onResume()
        }


    }
    override fun onResume() {
        super.onResume()
        loadData() // luôn reload khi quay lại
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when(item.itemId) {
            android.R.id.home -> {
                finish() // quay về Activity trước
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


}
