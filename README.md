# Lịch Vạn Niên & Gia Phả Việt

Ứng dụng Android native cho lịch âm/dương Việt Nam, sổ giỗ & gia phả, văn khấn, sự kiện và ảnh lịch
màn hình khóa. Toàn bộ dữ liệu nằm trên máy, không tài khoản, không cần mạng.

## Tính năng

- **Lịch**: lịch tháng âm/dương, can chi ngày–tháng–năm, tiết khí, giờ hoàng đạo, Chi tiết ngày kèm
  gợi ý văn khấn; danh sách **Lễ & Giỗ trong tháng** (tóm tắt, từng ngày có ngày Dương, thứ, ngày Âm
  kèm Can Chi, nhãn loại và giờ nhắc) và chia sẻ danh sách tháng dưới dạng văn bản.
- **Sự kiện**: dương/âm lịch, lặp hằng năm, nhắc trước n ngày, giờ nhắc tùy chọn; bật/tắt nhắc; lọc
  theo loại và tháng, tìm kiếm không dấu; xuất/nhập sao lưu JSON.
- **Sổ Giỗ & Lễ Chạp**: thêm/sửa/xóa ngày giỗ, nhãn sổ, giờ nhắc, tìm kiếm không dấu và xuất/nhập
  JSON; nút **Tạo nhắc** biến một ngày giỗ thành sự kiện nhắc hằng năm âm lịch (không tạo trùng).
- **Gia phả**: cây nhiều thế hệ, hồ sơ thành viên và xưng hô vai vế, lọc theo đời/năm sinh/giới/đã
  mất/Chi, tìm kiếm không dấu, Tranh Phả Đồ, xuất/nhập JSON/CSV; tạo nhắc giỗ (nhắc đúng ngày hoặc
  trước 1/3/7 ngày) hay nhắc sinh nhật ngay từ hồ sơ.
- **Văn khấn**: 19 bài sớ khấn hiện đại (tự điền theo hồ sơ, in A4, chia sẻ, ảnh thiệp), 88 bài văn
  khấn cổ, phong tục – cách thờ – thọ mai – mẹo vặt; tìm kiếm không dấu, lọc theo dịp, đánh dấu bài
  yêu thích.
- **Ảnh lịch**: 4 mẫu và ảnh riêng, tỷ lệ 9:20 (mặc định), 9:16, 19.5:9, 20:9; lưu vào thư viện,
  đặt làm màn hình khóa, chia sẻ PNG và tự động đổi mỗi ngày bằng WorkManager.
- **Màn hình khóa & widget**: thanh lịch màn hình khóa (ngày Dương/Âm, Can Chi, đếm ngược lễ/giỗ, có
  tùy chọn nội dung) và bốn widget lịch âm dùng chung dữ liệu: 2×2 (giờ cập nhật mỗi phút theo giờ
  hệ thống, ngày Dương/Âm, tối đa 2 sự kiện), 4×2 A (ngày, Can Chi, Tiết khí, lịch tháng, tối đa 3 sự
  kiện), 4×2 B (lịch tháng là trọng tâm) và 4×4 (đầy đủ ngày, Can Chi, Tiết khí, lịch tháng có ngày
  Âm/Dương và sự kiện có nhãn loại).
- **Giao diện** Material 3 sáng/tối, tiếng Việt, bố cục tối ưu cho điện thoại.

## Yêu cầu máy

- Android 8.0 (API 26) trở lên.
- Android Studio Ladybug hoặc mới hơn, JDK 17.
- Gradle 8.14.3 (Android Studio tự tải; CI dùng `gradle/actions/setup-gradle`).

## Build và kiểm thử

```bash
./gradlew :app:testDebugUnitTest   # unit test JVM
./gradlew :app:assembleDebug       # APK debug
./gradlew :app:lintDebug           # Android lint
./gradlew :app:detekt              # phân tích tĩnh (config/detekt/detekt.yml)
./gradlew :app:ktlintCheck         # kiểm tra định dạng Kotlin (bộ luật chọn trong .editorconfig)
./gradlew :app:ktlintFormat        # tự định dạng Kotlin theo .editorconfig
./gradlew :app:jacocoTestReport    # độ phủ unit test (app/build/reports/jacoco)
./gradlew :app:connectedDebugAndroidTest  # test giao diện trên emulator/máy thật
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

CI (`.github/workflows/android.yml`) chạy trên `push` và `pull_request`: job `build` chạy unit test
JVM, build APK debug, báo cáo độ phủ JaCoCo, detekt, ktlint và Android lint (tải lên artifact
`lich-van-nien-debug-apk`, `android-coverage-report`, `android-lint-report`); job `instrumented` chạy
test Compose trên emulator Android API 30 và tải báo cáo `android-instrumented-test-report`. Danh sách
kiểm tra trên thiết bị nằm ở `docs/BACKLOG.md`.

## Cấu trúc

```text
app/src/main/java/com/lichvannien/giapha/
├── core/calendar/      lõi lịch âm, can chi, tiết khí, ngày lễ, danh sách tháng
├── core/events/        lịch lặp sự kiện, lọc theo tháng
├── core/widget/        mô hình và bộ phân giải dữ liệu widget dùng chung
├── data/               mô hình, JSON store, repository, cài đặt, sao lưu sự kiện, kho nội dung & tìm kiếm
├── notification/       AlarmManager, receiver, thông báo, thanh lịch màn hình khóa
├── reminder/           nhắc giỗ của Sổ Giỗ
├── util/               giới hạn bitmap xuất ảnh, in/chia sẻ HTML
├── wallpaper/          vẽ ảnh lịch, đặt màn hình khóa, WorkManager
├── widget/             bốn biến thể widget lịch âm dùng chung dữ liệu
├── ui/                 theme VHM, components, navigation, hồ sơ cá nhân
│   ├── calendar/       lịch tháng, chi tiết ngày, lễ & giỗ trong tháng
│   ├── events/         sự kiện, biểu mẫu, sao lưu
│   ├── giatien/        sổ giỗ, gia phả, thành viên, tranh phả đồ (nhập từ Lịch Việt Offline)
│   ├── vankhan/        sớ khấn, văn khấn cổ, tài liệu hướng dẫn (nhập từ Lịch Việt Offline)
│   ├── settings/       cài đặt và quyền
│   ├── wallpaper/      ảnh lịch, mẫu, trình sửa ảnh
│   └── upstream/       vỏ nhúng bộ Văn Khấn & Gia Tiên
├── AppContainer.kt     lắp ráp repository/service
├── AppViewModel.kt     view model của bộ Văn Khấn & Gia Tiên
├── LichGiaApp.kt       Application
└── MainActivity.kt

app/src/test/            unit test JVM (lịch, sự kiện, sổ giỗ, gia phả, văn khấn, ảnh lịch, sao lưu)
```

Tính năng mới: tạo package trong `ui/<feature>`, model/repository dưới `data/`, đăng ký trong
`AppContainer` và thêm route ở `ui/AppNav.kt`.

## Quyền hệ thống

- `POST_NOTIFICATIONS`: nhắc sự kiện, ngày giỗ (Android 13+).
- `SET_WALLPAPER`: đặt ảnh màn hình khóa.
- `SCHEDULE_EXACT_ALARM`: nhắc đúng giờ khi người dùng cho phép.
- `RECEIVE_BOOT_COMPLETED`: đặt lại nhắc sau khi khởi động.

Một số hãng điện thoại chặn đặt riêng màn hình khóa. Khi đó app lưu ảnh vào `Pictures/Lịch Vạn Niên`
và thông báo để người dùng tự đặt.

## Dữ liệu

Dữ liệu nằm trong bộ nhớ riêng của app: `events.json` (sự kiện), `lv_anniversary_book_v1.json` (Sổ
Giỗ), `lv_family_genealogy_v1.json` (Gia phả) và SharedPreferences `lichviet_offline_prefs` (cài đặt,
yêu thích văn khấn). Không có tài khoản, không gửi dữ liệu qua mạng.

## Tài liệu

- `AGENTS.md`: bản đồ dự án và quy ước cho người/agent sửa mã.
- `DESIGN.md`, `design/`: hệ thống thiết kế VHM, mockup và token màu.
- `docs/`: kiến trúc, yêu cầu, `docs/BACKLOG.md` (checklist kiểm thử trên thiết bị).
- `docs/botai/`: nhật ký chất lượng, báo cáo kiểm thử, quyết định kiến trúc và các chỉ số đo.
