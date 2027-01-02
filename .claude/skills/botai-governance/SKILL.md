---
name: botai-governance
description: Áp dụng chính sách bảo mật, ngân sách free-only, quyền hạn và phê duyệt khi AI agent làm việc trên BotAI. Dùng trước mọi thay đổi provider, secrets, billing, permissions, release, deploy hoặc thao tác phá huỷ.
---

# Skill: BotAI Governance

## Nguồn chính sách
Luôn đọc phiên bản hiện tại của:
- `policies/budget-policy.json`
- `policies/permissions-policy.json`
- `policies/quality-gates.json`
- `docs/SECURITY_MODEL.md`
- `docs/BUDGET_POLICY.md`

Nếu tài liệu hướng dẫn và JSON policy khác nhau, JSON policy hiện hành là nguồn cấu hình chuẩn; cập nhật tài liệu liên quan trong cùng thay đổi.

## Ngân sách
- Free-only.
- Không bật paid fallback.
- Dừng khi quota miễn phí hết hoặc không thể xác minh truy cập miễn phí.
- Không tự nâng cấp tài khoản, bật billing hoặc đổi provider trả phí.
- Giữ call/retry/concurrency trong giới hạn policy.
- Cấu hình được ghi nhận hiện tại: max_calls_per_run=20, max_retries=0, paid_fallback=false; phải xác minh lại JSON policy trước khi sửa.
- Giới hạn cục bộ không chứng minh quota nhà cung cấp còn.

## Provider
Groq adapter là opt-in. Không tự khởi tạo provider trong CI. `free_access_confirmed=True` là xác nhận operator, không phải kiểm tra tự động gói tài khoản. Không log API key, token, authorization header hoặc credential.

## Quyền cần phê duyệt
Không tự thực hiện:
- Sửa secrets/credentials.
- Bật billing, nâng gói hoặc thay account plan.
- Thay repository permissions, branch protection hoặc GitHub App access.
- Sửa production resources.
- Deploy, publish release hoặc thao tác phá huỷ.
- Merge PR vào Main.

Quyền sửa/push feature branch không đồng nghĩa quyền merge/deploy.

## Dữ liệu và thực thi
- Không lưu secrets hoặc dữ liệu cá nhân nhạy cảm vào PersistentMemory.
- Memory local không encrypted mặc định.
- WorkspaceManager không phải sandbox.
- Không thực thi code/task input không tin cậy nếu chưa có sandbox và policy đã được duyệt.
- Không coi output của LLM là dữ liệu tin cậy; validate trước khi dùng.
- Giữ audit trail và báo cáo rõ mọi thao tác bị chặn.

## Fail-safe
Khi policy thiếu, sai hoặc mâu thuẫn, dừng và báo lỗi; không tự nới quyền. Không giảm security/quality gates chỉ để làm CI xanh. Không báo thành công nếu bước bắt buộc chưa chạy hoặc thất bại.
