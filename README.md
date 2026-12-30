# Lịch Vạn Niên & Gia Phả Việt

Ứng dụng Android native cho lịch âm/dương Việt Nam, cây gia phả, văn khấn, sự kiện và ảnh lịch màn hình khóa.

## Tính năng

- Lịch tháng âm/dương, can chi ngày–tháng–năm, tiết khí, giờ hoàng đạo.
- Ngày lễ Việt Nam theo dương lịch và âm lịch.
- Sự kiện cá nhân: dương/âm lịch, lặp hằng năm, nhắc trước n ngày, giờ nhắc tùy chọn.
- Cây gia phả: thêm, sửa, xóa thành viên; cha, mẹ, vợ/chồng; xem cây nhiều thế hệ và danh sách tìm kiếm.
- Thư viện văn khấn: tìm kiếm, sao chép, chia sẻ.
- Ảnh lịch 1080×2400: lưu vào thư viện, đặt làm màn hình khóa, tự đổi mỗi ngày bằng WorkManager.
- Giao diện Material 3 sáng/tối, bố cục tối ưu cho điện thoại.

## Yêu cầu máy

- Android 8.0 (API 26) trở lên.
- Android Studio Ladybug hoặc mới hơn, JDK 17.
- Gradle 8.9 (Android Studio tự tải; CI dùng `gradle/actions/setup-gradle`).

## Build

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Cấu trúc

```text
app/src/main/java/com/lichvannien/giapha/
├── core/calendar/      lõi lịch âm, can chi, tiết khí, ngày lễ
├── data/               mô hình, JSON store, repository, cài đặt
├── notification/       AlarmManager, receiver, notification channel
├── wallpaper/          vẽ ảnh lịch, đặt khóa, WorkManager
├── ui/                 theme, components, navigation
│   ├── calendar/       lịch tháng, chi tiết ngày
│   ├── family/         cây gia phả, thành viên
│   ├── events/         danh sách và biểu mẫu sự kiện
│   ├── prayers/        thư viện văn khấn
│   ├── settings/       cài đặt
│   └── wallpaper/      xem và đặt ảnh lịch
├── AppContainer.kt     lắp ráp repository/service
├── LichGiaApp.kt       Application
└── MainActivity.kt
```

Mỗi tính năng mới thêm một package UI + một repository/model riêng, đăng ký trong `AppContainer`; không cần sửa lõi lịch.

## Quyền hệ thống

- `POST_NOTIFICATIONS`: nhắc sự kiện (Android 13+).
- `SET_WALLPAPER`: đặt ảnh màn hình khóa.
- `SCHEDULE_EXACT_ALARM`: nhắc đúng giờ khi người dùng cho phép.
- `RECEIVE_BOOT_COMPLETED`: đặt lại nhắc sau khi khởi động.

Một số hãng điện thoại chặn đặt riêng màn hình khóa. Khi đó app lưu ảnh vào `Pictures/Lịch Vạn Niên` và thông báo để người dùng tự đặt.

## Dữ liệu

Dữ liệu nằm trong bộ nhớ riêng của app dưới dạng JSON (`family_members.json`, `events.json`). Không có tài khoản, không gửi dữ liệu qua mạng.
