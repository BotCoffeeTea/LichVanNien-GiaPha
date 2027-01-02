---
name: botai-operations
description: Vận hành BotAI, xác thực cấu hình, kiểm tra CLI, trạng thái task, kết quả agent, log và GitHub Actions CI. Dùng khi cần cài đặt, chẩn đoán, kiểm tra tiến độ hoặc báo cáo trạng thái repository.
---

# Skill: BotAI Operations

## Thiết lập
1. Dùng Python 3.12 trở lên.
2. Clone repository và tạo virtual environment.
3. Cài development extras bằng `python -m pip install -e ".[dev]"`.
4. Chạy `python -m botai --help`.
5. Chạy `python -m botai --check-policy`.
6. Chạy Ruff và pytest.

Không cần API key để chạy policy validation hoặc test suite. Không gọi provider live trong CI nếu không có yêu cầu rõ ràng và kiểm soát chi phí.

## Chẩn đoán
- CLI: đọc `botai/__main__.py` và tests CLI.
- Task/state: đọc `botai/orchestrator.py`, `botai/state.py` và orchestration tests.
- Agent results: đọc `botai/result_store.py` và `docs/RESULT_INSPECTION.md`.
- Provider: đọc provider/policy code và budget policy.
- Workflow: đọc `.github/workflows/phase-0-ci.yml`, xác định failed job và failed step.

## Xử lý CI
1. Xác định PR, branch và HEAD SHA hiện tại.
2. Lấy workflow run tương ứng với đúng SHA.
3. Kiểm tra từng job/step; không suy luận PASS từ một run cũ.
4. Lấy log đầy đủ của step thất bại.
5. Phân biệt lỗi code, dependency, environment, lint, policy và test.
6. Sửa nguyên nhân gốc, thêm regression test nếu cần.
7. Push commit mới và xác nhận CI mới chạy trên SHA mới.
8. Báo cáo link workflow, SHA, kết quả từng check và điều còn chờ.

## Báo cáo tiến độ
Nêu rõ:
- Main SHA và trạng thái Main CI.
- PR đang mở/đã merge/đã đóng; không gộp các PR cũ vào danh sách công việc active.
- Commit HEAD mới nhất của từng PR.
- CI status gắn với exact HEAD SHA.
- Test count/coverage chỉ khi có log hoặc artifact chứng minh.
- Tính năng đã triển khai, primitive mới và tính năng chưa có end-to-end.
- Rủi ro, blocker và quyết định cần chủ repository phê duyệt.

Không đưa ra phần trăm hoàn thành tổng thể nếu chưa có metric và tiêu chí đo được.
