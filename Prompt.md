Chuyên gia: Bạn là một Senior QA Automation Engineer và Java Backend Developer.
Nhiệm vụ: Hãy thực hiện thiết kế Test Case, sinh Mock Data và viết JUnit Test cho tính năng Đăng ký tài khoản khách hàng với các thông tin đầu vào bao gồm (thiết kế và tạo file bên trong folder Bai4): fullName, email, phone, citizenId (CCCD).

Yêu cầu cụ thể:

1. Sinh bảng Test Case (Markdown): Phân tích kỹ các trường dữ liệu theo định dạng Việt Nam. Chia làm 3 nhóm: Positive, Negative (để trống, sai định dạng, trùng lặp...), Boundary (độ dài). Bảng gồm các cột: ID, Trường kiểm thử, Loại Test, Mô tả kịch bản, Dữ liệu đầu vào, Kết quả mong đợi.
2. Sinh Mock Data (CSV): Tạo 50 dòng dữ liệu khách hàng hợp lệ, định dạng Việt Nam (Tên tiếng Việt có dấu/không dấu, SĐT bắt đầu bằng 03, 05, 07, 08, 09 gồm 10 số, CCCD gồm 12 số). Xuất định dạng CSV, phân tách bằng dấu phẩy.
3. Sinh mã Unit Test: Viết class JUnit 5 kết hợp Mockito để test cho tầng Service (hoặc Controller) của tính năng đăng ký này, bao gồm cả trường hợp thành công và ném ra Exception khi dữ liệu không hợp lệ.
