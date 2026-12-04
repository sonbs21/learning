# Tạo AOP Proxy bằng lập trình với `ProxyFactory` (Creating AOP Proxies Programmatically with the `ProxyFactory`)

> Nguồn: [Creating AOP Proxies Programmatically with the `ProxyFactory`](https://docs.spring.io/spring-framework/reference/core/aop-api/prog.html) (Spring Framework 7.1.0)

Tạo AOP proxy bằng lập trình với Spring rất dễ. Điều này cho phép bạn dùng Spring AOP mà không phụ thuộc vào Spring IoC.

Các interface mà object đích implement được tự động proxy. Đoạn sau cho thấy việc tạo proxy cho một object đích, với một interceptor và một advisor:

**Java**

```java
ProxyFactory factory = new ProxyFactory(myBusinessInterfaceImpl);
factory.addAdvice(myMethodInterceptor);
factory.addAdvisor(myAdvisor);
MyBusinessInterface tb = (MyBusinessInterface) factory.getProxy();
```

**Kotlin**

```kotlin
val factory = ProxyFactory(myBusinessInterfaceImpl)
factory.addAdvice(myMethodInterceptor)
factory.addAdvisor(myAdvisor)
val tb = factory.proxy as MyBusinessInterface
```

Bước đầu tiên là dựng một object kiểu `org.springframework.aop.framework.ProxyFactory`. Bạn có thể tạo nó với một object đích, như ví dụ trên, hoặc chỉ định các interface cần proxy trong một constructor khác.

Bạn có thể thêm advice (với interceptor là một loại advice chuyên biệt), advisor, hoặc cả hai, và thao tác với chúng trong suốt vòng đời của `ProxyFactory`. Nếu bạn thêm một `IntroductionInterceptionAroundAdvisor`, bạn có thể khiến proxy implement thêm interface.

`ProxyFactory` cũng có các method tiện ích (kế thừa từ `AdvisedSupport`) cho phép bạn thêm các loại advice khác, như before và throws advice. `AdvisedSupport` là superclass của cả `ProxyFactory` và `ProxyFactoryBean`.

> **Mẹo (Tip)**
>
> Tích hợp việc tạo AOP proxy với IoC framework là thực hành tốt nhất trong hầu hết ứng dụng. Chúng tôi khuyến nghị bạn tách cấu hình ra khỏi code Java khi dùng AOP, như bạn nên làm nói chung.
