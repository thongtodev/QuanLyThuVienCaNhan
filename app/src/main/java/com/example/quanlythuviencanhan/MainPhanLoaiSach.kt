package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class MainPhanLoaiSach : AppCompatActivity() {

    // ===== Control =====
    lateinit var actTheLoai: MaterialAutoCompleteTextView
    lateinit var lvBooks: ListView

    // ===== Database =====
    lateinit var bookDao: BookDao
    lateinit var theLoaiDao: TheLoaiDao

    // ===== Data =====
    lateinit var dsTheLoai: List<TheLoai>
    lateinit var adapterBook: AdapterBookView

    // Lưu danh sách tên thể loại để dùng lại
    private lateinit var dsTenTheLoai: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_phan_loai_sach)

        setControl()
        setEvent()
    }

    private fun setControl() {
        actTheLoai = findViewById(R.id.actTheLoai)
        lvBooks = findViewById(R.id.lvBooks)

        val db = AppDatabase.getInstance(this)
        bookDao = db.bookDao()
        theLoaiDao = db.theLoaiDao()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
    }

    private fun setEvent() {
        // Nút back
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Phân loại sách"

        // 1) Lấy danh sách thể loại từ DB
        dsTheLoai = theLoaiDao.getAll()

        // 2) Đổ lên dropdown
        val temp = mutableListOf("Tất cả")
        temp.addAll(dsTheLoai.map { it.tenTheLoai })
        dsTenTheLoai = temp

        val adapterDropDown = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            dsTenTheLoai
        )
        actTheLoai.setAdapter(adapterDropDown)

        // Set mặc định và load list lần đầu
        actTheLoai.setText("Tất cả", false)
        loadBooksByPosition(0)

        // 3) Bắt sự kiện chọn item
        actTheLoai.setOnItemClickListener { _, _, position, _ ->
            loadBooksByPosition(position)
        }
    }

    private fun loadBooksByPosition(position: Int) {
        val dsBook = if (position == 0) {
            bookDao.getAllWithTheLoai()
        } else {
            val theLoaiId = dsTheLoai[position - 1].id
            bookDao.getByTheLoaiWithTheLoai(theLoaiId)
        }

        adapterBook = AdapterBookView(
            this@MainPhanLoaiSach,
            R.layout.item_book,
            dsBook.toMutableList()
        )
        lvBooks.adapter = adapterBook
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
