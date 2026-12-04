# Spring for GraphQL

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/spring-graphql.html>

Nếu bạn muốn xây dựng ứng dụng GraphQL, bạn có thể tận dụng auto-configuration của Spring Boot cho [Spring for GraphQL](https://spring.io/projects/spring-graphql). Dự án Spring for GraphQL dựa trên [GraphQL Java](https://github.com/graphql-java/graphql-java). Tối thiểu bạn cần starter `spring-boot-starter-graphql`. Vì GraphQL không phụ thuộc vào giao thức truyền tải (transport-agnostic), bạn cũng cần có thêm một hoặc nhiều starter khác trong ứng dụng để expose GraphQL API qua web:

| Starter | Transport | Implementation |
|---|---|---|
| `spring-boot-starter-web` | HTTP | Spring MVC |
| `spring-boot-starter-websocket` | WebSocket | WebSocket cho ứng dụng Servlet |
| `spring-boot-starter-webflux` | HTTP, WebSocket | Spring WebFlux |
| `spring-boot-starter-rsocket` | TCP, WebSocket | Spring WebFlux trên Reactor Netty |

## GraphQL schema (GraphQL Schema)

Một ứng dụng Spring GraphQL cần có một schema được định nghĩa lúc khởi động. Mặc định, bạn có thể viết các file schema ".graphqls" hoặc ".gqls" dưới `src/main/resources/graphql/**` và Spring Boot sẽ tự động nhận chúng. Bạn có thể tùy chỉnh vị trí bằng `spring.graphql.schema.locations` và phần mở rộng file bằng `spring.graphql.schema.file-extensions`.

> **NOTE:** Nếu bạn muốn Spring Boot phát hiện các file schema ở vị trí đó trong mọi module và dependency của ứng dụng, bạn có thể đặt `spring.graphql.schema.locations` thành `"classpath*:graphql/**/"` (chú ý tiền tố `classpath*:`).

Trong các mục sau, ta sẽ xét schema GraphQL mẫu này, định nghĩa hai type và hai query:

```json
type Query {
    greeting(name: String! = "Spring"): String!
    project(slug: ID!): Project
}

""" A Project in the Spring portfolio """
type Project {
    """ Unique string id used in URLs """
    slug: ID!
    """ Project name """
    name: String!
    """ URL of the git repository """
    repositoryUrl: String!
    """ Current support status """
    status: ProjectStatus!
}

enum ProjectStatus {
    """ Actively supported by the Spring team """
    ACTIVE
    """ Supported by the community """
    COMMUNITY
    """ Prototype, not officially supported yet  """
    INCUBATING
    """ Project being retired, in maintenance mode """
    ATTIC
    """ End-Of-Lifed """
    EOL
}
```

*(Ghi chú người dịch: các chú thích trong schema lần lượt là: "Một Project trong danh mục Spring", "Chuỗi id duy nhất dùng trong URL", "Tên project", "URL của git repository", "Trạng thái hỗ trợ hiện tại"; và các trạng thái: "Được team Spring hỗ trợ tích cực", "Được cộng đồng hỗ trợ", "Bản thử nghiệm, chưa được hỗ trợ chính thức", "Project sắp ngừng, ở chế độ bảo trì", "Đã hết vòng đời". Bản gốc đánh nhãn code block là `json` dù nội dung là GraphQL SDL; mình giữ nguyên.)*

> **NOTE:** Mặc định, [field introspection](https://spec.graphql.org/draft/#sec-Introspection) được cho phép trên schema, vì nó cần thiết cho các công cụ như GraphiQL. Nếu bạn không muốn lộ thông tin về schema, bạn có thể tắt introspection bằng cách đặt `spring.graphql.schema.introspection.enabled` thành `false`.

## GraphQL RuntimeWiring

[`RuntimeWiring.Builder`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/schema/idl/RuntimeWiring.Builder.html) của GraphQL Java có thể dùng để đăng ký các scalar type tùy chỉnh, directive, type resolver, [`DataFetcher`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/schema/DataFetcher.html), và nhiều thứ khác. Bạn có thể khai báo các bean [`RuntimeWiringConfigurer`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/execution/RuntimeWiringConfigurer.html) trong cấu hình Spring để truy cập [`RuntimeWiring.Builder`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/schema/idl/RuntimeWiring.Builder.html). Spring Boot phát hiện các bean đó và thêm chúng vào [GraphQlSource builder](https://docs.spring.io/spring-graphql/reference/2.1/request-execution.html#execution.graphqlsource).

Tuy nhiên, thông thường ứng dụng sẽ không implement [`DataFetcher`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/schema/DataFetcher.html) trực tiếp mà sẽ tạo [các controller dùng annotation](https://docs.spring.io/spring-graphql/reference/2.1/controllers.html). Spring Boot sẽ tự động phát hiện các class [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html) có các handler method được đánh dấu annotation, và đăng ký chúng làm `DataFetcher`. Đây là một implementation mẫu cho query greeting bằng một class [`@Controller`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Controller.html):

**Java**

```java
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class GreetingController {

	@QueryMapping
	public String greeting(@Argument String name) {
		return "Hello, " + name + "!";
	}

}
```

**Kotlin**

```kotlin
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class GreetingController {

	@QueryMapping
	fun greeting(@Argument name: String): String {
		return "Hello, $name!"
	}

}
```

## Hỗ trợ repository Querydsl và QueryByExample (Querydsl and QueryByExample Repositories Support)

Spring Data hỗ trợ cả repository Querydsl và QueryByExample. Spring GraphQL có thể [cấu hình repository Querydsl và QueryByExample làm `DataFetcher`](https://docs.spring.io/spring-graphql/reference/2.1/data.html).

Các Spring Data repository được đánh dấu [`@GraphQlRepository`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/data/GraphQlRepository.html) và extend một trong các interface:

- [`QuerydslPredicateExecutor`](https://docs.spring.io/spring-data/commons/reference/4.2.0/api/java/org/springframework/data/querydsl/QuerydslPredicateExecutor.html)
- [`ReactiveQuerydslPredicateExecutor`](https://docs.spring.io/spring-data/commons/reference/4.2.0/api/java/org/springframework/data/querydsl/ReactiveQuerydslPredicateExecutor.html)
- [`QueryByExampleExecutor`](https://docs.spring.io/spring-data/commons/reference/4.2.0/api/java/org/springframework/data/repository/query/QueryByExampleExecutor.html)
- [`ReactiveQueryByExampleExecutor`](https://docs.spring.io/spring-data/commons/reference/4.2.0/api/java/org/springframework/data/repository/query/ReactiveQueryByExampleExecutor.html)

sẽ được Spring Boot phát hiện và coi là ứng viên làm [`DataFetcher`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/schema/DataFetcher.html) cho các query cấp cao nhất (top-level) tương ứng.

## Transport (Transports)

### HTTP và WebSocket (HTTP and WebSocket)

Mặc định, GraphQL HTTP endpoint nằm ở HTTP POST `/graphql`. Nó cũng hỗ trợ media type `"text/event-stream"` qua Server Sent Events, chỉ dành cho subscription. Đường dẫn có thể tùy chỉnh bằng `spring.graphql.http.path`.

Mặc định, HTTP transport chỉ cho phép request HTTP POST, nhưng có thể cấu hình bằng `spring.graphql.http.methods` và `spring.graphql.http.sse.methods`; xem [mục transport trong tài liệu Spring GraphQL](https://docs.spring.io/spring-graphql/reference/2.1/transports.html) để biết thêm. Các request HTTP OPTIONS tới GraphQL endpoint được trả lời bằng header `"Allow"` liệt kê các HTTP method đã cấu hình, để các client như GraphiQL có thể phát hiện chúng.

> **TIP:** HTTP endpoint cho cả Spring MVC và Spring WebFlux được cung cấp bởi một bean `RouterFunction` có [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html) là `0`. Nếu bạn tự định nghĩa các bean `RouterFunction`, bạn có thể muốn thêm annotation [`@Order`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/annotation/Order.html) phù hợp để đảm bảo chúng được sắp xếp đúng.

GraphQL WebSocket endpoint mặc định bị tắt. Để bật nó:

- Với ứng dụng Servlet, thêm starter WebSocket `spring-boot-starter-websocket`
- Với ứng dụng WebFlux, không cần thêm dependency nào
- Với cả hai, phải đặt application property `spring.graphql.websocket.path`

Spring GraphQL cung cấp mô hình [Web Interception](https://docs.spring.io/spring-graphql/reference/2.1/transports.html#server.interception). Mô hình này khá hữu ích để lấy thông tin từ một HTTP request header và đặt nó vào GraphQL context, hoặc lấy thông tin từ chính context đó và ghi vào response header. Với Spring Boot, bạn có thể khai báo một bean [`WebGraphQlInterceptor`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/server/WebGraphQlInterceptor.html) để nó được đăng ký với web transport.

[Spring MVC](https://docs.spring.io/spring-framework/reference/7.1/web/webmvc-cors.html) và [Spring WebFlux](https://docs.spring.io/spring-framework/reference/7.1/web/webflux-cors.html) hỗ trợ request CORS (Cross-Origin Resource Sharing). CORS là một phần quan trọng trong cấu hình web cho các ứng dụng GraphQL được truy cập từ trình duyệt bằng các domain khác nhau.

Spring Boot hỗ trợ nhiều configuration property dưới namespace `spring.graphql.cors.*`; đây là một mẫu cấu hình ngắn:

**Properties**

```properties
spring.graphql.cors.allowed-origins=https://example.org
spring.graphql.cors.allowed-methods=GET,POST
spring.graphql.cors.max-age=1800s
```

**YAML**

```yaml
spring:
  graphql:
    cors:
      allowed-origins: "https://example.org"
      allowed-methods: GET,POST
      max-age: 1800s
```

### RSocket

RSocket cũng được hỗ trợ làm transport, bên trên WebSocket hoặc TCP. Sau khi [RSocket server được cấu hình](https://docs.spring.io/spring-boot/reference/messaging/rsocket.html#messaging.rsocket.server-auto-configuration), ta có thể cấu hình GraphQL handler trên một route cụ thể bằng `spring.graphql.rsocket.mapping`. Ví dụ, cấu hình mapping đó là `"graphql"` nghĩa là ta có thể dùng nó làm route khi gửi request bằng [`RSocketGraphQlClient`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/client/RSocketGraphQlClient.html).

Spring Boot auto-configure một bean `RSocketGraphQlClient.Builder<?>` mà bạn có thể inject vào các component của mình:

**Java**

```java
@Component
public class RSocketGraphQlClientExample {

	private final RSocketGraphQlClient graphQlClient;

	public RSocketGraphQlClientExample(RSocketGraphQlClient.Builder<?> builder) {
		this.graphQlClient = builder.tcp("example.spring.io", 8181).route("graphql").build();
	}
```

**Kotlin**

```kotlin
@Component
class RSocketGraphQlClientExample(private val builder: RSocketGraphQlClient.Builder<*>) {
```

Và sau đó gửi một request: include-code::RSocketGraphQlClientExample[tag=request]

*(Ghi chú người dịch: trên trang gốc, hai đoạn code này bị cắt dở và dòng `include-code::RSocketGraphQlClientExample[tag=request]` là một directive của hệ thống build tài liệu chưa được render ra code. Đây là lỗi của trang gốc; mình giữ nguyên như vậy.)*

## Xử lý exception (Exception Handling)

Spring GraphQL cho phép ứng dụng đăng ký một hoặc nhiều component Spring [`DataFetcherExceptionResolver`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/execution/DataFetcherExceptionResolver.html), được gọi tuần tự. Exception phải được resolve thành một danh sách các object [`GraphQLError`](https://javadoc.io/doc/com.graphql-java/graphql-java/26.1/graphql/GraphQLError.html); xem [tài liệu xử lý exception của Spring GraphQL](https://docs.spring.io/spring-graphql/reference/2.1/controllers.html#controllers.exception-handler). Spring Boot sẽ tự động phát hiện các bean [`DataFetcherExceptionResolver`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/execution/DataFetcherExceptionResolver.html) và đăng ký chúng với [`GraphQlSource.Builder`](https://docs.spring.io/spring-graphql/docs/2.1.x/api/org/springframework/graphql/execution/GraphQlSource.Builder.html).

## GraphiQL và schema printer (GraphiQL and Schema Printer)

Spring GraphQL cung cấp hạ tầng để hỗ trợ lập trình viên khi sử dụng hoặc phát triển một GraphQL API.

Spring GraphQL đi kèm một trang [GraphiQL](https://github.com/graphql/graphiql) mặc định, được expose tại `"/graphiql"` theo mặc định. Trang này mặc định bị tắt và có thể bật bằng property `spring.graphql.graphiql.enabled`. Nhiều ứng dụng expose trang này sẽ thích tự build một bản tùy chỉnh hơn. Một implementation mặc định rất hữu ích trong quá trình phát triển, đó là lý do nó được tự động expose cùng [`spring-boot-devtools`](https://docs.spring.io/spring-boot/reference/using/devtools.html) khi phát triển.

Bạn cũng có thể chọn expose GraphQL schema ở dạng văn bản tại `/graphql/schema` khi bật property `spring.graphql.schema.printer.enabled`.
