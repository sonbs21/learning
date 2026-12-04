# Callback Function trong Java

> Nguồn: [Callback Functions in Java – Baeldung](https://www.baeldung.com/java-callback-functions) (cập nhật lần cuối: 8/1/2024)

## 1. Tổng quan

**Callback function** là một hàm được truyền làm đối số cho một hàm khác và được thực thi khi hàm đó hoàn thành hoặc khi một sự kiện nào đó xảy ra. Trong đa số ngôn ngữ lập trình, callback đặc biệt hữu ích khi làm việc với code **bất đồng bộ** (asynchronous).

Trong bài này, ta sẽ tìm hiểu các trường hợp dùng callback trong thực tế với Java và cách cài đặt chúng.

## 2. Cài đặt Callback Function

Nói chung, ta có thể tạo callback trong Java bằng cách **công bố một interface** và **nhận implementation của nó làm tham số**. Callback như vậy có thể được gọi đồng bộ hoặc bất đồng bộ.

### 2.1. Callback đồng bộ

Thao tác **đồng bộ** (synchronous) là thao tác mà một tác vụ phải hoàn thành trước khi tác vụ khác bắt đầu.

Ví dụ, hãy tưởng tượng interface sau:

```java
public interface EventListener {

    String onTrigger();
}
```

Đoạn code trên khai báo interface `EventListener` với method `onTrigger()` trả về kiểu `String`. Đây sẽ là callback của ta.

Tiếp theo, khai báo một class cụ thể implement interface này:

```java
public class SynchronousEventListenerImpl implements EventListener {

    @Override
    public String onTrigger(){
        return "Synchronously running callback function";
    }
}
```

Class `SynchronousEventListenerImpl` implement interface `EventListener` như trên.

Tiếp theo, tạo class `SynchronousEventConsumer` chứa (compose) một instance của `EventListener` và gọi method `onTrigger()` của nó:

```java
public class SynchronousEventConsumer {

    private final EventListener eventListener;

    // constructor

    public String doSynchronousOperation(){
        System.out.println("Performing callback before synchronous Task");
        // any other custom operations
        return eventListener.onTrigger();
    }
}
```

Class `SynchronousEventConsumer` có thuộc tính `EventListener` được khởi tạo qua constructor. Khi method `doSynchronousOperation()` được gọi, nó trả về giá trị lấy từ method `onTrigger()` của `EventListener`.

Hãy viết test chứng minh rằng `doSynchronousOperation()` gọi method `onTrigger()` của listener và nhận giá trị trả về:

```java
EventListener listener = new SynchronousEventListenerImpl();
SynchronousEventConsumer synchronousEventConsumer = new SynchronousEventConsumer(listener);
String result = synchronousEventConsumer.doSynchronousOperation();

assertNotNull(result);
assertEquals("Synchronously running callback function", result);
```

> 📝 Ghi chú của người dịch:
> - Dòng `// constructor` là chỗ bài lược bỏ; cần tự viết `public SynchronousEventConsumer(EventListener eventListener) { this.eventListener = eventListener; }` thì test mới biên dịch được.
> - Câu in ra `"Performing callback before synchronous Task"` dễ gây hiểu nhầm: thực tế nó được in **trước khi** callback chạy, đúng hơn là "thực hiện tác vụ rồi mới gọi callback".
> - Vì `EventListener` chỉ có một method abstract nên nó là functional interface (xem bài 21). Thay vì viết class riêng, có thể truyền lambda: `new SynchronousEventConsumer(() -> "Synchronously running callback function")`.

### 2.2. Callback bất đồng bộ

Thao tác **bất đồng bộ** là các thao tác chạy song song với nhau. Khác với thao tác đồng bộ ở phần trước, tác vụ bất đồng bộ **không chặn** (non-blocking). Chúng không chờ nhau trước khi thực hiện công việc của mình. Hãy cập nhật interface `EventListener` để minh hoạ callback bất đồng bộ trong Java:

```java
public interface EventListener {

    String onTrigger();

    void respondToTrigger();
}
```

> 📝 Ghi chú của người dịch: thêm method abstract `respondToTrigger()` vào **chính** interface `EventListener` sẽ **làm hỏng** class `SynchronousEventListenerImpl` ở phần 2.1. Mình đã chạy thử, compiler báo:
> ```
> error: SynchronousEventListenerImpl is not abstract and does not override abstract method respondToTrigger() in EventListener
> ```
> Trong repo GitHub của bài, hai phiên bản nằm ở hai package khác nhau nên không đụng nhau. Nếu bạn gõ lại trong cùng một package, hãy đặt tên interface khác, hoặc khai báo `respondToTrigger()` là `default` method. Ngoài ra, interface có hai method abstract thì **không còn là functional interface**, không truyền lambda được nữa.

Tiếp theo, tạo một implementation cho `EventListener` đã sửa:

```java
public class AsynchronousEventListenerImpl implements EventListener {

    @Override
    public String onTrigger(){
        respondToTrigger();
        return "Asynchronously running callback function";
    }
    @Override
    public void respondToTrigger(){
        System.out.println("This is a side effect of the asynchronous trigger.");
    }
}
```

Class trên implement interface `EventListener` đã khai báo ở phần trước và trả về một chuỗi literal trong method `onTrigger()` được override.

Tiếp theo, ta khai báo class chạy method `onTrigger()` như một callback bất đồng bộ:

```java
public class AsynchronousEventConsumer{

    private EventListener listener;

    public AsynchronousEventConsumer(EventListener listener) {
        this.listener = listener;
    }

    public void doAsynchronousOperation(){
        System.out.println("Performing operation in Asynchronous Task");

        new Thread(() -> listener.onTrigger()).start();
    }
}
```

Class `AsynchronousEventConsumer` ở trên khai báo method `doAsynchronousOperation()`, gọi method `onTrigger()` của `EventListener` trong một **thread mới**.

Lưu ý rằng cách tạo một `Thread` mới cho mỗi lần gọi method là một **anti-pattern** và chỉ được dùng ở đây để minh hoạ. Code production nên dùng **thread pool** có kích thước và cấu hình phù hợp. Xem thêm các bài khác về concurrency trong Java.

Hãy kiểm chứng rằng chương trình thực sự gọi method `onTrigger()` từ bên trong `doAsynchronousOperation()`:

```java
EventListener listener = Mockito.mock(AsynchronousEventListenerImpl.class);
AsynchronousEventConsumer synchronousEventListenerConsumer = new AsynchronousEventConsumer(listener);
synchronousEventListenerConsumer.doAsynchronousOperation();

verify(listener, timeout(1000).times(1)).onTrigger();
```

> 📝 Ghi chú của người dịch:
> - **Giá trị trả về bị mất.** `new Thread(() -> listener.onTrigger())` gọi `onTrigger()` nhưng **vứt bỏ** chuỗi nó trả về; người gọi `doAsynchronousOperation()` (trả về `void`) không có cách nào nhận kết quả. Đó là lý do callback bất đồng bộ thường có kiểu **`void` và nhận kết quả qua tham số** (kiểu `Consumer<String>`), chứ không trả về giá trị.
> - Mình đã chạy thử (không dùng Mockito): dòng "Performing operation…" chạy trên thread `main`, còn callback chạy trên `Thread-0`. Đây chính là điểm khác biệt với callback đồng bộ.
> - Từ Java 8, cách hiện đại là **`CompletableFuture`**, vừa dùng thread pool sẵn có, vừa nhận được kết quả:
>   ```java
>   CompletableFuture.supplyAsync(listener::onTrigger)
>       .thenAccept(r -> System.out.println("got: " + r));
>   ```
>   Đã chạy thử: callback chạy trên `ForkJoinPool.commonPool-worker-1` và in `got: Asynchronously running callback function`.
> - Test dùng `Mockito.mock(...)` nên **code thật của `onTrigger()` không hề chạy** (dòng "This is a side effect…" không được in). Test chỉ kiểm tra *có gọi* hay không. `timeout(1000)` là cần thiết vì callback chạy trên thread khác, có thể chưa xong khi `verify` bắt đầu. Phần Mockito mình không chạy.
> - "Bất đồng bộ" nghĩa là **đồng thời** (concurrent), không nhất thiết **song song** (parallel) thật sự trên nhiều nhân CPU. Tên biến `synchronousEventListenerConsumer` trong test cũng đặt nhầm, vì thực ra nó là consumer bất đồng bộ.

### 2.3. Dùng Consumer

**Consumer** là functional interface hay dùng trong lập trình hàm với Java. Implementation của interface này nhận một đối số và thực hiện thao tác với đối số đó, nhưng không trả về kết quả.

Với `Consumer`, ta có thể truyền một method làm đối số cho method khác. Điều này cho phép ta gọi và chạy các thao tác của method bên trong từ method cha.

Xét một method tăng giá trị của một số biểu diễn tuổi (age). Ta truyền tuổi ban đầu làm đối số thứ nhất và một `Consumer` đóng vai trò method thứ hai để tăng tuổi.

Đây là cách cài đặt callback bằng `Consumer`:

```java
public class ConsumerCallback {
    public void getAge(int initialAge, Consumer<Integer> callback) {
        callback.accept(initialAge);
    }

    public void increaseAge(int initialAge, int ageDifference, Consumer<Integer> callback) {
        System.out.println("===== Increase age ====");

        int newAge = initialAge + ageDifference;
        callback.accept(newAge);
    }
}
```

Trong method `getAge()` ở trên, ta truyền biến `initialAge` làm đối số cho method `callback.accept()`. Method `accept()` nhận một đối số (ở đây là số nguyên), rồi thực hiện thao tác bất kỳ lên input thông qua method hoặc hàm được truyền vào `getAge()` làm đối số lúc runtime.

Method `increaseAge()` thực hiện việc tăng biến `initialAge`. Nó cộng `initialAge` với `ageDifference` rồi truyền kết quả vào method `accept()` của đối số thứ ba là `Consumer`.

Đây là phần minh hoạ cho các cài đặt trên:

```java
ConsumerCallback consumerCallback = new ConsumerCallback();
int ageDifference = 10;
AtomicInteger newAge1 = new AtomicInteger();
int initialAge = 20;
consumerCallback.getAge(initialAge, (initialAge1) -> {
    consumerCallback.increaseAge(initialAge, ageDifference, (newAge) -> {
        System.out.printf("New age ==> %s", newAge);
        newAge1.set(newAge);
    });
});
assertEquals(initialAge + ageDifference, newAge1.get());
```

Trong đoạn code trên, ta truyền một hàm vào method `getAge()`. Hàm này gọi method `increaseAge()` và kiểm tra rằng giá trị của biến `newAge` bằng tổng `initialAge` và `ageDifference`.

Các callback function trong ngữ cảnh này là những hàm được truyền vào các method `getAge()` và `increaseAge()`. Chúng được kích hoạt để thực hiện thao tác tuỳ ý sau khi mỗi method `getAge()` và `increaseAge()` hoàn thành công việc của mình.

> 📝 Ghi chú của người dịch:
> - Lambda ngoài cùng nhận tham số `initialAge1` nhưng **không dùng nó**, mà dùng lại biến `initialAge` bên ngoài. Đúng tinh thần callback phải là `increaseAge(initialAge1, ...)`: dùng giá trị mà `getAge` trả qua callback.
> - Phép `assertEquals` nằm **ngoài** callback, chứ không phải "hàm này kiểm tra" như bài mô tả. Nó chạy đúng chỉ vì cả hai callback đều **đồng bộ**: khi `getAge(...)` trả về thì `newAge1` đã được gán. Nếu callback chạy bất đồng bộ, assert có thể chạy trước và thất bại.
> - Phải dùng `AtomicInteger` (hoặc mảng 1 phần tử) vì lambda chỉ được dùng biến effectively final; ta không gán lại được một `int` bên ngoài từ trong lambda.
> - Lồng callback trong callback như thế này chính là mầm mống của **"callback hell"**. Với code bất đồng bộ thật, nên chain bằng `CompletableFuture.thenApply/thenAccept`.
> - `printf("New age ==> %s", newAge)` không có `%n` nên không xuống dòng (đã chạy thử, in `New age ==> 30`).

## 3. Kết luận

Trong bài này, ta đã học khái niệm callback function trong Java. Ta đã minh hoạ cách cài đặt callback đồng bộ và bất đồng bộ thông qua interface. Ta cũng đã học cách dùng functional interface `Consumer` của Java để thực hiện callback.

## Tóm tắt nhanh

| Kiểu | Cách làm | Callback chạy trên | Lưu ý |
|---|---|---|---|
| Đồng bộ | Nhận interface, gọi method của nó rồi trả kết quả | Thread của người gọi | Người gọi bị chặn tới khi callback xong |
| Bất đồng bộ (`new Thread`) | Gọi callback trong thread mới | Thread mới | Anti-pattern; mất giá trị trả về |
| Bất đồng bộ (hiện đại) | `CompletableFuture.supplyAsync(...).thenAccept(...)` | Thread pool | Nhận được kết quả, chain được |
| `Consumer<T>` | Truyền lambda nhận kết quả | Tuỳ method gọi nó | Tránh lồng nhiều tầng ("callback hell") |

Thêm method abstract vào interface đang có implementation sẽ làm hỏng các implementation đó; dùng `default` method hoặc interface mới.
