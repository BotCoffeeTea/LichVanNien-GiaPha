# 07 — Screen Specifications

Tài liệu đặc tả **26 màn hình/biến thể** theo mockup trong `design/mockups/`. Mỗi màn hình tuân thủ 13 mục bắt buộc.

## Quy ước chung

- Chiều rộng thiết kế cơ sở **393×852**; kiểm tra thêm **360dp** (điện thoại nhỏ) và **411dp** (điện thoại lớn).
- Nền: `HeritagePaper` + texture giấy cổ. Thẻ: `RicePaper` hoặc `LightPaper`; viền `Divider`/`AntiquePaper`.
- Header mặc định: Navy cho quản lý/gia phả/cài đặt; Red cho chi tiết ngày/sự kiện; Paper cho thư viện văn khấn.
- Bottom navigation 5 tab: **Lịch · Gia phả · Sự kiện · Văn khấn · Cài đặt**.
- Chữ: Noto Serif cho tiêu đề/ngày lớn; Be Vietnam Pro cho nội dung. Thang chữ theo `05_TYPOGRAPHY_SYSTEM.md`.
- Không thêm dữ liệu không có trong model hiện tại; chỗ cần bổ sung dữ liệu ghi rõ **(đề xuất triển khai)**.
- “Loading” không áp dụng cho màn hình tính toán cục bộ; khi cần đọc/ghi file hoặc tạo ảnh mới hiển thị `HeritageLoadingState`.
- Tất cả nút/icon-only có vùng chạm ≥48dp; text mô tả trợ năng cho icon độc lập.
- Trên 360dp: nội dung cuộn dọc, không cắt chữ; gutter 16dp; card padding 14–16dp.

---

## NHÓM A — LỊCH VẠN NIÊN

### A01 — Lịch tháng
- **1. Mục tiêu:** mở app thấy ngay hôm nay, lịch âm dương, ngày lễ và sự kiện sắp tới.
- **2. Cấu trúc:** Header navy có logo dấu triện + tên + icon ảnh lịch → Thanh chọn tháng (trước/sau, tiêu đề tháng, nút Hôm nay) → Heritage Card lưới lịch 7 cột → Heritage Card “Ngày đang chọn” → “Sắp tới” → “Ngày lễ gần” → Bottom nav active Lịch.
- **3. Ưu tiên:** lưới lịch > chi tiết ngày đang chọn > sự kiện sắp tới > ngày lễ gần. Không đặt banner chiếm chỗ lưới.
- **4. Màu:** nền HeritagePaper; header Navy; thẻ RicePaper/LightPaper; ngày chọn CinnabarRed; Chủ nhật và ngày lễ nhấn Cinnabar/InkBrown; tab active Cinnabar.
- **5. Typography:** tiêu đề header 21sp serif; tháng 20sp serif; ngày dương trong ô 15sp; ngày âm 10–11sp; hero ngày 58–68sp; tiêu đề thẻ 16–18sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `MonthGrid`, `DayHeroCard`, `EventCard`, `HeritageBottomBar`.
- **7. Tương tác:** chạm ô ngày → A03; chạm trước/sau → đổi tháng; chạm tiêu đề tháng → A02; nút Hôm nay về tháng hiện tại; chạm sự kiện/ngày lễ → chi tiết ngày hoặc A04; icon ảnh lịch → E01.
- **8. Bình thường:** lưới 6 tuần bắt đầu thứ Hai; dot ngày lễ màu vàng/đất, dot sự kiện màu đỏ son; rằm/mùng 1 có nhãn “Rằm”/“1/â”.
- **9. Rỗng:** chưa có sự kiện → thẻ “Chưa có sự kiện nào” + nút Thêm; không có ngày lễ trong tháng vẫn hiện lưới bình thường.
- **10. Loading:** không cần cho lưới; danh sách sự kiện đọc file cục bộ có thể hiện placeholder giấy mờ 1 dòng nếu chậm.
- **11. Lỗi:** không có lỗi mạng; nếu dữ liệu sự kiện lỗi, hiển thị thông báo nhẹ trong thẻ Sắp tới và nút “Thử lại” (đọc lại repository).
- **12. Điện thoại nhỏ:** ô lịch co theo bề rộng, không giảm dưới 10sp cho ngày âm; cho phép lưới cao hơn và cuộn; hero ngày giảm còn 52–58sp nếu cần.
- **13. Nghiệm thu:** lưới là phần nổi bật nhất; ngày hôm nay và ngày chọn phân biệt rõ; không tràn ngang ở 360dp; mở được A02/A03/E01/E04.

### A01-Dark — Lịch tháng chế độ tối
- **1. Mục tiêu:** giữ nhận diện Việt Nam trên nền tối, đọc rõ ban đêm.
- **2. Cấu trúc:** giống A01; nền `#171A1D`, thẻ `#22272B`/`#35312A`.
- **3. Ưu tiên:** giữ nguyên thứ tự nội dung A01.
- **4. Màu:** đỏ son `#D36A5D`, navy accent `#7892B2`, chữ `#F0E6D4`, phụ `#C0B39D`; không đen tuyệt đối.
- **5. Typography:** giữ nguyên thang A01.
- **6. Component:** cùng A01, token dark.
- **7. Tương tác:** giống A01.
- **8. Bình thường:** ngày chọn là vòng đỏ son sáng, chữ tối trên vòng; dot ngày lễ dùng vàng giấy.
- **9. Rỗng:** thông điệp và nút dùng màu dark.
- **10. Loading:** spinner đỏ son dịu.
- **11. Lỗi:** chữ lỗi `#E58A7E`.
- **12. Điện thoại nhỏ:** kiểm tra tương phản vòng chọn và dot; không dùng shadow đen đậm.
- **13. Nghiệm thu:** không đảo màu máy móc; vẫn nhận ra thương hiệu; mọi cặp chữ/nền đạt tương phản đọc được.

### A02 — Chọn tháng/năm
- **1. Mục tiêu:** nhảy nhanh tới tháng/năm mong muốn mà không bấm nhiều lần.
- **2. Cấu trúc:** dialog giấy cổ trên nền mờ; header navy “Chọn tháng · năm”; bộ chọn năm; lưới 12 tháng 4×3; nút “Tháng này”, “Xác nhận”, “Hủy”.
- **3. Ưu tiên:** năm hiện tại > tháng đang chọn > xác nhận.
- **4. Màu:** dialog RicePaper/LightPaper; header Navy; tháng chọn Cinnabar; tháng thường LightPaper viền Divider.
- **5. Typography:** tiêu đề 20sp serif; năm 26sp serif; tháng 13sp semi-bold.
- **6. Component:** `HeritageDialog`/`MonthYearPickerDialog`, `HeritageButton`, `HeritageChip`.
- **7. Tương tác:** chạm tháng chọn; nút trước/sau năm; “Tháng này” đưa về tháng hiện tại; “Xác nhận” đóng và cập nhật A01; “Hủy”/back đóng không đổi.
- **8. Bình thường:** tháng đang chọn nền đỏ son chữ sáng.
- **9. Rỗng:** không áp dụng.
- **10. Loading:** không.
- **11. Lỗi:** năm ngoài khoảng hợp lệ (ví dụ <1900 hoặc >2100) khóa nút xác nhận và báo nhẹ.
- **12. Điện thoại nhỏ:** lưới 12 tháng 3 cột nếu chiều rộng <340dp; nút xác nhận luôn thấy.
- **13. Nghiệm thu:** chọn tháng/năm cập nhật A01 đúng; hủy không đổi trạng thái; không che nội dung.

### A03 — Chi tiết ngày
- **1. Mục tiêu:** tra cứu sâu ngày âm dương, Can Chi, tiết khí, giờ hoàng đạo, ngày lễ, sự kiện và văn khấn gợi ý.
- **2. Cấu trúc:** Header đỏ son có back + tiêu đề + chia sẻ → Hero ngày → Card Lịch pháp → Card Ngày lễ (nếu có) → Card Giờ hoàng đạo → Card Sự kiện trong ngày → Card Văn khấn gợi ý → thanh Ngày trước/Ngày sau cố định đáy.
- **3. Ưu tiên:** Hero ngày > ngày lễ > lịch pháp/giờ tốt > sự kiện > văn khấn.
- **4. Màu:** header Cinnabar; hero LightPaper; thẻ RicePaper; giờ tốt chip LightPaper viền Antique; nút Ngày sau Cinnabar.
- **5. Typography:** ngày hero 56–60sp serif; tiêu đề mục 16–18sp serif; nội dung 12–14sp; chip giờ 11–11.5sp.
- **6. Component:** `HeritageTopBar(Red)`, `DayHeroCard`, `HeritageCard`, `AuspiciousHourGrid`, `HeritageButton`.
- **7. Tương tác:** back; chia sẻ (nếu có nội dung dạng text); Ngày trước/sau đổi ngày; chạm ngày lễ → A04; chạm sự kiện → C04; chạm Đọc văn khấn → D03; Thêm sự kiện → C03 với ngày cài sẵn.
- **8. Bình thường:** giờ hoàng đạo lấy từ `CalendarNames.auspiciousHours`; 6 chip; Can Chi ngày/tháng/năm và tiết khí lấy từ `DayInfo`.
- **9. Rỗng:** không có ngày lễ → ẩn card lễ; không có sự kiện → “Chưa có sự kiện nào trong ngày này” + nút Thêm; không có văn khấn gợi ý → ẩn card.
- **10. Loading:** không cần; nếu chuyển ngày chậm, giữ hero cũ và làm mới mượt.
- **11. Lỗi:** ngày không hợp lệ từ route → quay về hôm nay và thông báo nhẹ.
- **12. Điện thoại nhỏ:** chip giờ xếp 2 cột; thanh Ngày trước/sau luôn trên navigation bar inset; nội dung cuộn không bị che.
- **13. Nghiệm thu:** hiển thị đúng dữ liệu `DayInfo`; không bịa “việc nên làm/kiêng” hay giờ hắc đạo khi model chưa có; các nút điều hướng hoạt động.

### A04 — Chi tiết ngày lễ
- **1. Mục tiêu:** giải thích ngắn gọn ngày lễ đang xem và liên kết tới sự kiện/ngày liên quan.
- **2. Cấu trúc:** Header đỏ son back → Hero minh họa đình làng/hoa sen + tên lễ + badge ngày → Card Thông tin ngày lễ → Card Nội dung văn hóa (chỉ dữ liệu có nguồn) → Card Sự kiện liên quan.
- **3. Ưu tiên:** tên ngày lễ > ngày dương/âm > ghi chú > sự kiện liên quan.
- **4. Màu:** header Cinnabar; hero LightPaper; card RicePaper; badge đỏ son; minh họa nâu mực/đỏ nhạt.
- **5. Typography:** tên lễ 24–26sp serif; tiêu đề card 15–16sp serif; nội dung 11.5–12sp.
- **6. Component:** `HeritageTopBar(Red)`, `HeritageCard`, `HeritageSeal`, `HeritageOrnament`, `HeritageButton`.
- **7. Tương tác:** back; “Thêm sự kiện” → C03 với ngày; nếu mô tả dài, cuộn; chia sẻ nếu metadata cho phép.
- **8. Bình thường:** hiển thị tên, ngày dương/âm, ghi chú `Holiday.note`, `isMajor`; không bịa lịch sử.
- **9. Rỗng:** chưa có mô tả dài → hiển thị “Dữ liệu chi tiết đang được bổ sung từ nguồn có kiểm chứng.”
- **10. Loading:** không cần nếu mở từ dữ liệu đã có; nếu tải từ điển ngày lễ tương lai, dùng loading nhẹ.
- **11. Lỗi:** không tìm thấy ngày lễ → trạng thái rỗng + quay lại A03.
- **12. Điện thoại nhỏ:** minh họa co theo chiều rộng; nút Thêm luôn thấy.
- **13. Nghiệm thu:** không có nội dung văn hóa không nguồn; đúng ngày dương/âm; liên kết tạo sự kiện hoạt động.

---

## NHÓM B — GIA PHẢ DÒNG HỌ

### B01 — Tổng quan gia phả
- **1. Mục tiêu:** giới thiệu dòng họ và đưa người dùng vào cây/danh sách chỉ với một chạm.
- **2. Cấu trúc:** Header navy → segmented Tổng quan/Cây/Danh sách → Hero dòng họ (huy hiệu, tên, câu giới thiệu, số thành viên, số thế hệ) → Card minh họa cây → CTA Xem cây/Danh sách/Tìm → Sự kiện gia đình sắp tới → Bottom nav active Gia phả.
- **3. Ưu tiên:** CTA xem cây > số liệu dòng họ > sự kiện.
- **4. Màu:** header Navy; hero LightPaper; nút chính Cinnabar; nút phụ Navy; minh họa nâu mực.
- **5. Typography:** tên dòng họ 22–23sp serif; số liệu 26sp serif; tiêu đề card 15–16sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageChip`, `HeritageCard`, `HeritageButton`, `HeritageSeal`, `HeritageBottomBar`.
- **7. Tương tác:** segmented chuyển sang B02/B03; “Xem cây gia phả” → B02; “Danh sách” → B03; “Tìm thành viên” focus ô tìm ở B03; sự kiện → C01.
- **8. Bình thường:** số thành viên/thế hệ tính từ dữ liệu; nếu chưa có tên dòng họ, dùng tiêu đề trung tính “Gia phả gia đình” (không bịa họ).
- **9. Rỗng:** chưa có thành viên → CTA “Thêm thành viên đầu tiên” hoặc chuyển B07.
- **10. Loading:** repository đang đọc file → giữ khung hero giấy mờ + spinner nhẹ.
- **11. Lỗi:** đọc dữ liệu lỗi → thẻ lỗi + “Thử lại” (gọi repository.refresh).
- **12. Điện thoại nhỏ:** 3 nút hành động xếp dọc hoặc 2+1; số liệu 3 cột vẫn đủ chỗ; minh họa giảm còn ~140dp.
- **13. Nghiệm thu:** không có số liệu giả; CTA tới cây/danh sách hoạt động; bottom nav đúng 5 tab.

### B02 — Cây gia phả
- **1. Mục tiêu:** xem và khám phá quan hệ nhiều thế hệ một cách trực quan, trang trọng.
- **2. Cấu trúc:** Header navy → segmented → vùng canvas giấy cổ có nhãn Đời 1/2/3, node thẻ, đường nối nâu, thanh zoom/fit → Bottom nav.
- **3. Ưu tiên:** cây > điều khiển zoom/fit > gợi ý tương tác.
- **4. Màu:** nền RicePaper; đường nối InkBrown; node LightPaper viền Antique; node đang chọn/chạm Cinnabar; người đã mất dùng nhãn phụ “đã mất” nhẹ, không tối màu.
- **5. Typography:** tên node 10–11sp semi-bold; năm/đời 8–9sp; tiêu đề header 21sp.
- **6. Component:** `FamilyTreeCanvas` (nâng cấp từ `FamilyTreeScreen`+`FamilyTreeLayout`), `HeritageMemberAvatar`, `HeritageChip`.
- **7. Tương tác:** kéo pan; zoom +/− (đề xuất); nút Toàn cảnh; chạm node → B04; nhấn giữ hoặc chạm đúp nếu cần zoom nhanh; giữ nguyên cuộn ngang/dọc hiện có.
- **8. Bình thường:** cây xếp theo đời; vợ/chồng hiển thị trong thẻ/đơn vị; con nối theo cha/mẹ theo logic `FamilyTreeLayout` hiện có.
- **9. Rỗng:** chưa có thành viên → B07 hoặc empty state trong canvas.
- **10. Loading:** chưa có dữ liệu → spinner nhẹ trên nền giấy.
- **11. Lỗi:** dữ liệu quan hệ vòng lặp → layout vẫn vẽ được; nếu lỗi nghiêm trọng hiển thị thông báo và nút tải lại.
- **12. Điện thoại nhỏ:** cuộn ngang/dọc mượt; nút zoom/fit nằm trong vùng chạm 48dp; không bắt buộc thấy toàn bộ cây cùng lúc.
- **13. Nghiệm thu:** cây không tĩnh; pan/zoom/fit hoạt động; không làm mất thao tác chạm mở hồ sơ; phân biệt đời rõ.

### B03 — Danh sách thành viên
- **1. Mục tiêu:** tìm và mở hồ sơ thành viên nhanh như một danh bạ gia đình.
- **2. Cấu trúc:** Header navy → ô tìm kiếm → chip lọc → danh sách hàng thành viên → Bottom nav.
- **3. Ưu tiên:** ô tìm kiếm > danh sách > bộ lọc.
- **4. Màu:** header Navy; hàng RicePaper viền Divider; avatar Navy/Cinnabar/InkBrown; nút mở hồ sơ nâu mực.
- **5. Typography:** tên 13–14sp đậm; meta 10.5–11sp; tiêu đề header 21sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageTextField`, `HeritageChip`, `HeritageMemberAvatar`, `HeritageCard`.
- **7. Tương tác:** gõ tìm theo họ tên/quê quán; xóa tìm kiếm; chọn chip lọc; chạm hàng → B04; cuộn danh sách dài.
- **8. Bình thường:** sắp xếp theo năm sinh/tên; hiển thị năm sinh – năm mất nếu có; “đã mất” nhẹ nhàng.
- **9. Rỗng:** chưa có thành viên → B07; tìm không thấy → “Không tìm thấy thành viên” + xóa tìm kiếm.
- **10. Loading:** đọc repository → spinner/list placeholder nhẹ.
- **11. Lỗi:** lỗi đọc dữ liệu → thông báo + thử lại.
- **12. Điện thoại nhỏ:** hàng cao 68–72dp, tên 1 dòng ellipsis; chip lọc cuộn ngang.
- **13. Nghiệm thu:** tìm kiếm lọc đúng dữ liệu hiện có; không bịa quan hệ/đời nếu chưa tính; mở hồ sơ đúng.

### B04 — Chi tiết thành viên
- **1. Mục tiêu:** xem hồ sơ một thành viên và các quan hệ gia đình liên quan.
- **2. Cấu trúc:** Header navy back + edit → Hero avatar/tên/năm sinh → Card Thông tin cá nhân → Card Quan hệ gia đình → nút Xem trong cây → nút Chỉnh sửa.
- **3. Ưu tiên:** tên + quan hệ > thông tin cá nhân > chỉnh sửa.
- **4. Màu:** header Navy; hero LightPaper; avatar Navy/Cinnabar/InkBrown; nút chỉnh sửa Cinnabar; liên kết quan hệ Navy.
- **5. Typography:** tên 24sp serif; meta 11sp; nhãn quan hệ 11sp; giá trị 12–13sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageMemberAvatar`, `HeritageCard`, `HeritageInfoRow`, `HeritageButton`.
- **7. Tương tác:** back; edit → B06; chạm quan hệ → B04 tương ứng; “Xem trong cây” → B02 (focus node nếu hỗ trợ); cuộn nếu nhiều con/ghi chú.
- **8. Bình thường:** chỉ hiện trường có dữ liệu; quan hệ thiếu hiển thị “Chưa có” nhẹ; ghi chú lấy từ `notes`.
- **9. Rỗng:** không tìm thấy thành viên → thông báo + quay lại; không có quan hệ → “Chưa có quan hệ nào được ghi nhận.”
- **10. Loading:** repository đang đọc → spinner nhẹ.
- **11. Lỗi:** lỗi đọc dữ liệu → thông báo + thử lại.
- **12. Điện thoại nhỏ:** tên dài xuống 2 dòng; danh sách con cuộn trong trang; nút luôn thấy.
- **13. Nghiệm thu:** không bịa ảnh/danh xưng/đời thứ; mở đúng hồ sơ quan hệ; sửa giữ nguyên dữ liệu cũ.

### B05 — Thêm thành viên
- **1. Mục tiêu:** nhập thành viên mới nhanh, đúng quan hệ, hạn chế lỗi.
- **2. Cấu trúc:** Header navy back → Card Thông tin cơ bản (họ tên, giới tính) → Card Ngày tháng (ngày sinh, đã mất/ngày mất) → Card Quan hệ (cha/mẹ/vợ-chồng) → Card Ghi chú → ghi chú dữ liệu → thanh Hủy/Lưu cố định.
- **3. Ưu tiên:** họ tên > ngày tháng > quan hệ > ghi chú.
- **4. Màu:** header Navy; card RicePaper; ô nhập LightPaper; nút Lưu Cinnabar; Hủy outline; lỗi Error.
- **5. Typography:** tiêu đề card 15sp; nhãn trường 9.5–11sp; nhập liệu 12sp; nút 13sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageTextField`, `HeritageDateField`, `HeritageChipRow`, `HeritageButton`, `HeritageMemberPicker`.
- **7. Tương tác:** nhập liệu; chọn giới tính; chọn ngày sinh/mất; bật “Đã mất” mới hiện ngày mất; chọn cha/mẹ/vợ-chồng từ danh sách; lưu kiểm tra validation và vòng lặp; hủy quay lại.
- **8. Bình thường:** validation: tên bắt buộc; ngày mất không trước ngày sinh; cha/mẹ không trùng nhau; không tạo vòng lặp; thông báo lỗi dưới trường/nút lưu.
- **9. Rỗng:** danh sách quan hệ chưa có ai → picker có “Không chọn”; không bắt buộc quan hệ.
- **10. Loading:** đang lưu → nút Lưu hiện spinner, khóa tap; không đóng màn hình sớm.
- **11. Lỗi:** lưu thất bại → giữ dữ liệu đã nhập, báo lỗi; lỗi đọc repository → thử lại.
- **12. Điện thoại nhỏ:** form cuộn; thanh nút trên bàn phím (`imePadding`); không để bàn phím che nút Lưu; ô chọn cha/mẹ dùng dropdown cuộn.
- **13. Nghiệm thu:** thêm thành viên xuất hiện ngay trong danh sách/cây; lỗi hiển thị rõ; hủy không lưu; không làm mất dữ liệu cũ.

### B06 — Sửa thành viên
- **1. Mục tiêu:** sửa một phần hồ sơ mà không làm mất dữ liệu khác.
- **2. Cấu trúc:** giống B05; header “Sửa thành viên” + tên; thêm nút “Xóa thành viên” và dialog xác nhận.
- **3. Ưu tiên:** giữ nguyên dữ liệu đã có > chỉnh sửa > xóa.
- **4. Màu:** giống B05; nút xóa dùng chữ Cinnabar/outline đỏ; dialog nền LightPaper.
- **5. Typography:** giống B05.
- **6. Component:** giống B05 + `HeritageDialog`.
- **7. Tương tác:** sửa trường; lưu chỉ cập nhật trường thay đổi/theo model; xóa mở dialog xác nhận; hủy quay lại không lưu.
- **8. Bình thường:** trường được điền sẵn; ngày sinh/mất hiển thị đúng; quan hệ hiện sẵn; kiểm tra vòng lặp khi đổi cha/mẹ.
- **9. Rỗng:** chưa có quan hệ → “Không chọn”; ghi chú trống.
- **10. Loading:** lưu/xóa hiện spinner, khóa nút.
- **11. Lỗi:** lỗi lưu/xóa giữ nguyên form; dialog xóa nêu rõ hệ quả (gỡ quan hệ cha/mẹ/vợ-chồng).
- **12. Điện thoại nhỏ:** giống B05; dialog xác nhận không tràn nút.
- **13. Nghiệm thu:** sửa một trường không làm mất trường khác; xóa cập nhật cây/danh sách và gỡ quan hệ; hủy không đổi dữ liệu.

### B07 — Empty gia phả
- **1. Mục tiêu:** hướng dẫn người dùng mới bắt đầu gia phả.
- **2. Cấu trúc:** Header navy + segmented → minh họa đình làng → tiêu đề/mô tả → CTA “Thêm thành viên đầu tiên” → liên kết hướng dẫn → Card gợi ý 3 bước → Bottom nav.
- **3. Ưu tiên:** CTA > minh họa > gợi ý.
- **4. Màu:** nền HeritagePaper; minh họa nâu mực; CTA Cinnabar; card gợi ý LightPaper.
- **5. Typography:** tiêu đề 24sp serif; mô tả 12sp; CTA 14sp.
- **6. Component:** `HeritageEmptyState`, `HeritageOrnament`, `HeritageButton`, `HeritageCard`, `HeritageBottomBar`.
- **7. Tương tác:** CTA → B05; liên kết hướng dẫn mở nội dung trợ giúp/ghi chú; tab khác chuyển bình thường.
- **8. Bình thường:** chỉ hiện khi `members.isEmpty()`.
- **9. Rỗng:** chính là trạng thái rỗng.
- **10. Loading:** trước khi repository load xong, không hiện empty sớm; hiện spinner nhẹ.
- **11. Lỗi:** đọc dữ liệu lỗi → thông báo + thử lại thay vì empty.
- **12. Điện thoại nhỏ:** minh họa co còn 150–180dp; CTA full width; nội dung cuộn.
- **13. Nghiệm thu:** người dùng biết ngay cần làm gì; không hiện empty khi dữ liệu còn đang tải; CTA mở đúng B05.

---

## NHÓM C — SỰ KIỆN & NHẮC NHỞ

### C01 — Danh sách sự kiện
- **1. Mục tiêu:** quản lý toàn bộ sự kiện/ngày giỗ và bật tắt nhắc nhanh.
- **2. Cấu trúc:** Header đỏ son + nút thêm → chip lọc → danh sách thẻ sự kiện → FAB thêm → Bottom nav active Sự kiện.
- **3. Ưu tiên:** sự kiện sắp tới > trạng thái bật/tắt > bộ lọc.
- **4. Màu:** header Cinnabar; thẻ RicePaper; ngày nổi bật Cinnabar/Navy; chip loại dùng màu chức năng; sự kiện tắt giảm alpha nhẹ.
- **5. Typography:** tiêu đề 14–15sp đậm; meta 10–10.5sp; chip 9–9.5sp; ngày badge 16–20sp serif.
- **6. Component:** `HeritageTopBar(Red)`, `HeritageChipRow`, `EventCard`, `HeritageBottomBar`, `FloatingActionButton`.
- **7. Tương tác:** chạm thẻ → C02; switch bật/tắt nhắc; FAB → C03; đổi bộ lọc; cuộn danh sách.
- **8. Bình thường:** bộ lọc Tất cả/Sắp tới/Đã qua/Âm lịch/Dương lịch; thẻ hiển thị ngày, tên, loại lịch, lặp, nhắc trước/giờ, trạng thái.
- **9. Rỗng:** chưa có sự kiện → empty state + CTA; bộ lọc không có kết quả → “Không có sự kiện phù hợp” + đổi bộ lọc.
- **10. Loading:** đọc repository → spinner/list placeholder nhẹ.
- **11. Lỗi:** lỗi đọc/ghi → thông báo + thử lại; bật/tắt thất bại hoàn tác trạng thái switch.
- **12. Điện thoại nhỏ:** thẻ cuộn ngang chip; FAB không che thẻ cuối (contentPadding bottom 96dp); bộ lọc cuộn ngang.
- **13. Nghiệm thu:** lọc đúng; bật/tắt cập nhật trạng thái và lịch nhắc; không bịa trường giờ diễn ra; mở đúng C02/C03.

### C02 — Chi tiết sự kiện
- **1. Mục tiêu:** xem đầy đủ một sự kiện trước khi sửa/xóa.
- **2. Cấu trúc:** Header đỏ son back + edit → Hero ngày/tên/trạng thái → Card Thông tin nhắc nhở → ghi chú dữ liệu → nút Chỉnh sửa → nút Xóa.
- **3. Ưu tiên:** tên + ngày > thông tin nhắc > sửa/xóa.
- **4. Màu:** header Cinnabar; hero LightPaper; card RicePaper; trạng thái bật Success; nút sửa Cinnabar; xóa outline đỏ.
- **5. Typography:** tên 22sp serif; meta 10.5–11sp; giá trị 12sp.
- **6. Component:** `HeritageTopBar(Red)`, `HeritageCard`, `HeritageChip`, `HeritageButton`, `HeritageDialog`.
- **7. Tương tác:** back; edit → C04; xóa → dialog xác nhận → xóa và quay lại C01; hiển thị ghi chú đầy đủ.
- **8. Bình thường:** hiển thị ngày diễn ra, loại lịch, chu kỳ lặp, nhắc trước, giờ nhắc, trạng thái, ghi chú; ghi rõ chưa có trường “giờ diễn ra”.
- **9. Rỗng:** không tìm thấy sự kiện → thông báo + quay lại.
- **10. Loading:** đọc repository → spinner nhẹ.
- **11. Lỗi:** xóa thất bại → giữ màn hình, báo lỗi; không đóng dialog giả.
- **12. Điện thoại nhỏ:** nội dung cuộn; nút sửa/xóa luôn truy cập được.
- **13. Nghiệm thu:** thông tin khớp model; xóa có xác nhận và cập nhật lịch nhắc; không bịa dữ liệu.

### C03 — Thêm sự kiện
- **1. Mục tiêu:** tạo sự kiện/nhắc nhở với ngày, chu kỳ, nhắc trước và giờ nhắc.
- **2. Cấu trúc:** Header navy back + Lưu → Card Sự kiện (tên, loại) → Card Thời gian (lịch, ngày, lặp) → Card Nhắc nhở (số ngày, giờ, bật) → Card Ghi chú → ghi chú quyền → thanh Hủy/Lưu cố định.
- **3. Ưu tiên:** tên > ngày/lịch > nhắc nhở > ghi chú.
- **4. Màu:** header Navy; card RicePaper; ô nhập LightPaper; nút Lưu Cinnabar; Hủy outline.
- **5. Typography:** tiêu đề card 15sp; nhãn 9.5–11sp; nhập liệu 11.5–12sp; nút 13sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageTextField`, `HeritageDateField`, `HeritageTimeField`, `HeritageChipRow`, `HeritageButton`.
- **7. Tương tác:** chọn loại sự kiện; chọn dương/âm lịch; nhập ngày âm (ngày/tháng/năm) hoặc chọn ngày dương; chọn lặp hằng năm/một lần; nhập số ngày nhắc 0–365; chọn giờ nhắc; bật/tắt nhắc; lưu.
- **8. Bình thường:** validation: tên bắt buộc; ngày âm hợp lệ theo `LunarCalendar.isValidLunarDate`; số ngày 0–365; giờ 0–23/0–59; hiển thị preview ngày dương khi nhập âm.
- **9. Rỗng:** ghi chú trống; mặc định loại Cá nhân, Dương lịch, Hằng năm, lead 0, giờ 08:00, bật.
- **10. Loading:** đang lưu → spinner trên nút, khóa tap.
- **11. Lỗi:** lỗi validation hiển thị dưới trường/nút lưu; lưu thất bại giữ form và dữ liệu; quyền thông báo chưa cấp → ghi chú rõ, không báo đã bật nhắc thành công.
- **12. Điện thoại nhỏ:** form cuộn; nút lưu nằm trên bàn phím (`imePadding`); ô nhập âm lịch 3 cột đủ chỗ; time/date picker hệ thống.
- **13. Nghiệm thu:** sự kiện lưu đúng model hiện có; lịch nhắc được đặt lại; không bịa trường mới; tránh bàn phím che nút.

### C04 — Sửa sự kiện
- **1. Mục tiêu:** chỉnh sửa sự kiện và cập nhật lịch nhắc tương ứng.
- **2. Cấu trúc:** giống C03, tiêu đề “Sửa sự kiện”, thêm nút Xóa và dialog xác nhận.
- **3. Ưu tiên:** giữ dữ liệu cũ > chỉnh sửa > xóa.
- **4. Màu:** giống C03; nút xóa đỏ son.
- **5. Typography:** giống C03.
- **6. Component:** giống C03 + `HeritageDialog`.
- **7. Tương tác:** sửa trường; lưu gọi repository + `ReminderScheduler.schedule`; xóa gọi `delete` + `cancel`; hủy không lưu.
- **8. Bình thường:** trường điền sẵn; preview âm/dương đúng; lịch nhắc được thay thế khi lưu.
- **9. Rỗng:** ghi chú trống; nếu sự kiện đã bị xóa từ nơi khác → thông báo không tìm thấy.
- **10. Loading:** lưu/xóa hiện spinner, khóa nút.
- **11. Lỗi:** lỗi lưu/xóa giữ form; dialog xóa nêu rõ tên và nhắc sẽ bị xóa.
- **12. Điện thoại nhỏ:** giống C03.
- **13. Nghiệm thu:** cập nhật đúng model; hủy giữ nguyên; xóa hủy nhắc và quay lại C01.

---

## NHÓM D — THƯ VIỆN VĂN KHẤN

### D01 — Thư viện văn khấn
- **1. Mục tiêu:** duyệt thư viện văn khấn theo danh mục thực có và mở bài đọc.
- **2. Cấu trúc:** Header Paper có dấu triện + tiêu đề → ô tìm kiếm → chip danh mục → lưới 2 cột danh mục thật → danh sách “Bài thường dùng/Tất cả bài” → Bottom nav active Văn khấn.
- **3. Ưu tiên:** tìm kiếm > danh mục > danh sách bài.
- **4. Màu:** nền HeritagePaper; header Paper; thẻ RicePaper; dấu triện Cinnabar; icon danh mục Cinnabar/Navy/InkBrown; nút/ chip chọn Cinnabar.
- **5. Typography:** tiêu đề 22sp serif; tên danh mục 16sp serif; mô tả 10–10.5sp; tên bài 13sp.
- **6. Component:** `HeritageTopBar(Paper)`, `HeritageTextField`, `HeritageChipRow`, `PrayerCategoryCard`, `HeritageCard`, `HeritageBottomBar`.
- **7. Tương tác:** gõ tìm → D02; chọn chip danh mục lọc; chạm danh mục/prayer → lọc hoặc mở D03; cuộn.
- **8. Bình thường:** chỉ hiển thị danh mục có trong `prayers.json`: Gia tiên (3), Ngày Rằm (1), Tết (2), Bếp (1), Thần Tài (1), Đền chùa (2); tổng 10 bài.
- **9. Rỗng:** không có bài trong thư viện → empty state “Chưa có bài văn khấn” (hiếm); lọc không có → empty state tìm kiếm.
- **10. Loading:** `PrayerRepository.state.isLoading` → `HeritageLoadingState` nhẹ.
- **11. Lỗi:** `state.error` → `HeritageErrorState` + nút Thử lại (`reload`).
- **12. Điện thoại nhỏ:** lưới danh mục 2 cột co theo bề rộng; chip cuộn ngang; tên bài 2 dòng ellipsis.
- **13. Nghiệm thu:** chỉ hiện danh mục thật; số lượng đúng dữ liệu; mở đúng D02/D03; không sửa nội dung gốc.

### D02 — Tìm kiếm văn khấn
- **1. Mục tiêu:** tìm bài theo tiêu đề, dịp, mô tả và xử lý không có kết quả rõ ràng.
- **2. Cấu trúc:** Header Paper back → ô tìm kiếm đang focus → dòng kết quả → danh sách bài phù hợp → trạng thái rỗng tham chiếu.
- **3. Ưu tiên:** từ khóa > kết quả.
- **4. Màu:** giống D01; ô tìm focus viền Cinnabar; kết quả RicePaper.
- **5. Typography:** giống D01; từ khóa nhấn trong chip/nhãn nhỏ.
- **6. Component:** `HeritageTextField`, `PrayerRow`, `HeritageEmptyState`.
- **7. Tương tác:** gõ/xóa từ khóa; chạm kết quả → D03; “Xóa tìm kiếm” đưa về D01.
- **8. Bình thường:** lọc theo title/occasion/summary (như hiện tại); hiển thị số kết quả; không thay đổi dữ liệu gốc.
- **9. Rỗng:** “Không có bài phù hợp” + hướng dẫn xóa/từ khóa khác + nút Xóa tìm kiếm.
- **10. Loading:** tìm kiếm cục bộ tức thời; nếu dữ liệu chưa tải xong, spinner nhẹ.
- **11. Lỗi:** lỗi đọc thư viện → thông báo + thử lại.
- **12. Điện thoại nhỏ:** bàn phím mở không che kết quả đầu; danh sách cuộn; nút xóa rõ.
- **13. Nghiệm thu:** kết quả khớp dữ liệu; trạng thái rỗng rõ; không làm đổi nội dung bài.

### D03 — Đọc văn khấn
- **1. Mục tiêu:** đọc thoải mái nội dung văn khấn, sao chép/chia sẻ.
- **2. Cấu trúc:** Header Paper back + bookmark/share → chip danh mục → tiêu đề + mô tả → thẻ đọc LightPaper có A−/A+ → ghi chú → nút Sao chép/Chia sẻ.
- **3. Ưu tiên:** nội dung bài > tiêu đề/danh mục > sao chép/chia sẻ.
- **4. Màu:** nền HeritagePaper; thẻ đọc LightPaper (không texture mạnh); chữ DeepNavy; tiêu đề/category Cinnabar/Navy; nút sao chép Cinnabar, chia sẻ Navy.
- **5. Typography:** tiêu đề 24–25sp serif; nội dung 15–16sp, line-height 26–28sp; ghi chú 10–11sp; nút 12.5sp.
- **6. Component:** `HeritageTopBar(Paper)`, `HeritageChip`, `PrayerReader`, `SelectionContainer`, `HeritageButton`.
- **7. Tương tác:** cuộn đọc; chọn văn bản; A−/A+ đổi cỡ chữ trong khoảng 14–22sp (đề xuất); sao chép; chia sẻ; bookmark chỉ hiển thị khi có tính năng yêu thích (đề xuất).
- **8. Bình thường:** hiển thị đầy đủ nội dung gốc, không rút gọn; ghi chú thay thế `[ ]`; nút sao chép báo snackbar.
- **9. Rỗng:** không tìm thấy bài → thông báo + quay lại.
- **10. Loading:** thư viện đang tải → spinner nhẹ.
- **11. Lỗi:** lỗi tải thư viện → thông báo + thử lại; sao chép/chia sẻ thất bại → snackbar lỗi.
- **12. Điện thoại nhỏ:** nội dung cuộn toàn trang; A−/A+ nằm trong vùng chạm 48dp; không cắt chữ; nút dưới cùng không bị che.
- **13. Nghiệm thu:** đọc rõ trên nền giấy sáng; không sửa nội dung gốc; sao chép/chia sẻ hoạt động; A−/A+ chỉ thêm khi được duyệt.

---

## NHÓM E — ẢNH LỊCH MÀN HÌNH KHÓA

### E01 — Xem trước ảnh lịch
- **1. Mục tiêu:** xem trước ảnh lịch theo tỷ lệ điện thoại và quyết định đặt khóa/lưu ảnh.
- **2. Cấu trúc:** Header navy back → khung điện thoại preview → tên mẫu/tỷ lệ → ghi chú vùng an toàn → nút Đặt làm màn hình khóa → nút Lưu ảnh → card bật tự động → ghi chú OEM.
- **3. Ưu tiên:** preview > CTA đặt khóa > lưu ảnh > tự động.
- **4. Màu:** header Navy; preview theo mẫu (mặc định Giấy dó cổ điển); nút đặt khóa Cinnabar; lưu ảnh outline; card tự động RicePaper.
- **5. Typography:** tên mẫu 16sp serif; meta 10–10.5sp; nút 13sp.
- **6. Component:** `HeritageTopBar(Navy)`, `WallpaperPreview`, `HeritageButton`, `HeritageCard`, `HeritageSwitch`.
- **7. Tương tác:** back; đặt màn hình khóa → gọi `WallpaperService.generateAndSet`; lưu ảnh → `saveToGallery`; bật/tắt tự động; xem mẫu → E02.
- **8. Bình thường:** preview bitmap 1080×2400 hiện tại (hoặc mẫu mới); trạng thái loading khi tạo ảnh; kết quả thành công/thất bại từ hệ thống.
- **9. Rỗng:** chưa tạo được ảnh → khung giấy + thông báo + nút thử lại; không hiện ảnh giả.
- **10. Loading:** `LinearProgressIndicator`/spinner + “Đang tạo ảnh lịch…”, khóa nút đặt/lưu.
- **11. Lỗi:** thiết bị chặn đặt khóa → thông báo đúng “Thiết bị không cho đặt màn hình khóa. Ảnh đã được lưu.”; lưu thất bại → thông báo lỗi; không báo thành công giả.
- **12. Điện thoại nhỏ:** preview cao ~320–430dp, co theo chiều rộng; nút full width; cuộn nếu cần.
- **13. Nghiệm thu:** ảnh xem trước đúng tỷ lệ; CTA gọi đúng service; trạng thái phản ánh kết quả thật; giữ vùng an toàn đồng hồ khóa.

### E02 — Chọn mẫu ảnh lịch
- **1. Mục tiêu:** chọn giữa các mẫu ảnh lịch cùng thương hiệu.
- **2. Cấu trúc:** Header navy back → lưới 2×2 mẫu có thumbnail/tên/mô tả → nút Dùng mẫu này → ghi chú renderer.
- **3. Ưu tiên:** thumbnail mẫu > chọn > xác nhận.
- **4. Màu:** header Navy; card RicePaper; mẫu chọn viền Cinnabar 2dp + dấu check; nút Cinnabar.
- **5. Typography:** tên mẫu 15sp serif; mô tả 9.5sp.
- **6. Component:** `HeritageTopBar(Navy)`, `TemplateChooserGrid`, `HeritageButton`, `HeritageCard`.
- **7. Tương tác:** chạm thumbnail chọn; “Dùng mẫu này” lưu lựa chọn và quay lại E01/E03; back giữ mẫu cũ.
- **8. Bình thường:** 4 mẫu: Giấy dó cổ điển, Hoàng gia Việt, Đông Sơn, Tối giản cổ điển; chỉ hiển thị mẫu renderer hỗ trợ.
- **9. Rỗng:** nếu chưa có mẫu nào được hỗ trợ → thông báo + dùng mặc định hiện tại.
- **10. Loading:** tạo thumbnail → spinner nhẹ từng ô.
- **11. Lỗi:** tạo thumbnail lỗi → ô giữ chỗ + “Không tạo được ảnh xem trước”; không chọn được mẫu lỗi.
- **12. Điện thoại nhỏ:** lưới 2 cột; thumbnail tỷ lệ 9:16; chữ không tràn.
- **13. Nghiệm thu:** mẫu chọn phản ánh đúng renderer; lưu lựa chọn bền vững; không có mẫu “giả” chưa hỗ trợ.

### E03 — Quản lý ảnh lịch
- **1. Mục tiêu:** xem trạng thái ảnh hiện tại, lần cập nhật gần nhất và thao tác lưu/đặt khóa.
- **2. Cấu trúc:** Header navy back → card preview nhỏ + thông tin mẫu/trạng thái/lần cập nhật → nút Đặt khóa → Lưu ảnh/Đổi mẫu → card trạng thái thao tác → ghi chú kỹ thuật.
- **3. Ưu tiên:** trạng thái hiện tại > hành động > lần cập nhật.
- **4. Màu:** header Navy; preview RicePaper; badge thành công Success, cảnh báo Warning, lỗi Error; CTA Cinnabar.
- **5. Typography:** tiêu đề 16sp serif; giá trị 11.5–12sp; ghi chú 10–10.5sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageChip`, `HeritageButton`.
- **7. Tương tác:** đặt khóa; lưu ảnh; đổi mẫu → E02; back.
- **8. Bình thường:** hiển thị mẫu đang dùng, lần cập nhật gần nhất đọc từ SharedPreferences `daily_wallpaper.last_date` (cần bổ sung accessor), trạng thái thực từ kết quả `WallpaperResult`.
- **9. Rỗng:** chưa có lần cập nhật → “Chưa có lần cập nhật nào”; preview mẫu mặc định.
- **10. Loading:** đang tạo/đặt ảnh → spinner + khóa nút.
- **11. Lỗi:** phân biệt rõ: đặt khóa thất bại nhưng lưu ảnh thành công; lưu ảnh thất bại; không đặt được cả hai. Không hiển thị thành công nếu chưa xong.
- **12. Điện thoại nhỏ:** preview nhỏ 110–130dp; thông tin xếp dọc; nút full width khi cần.
- **13. Nghiệm thu:** mọi trạng thái phản ánh kết quả thật; lần cập nhật đúng dữ liệu; không thay đổi cơ chế lưu/đặt khóa.

### E04 — Cài đặt tự động thay ảnh
- **1. Mục tiêu:** bật/tắt tự động thay ảnh và hiểu rõ lịch trình, trạng thái, giới hạn thiết bị.
- **2. Cấu trúc:** Header navy back → card bật/tắt → card lịch trình (thời điểm, mẫu, trạng thái WorkManager, lần cập nhật, kết quả) → nút Chạy ngay → Đổi mẫu/Xem trước → card hướng dẫn OEM.
- **3. Ưu tiên:** công tắc > trạng thái WorkManager > lần cập nhật > hướng dẫn.
- **4. Màu:** header Navy; card RicePaper/LightPaper; switch bật Success (hoặc Cinnabar theo theme? dùng Success cho trạng thái bật); badge trạng thái Success/Warning; CTA Cinnabar.
- **5. Typography:** tiêu đề 17sp serif; dòng 12sp; meta 9.5–10sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageSwitch`, `HeritageChip`, `HeritageButton`.
- **7. Tương tác:** bật/tắt → `SettingsRepository.setAutoWallpaper` + `WallpaperWorkScheduler.sync`; “Chạy cập nhật ngay” → worker one-time; “Đổi mẫu” → E02; “Xem trước” → E01.
- **8. Bình thường:** hiển thị đúng cấu hình đã lưu, mẫu ảnh, trạng thái WorkManager (cần đọc `WorkManager.getWorkInfosForUniqueWork`), lần cập nhật gần nhất (prefs), kết quả gần nhất.
- **9. Rỗng:** chưa từng chạy → “Chưa có lần cập nhật”; trạng thái WorkManager “Chưa lên lịch”.
- **10. Loading:** đang đọc trạng thái WorkManager → dòng trạng thái “Đang kiểm tra…”.
- **11. Lỗi:** không đọc được trạng thái → “Không xác định” + thử lại; thao tác thất bại → giữ trạng thái cũ và báo lỗi.
- **12. Điện thoại nhỏ:** card cuộn; nút full width; hướng dẫn xuống dòng, không cắt.
- **13. Nghiệm thu:** không thay đổi logic WorkManager; trạng thái thật; hướng dẫn rõ cho Xiaomi/Redmi/POCO; công tắc phản ánh đúng cài đặt.

---

## NHÓM F — CÀI ĐẶT

### F01 — Cài đặt chính
- **1. Mục tiêu:** gom các cài đặt và quyền hệ thống vào một nơi dễ tìm.
- **2. Cấu trúc:** Header navy → nhóm Giao diện → nhóm Ảnh lịch → nhóm Thông báo & quyền → nhóm Dữ liệu & thông tin → Bottom nav active Cài đặt.
- **3. Ưu tiên:** Giao diện/Ảnh lịch > Quyền > Dữ liệu/thông tin.
- **4. Màu:** header Navy; card RicePaper; switch bật Success; badge đã cấp Success, chưa cấp Warning; liên kết Cinnabar/Navy.
- **5. Typography:** tiêu đề nhóm 10sp uppercase; dòng 13sp; mô tả 10.5sp; header 21sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageChipRow`, `HeritageSwitch`, `HeritageBottomBar`.
- **7. Tương tác:** đổi chế độ hiển thị; bật/tắt tự động; đổi mẫu → E02; xem trước → E01; quản lý quyền → F03 / cài đặt hệ thống; cài đặt tự động → E04.
- **8. Bình thường:** trạng thái quyền đọc từ hệ thống; không hiển thị “đang bật” nếu chưa cấp; hiển thị phiên bản thật từ BuildConfig.
- **9. Rỗng:** không áp dụng; nếu thiếu dữ liệu phiên bản, hiển thị “Không xác định”.
- **10. Loading:** đọc trạng thái quyền khi quay lại màn hình; không cần spinner toàn trang.
- **11. Lỗi:** mở cài đặt hệ thống thất bại → snackbar hướng dẫn mở thủ công; không báo đã cấp quyền nếu chưa.
- **12. Điện thoại nhỏ:** các nhóm xếp dọc, cuộn; nút quyền full width khi cần; bottom nav 5 tab.
- **13. Nghiệm thu:** mọi trạng thái quyền đúng thực tế; các lối điều hướng hoạt động; không thêm tính năng chưa có như sao lưu.

### F02 — Cài đặt giao diện
- **1. Mục tiêu:** chọn Sáng/Tối/Theo hệ thống và thấy trước kết quả.
- **2. Cấu trúc:** Header navy back → 3 card lựa chọn có preview → card nguyên tắc dark mode → ghi chú lưu ngay.
- **3. Ưu tiên:** preview > lựa chọn > giải thích.
- **4. Màu:** header Navy; card RicePaper; lựa chọn đang chọn viền Cinnabar + check đỏ son; preview sáng/tối đúng token.
- **5. Typography:** tên lựa chọn 17sp serif; mô tả 10.5sp; tiêu đề 21sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageChip`, `HeritageRadioCard`.
- **7. Tương tác:** chạm card chọn ngay; `SettingsRepository.setThemeMode`; back quay lại F01; áp dụng tức thì toàn app.
- **8. Bình thường:** “Theo hệ thống” là mặc định; lựa chọn hiện tại có dấu check; preview phản ánh đúng token light/dark.
- **9. Rỗng:** không.
- **10. Loading:** không.
- **11. Lỗi:** lưu thất bại (hiếm) → giữ lựa chọn cũ, thông báo nhẹ.
- **12. Điện thoại nhỏ:** 3 card xếp dọc; preview co theo bề rộng; chữ không cắt.
- **13. Nghiệm thu:** áp dụng đúng Sáng/Tối/Theo hệ thống; dark mode không đảo màu máy móc; lưu bền vững.

### F03 — Thông báo & quyền
- **1. Mục tiêu:** hiển thị đúng trạng thái quyền thông báo và báo thức chính xác, mở cài đặt hệ thống khi thiếu.
- **2. Cấu trúc:** Header navy back → card Quyền thông báo → card Báo thức chính xác → card Nhắc sự kiện/ngày giỗ → card 4 trạng thái quyền → ghi chú OEM.
- **3. Ưu tiên:** quyền thông báo > quyền báo thức > giải thích.
- **4. Màu:** header Navy; card RicePaper; đã cấp Success, chưa cấp Warning, bị hạn chế Error; nút Navy/Cinnabar.
- **5. Typography:** tiêu đề 17sp serif; trạng thái chip 9.5sp; mô tả 10.5–11sp.
- **6. Component:** `HeritageTopBar(Navy)`, `HeritageCard`, `HeritageChip`, `PermissionRow`, `HeritageButton`.
- **7. Tương tác:** “Mở cài đặt thông báo” → `Settings.ACTION_APP_NOTIFICATION_SETTINGS` hoặc xin quyền Android 13; “Cho phép báo thức” → `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`; quay lại → cập nhật trạng thái qua `ON_RESUME`.
- **8. Bình thường:** 4 trạng thái quyền: chưa yêu cầu, đã từ chối, đã cấp, bị hệ thống hạn chế; không báo đã cấp khi chưa.
- **9. Rỗng:** không áp dụng.
- **10. Loading:** đang kiểm tra trạng thái → “Đang kiểm tra…” thay vì đoán.
- **11. Lỗi:** mở cài đặt hệ thống thất bại → hướng dẫn đường đi thủ công; không giả lập trạng thái đã cấp.
- **12. Điện thoại nhỏ:** card cuộn; nút full width; ghi chú Xiaomi/Redmi/POCO xuống dòng.
- **13. Nghiệm thu:** trạng thái quyền khớp hệ thống; mở đúng màn hình cài đặt; không thay đổi logic nhắc nhở.

---

## Ma trận truy vết màn hình → mockup → route

| Screen | Mockup | Route hiện tại / đề xuất |
|---|---|---|
| A01 | `mockups/calendar/01-calendar-month.svg` | `calendar` |
| A01-Dark | `mockups/calendar/05-calendar-dark.svg` | biến thể theme của `calendar` |
| A02 | `mockups/calendar/02-month-picker.svg` | dialog trong `calendar` |
| A03 | `mockups/calendar/03-day-detail.svg` | `day/{date}` |
| A04 | `mockups/calendar/04-holiday-detail.svg` | dialog/sheet trong `day/{date}` |
| B01 | `mockups/family/01-family-overview.svg` | mode `overview` trong `family` (đề xuất) |
| B02 | `mockups/family/02-family-tree.svg` | mode `tree` trong `family` |
| B03 | `mockups/family/03-member-list.svg` | mode `list` trong `family` |
| B04 | `mockups/family/04-member-detail.svg` | `member/{memberId}` |
| B05 | `mockups/family/05-member-add.svg` | `member/edit/new` |
| B06 | `mockups/family/06-member-edit.svg` | `member/edit/{memberId}` |
| B07 | `mockups/family/07-family-empty.svg` | trạng thái rỗng của `family` |
| C01 | `mockups/events/01-events-list.svg` | `events` |
| C02 | `mockups/events/02-event-detail.svg` | `event/{eventId}` (đề xuất) |
| C03 | `mockups/events/03-event-add.svg` | `event/edit` |
| C04 | `mockups/events/04-event-edit.svg` | `event/edit?eventId=` |
| D01 | `mockups/prayers/01-prayer-library.svg` | `prayers` |
| D02 | `mockups/prayers/02-prayer-search.svg` | trạng thái tìm kiếm trong `prayers` |
| D03 | `mockups/prayers/03-prayer-detail.svg` | `prayer/{prayerId}` |
| E01 | `mockups/wallpaper/01-wallpaper-preview.svg` | `wallpaper` |
| E02 | `mockups/wallpaper/02-wallpaper-templates.svg` | sheet/màn hình con của `wallpaper` (đề xuất) |
| E03 | `mockups/wallpaper/03-wallpaper-manage.svg` | trạng thái quản lý trong `wallpaper` |
| E04 | `mockups/wallpaper/04-auto-wallpaper-settings.svg` | `settings/wallpaper` (đề xuất) |
| F01 | `mockups/settings/01-settings.svg` | `settings` |
| F02 | `mockups/settings/02-appearance.svg` | `settings/appearance` (đề xuất) |
| F03 | `mockups/settings/03-permissions.svg` | `settings/permissions` (đề xuất) |
