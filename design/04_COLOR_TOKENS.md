# 04 — Color Tokens

## 1. Token gốc (brand primitives)

### Nhóm nền
| Token | HEX | Công dụng |
|---|---|---|
| HeritagePaper | `#E8D5AE` | Nền giấy cổ chủ đạo toàn ứng dụng |
| RicePaper | `#F3E7CA` | Nền thẻ nội dung, mặt danh sách |
| AntiquePaper | `#D3B887` | Viền trang trí, đường viền cổ, họa tiết |
| LightPaper | `#F8F0DC` | Bề mặt sáng nhất, nền văn khấn, chữ trên nền tối |
| PaperShadow | `#B99D70` | Bóng mềm, vignette giấy |

### Nhóm nhận diện
| Token | HEX | Công dụng |
|---|---|---|
| CinnabarRed | `#A52624` | Hành động chính, tab chọn, ngày chọn, dấu son |
| DeepRed | `#801D1C` | Trạng thái pressed, header đỏ trầm, nền chip chọn |
| NavyBlue | `#172D49` | Header quản lý, nút phụ, liên kết, icon |
| DeepNavy | `#102239` | Chữ chính trên giấy, nền tối của header |
| InkBrown | `#76502F` | Mực nâu cổ, đường nối gia phả, chữ phụ đậm |

### Nhóm chức năng
| Token | HEX | Công dụng |
|---|---|---|
| Success | `#426B45` | Đã cấp quyền, đã lưu, thành công |
| Warning | `#A66A25` | Chưa cấp quyền, cảnh báo, cần chú ý |
| Error | `#A52624` | Lỗi biểu mẫu, xóa, thất bại |
| MutedText | `#806D53` | Chữ phụ, caption, meta |
| Divider | `#BDA77D` | Đường phân cách, viền thẻ |

## 2. Semantic tokens — Light

| Semantic token | Giá trị | Ghi chú |
|---|---|---|
| `background` | `#E8D5AE` | HeritagePaper + texture |
| `onBackground` | `#102239` | DeepNavy |
| `surface` | `#F3E7CA` | RicePaper |
| `onSurface` | `#102239` | DeepNavy |
| `surfaceVariant` | `#F8F0DC` | LightPaper, ô nhập, thẻ nổi |
| `onSurfaceVariant` | `#806D53` | MutedText cho meta/caption |
| `surfaceContainer` | `#F3E7CA` | Card, bottom bar |
| `surfaceContainerHigh` | `#F8F0DC` | Dialog, sheet |
| `primary` | `#A52624` | CinnabarRed |
| `onPrimary` | `#F8F0DC` | LightPaper |
| `primaryContainer` | `#A52624` với alpha 12% | Chip/nhãn nhẹ |
| `onPrimaryContainer` | `#801D1C` | DeepRed |
| `secondary` | `#172D49` | NavyBlue |
| `onSecondary` | `#F8F0DC` | LightPaper |
| `secondaryContainer` | `#172D49` với alpha 12% | Nền chip navy |
| `onSecondaryContainer` | `#102239` | DeepNavy |
| `tertiary` | `#76502F` | InkBrown |
| `onTertiary` | `#F8F0DC` | LightPaper |
| `tertiaryContainer` | `#D3B887` với alpha 35% | Nền vàng cổ |
| `onTertiaryContainer` | `#3E2A10` | Nâu đậm |
| `outline` | `#BDA77D` | Divider |
| `outlineVariant` | `#D3B887` với alpha 55% | Viền mảnh |
| `error` | `#A52624` | Error |
| `onError` | `#F8F0DC` | LightPaper |
| `errorContainer` | `#A52624` alpha 10% | Nền lỗi nhẹ |
| `onErrorContainer` | `#801D1C` | DeepRed |
| `scrim` | `#102239` alpha 45% | Nền dialog |

## 3. Semantic tokens — Dark

| Thành phần | HEX / giá trị | Ghi chú |
|---|---|---|
| Background | `#171A1D` | Không dùng đen tuyệt đối |
| Surface | `#22272B` | Card, bottom bar |
| PaperDark | `#35312A` | Card nhấn, ô nhập, dialog |
| Cinnabar | `#D36A5D` | Đỏ son dịu, dễ đọc trên nền tối |
| DeepCinnabar | `#B8564B` | Pressed |
| NavyAccent | `#7892B2` | Icon, liên kết, nút phụ |
| PrimaryText | `#F0E6D4` | Chữ chính |
| SecondaryText | `#C0B39D` | Chữ phụ |
| SuccessDark | `#7FA982` | Thành công |
| WarningDark | `#D6A35C` | Cảnh báo |
| ErrorDark | `#E58A7E` | Lỗi |
| DividerDark | `#4A4239` | Đường phân cách |
| OutlineDark | `#6E6254` | Viền thẻ |
| PaperTextureDark | `#35312A` alpha texture | Rất nhẹ, không giảm tương phản |

### Ánh xạ Material 3 Dark
```kotlin
darkColorScheme(
    primary = Color(0xFFD36A5D),
    onPrimary = Color(0xFF171A1D),
    primaryContainer = Color(0xFF5A2A24),
    onPrimaryContainer = Color(0xFFFBD9D2),
    secondary = Color(0xFF7892B2),
    onSecondary = Color(0xFF101820),
    secondaryContainer = Color(0xFF26384D),
    onSecondaryContainer = Color(0xFFD6E3F5),
    tertiary = Color(0xFFC9A77A),
    onTertiary = Color(0xFF2A1C0C),
    background = Color(0xFF171A1D),
    onBackground = Color(0xFFF0E6D4),
    surface = Color(0xFF22272B),
    onSurface = Color(0xFFF0E6D4),
    surfaceVariant = Color(0xFF35312A),
    onSurfaceVariant = Color(0xFFC0B39D),
    outline = Color(0xFF6E6254),
    outlineVariant = Color(0xFF4A4239),
    error = Color(0xFFE58A7E),
    onError = Color(0xFF2A0E0B),
    errorContainer = Color(0xFF5C231D),
    onErrorContainer = Color(0xFFFFDAD4),
)
```

## 4. Quy tắc sử dụng màu

### 4.1 Tỷ lệ diện tích
- 55% HeritagePaper (nền).
- 20% RicePaper/LightPaper (thẻ, ô nhập).
- 12% NavyBlue/DeepNavy (header quản lý, chữ, nút phụ).
- 9% CinnabarRed/DeepRed (CTA, ngày chọn, tab chọn, dấu triện).
- 4% màu phụ (vàng cổ, nâu mực, xanh rêu, xanh dương nhạt).

### 4.2 Cặp màu bắt buộc
| Nền | Chữ / icon | Ngữ cảnh |
|---|---|---|
| HeritagePaper | DeepNavy | Nội dung chính |
| RicePaper | DeepNavy | Thẻ nội dung |
| RicePaper | InkBrown | Chữ phụ đậm, mô tả |
| RicePaper | MutedText | Caption, meta ngắn |
| LightPaper | DeepNavy | Ô nhập, văn khấn |
| NavyBlue | LightPaper | Header navy, nút phụ |
| CinnabarRed | LightPaper | Nút chính, header đỏ |
| DeepRed | LightPaper | Nút chính pressed |
| Success (nền nhạt) | Success | Đã cấp quyền |
| Warning (nền nhạt) | Warning | Chưa cấp quyền |
| Error (nền nhạt) | Error | Lỗi |

### 4.3 Lưu ý tương phản
- `DeepNavy #102239` trên `RicePaper #F3E7CA` và `HeritagePaper #E8D5AE` đạt tương phản cao (>10:1).
- `CinnabarRed #A52624` trên `RicePaper/LightPaper` đạt ~5–6:1; dùng cho chữ 12sp trở lên và icon.
- `MutedText #806D53` trên `RicePaper #F3E7CA` khoảng 4.0:1: dùng cho caption/meta 11–12sp, **không dùng cho đoạn văn dài**. Với mô tả quan trọng dùng `InkBrown #76502F` (~5.8:1).
- Dark mode: `PrimaryText #F0E6D4` trên `#22272B` và `#35312A` đạt >10:1; `SecondaryText #C0B39D` trên `#22272B` >7:1.
- `Cinnabar #D36A5D` trên `#22272B` khoảng 4.3:1: dùng cho nhãn lớn/nút; văn bản lỗi nhỏ dùng `ErrorDark #E58A7E`.
- Không dùng màu là phương tiện duy nhất truyền đạt trạng thái; luôn kèm nhãn/icon.

## 5. Token cho component

| Component token | Light | Dark |
|---|---|---|
| `topBar.navy.background` | `#172D49` → `#102239` | `#102239` |
| `topBar.red.background` | `#A52624` | `#7C2E2B` |
| `topBar.content` | `#F8F0DC` | `#F0E6D4` |
| `topBar.border` | `#D3B887` | `#6E6254` |
| `card.background` | `#F3E7CA` | `#22272B` |
| `card.framed.background` | `#F8F0DC` | `#35312A` |
| `card.border` | `#BDA77D` | `#4A4239` |
| `button.primary.background` | `#A52624` | `#D36A5D` |
| `button.primary.content` | `#F8F0DC` | `#171A1D` |
| `button.primary.pressed` | `#801D1C` | `#B8564B` |
| `button.secondary.background` | `#172D49` | `#7892B2` |
| `button.secondary.content` | `#F8F0DC` | `#101820` |
| `button.outline.border` | `#76502F` | `#6E6254` |
| `button.outline.content` | `#172D49` | `#F0E6D4` |
| `chip.selected.background` | `#A52624` | `#D36A5D` |
| `chip.selected.content` | `#F8F0DC` | `#171A1D` |
| `chip.default.background` | `#F8F0DC` | `#35312A` |
| `nav.background` | `#F8F0DC` | `#22272B` |
| `nav.active` | `#A52624` | `#D36A5D` |
| `nav.inactive` | `#172D49` | `#C0B39D` |
| `field.background` | `#F8F0DC` | `#35312A` |
| `field.border` | `#76502F` | `#6E6254` |
| `field.focus` | `#A52624` | `#D36A5D` |
| `divider` | `#BDA77D` | `#4A4239` |

## 6. Compose Color.kt đề xuất

```kotlin
val HeritagePaper = Color(0xFFE8D5AE)
val RicePaper = Color(0xFFF3E7CA)
val AntiquePaper = Color(0xFFD3B887)
val LightPaper = Color(0xFFF8F0DC)
val PaperShadow = Color(0xFFB99D70)
val CinnabarRed = Color(0xFFA52624)
val DeepRed = Color(0xFF801D1C)
val NavyBlue = Color(0xFF172D49)
val DeepNavy = Color(0xFF102239)
val InkBrown = Color(0xFF76502F)
val Success = Color(0xFF426B45)
val Warning = Color(0xFFA66A25)
val MutedText = Color(0xFF806D53)
val Divider = Color(0xFFBDA77D)
```

Không viết lại `Color(0x...)` trong màn hình; dùng `MaterialTheme.colorScheme.*` hoặc token component.
