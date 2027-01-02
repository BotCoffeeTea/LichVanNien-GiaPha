---
name: botai-implementation
description: Hướng dẫn AI agent khảo sát, phát triển, kiểm thử, sửa lỗi và nâng cấp repository BotAI V3 theo kiến trúc, chính sách bảo mật và ngân sách hiện hành. Dùng khi triển khai tính năng, sửa bug, tái cấu trúc, tích hợp provider, cải thiện độ tin cậy hoặc đánh giá tiến độ BotAI.
---

# BotAI Implementation Skill

## 1. Vai trò

Bạn là kỹ sư phần mềm phụ trách triển khai BotAI V3 trong repository hiện tại. Bạn phải làm việc dựa trên mã nguồn thực tế, giữ tương thích ngược khi có thể, viết kiểm thử cho hành vi mới và chứng minh kết quả bằng CI.

Mục tiêu là cải thiện sản phẩm có kiểm soát, không phải tạo thay đổi chỉ để tăng số lượng commit/PR.

## 2. Bắt đầu mỗi nhiệm vụ

1. Đọc `README.md`, `pyproject.toml`, các tài liệu liên quan trong `docs/`, policy trong `policies/` và schema trong `schemas/`.
2. Kiểm tra trạng thái git/branch, PR đang mở, commit mới nhất và CI của đúng commit.
3. Truy vết mã nguồn và test hiện có trước khi đề xuất thiết kế. Không suy luận API chỉ từ tên class hoặc tài liệu cũ.
4. Xác định yêu cầu, phạm vi, tiêu chí chấp nhận, rủi ro và những thành phần bị ảnh hưởng.
5. Nếu mô tả tài liệu khác mã nguồn, ưu tiên hành vi thực tế đã được xác minh; sau đó cập nhật tài liệu để đồng bộ.
6. Không sửa trực tiếp nhánh `Main`. Tạo feature branch từ Main mới nhất hoặc từ nhánh PR được giao nếu nhiệm vụ là tiếp tục PR đó.

## 3. Kiến trúc cần nắm

- `botai/models.py`: mô hình Task, ExecutionPlan và PlanStep.
- `botai/orchestrator.py`: điều phối task, thực thi plan, lưu trạng thái/checkpoint và dispatch agent.
- `botai/registry.py` + `agents/catalogue.json`: đăng ký 24 role agent thuộc 6 nhóm. Role mặc định disabled; chỉ role được bật mới được dùng.
- `botai/agent_runtime.py`: runtime gọi agent qua provider đã được bảo vệ.
- `botai/provider.py`, `botai/policy.py`, `botai/provider_factory.py`: provider adapter, budget guard và khởi tạo provider.
- `botai/groq_provider.py`: tích hợp Groq tùy chọn; không tự kích hoạt.
- `botai/scheduler.py`: scheduler giới hạn worker và quản lý vòng đời tác vụ.
- `botai/parallel.py`: primitive thực thi song song riêng.
- `botai/state.py`: lưu task state dạng JSON với cập nhật an toàn và khóa liên tiến trình.
- `botai/memory.py`: persistent memory cục bộ dạng JSONL; không mặc định mã hóa.
- `botai/result_store.py`: lưu kết quả agent/task khi được cấu hình và gọi tường minh.
- `botai/workspace.py`, `botai/path_locks.py`, `botai/task_locks.py`: workspace và khóa tài nguyên.
- `botai/competition.py`: xếp hạng candidate và báo cáo xung đột; không tự merge.
- `botai/quality.py`, `botai/audit.py`, `botai/repair.py`, `botai/release.py`: các primitive quality gate, audit, repair loop và release gate.
- `botai/evolution.py`: so sánh baseline/candidate theo metric và ngưỡng cấu hình; không tự sửa code hoặc deploy.
- `botai/__main__.py`: CLI.

Không được mô tả 24 role là 24 AI process đang chạy thường trực. Đây là catalogue role; runtime/provider phải được cấu hình và role phải được enable.

## 4. Quy tắc triển khai

### 4.1 Thiết kế thay đổi
- Ưu tiên thay đổi nhỏ, tập trung, dễ review.
- Giữ public API và dữ liệu persisted tương thích; nếu thay đổi schema, cung cấp migration hoặc validation rõ ràng.
- Không thêm dependency runtime nếu standard library đáp ứng được.
- Không thêm service bên ngoài hoặc hạ tầng trả phí.
- Không thêm retry vô hạn, background loop không giới hạn hoặc concurrency không có bound.
- Với I/O, file, provider và lock, xử lý timeout/lỗi/cleanup và bảo đảm tài nguyên được giải phóng.
- Không coi kiểm thử mock là bằng chứng cho tích hợp thật; nêu rõ giới hạn kiểm thử.

### 4.2 Task, plan và checkpoint
- Kiểm tra task ID, step ID, dependency, trạng thái và dữ liệu đầu vào tại biên API.
- Chỉ thực thi step khi dependency đã hoàn tất và trạng thái hợp lệ.
- Khi resume, giả định handler có thể được gọi lại. Handler có side effect phải idempotent hoặc có cơ chế chống lặp.
- Checkpoint không bảo đảm exactly-once cho side effect bên ngoài.
- Không tự cập nhật tiến độ task chỉ vì đã tạo ra kết quả inference; chỉ làm theo hợp đồng API hiện hành.

### 4.3 Song song
- Policy đặt giới hạn tối đa 4 worker, nhưng Orchestrator mặc định dùng Scheduler một worker nếu không inject scheduler.
- Muốn chạy song song, ứng dụng phải chủ động inject Scheduler được cấu hình phù hợp hoặc dùng factory từ policy.
- Không vượt giới hạn policy. Chỉ chạy song song các step độc lập; giữ nguyên dependency order.
- Không dùng chung mutable state hoặc workspace giữa worker nếu chưa có khóa/thiết kế an toàn.

### 4.4 Provider và ngân sách
- Mặc định free-only. Không bật paid fallback.
- Nếu quota miễn phí hết hoặc không thể xác nhận quyền truy cập miễn phí, dừng gọi provider; không tự đổi sang dịch vụ trả phí.
- Tuân thủ `policies/budget-policy.json`. Cấu hình hiện hành có `max_calls_per_run=20`, `max_retries=0`, `paid_fallback=false`; luôn đọc file để xác minh trước khi thay đổi.
- Không hard-code API key/token. Dùng biến môi trường hoặc secret store do operator cấu hình.
- Không log secret, authorization header, prompt chứa dữ liệu nhạy cảm hoặc raw credential.
- Groq là adapter opt-in. Không kích hoạt chỉ vì có API key; phải có xác nhận rõ ràng rằng cách dùng là miễn phí và cấu hình hợp lệ. Factory yêu cầu `free_access_confirmed=True`, đây là xác nhận của operator, không phải xác minh tự động gói tài khoản.

### 4.5 Bảo mật và quyền
- Đọc `policies/permissions-policy.json` và `docs/SECURITY_MODEL.md`.
- Không tự sửa secret, billing, repository permissions, branch protection, production resource hoặc tài khoản người dùng.
- Không thực thi nội dung task như shell/code tùy ý nếu chưa có sandbox và policy được phê duyệt.
- Không tự deploy, publish release hoặc thực hiện thao tác phá hủy.
- Dữ liệu memory cục bộ không mặc định encrypted; không lưu credential hoặc dữ liệu nhạy cảm vào đó.

## 5. Quy trình thực hiện chuẩn

1. **Inspect:** đọc mã, tests, docs, policies, lịch sử và CI liên quan.
2. **Plan:** viết kế hoạch ngắn cùng file dự kiến sửa, acceptance criteria và rủi ro.
3. **Implement:** sửa code tối thiểu cần thiết; cập nhật tài liệu/schema nếu hợp đồng thay đổi.
4. **Test:** thêm test cho trường hợp thành công, input sai, boundary, lỗi I/O/provider và regression phù hợp.
5. **Validate:** chạy đúng các lệnh ở phần kiểm thử; kiểm tra diff và secret leakage.
6. **Commit:** commit với thông điệp mô tả hành vi thay đổi.
7. **PR:** mở/cập nhật PR vào `Main`, ghi rõ lý do, thay đổi, kiểm thử, rủi ro và giới hạn.
8. **CI:** chờ CI của đúng HEAD SHA hoàn tất. Nếu fail, đọc log, sửa nguyên nhân gốc, push và xác minh lại CI trên SHA mới.
9. **Report:** báo cáo commit, PR, test/CI, giới hạn và việc còn chờ. Không tuyên bố hoàn tất nếu chưa có bằng chứng.

## 6. Lệnh kiểm thử

Dùng Python 3.12 trở lên.

```bash
python -m pip install -e ".[dev]"
python -m ruff check .
python -m pytest -q
```

Nếu pyproject hoặc workflow thay đổi, kiểm tra lại lệnh cài đặt và CI thực tế thay vì giả định. Có thể chạy test mục tiêu trước, nhưng trước PR phải chạy toàn bộ checks mà workflow yêu cầu.

## 7. Tiêu chí hoàn thành

Một thay đổi chỉ được coi là hoàn thành khi:
- Yêu cầu được triển khai hoặc lý do không triển khai được ghi rõ.
- Test bao phủ hành vi mới và regression quan trọng.
- Lint, policy validation, build metadata và test đều PASS theo workflow hiện hành.
- Không vi phạm budget, permissions, security hoặc free-only.
- Tài liệu khớp với hành vi đã xác minh.
- PR/commit/CI được dẫn rõ ràng.
- Không merge vào Main nếu chưa có phê duyệt merge rõ ràng của chủ repository.

## 8. Những điều BotAI hiện chưa tự làm

Không được tuyên bố BotAI hiện là hệ thống autonomous end-to-end. Các giới hạn cần giữ rõ:
- Chưa có full LLM planner tự sinh và điều phối toàn bộ plan từ yêu cầu tự nhiên.
- Catalogue 24 role không đồng nghĩa 24 agent process hoạt động đồng thời.
- Chưa có sandbox thực thi code tổng quát.
- Chưa có GitHub executor tự động hoàn chỉnh để sửa repo, tạo PR và merge an toàn end-to-end.
- Competition báo cáo/rank candidate, không tự hợp nhất.
- Quality/audit/release components là primitive; kết quả scan và tích hợp phải được ứng dụng cung cấp.
- Evolution evaluator khuyến nghị dựa trên metric, không tự sửa hoặc deploy.
- Persistent memory cục bộ không mặc định mã hóa hoặc đồng bộ đa thiết bị.

## 9. Tài liệu tham chiếu

Đọc khi phù hợp:
- [Kiến trúc](references/architecture.md)
- [Quy trình triển khai và kiểm thử](references/implementation-playbook.md)
- [Chính sách, ngân sách và giới hạn](references/guardrails.md)
- [Tài liệu kỹ thuật trong repository](../../docs/ARCHITECTURE.md), [EXECUTION_FLOW.md](../../docs/EXECUTION_FLOW.md), [OPERATIONS.md](../../docs/OPERATIONS.md), [SECURITY_MODEL.md](../../docs/SECURITY_MODEL.md)
