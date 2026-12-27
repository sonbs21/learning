# Đăng ký Bean bằng code (Programmatic Bean Registration)

> Nguồn: [Programmatic Bean Registration](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html) (Spring Framework 7.1.0)

Kể từ Spring Framework 7, việc đăng ký bean bằng code được hỗ trợ chính thức (first-class) thông qua interface [`BeanRegistrar`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html), có thể được implement để đăng ký bean bằng code một cách linh hoạt và hiệu quả.

Các implementation bean registrar đó thường được import bằng annotation `@Import` trên các class `@Configuration`.

**Java**

```java
@Configuration
@Import(MyBeanRegistrar.class)
class MyConfiguration {
}
```

**Kotlin**

```kotlin
@Configuration
@Import(MyBeanRegistrar::class)
class MyConfiguration {
}
```

> **Ghi chú (Note)**
>
> Bạn có thể tận dụng các annotation điều kiện ở cấp kiểu ([`@Conditional`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/annotation/Conditional.html), và cả các biến thể khác) để import có điều kiện các bean registrar liên quan.

Implementation bean registrar dùng các API [`BeanRegistry`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/BeanRegistry.html) và [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/env/Environment.html) để đăng ký bean bằng code một cách ngắn gọn và linh hoạt. Ví dụ, nó cho phép đăng ký tùy chỉnh thông qua biểu thức `if`, vòng lặp `for`, v.v.

**Java**

```java
class MyBeanRegistrar implements BeanRegistrar {

	@Override
	public void register(BeanRegistry registry, Environment env) {
		registry.registerBean("foo", Foo.class);
		registry.registerBean("bar", Bar.class, spec -> spec
				.prototype()
				.lazyInit()
				.description("Custom description")
				.supplier(context -> new Bar(context.bean(Foo.class))));
		if (env.matchesProfiles("baz")) {
			registry.registerBean(Baz.class, spec -> spec
					.supplier(context -> new Baz("Hello World!")));
		}
		registry.registerBean(MyRepository.class);
		registry.registerBean(RouterFunction.class, spec ->
				spec.supplier(context -> router(context.bean(MyRepository.class))));
	}

	RouterFunction<ServerResponse> router(MyRepository myRepository) {
		return RouterFunctions.route()
				// ...
				.build();
	}

}
```

**Kotlin**

```kotlin
class MyBeanRegistrar : BeanRegistrarDsl({
	registerBean<Foo>()
	registerBean(
		name = "bar",
		prototype = true,
		lazyInit = true,
		description = "Custom description") {
		Bar(bean<Foo>()) // Also possible with Bar(bean())
	}
	profile("baz") {
		registerBean { Baz("Hello World!") }
	}
	registerBean<MyRepository>()
	registerBean {
		myRouter(bean<MyRepository>()) // Also possible with myRouter(bean())
	}
})

fun myRouter(myRepository: MyRepository) = router {
	// ...
}
```

> **Ghi chú (Note)**
>
> Bean registrar được hỗ trợ với [Ahead of Time Optimizations](https://docs.spring.io/spring-framework/reference/core/aot.html), trên JVM hoặc với GraalVM native image, kể cả khi dùng instance supplier.
