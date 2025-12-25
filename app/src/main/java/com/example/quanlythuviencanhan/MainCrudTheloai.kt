package com.example.quanlythuviencanhan

import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class MainCrudTheloai : AppCompatActivity() {

    // ===== UI: các view trên màn hình =====
    private lateinit var edtTenTheLoai: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnCancle: Button

    // ===== DB: truy cập database và DAO =====
    private lateinit var db: AppDatabase
    private lateinit var theLoaiDao: TheLoaiDao

    // ===== Data: thể loại đang được chọn để sửa (nếu có) =====
    private var theLoaiChon: TheLoai? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Gắn layout XML cho màn hình CRUD thể loại
        setContentView(R.layout.activity_main_crud_theloai)

        // Ánh xạ view + khởi tạo DB/DAO
        setControl()

        // Gắn sự kiện click cho nút Thêm/Lưu và Hủy
        setEvent()

        // Kiểm tra xem đây là màn hình Thêm hay Sửa (dựa vào intent THELOAI_ID)
        loadIfEdit()
    }


    private fun setControl() {
        // Ánh xạ UI
        edtTenTheLoai = findViewById(R.id.edtTenTheLoai)
        btnAdd = findViewById(R.id.btnAdd)
        btnCancle = findViewById(R.id.btnCancle)

        // Setup toolbar làm ActionBar
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Khởi tạo DB và DAO
        db = AppDatabase.getInstance(this)
        theLoaiDao = db.theLoaiDao()
    }


    private fun setEvent() {
        // Hiện nút back (mũi tên) trên toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Title mặc định (sau đó loadIfEdit() sẽ set lại đúng chế độ)
        supportActionBar?.title = "Quản lý thể loại"

        // Nút Hủy: chỉ đóng màn hình, không lưu gì
        btnCancle.setOnClickListener { finish() }

        // Nút Thêm/Lưu: xử lý thêm mới hoặc cập nhật
        btnAdd.setOnClickListener {
            // Lấy dữ liệu tên thể loại, trim để bỏ khoảng trắng đầu/cuối
            val ten = edtTenTheLoai.text.toString().trim()

            // Validate: không cho rỗng
            if (ten.isEmpty()) {
                Toast.makeText(this, "Nhập tên thể loại", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Nếu không có theLoaiChon => đang ở chế độ thêm mới
            if (theLoaiChon == null) {
                // ===== ADD =====
                theLoaiDao.insert(TheLoai(tenTheLoai = ten))
                Toast.makeText(this, "Đã thêm thể loại", Toast.LENGTH_SHORT).show()
            } else {
                // ===== UPDATE =====
                // copy() để tạo object mới từ object cũ, thay đổi mỗi tên
                val updated = theLoaiChon!!.copy(tenTheLoai = ten)
                theLoaiDao.update(updated)
                Toast.makeText(this, "Đã cập nhật thể loại", Toast.LENGTH_SHORT).show()
            }

            // Xong thì đóng màn hình và quay lại màn trước
            finish()
        }
    }


    private fun loadIfEdit() {
        // Lấy id truyền qua intent
        val id = intent.getIntExtra("THELOAI_ID", -1)

        if (id != -1) {
            // ===== EDIT MODE =====
            // Lấy thể loại từ DB theo id
            theLoaiChon = theLoaiDao.getById(id)

            // Nếu tồn tại thì đổ dữ liệu lên UI
            theLoaiChon?.let {
                edtTenTheLoai.setText(it.tenTheLoai)
                btnAdd.text = "Lưu"
                supportActionBar?.title = "Sửa thể loại"
            }
        } else {
            // ===== ADD MODE =====
            btnAdd.text = "Thêm"
            supportActionBar?.title = "Thêm thể loại"
        }
    }

    /**
     * Xử lý click nút back trên toolbar (android.R.id.home)
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish() // quay lại màn trước
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
