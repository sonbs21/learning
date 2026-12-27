# Định nghĩa Proxy ngắn gọn (Concise Proxy Definitions)

> Nguồn: [Concise Proxy Definitions](https://docs.spring.io/spring-framework/reference/core/aop-api/concise-proxy.html) (Spring Framework 7.1.0)

Đặc biệt khi định nghĩa các transactional proxy, bạn có thể kết thúc với nhiều định nghĩa proxy tương tự nhau. Việc dùng bean definition cha và con, cùng với inner bean definition, có thể giúp các định nghĩa proxy gọn gàng và ngắn gọn hơn nhiều.

Trước hết, ta tạo một bean definition cha, đóng vai trò template, cho proxy, như sau:

```xml
<bean id="txProxyTemplate" abstract="true"
		class="org.springframework.transaction.interceptor.TransactionProxyFactoryBean">
	<property name="transactionManager" ref="transactionManager"/>
	<property name="transactionAttributes">
		<props>
			<prop key="*">PROPAGATION_REQUIRED</prop>
		</props>
	</property>
</bean>
```

Bản thân definition này không bao giờ được khởi tạo, nên thực tế nó có thể chưa hoàn chỉnh. Sau đó, mỗi proxy cần tạo là một bean definition con, bọc đích của proxy dưới dạng một inner bean definition, vì dù sao đích cũng không bao giờ được dùng riêng. Ví dụ sau cho thấy một bean con như vậy:

```xml
<bean id="myService" parent="txProxyTemplate">
	<property name="target">
		<bean class="org.springframework.samples.MyServiceImpl">
		</bean>
	</property>
</bean>
```

Bạn có thể ghi đè các property từ template cha. Trong ví dụ sau, ta ghi đè các thiết lập lan truyền (propagation) transaction:

```xml
<bean id="mySpecialService" parent="txProxyTemplate">
	<property name="target">
		<bean class="org.springframework.samples.MySpecialServiceImpl">
		</bean>
	</property>
	<property name="transactionAttributes">
		<props>
			<prop key="get*">PROPAGATION_REQUIRED,readOnly</prop>
			<prop key="find*">PROPAGATION_REQUIRED,readOnly</prop>
			<prop key="load*">PROPAGATION_REQUIRED,readOnly</prop>
			<prop key="store*">PROPAGATION_REQUIRED</prop>
		</props>
	</property>
</bean>
```

Lưu ý rằng trong ví dụ bean cha, ta đã đánh dấu tường minh bean definition cha là abstract bằng cách đặt thuộc tính `abstract` thành `true`, như mô tả [trước đó](https://docs.spring.io/spring-framework/reference/core/beans/child-bean-definitions.html), để nó không bao giờ thực sự được khởi tạo. Application context (nhưng không phải các bean factory đơn giản) mặc định khởi tạo trước mọi singleton. Vì vậy, điều quan trọng (ít nhất là với singleton bean) là, nếu bạn có một bean definition (cha) mà bạn định chỉ dùng làm template, và definition này chỉ định một class, bạn phải đảm bảo đặt thuộc tính `abstract` thành `true`. Nếu không, application context sẽ thực sự cố khởi tạo trước nó.
