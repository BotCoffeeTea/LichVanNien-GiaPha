# Yêu cầu sản phẩm

## Người dùng

Người Việt dùng điện thoại Android, quan tâm lịch âm, ngày lễ, việc cúng lễ, nhắc giỗ và lưu giữ thông tin gia đình.

## Vấn đề

Lịch âm, ngày lễ, văn khấn và gia phả thường nằm rải rác ở nhiều app hoặc sổ giấy. Người dùng khó biết hôm nay là ngày gì theo âm lịch, giờ tốt, lễ gì, sắp tới có giỗ hay sinh nhật ai, và khó đặt một ảnh lịch đẹp làm màn hình khóa.

## Nền tảng

Android native, Kotlin + Jetpack Compose, API 26+.

## Yêu cầu

| ID | Yêu cầu | Cách kiểm tra |
|---|---|---|
| R1 | Hiển thị dương lịch, âm lịch, can chi, tiết khí cho một ngày | Unit test chuyển đổi + màn hình Ngày |
| R2 | Hiển thị lưới tháng có ngày âm và dấu ngày lễ/sự kiện | Mở tab Lịch, chuyển tháng |
| R3 | Có ngày lễ Việt Nam dương và âm lịch | Unit test Tết, 2/9, Giỗ Tổ |
| R4 | Có giờ hoàng đạo theo ngày | Màn hình Ngày, bảng 6 giờ |
| R5 | Quản lý thành viên gia phả: tên, giới tính, ngày sinh/mất, quê, ghi chú, cha/mẹ/vợ chồng | Thêm, sửa, xóa, mở lại app |
| R6 | Xem cây gia phả nhiều thế hệ và danh sách tìm kiếm | Cây 3 thế hệ; tìm tên |
| R7 | Tạo sự kiện dương/âm lịch, lặp năm, nhắc trước n ngày, giờ nhắc | Lưu sự kiện, kiểm tra lịch nhắc |
| R8 | Hiển thị sự kiện trên lịch và danh sách sắp tới | Tab Sự kiện + thẻ Lịch |
| R9 | Thư viện văn khấn, tìm kiếm, sao chép, chia sẻ | Mở bài, sao chép, share sheet |
| R10 | Vẽ ảnh lịch 1080×2400, lưu thư viện, đặt màn hình khóa | Màn hình Ảnh lịch, kiểm tra ảnh |
| R11 | Tự đổi ảnh khóa khi sang ngày mới | WorkManager + BroadcastReceiver ngày đổi |
| R12 | Giao diện sáng/tối, màn hình 360dp không tràn | Kiểm tra trên emulator/điện thoại |
| R13 | Mã nguồn tách lớp, thêm tính năng mới không sửa lõi lịch | Đọc cấu trúc package |

## First release

R1–R13.

## Ngoài phạm vi

Đăng nhập, đồng bộ cloud, nhiều người cùng sửa, GEDCOM, ảnh đại diện, widget, bản đồ, quảng cáo.

## Màn hình chính

Lịch, Ngày, Gia phả, Thành viên, Sự kiện, Biểu mẫu sự kiện, Văn khấn, Chi tiết văn khấn, Ảnh lịch, Cài đặt.
