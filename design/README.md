# Lịch Vạn Niên & Gia Phả Việt — Design Handoff

Bộ hồ sơ thiết kế **Vietnamese Heritage Modern** cho ứng dụng Android `com.lichvannien.giapha`.

## Mở nhanh

- **Design Showcase:** [`showcase.html`](showcase.html) — so sánh toàn bộ 26 màn hình, màu, typography, asset và tài liệu. Cần mở qua host tĩnh/preview (raw GitHub trả HTML dạng văn bản); ảnh và texture dùng đường dẫn tương đối, font tải từ Google Fonts.
- **Tổng quan tất cả màn hình:** [`previews/all-screens-overview.svg`](previews/all-screens-overview.svg)
- **Bốn màn hình tiêu biểu:** [`previews/heritage-overview.svg`](previews/heritage-overview.svg)
- **Bộ sưu tập ảnh lịch:** [`previews/wallpaper-collection.svg`](previews/wallpaper-collection.svg)
- **Dark mode board:** [`previews/dark-mode-board.svg`](previews/dark-mode-board.svg)

## 12 tài liệu bắt buộc

1. [01_REPOSITORY_UI_AUDIT.md](01_REPOSITORY_UI_AUDIT.md)
2. [02_BRAND_IDENTITY.md](02_BRAND_IDENTITY.md)
3. [03_MEGA_DESIGN_SYSTEM.md](03_MEGA_DESIGN_SYSTEM.md)
4. [04_COLOR_TOKENS.md](04_COLOR_TOKENS.md)
5. [05_TYPOGRAPHY_SYSTEM.md](05_TYPOGRAPHY_SYSTEM.md)
6. [06_COMPONENT_LIBRARY.md](06_COMPONENT_LIBRARY.md)
7. [07_SCREEN_SPECIFICATIONS.md](07_SCREEN_SPECIFICATIONS.md)
8. [08_NAVIGATION_FLOW.md](08_NAVIGATION_FLOW.md)
9. [09_INTERACTION_STATES.md](09_INTERACTION_STATES.md)
10. [10_ANDROID_RESPONSIVE_GUIDELINES.md](10_ANDROID_RESPONSIVE_GUIDELINES.md)
11. [11_WALLPAPER_DESIGN_SPEC.md](11_WALLPAPER_DESIGN_SPEC.md)
12. [12_DESIGN_QA_CHECKLIST.md](12_DESIGN_QA_CHECKLIST.md)

## Mockups

- `mockups/calendar/` — 5 màn hình/trạng thái (A01, A02, A03, A04, dark A01).
- `mockups/family/` — 7 màn hình (B01–B07).
- `mockups/events/` — 4 màn hình (C01–C04).
- `mockups/prayers/` — 3 màn hình (D01–D03).
- `mockups/wallpaper/` — 4 màn hình (E01–E04).
- `mockups/settings/` — 3 màn hình (F01–F03).
- Tổng: **26 mockup SVG** kích thước phone 393×852.

## Assets

- `assets/logo/`: logo chính, logo biểu tượng.
- `assets/paper/`: 3 texture SVG gốc và 3 bản `.webp` 1080×1920 đã xuất; script `scripts/export_paper_webp.sh` cùng workflow `.github/workflows/design-assets.yml` xuất lại `.webp` khi SVG thay đổi.
- `assets/ornaments/`: trống đồng, hoa sen, mây cổ, viền cổ, dấu triện, đình làng, divider.
- `assets/illustrations/`: minh họa đình làng – tre cho empty state.
- `assets/icons/`: 5 icon nét mảnh cùng bộ.
- `assets/wallpaper/`: 4 mẫu ảnh lịch 1080×1920.
- `assets/typography/`: ghi chú font và giấy phép.

## Trạng thái

- Đây là **design handoff**, chưa thay đổi code Compose trong `app/`.
- Không thay đổi thuật toán lịch, dữ liệu, repository, WorkManager, thông báo hay cơ chế đặt màn hình khóa.
- Các màn hình A02, A04, B01, C02, E02, E04, F02, F03 đã được dựng trong ứng dụng Compose (dialog chọn tháng/năm, dialog chi tiết ngày lễ, tổng quan gia phả, chi tiết sự kiện, chọn mẫu ảnh lịch với 4 mẫu renderer thật, cài đặt tự động thay ảnh, cài đặt giao diện, thông báo & quyền).
- Nhánh làm việc: `design/heritage-modern`.
- QA vector: đã mở và kiểm tra toàn bộ 26 mockup, 4 preview, 4 ảnh nền lịch, 3 texture WebP và showcase trên trình duyệt; các lỗi tràn chữ/chồng lớp/mối ghép nền đã được sửa (xem `12_DESIGN_QA_CHECKLIST.md`, mục 7). QA trên thiết bị/emulator sẽ làm sau khi dựng Compose.
