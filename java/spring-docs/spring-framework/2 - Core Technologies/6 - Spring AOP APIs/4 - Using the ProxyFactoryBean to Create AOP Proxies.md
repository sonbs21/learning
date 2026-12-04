# Dùng `ProxyFactoryBean` để tạo AOP Proxy (Using the `ProxyFactoryBean` to Create AOP Proxies)

> Nguồn: [Using the `ProxyFactoryBean` to Create AOP Proxies](https://docs.spring.io/spring-framework/reference/core/aop-api/pfb.html) (Spring Framework 7.1.0)

Nếu bạn dùng Spring IoC container (một `ApplicationContext` hoặc `BeanFactory`) cho các business object (và bạn nên làm vậy!), bạn sẽ muốn dùng một trong các implementation `FactoryBean` AOP của Spring. (Hãy nhớ rằng một factory bean đưa vào một lớp gián tiếp, cho phép nó tạo object thuộc một kiểu khác.)

> **Ghi chú (Note)**
>
> Hỗ trợ AOP của Spring cũng dùng factory bean ở bên dưới.

Cách cơ bản để tạo AOP proxy trong Spring là dùng `org.springframework.aop.framework.ProxyFactoryBean`. Cách này cho toàn quyền kiểm soát pointcut, mọi advice được áp dụng, và thứ tự của chúng. Tuy nhiên, có những lựa chọn đơn giản hơn, nên ưu tiên nếu bạn không cần mức kiểm soát như vậy.

<a id="aop-pfb-1"></a>
## Cơ bản (Basics)

`ProxyFactoryBean`, giống các implementation `FactoryBean` khác của Spring, đưa vào một mức gián tiếp. Nếu bạn định nghĩa một `ProxyFactoryBean` tên `foo`, các object tham chiếu tới `foo` không thấy chính instance `ProxyFactoryBean` mà thấy một object được tạo bởi bản hiện thực method `getObject()` trong `ProxyFactoryBean`. Method này tạo một AOP proxy bọc một object đích.

Một trong những lợi ích quan trọng nhất của việc dùng `ProxyFactoryBean` hoặc một class khác nhận biết IoC để tạo AOP proxy là advice và pointcut cũng có thể được IoC quản lý. Đây là một tính năng mạnh mẽ, cho phép một số cách tiếp cận khó đạt được với các AOP framework khác. Ví dụ, bản thân một advice có thể tham chiếu tới các object ứng dụng (ngoài đích, vốn nên khả dụng trong bất kỳ AOP framework nào), tận dụng mọi khả năng cắm-rút (pluggability) mà Dependency Injection mang lại.

<a id="aop-pfb-2"></a>
## Các property JavaBean (JavaBean Properties)

Giống hầu hết các implementation `FactoryBean` đi kèm Spring, bản thân class `ProxyFactoryBean` là một JavaBean. Các property của nó được dùng để:

* Chỉ định đích bạn muốn proxy.
* Chỉ định có dùng CGLIB hay không (mô tả sau, và xem thêm [Proxy dựa trên JDK và CGLIB](#aop-pfb-proxy-types)).

Một số property then chốt được kế thừa từ `org.springframework.aop.framework.ProxyConfig` (superclass của mọi AOP proxy factory trong Spring). Các property then chốt này bao gồm:

* `proxyTargetClass`: `true` nếu class đích sẽ được proxy, thay vì các interface của class đích. Nếu giá trị property này được đặt là `true`, CGLIB proxy sẽ được tạo (nhưng xem thêm [Proxy dựa trên JDK và CGLIB](#aop-pfb-proxy-types)).
* `optimize`: Kiểm soát việc có áp dụng các tối ưu hóa mạnh tay cho proxy tạo qua CGLIB hay không. Bạn không nên tùy tiện dùng thiết lập này trừ khi hiểu đầy đủ cách AOP proxy liên quan xử lý tối ưu hóa. Hiện thiết lập này chỉ dùng cho CGLIB proxy. Nó không có tác dụng với JDK dynamic proxy.
* `frozen`: Nếu một cấu hình proxy là `frozen`, các thay đổi đối với cấu hình không còn được phép. Điều này hữu ích vừa như một tối ưu hóa nhỏ, vừa cho những trường hợp bạn không muốn bên gọi có thể thao tác proxy (qua interface `Advised`) sau khi proxy đã được tạo. Giá trị mặc định của property này là `false`, nên các thay đổi (như thêm advice) được phép.
* `exposeProxy`: Xác định proxy hiện tại có được phơi bày trong một `ThreadLocal` để đích có thể truy cập hay không. Nếu một đích cần lấy proxy và property `exposeProxy` được đặt là `true`, đích có thể dùng method `AopContext.currentProxy()`.

Các property khác đặc thù cho `ProxyFactoryBean` bao gồm:

* `proxyInterfaces`: Một mảng tên interface kiểu `String`. Nếu không được cung cấp, một CGLIB proxy cho class đích sẽ được dùng (nhưng xem thêm [Proxy dựa trên JDK và CGLIB](#aop-pfb-proxy-types)).
* `interceptorNames`: Một mảng `String` gồm tên các `Advisor`, interceptor, hoặc advice khác cần áp dụng. Thứ tự là quan trọng, theo nguyên tắc ai đến trước được phục vụ trước. Nghĩa là interceptor đầu tiên trong danh sách là interceptor đầu tiên có thể chặn lời gọi.

  Các tên là tên bean trong factory hiện tại, bao gồm cả tên bean từ các factory tổ tiên. Bạn không thể đề cập tham chiếu bean ở đây, vì làm vậy dẫn tới việc `ProxyFactoryBean` bỏ qua thiết lập singleton của advice.

  Bạn có thể thêm dấu sao (`*`) vào cuối tên interceptor. Làm vậy dẫn tới việc áp dụng mọi advisor bean có tên bắt đầu bằng phần trước dấu sao. Bạn có thể tìm ví dụ dùng tính năng này trong [Dùng Advisor "toàn cục"](#aop-global-advisors).
* singleton: Factory có nên trả về một object duy nhất hay không, bất kể method `getObject()` được gọi bao nhiêu lần. Một số implementation `FactoryBean` cung cấp method như vậy. Giá trị mặc định là `true`. Nếu bạn muốn dùng advice có trạng thái - ví dụ, cho các mixin có trạng thái - hãy dùng prototype advice cùng với giá trị singleton là `false`.

<a id="aop-pfb-proxy-types"></a>
## Proxy dựa trên JDK và CGLIB (JDK- and CGLIB-based proxies)

Mục này là tài liệu chính thức về cách `ProxyFactoryBean` chọn tạo proxy dựa trên JDK hay proxy dựa trên CGLIB cho một object đích cụ thể (cần được proxy).

> **Ghi chú (Note)**
>
> Hành vi của `ProxyFactoryBean` đối với việc tạo proxy dựa trên JDK hay CGLIB đã thay đổi giữa phiên bản 1.2.x và 2.0 của Spring. `ProxyFactoryBean` giờ thể hiện ngữ nghĩa tương tự class `TransactionProxyFactoryBean` về việc tự động phát hiện interface.

Nếu class của một object đích cần proxy (sau đây gọi đơn giản là class đích) không implement interface nào, một proxy dựa trên CGLIB sẽ được tạo. Đây là kịch bản dễ nhất, vì JDK proxy dựa trên interface, và không có interface nghĩa là thậm chí không thể dùng JDK proxy. Bạn có thể cắm vào bean đích và chỉ định danh sách interceptor bằng cách đặt property `interceptorNames`. Lưu ý rằng một proxy dựa trên CGLIB được tạo ngay cả khi property `proxyTargetClass` của `ProxyFactoryBean` đã được đặt là `false`. (Làm vậy không có ý nghĩa và tốt nhất nên bỏ khỏi bean definition, vì tốt nhất thì nó thừa, tệ nhất thì gây nhầm lẫn.)

Nếu class đích implement một (hoặc nhiều) interface, loại proxy được tạo phụ thuộc vào cấu hình của `ProxyFactoryBean`.

Nếu property `proxyTargetClass` của `ProxyFactoryBean` đã được đặt là `true`, một proxy dựa trên CGLIB sẽ được tạo. Điều này hợp lý và phù hợp với nguyên tắc ít gây bất ngờ nhất. Ngay cả khi property `proxyInterfaces` của `ProxyFactoryBean` đã được đặt thành một hoặc nhiều tên interface đầy đủ, việc property `proxyTargetClass` được đặt là `true` vẫn khiến proxy dựa trên CGLIB có hiệu lực.

Nếu property `proxyInterfaces` của `ProxyFactoryBean` đã được đặt thành một hoặc nhiều tên interface đầy đủ, một proxy dựa trên JDK sẽ được tạo. Proxy được tạo implement mọi interface được chỉ định trong property `proxyInterfaces`. Nếu class đích tình cờ implement nhiều interface hơn hẳn những interface được chỉ định trong property `proxyInterfaces`, điều đó hoàn toàn ổn, nhưng các interface bổ sung đó không được proxy trả về implement.

Nếu property `proxyInterfaces` của `ProxyFactoryBean` chưa được đặt, nhưng class đích có implement một (hoặc nhiều) interface, `ProxyFactoryBean` tự động phát hiện việc class đích thực sự implement ít nhất một interface, và một proxy dựa trên JDK sẽ được tạo. Các interface thực sự được proxy là mọi interface mà class đích implement. Thực chất, điều này giống như cung cấp danh sách từng interface mà class đích implement cho property `proxyInterfaces`. Tuy nhiên, cách này ít công sức hơn đáng kể và ít bị lỗi đánh máy hơn.

<a id="aop-api-proxying-intf"></a>
## Proxy cho Interface (Proxying Interfaces)

Xét một ví dụ đơn giản về `ProxyFactoryBean` khi hoạt động. Ví dụ này bao gồm:

* Một bean đích được proxy. Đây là bean definition `personTarget` trong ví dụ.
* Một `Advisor` và một `Interceptor` dùng để cung cấp advice.
* Một bean definition AOP proxy để chỉ định object đích (bean `personTarget`), các interface cần proxy, và advice cần áp dụng.

Đoạn sau cho thấy ví dụ:

```xml
<bean id="personTarget" class="com.mycompany.PersonImpl">
	<property name="name" value="Tony"/>
	<property name="age" value="51"/>
</bean>

<bean id="myAdvisor" class="com.mycompany.MyAdvisor">
	<property name="someProperty" value="Custom string property value"/>
</bean>

<bean id="debugInterceptor" class="org.springframework.aop.interceptor.DebugInterceptor">
</bean>

<bean id="person"
	class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="proxyInterfaces" value="com.mycompany.Person"/>

	<property name="target" ref="personTarget"/>
	<property name="interceptorNames">
		<list>
			<value>myAdvisor</value>
			<value>debugInterceptor</value>
		</list>
	</property>
</bean>
```

Lưu ý rằng property `interceptorNames` nhận một danh sách `String`, chứa tên bean của các interceptor hoặc advisor trong factory hiện tại. Bạn có thể dùng advisor, interceptor, các object advice before, after returning và throws. Thứ tự của advisor là quan trọng.

> **Ghi chú (Note)**
>
> Bạn có thể thắc mắc tại sao danh sách không chứa tham chiếu bean. Lý do là, nếu property singleton của `ProxyFactoryBean` được đặt là `false`, nó phải có khả năng trả về các instance proxy độc lập. Nếu bất kỳ advisor nào bản thân là prototype, một instance độc lập sẽ cần được trả về, vì vậy cần có khả năng lấy một instance của prototype từ factory. Giữ một tham chiếu là không đủ.

Bean definition `person` trình bày ở trên có thể được dùng thay cho một implementation `Person`, như sau:

**Java**

```java
Person person = (Person) factory.getBean("person");
```

**Kotlin**

```kotlin
val person = factory.getBean("person") as Person
```

Các bean khác trong cùng IoC context có thể biểu đạt một phụ thuộc có kiểu mạnh vào nó, như với một object Java thông thường. Ví dụ sau cho thấy cách làm:

```xml
<bean id="personUser" class="com.mycompany.PersonUser">
	<property name="person"><ref bean="person"/></property>
</bean>
```

Class `PersonUser` trong ví dụ này phơi bày một property kiểu `Person`. Đối với nó, AOP proxy có thể được dùng một cách trong suốt thay cho một implementation person "thật". Tuy nhiên, class của nó sẽ là một class dynamic proxy. Có thể ép kiểu nó sang interface `Advised` (thảo luận sau).

Bạn có thể che giấu sự phân biệt giữa đích và proxy bằng cách dùng một anonymous inner bean. Chỉ định nghĩa `ProxyFactoryBean` là khác. Advice được đưa vào chỉ để cho đầy đủ. Ví dụ sau cho thấy cách dùng anonymous inner bean:

```xml
<bean id="myAdvisor" class="com.mycompany.MyAdvisor">
	<property name="someProperty" value="Custom string property value"/>
</bean>

<bean id="debugInterceptor" class="org.springframework.aop.interceptor.DebugInterceptor"/>

<bean id="person" class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="proxyInterfaces" value="com.mycompany.Person"/>
	<!-- Use inner bean, not local reference to target -->
	<property name="target">
		<bean class="com.mycompany.PersonImpl">
			<property name="name" value="Tony"/>
			<property name="age" value="51"/>
		</bean>
	</property>
	<property name="interceptorNames">
		<list>
			<value>myAdvisor</value>
			<value>debugInterceptor</value>
		</list>
	</property>
</bean>
```

Dùng anonymous inner bean có ưu điểm là chỉ có một object kiểu `Person`. Điều này hữu ích nếu ta muốn ngăn người dùng application context lấy tham chiếu tới object chưa được advise, hoặc cần tránh mọi sự mơ hồ với autowiring của Spring IoC. Có thể nói cũng có một ưu điểm là định nghĩa `ProxyFactoryBean` tự chứa đầy đủ. Tuy nhiên, có những lúc việc có thể lấy đích chưa được advise từ factory thực sự là một ưu điểm (ví dụ, trong một số kịch bản test).

<a id="aop-api-proxying-class"></a>
## Proxy cho Class (Proxying Classes)

Nếu bạn cần proxy một class, thay vì một hoặc nhiều interface thì sao?

Hãy tưởng tượng trong ví dụ trên không có interface `Person`. Ta cần advise một class tên `Person` không implement business interface nào. Trong trường hợp này, bạn có thể cấu hình Spring dùng CGLIB proxy thay vì dynamic proxy. Để làm vậy, đặt property `proxyTargetClass` trên `ProxyFactoryBean` trình bày ở trên thành `true`. Dù tốt nhất là lập trình theo interface thay vì class, khả năng advise các class không implement interface có thể hữu ích khi làm việc với code cũ (legacy). (Nhìn chung, Spring không áp đặt. Dù nó giúp dễ dàng áp dụng các thực hành tốt, nó tránh ép buộc một cách tiếp cận cụ thể.)

Nếu muốn, bạn có thể buộc dùng CGLIB trong mọi trường hợp, ngay cả khi bạn có interface.

CGLIB proxy hoạt động bằng cách sinh một subclass của class đích lúc runtime. Spring cấu hình subclass được sinh này để ủy quyền các lời gọi method cho đích gốc. Subclass được dùng để hiện thực mẫu Decorator, đan advice vào.

CGLIB proxy nhìn chung nên trong suốt đối với người dùng. Tuy nhiên, có một số vấn đề cần cân nhắc:

* Class `final` không thể được proxy, vì chúng không thể được kế thừa.
* Method `final` không thể được advise, vì chúng không thể được override.
* Method `private` không thể được advise, vì chúng không thể được override.
* Các method không nhìn thấy được, thường là method package private trong một class cha từ package khác, không thể được advise vì thực chất chúng là private.

> **Ghi chú (Note)**
>
> Không cần thêm CGLIB vào classpath. CGLIB được đóng gói lại và bao gồm trong JAR `spring-core`. Nói cách khác, AOP dựa trên CGLIB hoạt động "ngay lập tức", giống như JDK dynamic proxy.

Có rất ít khác biệt về hiệu năng giữa CGLIB proxy và dynamic proxy. Hiệu năng không nên là yếu tố quyết định trong trường hợp này.

<a id="aop-global-advisors"></a>
## Dùng Advisor "toàn cục" (Using "Global" Advisors)

Bằng cách thêm dấu sao vào cuối tên interceptor, mọi advisor có tên bean khớp với phần trước dấu sao sẽ được thêm vào chuỗi advisor. Điều này có thể tiện lợi nếu bạn cần thêm một tập advisor "toàn cục" chuẩn. Ví dụ sau định nghĩa hai advisor toàn cục:

```xml
<bean id="proxy" class="org.springframework.aop.framework.ProxyFactoryBean">
	<property name="target" ref="service"/>
	<property name="interceptorNames">
		<list>
			<value>global*</value>
		</list>
	</property>
</bean>

<bean id="global_debug" class="org.springframework.aop.interceptor.DebugInterceptor"/>
<bean id="global_performance" class="org.springframework.aop.interceptor.PerformanceMonitorInterceptor"/>
```
