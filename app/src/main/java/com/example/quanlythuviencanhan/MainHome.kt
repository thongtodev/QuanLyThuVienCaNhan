package com.example.quanlythuviencanhan

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.navigation.NavigationView

class MainHome : AppCompatActivity() {

    // DrawerLayout: layout tổng chứa drawer (menu kéo từ trái)
    private lateinit var drawerLayout: DrawerLayout

    // NavigationView: phần menu bên trái (drawer menu)
    private lateinit var navigationView: NavigationView

    // Toggle: nút hamburger + đồng bộ trạng thái mở/đóng drawer với toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    // ===== Các card ở màn hình home =====
    private lateinit var btnQuanLySach: MaterialCardView     // Card: Quản lý sách / Danh sách sách
    private lateinit var btnSachCuaToi: MaterialCardView     // Card: Sách của tôi (user)
    private lateinit var btnQuanLyTheLoai: MaterialCardView  // Card: Quản lý thể loại (admin)
    private lateinit var btnPhanLoai: MaterialCardView       // Card: Phân loại sách
    private lateinit var btnTimKiem: MaterialCardView        // Card: Tìm kiếm
    private lateinit var btnThongKe: MaterialCardView        // Card: Thống kê (user)
    private lateinit var btnThongKeAdmin: MaterialCardView   // Card: Thống kê (admin)

    // TextView tiêu đề nằm bên trong btnQuanLySach (để đổi chữ theo role)
    private lateinit var tvTitleQuanLySach: TextView

    // Thông tin user lấy từ DB
    private var user: User? = null

    // TextView username hiển thị trên header của drawer
    private lateinit var tvUsername: TextView

    // Role hiện tại (mặc định USER)
    private var role: Int = Roles.USER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Gắn layout cho màn hình Home
        setContentView(R.layout.activity_main_home)

        // setControl(): ánh xạ view + load thông tin user/role + setup drawer
        setControl()

        // setEvent(): gắn sự kiện click cho card và drawer menu
        setEvent()
    }

    private fun setControl() {
        // Lấy Drawer và NavigationView từ layout
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        // Ánh xạ các card ở màn hình home
        btnQuanLySach = findViewById(R.id.btnQuanLySach)
        btnSachCuaToi = findViewById(R.id.btnSachCuaToi)
        btnQuanLyTheLoai = findViewById(R.id.btnQuanLyTheLoai)
        btnPhanLoai = findViewById(R.id.btnPhanLoai)
        btnTimKiem = findViewById(R.id.btnTimKiem)
        btnThongKe = findViewById(R.id.btnThongKe)
        btnThongKeAdmin = findViewById(R.id.btnThongKeAdmin)

        // Setup toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Trang chủ"

        // Lấy TextView tiêu đề bên trong btnQuanLySach để đổi text theo role
        tvTitleQuanLySach = btnQuanLySach.findViewById(R.id.tvTitleQuanLySach)

        // Lấy thông tin đăng nhập đã lưu
        val pref = getSharedPreferences("login", MODE_PRIVATE)
        val username = pref.getString("username", "") ?: ""
        role = pref.getInt("role", Roles.USER)

        // Truy vấn user từ DB theo username
        val userDao = AppDatabase.getInstance(this).userDao()
        user = userDao.checkUser(username)

        // Lấy header view của navigation drawer để set username
        val header = navigationView.getHeaderView(0)
        tvUsername = header.findViewById(R.id.tvUsername)
        tvUsername.text = user?.username ?: username

        // Tạo hamburger toggle: click icon sẽ mở/đóng drawer
        toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Ẩn/hiện item drawer theo role (USER/ADMIN)
        applyDrawerRole()
    }

    /**
     * Phân quyền hiển thị menu drawer theo role:
     */
    private fun applyDrawerRole() {
        val menu = navigationView.menu
        if (role == Roles.USER) {
            menu.findItem(R.id.menuTheLoai)?.isVisible = false
            menu.findItem(R.id.menuThongKe)?.isVisible = true
            menu.findItem(R.id.menuThongKeAdmin)?.isVisible = false
            menu.findItem(R.id.menuSachCuaToi)?.isVisible = true
            menu.findItem(R.id.menuSach)?.title = "📚 Danh sách sách"
        } else {
            menu.findItem(R.id.menuTheLoai)?.isVisible = true
            menu.findItem(R.id.menuThongKe)?.isVisible = false
            menu.findItem(R.id.menuThongKeAdmin)?.isVisible = true
            menu.findItem(R.id.menuSachCuaToi)?.isVisible = false
            menu.findItem(R.id.menuSach)?.title = "📚 Quản lý sách"
        }
    }

    private fun setEvent() {
        // ===== CARD HOME =====
        if (role == Roles.USER) {
            // USER: đổi text card "Quản lý sách" thành "Danh sách sách"
            tvTitleQuanLySach.text = "Danh sách sách"

            // USER: ẩn chức năng chỉ dành cho ADMIN
            btnQuanLyTheLoai.visibility = View.GONE
            btnThongKeAdmin.visibility = View.GONE

            // USER: chuyển màn hình tương ứng khi click card
            btnQuanLySach.setOnClickListener {
                startActivity(Intent(this, MainUserBookList::class.java))
            }
            btnSachCuaToi.setOnClickListener {
                startActivity(Intent(this, MainMyLibrary::class.java))
            }
            btnPhanLoai.setOnClickListener {
                startActivity(Intent(this, MainPhanLoaiSach::class.java))
            }
            btnTimKiem.setOnClickListener {
                startActivity(Intent(this, MainTimKiemSach::class.java))
            }
            btnThongKe.setOnClickListener {
                startActivity(Intent(this, MainThongKe::class.java))
            }
        } else {
            // ADMIN: ẩn chức năng chỉ dành cho USER
            btnSachCuaToi.visibility = View.GONE
            btnThongKe.visibility = View.GONE

            // ADMIN: chuyển màn hình tương ứng khi click card
            btnQuanLySach.setOnClickListener {
                startActivity(Intent(this, mainQuanLySach::class.java))
            }
            btnQuanLyTheLoai.setOnClickListener {
                startActivity(Intent(this, MainQuanLyTheLoai::class.java))
            }
            btnPhanLoai.setOnClickListener {
                startActivity(Intent(this, MainPhanLoaiSach::class.java))
            }
            btnTimKiem.setOnClickListener {
                startActivity(Intent(this, MainTimKiemSach::class.java))
            }
            btnThongKeAdmin.setOnClickListener {
                startActivity(Intent(this, MainThongKeAdmin::class.java))
            }
        }

        // ===== DRAWER MENU =====
        navigationView.setNavigationItemSelectedListener { menuItem ->
            // Xử lý theo item được chọn trong drawer menu
            when (menuItem.itemId) {

                // Menu sách: user mở danh sách sách, admin mở quản lý sách
                R.id.menuSach -> {
                    if (role == Roles.USER) {
                        startActivity(Intent(this, MainUserBookList::class.java))
                    } else {
                        startActivity(Intent(this, mainQuanLySach::class.java))
                    }
                }

                // Menu "Sách của tôi": chỉ user mới mở
                R.id.menuSachCuaToi -> {
                    if (role == Roles.USER) startActivity(Intent(this, MainMyLibrary::class.java))
                }

                // Menu phân loại & tìm kiếm: dùng chung
                R.id.menuPhanLoai -> startActivity(Intent(this, MainPhanLoaiSach::class.java))
                R.id.menuTimKiem -> startActivity(Intent(this, MainTimKiemSach::class.java))

                // ===== ADMIN =====
                R.id.menuTheLoai -> {
                    // Chỉ admin mới mở quản lý thể loại
                    if (role != Roles.USER) startActivity(Intent(this, MainQuanLyTheLoai::class.java))
                }
                R.id.menuThongKeAdmin -> {
                    // Chỉ admin mới mở thống kê admin
                    if (role != Roles.USER) startActivity(Intent(this, MainThongKeAdmin::class.java))
                }

                // ===== USER =====
                R.id.menuThongKe -> {
                    // Chỉ user mới mở thống kê user
                    if (role == Roles.USER) startActivity(Intent(this, MainThongKe::class.java))
                }

                // Logout: xoá SharedPreferences và quay về màn hình Login (xóa stack)
                R.id.menuLogout -> {
                    getSharedPreferences("login", MODE_PRIVATE).edit().clear().apply()
                    val intent = Intent(this, MainLogin::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }

            // Chọn xong thì đóng drawer
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    /**
     * onOptionsItemSelected:
     * Bắt sự kiện click icon hamburger (toggle) để mở/đóng drawer
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (toggle.onOptionsItemSelected(item)) true
        else super.onOptionsItemSelected(item)
    }

    /**
     * onBackPressed:
     * Nếu drawer đang mở mà bấm Back thì đóng drawer trước,
     * không thoát app ngay.
     */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
