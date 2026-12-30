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

Ứng dụng lập kế hoạch cá nhân có lịch âm, hoạt động hoàn toàn **không cần mạng** để đảm bảo nhanh gọn, riêng tư và gần gũi với thói quen xem lịch của người Việt.

- Không đăng nhập, không gọi API hay AI bên trong ứng dụng.
- Lịch âm tính trực tiếp trên máy bằng thuật toán thiên văn **Hồ Ngọc Đức** (múi giờ UTC+7, có xử lý tháng nhuận và Can Chi ngày/năm).
- Mọi mốc ngày giờ trong ứng dụng (đồng hồ, lịch tháng, thống kê, báo thức) đều đồng bộ theo **giờ Việt Nam (`Asia/Ho_Chi_Minh`, UTC+7)**.
- Giao diện 100% tiếng Việt, nền sáng dịu `#EAF3F0`, thẻ trắng bo góc `16dp`, hỗ trợ chế độ tối.

## Chức năng chính

Thanh điều hướng dưới cùng gồm **4 mục**:

### 1. Trang chủ
- Tờ lịch kiểu lịch bloc: dải đỏ ghi tháng/năm dương lịch và thứ, số ngày dương lớn màu đỏ, đồng hồ chạy trực tiếp bên trong tờ lịch theo giờ Việt Nam (`HH:mm:ss (Giờ VN • UTC+7)`).
- Hiển thị ngày/tháng âm lịch (ghi chú `(nhuận)` nếu vào tháng nhuận), Can Chi của ngày và năm (có thể ẩn/hiện trong **Cài đặt**).
- Danh sách công việc hôm nay xếp theo giờ, có ô tích hoàn thành, nhãn tiến độ (`X/Y đã xong`), đánh dấu trễ giờ nếu quá hạn và nhấn vào thẻ để chỉnh sửa.
- Nút **Thêm công việc** mở biểu mẫu thêm nhanh.

### 2. Lên lịch
- Lịch cả tháng với tuần bắt đầu từ Thứ Hai (`T2`–`CN`), mũi tên chuyển tháng trước/sau và nút quay nhanh về **Hôm nay**.
- Mỗi ô ngày hiển thị ngày dương, ngày âm nhỏ (khi bật lịch âm; tô màu đỏ ngày mùng 1, ngày rằm và Chủ Nhật) cùng dấu chấm nếu ngày đó có công việc.
- Chạm vào một ngày để xem công việc trong ngày; hỗ trợ **thêm**, **sửa**, **xóa** (có hộp thoại xác nhận trước khi xóa).
- Biểu mẫu công việc gồm: tên (bắt buộc), ghi chú, chọn ngày (`DatePicker`), chọn giờ 24h (`TimePicker`), mức ưu tiên (`Cao`, `Vừa`, `Thấp`) và danh mục (`Học tập`, `Cá nhân`, `Sức khỏe`).

### 3. Thống kê
- Bộ lọc xem **Theo tuần** (Thứ Hai – Chủ Nhật hiện tại) hoặc **Theo tháng** (tháng hiện tại).
- Biểu đồ vòng tròn tỷ lệ hoàn thành chung và 3 thẻ số liệu: **Đã xong**, **Chưa xong**, **Quá hạn**.
- Thanh tiến độ hoàn thành theo từng danh mục (`Học tập`, `Cá nhân`, `Sức khỏe`).
- Trạng thái trống kèm ảnh minh họa khi khoảng thời gian đang chọn chưa có công việc.

### 4. Cài đặt
- **Thông báo & nhắc việc:** bật/tắt thông báo (xin quyền `POST_NOTIFICATIONS` trên Android 13+), kiểm tra và mở cài đặt quyền báo thức chính xác (`SCHEDULE_EXACT_ALARM`) trên Android 12+.
- **Nhắc trước giờ làm:** chọn `5p`, `15p`, `30p` hoặc `Khác` (tự nhập `0`–`1440` phút, mặc định `15` phút).
- **Giờ nhắc xem việc trong ngày:** chọn bằng `TimePicker` (mặc định `07:00`).
- **Màu giao diện** áp dụng toàn ứng dụng: Xanh ngọc `#0F766E` (mặc định), Xanh dương `#1D4ED8`, Tím `#6D28D9`, Hồng `#BE185D`, Cam `#C2410C`.
- **Chế độ tối** và **Hiển thị lịch âm:** bật/tắt tức thì và lưu lại bằng DataStore.
- **Hướng dẫn sử dụng:** mở màn hình giải thích ngắn cách dùng 4 mục.
- **Xóa toàn bộ dữ liệu:** hỏi xác nhận trước khi xóa tất cả công việc và hủy các lịch nhắc.
- **Thông tin tác giả:** hiển thị họ tên, MSSV và lớp.

*Nhắc nhở chạy nền:* dùng `AlarmManager` (`setExactAndAllowWhileIdle`, tự chuyển sang `setAndAllowWhileIdle` nếu chưa cấp quyền báo thức chính xác), `ReminderReceiver` và `BootReceiver` để đặt lại lịch nhắc sau khi khởi động lại máy, đổi giờ/múi giờ hoặc thay đổi quyền báo thức chính xác.

## Công nghệ sử dụng

- **Ngôn ngữ & Build:** Kotlin `2.4.21`, Android Gradle Plugin `9.1.1`, KSP `2.3.14`, Java `11`
- **Cấu hình Android:** `minSdk 26`, `targetSdk 37`, `compileSdk 37`, `applicationId`: `com.aistudio.kehoachcuatoi.dktqvn`
- **Giao diện:** Jetpack Compose (BOM `2026.06.01`), Material 3, Navigation Compose `2.8.9`, Activity Compose `1.10.1`
- **Kiến trúc & Trạng thái:** MVVM (`ViewModel`, `StateFlow`), Lifecycle Compose `2.8.7`, Kotlin Coroutines `1.10.2`
- **Lưu trữ cục bộ:** Room `2.7.0` (công việc), DataStore Preferences `1.1.7` (cài đặt)
- **Tài nguyên & Thư viện bổ trợ:** Coil Compose `2.7.0` (ảnh minh họa trạng thái trống), font cục bộ `Be Vietnam Pro` và `Lora`, `java.time`
- **Thông báo & Lịch hẹn:** `AlarmManager`, `NotificationCompat`, `BroadcastReceiver`
- **Kiểm thử:** JUnit `4.13.2`, Robolectric `4.16.1` (`LunarCalendarTest` kiểm chứng `31/12/2026`, `6/2/2027`, Tết `2026` và tháng 6 nhuận `2025`)

## Cấu trúc thư mục

```text
KeHoachCuaToi/
├── app/
│   ├── build.gradle.kts                    # Cấu hình build module app (SDK, dependencies)
│   ├── proguard-rules.pro                  # Quy tắc ProGuard/R8
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # Khai báo quyền, Activity và BroadcastReceiver
│       │   ├── java/com/example/
│       │   │   ├── KeHoachApp.kt           # Lớp Application khởi tạo DB, Repository, Alarm
│       │   │   ├── MainActivity.kt         # Activity chính, thanh điều hướng 4 mục & xin quyền
│       │   │   ├── data/                   # Tầng dữ liệu cục bộ (Room & DataStore)
│       │   │   │   ├── AppDatabase.kt      # Cơ sở dữ liệu Room
│       │   │   │   ├── SettingsRepository.kt # Lưu/đọc cài đặt bằng DataStore
│       │   │   │   ├── TaskDao.kt          # Truy vấn CRUD công việc
│       │   │   │   ├── TaskEntity.kt       # Thực thể công việc
│       │   │   │   ├── TaskModels.kt       # Enum ưu tiên, danh mục, màu chủ đề, AppSettings
│       │   │   │   └── TaskRepository.kt   # Điều phối dữ liệu công việc & lịch nhắc
│       │   │   ├── lunar/
│       │   │   │   └── LunarCalendar.kt    # Thuật toán âm lịch Hồ Ngọc Đức (UTC+7) & Can Chi
│       │   │   ├── notification/           # Tầng thông báo và báo thức nền
│       │   │   │   ├── AlarmScheduler.kt   # Đặt, hủy, đặt lại lịch nhắc bằng AlarmManager
│       │   │   │   ├── BootReceiver.kt     # Đặt lại lịch nhắc sau khi khởi động lại/đổi giờ
│       │   │   │   ├── NotificationHelper.kt # Tạo kênh & hiển thị thông báo nhắc việc
│       │   │   │   └── ReminderReceiver.kt # Nhận báo thức công việc & nhắc đầu ngày
│       │   │   ├── ui/
│       │   │   │   ├── components/         # Thành phần giao diện dùng chung
│       │   │   │   │   ├── ConfirmDialog.kt # Hộp thoại xác nhận xóa/xóa toàn bộ
│       │   │   │   │   ├── TaskFormSheet.kt # Biểu mẫu thêm/sửa (DatePicker & TimePicker)
│       │   │   │   │   └── TaskItemCard.kt # Thẻ hiển thị từng công việc
│       │   │   │   ├── screens/            # Các màn hình chính của ứng dụng
│       │   │   │   │   ├── HomeScreen.kt   # Trang chủ (lịch bloc, đồng hồ VN, việc hôm nay)
│       │   │   │   │   ├── ScheduleScreen.kt # Lên lịch (lịch tháng T2–CN, ngày âm, CRUD)
│       │   │   │   │   ├── StatsScreen.kt  # Thống kê (tuần/tháng, vòng tròn, danh mục)
│       │   │   │   │   ├── SettingsScreen.kt # Cài đặt (nhắc nhở, màu, tối, âm lịch, tác giả)
│       │   │   │   │   └── UserGuideScreen.kt # Màn hình Hướng dẫn sử dụng 4 mục
│       │   │   │   ├── theme/              # Giao diện Material 3
│       │   │   │   │   ├── Color.kt        # Bảng màu sáng/tối & màu lịch bloc
│       │   │   │   │   ├── Theme.kt        # Áp dụng 5 màu chủ đề & chế độ tối
│       │   │   │   │   └── Type.kt         # Kiểu chữ Be Vietnam Pro & Lora
│       │   │   │   └── viewmodel/
│       │   │   │       └── MainViewModel.kt # Quản lý trạng thái bằng StateFlow
│       │   │   └── util/
│       │   │       └── VietnamTime.kt      # Hàm lấy ngày giờ hiện tại theo Asia/Ho_Chi_Minh
│       │   └── res/                        # Tài nguyên Android
│       │       ├── drawable/               # Vector icon thông báo, ảnh minh họa, nền icon
│       │       ├── font/                   # Font cục bộ be_vietnam_pro.ttf, lora.ttf
│       │       ├── mipmap-*/               # Biểu tượng ứng dụng thích ứng theo mật độ màn hình
│       │       ├── values/                 # Chuỗi tiếng Việt (strings.xml), màu, theme
│       │       └── xml/                    # Quy tắc sao lưu và trích xuất dữ liệu
│       ├── test/                           # Kiểm thử đơn vị (JVM / Robolectric)
│       │   ├── java/com/example/
│       │   │   ├── LunarCalendarTest.kt    # Test thuật toán âm lịch & tháng nhuận
│       │   │   ├── ExampleRobolectricTest.kt
│       │   │   └── ExampleUnitTest.kt
│       │   └── resources/
│       │       └── robolectric.properties
│       └── androidTest/java/com/example/
│           └── ExampleInstrumentedTest.kt  # Kiểm thử thiết bị (mặc định dự án)
├── gradle/
│   ├── libs.versions.toml                  # Quản lý phiên bản thư viện tập trung
│   └── wrapper/                            # Gradle Wrapper
├── images/                                 # Chỉ chứa 25 ảnh chụp màn hình dùng trong nhatky.md
│   ├── 01-y-tuong-ban-dau.jpg              # Lên ý tưởng ban đầu & bản phác thảo
│   ├── 02-thiet-ke-lich-bloc-am-lich.jpg   # Cập nhật thiết kế lịch bloc & lịch âm
│   ├── 03-de-xuat-4-muc-chuc-nang.jpg      # Đề xuất chi tiết 4 mục chức năng
│   ├── 04-chot-prompt-ai-studio.jpg        # Chốt prompt sinh code Android
│   ├── 05-tong-hop-yeu-cau-va-huong-dan.jpg # Tổng hợp yêu cầu kỹ thuật
│   ├── 06-prompt-viet-readme.jpg           # Prompt viết README.md
│   ├── 07-aistudio-sinh-code-trang-chu.jpg # Giao diện Trang chủ sau khi sinh code
│   ├── 08-aistudio-them-cong-viec.jpg      # Kiểm thử thêm công việc & giờ VN
│   ├── 09-kiem-thu-thong-bao-nen.jpg       # Thông báo nhắc việc trên khay thông báo
│   ├── 10-len-lich-che-do-toi.jpg          # Lên lịch chế độ tối (ngày 31/12/2026)
│   ├── 11-thong-ke-che-do-toi.jpg          # Thống kê chế độ tối
│   ├── 12-push-github.jpg                  # Đồng bộ dự án lên GitHub
│   ├── 13-cai-dat-may-ao-sdk.jpg           # Cài đặt SDK & máy ảo Pixel 7
│   ├── 14-trang-chu-mau-xanh-ngoc.jpg      # Trang chủ màu xanh ngọc trên máy ảo
│   ├── 15-android-studio-build-thanh-cong.jpg # Android Studio build APK thành công
│   ├── 16-trang-chu-thong-bao-mau-hong.jpg # Trang chủ màu hồng & thông báo nổi
│   ├── 17-thong-ke-mau-hong.jpg            # Thống kê màu hồng (100%)
│   ├── 18-cai-dat-va-tac-gia.jpg           # Cài đặt, màu giao diện & tác giả
│   ├── 19-dien-thoai-icon-app.jpg          # Biểu tượng app trên điện thoại thật
│   ├── 20-dien-thoai-trang-chu.jpg         # Trang chủ trên điện thoại thật
│   ├── 21-dien-thoai-len-lich-30-12.jpg    # Lên lịch 30/12/2026 trên điện thoại thật
│   ├── 22-dien-thoai-len-lich-31-12.jpg    # Lên lịch 31/12/2026 trên điện thoại thật
│   ├── 23-dien-thoai-cai-dat-nhac-nho.jpg  # Cài đặt nhắc nhở trên điện thoại thật
│   ├── 24-dien-thoai-cai-dat-tac-gia.jpg   # Cài đặt & tác giả trên điện thoại thật
│   └── 25-dien-thoai-thong-bao-that.jpg    # Thông báo nhắc việc trên điện thoại thật
├── build.gradle.kts                        # Cấu hình Gradle gốc
├── settings.gradle.kts                     # Tên dự án & khai báo module :app
├── gradle.properties                       # Tham số Gradle
├── gradlew                                 # Script chạy Gradle Wrapper
├── metadata.json                           # Thông tin nhận diện dự án trên AI Studio
├── nhatky.md                               # Nhật ký quá trình thực hiện bài tập
└── README.md                               # Tài liệu giới thiệu dự án
```

## Cách clone repo, build APK và chạy ứng dụng

### 1. Clone repo
```bash
git clone <URL-repo-cua-ban>
cd <ten-thu-muc-repo>
```

### 2. Mở và build APK bằng Android Studio
- Mở **Android Studio** (bản hỗ trợ AGP 9.x / Kotlin Compose).
- Chọn **Open**, trỏ tới thư mục gốc dự án và chờ Gradle đồng bộ (**Sync Project with Gradle Files**).
- Chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)** (hoặc chạy `./gradlew assembleDebug` trong Terminal). File APK nằm tại `app/build/outputs/apk/debug/`.

### 3. Chạy trên máy ảo hoặc điện thoại thật
- **Máy ảo (AVD):** tạo hoặc chọn máy ảo Android `8.0` (API `26`) trở lên trong **Device Manager**, rồi nhấn **Run**.
- **Điện thoại thật:** bật **Tùy chọn nhà phát triển > Gỡ lỗi USB (USB Debugging)**, kết nối cáp USB, chọn thiết bị trên Android Studio và nhấn **Run**.
- **Chạy unit test lịch âm (tùy chọn):**
  ```bash
  ./gradlew :app:testDebugUnitTest --tests com.example.LunarCalendarTest
  ```

## Hướng dẫn sử dụng nhanh

1. Mở **Trang chủ** để xem tờ lịch bloc, đồng hồ giờ Việt Nam, ngày âm/Can Chi và tích hoàn thành các công việc trong ngày.
2. Nhấn **Thêm công việc** (tại **Trang chủ** hoặc **Lên lịch**), nhập tên công việc, chọn ngày, giờ, mức ưu tiên, danh mục rồi nhấn **Lưu công việc**.
3. Tại **Lên lịch**, chuyển tháng bằng nút `<` / `>`, chạm vào một ngày để xem, thêm, sửa hoặc xóa công việc (có xác nhận khi xóa).
4. Vào **Thống kê**, chọn **Theo tuần** hoặc **Theo tháng** để xem số việc đã xong, chưa xong, quá hạn và tiến độ theo từng danh mục.
5. Vào **Cài đặt** để cấp quyền thông báo/báo thức chính xác, chỉnh thời gian nhắc trước, giờ nhắc sáng, đổi màu giao diện, bật/tắt chế độ tối, lịch âm hoặc xem **Hướng dẫn sử dụng**.

## Nhật ký phát triển

Xem chi tiết quá trình thực hiện bài tập tại: [nhatky.md](nhatky.md)
