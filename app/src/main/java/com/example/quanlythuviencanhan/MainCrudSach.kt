package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import android.widget.ArrayAdapter
import com.google.android.material.button.MaterialButton

class MainCrudSach : AppCompatActivity() {

    // ===== UI =====
    private lateinit var txtFormTitle: TextView
    private lateinit var edtTenSach: TextInputEditText
    private lateinit var edtTacGia: TextInputEditText
    private lateinit var edtNamXuatBan: TextInputEditText
    private lateinit var edtMoTa: TextInputEditText

    private lateinit var actCate: MaterialAutoCompleteTextView

    private lateinit var btnAdd: MaterialButton
    private lateinit var btnCancle: MaterialButton

    // ===== Database =====
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao
    private lateinit var theLoaiDao: TheLoaiDao

    // ===== Data =====
    private lateinit var dsTheLoai: List<TheLoai>
    private var bookChon: Book? = null

    private lateinit var dsIcon: List<String>
    private lateinit var dsTenTheLoai: List<String>

    // Lưu vị trí đang chọn (vì dropdown không có selectedItemPosition như Spinner)
    private var selectedIconPos = 0
    private var selectedCatePos = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_crud_sach)

        setControl()
        setEvent()
    }

    private fun setControl() {
        txtFormTitle = findViewById(R.id.txtFormTitle)

        edtTenSach = findViewById(R.id.edtTenSach)
        edtTacGia = findViewById(R.id.edtTacGia)
        edtNamXuatBan = findViewById(R.id.edtNamXuatBan)
        edtMoTa = findViewById(R.id.edtMoTa)

        actCate = findViewById(R.id.actCate)

        btnAdd = findViewById(R.id.btnAdd)
        btnCancle = findViewById(R.id.btnCancle)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        db = AppDatabase.getInstance(this)
        bookDao = db.bookDao()
        theLoaiDao = db.theLoaiDao()
    }

    private fun setEvent() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Quản lý sách"


        /**
         * Lấy drawable id tương ứng với item dropdown đang chọn
         * => dùng khi INSERT/UPDATE Book.hinh
         */
        fun getIconFromDropdown(): Int = when (selectedIconPos) {
            1 -> R.drawable.ic_skill          // Kỹ năng sống
            2 -> R.drawable.ic_business       // Kinh doanh
            3 -> R.drawable.ic_manga          // Manga
            4 -> R.drawable.ic_book_detective // Trinh thám
            5 -> R.drawable.ic_book_fantasy   // Khoa học viễn tưởng
            else -> R.drawable.ic_menu_book   // Mặc định
        }

        /**
         * Ngược lại: từ drawable id -> vị trí dropdown
         * => dùng khi EDIT sách (đổ dữ liệu cũ lên dropdown)
         */
        fun getDropdownPosFromIcon(icon: Int): Int = when (icon) {
            R.drawable.ic_skill -> 1
            R.drawable.ic_business -> 2
            R.drawable.ic_manga -> 3
            R.drawable.ic_book_detective -> 4
            R.drawable.ic_book_fantasy -> 5
            else -> 0
        }


        // ===== Dropdown THỂ LOẠI (FROM DB) =====
        dsTheLoai = theLoaiDao.getAll()
        dsTenTheLoai = dsTheLoai.map { it.tenTheLoai }

        val adapterCate = ArrayAdapter(this, android.R.layout.simple_list_item_1, dsTenTheLoai)
        actCate.setAdapter(adapterCate)

        // set mặc định nếu có dữ liệu
        if (dsTenTheLoai.isNotEmpty()) {
            actCate.setText(dsTenTheLoai[0], false)
            selectedCatePos = 0
        }

        actCate.setOnItemClickListener { _, _, position, _ ->
            selectedCatePos = position
        }

        // ===== Nếu sửa sách =====
        val bookId = intent.getIntExtra("BOOK_ID", -1)
        if (bookId != -1) {
            bookChon = bookDao.getById(bookId)
            bookChon?.let { b ->
                txtFormTitle.text = "Sửa sách"
                edtTenSach.setText(b.tenSach)
                edtTacGia.setText(b.tacGia)
                edtNamXuatBan.setText(b.namXuatBan.toString())
                edtMoTa.setText(b.moTa)


                // thể loại
                val posCate = dsTheLoai.indexOfFirst { it.id == b.theLoaiId }
                if (posCate >= 0) {
                    selectedCatePos = posCate
                    actCate.setText(dsTenTheLoai[posCate], false)
                }
            }
        }

        // ===== ADD/UPDATE =====
        btnAdd.setOnClickListener {
            val ten = edtTenSach.text?.toString()?.trim().orEmpty()
            val tacGia = edtTacGia.text?.toString()?.trim().orEmpty()
            val namStr = edtNamXuatBan.text?.toString()?.trim().orEmpty()
            val moTa = edtMoTa.text?.toString()?.trim().orEmpty()

            if (ten.isEmpty() || tacGia.isEmpty() || namStr.isEmpty()) {
                Toast.makeText(this, "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nam = namStr.toIntOrNull()
            if (nam == null) {
                Toast.makeText(this, "Năm xuất bản không hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (dsTheLoai.isEmpty()) {
                Toast.makeText(this, "Chưa có thể loại. Hãy thêm thể loại trước!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val theLoaiId = dsTheLoai[selectedCatePos].id
            val iconRes = getIconFromDropdown()

            if (bookChon == null) {
                val book = Book(
                    tenSach = ten,
                    tacGia = tacGia,
                    namXuatBan = nam,
                    moTa = moTa,
                    theLoaiId = theLoaiId
                )
                bookDao.insert(book)
                Toast.makeText(this, "Đã thêm sách", Toast.LENGTH_SHORT).show()
            } else {
                val bookUpdate = bookChon!!.copy(
                    tenSach = ten,
                    tacGia = tacGia,
                    namXuatBan = nam,
                    moTa = moTa,
                    theLoaiId = theLoaiId
                )
                bookDao.update(bookUpdate)
                Toast.makeText(this, "Đã cập nhật sách", Toast.LENGTH_SHORT).show()
            }

            finish()
        }

        // Huỷ
        btnCancle.setOnClickListener { finish() }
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
