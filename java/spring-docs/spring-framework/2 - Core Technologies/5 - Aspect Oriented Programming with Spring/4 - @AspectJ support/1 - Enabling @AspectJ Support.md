# Bật hỗ trợ @AspectJ (Enabling @AspectJ Support)

> Nguồn: [Enabling @AspectJ Support](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/aspectj-support.html) (Spring Framework 7.1.0)

Để dùng các aspect @AspectJ trong cấu hình Spring, bạn cần bật hỗ trợ của Spring cho việc cấu hình Spring AOP dựa trên các aspect @AspectJ và tự động proxy (auto-proxying) các bean dựa trên việc chúng có được các aspect đó advise hay không. Auto-proxying nghĩa là, nếu Spring xác định một bean được advise bởi một hoặc nhiều aspect, nó tự động sinh một proxy cho bean đó để chặn các lời gọi method và đảm bảo advice được chạy khi cần.

Hỗ trợ @AspectJ có thể được bật bằng cấu hình lập trình hoặc XML. Trong cả hai trường hợp, bạn cũng cần đảm bảo thư viện `org.aspectj:aspectjweaver` của AspectJ nằm trên classpath của ứng dụng (phiên bản 1.9 trở lên).

**Java**

```java
@Configuration
@EnableAspectJAutoProxy
public class ApplicationConfiguration {
}
```

**Kotlin**

```kotlin
@Configuration
@EnableAspectJAutoProxy
class ApplicationConfiguration
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xmlns:aop="http://www.springframework.org/schema/aop"
	   xsi:schemaLocation="http://www.springframework.org/schema/beans
			https://www.springframework.org/schema/beans/spring-beans.xsd
			http://www.springframework.org/schema/aop
			https://www.springframework.org/schema/aop/spring-aop.xsd">

	<aop:aspectj-autoproxy />
</beans>
```
