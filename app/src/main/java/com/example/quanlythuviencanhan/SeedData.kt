package com.example.quanlythuviencanhan

import android.content.Context

/**
 * SeedData: tạo dữ liệu mẫu khi chạy lần đầu (DB trống).
 * - Tạo 5 user mẫu: a/a, b/b, c/c, d/d, e/e (role USER)
 * - Tạo 5 thể loại: Trinh thám, Manga, Kỹ năng sống, Khoa học viễn tưởng, Kinh doanh
 * - Tạo 15 sách: mỗi thể loại 3 sách
 * - Tạo ~80 comment: rải đều cho các sách, xoay vòng userId
 */
object SeedData {

    fun ensureSeed(context: Context) {
        val db = AppDatabase.getInstance(context)

        // ✅ 0) Tạo thêm user mẫu để có nhiều người comment
        ensureDummyUsers(db)

        // ✅ 1) Seed TheLoai
        if (db.theLoaiDao().countAllTheLoai() == 0) {
            db.theLoaiDao().insertAll(
                listOf(
                    TheLoai(tenTheLoai = "Trinh thám"),
                    TheLoai(tenTheLoai = "Manga"),
                    TheLoai(tenTheLoai = "Kỹ năng sống"),
                    TheLoai(tenTheLoai = "Khoa học viễn tưởng"),
                    TheLoai(tenTheLoai = "Kinh doanh")
                )
            )
        }

        // Map tên thể loại -> id
        val dsTL = db.theLoaiDao().getAll()
        fun tlId(name: String): Int =
            dsTL.firstOrNull { it.tenTheLoai == name }?.id ?: dsTL.first().id

        // ✅ Icon theo thể loại (khớp drawable bạn gửi)
        val iconDetective = R.drawable.ic_book_detective
        val iconManga = R.drawable.ic_manga
        val iconSkill = R.drawable.ic_skill
        val iconFantasy = R.drawable.ic_book_fantasy
        val iconBusiness = R.drawable.ic_business
        val iconDefault = R.drawable.ic_menu_book

        // ✅ 2) Seed Book: mỗi thể loại 3 sách (tổng 15)
        if (db.bookDao().countAllBooks() == 0) {
            val books = listOf(
                // --- Trinh thám ---
                Book(
                    tenSach = "Sherlock Holmes: Tập truyện ngắn",
                    tacGia = "Arthur Conan Doyle",
                    namXuatBan = 1892,
                    moTa = "Những vụ án kinh điển của thám tử Sherlock Holmes.",

                    theLoaiId = tlId("Trinh thám")
                ),
                Book(
                    tenSach = "Cô Gái Có Hình Xăm Rồng",
                    tacGia = "Stieg Larsson",
                    namXuatBan = 2005,
                    moTa = "Vụ mất tích bí ẩn và chuỗi bí mật gia đình.",

                    theLoaiId = tlId("Trinh thám")
                ),
                Book(
                    tenSach = "Cô Gái Mất Tích (Gone Girl)",
                    tacGia = "Gillian Flynn",
                    namXuatBan = 2012,
                    moTa = "Tâm lý – trinh thám với cú twist khó đoán.",

                    theLoaiId = tlId("Trinh thám")
                ),

                // --- Manga ---
                Book(
                    tenSach = "One Piece - Tập 1",
                    tacGia = "Eiichiro Oda",
                    namXuatBan = 1997,
                    moTa = "Hải tặc Luffy bắt đầu hành trình tìm kho báu One Piece.",

                    theLoaiId = tlId("Manga")
                ),
                Book(
                    tenSach = "Naruto - Tập 1",
                    tacGia = "Masashi Kishimoto",
                    namXuatBan = 1999,
                    moTa = "Cậu bé Naruto nuôi mộng trở thành Hokage.",

                    theLoaiId = tlId("Manga")
                ),
                Book(
                    tenSach = "Attack on Titan - Tập 1",
                    tacGia = "Hajime Isayama",
                    namXuatBan = 2009,
                    moTa = "Nhân loại chiến đấu sinh tồn trước Titan.",

                    theLoaiId = tlId("Manga")
                ),

                // --- Kỹ năng sống ---
                Book(
                    tenSach = "Đắc Nhân Tâm",
                    tacGia = "Dale Carnegie",
                    namXuatBan = 1936,
                    moTa = "Kinh điển về giao tiếp và ứng xử.",

                    theLoaiId = tlId("Kỹ năng sống")
                ),
                Book(
                    tenSach = "7 Thói Quen Hiệu Quả",
                    tacGia = "Stephen R. Covey",
                    namXuatBan = 1989,
                    moTa = "Bộ thói quen để quản trị bản thân và làm việc hiệu quả.",

                    theLoaiId = tlId("Kỹ năng sống")
                ),
                Book(
                    tenSach = "Thói Quen Nguyên Tử (Atomic Habits)",
                    tacGia = "James Clear",
                    namXuatBan = 2018,
                    moTa = "Xây thói quen tốt bằng thay đổi nhỏ mỗi ngày.",

                    theLoaiId = tlId("Kỹ năng sống")
                ),

                // --- Khoa học viễn tưởng ---
                Book(
                    tenSach = "Dune - Xứ Cát",
                    tacGia = "Frank Herbert",
                    namXuatBan = 1965,
                    moTa = "Thiên sử về chính trị, tôn giáo và sa mạc Arrakis.",
                    
                    theLoaiId = tlId("Khoa học viễn tưởng")
                ),
                Book(
                    tenSach = "1984",
                    tacGia = "George Orwell",
                    namXuatBan = 1949,
                    moTa = "Thế giới giám sát toàn trị và cuộc nổi loạn của cá nhân.",
                    
                    theLoaiId = tlId("Khoa học viễn tưởng")
                ),
                Book(
                    tenSach = "Ender’s Game",
                    tacGia = "Orson Scott Card",
                    namXuatBan = 1985,
                    moTa = "Chiến thuật, huấn luyện và cuộc chiến sinh tồn của loài người.",
                    
                    theLoaiId = tlId("Khoa học viễn tưởng")
                ),

                // --- Kinh doanh ---
                Book(
                    tenSach = "The Lean Startup",
                    tacGia = "Eric Ries",
                    namXuatBan = 2011,
                    moTa = "Khởi nghiệp tinh gọn: build-measure-learn.",
                    
                    theLoaiId = tlId("Kinh doanh")
                ),
                Book(
                    tenSach = "Từ Tốt Đến Vĩ Đại (Good to Great)",
                    tacGia = "Jim Collins",
                    namXuatBan = 2001,
                    moTa = "Vì sao một số công ty chuyển mình vượt trội lâu dài.",
                    
                    theLoaiId = tlId("Kinh doanh")
                ),
                Book(
                    tenSach = "Zero to One",
                    tacGia = "Peter Thiel",
                    namXuatBan = 2014,
                    moTa = "Tư duy tạo giá trị mới thay vì cạnh tranh sao chép.",
                    
                    theLoaiId = tlId("Kinh doanh")
                )
            )

            val insertedBookIds = db.bookDao().insertAll(books)

            // ✅ 3) Seed Comment: ~80 comment rải đều nếu chưa có comment
            if (db.commentDao().countAllComments() == 0) {
                val userIds = db.userDao().getAllIds()
                if (userIds.isNotEmpty() && insertedBookIds.isNotEmpty()) {

                    val commentTexts = listOf(
                        "Nội dung hay, dễ đọc.",
                        "Đọc cuốn này thấy mở mang nhiều.",
                        "Cốt truyện cuốn, khó dừng lại.",
                        "Nhân vật xây dựng khá ổn.",
                        "Mình thích cách viết và nhịp truyện.",
                        "Nên đọc lại lần 2 để thấm hơn.",
                        "Đúng gu mình, chấm điểm cao!",
                        "Có vài đoạn hơi dài nhưng tổng thể ổn.",
                        "Bài học rút ra rất thực tế.",
                        "Nội dung phù hợp để đọc thư giãn.",
                        "Có nhiều chi tiết đáng suy ngẫm.",
                        "Đoạn kết khá bất ngờ.",
                        "Phần đầu hơi chậm nhưng càng đọc càng hay.",
                        "Mình sẽ giới thiệu cho bạn bè.",
                        "Ngôn từ mượt, ổn.",
                        "Thông tin hữu ích, áp dụng được.",
                        "Đọc xong có động lực hơn.",
                        "Nội dung đúng chủ đề mình đang cần.",
                        "Rất đáng tiền!",
                        "Tổng thể: tốt."
                    )

                    val comments = mutableListOf<Comment>()
                    val totalCommentsToCreate = 80

                    for (i in 0 until totalCommentsToCreate) {
                        val bId = insertedBookIds[i % insertedBookIds.size].toInt()
                        val uId = userIds[i % userIds.size]
                        val text = commentTexts[i % commentTexts.size]

                        comments.add(Comment(bookId = bId, userId = uId, content = text))
                    }

                    db.commentDao().insertAll(comments)
                }
            }
        }
    }

    /**
     * Tạo 5 user mẫu để test comment:
     * a/a, b/b, c/c, d/d, e/e
     * - Chỉ tạo nếu username chưa tồn tại (tránh trùng).
     */
    private fun ensureDummyUsers(db: AppDatabase) {
        val dummy = listOf(
            "a" to "a",
            "b" to "b",
            "c" to "c",
            "d" to "d",
            "e" to "e"
        )

        for ((u, p) in dummy) {
            if (db.userDao().checkUser(u) == null) {
                db.userDao().insertIgnore(
                    User(
                        username = u,
                        password = p,
                        phone = "123456789",
                        role = Roles.USER
                    )
                )
            }
        }
    }
}
