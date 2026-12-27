# PostgreSQL Resources

## Knowledge

- [Tài liệu chính thức PostgreSQL 19](https://www.postgresql.org/docs/current/)
  Nguồn gốc của mọi khẳng định trong bài. Use for: cú pháp, hành vi chính xác, mặc định của từng phiên bản.
- [Docs: psql](https://www.postgresql.org/docs/current/app-psql.html)
  Toàn bộ meta-command (`\d`, `\x`, `\timing`, `ECHO_HIDDEN`…). Use for: thao tác hằng ngày với psql.
- [Docs: libpq environment variables](https://www.postgresql.org/docs/current/libpq-envars.html)
  `PGHOST`, `PGPORT`… mà mọi client libpq (psql, pg_dump) đọc. Use for: kết nối không gõ lại tham số.
- [Docs: System catalogs](https://www.postgresql.org/docs/current/catalogs.html)
  `pg_class`, `pg_namespace`… — nơi Postgres tự mô tả chính nó. Use for: hiểu `\d` hỏi gì, viết query giám sát.
- [PostgreSQL Wiki — Don't Do This](https://wiki.postgresql.org/wiki/Don%27t_Do_This)
  Danh sách phản mẫu do cộng đồng PostgreSQL duy trì (timestamp không tz, money, NOT IN, varchar(n)…). Use for: phần thiết kế và ôn phỏng vấn.
- [Use The Index, Luke! — Markus Winand](https://use-the-index-luke.com/)
  Sách miễn phí, uy tín nhất về index và hiệu năng SQL dưới góc nhìn developer. Use for: toàn bộ phần index/EXPLAIN.
- [The Internals of PostgreSQL — Hironobu Suzuki](https://www.interdb.jp/pg/)
  Giải thích nội bộ: tiến trình, MVCC, VACUUM, buffer, WAL. Use for: câu hỏi phỏng vấn "bên dưới hoạt động thế nào".
- [PostgreSQL Internals — Egor Rogov (Postgres Professional, PDF miễn phí)](https://postgrespro.com/community/books/internals)
  Sách sâu nhất về MVCC, lock, planner, index. Use for: đào sâu sau khi đã có trực giác từ bài học.
- [Modern SQL — Markus Winand](https://modern-sql.com/)
  Window function, CTE, LATERAL… và mức hỗ trợ ở từng DB. Use for: phần ôn SQL nâng cao.
- Lộ trình nội bộ `../roadmap/` (28 chương tiếng Việt, cơ bản → vận hành)
  Use for: khung chủ đề, bài tập thêm. Ghi chú: được viết khi PG 18 là bản current; lab dùng 19.

## Wisdom (Communities)

- [r/PostgreSQL](https://www.reddit.com/r/PostgreSQL/)
  Cộng đồng lớn, nhiều người làm thật. Use for: hỏi kinh nghiệm thiết kế, xin review query.
- [Mailing list pgsql-novice](https://www.postgresql.org/list/pgsql-novice/)
  Danh sách thư chính thức cho câu hỏi người mới; người trả lời thường là contributor. Use for: câu hỏi hành vi chính xác.
- [DBA Stack Exchange — tag postgresql](https://dba.stackexchange.com/questions/tagged/postgresql)
  Câu trả lời được kiểm duyệt bằng vote. Use for: tối ưu query cụ thể (đăng kèm `EXPLAIN ANALYZE`).
- [Trang cộng đồng PostgreSQL](https://www.postgresql.org/community/)
  Danh sách Slack/Discord/IRC và sự kiện chính thức. Use for: tìm nhóm/meetup.

## Gaps
- Chưa có nguồn tổng hợp câu hỏi phỏng vấn PostgreSQL đáng tin; sẽ tự xây từ docs + lab ở phần ôn phỏng vấn.
