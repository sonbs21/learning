# Truy cập dữ liệu với JDBC (Data Access with JDBC)

> Nguồn: [Data Access with JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html) (Spring Framework 7.1.0)

Giá trị mà abstraction JDBC của Spring Framework mang lại có lẽ được thể hiện rõ nhất qua chuỗi hành động được phác thảo trong bảng dưới đây. Bảng cho thấy những hành động nào Spring đảm nhận và những hành động nào là trách nhiệm của bạn.

**Bảng 1. Spring JDBC - ai làm gì?**

| Hành động | Spring | Bạn |
|---|---|---|
| Định nghĩa các tham số kết nối. | | X |
| Mở kết nối. | X | |
| Chỉ định câu lệnh SQL. | | X |
| Khai báo tham số và cung cấp giá trị tham số | | X |
| Chuẩn bị và chạy câu lệnh. | X | |
| Thiết lập vòng lặp để duyệt qua kết quả (nếu có). | X | |
| Thực hiện công việc cho mỗi lần lặp. | | X |
| Xử lý mọi exception. | X | |
| Xử lý transaction. | X | |
| Đóng connection, statement và resultset. | X | |

Spring Framework đảm nhận mọi chi tiết mức thấp vốn có thể khiến JDBC trở thành một API tẻ nhạt.

## Các bài trong chương

* [Chọn cách tiếp cận cho truy cập cơ sở dữ liệu JDBC (Choosing an Approach for JDBC Database Access)](1%20-%20Choosing%20an%20Approach%20for%20JDBC%20Database%20Access.md)
* [Cây phân cấp package (Package Hierarchy)](2%20-%20Package%20Hierarchy.md)
* [Dùng các class JDBC cốt lõi để điều khiển xử lý JDBC cơ bản và xử lý lỗi (Using the JDBC Core Classes to Control Basic JDBC Processing and Error Handling)](3%20-%20Using%20the%20JDBC%20Core%20Classes%20to%20Control%20Basic%20JDBC%20Processing%20and%20Error%20Handling.md)
* [Điều khiển kết nối cơ sở dữ liệu (Controlling Database Connections)](4%20-%20Controlling%20Database%20Connections.md)
* [Thao tác batch JDBC (JDBC Batch Operations)](5%20-%20JDBC%20Batch%20Operations.md)
* [Đơn giản hóa thao tác JDBC với các class `SimpleJdbc` (Simplifying JDBC Operations with the `SimpleJdbc` Classes)](6%20-%20Simplifying%20JDBC%20Operations%20with%20the%20SimpleJdbc%20Classes.md)
* [Mô hình hóa thao tác JDBC thành Java Object (Modeling JDBC Operations as Java Objects)](7%20-%20Modeling%20JDBC%20Operations%20as%20Java%20Objects.md)
* [Các vấn đề thường gặp khi xử lý tham số và giá trị dữ liệu (Common Problems with Parameter and Data Value Handling)](8%20-%20Common%20Problems%20with%20Parameter%20and%20Data%20Value%20Handling.md)
* [Hỗ trợ cơ sở dữ liệu nhúng (Embedded Database Support)](9%20-%20Embedded%20Database%20Support.md)
* [Khởi tạo một `DataSource` (Initializing a `DataSource`)](10%20-%20Initializing%20a%20DataSource.md)
