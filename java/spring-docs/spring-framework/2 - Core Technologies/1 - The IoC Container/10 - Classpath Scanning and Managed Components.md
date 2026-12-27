# Quét Classpath và các Component được quản lý (Classpath Scanning and Managed Components)

> Nguồn: [Classpath Scanning and Managed Components](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html) (Spring Framework 7.1.0)

Hầu hết các ví dụ trong chương này dùng XML để chỉ định configuration metadata tạo ra mỗi `BeanDefinition` trong Spring container. Phần trước ([Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html)) minh họa cách cung cấp nhiều configuration metadata thông qua annotation ở mức mã nguồn. Tuy nhiên, ngay cả trong những ví dụ đó, các bean definition "gốc" vẫn được định nghĩa tường minh trong file XML, còn annotation chỉ điều khiển việc dependency injection.

Phần này mô tả một lựa chọn để phát hiện ngầm các component ứng viên bằng cách quét (scan) classpath. Component ứng viên là các class khớp với tiêu chí lọc và có một bean definition tương ứng được đăng ký với container. Điều này loại bỏ nhu cầu dùng XML để đăng ký bean. Thay vào đó, bạn có thể dùng annotation (ví dụ `@Component`), biểu thức kiểu AspectJ, hoặc tiêu chí lọc tùy chỉnh của riêng bạn để chọn những class nào được đăng ký bean definition với container.

> **Ghi chú (Note)**
>
> Bạn có thể định nghĩa bean bằng Java thay vì dùng file XML. Hãy xem các annotation `@Configuration`, `@Bean`, `@Import` và `@DependsOn` để có ví dụ về cách dùng các tính năng này.

<a id="beans-stereotype-annotations"></a>
## `@Component` và các Stereotype Annotation khác

Annotation `@Repository` là dấu hiệu (marker) cho bất kỳ class nào đảm nhận vai trò hay khuôn mẫu (stereotype) của một repository (còn gọi là Data Access Object hay DAO). Một trong những công dụng của marker này là tự động dịch exception, như mô tả trong [Exception Translation](https://docs.spring.io/spring-framework/reference/data-access/orm/general.html#orm-exception-translation).

Spring cung cấp thêm các stereotype annotation: `@Component`, `@Service` và `@Controller`. `@Component` là stereotype chung cho bất kỳ component nào do Spring quản lý. `@Repository`, `@Service` và `@Controller` là các chuyên biệt hóa của `@Component` cho những trường hợp sử dụng cụ thể hơn (lần lượt ở tầng persistence, service và presentation). Vì vậy, bạn có thể gắn `@Component` cho các component class, nhưng nếu gắn `@Repository`, `@Service` hoặc `@Controller` thay vào đó, class của bạn sẽ phù hợp hơn để các công cụ xử lý hoặc để liên kết với aspect. Ví dụ, các stereotype annotation này là mục tiêu lý tưởng cho pointcut. `@Repository`, `@Service` và `@Controller` cũng có thể mang thêm ngữ nghĩa trong các bản phát hành tương lai của Spring Framework. Vì vậy, nếu bạn đang chọn giữa `@Component` hay `@Service` cho tầng service, `@Service` rõ ràng là lựa chọn tốt hơn. Tương tự, như đã nêu ở trên, `@Repository` đã được hỗ trợ làm marker cho việc tự động dịch exception ở tầng persistence.

<a id="beans-meta-annotations"></a>
## Dùng Meta-annotation và Composed Annotation

Nhiều annotation do Spring cung cấp có thể được dùng làm meta-annotation trong code của bạn. Meta-annotation là annotation có thể áp dụng lên một annotation khác. Ví dụ, annotation `@Service` nhắc tới [ở trên](#beans-stereotype-annotations) được meta-annotate bằng `@Component`, như ví dụ sau:

**Java**

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component (1)
public @interface Service {

	// ...
}
```

1. Meta-annotation `@Component` khiến `@Service` được xử lý giống như `@Component`.

**Kotlin**

```kotlin
@Target(AnnotationTarget.TYPE)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Component (1)
annotation class Service {

	// ...
}
```

1. Meta-annotation `@Component` khiến `@Service` được xử lý giống như `@Component`.

Bạn cũng có thể kết hợp các meta-annotation để tạo "composed annotation" (annotation ghép). Ví dụ, annotation `@RestController` của Spring MVC được ghép từ `@Controller` và `@ResponseBody`.

Ngoài ra, composed annotation có thể tùy chọn khai báo lại thuộc tính từ meta-annotation để cho phép tùy biến. Điều này đặc biệt hữu ích khi bạn chỉ muốn để lộ một tập con thuộc tính của meta-annotation. Ví dụ, annotation `@SessionScope` của Spring cố định tên scope là `session` nhưng vẫn cho phép tùy biến `proxyMode`. Đoạn sau cho thấy định nghĩa của annotation `@SessionScope`:

**Java**

```java
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Scope(WebApplicationContext.SCOPE_SESSION)
public @interface SessionScope {

	/**
	 * Alias for {@link Scope#proxyMode}.
	 * <p>Defaults to {@link ScopedProxyMode#TARGET_CLASS}.
	 */
	@AliasFor(annotation = Scope.class)
	ScopedProxyMode proxyMode() default ScopedProxyMode.TARGET_CLASS;

}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.TYPE, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
@Scope(WebApplicationContext.SCOPE_SESSION)
annotation class SessionScope(
		@get:AliasFor(annotation = Scope::class)
		val proxyMode: ScopedProxyMode = ScopedProxyMode.TARGET_CLASS
)
```

Khi đó bạn có thể dùng `@SessionScope` mà không cần khai báo `proxyMode` như sau:

**Java**

```java
@Service
@SessionScope
public class SessionScopedService {
	// ...
}
```

**Kotlin**

```kotlin
@Service
@SessionScope
class SessionScopedService {
	// ...
}
```

Bạn cũng có thể ghi đè giá trị `proxyMode`, như ví dụ sau:

**Java**

```java
@Service
@SessionScope(proxyMode = ScopedProxyMode.INTERFACES)
public class SessionScopedUserService implements UserService {
	// ...
}
```

**Kotlin**

```kotlin
@Service
@SessionScope(proxyMode = ScopedProxyMode.INTERFACES)
class SessionScopedUserService : UserService {
	// ...
}
```

Để biết thêm chi tiết, xem trang wiki [Spring Annotation Programming Model](https://github.com/spring-projects/spring-framework/wiki/Spring-Annotation-Programming-Model).

<a id="beans-scanning-autodetection"></a>
## Tự động phát hiện Class và đăng ký Bean Definition

Spring có thể tự động phát hiện các class mang stereotype và đăng ký các instance `BeanDefinition` tương ứng với `ApplicationContext`. Ví dụ, hai class sau đủ điều kiện cho việc tự động phát hiện như vậy:

**Java**

```java
@Service
public class SimpleMovieLister {

	private final MovieFinder movieFinder;

	public SimpleMovieLister(MovieFinder movieFinder) {
		this.movieFinder = movieFinder;
	}
}
```

**Kotlin**

```kotlin
@Service
class SimpleMovieLister(private val movieFinder: MovieFinder)
```

**Java**

```java
@Repository
public class JpaMovieFinder implements MovieFinder {
	// implementation elided for clarity
}
```

**Kotlin**

```kotlin
@Repository
class JpaMovieFinder : MovieFinder {
	// implementation elided for clarity
}
```

Để tự động phát hiện các class này và đăng ký các bean tương ứng, bạn cần thêm `@ComponentScan` vào class `@Configuration`, trong đó thuộc tính `basePackages` được cấu hình là package cha chung của hai class. Ngoài ra, bạn có thể chỉ định một danh sách phân tách bằng dấu phẩy, dấu chấm phẩy hoặc khoảng trắng gồm package cha của từng class.

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example")
public class AppConfig  {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"])
class AppConfig  {
	// ...
}
```

> **Mẹo (Tip)**
>
> Để ngắn gọn, ví dụ trên có thể dùng thuộc tính ngầm định `value` của annotation: `@ComponentScan("org.example")`

Ví dụ sau dùng cấu hình XML:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:component-scan base-package="org.example"/>

</beans>
```

> **Mẹo (Tip)**
>
> Việc dùng `<context:component-scan>` ngầm bật chức năng của `<context:annotation-config>`. Thường không cần thêm phần tử `<context:annotation-config>` khi dùng `<context:component-scan>`.

> **Ghi chú (Note)**
>
> Việc quét các package trên classpath đòi hỏi phải có các mục thư mục (directory entry) tương ứng trong classpath. Khi bạn build JAR bằng Ant, hãy đảm bảo không bật tùy chọn files-only của JAR task. Ngoài ra, trong một số môi trường, các thư mục classpath có thể không được để lộ do chính sách bảo mật — ví dụ, các ứng dụng standalone trên JDK 1.7.0_45 trở lên (đòi hỏi thiết lập 'Trusted-Library' trong manifest — xem [stackoverflow.com/questions/19394570/java-jre-7u45-breaks-classloader-getresources](https://stackoverflow.com/questions/19394570/java-jre-7u45-breaks-classloader-getresources)).
>
> Trên module path (Java Module System), việc quét classpath của Spring nhìn chung hoạt động như mong đợi. Tuy nhiên, hãy đảm bảo các component class được export trong descriptor `module-info`. Nếu bạn muốn Spring gọi các thành viên không public của class, hãy đảm bảo chúng được 'opened' (tức là dùng khai báo `opens` thay vì `exports` trong descriptor `module-info`).

Hơn nữa, `AutowiredAnnotationBeanPostProcessor` và `CommonAnnotationBeanPostProcessor` đều được bao gồm ngầm khi bạn dùng phần tử `<context:component-scan>`. Điều đó có nghĩa là hai component trên được tự động phát hiện và liên kết với nhau — tất cả mà không cần bất kỳ bean configuration metadata nào trong XML.

> **Ghi chú (Note)**
>
> Bạn có thể tắt việc đăng ký `AutowiredAnnotationBeanPostProcessor` và `CommonAnnotationBeanPostProcessor` bằng cách thêm thuộc tính `annotation-config` với giá trị `false`.

<a id="beans-scanning-placeholders-and-patterns"></a>
### Property Placeholder và Pattern kiểu Ant

Các thuộc tính `basePackages` và `value` trong `@ComponentScan` hỗ trợ property placeholder `${…}` được phân giải dựa trên `Environment`, cũng như các pattern package kiểu Ant như `"org.example.**"`.

Ngoài ra, có thể chỉ định nhiều package hoặc pattern, riêng rẽ hoặc trong một String duy nhất — ví dụ `{"org.example.config", "org.example.service.**"}` hoặc `"org.example.config, org.example.service.**"`.

Ví dụ sau chỉ định property placeholder `app.scan.packages` cho thuộc tính ngầm định `value` trong `@ComponentScan`.

**Java**

```java
@Configuration
@ComponentScan("${app.scan.packages}") (1)
public class AppConfig {
	// ...
}
```

1. Property placeholder `app.scan.packages` được phân giải dựa trên `Environment`.

**Kotlin**

```kotlin
@Configuration
@ComponentScan(["\${app.scan.packages}"]) (1)
class AppConfig {
	// ...
}
```

1. Property placeholder `app.scan.packages` được phân giải dựa trên `Environment`.

Đoạn sau là một file properties định nghĩa property `app.scan.packages`. Trong ví dụ trên, giả định rằng file properties này đã được đăng ký với `Environment` — ví dụ, thông qua `@PropertySource` hoặc một cơ chế tương tự.

```properties
app.scan.packages=org.example.config, org.example.service.**
```

<a id="beans-scanning-filters"></a>
### Dùng Filter để tùy biến việc quét

Mặc định, các class gắn `@Component`, `@Repository`, `@Service`, `@Controller`, `@Configuration`, hoặc một annotation tùy chỉnh mà bản thân nó được gắn `@Component`, là những component ứng viên duy nhất được phát hiện. Tuy nhiên, bạn có thể sửa đổi và mở rộng hành vi này bằng cách áp dụng filter tùy chỉnh. Thêm chúng vào thuộc tính `includeFilters` hoặc `excludeFilters` của annotation `@ComponentScan` (hoặc dưới dạng phần tử con `<context:include-filter />` hay `<context:exclude-filter />` của phần tử `<context:component-scan>` trong cấu hình XML). Mỗi phần tử filter cần các thuộc tính `type` và `expression`. Bảng sau mô tả các tùy chọn lọc:

*Bảng 1. Các kiểu Filter*

| Kiểu Filter | Biểu thức ví dụ | Mô tả |
|---|---|---|
| annotation (mặc định) | `org.example.SomeAnnotation` | Một annotation có mặt hoặc meta-present (có mặt dưới dạng meta-annotation) ở cấp kiểu trong các component đích. |
| assignable | `org.example.SomeClass` | Một class (hoặc interface) mà các component đích có thể gán được tới (extend hoặc implement). |
| aspectj | `org.example..*Service+` | Một biểu thức kiểu AspectJ mà các component đích phải khớp. |
| regex | `org\.example\.Default.*` | Một biểu thức regex mà tên class của các component đích phải khớp. |
| custom | `org.example.MyTypeFilter` | Một implementation tùy chỉnh của interface `org.springframework.core.type.TypeFilter`. |

Ví dụ sau cho thấy cấu hình `@ComponentScan` loại trừ tất cả annotation `@Repository` và thay vào đó bao gồm các repository "Stub":

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example",
		includeFilters = @Filter(type = FilterType.REGEX, pattern = ".*Stub.*Repository"),
		excludeFilters = @Filter(Repository.class))
public class AppConfig {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"],
		includeFilters = [Filter(type = FilterType.REGEX, pattern = [".*Stub.*Repository"])],
		excludeFilters = [Filter(Repository::class)])
class AppConfig {
	// ...
}
```

Đoạn sau cho thấy XML tương đương:

```xml
<beans>
	<context:component-scan base-package="org.example">
		<context:include-filter type="regex"
				expression=".*Stub.*Repository"/>
		<context:exclude-filter type="annotation"
				expression="org.springframework.stereotype.Repository"/>
	</context:component-scan>
</beans>
```

> **Ghi chú (Note)**
>
> Bạn cũng có thể tắt các filter mặc định bằng cách đặt `useDefaultFilters=false` trên annotation hoặc cung cấp `use-default-filters="false"` làm thuộc tính của phần tử `<component-scan/>`. Điều này thực chất tắt việc tự động phát hiện các class được gắn hoặc meta-annotate bằng `@Component`, `@Repository`, `@Service`, `@Controller`, `@RestController` hoặc `@Configuration`.

<a id="beans-scanning-name-generator"></a>
### Đặt tên cho các Component được tự động phát hiện

Khi một component được tự động phát hiện trong quá trình quét, tên bean của nó được sinh bởi chiến lược `BeanNameGenerator` mà scanner đó biết.

Mặc định, `AnnotationBeanNameGenerator` được dùng. Với các [stereotype annotation](#beans-stereotype-annotations) của Spring, nếu bạn cung cấp tên qua thuộc tính `value` của annotation, tên đó sẽ được dùng làm tên trong bean definition tương ứng. Quy ước này cũng áp dụng khi dùng annotation `@jakarta.inject.Named` thay cho các stereotype annotation của Spring.

Kể từ Spring Framework 6.1, tên của thuộc tính annotation dùng để chỉ định tên bean không còn bắt buộc phải là `value`. Các stereotype annotation tùy chỉnh có thể khai báo một thuộc tính với tên khác (chẳng hạn `name`) và gắn thuộc tính đó bằng `@AliasFor(annotation = Component.class, attribute = "value")`. Xem khai báo mã nguồn của `ControllerAdvice#name()` để có ví dụ cụ thể.

> **Cảnh báo (Warning)**
>
> Kể từ Spring Framework 6.1, việc hỗ trợ tên stereotype dựa trên quy ước đã bị deprecated và sẽ bị loại bỏ trong một phiên bản tương lai của framework. Hệ quả là, các stereotype annotation tùy chỉnh phải dùng `@AliasFor` để khai báo alias tường minh cho thuộc tính `value` trong `@Component`. Xem khai báo mã nguồn của `Repository#value()` và `ControllerAdvice#name()` để có ví dụ cụ thể.

Nếu không thể suy ra tên bean tường minh từ annotation như vậy, hoặc với bất kỳ component nào khác được phát hiện (chẳng hạn những component được tìm thấy bởi filter tùy chỉnh), bộ sinh tên bean mặc định trả về tên class không đầy đủ (non-qualified) với chữ cái đầu viết thường. Ví dụ, nếu các component class sau được phát hiện, tên sẽ là `myMovieLister` và `movieFinderImpl`.

**Java**

```java
@Service("myMovieLister")
public class SimpleMovieLister {
	// ...
}
```

**Kotlin**

```kotlin
@Service("myMovieLister")
class SimpleMovieLister {
	// ...
}
```

**Java**

```java
@Repository
public class MovieFinderImpl implements MovieFinder {
	// ...
}
```

**Kotlin**

```kotlin
@Repository
class MovieFinderImpl : MovieFinder {
	// ...
}
```

Nếu bạn không muốn dựa vào chiến lược đặt tên bean mặc định, bạn có thể cung cấp một chiến lược đặt tên bean tùy chỉnh. Trước tiên, implement interface [`BeanNameGenerator`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/support/BeanNameGenerator.html) hoặc [`ConfigurationBeanNameGenerator`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ConfigurationBeanNameGenerator.html), và đảm bảo có một constructor mặc định không tham số. Sau đó, cung cấp tên class đầy đủ khi cấu hình scanner, như các ví dụ sau.

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example", nameGenerator = MyNameGenerator.class)
public class AppConfig {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"], nameGenerator = MyNameGenerator::class)
class AppConfig {
	// ...
}
```

```xml
<beans>
	<context:component-scan base-package="org.example"
		name-generator="org.example.MyNameGenerator" />
</beans>
```

> **Mẹo (Tip)**
>
> Nếu bạn gặp xung đột tên do nhiều component được tự động phát hiện có cùng tên class không đầy đủ (ví dụ, các class trùng tên nhưng nằm ở các package khác nhau), bạn có thể cấu hình một `BeanNameGenerator` mặc định dùng tên class đầy đủ (fully-qualified) cho tên bean được sinh. `FullyQualifiedAnnotationBeanNameGenerator` có thể được dùng cho mục đích này.
>
> Kể từ Spring Framework 7.0, nếu bạn gặp xung đột tên giữa các method `@Bean` trong các class `@Configuration`, bạn có thể cấu hình thay thế một `ConfigurationBeanNameGenerator` sinh tên bean duy nhất cho các method `@Bean`. `FullyQualifiedConfigurationBeanNameGenerator` có thể được dùng để sinh tên bean mặc định đầy đủ cho các method `@Bean` không có thuộc tính `name` tường minh — ví dụ `com.example.MyConfig.myBean` cho một method `@Bean` tên `myBean()` được khai báo trong class `@Configuration` `com.example.MyConfig`.
>
> `FullyQualifiedAnnotationBeanNameGenerator` và `FullyQualifiedConfigurationBeanNameGenerator` đều nằm trong package `org.springframework.context.annotation`.

Theo quy tắc chung, hãy cân nhắc chỉ định tên trong annotation bất cứ khi nào các component khác có thể tham chiếu tường minh tới nó. Ngược lại, các tên tự sinh là đủ bất cứ khi nào container chịu trách nhiệm liên kết.

<a id="beans-scanning-scope-resolver"></a>
### Cung cấp Scope cho các Component được tự động phát hiện

Như với các component do Spring quản lý nói chung, scope mặc định và phổ biến nhất cho các component được tự động phát hiện là `singleton`. Tuy nhiên, đôi khi bạn cần một scope khác, có thể được chỉ định bằng annotation `@Scope`. Bạn có thể cung cấp tên scope trong annotation, như ví dụ sau:

**Java**

```java
@Scope("prototype")
@Repository
public class MovieFinderImpl implements MovieFinder {
	// ...
}
```

**Kotlin**

```kotlin
@Scope("prototype")
@Repository
class MovieFinderImpl : MovieFinder {
	// ...
}
```

> **Ghi chú (Note)**
>
> Annotation `@Scope` chỉ được xem xét trên bean class cụ thể (với các component có annotation) hoặc trên factory method (với các method `@Bean`). Khác với bean definition XML, không có khái niệm kế thừa bean definition, và các phân cấp kế thừa ở cấp class không liên quan tới mục đích metadata.

Để biết chi tiết về các scope dành riêng cho web như "request" hoặc "session" trong Spring context, xem [Request, Session, Application, and WebSocket Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-other). Giống như các annotation dựng sẵn cho những scope đó, bạn cũng có thể tự tạo các annotation scope bằng cách tiếp cận meta-annotation của Spring: ví dụ, một annotation tùy chỉnh được meta-annotate bằng `@Scope("prototype")`, có thể khai báo thêm một chế độ scoped-proxy tùy chỉnh.

> **Ghi chú (Note)**
>
> Để cung cấp một chiến lược phân giải scope tùy chỉnh thay vì dựa vào cách tiếp cận dựa trên annotation, bạn có thể implement interface [`ScopeMetadataResolver`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/ScopeMetadataResolver.html). Hãy đảm bảo có một constructor mặc định không tham số. Sau đó bạn có thể cung cấp tên class đầy đủ khi cấu hình scanner, như ví dụ sau với cả annotation và bean definition:

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example", scopeResolver = MyScopeResolver.class)
public class AppConfig {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"], scopeResolver = MyScopeResolver::class)
class AppConfig {
	// ...
}
```

```xml
<beans>
	<context:component-scan base-package="org.example" scope-resolver="org.example.MyScopeResolver"/>
</beans>
```

Khi dùng một số scope không phải singleton, có thể cần sinh proxy cho các object có scope. Lý do được mô tả trong [Scoped Beans as Dependencies](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html#beans-factory-scopes-other-injection). Cho mục đích này, phần tử component-scan có sẵn thuộc tính scoped-proxy. Ba giá trị có thể là: `no`, `interfaces` và `targetClass`. Ví dụ, cấu hình sau tạo ra các JDK dynamic proxy tiêu chuẩn:

**Java**

```java
@Configuration
@ComponentScan(basePackages = "org.example", scopedProxy = ScopedProxyMode.INTERFACES)
public class AppConfig {
	// ...
}
```

**Kotlin**

```kotlin
@Configuration
@ComponentScan(basePackages = ["org.example"], scopedProxy = ScopedProxyMode.INTERFACES)
class AppConfig {
	// ...
}
```

```xml
<beans>
	<context:component-scan base-package="org.example" scoped-proxy="interfaces"/>
</beans>
```

<a id="beans-scanning-qualifiers"></a>
### Cung cấp Qualifier Metadata bằng Annotation

Annotation `@Qualifier` được bàn trong [Fine-tuning Annotation-based Autowiring with Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html). Các ví dụ trong phần đó minh họa việc dùng annotation `@Qualifier` và các annotation qualifier tùy chỉnh để kiểm soát chi tiết khi phân giải các ứng viên autowire. Vì các ví dụ đó dựa trên bean definition XML, metadata qualifier được cung cấp trên các bean definition ứng viên bằng các phần tử con `qualifier` hoặc `meta` của phần tử `bean` trong XML. Khi dựa vào việc quét classpath để tự động phát hiện component, bạn có thể cung cấp metadata qualifier bằng các annotation cấp kiểu trên class ứng viên. Ba ví dụ sau minh họa kỹ thuật này:

**Java**

```java
@Component
@Qualifier("Action")
public class ActionMovieCatalog implements MovieCatalog {
	// ...
}
```

**Kotlin**

```kotlin
@Component
@Qualifier("Action")
class ActionMovieCatalog : MovieCatalog
```

**Java**

```java
@Component
@Genre("Action")
public class ActionMovieCatalog implements MovieCatalog {
	// ...
}
```

**Kotlin**

```kotlin
@Component
@Genre("Action")
class ActionMovieCatalog : MovieCatalog {
	// ...
}
```

**Java**

```java
@Component
@Offline
public class CachingMovieCatalog implements MovieCatalog {
	// ...
}
```

**Kotlin**

```kotlin
@Component
@Offline
class CachingMovieCatalog : MovieCatalog {
	// ...
}
```

> **Ghi chú (Note)**
>
> Như với hầu hết các cách thay thế dựa trên annotation, hãy nhớ rằng metadata annotation được gắn với chính định nghĩa class, trong khi dùng XML cho phép nhiều bean cùng kiểu có các biến thể trong metadata qualifier, vì metadata đó được cung cấp theo từng instance thay vì theo từng class.

<a id="beans-factorybeans-annotations"></a>
## Định nghĩa Bean Metadata bên trong Component

Các component của Spring cũng có thể đóng góp metadata bean definition cho container. Bạn có thể làm điều này bằng chính annotation `@Bean` dùng để định nghĩa bean metadata trong các class gắn `@Configuration`. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Component
public class FactoryMethodComponent {

	@Bean
	@Qualifier("public")
	public TestBean publicInstance() {
		return new TestBean("publicInstance");
	}

	public void doWork() {
		// Component method implementation omitted
	}
}
```

**Kotlin**

```kotlin
@Component
class FactoryMethodComponent {

	@Bean
	@Qualifier("public")
	fun publicInstance() = TestBean("publicInstance")

	fun doWork() {
		// Component method implementation omitted
	}
}
```

Class trên là một Spring component có code đặc thù ứng dụng trong method `doWork()`. Tuy nhiên, nó cũng đóng góp một bean definition có factory method tham chiếu tới method `publicInstance()`. Annotation `@Bean` xác định factory method và các thuộc tính bean definition khác, chẳng hạn giá trị qualifier thông qua annotation `@Qualifier`. Các annotation cấp method khác có thể chỉ định là `@Scope`, `@Lazy` và các annotation qualifier tùy chỉnh.

> **Mẹo (Tip)**
>
> Ngoài vai trò trong việc khởi tạo component, bạn cũng có thể đặt annotation `@Lazy` trên các điểm tiêm được đánh dấu `@Autowired` hoặc `@Inject`. Trong ngữ cảnh này, nó dẫn tới việc tiêm một proxy phân giải lười (lazy-resolution proxy). Tuy nhiên, cách tiếp cận proxy như vậy khá hạn chế. Với các tương tác lười phức tạp, đặc biệt khi kết hợp với dependency tùy chọn, chúng tôi khuyến nghị dùng `ObjectProvider<MyTargetBean>` thay thế.

Các field và method được autowire được hỗ trợ, như đã bàn trước đó, cùng với hỗ trợ bổ sung cho việc autowire các method `@Bean`. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Component
public class FactoryMethodComponent {

	private static int i;

	@Bean
	@Qualifier("public")
	public TestBean publicInstance() {
		return new TestBean("publicInstance");
	}

	// use of a custom qualifier and autowiring of method parameters
	@Bean
	protected TestBean protectedInstance(
			@Qualifier("public") TestBean spouse,
			@Value("#{privateInstance.age}") String country) {
		TestBean tb = new TestBean("protectedInstance", 1);
		tb.setSpouse(spouse);
		tb.setCountry(country);
		return tb;
	}

	@Bean
	private TestBean privateInstance() {
		return new TestBean("privateInstance", i++);
	}

	@Bean
	@RequestScope
	public TestBean requestScopedInstance() {
		return new TestBean("requestScopedInstance", 3);
	}
}
```

**Kotlin**

```kotlin
@Component
class FactoryMethodComponent {

	companion object {
		private var i: Int = 0
	}

	@Bean
	@Qualifier("public")
	fun publicInstance() = TestBean("publicInstance")

	// use of a custom qualifier and autowiring of method parameters
	@Bean
	protected fun protectedInstance(
			@Qualifier("public") spouse: TestBean,
			@Value("#{privateInstance.age}") country: String) = TestBean("protectedInstance", 1).apply {
		this.spouse = spouse
		this.country = country
	}

	@Bean
	private fun privateInstance() = TestBean("privateInstance", i++)

	@Bean
	@RequestScope
	fun requestScopedInstance() = TestBean("requestScopedInstance", 3)
}
```

Ví dụ autowire tham số method kiểu `String` tên `country` với giá trị của property `age` trên một bean khác tên `privateInstance`. Một phần tử Spring Expression Language định nghĩa giá trị của property thông qua ký pháp `#{ <expression> }`. Với annotation `@Value`, một expression resolver được cấu hình sẵn để tìm tên bean khi phân giải văn bản biểu thức.

Kể từ Spring Framework 4.3, bạn cũng có thể khai báo một tham số factory method kiểu `InjectionPoint` (hoặc subclass cụ thể hơn của nó: `DependencyDescriptor`) để truy cập điểm tiêm đang yêu cầu, nơi kích hoạt việc tạo bean hiện tại. Lưu ý rằng điều này chỉ áp dụng cho việc thực sự tạo instance bean, không áp dụng cho việc tiêm các instance đã tồn tại. Hệ quả là, tính năng này có ý nghĩa nhất với các bean có scope prototype. Với các scope khác, factory method chỉ thấy điểm tiêm đã kích hoạt việc tạo một instance bean mới trong scope đã cho (ví dụ, dependency đã kích hoạt việc tạo một singleton bean lười). Bạn có thể dùng metadata điểm tiêm được cung cấp một cách cẩn trọng về ngữ nghĩa trong những tình huống như vậy. Ví dụ sau cho thấy cách dùng `InjectionPoint`:

**Java**

```java
@Component
public class FactoryMethodComponent {

	@Bean @Scope("prototype")
	public TestBean prototypeInstance(InjectionPoint injectionPoint) {
		return new TestBean("prototypeInstance for " + injectionPoint.getMember());
	}
}
```

**Kotlin**

```kotlin
@Component
class FactoryMethodComponent {

	@Bean
	@Scope("prototype")
	fun prototypeInstance(injectionPoint: InjectionPoint) =
			TestBean("prototypeInstance for ${injectionPoint.member}")
}
```

Các method `@Bean` trong một Spring component thông thường được xử lý khác với các method tương ứng bên trong một class `@Configuration` của Spring. Khác biệt là các class `@Component` không được tăng cường (enhance) bằng CGLIB để chặn lời gọi method và field. CGLIB proxying là phương tiện để việc gọi method hoặc field bên trong các method `@Bean` của class `@Configuration` tạo ra các tham chiếu bean metadata tới các object cộng tác. Những method như vậy không được gọi theo ngữ nghĩa Java thông thường mà đi qua container để cung cấp việc quản lý vòng đời và proxy thông thường của Spring bean, kể cả khi tham chiếu tới bean khác thông qua lời gọi bằng code tới các method `@Bean`. Ngược lại, việc gọi một method hoặc field trong method `@Bean` bên trong một class `@Component` thuần túy có ngữ nghĩa Java tiêu chuẩn, không có xử lý CGLIB đặc biệt hay ràng buộc nào khác.

> **Ghi chú (Note)**
>
> Bạn có thể khai báo các method `@Bean` là `static`, cho phép gọi chúng mà không cần tạo instance của configuration class chứa chúng. Điều này đặc biệt hợp lý khi định nghĩa các bean post-processor (ví dụ kiểu `BeanFactoryPostProcessor` hoặc `BeanPostProcessor`), vì các bean như vậy được khởi tạo sớm trong vòng đời container và nên tránh kích hoạt các phần khác của cấu hình vào thời điểm đó.
>
> Các lời gọi tới method `@Bean` static không bao giờ bị container chặn, ngay cả trong các class `@Configuration` (như mô tả ở trên trong phần này), do hạn chế kỹ thuật: CGLIB subclassing chỉ có thể override các method không static. Hệ quả là, một lời gọi trực tiếp tới một method `@Bean` khác có ngữ nghĩa Java tiêu chuẩn, dẫn tới một instance độc lập được trả về thẳng từ chính factory method.
>
> Khả năng hiển thị (visibility) theo ngôn ngữ Java của các method `@Bean` không có tác động trực tiếp tới bean definition kết quả trong Spring container. Bạn có thể tự do khai báo factory method tùy ý trong các class không phải `@Configuration` và cả với các method static ở bất kỳ đâu. Tuy nhiên, các method `@Bean` thông thường trong class `@Configuration` cần có thể override được — tức là không được khai báo là `private` hoặc `final`.
>
> Các method `@Bean` cũng được phát hiện trên các base class của một component hoặc configuration class nhất định, cũng như trên các Java default method khai báo trong interface mà component hoặc configuration class implement. Điều này cho phép rất linh hoạt khi kết hợp các sắp xếp cấu hình phức tạp, thậm chí có thể đa kế thừa thông qua Java default method.
>
> Cuối cùng, một class có thể chứa nhiều method `@Bean` cho cùng một bean, như một sắp xếp gồm nhiều factory method được dùng tùy theo các dependency có sẵn lúc runtime. Đây là cùng thuật toán chọn constructor hoặc factory method "tham lam nhất" (greediest) trong các tình huống cấu hình khác: biến thể có số dependency có thể đáp ứng nhiều nhất được chọn lúc khởi tạo, tương tự cách container chọn giữa nhiều constructor `@Autowired`.
