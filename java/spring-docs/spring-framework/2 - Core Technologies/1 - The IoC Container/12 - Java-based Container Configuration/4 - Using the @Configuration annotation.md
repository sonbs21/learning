# Sử dụng annotation `@Configuration` (Using the `@Configuration` annotation)

> Nguồn: [Using the `@Configuration` annotation](https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html) (Spring Framework 7.1.0)

`@Configuration` là một annotation cấp class, cho biết một object là nguồn bean definition. Các class `@Configuration` khai báo bean thông qua các method gắn `@Bean`. Các lời gọi tới method `@Bean` trên class `@Configuration` cũng có thể được dùng để định nghĩa dependency giữa các bean. Xem [Basic Concepts: `@Bean` and `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html) để có phần giới thiệu chung.

<a id="beans-java-injecting-dependencies"></a>
## Tiêm Dependency giữa các Bean (Injecting Inter-bean Dependencies)

Khi các bean phụ thuộc lẫn nhau, việc thể hiện dependency đó đơn giản là cho một method bean gọi method khác, như ví dụ sau:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public BeanOne beanOne() {
		return new BeanOne(beanTwo());
	}

	@Bean
	public BeanTwo beanTwo() {
		return new BeanTwo();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun beanOne() = BeanOne(beanTwo())

	@Bean
	fun beanTwo() = BeanTwo()
}
```

Trong ví dụ trên, `beanOne` nhận một tham chiếu tới `beanTwo` thông qua constructor injection.

> **Ghi chú (Note)**
>
> Cách khai báo dependency giữa các bean này chỉ hoạt động khi method `@Bean` được khai báo trong một class `@Configuration`. Bạn không thể khai báo dependency giữa các bean bằng các class `@Component` thông thường.

<a id="beans-java-method-injection"></a>
## Lookup Method Injection

Như đã nói ở trên, [lookup method injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-method-injection.html) là một tính năng nâng cao mà bạn hiếm khi nên dùng. Nó hữu ích trong các trường hợp một bean scope singleton phụ thuộc vào một bean scope prototype. Dùng Java cho loại cấu hình này cung cấp một cách tự nhiên để hiện thực pattern này. Ví dụ sau cho thấy cách dùng lookup method injection:

**Java**

```java
public abstract class CommandManager {
	public Object process(Object commandState) {
		// grab a new instance of the appropriate Command interface
		Command command = createCommand();
		// set the state on the (hopefully brand new) Command instance
		command.setState(commandState);
		return command.execute();
	}

	// okay... but where is the implementation of this method?
	protected abstract Command createCommand();
}
```

**Kotlin**

```kotlin
abstract class CommandManager {
	fun process(commandState: Any): Any {
		// grab a new instance of the appropriate Command interface
		val command = createCommand()
		// set the state on the (hopefully brand new) Command instance
		command.setState(commandState)
		return command.execute()
	}

	// okay... but where is the implementation of this method?
	protected abstract fun createCommand(): Command
}
```

Bằng cấu hình Java, bạn có thể tạo một subclass của `CommandManager`, trong đó method abstract `createCommand()` được override sao cho nó tra cứu một object command (prototype) mới. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Bean
@Scope("prototype")
public AsyncCommand asyncCommand() {
	AsyncCommand command = new AsyncCommand();
	// inject dependencies here as required
	return command;
}

@Bean
public CommandManager commandManager() {
	// return new anonymous implementation of CommandManager with createCommand()
	// overridden to return a new prototype Command object
	return new CommandManager() {
		protected Command createCommand() {
			return asyncCommand();
		}
	};
}
```

**Kotlin**

```kotlin
@Bean
@Scope("prototype")
fun asyncCommand(): AsyncCommand {
	val command = AsyncCommand()
	// inject dependencies here as required
	return command
}

@Bean
fun commandManager(): CommandManager {
	// return new anonymous implementation of CommandManager with createCommand()
	// overridden to return a new prototype Command object
	return object : CommandManager() {
		override fun createCommand(): Command {
			return asyncCommand()
		}
	}
}
```

<a id="beans-java-further-information-java-config"></a>
## Thông tin thêm về cách cấu hình dựa trên Java hoạt động bên trong

Xét ví dụ sau, cho thấy một method gắn `@Bean` được gọi hai lần:

**Java**

```java
@Configuration
public class AppConfig {

	@Bean
	public ClientService clientService1() {
		ClientServiceImpl clientService = new ClientServiceImpl();
		clientService.setClientDao(clientDao());
		return clientService;
	}

	@Bean
	public ClientService clientService2() {
		ClientServiceImpl clientService = new ClientServiceImpl();
		clientService.setClientDao(clientDao());
		return clientService;
	}

	@Bean
	public ClientDao clientDao() {
		return new ClientDaoImpl();
	}
}
```

**Kotlin**

```kotlin
@Configuration
class AppConfig {

	@Bean
	fun clientService1(): ClientService {
		return ClientServiceImpl().apply {
			clientDao = clientDao()
		}
	}

	@Bean
	fun clientService2(): ClientService {
		return ClientServiceImpl().apply {
			clientDao = clientDao()
		}
	}

	@Bean
	fun clientDao(): ClientDao {
		return ClientDaoImpl()
	}
}
```

`clientDao()` được gọi một lần trong `clientService1()` và một lần trong `clientService2()`. Vì method này tạo một instance `ClientDaoImpl` mới và trả về nó, bạn thường sẽ nghĩ rằng có hai instance (mỗi service một instance). Điều đó chắc chắn sẽ gây vấn đề: trong Spring, các bean được khởi tạo mặc định có scope `singleton`. Đây chính là chỗ "phép màu" xuất hiện: mọi class `@Configuration` đều được tạo subclass lúc khởi động bằng `CGLIB`. Trong subclass, method con trước tiên kiểm tra container xem có bean (có scope) nào đã được cache hay chưa, trước khi gọi method cha và tạo instance mới.

> **Ghi chú (Note)**
>
> Hành vi có thể khác tùy theo scope của bean. Ở đây chúng ta đang nói về singleton.

> **Ghi chú (Note)**
>
> Không cần thêm CGLIB vào classpath, vì các class CGLIB đã được đóng gói lại trong package `org.springframework.cglib` và có sẵn trực tiếp trong JAR `spring-core`.

> **Mẹo (Tip)**
>
> Có một vài hạn chế do CGLIB thêm tính năng một cách động lúc khởi động. Đặc biệt, configuration class không được là final. Tuy nhiên, mọi constructor đều được phép trên configuration class, kể cả việc dùng `@Autowired` hoặc khai báo một constructor không mặc định duy nhất cho việc tiêm mặc định.
>
> Nếu bạn muốn tránh mọi hạn chế do CGLIB áp đặt, hãy cân nhắc khai báo các method `@Bean` trên các class không phải `@Configuration` (ví dụ, trên các class `@Component` thông thường) hoặc gắn `@Configuration(proxyBeanMethods = false)` cho configuration class. Khi đó các lời gọi chéo giữa các method `@Bean` sẽ không bị chặn, nên bạn phải hoàn toàn dựa vào dependency injection ở cấp constructor hoặc method.
