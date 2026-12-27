# Khởi tạo một `DataSource` (Initializing a `DataSource`)

> Nguồn: [Initializing a `DataSource`](https://docs.spring.io/spring-framework/reference/data-access/jdbc/initializing-datasource.html) (Spring Framework 7.1.0)

Package `org.springframework.jdbc.datasource.init` cung cấp hỗ trợ khởi tạo một `DataSource` hiện có. Hỗ trợ cơ sở dữ liệu nhúng cung cấp một lựa chọn để tạo và khởi tạo một `DataSource` cho ứng dụng. Tuy nhiên, đôi khi bạn có thể cần khởi tạo một instance chạy trên một server ở đâu đó.

<a id="jdbc-initializing-datasource-xml"></a>
## Khởi tạo cơ sở dữ liệu bằng Spring XML (Initializing a Database by Using Spring XML)

Nếu bạn muốn khởi tạo một cơ sở dữ liệu và có thể cung cấp một tham chiếu tới một bean `DataSource`, bạn có thể dùng thẻ `initialize-database` trong namespace `spring-jdbc`:

```xml
<jdbc:initialize-database data-source="dataSource">
	<jdbc:script location="classpath:com/foo/sql/db-schema.sql"/>
	<jdbc:script location="classpath:com/foo/sql/db-test-data.sql"/>
</jdbc:initialize-database>
```

Ví dụ trên chạy hai script được chỉ định trên cơ sở dữ liệu. Script đầu tiên tạo một schema, và script thứ hai điền vào các bảng một tập dữ liệu test. Vị trí script cũng có thể là pattern với wildcard theo kiểu Ant thông thường được dùng cho resource trong Spring (ví dụ, `classpath*:/com/foo/**/sql/*-data.sql`). Nếu bạn dùng pattern, các script được chạy theo thứ tự từ điển của URL hoặc tên file.

Hành vi mặc định của bộ khởi tạo cơ sở dữ liệu là chạy vô điều kiện các script được cung cấp. Điều này không phải lúc nào cũng là điều bạn muốn — ví dụ, nếu bạn chạy các script trên một cơ sở dữ liệu đã có sẵn dữ liệu test. Khả năng vô tình xóa dữ liệu được giảm bằng cách theo mẫu phổ biến (đã trình bày trước đó) là tạo bảng trước rồi chèn dữ liệu. Bước đầu tiên sẽ thất bại nếu các bảng đã tồn tại.

Tuy nhiên, để kiểm soát tốt hơn việc tạo và xóa dữ liệu hiện có, namespace XML cung cấp một vài tùy chọn bổ sung. Tùy chọn đầu tiên là một cờ để bật và tắt việc khởi tạo. Bạn có thể đặt nó theo môi trường (như lấy một giá trị boolean từ system property hoặc từ một bean environment). Ví dụ sau lấy một giá trị từ system property:

```xml
<jdbc:initialize-database data-source="dataSource"
	enabled="#{systemProperties.INITIALIZE_DATABASE}"> (1)
	<jdbc:script location="..."/>
</jdbc:initialize-database>
```

1. Lấy giá trị cho `enabled` từ một system property tên `INITIALIZE_DATABASE`.

Tùy chọn thứ hai để kiểm soát những gì xảy ra với dữ liệu hiện có là khoan dung hơn với lỗi. Để làm vậy, bạn có thể điều khiển khả năng của bộ khởi tạo bỏ qua một số lỗi nhất định trong SQL mà nó chạy từ các script, như ví dụ sau:

```xml
<jdbc:initialize-database data-source="dataSource" ignore-failures="DROPS">
	<jdbc:script location="..."/>
</jdbc:initialize-database>
```

Trong ví dụ trên, ta đang nói rằng ta mong đợi đôi khi các script được chạy trên một cơ sở dữ liệu rỗng, và có một số câu lệnh `DROP` trong các script do đó sẽ thất bại. Vì vậy các câu lệnh SQL `DROP` thất bại sẽ bị bỏ qua, nhưng các lỗi khác sẽ gây ra exception. Điều này hữu ích nếu dialect SQL của bạn không hỗ trợ `DROP … IF EXISTS` (hoặc tương tự) nhưng bạn muốn xóa vô điều kiện mọi dữ liệu test trước khi tạo lại. Trong trường hợp đó, script đầu tiên thường là một tập các câu lệnh `DROP`, tiếp theo là một tập các câu lệnh `CREATE`.

Tùy chọn `ignore-failures` có thể được đặt là `NONE` (mặc định), `DROPS` (bỏ qua các lệnh drop thất bại), hoặc `ALL` (bỏ qua mọi lỗi).

Mỗi câu lệnh nên được phân tách bằng `;` hoặc một dòng mới nếu ký tự `;` hoàn toàn không có trong script. Bạn có thể điều khiển điều đó toàn cục hoặc theo từng script, như ví dụ sau:

```xml
<jdbc:initialize-database data-source="dataSource" separator="@@"> (1)
	<jdbc:script location="classpath:com/myapp/sql/db-schema.sql" separator=";"/> (2)
	<jdbc:script location="classpath:com/myapp/sql/db-test-data-1.sql"/>
	<jdbc:script location="classpath:com/myapp/sql/db-test-data-2.sql"/>
</jdbc:initialize-database>
```

1. Đặt dấu phân tách script là `@@`.
2. Đặt dấu phân tách cho `db-schema.sql` là `;`.

Trong ví dụ này, hai script `test-data` dùng `@@` làm dấu phân tách câu lệnh và chỉ `db-schema.sql` dùng `;`. Cấu hình này chỉ định rằng dấu phân tách mặc định là `@@` và ghi đè giá trị mặc định đó cho script `db-schema`.

Nếu bạn cần kiểm soát nhiều hơn những gì namespace XML cung cấp, bạn có thể dùng trực tiếp `DataSourceInitializer` và định nghĩa nó như một component trong ứng dụng.

<a id="jdbc-client-component-initialization"></a>
### Khởi tạo các component khác phụ thuộc vào cơ sở dữ liệu (Initialization of Other Components that Depend on the Database)

Một lớp lớn các ứng dụng (những ứng dụng không dùng cơ sở dữ liệu cho tới sau khi Spring context đã khởi động) có thể dùng bộ khởi tạo cơ sở dữ liệu mà không gặp thêm phức tạp nào. Nếu ứng dụng của bạn không thuộc loại đó, bạn có thể cần đọc phần còn lại của mục này.

Bộ khởi tạo cơ sở dữ liệu phụ thuộc vào một instance `DataSource` và chạy các script được cung cấp trong callback khởi tạo của nó (tương tự một `init-method` trong một XML bean definition, một method `@PostConstruct` trong một component, hoặc method `afterPropertiesSet()` trong một component implement `InitializingBean`). Nếu các bean khác phụ thuộc vào cùng data source và dùng data source trong một callback khởi tạo, có thể có vấn đề vì dữ liệu chưa được khởi tạo. Một ví dụ phổ biến của điều này là một cache khởi tạo sớm (eagerly) và nạp dữ liệu từ cơ sở dữ liệu khi ứng dụng khởi động.

Để tránh vấn đề này, bạn có hai lựa chọn: thay đổi chiến lược khởi tạo cache sang một giai đoạn sau, hoặc đảm bảo bộ khởi tạo cơ sở dữ liệu được khởi tạo trước.

Thay đổi chiến lược khởi tạo cache có thể dễ dàng nếu ứng dụng nằm trong tầm kiểm soát của bạn, nếu không thì không. Một số gợi ý để hiện thực điều này bao gồm:

* Cho cache khởi tạo trễ (lazy) ở lần dùng đầu tiên, điều này cải thiện thời gian khởi động ứng dụng.
* Cho cache của bạn hoặc một component riêng khởi tạo cache implement `Lifecycle` hoặc `SmartLifecycle`. Khi application context khởi động, bạn có thể tự động khởi động một `SmartLifecycle` bằng cách đặt cờ `autoStartup` của nó, và bạn có thể khởi động thủ công một `Lifecycle` bằng cách gọi `ConfigurableApplicationContext.start()` trên context bao quanh.
* Dùng một `ApplicationEvent` của Spring hoặc cơ chế observer tùy chỉnh tương tự để kích hoạt việc khởi tạo cache. `ContextRefreshedEvent` luôn được context phát ra khi nó sẵn sàng sử dụng (sau khi mọi bean đã được khởi tạo), nên đó thường là một hook hữu ích (đây là cách `SmartLifecycle` hoạt động mặc định).

Đảm bảo bộ khởi tạo cơ sở dữ liệu được khởi tạo trước cũng có thể dễ dàng. Một số gợi ý để hiện thực điều này bao gồm:

* Dựa vào hành vi mặc định của `BeanFactory` của Spring, đó là các bean được khởi tạo theo thứ tự đăng ký. Bạn có thể dễ dàng sắp xếp điều đó bằng cách áp dụng thực hành phổ biến là dùng một tập các phần tử `<import/>` trong cấu hình XML để sắp thứ tự các module ứng dụng và đảm bảo cơ sở dữ liệu cùng việc khởi tạo cơ sở dữ liệu được liệt kê đầu tiên.
* Tách `DataSource` và các business component dùng nó, và điều khiển thứ tự khởi động của chúng bằng cách đặt chúng vào các instance `ApplicationContext` riêng biệt (ví dụ, context cha chứa `DataSource`, và context con chứa các business component). Cấu trúc này phổ biến trong ứng dụng web Spring nhưng có thể được áp dụng rộng rãi hơn.
