# Dùng các implementation `TargetSource` (Using `TargetSource` Implementations)

> Nguồn: [Using `TargetSource` Implementations](https://docs.spring.io/spring-framework/reference/core/aop-api/targetsource.html) (Spring Framework 7.1.0)

Spring đưa ra khái niệm `TargetSource`, được biểu diễn trong interface `org.springframework.aop.TargetSource`. Interface này chịu trách nhiệm trả về "object đích" (target object) hiện thực join point. Implementation `TargetSource` được hỏi để lấy một instance đích mỗi khi AOP proxy xử lý một lời gọi method.

Lập trình viên dùng Spring AOP thường không cần làm việc trực tiếp với các implementation `TargetSource`, nhưng điều này cung cấp một phương tiện mạnh mẽ để hỗ trợ pooling, hot swap, và các loại đích phức tạp khác. Ví dụ, một `TargetSource` dạng pooling có thể trả về một instance đích khác nhau cho mỗi lời gọi, bằng cách dùng một pool để quản lý các instance.

Nếu bạn không chỉ định `TargetSource`, một implementation mặc định được dùng để bọc một object cục bộ. Cùng một đích được trả về cho mỗi lời gọi (như bạn mong đợi).

Phần còn lại của mục này mô tả các target source chuẩn đi kèm Spring và cách bạn có thể dùng chúng.

> **Mẹo (Tip)**
>
> Khi dùng một target source tùy chỉnh, đích của bạn thường cần là một prototype thay vì một singleton bean definition. Điều này cho phép Spring tạo một instance đích mới khi cần.

<a id="aop-ts-swap"></a>
## Target Source có thể hoán đổi nóng (Hot-swappable Target Sources)

`org.springframework.aop.target.HotSwappableTargetSource` tồn tại để cho phép đích của một AOP proxy được chuyển đổi trong khi bên gọi vẫn giữ tham chiếu tới nó.

Việc thay đổi đích của target source có hiệu lực ngay lập tức. `HotSwappableTargetSource` là thread-safe.

Bạn có thể thay đổi đích bằng method `swap()` trên HotSwappableTargetSource, như ví dụ sau:

**Java**

```java
HotSwappableTargetSource swapper = (HotSwappableTargetSource) beanFactory.getBean("swapper");
Object oldTarget = swapper.swap(newTarget);
```

**Kotlin**

```kotlin
val swapper = beanFactory.getBean("swapper") as HotSwappableTargetSource
val oldTarget = swapper.swap(newTarget)
```

Ví dụ sau cho thấy các định nghĩa XML cần thiết:

```xml
<bean id="initialTarget" class="mycompany.OldTarget"/>

<bean id="swapper" class="org.springframework.aop.target.HotSwappableTargetSource">
	<constructor-arg ref="initialTarget"/>
</bean>

<bean id="swappable" class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="targetSource" ref="swapper"/>
</bean>
```

Lời gọi `swap()` ở trên thay đổi đích của bean có thể hoán đổi. Các client giữ tham chiếu tới bean đó không biết về thay đổi nhưng ngay lập tức bắt đầu gọi tới đích mới.

Dù ví dụ này không thêm advice nào (không cần thêm advice để dùng `TargetSource`), bất kỳ `TargetSource` nào cũng có thể dùng kết hợp với advice tùy ý.

<a id="aop-ts-pool"></a>
## Target Source dạng Pooling (Pooling Target Sources)

Dùng một pooling target source mang lại mô hình lập trình tương tự stateless session EJB, trong đó một pool các instance giống hệt nhau được duy trì, với các lời gọi method đi tới các object đang rảnh trong pool.

Một khác biệt then chốt giữa pooling của Spring và pooling của SLSB là pooling của Spring có thể áp dụng cho bất kỳ POJO nào. Giống Spring nói chung, dịch vụ này có thể được áp dụng theo cách không xâm lấn.

Spring cung cấp hỗ trợ cho Commons Pool 2, một bản hiện thực pooling khá hiệu quả. Bạn cần Jar `commons-pool` trên classpath của ứng dụng để dùng tính năng này. Bạn cũng có thể tạo subclass của `org.springframework.aop.target.AbstractPoolingTargetSource` để hỗ trợ bất kỳ API pooling nào khác.

Đoạn sau cho thấy một cấu hình ví dụ:

```xml
<bean id="businessObjectTarget" class="com.mycompany.MyBusinessObject"
		scope="prototype">
	... properties omitted
</bean>

<bean id="poolTargetSource" class="org.springframework.aop.target.CommonsPool2TargetSource">
	<property name="targetBeanName" value="businessObjectTarget"/>
	<property name="maxSize" value="25"/>
</bean>

<bean id="businessObject" class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="targetSource" ref="poolTargetSource"/>
	<property name="interceptorNames" value="myInterceptor"/>
</bean>
```

Lưu ý rằng object đích (`businessObjectTarget` trong ví dụ trên) phải là prototype. Điều này cho phép implementation `PoolingTargetSource` tạo các instance mới của đích để mở rộng pool khi cần. Xem [javadoc của `AbstractPoolingTargetSource`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/aop/target/AbstractPoolingTargetSource.html) và subclass cụ thể bạn muốn dùng để biết thông tin về các property của nó. `maxSize` là property cơ bản nhất và luôn được đảm bảo có mặt.

Trong trường hợp này, `myInterceptor` là tên của một interceptor cần được định nghĩa trong cùng IoC context. Tuy nhiên, bạn không cần chỉ định interceptor để dùng pooling. Nếu bạn chỉ muốn pooling mà không có advice nào khác, đừng đặt property `interceptorNames` chút nào.

Bạn có thể cấu hình Spring để có thể ép kiểu bất kỳ object được pool nào sang interface `org.springframework.aop.target.PoolingConfig`, interface này phơi bày thông tin về cấu hình và kích thước hiện tại của pool thông qua một introduction. Bạn cần định nghĩa một advisor tương tự như sau:

```xml
<bean id="poolConfigAdvisor" class="org.springframework.beans.factory.config.MethodInvokingFactoryBean">
	<property name="targetObject" ref="poolTargetSource"/>
	<property name="targetMethod" value="getPoolingConfigMixin"/>
</bean>
```

Advisor này được lấy bằng cách gọi một method tiện ích trên class `AbstractPoolingTargetSource`, vì vậy mới dùng `MethodInvokingFactoryBean`. Tên của advisor này (`poolConfigAdvisor`, ở đây) phải nằm trong danh sách tên interceptor trong `ProxyFactoryBean` phơi bày object được pool.

Việc ép kiểu được định nghĩa như sau:

**Java**

```java
PoolingConfig conf = (PoolingConfig) beanFactory.getBean("businessObject");
System.out.println("Max pool size is " + conf.getMaxSize());
```

**Kotlin**

```kotlin
val conf = beanFactory.getBean("businessObject") as PoolingConfig
println("Max pool size is " + conf.maxSize)
```

> **Ghi chú (Note)**
>
> Pooling các service object không trạng thái thường là không cần thiết. Chúng tôi không tin nó nên là lựa chọn mặc định, vì hầu hết các object không trạng thái vốn đã thread-safe, và pooling instance có vấn đề nếu tài nguyên được cache.

Có thể dùng pooling đơn giản hơn bằng auto-proxying. Bạn có thể đặt các implementation `TargetSource` được dùng bởi bất kỳ auto-proxy creator nào.

<a id="aop-ts-prototype"></a>
## Target Source dạng Prototype (Prototype Target Sources)

Thiết lập một target source "prototype" tương tự như thiết lập một `TargetSource` dạng pooling. Trong trường hợp này, một instance mới của đích được tạo ở mỗi lời gọi method. Dù chi phí tạo một object mới không cao trong JVM hiện đại, chi phí kết nối object mới (thỏa mãn các phụ thuộc IoC của nó) có thể đắt hơn. Vì vậy, bạn không nên dùng cách tiếp cận này nếu không có lý do thật sự chính đáng.

Để làm vậy, bạn có thể sửa định nghĩa `poolTargetSource` trình bày ở trên như sau (ta cũng đổi tên cho rõ ràng):

```xml
<bean id="prototypeTargetSource" class="org.springframework.aop.target.PrototypeTargetSource">
	<property name="targetBeanName" ref="businessObjectTarget"/>
</bean>
```

Property duy nhất là tên của bean đích. Kế thừa được dùng trong các implementation `TargetSource` để đảm bảo cách đặt tên nhất quán. Giống pooling target source, bean đích phải là một prototype bean definition.

<a id="aop-ts-threadlocal"></a>
## Target Source dạng `ThreadLocal` (`ThreadLocal` Target Sources)

Target source dạng `ThreadLocal` hữu ích nếu bạn cần một object được tạo cho mỗi request đến (tức là cho mỗi thread). Khái niệm `ThreadLocal` cung cấp một tiện ích trên toàn JDK để lưu trữ một tài nguyên cùng với một thread một cách trong suốt. Thiết lập một `ThreadLocalTargetSource` gần như giống hệt như đã giải thích cho các loại target source khác, như ví dụ sau:

```xml
<bean id="threadlocalTargetSource" class="org.springframework.aop.target.ThreadLocalTargetSource">
	<property name="targetBeanName" value="businessObjectTarget"/>
</bean>
```

> **Ghi chú (Note)**
>
> Các instance `ThreadLocal` đi kèm những vấn đề nghiêm trọng (có thể dẫn tới rò rỉ bộ nhớ) khi dùng không đúng cách trong các môi trường đa luồng và đa classloader. Bạn nên luôn cân nhắc bọc một `ThreadLocal` trong một class khác và không bao giờ dùng trực tiếp chính `ThreadLocal` (ngoại trừ trong class bọc). Ngoài ra, bạn nên luôn nhớ đặt và hủy đặt đúng cách (việc hủy đặt bao gồm lời gọi `ThreadLocal.remove()`) tài nguyên cục bộ của thread. Việc hủy đặt nên được thực hiện trong mọi trường hợp, vì không hủy đặt có thể dẫn tới hành vi có vấn đề. Hỗ trợ `ThreadLocal` của Spring làm điều này cho bạn và luôn nên được ưu tiên hơn việc dùng các instance `ThreadLocal` mà không có code xử lý phù hợp khác.
