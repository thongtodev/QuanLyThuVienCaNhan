package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class MainThongKeAdmin : AppCompatActivity() {

    // ===================== DB =====================
    // AppDatabase (Room) để truy xuất DAO và thực hiện query
    private lateinit var db: AppDatabase

    // ===================== UI =====================
    private lateinit var toolbar: MaterialToolbar

    // TextView hiển thị thống kê tổng quan hệ thống (tổng sách, thể loại, user, comment)
    private lateinit var tvSysOverview: TextView

    // TextView hiển thị thống kê trạng thái đọc của toàn hệ thống (dựa trên user_books)
    private lateinit var tvSysStatus: TextView

    // Dropdown chọn user để xem thống kê từng user
    private lateinit var actSelectUser: MaterialAutoCompleteTextView

    // TextView hiển thị thống kê theo user đang chọn
    private lateinit var tvUserStatus: TextView


    private var users: List<UserMini> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_thong_ke_admin)

        // ===================== PHÂN QUYỀN =====================
        // Chặn USER vào màn admin: nếu role là USER thì thoát ngay
        val role = getSharedPreferences("login", MODE_PRIVATE).getInt("role", Roles.USER)
        if (role == Roles.USER) {
            Toast.makeText(this, "Bạn không có quyền truy cập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Ánh xạ view + init db + setup toolbar
        setControl()

        // Gắn sự kiện: back, chọn user trong dropdown
        setEvent()

        // LOAD DỮ LIỆU BAN ĐẦU
        loadSystemStats()        // thống kê tổng quan toàn hệ thống
        loadUsersForDropdown()   // load danh sách user cho dropdown + mặc định chọn user đầu
    }


    private fun setControl() {
        db = AppDatabase.getInstance(this)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // hiện mũi tên back

        tvSysOverview = findViewById(R.id.tvSysOverview)
        tvSysStatus = findViewById(R.id.tvSysStatus)

        actSelectUser = findViewById(R.id.actSelectUser)
        tvUserStatus = findViewById(R.id.tvUserStatus)

        // Không cho nhập text tự do, chỉ chọn từ danh sách dropdown
        actSelectUser.keyListener = null
    }


    private fun setEvent() {
        // Click mũi tên back trên toolbar
        toolbar.setNavigationOnClickListener { finish() }

        // Khi user chọn 1 item trong dropdown:
        // position chính là vị trí item trong list 'users'
        actSelectUser.setOnItemClickListener { _, _, position, _ ->
            val u = users.getOrNull(position) ?: return@setOnItemClickListener
            loadUserStats(u)
        }
    }


    private fun loadSystemStats() {
        // ===== 1) Tổng quan: đếm số lượng record từng bảng =====
        val totalBooks = db.bookDao().countAllBooks()
        val totalTheLoai = db.theLoaiDao().countAllTheLoai()
        val totalUsers = db.userDao().countAllUsers()
        val totalComments = db.commentDao().countAllComments()

        tvSysOverview.text = """
            📚 Tổng sách: $totalBooks
            🗂️ Tổng thể loại: $totalTheLoai
            👤 Tổng user: $totalUsers
            💬 Tổng bình luận: $totalComments
        """.trimIndent()

        // ===== 2) Trạng thái đọc toàn hệ thống (dựa trên user_books) =====
        // totalInLibraries = tổng số sách đã được user "thêm vào thư viện của tôi"
        val totalInLibraries = db.userBookDao().countAllUserBooks()

        // Đếm theo trạng thái: 0-chưa đọc, 1-đang đọc, 2-đã đọc
        val unread = db.userBookDao().countAllByStatus(0)
        val reading = db.userBookDao().countAllByStatus(1)
        val done = db.userBookDao().countAllByStatus(2)

        // Tính % hoàn thành (tránh chia cho 0)
        val donePercent = if (totalInLibraries == 0) 0 else (done * 100 / totalInLibraries)

        tvSysStatus.text = """
            📌 Tổng sách đã được user thêm vào thư viện: $totalInLibraries
            📕 Chưa đọc: $unread
            📗 Đang đọc: $reading
            ✅ Đã đọc: $done
            🎯 Tỉ lệ hoàn thành: $donePercent%
        """.trimIndent()
    }

    /**
     * loadUsersForDropdown():
     * - Lấy danh sách user dạng mini (id + username) để đổ dropdown
     */
    private fun loadUsersForDropdown() {
        // Lấy danh sách user rút gọn (UserMini)
        users = db.userDao().getAllMini()

        // Nếu chưa có user trong DB
        if (users.isEmpty()) {
            actSelectUser.setText("", false)
            tvUserStatus.text = "Chưa có user trong hệ thống."
            return
        }

        // Chuỗi hiển thị cho dropdown: "username (ID: x)"
        val displayNames = users.map { "${it.username} (ID: ${it.id})" }

        // Gắn adapter cho dropdown
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayNames)
        actSelectUser.setAdapter(adapter)

        // Mặc định chọn user đầu tiên để có dữ liệu hiển thị ngay
        actSelectUser.setText(displayNames[0], false)
        loadUserStats(users[0])
    }

    /**
     * Thống kê theo từng user:
     */
    private fun loadUserStats(u: UserMini) {
        val dao = db.userBookDao()

        // Đếm số sách theo trạng thái của user u.id
        val unread = dao.countByStatus(u.id, 0)
        val reading = dao.countByStatus(u.id, 1)
        val done = dao.countByStatus(u.id, 2)

        // Tổng số sách trong "Thư viện của tôi"
        val total = unread + reading + done

        // Tính % hoàn thành, tránh chia cho 0
        val donePercent = if (total == 0) 0 else (done * 100 / total)

        tvUserStatus.text = """
            👤 User: ${u.username} (ID: ${u.id})
            📚 Tổng sách trong "Thư viện của tôi": $total
            📕 Chưa đọc: $unread
            📗 Đang đọc: $reading
            ✅ Đã đọc: $done
            🎯 Hoàn thành: $donePercent%
        """.trimIndent()
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
