# Tự tạo auto-configuration (Creating Your Own Auto-configuration)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html>

Nếu bạn làm việc ở một công ty phát triển các thư viện dùng chung, hoặc làm việc trên một thư viện mã nguồn mở hay thương mại, bạn có thể muốn phát triển auto-configuration của riêng mình. Các class auto-configuration có thể được đóng gói trong các jar bên ngoài mà vẫn được Spring Boot nhận diện.

Auto-configuration có thể được gắn với một "starter", cung cấp code auto-configuration cùng với các thư viện thường dùng kèm với nó. Trước tiên chúng tôi trình bày những gì bạn cần biết để xây dựng auto-configuration của riêng mình, sau đó chuyển sang [các bước điển hình cần thiết để tạo một starter tùy chỉnh](#tự-tạo-starter-creating-your-own-starter).

## Hiểu về các bean được auto-configure (Understanding Auto-configured Beans)

Các class implement auto-configuration được đánh dấu bằng [`@AutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html). Bản thân annotation này được meta-annotate bằng [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html), khiến các auto-configuration trở thành các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) chuẩn. Các annotation [`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Conditional.html) bổ sung được dùng để giới hạn khi nào auto-configuration được áp dụng. Thường thì các class auto-configuration dùng các annotation [`@ConditionalOnClass`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html) và [`@ConditionalOnMissingBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html). Điều này đảm bảo auto-configuration chỉ được áp dụng khi tìm thấy các class liên quan và khi bạn chưa khai báo [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) của riêng mình.

Bạn có thể xem source code của [`spring-boot-autoconfigure`](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot-autoconfigure/src/main/java/org/springframework/boot/autoconfigure) để thấy các class [`@AutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html) cốt lõi mà Spring cung cấp (xem file [`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`](https://github.com/spring-projects/spring-boot/tree/v4.2.0/core/spring-boot-autoconfigure/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)). Bạn cũng có thể xem file tương ứng trong các module khác để thấy các auto-configuration mà chúng cung cấp.

## Xác định các ứng viên auto-configuration (Locating Auto-configuration Candidates)

Spring Boot kiểm tra xem có file `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` trong jar bạn phát hành hay không. File này nên liệt kê các class cấu hình của bạn, mỗi dòng một tên class, như ví dụ sau:

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration
com.mycorp.libx.autoconfigure.LibXWebAutoConfiguration
```

> **TIP:** Bạn có thể thêm comment vào file imports bằng ký tự `#`.

> **TIP:** Trong trường hợp hiếm gặp khi một class auto-configuration không phải là class cấp cao nhất (top-level), tên class của nó nên dùng `$` để tách khỏi class chứa nó, ví dụ `com.example.Outer$NestedAutoConfiguration`.

> **NOTE:** Auto-configuration *chỉ* được load bằng cách được liệt kê tên trong file imports. Hãy đảm bảo chúng được định nghĩa trong một không gian package riêng và không bao giờ là đối tượng của component scanning. Hơn nữa, các class auto-configuration không nên bật component scanning để tìm thêm component. Thay vào đó, nên dùng các annotation [`@Import`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Import.html) cụ thể.

Nếu cấu hình của bạn cần được áp dụng theo một thứ tự cụ thể, bạn có thể dùng các thuộc tính `before`, `beforeName`, `after` và `afterName` trên annotation [`@AutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html), hoặc các annotation chuyên dụng [`@AutoConfigureBefore`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfigureBefore.html) và [`@AutoConfigureAfter`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfigureAfter.html). Ví dụ, nếu bạn cung cấp cấu hình dành riêng cho web, class của bạn có thể cần được áp dụng sau [`WebMvcAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/webmvc/autoconfigure/WebMvcAutoConfiguration.html).

Nếu bạn muốn sắp thứ tự một số auto-configuration không nên biết trực tiếp về nhau, bạn cũng có thể dùng [`@AutoConfigureOrder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/AutoConfigureOrder.html). Annotation này có cùng ngữ nghĩa với annotation [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html) thông thường, nhưng cung cấp một thứ tự riêng cho các class auto-configuration.

Giống như các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) chuẩn, thứ tự áp dụng các class auto-configuration chỉ ảnh hưởng đến thứ tự định nghĩa các bean của chúng. Thứ tự các bean đó được tạo ra sau đó không bị ảnh hưởng, mà được xác định bởi các dependency của từng bean và mọi quan hệ [`@DependsOn`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/DependsOn.html).

### Deprecate và thay thế class auto-configuration (Deprecating and Replacing Auto-configuration Classes)

Đôi khi bạn có thể cần deprecate các class auto-configuration và đưa ra một lựa chọn thay thế. Ví dụ, bạn có thể muốn đổi tên package chứa class auto-configuration.

Vì các class auto-configuration có thể được tham chiếu trong thứ tự `before`/`after` và trong `excludes`, bạn sẽ cần thêm một file để cho Spring Boot biết cách xử lý việc thay thế. Để định nghĩa thay thế, hãy tạo file `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements` chỉ ra liên kết giữa class cũ và class mới.

Ví dụ:

```
com.mycorp.libx.autoconfigure.LibXAutoConfiguration=com.mycorp.libx.autoconfigure.core.LibXAutoConfiguration
```

> **NOTE:** File `AutoConfiguration.imports` cũng nên được cập nhật để *chỉ* tham chiếu tới class thay thế.

## Các annotation điều kiện (Condition Annotations)

Gần như lúc nào bạn cũng muốn thêm một hoặc nhiều annotation [`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Conditional.html) vào class auto-configuration. Annotation [`@ConditionalOnMissingBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html) là một ví dụ phổ biến, được dùng để cho phép lập trình viên ghi đè auto-configuration nếu họ không hài lòng với các giá trị mặc định của bạn.

Spring Boot có sẵn một số annotation [`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Conditional.html) mà bạn có thể tái sử dụng trong code của mình, bằng cách đánh dấu các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) hoặc từng method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html). Các annotation này gồm:

- [Điều kiện về class (Class Conditions)](#điều-kiện-về-class-class-conditions)
- [Điều kiện về bean (Bean Conditions)](#điều-kiện-về-bean-bean-conditions)
- [Điều kiện về property (Property Conditions)](#điều-kiện-về-property-property-conditions)
- [Điều kiện về resource (Resource Conditions)](#điều-kiện-về-resource-resource-conditions)
- [Điều kiện về web application (Web Application Conditions)](#điều-kiện-về-web-application-web-application-conditions)
- [Điều kiện biểu thức SpEL (SpEL Expression Conditions)](#điều-kiện-biểu-thức-spel-spel-expression-conditions)

### Điều kiện về class (Class Conditions)

Các annotation [`@ConditionalOnClass`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html) và [`@ConditionalOnMissingClass`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingClass.html) cho phép đưa các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) vào dựa trên việc có hay không có các class cụ thể. Vì metadata của annotation được parse bằng [ASM](https://asm.ow2.io/), bạn có thể dùng thuộc tính `value` để tham chiếu tới class thật, kể cả khi class đó thực ra có thể không xuất hiện trên classpath của ứng dụng đang chạy. Bạn cũng có thể dùng thuộc tính `name` nếu muốn chỉ định tên class bằng một giá trị [`String`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html).

Cơ chế này không áp dụng theo cùng cách cho các method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html), nơi kiểu trả về thường là đối tượng của điều kiện: trước khi điều kiện trên method được áp dụng, JVM đã load class đó và có thể đã xử lý các method reference, việc này sẽ lỗi nếu class không có mặt.

Để xử lý tình huống này, có thể dùng một class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) riêng để cô lập điều kiện, như ví dụ sau:

**Java**

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration
// Some conditions ...
public final class MyAutoConfiguration {

	// Auto-configured beans ...

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(SomeService.class)
	static class SomeServiceConfiguration {

		@Bean
		@ConditionalOnMissingBean
		SomeService someService() {
			return new SomeService();
		}

	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@AutoConfiguration
// Some conditions ...
class MyAutoConfiguration {

	// Auto-configured beans ...
	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(SomeService::class)
	class SomeServiceConfiguration {

		@Bean
		@ConditionalOnMissingBean
		fun someService(): SomeService {
			return SomeService()
		}

	}

}
```

*(Ghi chú người dịch: `// Some conditions ...` = "Một số điều kiện ..."; `// Auto-configured beans ...` = "Các bean được auto-configure ...".)*

> **TIP:** Nếu bạn dùng [`@ConditionalOnClass`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html) hoặc [`@ConditionalOnMissingClass`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingClass.html) như một phần của meta-annotation để tự tạo các composed annotation, bạn phải dùng `name`, vì trong trường hợp đó việc tham chiếu trực tiếp tới class không được hỗ trợ.

### Điều kiện về bean (Bean Conditions)

Các annotation [`@ConditionalOnBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBean.html) và [`@ConditionalOnMissingBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html) cho phép đưa một bean vào dựa trên việc có hay không có các bean cụ thể. Bạn có thể dùng thuộc tính `value` để chỉ định bean theo kiểu, hoặc `name` để chỉ định bean theo tên. Thuộc tính `search` cho phép bạn giới hạn phạm vi hệ phân cấp [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được xét khi tìm bean.

Khi được đặt trên một method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html), kiểu đích mặc định là kiểu trả về của method, như ví dụ sau:

**Java**

```java
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public final class MyAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	SomeService someService() {
		return new SomeService();
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
class MyAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	fun someService(): SomeService {
		return SomeService()
	}

}
```

Trong ví dụ trên, bean `someService` sẽ được tạo nếu trong [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) chưa có bean nào kiểu `SomeService`.

> **TIP:** Bạn cần rất cẩn thận với thứ tự thêm các bean definition, vì các điều kiện này được đánh giá dựa trên những gì đã được xử lý tính đến thời điểm đó. Vì lý do này, chúng tôi khuyên chỉ dùng các annotation [`@ConditionalOnBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBean.html) và [`@ConditionalOnMissingBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html) trên các class auto-configuration (vì chúng được đảm bảo load sau khi mọi bean definition do người dùng định nghĩa đã được thêm vào).

> **NOTE:** [`@ConditionalOnBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBean.html) và [`@ConditionalOnMissingBean`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html) không ngăn các class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) được tạo ra. Điểm khác biệt duy nhất giữa việc dùng các điều kiện này ở cấp class và việc đánh dấu từng method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) bên trong bằng annotation là: cách thứ nhất ngăn việc đăng ký class [`@Configuration`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Configuration.html) thành một bean nếu điều kiện không khớp.

> **TIP:** Khi khai báo một method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html), hãy cung cấp càng nhiều thông tin kiểu càng tốt trong kiểu trả về của method. Ví dụ, nếu class cụ thể của bean implement một interface, thì kiểu trả về của method bean nên là class cụ thể chứ không phải interface. Việc cung cấp càng nhiều thông tin kiểu càng tốt trong các method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) đặc biệt quan trọng khi dùng điều kiện về bean, vì việc đánh giá chúng chỉ có thể dựa vào thông tin kiểu có trong chữ ký method.

### Điều kiện về property (Property Conditions)

Annotation [`@ConditionalOnProperty`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html) cho phép đưa cấu hình vào dựa trên một Spring Environment property. Dùng các thuộc tính `prefix` và `name` để chỉ định property cần kiểm tra. Mặc định, mọi property tồn tại và không bằng `false` đều khớp. Cũng có một annotation chuyên dụng [`@ConditionalOnBooleanProperty`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html) dành riêng cho các property kiểu boolean. Với cả hai annotation, bạn cũng có thể tạo các kiểm tra nâng cao hơn bằng các thuộc tính `havingValue` và `matchIfMissing`.

Nếu thuộc tính `name` có nhiều tên, tất cả các property đều phải vượt qua kiểm tra thì điều kiện mới khớp.

### Điều kiện về resource (Resource Conditions)

Annotation [`@ConditionalOnResource`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnResource.html) cho phép chỉ đưa cấu hình vào khi có một resource cụ thể. Resource có thể được chỉ định theo các quy ước thông thường của Spring, như ví dụ sau: `file:/home/user/test.dat`.

### Điều kiện về web application (Web Application Conditions)

Các annotation [`@ConditionalOnWebApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnWebApplication.html) và [`@ConditionalOnNotWebApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnNotWebApplication.html) cho phép đưa cấu hình vào tùy theo ứng dụng có phải là web application hay không. Một web application dựa trên servlet là bất kỳ ứng dụng nào dùng Spring [`WebApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/context/WebApplicationContext.html), định nghĩa scope `session`, hoặc có một [`ConfigurableWebEnvironment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/web/context/ConfigurableWebEnvironment.html). Một reactive web application là bất kỳ ứng dụng nào dùng [`ReactiveWebApplicationContext`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/context/reactive/ReactiveWebApplicationContext.html), hoặc có một [`ConfigurableReactiveWebEnvironment`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/web/context/reactive/ConfigurableReactiveWebEnvironment.html).

Các annotation [`@ConditionalOnWarDeployment`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnWarDeployment.html) và [`@ConditionalOnNotWarDeployment`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnNotWarDeployment.html) cho phép đưa cấu hình vào tùy theo ứng dụng có phải là một ứng dụng WAR truyền thống được deploy lên servlet container hay không. Điều kiện này sẽ không khớp với các ứng dụng chạy bằng web server nhúng.

### Điều kiện biểu thức SpEL (SpEL Expression Conditions)

Annotation [`@ConditionalOnExpression`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnExpression.html) cho phép đưa cấu hình vào dựa trên kết quả của một [biểu thức SpEL](https://docs.spring.io/spring-framework/reference/7.1/core/expressions.html).

> **NOTE:** Tham chiếu tới một bean trong biểu thức sẽ khiến bean đó được khởi tạo rất sớm trong quá trình refresh context. Do đó, bean sẽ không đủ điều kiện để được post-processing (chẳng hạn bind configuration properties) và trạng thái của nó có thể không đầy đủ.

## Test auto-configuration của bạn (Testing your Auto-configuration)

Một auto-configuration có thể bị ảnh hưởng bởi nhiều yếu tố: cấu hình của người dùng (định nghĩa `@Bean` và tùy chỉnh [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html)), việc đánh giá điều kiện (có một thư viện cụ thể hay không), và các yếu tố khác. Cụ thể, mỗi test nên tạo một [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) được định nghĩa rõ ràng, đại diện cho một tổ hợp các tùy chỉnh đó. [`ApplicationContextRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html) là một cách tuyệt vời để làm điều đó.

> **WARNING:** [`ApplicationContextRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html) không hoạt động khi chạy test trong native image.

[`ApplicationContextRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html) thường được định nghĩa là một field của class test để gom cấu hình cơ sở, dùng chung. Ví dụ sau đảm bảo `MyServiceAutoConfiguration` luôn được gọi:

**Java**

```java
	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(MyServiceAutoConfiguration.class));
```

**Kotlin**

```kotlin
	val contextRunner = ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(MyServiceAutoConfiguration::class.java))
```

> **TIP:** Nếu phải định nghĩa nhiều auto-configuration, không cần sắp thứ tự khai báo của chúng, vì chúng được gọi theo đúng thứ tự như khi chạy ứng dụng.

Mỗi test có thể dùng runner để biểu diễn một use case cụ thể. Ví dụ, mẫu dưới đây gọi một cấu hình của người dùng (`UserConfiguration`) và kiểm tra rằng auto-configuration lùi lại (back off) đúng cách. Việc gọi `run` cung cấp một callback context có thể dùng với AssertJ.

**Java**

```java
	@Test
	void defaultServiceBacksOff() {
		this.contextRunner.withUserConfiguration(UserConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(MyService.class);
			assertThat(context).getBean("myCustomService").isSameAs(context.getBean(MyService.class));
		});
	}

	@Configuration(proxyBeanMethods = false)
	static class UserConfiguration {

		@Bean
		MyService myCustomService() {
			return new MyService("mine");
		}

	}
```

**Kotlin**

```kotlin
	@Test
	fun defaultServiceBacksOff() {
		contextRunner.withUserConfiguration(UserConfiguration::class.java)
			.run { context: AssertableApplicationContext ->
				assertThat(context).hasSingleBean(MyService::class.java)
				assertThat(context).getBean("myCustomService")
					.isSameAs(context.getBean(MyService::class.java))
			}
	}

	@Configuration(proxyBeanMethods = false)
	internal class UserConfiguration {

		@Bean
		fun myCustomService(): MyService {
			return MyService("mine")
		}

	}
```

Cũng có thể dễ dàng tùy chỉnh [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html), như ví dụ sau:

**Java**

```java
	@Test
	void serviceNameCanBeConfigured() {
		this.contextRunner.withPropertyValues("user.name=test123").run((context) -> {
			assertThat(context).hasSingleBean(MyService.class);
			assertThat(context.getBean(MyService.class).getName()).isEqualTo("test123");
		});
	}
```

**Kotlin**

```kotlin
	@Test
	fun serviceNameCanBeConfigured() {
		contextRunner.withPropertyValues("user.name=test123").run { context: AssertableApplicationContext ->
			assertThat(context).hasSingleBean(MyService::class.java)
			assertThat(context.getBean(MyService::class.java).name).isEqualTo("test123")
		}
	}
```

Runner cũng có thể được dùng để hiển thị [`ConditionEvaluationReport`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/condition/ConditionEvaluationReport.html). Report có thể được in ở level `INFO` hoặc `DEBUG`. Ví dụ sau cho thấy cách dùng [`ConditionEvaluationReportLoggingListener`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/logging/ConditionEvaluationReportLoggingListener.html) để in report trong các test auto-configuration.

**Java**

```java
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.logging.ConditionEvaluationReportLoggingListener;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class MyConditionEvaluationReportingTests {

	@Test
	void autoConfigTest() {
		new ApplicationContextRunner()
			.withInitializer(ConditionEvaluationReportLoggingListener.forLogLevel(LogLevel.INFO))
			.run((context) -> {
				// Test something...
			});
	}

}
```

**Kotlin**

```kotlin
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.logging.ConditionEvaluationReportLoggingListener
import org.springframework.boot.logging.LogLevel
import org.springframework.boot.test.context.assertj.AssertableApplicationContext
import org.springframework.boot.test.context.runner.ApplicationContextRunner

class MyConditionEvaluationReportingTests {

	@Test
	fun autoConfigTest() {
		ApplicationContextRunner()
			.withInitializer(ConditionEvaluationReportLoggingListener.forLogLevel(LogLevel.INFO))
			.run { context: AssertableApplicationContext? ->
				// Test something...
			}
	}

}
```

### Giả lập web context (Simulating a Web Context)

Nếu bạn cần test một auto-configuration chỉ hoạt động trong servlet hoặc reactive web application context, hãy dùng lần lượt [`WebApplicationContextRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/runner/WebApplicationContextRunner.html) hoặc [`ReactiveWebApplicationContextRunner`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/runner/ReactiveWebApplicationContextRunner.html).

### Ghi đè classpath (Overriding the Classpath)

Cũng có thể test điều gì xảy ra khi một class và/hoặc package cụ thể không có mặt lúc chạy. Spring Boot đi kèm [`FilteredClassLoader`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/FilteredClassLoader.html), có thể dễ dàng dùng với runner. Trong ví dụ sau, ta khẳng định rằng nếu không có `MyService`, auto-configuration sẽ bị tắt đúng cách:

**Java**

```java
	@Test
	void serviceIsIgnoredIfLibraryIsNotPresent() {
		this.contextRunner.withClassLoader(new FilteredClassLoader(MyService.class))
			.run((context) -> assertThat(context).doesNotHaveBean("myService"));
	}
```

**Kotlin**

```kotlin
	@Test
	fun serviceIsIgnoredIfLibraryIsNotPresent() {
		contextRunner.withClassLoader(FilteredClassLoader(MyService::class.java))
			.run { context: AssertableApplicationContext? ->
				assertThat(context).doesNotHaveBean("myService")
			}
	}
```

## Tự tạo starter (Creating Your Own Starter)

Một Spring Boot starter điển hình chứa code để auto-configure và tùy chỉnh hạ tầng của một công nghệ nhất định, ta tạm gọi là "acme". Để dễ mở rộng, một số configuration key trong một namespace riêng có thể được expose ra environment. Cuối cùng, một dependency "starter" duy nhất được cung cấp để giúp người dùng bắt đầu dễ dàng nhất có thể.

Cụ thể, một starter tùy chỉnh có thể gồm:

- Module `acme-spring-boot` chứa code auto-configuration cho "acme" cũng như mọi API để dùng tính năng đó.
- Module `acme-spring-boot-starter` cung cấp dependency tới các starter khác mà "acme" cần, tới `acme-spring-boot`, và có thể thêm các dependency khác thường hữu ích. Nói ngắn gọn, thêm starter vào là phải có đủ mọi thứ cần thiết để bắt đầu dùng thư viện đó.

Việc tách thành hai module như vậy hoàn toàn không bắt buộc. Nếu "acme" có nhiều biến thể, tùy chọn hoặc tính năng không bắt buộc, thì tốt hơn nên tách riêng auto-configuration, vì bạn có thể thể hiện rõ rằng một số tính năng là tùy chọn. Bên cạnh đó, bạn có thể tạo một starter thể hiện quan điểm (opinion) của mình về các dependency tùy chọn đó. Đồng thời, người khác có thể chỉ dựa vào `acme-spring-boot` và tự tạo starter riêng với quan điểm khác.

Nếu auto-configuration tương đối đơn giản và không có tính năng tùy chọn, gộp hai module vào starter chắc chắn là một lựa chọn.

Nếu "acme" có một tập dependency cơ bản bắt buộc để hoạt động, nhưng bạn muốn thể hiện một quan điểm cụ thể hơn, thì có một starter riêng là một lựa chọn tốt.

Khi test các tính năng của "acme", bạn có thể cần các auto-configuration dành riêng cho test. Ví dụ, bạn có thể cung cấp một cách để thay thế các dependency bên ngoài bằng các phương án in-memory. Có thể tạo một starter riêng với scope test cho mục đích này, theo cùng các nguyên tắc.

### Đặt tên (Naming)

Bạn nên đảm bảo cung cấp một namespace phù hợp cho starter. Đừng bắt đầu tên module bằng `spring-boot`, kể cả khi bạn dùng một Maven `groupId` khác. Có thể trong tương lai chúng tôi sẽ hỗ trợ chính thức cho thứ mà bạn đang auto-configure.

Theo nguyên tắc chung, bạn nên đặt tên module gộp theo tên starter. Ví dụ, giả sử bạn đang tạo một starter cho "acme", và bạn đặt tên module auto-configure là `acme-spring-boot` và starter là `acme-spring-boot-starter`. Nếu bạn chỉ có một module gộp cả hai, hãy đặt tên nó là `acme-spring-boot-starter`.

Nếu "acme" còn có một starter với scope test, hãy đặt tên nó là `acme-spring-boot-starter-test`.

### Configuration key (Configuration keys)

Nếu starter của bạn cung cấp configuration key, hãy dùng một namespace riêng cho chúng. Đặc biệt, đừng đặt các key của bạn trong những namespace mà Spring Boot dùng (như `server`, `management`, `spring`, v.v.). Nếu bạn dùng cùng namespace, trong tương lai chúng tôi có thể sửa đổi các namespace này theo cách làm hỏng module của bạn. Theo nguyên tắc chung, hãy đặt tiền tố cho mọi key bằng một namespace mà bạn sở hữu (ví dụ `acme`).

Hãy đảm bảo các configuration key được tài liệu hóa bằng cách thêm Javadoc cho field của mỗi property, như ví dụ sau:

**Java**

```java
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("acme")
public class AcmeProperties {

	/**
	 * Whether to check the location of acme resources.
	 */
	private boolean checkLocation = true;

	/**
	 * Timeout for establishing a connection to the acme server.
	 */
	private Duration loginTimeout = Duration.ofSeconds(3);

	// getters/setters ...

	public boolean isCheckLocation() {
		return this.checkLocation;
	}

	public void setCheckLocation(boolean checkLocation) {
		this.checkLocation = checkLocation;
	}

	public Duration getLoginTimeout() {
		return this.loginTimeout;
	}

	public void setLoginTimeout(Duration loginTimeout) {
		this.loginTimeout = loginTimeout;
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("acme")
class AcmeProperties(

	/**
	 * Whether to check the location of acme resources.
	 */
	var isCheckLocation: Boolean = true,

	/**
	 * Timeout for establishing a connection to the acme server.
	 */
	var loginTimeout:Duration = Duration.ofSeconds(3))
```

*(Ghi chú người dịch: hai Javadoc lần lượt nghĩa là "Có kiểm tra vị trí của các resource acme hay không." và "Timeout khi thiết lập kết nối tới acme server.". Mình giữ nguyên tiếng Anh vì đây chính là ví dụ về cách viết mô tả.)*

> **NOTE:** Bạn chỉ nên dùng văn bản thuần (plain text) trong Javadoc của field [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html), vì chúng không được xử lý trước khi được thêm vào JSON.

Nếu bạn dùng [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) với record class thì mô tả của các record component nên được cung cấp qua tag Javadoc `@param` ở cấp class (vì record class không có instance field tường minh để đặt Javadoc cấp field thông thường).

Sau đây là một số quy tắc chúng tôi tuân theo nội bộ để đảm bảo các mô tả nhất quán:

- Đừng bắt đầu mô tả bằng "The" hoặc "A".
- Với kiểu `boolean`, hãy bắt đầu mô tả bằng "Whether" hoặc "Enable".
- Với các kiểu dạng collection, hãy bắt đầu mô tả bằng "Comma-separated list".
- Dùng [`Duration`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/Duration.html) thay vì `long` và mô tả đơn vị mặc định nếu nó khác mili giây, chẳng hạn "If a duration suffix is not specified, seconds will be used".
- Đừng ghi giá trị mặc định trong mô tả, trừ khi nó phải được xác định lúc chạy.

Hãy đảm bảo [kích hoạt việc sinh metadata](https://docs.spring.io/spring-boot/specification/configuration-metadata/annotation-processor.html) để IDE cũng hỗ trợ gợi ý cho các key của bạn. Bạn có thể muốn xem lại metadata được sinh ra (`META-INF/spring-configuration-metadata.json`) để đảm bảo các key được tài liệu hóa đúng. Dùng chính starter của bạn trong một IDE tương thích cũng là một ý hay để kiểm tra chất lượng của metadata.

### Module "autoconfigure" (The "autoconfigure" Module)

Module `autoconfigure` chứa mọi thứ cần thiết để bắt đầu với thư viện. Nó cũng có thể chứa các định nghĩa configuration key (chẳng hạn [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html)) và mọi callback interface có thể dùng để tùy chỉnh thêm cách khởi tạo các component.

> **TIP:** Bạn nên đánh dấu các dependency tới thư viện là optional, để có thể đưa module `autoconfigure` vào project của mình dễ dàng hơn. Nếu làm vậy, thư viện sẽ không được cung cấp sẵn và, theo mặc định, Spring Boot sẽ lùi lại (back off).

Spring Boot dùng một annotation processor để thu thập các điều kiện trên auto-configuration vào một file metadata (`META-INF/spring-autoconfigure-metadata.properties`). Nếu file đó có mặt, nó được dùng để lọc sớm các auto-configuration không khớp, giúp cải thiện thời gian khởi động.

Khi build bằng Maven, hãy cấu hình compiler plugin (3.12.0 trở lên) để thêm `spring-boot-autoconfigure-processor` vào annotation processor paths:

```xml
<project>
	<build>
		<plugins>
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-compiler-plugin</artifactId>
				<configuration>
					<annotationProcessorPaths>
						<path>
							<groupId>org.springframework.boot</groupId>
							<artifactId>spring-boot-autoconfigure-processor</artifactId>
						</path>
					</annotationProcessorPaths>
				</configuration>
			</plugin>
		</plugins>
	</build>
</project>
```

Với Gradle, dependency nên được khai báo trong configuration `annotationProcessor`, như ví dụ sau:

```gradle
dependencies {
	annotationProcessor "org.springframework.boot:spring-boot-autoconfigure-processor"
}
```

### Module starter (Starter Module)

Starter thực chất là một jar rỗng. Mục đích duy nhất của nó là cung cấp các dependency cần thiết để làm việc với thư viện. Bạn có thể coi nó như một quan điểm cụ thể về những gì cần có để bắt đầu.

Đừng đưa ra giả định về project mà starter của bạn được thêm vào. Nếu thư viện bạn đang auto-configure thường cần các starter khác, hãy đề cập tới chúng luôn. Việc cung cấp một tập dependency *mặc định* phù hợp có thể khó khăn nếu số lượng dependency tùy chọn lớn, vì bạn nên tránh đưa vào những dependency không cần thiết cho cách dùng thông thường của thư viện. Nói cách khác, bạn không nên đưa các dependency tùy chọn vào.

> **NOTE:** Dù thế nào, starter của bạn cũng phải tham chiếu tới core Spring Boot starter (`spring-boot-starter`) một cách trực tiếp hoặc gián tiếp (không cần thêm nó nếu starter của bạn dựa vào một starter khác). Nếu một project được tạo chỉ với starter tùy chỉnh của bạn, các tính năng cốt lõi của Spring Boot vẫn được đảm bảo nhờ có mặt core starter.
