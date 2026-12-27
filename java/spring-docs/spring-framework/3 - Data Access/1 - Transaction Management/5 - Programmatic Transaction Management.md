# Quản lý Transaction bằng lập trình (Programmatic Transaction Management)

> Nguồn: [Programmatic Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction/programmatic.html) (Spring Framework 7.1.0)

Spring Framework cung cấp hai cách quản lý transaction bằng lập trình, bằng cách dùng:

* `TransactionTemplate` hoặc `TransactionalOperator`.
* Trực tiếp một implementation `TransactionManager`.

Đội ngũ Spring thường khuyến nghị `TransactionTemplate` cho quản lý transaction bằng lập trình trong các luồng imperative, và `TransactionalOperator` cho code reactive. Cách tiếp cận thứ hai tương tự việc dùng API `UserTransaction` của JTA, dù việc xử lý exception ít cồng kềnh hơn.

<a id="tx-prog-template"></a>
## Dùng `TransactionTemplate` (Using the `TransactionTemplate`)

`TransactionTemplate` áp dụng cùng cách tiếp cận như các template khác của Spring, như `JdbcTemplate`. Nó dùng cách tiếp cận callback (để giải phóng code ứng dụng khỏi việc phải làm phần boilerplate lấy và giải phóng các resource transaction) và tạo ra code hướng ý định (intention driven), ở chỗ code của bạn chỉ tập trung vào những gì bạn muốn làm.

> **Ghi chú (Note)**
>
> Như các ví dụ sau cho thấy, dùng `TransactionTemplate` hoàn toàn ràng buộc bạn với hạ tầng và API transaction của Spring. Quản lý transaction bằng lập trình có phù hợp với nhu cầu phát triển của bạn hay không là quyết định bạn phải tự đưa ra.

Code ứng dụng phải chạy trong một ngữ cảnh transaction và dùng tường minh `TransactionTemplate` trông giống ví dụ tiếp theo. Bạn, với tư cách lập trình viên ứng dụng, có thể viết một implementation `TransactionCallback` (thường được biểu diễn dưới dạng một anonymous inner class) chứa code bạn cần chạy trong ngữ cảnh một transaction. Sau đó bạn có thể truyền một instance `TransactionCallback` tùy chỉnh của mình vào method `execute(..)` được phơi bày trên `TransactionTemplate`. Ví dụ sau cho thấy cách làm:

**Java**

```java
public class SimpleService implements Service {

	// single TransactionTemplate shared amongst all methods in this instance
	private final TransactionTemplate transactionTemplate;

	// use constructor-injection to supply the PlatformTransactionManager
	public SimpleService(PlatformTransactionManager transactionManager) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	public Object someServiceMethod() {
		return transactionTemplate.execute(new TransactionCallback() {
			// the code in this method runs in a transactional context
			public Object doInTransaction(TransactionStatus status) {
				updateOperation1();
				return resultOfUpdateOperation2();
			}
		});
	}
}
```

**Kotlin**

```kotlin
// use constructor-injection to supply the PlatformTransactionManager
class SimpleService(transactionManager: PlatformTransactionManager) : Service {

	// single TransactionTemplate shared amongst all methods in this instance
	private val transactionTemplate = TransactionTemplate(transactionManager)

	fun someServiceMethod() = transactionTemplate.execute<Any?> {
		updateOperation1()
		resultOfUpdateOperation2()
	}
}
```

Nếu không có giá trị trả về, bạn có thể dùng class tiện lợi `TransactionCallbackWithoutResult` với một anonymous class, như sau:

**Java**

```java
transactionTemplate.execute(new TransactionCallbackWithoutResult() {
	protected void doInTransactionWithoutResult(TransactionStatus status) {
		updateOperation1();
		updateOperation2();
	}
});
```

**Kotlin**

```kotlin
transactionTemplate.execute(object : TransactionCallbackWithoutResult() {
	override fun doInTransactionWithoutResult(status: TransactionStatus) {
		updateOperation1()
		updateOperation2()
	}
})
```

Code trong callback có thể rollback transaction bằng cách gọi method `setRollbackOnly()` trên object `TransactionStatus` được cung cấp, như sau:

**Java**

```java
transactionTemplate.execute(new TransactionCallbackWithoutResult() {

	protected void doInTransactionWithoutResult(TransactionStatus status) {
		try {
			updateOperation1();
			updateOperation2();
		} catch (SomeBusinessException ex) {
			status.setRollbackOnly();
		}
	}
});
```

**Kotlin**

```kotlin
transactionTemplate.execute(object : TransactionCallbackWithoutResult() {

	override fun doInTransactionWithoutResult(status: TransactionStatus) {
		try {
			updateOperation1()
			updateOperation2()
		} catch (ex: SomeBusinessException) {
			status.setRollbackOnly()
		}
	}
})
```

<a id="tx-prog-template-settings"></a>
### Chỉ định thiết lập Transaction (Specifying Transaction Settings)

Bạn có thể chỉ định các thiết lập transaction (như chế độ propagation, mức isolation, timeout, v.v.) trên `TransactionTemplate` bằng lập trình hoặc trong cấu hình. Mặc định, các instance `TransactionTemplate` có [các thiết lập transaction mặc định](4%20-%20Declarative%20Transaction%20Management/5%20-%20tx%20advice%20Settings.md). Ví dụ sau cho thấy việc tùy biến bằng lập trình các thiết lập transaction cho một `TransactionTemplate` cụ thể:

**Java**

```java
public class SimpleService implements Service {

	private final TransactionTemplate transactionTemplate;

	public SimpleService(PlatformTransactionManager transactionManager) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);

		// the transaction settings can be set here explicitly if so desired
		this.transactionTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_UNCOMMITTED);
		this.transactionTemplate.setTimeout(30); // 30 seconds
		// and so forth...
	}
}
```

**Kotlin**

```kotlin
class SimpleService(transactionManager: PlatformTransactionManager) : Service {

	private val transactionTemplate = TransactionTemplate(transactionManager).apply {
		// the transaction settings can be set here explicitly if so desired
		isolationLevel = TransactionDefinition.ISOLATION_READ_UNCOMMITTED
		timeout = 30 // 30 seconds
		// and so forth...
	}
}
```

Ví dụ sau định nghĩa một `TransactionTemplate` với một số thiết lập transaction tùy chỉnh bằng cấu hình XML của Spring:

```xml
<bean id="sharedTransactionTemplate"
		class="org.springframework.transaction.support.TransactionTemplate">
	<property name="isolationLevelName" value="ISOLATION_READ_UNCOMMITTED"/>
	<property name="timeout" value="30"/>
</bean>
```

Sau đó bạn có thể tiêm `sharedTransactionTemplate` vào bao nhiêu service tùy cần.

Cuối cùng, các instance của class `TransactionTemplate` là thread-safe, ở chỗ các instance không duy trì trạng thái hội thoại (conversational state) nào. Tuy nhiên, các instance `TransactionTemplate` có duy trì trạng thái cấu hình. Vì vậy, dù nhiều class có thể dùng chung một instance `TransactionTemplate`, nếu một class cần dùng `TransactionTemplate` với thiết lập khác (ví dụ, một mức isolation khác), bạn cần tạo hai instance `TransactionTemplate` riêng biệt.

<a id="tx-prog-operator"></a>
## Dùng `TransactionalOperator` (Using the `TransactionalOperator`)

`TransactionalOperator` theo một thiết kế toán tử tương tự các toán tử reactive khác. Nó dùng cách tiếp cận callback (để giải phóng code ứng dụng khỏi việc phải làm phần boilerplate lấy và giải phóng các resource transaction) và tạo ra code hướng ý định, ở chỗ code của bạn chỉ tập trung vào những gì bạn muốn làm.

> **Ghi chú (Note)**
>
> Như các ví dụ sau cho thấy, dùng `TransactionalOperator` hoàn toàn ràng buộc bạn với hạ tầng và API transaction của Spring. Quản lý transaction bằng lập trình có phù hợp với nhu cầu phát triển của bạn hay không là quyết định bạn phải tự đưa ra.

Code ứng dụng phải chạy trong một ngữ cảnh transaction và dùng tường minh `TransactionalOperator` trông giống ví dụ tiếp theo:

**Java**

```java
public class SimpleService implements Service {

	// single TransactionalOperator shared amongst all methods in this instance
	private final TransactionalOperator transactionalOperator;

	// use constructor-injection to supply the ReactiveTransactionManager
	public SimpleService(ReactiveTransactionManager transactionManager) {
		this.transactionalOperator = TransactionalOperator.create(transactionManager);
	}

	public Mono<Object> someServiceMethod() {

		// the code in this method runs in a transactional context

		Mono<Object> update = updateOperation1();

		return update.then(resultOfUpdateOperation2).as(transactionalOperator::transactional);
	}
}
```

**Kotlin**

```kotlin
// use constructor-injection to supply the ReactiveTransactionManager
class SimpleService(transactionManager: ReactiveTransactionManager) : Service {

	// single TransactionalOperator shared amongst all methods in this instance
	private val transactionalOperator = TransactionalOperator.create(transactionManager)

	suspend fun someServiceMethod() = transactionalOperator.executeAndAwait<Any?> {
		updateOperation1()
		resultOfUpdateOperation2()
	}
}
```

`TransactionalOperator` có thể được dùng theo hai cách:

* Kiểu toán tử dùng các kiểu của Project Reactor (`mono.as(transactionalOperator::transactional)`)
* Kiểu callback cho mọi trường hợp khác (`transactionalOperator.execute(TransactionCallback<T>)`)

Code trong callback có thể rollback transaction bằng cách gọi method `setRollbackOnly()` trên object `ReactiveTransaction` được cung cấp, như sau:

**Java**

```java
transactionalOperator.execute(new TransactionCallback<>() {

	public Mono<Object> doInTransaction(ReactiveTransaction status) {
		return updateOperation1().then(updateOperation2)
					.doOnError(SomeBusinessException.class, e -> status.setRollbackOnly());
	}
});
```

**Kotlin**

```kotlin
transactionalOperator.execute(object : TransactionCallback<Any> {

	override fun doInTransaction(status: ReactiveTransaction): Mono<Any> {
		return updateOperation1().then(updateOperation2)
					.doOnError(SomeBusinessException::class.java) { status.setRollbackOnly() }
	}
})
```

<a id="tx-prog-operator-cancel"></a>
### Tín hiệu hủy (Cancel Signals)

Trong Reactive Streams, một `Subscriber` có thể hủy `Subscription` của nó và dừng `Publisher`. Các toán tử trong Project Reactor, cũng như trong các thư viện khác, như `next()`, `take(long)`, `timeout(Duration)` và các toán tử khác có thể phát ra tín hiệu hủy. Không có cách nào biết lý do của việc hủy, là do lỗi hay đơn giản là không còn muốn tiêu thụ thêm. Kể từ phiên bản 5.3, tín hiệu hủy dẫn tới rollback. Do đó, điều quan trọng là phải cân nhắc các toán tử được dùng ở phía sau (downstream) của một `Publisher` có transaction. Đặc biệt trong trường hợp một `Flux` hoặc `Publisher` đa giá trị khác, toàn bộ output phải được tiêu thụ để transaction có thể hoàn tất.

<a id="tx-prog-operator-settings"></a>
### Chỉ định thiết lập Transaction (Specifying Transaction Settings)

Bạn có thể chỉ định các thiết lập transaction (như chế độ propagation, mức isolation, timeout, v.v.) cho `TransactionalOperator`. Mặc định, các instance `TransactionalOperator` có [các thiết lập transaction mặc định](4%20-%20Declarative%20Transaction%20Management/5%20-%20tx%20advice%20Settings.md). Ví dụ sau cho thấy việc tùy biến các thiết lập transaction cho một `TransactionalOperator` cụ thể:

**Java**

```java
public class SimpleService implements Service {

	private final TransactionalOperator transactionalOperator;

	public SimpleService(ReactiveTransactionManager transactionManager) {
		DefaultTransactionDefinition definition = new DefaultTransactionDefinition();

		// the transaction settings can be set here explicitly if so desired
		definition.setIsolationLevel(TransactionDefinition.ISOLATION_READ_UNCOMMITTED);
		definition.setTimeout(30); // 30 seconds
		// and so forth...

		this.transactionalOperator = TransactionalOperator.create(transactionManager, definition);
	}
}
```

**Kotlin**

```kotlin
class SimpleService(transactionManager: ReactiveTransactionManager) : Service {

	private val definition = DefaultTransactionDefinition().apply {
		// the transaction settings can be set here explicitly if so desired
		isolationLevel = TransactionDefinition.ISOLATION_READ_UNCOMMITTED
		timeout = 30 // 30 seconds
		// and so forth...
	}
	private val transactionalOperator = TransactionalOperator(transactionManager, definition)
}
```

<a id="transaction-programmatic-tm"></a>
## Dùng `TransactionManager` (Using the `TransactionManager`)

Các mục sau giải thích cách dùng bằng lập trình các transaction manager imperative và reactive.

<a id="transaction-programmatic-ptm"></a>
### Dùng `PlatformTransactionManager` (Using the `PlatformTransactionManager`)

Với transaction imperative, bạn có thể dùng trực tiếp một `org.springframework.transaction.PlatformTransactionManager` để quản lý transaction. Để làm vậy, truyền implementation `PlatformTransactionManager` bạn dùng vào bean thông qua một tham chiếu bean. Sau đó, bằng các object `TransactionDefinition` và `TransactionStatus`, bạn có thể khởi tạo transaction, rollback và commit. Ví dụ sau cho thấy cách làm:

**Java**

```java
DefaultTransactionDefinition def = new DefaultTransactionDefinition();
// explicitly setting the transaction name is something that can be done only programmatically
def.setName("SomeTxName");
def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

TransactionStatus status = txManager.getTransaction(def);
try {
	// put your business logic here
} catch (MyException ex) {
	txManager.rollback(status);
	throw ex;
}
txManager.commit(status);
```

**Kotlin**

```kotlin
val def = DefaultTransactionDefinition()
// explicitly setting the transaction name is something that can be done only programmatically
def.setName("SomeTxName")
def.propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRED

val status = txManager.getTransaction(def)
try {
	// put your business logic here
} catch (ex: MyException) {
	txManager.rollback(status)
	throw ex
}

txManager.commit(status)
```

<a id="transaction-programmatic-rtm"></a>
### Dùng `ReactiveTransactionManager` (Using the `ReactiveTransactionManager`)

Khi làm việc với transaction reactive, bạn có thể dùng trực tiếp một `org.springframework.transaction.ReactiveTransactionManager` để quản lý transaction. Để làm vậy, truyền implementation `ReactiveTransactionManager` bạn dùng vào bean thông qua một tham chiếu bean. Sau đó, bằng các object `TransactionDefinition` và `ReactiveTransaction`, bạn có thể khởi tạo transaction, rollback và commit. Ví dụ sau cho thấy cách làm:

**Java**

```java
DefaultTransactionDefinition def = new DefaultTransactionDefinition();
// explicitly setting the transaction name is something that can be done only programmatically
def.setName("SomeTxName");
def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

Mono<ReactiveTransaction> reactiveTx = txManager.getReactiveTransaction(def);

reactiveTx.flatMap(status -> {

	Mono<Object> tx = ...; // put your business logic here

	return tx.then(txManager.commit(status))
			.onErrorResume(ex -> txManager.rollback(status).then(Mono.error(ex)));
});
```

**Kotlin**

```kotlin
val def = DefaultTransactionDefinition()
// explicitly setting the transaction name is something that can be done only programmatically
def.setName("SomeTxName")
def.propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRED

val reactiveTx = txManager.getReactiveTransaction(def)
reactiveTx.flatMap { status ->

	val tx = ... // put your business logic here

	tx.then(txManager.commit(status))
			.onErrorResume { ex -> txManager.rollback(status).then(Mono.error(ex)) }
}
```

