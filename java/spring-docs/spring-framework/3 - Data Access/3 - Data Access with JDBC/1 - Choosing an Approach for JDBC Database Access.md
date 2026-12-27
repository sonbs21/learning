# Chọn cách tiếp cận cho truy cập cơ sở dữ liệu JDBC (Choosing an Approach for JDBC Database Access)

> Nguồn: [Choosing an Approach for JDBC Database Access](https://docs.spring.io/spring-framework/reference/data-access/jdbc/choose-style.html) (Spring Framework 7.1.0)

Bạn có thể chọn trong số nhiều cách tiếp cận để làm nền tảng cho truy cập cơ sở dữ liệu JDBC. Ngoài ba biến thể của `JdbcTemplate`, cách tiếp cận `SimpleJdbcInsert` và `SimpleJdbcCall` tối ưu dựa trên metadata của cơ sở dữ liệu, và phong cách RDBMS Object mang lại cách tiếp cận hướng đối tượng hơn. Khi đã bắt đầu dùng một trong các cách tiếp cận này, bạn vẫn có thể kết hợp để đưa vào một tính năng từ cách tiếp cận khác.

* `JdbcTemplate` là cách tiếp cận Spring JDBC cổ điển và phổ biến nhất. Cách tiếp cận "mức thấp nhất" này và mọi cách khác đều dùng một `JdbcTemplate` bên dưới.
* `NamedParameterJdbcTemplate` bọc một `JdbcTemplate` để cung cấp tham số có tên (named parameter) thay vì các placeholder `?` truyền thống của JDBC. Cách tiếp cận này mang lại tính tự mô tả tốt hơn và dễ dùng hơn khi bạn có nhiều tham số cho một câu lệnh SQL.
* `SimpleJdbcInsert` và `SimpleJdbcCall` tận dụng metadata của cơ sở dữ liệu để giới hạn lượng cấu hình cần thiết. Cách tiếp cận này đơn giản hóa việc viết code để bạn chỉ cần cung cấp tên bảng hoặc procedure và một map tham số khớp với tên cột. Điều này chỉ hoạt động nếu cơ sở dữ liệu cung cấp đủ metadata. Nếu cơ sở dữ liệu không cung cấp metadata này, bạn phải cung cấp cấu hình tường minh cho các tham số.
* Các RDBMS object — bao gồm `MappingSqlQuery`, `SqlUpdate` và `StoredProcedure` — yêu cầu bạn tạo các object có thể tái sử dụng và thread-safe trong quá trình khởi tạo tầng truy cập dữ liệu. Cách tiếp cận này cho phép bạn định nghĩa chuỗi truy vấn, khai báo tham số và biên dịch truy vấn. Khi đã làm xong, các method `execute(…)`, `update(…)` và `findObject(…)` có thể được gọi nhiều lần với các giá trị tham số khác nhau.
