# Các tính năng Resilience (Resilience Features)

> Nguồn: [Resilience Features](https://docs.spring.io/spring-framework/reference/core/resilience.html) (Spring Framework 7.1.0)

Kể từ 7.0, Spring Framework cốt lõi bao gồm các tính năng resilience (khả năng phục hồi/chịu lỗi) phổ biến, cụ thể là các annotation [`@Retryable`](#resilience-annotations-retryable) và [`@ConcurrencyLimit`](#resilience-annotations-concurrencylimit) cho lời gọi method, cũng như [hỗ trợ retry bằng lập trình](#resilience-programmatic-retry).

<a id="resilience-annotations-retryable"></a>
## `@Retryable`

[`@Retryable`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/resilience/annotation/Retryable.html) là một annotation chỉ định các đặc tính retry (thử lại) cho một method riêng lẻ (khi annotation được khai báo ở mức method), hoặc cho mọi method được gọi qua proxy trong một cây phân cấp class cho trước (khi annotation được khai báo ở mức kiểu).

```java
@Retryable
public void sendNotification() {
    this.jmsClient.destination("notifications").send(...);
}
```

Mặc định, lời gọi method sẽ được thử lại với bất kỳ exception nào bị ném ra: tối đa 3 lần thử lại (`maxRetries = 3`) sau lần thất bại đầu tiên, và độ trễ 1 giây giữa các lần thử. Nếu mọi lần thử đều thất bại và retry policy đã cạn, exception gốc cuối cùng từ method đích sẽ được lan truyền tới bên gọi.

> **Ghi chú (Note)**
>
> Một method `@Retryable` sẽ được gọi ít nhất một lần và được thử lại tối đa `maxRetries` lần, trong đó `maxRetries` là số lần thử lại tối đa. Cụ thể, `tổng số lần thử = 1 lần thử đầu + maxRetries lần thử`.
>
> Ví dụ, nếu `maxRetries` được đặt là `4`, method `@Retryable` sẽ được gọi ít nhất một lần và tối đa 5 lần.

Điều này có thể được điều chỉnh riêng cho từng method nếu cần — ví dụ, bằng cách thu hẹp các exception cần thử lại qua các thuộc tính `includes` và `excludes`. Các kiểu exception được cung cấp sẽ được so khớp với exception bị ném bởi một lần gọi thất bại cũng như với các nguyên nhân lồng nhau (nested cause).

```java
@Retryable(MessageDeliveryException.class)
public void sendNotification() {
    this.jmsClient.destination("notifications").send(...);
}
```

> **Ghi chú (Note)**
>
> `@Retryable(MessageDeliveryException.class)` là cách viết tắt của `@Retryable(includes = MessageDeliveryException.class)`.

> **Mẹo (Tip)**
>
> Với các trường hợp sử dụng nâng cao, bạn có thể chỉ định một `MethodRetryPredicate` tùy chỉnh qua thuộc tính `predicate` trong `@Retryable`, và predicate sẽ được dùng để quyết định có thử lại một lần gọi method thất bại hay không, dựa trên một `Method` và một `Throwable` cho trước – ví dụ, bằng cách kiểm tra message của `Throwable`.
>
> Predicate tùy chỉnh có thể kết hợp với `includes` và `excludes`; tuy nhiên, predicate tùy chỉnh sẽ luôn được áp dụng sau khi `includes` và `excludes` đã được áp dụng.

Hoặc cho 4 lần thử lại và chiến lược back-off lũy thừa (exponential back-off) kèm một chút jitter (độ dao động ngẫu nhiên):

```java
@Retryable(
        includes = MessageDeliveryException.class,
        maxRetries = 4,
        delay = 100,
        jitter = 10,
        multiplier = 2,
        maxDelay = 1000)
public void sendNotification() {
    this.jmsClient.destination("notifications").send(...);
}
```

> **Ghi chú (Note)**
>
> Khi `delay` là `0` kết hợp với `jitter` dương, độ trễ không bao giờ tăng bất kể `multiplier` được cấu hình là gì, vì vậy toàn bộ `jitter` đã cấu hình được áp dụng trực tiếp như một độ trễ ngẫu nhiên trong khoảng từ `0` tới `min(jitter, maxDelay)`.

Cuối cùng nhưng không kém phần quan trọng, `@Retryable` cũng hoạt động với các method reactive có kiểu trả về reactive, bọc pipeline bằng khả năng retry của Reactor:

```java
@Retryable(maxRetries = 4, delay = 100)
public Mono<Void> sendNotification() {
    return Mono.from(...); (1)
}
```

1. `Mono` thô này sẽ được bọc bằng một retry spec.

Để biết chi tiết về các đặc tính khác nhau, xem các thuộc tính annotation có sẵn trong [`@Retryable`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/resilience/annotation/Retryable.html).

> **Mẹo (Tip)**
>
> Một số thuộc tính trong `@Retryable` có biến thể kiểu `String` hỗ trợ property placeholder và SpEL, như một lựa chọn thay thế cho các thuộc tính annotation có kiểu cụ thể được dùng trong các ví dụ trên.

> **Mẹo (Tip)**
>
> Trong quá trình xử lý `@Retryable`, Spring phát ra (publish) một `MethodRetryEvent` cho mỗi exception đi ra từ method đích. Điều này có thể dùng để theo dõi/ghi log mọi exception gốc, trong khi bên gọi method `@Retryable` sẽ chỉ thấy exception cuối cùng.

<a id="resilience-annotations-retryable-combining"></a>
### Kết hợp `@Retryable` với các tính năng dựa trên proxy khác (Combining `@Retryable` with Other Proxy-Based Features)

Spring AOP áp dụng các interceptor theo một thứ tự cụ thể khi nhiều annotation như `@Retryable`, `@Transactional`, `@Cacheable` và `@Async` có mặt trên cùng một method. Chuỗi advice kết quả quyết định cách retry tương tác với từng tính năng, và hiểu chuỗi đó là điều quan trọng để dùng `@Retryable` đúng cách khi kết hợp với các annotation khác.

<a id="resilience-annotations-retryable-combining-transactional"></a>
#### Với `@Transactional` (With `@Transactional`)

Khi `@Transactional` và `@Retryable` được dùng cùng nhau, chuỗi advice là:

```text
Retry (OUTER) → Transaction (INNER) → target method
```

Mỗi lần thử lại bắt đầu một transaction mới. Nếu method đích ném exception, transaction bị rollback và `@Retryable` quyết định có thử lại hay không. Khi thành công, transaction được commit. Đây thường là hành vi mong muốn cho các lỗi tạm thời như deadlock cơ sở dữ liệu.

```java
@Transactional
@Retryable(TransientDataAccessException.class)
public void updateRecord() {
    // Each retry runs in its own transaction
}
```

> **Ghi chú (Note)**
>
> Vì retry interceptor nằm bên ngoài transaction interceptor, transaction hiện tại đã bị rollback vào lúc retry interceptor nhận được exception. Retry interceptor thấy cùng exception, chưa bị bọc, mà method đích đã ném ra.

> **Mẹo (Tip)**
>
> Xem [Dùng `@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) để biết chi tiết chung về quản lý transaction dạng khai báo.

<a id="resilience-annotations-retryable-combining-cacheable"></a>
#### Với `@Cacheable` (With `@Cacheable`)

Khi `@Cacheable` và `@Retryable` được dùng cùng nhau, chuỗi advice là:

```text
Retry (OUTER) → Cache (INNER) → target method
```

Cache interceptor chạy ở mỗi lần thử. Nếu cache được điền dữ liệu giữa các lần thử (ví dụ, bởi một request đồng thời), các lần thử lại tiếp theo sẽ trả về giá trị đã cache mà không gọi method đích. Khi thành công, cache được điền như bình thường.

Thứ tự cố định này cũng áp dụng cho `@CacheEvict` và `@CachePut`, vì chúng dùng chung cache advisor bên dưới.

```java
@Cacheable("items")
@Retryable
public Item loadItem(String id) {
    // Retry wraps the cache lookup; each attempt checks the cache first
}
```

> **Mẹo (Tip)**
>
> Xem [Annotation `@Cacheable`](https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html#cache-annotations-cacheable) để biết chi tiết chung về caching dạng khai báo.

<a id="resilience-annotations-retryable-combining-async"></a>
#### Với `@Async` (With `@Async`)

Khi `@Async` và `@Retryable` được dùng cùng nhau, chuỗi advice là:

```text
Async (OUTER) → Retry (INNER) → target method
```

Method được gửi tới async executor một lần, và mọi lần thử lại chạy trên cùng thread async. Bên gọi nhận một `CompletableFuture` hoặc `Future` hoàn tất khi lần thử lại cuối cùng kết thúc (với một kết quả hoặc một exception cuối cùng).

```java
@Async
@Retryable
public CompletableFuture<String> fetchData() {
    // Retries happen on the async thread, not the calling thread
}
```

> **Ghi chú (Note)**
>
> Vì `@Async` nằm ngoài cùng, thread gọi không bao giờ bị chặn bởi độ trễ retry. Mọi lần thử lại, kể cả mọi độ trễ được cấu hình giữa chúng, đều diễn ra trên thread của async executor.

> **Mẹo (Tip)**
>
> Xem [Annotation `@Async`](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-async) để biết chi tiết chung về thực thi method bất đồng bộ.

<a id="resilience-annotations-retryable-combining-order"></a>
#### Điều chỉnh thứ tự Advice (Adjusting Advice Order)

Thứ tự `@Async` mô tả ở trên phản ánh `order` tương đối của `RetryAnnotationBeanPostProcessor` (được đăng ký bởi `@EnableResilientMethods`) và `AsyncAnnotationBeanPostProcessor` (được đăng ký bởi `@EnableAsync`). Cả hai đều là bean post-processor `Ordered` thông thường, vì vậy bạn có thể thay đổi thứ tự tương đối của chúng bằng cách đặt thuộc tính `order` trên `@EnableResilientMethods` và/hoặc `@EnableAsync`.

```java
@Configuration
@EnableResilientMethods(order = Ordered.LOWEST_PRECEDENCE) (1)
@EnableAsync(order = Ordered.LOWEST_PRECEDENCE - 1) (2)
class AppConfig {
}
```

1. Tăng order của retry post-processor để nó chạy sau async post-processor.
2. Giảm order của async post-processor để nó chạy trước retry post-processor. Kết quả là retry trở thành advice ngoài cùng và async là advice trong cùng, đảo ngược thứ tự mặc định.

> **Ghi chú (Note)**
>
> Với thứ tự đảo ngược như trên, các exception bị ném trong quá trình thực thi bất đồng bộ sẽ không được thử lại: retry interceptor chỉ thấy handle `Future`, được trả về ngay lập tức, thay vì kết quả của lời gọi bất đồng bộ. Cách sắp xếp như vậy chỉ thử lại các lỗi khi gửi đồng bộ (ví dụ, việc gửi task bị từ chối) và hiếm khi được mong muốn trong thực tế.

> **Ghi chú (Note)**
>
> Kỹ thuật này không áp dụng cho `@Transactional` hay `@Cacheable`. Advisor của chúng được đăng ký thông qua `InfrastructureAdvisorAutoProxyCreator` dùng chung của Spring, có `order` post-processor riêng cố định ở `Ordered.HIGHEST_PRECEDENCE` và không bị ảnh hưởng bởi thuộc tính `order` trên `@EnableTransactionManagement` hay `@EnableCaching` (thuộc tính đó chỉ ảnh hưởng tới thứ tự tương đối với các advisor khác trên cùng proxy). Kết quả là retry advice luôn được áp dụng bên ngoài `@Transactional` và `@Cacheable`, bất kể `order` được cấu hình trên `@EnableResilientMethods`.

<a id="resilience-annotations-concurrencylimit"></a>
## `@ConcurrencyLimit`

[`@ConcurrencyLimit`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/resilience/annotation/ConcurrencyLimit.html) là một annotation chỉ định giới hạn đồng thời (concurrency limit) cho một method riêng lẻ (khi annotation được khai báo ở mức method), hoặc cho mọi method được gọi qua proxy trong một cây phân cấp class cho trước (khi annotation được khai báo ở mức kiểu).

```java
@ConcurrencyLimit(10)
public void sendNotification() {
    this.jmsClient.destination("notifications").send(...);
}
```

Điều này nhằm bảo vệ tài nguyên đích khỏi bị truy cập từ quá nhiều thread cùng lúc, tương tự tác dụng của giới hạn kích thước pool cho một thread pool hoặc connection pool, vốn chặn truy cập nếu đạt tới giới hạn.

Bạn có thể tùy chọn đặt giới hạn là `1`, thực chất khóa việc truy cập tới instance bean đích:

```java
@ConcurrencyLimit(1)
public void sendNotification() {
    this.jmsClient.destination("notifications").send(...);
}
```

Việc giới hạn như vậy đặc biệt hữu ích với Virtual Thread, nơi thường không có giới hạn thread pool nào. Với các task bất đồng bộ, điều này có thể được ràng buộc trên [`SimpleAsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/task/SimpleAsyncTaskExecutor.html). Với các lời gọi đồng bộ, annotation này cung cấp hành vi tương đương thông qua [`ConcurrencyThrottleInterceptor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/interceptor/ConcurrencyThrottleInterceptor.html), vốn đã có từ Spring Framework 1.0 để dùng bằng lập trình với AOP framework.

> **Mẹo (Tip)**
>
> `@ConcurrencyLimit` cũng có thuộc tính `limitString` hỗ trợ property placeholder và SpEL, như một lựa chọn thay thế cho các ví dụ dựa trên `int` ở trên.

<a id="resilience-annotations-configuration"></a>
## Bật các Resilient Method (Enabling Resilient Methods)

Giống nhiều tính năng dựa trên annotation cốt lõi của Spring, `@Retryable` và `@ConcurrencyLimit` được thiết kế như metadata mà bạn có thể chọn tuân theo hoặc bỏ qua. Cách tiện lợi nhất để bật xử lý các annotation resilience là khai báo [`@EnableResilientMethods`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/resilience/annotation/EnableResilientMethods.html) trên một class `@Configuration` tương ứng.

Ngoài ra, các annotation này có thể được bật riêng lẻ bằng cách định nghĩa một bean `RetryAnnotationBeanPostProcessor` hoặc `ConcurrencyLimitBeanPostProcessor` trong context.

<a id="resilience-programmatic-retry"></a>
## Hỗ trợ Retry bằng lập trình (Programmatic Retry Support)

Trái với [`@Retryable`](#resilience-annotations-retryable) cung cấp một cách tiếp cận khai báo để chỉ định ngữ nghĩa retry cho các method trong các bean đăng ký trong `ApplicationContext`, [`RetryTemplate`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/retry/RetryTemplate.html) cung cấp một API lập trình để thử lại các khối code tùy ý.

Cụ thể, một `RetryTemplate` thực thi và có thể thử lại một thao tác [`Retryable`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/retry/Retryable.html) dựa trên một [`RetryPolicy`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/retry/RetryPolicy.html) đã cấu hình.

```java
var retryTemplate = new RetryTemplate(); (1)

retryTemplate.invoke(
        () -> jmsClient.destination("notifications").send(...));
```

1. Ngầm định dùng `RetryPolicy.withDefaults()`.

Mặc định, một thao tác retryable sẽ được thử lại với bất kỳ exception nào bị ném ra: tối đa 3 lần thử lại (`maxRetries = 3`) sau lần thất bại đầu tiên, và độ trễ 1 giây giữa các lần thử.

> **Ghi chú (Note)**
>
> Một thao tác retryable sẽ được thực thi ít nhất một lần và được thử lại tối đa `maxRetries` lần, trong đó `maxRetries` là số lần thử lại tối đa. Cụ thể, `tổng số lần thử = 1 lần thử đầu + maxRetries lần thử`.
>
> Ví dụ, nếu `maxRetries` được đặt là `4`, thao tác retryable sẽ được gọi ít nhất một lần và tối đa 5 lần.

Nếu bạn chỉ cần tùy chỉnh số lần thử lại, bạn có thể dùng factory method `RetryPolicy.withMaxRetries()` như minh họa dưới đây.

```java
var retryTemplate = new RetryTemplate(RetryPolicy.withMaxRetries(4)); (1)

retryTemplate.invoke(
        () -> jmsClient.destination("notifications").send(...));
```

1. Dùng tường minh `RetryPolicy.withMaxRetries(4)`.

Nếu bạn cần thu hẹp các kiểu exception cần thử lại, có thể làm được qua các builder method `includes()` và `excludes()`. Các kiểu exception được cung cấp sẽ được so khớp với exception bị ném bởi một thao tác thất bại cũng như với các nguyên nhân lồng nhau.

```java
var retryPolicy = RetryPolicy.builder()
        .includes(MessageDeliveryException.class) (1)
        .excludes(...) (2)
        .build();

var retryTemplate = new RetryTemplate(retryPolicy);

retryTemplate.invoke(
        () -> jmsClient.destination("notifications").send(...));
```

1. Chỉ định một hoặc nhiều kiểu exception cần bao gồm.
2. Chỉ định một hoặc nhiều kiểu exception cần loại trừ.

> **Mẹo (Tip)**
>
> Với các trường hợp sử dụng nâng cao, bạn có thể chỉ định một `Predicate<Throwable>` tùy chỉnh qua method `predicate()` trong `RetryPolicy.Builder`, và predicate sẽ được dùng để quyết định có thử lại một thao tác thất bại hay không, dựa trên một `Throwable` cho trước – ví dụ, bằng cách kiểm tra message của `Throwable`.
>
> Predicate tùy chỉnh có thể kết hợp với `includes` và `excludes`; tuy nhiên, predicate tùy chỉnh sẽ luôn được áp dụng sau khi `includes` và `excludes` đã được áp dụng.

Ví dụ sau minh họa cách cấu hình một `RetryPolicy` với 4 lần thử lại và chiến lược back-off lũy thừa kèm một chút jitter.

```java
var retryPolicy = RetryPolicy.builder()
        .includes(MessageDeliveryException.class)
        .maxRetries(4)
        .delay(Duration.ofMillis(100))
        .jitter(Duration.ofMillis(10))
        .multiplier(2)
        .maxDelay(Duration.ofSeconds(1))
        .build();

var retryTemplate = new RetryTemplate(retryPolicy);

retryTemplate.invoke(
        () -> jmsClient.destination("notifications").send(...));
```

> **Ghi chú (Note)**
>
> Khi `delay` bằng không kết hợp với `jitter` dương, độ trễ không bao giờ tăng bất kể `multiplier` được cấu hình là gì, vì vậy toàn bộ `jitter` đã cấu hình được áp dụng trực tiếp như một độ trễ ngẫu nhiên trong khoảng từ không tới `min(jitter, maxDelay)`.

> **Mẹo (Tip)**
>
> Dù các factory method và builder API của `RetryPolicy` bao quát hầu hết các kịch bản cấu hình phổ biến, bạn có thể implement một `RetryPolicy` tùy chỉnh để kiểm soát hoàn toàn các kiểu exception nên kích hoạt retry cũng như chiến lược [`BackOff`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/util/backoff/BackOff.html) cần dùng. Lưu ý rằng bạn cũng có thể cấu hình một chiến lược `BackOff` tùy chỉnh qua method `backOff()` trong `RetryPolicy.Builder`.

Lưu ý rằng các ví dụ trên áp dụng một mẫu tương tự lời gọi method `@Retryable`, trong đó exception gốc cuối cùng sẽ được lan truyền tới bên gọi, bằng cách dùng các biến thể `invoke` trên `RetryTemplate`, có sẵn cả loại có và không có giá trị trả về. Callback có thể ném unchecked exception, exception cuối cùng trong số đó được phơi bày để xử lý trực tiếp ở phía bên gọi:

```java
try {
    retryTemplate.invoke(
            () -> jmsClient.destination("notifications").send(...));
}
catch (MessageDeliveryException ex) {
    // coming out of the original JmsClient send method
}
```

```java
try {
    var result = retryTemplate.invoke(() -> {
        jmsClient.destination("notifications").send(...);
        return "result";
    });
}
catch (MessageDeliveryException ex) {
    // coming out of the original JmsClient send method
}
```

Các instance `RetryTemplate` rất nhẹ và có thể được tạo ngay khi cần, có thể kèm một retry policy cụ thể dùng cho một lời gọi cho trước:

```java
try {
    new RetryTemplate(RetryPolicy.withMaxRetries(4)).invoke(
            () -> jmsClient.destination("notifications").send(...));
}
catch (MessageDeliveryException ex) {
    // coming out of the original JmsClient send method
}
```

Để tương tác sâu hơn, bạn có thể dùng method `execute` của RetryTemplate. Bên gọi sẽ phải xử lý checked exception `RetryException` do `RetryTemplate` ném ra, exception này phơi bày kết quả của mọi lần thử:

```java
try {
    var result = retryTemplate.execute(() -> {
        jmsClient.destination("notifications").send(...);
        return "result";
    });
}
catch (RetryException ex) {
    // ex.getExceptions() / ex.getLastException() ...
}
```

Một [`RetryListener`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/retry/RetryListener.html) có thể được đăng ký với một `RetryTemplate` để phản ứng với các bước retry then chốt (trước hoặc sau một lần thử lại, v.v.) hoặc đơn giản với mọi lần thử gọi, có khả năng theo dõi mọi exception đi ra từ callback và mọi kết quả retry (cạn số lần, bị ngắt, hết thời gian). Điều này đặc biệt hữu ích khi dùng `invoke`, nơi không có trạng thái retry nào khác ngoài exception gốc cuối cùng được phơi bày:

```java
var retryTemplate = new RetryTemplate();
retryTemplate.setRetryListener(new RetryListener() {
    @Override
    public void onRetryableExecution(RetryPolicy retryPolicy, Retryable<?> retryable, RetryState retryState) {
        ...
    }
});

retryTemplate.invoke(
        () -> jmsClient.destination("notifications").send(...));
```

Bạn cũng có thể kết hợp nhiều listener qua một [`CompositeRetryListener`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/retry/support/CompositeRetryListener.html).
