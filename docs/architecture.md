# Kiến trúc

## Sơ đồ

```text
MainActivity
  └─ LichGiaTheme + AppNavHost
       ├─ ui/calendar ── CalendarViewModel ── core/calendar
       ├─ per-tab hosts ui/upstream ── com.lichvannien.giapha.AppViewModel
       │       ├─ Văn Khấn: sớ khấn, 88 văn khấn cổ, phong tục (assets JSON)
       │       └─ Gia Tiên: Sổ Giỗ, Cây Gia Phả, Tranh Phả Đồ (filesDir JSON)
       ├─ ui/events   ── EventsViewModel   ── data/EventRepository ── JSON file
       │                                   └─ notification/ReminderScheduler ── AlarmManager
       ├─ ui/settings ── SettingsViewModel ── data/SettingsRepository ── SharedPreferences
       └─ ui/wallpaper ─ WallpaperViewModel ─ wallpaper/WallpaperService
                                             ├─ WallpaperRenderer (Canvas)
                                             ├─ MediaStore
                                             └─ WallpaperManager (lock)
DailyWallpaperWorker ── WallpaperService
BootReceiver ── ReminderScheduler + DailyWallpaperWorker
```

## Quyết định

- **Không backend**: dữ liệu cá nhân, không cần tài khoản; JSON dễ sao lưu và di chuyển.
- **Không Room/KSP**: quy mô dữ liệu nhỏ, JSON store giữ build đơn giản và tránh thêm plugin sinh mã.
- **Lõi lịch thuần Kotlin**: có thể unit test JVM, tái sử dụng cho widget/CLI sau này.
- **Một module**: app nhỏ, tách package theo feature; có thể tách module khi thêm đồng bộ hoặc widget.
- **AlarmManager**: nhắc theo giờ người dùng chọn; WorkManager chỉ dùng cho ảnh nền hằng ngày vì không cần chính xác đến giây.
- **Canvas cho ảnh khóa**: worker không cần dựng Compose, ảnh ổn định và nhanh.
- **Gia phả & Văn khấn nhập từ Lịch Việt Offline**: mã nguồn, dữ liệu và giao diện hai bộ tính năng được lấy từ `BotCoffeeTea/Debug-rea-lichviet` (`lichviet-kotlin`) và đặt trong cùng package gốc `com.lichvannien.giapha` (`data`, `reminder`, `ui/giatien`, `ui/vankhan`, `util`), chạy trong hai tab Gia phả / Văn khấn qua `ui/upstream/UpstreamHosts.kt`; dữ liệu sổ giỗ và gia phả lưu trong `filesDir`, có receiver nhắc giỗ và FileProvider riêng. Mọi nhánh phát triển phải đổi package về `com.lichvannien.giapha` trước khi gộp lên `Main`.
- **Thông báo mở thẳng màn hình liên quan**: intent của thông báo mang `eventId` (mở chi tiết sự kiện) hoặc `openWallpaper` (mở ảnh lịch); `MainActivity` đọc cả khi khởi động lẫn trong `onNewIntent`, rồi xóa extra để xoay màn hình không mở lại.
- **Widget dùng chung một bộ phân giải**: bốn provider RemoteViews (`CompactWidgetProvider` 2×2, `LunarWidgetProvider` 4×2 A, `MonthWidgetProvider` 4×2 B, `FullWidgetProvider` 4×4) cùng dựng một `WidgetUiModel` từ `core/widget/WidgetDataResolver` (dùng `DayInfoProvider`, `EventSchedule`, `MonthObservancesBuilder`), đọc sự kiện qua `EventRepository.readStored` và Sổ Giỗ qua `GioBookRepository.read`. Không có thuật toán âm lịch hay kho dữ liệu thứ hai; mọi thay đổi sự kiện/Sổ Giỗ gọi `LunarWidgetProvider.updateAll` để làm mới cả bốn loại, còn dữ liệu/ngày cập nhật theo `updatePeriodMillis` 30 phút, báo thức nửa đêm không chính xác (inexact) và các broadcast đổi ngày/giờ/múi giờ/khởi động lại máy. Riêng đồng hồ trên widget được `WidgetClockTicker` hẹn mỗi phút bằng báo thức RTC không chính xác, không đánh thức máy (inexact `setWindow`), rồi `WidgetUpdateManager.updateClock` chỉ cập nhật từng phần view giờ (`partiallyUpdateAppWidget`) theo giờ hệ thống cục bộ, không đọc lại sự kiện/Sổ Giỗ và hủy hẹn khi không còn widget nào.

## Rủi ro

- Một số OEM không cho đặt riêng màn hình khóa; app lưu ảnh và hướng dẫn.
- Quyền báo thức chính xác có thể bị tắt; app dùng nhắc không chính xác và có nút mở cài đặt.
- Dữ liệu JSON không mã hóa; app không chứa bí mật, nhưng người dùng nên sao lưu máy.
