package com.example.quanlythuviencanhan

import android.app.AlertDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class MainTimKiemSach : AppCompatActivity() {

    // ===== Control =====
    private lateinit var edtKeyword: EditText
    private lateinit var actType: MaterialAutoCompleteTextView
    private lateinit var btnSearch: MaterialButton
    private lateinit var lvBooks: ListView

    // ===== Database =====
    private lateinit var bookDao: BookDao
    private lateinit var userBookDao: UserBookDao

    // ===== User =====
    private var userId: Int = -1

    // ===== Data =====
    private lateinit var adapterBook: AdapterBookView
    private val types = listOf("Tên sách", "Tác giả")
    private var selectedTypePos = 0

    // Map trạng thái theo user: bookId -> trangThaiDoc
    private var statusMap: Map<Int, Int> = emptyMap()

    // Lưu trạng thái tìm kiếm gần nhất để reload sau khi update status
    private var lastKeyword: String = ""
    private var isSearching: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_tim_kiem_sach)

        setControl()
        setEvent()
        loadAll()
    }

    /** Load tất cả sách + status theo user_books để hiển thị */
    private fun loadAll() {
        isSearching = false
        lastKeyword = ""

        val dsBook = bookDao.getAllWithTheLoai()
        statusMap = buildStatusMap()

        adapterBook = AdapterBookView(
            this,
            R.layout.item_book,
            dsBook.toMutableList(),
            statusMap
        )
        lvBooks.adapter = adapterBook
    }

    /** Load theo keyword + status theo user_books để hiển thị */
    private fun loadSearch(keyword: String) {
        isSearching = true
        lastKeyword = keyword

        val dsBook = if (selectedTypePos == 0) {
            bookDao.searchByNameWithTheLoai(keyword)
        } else {
            bookDao.searchByAuthorWithTheLoai(keyword)
        }

        statusMap = buildStatusMap()

        adapterBook = AdapterBookView(
            this,
            R.layout.item_book,
            dsBook.toMutableList(),
            statusMap
        )
        lvBooks.adapter = adapterBook
    }

    /** Tạo map bookId -> status theo user (từ user_books) */
    private fun buildStatusMap(): Map<Int, Int> {
        if (userId == -1) return emptyMap()
        return userBookDao.getAllByUser(userId).associate { it.bookId to it.trangThaiDoc }
    }

    private fun setControl() {
        edtKeyword = findViewById(R.id.edtKeyword)
        actType = findViewById(R.id.actType)
        btnSearch = findViewById(R.id.btnSearch)
        lvBooks = findViewById(R.id.lvBooks)

        val db = AppDatabase.getInstance(this)
        bookDao = db.bookDao()
        userBookDao = db.userBookDao()

        // Lấy userId từ SharedPreferences
        val pref = getSharedPreferences("login", MODE_PRIVATE)
        userId = pref.getInt("userId", -1)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
    }

    private fun setEvent() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Tìm kiếm sách (trạng thái theo user)"

        // Dropdown tìm theo
        actType.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, types))
        actType.setText(types[0], false)
        selectedTypePos = 0

        actType.setOnItemClickListener { _, _, position, _ ->
            selectedTypePos = position
        }

        // Search
        btnSearch.setOnClickListener {
            val keyword = edtKeyword.text.toString().trim()
            if (keyword.isEmpty()) {
                Toast.makeText(this, "Nhập từ khoá tìm kiếm", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            loadSearch(keyword)
        }

        // Long press: đổi trạng thái đọc theo USER (user_books)
        lvBooks.setOnItemLongClickListener { _, _, position, _ ->
            if (userId == -1) {
                Toast.makeText(this, "Bạn cần đăng nhập lại", Toast.LENGTH_SHORT).show()
                return@setOnItemLongClickListener true
            }

            val bookWithTL = adapterBook.getItem(position) ?: return@setOnItemLongClickListener true
            val bookId = bookWithTL.book.id

            val items = arrayOf("Chưa đọc", "Đang đọc", "Đã đọc")
            val currentStatus = (statusMap[bookId] ?: 0).coerceIn(0, 2)

            AlertDialog.Builder(this)
                .setTitle("Trạng thái đọc (của bạn)")
                .setSingleChoiceItems(items, currentStatus) { dialog, which ->
                    val status = which
                    val ngay = if (status == 2) System.currentTimeMillis() else null

                    val existed = userBookDao.get(userId, bookId)
                    if (existed == null) {
                        // Chưa có -> insert (coi như thêm vào thư viện của tôi)
                        userBookDao.addToMyLibrary(
                            UserBook(
                                userId = userId,
                                bookId = bookId,
                                trangThaiDoc = status,
                                ngayHoanThanh = ngay
                            )
                        )
                        Toast.makeText(this, "Đã thêm vào thư viện của bạn", Toast.LENGTH_SHORT).show()
                    } else {
                        // Có rồi -> update status
                        userBookDao.updateStatus(userId, bookId, status, ngay)
                        Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show()
                    }

                    // Reload list để update lại statusMap + UI
                    if (isSearching && lastKeyword.isNotEmpty()) loadSearch(lastKeyword) else loadAll()
                    dialog.dismiss()
                }
                .setNegativeButton("Huỷ", null)
                .show()

            true
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
