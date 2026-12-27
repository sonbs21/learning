# Dùng AspectJ với ứng dụng Spring (Using AspectJ with Spring Applications)

> Nguồn: [Using AspectJ with Spring Applications](https://docs.spring.io/spring-framework/reference/core/aop/using-aspectj.html) (Spring Framework 7.1.0)

Mọi thứ ta đã đề cập trong chương này cho tới giờ đều là Spring AOP thuần. Trong mục này, ta xem cách bạn có thể dùng AspectJ compiler hoặc weaver thay cho, hoặc bổ sung cho, Spring AOP nếu nhu cầu của bạn vượt quá những gì Spring AOP đơn lẻ cung cấp.

Spring đi kèm một thư viện aspect AspectJ nhỏ, có sẵn độc lập trong bản phân phối dưới dạng `spring-aspects.jar`. Bạn cần thêm nó vào classpath để dùng các aspect trong đó. [Dùng AspectJ để tiêm phụ thuộc vào Domain Object với Spring](#aop-atconfigurable) và [Các aspect Spring khác cho AspectJ](#aop-ajlib-other) thảo luận nội dung của thư viện này và cách bạn có thể dùng nó. [Cấu hình Aspect AspectJ bằng Spring IoC](#aop-aj-configure) thảo luận cách tiêm phụ thuộc cho các aspect AspectJ được weave bằng AspectJ compiler. Cuối cùng, [Load-time Weaving với AspectJ trong Spring Framework](#aop-aj-ltw) giới thiệu về load-time weaving cho các ứng dụng Spring dùng AspectJ.

<a id="aop-atconfigurable"></a>
## Dùng AspectJ để tiêm phụ thuộc vào Domain Object với Spring (Using AspectJ to Dependency Inject Domain Objects with Spring)

Spring container khởi tạo và cấu hình các bean được định nghĩa trong application context. Cũng có thể yêu cầu một bean factory cấu hình một object đã tồn tại sẵn, khi cho trước tên của một bean definition chứa cấu hình cần áp dụng. `spring-aspects.jar` chứa một aspect dựa trên annotation tận dụng khả năng này để cho phép tiêm phụ thuộc vào bất kỳ object nào. Hỗ trợ này được dự định dùng cho các object được tạo ngoài sự kiểm soát của bất kỳ container nào. Domain object thường thuộc loại này vì chúng thường được tạo bằng lập trình với toán tử `new` hoặc bởi một công cụ ORM như kết quả của một truy vấn cơ sở dữ liệu.

Annotation `@Configurable` đánh dấu một class đủ điều kiện để được Spring cấu hình. Trong trường hợp đơn giản nhất, bạn có thể dùng nó thuần túy như một annotation đánh dấu, như ví dụ sau:

**Java**

```java
package com.xyz.domain;

import org.springframework.beans.factory.annotation.Configurable;

@Configurable
public class Account {
	// ...
}
```

**Kotlin**

```kotlin
package com.xyz.domain

import org.springframework.beans.factory.annotation.Configurable

@Configurable
class Account {
	// ...
}
```

Khi được dùng như một marker interface theo cách này, Spring cấu hình các instance mới của kiểu được chú thích (`Account`, trong trường hợp này) bằng một bean definition (thường có scope prototype) có cùng tên với tên kiểu đầy đủ (`com.xyz.domain.Account`). Vì tên mặc định của một bean định nghĩa qua XML là tên đầy đủ của kiểu của nó, một cách tiện lợi để khai báo prototype definition là bỏ thuộc tính `id`, như ví dụ sau:

```xml
<bean class="com.xyz.domain.Account" scope="prototype">
	<property name="fundsTransferService" ref="fundsTransferService"/>
</bean>
```

Nếu muốn chỉ định tường minh tên của prototype bean definition cần dùng, bạn có thể làm trực tiếp trong annotation, như ví dụ sau:

**Java**

```java
package com.xyz.domain;

import org.springframework.beans.factory.annotation.Configurable;

@Configurable("account")
public class Account {
	// ...
}
```

**Kotlin**

```kotlin
package com.xyz.domain

import org.springframework.beans.factory.annotation.Configurable

@Configurable("account")
class Account {
	// ...
}
```

Giờ Spring tìm một bean definition tên `account` và dùng nó làm định nghĩa để cấu hình các instance `Account` mới.

Bạn cũng có thể dùng autowiring để hoàn toàn không phải chỉ định một bean definition riêng. Để Spring áp dụng autowiring, dùng property `autowire` của annotation `@Configurable`. Bạn có thể chỉ định `@Configurable(autowire=Autowire.BY_TYPE)` hoặc `@Configurable(autowire=Autowire.BY_NAME)` để autowiring lần lượt theo kiểu hoặc theo tên. Như một lựa chọn thay thế, nên chỉ định tiêm phụ thuộc tường minh dựa trên annotation cho các bean `@Configurable` qua `@Autowired` hoặc `@Inject` ở mức field hoặc method (xem [Cấu hình Container dựa trên Annotation](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html) để biết thêm chi tiết).

Cuối cùng, bạn có thể bật kiểm tra phụ thuộc của Spring cho các tham chiếu object trong object vừa được tạo và cấu hình bằng thuộc tính `dependencyCheck` (ví dụ, `@Configurable(autowire=Autowire.BY_NAME,dependencyCheck=true)`). Nếu thuộc tính này được đặt là `true`, sau khi cấu hình Spring xác thực rằng mọi property (không phải kiểu nguyên thủy hay collection) đều đã được đặt.

Lưu ý rằng chỉ dùng annotation thì không làm gì cả. Chính `AnnotationBeanConfigurerAspect` trong `spring-aspects.jar` mới hành động khi có annotation. Về bản chất, aspect nói rằng: "sau khi trả về từ việc khởi tạo một object mới thuộc kiểu được chú thích bằng `@Configurable`, hãy cấu hình object vừa tạo bằng Spring theo các property của annotation". Trong ngữ cảnh này, "khởi tạo" chỉ các object mới được tạo (ví dụ, object tạo bằng toán tử `new`) cũng như các object `Serializable` đang được giải tuần tự hóa (deserialization) (ví dụ, qua [readResolve()](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/Serializable.html)).

> **Ghi chú (Note)**
>
> Một trong những cụm từ then chốt trong đoạn trên là "về bản chất". Trong hầu hết trường hợp, ngữ nghĩa chính xác của "sau khi trả về từ việc khởi tạo một object mới" là ổn. Trong ngữ cảnh này, "sau khi khởi tạo" nghĩa là các phụ thuộc được tiêm sau khi object đã được dựng. Điều này có nghĩa là các phụ thuộc không khả dụng để dùng trong thân constructor của class. Nếu muốn các phụ thuộc được tiêm trước khi thân constructor chạy và do đó khả dụng trong thân constructor, bạn cần định nghĩa điều này trên khai báo `@Configurable`, như sau:
>
> **Java**
>
> ```java
> @Configurable(preConstruction = true)
> ```
>
> **Kotlin**
>
> ```kotlin
> @Configurable(preConstruction = true)
> ```
>
> Bạn có thể tìm thêm thông tin về ngữ nghĩa ngôn ngữ của các loại pointcut khác nhau trong AspectJ [trong phụ lục này](https://www.eclipse.org/aspectj/doc/released/progguide/semantics-joinPoints.html) của [AspectJ Programming Guide](https://www.eclipse.org/aspectj/doc/released/progguide/index.html).

Để điều này hoạt động, các kiểu được chú thích phải được weave bằng AspectJ weaver. Bạn có thể dùng một task Ant hoặc Maven lúc build để làm việc này (xem, ví dụ, [AspectJ Development Environment Guide](https://www.eclipse.org/aspectj/doc/released/devguide/antTasks.html)) hoặc load-time weaving (xem [Load-time Weaving với AspectJ trong Spring Framework](#aop-aj-ltw)). Bản thân `AnnotationBeanConfigurerAspect` cần được Spring cấu hình (để lấy tham chiếu tới bean factory dùng để cấu hình các object mới). Bạn có thể định nghĩa cấu hình liên quan như sau:

**Java**

```java
@Configuration
@EnableSpringConfigured
public class ApplicationConfiguration {
}
```

**Kotlin**

```kotlin
@Configuration
@EnableSpringConfigured
class ApplicationConfiguration
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xmlns:context="http://www.springframework.org/schema/context"
	   xsi:schemaLocation="http://www.springframework.org/schema/beans
			https://www.springframework.org/schema/beans/spring-beans.xsd
			http://www.springframework.org/schema/context
			https://www.springframework.org/schema/context/spring-context.xsd">

	<context:spring-configured />

</beans>
```

Các instance của object `@Configurable` được tạo trước khi aspect được cấu hình sẽ dẫn tới một thông điệp được ghi vào log debug và object không được cấu hình. Một ví dụ có thể là một bean trong cấu hình Spring tạo domain object khi nó được Spring khởi tạo. Trong trường hợp này, bạn có thể dùng thuộc tính bean `depends-on` để chỉ định thủ công rằng bean phụ thuộc vào aspect cấu hình. Ví dụ sau cho thấy cách dùng thuộc tính `depends-on`:

```xml
<bean id="myService"
		class="com.xyz.service.MyService"
		depends-on="org.springframework.beans.factory.aspectj.AnnotationBeanConfigurerAspect">

	<!-- ... -->

</bean>
```

> **Ghi chú (Note)**
>
> Đừng kích hoạt xử lý `@Configurable` qua bean configurer aspect trừ khi bạn thật sự muốn dựa vào ngữ nghĩa của nó lúc runtime. Đặc biệt, hãy đảm bảo bạn không dùng `@Configurable` trên các bean class được đăng ký như Spring bean thông thường với container. Làm vậy dẫn tới việc khởi tạo hai lần, một lần qua container và một lần qua aspect.

<a id="aop-configurable-testing"></a>
### Unit test các object `@Configurable` (Unit Testing `@Configurable` Objects)

Một trong những mục tiêu của hỗ trợ `@Configurable` là cho phép unit test độc lập các domain object mà không gặp những khó khăn gắn với việc tra cứu được hard-code. Nếu các kiểu `@Configurable` chưa được AspectJ weave, annotation không có tác dụng gì trong khi unit test. Bạn có thể đặt các tham chiếu property mock hoặc stub trong object đang được test và tiến hành như bình thường. Nếu các kiểu `@Configurable` đã được AspectJ weave, bạn vẫn có thể unit test bên ngoài container như bình thường, nhưng bạn sẽ thấy một thông điệp cảnh báo mỗi khi dựng một object `@Configurable`, cho biết nó chưa được Spring cấu hình.

<a id="aop-configurable-container"></a>
### Làm việc với nhiều Application Context (Working with Multiple Application Contexts)

`AnnotationBeanConfigurerAspect` dùng để hiện thực hỗ trợ `@Configurable` là một aspect singleton của AspectJ. Phạm vi của một aspect singleton giống phạm vi của các thành viên `static`: Có một instance aspect cho mỗi `ClassLoader` định nghĩa kiểu đó. Điều này có nghĩa là, nếu bạn định nghĩa nhiều application context trong cùng một cây phân cấp `ClassLoader`, bạn cần cân nhắc nơi định nghĩa bean `@EnableSpringConfigured` và nơi đặt `spring-aspects.jar` trên classpath.

Xét một cấu hình ứng dụng web Spring điển hình có một application context cha dùng chung định nghĩa các business service chung, mọi thứ cần thiết để hỗ trợ các service đó, và một application context con cho mỗi servlet (chứa các định nghĩa riêng cho servlet đó). Mọi context này cùng tồn tại trong cùng cây phân cấp `ClassLoader`, và vì vậy `AnnotationBeanConfigurerAspect` chỉ có thể giữ tham chiếu tới một trong số chúng. Trong trường hợp này, chúng tôi khuyến nghị định nghĩa bean `@EnableSpringConfigured` trong application context dùng chung (cha). Context này định nghĩa các service mà bạn nhiều khả năng muốn tiêm vào domain object. Một hệ quả là bạn không thể cấu hình domain object với tham chiếu tới các bean định nghĩa trong các context con (riêng cho servlet) bằng cơ chế @Configurable (dù sao thì đó có lẽ cũng không phải điều bạn muốn làm).

Khi triển khai nhiều ứng dụng web trong cùng một container, hãy đảm bảo mỗi ứng dụng web nạp các kiểu trong `spring-aspects.jar` bằng `ClassLoader` riêng của nó (ví dụ, bằng cách đặt `spring-aspects.jar` trong `WEB-INF/lib`). Nếu `spring-aspects.jar` chỉ được thêm vào classpath toàn container (và do đó được nạp bởi `ClassLoader` cha dùng chung), mọi ứng dụng web sẽ dùng chung một instance aspect (có lẽ không phải điều bạn muốn).

<a id="aop-ajlib-other"></a>
## Các aspect Spring khác cho AspectJ (Other Spring aspects for AspectJ)

Ngoài aspect `@Configurable`, `spring-aspects.jar` chứa một aspect AspectJ mà bạn có thể dùng để điều khiển việc quản lý transaction của Spring cho các kiểu và method được chú thích bằng annotation `@Transactional`. Điều này chủ yếu dành cho người dùng muốn dùng hỗ trợ transaction của Spring Framework bên ngoài Spring container.

Aspect diễn giải các annotation `@Transactional` là `AnnotationTransactionAspect`. Khi dùng aspect này, bạn phải chú thích class hiện thực (hoặc các method trong class đó, hoặc cả hai), chứ không phải interface (nếu có) mà class implement. AspectJ tuân theo quy tắc của Java rằng annotation trên interface không được kế thừa.

Một annotation `@Transactional` trên một class chỉ định ngữ nghĩa transaction mặc định cho việc thực thi bất kỳ thao tác public nào trong class.

Một annotation `@Transactional` trên một method trong class ghi đè ngữ nghĩa transaction mặc định do annotation của class đưa ra (nếu có). Method thuộc bất kỳ phạm vi truy cập nào cũng có thể được chú thích, kể cả method private. Chú thích trực tiếp các method không public là cách duy nhất để có phân định transaction cho việc thực thi các method như vậy.

> **Mẹo (Tip)**
>
> Kể từ Spring Framework 4.2, `spring-aspects` cung cấp một aspect tương tự với chính xác các tính năng như vậy cho annotation chuẩn `jakarta.transaction.Transactional`. Xem `JtaAnnotationTransactionAspect` để biết thêm chi tiết.

Với các lập trình viên AspectJ muốn dùng hỗ trợ cấu hình và quản lý transaction của Spring nhưng không muốn (hoặc không thể) dùng annotation, `spring-aspects.jar` cũng chứa các aspect `abstract` mà bạn có thể kế thừa để cung cấp định nghĩa pointcut của riêng mình. Xem mã nguồn của các aspect `AbstractBeanConfigurerAspect` và `AbstractTransactionAspect` để biết thêm thông tin. Ví dụ, đoạn trích sau cho thấy cách bạn có thể viết một aspect để cấu hình mọi instance của các object định nghĩa trong domain model bằng các prototype bean definition khớp với tên class đầy đủ:

```java
public aspect DomainObjectConfiguration extends AbstractBeanConfigurerAspect {

	public DomainObjectConfiguration() {
		setBeanWiringInfoResolver(new ClassNameBeanWiringInfoResolver());
	}

	// the creation of a new bean (any object in the domain model)
	protected pointcut beanCreation(Object beanInstance) :
		initialization(new(..)) &&
		CommonPointcuts.inDomainModel() &&
		this(beanInstance);
}
```

<a id="aop-aj-configure"></a>
## Cấu hình Aspect AspectJ bằng Spring IoC (Configuring AspectJ Aspects by Using Spring IoC)

Khi dùng các aspect AspectJ với ứng dụng Spring, việc vừa muốn vừa kỳ vọng có thể cấu hình những aspect như vậy bằng Spring là điều tự nhiên. Bản thân AspectJ runtime chịu trách nhiệm tạo aspect, và cách cấu hình các aspect do AspectJ tạo qua Spring phụ thuộc vào mô hình khởi tạo AspectJ (mệnh đề `per-xxx`) mà aspect dùng.

Phần lớn các aspect AspectJ là aspect singleton. Việc cấu hình những aspect này rất dễ. Bạn có thể tạo một bean definition tham chiếu tới kiểu aspect như bình thường và thêm thuộc tính bean `factory-method="aspectOf"`. Điều này đảm bảo Spring lấy instance aspect bằng cách hỏi AspectJ thay vì tự cố tạo một instance. Ví dụ sau cho thấy cách dùng thuộc tính `factory-method="aspectOf"`:

```xml
<bean id="profiler" class="com.xyz.profiler.Profiler"
		factory-method="aspectOf"> (1)

	<property name="profilingStrategy" ref="jamonProfilingStrategy"/>
</bean>
```

1. Lưu ý thuộc tính `factory-method="aspectOf"`

Các aspect không phải singleton khó cấu hình hơn. Tuy nhiên, vẫn có thể làm được bằng cách tạo các prototype bean definition và dùng hỗ trợ `@Configurable` từ `spring-aspects.jar` để cấu hình các instance aspect khi chúng đã được AspectJ runtime tạo.

Nếu bạn có một số aspect @AspectJ muốn weave bằng AspectJ (ví dụ, dùng load-time weaving cho các kiểu domain model) và các aspect @AspectJ khác muốn dùng với Spring AOP, và các aspect này đều được cấu hình trong Spring, bạn cần cho hỗ trợ auto-proxying @AspectJ của Spring AOP biết chính xác tập con nào của các aspect @AspectJ định nghĩa trong cấu hình nên được dùng cho auto-proxying. Bạn có thể làm điều này bằng một hoặc nhiều phần tử `<include/>` bên trong khai báo `<aop:aspectj-autoproxy/>`. Mỗi phần tử `<include/>` chỉ định một mẫu tên, và chỉ các bean có tên khớp với ít nhất một mẫu mới được dùng cho cấu hình auto-proxy của Spring AOP. Ví dụ sau cho thấy cách dùng các phần tử `<include/>`:

```xml
<aop:aspectj-autoproxy>
	<aop:include name="thisBean"/>
	<aop:include name="thatBean"/>
</aop:aspectj-autoproxy>
```

> **Ghi chú (Note)**
>
> Đừng để tên của phần tử `<aop:aspectj-autoproxy/>` đánh lừa. Dùng nó dẫn tới việc tạo Spring AOP proxy. Kiểu khai báo aspect @AspectJ được dùng ở đây, nhưng AspectJ runtime không tham gia.

<a id="aop-aj-ltw"></a>
## Load-time Weaving với AspectJ trong Spring Framework (Load-time Weaving with AspectJ in the Spring Framework)

Load-time weaving (LTW – đan xen lúc nạp class) chỉ quá trình weave các aspect AspectJ vào các file class của ứng dụng khi chúng đang được nạp vào máy ảo Java (JVM). Trọng tâm của mục này là cấu hình và dùng LTW trong ngữ cảnh cụ thể của Spring Framework. Mục này không phải là phần giới thiệu chung về LTW. Để biết đầy đủ chi tiết về LTW và cấu hình LTW chỉ với AspectJ (hoàn toàn không có Spring), xem [mục LTW của AspectJ Development Environment Guide](https://www.eclipse.org/aspectj/doc/released/devguide/ltw.html).

Giá trị mà Spring Framework mang lại cho AspectJ LTW là cho phép kiểm soát quá trình weaving chi tiết hơn nhiều. AspectJ LTW 'thuần' được thực hiện bằng một Java (5+) agent, được bật bằng cách chỉ định một đối số VM khi khởi động JVM. Vì vậy nó là thiết lập trên toàn JVM, có thể ổn trong một số tình huống nhưng thường hơi quá thô. LTW do Spring hỗ trợ cho phép bạn bật LTW theo từng `ClassLoader`, chi tiết hơn và có thể hợp lý hơn trong môi trường 'một-JVM-nhiều-ứng-dụng' (như trong một môi trường application server điển hình).

Hơn nữa, [trong một số môi trường](#aop-aj-ltw-environments), hỗ trợ này cho phép load-time weaving mà không cần sửa đổi script khởi động của application server, vốn cần để thêm `-javaagent:path/to/aspectjweaver.jar` hoặc (như ta mô tả sau trong mục này) `-javaagent:path/to/spring-instrument.jar`. Lập trình viên cấu hình application context để bật load-time weaving thay vì dựa vào quản trị viên, những người thường phụ trách cấu hình triển khai như script khởi động.

Giờ phần chào hàng đã xong, trước hết hãy đi qua một ví dụ nhanh về AspectJ LTW dùng Spring, tiếp theo là chi tiết cụ thể về các phần tử được giới thiệu trong ví dụ. Để xem ví dụ đầy đủ, xem [ứng dụng mẫu Petclinic dựa trên Spring Framework](https://github.com/spring-petclinic/spring-framework-petclinic).

<a id="aop-aj-ltw-first-example"></a>
### Ví dụ đầu tiên (A First Example)

Giả sử bạn là một lập trình viên ứng dụng được giao nhiệm vụ chẩn đoán nguyên nhân của một số vấn đề hiệu năng trong hệ thống. Thay vì lôi ra một công cụ profiling, ta sẽ bật một aspect profiling đơn giản cho phép nhanh chóng lấy một số số liệu hiệu năng. Sau đó ta có thể áp dụng ngay một công cụ profiling chi tiết hơn cho khu vực cụ thể đó.

> **Ghi chú (Note)**
>
> Ví dụ trình bày ở đây dùng cấu hình XML. Bạn cũng có thể cấu hình và dùng @AspectJ với [cấu hình Java](https://docs.spring.io/spring-framework/reference/core/beans/java.html). Cụ thể, bạn có thể dùng annotation `@EnableLoadTimeWeaving` thay cho `<context:load-time-weaver/>` (xem [bên dưới](#aop-aj-ltw-spring) để biết chi tiết).

Ví dụ sau cho thấy aspect profiling, không có gì cầu kỳ. Nó là một profiler dựa trên thời gian, dùng kiểu khai báo aspect @AspectJ:

**Java**

```java
package com.xyz;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.util.StopWatch;
import org.springframework.core.annotation.Order;

@Aspect
public class ProfilingAspect {

	@Around("methodsToBeProfiled()")
	public Object profile(ProceedingJoinPoint pjp) throws Throwable {
		StopWatch sw = new StopWatch(getClass().getSimpleName());
		try {
			sw.start(pjp.getSignature().getName());
			return pjp.proceed();
		} finally {
			sw.stop();
			System.out.println(sw.prettyPrint());
		}
	}

	@Pointcut("execution(public * com.xyz..*.*(..))")
	public void methodsToBeProfiled(){}
}
```

**Kotlin**

```kotlin
package com.xyz

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Pointcut
import org.springframework.util.StopWatch
import org.springframework.core.annotation.Order

@Aspect
class ProfilingAspect {

	@Around("methodsToBeProfiled()")
	fun profile(pjp: ProceedingJoinPoint): Any? {
		val sw = StopWatch(javaClass.simpleName)
		try {
			sw.start(pjp.getSignature().getName())
			return pjp.proceed()
		} finally {
			sw.stop()
			println(sw.prettyPrint())
		}
	}

	@Pointcut("execution(public * com.xyz..*.*(..))")
	fun methodsToBeProfiled() {
	}
}
```

Ta cũng cần tạo một file `META-INF/aop.xml` để báo cho AspectJ weaver biết ta muốn weave `ProfilingAspect` vào các class của mình. Quy ước file này, tức là sự hiện diện của một (hoặc nhiều) file trên classpath Java tên `META-INF/aop.xml`, là chuẩn AspectJ. Ví dụ sau cho thấy file `aop.xml`:

```xml
<!DOCTYPE aspectj PUBLIC "-//AspectJ//DTD//EN" "https://www.eclipse.org/aspectj/dtd/aspectj.dtd">
<aspectj>

	<weaver>
		<!-- only weave classes in our application-specific packages and sub-packages -->
		<include within="com.xyz..*"/>
	</weaver>

	<aspects>
		<!-- weave in just this aspect -->
		<aspect name="com.xyz.ProfilingAspect"/>
	</aspects>

</aspectj>
```

> **Ghi chú (Note)**
>
> Khuyến nghị chỉ weave các class cụ thể (thường là những class trong các package của ứng dụng, như trong ví dụ `aop.xml` ở trên) để tránh các tác dụng phụ như file dump và cảnh báo của AspectJ. Đây cũng là một thực hành tốt nhất xét về mặt hiệu quả.

Giờ ta có thể chuyển sang phần cấu hình đặc thù của Spring. Ta cần cấu hình một `LoadTimeWeaver` (giải thích sau). Load-time weaver này là thành phần thiết yếu chịu trách nhiệm weave cấu hình aspect trong một hoặc nhiều file `META-INF/aop.xml` vào các class trong ứng dụng. Điều hay là nó không đòi hỏi nhiều cấu hình (có thêm một số tùy chọn bạn có thể chỉ định, nhưng chúng được trình bày chi tiết sau), như có thể thấy trong ví dụ sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<!-- a service object; we will be profiling its methods -->
	<bean id="entitlementCalculationService"
			class="com.xyz.StubEntitlementCalculationService"/>

	<!-- this switches on the load-time weaving -->
	<context:load-time-weaver/>
</beans>
```

Giờ mọi thành phần cần thiết (aspect, file `META-INF/aop.xml`, và cấu hình Spring) đã sẵn sàng, ta có thể tạo class điều khiển sau với một method `main(..)` để minh họa LTW hoạt động:

**Java**

```java
package com.xyz;

// imports

public class Main {

	public static void main(String[] args) {
		ApplicationContext ctx = new ClassPathXmlApplicationContext("beans.xml");

		EntitlementCalculationService service =
				ctx.getBean(EntitlementCalculationService.class);

		// the profiling aspect is 'woven' around this method execution
		service.calculateEntitlement();
	}
}
```

**Kotlin**

```kotlin
package com.xyz

// imports

fun main() {
	val ctx = ClassPathXmlApplicationContext("beans.xml")

	val service = ctx.getBean(EntitlementCalculationService.class)

	// the profiling aspect is 'woven' around this method execution
	service.calculateEntitlement()
}
```

Ta còn một việc cuối cần làm. Phần giới thiệu của mục này có nói rằng có thể bật LTW một cách có chọn lọc theo từng `ClassLoader` với Spring, và điều đó đúng. Tuy nhiên, cho ví dụ này, ta dùng một Java agent (đi kèm Spring) để bật LTW. Ta dùng lệnh sau để chạy class `Main` ở trên:

```bash
java -javaagent:C:/projects/xyz/lib/spring-instrument.jar com.xyz.Main
```

`-javaagent` là cờ để chỉ định và bật [các agent để instrument các chương trình chạy trên JVM](https://docs.oracle.com/en/java/javase/17/docs/api/java.instrument/java/lang/instrument/package-summary.html). Spring Framework đi kèm một agent như vậy, `InstrumentationSavingAgent`, được đóng gói trong `spring-instrument.jar` đã được cung cấp làm giá trị của đối số `-javaagent` trong ví dụ trên.

Output từ việc thực thi chương trình `Main` trông giống ví dụ tiếp theo. (Tôi đã thêm một câu lệnh `Thread.sleep(..)` vào bản hiện thực `calculateEntitlement()` để profiler thực sự ghi nhận được thứ gì đó khác 0 mili giây (`01234` mili giây không phải là chi phí do AOP gây ra).) Đoạn sau cho thấy output ta nhận được khi chạy profiler:

```text
Calculating entitlement

StopWatch 'ProfilingAspect': running time (millis) = 1234
------ ----- ----------------------------
ms     %     Task name
------ ----- ----------------------------
01234  100%  calculateEntitlement
```

Vì LTW này được thực hiện bằng AspectJ đầy đủ, ta không bị giới hạn chỉ advise Spring bean. Biến thể nhỏ sau của chương trình `Main` cho cùng kết quả:

**Java**

```java
package com.xyz;

// imports

public class Main {

	public static void main(String[] args) {
		new ClassPathXmlApplicationContext("beans.xml");

		EntitlementCalculationService service =
				new StubEntitlementCalculationService();

		// the profiling aspect will be 'woven' around this method execution
		service.calculateEntitlement();
	}
}
```

**Kotlin**

```kotlin
package com.xyz

// imports

fun main(args: Array<String>) {
	ClassPathXmlApplicationContext("beans.xml")

	val service = StubEntitlementCalculationService()

	// the profiling aspect will be 'woven' around this method execution
	service.calculateEntitlement()
}
```

Lưu ý cách, trong chương trình trên, ta khởi động Spring container rồi tạo một instance mới của `StubEntitlementCalculationService` hoàn toàn bên ngoài ngữ cảnh của Spring. Advice profiling vẫn được weave vào.

Phải thừa nhận rằng ví dụ này đơn giản. Tuy nhiên, những điều cơ bản về hỗ trợ LTW trong Spring đều đã được giới thiệu trong ví dụ trên, và phần còn lại của mục này giải thích chi tiết "lý do" đằng sau từng phần cấu hình và cách sử dụng.

> **Ghi chú (Note)**
>
> `ProfilingAspect` dùng trong ví dụ này có thể cơ bản, nhưng nó khá hữu ích. Nó là một ví dụ hay về aspect dùng lúc phát triển mà lập trình viên có thể dùng trong quá trình phát triển rồi dễ dàng loại khỏi các bản build của ứng dụng được triển khai lên UAT hoặc production.

<a id="aop-aj-ltw-the-aspects"></a>
### Aspect (Aspects)

Các aspect bạn dùng trong LTW phải là aspect AspectJ. Bạn có thể viết chúng bằng chính ngôn ngữ AspectJ, hoặc viết aspect theo kiểu @AspectJ. Khi đó aspect của bạn vừa là aspect AspectJ hợp lệ vừa là aspect Spring AOP hợp lệ. Hơn nữa, các class aspect đã biên dịch cần có trên classpath.

<a id="aop-aj-ltw-aop_dot_xml"></a>
### `META-INF/aop.xml`

Hạ tầng AspectJ LTW được cấu hình bằng một hoặc nhiều file `META-INF/aop.xml` nằm trên classpath Java (trực tiếp hoặc, thường gặp hơn, trong các file jar). Ví dụ:

```xml
<!DOCTYPE aspectj PUBLIC "-//AspectJ//DTD//EN" "https://www.eclipse.org/aspectj/dtd/aspectj.dtd">
<aspectj>

	<weaver>
		<!-- only weave classes in our application-specific packages and sub-packages -->
		<include within="com.xyz..*"/>
	</weaver>

</aspectj>
```

> **Ghi chú (Note)**
>
> Khuyến nghị chỉ weave các class cụ thể (thường là những class trong các package của ứng dụng, như trong ví dụ `aop.xml` ở trên) để tránh các tác dụng phụ như file dump và cảnh báo của AspectJ. Đây cũng là một thực hành tốt nhất xét về mặt hiệu quả.

Cấu trúc và nội dung của file này được trình bày chi tiết trong phần LTW của [tài liệu tham khảo AspectJ](https://www.eclipse.org/aspectj/doc/released/devguide/ltw-configuration.html). Vì file `aop.xml` là 100% AspectJ, chúng tôi không mô tả thêm ở đây.

<a id="aop-aj-ltw-libraries"></a>
### Các thư viện cần thiết (JARS) (Required libraries (JARS))

Tối thiểu, bạn cần các thư viện sau để dùng hỗ trợ AspectJ LTW của Spring Framework:

* `spring-aop.jar`
* `aspectjweaver.jar`

Nếu bạn dùng [agent do Spring cung cấp để bật instrumentation](#aop-aj-ltw-environments-generic), bạn cũng cần:

* `spring-instrument.jar`

<a id="aop-aj-ltw-spring"></a>
### Cấu hình Spring (Spring Configuration)

Thành phần then chốt trong hỗ trợ LTW của Spring là interface `LoadTimeWeaver` (trong package `org.springframework.instrument.classloading`), cùng nhiều implementation của nó đi kèm bản phân phối Spring. Một `LoadTimeWeaver` chịu trách nhiệm thêm một hoặc nhiều `java.lang.instrument.ClassFileTransformers` vào một `ClassLoader` lúc runtime, mở ra cánh cửa cho đủ loại ứng dụng thú vị, một trong số đó là LTW các aspect.

> **Mẹo (Tip)**
>
> Nếu bạn chưa quen với ý tưởng biến đổi file class lúc runtime, hãy xem tài liệu javadoc API của package `java.lang.instrument` trước khi tiếp tục. Dù tài liệu đó không toàn diện, ít nhất bạn có thể thấy các interface và class then chốt (để tham khảo khi đọc mục này).

Cấu hình một `LoadTimeWeaver` cho một `ApplicationContext` cụ thể có thể dễ như thêm một dòng. (Lưu ý rằng gần như chắc chắn bạn cần dùng một `ApplicationContext` làm Spring container — thông thường, một `BeanFactory` là không đủ vì hỗ trợ LTW dùng `BeanFactoryPostProcessors`.)

Để bật hỗ trợ LTW của Spring Framework, bạn cần cấu hình một `LoadTimeWeaver` như sau:

**Java**

```java
@Configuration
@EnableLoadTimeWeaving
public class ApplicationConfiguration {
}
```

**Kotlin**

```kotlin
@Configuration
@EnableLoadTimeWeaving
class ApplicationConfiguration
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xmlns:context="http://www.springframework.org/schema/context"
	   xsi:schemaLocation="http://www.springframework.org/schema/beans
			https://www.springframework.org/schema/beans/spring-beans.xsd
			http://www.springframework.org/schema/context
			https://www.springframework.org/schema/context/spring-context.xsd">

	<context:load-time-weaver />

</beans>
```

Cấu hình trên tự động định nghĩa và đăng ký cho bạn một số bean hạ tầng đặc thù cho LTW, như một `LoadTimeWeaver` và một `AspectJWeavingEnabler`. `LoadTimeWeaver` mặc định là class `DefaultContextLoadTimeWeaver`, cố gắng bọc (decorate) một `LoadTimeWeaver` được tự động phát hiện. Kiểu chính xác của `LoadTimeWeaver` được "tự động phát hiện" phụ thuộc vào môi trường runtime của bạn. Bảng sau tóm tắt các implementation `LoadTimeWeaver` khác nhau:

**Bảng 1. Các LoadTimeWeaver của DefaultContextLoadTimeWeaver**

| Môi trường runtime (Runtime Environment) | Implementation `LoadTimeWeaver` |
|---|---|
| Chạy trong [Apache Tomcat](https://tomcat.apache.org/) | `TomcatLoadTimeWeaver` |
| Chạy trong [GlassFish](https://eclipse-ee4j.github.io/glassfish/) (giới hạn ở triển khai EAR) | `GlassFishLoadTimeWeaver` |
| Chạy trong [JBoss AS](https://www.jboss.org/jbossas/) hoặc [WildFly](https://www.wildfly.org/) của Red Hat | `JBossLoadTimeWeaver` |
| JVM khởi động với `InstrumentationSavingAgent` của Spring (`java -javaagent:path/to/spring-instrument.jar`) | `InstrumentationLoadTimeWeaver` |
| Phương án dự phòng, kỳ vọng ClassLoader bên dưới tuân theo các quy ước chung (cụ thể là `addTransformer` và tùy chọn một method `getThrowawayClassLoader`) | `ReflectiveLoadTimeWeaver` |

Lưu ý rằng bảng chỉ liệt kê các `LoadTimeWeavers` được tự động phát hiện khi bạn dùng `DefaultContextLoadTimeWeaver`. Bạn có thể chỉ định chính xác implementation `LoadTimeWeaver` nào cần dùng.

Để cấu hình một `LoadTimeWeaver` cụ thể, hãy implement interface `LoadTimeWeavingConfigurer` và override method `getLoadTimeWeaver()` (hoặc dùng dạng XML tương đương). Ví dụ sau chỉ định một `ReflectiveLoadTimeWeaver`:

**Java**

```java
@Configuration
@EnableLoadTimeWeaving
public class CustomWeaverConfiguration implements LoadTimeWeavingConfigurer {

	@Override
	public LoadTimeWeaver getLoadTimeWeaver() {
		return new ReflectiveLoadTimeWeaver();
	}
}
```

**Kotlin**

```kotlin
@Configuration
@EnableLoadTimeWeaving
class CustomWeaverConfiguration : LoadTimeWeavingConfigurer {

	override fun getLoadTimeWeaver(): LoadTimeWeaver {
		return ReflectiveLoadTimeWeaver()
	}
}
```

**Xml**

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
	   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	   xmlns:context="http://www.springframework.org/schema/context"
	   xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:load-time-weaver
			weaver-class="org.springframework.instrument.classloading.ReflectiveLoadTimeWeaver"/>

</beans>
```

`LoadTimeWeaver` được định nghĩa và đăng ký bởi cấu hình có thể được lấy lại sau đó từ Spring container bằng tên quen thuộc `loadTimeWeaver`. Hãy nhớ rằng `LoadTimeWeaver` chỉ tồn tại như một cơ chế để hạ tầng LTW của Spring thêm một hoặc nhiều `ClassFileTransformers`. `ClassFileTransformer` thực sự làm LTW là class `ClassPreProcessorAgentAdapter` (từ package `org.aspectj.weaver.loadtime`). Xem javadoc mức class của class `ClassPreProcessorAgentAdapter` để biết thêm chi tiết, vì chi tiết cụ thể về cách weaving thực sự được thực hiện nằm ngoài phạm vi tài liệu này.

Còn một thuộc tính cuối cùng của cấu hình cần thảo luận: thuộc tính `aspectjWeaving` (hoặc `aspectj-weaving` nếu bạn dùng XML). Thuộc tính này kiểm soát LTW có được bật hay không. Nó nhận một trong ba giá trị có thể, với giá trị mặc định là `autodetect` nếu thuộc tính không có mặt. Bảng sau tóm tắt ba giá trị có thể:

**Bảng 2. Các giá trị thuộc tính AspectJ weaving**

| Giá trị Annotation (Annotation Value) | Giá trị XML (XML Value) | Giải thích (Explanation) |
|---|---|---|
| `ENABLED` | `on` | AspectJ weaving được bật, và các aspect được weave lúc nạp class khi thích hợp. |
| `DISABLED` | `off` | LTW bị tắt. Không aspect nào được weave lúc nạp class. |
| `AUTODETECT` | `autodetect` | Nếu hạ tầng LTW của Spring tìm thấy ít nhất một file `META-INF/aop.xml`, thì AspectJ weaving được bật. Ngược lại, nó bị tắt. Đây là giá trị mặc định. |

<a id="aop-aj-ltw-environments"></a>
### Cấu hình theo môi trường (Environment-specific Configuration)

Mục cuối này chứa mọi thiết lập và cấu hình bổ sung bạn cần khi dùng hỗ trợ LTW của Spring trong các môi trường như application server và web container.

<a id="aop-aj-ltw-environments-tomcat-jboss-etc"></a>
#### Tomcat, JBoss, WildFly

Tomcat và JBoss/WildFly cung cấp một `ClassLoader` ứng dụng chung có khả năng instrumentation cục bộ. LTW gốc của Spring có thể tận dụng các implementation ClassLoader đó để cung cấp AspectJ weaving. Bạn chỉ cần bật load-time weaving, như [đã mô tả trước đó](#aop-aj-ltw-spring). Cụ thể, bạn không cần sửa script khởi động JVM để thêm `-javaagent:path/to/spring-instrument.jar`.

Lưu ý rằng trên JBoss, bạn có thể cần tắt việc quét của app server để ngăn nó nạp các class trước khi ứng dụng thực sự khởi động. Một cách xử lý nhanh là thêm vào artifact của bạn một file tên `WEB-INF/jboss-scanning.xml` với nội dung sau:

```xml
<scanning xmlns="urn:jboss:scanning:1.0"/>
```

<a id="aop-aj-ltw-environments-generic"></a>
#### Ứng dụng Java tổng quát (Generic Java Applications)

Khi cần instrumentation class trong các môi trường không được hỗ trợ bởi các implementation `LoadTimeWeaver` cụ thể, một JVM agent là giải pháp chung. Cho những trường hợp như vậy, Spring cung cấp `InstrumentationLoadTimeWeaver`, yêu cầu một JVM agent đặc thù của Spring (nhưng rất tổng quát), `spring-instrument.jar`, được tự động phát hiện bởi các thiết lập `@EnableLoadTimeWeaving` và `<context:load-time-weaver/>` thông thường.

Để dùng nó, bạn phải khởi động máy ảo với Spring agent bằng cách cung cấp các tùy chọn JVM sau:

```text
-javaagent:/path/to/spring-instrument.jar
```

Lưu ý rằng điều này yêu cầu sửa đổi script khởi động JVM, điều có thể ngăn bạn dùng nó trong các môi trường application server (tùy thuộc vào server và chính sách vận hành của bạn). Tuy vậy, với các triển khai một-ứng-dụng-mỗi-JVM như ứng dụng Spring Boot độc lập, bạn thường kiểm soát toàn bộ thiết lập JVM trong mọi trường hợp.
