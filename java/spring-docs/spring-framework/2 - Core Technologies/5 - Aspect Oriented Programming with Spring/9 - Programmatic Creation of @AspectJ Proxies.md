# Tạo Proxy @AspectJ bằng lập trình (Programmatic Creation of @AspectJ Proxies)

> Nguồn: [Programmatic Creation of @AspectJ Proxies](https://docs.spring.io/spring-framework/reference/core/aop/aspectj-programmatic.html) (Spring Framework 7.1.0)

Ngoài việc khai báo aspect trong cấu hình bằng `<aop:config>` hoặc `<aop:aspectj-autoproxy>`, cũng có thể tạo bằng lập trình các proxy advise object đích. Để biết đầy đủ chi tiết về AOP API của Spring, xem [chương tiếp theo](https://docs.spring.io/spring-framework/reference/core/aop-api.html). Ở đây, chúng tôi muốn tập trung vào khả năng tự động tạo proxy bằng các aspect @AspectJ.

Bạn có thể dùng class `org.springframework.aop.aspectj.annotation.AspectJProxyFactory` để tạo proxy cho một object đích được advise bởi một hoặc nhiều aspect @AspectJ. Cách dùng cơ bản của class này rất đơn giản, như ví dụ sau:

**Java**

```java
// create a factory that can generate a proxy for the given target object
AspectJProxyFactory factory = new AspectJProxyFactory(targetObject);

// add an aspect, the class must be an @AspectJ aspect
// you can call this as many times as you need with different aspects
factory.addAspect(SecurityManager.class);

// you can also add existing aspect instances, the type of the object supplied
// must be an @AspectJ aspect
factory.addAspect(usageTracker);

// now get the proxy object...
MyInterfaceType proxy = factory.getProxy();
```

**Kotlin**

```kotlin
// create a factory that can generate a proxy for the given target object
val factory = AspectJProxyFactory(targetObject)

// add an aspect, the class must be an @AspectJ aspect
// you can call this as many times as you need with different aspects
factory.addAspect(SecurityManager::class.java)

// you can also add existing aspect instances, the type of the object supplied
// must be an @AspectJ aspect
factory.addAspect(usageTracker)

// now get the proxy object...
val proxy = factory.getProxy<Any>()
```

Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/aspectj/annotation/AspectJProxyFactory.html) để biết thêm thông tin.
