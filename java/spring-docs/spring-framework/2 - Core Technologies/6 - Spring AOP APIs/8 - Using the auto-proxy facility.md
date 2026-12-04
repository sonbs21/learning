# Dùng tính năng "auto-proxy" (Using the "auto-proxy" facility)

> Nguồn: [Using the "auto-proxy" facility](https://docs.spring.io/spring-framework/reference/core/aop-api/autoproxy.html) (Spring Framework 7.1.0)

Cho tới giờ, ta đã xem xét việc tạo AOP proxy một cách tường minh bằng `ProxyFactoryBean` hoặc factory bean tương tự.

Spring cũng cho phép ta dùng các bean definition "auto-proxy", có thể tự động proxy các bean definition được chọn. Điều này được xây dựng trên hạ tầng "bean post processor" của Spring, cho phép sửa đổi bất kỳ bean definition nào khi container nạp.

Trong mô hình này, bạn thiết lập một số bean definition đặc biệt trong file bean definition XML để cấu hình hạ tầng auto-proxy. Điều này cho phép bạn khai báo các đích đủ điều kiện để auto-proxy. Bạn không cần dùng `ProxyFactoryBean`.

Có hai cách để làm điều này:

* Dùng một auto-proxy creator tham chiếu tới các bean cụ thể trong context hiện tại.
* Một trường hợp đặc biệt của việc tạo auto-proxy đáng được xem xét riêng: tạo auto-proxy dựa trên các thuộc tính metadata ở mức mã nguồn.

<a id="aop-autoproxy-choices"></a>
## Các Bean Definition auto-proxy (Auto-proxy Bean Definitions)

Mục này đề cập các auto-proxy creator được cung cấp bởi package `org.springframework.aop.framework.autoproxy`.

<a id="aop-api-autoproxy"></a>
### `BeanNameAutoProxyCreator`

Class `BeanNameAutoProxyCreator` là một `BeanPostProcessor` tự động tạo AOP proxy cho các bean có tên khớp với giá trị literal hoặc ký tự đại diện. Ví dụ sau cho thấy cách tạo một bean `BeanNameAutoProxyCreator`:

```xml
<bean class="org.springframework.aop.framework.autoproxy.BeanNameAutoProxyCreator">
	<property name="beanNames" value="jdk*,onlyJdk"/>
	<property name="interceptorNames">
		<list>
			<value>myInterceptor</value>
		</list>
	</property>
</bean>
```

Giống `ProxyFactoryBean`, có một property `interceptorNames` thay vì một danh sách interceptor, để cho phép hành vi đúng với các prototype advisor. Các "interceptor" được đặt tên có thể là advisor hoặc bất kỳ loại advice nào.

Giống auto-proxying nói chung, điểm chính của việc dùng `BeanNameAutoProxyCreator` là áp dụng cùng một cấu hình một cách nhất quán cho nhiều object, với lượng cấu hình tối thiểu. Đây là một lựa chọn phổ biến để áp dụng transaction dạng khai báo cho nhiều object.

Các bean definition có tên khớp, như `jdkMyBean` và `onlyJdk` trong ví dụ trên, là các bean definition thông thường với class đích. Một AOP proxy được `BeanNameAutoProxyCreator` tự động tạo. Cùng một advice được áp dụng cho mọi bean khớp. Lưu ý rằng, nếu dùng advisor (thay vì interceptor như ví dụ trên), các pointcut có thể áp dụng khác nhau cho các bean khác nhau.

<a id="aop-api-autoproxy-default"></a>
### `DefaultAdvisorAutoProxyCreator`

Một auto-proxy creator tổng quát hơn và cực kỳ mạnh mẽ là `DefaultAdvisorAutoProxyCreator`. Nó tự động áp dụng các advisor đủ điều kiện trong context hiện tại, mà không cần đưa tên bean cụ thể vào bean definition của auto-proxy advisor. Nó mang lại cùng ưu điểm về cấu hình nhất quán và tránh trùng lặp như `BeanNameAutoProxyCreator`.

Dùng cơ chế này bao gồm:

* Chỉ định một bean definition `DefaultAdvisorAutoProxyCreator`.
* Chỉ định số lượng advisor bất kỳ trong cùng context hoặc các context liên quan. Lưu ý rằng chúng phải là advisor, không phải interceptor hay advice khác. Điều này là cần thiết, vì phải có một pointcut để đánh giá, nhằm kiểm tra tính đủ điều kiện của từng advice đối với các bean definition ứng viên.

`DefaultAdvisorAutoProxyCreator` tự động đánh giá pointcut chứa trong mỗi advisor, để xem nó nên áp dụng advice nào (nếu có) cho mỗi business object (như `businessObject1` và `businessObject2` trong ví dụ).

Điều này có nghĩa là số lượng advisor bất kỳ có thể được áp dụng tự động cho mỗi business object. Nếu không pointcut nào trong các advisor khớp với bất kỳ method nào trong một business object, object đó không được proxy. Khi bean definition được thêm cho các business object mới, chúng tự động được proxy nếu cần.

Auto-proxying nói chung có ưu điểm là khiến bên gọi hoặc phụ thuộc không thể lấy được một object chưa được advise. Gọi `getBean("businessObject1")` trên `ApplicationContext` này trả về một AOP proxy, không phải business object đích. (Thành ngữ "inner bean" trình bày trước đó cũng mang lại lợi ích này.)

Ví dụ sau tạo một bean `DefaultAdvisorAutoProxyCreator` và các phần tử khác được thảo luận trong mục này:

```xml
<bean class="org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator"/>

<bean class="org.springframework.transaction.interceptor.TransactionAttributeSourceAdvisor">
	<property name="transactionInterceptor" ref="transactionInterceptor"/>
</bean>

<bean id="customAdvisor" class="com.mycompany.MyAdvisor"/>

<bean id="businessObject1" class="com.mycompany.BusinessObject1">
	<!-- Properties omitted -->
</bean>

<bean id="businessObject2" class="com.mycompany.BusinessObject2"/>
```

`DefaultAdvisorAutoProxyCreator` rất hữu ích nếu bạn muốn áp dụng cùng một advice một cách nhất quán cho nhiều business object. Khi các định nghĩa hạ tầng đã sẵn sàng, bạn có thể thêm business object mới mà không cần thêm cấu hình proxy cụ thể. Bạn cũng có thể dễ dàng thêm các aspect bổ sung (ví dụ, aspect tracing hoặc giám sát hiệu năng) với thay đổi tối thiểu trong cấu hình.

`DefaultAdvisorAutoProxyCreator` hỗ trợ lọc (bằng quy ước đặt tên để chỉ một số advisor nhất định được đánh giá, cho phép dùng nhiều AdvisorAutoProxyCreator được cấu hình khác nhau trong cùng một factory) và sắp thứ tự. Advisor có thể implement interface `org.springframework.core.Ordered` để đảm bảo thứ tự đúng nếu điều này quan trọng. `TransactionAttributeSourceAdvisor` dùng trong ví dụ trên có giá trị order cấu hình được. Thiết lập mặc định là không có thứ tự.
