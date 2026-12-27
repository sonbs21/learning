# Dùng `@Transactional` (Using `@Transactional`)

> Nguồn: [Using `@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) (Spring Framework 7.1.0)

Ngoài cách tiếp cận khai báo dựa trên XML cho cấu hình transaction, bạn có thể dùng cách tiếp cận dựa trên annotation. Khai báo ngữ nghĩa transaction trực tiếp trong mã nguồn Java đặt các khai báo gần hơn nhiều với code bị ảnh hưởng. Không có nhiều nguy cơ ràng buộc quá mức, vì code được thiết kế để dùng với transaction hầu như luôn được triển khai theo cách đó.

> **Ghi chú (Note)**
>
> Annotation chuẩn `jakarta.transaction.Transactional` cũng được hỗ trợ như một sự thay thế trực tiếp cho annotation riêng của Spring. Vui lòng tham khảo tài liệu JTA để biết thêm chi tiết.

Sự dễ dùng mà annotation `@Transactional` mang lại được minh họa tốt nhất qua một ví dụ, được giải thích trong phần tiếp theo. Xét định nghĩa class sau:

**Java**

```java
// the service class that we want to make transactional
@Transactional
public class DefaultFooService implements FooService {

	@Override
	public Foo getFoo(String fooName) {
		// ...
	}

	@Override
	public Foo getFoo(String fooName, String barName) {
		// ...
	}

	@Override
	public void insertFoo(Foo foo) {
		// ...
	}

	@Override
	public void updateFoo(Foo foo) {
		// ...
	}
}
```

**Kotlin**

```kotlin
// the service class that we want to make transactional
@Transactional
class DefaultFooService : FooService {

	override fun getFoo(fooName: String): Foo {
		// ...
	}

	override fun getFoo(fooName: String, barName: String): Foo {
		// ...
	}

	override fun insertFoo(foo: Foo) {
		// ...
	}

	override fun updateFoo(foo: Foo) {
		// ...
	}
}
```

Khi được dùng ở mức class như trên, annotation chỉ định giá trị mặc định cho mọi method của class khai báo (cũng như các subclass của nó). Ngoài ra, mỗi method có thể được chú thích riêng lẻ. Xem [khả năng hiển thị của method](#transaction-declarative-annotations-method-visibility) để biết thêm chi tiết về những method mà Spring coi là có transaction. Lưu ý rằng annotation ở mức class không áp dụng cho các class tổ tiên trong cây phân cấp class; trong kịch bản đó, các method được kế thừa cần được khai báo lại cục bộ để tham gia vào annotation ở mức subclass.

Khi một class POJO như trên được định nghĩa như một bean trong Spring context, bạn có thể làm cho instance bean có transaction thông qua annotation `@EnableTransactionManagement` trong một class `@Configuration`. Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/transaction/annotation/EnableTransactionManagement.html) để biết đầy đủ chi tiết.

Ví dụ sau cho thấy cấu hình cần thiết để bật quản lý transaction dựa trên annotation:

**Java**

```java
@Configuration
@EnableTransactionManagement
public class AppConfig {

	@Bean
	public FooService fooService() {
		return new DefaultFooService();
	}

	@Bean
	public PlatformTransactionManager txManager(DataSource dataSource) {
		return new DataSourceTransactionManager(dataSource);
	}
}
```

**Kotlin**

```kotlin
@Configuration
@EnableTransactionManagement
class AppConfig {

	@Bean
	fun fooService(): FooService {
		return DefaultFooService()
	}

	@Bean
	fun txManager(dataSource: DataSource): PlatformTransactionManager {
		return DataSourceTransactionManager(dataSource)
	}
}
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xmlns:tx="http://www.springframework.org/schema/tx"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/tx
		https://www.springframework.org/schema/tx/spring-tx.xsd
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- this is the service object that we want to make transactional -->
	<bean id="fooService" class="x.y.service.DefaultFooService"/>

	<!-- enable the configuration of transactional behavior based on annotations -->
	<!-- a TransactionManager is still required -->
	<tx:annotation-driven transaction-manager="txManager"/>

	<bean id="txManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
		<!-- (this dependency is defined somewhere else) -->
		<property name="dataSource" ref="dataSource"/>
	</bean>

	<!-- other <bean/> definitions here -->

</beans>
```

> **Mẹo (Tip)**
>
> Trong cấu hình bằng lập trình, annotation `@EnableTransactionManagement` dùng bất kỳ bean `TransactionManager` nào trong context. Trong cấu hình XML, bạn có thể bỏ thuộc tính `transaction-manager` trong thẻ `<tx:annotation-driven/>` nếu bean `TransactionManager` bạn muốn kết nối có tên là `transactionManager`. Nếu bean `TransactionManager` có tên khác, bạn phải dùng thuộc tính `transaction-manager` một cách tường minh, như trong ví dụ trên.

Các method reactive có transaction dùng kiểu trả về reactive, trái với các cách sắp xếp lập trình imperative, như listing sau:

**Java**

```java
// the reactive service class that we want to make transactional
@Transactional
public class DefaultFooService implements FooService {

	@Override
	public Publisher<Foo> getFoo(String fooName) {
		// ...
	}

	@Override
	public Mono<Foo> getFoo(String fooName, String barName) {
		// ...
	}

	@Override
	public Mono<Void> insertFoo(Foo foo) {
		// ...
	}

	@Override
	public Mono<Void> updateFoo(Foo foo) {
		// ...
	}
}
```

**Kotlin**

```kotlin
// the reactive service class that we want to make transactional
@Transactional
class DefaultFooService : FooService {

	override fun getFoo(fooName: String): Flow<Foo> {
		// ...
	}

	override fun getFoo(fooName: String, barName: String): Mono<Foo> {
		// ...
	}

	override fun insertFoo(foo: Foo): Mono<Void> {
		// ...
	}

	override fun updateFoo(foo: Foo): Mono<Void> {
		// ...
	}
}
```

Lưu ý rằng có những cân nhắc đặc biệt cho `Publisher` được trả về liên quan tới các tín hiệu hủy (cancellation) của Reactive Streams. Xem mục [Tín hiệu hủy](../5%20-%20Programmatic%20Transaction%20Management.md#tx-prog-operator-cancel) trong "Dùng TransactionalOperator" để biết thêm chi tiết.

> **Mẹo (Tip)**
>
> Khi `@Transactional` được kết hợp với `@Retryable`, retry advice được áp dụng ở ngoài cùng, nên mỗi lần thử lại chạy trong transaction riêng của nó. Xem [Kết hợp `@Retryable` với `@Transactional`](../../../2%20-%20Core%20Technologies/7%20-%20Resilience%20Features.md#resilience-annotations-retryable-combining-transactional) để biết chi tiết.

<a id="transaction-declarative-annotations-method-visibility"></a>
> **Khả năng hiển thị của method và `@Transactional` trong chế độ proxy (Method visibility and `@Transactional` in proxy mode)**
>
> Annotation `@Transactional` thường được dùng trên các method có visibility `public`. Kể từ 6.0, các method `protected` hoặc package-visible cũng có thể được làm cho có transaction với class-based proxy theo mặc định. Lưu ý rằng các method có transaction trong interface-based proxy phải luôn là `public` và được định nghĩa trong interface được proxy. Với cả hai loại proxy, chỉ các lời gọi method từ bên ngoài đi qua proxy mới bị chặn (intercept).
>
> Nếu bạn muốn xử lý visibility của method nhất quán giữa các loại proxy khác nhau (vốn là mặc định cho tới 5.3), hãy cân nhắc chỉ định `publicMethodsOnly`:

```java
/**
 * Register a custom AnnotationTransactionAttributeSource with the
 * publicMethodsOnly flag set to true to consistently ignore non-public methods.
 * @see ProxyTransactionManagementConfiguration#transactionAttributeSource()
 */
@Bean
TransactionAttributeSource transactionAttributeSource() {
	return new AnnotationTransactionAttributeSource(true);
}
```

> Spring TestContext Framework cũng hỗ trợ các method test `@Transactional` không phải private theo mặc định. Xem [Quản lý Transaction](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html) trong chương testing để có ví dụ.

Bạn có thể áp dụng annotation `@Transactional` cho một định nghĩa interface, một method trên interface, một định nghĩa class, hoặc một method trên class. Tuy nhiên, chỉ riêng sự hiện diện của annotation `@Transactional` là không đủ để kích hoạt hành vi transaction. Annotation `@Transactional` chỉ là metadata có thể được hạ tầng runtime tương ứng tiêu thụ, hạ tầng này dùng metadata đó để cấu hình các bean thích hợp với hành vi transaction. Trong các ví dụ trên dùng cấu hình bằng lập trình, annotation `@EnableTransactionManagement` bật việc quản lý transaction thực sự lúc runtime. Còn trong ví dụ trên dùng cấu hình XML, phần tử `<tx:annotation-driven/>` bật việc quản lý transaction thực sự lúc runtime.

> **Mẹo (Tip)**
>
> Đội ngũ Spring khuyến nghị bạn chú thích các method của class cụ thể (concrete class) bằng annotation `@Transactional`, thay vì dựa vào các method được chú thích trong interface, dù cách sau có hoạt động với interface-based proxy và target-class proxy kể từ 5.0. Vì annotation Java không được kế thừa từ interface, các annotation khai báo trên interface vẫn không được hạ tầng weaving nhận biết khi dùng chế độ AspectJ, nên aspect không được áp dụng. Hệ quả là các annotation transaction của bạn có thể bị âm thầm bỏ qua: code của bạn có thể trông như "hoạt động" cho tới khi bạn test một kịch bản rollback.

> **Ghi chú (Note)**
>
> Trong chế độ proxy (mặc định), chỉ các lời gọi method từ bên ngoài đi qua proxy mới bị chặn. Điều này có nghĩa là tự gọi (self-invocation – thực chất là một method trong object đích gọi một method khác của object đích) không dẫn tới một transaction thực sự lúc runtime, ngay cả khi method được gọi được đánh dấu `@Transactional`. Ngoài ra, proxy phải được khởi tạo đầy đủ để cung cấp hành vi mong đợi, vì vậy bạn không nên dựa vào tính năng này trong code khởi tạo — ví dụ, trong một method `@PostConstruct`.

Hãy cân nhắc dùng chế độ AspectJ (xem thuộc tính `mode` trong bảng sau) nếu bạn muốn các lời gọi tự thân cũng được bọc trong transaction. Trong trường hợp này, ngay từ đầu không có proxy nào. Thay vào đó, class đích được weave (tức là byte code của nó được sửa đổi) để hỗ trợ hành vi runtime của `@Transactional` trên mọi loại method.

**Bảng 1. Các thiết lập transaction dựa trên annotation**

| Thuộc tính XML | Thuộc tính annotation | Mặc định | Mô tả |
|---|---|---|---|
| `transaction-manager` | Không áp dụng (xem javadoc [`TransactionManagementConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/transaction/annotation/TransactionManagementConfigurer.html)) | `transactionManager` | Tên của transaction manager cần dùng. Chỉ bắt buộc nếu tên của transaction manager không phải `transactionManager`, như trong ví dụ trên. |
| `mode` | `mode` | `proxy` | Chế độ mặc định (`proxy`) xử lý các bean được chú thích để được proxy bằng framework AOP của Spring (theo ngữ nghĩa proxy, như đã thảo luận trước đó, chỉ áp dụng cho các lời gọi method đi qua proxy). Chế độ thay thế (`aspectj`) thay vào đó weave các class bị ảnh hưởng bằng transaction aspect AspectJ của Spring, sửa đổi byte code của class đích để áp dụng cho mọi loại lời gọi method. AspectJ weaving yêu cầu `spring-aspects.jar` trong classpath cũng như bật load-time weaving (hoặc compile-time weaving). (Xem [Cấu hình Spring](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw-spring) để biết chi tiết cách thiết lập load-time weaving.) |
| `proxy-target-class` | `proxyTargetClass` | `false` | Chỉ áp dụng cho chế độ `proxy`. Điều khiển loại proxy transaction được tạo cho các class được chú thích `@Transactional`. Nếu thuộc tính `proxy-target-class` được đặt là `true`, class-based proxy được tạo. Nếu `proxy-target-class` là `false` hoặc thuộc tính bị bỏ qua, JDK interface-based proxy chuẩn được tạo. (Xem [Cơ chế Proxy](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/8%20-%20Proxying%20Mechanisms.md) để có phân tích chi tiết về các loại proxy khác nhau.) |
| `order` | `order` | `Ordered.LOWEST_PRECEDENCE` | Định nghĩa thứ tự của advice transaction được áp dụng cho các bean được chú thích `@Transactional`. (Để biết thêm về các quy tắc liên quan tới thứ tự của AOP advice, xem [Thứ tự Advice](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/4%20-%20%40AspectJ%20support/4%20-%20Declaring%20Advice.md#aop-ataspectj-advice-ordering).) Không chỉ định thứ tự nghĩa là hệ thống con AOP sẽ quyết định thứ tự của advice. |

> **Ghi chú (Note)**
>
> Chế độ advice mặc định để xử lý annotation `@Transactional` là `proxy`, chỉ cho phép chặn các lời gọi đi qua proxy. Các lời gọi cục bộ trong cùng class không thể bị chặn theo cách đó. Để có chế độ chặn nâng cao hơn, hãy cân nhắc chuyển sang chế độ `aspectj` kết hợp với compile-time hoặc load-time weaving.

> **Ghi chú (Note)**
>
> Thuộc tính `proxy-target-class` điều khiển loại proxy transaction được tạo cho các class được chú thích `@Transactional`. Nếu `proxy-target-class` được đặt là `true`, class-based proxy được tạo. Nếu `proxy-target-class` là `false` hoặc thuộc tính bị bỏ qua, JDK interface-based proxy chuẩn được tạo. (Xem [Cơ chế Proxy](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/8%20-%20Proxying%20Mechanisms.md) để có thảo luận về các loại proxy khác nhau.)

> **Ghi chú (Note)**
>
> `@EnableTransactionManagement` và `<tx:annotation-driven/>` chỉ tìm `@Transactional` trên các bean trong cùng application context mà chúng được định nghĩa. Điều này có nghĩa là, nếu bạn đặt cấu hình dựa trên annotation trong một `WebApplicationContext` cho một `DispatcherServlet`, nó chỉ kiểm tra các bean `@Transactional` trong các controller của bạn chứ không trong các service. Xem [MVC](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html) để biết thêm thông tin.

Vị trí cụ thể nhất (most derived) được ưu tiên khi đánh giá các thiết lập transaction cho một method. Trong trường hợp ví dụ sau, class `DefaultFooService` được chú thích ở mức class với các thiết lập cho transaction read-only, nhưng annotation `@Transactional` trên method `updateFoo(Foo)` trong cùng class được ưu tiên hơn các thiết lập transaction được định nghĩa ở mức class.

**Java**

```java
@Transactional(readOnly = true)
public class DefaultFooService implements FooService {

	public Foo getFoo(String fooName) {
		// ...
	}

	// these settings have precedence for this method
	@Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
	public void updateFoo(Foo foo) {
		// ...
	}
}
```

**Kotlin**

```kotlin
@Transactional(readOnly = true)
class DefaultFooService : FooService {

	override fun getFoo(fooName: String): Foo {
		// ...
	}

	// these settings have precedence for this method
	@Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
	override fun updateFoo(foo: Foo) {
		// ...
	}
}
```

<a id="transaction-declarative-attransactional-settings"></a>
## Các thiết lập `@Transactional` (`@Transactional` Settings)

Annotation `@Transactional` là metadata chỉ định rằng một interface, class hoặc method phải có ngữ nghĩa transaction (ví dụ, "bắt đầu một transaction read-only hoàn toàn mới khi method này được gọi, tạm dừng mọi transaction hiện có"). Các thiết lập `@Transactional` mặc định như sau:

* Thiết lập propagation là `PROPAGATION_REQUIRED.`
* Mức isolation là `ISOLATION_DEFAULT.`
* Transaction là read-write.
* Timeout của transaction mặc định là timeout mặc định của hệ thống transaction bên dưới, hoặc không có nếu timeout không được hỗ trợ.
* Mọi `RuntimeException` hoặc `Error` đều kích hoạt rollback, còn mọi `Exception` checked thì không.

Bạn có thể thay đổi các thiết lập mặc định này. Bảng sau tóm tắt các property khác nhau của annotation `@Transactional`:

**Bảng 2. Các thiết lập `@Transactional`**

| Property | Kiểu | Mô tả |
|---|---|---|
| [value](#tx-multiple-tx-mgrs-with-attransactional) | `String` | Qualifier tùy chọn chỉ định transaction manager cần dùng. |
| `transactionManager` | `String` | Alias cho `value`. |
| `label` | Mảng các label `String` để thêm mô tả biểu cảm cho transaction. | Các label có thể được transaction manager đánh giá để gắn hành vi đặc thù của implementation với transaction thực tế. |
| [propagation](7%20-%20Transaction%20Propagation.md) | `enum`: `Propagation` | Thiết lập propagation tùy chọn. |
| `isolation` | `enum`: `Isolation` | Mức isolation tùy chọn. Chỉ áp dụng cho các giá trị propagation `REQUIRED` hoặc `REQUIRES_NEW`. |
| `timeout` | `int` (đơn vị giây) | Timeout transaction tùy chọn. Chỉ áp dụng cho các giá trị propagation `REQUIRED` hoặc `REQUIRES_NEW`. |
| `timeoutString` | `String` (đơn vị giây) | Cách thay thế để chỉ định `timeout` theo giây dưới dạng giá trị `String` — ví dụ, dưới dạng placeholder. |
| `readOnly` | `boolean` | Transaction read-write hay read-only. Chỉ áp dụng cho các giá trị `REQUIRED` hoặc `REQUIRES_NEW`. |
| `rollbackFor` | Mảng các object `Class`, phải kế thừa từ `Throwable.` | Mảng tùy chọn các kiểu exception phải gây ra rollback. |
| `rollbackForClassName` | Mảng các pattern tên exception. | Mảng tùy chọn các pattern tên exception phải gây ra rollback. |
| `noRollbackFor` | Mảng các object `Class`, phải kế thừa từ `Throwable.` | Mảng tùy chọn các kiểu exception không được gây ra rollback. |
| `noRollbackForClassName` | Mảng các pattern tên exception. | Mảng tùy chọn các pattern tên exception không được gây ra rollback. |

> **Mẹo (Tip)**
>
> Xem [Quy tắc rollback](3%20-%20Rolling%20Back%20a%20Declarative%20Transaction.md#transaction-declarative-rollback-rules) để biết thêm chi tiết về ngữ nghĩa quy tắc rollback, các pattern, và các cảnh báo liên quan tới khả năng khớp ngoài ý muốn của quy tắc rollback dựa trên pattern.

> **Ghi chú (Note)**
>
> Kể từ 6.2, bạn có thể thay đổi toàn cục hành vi rollback mặc định – ví dụ, thông qua `@EnableTransactionManagement(rollbackOn=ALL_EXCEPTIONS)`, dẫn tới rollback cho mọi exception phát sinh trong một transaction, kể cả mọi checked exception. Để tùy biến thêm, `AnnotationTransactionAttributeSource` cung cấp method `addDefaultRollbackRule(RollbackRuleAttribute)` cho các quy tắc mặc định tùy chỉnh.
>
> Lưu ý rằng các quy tắc rollback riêng của transaction ghi đè hành vi mặc định nhưng giữ lại giá trị mặc định đã chọn cho các exception không được chỉ định. Điều này đúng với cả `@Transactional` của Spring lẫn annotation `jakarta.transaction.Transactional` của JTA.
>
> Trừ khi bạn dựa vào các business exception kiểu EJB với hành vi commit, nên chuyển sang `ALL_EXCEPTIONS` để có ngữ nghĩa rollback nhất quán ngay cả trong trường hợp một checked exception (có thể vô tình) xảy ra. Ngoài ra, nên chuyển như vậy cho các ứng dụng dựa trên Kotlin, nơi hoàn toàn không có việc bắt buộc xử lý checked exception.

Hiện tại, bạn không thể kiểm soát tường minh tên của một transaction, trong đó 'tên' nghĩa là tên transaction xuất hiện trong transaction monitor và trong output log. Với transaction khai báo, tên transaction luôn là tên class đầy đủ của class được advise transaction + `.` + tên method. Ví dụ, nếu method `handlePayment(..)` của class `BusinessService` bắt đầu một transaction, tên của transaction sẽ là `com.example.BusinessService.handlePayment`.

<a id="tx-multiple-tx-mgrs-with-attransactional"></a>
## Nhiều Transaction Manager với `@Transactional` (Multiple Transaction Managers with `@Transactional`)

Hầu hết ứng dụng Spring chỉ cần một transaction manager duy nhất, nhưng có thể có những tình huống bạn muốn nhiều transaction manager độc lập trong một ứng dụng. Bạn có thể dùng thuộc tính `value` hoặc `transactionManager` của annotation `@Transactional` để tùy chọn chỉ định định danh của `TransactionManager` cần dùng. Đây có thể là tên bean hoặc giá trị qualifier của bean transaction manager. Ví dụ, dùng ký pháp qualifier, bạn có thể kết hợp code Java sau với các khai báo bean transaction manager sau trong application context:

**Java**

```java
public class TransactionalService {

	@Transactional("order")
	public void setSomething(String name) { ... }

	@Transactional("account")
	public void doSomething() { ... }

	@Transactional("reactive-account")
	public Mono<Void> doSomethingReactive() { ... }
}
```

**Kotlin**

```kotlin
class TransactionalService {

	@Transactional("order")
	fun setSomething(name: String) {
		// ...
	}

	@Transactional("account")
	fun doSomething() {
		// ...
	}

	@Transactional("reactive-account")
	fun doSomethingReactive(): Mono<Void> {
		// ...
	}
}
```

Listing sau cho thấy các khai báo bean:

```xml
<tx:annotation-driven/>

	<bean id="transactionManager1" class="org.springframework.jdbc.support.JdbcTransactionManager">
		...
		<qualifier value="order"/>
	</bean>

	<bean id="transactionManager2" class="org.springframework.jdbc.support.JdbcTransactionManager">
		...
		<qualifier value="account"/>
	</bean>

	<bean id="transactionManager3" class="org.springframework.data.r2dbc.connection.R2dbcTransactionManager">
		...
		<qualifier value="reactive-account"/>
	</bean>
```

Trong trường hợp này, các method riêng lẻ trên `TransactionalService` chạy dưới các transaction manager riêng biệt, được phân biệt bởi các qualifier `order`, `account` và `reactive-account`. Tên bean đích mặc định của `<tx:annotation-driven>`, `transactionManager`, vẫn được dùng nếu không tìm thấy bean `TransactionManager` nào có qualifier cụ thể.

> **Mẹo (Tip)**
>
> Nếu mọi method có transaction trên cùng một class dùng chung một qualifier, hãy cân nhắc khai báo một annotation `org.springframework.beans.factory.annotation.Qualifier` ở mức kiểu thay vào đó. Nếu giá trị của nó khớp với giá trị qualifier (hoặc tên bean) của một transaction manager cụ thể, transaction manager đó sẽ được dùng cho các định nghĩa transaction không có qualifier cụ thể trên chính `@Transactional`.
>
> Một qualifier mức kiểu như vậy có thể được khai báo trên class cụ thể, áp dụng cả cho các định nghĩa transaction từ một base class. Điều này thực chất ghi đè lựa chọn transaction manager mặc định cho mọi method không có qualifier của base class.
>
> Cuối cùng nhưng không kém phần quan trọng, một bean qualifier mức kiểu như vậy có thể phục vụ nhiều mục đích, ví dụ, với giá trị "order" nó có thể được dùng cho mục đích autowiring (xác định order repository) cũng như chọn transaction manager, miễn là các bean đích cho autowiring cũng như các định nghĩa transaction manager liên quan khai báo cùng giá trị qualifier. Giá trị qualifier như vậy chỉ cần là duy nhất trong một tập các bean khớp kiểu, không cần đóng vai trò như một ID.

<a id="tx-custom-attributes"></a>
## Annotation kết hợp tùy chỉnh (Custom Composed Annotations)

Nếu bạn thấy mình lặp lại việc dùng cùng các thuộc tính với `@Transactional` trên nhiều method khác nhau, [hỗ trợ meta-annotation của Spring](../../../2%20-%20Core%20Technologies/1%20-%20The%20IoC%20Container/10%20-%20Classpath%20Scanning%20and%20Managed%20Components.md#beans-meta-annotations) cho phép bạn định nghĩa các annotation kết hợp tùy chỉnh cho các trường hợp sử dụng cụ thể. Ví dụ, xét các định nghĩa annotation sau:

**Java**

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Transactional(transactionManager = "order", label = "causal-consistency")
public @interface OrderTx {
}

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Transactional(transactionManager = "account", label = "retryable")
public @interface AccountTx {
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Transactional(transactionManager = "order", label = ["causal-consistency"])
annotation class OrderTx

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@Transactional(transactionManager = "account", label = ["retryable"])
annotation class AccountTx
```

Các annotation trên cho phép ta viết lại ví dụ từ mục trước như sau:

**Java**

```java
public class TransactionalService {

	@OrderTx
	public void setSomething(String name) {
		// ...
	}

	@AccountTx
	public void doSomething() {
		// ...
	}
}
```

**Kotlin**

```kotlin
class TransactionalService {

	@OrderTx
	fun setSomething(name: String) {
		// ...
	}

	@AccountTx
	fun doSomething() {
		// ...
	}
}
```

Trong ví dụ trên, ta đã dùng cú pháp để định nghĩa qualifier của transaction manager và các label transaction, nhưng ta cũng có thể bao gồm hành vi propagation, quy tắc rollback, timeout và các tính năng khác.
