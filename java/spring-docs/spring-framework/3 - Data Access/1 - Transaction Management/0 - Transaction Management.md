# Quản lý Transaction (Transaction Management)

> Nguồn: [Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction.html) (Spring Framework 7.1.0)

Hỗ trợ transaction toàn diện là một trong những lý do thuyết phục nhất để dùng Spring Framework. Spring Framework cung cấp một abstraction nhất quán cho quản lý transaction, mang lại các lợi ích sau:

* Một mô hình lập trình nhất quán trên các API transaction khác nhau, như Java Transaction API (JTA), JDBC, Hibernate và Java Persistence API (JPA).
* Hỗ trợ [quản lý transaction dạng khai báo](4%20-%20Declarative%20Transaction%20Management/0%20-%20Declarative%20Transaction%20Management.md).
* Một API đơn giản hơn cho quản lý transaction [bằng lập trình](5%20-%20Programmatic%20Transaction%20Management.md) so với các API transaction phức tạp như JTA.
* Tích hợp tuyệt vời với các abstraction truy cập dữ liệu của Spring.

Các mục sau mô tả các tính năng và công nghệ transaction của Spring Framework:

* [Ưu điểm của mô hình hỗ trợ transaction của Spring Framework](1%20-%20Advantages%20of%20the%20Spring%20Frameworks%20Transaction%20Support%20Model.md) mô tả lý do bạn nên dùng abstraction transaction của Spring Framework thay vì EJB Container-Managed Transactions (CMT) hoặc chọn điều khiển transaction qua một API độc quyền.
* [Hiểu abstraction transaction của Spring Framework](2%20-%20Understanding%20the%20Spring%20Framework%20Transaction%20Abstraction.md) phác thảo các class cốt lõi và mô tả cách cấu hình và lấy các instance `DataSource` từ nhiều nguồn khác nhau.
* [Đồng bộ resource với transaction](3%20-%20Synchronizing%20Resources%20with%20Transactions.md) mô tả cách code ứng dụng đảm bảo các resource được tạo, tái sử dụng và dọn dẹp đúng cách.
* [Quản lý transaction dạng khai báo](4%20-%20Declarative%20Transaction%20Management/0%20-%20Declarative%20Transaction%20Management.md) mô tả hỗ trợ quản lý transaction dạng khai báo.
* [Quản lý transaction bằng lập trình](5%20-%20Programmatic%20Transaction%20Management.md) trình bày hỗ trợ quản lý transaction bằng lập trình (tức là được viết code tường minh).
* [Sự kiện gắn với transaction](7%20-%20Transaction-bound%20Events.md) mô tả cách bạn có thể dùng application event bên trong một transaction.

Chương này cũng bao gồm các thảo luận về thực hành tốt nhất, [tích hợp với application server](8%20-%20Application%20server-specific%20integration.md), và [giải pháp cho các vấn đề thường gặp](9%20-%20Solutions%20to%20Common%20Problems.md).

## Các bài trong chương

* [Ưu điểm của mô hình hỗ trợ Transaction của Spring Framework (Advantages of the Spring Framework’s Transaction Support Model)](1%20-%20Advantages%20of%20the%20Spring%20Frameworks%20Transaction%20Support%20Model.md)
* [Hiểu abstraction Transaction của Spring Framework (Understanding the Spring Framework Transaction Abstraction)](2%20-%20Understanding%20the%20Spring%20Framework%20Transaction%20Abstraction.md)
* [Đồng bộ Resource với Transaction (Synchronizing Resources with Transactions)](3%20-%20Synchronizing%20Resources%20with%20Transactions.md)
* [Quản lý Transaction dạng khai báo (Declarative Transaction Management)](4%20-%20Declarative%20Transaction%20Management/0%20-%20Declarative%20Transaction%20Management.md)
* [Quản lý Transaction bằng lập trình (Programmatic Transaction Management)](5%20-%20Programmatic%20Transaction%20Management.md)
* [Chọn giữa quản lý Transaction bằng lập trình và dạng khai báo (Choosing Between Programmatic and Declarative Transaction Management)](6%20-%20Choosing%20Between%20Programmatic%20and%20Declarative%20Transaction%20Management.md)
* [Sự kiện gắn với Transaction (Transaction-bound Events)](7%20-%20Transaction-bound%20Events.md)
* [Tích hợp riêng cho Application Server (Application server-specific integration)](8%20-%20Application%20server-specific%20integration.md)
* [Giải pháp cho các vấn đề thường gặp (Solutions to Common Problems)](9%20-%20Solutions%20to%20Common%20Problems.md)
* [Tài liệu tham khảo thêm (Further Resources)](10%20-%20Further%20Resources.md)
