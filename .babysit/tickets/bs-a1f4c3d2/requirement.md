# Build Android Lịch Vạn Niên & Gia Phả Việt app

Dùng skill autopilot làm ứng dụng: "Ứng dụng Android Lịch Vạn Niên và Cây Gia Phả, có thể lưu ảnh Lịch để đặt làm màn hình khóa (tự động reset ảnh mỗi khi qua ngày mới), có văn khấn, sự kiện cá nhân và ngày lễ của Việt Nam, có nhắc nhở trước (n ngày) và tùy chọn thời gian nhắc. Giao diện bố cục gọn gàng, dễ nhìn và hiện đại. Cấu trúc mã nguồn phải tinh gọn dễ bảo trì và có thể thêm mới bất kỳ tính năng nào dễ dàng."

## Acceptance criteria

1. Android app native mở được, có tab Lịch, Gia phả, Sự kiện, Văn khấn.
2. Lịch hiển thị dương lịch, âm lịch, can chi, tiết khí, ngày lễ Việt Nam và sự kiện.
3. Xuất được ảnh lịch và đặt làm màn hình khóa; có tùy chọn tự cập nhật mỗi ngày.
4. Gia phả cho phép thêm/sửa/xóa thành viên, quan hệ cha/mẹ/vợ chồng, xem dạng cây.
5. Sự kiện cá nhân hỗ trợ dương/âm lịch, lặp năm, nhắc trước n ngày và giờ nhắc.
6. Văn khấn có danh mục, tìm kiếm, sao chép/chia sẻ.
7. Giao diện Material 3 gọn gàng, sáng/tối, màn hình hẹp không tràn.
8. Mã nguồn tách lớp domain/data/ui, mỗi tính năng một package, có test cho lịch âm và lịch nhắc.
9. Có GitHub Actions build APK và chạy unit test.

## Open decisions and defaults

- App name: **Lịch Vạn Niên & Gia Phả Việt**.
- Package: `com.lichvannien.giapha`.
- Lưu dữ liệu cục bộ bằng JSON trong app; không đăng nhập, không gửi dữ liệu ra ngoài.
- Ảnh khóa màn hình dùng API hệ thống; thiết bị không cho phép sẽ lưu ảnh vào thư viện kèm thông báo.
- Thông báo dùng AlarmManager; nếu chưa cấp quyền báo đúng giờ thì dùng nhắc không chính xác.
- Bắt đầu tuần vào thứ Hai.
