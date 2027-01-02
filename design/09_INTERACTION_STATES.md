# 09 — Interaction States

## 1. Nguyên tắc chung

- Mỗi màn hình có dữ liệu phải có thiết kế cho **bình thường, rỗng, loading, lỗi** khi các trạng thái đó có thể xảy ra.
- Không hiển thị thành công trước khi thao tác hệ thống hoàn tất (đặc biệt: đặt màn hình khóa, lưu ảnh, cấp quyền).
- Không hiển thị “đã cấp quyền” khi hệ thống chưa cấp.
- Trạng thái rỗng luôn có thông điệp dễ hiểu; nếu người dùng có thể hành động, có CTA.
- Lỗi giải thích bằng ngôn ngữ người dùng, không đưa stack trace/mã lỗi thô.
- Mọi dialog xác nhận có nút hủy rõ ràng; hành động xóa dùng màu đỏ son.

## 2. Empty State

| Màn hình | Khi nào | Nội dung | CTA |
|---|---|---|---|
| A01 Lịch | Không có sự kiện sắp tới | “Chưa có sự kiện nào” + mô tả ngắn | “Thêm” → C03 |
| A01/A03 lịch | Không có ngày lễ trong ngày | Ẩn card lễ, không hiện empty | Không |
| B01/B02/B03/B07 Gia phả | Chưa có thành viên | Minh họa đình làng + “Gia phả chưa có ai” | “Thêm thành viên đầu tiên” → B05 |
| B03 Danh sách | Tìm không thấy | “Không tìm thấy thành viên” | “Xóa tìm kiếm” |
| B04 Chi tiết | Quan hệ trống | “Chưa có quan hệ nào được ghi nhận” | “Chỉnh sửa” |
| C01 Sự kiện | Chưa có sự kiện / lọc rỗng | “Chưa có sự kiện” / “Không có sự kiện phù hợp” | “Thêm sự kiện” / đổi bộ lọc |
| D01/D02 Văn khấn | Thư viện rỗng / tìm rỗng | “Chưa có bài văn khấn” / “Không có bài phù hợp” | “Thử lại” / “Xóa tìm kiếm” |
| E01/E03 Ảnh lịch | Chưa tạo được ảnh | Khung giấy + “Chưa có ảnh lịch” | “Thử lại” |
| E02 Mẫu ảnh | Chưa có mẫu hỗ trợ | “Chưa có mẫu ảnh khả dụng” | Dùng mẫu mặc định |
| E04 Tự động | Chưa từng chạy | “Chưa có lần cập nhật nào” | “Chạy cập nhật ngay” |
| F01–F03 | Không có dữ liệu phù hợp | Không áp dụng | Không |

Thiết kế empty: minh họa line art (đình làng/hoa sen/trống đồng) hoặc icon trong vòng tròn giấy; tiêu đề serif; không dùng emoji.

## 3. Loading State

- Dùng `HeritageLoadingState`: vòng xoay mảnh 2–3dp màu Cinnabar/Navy + nhãn 12–13sp.
- Chỉ dùng khi thật sự có tác vụ đọc/ghi/tạo ảnh:
  - `PrayerRepository.state.isLoading` ở D01/D02/D03.
  - B04/B05/B06 khi repository đang tải.
  - C01/C02/C03/C04 khi đọc/lưu sự kiện.
  - E01/E03 khi tạo ảnh, đặt khóa, lưu ảnh.
  - E04 khi đọc trạng thái WorkManager.
- Không dùng skeleton phức tạp; nếu muốn giữ chỗ, dùng 1–2 khối giấy mờ.
- Nút đang xử lý: hiện spinner nhỏ + khóa tap (`enabled = false`) để tránh bấm lặp.

## 4. Error State

- `HeritageErrorState` gồm: tiêu đề ngắn, mô tả dễ hiểu, nút “Thử lại” nếu có thể, hướng xử lý nếu liên quan quyền hệ thống.
- Phân loại:
  - Lỗi đọc dữ liệu cục bộ: “Không đọc được dữ liệu. Thử lại.” + `refresh()`.
  - Lỗi lưu: giữ nguyên form/dữ liệu nhập, báo lỗi gần nút lưu; không đóng màn hình.
  - Lỗi quyền: giải thích + nút mở cài đặt hệ thống.
  - Lỗi tạo ảnh/đặt khóa: thông điệp cụ thể theo `WallpaperResult.message`; không nói “thành công” nếu chưa.
- Snackbar dùng cho lỗi tạm thời; banner/card dùng cho lỗi cần người dùng xử lý.
- Không hiển thị mã lỗi kỹ thuật thô cho người dùng cuối.

## 5. Confirmation Dialog

Dùng `HeritageDialog` cho:
- Xóa thành viên: tiêu đề “Xóa thành viên?”, nội dung nêu tên + hệ quả gỡ quan hệ cha/mẹ/vợ-chồng; nút “Xóa” (Cinnabar) / “Giữ lại”.
- Xóa sự kiện: nêu tên + nhắc hẹn sẽ bị xóa; nút “Xóa” / “Giữ lại”.
- Thay đổi ảnh lịch tự động (nếu có): nêu rõ mẫu/thời điểm thay đổi; nút “Đồng ý” / “Hủy”.
- Bỏ thay đổi form (đề xuất): “Bỏ thay đổi?” / “Ở lại” / “Bỏ”.

Quy tắc:
- Nút xác nhận bên phải, nút hủy bên trái.
- Không dùng dialog cho thông báo đơn thuần; dùng snackbar.
- Dialog không tự đóng nếu thao tác thất bại; hiển thị lỗi trong dialog hoặc ngay sau khi đóng.

## 6. Permission States

| Trạng thái | Hiển thị | Hành động |
|---|---|---|
| Chưa yêu cầu | Chip trung tính + mô tả | Nút “Cấp quyền…” |
| Đã từ chối | Chip Warning + giải thích | Nút mở cài đặt hệ thống |
| Đã cấp | Chip Success + mô tả ngắn | Có thể mở cài đặt để tắt nếu muốn |
| Bị hệ thống hạn chế | Chip Error/Warning + lý do ngắn | Nút mở cài đặt hoặc hướng dẫn OEM |

Quyền liên quan:
- `POST_NOTIFICATIONS` (Android 13+): xin qua `ActivityResultContracts.RequestPermission`; nếu bị từ chối, mở `Settings.ACTION_APP_NOTIFICATION_SETTINGS`.
- `SCHEDULE_EXACT_ALARM` (Android 12+): mở `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`; nếu chưa cấp, nhắc có thể trễ.
- `WRITE_EXTERNAL_STORAGE` (API ≤28): xin khi cần lưu ảnh; nếu không cấp, lưu vào thư mục ứng dụng.
- `SET_WALLPAPER`: quyền thường; nếu OEM chặn đặt khóa, hiển thị thông báo như `WallpaperResult`.

## 7. Trạng thái nút và phản hồi chạm

- Nút: default, pressed (màu đậm hơn), disabled (alpha 0.38, không tap), loading (spinner + khóa tap).
- Icon button: ripple trong vùng 48dp; không đổi kích thước layout khi nhấn.
- Switch: bật Success/Cinnabar, tắt Neutral; luôn có nhãn trạng thái bên cạnh khi quan trọng.
- Chip chọn: đổi màu nền + chữ; không chỉ đổi viền.
- Danh sách: ripple nhẹ; không dùng hiệu ứng nhảy.

## 8. Trạng thái đặc biệt của ảnh lịch

Phải phản ánh đúng kết quả từ `WallpaperService.generateAndSet()`:
1. **Đang tạo ảnh** — spinner/progress.
2. **Thành công cả hai** — “Đã đặt ảnh lịch làm màn hình khóa.”
3. **Đặt khóa thất bại, lưu ảnh thành công** — “Thiết bị không cho đặt màn hình khóa. Ảnh đã được lưu.”
4. **Lưu ảnh thất bại, đặt khóa thành công** — “Đã đặt màn hình khóa. Chưa lưu được ảnh vào thư viện.”
5. **Thất bại cả hai** — thông báo lỗi + gợi ý kiểm tra quyền/bộ nhớ.
6. **Tự động hóa** — trạng thái WorkManager đọc thật; không hiển thị “đã lên lịch” nếu chưa enqueue.

## 9. Trạng thái dữ liệu gia phả

- Chưa có thành viên: empty state + CTA.
- Đang tải: spinner nhẹ, không hiện empty sớm.
- Quan hệ vòng lặp: layout vẽ an toàn; form báo lỗi “Quan hệ cha/mẹ tạo vòng lặp”.
- Xóa thành viên: dialog xác nhận; sau xóa, cây/danh sách cập nhật ngay từ StateFlow.
- Quan hệ thiếu: hiển thị “Chưa có”, không bịa tên.

## 10. Trạng thái văn khấn

- Thư viện đang tải: loading.
- Không đọc được asset: error + thử lại.
- Tìm không có kết quả: empty state.
- Sao chép: snackbar “Đã sao chép văn khấn.”
- Chia sẻ: mở share sheet hệ thống; lỗi → snackbar.
- Không sửa nội dung gốc khi tìm kiếm/đọc.
