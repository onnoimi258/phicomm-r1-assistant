# Trợ lý Phicomm R1 của Lực

Dự án trợ lý tiếng Việt cho loa Phicomm R1, dùng Xiaozhi ở phía sau.
Mục tiêu: giao diện và tính năng là của riêng Lực, không phải dựng server riêng ở giai đoạn đầu.

## Nguyên tắc bắt buộc

1. **Nói là AI tự tạo lịch.** Người dùng nói “7 giờ 30 sáng hằng ngày nhắc uống thuốc”, AI tự tạo lịch. Không bắt nhập tay giờ/nội dung.
2. **Nhắc lặp lại đến khi xác nhận.** Đến giờ loa nói lặp lại cho tới khi người dùng nói OK hoặc bấm nút trên đầu loa.
3. **OTA ngay từ bản đầu.** Chỉ cài thủ công lần đầu. Bản mới được tải và cài đè qua mạng, giữ nguyên lịch nhắc/cài đặt. Không cài lại từ đầu mỗi lần up bản mới.
4. **Không tự cài cập nhật lúc đang nhắc việc.** Mặc định loa hỏi trước; có thể chọn tự cài ban đêm.

## Giai đoạn 1

- [x] Đặc tả giai đoạn 1 và OTA
- [x] Bộ hiểu câu lệnh tạo lịch tiếng Việt (bản nền, có kiểm thử)
- [x] Logic kiểm tra bản cập nhật OTA (bản nền, có kiểm thử)
- [x] Giao diện web giai đoạn 1 để xem/thử
- [x] Mẫu file thông tin bản cập nhật và công cụ tạo file phát hành
- [x] Tích hợp vào app chạy trên R1 (bản fork đổi tên, không dùng máy chủ DB-Robot)
- [x] Công cụ để AI Xiaozhi gọi tạo lịch (`self.reminder.create/list/delete/stop`)
- [x] Bộ đếm giờ trên loa tự nhắc lặp lại (chuông + đọc nội dung nếu loa có giọng tiếng Việt)
- [x] Khóa ký cố định của dự án và quy trình build/phát hành OTA trên GitHub
- [ ] Đóng gói APK thành công và kiểm tra trên loa thật
- [ ] Cài lần đầu lên R1 và thử OTA lên bản kế tiếp

## Cấu trúc

- `docs/PHASE1_SPEC.md` — đặc tả đầy đủ
- `src/reminder-parser.js` — hiểu câu nói tạo lịch
- `src/ota.js` — quyết định có cập nhật hay không
- `tests/` — kiểm thử tự động
- `ota/update-manifest.example.json` — mẫu thông tin bản mới loa sẽ đọc
- `tools/make-release-manifest.js` — tạo thông tin phát hành kèm mã kiểm tra SHA-256
- `web/index.html` — giao diện thử giai đoạn 1

## Chạy kiểm thử

```bash
node tests/reminder-parser.test.js
node tests/ota.test.js
```

## Cách phát hành bản mới sau này

1. Tăng số phiên bản, ví dụ `0.1.0` → `0.2.0`.
2. Đóng gói APK và ký bằng **cùng một khóa** như bản đầu.
3. Đưa APK lên kho phát hành (dự kiến GitHub Releases).
4. Tạo `update.json` bằng công cụ trong `tools/`, gồm phiên bản, đường dẫn APK, mã SHA-256 và nội dung thay đổi.
5. Loa đọc `update.json`, thấy bản mới thì tải về, kiểm tra mã, sao lưu lịch/cài đặt rồi hỏi người dùng trước khi cài đè.

Không đổi tên gói ứng dụng và không làm mất khóa ký. Hai thứ đó quyết định loa có nhận cập nhật và giữ dữ liệu hay không.
