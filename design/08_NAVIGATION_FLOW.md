# 08 — Navigation Flow

## 1. Hiện trạng

- Bottom bar hiện có **4 tab**: Lịch · Gia phả · Sự kiện · Văn khấn.
- Cài đặt hiện vào từ icon bánh răng trên header Lịch.
- Ảnh lịch vào từ quick action trên trang Lịch.
- Các route: `calendar`, `day/{date}`, `family`, `member/{memberId}`, `member/edit/{memberId}`, `events`, `event/edit?eventId=&date=`, `prayers`, `prayer/{prayerId}`, `settings`, `wallpaper`.

## 2. Điều hướng đề xuất (VHM)

### Bottom navigation — đúng 5 tab, thứ tự cố định
1. **Lịch** → `calendar`
2. **Gia phả** → `family`
3. **Sự kiện** → `events`
4. **Văn khấn** → `prayers`
5. **Cài đặt** → `settings`

Quy tắc:
- Tab active: CinnabarRed; tab inactive: NavyBlue (dark: SecondaryText).
- Mỗi tab vùng chạm ≥48dp; nhãn tiếng Việt; icon cùng bộ.
- Bottom bar chỉ hiện ở 5 route cấp cao; ẩn ở màn hình con/dialog toàn màn hình.
- Chuyển tab dùng `popUpTo(startDestination) { saveState = true }`, `launchSingleTop = true`, `restoreState = true` (giữ hành vi hiện tại).
- Không thêm tab thứ 6; nếu cần mục mới, đặt trong Cài đặt hoặc màn hình con.

### Thay đổi so với hiện tại
- Bỏ icon Cài đặt khỏi header Lịch; thay bằng icon **Ảnh lịch** (hoặc giữ icon ảnh lịch ở quick action).
- Cài đặt trở thành tab thứ 5.
- Gia phả mặc định mở **Tổng quan** (B01) nếu có dữ liệu; nếu chưa có dữ liệu mở trạng thái empty B07. Người dùng chuyển Cây/Danh sách bằng segmented chip; đây là thay đổi hành vi nhỏ cần được duyệt khi triển khai.
- Sự kiện: mở thẻ → **Chi tiết sự kiện (C02)** thay vì mở thẳng form sửa; từ C02 mới vào C04. Nếu muốn giữ hành vi cũ, có thể thêm nút “Sửa” trực tiếp trên thẻ.
- Thêm route đề xuất: `event/{eventId}` (C02), `settings/appearance` (F02), `settings/permissions` (F03), `settings/wallpaper` (E04). A02, A04, E02 có thể là dialog/bottom sheet không cần route riêng.

## 3. Sơ đồ điều hướng

```mermaid
flowchart TD
    Start[MainActivity] --> Nav{AppNavHost}
    Nav --> Calendar[calendar · A01]
    Nav --> Family[family · B01/B02/B03]
    Nav --> Events[events · C01]
    Nav --> Prayers[prayers · D01]
    Nav --> Settings[settings · F01]

    Calendar -->|title tháng| MonthPicker[A02 dialog]
    Calendar -->|chạm ngày| Day[day/{date} · A03]
    Calendar -->|icon ảnh lịch| Wallpaper[wallpaper · E01/E03]
    Day --> Holiday[A04 sheet]
    Day --> EventEdit[event/edit · C03/C04]
    Day --> Prayer[prayer/{id} · D03]

    Family --> Tree[B02 mode tree]
    Family --> MemberList[B03 mode list]
    Family -->|thêm| MemberAdd[member/edit/new · B05]
    Tree --> Member[member/{id} · B04]
    MemberList --> Member
    Member -->|sửa| MemberEdit[member/edit/{id} · B06]
    Member -->|quan hệ| Member

    Events -->|thẻ| EventDetail[event/{id} · C02]
    EventDetail --> EventEdit
    Events -->|FAB| EventEdit

    Prayers -->|tìm| PrayerSearch[D02 state]
    Prayers --> Prayer
    PrayerSearch --> Prayer

    Wallpaper --> Templates[E02 sheet]
    Wallpaper --> Auto[E04 · settings/wallpaper]
    Settings --> Appearance[F02]
    Settings --> Permissions[F03]
    Settings --> Auto
    Settings --> Wallpaper
```

## 4. Luồng người dùng chính

### Luồng 1 — Xem hôm nay và tra cứu ngày
`Mở app → A01 thấy hôm nay → chạm ô ngày → A03 → (nếu có lễ) A04 → quay lại → chạm Đọc văn khấn → D03`.

Bước lý tưởng: 1 lần mở app để thấy hôm nay; 2 chạm để tới chi tiết ngày; 3 chạm để đọc văn khấn gợi ý.

### Luồng 2 — Thêm nhắc giỗ/sinh nhật
`A01 → nút Thêm nhắc (hoặc Sự kiện → FAB) → C03 → nhập tên/ngày/loại lịch → nhập nhắc trước n ngày → chọn giờ → Lưu → quay lại C01/A01`.

Bước lý tưởng: 4–5 thao tác; không bắt người dùng rời tab Sự kiện để chọn giờ.

### Luồng 3 — Dựng gia phả
`Tab Gia phả → B07 (rỗng) → Thêm thành viên đầu tiên → B05 → Lưu → B01/B02 → thêm con/cháu → B02 cây`.

Bước lý tưởng: 2 chạm để thêm người đầu tiên; 3 chạm để thêm quan hệ cha/mẹ.

### Luồng 4 — Đặt ảnh lịch màn hình khóa
`A01 → icon ảnh lịch → E01 → xem trước → Đặt làm màn hình khóa → kết quả thật → bật Tự động → E04 (nếu cần)`.

Bước lý tưởng: 2 chạm để đặt khóa; trạng thái thành công chỉ hiện sau khi `WallpaperManager`/`MediaStore` trả kết quả.

### Luồng 5 — Đọc văn khấn
`Tab Văn khấn → D01 → (tìm D02) → D03 → A−/A+ nếu cần → Sao chép/Chia sẻ`.

Bước lý tưởng: 2 chạm để mở bài đầu tiên; 1 chạm để sao chép.

### Luồng 6 — Cấp quyền thông báo/báo thức
`Cài đặt → Thông báo & quyền → F03 → Mở cài đặt thông báo / Cho phép báo thức → quay lại → trạng thái cập nhật`.

## 5. Quy tắc quay lại

- Từ màn hình con: `popBackStack()` về màn hình trước; nếu mở từ notification và không có back stack, về tab tương ứng.
- Từ tab cấp cao: back hệ thống đưa về tab trước nếu có trong back stack; nếu đang ở tab gốc thì thoát ứng dụng.
- Dialog A02/A04/E02: back đóng dialog, không đổi lựa chọn.
- Form B05/B06/C03/C04: back khi đã sửa dữ liệu nên hỏi xác nhận “Bỏ thay đổi?” nếu có thay đổi; nếu chưa sửa thì quay lại ngay (đề xuất cải thiện UX, không bắt buộc ở bản đầu).
- Xóa thành viên/sự kiện: luôn qua `HeritageDialog` xác nhận.
- Deep link notification:
  - `eventId` → mở tab `events` (hoặc `event/{id}` nếu route C02 được duyệt).
  - `openWallpaper` → mở `wallpaper`; nút back về `calendar` nếu không có back stack.

## 6. Chuyển cảnh

- Chuyển tab: mặc định của Navigation Compose, không hiệu ứng trang trí.
- Vào chi tiết: slide ngang nhẹ hoặc mặc định; không dùng hiệu ứng xoay/lật.
- Dialog: fade + scale nhẹ (150–200ms).
- Không animate layout gây nhảy nội dung; tôn trọng reduced-motion của hệ thống nếu bổ sung animation.

## 7. Bảo vệ hành vi hiện có

- Giữ nguyên `Routes.kt` constants và các route đang có; chỉ thêm route mới khi được duyệt.
- Giữ nguyên `AppNavHost` `NavHostController` và cách `viewModel(viewModelStoreOwner = entry, factory = factory)`.
- Không đổi `MainActivity` intent extras (`openWallpaper`, `eventId`) nếu chưa cập nhật notification.
