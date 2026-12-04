# Dịch vụ lúc phát triển (Development-time Services)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/dev-services.html>

Development-time service (dịch vụ lúc phát triển) cung cấp các dependency bên ngoài cần thiết để chạy ứng dụng trong lúc phát triển. Chúng chỉ nên được dùng trong lúc phát triển và bị tắt khi ứng dụng được deploy.

Spring Boot hỗ trợ hai development-time service là Docker Compose và Testcontainers. Các mục tiếp theo sẽ trình bày chi tiết hơn về chúng.

## Hỗ trợ Docker Compose (Docker Compose Support)

Docker Compose là một công nghệ phổ biến, có thể dùng để định nghĩa và quản lý nhiều container cho các service mà ứng dụng của bạn cần. Thường thì một file `compose.yml` được tạo cạnh ứng dụng để định nghĩa và cấu hình các service container.

Quy trình làm việc thông thường với Docker Compose là chạy `docker compose up`, làm việc với ứng dụng trong khi nó kết nối tới các service đã khởi động, rồi chạy `docker compose down` khi xong việc.

Có thể thêm module `spring-boot-docker-compose` vào project để hỗ trợ làm việc với container bằng Docker Compose. Hãy thêm dependency của module này vào build, như trong các đoạn sau cho Maven và Gradle:

**Maven**

```xml
<dependencies>
	<dependency>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-docker-compose</artifactId>
		<optional>true</optional>
	</dependency>
</dependencies>
```

**Gradle**

```gradle
dependencies {
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")
}
```

Khi module này được thêm làm dependency, Spring Boot sẽ làm những việc sau:

- Tìm `compose.yml` và các tên file compose phổ biến khác trong thư mục làm việc
- Gọi `docker compose up` với `compose.yml` tìm được
- Tạo các bean service connection cho mỗi container được hỗ trợ
- Gọi `docker compose stop` khi ứng dụng tắt

Nếu các service Docker Compose đã chạy sẵn khi khởi động ứng dụng, Spring Boot sẽ chỉ tạo các bean service connection cho mỗi container được hỗ trợ. Nó sẽ không gọi lại `docker compose up` và cũng không gọi `docker compose stop` khi ứng dụng tắt.

> **TIP:** Mặc định, các archive được repackage không chứa phần hỗ trợ Docker Compose của Spring Boot. Nếu bạn muốn dùng tính năng này, bạn cần đưa nó vào. Khi dùng Maven plugin, hãy đặt property `excludeDockerCompose` thành `false`. Khi dùng Gradle plugin, hãy [cấu hình classpath của task để bao gồm configuration `developmentOnly`](https://docs.spring.io/spring-boot/gradle-plugin/packaging.html#packaging-executable.configuring.including-development-only-dependencies).

### Điều kiện cần (Prerequisites)

Bạn cần có các ứng dụng CLI `docker` và `docker compose` (hoặc `docker-compose`) trên path. Phiên bản Docker Compose tối thiểu được hỗ trợ là 2.2.0.

### Service connection (Service Connections)

Service connection là một kết nối tới bất kỳ service từ xa (remote service) nào. Auto-configuration của Spring Boot có thể dùng thông tin chi tiết của một service connection để thiết lập kết nối tới service từ xa. Khi đó, thông tin kết nối này được ưu tiên hơn mọi configuration property liên quan đến kết nối.

Khi dùng phần hỗ trợ Docker Compose của Spring Boot, service connection được thiết lập tới port được container ánh xạ ra.

> **NOTE:** Docker compose thường được dùng theo cách mà các port bên trong container được ánh xạ tới các port tạm thời (ephemeral port) trên máy của bạn. Ví dụ, một Postgres server có thể chạy bên trong container trên port 5432 nhưng được ánh xạ tới một port hoàn toàn khác ở local. Service connection sẽ luôn phát hiện và dùng port đã được ánh xạ ở local.

Service connection được thiết lập dựa trên tên image của container. Các service connection sau hiện đang được hỗ trợ:

| Connection Details | Khớp với |
|---|---|
| [`ActiveMQConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/activemq/autoconfigure/ActiveMQConnectionDetails.html) | Container tên "symptoma/activemq", "apache/activemq-classic" hoặc "apache/activemq" |
| [`AmqpConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/amqp/autoconfigure/AmqpConnectionDetails.html) | Container tên "rabbitmq" hoặc "apache/activemq-classic" hoặc "apache/activemq-artemis" |
| [`ArtemisConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/artemis/autoconfigure/ArtemisConnectionDetails.html) | Container tên "apache/activemq-artemis" hoặc "apache/artemis" |
| [`CassandraConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/cassandra/autoconfigure/CassandraConnectionDetails.html) | Container tên "cassandra" |
| [`ElasticsearchConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/elasticsearch/autoconfigure/ElasticsearchConnectionDetails.html) | Container tên "elasticsearch" hoặc "elasticsearch/elasticsearch" |
| [`HazelcastConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/hazelcast/autoconfigure/HazelcastConnectionDetails.html) | Container tên "hazelcast/hazelcast". |
| [`JdbcConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jdbc/autoconfigure/JdbcConnectionDetails.html) | Container tên "clickhouse/clickhouse-server", "gvenzl/oracle-free", "gvenzl/oracle-xe", "mariadb", "mssql/server", "mysql" hoặc "postgres" |
| [`LdapConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ldap/autoconfigure/LdapConnectionDetails.html) | Container tên "osixia/openldap", "lldap/lldap" |
| [`MongoConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/mongodb/autoconfigure/MongoConnectionDetails.html) | Container tên "mongo" |
| [`Neo4jConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/neo4j/autoconfigure/Neo4jConnectionDetails.html) | Container tên "neo4j" |
| [`OtlpLoggingConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/opentelemetry/autoconfigure/logging/otlp/OtlpLoggingConnectionDetails.html) | Container tên "otel/opentelemetry-collector-contrib", "grafana/otel-lgtm" |
| [`OtlpMetricsConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/micrometer/metrics/autoconfigure/export/otlp/OtlpMetricsConnectionDetails.html) | Container tên "otel/opentelemetry-collector-contrib", "grafana/otel-lgtm" |
| [`OtlpTracingConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/micrometer/tracing/opentelemetry/autoconfigure/otlp/OtlpTracingConnectionDetails.html) | Container tên "otel/opentelemetry-collector-contrib", "grafana/otel-lgtm" |
| [`PulsarConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/pulsar/autoconfigure/PulsarConnectionDetails.html) | Container tên "apachepulsar/pulsar" |
| [`R2dbcConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/r2dbc/autoconfigure/R2dbcConnectionDetails.html) | Container tên "clickhouse/clickhouse-server", "gvenzl/oracle-free", "gvenzl/oracle-xe", "mariadb", "mssql/server", "mysql" hoặc "postgres" |
| [`RabbitConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/rabbitmq/autoconfigure/RabbitConnectionDetails.html) | Container tên "rabbitmq" có ánh xạ container port 5672 |
| [`RabbitStreamConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/rabbitmq/autoconfigure/RabbitStreamConnectionDetails.html) | Container tên "rabbitmq" có ánh xạ container port 5552, hoặc port 5551 khi SSL được cấu hình |
| [`DataRedisConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/data/redis/autoconfigure/DataRedisConnectionDetails.html) | Container tên "redis", "redis/redis-stack" hoặc "redis/redis-stack-server" |
| [`ZipkinConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/zipkin/autoconfigure/ZipkinConnectionDetails.html) | Container tên "openzipkin/zipkin". |

### Hỗ trợ SSL (SSL support)

Một số image được bật sẵn SSL, hoặc có thể bạn muốn bật SSL cho container để giống với thiết lập production. Spring Boot hỗ trợ cấu hình SSL cho các service connection được hỗ trợ. Xin lưu ý rằng bạn vẫn phải tự bật SSL trên service đang chạy bên trong container, tính năng này chỉ cấu hình SSL ở phía client trong ứng dụng của bạn.

SSL được hỗ trợ cho các service connection sau:

- Cassandra
- Elasticsearch
- LDAP
- MongoDB
- OpenTelemetry (OTLP logging, metrics và tracing)
- RabbitMQ
- RabbitMQ Streams
- Redis

Để bật hỗ trợ SSL cho một service, bạn có thể dùng [service label](https://docs.docker.com/reference/compose-file/services/#labels).

Với keystore và truststore dạng JKS, bạn có thể dùng các container label sau:

- `org.springframework.boot.sslbundle.jks.key.alias`
- `org.springframework.boot.sslbundle.jks.key.password`
- `org.springframework.boot.sslbundle.jks.options.ciphers`
- `org.springframework.boot.sslbundle.jks.options.enabled-protocols`
- `org.springframework.boot.sslbundle.jks.protocol`
- `org.springframework.boot.sslbundle.jks.keystore.type`
- `org.springframework.boot.sslbundle.jks.keystore.provider`
- `org.springframework.boot.sslbundle.jks.keystore.location`
- `org.springframework.boot.sslbundle.jks.keystore.password`
- `org.springframework.boot.sslbundle.jks.truststore.type`
- `org.springframework.boot.sslbundle.jks.truststore.provider`
- `org.springframework.boot.sslbundle.jks.truststore.location`
- `org.springframework.boot.sslbundle.jks.truststore.password`

Các label này tương ứng với các property có sẵn cho [SSL bundle](https://docs.spring.io/spring-boot/reference/features/ssl.html#features.ssl.jks).

Với keystore và truststore dạng PEM, bạn có thể dùng các container label sau:

- `org.springframework.boot.sslbundle.pem.key.alias`
- `org.springframework.boot.sslbundle.pem.key.password`
- `org.springframework.boot.sslbundle.pem.options.ciphers`
- `org.springframework.boot.sslbundle.pem.options.enabled-protocols`
- `org.springframework.boot.sslbundle.pem.protocol`
- `org.springframework.boot.sslbundle.pem.keystore.type`
- `org.springframework.boot.sslbundle.pem.keystore.certificate`
- `org.springframework.boot.sslbundle.pem.keystore.private-key`
- `org.springframework.boot.sslbundle.pem.keystore.private-key-password`
- `org.springframework.boot.sslbundle.pem.truststore.type`
- `org.springframework.boot.sslbundle.pem.truststore.certificate`
- `org.springframework.boot.sslbundle.pem.truststore.private-key`
- `org.springframework.boot.sslbundle.pem.truststore.private-key-password`

Các label này tương ứng với các property có sẵn cho [SSL bundle](https://docs.spring.io/spring-boot/reference/features/ssl.html#features.ssl.pem).

Ví dụ sau bật SSL cho một container redis:

```yaml
services:
  redis:
    image: 'redis:latest'
    ports:
      - '6379'
    secrets:
      - ssl-ca
      - ssl-key
      - ssl-cert
    command: 'redis-server --tls-port 6379 --port 0 --tls-cert-file /run/secrets/ssl-cert --tls-key-file /run/secrets/ssl-key --tls-ca-cert-file /run/secrets/ssl-ca'
    labels:
      - 'org.springframework.boot.sslbundle.pem.keystore.certificate=client.crt'
      - 'org.springframework.boot.sslbundle.pem.keystore.private-key=client.key'
      - 'org.springframework.boot.sslbundle.pem.truststore.certificate=ca.crt'
secrets:
  ssl-ca:
    file: 'ca.crt'
  ssl-key:
    file: 'server.key'
  ssl-cert:
    file: 'server.crt'
```

### Image tùy chỉnh (Custom Images)

Đôi khi bạn có thể cần dùng phiên bản image của riêng mình để cung cấp một service. Bạn có thể dùng bất kỳ image tùy chỉnh nào, miễn là nó hoạt động giống như image chuẩn. Cụ thể, mọi biến môi trường mà image chuẩn hỗ trợ cũng phải được dùng trong image tùy chỉnh của bạn.

Nếu image của bạn dùng một tên khác, bạn có thể dùng một label trong file `compose.yml` để Spring Boot vẫn cung cấp được service connection. Hãy dùng label tên `org.springframework.boot.service-connection` để cung cấp tên service.

Ví dụ:

```yaml
services:
  redis:
    image: 'mycompany/mycustomredis:7.0'
    ports:
      - '6379'
    labels:
      org.springframework.boot.service-connection: redis
```

### Bỏ qua các container cụ thể (Skipping Specific Containers)

Nếu bạn có một container image được định nghĩa trong `compose.yml` mà bạn không muốn kết nối tới ứng dụng, bạn có thể dùng một label để bỏ qua nó. Mọi container được gắn label `org.springframework.boot.ignore` sẽ bị Spring Boot bỏ qua.

Ví dụ:

```yaml
services:
  redis:
    image: 'redis:7.0'
    ports:
      - '6379'
    labels:
      org.springframework.boot.ignore: true
```

### Sử dụng một file compose cụ thể (Using a Specific Compose File)

Nếu file compose của bạn không nằm cùng thư mục với ứng dụng, hoặc có tên khác, bạn có thể dùng `spring.docker.compose.file` trong `application.properties` hoặc `application.yaml` để trỏ tới một file khác. Property có thể được định nghĩa bằng đường dẫn chính xác hoặc đường dẫn tương đối so với ứng dụng.

Ví dụ:

**Properties**

```properties
spring.docker.compose.file=../my-compose.yml
```

**YAML**

```yaml
spring:
  docker:
    compose:
      file: "../my-compose.yml"
```

### Chờ container sẵn sàng (Waiting for Container Readiness)

Các container được khởi động bởi Docker Compose có thể cần một thời gian để hoàn toàn sẵn sàng. Cách được khuyến nghị để kiểm tra trạng thái sẵn sàng là thêm phần `healthcheck` bên dưới định nghĩa service trong file `compose.yml`.

Vì việc bỏ qua cấu hình `healthcheck` trong file `compose.yml` không hiếm gặp, Spring Boot cũng kiểm tra trực tiếp trạng thái sẵn sàng của service. Mặc định, một container được coi là sẵn sàng khi có thể thiết lập được kết nối TCP/IP tới port đã được ánh xạ của nó.

Bạn có thể tắt việc này cho từng container bằng cách thêm label `org.springframework.boot.readiness-check.tcp.disable` trong file `compose.yml`.

Ví dụ:

```yaml
services:
  redis:
    image: 'redis:7.0'
    ports:
      - '6379'
    labels:
      org.springframework.boot.readiness-check.tcp.disable: true
```

Bạn cũng có thể thay đổi các giá trị timeout trong file `application.properties` hoặc `application.yaml`:

**Properties**

```properties
spring.docker.compose.readiness.tcp.connect-timeout=10s
spring.docker.compose.readiness.tcp.read-timeout=5s
```

**YAML**

```yaml
spring:
  docker:
    compose:
      readiness:
        tcp:
          connect-timeout: 10s
          read-timeout: 5s
```

Timeout tổng có thể được cấu hình bằng `spring.docker.compose.readiness.timeout`.

### Điều khiển vòng đời Docker Compose (Controlling the Docker Compose Lifecycle)

Mặc định, Spring Boot gọi `docker compose up` khi ứng dụng khởi động và `docker compose stop` khi nó tắt. Nếu bạn muốn quản lý vòng đời theo cách khác, bạn có thể dùng property `spring.docker.compose.lifecycle-management`.

Các giá trị sau được hỗ trợ:

- `none` - Không khởi động hay dừng Docker Compose
- `start-only` - Khởi động Docker Compose khi ứng dụng khởi động và để nó tiếp tục chạy
- `start-and-stop` - Khởi động Docker Compose khi ứng dụng khởi động và dừng nó khi JVM thoát

Ngoài ra, bạn có thể dùng property `spring.docker.compose.start.command` để thay đổi việc dùng `docker compose up` hay `docker compose start`. Property `spring.docker.compose.stop.command` cho phép bạn cấu hình việc dùng `docker compose down` hay `docker compose stop`.

Bạn cũng có thể truyền thêm tham số cho các lệnh Docker Compose. Property `spring.docker.compose.arguments` cho phép bạn chỉ định các tham số được truyền cho mọi lệnh Docker Compose. Property `spring.docker.compose.start.arguments` cho phép bạn chỉ định các tham số chỉ được truyền cho lệnh up (hoặc start), còn property `spring.docker.compose.stop.arguments` cho phép bạn chỉ định các tham số chỉ được truyền cho lệnh down (hoặc stop).

Ví dụ sau cho thấy cách cấu hình quản lý vòng đời:

**Properties**

```properties
spring.docker.compose.lifecycle-management=start-and-stop
spring.docker.compose.arguments[0]=--project-name=myapp
spring.docker.compose.arguments[1]=--progress=auto
spring.docker.compose.start.command=up
spring.docker.compose.start.arguments[0]=--build
spring.docker.compose.start.arguments[1]=--force-recreate
spring.docker.compose.stop.command=down
spring.docker.compose.stop.timeout=1m
spring.docker.compose.stop.arguments[0]=--volumes
spring.docker.compose.stop.arguments[1]=--remove-orphans
```

**YAML**

```yaml
spring:
  docker:
    compose:
      lifecycle-management: start-and-stop
      arguments:
        - "--project-name=myapp"
        - "--progress=auto"
      start:
        command: up
        arguments:
          - "--build"
          - "--force-recreate"
      stop:
        command: down
        timeout: 1m
        arguments:
          - "--volumes"
          - "--remove-orphans"
```

### Kích hoạt Docker Compose profile (Activating Docker Compose Profiles)

Docker Compose profile tương tự Spring profile ở chỗ chúng cho phép bạn điều chỉnh cấu hình Docker Compose cho các môi trường cụ thể. Nếu bạn muốn kích hoạt một Docker Compose profile cụ thể, bạn có thể dùng property `spring.docker.compose.profiles.active` trong file `application.properties` hoặc `application.yaml`:

**Properties**

```properties
spring.docker.compose.profiles.active=myprofile
```

**YAML**

```yaml
spring:
  docker:
    compose:
      profiles:
        active: "myprofile"
```

### Sử dụng Docker Compose trong test (Using Docker Compose in Tests)

Mặc định, phần hỗ trợ Docker Compose của Spring Boot bị tắt khi chạy test.

Để bật hỗ trợ Docker Compose trong test, hãy đặt `spring.docker.compose.skip.in-tests` thành `false`.

Khi dùng Gradle, bạn cũng cần đổi configuration của dependency `spring-boot-docker-compose` từ `developmentOnly` sang `testAndDevelopmentOnly`:

**Gradle**

```gradle
dependencies {
	testAndDevelopmentOnly("org.springframework.boot:spring-boot-docker-compose")
}
```

## Hỗ trợ Testcontainers (Testcontainers Support)

Ngoài việc [dùng Testcontainers cho integration test](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers), bạn cũng có thể dùng chúng trong lúc phát triển. Các mục tiếp theo sẽ trình bày chi tiết hơn về việc đó.

### Sử dụng Testcontainers lúc phát triển (Using Testcontainers at Development Time)

Cách tiếp cận này cho phép lập trình viên nhanh chóng khởi động container cho các service mà ứng dụng phụ thuộc vào, không cần phải tự tay chuẩn bị những thứ như database server. Dùng Testcontainers theo cách này mang lại chức năng tương tự Docker Compose, chỉ khác là cấu hình container được viết bằng Java thay vì YAML.

Để dùng Testcontainers lúc phát triển, bạn cần chạy ứng dụng bằng classpath "test" thay vì "main". Điều này cho phép bạn truy cập mọi test dependency đã khai báo và có một chỗ tự nhiên để viết cấu hình test.

Để tạo một phiên bản ứng dụng có thể chạy từ test, bạn nên tạo một class "Application" trong thư mục `src/test`. Ví dụ, nếu ứng dụng chính của bạn nằm ở `src/main/java/com/example/MyApplication.java`, bạn nên tạo `src/test/java/com/example/TestMyApplication.java`.

Class `TestMyApplication` có thể dùng method `SpringApplication.from(…)` để chạy ứng dụng thật:

**Java**

```java
import org.springframework.boot.SpringApplication;

public class TestMyApplication {

	public static void main(String[] args) {
		SpringApplication.from(MyApplication::main).run(args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.fromApplication

fun main(args: Array<String>) {
	fromApplication<MyApplication>().run(*args)
}
```

Bạn cũng cần định nghĩa các instance [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html) mà bạn muốn khởi động cùng ứng dụng. Để làm vậy, bạn cần đảm bảo module `spring-boot-testcontainers` đã được thêm làm dependency `test`. Sau đó, bạn có thể tạo một class [`@TestConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/test/context/TestConfiguration.html) khai báo các method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) cho các container bạn muốn khởi động.

Bạn cũng có thể đánh dấu các method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) bằng [`@ServiceConnection`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html) để tạo các bean [`ConnectionDetails`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/service/connection/ConnectionDetails.html). Xem mục [service connection](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.service-connections) để biết chi tiết về các công nghệ được hỗ trợ.

Một cấu hình Testcontainers điển hình trông như sau:

**Java**

```java
import org.testcontainers.neo4j.Neo4jContainer;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class MyContainersConfiguration {

	@Bean
	@ServiceConnection
	public Neo4jContainer neo4jContainer() {
		return new Neo4jContainer("neo4j:5");
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.neo4j.Neo4jContainer

@TestConfiguration(proxyBeanMethods = false)
class MyContainersConfiguration {

	@Bean
	@ServiceConnection
	fun neo4jContainer(): Neo4jContainer {
		return Neo4jContainer("neo4j:5")
	}

}
```

> **NOTE:** Vòng đời của các bean [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html) được Spring Boot quản lý tự động. Các container sẽ được khởi động và dừng tự động.

> **TIP:** Bạn có thể dùng property `spring.testcontainers.beans.startup` để thay đổi cách khởi động container. Mặc định là khởi động tuần tự (`sequential`), nhưng bạn cũng có thể chọn `parallel` nếu muốn khởi động nhiều container song song.

Sau khi đã định nghĩa cấu hình test, bạn có thể dùng method `with(…)` để gắn nó vào test launcher:

**Java**

```java
import org.springframework.boot.SpringApplication;

public class TestMyApplication {

	public static void main(String[] args) {
		SpringApplication.from(MyApplication::main).with(MyContainersConfiguration.class).run(args);
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.fromApplication
import org.springframework.boot.with

fun main(args: Array<String>) {
	fromApplication<MyApplication>().with(MyContainersConfiguration::class).run(*args)
}
```

Giờ bạn có thể chạy `TestMyApplication` như bất kỳ ứng dụng Java có method `main` thông thường nào, để khởi động ứng dụng cùng các container mà nó cần để chạy.

> **TIP:** Bạn có thể dùng Maven goal `spring-boot:test-run` hoặc Gradle task `bootTestRun` để làm việc này từ dòng lệnh.

#### Cung cấp dynamic property lúc phát triển (Contributing Dynamic Properties at Development Time)

Nếu bạn muốn cung cấp các dynamic property (property động) lúc phát triển từ các method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) trả về [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html), hãy định nghĩa thêm một bean [`DynamicPropertyRegistrar`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/DynamicPropertyRegistrar.html). Registrar này nên được định nghĩa bằng một method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html) nhận container chứa các property làm tham số. Cách bố trí này đảm bảo container đã được khởi động trước khi các property được sử dụng.

Một cấu hình điển hình trông như sau:

**Java**

```java
import org.testcontainers.mongodb.MongoDBContainer;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

@TestConfiguration(proxyBeanMethods = false)
public class MyContainersConfiguration {

	@Bean
	public MongoDBContainer mongoDbContainer() {
		return new MongoDBContainer("mongo:5.0");
	}

	@Bean
	public DynamicPropertyRegistrar mongoDbProperties(MongoDBContainer container) {
		return (properties) -> {
			properties.add("spring.mongodb.host", container::getHost);
			properties.add("spring.mongodb.port", container::getFirstMappedPort);
		};
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.mongodb.MongoDBContainer

@TestConfiguration(proxyBeanMethods = false)
class MyContainersConfiguration {

	@Bean
	fun mongoDbContainer(): MongoDBContainer {
		return MongoDBContainer("mongo:5.0")
	}

	@Bean
	fun mongoDbProperties(container: MongoDBContainer): DynamicPropertyRegistrar {
		return DynamicPropertyRegistrar { properties ->
			properties.add("spring.mongodb.host") { container.host }
			properties.add("spring.mongodb.port") { container.firstMappedPort }
		}
	}

}
```

> **NOTE:** Nên dùng [`@ServiceConnection`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html) bất cứ khi nào có thể. Tuy nhiên, dynamic property có thể là một phương án dự phòng hữu ích cho các công nghệ chưa hỗ trợ [`@ServiceConnection`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html).

#### Import các class khai báo Testcontainers (Importing Testcontainers Declaration Classes)

Một pattern phổ biến khi dùng Testcontainers là khai báo các instance [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html) dưới dạng static field. Các field này thường được định nghĩa trực tiếp trên class test. Chúng cũng có thể được khai báo trên một class cha hoặc trên một interface mà test implement.

Ví dụ, interface `MyContainers` sau khai báo các container `mongo` và `neo4j`:

**Java**

```java
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.neo4j.Neo4jContainer;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

public interface MyContainers {

	@Container
	@ServiceConnection
	MongoDBContainer mongoContainer = new MongoDBContainer("mongo:5.0");

	@Container
	@ServiceConnection
	Neo4jContainer neo4jContainer = new Neo4jContainer("neo4j:5");

}
```

**Kotlin**

```kotlin
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.mongodb.MongoDBContainer
import org.testcontainers.neo4j.Neo4jContainer

interface MyContainers {

	companion object {

		@Container
		@ServiceConnection
		@JvmField
		val mongoContainer = MongoDBContainer("mongo:5.0")

		@Container
		@ServiceConnection
		@JvmField
		val neo4jContainer = Neo4jContainer("neo4j:5")

	}

}
```

Nếu bạn đã có các container được định nghĩa theo cách này, hoặc đơn giản là bạn thích phong cách này, bạn có thể import các class khai báo đó thay vì định nghĩa container dưới dạng method [`@Bean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/Bean.html). Để làm vậy, hãy thêm annotation [`@ImportTestcontainers`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/testcontainers/context/ImportTestcontainers.html) vào class cấu hình test của bạn:

**Java**

```java
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

@TestConfiguration(proxyBeanMethods = false)
@ImportTestcontainers(MyContainers.class)
public class MyContainersConfiguration {

}
```

**Kotlin**

```kotlin
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.context.ImportTestcontainers

@TestConfiguration(proxyBeanMethods = false)
@ImportTestcontainers(MyContainers::class)
class MyContainersConfiguration
```

> **TIP:** Nếu bạn không định dùng [tính năng service connection](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.service-connections) mà muốn dùng [`@DynamicPropertySource`](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.dynamic-properties) thay thế, hãy bỏ annotation [`@ServiceConnection`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html) khỏi các field [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html). Bạn cũng có thể thêm các method được đánh dấu [`@DynamicPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/DynamicPropertySource.html) vào class khai báo.

#### Sử dụng DevTools với Testcontainers lúc phát triển (Using DevTools with Testcontainers at Development Time)

Khi dùng devtools, bạn có thể đánh dấu bean và method bean bằng [`@RestartScope`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/devtools/restart/RestartScope.html). Những bean như vậy sẽ không bị tạo lại khi devtools khởi động lại ứng dụng. Điều này đặc biệt hữu ích cho các bean [`Container`](https://javadoc.io/doc/org.testcontainers/testcontainers/2.0.5/org/testcontainers/containers/Container.html), vì chúng giữ nguyên trạng thái dù ứng dụng khởi động lại.

**Java**

```java
import org.testcontainers.mongodb.MongoDBContainer;

import org.springframework.boot.devtools.restart.RestartScope;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class MyContainersConfiguration {

	@Bean
	@RestartScope
	@ServiceConnection
	public MongoDBContainer mongoDbContainer() {
		return new MongoDBContainer("mongo:5.0");
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.devtools.restart.RestartScope
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.mongodb.MongoDBContainer

@TestConfiguration(proxyBeanMethods = false)
class MyContainersConfiguration {

	@Bean
	@RestartScope
	@ServiceConnection
	fun mongoDbContainer(): MongoDBContainer {
		return MongoDBContainer("mongo:5.0")
	}

}
```

> **WARNING:** Nếu bạn dùng Gradle và muốn dùng tính năng này, bạn cần đổi configuration của dependency `spring-boot-devtools` từ `developmentOnly` sang `testAndDevelopmentOnly`. Với scope mặc định `developmentOnly`, task `bootTestRun` sẽ không nhận các thay đổi trong code của bạn, vì devtools không active.
