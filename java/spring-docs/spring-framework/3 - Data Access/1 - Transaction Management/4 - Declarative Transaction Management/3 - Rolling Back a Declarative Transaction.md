# Rollback một Transaction khai báo (Rolling Back a Declarative Transaction)

> Nguồn: [Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) (Spring Framework 7.1.0)

Mục trước đã phác thảo những điều cơ bản về cách chỉ định các thiết lập transaction cho các class, thường là các class tầng service, theo cách khai báo trong ứng dụng. Mục này mô tả cách bạn có thể điều khiển việc rollback transaction theo cách khai báo đơn giản trong cấu hình XML. Để biết chi tiết về điều khiển ngữ nghĩa rollback theo cách khai báo với annotation `@Transactional`, xem [Các thiết lập `@Transactional`](6%20-%20Using%20Transactional.md#transaction-declarative-attransactional-settings).

Cách được khuyến nghị để báo cho hạ tầng transaction của Spring Framework biết rằng công việc của một transaction cần được rollback là ném một `Exception` từ code đang thực thi trong ngữ cảnh của một transaction. Code hạ tầng transaction của Spring Framework bắt mọi `Exception` chưa được xử lý khi nó nổi lên (bubble up) qua call stack và quyết định có đánh dấu transaction để rollback hay không.

Trong cấu hình mặc định, code hạ tầng transaction của Spring Framework chỉ đánh dấu một transaction để rollback trong trường hợp runtime exception, unchecked exception. Tức là khi exception được ném ra là instance hoặc subclass của `RuntimeException`. (Các instance `Error` mặc định cũng dẫn tới rollback.)

Cấu hình mặc định cũng hỗ trợ method `Try` của Vavr để kích hoạt rollback transaction khi nó trả về một 'Failure'. Điều này cho phép bạn xử lý lỗi theo phong cách hàm (functional) bằng Try và để transaction tự động rollback trong trường hợp thất bại. Để biết thêm thông tin về Try của Vavr, tham khảo [tài liệu chính thức của Vavr](https://vavr-io.github.io/vavr-docs/#_try). Đây là ví dụ cách dùng Try của Vavr với một method có transaction:

**Java**

```java
@Transactional
public Try<String> myTransactionalMethod() {
	// If myDataAccessOperation throws an exception, it will be caught by the
	// Try instance created with Try.of() and wrapped inside the Failure class
	// which can be checked using the isFailure() method on the Try instance.
	return Try.of(delegate::myDataAccessOperation);
}
```

Kể từ Spring Framework 6.1, cũng có cách xử lý đặc biệt cho các giá trị trả về `CompletableFuture` (và `Future` nói chung), kích hoạt rollback cho handle đó nếu nó đã hoàn tất với exception (exceptionally completed) tại thời điểm được trả về từ method gốc. Điều này dành cho các method `@Async` mà bản hiện thực method thực tế có thể cần tuân theo signature `CompletableFuture` (được tự động chuyển thành một handle bất đồng bộ thực sự cho lời gọi tới proxy bởi xử lý `@Async` lúc runtime), ưu tiên phơi bày lỗi trong handle được trả về thay vì ném lại exception:

**Java**

```java
@Transactional @Async
public CompletableFuture<String> myTransactionalMethod() {
	try {
		return CompletableFuture.completedFuture(delegate.myDataAccessOperation());
	}
	catch (DataAccessException ex) {
		return CompletableFuture.failedFuture(ex);
	}
}
```

Các checked exception được ném từ một method có transaction không dẫn tới rollback trong cấu hình mặc định. Bạn có thể cấu hình chính xác những kiểu `Exception` nào đánh dấu transaction để rollback, kể cả checked exception, bằng cách chỉ định các quy tắc rollback.

<a id="transaction-declarative-rollback-rules"></a>
> **Quy tắc rollback (Rollback rules)**
>
> Quy tắc rollback xác định liệu một transaction có nên bị rollback khi một exception cho trước bị ném ra hay không, và các quy tắc dựa trên kiểu exception hoặc mẫu (pattern) exception.
>
> Quy tắc rollback có thể được cấu hình trong XML qua các thuộc tính `rollback-for` và `no-rollback-for`, cho phép định nghĩa quy tắc dưới dạng pattern. Khi dùng [`@Transactional`](6%20-%20Using%20Transactional.md#transaction-declarative-attransactional-settings), quy tắc rollback có thể được cấu hình qua các thuộc tính `rollbackFor`/`noRollbackFor` và `rollbackForClassName`/`noRollbackForClassName`, cho phép định nghĩa quy tắc lần lượt dựa trên kiểu exception hoặc pattern.
>
> Khi một quy tắc rollback được định nghĩa bằng kiểu exception – ví dụ, qua `rollbackFor` – kiểu đó sẽ được dùng để so khớp với kiểu của exception bị ném. Cụ thể, với một kiểu exception được cấu hình `C`, một exception bị ném kiểu `T` sẽ được coi là khớp với `C` nếu `T` bằng `C` hoặc là subclass của `C`. Điều này mang lại an toàn kiểu và tránh mọi sự khớp ngoài ý muốn có thể xảy ra khi dùng pattern. Ví dụ, giá trị `jakarta.servlet.ServletException.class` sẽ chỉ khớp với các exception bị ném kiểu `jakarta.servlet.ServletException` và các subclass của nó.
>
> Khi một quy tắc rollback được định nghĩa bằng pattern exception, pattern có thể là tên class đầy đủ hoặc một chuỗi con của tên class đầy đủ của một kiểu exception (phải là subclass của `Throwable`), hiện chưa hỗ trợ wildcard. Ví dụ, giá trị `"jakarta.servlet.ServletException"` hoặc `"ServletException"` sẽ khớp với `jakarta.servlet.ServletException` và các subclass của nó.
>
> > **Cảnh báo (Warning)**
> >
> > Bạn phải cân nhắc kỹ một pattern cụ thể tới mức nào và có nên bao gồm thông tin package hay không (không bắt buộc). Ví dụ, `"Exception"` sẽ khớp với gần như mọi thứ và có lẽ sẽ che các quy tắc khác. `"java.lang.Exception"` sẽ đúng nếu `"Exception"` được dùng để định nghĩa một quy tắc cho mọi checked exception. Với các tên exception độc nhất hơn như `"BaseBusinessException"`, có lẽ không cần dùng tên class đầy đủ cho pattern exception.
> >
> > Hơn nữa, quy tắc rollback dựa trên pattern có thể dẫn tới các sự khớp ngoài ý muốn với các exception có tên tương tự và các nested class. Điều này là do một exception bị ném được coi là khớp với một quy tắc rollback dựa trên pattern nếu tên của exception đó chứa pattern exception được cấu hình cho quy tắc rollback. Ví dụ, với một quy tắc được cấu hình để khớp với `"com.example.CustomException"`, quy tắc đó sẽ khớp với exception tên `com.example.CustomExceptionV2` (một exception trong cùng package với `CustomException` nhưng có thêm hậu tố) hoặc exception tên `com.example.CustomException$AnotherException` (một exception được khai báo như nested class trong `CustomException`).

Snippet XML sau minh họa cách cấu hình rollback cho một kiểu `Exception` checked, đặc thù của ứng dụng, bằng cách cung cấp một pattern exception qua thuộc tính `rollback-for`:

```xml
<tx:advice id="txAdvice" transaction-manager="txManager">
	<tx:attributes>
		<tx:method name="get*" read-only="true" rollback-for="NoProductInStockException"/>
		<tx:method name="*"/>
	</tx:attributes>
</tx:advice>
```

Nếu bạn không muốn transaction bị rollback khi một exception bị ném ra, bạn cũng có thể chỉ định các quy tắc 'no rollback'. Ví dụ sau bảo hạ tầng transaction của Spring Framework commit transaction đi kèm ngay cả khi gặp một `InstrumentNotFoundException` chưa được xử lý:

```xml
<tx:advice id="txAdvice">
	<tx:attributes>
		<tx:method name="updateStock" no-rollback-for="InstrumentNotFoundException"/>
		<tx:method name="*"/>
	</tx:attributes>
</tx:advice>
```

Khi hạ tầng transaction của Spring Framework bắt một exception và tham chiếu các quy tắc rollback đã cấu hình để quyết định có đánh dấu transaction để rollback hay không, quy tắc khớp mạnh nhất sẽ thắng. Vì vậy, trong trường hợp cấu hình sau, mọi exception khác `InstrumentNotFoundException` đều dẫn tới rollback transaction đi kèm:

```xml
<tx:advice id="txAdvice">
	<tx:attributes>
		<tx:method name="*" rollback-for="Throwable" no-rollback-for="InstrumentNotFoundException"/>
	</tx:attributes>
</tx:advice>
```

Bạn cũng có thể chỉ ra việc cần rollback bằng lập trình. Dù đơn giản, quá trình này khá xâm lấn và ràng buộc chặt code của bạn với hạ tầng transaction của Spring Framework. Ví dụ sau cho thấy cách chỉ ra việc cần rollback bằng lập trình:

**Java**

```java
public void resolvePosition() {
	try {
		// some business logic...
	} catch (NoProductInStockException ex) {
		// trigger rollback programmatically
		TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	}
}
```

**Kotlin**

```kotlin
fun resolvePosition() {
	try {
		// some business logic...
	} catch (ex: NoProductInStockException) {
		// trigger rollback programmatically
		TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
	}
}
```

Bạn được khuyến khích mạnh mẽ dùng cách tiếp cận khai báo cho rollback nếu có thể. Rollback bằng lập trình có sẵn nếu bạn thực sự cần, nhưng việc dùng nó đi ngược lại mục tiêu đạt được một kiến trúc dựa trên POJO sạch sẽ.
