# Sự kiện gắn với Transaction (Transaction-bound Events)

> Nguồn: [Transaction-bound Events](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html) (Spring Framework 7.1.0)

Kể từ Spring 4.2, listener của một event có thể được gắn với một giai đoạn (phase) của transaction. Ví dụ điển hình là xử lý event khi transaction đã hoàn tất thành công. Làm vậy cho phép dùng event linh hoạt hơn khi kết quả của transaction hiện tại thực sự quan trọng với listener.

Bạn có thể đăng ký một event listener thông thường bằng annotation `@EventListener`. Nếu cần gắn nó với transaction, hãy dùng `@TransactionalEventListener`. Khi làm vậy, listener mặc định được gắn với giai đoạn commit của transaction.

Ví dụ tiếp theo minh họa khái niệm này. Giả sử một component phát ra (publish) một event order-created và ta muốn định nghĩa một listener chỉ xử lý event đó khi transaction mà nó được phát ra đã commit thành công. Ví dụ sau thiết lập một event listener như vậy:

**Java**

```java
@Component
public class MyComponent {

	@TransactionalEventListener
	public void handleOrderCreatedEvent(CreationEvent<Order> creationEvent) {
		// ...
	}
}
```

**Kotlin**

```kotlin
@Component
class MyComponent {

	@TransactionalEventListener
	fun handleOrderCreatedEvent(creationEvent: CreationEvent<Order>) {
		// ...
	}
}
```

Annotation `@TransactionalEventListener` phơi bày thuộc tính `phase` cho phép bạn tùy chỉnh giai đoạn của transaction mà listener sẽ được gắn vào. Các giai đoạn hợp lệ là `BEFORE_COMMIT`, `AFTER_COMMIT` (mặc định), `AFTER_ROLLBACK`, cũng như `AFTER_COMPLETION` gộp chung việc hoàn tất transaction (dù là commit hay rollback).

Nếu không có transaction nào đang chạy, listener hoàn toàn không được gọi, vì ta không thể đáp ứng ngữ nghĩa được yêu cầu. Tuy nhiên, bạn có thể ghi đè hành vi đó bằng cách đặt thuộc tính `fallbackExecution` của annotation thành `true`.

> **Ghi chú (Note)**
>
> Kể từ 6.1, `@TransactionalEventListener` có thể làm việc với transaction gắn với thread do `PlatformTransactionManager` quản lý cũng như transaction reactive do `ReactiveTransactionManager` quản lý. Với loại thứ nhất, listener được đảm bảo thấy transaction gắn với thread hiện tại. Vì loại thứ hai dùng Reactor context thay vì biến thread-local, transaction context cần được đưa vào instance event được phát ra làm nguồn của event. Xem javadoc [`TransactionalEventPublisher`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/transaction/reactive/TransactionalEventPublisher.html) để biết chi tiết.
