# Quản lý Transaction dạng khai báo (Declarative Transaction Management)

> Nguồn: [Declarative Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html) (Spring Framework 7.1.0)

> **Ghi chú (Note)**
>
> Hầu hết người dùng Spring Framework chọn quản lý transaction dạng khai báo. Lựa chọn này có ít tác động nhất lên code ứng dụng và do đó nhất quán nhất với lý tưởng của một container gọn nhẹ, không xâm lấn.

Quản lý transaction dạng khai báo của Spring Framework được hiện thực nhờ lập trình hướng khía cạnh (AOP) của Spring. Tuy nhiên, vì code của các aspect transaction đi kèm bản phân phối Spring Framework và có thể được dùng theo kiểu boilerplate, thường không cần hiểu các khái niệm AOP để dùng hiệu quả code này.

Quản lý transaction dạng khai báo của Spring Framework tương tự EJB CMT, ở chỗ bạn có thể chỉ định hành vi transaction (hoặc không có transaction) xuống tới mức từng method. Bạn có thể gọi `setRollbackOnly()` trong một transaction context nếu cần. Các khác biệt giữa hai kiểu quản lý transaction là:

* Khác với EJB CMT vốn gắn với JTA, quản lý transaction dạng khai báo của Spring Framework hoạt động trong mọi môi trường. Nó có thể làm việc với transaction JTA hoặc transaction cục bộ dùng JDBC, JPA hoặc Hibernate chỉ bằng cách điều chỉnh các file cấu hình.
* Bạn có thể áp dụng quản lý transaction dạng khai báo của Spring Framework cho bất kỳ class nào, không chỉ các class đặc biệt như EJB.
* Spring Framework cung cấp các [quy tắc rollback](3%20-%20Rolling%20Back%20a%20Declarative%20Transaction.md) dạng khai báo, một tính năng không có tương đương trong EJB. Hỗ trợ cả bằng lập trình lẫn khai báo cho quy tắc rollback đều được cung cấp.
* Spring Framework cho phép bạn tùy biến hành vi transaction bằng AOP. Ví dụ, bạn có thể chèn hành vi tùy chỉnh trong trường hợp transaction bị rollback. Bạn cũng có thể thêm advice tùy ý, cùng với advice transaction. Với EJB CMT, bạn không thể tác động tới việc quản lý transaction của container, ngoại trừ bằng `setRollbackOnly()`.
* Spring Framework không hỗ trợ lan truyền transaction context qua các lời gọi từ xa (remote call), như các application server cao cấp làm. Nếu bạn cần tính năng này, chúng tôi khuyến nghị dùng EJB. Tuy nhiên, hãy cân nhắc kỹ trước khi dùng tính năng như vậy, vì thông thường người ta không muốn transaction trải dài qua các lời gọi từ xa.

Khái niệm quy tắc rollback rất quan trọng. Chúng cho phép bạn chỉ định exception (và throwable) nào nên gây ra rollback tự động. Bạn có thể chỉ định điều này theo cách khai báo, trong cấu hình, không phải trong code Java. Vì vậy, dù bạn vẫn có thể gọi `setRollbackOnly()` trên object `TransactionStatus` để rollback transaction hiện tại, thường thì bạn có thể chỉ định một quy tắc rằng `MyApplicationException` phải luôn dẫn tới rollback. Ưu điểm đáng kể của lựa chọn này là các business object không phụ thuộc vào hạ tầng transaction. Ví dụ, chúng thường không cần import API transaction của Spring hay các API Spring khác.

Dù hành vi mặc định của EJB container tự động rollback transaction khi có system exception (thường là runtime exception), EJB CMT không tự động rollback transaction khi có application exception (tức là một checked exception khác `java.rmi.RemoteException`). Dù hành vi mặc định của Spring cho quản lý transaction khai báo tuân theo quy ước EJB (rollback chỉ tự động với unchecked exception), việc tùy biến hành vi này thường hữu ích.

## Các bài trong chương

* [Hiểu cách hiện thực Transaction khai báo của Spring Framework (Understanding the Spring Framework’s Declarative Transaction Implementation)](1%20-%20Understanding%20the%20Spring%20Frameworks%20Declarative%20Transaction%20Implementation.md)
* [Ví dụ về hiện thực Transaction khai báo (Example of Declarative Transaction Implementation)](2%20-%20Example%20of%20Declarative%20Transaction%20Implementation.md)
* [Rollback một Transaction khai báo (Rolling Back a Declarative Transaction)](3%20-%20Rolling%20Back%20a%20Declarative%20Transaction.md)
* [Cấu hình ngữ nghĩa Transaction khác nhau cho các Bean khác nhau (Configuring Different Transactional Semantics for Different Beans)](4%20-%20Configuring%20Different%20Transactional%20Semantics%20for%20Different%20Beans.md)
* [Các thiết lập `<tx:advice/>` (`<tx:advice/>` Settings)](5%20-%20tx%20advice%20Settings.md)
* [Dùng `@Transactional` (Using `@Transactional`)](6%20-%20Using%20Transactional.md)
* [Lan truyền Transaction (Transaction Propagation)](7%20-%20Transaction%20Propagation.md)
* [Advise các thao tác có Transaction (Advising Transactional Operations)](8%20-%20Advising%20Transactional%20Operations.md)
* [Dùng `@Transactional` với AspectJ (Using `@Transactional` with AspectJ)](9%20-%20Using%20Transactional%20with%20AspectJ.md)
