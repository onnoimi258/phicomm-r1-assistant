# Thay đổi so với mã nguồn nền

Bản này dựa trên DB-Robot R1 (https://github.com/ledienbien-ai/db-robot-phincomR1),
phát hành theo Apache License 2.0. Tệp LICENSE và NOTICE được giữ nguyên.

Thay đổi của bản “R1 của Lực” v0.1.0:

- Đổi tên ứng dụng thành “R1 của Lực”, mã ứng dụng `vn.luc.r1assistant`, phiên bản 0.1.0.
- Không dùng máy chủ DB-Robot: máy chủ trợ lý mặc định là Xiaozhi chính thức
  (`https://api.tenclass.net/xiaozhi/ota/`), bỏ nút chọn máy chủ DB-Robot khỏi trang điều khiển.
- Địa chỉ cập nhật OTA trỏ tới kho phát hành riêng của dự án này (cần thay `OWNER`
  bằng tài khoản GitHub thật trước khi phát hành).
- Ký bằng khóa riêng của dự án để các bản OTA sau cài đè và giữ dữ liệu.
- Thêm công cụ MCP `self.reminder.create/list/delete/stop`: AI tự tạo lịch nhắc
  khi người dùng nói, không nhập tay.
- Khi đến giờ, loa phát tiếng nhắc và đọc lặp lại nội dung lịch nếu loa có giọng
  đọc tiếng Việt; ngừng khi bấm nút trên đầu loa hoặc AI gọi `self.reminder.stop`.
