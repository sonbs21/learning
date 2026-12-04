# Cấu hình Container dựa trên Annotation (Annotation-based Container Configuration)

> Nguồn: [Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html) (Spring Framework 7.1.0)

Spring hỗ trợ toàn diện cấu hình dựa trên annotation, hoạt động trên metadata nằm ngay trong chính component class bằng cách dùng annotation trên khai báo class, method hoặc field liên quan. Như đã đề cập trong [Ví dụ: `AutowiredAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-bpp-examples-aabpp), Spring dùng các `BeanPostProcessor` kết hợp với annotation để giúp IoC container lõi nhận biết các annotation cụ thể.

Ví dụ, annotation [`@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html) cung cấp các khả năng giống như mô tả trong [Autowiring Collaborators](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html) nhưng với khả năng kiểm soát chi tiết hơn và phạm vi áp dụng rộng hơn. Ngoài ra, Spring hỗ trợ các annotation JSR-250, chẳng hạn `@PostConstruct` và `@PreDestroy`, cũng như hỗ trợ các annotation JSR-330 (Dependency Injection for Java) nằm trong package `jakarta.inject` như `@Inject` và `@Named`. Chi tiết về các annotation đó có thể xem trong [phần liên quan](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html).

> **Ghi chú (Note)**
>
> Việc tiêm qua annotation được thực hiện trước việc tiêm property bên ngoài. Vì vậy, cấu hình bên ngoài (ví dụ, các property bean chỉ định trong XML) thực chất sẽ ghi đè annotation cho các property khi được liên kết bằng cách tiếp cận kết hợp.

Về mặt kỹ thuật, bạn có thể đăng ký các post-processor dưới dạng các bean definition riêng lẻ, nhưng chúng đã được đăng ký ngầm sẵn trong `AnnotationConfigApplicationContext`.

Trong một thiết lập Spring dựa trên XML, bạn có thể thêm thẻ cấu hình sau để cho phép kết hợp với cấu hình dựa trên annotation:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:annotation-config/>

</beans>
```

Phần tử `<context:annotation-config/>` đăng ký ngầm các post-processor sau:

* [`ConfigurationClassPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ConfigurationClassPostProcessor.html)
* [`AutowiredAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/annotation/AutowiredAnnotationBeanPostProcessor.html)
* [`CommonAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/CommonAnnotationBeanPostProcessor.html)
* [`PersistenceAnnotationBeanPostProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/orm/jpa/support/PersistenceAnnotationBeanPostProcessor.html)
* [`EventListenerMethodProcessor`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/event/EventListenerMethodProcessor.html)

> **Ghi chú (Note)**
>
> `<context:annotation-config/>` chỉ tìm annotation trên các bean trong cùng application context nơi nó được định nghĩa. Điều này có nghĩa là, nếu bạn đặt `<context:annotation-config/>` trong một `WebApplicationContext` cho một `DispatcherServlet`, nó chỉ kiểm tra các bean `@Autowired` trong controller của bạn, chứ không kiểm tra trong service. Xem [The DispatcherServlet](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html) để biết thêm thông tin.
