# Kiến trúc

## Sơ đồ

```text
MainActivity
  └─ LichGiaTheme + AppNavHost
       ├─ ui/calendar ── CalendarViewModel ── core/calendar
       ├─ ui/family   ── FamilyViewModel   ── data/FamilyRepository ── JSON file
       ├─ ui/events   ── EventsViewModel   ── data/EventRepository ── JSON file
       │                                   └─ notification/ReminderScheduler ── AlarmManager
       ├─ ui/prayers  ── PrayerViewModel   ── data/PrayerRepository ── assets/prayers.json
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
- **Cây gia phả tính layout thuần**: dễ test, không phụ thuộc thư viện đồ thị.
- **Thông báo mở thẳng màn hình liên quan**: intent của thông báo mang `eventId` (mở chi tiết sự kiện) hoặc `openWallpaper` (mở ảnh lịch); `MainActivity` đọc cả khi khởi động lẫn trong `onNewIntent`, rồi xóa extra để xoay màn hình không mở lại.

## Rủi ro

- Một số OEM không cho đặt riêng màn hình khóa; app lưu ảnh và hướng dẫn.
- Quyền báo thức chính xác có thể bị tắt; app dùng nhắc không chính xác và có nút mở cài đặt.
- Dữ liệu JSON không mã hóa; app không chứa bí mật, nhưng người dùng nên sao lưu máy.
