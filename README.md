# INT4211 - LẬP TRÌNH TRÊN CÁC THIẾT BỊ DI ĐỘNG
## BÁO CÁO THỰC HÀNH LAB A13: SQLITE (2) – CRUD HOÀN CHỈNH

---

### THÔNG TIN SINH VIÊN
* **Họ và tên:** Đỗ Lê Tuấn Đạt
* **Mã số sinh viên (MSSV):** 231A290089
* **Lớp học phần:** Lập trình thiết bị di động (INT4211)
* **Môi trường thực thi:** Android Studio trên macOS (Apple Silicon)
* **Thiết bị thử nghiệm:** Máy ảo Pixel 8 (Android 17, API 37.1 – aarch64)
* **Repository GitHub:** `https://github.com/tuandatdl/A13_231A290089` (Private, đã mời giảng viên làm Collaborator)

---

### CÁC MỤC ĐÃ HOÀN THÀNH

#### 1. Nâng cấp cơ sở dữ liệu an toàn (`DB_VERSION = 2` & `ALTER TABLE`) (Phần 2)
* Nâng phiên bản CSDL từ `1` lên `2`, bổ sung cột `email` cho bảng `sinh_vien`.
* Cài đặt `onUpgrade` dạng bậc thang (`if (oldVersion < 2)`) dùng `ALTER TABLE sinh_vien ADD COLUMN email TEXT` để bảo toàn 100% dữ liệu sinh viên cũ trên thiết bị người dùng, kèm `onDowngrade` chống crash khi hạ cấp.

#### 2. Hoàn thiện 4 tác vụ CRUD, Tìm kiếm & Sắp xếp trong `SinhVienDao` (Phần 4)
* **CRUD đầy đủ:** `themMoi` (`insert`), `danhSach` (`query`), `capNhat` (`update` theo `WHERE id = ?` trả về số dòng bị tác động), `xoa` (`delete`).
* **Chống SQL Injection:** Tìm kiếm `LIKE ?` với ký tự đại diện `%` đặt bên trong mảng `selectionArgs`, không nối chuỗi trực tiếp; mệnh đề `ORDER BY` lọc qua danh sách trắng (`cotSapXep`) hỗ trợ 3 kiểu sắp xếp (Họ tên `COLLATE NOCASE`, Điểm giảm dần, Mã SV).
* **Transaction an toàn (`xoaNhieu`):** Gom nhiều lệnh `delete` vào một giao dịch duy nhất bằng `beginTransaction()`, `setTransactionSuccessful()` và `endTransaction()` trong khối `try-finally`.

#### 3. Màn hình Form dùng chung & Kiểm tra dữ liệu 3 lớp (Phần 6, 7, 8)
* Dùng chung một `FormActivity` cho cả Thêm mới và Sửa (phân biệt qua `EXTRA_SINH_VIEN`).
* Kiểm tra trùng mã SV qua `trungMaSv(maSv, idDangSua)` có loại trừ chính bản ghi đang sửa (`AND id <> ?`), báo lỗi trực quan bằng `setError` + `requestFocus`.
* Tích hợp `SearchView` trên `Toolbar` và tính năng xóa có `Snackbar` **Hoàn tác** chèn lại bản ghi vào SQLite.

#### 4. Bài tập nâng cao: Xuất danh sách sinh viên ra tệp CSV chuẩn UTF-8 BOM
* Bổ sung mục menu **Xuất danh sách ra CSV**, ghi toàn bộ danh sách hiện tại ra thư mục `getExternalFilesDir(null)` kèm ký tự `\uFEFF` ở đầu tệp giúp Microsoft Excel mở đúng định dạng tiếng Việt.
