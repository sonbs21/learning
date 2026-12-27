# Đăng ký một `LoadTimeWeaver` (Registering a `LoadTimeWeaver`)

> Nguồn: [Registering a `LoadTimeWeaver`](https://docs.spring.io/spring-framework/reference/core/beans/context-load-time-weaver.html) (Spring Framework 7.1.0)

`LoadTimeWeaver` được Spring dùng để biến đổi động các class khi chúng được nạp vào máy ảo Java (JVM).

Để bật load-time weaving (dệt lúc nạp class), bạn có thể thêm `@EnableLoadTimeWeaving` vào một trong các class `@Configuration`, như ví dụ sau:

**Java**

```java
@Configuration
@EnableLoadTimeWeaving
public class AppConfig {
}
```

**Kotlin**

```kotlin
@Configuration
@EnableLoadTimeWeaving
class AppConfig
```

Ngoài ra, với cấu hình XML, bạn có thể dùng phần tử `context:load-time-weaver`:

```xml
<beans>
	<context:load-time-weaver/>
</beans>
```

Khi đã được cấu hình cho `ApplicationContext`, bất kỳ bean nào trong `ApplicationContext` đó đều có thể implement `LoadTimeWeaverAware`, nhờ đó nhận được tham chiếu tới instance load-time weaver. Điều này đặc biệt hữu ích khi kết hợp với [hỗ trợ JPA của Spring](https://docs.spring.io/spring-framework/reference/data-access/orm/jpa.html), nơi load-time weaving có thể cần thiết để biến đổi class JPA. Tham khảo javadoc của [`LocalContainerEntityManagerFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/orm/jpa/LocalContainerEntityManagerFactoryBean.html) để biết thêm chi tiết. Để biết thêm về load-time weaving với AspectJ, xem [Load-time Weaving with AspectJ in the Spring Framework](https://docs.spring.io/spring-framework/reference/core/aop/using-aspectj.html#aop-aj-ltw).
