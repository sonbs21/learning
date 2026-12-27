# Bean Scope (Phạm vi của Bean)

> Nguồn: [Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html) (Spring Framework 7.1.0)

Khi bạn tạo một bean definition, bạn tạo ra một "công thức" (recipe) để tạo các instance thực sự của class được định nghĩa bởi bean definition đó. Ý tưởng bean definition là một công thức rất quan trọng, vì nó có nghĩa là, giống như với một class, bạn có thể tạo nhiều instance object từ một công thức duy nhất.

Bạn không chỉ có thể kiểm soát các dependency và giá trị cấu hình khác nhau được gắn vào một object tạo ra từ một bean definition cụ thể, mà còn kiểm soát được scope (phạm vi) của các object tạo ra từ bean definition đó. Cách tiếp cận này mạnh mẽ và linh hoạt, vì bạn có thể chọn scope của các object mình tạo thông qua cấu hình, thay vì phải gắn cứng scope của object ở cấp class Java. Bean có thể được định nghĩa để deploy theo một trong số các scope. Spring Framework hỗ trợ sáu scope, trong đó bốn scope chỉ khả dụng nếu bạn dùng một `ApplicationContext` có hỗ trợ web (web-aware). Bạn cũng có thể tạo [một scope tùy chỉnh.](#beans-factory-scopes-custom)

Bảng sau mô tả các scope được hỗ trợ:

*Bảng 1. Các bean scope*

| Scope | Mô tả |
|---|---|
| [singleton](#beans-factory-scopes-singleton) | (Mặc định) Gắn một bean definition với một instance object duy nhất cho mỗi Spring IoC container. |
| [prototype](#beans-factory-scopes-prototype) | Gắn một bean definition với bất kỳ số lượng instance object nào. |
| [request](#beans-factory-scopes-request) | Gắn một bean definition với vòng đời của một HTTP request. Nghĩa là, mỗi HTTP request có instance bean riêng được tạo ra từ một bean definition duy nhất. Chỉ hợp lệ trong ngữ cảnh của một Spring `ApplicationContext` hỗ trợ web. |
| [session](#beans-factory-scopes-session) | Gắn một bean definition với vòng đời của một HTTP `Session`. Chỉ hợp lệ trong ngữ cảnh của một Spring `ApplicationContext` hỗ trợ web. |
| [application](#beans-factory-scopes-application) | Gắn một bean definition với vòng đời của một `ServletContext`. Chỉ hợp lệ trong ngữ cảnh của một Spring `ApplicationContext` hỗ trợ web. |
| [websocket](https://docs.spring.io/spring-framework/reference/web/websocket/stomp/scope.html) | Gắn một bean definition với vòng đời của một `WebSocket`. Chỉ hợp lệ trong ngữ cảnh của một Spring `ApplicationContext` hỗ trợ web. |

> **Ghi chú (Note)**
>
> Có sẵn một thread scope nhưng nó không được đăng ký mặc định. Để biết thêm thông tin, xem tài liệu của [`SimpleThreadScope`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/support/SimpleThreadScope.html). Để biết cách đăng ký scope này hoặc bất kỳ scope tùy chỉnh nào khác, xem [Sử dụng Scope tùy chỉnh](#beans-factory-scopes-custom-using).

<a id="beans-factory-scopes-singleton"></a>
## Singleton Scope

Chỉ một instance dùng chung của singleton bean được quản lý, và mọi yêu cầu lấy bean có ID (một hoặc nhiều) khớp với bean definition đó đều dẫn tới việc Spring container trả về đúng instance bean cụ thể đó.

Nói cách khác, khi bạn định nghĩa một bean definition và nó có scope singleton, Spring IoC container tạo ra đúng một instance của object được định nghĩa bởi bean definition đó. Instance duy nhất này được lưu trong một bộ nhớ đệm (cache) chứa các singleton bean như vậy, và mọi yêu cầu cũng như tham chiếu tiếp theo tới bean có tên đó đều trả về object đã được cache. Hình sau cho thấy cách singleton scope hoạt động:

![singleton](https://docs.spring.io/spring-framework/reference/_images/singleton.png)

Khái niệm singleton bean của Spring khác với pattern singleton được định nghĩa trong cuốn sách về pattern của Gang of Four (GoF). Singleton của GoF gắn cứng scope của object sao cho chỉ có một và chỉ một instance của một class cụ thể được tạo cho mỗi ClassLoader. Scope singleton của Spring được mô tả chính xác nhất là theo từng container và theo từng bean. Điều này có nghĩa là, nếu bạn định nghĩa một bean cho một class cụ thể trong một Spring container, Spring container sẽ tạo một và chỉ một instance của class được định nghĩa bởi bean definition đó. Singleton scope là scope mặc định trong Spring. Để định nghĩa một bean là singleton trong XML, bạn có thể định nghĩa bean như ví dụ sau:

```xml
<bean id="accountService" class="com.something.DefaultAccountService"/>

<!-- the following is equivalent, though redundant (singleton scope is the default) -->
<bean id="accountService" class="com.something.DefaultAccountService" scope="singleton"/>
```

<a id="beans-factory-scopes-prototype"></a>
## Prototype Scope

Scope prototype (không phải singleton) khi deploy bean dẫn tới việc tạo một instance bean mới mỗi khi có yêu cầu tới bean cụ thể đó. Tức là, khi bean được tiêm vào một bean khác hoặc khi bạn yêu cầu nó thông qua lời gọi method `getBean()` trên container. Theo nguyên tắc chung, bạn nên dùng prototype scope cho tất cả các bean có trạng thái (stateful) và singleton scope cho các bean không có trạng thái (stateless).

Sơ đồ sau minh họa prototype scope của Spring:

![prototype](https://docs.spring.io/spring-framework/reference/_images/prototype.png)

(Một data access object (DAO) thường không được cấu hình là prototype, vì một DAO điển hình không giữ bất kỳ trạng thái hội thoại (conversational state) nào. Chúng tôi chỉ thấy tái sử dụng phần lõi của sơ đồ singleton thì dễ hơn.)

Ví dụ sau định nghĩa một bean là prototype trong XML:

```xml
<bean id="accountService" class="com.something.DefaultAccountService" scope="prototype"/>
```

Khác với các scope khác, Spring không quản lý toàn bộ vòng đời của một prototype bean. Container khởi tạo, cấu hình và lắp ráp một prototype object rồi giao nó cho client, mà không lưu thêm bất kỳ thông tin nào về instance prototype đó. Vì vậy, mặc dù các callback method vòng đời lúc khởi tạo được gọi trên mọi object bất kể scope, nhưng với prototype, các callback vòng đời lúc hủy đã cấu hình sẽ không được gọi. Code client phải tự dọn dẹp các object có scope prototype và giải phóng các tài nguyên tốn kém mà prototype bean nắm giữ. Để Spring container giải phóng tài nguyên do các bean có scope prototype nắm giữ, hãy thử dùng một [bean post-processor](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html#beans-factory-extension-bpp) tùy chỉnh, giữ tham chiếu tới các bean cần được dọn dẹp.

Ở một số khía cạnh, vai trò của Spring container đối với một bean có scope prototype là thay thế cho toán tử `new` của Java. Mọi việc quản lý vòng đời sau thời điểm đó phải do client xử lý. (Để biết chi tiết về vòng đời của bean trong Spring container, xem [Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html#beans-factory-lifecycle).)

<a id="beans-factory-scopes-sing-prot-interaction"></a>
## Singleton Bean có dependency là Prototype Bean

Khi bạn dùng các bean có scope singleton có dependency vào prototype bean, hãy lưu ý rằng dependency được phân giải tại thời điểm khởi tạo. Vì vậy, nếu bạn tiêm một bean có scope prototype vào một bean có scope singleton, một prototype bean mới sẽ được khởi tạo rồi được tiêm vào singleton bean. Instance prototype đó là instance duy nhất từng được cung cấp cho bean có scope singleton.

Tuy nhiên, giả sử bạn muốn bean có scope singleton lặp đi lặp lại lấy một instance mới của bean có scope prototype lúc runtime. Bạn không thể tiêm một bean có scope prototype vào singleton bean để làm việc này, vì việc tiêm chỉ diễn ra một lần, khi Spring container khởi tạo singleton bean và phân giải, tiêm các dependency của nó. Nếu bạn cần một instance mới của prototype bean lúc runtime nhiều hơn một lần, xem [Method Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-method-injection.html).

<a id="beans-factory-scopes-other"></a>
## Các scope Request, Session, Application và WebSocket

Các scope `request`, `session`, `application` và `websocket` chỉ khả dụng nếu bạn dùng một implementation `ApplicationContext` của Spring có hỗ trợ web (chẳng hạn `XmlWebApplicationContext`). Nếu bạn dùng các scope này với các Spring IoC container thông thường, chẳng hạn `ClassPathXmlApplicationContext`, một `IllegalStateException` báo lỗi scope bean không xác định sẽ được ném ra.

<a id="beans-factory-scopes-other-web-configuration"></a>
### Cấu hình Web ban đầu

Để hỗ trợ scope cho bean ở các cấp `request`, `session`, `application` và `websocket` (các bean có scope web), cần một chút cấu hình ban đầu trước khi bạn định nghĩa bean. (Thiết lập ban đầu này không cần thiết cho các scope tiêu chuẩn: `singleton` và `prototype`.)

Cách bạn thực hiện thiết lập ban đầu này tùy thuộc vào môi trường Servlet cụ thể của bạn.

Nếu bạn truy cập các bean có scope bên trong Spring Web MVC, tức là bên trong một request được xử lý bởi `DispatcherServlet` của Spring, thì không cần thiết lập đặc biệt nào. `DispatcherServlet` đã cung cấp sẵn mọi trạng thái liên quan.

Nếu bạn dùng một Servlet web container, với các request được xử lý bên ngoài `DispatcherServlet` của Spring (ví dụ khi dùng JSF), bạn cần đăng ký `ServletRequestListener` `org.springframework.web.context.request.RequestContextListener`. Việc này có thể làm bằng code thông qua interface `WebApplicationInitializer`. Hoặc, thêm khai báo sau vào file `web.xml` của ứng dụng web:

```xml
<web-app>
	...
	<listener>
		<listener-class>
			org.springframework.web.context.request.RequestContextListener
		</listener-class>
	</listener>
	...
</web-app>
```

Ngoài ra, nếu có vấn đề với thiết lập listener, hãy cân nhắc dùng `RequestContextFilter` của Spring. Filter mapping phụ thuộc vào cấu hình ứng dụng web xung quanh, nên bạn phải thay đổi cho phù hợp. Đoạn sau cho thấy phần filter của một ứng dụng web:

```xml
<web-app>
	...
	<filter>
		<filter-name>requestContextFilter</filter-name>
		<filter-class>org.springframework.web.filter.RequestContextFilter</filter-class>
	</filter>
	<filter-mapping>
		<filter-name>requestContextFilter</filter-name>
		<url-pattern>/*</url-pattern>
	</filter-mapping>
	...
</web-app>
```

`DispatcherServlet`, `RequestContextListener` và `RequestContextFilter` đều làm chính xác cùng một việc, đó là gắn (bind) object HTTP request vào `Thread` đang phục vụ request đó. Điều này giúp các bean có scope request và session khả dụng ở các bước sâu hơn trong chuỗi lời gọi.

<a id="beans-factory-scopes-request"></a>
### Request scope

Xét cấu hình XML sau cho một bean definition:

```xml
<bean id="loginAction" class="com.something.LoginAction" scope="request"/>
```

Spring container tạo một instance mới của bean `LoginAction` bằng bean definition `loginAction` cho mỗi HTTP request. Nghĩa là, bean `loginAction` có scope ở cấp HTTP request. Bạn có thể thay đổi trạng thái bên trong của instance được tạo tùy ý, vì các instance khác được tạo từ cùng bean definition `loginAction` không thấy những thay đổi trạng thái này. Chúng là riêng cho từng request. Khi request xử lý xong, bean có scope request đó bị loại bỏ.

Khi dùng các component hướng annotation hoặc cấu hình Java, annotation `@RequestScope` có thể được dùng để gán một component vào scope `request`. Ví dụ sau cho thấy cách làm:

**Java**

```java
@RequestScope
@Component
public class LoginAction {
	// ...
}
```

**Kotlin**

```kotlin
@RequestScope
@Component
class LoginAction {
	// ...
}
```

<a id="beans-factory-scopes-session"></a>
### Session Scope

Xét cấu hình XML sau cho một bean definition:

```xml
<bean id="userPreferences" class="com.something.UserPreferences" scope="session"/>
```

Spring container tạo một instance mới của bean `UserPreferences` bằng bean definition `userPreferences` cho suốt thời gian sống của một HTTP `Session`. Nói cách khác, bean `userPreferences` thực chất có scope ở cấp HTTP `Session`. Giống như các bean có scope request, bạn có thể thay đổi trạng thái bên trong của instance được tạo tùy ý, vì biết rằng các instance HTTP `Session` khác cũng đang dùng instance tạo từ cùng bean definition `userPreferences` sẽ không thấy những thay đổi trạng thái này, do chúng là riêng cho từng HTTP `Session`. Khi HTTP `Session` cuối cùng bị loại bỏ, bean có scope gắn với HTTP `Session` cụ thể đó cũng bị loại bỏ.

Khi dùng các component hướng annotation hoặc cấu hình Java, bạn có thể dùng annotation `@SessionScope` để gán một component vào scope `session`.

**Java**

```java
@SessionScope
@Component
public class UserPreferences {
	// ...
}
```

**Kotlin**

```kotlin
@SessionScope
@Component
class UserPreferences {
	// ...
}
```

<a id="beans-factory-scopes-application"></a>
### Application Scope

Xét cấu hình XML sau cho một bean definition:

```xml
<bean id="appPreferences" class="com.something.AppPreferences" scope="application"/>
```

Spring container tạo một instance mới của bean `AppPreferences` bằng bean definition `appPreferences` một lần duy nhất cho toàn bộ ứng dụng web. Nghĩa là, bean `appPreferences` có scope ở cấp `ServletContext` và được lưu như một attribute `ServletContext` thông thường. Điều này hơi giống một singleton bean của Spring nhưng khác ở hai điểm quan trọng: nó là singleton cho mỗi `ServletContext`, không phải cho mỗi `ApplicationContext` của Spring (một ứng dụng web có thể có nhiều `ApplicationContext`), và nó thực sự được công khai và do đó có thể thấy được dưới dạng một attribute của `ServletContext`.

Khi dùng các component hướng annotation hoặc cấu hình Java, bạn có thể dùng annotation `@ApplicationScope` để gán một component vào scope `application`. Ví dụ sau cho thấy cách làm:

**Java**

```java
@ApplicationScope
@Component
public class AppPreferences {
	// ...
}
```

**Kotlin**

```kotlin
@ApplicationScope
@Component
class AppPreferences {
	// ...
}
```

<a id="beans-factory-scopes-websocket"></a>
### WebSocket Scope

WebSocket scope gắn với vòng đời của một WebSocket session và áp dụng cho các ứng dụng STOMP qua WebSocket, xem [WebSocket scope](https://docs.spring.io/spring-framework/reference/web/websocket/stomp/scope.html) để biết thêm chi tiết.

<a id="beans-factory-scopes-other-injection"></a>
### Bean có scope làm Dependency

Spring IoC container không chỉ quản lý việc khởi tạo các object (bean) của bạn, mà còn quản lý việc liên kết các collaborator (hay dependency). Nếu bạn muốn tiêm (ví dụ) một bean có scope HTTP request vào một bean khác có scope sống lâu hơn, bạn có thể chọn tiêm một AOP proxy thay cho bean có scope đó. Nghĩa là, bạn cần tiêm một object proxy cung cấp cùng public interface với object có scope, nhưng cũng có thể lấy object đích thực sự từ scope liên quan (chẳng hạn một HTTP request) và ủy quyền (delegate) các lời gọi method sang object thực sự.

> **Ghi chú (Note)**
>
> Bạn cũng có thể dùng `<aop:scoped-proxy/>` giữa các bean có scope `singleton`, khi đó tham chiếu sẽ đi qua một proxy trung gian có thể serialize, và do đó có thể lấy lại singleton bean đích khi deserialize.
>
> Khi khai báo `<aop:scoped-proxy/>` cho một bean có scope `prototype`, mọi lời gọi method trên proxy dùng chung sẽ dẫn tới việc tạo một instance đích mới, rồi lời gọi được chuyển tiếp tới instance đó.
>
> Ngoài ra, scoped proxy không phải là cách duy nhất để truy cập các bean từ scope ngắn hơn một cách an toàn về vòng đời. Bạn cũng có thể khai báo điểm tiêm (tức là tham số constructor hoặc setter, hoặc field được autowire) dưới dạng `ObjectFactory<MyTargetBean>`, cho phép gọi `getObject()` để lấy instance hiện tại theo nhu cầu mỗi khi cần — mà không giữ instance đó hay lưu nó riêng.
>
> Như một biến thể mở rộng, bạn có thể khai báo `ObjectProvider<MyTargetBean>`, cung cấp thêm một số cách truy cập khác, bao gồm `getIfAvailable` và `getIfUnique`.
>
> Biến thể JSR-330 của cách này gọi là `Provider` và được dùng với khai báo `Provider<MyTargetBean>` cùng lời gọi `get()` tương ứng cho mỗi lần cần lấy. Xem [tại đây](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html) để biết thêm chi tiết về JSR-330 nói chung.

Cấu hình trong ví dụ sau chỉ có một dòng, nhưng điều quan trọng là phải hiểu cả "tại sao" lẫn "như thế nào" đằng sau nó:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- an HTTP Session-scoped bean exposed as a proxy -->
	<bean id="userPreferences" class="com.something.UserPreferences" scope="session">
		<!-- instructs the container to proxy the surrounding bean -->
		<aop:scoped-proxy/> (1)
	</bean>

	<!-- a singleton-scoped bean injected with a proxy to the above bean -->
	<bean id="userService" class="com.something.SimpleUserService">
		<!-- a reference to the proxied userPreferences bean -->
		<property name="userPreferences" ref="userPreferences"/>
	</bean>
</beans>
```

1. Dòng định nghĩa proxy.

Để tạo một proxy như vậy, bạn chèn một phần tử con `<aop:scoped-proxy/>` vào bean definition có scope (xem [Chọn loại Proxy cần tạo](#beans-factory-scopes-other-injection-proxies) và [XML Schema-based configuration](https://docs.spring.io/spring-framework/reference/core/appendix/xsd-schemas.html)).

Tại sao định nghĩa của các bean có scope `request`, `session` và scope tùy chỉnh lại cần phần tử `<aop:scoped-proxy/>` trong các tình huống thông thường? Xét bean definition singleton sau và đối chiếu với những gì bạn cần định nghĩa cho các scope đã nói ở trên (lưu ý rằng bean definition `userPreferences` dưới đây, như đang viết, là chưa hoàn chỉnh):

```xml
<bean id="userPreferences" class="com.something.UserPreferences" scope="session"/>

<bean id="userManager" class="com.something.UserManager">
	<property name="userPreferences" ref="userPreferences"/>
</bean>
```

Trong ví dụ trên, singleton bean (`userManager`) được tiêm một tham chiếu tới bean có scope HTTP `Session` (`userPreferences`). Điểm mấu chốt ở đây là bean `userManager` là một singleton: nó được khởi tạo đúng một lần cho mỗi container, và các dependency của nó (trong trường hợp này chỉ có một, bean `userPreferences`) cũng chỉ được tiêm một lần. Điều này có nghĩa là bean `userManager` chỉ làm việc trên đúng một object `userPreferences` (tức là object đã được tiêm vào ban đầu).

Đây không phải hành vi bạn muốn khi tiêm một bean có scope sống ngắn hơn vào một bean có scope sống lâu hơn (ví dụ, tiêm một bean cộng tác có scope HTTP `Session` làm dependency vào singleton bean). Thay vào đó, bạn cần một object `userManager` duy nhất, và trong suốt thời gian sống của một HTTP `Session`, bạn cần một object `userPreferences` riêng cho HTTP `Session` đó. Vì vậy, container tạo ra một object cung cấp đúng cùng public interface với class `UserPreferences` (lý tưởng nhất là một object là instance của `UserPreferences`), có thể lấy object `UserPreferences` thực sự từ cơ chế scope (HTTP request, `Session`, v.v.). Container tiêm object proxy này vào bean `userManager`, bean này không hề biết tham chiếu `UserPreferences` đó là một proxy. Trong ví dụ này, khi một instance `UserManager` gọi một method trên object `UserPreferences` được tiêm vào, thực ra nó đang gọi method trên proxy. Sau đó proxy lấy object `UserPreferences` thực sự từ (trong trường hợp này) HTTP `Session` và ủy quyền lời gọi method sang object `UserPreferences` thực sự vừa lấy được.

Vì vậy, bạn cần cấu hình (đúng và đầy đủ) sau khi tiêm các bean có scope `request-` và `session-scoped` vào các object cộng tác, như ví dụ sau:

```xml
<bean id="userPreferences" class="com.something.UserPreferences" scope="session">
	<aop:scoped-proxy/>
</bean>

<bean id="userManager" class="com.something.UserManager">
	<property name="userPreferences" ref="userPreferences"/>
</bean>
```

<a id="beans-factory-scopes-other-injection-proxies"></a>
#### Chọn loại Proxy cần tạo

Mặc định, khi Spring container tạo proxy cho một bean được đánh dấu bằng phần tử `<aop:scoped-proxy/>`, một class proxy dựa trên CGLIB sẽ được tạo.

> **Ghi chú (Note)**
>
> CGLIB proxy không chặn (intercept) các method private. Cố gọi một method private trên proxy như vậy sẽ không được ủy quyền tới object đích có scope thực sự.

Ngoài ra, bạn có thể cấu hình Spring container tạo các proxy chuẩn dựa trên interface của JDK cho các bean có scope như vậy, bằng cách chỉ định giá trị `false` cho thuộc tính `proxy-target-class` của phần tử `<aop:scoped-proxy/>`. Dùng proxy dựa trên interface của JDK nghĩa là bạn không cần thêm thư viện nào vào classpath của ứng dụng để thực hiện việc proxy này. Tuy nhiên, điều đó cũng có nghĩa là class của bean có scope phải implement ít nhất một interface, và mọi collaborator được tiêm bean có scope đó phải tham chiếu tới bean thông qua một trong các interface của nó. Ví dụ sau cho thấy một proxy dựa trên interface:

```xml
<!-- DefaultUserPreferences implements the UserPreferences interface -->
<bean id="userPreferences" class="com.stuff.DefaultUserPreferences" scope="session">
	<aop:scoped-proxy proxy-target-class="false"/>
</bean>

<bean id="userManager" class="com.stuff.UserManager">
	<property name="userPreferences" ref="userPreferences"/>
</bean>
```

Để biết thông tin chi tiết hơn về việc chọn proxy dựa trên class hay dựa trên interface, xem [Proxying Mechanisms](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html).

<a id="beans-factory-scopes-injection"></a>
### Tiêm trực tiếp tham chiếu Request/Session

Như một cách thay thế cho factory scope, một `WebApplicationContext` của Spring cũng hỗ trợ tiêm `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `WebRequest` và (nếu có JSF) `FacesContext` cùng `ExternalContext` vào các bean do Spring quản lý, chỉ đơn giản thông qua autowiring dựa trên kiểu, bên cạnh các điểm tiêm thông thường cho các bean khác. Spring thường tiêm proxy cho các object request và session như vậy, có ưu điểm là hoạt động được cả trong singleton bean và bean có thể serialize, tương tự như scoped proxy cho các bean có factory scope.

<a id="beans-factory-scopes-custom"></a>
## Scope tùy chỉnh (Custom Scopes)

Cơ chế scope của bean có thể mở rộng. Bạn có thể định nghĩa scope của riêng mình hoặc thậm chí định nghĩa lại các scope có sẵn, mặc dù việc sau được coi là thực hành tồi và bạn không thể ghi đè các scope dựng sẵn `singleton` và `prototype`.

<a id="beans-factory-scopes-custom-creating"></a>
### Tạo một Scope tùy chỉnh

Để tích hợp scope tùy chỉnh vào Spring container, bạn cần implement interface `org.springframework.beans.factory.config.Scope`, được mô tả trong phần này. Để có ý tưởng về cách implement scope của riêng bạn, hãy xem các implementation `Scope` đi kèm chính Spring Framework và javadoc của [`Scope`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/Scope.html), giải thích chi tiết hơn các method bạn cần implement.

Interface `Scope` có bốn method để lấy object từ scope, xóa object khỏi scope và cho phép chúng bị hủy.

Ví dụ, implementation của session scope trả về bean có scope session (nếu bean chưa tồn tại, method trả về một instance mới của bean, sau khi đã gắn nó vào session để tham chiếu về sau). Method sau trả về object từ scope bên dưới:

**Java**

```java
Object get(String name, ObjectFactory<?> objectFactory)
```

**Kotlin**

```kotlin
fun get(name: String, objectFactory: ObjectFactory<*>): Any
```

Ví dụ, implementation của session scope xóa bean có scope session khỏi session bên dưới. Object nên được trả về, nhưng bạn có thể trả về `null` nếu không tìm thấy object có tên đã chỉ định. Method sau xóa object khỏi scope bên dưới:

**Java**

```java
Object remove(String name)
```

**Kotlin**

```kotlin
fun remove(name: String): Any
```

Method sau đăng ký một callback mà scope nên gọi khi nó bị hủy hoặc khi object được chỉ định trong scope bị hủy:

**Java**

```java
void registerDestructionCallback(String name, Runnable destructionCallback)
```

**Kotlin**

```kotlin
fun registerDestructionCallback(name: String, destructionCallback: Runnable)
```

Xem [javadoc](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/config/Scope.html#registerDestructionCallback) hoặc một implementation scope của Spring để biết thêm thông tin về destruction callback.

Method sau lấy định danh hội thoại (conversation identifier) cho scope bên dưới:

**Java**

```java
String getConversationId()
```

**Kotlin**

```kotlin
fun getConversationId(): String
```

Định danh này khác nhau cho mỗi scope. Với implementation session scope, định danh này có thể là định danh của session.

<a id="beans-factory-scopes-custom-using"></a>
### Sử dụng Scope tùy chỉnh

Sau khi viết và test một hoặc nhiều implementation `Scope` tùy chỉnh, bạn cần cho Spring container biết về các scope mới. Method sau là method trung tâm để đăng ký một `Scope` mới với Spring container:

**Java**

```java
void registerScope(String scopeName, Scope scope);
```

**Kotlin**

```kotlin
fun registerScope(scopeName: String, scope: Scope)
```

Method này được khai báo trên interface `ConfigurableBeanFactory`, có thể truy cập thông qua property `BeanFactory` trên hầu hết các implementation `ApplicationContext` cụ thể đi kèm Spring.

Tham số đầu tiên của method `registerScope(..)` là tên duy nhất gắn với một scope. Ví dụ về những tên như vậy trong chính Spring container là `singleton` và `prototype`. Tham số thứ hai của method `registerScope(..)` là một instance thực sự của implementation `Scope` tùy chỉnh mà bạn muốn đăng ký và sử dụng.

Giả sử bạn viết implementation `Scope` tùy chỉnh của mình, rồi đăng ký nó như ví dụ tiếp theo.

> **Ghi chú (Note)**
>
> Ví dụ tiếp theo dùng `SimpleThreadScope`, có sẵn trong Spring nhưng không được đăng ký mặc định. Các bước làm sẽ giống hệt với các implementation `Scope` tùy chỉnh của riêng bạn.

**Java**

```java
Scope threadScope = new SimpleThreadScope();
beanFactory.registerScope("thread", threadScope);
```

**Kotlin**

```kotlin
val threadScope = SimpleThreadScope()
beanFactory.registerScope("thread", threadScope)
```

Sau đó bạn có thể tạo các bean definition tuân theo quy tắc scope của `Scope` tùy chỉnh, như sau:

```xml
<bean id="..." class="..." scope="thread">
```

Với một implementation `Scope` tùy chỉnh, bạn không bị giới hạn ở việc đăng ký scope bằng code. Bạn cũng có thể đăng ký `Scope` theo cách khai báo (declarative), bằng class `CustomScopeConfigurer`, như ví dụ sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:aop="http://www.springframework.org/schema/aop"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<bean class="org.springframework.beans.factory.config.CustomScopeConfigurer">
		<property name="scopes">
			<map>
				<entry key="thread">
					<bean class="org.springframework.context.support.SimpleThreadScope"/>
				</entry>
			</map>
		</property>
	</bean>

	<bean id="thing2" class="x.y.Thing2" scope="thread">
		<property name="name" value="Rick"/>
		<aop:scoped-proxy/>
	</bean>

	<bean id="thing1" class="x.y.Thing1">
		<property name="thing2" ref="thing2"/>
	</bean>

</beans>
```

> **Ghi chú (Note)**
>
> Khi bạn đặt `<aop:scoped-proxy/>` bên trong một khai báo `<bean>` cho một implementation `FactoryBean`, thì chính factory bean mới là thứ có scope, chứ không phải object được trả về từ `getObject()`.
