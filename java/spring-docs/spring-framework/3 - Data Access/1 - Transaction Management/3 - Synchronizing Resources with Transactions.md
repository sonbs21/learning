# Đồng bộ Resource với Transaction (Synchronizing Resources with Transactions)

> Nguồn: [Synchronizing Resources with Transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/tx-resource-synchronization.html) (Spring Framework 7.1.0)

Đến giờ hẳn đã rõ cách tạo các transaction manager khác nhau và cách chúng được liên kết với các resource liên quan cần được đồng bộ với transaction (ví dụ `DataSourceTransactionManager` với một JDBC `DataSource`, `HibernateTransactionManager` với một Hibernate `SessionFactory`, v.v.). Mục này mô tả cách code ứng dụng (trực tiếp hoặc gián tiếp, bằng một persistence API như JDBC, Hibernate hoặc JPA) đảm bảo các resource này được tạo, tái sử dụng và dọn dẹp đúng cách. Mục này cũng thảo luận cách đồng bộ transaction được kích hoạt (tùy chọn) thông qua `TransactionManager` liên quan.

<a id="tx-resource-synchronization-high"></a>
## Cách tiếp cận đồng bộ mức cao (High-level Synchronization Approach)

Cách tiếp cận được ưa chuộng là dùng các API tích hợp persistence dựa trên template ở mức cao nhất của Spring, hoặc dùng các API ORM gốc với các factory bean hoặc proxy nhận biết transaction để quản lý các resource factory gốc. Các giải pháp nhận biết transaction này xử lý bên trong việc tạo và tái sử dụng resource, dọn dẹp, đồng bộ transaction tùy chọn cho resource, và ánh xạ exception. Vì vậy, code truy cập dữ liệu của người dùng không phải giải quyết các tác vụ này mà có thể tập trung hoàn toàn vào logic persistence không mang tính boilerplate. Thông thường, bạn dùng API ORM gốc hoặc dùng cách tiếp cận template cho truy cập JDBC bằng `JdbcTemplate`. Các giải pháp này được trình bày chi tiết trong các mục tiếp theo của tài liệu tham khảo này.

<a id="tx-resource-synchronization-low"></a>
## Cách tiếp cận đồng bộ mức thấp (Low-level Synchronization Approach)

Các class như `DataSourceUtils` (cho JDBC), `EntityManagerFactoryUtils` (cho JPA), `SessionFactoryUtils` (cho Hibernate), v.v. tồn tại ở mức thấp hơn. Khi bạn muốn code ứng dụng làm việc trực tiếp với các kiểu resource của persistence API gốc, bạn dùng các class này để đảm bảo lấy được các instance đúng do Spring Framework quản lý, transaction được đồng bộ (tùy chọn), và các exception xảy ra trong quá trình được ánh xạ đúng sang một API nhất quán.

Ví dụ, trong trường hợp JDBC, thay vì cách tiếp cận JDBC truyền thống là gọi method `getConnection()` trên `DataSource`, bạn có thể dùng class `org.springframework.jdbc.datasource.DataSourceUtils` của Spring, như sau:

```java
Connection conn = DataSourceUtils.getConnection(dataSource);
```

Nếu một transaction hiện có đã có một connection được đồng bộ (liên kết) với nó, instance đó được trả về. Ngược lại, lời gọi method kích hoạt việc tạo một connection mới, connection này được đồng bộ (tùy chọn) với bất kỳ transaction hiện có nào và sẵn sàng để tái sử dụng sau đó trong cùng transaction. Như đã đề cập, mọi `SQLException` đều được bọc trong một `CannotGetJdbcConnectionException` của Spring Framework, một trong các kiểu thuộc cây phân cấp `DataAccessException` unchecked của Spring Framework. Cách tiếp cận này cho bạn nhiều thông tin hơn những gì có thể dễ dàng lấy từ `SQLException` và đảm bảo tính khả chuyển giữa các cơ sở dữ liệu và thậm chí giữa các công nghệ persistence khác nhau.

Cách tiếp cận này cũng hoạt động mà không cần quản lý transaction của Spring (đồng bộ transaction là tùy chọn), vì vậy bạn có thể dùng nó dù có dùng Spring để quản lý transaction hay không.

Tất nhiên, một khi đã dùng hỗ trợ JDBC, JPA hoặc Hibernate của Spring, bạn thường không muốn dùng `DataSourceUtils` hay các class hỗ trợ khác, vì bạn thấy làm việc qua abstraction của Spring dễ chịu hơn nhiều so với làm việc trực tiếp với các API liên quan. Ví dụ, nếu bạn dùng `JdbcTemplate` của Spring hoặc package `jdbc.object` để đơn giản hóa việc dùng JDBC, việc lấy connection đúng diễn ra phía sau và bạn không cần viết code đặc biệt nào.

<a id="tx-resource-synchronization-tadsp"></a>
## `TransactionAwareDataSourceProxy`

Ở mức thấp nhất có class `TransactionAwareDataSourceProxy`. Đây là một proxy cho một `DataSource` đích, bọc `DataSource` đích để bổ sung khả năng nhận biết các transaction do Spring quản lý. Về mặt này, nó tương tự một JNDI `DataSource` có transaction, như được cung cấp bởi một Jakarta EE server.

Bạn hầu như không bao giờ cần hoặc muốn dùng class này, ngoại trừ khi phải gọi code hiện có và truyền vào một implementation chuẩn của interface JDBC `DataSource`. Trong trường hợp đó, có thể code này vẫn dùng được và tham gia vào các transaction do Spring quản lý. Bạn có thể viết code mới bằng các abstraction mức cao hơn đã đề cập trước đó.
