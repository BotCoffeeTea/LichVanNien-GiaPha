# Plan

**Goal:** Một app Android native dùng được hằng ngày: xem lịch âm/dương, ngày lễ, sự kiện và nhắc hẹn; quản lý cây gia phả; đọc văn khấn; xuất và đặt ảnh lịch làm màn hình khóa, tự đổi mỗi ngày.

**Out of scope:** Đăng nhập, đồng bộ đám mây, nhiều người dùng, mua bán, widget màn hình chính, nhập/xuất GEDCOM, ảnh đại diện thành viên.

**Approach:** App một module `app`, Kotlin + Compose Material 3. Lõi lịch thuần Kotlin trong `core/calendar`; dữ liệu cục bộ bằng JSON có version qua `data` repositories; UI theo feature trong `ui/<feature>`. `AppContainer` cấp repository/service, không dùng DI framework. `AlarmManager` cho nhắc sự kiện, WorkManager cho ảnh khóa hằng ngày. Ảnh lịch vẽ bằng Android Canvas trong worker để không phụ thuộc Compose runtime. Gia phả lưu cha/mẹ/vợ-chồng; cây tính layout thuần rồi vẽ connector bằng Canvas.

**Impact:** Không có backend. Dữ liệu riêng trên máy. Quyền hệ thống: thông báo, đặt hình nền, báo thức chính xác (tùy chọn), khởi động lại. Android 13+ cần người dùng cấp quyền thông báo. Một số OEM chặn đặt màn hình khóa tự động, app ghi rõ và vẫn lưu ảnh.

**Milestones:**
1. Lõi lịch + ngày lễ + mô hình dữ liệu + test thuần JVM.
2. Kho dữ liệu JSON, cài đặt, nhắc hẹn, ảnh khóa, worker.
3. UI Lịch, Ngày, Sự kiện, Văn khấn, Cài đặt, Ảnh lịch.
4. UI Gia phả + cây + biểu mẫu thành viên.
5. Đóng gói, tài liệu, CI build APK; review và QA tĩnh.

**Unknowns:** Không có Android SDK/emulator trên thiết bị này, nên không thể biên dịch APK tại chỗ. CI workflow được thêm để lần push đầu tiên biên dịch và chạy test.

**Verify:** `./gradlew testDebugUnitTest assembleDebug` (CI hoặc Android Studio); kiểm tra: chuyển dương→âm→dương quanh Tết 2024/2025, ngày lễ 2/9 và Tết Nguyên Đán, sự kiện lặp năm qua năm mới, màn hình 360dp không tràn, cây gia phả có 3 thế hệ, ảnh 1080×2400 xuất được.

**Design:** `design.md`. Các luồng: hôm nay → xem ngày; sự kiện → thêm nhắc; gia phả → thêm/sửa/xem cây; lịch → tạo ảnh khóa; văn khấn → tìm/đọc/chia sẻ.
