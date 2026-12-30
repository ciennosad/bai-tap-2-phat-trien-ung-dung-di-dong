# Kế Hoạch Của Tôi

Ứng dụng Android native giúp lập kế hoạch công việc cá nhân **hoàn toàn offline**, kết hợp tờ lịch bloc và **lịch âm Việt Nam** tính trực tiếp trên thiết bị.

## Thông tin bài tập

- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android)
- **Mã học phần:** `TEE0419`
- **Bài tập:** Bài tập số 2

## Tác giả

- **Họ và tên:** Dương Đình Kiền
- **MSSV:** `K235480106109`
- **Lớp:** `K59KTP.K01`

## Ý tưởng

Ứng dụng hướng đến người dùng Việt Nam muốn quản lý lịch làm việc hằng ngày gọn nhẹ, riêng tư và không phụ thuộc Internet. Mọi dữ liệu công việc và cài đặt đều lưu cục bộ trên máy; lịch âm được tính trực tiếp bằng thuật toán thiên văn **Hồ Ngọc Đức** (múi giờ UTC+7, có xử lý tháng nhuận và Can Chi ngày/năm).

- Không đăng nhập, không gọi API hay AI bên trong ứng dụng.
- Giao diện 100% tiếng Việt, nền sáng dịu `#EAF3F0`, thẻ trắng bo góc `16dp`, hỗ trợ chế độ tối.

## Chức năng chính

Thanh điều hướng dưới cùng gồm **4 mục**:

### 1. Trang chủ
- Tờ lịch kiểu lịch bloc gồm dải đỏ ghi tháng/năm dương lịch và thứ, số ngày dương lớn màu đỏ, đồng hồ chạy trực tiếp (`HH:mm:ss`) cập nhật mỗi giây theo giờ máy.
- Hiển thị ngày/tháng âm lịch (có ghi chú `(nhuận)` khi vào tháng nhuận), Can Chi của ngày và năm (có thể ẩn/hiện trong **Cài đặt**).
- Danh sách công việc hôm nay xếp theo giờ, có ô tích hoàn thành, nhãn tiến độ (dạng `X/Y đã xong`), trạng thái trễ giờ nếu quá hạn và nhấn vào thẻ để chỉnh sửa.
- Nút **Thêm công việc** mở biểu mẫu thêm nhanh.

### 2. Lên lịch
- Lịch cả tháng với tuần bắt đầu từ Thứ Hai (`T2`–`CN`), nút chuyển tháng trước/sau và nút quay về **Hôm nay**.
- Mỗi ô ngày hiển thị ngày dương, ngày âm nhỏ (khi bật lịch âm; tô màu đỏ ngày mùng 1, ngày rằm và Chủ Nhật) cùng dấu chấm nếu ngày đó có công việc.
- Chạm vào một ngày để xem công việc trong ngày; hỗ trợ **thêm**, **sửa**, **xóa** (hộp thoại xác nhận trước khi xóa).
- Biểu mẫu công việc gồm: tên (bắt buộc), ghi chú, chọn ngày (`DatePicker`), chọn giờ 24h (`TimePicker`), mức ưu tiên (`Cao`, `Vừa`, `Thấp`) và danh mục (`Học tập`, `Cá nhân`, `Sức khỏe`).

### 3. Thống kê
- Bộ lọc xem **Theo tuần** (Thứ Hai – Chủ Nhật hiện tại) hoặc **Theo tháng** (tháng hiện tại).
- Biểu đồ vòng tròn hiển thị tỷ lệ hoàn thành chung.
- 3 thẻ số liệu: **Đã xong**, **Chưa xong**, **Quá hạn**.
- Thanh tiến độ hoàn thành theo từng danh mục (`Học tập`, `Cá nhân`, `Sức khỏe`).
- Hiển thị trạng thái trống kèm ảnh minh họa khi chưa có công việc trong khoảng thời gian đã chọn.

### 4. Cài đặt
- **Thông báo & nhắc việc:** bật/tắt thông báo (xin quyền `POST_NOTIFICATIONS` trên Android 13+), kiểm tra và mở cài đặt quyền báo thức chính xác (`SCHEDULE_EXACT_ALARM`) trên Android 12+.
- **Nhắc trước giờ làm:** chọn `5p`, `15p`, `30p` hoặc `Khác` (tự nhập `0`–`1440` phút, mặc định `15` phút).
- **Giờ nhắc xem việc trong ngày:** chọn bằng `TimePicker` (mặc định `07:00`).
- **Màu giao diện** áp dụng cho toàn ứng dụng: Xanh ngọc `#0F766E` (mặc định), Xanh dương `#1D4ED8`, Tím `#6D28D9`, Hồng `#BE185D`, Cam `#C2410C`.
- **Chế độ tối** và **Hiển thị lịch âm:** bật/tắt tức thì và lưu lại.
- **Hướng dẫn sử dụng:** mở màn hình giải thích ngắn cách dùng 4 mục.
- **Xóa toàn bộ dữ liệu:** hỏi xác nhận trước khi xóa tất cả công việc và hủy lịch nhắc.
- **Thông tin tác giả:** hiển thị họ tên, MSSV và lớp.

*Cơ chế nhắc nhở chạy nền:* dùng `AlarmManager` (`setExactAndAllowWhileIdle`, tự chuyển sang `setAndAllowWhileIdle` nếu chưa cấp quyền báo thức chính xác), `ReminderReceiver` và `BootReceiver` để đặt lại lịch nhắc khi khởi động lại máy, đổi giờ/múi giờ hoặc thay đổi trạng thái quyền báo thức chính xác.

## Công nghệ sử dụng

- **Ngôn ngữ & Build:** Kotlin `2.4.21`, Android Gradle Plugin `9.1.1`, KSP `2.3.14`, Java `11`
- **Cấu hình Android:** `minSdk 26`, `targetSdk 37`, `compileSdk 37` (`applicationId`: `com.aistudio.kehoachcuatoi.dktqvn`)
- **Giao diện:** Jetpack Compose (BOM `2026.06.01`), Material 3, Navigation Compose `2.8.9`, Activity Compose `1.10.1`
- **Kiến trúc & Trạng thái:** MVVM (`ViewModel`, `StateFlow`), Lifecycle Compose `2.8.7`, Kotlin Coroutines `1.10.2`
- **Lưu trữ cục bộ:** Room `2.7.0` (công việc), DataStore Preferences `1.1.7` (cài đặt)
- **Tiện ích & Giao diện bổ trợ:** Coil Compose `2.7.0` (hiển thị ảnh trạng thái trống), font cục bộ `Be Vietnam Pro` và `Lora` trong `res/font/`, `java.time`
- **Thông báo & Lịch hẹn:** `AlarmManager`, `NotificationCompat`, `BroadcastReceiver`
- **Kiểm thử:** JUnit `4.13.2`, Robolectric `4.16.1` (đã có `LunarCalendarTest` kiểm chứng `31/12/2026`, `6/2/2027`, Tết `2026` và tháng 6 nhuận `2025`)

## Cách clone repo, build APK và chạy ứng dụng

### 1. Clone dự án
```bash
git clone <URL-repo-cua-ban>
cd <ten-thu-muc-repo>
```

### 2. Mở và build APK bằng Android Studio
- Mở **Android Studio** (bản hỗ trợ AGP 9.x / Kotlin Compose).
- Chọn **Open** và trỏ tới thư mục gốc dự án, chờ Gradle đồng bộ (**Sync Project with Gradle Files**).
- Để xuất file APK debug, chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)** (hoặc chạy `./gradlew assembleDebug` trong Terminal). File APK nằm tại `app/build/outputs/apk/debug/`.

### 3. Chạy trên máy ảo hoặc điện thoại thật
- **Máy ảo (AVD):** tạo hoặc chọn máy ảo Android `8.0` (API `26`) trở lên trong **Device Manager**, sau đó nhấn **Run**.
- **Điện thoại thật:** bật **Tùy chọn nhà phát triển > Gỡ lỗi USB (USB Debugging)**, kết nối máy với máy tính qua cáp USB, chọn thiết bị trên Android Studio và nhấn **Run**.
- **Chạy unit test lịch âm (tùy chọn):**
  ```bash
  ./gradlew :app:testDebugUnitTest --tests com.example.LunarCalendarTest
  ```

## Hướng dẫn sử dụng nhanh

1. Mở tab **Trang chủ** để xem tờ lịch bloc hôm nay, ngày âm/Can Chi, đồng hồ và tích hoàn thành các việc trong ngày.
2. Nhấn **Thêm công việc** (ở **Trang chủ** hoặc tab **Lên lịch**), nhập tên công việc, chọn ngày, giờ, mức ưu tiên, danh mục rồi nhấn **Lưu công việc**.
3. Trong tab **Lên lịch**, chuyển tháng bằng mũi tên `<` / `>`, chạm vào ngày có chấm hoặc ngày bất kỳ để thêm, sửa hoặc xóa công việc (xác nhận khi xóa).
4. Mở tab **Thống kê**, chọn **Theo tuần** hoặc **Theo tháng** để theo dõi số việc đã xong, chưa xong, quá hạn và tỷ lệ theo từng danh mục.
5. Vào tab **Cài đặt** để cho phép quyền thông báo/báo thức chính xác, chỉnh thời gian nhắc trước, giờ nhắc sáng, đổi màu chủ đề, bật/tắt chế độ tối, lịch âm hoặc xem **Hướng dẫn sử dụng**.

## Nhật ký phát triển

Xem chi tiết quá trình thực hiện tại: [nhatky.md](nhatky.md)
