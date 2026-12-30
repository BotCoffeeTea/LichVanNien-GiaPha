# Thiết kế giao diện

## Hướng thị giác

- Giấy dó ấm, mực xanh rêu, điểm nhấn vàng đồng. Không dùng gradient rực rỡ.
- Nền sáng `#F7F2E8`, mặt thẻ `#FFFDF8`, mực `#1C2A24`, rêu `#2F6B55`, vàng `#B8863B`, đất `#B4553C`.
- Nền tối `#101713`, mặt thẻ `#1A241E`, mực `#EDE7D9`, rêu sáng `#8FC9AC`.
- Chữ tiêu đề dùng serif hệ thống, nội dung sans. Bo góc 18–26dp, viền mảnh 1dp, khoảng thở 16–20dp.
- Không dùng emoji làm icon; dùng Material Icons nét mảnh.

## Jobs và màn hình sở hữu

| Job | Màn hình | Bước lý tưởng |
|---|---|---|
| Biết hôm nay là ngày gì, giờ tốt, lễ gì | Lịch | mở app → đọc thẻ hôm nay (1) |
| Xem một ngày và thêm nhắc | Lịch → Ngày | chạm ô ngày → xem → thêm (3) |
| Quản lý gia phả | Gia phả | tab → cây/danh sách → thẻ → sửa (3) |
| Thêm người mới | Gia phả → Biểu mẫu | tab → dấu + → điền → lưu (4) |
| Quản lý sự kiện | Sự kiện | tab → danh sách → sửa (2) |
| Tạo nhắc trước n ngày | Sự kiện → Biểu mẫu | sự kiện → ngày/giờ → lưu (3) |
| Đọc văn khấn | Văn khấn | tab → tìm → mở → sao chép (3) |
| Đặt ảnh lịch làm khóa | Lịch → Ảnh lịch | CTA → xem → đặt (2) |
| Bật tự đổi ảnh mỗi ngày | Cài đặt | bánh răng → công tắc (2) |

## Thành phần dùng chung

- `LichTopBar`: tiêu đề + hành động.
- `SectionCard`, `Pill`, `EmptyState`, `LoadingState`, `ErrorState`.
- `MonthGrid`, `DayHeroCard`, `EventRow`, `MemberCard`, `PrayerRow`.
- `FormSection`, `FormField`, `ChoiceChips`, `DateField`, `TimeField`.
- `ActionButtonRow`: hành động chính bên phải, phụ bên trái.

## Trạng thái

- Lịch: có dữ liệu; không có sự kiện → thẻ "Chưa có sự kiện"; lỗi lịch → không xảy ra vì tính cục bộ.
- Gia phả: rỗng → minh họa + "Thêm người đầu tiên"; tìm không thấy → "Không có thành viên phù hợp"; biểu mẫu lỗi hiển thị dưới trường.
- Sự kiện: rỗng → CTA; đã tắt → chip "Tạm tắt"; ngày không hợp lệ → lỗi dưới ô âm lịch.
- Văn khấn: đang tải → shimmer nhẹ; tìm không thấy → "Không có bài phù hợp".
- Ảnh lịch: đang tạo → khung xương; thiết bị chặn khóa → thông báo + nút "Lưu ảnh".

## Màn hình hẹp

- Nội dung 16dp hai bên, tối đa 720dp giữa màn hình lớn.
- Lưới tháng 7 cột co theo bề rộng; chữ âm lịch 10sp.
- Cây gia phả cuộn ngang/dọc, thẻ 136dp.
- Bottom navigation 4 mục, nhãn ngắn; safe area bằng `Scaffold`.
