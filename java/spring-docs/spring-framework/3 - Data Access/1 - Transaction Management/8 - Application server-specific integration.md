# Tích hợp riêng cho Application Server (Application server-specific integration)

> Nguồn: [Application server-specific integration](https://docs.spring.io/spring-framework/reference/data-access/transaction/application-server-integration.html) (Spring Framework 7.1.0)

Abstraction transaction của Spring nhìn chung không phụ thuộc vào application server. Ngoài ra, class `JtaTransactionManager` của Spring (có thể tùy chọn thực hiện tra cứu JNDI cho các object `UserTransaction` và `TransactionManager` của JTA) tự động phát hiện vị trí của object thứ hai, vốn khác nhau theo từng application server. Có quyền truy cập `TransactionManager` của JTA cho phép ngữ nghĩa transaction nâng cao — cụ thể là hỗ trợ tạm dừng (suspension) transaction. Xem javadoc [`JtaTransactionManager`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/transaction/jta/JtaTransactionManager.html) để biết chi tiết.

`JtaTransactionManager` của Spring là lựa chọn chuẩn để chạy trên các application server Jakarta EE và được biết là hoạt động trên mọi server phổ biến. Các chức năng nâng cao, như tạm dừng transaction, cũng hoạt động trên nhiều server (bao gồm GlassFish, JBoss và Geronimo) mà không cần cấu hình đặc biệt nào.
