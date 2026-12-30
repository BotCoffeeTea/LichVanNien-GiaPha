# 10 — Android Responsive Guidelines

## 1. Thiết bị và kích thước mục tiêu

- Thiết bị ưu tiên: **Xiaomi, Redmi, POCO — Android 13** (MIUI/HyperOS).
- Chiều rộng kiểm thử:
  - **360dp** — cơ sở (điện thoại nhỏ).
  - **393dp** — điện thoại phổ biến.
  - **411dp** — điện thoại lớn.
  - **600–720dp** — màn hình gập/tablet nhỏ, nội dung giới hạn 720dp căn giữa.
- Tỷ lệ màn hình: 9:16, 9:19.5, 9:20, 9:21; không hard-code chiều cao theo một tỷ lệ.
- Hỗ trợ cả dọc và ngang; màn hình ngang vẫn cuộn được, không cắt nút.

## 2. Bố cục responsive

```kotlin
Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) { /* content */ }
}
```

- Gutter: 16dp ở 360–411dp; 24dp ở ≥600dp.
- Khoảng cách dọc: 8/10/12/14/16/20/24dp; giữa nhóm lớn 16–20dp.
- Header: 104dp gồm status bar; top bar phụ 56dp.
- Bottom nav: 72dp + navigation bar inset.
- Card grid: 2 cột ở ≥340dp; 1 cột khi dưới 340dp hoặc font scale lớn.
- Danh sách dài dùng `LazyColumn`; không dùng `Column` + `verticalScroll` cho hàng trăm phần tử.
- Cây gia phả: vùng cuộn hai chiều; `FamilyTreeCanvas` nhận kích thước từ layout tính toán, không ép vào màn hình.
- `MonthGrid`: 7 cột co giãn; không cố định chiều rộng ô.

## 3. Edge-to-edge và safe area

- `MainActivity` gọi `enableEdgeToEdge()`; nội dung không được vẽ dưới status bar/navigation bar mà không có padding.
- Dùng `Scaffold` + `WindowInsets`:
  - Outer `Scaffold` của `AppNavHost` xử lý bottom bar; `contentWindowInsets = WindowInsets(0,0,0,0)`.
  - Inner `Scaffold` của từng màn hình nhận vùng an toàn còn lại; dùng `Modifier.padding(padding).consumeWindowInsets(padding)`.
- Header tự xử lý status bar inset (TopAppBar mặc định hoặc padding `statusBarsPadding()`).
- Bottom bar/nút cố định dùng `navigationBarsPadding()` hoặc padding từ Scaffold.
- Không đặt nút quan trọng sát mép dưới nếu không có inset.

## 4. Bàn phím (IME)

- Màn hình form (B05, B06, C03, C04, tìm kiếm) dùng `Modifier.imePadding()` hoặc `windowSoftInputMode="adjustResize"` (đã có trong manifest).
- Nút Lưu/Hủy cố định phải nằm trên bàn phím khi bàn phím mở; không bị che.
- `LazyColumn` có `contentPadding` đủ lớn để cuộn tới trường cuối.
- Khi bàn phím mở, không ẩn tiêu đề quan trọng; có thể thu gọn hero.
- Trường nhập ngày/tháng/năm dùng `KeyboardType.Number`, `ImeAction.Next/Done`.

## 5. Font scale và khả năng đọc

- Dùng `sp` cho mọi text; không dùng `dp` cho chữ.
- Không đặt `maxLines = 1` cho tên người, tên sự kiện, tên bài văn khấn ở màn hình chi tiết.
- Ở font scale 1.3–1.5:
  - Cho phép tiêu đề xuống dòng.
  - Card tăng chiều cao theo nội dung, không cố định height cho card có text.
  - Chip có thể xuống dòng hoặc cuộn ngang.
  - Nút vẫn cao tối thiểu 48dp; text không bị cắt.
- Văn khấn: line-height 26–28sp, không `maxLines`, cuộn dọc.
- Kiểm tra tiếng Việt có dấu ở mọi cỡ chữ, đặc biệt dấu chồng như “ệ”, “ộ”, “ữ”, “ỹ”.

## 6. Vùng chạm và accessibility

- Nút/icon-button ≥48dp; tab bottom ≥48dp; chip ≥32dp chiều cao nhưng có hit area 48dp nếu là hành động chính.
- Icon độc lập có `contentDescription`; icon trang trí đặt `null`.
- Trạng thái chọn/disabled được thông báo qua màu + nhãn/icon, không chỉ màu.
- Thứ tự focus theo thứ tự đọc; form có label rõ ràng; lỗi gắn với trường.
- Dialog có tiêu đề, nội dung, nút hủy/xác nhận; không tự đóng khi bấm ngoài nếu dữ liệu quan trọng (hoặc có xác nhận).
- Hỗ trợ TalkBack: mô tả ngày lễ, ngày chọn, trạng thái quyền, trạng thái ảnh lịch.

## 7. Hiệu năng

- `LazyColumn`/`LazyRow` cho danh sách dài (thành viên, sự kiện, văn khấn).
- `remember` cho tính toán lịch theo tháng/ngày; không tính lại `solarToLunar` cho mọi ô mỗi lần recompose.
- Không tạo bitmap 1080×2400 trên main thread; tạo trong `Dispatchers.Default`/IO.
- Ảnh xem trước dùng bitmap đã tạo, không render lại liên tục.
- WorkManager giữ nguyên; không thêm polling mạng.
- Tránh `Column` lồng `LazyColumn` không giới hạn chiều cao.

## 8. Xiaomi / Redmi / POCO / Android 13

- MIUI/HyperOS có thể tắt thông báo, hạn chế tự khởi động và tối ưu pin:
  - F03/E04 có hướng dẫn ngắn: bật Tự khởi động, tắt tối ưu pin cho ứng dụng nếu ảnh/nhắc không chạy nền.
- Android 13 yêu cầu `POST_NOTIFICATIONS`; xin đúng lúc, kiểm tra lại khi resume.
- `SCHEDULE_EXACT_ALARM` có thể bị từ chối mặc định; dùng nhắc không chính xác và hiển thị trạng thái đúng.
- Một số máy chặn đặt riêng màn hình khóa; không báo thành công nếu `WallpaperManager` thất bại; lưu ảnh vào thư viện và thông báo.
- Kiểm tra cả chế độ tối hệ thống và font scale lớn trên thiết bị thật.

## 9. Ma trận kiểm thử đề xuất

| Trường hợp | 360dp | 393dp | 411dp | 600dp+ | Dark | Font scale 1.5 |
|---|---|---|---|---|---|---|
| A01 Lịch tháng | Bắt buộc | Bắt buộc | Bắt buộc | Bắt buộc | Bắt buộc | Bắt buộc |
| A03 Chi tiết ngày | Bắt buộc | Bắt buộc | Nên | Nên | Bắt buộc | Bắt buộc |
| B02 Cây gia phả | Bắt buộc | Bắt buộc | Nên | Nên | Bắt buộc | Nên |
| B05/B06 Form | Bắt buộc | Bắt buộc | Nên | Nên | Nên | Bắt buộc (bàn phím) |
| C03/C04 Form sự kiện | Bắt buộc | Bắt buộc | Nên | Nên | Nên | Bắt buộc (bàn phím) |
| D03 Văn khấn | Bắt buộc | Bắt buộc | Nên | Nên | Bắt buộc | Bắt buộc |
| E01 Ảnh lịch | Bắt buộc | Bắt buộc | Nên | Nên | Nên | Nên |
| F01–F03 Cài đặt | Bắt buộc | Bắt buộc | Nên | Nên | Bắt buộc | Nên |

## 10. Tiêu chí nghiệm thu responsive

- Không có thành phần tràn ngang ở 360dp.
- Không chữ tiếng Việt nào bị cắt dấu hoặc mất nội dung quan trọng.
- Không bị status bar/navigation bar che; nút lưu không bị bàn phím che.
- Chuyển tháng/cuộn danh sách/cây mượt, không giật rõ rệt.
- Dark mode và font scale lớn vẫn đọc được, không vỡ bố cục.
- Mọi trạng thái rỗng/loading/error hiển thị đúng và có lối thoát.
