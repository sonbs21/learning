# Spring Bean và Dependency Injection (Spring Beans and Dependency Injection)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html>

Bạn được tự do dùng bất kỳ kỹ thuật chuẩn nào của Spring Framework để định nghĩa các bean và các dependency được inject (tiêm) vào chúng. Chúng tôi thường khuyến nghị dùng constructor injection (inject qua constructor) để nối (wire) các dependency và dùng [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html) để tìm các bean.

Nếu bạn tổ chức code như gợi ý ở trên (đặt class ứng dụng trong một package ở mức cao nhất), bạn có thể thêm [`@ComponentScan`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/ComponentScan.html) mà không cần tham số nào, hoặc dùng annotation [`@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html) vốn đã ngầm bao gồm nó. Tất cả các component của ứng dụng ([`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html), [`@Service`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Service.html), [`@Repository`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Repository.html), [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html) và các loại khác) sẽ được tự động đăng ký thành Spring Bean.

Ví dụ sau cho thấy một bean [`@Service`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Service.html) dùng constructor injection để lấy bean `RiskAssessor` mà nó cần:

**Java**

```java
import org.springframework.stereotype.Service;

@Service
public class MyAccountService implements AccountService {

	private final RiskAssessor riskAssessor;

	public MyAccountService(RiskAssessor riskAssessor) {
		this.riskAssessor = riskAssessor;
	}

	// ...

}
```

**Kotlin**

```kotlin
import org.springframework.stereotype.Service

@Service
class MyAccountService(private val riskAssessor: RiskAssessor) : AccountService
```

Nếu một bean có nhiều hơn một constructor, bạn sẽ cần đánh dấu constructor mà bạn muốn Spring dùng bằng [`@Autowired`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/annotation/Autowired.html):

**Java**

```java
import java.io.PrintStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyAccountService implements AccountService {

	private final RiskAssessor riskAssessor;

	private final PrintStream out;

	@Autowired
	public MyAccountService(RiskAssessor riskAssessor) {
		this.riskAssessor = riskAssessor;
		this.out = System.out;
	}

	public MyAccountService(RiskAssessor riskAssessor, PrintStream out) {
		this.riskAssessor = riskAssessor;
		this.out = out;
	}

	// ...

}
```

**Kotlin**

```kotlin
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.io.PrintStream

@Service
class MyAccountService : AccountService {

	private val riskAssessor: RiskAssessor

	private val out: PrintStream

	@Autowired
	constructor(riskAssessor: RiskAssessor) {
		this.riskAssessor = riskAssessor
		out = System.out
	}

	constructor(riskAssessor: RiskAssessor, out: PrintStream) {
		this.riskAssessor = riskAssessor
		this.out = out
	}

	// ...

}
```

> Hãy để ý cách dùng constructor injection cho phép field `riskAssessor` được đánh dấu là `final`, cho thấy rằng nó không thể bị thay đổi về sau.
