# Chọn giữa quản lý Transaction bằng lập trình và dạng khai báo (Choosing Between Programmatic and Declarative Transaction Management)

> Nguồn: [Choosing Between Programmatic and Declarative Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction/tx-decl-vs-prog.html) (Spring Framework 7.1.0)

Quản lý transaction bằng lập trình thường chỉ là ý hay nếu bạn có ít thao tác cần transaction. Ví dụ, nếu bạn có một ứng dụng web chỉ cần transaction cho một số thao tác cập nhật nhất định, có thể bạn không muốn thiết lập các proxy transaction bằng Spring hay bất kỳ công nghệ nào khác. Trong trường hợp này, dùng `TransactionTemplate` có thể là một cách tiếp cận tốt. Khả năng đặt tên transaction một cách tường minh cũng là điều chỉ có thể làm được bằng cách tiếp cận lập trình cho quản lý transaction.

Mặt khác, nếu ứng dụng của bạn có nhiều thao tác cần transaction, quản lý transaction dạng khai báo thường đáng giá. Nó giữ việc quản lý transaction tách khỏi logic nghiệp vụ và không khó cấu hình. Khi dùng Spring Framework thay vì EJB CMT, chi phí cấu hình của quản lý transaction dạng khai báo giảm đi rất nhiều.
