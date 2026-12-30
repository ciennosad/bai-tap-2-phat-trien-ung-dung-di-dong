# Nhật ký phát triển — Kế Hoạch Của Tôi

- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) — Mã `TEE0419`
- **Bài tập:** Bài tập số 2
- **Tác giả:** Dương Đình Kiền — MSSV `K235480106109` — Lớp `K59KTP.K01`
- **Ngày thực hiện:** `30/12/2026`
- **Tài liệu chính:** [README.md](README.md)

---

## 1. Ý tưởng ban đầu và các yêu cầu đặt ra

Từ yêu cầu trong file đề bài `Bai_tap_so_2.html`, mục tiêu là xây dựng một ứng dụng **Android native** tên **Kế Hoạch Của Tôi** giúp quản lý công việc cá nhân hằng ngày với các tiêu chí cốt lõi:

- Chạy **hoàn toàn offline**, không cần đăng nhập, không gọi API hay AI bên trong ứng dụng.
- Toàn bộ giao diện bằng **tiếng Việt**, nền sáng dịu `#EAF3F0`, thẻ trắng bo góc `16dp`, có chế độ tối và 5 màu chủ đề.
- Lưu trữ công việc bằng **Room**, lưu cài đặt bằng **DataStore**, `minSdk 26`, mở và biên dịch được bằng Android Studio.
- Tính **lịch âm Việt Nam** ngay trên máy bằng thuật toán **Hồ Ngọc Đức** (múi giờ UTC+7, có xử lý tháng nhuận và Can Chi ngày/năm).
- Có **thông báo nhắc việc** bằng `AlarmManager` (xin quyền `POST_NOTIFICATIONS` trên Android 13+, xử lý báo thức chính xác, đặt lại sau khi khởi động lại máy).
- Gồm 4 mục trên thanh điều hướng dưới: **Trang chủ**, **Lên lịch**, **Thống kê**, **Cài đặt**.

### Hình 1: Ý tưởng ban đầu và bản phác thảo 4 màn hình
Bức ảnh ghi lại bước đầu trao đổi với Claude từ file `Bai_tap_so_2.html`. Claude làm rõ đây là ứng dụng Android (không phải web) và dựng bản vẽ phác thảo đầu tiên gồm 4 màn hình: **Hôm nay**, **Thêm công việc**, **Lịch**, **Thống kê**.

<img src="images/01-y-tuong-ban-dau.jpg" width="600" alt="Ý tưởng ban đầu và bản phác thảo 4 màn hình">

---

## 2. Quá trình trao đổi với công cụ AI và prompt cuối cùng dùng trong AI Studio

### Hình 2: Bổ sung tờ lịch bloc và lịch âm vào bản vẽ giao diện
Sau khi yêu cầu thêm thời gian, ngày dương và lịch âm để giao diện đẹp và gần gũi hơn, Claude cập nhật màn **Hôm nay** theo kiểu **tờ lịch bloc** truyền thống (dải đỏ phía trên, số ngày dương cỡ lớn, giờ trực tiếp, ngày âm `23 tháng 11`, Can Chi `Ngày Kỷ Mão, năm Bính Ngọ`) và thêm số ngày âm nhỏ bên dưới mỗi ngày trong màn **Lịch**.

<img src="images/02-thiet-ke-lich-bloc-am-lich.jpg" width="600" alt="Thiết kế tờ lịch bloc và lịch âm">

### Hình 3: Đề xuất chi tiết 4 mục chức năng
Bức ảnh thể hiện phần chốt khung chức năng cho 4 mục dưới thanh điều hướng: **Trang chủ** (xem nhanh hôm nay), **Lên lịch** (tạo và quản lý công việc), **Thống kê** (xem tiến độ theo tuần/tháng và danh mục) và **Cài đặt** (chế độ sáng/tối, hiện lịch âm, xóa dữ liệu, thông tin tác giả, thông báo nhắc trước).

<img src="images/03-de-xuat-4-muc-chuc-nang.jpg" width="600" alt="Đề xuất chi tiết 4 mục chức năng">

### Hình 4: Chốt thông tin tác giả và tạo prompt sinh code
Sau khi xác nhận thông tin sinh viên (`Dương Đình Kiền`, `K235480106109`, `K59KTP.K01`), Claude tạo đoạn prompt hoàn chỉnh để dán vào Google AI Studio (chế độ Build cho ứng dụng Android).

<img src="images/04-chot-prompt-ai-studio.jpg" width="600" alt="Chốt prompt sinh mã nguồn Android">

### Hình 5: Tổng hợp yêu cầu kỹ thuật và quy trình thực hiện
Bức ảnh cho thấy phần cuối của prompt (yêu cầu thuật toán Hồ Ngọc Đức, unit test mốc `31/12/2026` và `6/2/2027`, thông báo `AlarmManager`, màu giao diện, `README.md`) cùng hướng dẫn các bước tiếp theo: push lên GitHub, clone về Android Studio, build APK, chạy thử và viết nhật ký.

<img src="images/05-tong-hop-yeu-cau-va-huong-dan.jpg" width="600" alt="Tổng hợp yêu cầu kỹ thuật và hướng dẫn">

### Hình 6: Soạn prompt viết file README.md
Sau khi sinh mã nguồn xong, mình trao đổi tiếp để lấy prompt yêu cầu AI Studio đọc trực tiếp code hiện có và chỉ viết file `README.md` bằng tiếng Việt, mô tả đúng các chức năng đã hoạt động.

<img src="images/06-prompt-viet-readme.jpg" width="600" alt="Prompt viết file README.md">

### Prompt cuối cùng dùng trong Google AI Studio

```text
Tạo ứng dụng Android native "Kế Hoạch Của Tôi" bằng Kotlin, Jetpack Compose, Material 3.
Toàn bộ giao diện bằng tiếng Việt. Chạy offline, không đăng nhập, không dùng API hay AI
bên trong app. Lưu công việc bằng Room, lưu cài đặt bằng DataStore. minSdk 26.
Dự án phải mở và build được bằng Android Studio.

MENU: thanh điều hướng ở DƯỚI, 4 mục: Trang chủ, Lên lịch, Thống kê, Cài đặt.

1. TRANG CHỦ
- Tờ lịch kiểu lịch bloc: dải đỏ ghi tháng/năm và thứ, số ngày dương thật lớn màu đỏ,
  đồng hồ chạy theo giờ máy, ngày âm, can chi của ngày và năm.
- Danh sách việc hôm nay xếp theo giờ, có ô tích hoàn thành, số việc đã xong (vd 1/4).
- Nút "Thêm công việc".

2. LÊN LỊCH
- Lịch cả tháng, tuần bắt đầu từ thứ Hai, chuyển được tháng trước/sau.
- Mỗi ô có ngày dương và ngày âm nhỏ, có chấm nếu ngày đó có việc.
- Chạm một ngày để xem việc của ngày đó; thêm, sửa, xóa (xóa phải hỏi xác nhận).
- Công việc gồm: tên (bắt buộc), ghi chú, ngày, giờ, mức ưu tiên (Cao/Vừa/Thấp),
  danh mục (Học tập/Cá nhân/Sức khỏe). Dùng DatePicker và TimePicker.

3. THỐNG KÊ
- Chọn xem theo tuần hoặc tháng.
- Số việc đã xong, chưa xong, quá hạn.
- Thanh tỷ lệ hoàn thành theo từng danh mục. Có trạng thái khi chưa có dữ liệu.

4. CÀI ĐẶT
- Nhắc trước giờ làm: 5, 15, 30 phút hoặc tự nhập số phút (mặc định 15).
- Giờ nhắc xem việc trong ngày (mặc định 07:00).
- Màu giao diện: xanh ngọc #0F766E (mặc định), xanh dương #1D4ED8, tím #6D28D9,
  hồng #BE185D, cam #C2410C. Áp dụng cho toàn app.
- Bật/tắt: thông báo, chế độ tối, hiện lịch âm.
- Xóa toàn bộ dữ liệu (hỏi xác nhận).
- Màn "Hướng dẫn sử dụng": giải thích ngắn cách dùng 4 mục.
- Thông tin tác giả: Dương Đình Kiền, MSSV K235480106109, lớp K59KTP.K01.

LỊCH ÂM: tính trên máy bằng thuật toán Hồ Ngọc Đức, múi giờ UTC+7, có xử lý tháng nhuận.
Viết unit test: 31/12/2026 là 23/11 âm năm Bính Ngọ, ngày Kỷ Mão;
6/2/2027 là mùng 1 tháng Giêng năm Đinh Mùi.

THÔNG BÁO: xin quyền POST_NOTIFICATIONS trên Android 13 trở lên; dùng AlarmManager,
xử lý quyền báo thức chính xác; đặt lại lịch nhắc sau khi khởi động lại máy; hủy hoặc
cập nhật lịch nhắc khi công việc hay cài đặt thay đổi.

GIAO DIỆN: nền sáng dịu #EAF3F0, thẻ trắng bo góc 16dp có bóng nhẹ, chữ dễ đọc,
nút cao tối thiểu 48dp, nội dung cuộn được trên màn hình nhỏ.

Tạo kèm README.md tiếng Việt: tên app, ý tưởng, chức năng chính, cách build,
tác giả (họ tên, MSSV, lớp như trên).
```

---

## 3. Các bước sinh code, push lên GitHub, pull về và biên dịch trong Android Studio

### Hình 7: Sinh mã nguồn thành công trên Google AI Studio
Dán prompt vào Google AI Studio để sinh toàn bộ mã nguồn Android. Ảnh chụp cho thấy bản xem trước màn **Trang chủ** sau khi build xong lần đầu (màu xanh ngọc `#0F766E`, ngày `30/12/2026` — `Thứ Tư`, `22/11 âm lịch`, `Ngày Mậu Dần, Năm Bính Ngọ`, chưa có công việc) và thông báo đã vượt qua toàn bộ unit test lịch âm (`LunarCalendarTest`).

<img src="images/07-aistudio-sinh-code-trang-chu.jpg" width="600" alt="AI Studio sinh code và hiển thị màn Trang chủ">

### Hình 8: Đồng bộ giờ Việt Nam và thử thêm công việc mới
Vì máy ảo mô phỏng chạy múi giờ khác Việt Nam nên ứng dụng được chỉnh lại qua `VietnamTime.kt` để cố định múi giờ `Asia/Ho_Chi_Minh` (`UTC+7`). Ảnh chụp ghi lại kết quả sau khi thêm công việc `"Lam bai tap thay cop"` lúc `20:10` (mục `Học tập`, ưu tiên `Cao`) kèm thông báo `"Đã thêm công việc"` và đồng hồ `20:04:06 (Giờ VN • UTC+7)`.

<img src="images/08-aistudio-them-cong-viec.jpg" width="600" alt="Kiểm thử thêm công việc và giờ Việt Nam">

### Hình 9: Kiểm thử thông báo nhắc việc trên khay thông báo
Đặt lịch công việc lúc `20:13` với tùy chọn nhắc trước `5` phút. Đúng thời điểm nhắc (`20:08` giờ Việt Nam, hiển thị `5:08` trên thanh trạng thái emulator), thông báo từ `AlarmManager` đã xuất hiện đúng nội dung: `"Lam bai tap thay cop — Bắt đầu lúc 20:13 (còn 5 phút) • Học tập"`.

<img src="images/09-kiem-thu-thong-bao-nen.jpg" width="600" alt="Thông báo nhắc việc hiển thị trên khay thông báo">

### Hình 10: Đồng bộ mã nguồn từ AI Studio lên GitHub
Kết nối tài khoản GitHub (`ciennosad`) trong mục **GitHub** của Google AI Studio và nhấn **Push changes to GitHub** để đẩy toàn bộ mã nguồn lên nhánh `main` của repository.

<img src="images/12-push-github.jpg" width="600" alt="Push mã nguồn lên GitHub">

### Hình 11: Cài đặt Android Emulator và System Image trong Android Studio
Sau khi clone/pull dự án về máy, mở **Android Studio** và chạy **SDK Component Installer** để tải **Android Emulator v37.3.10** cùng System Image **API 37.2 (`x86_64`)** phục vụ chạy máy ảo Pixel 7.

<img src="images/13-cai-dat-may-ao-sdk.jpg" width="600" alt="Cài đặt SDK và máy ảo Android Studio">

### Hình 12: Biên dịch (build) APK thành công trong Android Studio
Ảnh chụp cửa sổ Android Studio hiển thị log **`BUILD SUCCESSFUL in 5s`** cho tác vụ `:app:assembleDebug` cùng cửa sổ **Running Devices** đang chạy ứng dụng **Kế Hoạch Của Tôi** trên máy ảo **Pixel 7 API 37.2**.

<img src="images/15-android-studio-build-thanh-cong.jpg" width="600" alt="Build APK thành công trong Android Studio">

---

## 4. Ảnh ứng dụng chạy trên máy ảo và điện thoại thật

### 4.1. Chạy trên máy ảo (Android Emulator)

### Hình 13: Màn Lên lịch ở chế độ tối
Ứng dụng chạy ở **Chế độ tối** với màu chủ đề **Hồng (`#BE185D`)**. Lịch tháng 12/2026 bắt đầu từ Thứ Hai, hiển thị ngày âm nhỏ và dấu chấm ở các ngày có việc; khi chọn ngày `31/12/2026` hiển thị chính xác `Ngày 23 tháng Mười một năm Bính Ngọ • Ngày Kỷ Mão` và công việc `"Mai di xem ban phao hoa"` (`20:00`, `Cá nhân`, `Vừa`).

<img src="images/10-len-lich-che-do-toi.jpg" width="300" alt="Màn Lên lịch ở chế độ tối">

### Hình 14: Màn Thống kê ở chế độ tối
Ảnh chụp màn **Thống kê** theo tuần (`28/12 – 03/01`) ở chế độ tối: vòng tròn tiến độ đạt `50%` (`1` Đã xong, `1` Chưa xong, `0` Quá hạn), thanh tỷ lệ theo danh mục hiển thị `Học tập 1/1 (100%)` và `Cá nhân 0/1 (0%)`.

<img src="images/11-thong-ke-che-do-toi.jpg" width="300" alt="Màn Thống kê ở chế độ tối">

### Hình 15: Màn Trang chủ màu xanh ngọc mặc định
Ứng dụng chạy trên máy ảo **Pixel 7 API 37.2** với màu mặc định **Xanh ngọc (`#0F766E`)** ở chế độ sáng. Ô đồng hồ thừa ở góc trên bên phải đã được bỏ để giao diện gọn hơn, chỉ giữ đồng hồ trực tiếp `22:01:15 (Giờ VN • UTC+7)` trong tờ lịch bloc và danh sách việc hôm nay (`0/1 đã xong`).

<img src="images/14-trang-chu-mau-xanh-ngoc.jpg" width="600" alt="Trang chủ màu xanh ngọc trên máy ảo Pixel 7">

### Hình 16: Màn Trang chủ màu hồng kèm thông báo nổi
Sau khi đổi sang màu **Hồng (`#BE185D`)**, toàn bộ nút bấm, nhãn tiến độ và thanh điều hướng đổi đồng bộ sang tông hồng. Trên đỉnh màn hình là thông báo nổi (heads-up notification) nhắc công việc `"lam bai tap that cop"` trước giờ làm 5 phút (`Bắt đầu lúc 22:07 (còn 5 phút) • Học tập`).

<img src="images/16-trang-chu-thong-bao-mau-hong.jpg" width="600" alt="Trang chủ màu hồng kèm thông báo nổi">

### Hình 17: Màn Thống kê màu hồng ở chế độ sáng
Sau khi đánh dấu hoàn thành công việc, màn **Thống kê** cập nhật tức thì lên `100%` (`1` Đã xong, `0` Chưa xong, `0` Quá hạn) và thanh tiến độ danh mục **Học tập** đạt `1/1 (100%)`.

<img src="images/17-thong-ke-mau-hong.jpg" width="600" alt="Màn Thống kê màu hồng">

### Hình 18: Màn Cài đặt và thông tin tác giả
Ảnh chụp màn **Cài đặt** hiển thị đầy đủ các tùy chọn: nhắc trước `5p`, giờ nhắc sáng `07:00`, bảng 5 màu giao diện (đang chọn **Hồng `#BE185D`**), công tắc **Chế độ tối**, **Hiển thị lịch âm**, mục **Hướng dẫn sử dụng**, **Xóa toàn bộ dữ liệu** và thẻ **Thông tin tác giả** (`Dương Đình Kiền`, `MSSV: K235480106109`, `Lớp: K59KTP.K01`).

<img src="images/18-cai-dat-va-tac-gia.jpg" width="600" alt="Màn Cài đặt và thông tin tác giả">

### 4.2. Chạy trên điện thoại Android thật

### Hình 19: Biểu tượng ứng dụng trên màn hình chính điện thoại thật
Sau khi cài đặt APK lên điện thoại thật, ứng dụng **Kế Hoạch Của Tôi** hiển thị biểu tượng lịch bloc thích ứng nền xanh ngọc kèm huy hiệu thông báo số `1` ngay ngoài màn hình chính.

<img src="images/19-dien-thoai-icon-app.jpg" width="300" alt="Biểu tượng ứng dụng trên màn hình chính điện thoại thật">

### Hình 20: Màn Trang chủ trên điện thoại thật
Tờ lịch bloc hiển thị sắc nét ngày `30/12/2026` (**Thứ Tư**), đồng hồ trực tiếp `22:42:14 (Giờ VN • UTC+7)`, âm lịch `22/11 Tháng Mười một`, Can Chi `Ngày Mậu Dần, Năm Bính Ngọ`. Phía dưới là nút **Thêm công việc** màu hồng `#BE185D` và danh sách công việc hôm nay (`0/1 đã xong`).

<img src="images/20-dien-thoai-trang-chu.jpg" width="300" alt="Màn Trang chủ trên điện thoại thật">

### Hình 21: Màn Lên lịch (ngày 30/12/2026) trên điện thoại thật
Lịch tháng 12/2026 bắt đầu từ Thứ Hai, hiển thị ngày âm nhỏ, mùng 1 (`1/11`), ngày rằm (`15`) và các ngày Chủ Nhật tô màu đỏ cùng dấu chấm ở ngày có việc. Khi chọn ngày `30/12/2026`, ứng dụng hiển thị `Ngày 22 tháng Mười một năm Bính Ngọ • Ngày Mậu Dần` và công việc lúc `22:48` kèm nút sửa/xóa.

<img src="images/21-dien-thoai-len-lich-30-12.jpg" width="300" alt="Màn Lên lịch ngày 30/12/2026 trên điện thoại thật">

### Hình 22: Màn Lên lịch (ngày 31/12/2026) trên điện thoại thật
Chạm sang ngày `31/12/2026` hiển thị đúng kết quả thuật toán Hồ Ngọc Đức: **`Ngày 23 tháng Mười một năm Bính Ngọ • Ngày Kỷ Mão`**, kèm công việc `"Mai đi xem bắn pháo hoa trét năm 2027"` lúc `20:00` (`Cá nhân`, mức ưu tiên `Vừa`).

<img src="images/22-dien-thoai-len-lich-31-12.jpg" width="300" alt="Màn Lên lịch ngày 31/12/2026 trên điện thoại thật">

### Hình 23: Màn Cài đặt — Nhắc nhở & Giao diện trên điện thoại thật
Hiển thị đầy đủ nhóm cài đặt **Nhắc nhở & Thông báo** (công tắc bật thông báo, trạng thái quyền báo thức chính xác, chọn nhắc trước `5p`/`15p`/`30p`/`Khác`, giờ nhắc sáng `07:00`) và **Giao diện** (5 màu chủ đề đang chọn **Hồng `#BE185D`**, công tắc **Chế độ tối** và **Hiển thị lịch âm**).

<img src="images/23-dien-thoai-cai-dat-nhac-nho.jpg" width="300" alt="Màn Cài đặt phần nhắc nhở và giao diện trên điện thoại thật">

### Hình 24: Màn Cài đặt — Hỗ trợ, Xóa dữ liệu & Tác giả trên điện thoại thật
Phần dưới màn **Cài đặt** hiển thị mục **Hướng dẫn sử dụng**, nút **Xóa toàn bộ dữ liệu** và thẻ **Thông tin tác giả** (`Dương Đình Kiền`, `MSSV: K235480106109`, `Lớp: K59KTP.K01`).

<img src="images/24-dien-thoai-cai-dat-tac-gia.jpg" width="300" alt="Màn Cài đặt phần dữ liệu và thông tin tác giả trên điện thoại thật">

### Hình 25: Thông báo nhắc việc thực tế trên điện thoại thật
Lúc `22:45 Thứ 4, 30 Th12`, thông báo nhắc việc đã bật đúng trước giờ hẹn 5 phút trên thanh thông báo điện thoại thật (`Viettel • VN VINAPHONE`): `"Làm xong bài tập củ thầy côp — Bắt đầu lúc 22:50 (còn 5 phút) • Cá nhân"`, hoạt động ổn định nhờ cơ chế dự phòng `setAndAllowWhileIdle` ngay cả khi chưa cấp quyền báo thức chính xác.

<img src="images/25-dien-thoai-thong-bao-that.jpg" width="300" alt="Thông báo nhắc việc thực tế trên điện thoại thật">

