# Dùng `@Transactional` với AspectJ (Using `@Transactional` with AspectJ)

> Nguồn: [Using `@Transactional` with AspectJ](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/aspectj.html) (Spring Framework 7.1.0)

Bạn cũng có thể dùng hỗ trợ `@Transactional` của Spring Framework bên ngoài Spring container bằng một aspect AspectJ. Để làm vậy, trước tiên hãy chú thích các class (và tùy chọn các method của class) bằng annotation `@Transactional`, rồi liên kết (weave) ứng dụng của bạn với `org.springframework.transaction.aspectj.AnnotationTransactionAspect` được định nghĩa trong file `spring-aspects.jar`. Bạn cũng phải cấu hình aspect với một transaction manager. Bạn có thể dùng IoC container của Spring Framework để đảm nhận việc tiêm phụ thuộc cho aspect. Cách đơn giản nhất để cấu hình aspect quản lý transaction là dùng phần tử `<tx:annotation-driven/>` và đặt thuộc tính `mode` thành `aspectj` như mô tả trong [Dùng `@Transactional`](6%20-%20Using%20Transactional.md). Vì ở đây ta tập trung vào các ứng dụng chạy bên ngoài Spring container, ta sẽ chỉ bạn cách làm bằng lập trình.

> **Ghi chú (Note)**
>
> Trước khi tiếp tục, bạn có thể muốn đọc lần lượt [Dùng `@Transactional`](6%20-%20Using%20Transactional.md) và [AOP](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/0%20-%20Aspect%20Oriented%20Programming%20with%20Spring.md).

Ví dụ sau cho thấy cách tạo một transaction manager và cấu hình `AnnotationTransactionAspect` để dùng nó:

**Java**

```java
// construct an appropriate transaction manager
DataSourceTransactionManager txManager = new DataSourceTransactionManager(getDataSource());

// configure the AnnotationTransactionAspect to use it; this must be done before executing any transactional methods
AnnotationTransactionAspect.aspectOf().setTransactionManager(txManager);
```

**Kotlin**

```kotlin
// construct an appropriate transaction manager
val txManager = DataSourceTransactionManager(getDataSource())

// configure the AnnotationTransactionAspect to use it; this must be done before executing any transactional methods
AnnotationTransactionAspect.aspectOf().transactionManager = txManager
```

> **Ghi chú (Note)**
>
> Khi dùng aspect này, bạn phải chú thích class hiện thực (hoặc các method trong class đó, hoặc cả hai), không phải interface (nếu có) mà class implement. AspectJ tuân theo quy tắc của Java rằng annotation trên interface không được kế thừa.

Annotation `@Transactional` trên một class chỉ định ngữ nghĩa transaction mặc định cho việc thực thi bất kỳ method public nào trong class.

Annotation `@Transactional` trên một method trong class ghi đè ngữ nghĩa transaction mặc định do annotation của class đưa ra (nếu có). Bạn có thể chú thích bất kỳ method nào, bất kể visibility.

Để weave ứng dụng của bạn với `AnnotationTransactionAspect`, bạn phải hoặc build ứng dụng bằng AspectJ (xem [AspectJ Development Guide](https://www.eclipse.org/aspectj/doc/released/devguide/index.html)) hoặc dùng load-time weaving. Xem [Load-time weaving với AspectJ trong Spring Framework](../../../2%20-%20Core%20Technologies/5%20-%20Aspect%20Oriented%20Programming%20with%20Spring/10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw) để có thảo luận về load-time weaving với AspectJ.
