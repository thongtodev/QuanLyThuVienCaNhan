package com.example.quanlythuviencanhan

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class MainUserBookList : AppCompatActivity() {

    // ===== UI =====
    private lateinit var lv: ListView
    private lateinit var toolbar: MaterialToolbar

    // ===== DB =====
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao
    private lateinit var userBookDao: UserBookDao

    // ===== Adapter =====
    private lateinit var adapter: AdapterBookUser

    // ===== User =====
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_user_book_list)

        setControl()
        setEvent()
        loadData()
    }

    /** Ánh xạ view + init DB + lấy userId */
    private fun setControl() {
        lv = findViewById(R.id.lvUserBooks)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        db = AppDatabase.getInstance(this)
        bookDao = db.bookDao()
        userBookDao = db.userBookDao()

        // Lấy userId từ SharedPreferences
        userId = getSharedPreferences("login", MODE_PRIVATE).getInt("userId", -1)
        if (userId == -1) finish()
    }

    /** Event: back + click vào item mở chi tiết */
    private fun setEvent() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Danh sách sách"

        lv.setOnItemClickListener { _, _, position, _ ->
            val item = adapter.getItem(position) ?: return@setOnItemClickListener
            startActivity(
                Intent(this, MainBookDetailUser::class.java)
                    .putExtra("bookId", item.book.id)
            )
        }
    }

    /**
     * Load tất cả sách + lấy trạng thái đọc theo user_books để AdapterBookUser hiển thị.
     */
    private fun loadData() {
        val ds = bookDao.getAllWithTheLoai()

        // Map bookId -> status theo user (lấy từ user_books)
        val mapStatus: Map<Int, Int> = if (userId != -1) {
            userBookDao.getAllByUser(userId).associate { it.bookId to it.trangThaiDoc }
        } else {
            emptyMap()
        }

        // ✅ AdapterBookUser mới sẽ đọc status từ mapStatus
        adapter = AdapterBookUser(
            this,
            R.layout.item_book_user,
            ds.toMutableList(),
            mapStatus
        )
        lv.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadData()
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
