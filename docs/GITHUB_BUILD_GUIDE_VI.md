# Đưa mã nguồn lên GitHub để build APK đầu tiên (bản sửa 16/12/2026)

Mục đích: GitHub build hộ file cài APK, vì máy của Muse hiện không tải được
thư viện Android qua mạng của nó. Sau bản cài đầu tiên, loa tự cập nhật OTA,
không cài lại từ đầu.

## Cách dễ nhất: kết nối GitHub với Muse

1. Nếu chưa có tài khoản GitHub, đăng ký miễn phí tại github.com bằng email của bạn.
2. Kết nối GitHub với Muse bằng liên kết Muse gửi trong chat, rồi chọn kho
   (repository) cho Muse được phép truy cập.
3. Muse sẽ lo phần còn lại: tạo/đưa mã nguồn lên kho, điền địa chỉ kho vào
   app trước bản cài đầu tiên, chạy build và kiểm tra lỗi nếu có.

## Điểm quan trọng về Private / Public (bản hướng dẫn cũ ghi sai)

- **Kho Private** (riêng tư): build thử trên GitHub Actions thì được, nhưng
  **loa không tự tải được bản cập nhật OTA** từ kho riêng tư, vì loa không
  đăng nhập GitHub.
- Vì vậy, trước khi cài bản đầu tiên lên loa, kho chứa file phát hành
  (`update.json` + APK) phải để **Public** (công khai), hoặc tách riêng một
  kho Public chỉ chứa file phát hành.
- Để Public vẫn an toàn nếu tuân thủ: mã nguồn gốc DB-Robot là Apache-2.0,
  và **tuyệt đối không đưa khóa ký, mật khẩu, mật khẩu Wi-Fi lên kho**.
  Khóa ký chỉ đặt trong GitHub Actions Secrets
  (`LUC_R1_KEYSTORE_BASE64`, `LUC_R1_KEYSTORE_PASSWORD`,
  `LUC_R1_KEY_PASSWORD`) — phần này Muse sẽ hướng dẫn riêng, không tự
  đoán và không gửi khóa qua chat thường.

## Nếu tự làm thủ công trên Windows

1. Dùng file mã nguồn sạch mới nhất Muse gửi (bản đã loại bỏ mọi
   `*.keystore` và file tạm), không dùng bản zip cũ.
2. Tạo kho tên ví dụ `phicomm-r1-assistant`. Nếu muốn loa OTA trực tiếp từ
   kho này thì chọn **Public**; không tick thêm README/.gitignore.
3. Giải nén zip, tải toàn bộ nội dung lên kho, nhớ cả thư mục ẩn `.github`
   (thiếu nó thì build tự động không chạy), rồi bấm **Commit changes**.
4. Chưa bấm chạy build ngay: workflow cần 3 Actions Secrets ở trên, thiếu
   sẽ lỗi ở bước khôi phục khóa ký. Báo Muse để được hướng dẫn đặt Secrets.
5. Sau khi Secrets xong: tab **Actions** → **Build and release R1 assistant**
   → **Run workflow**. Build xong tải APK ở mục **Artifacts**.

## Việc phải làm trước bản cài đầu tiên

- Điền đúng địa chỉ kho GitHub vào app (hiện đang để chỗ trống `OWNER` trong
  `AppConfig.kt`), để loa biết chỗ kiểm tra bản mới qua OTA. Cài bản đầu mà
  chưa điền thì loa không biết đường cập nhật.
- Không đổi tên gói ứng dụng (`vn.luc.r1assistant`) và không làm mất khóa ký:
  hai thứ đó quyết định loa có nhận OTA và giữ lịch/cài đặt hay không.
