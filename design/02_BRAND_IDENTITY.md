# 02 — Brand Identity

## 1. Định vị

**Tên:** Lịch Vạn Niên & Gia Phả Việt  
**Thông điệp:** GÌN GIỮ TRUYỀN THỐNG – KẾT NỐI CÁC THẾ HỆ.  
**Phong cách:** Vietnamese Heritage Modern  
**Cảm giác cần có:** một cuốn lịch cổ được truyền qua nhiều thế hệ, đặt cạnh một cuốn gia phả được gìn giữ cẩn thận; cổ kính nhưng không cũ kỹ, trang trọng nhưng vẫn dễ dùng trên điện thoại.

## 2. Ý tưởng cốt lõi

| Lớp | Chất liệu / biểu tượng | Cách dùng |
|---|---|---|
| Nền | Giấy dó vàng ngả nâu, thớ mịn, vùng sáng tối không đều, vết nhàu mềm | Nền toàn ứng dụng; thẻ dùng lớp giấy sáng hơn |
| Mực | Xanh navy đậm và nâu mực cổ | Tiêu đề, nội dung chính, đường nối gia phả |
| Điểm nhấn | Đỏ son, dấu triện đỏ | Hành động chính, ngày được chọn, ngày lễ, con dấu |
| Trang trí | Trống đồng, hoa sen, mây cổ, đường viền cổ, đình làng | Dùng có chọn lọc, không quá 1–2 họa tiết trên một màn hình |
| Chữ | Serif Việt hóa cho tiêu đề, Sans-serif Việt cho nội dung | Cổ điển ở tiêu đề, rõ ràng ở nội dung |

Không dùng: Glassmorphism, Neon, Futuristic, Material You thuần túy, Pastel, Minimalism lạnh, gradient nhiều màu, bóng đổ nặng, emoji làm icon.

## 3. Logo

### 3.1 Logo chính
- Dấu triện đỏ hình vuông bo góc, bên trong là hoa sen cách điệu + vòng trống đồng tối giản.
- Chữ “LỊCH VẠN NIÊN” bằng serif, màu `DeepNavy`.
- Dòng phụ “& GIA PHẢ VIỆT” bằng sans, chữ nhỏ, giãn chữ, màu `MutedText`.
- Đường kẻ vàng giấy mảnh bên dưới.

### 3.2 Logo biểu tượng
- Chỉ dùng dấu triện + hoa sen/vòng trống đồng.
- Dùng cho launcher, splash, header nhỏ, ảnh lịch.

### 3.3 Vùng bảo vệ
- Khoảng trống tối thiểu quanh logo bằng 1/4 chiều cao dấu triện.
- Không đặt logo lên nền có texture quá tương phản; dùng nền giấy sáng hoặc navy đặc.

### 3.4 Đường dẫn asset
- `design/assets/logo/logo-primary.svg`
- `design/assets/logo/logo-mark.svg`

## 4. Bảng màu thương hiệu

| Token | HEX | Vai trò |
|---|---|---|
| HeritagePaper | `#E8D5AE` | Nền giấy cổ chủ đạo |
| RicePaper | `#F3E7CA` | Nền thẻ |
| AntiquePaper | `#D3B887` | Viền, trang trí |
| LightPaper | `#F8F0DC` | Bề mặt sáng, chữ trên nền tối |
| PaperShadow | `#B99D70` | Bóng và chiều sâu |
| CinnabarRed | `#A52624` | Đỏ son chủ đạo |
| DeepRed | `#801D1C` | Đỏ trầm, trạng thái pressed |
| NavyBlue | `#172D49` | Xanh navy chủ đạo |
| DeepNavy | `#102239` | Xanh navy đậm, chữ chính trên giấy |
| InkBrown | `#76502F` | Mực nâu cổ |
| Success | `#426B45` | Việc tốt, thành công |
| Warning | `#A66A25` | Cảnh báo |
| Error | `#A52624` | Lỗi |
| MutedText | `#806D53` | Chữ phụ |
| Divider | `#BDA77D` | Đường phân cách |

Tỷ lệ tham khảo toàn ứng dụng: **55% vàng giấy cổ, 20% vàng giấy dó, 12% navy, 9% đỏ son, 4% màu phụ**.

## 5. Texture giấy cổ

### 5.1 Đặc điểm bắt buộc
- Vàng ngả nâu tự nhiên, không vàng chanh.
- Vùng sáng tối không đều, chuyển tiếp mềm.
- Thớ giấy nhỏ, hạt mịn.
- Vết nhàu mềm, không tạo mảng bẩn lớn.
- Điểm ố vàng rất nhẹ, thưa.
- Độ tương phản đủ thấp để chữ đọc được ở cỡ 12–14sp.

### 5.2 Ba texture
| File | Vai trò | Đặc điểm |
|---|---|---|
| `paper_background.svg` | Nền màn hình | Vàng cổ đậm, vết nhàu mềm, hạt mịn |
| `paper_card.svg` | Nền thẻ | Sáng hơn, ít nhiễu hơn, mép giấy nhẹ |
| `paper_detail.svg` | Nền màn hình chi tiết | Vàng đậm hơn, vân giấy rõ hơn một chút |

### 5.3 Quy tắc dùng
- Không dùng texture mạnh phía sau đoạn văn khấn dài; nền văn khấn dùng `LightPaper` pha texture rất nhẹ.
- Không lặp texture bằng tile dễ thấy; dùng ảnh lớn phủ `preserveAspectRatio="xMidYMid slice"`.
- Không đặt texture lên trên chữ; texture luôn nằm dưới lớp nội dung.
- `design/scripts/export_paper_webp.sh` xuất các bản `.webp` từ SVG gốc khi chạy trên CI/máy có công cụ raster.

## 6. Hoa văn và biểu tượng

Bộ asset độc lập trong `design/assets/`:
- `ornaments/dong-son-emblem.svg`: huy hiệu trống đồng tròn, nét mảnh.
- `ornaments/lotus.svg`: hoa sen line art.
- `ornaments/cloud.svg`: mây cổ.
- `ornaments/antique-border.svg`: khung viền cổ.
- `ornaments/red-seal.svg`: dấu triện đỏ.
- `ornaments/temple-line.svg`: đình làng line art.
- `ornaments/divider.svg`: đường phân cách có hoa sen.
- `illustrations/temple-village.svg`: minh họa đình làng – tre – mặt trời cho empty state.
- `icons/`: bộ icon nét mảnh cùng phong cách cho Lịch, Gia phả, Sự kiện, Văn khấn, Cài đặt.

Quy tắc:
- Mỗi màn hình dùng tối đa 1 họa tiết lớn + 1 đường phân cách.
- Không dùng emoji.
- Không trộn icon đặc và icon nét trong cùng cấp bậc.
- Icon chức năng dùng nét 1.5–1.8px (trên viewBox 24) hoặc Material Symbols Outlined cùng bộ.

## 7. Giọng điệu thị giác

- Trang trọng, ấm, tĩnh.
- Tiêu đề cổ điển; nội dung rõ ràng.
- Đỏ son dùng cho hành động chính và dấu nhấn nghi lễ, không dùng cho nền diện rộng.
- Navy dùng cho quản lý, gia phả, cài đặt.
- Không dùng đỏ son cho toàn bộ header mọi màn hình; chỉ màn hình chi tiết ngày, sự kiện nổi bật và xác nhận quan trọng.

## 8. Nguyên tắc nhận diện khi thêm màn hình mới

1. Bắt đầu bằng nền HeritagePaper + texture.
2. Chọn một trong ba header: Navy, Red hoặc Paper.
3. Chọn một Heritage Card làm đơn vị nội dung chính.
4. Chỉ dùng một điểm nhấn đỏ son cho hành động chính.
5. Dùng đúng thang chữ và khoảng cách trong `05_TYPOGRAPHY_SYSTEM.md`.
6. Kiểm tra màn hình mới cạnh 3 màn hình anh em gần nhất trước khi bàn giao.
