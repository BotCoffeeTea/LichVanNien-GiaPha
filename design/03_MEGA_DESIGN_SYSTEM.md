# 03 — Mega Design System

## 1. Mục tiêu hệ thống

Một ngôn ngữ thiết kế duy nhất cho **Lịch Vạn Niên & Gia Phả Việt**: giấy cổ Việt Nam, đỏ son, xanh navy, serif Việt hóa và họa tiết truyền thống, nhưng vẫn là một ứng dụng Android Material 3 dễ đọc, dễ chạm và dễ mở rộng.

**Khẩu hiệu thiết kế:** *Gìn giữ truyền thống – Kết nối các thế hệ.*  
**Tên hệ thống:** `Vietnamese Heritage Modern` (VHM).

## 2. Quan hệ với Material 3

| Material 3 | Vai trò trong VHM |
|---|---|
| ColorScheme | Ánh xạ token VHM vào `primary`, `secondary`, `surface`, `outline`… để component M3 hoạt động đúng |
| Typography | Thay toàn bộ bằng thang chữ VHM; không dùng mặc định Roboto cho tiêu đề |
| Shapes | Bo góc 12–26dp; thẻ lớn dùng 20–24dp, nút 12–14dp, chip tròn |
| Scaffold / NavigationBar | Giữ hành vi chuẩn Android; thay màu, viền, icon và bố cục theo VHM |
| State layers | Giữ ripple/disabled của M3 nhưng giới hạn trong bảng màu VHM |
| Motion | Rút gọn: chuyển màn hình mặc định, không hiệu ứng trang trí thừa |

Không dùng dynamic color (Material You) làm phá bảng màu thương hiệu; nếu cần, chỉ cho phép ở mức rất nhẹ và vẫn giữ nền giấy + đỏ son + navy.

## 3. Kiến trúc token

```
Brand primitives
  HeritagePaper, RicePaper, CinnabarRed, NavyBlue, ...
        │
        ▼
Semantic tokens (light / dark)
  background, surface, surfaceVariant, primary, onPrimary,
  secondary, onSecondary, textPrimary, textSecondary,
  divider, success, warning, error, ...
        │
        ▼
Component tokens
  topBar.navy, card.padding, button.primary.height,
  nav.active, chip.selected, input.border, ...
        │
        ▼
Compose components
  HeritageTopBar, HeritageCard, HeritageButton, ...
```

Nguyên tắc: màn hình chỉ dùng **semantic token** hoặc **component token**, không viết mã màu hex trực tiếp trong composable.

## 4. Cấu trúc file đề xuất

```
ui/theme/
  Color.kt        # token màu + ColorScheme light/dark
  Type.kt         # Typography + TextStyle VHM
  Shape.kt        # Shapes + bo góc component
  Spacing.kt      # thang khoảng cách 4/8dp
  Theme.kt        # LichGiaTheme, mapping M3
  Typography.kt   # alias/tài liệu thang chữ (hoặc gộp vào Type.kt)

ui/components/
  HeritageBackground.kt
  HeritageCard.kt
  HeritageTopBar.kt
  HeritageBottomBar.kt
  HeritageButton.kt
  HeritageOutlinedButton.kt
  HeritageChip.kt
  HeritageDivider.kt
  HeritageEmptyState.kt
  HeritageLoadingState.kt
  HeritageErrorState.kt
  HeritageTextField.kt
  HeritageDialog.kt
  HeritageSeal.kt
  HeritageOrnament.kt
  HeritageMemberAvatar.kt
  HeritageSectionTitle.kt
```

Các file hiện có `Common.kt`, `FormComponents.kt` có thể giữ làm nơi tổng hợp ban đầu; khi triển khai nên tách theo tên component để dễ tìm và tránh file phình to.

## 5. Ánh xạ component hiện có → VHM

| Hiện có | VHM | Hành động |
|---|---|---|
| `LichTopBar` | `HeritageTopBar` với `variant = Paper / Navy / Red` | Mở rộng, giữ chữ ký tương thích |
| `SectionCard` | `HeritageCard` | Thay nền, viền, shadow, thêm biến thể `Framed` |
| `SectionTitle` | `HeritageSectionTitle` | Dùng font serif 19sp, màu navy |
| `Pill` | `HeritageChip` | Bổ sung selected/tonal/outline |
| `EmptyState` | `HeritageEmptyState` | Thêm minh họa line art và CTA |
| `LoadingState` | `HeritageLoadingState` | Vòng xoay mảnh màu đỏ son/navy, nhãn rõ |
| `ErrorState` | `HeritageErrorState` | Thêm nút thử lại và hướng xử lý |
| `MemberAvatar` | `HeritageMemberAvatar` | Thêm khung tròn cổ, viền giấy, trạng thái đã mất nhẹ nhàng |
| `InfoRow` | giữ / đổi tên `HeritageInfoRow` | Tăng khoảng cách nhãn – giá trị, hỗ trợ multiline |
| `DateField` | `HeritageDateField` | Nền giấy sáng, icon lịch, lỗi inline |
| `TimeField` | `HeritageTimeField` | Nền giấy sáng, icon đồng hồ |
| `ChoiceChipRow` | `HeritageChipRow` | Chip có viền, selected đỏ son |
| `FormLabel` | `HeritageFieldLabel` | 11sp, uppercase nhẹ hoặc 13sp đậm |
| `FormError` | `HeritageFieldError` | Màu lỗi, icon nhỏ, hỗ trợ screen reader |

## 6. Quy tắc bố cục

- Chiều rộng cơ sở: **360dp**; kiểm tra thêm 393dp, 411dp, 600dp+.
- Lề nội dung: **16dp** hai bên; trên màn hình ≥600dp, nội dung giới hạn **720dp** căn giữa.
- Khoảng cách dọc: 8 / 10 / 12 / 14 / 16 / 20 / 24dp; giữa các nhóm lớn 16–20dp.
- Card padding: 14–16dp; card radius: 16–18dp; nút radius: 12–14dp.
- Header cao 104dp (gồm status bar) cho màn hình có tiêu đề lớn; top bar phụ 56dp.
- Bottom navigation cao 72dp + inset hệ thống; mỗi tab vùng chạm ≥48dp.
- Không đặt CTA cố định dưới đáy mà không có `imePadding()`/`navigationBarsPadding()`.

## 7. Quy tắc màu và chất liệu

- Nền mọi màn hình: `HeritagePaper` + texture giấy cổ rất nhẹ.
- Thẻ: `RicePaper` hoặc `LightPaper`, viền `AntiquePaper`/`Divider`.
- Header quản lý: Navy; header nghi lễ/chi tiết ngày/sự kiện: Red; có thể dùng Paper header cho thư viện văn khấn.
- Đỏ son chỉ dùng cho: hành động chính, tab đang chọn, ngày đang chọn, dấu triện, ngày lễ, nhấn mạnh quan trọng. Không dùng đỏ son làm nền diện rộng.
- Không gradient nhiều màu; chỉ chấp nhận gradient rất nhẹ trên header navy/red hoặc vignette giấy.
- Shadow: 1 lớp mềm, alpha thấp; ưu tiên viền giấy mảnh thay vì bóng đổ.

## 8. Quy tắc trạng thái

Mọi màn hình phải có:
1. **Bình thường** (có dữ liệu).
2. **Rỗng** (chưa có dữ liệu) với thông điệp và CTA nếu có thể.
3. **Đang tải** (chỉ báo nhẹ, không skeleton phức tạp).
4. **Lỗi** (nội dung dễ hiểu, nút thử lại nếu có).
5. **Xác nhận** trước hành động xóa/ghi đè.
6. **Quyền hệ thống**: chưa yêu cầu / đã từ chối / đã cấp / bị hạn chế.

Chi tiết: `09_INTERACTION_STATES.md`.

## 9. Quy tắc icon

- Một bộ icon duy nhất: Material Symbols Outlined hoặc bộ icon VHM trong `design/assets/icons/`.
- Nét 1.6–1.8px trên viewBox 24; không trộn icon đặc và icon nét trong cùng cấp bậc.
- Không dùng emoji làm icon.
- Icon chỉ trang trí: `contentDescription = null`.
- Icon là nút: `contentDescription` rõ ràng, vùng chạm tối thiểu 48dp.
- Tab đang chọn dùng đỏ son + nhãn đậm; tab chưa chọn dùng navy/nâu.

## 10. Quy tắc mở rộng tính năng

Khi thêm màn hình/tính năng mới:
1. Xác định màn hình sở hữu (owner) và job người dùng; tránh tạo màn hình trùng.
2. Chọn một trong ba header: Navy, Red, Paper.
3. Dùng `HeritageCard` làm khối nội dung chính, `HeritageButton` cho hành động.
4. Khai báo trạng thái rỗng/loading/error/confirm nếu có.
5. Dùng token trong `04_COLOR_TOKENS.md` và thang chữ trong `05_TYPOGRAPHY_SYSTEM.md`.
6. Viết đặc tả vào `07_SCREEN_SPECIFICATIONS.md` và mockup vào `mockups/<nhóm>/`.
7. Không sửa lõi lịch, repository, WorkManager hoặc notification nếu không cần thiết.
8. Chạy checklist `12_DESIGN_QA_CHECKLIST.md` trước khi bàn giao.

## 11. Nguyên tắc bảo vệ kiến trúc

Thiết kế này **không** thay đổi:
- `core/calendar` (thuật toán âm lịch, Can Chi, tiết khí, ngày lễ).
- `data/` (model, JSON store, repository).
- `notification/` (AlarmManager, receiver, kênh thông báo).
- `wallpaper/` (WorkManager, WallpaperManager, MediaStore).
- `applicationId` và cấu trúc package hiện tại.

Khi triển khai UI, mọi thay đổi hành vi phải giữ tương thích dữ liệu cũ và có kiểm thử.
