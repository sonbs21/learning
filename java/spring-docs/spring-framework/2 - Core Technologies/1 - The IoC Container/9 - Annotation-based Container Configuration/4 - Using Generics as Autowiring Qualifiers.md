# Dùng Generics làm Qualifier cho Autowiring (Using Generics as Autowiring Qualifiers)

> Nguồn: [Using Generics as Autowiring Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/generics-as-qualifiers.html) (Spring Framework 7.1.0)

Ngoài annotation `@Qualifier`, bạn có thể dùng kiểu generic của Java như một hình thức định danh (qualification) ngầm. Ví dụ, giả sử bạn có cấu hình sau:

**Java**

```java
@Configuration
public class MyConfiguration {

	@Bean
	public StringStore stringStore() {
		return new StringStore();
	}

	@Bean
	public IntegerStore integerStore() {
		return new IntegerStore();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class MyConfiguration {

	@Bean
	fun stringStore() = StringStore()

	@Bean
	fun integerStore() = IntegerStore()
}
```

Giả sử các bean trên implement một interface generic (tức là `Store<String>` và `Store<Integer>`), bạn có thể `@Autowire` interface `Store` và kiểu generic sẽ được dùng làm qualifier, như ví dụ sau:

**Java**

```java
@Autowired
private Store<String> s1; // <String> qualifier, injects the stringStore bean

@Autowired
private Store<Integer> s2; // <Integer> qualifier, injects the integerStore bean
```

**Kotlin**

```kotlin
@Autowired
private lateinit var s1: Store<String> // <String> qualifier, injects the stringStore bean

@Autowired
private lateinit var s2: Store<Integer> // <Integer> qualifier, injects the integerStore bean
```

Qualifier generic cũng áp dụng khi autowire list, instance `Map` và mảng. Ví dụ sau autowire một `List` generic:

**Java**

```java
// Inject all Store beans as long as they have an <Integer> generic
// Store<String> beans will not appear in this list
@Autowired
private List<Store<Integer>> s;
```

**Kotlin**

```kotlin
// Inject all Store beans as long as they have an <Integer> generic
// Store<String> beans will not appear in this list
@Autowired
private lateinit var s: List<Store<Integer>>
```
