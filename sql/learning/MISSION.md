# Mission: PostgreSQL

## Why
Đi làm backend (Java/Spring) với PostgreSQL một cách chuyên nghiệp: viết và thiết kế đúng ngay từ đầu, tự chẩn đoán và sửa query chậm, và trả lời tự tin các câu hỏi PostgreSQL trong phỏng vấn backend.

## Success looks like
- Thiết kế schema cho một domain thật (cửa hàng online) với kiểu dữ liệu và constraint đúng, giải thích được vì sao chọn.
- Đọc `EXPLAIN (ANALYZE, BUFFERS)` và chỉ ra vì sao một query chậm, sửa bằng index/viết lại query, đo được trước–sau.
- Giải thích MVCC, isolation level, lock, VACUUM bằng ví dụ tự chạy trên hai phiên `psql`.
- Trả lời được bộ câu hỏi phỏng vấn PostgreSQL thường gặp (index, transaction, N+1, deadlock, phân trang…) kèm demo.

## Constraints
- Người học tự nhận SQL "khá vững": không dạy lại SELECT/JOIN từ đầu, chỉ ôn qua bài tập.
- Phong cách bắt buộc: mỗi bài MỘT ý, từng bước, output chạy thật (xem NOTES.md).
- Lab: Docker `postgres:19` ở cổng 5433, dữ liệu cửa hàng cố định (`lab/`).

## Out of scope
- Các hệ quản trị khác (MySQL, Oracle, SQL Server) — chỉ so sánh khi có ích cho phỏng vấn.
- Quản trị hạ tầng sâu (Kubernetes operator, cloud managed tuning) cho tới khi phần vận hành cơ bản xong.
