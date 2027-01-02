---
name: botai-architecture
description: Giúp AI agent hiểu và thay đổi kiến trúc BotAI V3 an toàn. Dùng khi phân tích Orchestrator, Task/ExecutionPlan, registry, provider, scheduler, persistence, workspace, quality gates hoặc thiết kế tích hợp.
---

# Skill: BotAI Architecture

## Mục tiêu
Giúp AI agent đọc đúng kiến trúc đang triển khai, xác định đúng điểm mở rộng và không nhầm primitive với tính năng end-to-end.

## Quy trình khảo sát
1. Đọc `README.md`, `docs/ARCHITECTURE.md`, `docs/EXECUTION_FLOW.md`.
2. Đọc source file liên quan và test tương ứng trước khi kết luận.
3. Kiểm tra schema và policy liên quan.
4. Vẽ lại luồng gọi thực tế: caller → API → validation → persistence/provider/handler → result.
5. Ghi rõ phần nào do framework làm và phần nào ứng dụng phải tích hợp.

## Bản đồ thành phần
- Models: `botai/models.py`.
- Orchestrator: `botai/orchestrator.py`.
- Role registry: `botai/registry.py`, `agents/catalogue.json`.
- Runtime/provider: `botai/agent_runtime.py`, `botai/provider.py`, `botai/policy.py`, `botai/provider_factory.py`, `botai/groq_provider.py`.
- Scheduling: `botai/scheduler.py`, `botai/parallel.py`.
- Persistence: `botai/state.py`, `botai/memory.py`, `botai/result_store.py`.
- Workspace/locking: `botai/workspace.py`, `botai/path_locks.py`, `botai/task_locks.py`, `botai/interprocess_lock.py`.
- Quality/release: `botai/quality.py`, `botai/audit.py`, `botai/repair.py`, `botai/release.py`.
- Candidate/evolution: `botai/competition.py`, `botai/evolution.py`.

## Luồng thực thi cần giữ đúng
1. Ứng dụng tạo Task và ExecutionPlan.
2. Orchestrator xác thực và lưu task.
3. Orchestrator thực thi step qua handler do ứng dụng cung cấp.
4. StateStore ghi trạng thái/checkpoint.
5. Nếu ứng dụng gọi agent inference, AgentRegistry xác thực role, AgentRuntime gọi guarded provider.
6. ResultStore chỉ lưu kết quả khi được cấu hình và gọi tường minh.

Inference result không tự động thực thi step hay cập nhật task progress.

## Ranh giới quan trọng
- 24 role là định nghĩa trong catalogue, mặc định disabled; không phải 24 process AI đang chạy.
- Orchestrator mặc định Scheduler một worker nếu không inject scheduler.
- Policy tối đa 4 worker là trần, không phải concurrency mặc định.
- ParallelExecutor là primitive riêng, không tự được Orchestrator gọi.
- Workspace không phải sandbox bảo mật.
- Checkpoint không bảo đảm exactly-once cho side effect bên ngoài.
- Competition báo cáo xung đột, không tự merge.
- Quality/audit/release cần findings và tích hợp do ứng dụng cung cấp.
- EvolutionEvaluator không tự sửa code hoặc deploy.
- PersistentMemory là local JSONL, không encrypted mặc định.

## Khi thay đổi kiến trúc
- Duy trì dependency direction rõ ràng, tránh vòng import.
- Giữ API và persisted schema tương thích khi có thể.
- Nếu thay schema, cập nhật schema JSON, validation, tests và tài liệu.
- Không thêm global singleton hoặc background thread vô hạn.
- Concurrency phải bounded và có xử lý exception/cancellation/cleanup.
- Thêm test contract ở lớp public API, không chỉ test private helper.

## Hoàn thành
Báo cáo sơ đồ luồng mới, các API bị ảnh hưởng, tương thích dữ liệu, tests và giới hạn tích hợp còn lại.
