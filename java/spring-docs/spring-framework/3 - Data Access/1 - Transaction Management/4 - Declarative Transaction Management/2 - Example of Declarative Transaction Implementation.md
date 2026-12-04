# Ví dụ về hiện thực Transaction khai báo (Example of Declarative Transaction Implementation)

> Nguồn: [Example of Declarative Transaction Implementation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/first-example.html) (Spring Framework 7.1.0)

Xét interface sau và implementation đi kèm. Ví dụ này dùng các class `Foo` và `Bar` làm placeholder để bạn có thể tập trung vào cách dùng transaction mà không phải chú ý tới một domain model cụ thể. Với mục đích của ví dụ này, việc class `DefaultFooService` ném các instance `UnsupportedOperationException` trong thân mỗi method được hiện thực là tốt. Hành vi đó cho phép bạn thấy các transaction được tạo rồi bị rollback để phản hồi instance `UnsupportedOperationException`. Listing sau cho thấy interface `FooService`:

**Java**

```java
// the service interface that we want to make transactional

package x.y.service;

public interface FooService {

	Foo getFoo(String fooName);

	Foo getFoo(String fooName, String barName);

	void insertFoo(Foo foo);

	void updateFoo(Foo foo);

}
```

**Kotlin**

```kotlin
// the service interface that we want to make transactional

package x.y.service

interface FooService {

	fun getFoo(fooName: String): Foo

	fun getFoo(fooName: String, barName: String): Foo

	fun insertFoo(foo: Foo)

	fun updateFoo(foo: Foo)
}
```

Ví dụ sau cho thấy một implementation của interface trên:

**Java**

```java
package x.y.service;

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
package x.y.service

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

Giả sử hai method đầu của interface `FooService`, `getFoo(String)` và `getFoo(String, String)`, phải chạy trong ngữ cảnh một transaction với ngữ nghĩa read-only, và các method còn lại, `insertFoo(Foo)` và `updateFoo(Foo)`, phải chạy trong ngữ cảnh một transaction với ngữ nghĩa read-write. Cấu hình sau được giải thích chi tiết trong vài đoạn tiếp theo:

```xml
<!-- from the file 'context.xml' -->
<?xml version="1.0" encoding="UTF-8"?>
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

	<!-- the transactional advice (what 'happens'; see the <aop:advisor/> bean below) -->
	<tx:advice id="txAdvice" transaction-manager="txManager">
		<!-- the transactional semantics... -->
		<tx:attributes>
			<!-- all methods starting with 'get' are read-only -->
			<tx:method name="get*" read-only="true"/>
			<!-- other methods use the default transaction settings (see below) -->
			<tx:method name="*"/>
		</tx:attributes>
	</tx:advice>

	<!-- ensure that the above transactional advice runs for any execution
		of an operation defined by the FooService interface -->
	<aop:config>
		<aop:pointcut id="fooServiceOperation" expression="execution(* x.y.service.FooService.*(..))"/>
		<aop:advisor advice-ref="txAdvice" pointcut-ref="fooServiceOperation"/>
	</aop:config>

	<!-- don't forget the DataSource -->
	<bean id="dataSource" class="org.apache.commons.dbcp.BasicDataSource" destroy-method="close">
		<property name="driverClassName" value="oracle.jdbc.driver.OracleDriver"/>
		<property name="url" value="jdbc:oracle:thin:@rj-t42:1521:elvis"/>
		<property name="username" value="scott"/>
		<property name="password" value="tiger"/>
	</bean>

	<!-- similarly, don't forget the TransactionManager -->
	<bean id="txManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
		<property name="dataSource" ref="dataSource"/>
	</bean>

	<!-- other <bean/> definitions here -->

</beans>
```

Hãy xem xét cấu hình trên. Nó giả định rằng bạn muốn làm cho một service object, bean `fooService`, có transaction. Ngữ nghĩa transaction cần áp dụng được đóng gói trong định nghĩa `<tx:advice/>`. Định nghĩa `<tx:advice/>` được đọc là "mọi method bắt đầu bằng `get` sẽ chạy trong ngữ cảnh một transaction read-only, và mọi method khác sẽ chạy với ngữ nghĩa transaction mặc định". Thuộc tính `transaction-manager` của thẻ `<tx:advice/>` được đặt là tên của bean `TransactionManager` sẽ điều khiển các transaction (trong trường hợp này là bean `txManager`).

> **Mẹo (Tip)**
>
> Bạn có thể bỏ thuộc tính `transaction-manager` trong advice transaction (`<tx:advice/>`) nếu bean `TransactionManager` mà bạn muốn kết nối có tên là `transactionManager`. Nếu bean `TransactionManager` bạn muốn kết nối có tên khác, bạn phải dùng thuộc tính `transaction-manager` một cách tường minh, như trong ví dụ trên.

Định nghĩa `<aop:config/>` đảm bảo rằng advice transaction được định nghĩa bởi bean `txAdvice` chạy tại các điểm thích hợp trong chương trình. Đầu tiên, bạn định nghĩa một pointcut khớp với việc thực thi bất kỳ thao tác nào được định nghĩa trong interface `FooService` (`fooServiceOperation`). Sau đó bạn liên kết pointcut với `txAdvice` bằng một advisor. Kết quả cho biết rằng, khi thực thi một `fooServiceOperation`, advice được định nghĩa bởi `txAdvice` sẽ chạy.

Biểu thức được định nghĩa trong phần tử `<aop:pointcut/>` là một biểu thức pointcut AspectJ. Xem [phần AOP](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md) để biết thêm chi tiết về biểu thức pointcut trong Spring.

Một yêu cầu phổ biến là làm cho toàn bộ tầng service có transaction. Cách tốt nhất để làm điều này là thay đổi biểu thức pointcut để khớp với bất kỳ thao tác nào trong tầng service. Ví dụ sau cho thấy cách làm:

```xml
<aop:config>
	<aop:pointcut id="fooServiceMethods" expression="execution(* x.y.service.*.*(..))"/>
	<aop:advisor advice-ref="txAdvice" pointcut-ref="fooServiceMethods"/>
</aop:config>
```

> **Ghi chú (Note)**
>
> Trong ví dụ trên, giả định rằng mọi service interface của bạn được định nghĩa trong package `x.y.service`. Xem [phần AOP](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md) để biết thêm chi tiết.

Giờ khi đã phân tích cấu hình, có thể bạn đang tự hỏi: "Tất cả cấu hình này thực sự làm gì?"

Cấu hình trình bày trước đó được dùng để tạo một proxy có transaction bao quanh object được tạo từ bean definition `fooService`. Proxy được cấu hình với advice transaction để khi một method thích hợp được gọi trên proxy, một transaction được bắt đầu, tạm dừng, đánh dấu read-only, v.v., tùy theo cấu hình transaction gắn với method đó. Xét chương trình sau chạy thử cấu hình đã trình bày:

**Java**

```java
public final class Boot {

	public static void main(final String[] args) throws Exception {
		ApplicationContext ctx = new ClassPathXmlApplicationContext("context.xml");
		FooService fooService = ctx.getBean(FooService.class);
		fooService.insertFoo(new Foo());
	}
}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.getBean

fun main() {
	val ctx = ClassPathXmlApplicationContext("context.xml")
	val fooService = ctx.getBean<FooService>("fooService")
	fooService.insertFoo(Foo())
}
```

Output khi chạy chương trình trên sẽ giống như sau (output Log4J và stack trace từ `UnsupportedOperationException` do method `insertFoo(..)` của class `DefaultFooService` ném ra đã được cắt bớt cho rõ ràng):

```text
<!-- the Spring container is starting up... -->
[AspectJInvocationContextExposingAdvisorAutoProxyCreator] - Creating implicit proxy for bean 'fooService' with 0 common interceptors and 1 specific interceptors

<!-- the DefaultFooService is actually proxied -->
[JdkDynamicAopProxy] - Creating JDK dynamic proxy for [x.y.service.DefaultFooService]

<!-- ... the insertFoo(..) method is now being invoked on the proxy -->
[TransactionInterceptor] - Getting transaction for x.y.service.FooService.insertFoo

<!-- the transactional advice kicks in here... -->
[DataSourceTransactionManager] - Creating new transaction with name [x.y.service.FooService.insertFoo]
[DataSourceTransactionManager] - Acquired Connection [org.apache.commons.dbcp.PoolableConnection@a53de4] for JDBC transaction

<!-- the insertFoo(..) method from DefaultFooService throws an exception... -->
[RuleBasedTransactionAttribute] - Applying rules to determine whether transaction should rollback on java.lang.UnsupportedOperationException
[TransactionInterceptor] - Invoking rollback for transaction on x.y.service.FooService.insertFoo due to throwable [java.lang.UnsupportedOperationException]

<!-- and the transaction is rolled back (by default, RuntimeException instances cause rollback) -->
[DataSourceTransactionManager] - Rolling back JDBC transaction on Connection [org.apache.commons.dbcp.PoolableConnection@a53de4]
[DataSourceTransactionManager] - Releasing JDBC Connection after transaction
[DataSourceUtils] - Returning JDBC Connection to DataSource

Exception in thread "main" java.lang.UnsupportedOperationException at x.y.service.DefaultFooService.insertFoo(DefaultFooService.java:14)
<!-- AOP infrastructure stack trace elements removed for clarity -->
at $Proxy0.insertFoo(Unknown Source)
at Boot.main(Boot.java:11)
```

Để dùng quản lý transaction reactive, code phải dùng các kiểu reactive.

> **Ghi chú (Note)**
>
> Spring Framework dùng `ReactiveAdapterRegistry` để xác định kiểu trả về của một method có phải reactive hay không.

Listing sau cho thấy một phiên bản sửa đổi của `FooService` đã dùng trước đó, nhưng lần này code dùng các kiểu reactive:

**Java**

```java
// the reactive service interface that we want to make transactional

package x.y.service;

public interface FooService {

	Flux<Foo> getFoo(String fooName);

	Publisher<Foo> getFoo(String fooName, String barName);

	Mono<Void> insertFoo(Foo foo);

	Mono<Void> updateFoo(Foo foo);

}
```

**Kotlin**

```kotlin
// the reactive service interface that we want to make transactional

package x.y.service

interface FooService {

	fun getFoo(fooName: String): Flow<Foo>

	fun getFoo(fooName: String, barName: String): Publisher<Foo>

	fun insertFoo(foo: Foo) : Mono<Void>

	fun updateFoo(foo: Foo) : Mono<Void>
}
```

Ví dụ sau cho thấy một implementation của interface trên:

**Java**

```java
package x.y.service;

public class DefaultFooService implements FooService {

	@Override
	public Flux<Foo> getFoo(String fooName) {
		// ...
	}

	@Override
	public Publisher<Foo> getFoo(String fooName, String barName) {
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
package x.y.service

class DefaultFooService : FooService {

	override fun getFoo(fooName: String): Flow<Foo> {
		// ...
	}

	override fun getFoo(fooName: String, barName: String): Publisher<Foo> {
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

Quản lý transaction imperative và reactive có chung ngữ nghĩa cho ranh giới transaction và định nghĩa thuộc tính transaction. Khác biệt chính giữa transaction imperative và reactive là bản chất trì hoãn (deferred) của loại sau. `TransactionInterceptor` bọc kiểu reactive được trả về bằng một toán tử transaction để bắt đầu và dọn dẹp transaction. Vì vậy, việc gọi một method reactive có transaction sẽ trì hoãn việc quản lý transaction thực sự tới một kiểu subscription kích hoạt việc xử lý kiểu reactive.

Một khía cạnh khác của quản lý transaction reactive liên quan tới việc dữ liệu thoát ra ngoài (data escaping), vốn là hệ quả tự nhiên của mô hình lập trình.

Giá trị trả về của các method trong transaction imperative được trả về từ method có transaction khi method kết thúc thành công, để các kết quả tính toán dở dang không thoát ra khỏi phạm vi method.

Các method transaction reactive trả về một kiểu bọc reactive, đại diện cho một chuỗi tính toán cùng với lời hứa bắt đầu và hoàn tất việc tính toán.

Một `Publisher` có thể phát dữ liệu trong khi transaction đang diễn ra nhưng chưa chắc đã hoàn tất. Vì vậy, các method phụ thuộc vào việc hoàn tất thành công toàn bộ transaction cần đảm bảo việc hoàn tất và buffer kết quả ở code gọi.
