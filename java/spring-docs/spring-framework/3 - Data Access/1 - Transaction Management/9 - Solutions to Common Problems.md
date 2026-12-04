# Giải pháp cho các vấn đề thường gặp (Solutions to Common Problems)

> Nguồn: [Solutions to Common Problems](https://docs.spring.io/spring-framework/reference/data-access/transaction/solutions-to-common-problems.html) (Spring Framework 7.1.0)

Mục này mô tả giải pháp cho một số vấn đề thường gặp.

<a id="transaction-solutions-to-common-problems-wrong-ptm"></a>
## Dùng sai Transaction Manager cho một `DataSource` cụ thể (Using the Wrong Transaction Manager for a Specific `DataSource`)

Hãy dùng đúng implementation `PlatformTransactionManager` dựa trên lựa chọn công nghệ transaction và yêu cầu của bạn. Khi được dùng đúng cách, Spring Framework chỉ đơn thuần cung cấp một abstraction đơn giản và khả chuyển. Nếu bạn dùng transaction toàn cục, bạn phải dùng class `org.springframework.transaction.jta.JtaTransactionManager` (hoặc một [subclass riêng cho application server](8%20-%20Application%20server-specific%20integration.md) của nó) cho mọi thao tác transaction. Nếu không, hạ tầng transaction sẽ cố thực hiện transaction cục bộ trên các resource như các instance `DataSource` của container. Các transaction cục bộ như vậy là vô nghĩa, và một application server tốt sẽ coi chúng là lỗi.
