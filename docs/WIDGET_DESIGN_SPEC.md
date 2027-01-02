# Widget Design Specification — Lịch Vạn Niên & Gia Phả Việt

**Repository:** https://github.com/BotCoffeeTea/LichVanNien-GiaPha
**Branch được khảo sát:** `Main`
**Phiên bản tài liệu:** 1.0
**Phong cách đã chọn:** C — Material 3 hiện đại + di sản lịch Việt
**Phạm vi:** Widget Android 2×2, 4×2 kiểu A, 4×2 kiểu B và 4×4.

> Tài liệu này là đặc tả thiết kế và triển khai cho AI coding agent. Nó không khẳng định mã nguồn đã được sửa. Agent phải mở repository, đọc mã hiện tại và triển khai trong working tree của người dùng.

---

## 1. Kết quả khảo sát repository và nguyên tắc tích hợp

README của dự án mô tả ứng dụng Android native, package `com.lichvannien.giapha`, Android 8.0/API 26+, JDK 17, Kotlin 2.0, Jetpack Compose Material 3. Dự án đã có widget lịch âm 4×2; dữ liệu cá nhân được lưu cục bộ, gồm `events.json`, `lv_anniversary_book_v1.json`, `lv_family_genealogy_v1.json`. Lõi lịch nằm trong `core/calendar`, sự kiện trong `core/events`, dữ liệu/repository trong `data`, widget hiện có trong `widget`.

`AGENTS.md` yêu cầu:
- Giữ package root `com.lichvannien.giapha`.
- Ngày dương dùng `java.time.LocalDate`; ngày lưu JSON theo ISO; ngày âm dùng `LunarDate`.
- Repository phát `StateFlow`; thao tác ghi là suspend.
- Không thêm framework DI; đăng ký dependency tại `AppContainer`.
- UI tiếng Việt, code/comment tiếng Anh; mỗi file dưới 800 dòng.
- Chạy unit test, assemble, lint, detekt và ktlint.

`DESIGN.md` hiện định nghĩa sẵn hệ token:
| Token            | Light     | Dark      |
| ---------------- | --------- | --------- |
| background       | `#F7F2E8` | `#101713` |
| surface          | `#FFFDF8` | `#1A241E` |
| primary          | `#2F6B55` | `#8FC9AC` |
| secondary        | `#B8863B` | `#E2C28A` |
| tertiary         | `#B4553C` | `#E6A08E` |
| onSurfaceVariant | `#66736A` | `#A9B5AC` |

Typography hiện có: display serif, số ngày lớn 64–70sp; body sans 14–16sp. Shape: 14/20/26/32dp. Spacing: 8/10/14/16/18/24dp. Design rule: nền giấy gạo, mực xanh ngọc, điểm đồng; không dùng gradient ngoài hero wash đã được cho phép; không dùng emoji icon.

**Nguyên tắc bắt buộc:** trước khi sửa, đọc `AGENTS.md`, `DESIGN.md`, `docs/architecture.md`, `docs/BACKLOG.md`, toàn bộ package `widget/`, manifest, provider/receiver, layout/resources và các repository/model thực tế. Không giả định tên class/API, cơ chế widget (RemoteViews, Glance hay custom) hoặc cấu trúc file từ tài liệu này. Nâng cấp widget hiện có thay vì tạo hệ thống lịch thứ hai.

## 2. Mục tiêu sản phẩm

Tạo bốn biến thể widget, hoạt động offline và dùng chung một nguồn dữ liệu:
1. `2×2`: đồng hồ hệ thống, thứ, ngày dương, ngày âm, tối đa 2 sự kiện gần nhất.
2. `4×2 A`: thông tin ngày + Can Chi + Tiết Khí + lịch tháng mini + tối đa 3 sự kiện.
3. `4×2 B`: thông tin ngày ở hàng đầu, lịch tháng là trọng tâm, tối đa 3 sự kiện ở dưới.
4. `4×4`: tổng hợp chi tiết ngày, Can Chi, Tiết Khí, lịch tháng và tối đa 3 sự kiện.

Các nhãn `2×2`, `4×2`, `4×4` là kích thước mục tiêu theo cell của launcher, không phải pixel cố định. Android launcher có thể cấp kích thước thực khác nhau. Widget phải co giãn, xử lý resize và không cắt chữ.

## 3. Design direction C

### 3.1 Ngôn ngữ hình ảnh
- Nền giấy ngà, mặt thẻ sạch và tương phản cao.
- Xanh ngọc làm màu cấu trúc: tiêu đề, vùng sự kiện, trạng thái chọn.
- Vàng đồng chỉ dùng làm nhấn: ngày hôm nay, viền mảnh, dấu phân cách.
- Đỏ gạch dùng có kiểm soát cho cảnh báo/sự kiện nổi bật.
- Họa tiết Việt (sen, mây, tre, mái đình, núi/sông) chỉ ở góc hoặc vùng nền trống; không đặt dưới chữ nhỏ.
- Bố cục, khoảng cách, chip, card và hierarchy theo Material 3.
- Không dùng emoji. Dùng vector/icon assets đồng bộ với icon system hiện hữu.
- Không dùng hình nền phong cảnh dày đặc trong mọi widget; ưu tiên 1 chi tiết trang trí nhỏ ở 4×4 và 4×2, giảm tối đa ở 2×2.

### 3.2 Màu sắc
Dùng token đã có trong `ui/theme/Color.kt` làm nguồn chân lý. Không tạo palette thứ hai. Nếu cần token widget bổ sung, định nghĩa semantic token ánh xạ về token hiện hữu:
- `widgetBackground` → background.
- `widgetSurface` → surface.
- `widgetPrimary` → primary.
- `widgetAccent` → secondary.
- `widgetEvent` → tertiary.
- `widgetMeta` → onSurfaceVariant.
- `widgetToday` → secondary với foreground có độ tương phản đạt yêu cầu.

Dark mode dùng token dark hiện hữu; không đảo màu thủ công trong từng view.

### 3.3 Typography
- Đồng hồ: sans/medium hoặc bold, ưu tiên dễ đọc; không dùng display serif cho đồng hồ.
- Ngày dương nổi bật: 20–26sp ở 4×4; 16–20sp ở 4×2; rút gọn hợp lý ở 2×2.
- Ngày âm: 14–18sp tùy kích thước.
- Can Chi/Tiết Khí: 12–14sp.
- Sự kiện: tối thiểu 12sp ở widget nhỏ; 13–14sp ở widget lớn.
- Dùng font scale hệ thống; khi font lớn, giảm chi tiết phụ theo thứ tự ưu tiên thay vì cắt nội dung chính.

### 3.4 Shape và spacing
Dùng shape token hiện hữu (14/20/26/32dp) theo kích thước. Padding trong: 8–16dp tùy diện tích. Viền 1dp hoặc elevation/shadow nhẹ; tránh đồng thời viền dày và shadow mạnh.

## 4. Wireframe và thứ tự nội dung

### 4.1 Widget 2×2 — Compact day card

```text
┌────────────────────────────┐
│           13:12            │
│          Thứ Bảy           │
│ ────────────────────────── │
│ DƯƠNG LỊCH       ÂM LỊCH   │
│     02              25     │
│  Tháng 01        Tháng 11  │
│    2027          Bính Ngọ  │
│ ────────────────────────── │
│ SỰ KIỆN SẮP TỚI            │
│ 04/01  Ngày truyền thống   │
│ 11/01  Giỗ Ông nội         │
└────────────────────────────┘
```

**Ưu tiên khi không đủ chỗ:** đồng hồ → thứ/ngày dương → ngày âm → tối đa 2 sự kiện. Không hiển thị Can Chi/Tiết Khí/lịch tháng trong biến thể này. Nếu không có sự kiện, thay danh sách bằng “Chưa có sự kiện sắp tới”.

### 4.2 Widget 4×2 A — Day + almanac + mini month

```text
┌───────────────────────────────────────────────────────────────┐
│          13:12             ┌─── THÁNG 01/2027 ───┐            │
│         Thứ Bảy            │ T2 T3 T4 T5 T6 T7 CN│            │
│ DƯƠNG LỊCH    ÂM LỊCH      │ ... ngày âm nhỏ ... │            │
│     02          25         │  hôm nay được nhấn  │            │
│ Tháng 01      Tháng 11     │                     │            │
│    2027       Bính Ngọ     │                     │            │
│ Ngày Tân Tỵ, Tháng Canh Tý │                     │            │
│ Tiết khí: Đông Chí         └─────────────────────┘            │
│            ──────────────────────────────────────             │
│ 04/01 Ngày truyền thống | 11/01 Giỗ Ông nội | 22/01 Sinh nhật │
└───────────────────────────────────────────────────────────────┘
```

**Đặc điểm:** thông tin ngày ở trái, Can Chi/Tiết Khí ở vùng giữa, lịch tháng bên phải. Thanh sự kiện cuối widget hiển thị tối đa 3 sự kiện, có thể xuống 2 dòng khi chiều rộng thực nhỏ. Không dùng ticker chuyển động liên tục.

### 4.3 Widget 4×2 B — Month-first

```text
┌───────────────────────────────────────────────────────────────┐
│ 13:12   Thứ Bảy  02/01/2027   CAN CHI: Bính Ngọ                │
│         25/11 Bính Ngọ          TIẾT KHÍ: Đông Chí             │
│ ┌────────────────────── THÁNG 01/2027 ───────────────────────┐ │
│ │ T2   T3   T4   T5   T6   T7   CN                           │ │
│ │ 28   29   30   31    1    2    3    (số âm hiển thị nhỏ)   │ │
│ │  4    5    6    7    8    9   10                           │ │
│ └───────────────────────────────────────────────────────────┘ │
│ 04/01 Ngày truyền thống  •  11/01 Giỗ Ông nội  •  22/01 ...  │
└───────────────────────────────────────────────────────────────┘
```

**Đặc điểm:** lịch tháng là trọng tâm. Hàng ngày phải hiển thị ngày dương lớn và ngày âm nhỏ trong cùng ô. Chỉ nhấn ngày hiện tại bằng nền accent; ngày thuộc tháng trước/sau giảm tương phản nhưng vẫn đọc được. Thanh sự kiện dưới cùng tối đa 3.

### 4.4 Widget 4×4 — Full almanac

```text
┌───────────────────────────────────────────────────────────────┐
│ 13:12                                                         │
│ ┌────────────────────    THÁNG 01/2027    ──────────────────┐ │
│ │ T2   T3   T4   T5   T6   T7   CN                         │ │
│ │ 28   29   30   31    1    2    3                         │ │
│ │ 20   21   22   23   24   25   26  (ngày âm)               │ │
│ │ ...                                                        │ │
│ └───────────────────────────────────────────────────────────┘ │
│ ┌──────────────────── SỰ KIỆN SẮP TỚI ─────────────────────┐ │
│ │ 04/01  Ngày truyền thống            [2 Ngày]            │ │
│ │ 11/01  Giỗ Ông nội                  [9 Ngày]            │ │
│ │ 22/01  Sinh nhật Thanh                [20 Ngày]             │ │
│ └───────────────────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────────────────┘
```

4×4 có thể thêm nhãn loại sự kiện và chi tiết Can Chi ngày/tháng/năm nếu lõi lịch hiện có cung cấp. Không tự suy ra hoặc tự tính lại Can Chi.

## 5. Quy tắc dữ liệu và nghiệp vụ

### 5.1 Một data provider dùng chung
Tạo/điều chỉnh một lớp tổng hợp dữ liệu widget (tên class do agent chọn theo convention hiện tại), chịu trách nhiệm:
- Lấy thời gian hiện tại từ `Clock`/nguồn thời gian có thể inject để test.
- Dùng `core/calendar` để lấy ngày âm, Can Chi, Tiết Khí, dữ liệu tháng.
- Dùng repository sự kiện hiện có để lấy sự kiện sắp tới.
- Dùng sổ giỗ/gia phả hiện có theo đúng luồng dữ liệu hiện hành; không đọc JSON trực tiếp nếu đã có repository.
- Chuẩn hóa thành immutable UI model; view chỉ render model.

### 5.2 Chọn sự kiện
- Gộp sự kiện lễ Việt Nam, sự kiện cá nhân, ngày giỗ/sổ giỗ và nhắc từ hồ sơ gia phả nếu các nguồn này đang được hỗ trợ trong ứng dụng.
- Không tạo hai bản ghi cho cùng một dịp khi “Tạo nhắc” đã chuyển ngày giỗ thành sự kiện hằng năm. Ưu tiên ID/nguồn và quy tắc chống trùng hiện có.
- Tính occurrence kế tiếp bằng engine sự kiện hiện hữu. Sự kiện âm lịch phải chuyển đổi bằng lõi lịch Việt Nam, gồm quy tắc tháng nhuận đã có; không dùng phép cộng ngày Gregorian đơn giản.
- Sắp xếp theo thời điểm occurrence kế tiếp tăng dần; tie-break ổn định theo mức ưu tiên/tiêu đề.
- Số lượng: 2×2 lấy tối đa 2; các biến thể khác tối đa 3.
- Hiển thị ngày diễn ra (dd/MM) và tiêu đề; 4×4 có thể thêm category badge: “Việt Nam”, “Gia đình”, “Cá nhân”.
- Nếu có nhắc trước N ngày, sự kiện vẫn được xếp theo ngày diễn ra; không coi ngày nhắc trước là ngày sự kiện, trừ khi sản phẩm hiện tại định nghĩa khác.
- Sự kiện đã qua trong năm hiện tại phải chuyển sang occurrence tiếp theo nếu là lặp hằng năm; sự kiện một lần đã qua thì không hiển thị.
- Xử lý đúng năm nhuận, tháng âm nhuận, sự kiện ngày 30 âm khi tháng đích không có ngày 30 theo quy tắc hiện hữu.
- Nếu dữ liệu lỗi/không đọc được: render empty/error-safe state, không crash launcher.

### 5.3 Lịch tháng mini
- Tuần bắt đầu Thứ Hai, cột cuối Chủ nhật (theo lịch Việt).
- Mỗi ô hiển thị ngày dương; ngày âm ở dòng nhỏ bên dưới.
- Ngày hiện tại có nền accent và foreground đạt tương phản.
- Ngày ngoài tháng dùng màu meta; không làm biến dạng số cột.
- Số hàng 4–6 tùy tháng; không ép lịch thành hai hàng.
- 4×2 A/B chỉ hiển thị phần lịch phù hợp diện tích; nếu không thể đọc ngày âm ở kích thước thực, ưu tiên ngày dương và có thể bỏ số âm ở các ô không phải hôm nay nhưng phải ghi rõ trong thiết kế/QA. 4×4 hiển thị đủ hai loại ngày.

### 5.4 Đồng hồ và cập nhật
- Đồng hồ phải là giờ hệ thống địa phương, định dạng 24 giờ mặc định theo locale/cài đặt hệ thống.
- Không refresh toàn widget mỗi giây nếu gây hao pin. Dùng cơ chế cập nhật giờ phù hợp với widget framework hiện tại; nếu framework không hỗ trợ tick mỗi phút đáng tin cậy, dùng cập nhật theo phút hoặc hiển thị giờ gần nhất và refresh khi hệ thống cho phép.
- Refresh khi: ngày đổi, timezone đổi, giờ hệ thống thay đổi, boot hoàn tất, app cập nhật dữ liệu/sự kiện, người dùng yêu cầu refresh, widget được thêm/resize.
- Dùng WorkManager/AlarmManager hiện có theo đúng mục đích; không tạo exact alarm chỉ để cập nhật widget.
- Tuân thủ giới hạn cập nhật widget của Android và chính sách pin.

## 6. Tương tác

- Tap phần ngày/lịch → mở màn hình Lịch hoặc chi tiết ngày tương ứng.
- Tap một sự kiện → mở chi tiết sự kiện/giỗ tương ứng nếu deep link/navigation hiện tại hỗ trợ.
- Tap vùng Can Chi/Tiết Khí → mở chi tiết ngày.
- Tap header tháng hoặc lịch → mở màn hình lịch tháng.
- PendingIntent/deep link phải unique theo widget ID và action; tránh các widget ghi đè intent của nhau.
- Không đặt control giả. Nếu không có hành động, vùng đó không nên trông như button.
- Widget vẫn hữu ích khi chưa cấp quyền notification; quyền notification chỉ ảnh hưởng nhắc, không ảnh hưởng dữ liệu hiển thị.

## 7. Android implementation requirements

1. Kiểm tra implementation widget hiện có trước: framework, provider, receiver, update policy, XML/resources, manifest, click intents.
2. Tái sử dụng framework hiện tại (RemoteViews hoặc Glance hoặc giải pháp đang dùng). Không chuyển framework chỉ để thuận tiện nếu không có lý do kỹ thuật rõ ràng.
3. Dùng chung data model và resolver; các layout chỉ khác presentation.
4. Hỗ trợ `minWidth`, `minHeight`, `minResizeWidth`, `minResizeHeight`, `resizeMode`, `updatePeriodMillis` theo framework hiện tại và kiểm tra thực tế trên launcher.
5. Mỗi widget provider có metadata/preview và label dễ phân biệt: “Lịch 2×2”, “Lịch 4×2 A”, “Lịch 4×2 B”, “Lịch 4×4”. Nếu framework cho phép một provider resize thành nhiều layout, vẫn cần xác định rõ cách người dùng chọn A/B.
6. Không truy cập file JSON trực tiếp từ UI widget nếu đã có repository.
7. Không thêm network request; dữ liệu offline-first.
8. Tránh bitmap lớn và ảnh nền nặng; ưu tiên shape/vector. Nếu có artwork, cache và scale phù hợp.
9. Accessibility: content description tiếng Việt, thứ tự đọc hợp lý, touch target đủ lớn nếu có thao tác.
10. Không để widget render blank khi repository đang khởi tạo; dùng loading/empty safe state.

## 8. Accessibility, dark theme và responsive

- Tương phản chữ/nền đủ đọc; không truyền đạt category chỉ bằng màu.
- Hỗ trợ font scale; ưu tiên 1–2 dòng và ellipsize có chủ đích.
- 2×2 không nhồi họa tiết; tối đa 2 sự kiện.
- 4×2: nếu chiều rộng thấp, chuyển thanh sự kiện sang 2 dòng hoặc dùng danh sách dọc gọn.
- 4×4: cho phép danh sách sự kiện ba dòng.
- Dark theme dùng token `DESIGN.md`; kiểm tra widget theo theme app/system theo hành vi hiện hữu.
- Kiểm tra launcher với cell width khác nhau và mật độ màn hình khác nhau.

## 9. Acceptance criteria

### Nội dung
- [ ] 2×2 hiển thị giờ, thứ, ngày tháng năm dương, ngày tháng năm âm và tối đa 2 sự kiện.
- [ ] 4×2 A hiển thị đủ ngày dương/âm, Can Chi, Tiết Khí, lịch tháng và tối đa 3 sự kiện.
- [ ] 4×2 B hiển thị cùng dữ liệu nhưng lịch tháng là phần trọng tâm.
- [ ] 4×4 hiển thị tất cả dữ liệu và tối đa 3 sự kiện có nhãn loại.
- [ ] Không có sự kiện: empty state rõ ràng, không có khoảng trống lỗi.
- [ ] Sự kiện ngày giỗ Âm lịch và ngày lễ Việt Nam được xếp cùng sự kiện cá nhân theo occurrence kế tiếp.

### Tính đúng
- [ ] Không tạo thuật toán Âm–Dương/Can Chi/Tiết Khí thứ hai.
- [ ] Kiểm thử tháng nhuận, ngày 30 âm, năm mới, năm nhuận dương, timezone và sự kiện đã qua.
- [ ] Không trùng sự kiện khi ngày giỗ đã tạo nhắc hằng năm.
- [ ] Dữ liệu widget khớp màn hình Lịch/Sự kiện trong app tại cùng thời điểm.

### Hệ thống
- [ ] Widget tồn tại sau force-stop/reboot theo giới hạn Android.
- [ ] Refresh sau thêm/sửa/xóa sự kiện và sau ngày đổi.
- [ ] Resize không crash, không cắt nội dung chính.
- [ ] Tap điều hướng đúng đích; các widget không ghi đè PendingIntent.
- [ ] Dark/light, font scale và launcher khác nhau được kiểm tra.

### Chất lượng
- [ ] `./gradlew :app:testDebugUnitTest`
- [ ] `./gradlew :app:assembleDebug`
- [ ] `./gradlew :app:lintDebug`
- [ ] `./gradlew :app:detekt`
- [ ] `./gradlew :app:ktlintCheck`
- [ ] Bổ sung test cho event resolver, lunar recurrence, widget model và refresh triggers.
- [ ] Cập nhật `docs/BACKLOG.md` checklist QA thiết bị nếu cần.

## 10. Test matrix đề nghị

| Trường hợp                                   | Kỳ vọng                                        |
| -------------------------------------------- | ---------------------------------------------- |
| Ngày thường, không có sự kiện                | Hiển thị empty state                           |
| Một ngày có lễ Việt Nam                      | Hiển thị lễ theo ngày gần nhất                 |
| Có ngày giỗ âm lịch                          | Quy đổi đúng ngày dương của occurrence kế tiếp |
| Có ngày giỗ đã chuyển thành event            | Không hiển thị trùng                           |
| 4+ sự kiện sắp tới                           | 2×2 chỉ 2; widget khác chỉ 3                   |
| Sự kiện ngày 30 âm trong tháng thiếu ngày 30 | Theo đúng policy của core calendar             |
| Tháng âm nhuận                               | Không lệch occurrence                          |
| Đổi ngày/timezone thủ công                   | Refresh và tính lại                            |
| Sửa/xóa event                                | Widget cập nhật                                |
| Widget resize nhỏ/lớn                        | Layout đổi phù hợp, không crash                |
| Dark theme/font scale lớn                    | Chữ vẫn đọc được                               |
| Nhiều instance widget                        | Tap từng instance mở đúng màn hình             |

---

# 11. Prompt hoàn chỉnh cho AI Coding Agent

Sao chép toàn bộ prompt dưới đây vào coding agent đang mở repository:

```text
Bạn là senior Android engineer. Hãy triển khai bộ widget Lịch Vạn Niên & Gia Phả Việt theo tài liệu `docs/WIDGET_DESIGN_SPEC.md` trong repository hiện tại.

MỤC TIÊU
Bổ sung/nâng cấp bốn widget:
1. 2×2: đồng hồ hệ thống, thứ, ngày Dương (ngày/tháng/năm), ngày Âm (ngày/tháng/năm), tối đa 2 sự kiện sắp tới.
2. 4×2 A: thông tin ngày Dương/Âm, Can Chi, Tiết Khí, lịch tháng có cả ngày Âm và Dương, tối đa 3 sự kiện.
3. 4×2 B: cùng dữ liệu 4×2 nhưng lịch tháng là trọng tâm, tối đa 3 sự kiện.
4. 4×4: kết hợp đầy đủ, hiển thị chi tiết hơn, lịch tháng và tối đa 3 sự kiện có category.

BẮT BUỘC KHẢO SÁT TRƯỚC KHI SỬA
- Đọc AGENTS.md, DESIGN.md, docs/architecture.md, docs/BACKLOG.md.
- Đọc toàn bộ app/src/main/java/com/lichvannien/giapha/widget, manifest, resources, provider/receiver và test liên quan.
- Truy vết các API thật của core/calendar, core/events, data repositories, Sổ Giỗ, gia phả và AppContainer.
- Xác định widget framework đang dùng (RemoteViews, Glance hay framework khác), không tự đoán.
- Tóm tắt ngắn kiến trúc hiện hữu và kế hoạch thay đổi trước khi sửa.

NGUYÊN TẮC KHÔNG ĐƯỢC VI PHẠM
- Không viết lại thuật toán Âm–Dương, Can Chi, Tiết Khí.
- Không tạo kho sự kiện thứ hai, không đọc JSON trực tiếp nếu đã có repository.
- Tái sử dụng widget 4×2 hiện hữu; giữ tương thích widget cũ và dữ liệu cũ.
- Giữ package com.lichvannien.giapha, Kotlin 2.0, JDK 17, kiến trúc và convention hiện có.
- Không thêm DI framework hoặc network dependency.
- Dùng LocalDate, LunarDate và model hiện có.
- Giữ file dưới 800 dòng.
- UI tiếng Việt, code/comment tiếng Anh.
- Tái sử dụng design tokens từ ui/theme; tuân thủ DESIGN.md: nền giấy ngà, xanh ngọc, vàng đồng, không emoji icon, hạn chế gradient.
- Không thay đổi tính năng không liên quan.

KIẾN TRÚC MONG MUỐN
- Một data provider/resolver dùng chung cho tất cả biến thể.
- Một immutable widget UI model chứa clock/date/lunar/can-chi/solar-term/month-grid/upcoming-events.
- Các renderer/provider layout chỉ chịu trách nhiệm trình bày.
- Tận dụng repository và StateFlow hiện tại; cập nhật widget khi dữ liệu nguồn thay đổi.
- Tính occurrence kế tiếp bằng core/events và core/calendar hiện hữu.
- Hợp nhất lễ Việt Nam, event cá nhân, ngày giỗ và nhắc gia phả nếu chúng là nguồn sự kiện hợp lệ trong app.
- Chống trùng ngày giỗ đã được chuyển thành event; dùng ID/nguồn hoặc policy hiện hữu.
- Sự kiện âm lịch phải xử lý tháng nhuận, ngày 29/30 và policy ngày không tồn tại theo core.
- Sắp xếp theo ngày occurrence gần nhất, không phân biệt nguồn.
- Giới hạn 2 sự kiện cho 2×2, 3 cho các widget khác.
- Hiển thị category “Việt Nam”, “Gia đình”, “Cá nhân” ở 4×4 nếu model có thể phân loại chắc chắn.
- Sự kiện đã qua: event one-off bỏ qua; event lặp chuyển tới occurrence tiếp theo theo engine hiện tại.

LAYOUT
- 2×2: giờ lớn, thứ, hai cột ngày Dương/Âm, tối đa hai dòng sự kiện.
- 4×2 A: ngày và giờ trái; Can Chi/Tiết Khí giữa; lịch tháng mini phải; thanh sự kiện cuối.
- 4×2 B: ngày/giờ hàng đầu; lịch tháng nổi bật ở giữa; sự kiện ở cuối.
- 4×4: giờ + ngày Dương/Âm ở đầu; Can Chi/Tiết Khí; lịch tháng đủ 7 cột; tối đa 3 sự kiện chi tiết.
- Lịch tuần bắt đầu Thứ Hai; mỗi ô có ngày Dương và ngày Âm nhỏ; nhấn ngày hiện tại.
- Các kích thước là launcher grid targets, không phải pixel cố định. Xử lý resize, font scale và chiều rộng thực.
- Nếu không đủ chỗ, giảm trang trí và metadata trước; không cắt giờ/ngày/sự kiện.

CẬP NHẬT VÀ HỆ THỐNG
- Đồng hồ dùng giờ hệ thống; không refresh toàn bộ widget mỗi giây nếu gây hao pin.
- Refresh khi ngày/timezone/system time thay đổi, boot, dữ liệu sự kiện thay đổi, widget add/resize và khi người dùng refresh.
- Không dùng exact alarm chỉ để tick đồng hồ.
- Dùng update policy phù hợp với framework và Android API 26+.
- PendingIntent/deep link unique theo widget instance/action.
- Tap ngày/lịch mở màn hình lịch; tap event mở chi tiết event nếu navigation hỗ trợ.
- Hỗ trợ trạng thái loading/empty/error-safe, dark/light và content descriptions.
- Không dùng ảnh nền lớn; ưu tiên shape/vector nhẹ.

THIẾT KẾ
Dùng token hiện hữu trong DESIGN.md:
background #F7F2E8 / dark #101713
surface #FFFDF8 / dark #1A241E
primary #2F6B55 / dark #8FC9AC
secondary #B8863B / dark #E2C28A
tertiary #B4553C / dark #E6A08E
onSurfaceVariant #66736A / dark #A9B5AC
Kết hợp Material 3 với họa tiết Việt tinh tế (sen/mây/tre/mái đình) ở vùng trống, không đặt dưới chữ nhỏ. Không emoji.

KIỂM THỬ
- Viết unit tests cho resolver, occurrence âm lịch, chống trùng, giới hạn số sự kiện, month grid và update triggers.
- Test các trường hợp: tháng nhuận, ngày 30 âm, năm mới, năm nhuận, event một lần đã qua, event lặp, nhiều event cùng ngày, timezone đổi, xóa/sửa event, nhiều widget instance.
- Chạy:
  ./gradlew :app:testDebugUnitTest
  ./gradlew :app:assembleDebug
  ./gradlew :app:lintDebug
  ./gradlew :app:detekt
  ./gradlew :app:ktlintCheck
- Nếu có emulator, chạy connectedDebugAndroidTest và QA trên launcher.
- Không báo pass nếu command chưa chạy thành công. Ghi rõ lỗi môi trường nếu không chạy được.

CÁCH LÀM
1. Khảo sát và nêu file/API hiện có sẽ tái sử dụng.
2. Lập kế hoạch file-level ngắn.
3. Triển khai từng phần nhỏ, không tạo code giả hoặc placeholder cho nghiệp vụ.
4. Bổ sung test trước/đồng thời với resolver.
5. Cập nhật manifest/resources/widget metadata đúng framework.
6. Chạy toàn bộ kiểm thử ở trên.
7. Kết thúc bằng báo cáo: file đã thêm/sửa, hành vi từng widget, test đã chạy và kết quả, hạn chế còn lại.

Nếu phát hiện yêu cầu nào xung đột với kiến trúc hoặc API thực tế, ưu tiên tính đúng dữ liệu và bảo toàn ứng dụng; giải thích xung đột trước khi chọn giải pháp. Không tự bịa class, repository, resource ID hoặc API.
```

## 12. Tài liệu tham chiếu trong repository

- `README.md` — tính năng, dữ liệu cục bộ, cấu trúc package và lệnh build.
- `AGENTS.md` — quy ước package, kiến trúc, Kotlin và kiểm thử.
- `DESIGN.md` — design tokens, typography, shape và quy tắc giao diện.
- `docs/BACKLOG.md` — checklist QA thiết bị.