# Sử dụng `CustomAutowireConfigurer`

> Nguồn: [Using `CustomAutowireConfigurer`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/custom-autowire-configurer.html) (Spring Framework 7.1.0)

[`CustomAutowireConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/annotation/CustomAutowireConfigurer.html) là một `BeanFactoryPostProcessor` cho phép bạn đăng ký các kiểu annotation qualifier tùy chỉnh của riêng mình, kể cả khi chúng không được gắn annotation `@Qualifier` của Spring. Ví dụ sau cho thấy cách dùng `CustomAutowireConfigurer`:

```xml
<bean id="customAutowireConfigurer"
		class="org.springframework.beans.factory.annotation.CustomAutowireConfigurer">
	<property name="customQualifierTypes">
		<set>
			<value>example.CustomQualifier</value>
		</set>
	</property>
</bean>
```

`AutowireCandidateResolver` xác định các ứng viên autowire dựa trên:

* Giá trị `autowire-candidate` của mỗi bean definition
* Mọi pattern `default-autowire-candidates` có trên phần tử `<beans/>`
* Sự có mặt của annotation `@Qualifier` và mọi annotation tùy chỉnh được đăng ký với `CustomAutowireConfigurer`

Khi nhiều bean đủ điều kiện làm ứng viên autowire, việc xác định bean "primary" như sau: nếu đúng một bean definition trong số các ứng viên có thuộc tính `primary` đặt thành `true`, bean đó được chọn. Với cấu hình dựa trên annotation, xem [Fine-tuning with `@Primary` or `@Fallback`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html).
