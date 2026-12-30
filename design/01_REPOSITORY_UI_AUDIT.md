# 01 — Repository UI Audit

**Ngày audit:** 2026-12-30  
**Nhánh:** `design/heritage-modern`  
**Phạm vi:** toàn bộ mã nguồn UI Android hiện có tại `app/src/main/java/com/lichvannien/giapha/`  
**Nguyên tắc:** chỉ ghi nhận những gì có trong mã nguồn; không suy đoán tính năng từ README.

## 1. Nguồn đã đọc

- `README.md`, `DESIGN.md`, `AGENTS.md`, `docs/REQUIREMENT.md`, `docs/architecture.md`, `docs/BACKLOG.md`
- `app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/values/strings.xml`, `colors.xml`, `themes.xml`, `values-night/themes.xml`
- `app/src/main/assets/prayers.json`
- Toàn bộ 52 file Kotlin trong `app/src/main/java/com/lichvannien/giapha/`, đặc biệt:
  - `core/calendar/`: `CalendarNames.kt`, `LunarCalendar.kt`, `HolidayCatalog.kt`, `DayInfoProvider.kt`
  - `core/events/EventSchedule.kt`, `core/family/FamilyTreeRules.kt`
  - `data/`: model, repository, JSON store, settings
  - `notification/`: scheduler, receiver, channels
  - `wallpaper/`: `WallpaperRenderer.kt`, `WallpaperService.kt`, `DailyWallpaperWorker.kt`
  - `ui/theme/`: `Color.kt`, `Type.kt`, `Theme.kt`
  - `ui/components/`: `Common.kt`, `FormComponents.kt`
  - `ui/calendar/`, `ui/family/`, `ui/events/`, `ui/prayers/`, `ui/settings/`, `ui/wallpaper/`
  - `ui/AppNav.kt`, `ui/Routes.kt`, `ui/AppViewModelFactory.kt`

## 2. Bản đồ màn hình thực tế

| Màn hình | File nguồn | Chức năng hiện có | Trạng thái | Đề xuất thiết kế |
|---|---|---|---|---|
| A01 Lịch tháng | `ui/calendar/CalendarHomeScreen.kt` | Hero hôm nay, 4 quick actions, lưới tháng, sự kiện sắp tới, ngày lễ gần, chuyển tháng, mở chi tiết ngày | Hoạt động; dùng bottom bar 4 tab + icon cài đặt trên header | Thiết kế lại theo Heritage Modern; lưới lịch là trọng tâm, thêm bottom bar 5 tab, nút chọn nhanh tháng/năm |
| A02 Chọn tháng/năm | Chưa có file riêng | Hiện chỉ có nút trước/sau và “Hôm nay” | Chưa có màn hình/hộp thoại | Đề xuất dialog `MonthYearPicker` bằng giấy cổ, năm + lưới 12 tháng |
| A03 Chi tiết ngày | `ui/calendar/DayDetailScreen.kt` | Hero ngày, ngày lễ, 6 giờ hoàng đạo, sự kiện trong ngày, gợi ý văn khấn, ngày trước/sau | Hoạt động | Header đỏ son, các Heritage Card, giữ nguyên dữ liệu; không bịa “việc nên làm/kiêng” vì model chưa có |
| A04 Chi tiết ngày lễ | Chưa có file riêng | Ngày lễ chỉ hiện trong card ở A01/A03 | Chưa có màn hình chi tiết | Đề xuất bottom sheet/trang chi tiết chỉ hiển thị dữ liệu `Holiday(name, note, isMajor)` hiện có |
| B01 Tổng quan gia phả | Chưa có file riêng | Chưa có; vào tab Gia phả là mở thẳng cây | Chưa có | Đề xuất chế độ “Tổng quan” đầu tab Gia phả: huy hiệu dòng họ, số thành viên, số thế hệ, CTA xem cây/danh sách |
| B02 Cây gia phả | `ui/family/FamilyTreeScreen.kt`, `FamilyTreeLayout.kt` | Tìm kiếm, chuyển Cây/Danh sách, cây cuộn ngang/dọc, thẻ thành viên, empty state | Hoạt động; chưa có zoom, chưa có chọn nhánh, chưa có màn hình tổng quan | Thiết kế cây trên giấy dó, đường nối nâu, thẻ có avatar chữ cái, thêm zoom/fit, giữ thao tác cuộn hiện có |
| B03 Danh sách thành viên | `ui/family/FamilyTreeScreen.kt` (mode `LIST`) | Tìm theo họ tên/quê quán, sắp xếp, mở chi tiết | Hoạt động trong cùng màn hình; chưa tách route | Thiết kế như danh bạ gia đình cổ điển; giữ chuyển chế độ bằng segmented chip |
| B04 Chi tiết thành viên | `ui/family/MemberDetailScreen.kt` | Hero, thông tin, tuổi/hưởng thọ, quan hệ cha/mẹ/vợ-chồng/con | Hoạt động; model chỉ có avatar chữ cái, không có ảnh/danh xưng/tiểu sử riêng | Thiết kế trang trọng; dùng `notes` cho phần ghi chú; không bịa ảnh chân dung hay đời thứ |
| B05 Thêm thành viên | `ui/family/MemberEditorScreen.kt` | Form tên, giới tính, sinh/mất, quê, ghi chú, cha/mẹ/vợ-chồng, kiểm tra vòng lặp, xóa | Hoạt động | Nhóm form giấy cổ, nút lưu đỏ son, nút hủy outline, validation rõ |
| B06 Sửa thành viên | `ui/family/MemberEditorScreen.kt` | Cùng form B05, nút xóa | Hoạt động | Cùng design B05; tiêu đề “Sửa thành viên”, có nút xóa và xác nhận Heritage Dialog |
| C01 Danh sách sự kiện | `ui/events/EventsScreen.kt` | Lọc Sắp tới/Tất cả/Ngày giỗ, danh sách thẻ, bật/tắt, FAB thêm | Hoạt động; bộ lọc chưa có “Đã qua”, “Âm lịch”, “Dương lịch” | Header đỏ son/navy, chip lọc mở rộng, thẻ sự kiện có ngày nổi bật và trạng thái |
| C02 Chi tiết sự kiện | Chưa có file riêng | Danh sách mở thẳng form sửa | Chưa có | Đề xuất trang chi tiết chỉ đọc + nút sửa/xóa; không bịa trường “giờ diễn ra” vì model chỉ có giờ nhắc |
| C03 Thêm sự kiện | `ui/events/EventEditorScreen.kt` | Tên, loại, âm/dương, ngày, lặp năm, nhắc trước n ngày, giờ nhắc, bật/tắt, ghi chú | Hoạt động | Form theo nhóm Heritage Card, nút lưu cố định, tránh bàn phím che |
| C04 Sửa sự kiện | `ui/events/EventEditorScreen.kt` | Cùng form C03, xóa có xác nhận | Hoạt động | Tái sử dụng C03; phân biệt rõ thêm/sửa |
| D01 Thư viện văn khấn | `ui/prayers/PrayerListScreen.kt` | Tìm kiếm, chip danh mục theo `occasion`, danh sách bài, loading/error/empty | Hoạt động; dữ liệu có 6 danh mục thực tế (Gia tiên, Ngày Rằm, Tết, Bếp, Thần Tài, Đền chùa) | Phong cách thư viện sách cổ; chỉ hiển thị danh mục có dữ liệu; thêm tìm kiếm không dấu nếu triển khai sau |
| D02 Tìm kiếm văn khấn | Nằm trong `PrayerListScreen.kt` | Ô tìm kiếm lọc title/occasion/summary, empty state | Hoạt động inline | Tách trạng thái tìm kiếm thành mockup riêng; giữ dữ liệu gốc không đổi |
| D03 Chi tiết văn khấn | `ui/prayers/PrayerDetailScreen.kt` | Tiêu đề, danh mục, nội dung chọn được, ghi chú, sao chép, chia sẻ | Hoạt động; chưa có tăng/giảm cỡ chữ, chưa có yêu thích | Ưu tiên khả năng đọc: nền giấy sáng, thêm nút cỡ chữ A-/A+ (đề xuất), giữ nguyên nội dung gốc |
| E01 Xem trước ảnh lịch | `ui/wallpaper/WallpaperScreen.kt`, `wallpaper/WallpaperRenderer.kt` | Xem trước bitmap 1080×2400, đặt màn hình khóa, lưu ảnh | Hoạt động; chỉ có một phong cách ảnh | Tách màn hình xem trước theo tỷ lệ điện thoại, giữ vùng an toàn cho đồng hồ khóa |
| E02 Chọn mẫu ảnh lịch | Chưa có | Renderer chỉ vẽ một style cố định | Chưa có | Đề xuất 4 mẫu: Giấy dó cổ điển, Hoàng gia Việt, Đông Sơn, Tối giản cổ điển; chỉ triển khai khi renderer hỗ trợ |
| E03 Quản lý ảnh lịch | `ui/wallpaper/WallpaperScreen.kt` | Xem trước, lưu, đặt khóa, thông báo kết quả | Hoạt động; chưa hiển thị lần cập nhật gần nhất/trạng thái WorkManager | Gộp thành màn hình quản lý với trạng thái xử lý và lần cập nhật (cần bổ sung đọc prefs `daily_wallpaper`) |
| E04 Cài đặt tự động thay ảnh | `ui/settings/SettingsScreen.kt`, `ui/wallpaper/WallpaperScreen.kt` | Bật/tắt tự động, lên lịch WorkManager, chạy ngay | Hoạt động; chưa có trạng thái WorkManager riêng | Đề xuất khối riêng trong Cài đặt/Ảnh lịch; hiển thị đúng trạng thái, không báo thành công giả |
| F01 Cài đặt chính | `ui/settings/SettingsScreen.kt` | Giao diện, tự đổi ảnh, thông báo, báo thức chính xác, giới thiệu | Hoạt động | Header navy, nhóm cài đặt dạng Heritage Card, phân mục rõ |
| F02 Cài đặt giao diện | Nằm trong `SettingsScreen.kt` | Chọn Theo máy/Sáng/Tối | Hoạt động inline | Đề xuất màn hình con hoặc section có preview sáng/tối; không đảo màu máy móc |
| F03 Thông báo & quyền | Nằm trong `SettingsScreen.kt` | Quyền thông báo, quyền báo thức chính xác, mở cài đặt hệ thống | Hoạt động inline | Tách màn hình con nếu được duyệt; hiển thị đúng 4 trạng thái quyền |

## 3. Thành phần UI hiện có

### 3.1 Theme
- `ui/theme/Color.kt`: bảng màu hiện tại RicePaper `#F7F2E8`, Paper `#FFFDF8`, Ink `#1C2A24`, Jade `#2F6B55`, Gold `#8E611F`, Terracotta `#B4553C`, Line `#DED6C6`, Parchment `#F0E9DC`; dark: Night `#101713`, NightSurface `#1A241E`, NightJade `#8FC9AC`...
- `ui/theme/Type.kt`: `Typography` dùng `FontFamily.Serif` cho display/headline và `SansSerif` cho body/label.
- `ui/theme/Theme.kt`: `LichGiaTheme(themeMode)`, Material 3 light/dark, shapes 10/14/20/26/32dp, cập nhật icon status/navigation bar.

### 3.2 Components dùng chung
- `Common.kt`: `LichTopBar`, `SectionCard`, `SectionTitle`, `Pill`, `EmptyState`, `LoadingState`, `ErrorState`, `ScreenWidth`, `MemberAvatar`, `InfoRow`.
- `FormComponents.kt`: `DateField`, `TimeField`, `ChoiceChipRow`, `FormLabel`, `FormError`.
- `FamilyTreeLayout.kt`: tính toán vị trí cây, đường nối, bố cục theo đơn vị gia đình.
- `WallpaperRenderer.kt`: vẽ ảnh 1080×2400 bằng Canvas: nền giấy, nhãn, ngày dương lớn, âm lịch, can chi, tiết khí, ngày lễ, giờ hoàng đạo, sự kiện, lời nhắn, footer.

### 3.3 Thành phần không đồng nhất / khoảng trống
- Bottom navigation hiện có 4 tab (Lịch, Gia phả, Sự kiện, Văn khấn); yêu cầu thiết kế là 5 tab có Cài đặt.
- Header hiện dùng chung `LichTopBar` nền trong suốt; chưa có biến thể Navy/Red theo ngữ cảnh.
- Không có texture giấy; nền là màu phẳng.
- Chưa có component `HeritageButton`, `HeritageDialog`, `HeritageSeal`, `HeritageDivider`, `HeritageOrnament`, `HeritageTextField`, `HeritageLoadingState`.
- `EmptyState` dùng icon Material mặc định, chưa có minh họa line art truyền thống.
- `FamilyTreeScreen` chưa có zoom/fit; `FamilyTreeLayout` hiện cuộn ngang/dọc.
- `SettingsScreen` gộp nhiều nhóm; chưa tách F02/F03.
- Không có màn hình A02, A04, B01, C02, E02.
- Dữ liệu chưa hỗ trợ: ảnh chân dung, danh xưng, đời thứ, ngày âm của thành viên, giờ diễn ra sự kiện, giờ hắc đạo, việc nên làm/kiêng, yêu thích văn khấn, sao lưu/khôi phục, chính sách riêng tư dạng màn hình.
- `WallpaperScreen` chưa hiển thị lần cập nhật gần nhất; `DailyWallpaperWorker` có lưu `last_date` trong SharedPreferences `daily_wallpaper`.
- Không có trạng thái WorkManager được đọc trong UI.

## 4. Luồng điều hướng hiện tại

```
MainActivity
└─ LichGiaApp + AppContainer
   └─ AppNavHost
      ├─ calendar (bottom tab) ──► day/{date}
      │                         ├─► settings
      │                         ├─► wallpaper
      │                         ├─► events (tab)
      │                         ├─► prayers (tab)
      │                         └─► event/edit?date=
      ├─ family (bottom tab) ──► member/{id} ──► member/edit/{id}
      │                         └─► member/edit/new
      ├─ events (bottom tab) ──► event/edit?eventId=
      ├─ prayers (bottom tab) ─► prayer/{id}
      ├─ settings ─────────────► wallpaper
      └─ wallpaper
```

- Bottom bar chỉ hiện ở 4 route chính: `calendar`, `family`, `events`, `prayers`.
- Settings hiện vào từ icon bánh răng trên header Lịch.
- Các màn hình con dùng `Scaffold` riêng, `LichTopBar` có nút quay lại.
- Không có deep link; notification mở app ở tab Sự kiện hoặc màn hình Ảnh lịch.

## 5. Kết luận audit

- **11 màn hình/route đang tồn tại** (trong đó B03 là mode trong `FamilyTreeScreen`, D02 là trạng thái inline).
- **8 màn hình/bề mặt được yêu cầu nhưng chưa có hoặc chỉ ở dạng inline**: A02, A04, B01, C02, E02, E04 (riêng), F02 (riêng), F03 (riêng).
- **Không có thay đổi logic nghiệp vụ nào trong phạm vi thiết kế này.**
- Các đặc tả trong `design/` giữ nguyên dữ liệu và hành vi hiện có; chỗ nào cần thêm dữ liệu/hành vi đều được ghi rõ là **đề xuất triển khai sau**.
