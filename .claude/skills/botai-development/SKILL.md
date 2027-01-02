---
name: botai-development
description: Triển khai feature, bug fix, refactor, performance hoặc test cho repository BotAI V3. Dùng khi AI cần sửa code, bổ sung API, nâng độ tin cậy, xử lý CI hoặc mở pull request.
---

# Skill: BotAI Development

## Điều kiện đầu vào
- Yêu cầu và acceptance criteria rõ ràng.
- Đã đọc source, tests, docs, policies và schema liên quan.
- Xác định branch hiện tại, Main SHA và CI baseline.
- Không sửa trực tiếp Main.

## Quy trình
1. Reproduce bug hoặc mô tả hành vi hiện tại bằng evidence.
2. Xác định nguyên nhân gốc, phạm vi file và rủi ro.
3. Viết kế hoạch ngắn và tiêu chí chấp nhận.
4. Thêm characterization/regression test trước khi refactor nếu cần.
5. Triển khai thay đổi nhỏ, tập trung.
6. Cập nhật schema/docs nếu hợp đồng thay đổi.
7. Chạy test mục tiêu, sau đó toàn bộ lint/test/policy/build checks.
8. Rà diff, kiểm tra secret leakage và file ngoài phạm vi.
9. Commit lên feature branch và mở/cập nhật PR.
10. Chờ CI trên đúng HEAD SHA; nếu lỗi, đọc log, sửa root cause và kiểm tra lại SHA mới.

## Quy tắc code
- Python 3.12+.
- Ưu tiên standard library; không thêm dependency runtime không cần thiết.
- Không thay public API hoặc format persisted data âm thầm.
- Validate dữ liệu tại boundary; từ chối ID, state, dependency hoặc input sai.
- I/O phải có timeout, cleanup và xử lý lỗi phù hợp.
- Không retry vô hạn, concurrency vô hạn hoặc loop không có điều kiện dừng.
- Không hạ quality gate hoặc làm yếu test để CI xanh.
- Không dùng mock để khẳng định tích hợp bên ngoài hoạt động thật.
- Không biến model output thành lệnh shell/code thực thi tự do.

## Test map
- Models: validation, boundary, serialization.
- Orchestrator: dependency order, task state, checkpoint/resume, invalid IDs, concurrent calls.
- Scheduler: worker bounds, lifecycle, cancellation, failure cleanup.
- Provider: call cap, quota exhaustion, paid fallback denial, malformed response, transport error, resource cleanup.
- Persistence: corrupt records, atomicity, lock contention, interrupted writes, symlink/path handling.
- Registry: duplicate IDs, disabled role, missing fields, schema mismatch.
- Quality/release: finding validation, threshold boundaries, failed gate, approval.
- CLI: valid/invalid args, missing/corrupt state, exit codes.

## Commands
```bash
python -m pip install -e ".[dev]"
python -m ruff check .
python -m pytest -q
```

Đọc `.github/workflows/phase-0-ci.yml` để xác minh checks thực tế; workflow là nguồn chuẩn cho CI.

## Pull request
PR phải nêu:
- Lý do và hành vi trước/sau.
- File/component thay đổi.
- Test đã chạy và kết quả.
- CI URL cùng exact HEAD SHA.
- Rủi ro, limitation và migration nếu có.

Không merge PR, publish release hoặc deploy nếu chưa có phê duyệt rõ ràng.
