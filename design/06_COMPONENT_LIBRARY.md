# 06 — Component Library

Tài liệu này ánh xạ component hiện có trong `ui/components/` sang bộ component VHM và mô tả hành vi, kích thước, trạng thái để triển khai bằng Jetpack Compose.

## 1. Nguyên tắc chung

- Tên component dùng tiền tố `Heritage` khi tách file mới; có thể giữ alias tương thích với tên cũ trong giai đoạn chuyển đổi.
- Mọi component nhận `modifier: Modifier = Modifier` ở tham số đầu tiên sau tham số bắt buộc (theo convention Compose hiện tại là sau các tham số nội dung).
- Mọi nút/icon-only có vùng chạm ≥48dp.
- Màu lấy từ `MaterialTheme.colorScheme` hoặc token component; không hard-code hex trong composable.
- Trạng thái `disabled`, `pressed`, `focused`, `error` phải có thiết kế riêng, không chỉ giảm alpha mơ hồ.

## 2. HeritageTopBar

### Biến thể
| Biến thể | Nền | Chữ/icon | Dùng cho |
|---|---|---|---|
| `Paper` | HeritagePaper/RicePaper | DeepNavy | Lịch tháng, thư viện văn khấn, màn hình đọc |
| `Navy` | NavyBlue → DeepNavy | LightPaper | Gia phả, thành viên, cài đặt, quản lý ảnh, form |
| `Red` | CinnabarRed | LightPaper | Chi tiết ngày, sự kiện, xác nhận quan trọng |

### Đặc tả
- Cao 104dp gồm status bar (hoặc 56dp nếu không có status bar riêng).
- Trái: logo dấu triện 38–42dp hoặc nút quay lại 48dp.
- Giữa: tiêu đề serif 21sp; subtitle sans 10–11sp, màu `LightPaper` alpha 0.85 hoặc `D3B887`.
- Phải: tối đa 2 icon hành động (48dp), không nhồi quá nhiều.
- Viền dưới 2–3dp màu `D3B887` alpha 0.75–0.8.
- Không dùng bóng đổ lớn; không dùng gradient nhiều màu.

### Trạng thái
- Bình thường, pressed (icon nền alpha trắng 0.12), disabled (alpha 0.4).
- Tiêu đề dài: tối đa 2 dòng hoặc ellipsis có chủ đích; subtitle 1 dòng.

## 3. HeritageCard

### Biến thể
| Biến thể | Nền | Viền | Dùng cho |
|---|---|---|---|
| `Standard` | RicePaper | Divider 1dp | Thẻ nội dung thường |
| `Elevated` | LightPaper | AntiquePaper 1dp + shadow mềm | Thẻ nổi bật, hero ngày |
| `Framed` | LightPaper | AntiquePaper 1.5dp + góc hoa văn | Gia phả, văn khấn, ngày lễ |
| `Quiet` | RicePaper alpha 0.7 | outlineVariant | Thông tin phụ, ghi chú |

### Đặc tả
- Radius: 16–18dp; padding trong 14–16dp.
- Shadow: `elevation 0–2dp` hoặc `feDropShadow` tương đương; không đổ bóng dày.
- Có thể thêm hoa văn góc nhỏ (SVG) ở thẻ `Framed`, nhưng không quá 1 họa tiết.
- Nội dung trong card dùng khoảng cách dọc 8–12dp.

## 4. HeritageButton

### Biến thể
| Biến thể | Nền | Chữ | Viền | Dùng cho |
|---|---|---|---|---|
| `Primary` | CinnabarRed | LightPaper | Không | Hành động chính (Lưu, Đặt khóa) |
| `Secondary` | NavyBlue | LightPaper | Không | Hành động phụ quan trọng |
| `Outline` | LightPaper | NavyBlue | InkBrown 1.2dp | Hủy, thao tác nhẹ |
| `DangerOutline` | LightPaper | CinnabarRed | CinnabarRed 1.2dp | Xóa |
| `Text` | Trong suốt | CinnabarRed | Không | Liên kết hành động nhỏ |

### Kích thước & trạng thái
- Cao tối thiểu 46–48dp; radius 12–14dp; padding ngang 16dp.
- Primary pressed: DeepRed; disabled: alpha 0.38 + không ripple.
- Loading: hiển thị `CircularProgressIndicator` 16dp bên trái text hoặc thay text, khóa tap.
- Text button: vùng chạm vẫn 48dp dù chữ nhỏ.

## 5. HeritageChip

- Dùng cho bộ lọc, danh mục, trạng thái nhỏ.
- Cao 26–28dp; radius 999dp; padding ngang 12dp; font 10–11sp semi-bold.
- Selected: nền đỏ son, chữ sáng. Default: nền LightPaper, viền Divider, chữ Navy.
- Chip màu chức năng: nền màu alpha 0.12–0.14, chữ màu đậm tương ứng (Success/Warning/Error).
- Có thể cuộn ngang (`horizontalScroll` hoặc `LazyRow`) khi nhiều chip.

## 6. HeritageBottomBar

Đúng 5 tab theo thứ tự:
1. Lịch — `calendar`
2. Gia phả — `family`
3. Sự kiện — `events`
4. Văn khấn — `prayers`
5. Cài đặt — `settings`

- Cao 72dp + navigation bar inset; nền LightPaper (dark: Surface), viền trên Divider.
- Mỗi tab: icon 24dp + label 10–11sp; vùng chạm toàn tab ≥48dp.
- Active: CinnabarRed + label đậm; Inactive: NavyBlue (dark: SecondaryText).
- Không dùng animation nhảy/lắc; chỉ đổi màu và indicator nhẹ.
- Bottom bar hiển thị ở 5 route cấp cao; ẩn ở màn hình con để nhường không gian.

## 7. HeritageTextField / HeritageDateField / HeritageTimeField

- Nền LightPaper (dark: PaperDark); viền InkBrown/OutlineDark 1–1.2dp; radius 10–12dp.
- Cao tối thiểu 40–44dp; label nằm trên hoặc floating theo chuẩn M3.
- Focus: viền đỏ son 1.6dp + label đổi màu.
- Error: viền Error + text lỗi 11sp bên dưới, có `contentDescription` cho trợ năng.
- Date/Time: nút outline có icon lịch/đồng hồ bên trái, text ngày/giờ bên phải; không dùng placeholder-only.
- Bàn phím số cho ngày/tháng/năm/lead days.

## 8. HeritageDialog

- Nền LightPaper (dark: PaperDark); radius 20dp; padding 20dp.
- Tiêu đề serif 19–20sp; nội dung 14sp; hai nút ở đáy: hủy (outline/text) và xác nhận (primary/danger).
- Scrim `#102239` alpha 0.45.
- Dùng cho xóa thành viên, xóa sự kiện, xác nhận thay đổi ảnh lịch.
- Nội dung nêu rõ đối tượng bị xóa và hệ quả; không dùng câu chung chung.

## 9. HeritageEmptyState

- Minh họa line art truyền thống (đình làng/hoa sen/trống đồng) kích thước 140–200dp hoặc icon trong vòng tròn giấy.
- Tiêu đề serif 20–24sp; mô tả 12–13sp; CTA primary nếu có hành động.
- Dùng cho: gia phả rỗng, sự kiện rỗng, tìm kiếm không có kết quả, văn khấn không có kết quả.
- Không để màn hình trống không có hướng dẫn.

## 10. HeritageLoadingState

- Vòng xoay mảnh 2–3dp màu Cinnabar/Navy trên nền giấy.
- Nhãn 12–13sp bên dưới ("Đang tải sự kiện…", "Đang tạo ảnh lịch…").
- Không dùng skeleton phức tạp; nếu cần giữ chỗ, dùng 1–2 khối giấy mờ.

## 11. HeritageErrorState

- Tiêu đề ngắn + mô tả lỗi dễ hiểu (không mã lỗi kỹ thuật thô).
- Nút "Thử lại" primary/outline nếu có thể thử lại.
- Hướng xử lý ngắn (ví dụ: mở cài đặt, cấp quyền).

## 12. HeritageMemberAvatar

- Hình tròn 28–68dp; nền màu phân loại nhẹ (Cinnabar, Navy, InkBrown) hoặc giấy; chữ cái đầu 2 ký tự.
- Viền giấy 1.5–2dp; không dùng ảnh raster khi model chưa có ảnh.
- Đã mất: giữ avatar bình thường, thêm nhãn nhỏ "đã mất" ở thẻ/list; không tối màu tiêu cực.

## 13. HeritageSeal / HeritageOrnament / HeritageDivider

- `HeritageSeal`: dấu triện 34–70dp, đỏ son, họa tiết sen/trống đồng; dùng ở header, hero, ảnh lịch.
- `HeritageOrnament`: vector từ `design/assets/ornaments/`; dùng tối đa 1 họa tiết lớn/màn hình.
- `HeritageDivider`: đường 1dp Divider + hoa văn nhỏ ở giữa hoặc đơn giản; không lạm dụng.

## 14. Component bổ sung cho màn hình chuyên biệt

| Component | Màn hình | Mô tả |
|---|---|---|
| `MonthGrid` | A01 | 7 cột, thứ Hai đầu tuần, ngày dương + âm, dot ngày lễ/sự kiện, selected đỏ son |
| `MonthYearPickerDialog` | A02 | Năm + lưới 12 tháng, nút Tháng này/Xác nhận/Hủy |
| `DayHeroCard` | A01/A03 | Số ngày lớn, ngày âm, Can Chi, tiết khí |
| `AuspiciousHourGrid` | A03 | 6 giờ tốt dạng chip 2 cột/3 cột; ghi rõ nếu thiếu dữ liệu hắc đạo |
| `FamilyTreeCanvas` | B02 | Pan/zoom/fit, node thẻ, đường nối nâu, selected viền đỏ |
| `EventCard` | C01 | Ngày nổi bật, tiêu đề, ngày âm/dương, nhắc nhở, switch |
| `PrayerCategoryCard` | D01 | Icon, tên danh mục, số bài thật |
| `PrayerReader` | D03 | Nội dung cuộn, A−/A+, sao chép, chia sẻ |
| `WallpaperPreview` | E01/E03 | Khung điện thoại tỷ lệ 9:16/9:20, ảnh bitmap, trạng thái |
| `TemplateChooserGrid` | E02 | 2 cột thumbnail, chọn viền đỏ son |
| `PermissionRow` | F01/F03 | Tiêu đề, mô tả, trạng thái chip, nút hành động |

## 15. Ma trận trạng thái component

| Component | Default | Pressed | Disabled | Loading | Error |
|---|---|---|---|---|---|
| HeritageButton | Có | DeepRed/Navy đậm | Alpha 0.38 | Spinner + khóa tap | Không áp dụng |
| HeritageTextField | Viền nâu | Focus đỏ son | Alpha 0.45 | Không | Viền đỏ + lỗi |
| HeritageChip | Viền nâu | Nền giấy đậm | Alpha 0.4 | Không | Không |
| HeritageCard | Viền vàng | Ripple nhẹ | Không | Placeholder mờ | Không |
| HeritageBottomBar | 5 tab | Ripple nhẹ | Không | Không | Không |
