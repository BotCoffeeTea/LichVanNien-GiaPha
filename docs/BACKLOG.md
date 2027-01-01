# Backlog

## Tính năng còn lại

- [ ] **Sao lưu và phục hồi dữ liệu gia phả/sự kiện** (R5, R7)
  Xuất một tệp JSON qua share sheet, nhập lại có xác nhận và kiểm tra trùng id.
- [x] **Cắt ảnh lịch theo tỉ lệ màn hình** (R10)
  Đã có bộ chọn tỉ lệ 9:20 (mặc định), 9:16, 19.5:9 và 20:9 ngay trên màn Ảnh lịch kèm kích thước thật; ảnh xem trước, ảnh lưu vào thư viện và ảnh đặt màn hình khóa đều xuất đúng khung, nền và chữ không bị kéo giãn; lựa chọn được lưu lại.
- [ ] **Nhắc giỗ từ thành viên gia phả** (R5, R7)
  Khi thành viên có ngày mất, tạo nhanh sự kiện giỗ âm lịch và chọn người được nhắc.
- [x] **Tìm kiếm và lọc nâng cao** (R6, R7, R9)
  Đã có lọc thành viên theo giới/đã mất/đời (chọn một hoặc nhiều đời I–XII, có chip "Tất cả") và khoảng năm sinh (từ năm – đến năm, bỏ trống để bỏ qua), kết hợp ô tìm kiếm và lọc Chi, có dòng đếm thành viên khớp và nút xóa mọi bộ lọc; lọc sự kiện theo trạng thái/loại/tháng, lọc văn khấn theo dịp.
- [x] **Widget lịch âm 4×2** (R1, R2)
  Đã có widget màn hình chính 4×2 (RemoteViews): ngày Dương lớn, thứ, ngày Âm, Can Chi ngày/tháng, lễ/sự kiện gần nhất; chạm mở app; tự cập nhật khi sang ngày mới, đổi giờ/múi giờ, khởi động lại máy, đổi dữ liệu sự kiện.
- [ ] **Xuất cây gia phả thành ảnh/PDF** (R6)
  Chia sẻ cây nhiều thế hệ với tiêu đề dòng họ và ngày lập.
- [x] **Danh sách lễ, sự kiện và ngày giỗ trong tháng** (R1, R2, R5)
  Từ màn Lịch mở danh sách theo tháng đang xem: gom theo ngày, hiện ngày Dương, thứ, ngày Âm kèm Can Chi, từng mục có nhãn loại (Ngày lễ / Sự kiện / Ngày giỗ) và giờ nhắc; có số liệu tóm tắt, nút chuyển tháng trước/sau, nút về tháng hiện tại, trạng thái rỗng có minh họa chùa và chạm ngày mở Chi tiết ngày; dữ liệu lấy thật từ lịch, sự kiện và Sổ Giỗ, không cần mạng.
- [x] **Ngày giỗ Sổ Giỗ trong mục Sắp tới** (R2, R5)
  Mục "Sắp tới" ở màn Lịch gộp thêm ngày giỗ sắp tới từ Sổ Giỗ đã nhập cùng sự kiện và ngày lễ, sắp xếp theo ngày, ghi rõ nhãn "Ngày giỗ" và số ngày còn lại; chạm dòng mở thẳng Chi tiết ngày; Sổ Giỗ chỉ đọc, không sửa, không cần mạng.
- [x] **Tạo nhắc giỗ từ hồ sơ thành viên** (R5, R7)
  Hồ sơ thành viên đã mất có ngày giỗ âm lịch có nút "Tạo nhắc giỗ": tạo hoặc cập nhật sự kiện lặp hằng năm âm lịch "Giỗ <tên thành viên>" trong tab Sự kiện đúng ngày/tháng giỗ và giờ nhắc Sổ Giỗ, lưu cục bộ, đặt lịch nhắc thật, làm mới thanh màn hình khóa và widget, và báo rõ nếu sự kiện đã tồn tại thay vì tạo trùng.
- [x] **Chia sẻ ảnh lịch vừa tạo** (R10)
  Màn Ảnh lịch có nút "Chia sẻ ảnh" ghi ảnh lịch đang xem (đúng mẫu và tỷ lệ đang chọn) thành PNG trong bộ nhớ đệm ứng dụng rồi mở bảng chia sẻ Android qua FileProvider, không cần mạng; nếu không có ứng dụng nhận ảnh thì báo rõ và giữ nguyên ảnh hiện tại.
- [x] **Tìm kiếm không dấu trong Gia phả và Văn khấn** (R6, R7)
  Ô tìm kiếm thành viên Gia phả và hai ô tìm kiếm Văn khấn (sớ khấn hiện đại và 88 bài cổ văn) dùng chuẩn hóa bỏ dấu tiếng Việt, đổi đ/Đ thành d và bỏ qua hoa/thường; gõ không dấu vẫn tìm ra tên/bài có dấu, kết quả lọc, số đếm và dữ liệu gốc giữ nguyên.
- [x] **Ngày giỗ Sổ Giỗ trên widget 4×2** (R1, R2, R5)
  Widget lịch âm 4×2 đọc thêm Sổ Giỗ cục bộ và tính ngày giỗ gần nhất cùng sự kiện và ngày lễ hiện có, hiển thị tên ngày giỗ kèm số ngày còn lại khi gần hơn; tự cập nhật khi Sổ Giỗ thay đổi, qua ngày mới, đổi giờ/múi giờ hoặc khởi động lại máy; không sửa Sổ Giỗ, không cần mạng.
- [x] **Tạo nhắc sinh nhật từ hồ sơ thành viên** (R5, R7)
  Hồ sơ thành viên còn sống có ngày/tháng sinh có nút "Tạo nhắc sinh nhật": tạo hoặc cập nhật sự kiện lặp hằng năm dương lịch "Sinh nhật <tên thành viên>" đúng ngày/tháng sinh và giờ nhắc mặc định 08:00 trong tab Sự kiện, lưu cục bộ, đặt lịch nhắc thật, làm mới thanh màn hình khóa và widget, và báo rõ nếu sự kiện đã tồn tại thay vì tạo trùng.
- [x] **Tìm kiếm không dấu cho Sự kiện và Sổ Giỗ** (R6, R7)
  Màn Sự kiện và màn Sổ Giỗ có ô tìm theo tên và ghi chú dùng chung chuẩn hóa tiếng Việt không dấu, bỏ qua hoa/thường; kết hợp với bộ lọc loại/tháng hoặc nhãn Sổ Giỗ hiện có, có dòng đếm kết quả khớp và nút xóa nhanh từ khóa; dữ liệu gốc không thay đổi.
- [x] **Chia sẻ danh sách Lễ & Giỗ trong tháng** (R1, R5)
  Màn "Lễ & Giỗ trong tháng" có nút "Chia sẻ danh sách" tạo văn bản của đúng tháng đang xem (dòng tóm tắt số ngày lễ/sự kiện/ngày giỗ, từng ngày kèm ngày Dương, thứ, ngày Âm có chữ nhuận và Can Chi, tên mục kèm nhãn loại và giờ nhắc) rồi mở bảng chia sẻ văn bản của Android, không cần mạng; nếu không có ứng dụng nhận thì báo rõ bằng thanh thông báo và giữ nguyên tháng đang xem cùng dữ liệu.

## Kiểm tra trên thiết bị (on-device QA)

Chưa chạy trên máy thật trong môi trường hiện tại (không có thiết bị/emulator); CI chỉ build APK và chạy unit test JVM. Khi có máy Xiaomi/Redmi/POCO chạy Android 13, làm theo thứ tự sau:

- [ ] Cài APK debug, mở app: nền giấy dó hiển thị, thanh trên navy, 5 tab dưới (Lịch, Gia phả, Sự kiện, Văn khấn, Cài đặt), không có chữ tràn.
- [ ] **Lịch**: chuyển tháng bằng ‹ ›, mở hộp chọn tháng/năm, chọn ngày và xem thẻ "Ngày đang chọn"; nút camera mở màn ảnh lịch; "Sắp tới" chỉ hiện dữ liệu thật.
- [ ] **Chi tiết ngày**: thẻ ngày lễ mở hộp "Ngày lễ"; "Giờ hoàng đạo" và gợi ý văn khấn mở đúng bài; "‹ Ngày trước"/"Ngày sau ›" đổi ngày liền mạch.
- [ ] **Gia phả**: trạng thái rỗng hiện minh họa chùa; thêm thành viên đầu tiên; cây gia phả không tràn nhãn, zoom +/− và "Toàn cảnh" hoạt động; danh sách lọc Nam/Nữ/Đã mất; "Xem vị trí trong cây gia phả" từ hồ sơ mở đúng cây.
- [ ] **Trình sửa thành viên**: không cho chọn cha/mẹ tạo vòng lặp; nút Hủy/Lưu nằm trên bàn phím khi bàn phím mở; xóa thành viên có hộp xác nhận.
- [ ] **Sự kiện**: thêm sự kiện dương lịch và âm lịch, đặt nhắc trước/giờ nhắc, bật/tắt switch trên thẻ; chi tiết sự kiện sửa và xóa được; sau khi lưu kiểm tra thông báo thật.
- [ ] **Văn khấn**: tìm theo từ khóa, lọc theo dịp, mở chi tiết, đổi cỡ chữ A−/A+, sao chép và chia sẻ qua ứng dụng khác.
- [ ] **Lịch màn hình khóa**: bật "Lịch trên màn hình khóa" ở màn Ảnh lịch hoặc Cài đặt; thanh thông báo công khai hiển thị Thứ, ngày Dương, ngày Âm kèm Can Chi và đếm ngược lễ/giỗ trên màn hình khóa, im lặng, không tốn pin; sửa ngày giỗ/sự kiện thì thanh cập nhật ngay; qua ngày mới tự đổi ngày; tắt công tắc thì thanh biến mất.
- [ ] **Ảnh lịch**: xem trước đúng mẫu đang chọn, "Đổi mẫu ảnh" hiện 4 ảnh xem trước thật, "Dùng mẫu này" đổi mẫu; "Đặt làm màn hình khóa" xin quyền đặt hình nền; "Lưu ảnh vào thư viện" lưu vào MediaStore.
- [ ] **Tự động đổi ảnh**: bật switch, "Chạy cập nhật ngay" cập nhật trạng thái thật; trên Xiaomi bật Tự khởi động và tắt tối ưu pin để WorkManager chạy sau reboot.
- [ ] **Quyền**: cấp/từ chối quyền thông báo Android 13, cấp "Báo thức chính xác", trạng thái đổi đúng sau khi quay lại app.
- [ ] **Văn khấn**: mở tab Văn khấn, xem 19 bài sớ khấn hiện đại, mở một bài, điền hồ sơ, soạn/in A4; xem 88 bài văn khấn cổ, tìm kiếm/lọc; mở các tab Phong Tục, Cách Thờ, Thọ Mai Lễ, Mẹo Vặt và đọc chi tiết.
- [ ] **Gia Tiên – Sổ Giỗ**: thêm/sửa/xóa ngày giỗ, chọn nhãn sổ, xuất/nhập sao lưu JSON, đặt giờ nhắc và kiểm tra thông báo giỗ.
- [ ] **Gia Tiên – Gia Phả**: tạo cây mẫu/đặt lại cây, thêm/sửa/xóa thành viên, xem hồ sơ và vai vế, xuất/nhập JSON/CSV, xem Tranh Phả Đồ, đổi họ nội/ngoại và miền.
- [ ] **Văn khấn gợi ý từ Lịch**: trong Chi tiết ngày bấm thẻ văn khấn gợi ý, xác nhận mở đúng bài sớ khấn tương ứng.
- [ ] **Giao diện**: đổi Sáng/Tối/Theo hệ thống, khởi động lại app vẫn giữ lựa chọn; nền giấy chỉ ở chế độ Sáng.
- [ ] **Dữ liệu**: thêm/sửa/xóa thành viên, sự kiện và khởi động lại app vẫn còn nguyên; không có dữ liệu tự bịa thêm.
- [ ] **Sao lưu Sự kiện**: ở Cài đặt (thẻ Dữ liệu) và màn Sự kiện, Xuất sự kiện tạo tệp JSON qua trình chọn tài liệu (gồm cả sự kiện đã tắt); Nhập sự kiện kiểm tra tệp, hiện hộp xác nhận, báo rõ thêm mới/cập nhật/bỏ qua; tệp sai định dạng báo lỗi và không làm thay đổi dữ liệu hiện có.
- [ ] **Widget 4×2**: thêm widget từ trình chọn widget của màn hình chính, thấy ngày Dương lớn, thứ, ngày Âm, Can Chi ngày/tháng và lễ/sự kiện gần nhất; chạm mở app; đổi ngày/giờ/múi giờ hoặc sửa sự kiện thì widget cập nhật; khởi động lại máy widget vẫn đúng.
- [ ] **Tùy chọn thanh lịch màn hình khóa**: ở mục Lịch trên màn hình khóa của màn Ảnh lịch, xem trước thanh lịch hôm nay; tắt/bật dòng Âm lịch, dòng đếm ngược, dấu (nhuận) thì bản xem trước và thông báo đang hiển thị đổi ngay; ấn đỏ Thứ/ngày Dương luôn còn; tắt app mở lại và qua ngày mới vẫn giữ lựa chọn.
- [ ] **Lọc Sự kiện theo tháng**: ở màn Sự kiện, chip "Tháng này" chọn nhanh tháng hiện tại, chip "Chọn tháng" mở hộp chọn tháng/năm (mặc định mọi tháng), có nút xóa lọc tháng; danh sách chỉ còn sự kiện có ngày diễn ra tới trong tháng đó (kể cả lặp hằng năm); không có kết quả thì báo rõ tháng đang lọc và có nút xóa lọc; rời màn rồi quay lại thì về mọi tháng, dữ liệu sự kiện không đổi.
- [ ] **Tỷ lệ ảnh lịch**: ở màn Ảnh lịch, chọn lần lượt 9:16, 19.5:9, 20:9 và trở lại 9:20; ngay dưới bộ chọn hiện đúng "Kích thước thật" (1080 × 1920 px, 2340 × 1080 px, 2400 × 1080 px, 1080 × 2400 px); ảnh xem trước đổi đúng khung ngang/dọc, nền và chữ không bị kéo giãn (khung ngang có nền phủ và thẻ lịch căn giữa viền đỏ); "Lưu ảnh vào thư viện" và "Đặt làm màn hình khóa" xuất đúng kích thước thật đã chọn; đóng mở lại app vẫn giữ tỷ lệ đã chọn.
- [ ] **Lễ, sự kiện và ngày giỗ trong tháng**: ở màn Lịch chọn một tháng rồi mở "Lễ & Giỗ trong tháng"; hàng tóm tắt và các thẻ ngày khớp đúng ngày lễ, sự kiện đang bật và ngày giỗ thật trong Sổ Giỗ (kể cả giỗ ngày 30 Âm lịch rơi vào ngày 29 khi tháng thiếu); mỗi thẻ có số ngày, thứ, ngày Âm kèm Can Chi, nhãn loại và giờ nhắc; mũi tên chuyển tháng trước/sau và nút "Tháng này" hoạt động; chạm thẻ mở đúng Chi tiết ngày; tháng rỗng hiện minh họa chùa, câu "Tháng này chưa có ngày lễ hay sự kiện nào." và nút "Về tháng này".
- [ ] **Lọc thành viên Gia phả theo đời và năm sinh**: trong tab Gia phả (suite Gia Tiên), thấy hàng chip "Tất cả" và I–XII chọn được nhiều đời, hai ô "Từ năm sinh"/"Đến năm sinh" chỉ nhận số và bỏ trống để bỏ qua; kết hợp với ô tìm kiếm, chip Hiện tiền/Tiên nhân và lọc Chi; dòng "Hiển thị X/Y thành viên" đổi đúng theo bộ lọc đang chọn; nút "Xóa mọi bộ lọc" xóa nhanh mọi điều kiện (kể cả trong trạng thái rỗng); thử với cả Cây Mẫu 4 Đời và cây nhập từ tệp, dữ liệu cây không bị thay đổi.
- [ ] **Ngày giỗ Sổ Giỗ trong Sắp tới**: nhập một ngày giỗ trong Sổ Giỗ rồi mở màn Lịch, mục "Sắp tới" hiện thêm dòng ngày giỗ đó cùng sự kiện/ngày lễ, đúng thứ tự ngày, có nhãn "Ngày giỗ" và số ngày còn lại (hôm nay hiện "Hôm nay"); chạm dòng mở đúng Chi tiết ngày; sửa Sổ Giỗ xong quay lại Lịch thì dòng cập nhật; không tạo ngày giỗ giả khi Sổ Giỗ trống.
- [ ] **Tạo nhắc giỗ từ hồ sơ thành viên**: mở hồ sơ một thành viên đã mất có ngày giỗ âm lịch, bấm "Tạo nhắc giỗ"; hộp kết quả báo đã tạo sự kiện "Giỗ <tên>" trong tab Sự kiện kèm ngày/tháng Âm lịch và giờ nhắc; mở tab Sự kiện thấy sự kiện lặp hằng năm âm lịch đúng ngày/tháng; bấm "Tạo nhắc giỗ" lần nữa thì báo sự kiện đã tồn tại, cập nhật không tạo trùng; sửa tên thành viên rồi bấm lại vẫn cập nhật đúng sự kiện cũ; kiểm tra lịch nhắc thật trên thiết bị.
- [ ] **Chia sẻ ảnh lịch**: ở màn Ảnh lịch, chọn lần lượt các mẫu và tỷ lệ rồi bấm "Chia sẻ ảnh"; bảng chia sẻ Android mở ra với tệp PNG đúng ảnh đang xem và đúng kích thước tỷ lệ đã chọn; thử chia sẻ sang ứng dụng nhận ảnh và kiểm tra tệp nhận được; trên thiết bị không có ứng dụng nhận ảnh phải báo rõ và ảnh xem trước vẫn giữ nguyên.
- [ ] **Tìm kiếm không dấu trong Gia phả và Văn khấn**: ở tab Gia phả gõ "nguyen van binh" vẫn ra "Nguyễn Văn Bình" và dòng đếm khớp đúng; ở Văn khấn gõ không dấu vào ô tìm bài sớ khấn hiện đại và ô tìm trong 88 bài văn khấn cổ đều ra bài có dấu tương ứng, số đếm khớp, không làm đổi dữ liệu gốc; thử cả chữ hoa và đ/Đ.
- [ ] **Widget 4×2 với Sổ Giỗ**: thêm widget 4×2, nhập một ngày giỗ trong Sổ Giỗ gần hơn ngày lễ/sự kiện sắp tới thì widget hiện tên ngày giỗ kèm số ngày còn lại; sửa/xóa ngày giỗ đó thì widget cập nhật ngay; qua ngày mới, đổi giờ/múi giờ hoặc khởi động lại máy widget vẫn đúng; Sổ Giỗ gốc không bị thay đổi.
- [ ] **Tạo nhắc sinh nhật từ hồ sơ thành viên**: mở hồ sơ một thành viên còn sống có ngày/tháng sinh, bấm "Tạo nhắc sinh nhật"; hộp kết quả báo đã tạo sự kiện "Sinh nhật <tên>" trong tab Sự kiện đúng ngày/tháng sinh và giờ nhắc 08:00; mở tab Sự kiện thấy sự kiện lặp hằng năm dương lịch; bấm lần nữa báo sự kiện đã tồn tại, cập nhật không tạo trùng; sửa tên thành viên rồi bấm lại vẫn cập nhật đúng sự kiện cũ; thử ngày sinh 29/2 và kiểm tra lịch nhắc thật trên thiết bị.
- [ ] **Tìm kiếm không dấu cho Sự kiện và Sổ Giỗ**: ở màn Sự kiện gõ không dấu vào ô tìm mới vẫn ra sự kiện có dấu theo cả tên và ghi chú, kết hợp đúng với bộ lọc loại/tháng hiện có; dòng "Khớp X/Y sự kiện" cập nhật đúng và nút "Xóa từ khóa" xóa nhanh từ khóa. Ở tab Sổ Giỗ, ô tìm theo tên/ghi chú lọc đúng cùng lọc nhãn, dòng "Khớp X/Y ngày giỗ" đúng, nút "Xóa từ khóa" hoạt động cả khi danh sách rỗng; dữ liệu gốc không đổi.
- [ ] **Sự kiện biên**: sự kiện hằng năm ngày 29/2 hiển thị và nhắc vào 28/2 ở năm không nhuận; sự kiện âm lịch ngày 30 vào tháng thiếu 30 ngày hiển thị và nhắc vào ngày 29, khớp nhau giữa lịch, chi tiết ngày và thông báo.
- [ ] **Chia sẻ danh sách Lễ & Giỗ trong tháng**: ở màn "Lễ & Giỗ trong tháng", chọn một tháng có ngày lễ, sự kiện và ngày giỗ rồi bấm "Chia sẻ danh sách"; bảng chia sẻ Android mở ra với văn bản đúng tháng đang xem, gồm dòng tóm tắt số ngày lễ/sự kiện/ngày giỗ, từng ngày có ngày Dương, thứ, ngày Âm kèm chữ nhuận và Can Chi, tên từng mục kèm nhãn loại và giờ nhắc; thử chia sẻ sang ứng dụng ghi chú/tin nhắn và kiểm tra nội dung nhận được, không cần mạng; chuyển sang tháng khác rồi chia sẻ lại phải ra đúng tháng mới; tháng rỗng chia sẻ dòng "Tháng này chưa có ngày lễ hay sự kiện nào."; trên thiết bị không có ứng dụng nhận văn bản phải báo rõ bằng thanh thông báo và tháng đang xem cùng dữ liệu vẫn giữ nguyên.
- [ ] **Qua ngày mới khi app còn mở nền**: để app ở tab Lịch/Sự kiện/Ảnh lịch qua đêm rồi mở lại, ngày hôm nay, tháng đang xem, danh sách sự kiện và ảnh xem trước phải tự cập nhật sang ngày mới.
