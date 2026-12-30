# 12 — Design QA Checklist

## 1. Phạm vi và phương pháp

- Đánh giá trên **26 mockup SVG** và bộ asset/tài liệu trong `design/`.
- Chấm theo 7 tiêu chí, tối đa 100 điểm; mỗi màn hình phải đạt **≥ 90**.
- Đây là **tự chấm thiết kế** trên mockup vector; khi triển khai Compose phải kiểm tra lại trên thiết bị/emulator (ảnh chụp màn hình, font scale, dark mode, bàn phím).
- Các mục chưa kiểm tra được trên thiết bị thật được ghi rõ bên dưới, không tuyên bố đã kiểm chứng runtime.
- Đã mở và xem trực tiếp các tệp SVG qua trình duyệt (raw GitHub) ở bước QA vector: A01, D03 và 4 bảng preview; các lỗi tràn chữ/chồng lớp phát hiện được đã sửa và xem lại (xem mục 7).
- Lưu ý kỹ thuật: raw.githubusercontent.com chặn `<image href="...">` trỏ ra ngoài nên toàn bộ preview đã được vẽ lại self-contained (không tham chiếu ảnh ngoài).

## 2. Bảng điểm từng màn hình

| Màn hình | Nhận diện /20 | Thẩm mỹ /20 | Bố cục /15 | Khả năng đọc /15 | UX /15 | Đồng nhất /10 | Android responsive /5 | Tổng |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| A01 Lịch tháng | 19 | 19 | 15 | 14 | 14 | 10 | 5 | **96** |
| A02 Chọn tháng/năm | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| A03 Chi tiết ngày | 19 | 19 | 14 | 14 | 14 | 10 | 5 | **95** |
| A04 Chi tiết ngày lễ | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| A01-Dark | 19 | 18 | 14 | 14 | 14 | 10 | 4 | **93** |
| B01 Tổng quan gia phả | 19 | 19 | 14 | 14 | 14 | 10 | 5 | **95** |
| B02 Cây gia phả | 19 | 19 | 14 | 14 | 15 | 10 | 4 | **95** |
| B03 Danh sách thành viên | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| B04 Chi tiết thành viên | 19 | 18 | 14 | 14 | 14 | 10 | 5 | **94** |
| B05 Thêm thành viên | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| B06 Sửa thành viên | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| B07 Empty gia phả | 19 | 18 | 14 | 14 | 14 | 10 | 4 | **93** |
| C01 Danh sách sự kiện | 18 | 18 | 14 | 14 | 14 | 10 | 5 | **93** |
| C02 Chi tiết sự kiện | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| C03 Thêm sự kiện | 18 | 18 | 14 | 14 | 14 | 10 | 5 | **93** |
| C04 Sửa sự kiện | 18 | 18 | 14 | 14 | 14 | 10 | 5 | **93** |
| D01 Thư viện văn khấn | 19 | 18 | 14 | 14 | 14 | 10 | 5 | **94** |
| D02 Tìm kiếm văn khấn | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| D03 Đọc văn khấn | 19 | 19 | 14 | 15 | 14 | 10 | 5 | **96** |
| E01 Xem trước ảnh lịch | 19 | 18 | 14 | 14 | 14 | 10 | 5 | **94** |
| E02 Chọn mẫu ảnh lịch | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| E03 Quản lý ảnh lịch | 18 | 18 | 14 | 14 | 14 | 10 | 5 | **93** |
| E04 Cài đặt tự động thay ảnh | 18 | 18 | 14 | 14 | 13 | 10 | 5 | **92** |
| F01 Cài đặt chính | 19 | 18 | 14 | 14 | 14 | 10 | 5 | **94** |
| F02 Cài đặt giao diện | 19 | 18 | 14 | 14 | 14 | 10 | 5 | **94** |
| F03 Thông báo & quyền | 18 | 18 | 14 | 14 | 14 | 10 | 5 | **93** |

**Kết quả:** 26/26 màn hình đạt ≥ 90 điểm. Điểm thấp nhất: 92.

## 3. Checklist nhận diện

- [x] Có giấy vàng cổ + texture thớ/nhàu nhẹ trên mọi màn hình.
- [x] Có đỏ son `#A52624` cho hành động/ngày chọn/tab chọn.
- [x] Có navy `#172D49` cho header/chữ/nút phụ.
- [x] Có họa tiết Việt Nam có chọn lọc (trống đồng, sen, mây, đình làng, dấu triện).
- [x] Cùng một hệ typography Noto Serif + Be Vietnam Pro.
- [x] Cùng thang khoảng cách 4/8dp, bo góc 12–26dp.
- [x] Không dùng emoji làm icon.
- [x] Không dùng glassmorphism/neon/pastel.

## 4. Checklist đồng nhất

- [x] Header có 3 biến thể rõ ràng (Paper/Navy/Red); không tùy tiện đổi màu.
- [x] Card dùng chung nền RicePaper/LightPaper, viền AntiquePaper/Divider.
- [x] Nút chính đỏ son; nút phụ navy; outline viền nâu.
- [x] Chip có selected/default/functional nhất quán.
- [x] Bottom navigation đúng 5 tab, cùng thứ tự và icon.
- [x] Icon cùng bộ Material Outlined/VHM, nét mảnh.
- [x] Không có màn hình nào tự tạo phong cách riêng.

## 5. Checklist UX

- [x] Mỗi màn hình có mục tiêu rõ, CTA chính nổi bật.
- [x] Có empty/loading/error/confirm/permission state trong đặc tả.
- [x] Không có nút vô nghĩa; không hiển thị tính năng chưa có (yêu thích, sao lưu) như đang hoạt động.
- [x] Không bịa dữ liệu lịch (việc nên làm/kiêng, giờ hắc đạo) khi model chưa có.
- [x] Không bịa dữ liệu thành viên (ảnh chân dung, danh xưng, đời thứ) khi model chưa có.
- [x] Không bịa dữ liệu sự kiện (giờ diễn ra) khi model chưa có.
- [x] Không báo thành công ảnh lịch/quyền khi thao tác Android chưa xong.
- [x] Mỗi màn hình có lối thoát/quay lại.

## 6. Checklist kỹ thuật khi triển khai

- [ ] Không sửa `core/calendar`, `core/events`, `core/family` nếu không cần.
- [ ] Không đổi `applicationId` `com.lichvannien.giapha`.
- [ ] Giữ nguyên model JSON/repository; nếu thêm trường cần migration tương thích.
- [ ] Giữ nguyên `ReminderScheduler`, `ReminderReceiver`, `NotificationChannels`.
- [ ] Giữ nguyên `WallpaperService`, `WallpaperManager`, `MediaStore`, `DailyWallpaperWorker`, `WallpaperWorkScheduler`.
- [ ] `./gradlew :app:testDebugUnitTest :app:assembleDebug` phải pass sau khi triển khai.
- [ ] Thêm/sửa unit test nếu thay đổi logic hiển thị có tính toán (ví dụ đời thứ, lọc sự kiện).
- [ ] Kiểm tra memory/bitmap khi tạo ảnh 1080×2400.
- [ ] Kiểm tra APK trên Xiaomi/Redmi/POCO Android 13 nếu có thiết bị.

## 7. Visual QA

### 7.1 Đã kiểm tra trên bản vẽ vector (trình duyệt, qua raw GitHub)

- [x] A01 Lịch tháng: chụp và xem lại; đã sửa thẻ "Sắp tới" chồng lên bottom navigation (giảm chiều cao thẻ, dời tiêu đề lên).
- [x] D03 Đọc văn khấn: chụp và xem lại; đã reflow nội dung văn khấn (13.2px, 21px dòng) để không tràn mép phải.
- [x] `design/previews/all-screens-overview.svg`: viết lại self-contained (26 tile vẽ trực tiếp), đã chụp toàn bộ 3/4 chiều cao và kiểm tra không có tile trắng.
- [x] `design/previews/heritage-overview.svg`: self-contained, đã sửa nút gốc cây gia phả bị cắt tên, đường nối thế hệ và thẻ "Ngày đang chọn" bị cắt chữ.
- [x] `design/previews/wallpaper-collection.svg`: self-contained, hiển thị đủ 4 mẫu ảnh lịch.
- [x] `design/previews/dark-mode-board.svg`: self-contained, đã sửa thẻ "Sắp tới" bị bottom navigation che và bổ sung hoạ tiết logo trên nền đỏ son.
- [x] 3 texture `.webp` (paper_background, paper_card, paper_detail) được xuất tự động bởi GitHub Actions và nằm trong `design/assets/paper/`.

### 7.2 Cần làm trên thiết bị/emulator (sau khi dựng Compose)

Các mục sau **chưa thể chạy** trong môi trường thiết kế hiện tại (không có Android SDK/emulator trên thiết bị):

- [ ] Chụp màn hình từng màn hình ở 360dp, 393dp, 411dp.
- [ ] Kiểm tra chữ tiếng Việt có dấu ở font scale 1.3 và 1.5.
- [ ] Kiểm tra dark mode từng nhóm màn hình.
- [ ] Kiểm tra bàn phím che nút Lưu ở B05/B06/C03/C04.
- [ ] Kiểm tra pan/zoom/fit cây gia phả bằng tay.
- [ ] Kiểm tra thực tế đặt màn hình khóa và tự cập nhật qua đêm.
- [ ] Chạy TalkBack/accessibility scan.
- [ ] Kiểm tra hiệu năng cuộn danh sách dài.

## 8. Hạn chế đã biết của bản thiết kế

1. Ảnh lịch trong mockup là bản vẽ minh họa; renderer hiện tại chỉ có một style, cần triển khai thêm `WallpaperStyle` mới có 4 mẫu thật.
2. E03/E04 cần bổ sung đọc `SharedPreferences daily_wallpaper.last_date` và trạng thái WorkManager vào UI/repository.
3. B03 tìm kiếm hiện chưa bỏ dấu tiếng Việt; nếu muốn “không dấu” cần thêm helper chuẩn hóa.
4. B01 cần nguồn tên dòng họ/câu giới thiệu; nếu chưa có, hiển thị tiêu đề trung tính.
5. C02 là màn hình mới; nếu không muốn thêm route, có thể dùng bottom sheet chi tiết thay thế.
6. Chưa có tính năng yêu thích văn khấn, sao lưu/khôi phục, chính sách riêng tư dạng màn hình; không thiết kế chúng như tính năng đang hoạt động.
7. `design/showcase.html` chưa được xem trực tiếp trên trình duyệt trong phiên này (raw GitHub trả HTML dạng văn bản); cần mở qua host tĩnh/preview. Trang dùng font Google Fonts (Noto Serif, Be Vietnam Pro) và đường dẫn ảnh tương đối nên cần mạng khi xem.
