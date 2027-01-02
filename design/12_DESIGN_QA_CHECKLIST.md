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

- [x] Không sửa logic lõi lịch (`core/calendar`, `core/events`); chỉ thêm `PrayerSuggestion` mới trong `core/calendar` và các hàm mới trong `core/family` (không đổi cách tính âm lịch, Can Chi, tiết khí).
- [x] Không đổi `applicationId` `com.lichvannien.giapha`.
- [x] Giữ nguyên model JSON/repository; trường mới duy nhất là `wallpaperTemplate` lưu trong SharedPreferences, có fallback khi không đọc được.
- [x] Giữ nguyên luồng `ReminderScheduler`, `ReminderReceiver`, `NotificationChannels` (thêm fallback báo thức không chính xác khi hệ thống từ chối quyền báo thức chính xác).
- [x] Giữ nguyên `WallpaperService`, `WallpaperManager`, `MediaStore`, `DailyWallpaperWorker`, `WallpaperWorkScheduler` (chỉ thêm mẫu ảnh, mốc `last_run` để chờ kết quả thật).
- [x] `./gradlew :app:testDebugUnitTest :app:assembleDebug` pass trên GitHub Actions sau từng đợt thay đổi.
- [x] Thêm/sửa unit test cho logic hiển thị có tính toán: đời thứ (`FamilyTreeRules`), quan hệ vợ/chồng, lịch âm theo năm, và ánh xạ văn khấn gợi ý (`PrayerSuggestionTest` đối chiếu `prayers.json`).
- [ ] Kiểm tra memory/bitmap khi tạo ảnh 1080×2400 trên thiết bị thật.
- [ ] Kiểm tra APK trên Xiaomi/Redmi/POCO Android 13 nếu có thiết bị.

## 7. Visual QA

### 7.1 Đã kiểm tra trên bản vẽ vector (trình duyệt, qua raw GitHub)

Đã mở và chụp **toàn bộ 26 mockup** cùng 4 bảng preview, 3 texture WebP và kiểm tra bằng mắt (font, tràn chữ, chồng lớp, cắt nội dung):

- [x] A01 Lịch tháng: đã sửa thẻ "Sắp tới" chồng lên bottom navigation.
- [x] A02 Chọn tháng/năm: **sửa lỗi bố cục** — header dialog cao 56dp đúng, năm "2024" không còn nằm dưới header; dời toàn bộ lưới tháng, nút và ghi chú xuống trong khung 544dp.
- [x] A03 Chi tiết ngày, A04 Chi tiết ngày lễ: hiển thị đủ, không tràn.
- [x] A01-Dark (05-calendar-dark): đủ hai dòng "Sắp tới", không bị navigation che.
- [x] B01 Tổng quan gia phả: **sửa lỗi tràn chữ** ở nút gốc cây (nới nút 152dp, dời avatar/chữ), sửa đường nối thế hệ.
- [x] B02 Cây gia phả: **sửa lỗi tràn chữ** tên thành viên khỏi thẻ (nới thẻ Đời 1 lên 164dp, Đời 2 lên 150dp) và vẽ lại đường nối ba đời cho khớp tâm thẻ.
- [x] B03–B07 (danh sách, chi tiết, thêm, sửa, empty): hiển thị đủ, không tràn.
- [x] C01–C04 (sự kiện): hiển thị đủ, form và thanh lưu cố định đúng.
- [x] D01–D03 (văn khấn): D03 đã reflow nội dung; D02 giữ header quay lại theo quy tắc màn hình con.
- [x] E01–E04 (ảnh lịch): **sửa lỗi trùng chữ** ở mẫu 2 (bỏ dòng "Mùng 1 Tết" trùng với dấu đỏ MÙNG 1 TẾT).
- [x] F01–F03 (cài đặt): hiển thị đủ, trạng thái quyền và toggle đúng.
- [x] `design/previews/all-screens-overview.svg`: viết lại self-contained (26 tile vẽ trực tiếp), không còn tile trắng.
- [x] `design/previews/heritage-overview.svg`: self-contained; đã sửa nút gốc cây, đường nối, thẻ "Ngày đang chọn" và thêm bottom nav mini.
- [x] `design/previews/wallpaper-collection.svg`: self-contained, hiển thị đủ 4 mẫu ảnh lịch.
- [x] `design/previews/dark-mode-board.svg`: self-contained; đã sửa thẻ "Sắp tới" bị che và bổ sung hoạ tiết logo.
- [x] 3 texture `.webp` (paper_background, paper_card, paper_detail): đã mở trực tiếp, hiển thị thớ giấy, nếp nhàu và vân sợi thật, không bị phẳng màu.
- [x] 4 ảnh nền lịch `design/assets/wallpaper/mau-1..4.svg`: đã mở toàn khung 1080×1920; **sửa lỗi** ở mẫu 2 (Hoàng gia) và mẫu 3 (Đông Sơn): nới dấu đỏ và giảm cỡ chữ "MÙNG 1 TẾT" cho vừa khung, rút dòng âm lịch còn "01/01 âm lịch" để không tràn viền, giảm cỡ câu châm ngôn cho nằm gọn trong khung cổ; đã xem lại vùng giữa ảnh và xác nhận chữ nằm gọn trong khung. Mẫu 1 và 4 đạt, không tràn.
- [x] `design/showcase.html`: đã render thật qua proxy HTML (raw GitHub trả về text/plain) và kiểm tra topbar, hero, bảng màu, thư viện tài nguyên, gallery màn hình, dải tổng quan tối và lưới tài liệu. Đã bỏ glassmorphism (`backdrop-filter`), thay nền bán trong suốt bằng texture giấy WebP, sửa nền bị lộ mối ghép tile (dùng `background-size: cover`), bỏ `loading="lazy"`/`content-visibility` gây trống ảnh gallery khi cuộn, đặt `aspect-ratio` giữ chỗ ảnh, chặn WebKit tự phóng chữ (`text-size-adjust: 100%` — trước đó tiêu đề mục bị đẩy lên 26px thay vì 16px), sửa badge thành pill nội dòng đúng 10px (trước đó bị luật `figcaption span` đè thành thanh ngang 12px), thêm bảng token tối, đủ texture giấy và bộ 5 icon, thêm link "Tổng quan".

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

1. Ảnh lịch đã có 4 mẫu thật (`GIAY_DO`, `HOANG_GIA`, `DONG_SON`, `TOI_GIAN`) trong `WallpaperRenderer`; mỗi mẫu dùng chung bố cục, chỉ khác bảng màu và hoạ tiết — chưa có bố cục riêng cho từng mẫu như bản vẽ SVG.
2. E03/E04 đã đọc trạng thái thật từ `SharedPreferences daily_wallpaper` và WorkManager; chưa có kiểm chứng trên máy thật.
3. B03 tìm kiếm theo tên/quê quán chưa bỏ dấu tiếng Việt; muốn “không dấu” cần thêm helper chuẩn hóa.
4. B01 dùng tiêu đề trung tính “Gia phả gia đình” vì chưa có nguồn tên dòng họ/câu giới thiệu.
5. C02 đã là màn hình chi tiết sự kiện riêng (`Routes.EventDetail`, mở từ thẻ sự kiện và từ thông báo).
6. Chưa có tính năng yêu thích văn khấn, sao lưu/khôi phục, chính sách riêng tư dạng màn hình; không thiết kế chúng như tính năng đang hoạt động.
7. `design/showcase.html` không render trực tiếp từ raw.githubusercontent (trả `text/plain`); đã kiểm tra bằng proxy HTML tĩnh (raw.githack). Để xem chính thức cần host tĩnh/preview của dự án. Trang dùng Google Fonts (Noto Serif, Be Vietnam Pro) và ảnh tương đối nên cần mạng khi xem.
8. Toàn bộ kiểm chứng hiện tại là dựng APK + unit test JVM trên CI; chưa có ảnh chụp màn hình từ thiết bị/emulator thật (xem mục 7.2 và `docs/BACKLOG.md`).
