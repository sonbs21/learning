# Thực thi và lập lịch tác vụ (Task Execution and Scheduling)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/task-execution-and-scheduling.html>

Khi không có bean [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) nào trong context, Spring Boot sẽ auto-configure một [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html). Khi virtual thread được bật (dùng Java 21+ và đặt `spring.threads.virtual.enabled` thành `true`), đây sẽ là một [`SimpleAsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/SimpleAsyncTaskExecutor.html) dùng virtual thread. Ngược lại, nó sẽ là một [`ThreadPoolTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskExecutor.html) với các giá trị mặc định hợp lý.

[`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure sẽ được dùng cho các tích hợp sau, trừ khi bạn định nghĩa một bean [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh:

- Thực thi các tác vụ bất đồng bộ (asynchronous task) bằng [`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html), trừ khi có định nghĩa một bean kiểu [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html).
- Xử lý bất đồng bộ các giá trị trả về kiểu [`Callable`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Callable.html) từ các method controller trong Spring for GraphQL.
- Xử lý request bất đồng bộ trong Spring MVC.
- Hỗ trợ thực thi blocking trong Spring WebFlux.
- Dùng cho các message channel đầu vào (inbound) và đầu ra (outbound) trong Spring WebSocket.
- Bootstrap executor cho JPA, dựa trên bootstrap mode của các JPA repository.
- Bootstrap executor cho việc [khởi tạo nền (background initialization)](https://docs.spring.io/spring-framework/reference/7.1/core/beans/java/composing-configuration-classes.html#beans-java-startup-background) các bean trong `ApplicationContext`.

Mặc dù cách này hoạt động trong hầu hết các tình huống, Spring Boot vẫn cho phép bạn ghi đè [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure. Mặc định, khi một bean [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh được đăng ký, [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure sẽ lùi lại (back off), và [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh sẽ được dùng cho việc thực thi tác vụ thông thường (qua [`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html)).

Tuy nhiên, Spring MVC, Spring WebFlux và Spring GraphQL đều yêu cầu một bean tên là `applicationTaskExecutor`. Với Spring MVC và Spring WebFlux, bean này phải có kiểu [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html), còn Spring GraphQL thì không bắt buộc yêu cầu về kiểu này.

Spring WebSocket và JPA sẽ dùng [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) nếu có đúng một bean kiểu này, hoặc nếu có định nghĩa một bean tên `applicationTaskExecutor`.

Cuối cùng, bootstrap executor của `ApplicationContext` dùng bean tên `applicationTaskExecutor`, trừ khi có định nghĩa một bean tên `bootstrapExecutor`.

Đoạn code sau minh họa cách đăng ký một [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) tùy chỉnh để dùng với Spring MVC, Spring WebFlux, Spring GraphQL, Spring WebSocket, JPA và việc khởi tạo nền các bean.

**Java**

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration(proxyBeanMethods = false)
public class MyTaskExecutorConfiguration {

	@Bean("applicationTaskExecutor")
	SimpleAsyncTaskExecutor applicationTaskExecutor() {
		return new SimpleAsyncTaskExecutor("app-");
	}

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.SimpleAsyncTaskExecutor

@Configuration(proxyBeanMethods = false)
class MyTaskExecutorConfiguration {

	@Bean("applicationTaskExecutor")
	fun applicationTaskExecutor(): SimpleAsyncTaskExecutor {
		return SimpleAsyncTaskExecutor("app-")
	}

}
```

> **NOTE:** Bean `applicationTaskExecutor` cũng sẽ được dùng cho việc thực thi tác vụ thông thường nếu trong application context không có bean [`@Primary`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Primary.html), hoặc bean tên `taskExecutor` có kiểu [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) hay [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html).

> **WARNING:** Nếu không có cả `AsyncTaskExecutor` được auto-configure lẫn bean `applicationTaskExecutor`, ứng dụng sẽ mặc định dùng bean tên `taskExecutor` cho việc thực thi tác vụ thông thường ([`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html)), theo hành vi của Spring Framework. Tuy nhiên, bean này sẽ không được dùng cho Spring MVC, Spring WebFlux, Spring GraphQL. Dù vậy, nó có thể được dùng cho Spring WebSocket hoặc JPA nếu kiểu của bean là [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html).

Nếu ứng dụng của bạn cần nhiều bean `Executor` cho các tích hợp khác nhau, chẳng hạn một bean cho việc thực thi tác vụ thông thường với [`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html) và một bean khác cho Spring MVC, Spring WebFlux, Spring WebSocket và JPA, bạn có thể cấu hình chúng như sau.

**Java**

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration(proxyBeanMethods = false)
public class MyTaskExecutorConfiguration {

	@Bean("applicationTaskExecutor")
	SimpleAsyncTaskExecutor applicationTaskExecutor() {
		return new SimpleAsyncTaskExecutor("app-");
	}

	@Bean("taskExecutor")
	ThreadPoolTaskExecutor taskExecutor() {
		ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
		threadPoolTaskExecutor.setThreadNamePrefix("async-");
		return threadPoolTaskExecutor;
	}

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.SimpleAsyncTaskExecutor
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

@Configuration(proxyBeanMethods = false)
class MyTaskExecutorConfiguration {

	@Bean("applicationTaskExecutor")
	fun applicationTaskExecutor(): SimpleAsyncTaskExecutor {
		return SimpleAsyncTaskExecutor("app-")
	}

	@Bean("taskExecutor")
	fun taskExecutor(): ThreadPoolTaskExecutor {
		val threadPoolTaskExecutor = ThreadPoolTaskExecutor()
		threadPoolTaskExecutor.setThreadNamePrefix("async-")
		return threadPoolTaskExecutor
	}

}
```

> **TIP:** [`ThreadPoolTaskExecutorBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/ThreadPoolTaskExecutorBuilder.html) hoặc [`SimpleAsyncTaskExecutorBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/SimpleAsyncTaskExecutorBuilder.html) được auto-configure cho phép bạn dễ dàng tạo các instance kiểu [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) có hành vi giống như mặc định của auto-configuration.
>
> **Java**
>
> ```java
> import org.springframework.boot.task.SimpleAsyncTaskExecutorBuilder;
> import org.springframework.context.annotation.Bean;
> import org.springframework.context.annotation.Configuration;
> import org.springframework.core.task.SimpleAsyncTaskExecutor;
>
> @Configuration(proxyBeanMethods = false)
> public class MyTaskExecutorConfiguration {
>
> 	@Bean
> 	SimpleAsyncTaskExecutor taskExecutor(SimpleAsyncTaskExecutorBuilder builder) {
> 		return builder.build();
> 	}
>
> }
> ```
>
> **Kotlin**
>
> ```kotlin
> import org.springframework.boot.task.SimpleAsyncTaskExecutorBuilder
> import org.springframework.context.annotation.Bean
> import org.springframework.context.annotation.Configuration
> import org.springframework.core.task.SimpleAsyncTaskExecutor
>
> @Configuration(proxyBeanMethods = false)
> class MyTaskExecutorConfiguration {
>
> 	@Bean
> 	fun taskExecutor(builder: SimpleAsyncTaskExecutorBuilder): SimpleAsyncTaskExecutor {
> 		return builder.build()
> 	}
>
> }
> ```

Nếu dùng bean tên `taskExecutor` không phải là một lựa chọn, bạn có thể đánh dấu bean của mình là [`@Primary`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Primary.html), hoặc định nghĩa một bean [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html) để chỉ định `Executor` chịu trách nhiệm thực thi tác vụ thông thường với [`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html). Ví dụ sau minh họa cách làm điều này.

**Java**

```java
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;

@Configuration(proxyBeanMethods = false)
public class MyTaskExecutorConfiguration {

	@Bean
	AsyncConfigurer asyncConfigurer(ExecutorService executorService) {
		return new AsyncConfigurer() {

			@Override
			public Executor getAsyncExecutor() {
				return executorService;
			}

		};
	}

	@Bean
	ExecutorService executorService() {
		return Executors.newCachedThreadPool();
	}

}
```

**Kotlin**

```kotlin
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.AsyncConfigurer
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Configuration(proxyBeanMethods = false)
class MyTaskExecutorConfiguration {

	@Bean
	fun asyncConfigurer(executorService: ExecutorService): AsyncConfigurer {
		return object : AsyncConfigurer {
			override fun getAsyncExecutor(): Executor {
				return executorService
			}
		}
	}

	@Bean
	fun executorService(): ExecutorService {
		return Executors.newCachedThreadPool()
	}

}
```

Để đăng ký một [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh mà vẫn giữ [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure, bạn có thể tạo một bean [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh và đặt thuộc tính `defaultCandidate=false` trong annotation [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) của nó, như ví dụ sau:

**Java**

```java
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MyTaskExecutorConfiguration {

	@Bean(defaultCandidate = false)
	@Qualifier("scheduledExecutorService")
	ScheduledExecutorService scheduledExecutorService() {
		return Executors.newSingleThreadScheduledExecutor();
	}

}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService

@Configuration(proxyBeanMethods = false)
class MyTaskExecutorConfiguration {

	@Bean(defaultCandidate = false)
	@Qualifier("scheduledExecutorService")
	fun scheduledExecutorService(): ScheduledExecutorService {
		return Executors.newSingleThreadScheduledExecutor()
	}

}
```

Trong trường hợp đó, bạn sẽ có thể autowire [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh của mình vào các component khác mà vẫn giữ được [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure. Tuy nhiên, nhớ dùng annotation [`@Qualifier`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Qualifier.html) cùng với [`@Autowired`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Autowired.html).

Nếu cách này không khả thi với bạn, bạn có thể yêu cầu Spring Boot vẫn auto-configure một [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) bằng mọi giá, như sau:

**Properties**

```properties
spring.task.execution.mode=force
```

**YAML**

```yaml
spring:
  task:
    execution:
      mode: force
```

[`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) được auto-configure sẽ được tự động dùng cho mọi tích hợp, kể cả khi có một bean [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh được đăng ký, bao gồm cả những bean được đánh dấu [`@Primary`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Primary.html). Các tích hợp này gồm:

- Thực thi tác vụ bất đồng bộ ([`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html)), trừ khi có một bean [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html).
- Việc xử lý bất đồng bộ các giá trị trả về kiểu [`Callable`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Callable.html) từ các method controller của Spring for GraphQL.
- Việc xử lý request bất đồng bộ của Spring MVC.
- Hỗ trợ thực thi blocking của Spring WebFlux.
- Dùng cho các message channel đầu vào và đầu ra trong Spring WebSocket.
- Bootstrap executor cho JPA, dựa trên bootstrap mode của các JPA repository.
- Bootstrap executor cho việc [khởi tạo nền](https://docs.spring.io/spring-framework/reference/7.1/core/beans/java/composing-configuration-classes.html#beans-java-startup-background) các bean trong `ApplicationContext`, trừ khi có định nghĩa một bean tên `bootstrapExecutor`.

> **TIP:** Tùy vào cách bố trí bạn hướng tới, bạn có thể đặt `spring.task.execution.mode` thành `force` để auto-configure một `applicationTaskExecutor`, đổi [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) của bạn thành một [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html), hoặc định nghĩa cả một [`AsyncTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/task/AsyncTaskExecutor.html) lẫn một [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html) bọc (wrap) [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html) tùy chỉnh của bạn.

> **WARNING:** Khi chế độ `force` được bật, `applicationTaskExecutor` cũng sẽ được cấu hình cho việc thực thi tác vụ thông thường với [`@EnableAsync`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableAsync.html), kể cả khi có một bean [`@Primary`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Primary.html) hoặc một bean tên `taskExecutor` kiểu [`Executor`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Executor.html). Cách duy nhất để ghi đè `Executor` cho các tác vụ thông thường là đăng ký một bean [`AsyncConfigurer`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/AsyncConfigurer.html).

Khi một [`ThreadPoolTaskExecutor`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskExecutor.html) được auto-configure, thread pool dùng 8 core thread, có thể tăng và giảm theo tải. Các thiết lập mặc định này có thể được tinh chỉnh bằng namespace `spring.task.execution`, như ví dụ sau:

**Properties**

```properties
spring.task.execution.pool.max-size=16
spring.task.execution.pool.queue-capacity=100
spring.task.execution.pool.keep-alive=10s
```

**YAML**

```yaml
spring:
  task:
    execution:
      pool:
        max-size: 16
        queue-capacity: 100
        keep-alive: "10s"
```

Cấu hình này thay đổi thread pool để dùng một hàng đợi có giới hạn (bounded queue), nhờ đó khi hàng đợi đầy (100 tác vụ), thread pool sẽ tăng lên tối đa 16 thread. Việc thu nhỏ pool diễn ra mạnh tay hơn, vì các thread được thu hồi khi chúng rảnh trong 10 giây (thay vì 60 giây như mặc định).

Một scheduler cũng có thể được auto-configure nếu cần gắn với việc thực thi các tác vụ được lập lịch (ví dụ dùng [`@EnableScheduling`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/annotation/EnableScheduling.html)).

Nếu virtual thread được bật (dùng Java 21+ và đặt `spring.threads.virtual.enabled` thành `true`), đây sẽ là một [`SimpleAsyncTaskScheduler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/SimpleAsyncTaskScheduler.html) dùng virtual thread. [`SimpleAsyncTaskScheduler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/SimpleAsyncTaskScheduler.html) này sẽ bỏ qua mọi property liên quan đến pool.

Nếu virtual thread không được bật, nó sẽ là một [`ThreadPoolTaskScheduler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskScheduler.html) với các giá trị mặc định hợp lý. [`ThreadPoolTaskScheduler`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskScheduler.html) mặc định dùng một thread, và các thiết lập của nó có thể được tinh chỉnh bằng namespace `spring.task.scheduling`, như ví dụ sau:

**Properties**

```properties
spring.task.scheduling.thread-name-prefix=scheduling-
spring.task.scheduling.pool.size=2
```

**YAML**

```yaml
spring:
  task:
    scheduling:
      thread-name-prefix: "scheduling-"
      pool:
        size: 2
```

Một bean [`ThreadPoolTaskExecutorBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/ThreadPoolTaskExecutorBuilder.html), một bean [`SimpleAsyncTaskExecutorBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/SimpleAsyncTaskExecutorBuilder.html), một bean [`ThreadPoolTaskSchedulerBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/ThreadPoolTaskSchedulerBuilder.html) và một bean [`SimpleAsyncTaskSchedulerBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/SimpleAsyncTaskSchedulerBuilder.html) có sẵn trong context, phòng khi cần tạo một executor hoặc scheduler tùy chỉnh. Các bean [`SimpleAsyncTaskExecutorBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/SimpleAsyncTaskExecutorBuilder.html) và [`SimpleAsyncTaskSchedulerBuilder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/task/SimpleAsyncTaskSchedulerBuilder.html) được auto-configure để dùng virtual thread nếu virtual thread được bật (dùng Java 21+ và đặt `spring.threads.virtual.enabled` thành `true`).
