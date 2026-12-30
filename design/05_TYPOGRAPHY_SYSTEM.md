# 05 — Typography System

## 1. Lựa chọn font

| Vai trò | Font | Giấy phép | Fallback |
|---|---|---|---|
| Display / Heading | **Noto Serif** | SIL Open Font License 1.1 | `FontFamily.Serif`, Georgia, Times New Roman |
| Body / Interface | **Be Vietnam Pro** | SIL Open Font License 1.1 | `FontFamily.SansSerif`, Noto Sans, Roboto |

Lý do:
- Noto Serif có đầy đủ dấu tiếng Việt và cho cảm giác trang trọng, gần với sách cổ.
- Be Vietnam Pro được thiết kế cho tiếng Việt, nét rõ ở cỡ nhỏ, phù hợp biểu mẫu và điều hướng.
- Không dùng font thư pháp cho nội dung thường; nếu cần chi tiết thư pháp, dùng asset SVG.

Giai đoạn triển khai khuyến nghị: đóng gói font static vào `app/src/main/res/font/`. Trong lúc chưa có file font, dùng `FontFamily.Serif` / `FontFamily.SansSerif` của Android (hỗ trợ tiếng Việt).

## 2. Thang chữ

| Token | Cỡ | Line height | Weight | Font | Dùng cho |
|---|---|---|---|---|---|
| `heroDate` | 64–72sp | 1.0–1.05 | 700 | Noto Serif | Số ngày dương lớn ở A01/A03, ảnh lịch |
| `displayTitle` | 28–32sp | 36–40sp | 700 | Noto Serif | Tên dòng họ, tiêu đề lớn |
| `screenTitle` | 23–26sp | 30–34sp | 700 | Noto Serif | Header màn hình |
| `sectionTitle` | 18–20sp | 26–28sp | 700 | Noto Serif | Tiêu đề nhóm trong thẻ |
| `cardTitle` | 16–18sp | 22–24sp | 600–700 | Be Vietnam Pro | Tên sự kiện, tên thành viên, tên bài |
| `bodyLarge` | 16sp | 25–27sp | 400 | Be Vietnam Pro | Nội dung văn khấn, đoạn đọc chính |
| `body` | 14–15sp | 22–24sp | 400 | Be Vietnam Pro | Nội dung thông thường, mô tả |
| `secondary` | 12–13sp | 18–20sp | 400–500 | Be Vietnam Pro | Meta, ngày tháng, mô tả ngắn |
| `caption` | 11–12sp | 16–18sp | 500–600 | Be Vietnam Pro | Nhãn nhỏ, overline, chip |
| `label` | 13–14sp | 18–20sp | 600–700 | Be Vietnam Pro | Nút, tab, nhãn biểu mẫu |
| `overline` | 10–11sp | 15–16sp | 700 | Be Vietnam Pro | Nhãn nhóm uppercase, letter-spacing 1–1.4 |

### Quy tắc cỡ chữ tối thiểu
- Không có chữ nội dung dưới **11sp**.
- Ngày âm trong lưới lịch: **10–11sp** (ngoại lệ có kiểm soát, vì là phụ chú).
- Nhãn cảnh báo/lỗi: tối thiểu **11sp**, màu lỗi đủ tương phản, có icon nếu cần.
- Không cắt tên người/tên sự kiện quá 2 dòng mà không có dấu hiệu; ưu tiên xuống dòng thay vì ellipsis ở màn hình chi tiết.
- Tên bài văn khấn: tối đa 2 dòng ở danh sách, đầy đủ ở chi tiết.

## 3. Typography Compose đề xuất

```kotlin
val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 68.sp,
        lineHeight = 70.sp,
        letterSpacing = (-1.2).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp,
    ),
)
```

## 4. Quy tắc dùng theo màn hình

| Màn hình | Tiêu đề | Nội dung chính | Meta |
|---|---|---|---|
| A01 Lịch tháng | `screenTitle` serif trắng trên navy | Hero date 68–72sp; ngày thường 15sp | Ngày âm 10–11sp; nhãn tháng 10–11sp |
| A03 Chi tiết ngày | `screenTitle` trên header đỏ | Hero date 56–60sp trên thẻ sáng | Can Chi/tiết khí 11–12sp |
| B01/B02 Gia phả | `screenTitle` trên navy | Tên thành viên 11–17sp tùy ngữ cảnh | Năm sinh/mất 9–11sp |
| B03 Danh sách | `screenTitle` | Tên 13–15sp đậm | Năm sinh/mất 11sp |
| B04 Chi tiết | `screenTitle` | Tên 24sp serif | Quan hệ 11–12sp |
| C01 Sự kiện | `screenTitle` đỏ | Tên 14–15sp đậm | Nhắc nhở 10–11sp |
| D01 Văn khấn | `screenTitle` serif | Tên bài 13–17sp | Danh mục 10–11sp |
| D03 Đọc văn khấn | `screenTitle` | Nội dung 15–16sp, line-height 26–28sp | Ghi chú 11sp |
| E01/E02 Ảnh lịch | `screenTitle` navy | Tên mẫu 15–17sp | Mô tả 10–11sp |
| F01–F03 Cài đặt | `screenTitle` navy | Tiêu đề dòng 13–15sp | Mô tả 10.5–11sp |

## 5. Khả năng truy cập

- Hỗ trợ font scale hệ thống: dùng `sp`, không cố định chiều cao text container; tránh `height` cố định cho ô có chữ dài, dùng `minHeight`.
- Khi font scale > 1.3: cho phép tiêu đề xuống dòng, không ellipsis tên người/dịp lễ.
- Không giảm cỡ chữ bằng cách scale cả màn hình.
- Văn khấn: không đặt `maxLines` ở màn hình đọc; luôn cuộn được.
- Nút và chip: text không bị cắt; chip có thể xuống dòng hoặc cuộn ngang.
- Không dùng chữ in hoa toàn bộ cho đoạn dài; chỉ dùng cho overline/nhãn ngắn.

## 6. Giấy phép và đóng gói

- Noto Serif: SIL OFL 1.1.
- Be Vietnam Pro: SIL OFL 1.1.
- Khi đóng gói vào app, giữ file giấy phép trong `app/src/main/res/font/LICENSE_*` hoặc `docs/licenses/`.
- Không dùng font thương mại không có giấy phép.
