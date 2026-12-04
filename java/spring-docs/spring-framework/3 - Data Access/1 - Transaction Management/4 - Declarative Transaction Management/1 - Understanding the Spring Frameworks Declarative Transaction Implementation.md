# Hiểu cách hiện thực Transaction khai báo của Spring Framework (Understanding the Spring Framework’s Declarative Transaction Implementation)

> Nguồn: [Understanding the Spring Framework’s Declarative Transaction Implementation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-decl-explained.html) (Spring Framework 7.1.0)

Chỉ bảo bạn chú thích các class bằng annotation `@Transactional`, thêm `@EnableTransactionManagement` vào cấu hình, rồi mong bạn hiểu mọi thứ hoạt động thế nào là chưa đủ. Để giúp hiểu sâu hơn, mục này giải thích cách hoạt động bên trong của hạ tầng transaction khai báo của Spring Framework trong bối cảnh các vấn đề liên quan tới transaction.

Các khái niệm quan trọng nhất cần nắm về hỗ trợ transaction khai báo của Spring Framework là hỗ trợ này được bật [thông qua AOP proxy](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/8%20-%20Proxying%20Mechanisms.md#aop-understanding-aop-proxies) và advice transaction được điều khiển bởi metadata (hiện tại dựa trên XML hoặc annotation). Sự kết hợp AOP với metadata transaction tạo ra một AOP proxy dùng một `TransactionInterceptor` kết hợp với một implementation `TransactionManager` phù hợp để điều khiển transaction xung quanh các lời gọi method.

> **Ghi chú (Note)**
>
> Spring AOP được trình bày trong [phần AOP](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md).

`TransactionInterceptor` của Spring Framework cung cấp quản lý transaction cho cả mô hình lập trình imperative và reactive. Interceptor phát hiện kiểu quản lý transaction mong muốn bằng cách kiểm tra kiểu trả về của method. Các method trả về một kiểu reactive như `Publisher` hoặc Kotlin `Flow` (hoặc một kiểu con của chúng) đủ điều kiện cho quản lý transaction reactive. Mọi kiểu trả về khác, kể cả `void`, dùng đường code cho quản lý transaction imperative.

Kiểu quản lý transaction ảnh hưởng tới transaction manager nào được yêu cầu. Transaction imperative yêu cầu một `PlatformTransactionManager`, còn transaction reactive dùng các implementation `ReactiveTransactionManager`.

> **Ghi chú (Note)**
>
> `@Transactional` thường làm việc với các transaction gắn với thread (thread-bound) do `PlatformTransactionManager` quản lý, phơi bày một transaction cho mọi thao tác truy cập dữ liệu trong thread thực thi hiện tại. Lưu ý: Điều này không lan truyền tới các thread mới được khởi chạy bên trong method.
>
> Một transaction reactive do `ReactiveTransactionManager` quản lý dùng Reactor context thay vì các thuộc tính thread-local. Hệ quả là mọi thao tác truy cập dữ liệu tham gia cần thực thi trong cùng Reactor context, trong cùng reactive pipeline.
>
> Khi được cấu hình với một `ReactiveTransactionManager`, mọi method được phân định transaction đều được kỳ vọng trả về một reactive pipeline. Các method void hoặc kiểu trả về thông thường cần được gắn với một `PlatformTransactionManager` thông thường, ví dụ thông qua thuộc tính `transactionManager` của các khai báo `@Transactional` tương ứng.

Hình sau cho thấy góc nhìn khái niệm về việc gọi một method trên một proxy có transaction:

![tx](https://docs.spring.io/spring-framework/reference/_images/tx.png)
