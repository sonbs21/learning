# Bean khởi tạo lười (Lazy-initialized Beans)

> Nguồn: [Lazy-initialized Beans](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-lazy-init.html) (Spring Framework 7.1.0)

Mặc định, các implementation của `ApplicationContext` tạo và cấu hình ngay (eagerly) tất cả các bean [singleton](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-singleton) như một phần của quá trình khởi tạo. Nhìn chung, việc khởi tạo trước (pre-instantiation) này là điều mong muốn, vì các lỗi trong cấu hình hoặc môi trường xung quanh được phát hiện ngay lập tức, thay vì vài giờ hay thậm chí vài ngày sau đó. Khi hành vi này không mong muốn, bạn có thể ngăn việc khởi tạo trước một singleton bean bằng cách đánh dấu bean definition đó là khởi tạo lười (lazy-initialized). Một bean khởi tạo lười báo cho IoC container tạo instance của bean khi nó được yêu cầu lần đầu tiên, thay vì lúc khởi động.

Hành vi này được điều khiển bằng annotation `@Lazy`, hoặc trong XML bằng thuộc tính `lazy-init` trên phần tử `<bean/>`, như ví dụ sau:

**Java**

```java
@Bean
@Lazy
ExpensiveToCreateBean lazy() {
	return new ExpensiveToCreateBean();
}

@Bean
AnotherBean notLazy() {
	return new AnotherBean();
}
```

**Kotlin**

```kotlin
@Bean
@Lazy
fun lazy(): ExpensiveToCreateBean {
	return ExpensiveToCreateBean()
}

@Bean
fun notLazy(): AnotherBean {
	return AnotherBean()
}
```

**Xml**

```xml
<bean id="lazy" class="com.something.ExpensiveToCreateBean" lazy-init="true"/>

<bean name="notLazy" class="com.something.AnotherBean"/>
```

Khi cấu hình trên được một `ApplicationContext` sử dụng, bean `lazy` không được khởi tạo trước khi `ApplicationContext` khởi động, trong khi bean `notLazy` thì được khởi tạo trước ngay.

Tuy nhiên, khi một bean khởi tạo lười là dependency của một singleton bean không khởi tạo lười, `ApplicationContext` sẽ tạo bean khởi tạo lười đó lúc khởi động, vì nó phải đáp ứng các dependency của singleton kia. Bean khởi tạo lười được tiêm vào một singleton bean ở chỗ khác không khởi tạo lười.

Bạn cũng có thể kiểm soát việc khởi tạo lười cho một tập các bean bằng cách dùng annotation `@Lazy` trên class được gắn `@Configuration`, hoặc trong XML bằng thuộc tính `default-lazy-init` trên phần tử `<beans/>`, như ví dụ sau:

**Java**

```java
@Configuration
@Lazy
public class LazyConfiguration {
	// No bean will be pre-instantiated...
}
```

**Kotlin**

```kotlin
@Configuration
@Lazy
class LazyConfiguration {
	// No bean will be pre-instantiated...
}
```

**Xml**

```xml
<beans default-lazy-init="true">

	<!-- No bean will be pre-instantiated... -->
</beans>
```
