package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView

class MainBookDetailUser : AppCompatActivity() {

    // ===================== DATABASE + IDs =====================
    private lateinit var db: AppDatabase

    // ID sách được truyền từ màn trước (intent.putExtra("bookId", ...))
    private var bookId: Int = -1

    // ID user lấy từ SharedPreferences khi login
    private var userId: Int = -1

    // UI: THÔNG TIN SÁCH (match XML)
    private lateinit var toolbar: MaterialToolbar

    private lateinit var tvTitle: TextView
    private lateinit var tvAuthor: TextView
    private lateinit var tvYear: TextView
    private lateinit var tvCate: TextView
    private lateinit var tvStatusChip: TextView
    private lateinit var tvDesc: TextView

    //UI: TRẠNG THÁI ĐỌC CỦA USER
    private lateinit var actUserStatus: MaterialAutoCompleteTextView

    private lateinit var btnAddOrUpdateMyLibrary: MaterialButton

    // Danh sách trạng thái tương ứng với int 0/1/2 trong DB
    private val statusOptions = listOf("Chưa đọc", "Đang đọc", "Đã đọc")

    // ===================== UI: COMMENTS =====================
    private lateinit var rvComments: RecyclerView
    private lateinit var edtComment: EditText
    private lateinit var btnSendComment: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_book_detail_user)

        // Khởi tạo DB (Room)
        db = AppDatabase.getInstance(this)

        // ===================== LẤY DỮ LIỆU ĐẦU VÀO =====================
        // Lấy bookId theo key hiện tại của bạn
        bookId = intent.getIntExtra("bookId", -1)

        // Lấy userId từ SharedPreferences (được set khi login)
        val pref = getSharedPreferences("login", MODE_PRIVATE)
        userId = pref.getInt("userId", -1)

        // ===================== VALIDATE (CHẶN LỖI) =====================
        // Nếu không nhận được bookId -> không có sách để hiển thị
        if (bookId == -1) {
            Toast.makeText(this, "Không tìm thấy sách", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Nếu không có userId -> user chưa đăng nhập hoặc dữ liệu login lỗi
        if (userId == -1) {
            Toast.makeText(this, "Bạn cần đăng nhập lại", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Ánh xạ view + setup toolbar + dropdown
        setControl()

        // Gắn sự kiện: back, send comment, add/update thư viện
        setEvent()

        // ===================== LOAD DỮ LIỆU BAN ĐẦU =====================
        loadBook()         // load thông tin sách
        loadUserStatus()   // load trạng thái đọc của user với sách này (từ user_books)
        loadComments()     // load danh sách bình luận theo bookId
    }


    private fun setControl() {
        // Toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // hiện mũi tên back trên actionbar

        // Book views
        tvTitle = findViewById(R.id.tvBookTitle)
        tvAuthor = findViewById(R.id.tvBookAuthor)
        tvYear = findViewById(R.id.tvBookYear)
        tvCate = findViewById(R.id.tvBookCate)
        tvStatusChip = findViewById(R.id.tvBookStatus)
        tvDesc = findViewById(R.id.tvBookDesc)

        // User status
        actUserStatus = findViewById(R.id.actUserStatus)
        btnAddOrUpdateMyLibrary = findViewById(R.id.btnAddOrUpdateMyLibrary)

        // Comments
        rvComments = findViewById(R.id.rvComments)
        edtComment = findViewById(R.id.edtComment)
        btnSendComment = findViewById(R.id.btnSendComment)

        // Setup dropdown trạng thái đọc (0/1/2)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, statusOptions)
        actUserStatus.setAdapter(adapter)

        // Không cho nhập text tự do, chỉ chọn từ dropdown
        actUserStatus.keyListener = null
    }


    private fun setEvent() {
        // Back trên toolbar (mũi tên)
        toolbar.setNavigationOnClickListener { finish() }

        // Gửi bình luận
        btnSendComment.setOnClickListener {
            val content = edtComment.text.toString().trim()
            if (content.isEmpty()) return@setOnClickListener

            // Insert comment (bookId + userId + content)
            db.commentDao().insert(
                Comment(bookId = bookId, userId = userId, content = content)
            )

            // Clear ô nhập và load lại danh sách comment
            edtComment.setText("")
            loadComments()
        }

        // Thêm/Cập nhật vào thư viện của user + trạng thái đọc
        btnAddOrUpdateMyLibrary.setOnClickListener {
            addOrUpdateMyLibrary()
        }
    }


    private fun loadBook() {
        val item = db.bookDao().getByIdWithTheLoai(bookId) ?: return

        tvTitle.text = item.book.tenSach
        tvAuthor.text = "Tác giả: ${item.book.tacGia}"
        tvYear.text = "Năm xuất bản: ${item.book.namXuatBan}"

        val tenTL = item.theLoai?.tenTheLoai ?: "Chưa có"
        tvCate.text = "Thể loại: $tenTL"

        tvDesc.text = item.book.moTa ?: ""
        // tvStatusChip set theo trạng thái user trong loadUserStatus()
    }


    private fun loadComments() {
        val ds = db.commentDao().getByBook(bookId)

        // AdapterComment: adapter custom của bạn
        val adapter = AdapterComment(R.layout.item_comment, ds.toMutableList())

        rvComments.layoutManager = LinearLayoutManager(this)
        rvComments.adapter = adapter

        // Cho phép RecyclerView scroll bên trong NestedScrollView (nếu XML có)
        rvComments.isNestedScrollingEnabled = true
    }


    private fun loadUserStatus() {
        val ub = db.userBookDao().get(userId, bookId)

        if (ub == null) {
            // ===== CHƯA THÊM VÀO THƯ VIỆN =====
            actUserStatus.setText(statusOptions[0], false) // default "Chưa đọc"
            tvStatusChip.text = "CHƯA THÊM VÀO THƯ VIỆN"
            btnAddOrUpdateMyLibrary.text = "➕ Thêm vào thư viện của tôi"
        } else {
            // ===== ĐÃ THÊM -> HIỂN THỊ TRẠNG THÁI =====
            // đảm bảo trangThaiDoc nằm trong 0..2 để tránh crash
            val idx = ub.trangThaiDoc.coerceIn(0, 2)

            actUserStatus.setText(statusOptions[idx], false)
            tvStatusChip.text = statusOptions[idx].uppercase()
            btnAddOrUpdateMyLibrary.text = "💾 Cập nhật trạng thái"
        }
    }


    private fun addOrUpdateMyLibrary() {
        // Lấy trạng thái được chọn từ dropdown
        val selectedText = actUserStatus.text?.toString()?.trim().orEmpty()

        // Map "Chưa đọc/Đang đọc/Đã đọc" -> 0/1/2
        val status = statusOptions.indexOf(selectedText).let { if (it == -1) 0 else it }

        // Nếu "Đã đọc" thì lưu ngày hoàn thành; còn lại để null
        val ngay = if (status == 2) System.currentTimeMillis() else null

        val dao = db.userBookDao()
        val exists = dao.get(userId, bookId)

        if (exists == null) {
            // ===== INSERT (THÊM VÀO THƯ VIỆN) =====
            val r = dao.addToMyLibrary(
                UserBook(
                    userId = userId,
                    bookId = bookId,
                    trangThaiDoc = status,
                    ngayHoanThanh = ngay
                )
            )

            // Nếu insert conflict (unique) có thể trả -1L (tùy @Insert onConflict)
            if (r == -1L) {
                Toast.makeText(this, "Sách đã có trong thư viện của bạn", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Đã thêm vào thư viện của bạn", Toast.LENGTH_SHORT).show()
            }
        } else {
            // ===== UPDATE TRẠNG THÁI =====
            dao.updateStatus(userId, bookId, status, ngay)
            Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show()
        }

        // Refresh UI trạng thái
        loadUserStatus()
    }

    private fun statusText(x: Int) = when (x) {
        0 -> "Chưa đọc"
        1 -> "Đang đọc"
        2 -> "Đã đọc"
        else -> "Không rõ"
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
