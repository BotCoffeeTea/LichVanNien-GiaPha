# 11 — Wallpaper Design Specification

## 1. Mục tiêu

Ảnh lịch màn hình khóa là một **sản phẩm thiết kế riêng**, không phải ảnh chụp màn hình ứng dụng. Ảnh phải mang nhận diện Lịch Vạn Niên & Gia Phả Việt, đọc được khi khóa máy, và không xung đột với đồng hồ/thông báo của Android.

## 2. Kích thước và vùng an toàn

- Bộ asset trong `design/assets/wallpaper/` dùng canvas **1080 × 1920** (tỷ lệ 9:16).
- Renderer hiện tại `WallpaperRenderer.kt` đang tạo **1080 × 2400** (9:20). Khi triển khai 4 mẫu:
  - Có thể giữ 1080 × 2400 và scale các mốc theo chiều cao; hoặc chuyển sang 1080 × 1920 nếu sản phẩm chấp nhận.
  - Các vùng an toàn bên dưới tính theo **tỷ lệ chiều cao** để dùng được cho cả hai.
- **Vùng an toàn trên:** 0–28% chiều cao (y ≈ 0–540 trên 1920) dành cho đồng hồ/ngày/tiện ích khóa máy. Chỉ đặt họa tiết nhỏ hoặc khoảng trống; không đặt chữ quan trọng.
- **Vùng nội dung chính:** 30–74% chiều cao (y ≈ 576–1420): thứ, ngày dương lớn, tháng/năm, ngày âm, Can Chi, tiết khí, ngày lễ, giờ hoàng đạo.
- **Vùng dưới:** 74–90% (y ≈ 1420–1728): lời nhắn/hoa văn; tránh chữ nhỏ sát đáy.
- **Vùng shortcut/notification:** 88–100% chiều cao (y ≈ 1690–1920); chỉ footer thương hiệu nhỏ, không đặt thông tin cần đọc gấp.
- Không đặt nội dung quan trọng trong 120px đầu/cuối hoặc sát mép trái/phải 80px (trên 1080) để tránh bị cắt khi crop.

## 3. Nội dung bắt buộc

Thứ tự ưu tiên:
1. Thứ trong tuần (ví dụ “THỨ BẢY”).
2. Ngày dương lớn (ví dụ “10”).
3. Tháng/năm dương.
4. Ngày âm (ví dụ “Mùng 1 Tết · 01/01 âm lịch”).
5. Can Chi ngày/tháng (+ tiết khí nếu phù hợp).
6. Giờ hoàng đạo: **chỉ hiển thị khi đủ chỗ và đúng dữ liệu**; có thể rút gọn 3–6 giờ.
7. Ngày lễ (nếu có) hoặc lời nhắn ngắn.
8. Footer thương hiệu “LỊCH VẠN NIÊN” / logo dấu triện.

Không hiển thị:
- Chuông báo, icon ứng dụng, thanh trạng thái, nút bấm.
- Dữ liệu sự kiện cá nhân nhạy cảm (trừ khi người dùng chủ động chọn; mặc định tránh tên chi tiết).
- Nội dung văn khấn dài.

## 4. Bốn mẫu thiết kế

### Mẫu 1 — Giấy dó cổ điển (mặc định)
- **File:** `design/assets/wallpaper/mau-1-giay-do.svg`
- **Nền:** HeritagePaper `#E8D5AE` + texture giấy cổ nhẹ; vignette ấm.
- **Chữ:** DeepNavy `#102239`; nhấn ngày lễ Cinnabar `#A52624`.
- **Trang trí:** hoa sen/trống đồng nhỏ ở vùng an toàn trên; đường kẻ vàng `#BDA77D`; dấu triện đỏ nhỏ ở footer.
- **Đặc điểm:** sáng, dễ đọc ban ngày; phù hợp mặc định.

### Mẫu 2 — Hoàng gia Việt
- **File:** `design/assets/wallpaper/mau-2-hoang-gia.svg`
- **Nền:** vàng đậm `#C79B52` → `#A97A36`; không dùng đen.
- **Chữ:** DeepNavy cho ngày lớn; Cream cho nhãn; badge ngày lễ Cinnabar với chữ Cream.
- **Trang trí:** khung viền đôi vàng `#F8F0DC` + góc đỏ son; huy hiệu trống đồng ở vùng an toàn trên.
- **Đặc điểm:** trang trọng, phù hợp dịp lễ/Tết.

### Mẫu 3 — Đông Sơn
- **File:** `design/assets/wallpaper/mau-3-dong-son.svg`
- **Nền:** đỏ son `#A52624` → `#801D1C`; watermark trống đồng lớn (alpha thấp).
- **Chữ:** Cream `#F8F0DC`; badge ngày lễ nền vàng giấy, chữ đỏ.
- **Trang trí:** vòng trống đồng mờ, viền vàng giấy mảnh.
- **Đặc điểm:** mạnh mẽ, giàu bản sắc; kiểm tra tương phản chữ trên nền đỏ.

### Mẫu 4 — Tối giản cổ điển
- **File:** `design/assets/wallpaper/mau-4-toi-gian.svg`
- **Nền:** giấy vàng nhàu tự nhiên; không viền, ít họa tiết.
- **Chữ:** ngày dương rất lớn (DeepNavy), tháng/năm và ngày âm gọn bên dưới; Cinnabar cho ngày lễ.
- **Trang trí:** dấu triện nhỏ ở footer; không watermark lớn.
- **Đặc điểm:** nhanh, rõ, phù hợp người thích tối giản.

## 5. Typography trên ảnh (1080×1920)

| Thành phần | Cỡ (px) | Font | Ghi chú |
|---|---|---|---|
| Nhãn thứ/ngày | 34–38 | Be Vietnam Pro SemiBold | letter-spacing 4–5 |
| Ngày dương | 280–380 | Noto Serif Bold | chiếm ưu thế |
| Tháng/năm | 44–48 | Noto Serif/Be Vietnam Pro | không cạnh tranh ngày |
| Ngày âm | 60–66 | Noto Serif Bold | có thể dùng đỏ son |
| Can Chi/tiết khí | 32–36 | Be Vietnam Pro | tối đa 1–2 dòng |
| Giờ hoàng đạo | 30–33 | Be Vietnam Pro | trong khung giấy |
| Lời nhắn | 36–40 | Noto Serif Italic | tối đa 2 dòng |
| Footer | 21–28 | Noto Serif/Be Vietnam Pro | nhỏ, không quan trọng |

## 6. Triển khai trong `WallpaperRenderer`

Đề xuất (khi được duyệt):
- Thêm `enum class WallpaperStyle { CLASSIC_PAPER, ROYAL, DONG_SON, MINIMAL }`.
- `WallpaperRenderer.render(dayInfo, upcomingEvent, style, width = 1080, height = 2400)`:
  - Vẽ nền theo style.
  - Tính vùng an toàn theo tỷ lệ `height` (0.28, 0.30–0.74, 0.88).
  - Dùng `WallpaperStyle` để chọn màu chữ/nền/họa tiết; giữ nguyên nội dung dữ liệu.
- Lưu `wallpaperStyle` vào `SettingsRepository` (SharedPreferences) để worker và màn hình dùng chung.
- Không thay đổi `WallpaperManager`, `MediaStore`, `WorkManager`, `DailyWallpaperWorker` ngoài việc truyền style.
- Tạo thumbnail cho E02 bằng cách render cùng hàm với kích thước nhỏ (ví dụ 270×480) hoặc bitmap thu nhỏ; không tự vẽ preview khác dữ liệu thật.

## 7. WorkManager và trạng thái

- Giữ nguyên `DailyWallpaperWorker`, `WallpaperWorkScheduler`, `DATE_CHANGED` receiver.
- Khi thêm style, worker đọc style từ settings tại thời điểm chạy.
- E04 hiển thị trạng thái WorkManager thật; nếu chưa đọc được, hiển thị “Không xác định”.
- Không đặt lịch lại bằng cơ chế khác ngoài WorkManager.

## 8. Kiểm thử ảnh lịch

- Render thử 4 mẫu ở 1080×1920 và 1080×2400; kiểm tra:
  - Không cắt chữ tiếng Việt.
  - Vùng đồng hồ khóa (trên 28%) không có chữ quan trọng.
  - Vùng shortcut dưới (88–100%) không có nội dung quan trọng.
  - Chữ trên nền đỏ/vàng đạt tương phản; kiểm tra ảnh thu nhỏ.
- Kiểm tra trên thiết bị Xiaomi/Redmi/POCO nếu có: đặt khóa thật, khóa máy xem đồng hồ có che nội dung không.
- Nếu không có thiết bị, ghi rõ trong QA là chưa kiểm tra thực tế.

## 9. Danh sách asset

| Asset | Đường dẫn |
|---|---|
| Mẫu 1 Giấy dó | `design/assets/wallpaper/mau-1-giay-do.svg` |
| Mẫu 2 Hoàng gia | `design/assets/wallpaper/mau-2-hoang-gia.svg` |
| Mẫu 3 Đông Sơn | `design/assets/wallpaper/mau-3-dong-son.svg` |
| Mẫu 4 Tối giản | `design/assets/wallpaper/mau-4-toi-gian.svg` |
| Bộ sưu tập | `design/previews/wallpaper-collection.svg` |
| Mockup màn hình | `design/mockups/wallpaper/01..04-*.svg` |


## 10. Lock-screen clock ownership and Giấy dó composition update

- The wallpaper bitmap must never draw a clock, time, status bar, battery, or notification indicators. Android owns these live system elements.
- The band between the brand rule (y≈212) and the solar month line (y≈652) stays clear for the lock-screen clock and date; the weekday appears once, inside the red plaque, so the top block carries only the brand rule and the solar month.
- The supplied Giấy dó raster is upscaled to 1080×2400 with EDSR super-resolution, a light unsharp pass and fine paper grain so the artwork's crispness stays close to the live text.
- The Giấy dó template uses the supplied blank heritage composition: plum blossom branch, cloud ornaments, red weekday plaque, two-column solar/lunar panel, event and day-information panels, Tết countdown plaque, and Vietnamese temple/lotus landscape.
- Date-dependent labels are painted by `WallpaperRenderer` from `DayInfo` and event repository data using geometry measured against each artwork template (`rasterLayout` for the supplied Giấy dó raster, `vectorLayout` for the three SVG themes): red weekday plaque, `Dương Lịch`/`Âm Lịch` headings with the solar day in ink and the lunar day in cinnabar, month lines, auspicious hours, `Sự Kiện Sắp Tới` rows with event-kind icons and remaining-day counts, `Ngày <Can Chi>` with month/year/solar-term rows, and the Tết countdown banner.
- The background artwork stays static and contains no sample dates or clock text. Design previews of the composed result live in `design/previews/wallpaper-*-layout-preview.jpg` (renderer-aid output, not a device screenshot).
- Daily refresh continues through the existing `DailyWallpaperWorker` and `WallpaperWorkScheduler`; do not introduce a second scheduler.
