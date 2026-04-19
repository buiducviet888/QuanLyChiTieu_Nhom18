💰 Dự Án Quản Lý Chi Tiêu - Nhóm 18

Dự án cuối kỳ môn Nhập môn Công nghệ phần mềm. Hệ thống giúp người dùng quản lý tài chính cá nhân, theo dõi thu nhập, chi tiêu và lập kế hoạch tiết kiệm một cách trực quan, khoa học.

👥 Thành viên nhóm
Bùi Đức Việt - K24DTCN295

Đoàn Đại Long Vũ - B24DTCN026

🚀 Chức năng chính
1. Giao diện Màn hình chính

Thiết kế theo phong cách hiện đại, tối ưu trải nghiệm người dùng với các khu vực:

Sidebar Điều hướng: Truy cập nhanh các tab Trang chủ, Giao dịch, Phân tích và Cài đặt.

Thẻ thông số (Cards): Hiển thị trực quan Tổng thu, Tổng chi và Số dư hiện tại trong tháng.

Biểu đồ cơ cấu: Sử dụng biểu đồ tròn (Pie Chart) để phân tích tỉ lệ các nhóm chi tiêu (Ăn uống, Di chuyển...).

Lịch sử giao dịch: Bảng danh sách rút gọn hiển thị các biến động tài chính mới nhất.

2. Quản lý cơ bản
Đăng nhập/Đăng ký: Bảo mật, phân quyền dữ liệu theo từng User ID riêng biệt.

Quản lý Thu/Chi: Thêm, sửa, xóa và tìm kiếm các giao dịch tài chính hàng ngày.

Tích lũy mục tiêu: Cho phép người dùng thiết lập các mục tiêu tài chính.

Giao dịch gần đây: Bảng hiển thị lịch sử các biến động số dư mới nhất.

3. Phân tích tài chính chuyên sâu

Dashboard Tổng quan: Theo dõi dòng tiền Thu - Chi - Tích lũy qua biểu đồ cột 12 tháng.

Biến động danh mục: Biểu đồ Bar Chart tương tác, cho phép theo dõi chi tiết xu hướng chi tiêu của từng hạng mục (Ăn uống, Di chuyển, Shopping...).

Top chi tiêu linh hoạt: Lọc danh sách các khoản chi lớn nhất theo Tháng hoặc Cả năm.

Trợ lý Tài chính AI: Tự động tính toán mức chi tiêu trung bình ngày, dự báo số ngày có thể duy trì dựa trên số dư hiện tại và đưa ra cảnh báo nếu chi tiêu vượt ngưỡng 80% thu nhập.

🛠 Công nghệ sử dụng

Ngôn ngữ: Java (Swing, JDBC)

Giao diện: FlatLaf (Modern UI), Java 2D.

Thư viện đồ họa: JFreeChart (Vẽ biểu đồ động).

Cơ sở dữ liệu: Microsoft SQL Server.

Quản lý dự án: Maven.

📥 Cài đặt và Sử dụng

Clone dự án: git clone https://github.com/buiducviet888/QuanLyChiTieu_Nhom18.git

Import: Mở IntelliJ IDEA và chọn Open, tìm đến thư mục dự án (chọn file pom.xml để Maven tự động tải thư viện).

Database: * Chạy file Script SQL đính kèm để tạo cấu trúc bảng và dữ liệu mẫu.

Cấu hình lại thông tin User/Password kết nối SQL Server trong class kết nối của dự án.

Khởi chạy: Chạy file MainView.java hoặc LoginView.java để bắt đầu trải nghiệm ứng dụng.
