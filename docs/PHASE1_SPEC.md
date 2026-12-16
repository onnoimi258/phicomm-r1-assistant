# Đặc tả giai đoạn 1 — Phicomm R1

## 1. Phạm vi

Giai đoạn 1 gồm: tổng quan, nhắc việc bằng giọng nói, lệnh nhanh, sửa câu nghe sai và cập nhật OTA.
Xiaozhi vẫn là phần nghe/hiểu/trả lời ở phía sau. Chưa dựng server riêng.

## 2. Tạo lịch bằng giọng nói

Người dùng chỉ nói, ví dụ:

- “7 giờ 30 sáng hằng ngày nhắc uống thuốc”
- “Bảy giờ rưỡi tối nhắc chuẩn bị đồ đi dạy”
- “Sau 10 phút nhắc uống nước”
- “Ngày mai 6 giờ sáng nhắc dậy sớm”

AI phải tự tách: giờ, phút, sáng/trưa/chiều/tối, ngày, lặp lại và nội dung.
Với lịch quan trọng, AI đọc lại để người dùng nói OK xác nhận trước khi lưu, tránh Xiaozhi nghe sai giờ.

Công cụ AI gọi khi tạo lịch:

```json
{
  "tool": "create_reminder",
  "time": "07:30",
  "text": "Uống thuốc",
  "repeat": "daily",
  "date": null,
  "source": "voice"
}
```

Các công cụ đi kèm: `list_reminders`, `delete_reminder`, `snooze_reminder`, `confirm_reminder`.

## 3. Nhắc lặp lại

- Đến giờ, loa nói nội dung nhắc và lặp lại mỗi 5–15 giây tùy cài đặt.
- Chỉ ngừng khi: nói OK, bấm nút trên đầu loa, hoặc hoãn.
- Từ lần nhắc thứ 3: đèn nhấp nháy mạnh hơn, âm lượng tăng dần.
- Ghi lại giờ xác nhận.
- Quá lâu không ai xác nhận: gửi thông báo về điện thoại (giai đoạn sau nếu cần tài khoản/thông báo).

## 4. Giao diện

- Tổng quan: đồng hồ, lịch âm, thời tiết Huế, trạng thái loa, câu vừa nghe.
- Sửa câu nghe sai rồi gửi lại, không cần nói lại.
- Lệnh nhanh: thời tiết, lịch âm, radio, nhạc thiếu nhi, kể chuyện, lệnh tắt “đi dạy”.
- Nhắc việc: danh sách lịch AI đã tạo, bật/tắt, xóa, thử nhắc.
- Cập nhật: phiên bản hiện tại, kiểm tra bản mới, nội dung thay đổi, nút cập nhật.

## 5. OTA — bắt buộc từ bản đầu

### Luồng cập nhật

1. Loa đọc file `update.json` trên kho phát hành khi khởi động, mỗi ngày một lần và khi người dùng bấm kiểm tra.
2. So sánh `versionCode`. Chỉ cập nhật khi bản trên kho cao hơn bản đang chạy.
3. Tải APK về bộ nhớ tạm.
4. Kiểm tra SHA-256 khớp với `update.json`; sai thì hủy, giữ bản cũ.
5. Sao lưu lịch nhắc và cài đặt trước khi cài.
6. Mặc định hỏi người dùng bằng giọng nói/giao diện/nút trên loa. Không cài khi đang nhắc việc hoặc đang phát nhạc quan trọng.
7. Cài đè cùng tên gói, cùng khóa ký, giữ nguyên dữ liệu.
8. Mở lại app, khôi phục lịch hẹn và báo “Đã cập nhật lên bản X”.

### File update.json

```json
{
  "versionName": "0.2.0",
  "versionCode": 2,
  "apkUrl": "https://example.com/r1-assistant-0.2.0.apk",
  "sha256": "mã-kiểm-tra-của-file-apk",
  "notes": ["Thêm nhắc uống thuốc lặp lại", "Sửa lỗi nghe sai"],
  "mandatory": false,
  "minVersionCode": 1
}
```

### Quy tắc an toàn

- Không đổi `applicationId`/tên gói.
- Ký mọi bản bằng cùng một khóa; sao lưu khóa ở nơi an toàn, không đưa lên kho công khai.
- Tăng `versionCode` ở mỗi bản phát hành.
- Bản lỗi không được làm mất lịch: sao lưu trước, cài đè, không gỡ app.
- Có kênh `stable` và `test` nếu sau này phát hành cho nhiều loa.

## 6. Dữ liệu lưu trên loa

```json
{
  "id": "uuid",
  "time": "07:30",
  "text": "Uống thuốc",
  "repeat": "daily",
  "date": null,
  "enabled": true,
  "repeatSeconds": 10,
  "source": "voice",
  "lastConfirmedAt": null
}
```

## 7. Kiểm tra đạt yêu cầu

- Nói 4 câu mẫu ở mục 2, AI tạo đúng lịch mà không nhập tay.
- Đến giờ loa nhắc lặp lại; nói OK thì ngừng; bấm nút trên đầu cũng ngừng.
- Hoãn 5 phút thì nhắc lại.
- Up bản 0.2.0 qua OTA: không cắm máy tính, lịch và cài đặt còn nguyên.
- Tải file cập nhật bị hỏng/sai mã kiểm tra: loa từ chối và vẫn chạy bản cũ.
