# Các cân nhắc chung khi tích hợp ORM (General ORM Integration Considerations)

> Nguồn: [General ORM Integration Considerations](https://docs.spring.io/spring-framework/reference/data-access/orm/general.html) (Spring Framework 7.1.0)

Mục này nêu bật các cân nhắc áp dụng cho mọi công nghệ ORM. Mục [Hibernate](3%20-%20Hibernate.md) cung cấp thêm chi tiết và cũng trình bày các tính năng và cấu hình này trong một ngữ cảnh cụ thể.

Mục tiêu chính của tích hợp ORM của Spring là phân tầng ứng dụng rõ ràng (với bất kỳ công nghệ truy cập dữ liệu và transaction nào) và ràng buộc lỏng (loose coupling) giữa các object ứng dụng — không còn business service phụ thuộc vào chiến lược truy cập dữ liệu hay transaction, không còn tra cứu resource hard-code, không còn singleton khó thay thế, không còn service registry tùy chỉnh. Mục tiêu là có một cách tiếp cận đơn giản và nhất quán để kết nối các object ứng dụng, giữ chúng có thể tái sử dụng và không phụ thuộc vào container càng nhiều càng tốt. Mọi tính năng truy cập dữ liệu riêng lẻ đều có thể dùng độc lập nhưng tích hợp tốt với khái niệm application context của Spring, cung cấp cấu hình dựa trên XML và tham chiếu chéo giữa các instance JavaBean thuần không cần biết về Spring. Trong một ứng dụng Spring điển hình, nhiều object quan trọng là JavaBean: template truy cập dữ liệu, data access object, transaction manager, business service dùng data access object và transaction manager, web view resolver, web controller dùng business service, v.v.

<a id="orm-resource-mngmnt"></a>
## Quản lý Resource và Transaction (Resource and Transaction Management)

Các ứng dụng nghiệp vụ điển hình đầy rẫy code quản lý resource lặp đi lặp lại. Nhiều dự án cố tự phát minh giải pháp riêng, đôi khi hy sinh việc xử lý lỗi đúng đắn để lập trình thuận tiện. Spring ủng hộ các giải pháp đơn giản cho việc xử lý resource đúng đắn, cụ thể là IoC thông qua template trong trường hợp JDBC và áp dụng AOP interceptor cho các công nghệ ORM.

Hạ tầng cung cấp việc xử lý resource đúng đắn và chuyển đổi thích hợp các exception API cụ thể sang một cây phân cấp exception hạ tầng unchecked. Spring giới thiệu một cây phân cấp exception DAO, áp dụng được cho mọi chiến lược truy cập dữ liệu. Với JDBC trực tiếp, class `JdbcTemplate` được đề cập trong [mục trước](../3%20-%20Data%20Access%20with%20JDBC/3%20-%20Using%20the%20JDBC%20Core%20Classes%20to%20Control%20Basic%20JDBC%20Processing%20and%20Error%20Handling.md#jdbc-JdbcTemplate) cung cấp việc xử lý connection và chuyển đổi đúng đắn `SQLException` sang cây phân cấp `DataAccessException`, bao gồm chuyển đổi các mã lỗi SQL đặc thù của cơ sở dữ liệu sang các class exception có ý nghĩa. Với các công nghệ ORM, xem [mục tiếp theo](#orm-exception-translation) để biết cách có được cùng lợi ích chuyển đổi exception.

Khi nói tới quản lý transaction, class `JdbcTemplate` móc vào hỗ trợ transaction của Spring và hỗ trợ cả transaction JTA lẫn JDBC, thông qua các transaction manager tương ứng của Spring. Với các công nghệ ORM được hỗ trợ, Spring cung cấp hỗ trợ Hibernate và JPA thông qua các transaction manager Hibernate và JPA cũng như hỗ trợ JTA. Để biết chi tiết về hỗ trợ transaction, xem chương [Quản lý Transaction](../1%20-%20Transaction%20Management/0%20-%20Transaction%20Management.md).

<a id="orm-exception-translation"></a>
## Chuyển đổi Exception (Exception Translation)

Khi dùng Hibernate hoặc JPA trong một DAO, bạn phải quyết định cách xử lý các class exception gốc của công nghệ persistence. DAO ném một subclass của `HibernateException` hoặc `PersistenceException`, tùy theo công nghệ. Các exception này đều là runtime exception và không phải khai báo hay bắt. Bạn cũng có thể phải xử lý `IllegalArgumentException` và `IllegalStateException`. Điều này có nghĩa là bên gọi chỉ có thể coi exception là lỗi nghiêm trọng nói chung, trừ khi họ muốn phụ thuộc vào cấu trúc exception riêng của công nghệ persistence. Không thể bắt các nguyên nhân cụ thể (như lỗi optimistic locking) mà không ràng buộc bên gọi với chiến lược hiện thực. Sự đánh đổi này có thể chấp nhận được với các ứng dụng dựa mạnh vào ORM hoặc không cần xử lý exception đặc biệt nào (hoặc cả hai). Tuy nhiên, Spring cho phép áp dụng chuyển đổi exception một cách trong suốt thông qua annotation `@Repository`. Các ví dụ sau (một cho cấu hình Java và một cho cấu hình XML) cho thấy cách làm:

**Java**

```java
@Repository
public class ProductDaoImpl implements ProductDao {

	// class body here...

}
```

**Kotlin**

```kotlin
@Repository
class ProductDaoImpl : ProductDao {

	// class body here...

}
```

```xml
<beans>

	<!-- Exception translation bean post processor -->
	<bean class="org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor"/>

	<bean id="myProductDao" class="product.ProductDaoImpl"/>

</beans>
```

Post-processor tự động tìm mọi bộ chuyển đổi exception (các implementation của interface `PersistenceExceptionTranslator`) và advise mọi bean được đánh dấu bằng annotation `@Repository` để các bộ chuyển đổi được phát hiện có thể chặn và áp dụng chuyển đổi thích hợp lên các exception bị ném.

Tóm lại, bạn có thể hiện thực các DAO dựa trên API và annotation của công nghệ persistence thuần trong khi vẫn hưởng lợi từ transaction do Spring quản lý, dependency injection, và chuyển đổi exception trong suốt (nếu muốn) sang các cây phân cấp exception tùy chỉnh của Spring.
