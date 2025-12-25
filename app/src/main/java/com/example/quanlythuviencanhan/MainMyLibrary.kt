package com.example.quanlythuviencanhan

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class MainMyLibrary : AppCompatActivity() {

    // ===================== UI =====================
    private lateinit var lv: ListView
    private lateinit var toolbar: MaterialToolbar

    // ===================== Database =====================
    private lateinit var db: AppDatabase

    // ===================== Adapter =====================
    private lateinit var adapter: AdapterMyLibrary

    // ===================== User =====================
    private var userId: Int = -1                  // ID user hiện tại (lấy từ SharedPreferences)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_user_book_list)

        // Ánh xạ view + init DB + lấy userId
        setControl()

        // Gắn sự kiện click/long click cho ListView
        setEvent()

        // Nếu lấy được userId hợp lệ thì load danh sách ban đầu
        if (userId != -1) loadData()
    }


    private fun setControl() {
        // Setup toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // hiện nút back (mũi tên)
        supportActionBar?.title = "Thư viện của tôi"

        // Ánh xạ ListView
        lv = findViewById(R.id.lvUserBooks)

        // Init DB
        db = AppDatabase.getInstance(this)

        // Lấy userId hiện tại
        userId = getSharedPreferences("login", MODE_PRIVATE).getInt("userId", -1)

        // Nếu không có userId => không xác định user, thoát để tránh lỗi query DB
        if (userId == -1) finish()
    }

    /**
     * setEvent():
     * - Click item: mở màn chi tiết sách (MainBookDetailUser) theo bookId
     */
    private fun setEvent() {

        // ===================== CLICK ITEM =====================
        // Click: mở chi tiết sách
        lv.setOnItemClickListener { _, _, pos, _ ->
            // Lấy item tại vị trí pos từ adapter
            val item = adapter.getItem(pos) ?: return@setOnItemClickListener

            // Mở màn chi tiết sách cho user
            val i = Intent(this, MainBookDetailUser::class.java)
            i.putExtra("bookId", item.book.id) // truyền bookId qua intent
            startActivity(i)
        }

        // ===================== LONG CLICK ITEM =====================
        // Long press: hiện menu thao tác nhanh
        lv.setOnItemLongClickListener { _, _, pos, _ ->
            val item = adapter.getItem(pos) ?: return@setOnItemLongClickListener true

            // Danh sách lựa chọn thao tác khi giữ lâu
            val actions = arrayOf("Đổi trạng thái đọc", "Xoá khỏi thư viện")

            AlertDialog.Builder(this)
                .setTitle(item.book.tenSach) // title dialog: tên sách
                .setItems(actions) { _, which ->
                    when (which) {
                        0 -> showUpdateStatusDialog(item) // đổi trạng thái đọc
                        1 -> showDeleteDialog(item)       // xoá khỏi thư viện
                    }
                }
                .show()

            true // trả true để báo đã xử lý long click
        }
    }

    /**
     * Dialog đổi trạng thái đọc cho sách trong thư viện riêng của user.\
     */
    private fun showUpdateStatusDialog(item: BookWithTheLoaiUserStatus) {
        val statuses = arrayOf("Chưa đọc", "Đang đọc", "Đã đọc")

        // trạng thái hiện tại lấy từ bảng user_books (0..2)
        val current = item.userTrangThaiDoc.coerceIn(0, 2)

        AlertDialog.Builder(this)
            .setTitle("Trạng thái đọc")
            .setSingleChoiceItems(statuses, current) { dialog, which ->
                val newStatus = which

                // Nếu "Đã đọc" thì lưu ngày hoàn thành, ngược lại null
                val ngay = if (newStatus == 2) System.currentTimeMillis() else null

                // Update bảng user_books theo (userId, bookId)
                db.userBookDao().updateStatus(userId, item.book.id, newStatus, ngay)

                Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show()

                // Reload danh sách để thấy trạng thái mới trong list
                loadData()

                // Đóng dialog sau khi chọn xong
                dialog.dismiss()
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }

    private fun showDeleteDialog(item: BookWithTheLoaiUserStatus) {
        AlertDialog.Builder(this)
            .setTitle("Xoá khỏi thư viện?")
            .setMessage("Bạn muốn xoá \"${item.book.tenSach}\" khỏi thư viện của bạn không?")
            .setPositiveButton("Xoá") { _, _ ->
                // Xoá record user_books
                db.userBookDao().removeFromMyLibrary(userId, item.book.id)

                Toast.makeText(this, "Đã xoá khỏi thư viện", Toast.LENGTH_SHORT).show()

                // Reload danh sách sau khi xoá
                loadData()
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }

    /**
     * gọi loadData() để đảm bảo list luôn mới nhất.
     */
    override fun onResume() {
        super.onResume()
        if (userId != -1) loadData()
    }

    /**
     * Load danh sách "Thư viện của tôi" từ DB:
     */
    private fun loadData() {
        val ds = db.userBookDao().getMyLibrary(userId).toMutableList()
        adapter = AdapterMyLibrary(this, R.layout.item_book_user, ds)
        lv.adapter = adapter
    }

    /**
     * Bắt sự kiện nút back trên actionbar (android.R.id.home)
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
