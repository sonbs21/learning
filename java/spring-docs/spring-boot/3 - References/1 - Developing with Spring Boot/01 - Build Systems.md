# Hệ thống build (Build Systems)

> Nguồn: <https://docs.spring.io/spring-boot/reference/using/build-systems.html>

Chúng tôi đặc biệt khuyến nghị bạn chọn một build system (hệ thống build) có hỗ trợ [dependency management](#dependency-management-quản-lý-dependency) (quản lý dependency) và có thể sử dụng các artifact được publish lên Maven Central repository. Chúng tôi khuyên bạn nên chọn Maven hoặc Gradle. Có thể làm cho Spring Boot hoạt động với các build system khác (ví dụ Ant), nhưng chúng không được hỗ trợ tốt lắm.

## Dependency Management (Quản lý dependency)

Mỗi bản phát hành của Spring Boot cung cấp một danh sách các dependency được tuyển chọn (curated) mà nó hỗ trợ. Trên thực tế, bạn không cần khai báo version cho bất kỳ dependency nào trong số này trong cấu hình build, vì Spring Boot sẽ quản lý việc đó cho bạn. Khi bạn nâng cấp chính Spring Boot, các dependency này cũng được nâng cấp theo một cách nhất quán.

> Bạn vẫn có thể chỉ định version và ghi đè (override) khuyến nghị của Spring Boot nếu cần.

Danh sách tuyển chọn này chứa tất cả các module Spring mà bạn có thể dùng với Spring Boot, cùng với một danh sách các thư viện bên thứ ba đã được chọn lọc. Danh sách này có sẵn dưới dạng một Bills of Materials (BOM) chuẩn (`spring-boot-dependencies`), có thể dùng được với cả [Maven](#maven) và [Gradle](#gradle).

> **Cảnh báo:** Mỗi bản phát hành của Spring Boot gắn với một version gốc (base version) của Spring Framework. Chúng tôi **đặc biệt** khuyến nghị bạn không tự chỉ định version của nó.

## Maven

Để tìm hiểu cách dùng Spring Boot với Maven, xem tài liệu của Maven plugin của Spring Boot:

- [Reference](https://docs.spring.io/spring-boot/maven-plugin/index.html) (Tài liệu tham khảo)
- [API](https://docs.spring.io/spring-boot/maven-plugin/api/java/index.html)

## Gradle

Để tìm hiểu cách dùng Spring Boot với Gradle, xem tài liệu của Gradle plugin của Spring Boot:

- [Reference](https://docs.spring.io/spring-boot/gradle-plugin/index.html) (Tài liệu tham khảo)
- [API](https://docs.spring.io/spring-boot/gradle-plugin/api/java/index.html)

## Ant

Có thể build một project Spring Boot bằng Apache Ant+Ivy. Module "AntLib" `spring-boot-antlib` cũng có sẵn để giúp Ant tạo các file jar thực thi được (executable jar).

Để khai báo dependency, một file `ivy.xml` điển hình trông giống như ví dụ sau:

```xml
<ivy-module version="2.0">
	<info organisation="org.springframework.boot" module="spring-boot-sample-ant" />
	<configurations>
		<conf name="compile" description="everything needed to compile this module" />
		<conf name="runtime" extends="compile" description="everything needed to run this module" />
	</configurations>
	<dependencies>
		<dependency org="org.springframework.boot" name="spring-boot-starter"
			rev="${spring-boot.version}" conf="compile" />
	</dependencies>
</ivy-module>
```

Một file `build.xml` điển hình trông giống như ví dụ sau:

```xml
<project
	xmlns:ivy="antlib:org.apache.ivy.ant"
	xmlns:spring-boot="antlib:org.springframework.boot.ant"
	name="myapp" default="build">

	<property name="spring-boot.version" value="4.2.0" />

	<target name="resolve" description="--> retrieve dependencies with ivy">
		<ivy:retrieve pattern="lib/[conf]/[artifact]-[type]-[revision].[ext]" />
	</target>

	<target name="classpaths" depends="resolve">
		<path id="compile.classpath">
			<fileset dir="lib/compile" includes="*.jar" />
		</path>
	</target>

	<target name="init" depends="classpaths">
		<mkdir dir="build/classes" />
	</target>

	<target name="compile" depends="init" description="compile">
		<javac srcdir="src/main/java" destdir="build/classes" classpathref="compile.classpath" />
	</target>

	<target name="build" depends="compile">
		<spring-boot:exejar destfile="build/myapp.jar" classes="build/classes">
			<spring-boot:lib>
				<fileset dir="lib/runtime" />
			</spring-boot:lib>
		</spring-boot:exejar>
	</target>
</project>
```

> **Mẹo:** Nếu bạn không muốn dùng module `spring-boot-antlib`, xem mục [Build an Executable Archive From Ant without Using spring-boot-antlib](https://docs.spring.io/spring-boot/how-to/build.html#howto.build.build-an-executable-archive-with-ant-without-using-spring-boot-antlib) trong "How-to Guides".

## Starters

Starter là một tập hợp các dependency descriptor (khai báo dependency) tiện lợi mà bạn có thể đưa vào ứng dụng. Bạn có được "một cửa hàng trọn gói" (one-stop shop) cho tất cả công nghệ Spring và các công nghệ liên quan mà bạn cần, mà không phải lục tìm trong code mẫu và copy-paste hàng loạt dependency descriptor. Ví dụ, nếu bạn muốn bắt đầu dùng Spring và JPA để truy cập database, hãy thêm dependency `spring-boot-starter-data-jpa` vào project.

Các starter chứa rất nhiều dependency mà bạn cần để khởi động và chạy một project nhanh chóng, với một tập các transitive dependency (dependency bắc cầu) được quản lý, nhất quán và được hỗ trợ.

> **Cái tên nói lên điều gì (What is in a name)**
>
> Tất cả starter **chính thức** đều theo một mẫu đặt tên giống nhau: `spring-boot-starter-*`, trong đó `*` là một loại ứng dụng cụ thể. Cấu trúc đặt tên này nhằm giúp bạn khi cần tìm một starter. Tích hợp Maven trong nhiều IDE cho phép bạn tìm dependency theo tên. Ví dụ, khi đã cài plugin Eclipse hoặc Spring Tools phù hợp, bạn có thể nhấn `ctrl-space` trong POM editor và gõ "spring-boot-starter" để xem danh sách đầy đủ.
>
> Như đã giải thích trong mục [Creating Your Own Starter](https://docs.spring.io/spring-boot/reference/features/developing-auto-configuration.html#features.developing-auto-configuration.custom-starter) (Tạo starter của riêng bạn), starter của bên thứ ba không nên bắt đầu bằng `spring-boot`, vì tiền tố này được dành riêng cho các artifact chính thức của Spring Boot. Thay vào đó, starter của bên thứ ba thường bắt đầu bằng tên của project. Ví dụ, một starter bên thứ ba cho project tên `thirdpartyproject` thường được đặt tên là `thirdpartyproject-spring-boot-starter`.

Các application starter (starter cho ứng dụng) sau đây được Spring Boot cung cấp dưới group `org.springframework.boot`:

**Bảng 1. Các application starter của Spring Boot**

| Tên | Mô tả |
|---|---|
| `spring-boot-starter` | Starter lõi (core), bao gồm hỗ trợ auto-configuration, logging và YAML |
| `spring-boot-starter-activemq` | Starter để dùng Apache ActiveMQ và JMS |
| `spring-boot-starter-activemq-test` | Starter để kiểm thử với Apache ActiveMQ và JMS |
| `spring-boot-starter-actuator-test` | Starter để kiểm thử Actuator của Spring Boot, cung cấp các tính năng production-ready giúp bạn giám sát và quản lý ứng dụng |
| `spring-boot-starter-amqp` | Starter hỗ trợ AMQP 1.0 tổng quát |
| `spring-boot-starter-amqp-rabbitmq` | Starter để dùng Spring AMQP với Rabbit MQ qua giao thức AMQP 1.0 |
| `spring-boot-starter-amqp-rabbitmq-test` | Starter để kiểm thử Spring AMQP với Rabbit MQ qua giao thức AMQP 1.0 |
| `spring-boot-starter-amqp-test` | Starter để kiểm thử hỗ trợ AMQP 1.0 tổng quát |
| `spring-boot-starter-artemis` | Starter để dùng Apache Artemis và JMS |
| `spring-boot-starter-artemis-test` | Starter để kiểm thử Apache Artemis và JMS |
| `spring-boot-starter-aspectj` | Starter để lập trình hướng khía cạnh (AOP) với AspectJ |
| `spring-boot-starter-aspectj-test` | Starter để kiểm thử lập trình hướng khía cạnh với AspectJ |
| `spring-boot-starter-batch` | Starter để dùng Spring Batch |
| `spring-boot-starter-batch-data-mongodb` | Starter để dùng Spring Batch với Data MongoDB |
| `spring-boot-starter-batch-data-mongodb-test` | Starter để kiểm thử Spring Batch với Data MongoDB |
| `spring-boot-starter-batch-jdbc` | Starter để dùng Spring Batch với JDBC |
| `spring-boot-starter-batch-jdbc-test` | Starter để kiểm thử Spring Batch với JDBC |
| `spring-boot-starter-batch-test` | Starter để kiểm thử với Spring Batch |
| `spring-boot-starter-cache` | Starter để dùng hỗ trợ caching của Spring |
| `spring-boot-starter-cache-test` | Starter để kiểm thử hỗ trợ caching của Spring |
| `spring-boot-starter-cassandra` | Starter để dùng database phân tán Cassandra |
| `spring-boot-starter-cassandra-test` | Starter để kiểm thử database phân tán Cassandra |
| `spring-boot-starter-classic` | Starter lõi kiểu "classic", bao gồm hỗ trợ auto-configuration đầy đủ, logging và YAML |
| `spring-boot-starter-cloudfoundry` | Starter để dùng Cloud Foundry |
| `spring-boot-starter-cloudfoundry-test` | Starter để kiểm thử Cloud Foundry |
| `spring-boot-starter-couchbase` | Starter để dùng database hướng tài liệu (document-oriented) Couchbase |
| `spring-boot-starter-couchbase-test` | Starter để kiểm thử database hướng tài liệu Couchbase |
| `spring-boot-starter-data-cassandra` | Starter để dùng database phân tán Cassandra và Spring Data Cassandra |
| `spring-boot-starter-data-cassandra-reactive` | Starter để dùng database phân tán Cassandra và Spring Data Cassandra Reactive |
| `spring-boot-starter-data-cassandra-reactive-test` | Starter để kiểm thử database phân tán Cassandra và Spring Data Cassandra Reactive |
| `spring-boot-starter-data-cassandra-test` | Starter để kiểm thử database phân tán Cassandra và Spring Data Cassandra |
| `spring-boot-starter-data-couchbase` | Starter để dùng database hướng tài liệu Couchbase và Spring Data Couchbase |
| `spring-boot-starter-data-couchbase-reactive` | Starter để dùng database hướng tài liệu Couchbase và Spring Data Couchbase Reactive |
| `spring-boot-starter-data-couchbase-reactive-test` | Starter để kiểm thử database hướng tài liệu Couchbase và Spring Data Couchbase Reactive |
| `spring-boot-starter-data-couchbase-test` | Starter để kiểm thử database hướng tài liệu Couchbase và Spring Data Couchbase |
| `spring-boot-starter-data-elasticsearch` | Starter để dùng engine tìm kiếm và phân tích Elasticsearch và Spring Data Elasticsearch |
| `spring-boot-starter-data-elasticsearch-test` | Starter để kiểm thử engine tìm kiếm và phân tích Elasticsearch và Spring Data Elasticsearch |
| `spring-boot-starter-data-jdbc` | Starter để dùng Spring Data JDBC |
| `spring-boot-starter-data-jdbc-test` | Starter để kiểm thử Spring Data JDBC |
| `spring-boot-starter-data-jpa` | Starter để dùng Spring Data JPA với Hibernate |
| `spring-boot-starter-data-jpa-test` | Starter để kiểm thử Spring Data JPA với Hibernate |
| `spring-boot-starter-data-ldap` | Starter để dùng Spring Data LDAP |
| `spring-boot-starter-data-ldap-test` | Starter để kiểm thử Spring Data LDAP |
| `spring-boot-starter-data-mongodb` | Starter để dùng database hướng tài liệu MongoDB và Spring Data MongoDB |
| `spring-boot-starter-data-mongodb-reactive` | Starter để dùng database hướng tài liệu MongoDB và Spring Data MongoDB Reactive |
| `spring-boot-starter-data-mongodb-reactive-test` | Starter để dùng database hướng tài liệu MongoDB và Spring Data MongoDB Reactive (mô tả gốc ghi "using", không phải "testing") |
| `spring-boot-starter-data-mongodb-test` | Starter để kiểm thử database hướng tài liệu MongoDB và Spring Data MongoDB |
| `spring-boot-starter-data-neo4j` | Starter để dùng graph database Neo4j và Spring Data Neo4j |
| `spring-boot-starter-data-neo4j-test` | Starter để kiểm thử graph database Neo4j và Spring Data Neo4j |
| `spring-boot-starter-data-r2dbc` | Starter để dùng Spring Data R2DBC |
| `spring-boot-starter-data-r2dbc-test` | Starter để kiểm thử Spring Data R2DBC |
| `spring-boot-starter-data-redis` | Starter để dùng kho dữ liệu key-value Redis với Spring Data Redis và client Lettuce |
| `spring-boot-starter-data-redis-reactive` | Starter để dùng kho dữ liệu key-value Redis với Spring Data Redis reactive và client Lettuce |
| `spring-boot-starter-data-redis-reactive-test` | Starter để kiểm thử kho dữ liệu key-value Redis với Spring Data Redis reactive và client Lettuce |
| `spring-boot-starter-data-redis-test` | Starter để kiểm thử kho dữ liệu key-value Redis với Spring Data Redis và client Lettuce |
| `spring-boot-starter-data-rest` | Starter để expose các Spring Data repository qua REST bằng Spring Data REST và Spring MVC |
| `spring-boot-starter-data-rest-test` | Starter để kiểm thử các Spring Data repository được expose qua REST bằng Spring Data REST và Spring MVC |
| `spring-boot-starter-elasticsearch` | Starter để dùng engine tìm kiếm và phân tích Elasticsearch |
| `spring-boot-starter-elasticsearch-test` | Starter để kiểm thử engine tìm kiếm và phân tích Elasticsearch |
| `spring-boot-starter-flyway` | Starter để dùng database migration với Flyway |
| `spring-boot-starter-flyway-test` | Starter để kiểm thử database migration với Flyway |
| `spring-boot-starter-freemarker` | Starter để dùng FreeMarker |
| `spring-boot-starter-freemarker-test` | Starter để kiểm thử FreeMarker |
| `spring-boot-starter-graphql` | Starter dùng Spring GraphQL |
| `spring-boot-starter-graphql-test` | Starter để kiểm thử Spring GraphQL |
| `spring-boot-starter-groovy-templates` | Starter để dùng Groovy Templates |
| `spring-boot-starter-groovy-templates-test` | Starter để kiểm thử Groovy Templates |
| `spring-boot-starter-grpc-client` | Starter để dùng Spring gRPC client |
| `spring-boot-starter-grpc-client-test` | Starter để kiểm thử gRPC client |
| `spring-boot-starter-grpc-server` | Starter để dùng Spring gRPC server |
| `spring-boot-starter-grpc-server-test` | Starter để kiểm thử gRPC server |
| `spring-boot-starter-gson` | Starter để dùng GSON |
| `spring-boot-starter-gson-test` | Starter để kiểm thử GSON |
| `spring-boot-starter-hateoas` | Starter để dùng Spring HATEOAS xây dựng ứng dụng web Spring MVC RESTful dựa trên hypermedia |
| `spring-boot-starter-hateoas-test` | Starter để kiểm thử Spring HATEOAS xây dựng ứng dụng web Spring MVC RESTful dựa trên hypermedia |
| `spring-boot-starter-hazelcast` | Starter để dùng Hazelcast |
| `spring-boot-starter-hazelcast-test` | Starter để kiểm thử Hazelcast |
| `spring-boot-starter-integration` | Starter để dùng Spring Integration |
| `spring-boot-starter-integration-test` | Starter để kiểm thử Spring Integration |
| `spring-boot-starter-jackson` | Starter để dùng Jackson |
| `spring-boot-starter-jackson-test` | Starter để kiểm thử Jackson |
| `spring-boot-starter-jdbc` | Starter để dùng JDBC với connection pool HikariCP |
| `spring-boot-starter-jdbc-test` | Starter để kiểm thử JDBC với connection pool HikariCP |
| `spring-boot-starter-jersey` | Starter để dùng JAX-RS và Jersey |
| `spring-boot-starter-jersey-test` | Starter để kiểm thử JAX-RS và Jersey |
| `spring-boot-starter-jetty` | Starter để dùng Jetty làm embedded servlet container (servlet container nhúng) |
| `spring-boot-starter-jms` | Starter để dùng JMS |
| `spring-boot-starter-jms-test` | Starter để kiểm thử JMS |
| `spring-boot-starter-jooq` | Starter để dùng jOOQ truy cập SQL database qua JDBC |
| `spring-boot-starter-jooq-test` | Starter để kiểm thử jOOQ truy cập SQL database qua JDBC |
| `spring-boot-starter-json` | Starter để đọc và ghi JSON |
| `spring-boot-starter-jsonb` | Starter để dùng JSON-B |
| `spring-boot-starter-jsonb-test` | Starter để kiểm thử JSON-B |
| `spring-boot-starter-kafka` | Starter để dùng Apache Kafka |
| `spring-boot-starter-kafka-test` | Starter để kiểm thử Apache Kafka |
| `spring-boot-starter-kotlinx-serialization-json` | Starter để dùng Kotlinx Serialization JSON |
| `spring-boot-starter-kotlinx-serialization-json-test` | Starter để kiểm thử Kotlinx Serialization JSON |
| `spring-boot-starter-ldap` | Starter để dùng LDAP |
| `spring-boot-starter-ldap-test` | Starter để kiểm thử LDAP |
| `spring-boot-starter-liquibase` | Starter để dùng database migration với Liquibase |
| `spring-boot-starter-liquibase-test` | Starter để kiểm thử database migration với Liquibase |
| `spring-boot-starter-mail` | Starter để dùng Java Mail và hỗ trợ gửi email của Spring Framework |
| `spring-boot-starter-mail-test` | Starter để kiểm thử Java Mail và hỗ trợ gửi email của Spring Framework |
| `spring-boot-starter-micrometer-metrics` | Starter để dùng Micrometer Metrics |
| `spring-boot-starter-micrometer-metrics-test` | Starter để kiểm thử Micrometer Metrics |
| `spring-boot-starter-mongodb` | Starter để dùng database hướng tài liệu MongoDB |
| `spring-boot-starter-mongodb-test` | Starter để kiểm thử database hướng tài liệu MongoDB |
| `spring-boot-starter-mustache` | Starter để dùng Mustache |
| `spring-boot-starter-mustache-test` | Starter để kiểm thử Mustache |
| `spring-boot-starter-neo4j` | Starter để dùng graph database Neo4j |
| `spring-boot-starter-neo4j-test` | Starter để kiểm thử graph database Neo4j |
| `spring-boot-starter-oauth2-authorization-server` | Starter để dùng các tính năng của Spring Authorization Server (**deprecated**, thay bằng `spring-boot-starter-security-oauth2-authorization-server`) |
| `spring-boot-starter-oauth2-client` | Starter để dùng các tính năng OAuth2/OpenID Connect client của Spring Security (**deprecated**, thay bằng `spring-boot-starter-security-oauth2-client`) |
| `spring-boot-starter-oauth2-resource-server` | Starter để dùng các tính năng OAuth2 resource server của Spring Security (**deprecated**, thay bằng `spring-boot-starter-security-oauth2-resource-server`) |
| `spring-boot-starter-opentelemetry` | Starter để dùng OpenTelemetry |
| `spring-boot-starter-opentelemetry-test` | Starter để kiểm thử OpenTelemetry |
| `spring-boot-starter-pulsar` | Starter để dùng Spring for Apache Pulsar |
| `spring-boot-starter-pulsar-test` | Starter để kiểm thử Spring for Apache Pulsar |
| `spring-boot-starter-quartz` | Starter để dùng bộ lập lịch (scheduler) Quartz |
| `spring-boot-starter-quartz-test` | Starter để kiểm thử bộ lập lịch Quartz |
| `spring-boot-starter-r2dbc` | Starter để dùng R2DBC |
| `spring-boot-starter-r2dbc-test` | Starter để kiểm thử R2DBC |
| `spring-boot-starter-rabbitmq` | Starter để dùng broker messaging và streaming RabbitMQ |
| `spring-boot-starter-rabbitmq-test` | Starter để kiểm thử broker messaging và streaming RabbitMQ |
| `spring-boot-starter-reactor-netty` | Starter cho Reactor Netty |
| `spring-boot-starter-restclient` | Starter dùng các HTTP client blocking của Spring (RestClient, RestTemplate và HTTP Service Clients) |
| `spring-boot-starter-restclient-test` | Starter để kiểm thử các HTTP client blocking của Spring (RestClient, RestTemplate và HTTP Service Clients) |
| `spring-boot-starter-rsocket` | Starter để dùng RSocket |
| `spring-boot-starter-rsocket-test` | Starter để kiểm thử RSocket |
| `spring-boot-starter-security` | Starter để dùng Spring Security |
| `spring-boot-starter-security-oauth2-authorization-server` | Starter để dùng các tính năng của Spring Authorization Server |
| `spring-boot-starter-security-oauth2-authorization-server-test` | Starter để kiểm thử các tính năng của Spring Authorization Server |
| `spring-boot-starter-security-oauth2-client` | Starter để dùng các tính năng OAuth2/OpenID Connect client của Spring Security |
| `spring-boot-starter-security-oauth2-client-test` | Starter để kiểm thử các tính năng OAuth2/OpenID Connect client của Spring Security |
| `spring-boot-starter-security-oauth2-resource-server` | Starter để dùng các tính năng OAuth2 resource server của Spring Security |
| `spring-boot-starter-security-oauth2-resource-server-test` | Starter để kiểm thử các tính năng OAuth2 resource server của Spring Security |
| `spring-boot-starter-security-saml2` | Starter để dùng Spring Security với SAML2 |
| `spring-boot-starter-security-saml2-test` | Starter để kiểm thử Spring Security với SAML2 |
| `spring-boot-starter-security-test` | Starter để kiểm thử Spring Security |
| `spring-boot-starter-sendgrid` | Starter để dùng Spring Session với Sendgrid |
| `spring-boot-starter-sendgrid-test` | Starter để kiểm thử Spring Session với Sendgrid |
| `spring-boot-starter-session-data-redis` | Starter để dùng Spring Session với Spring Data Redis |
| `spring-boot-starter-session-data-redis-test` | Starter để kiểm thử Spring Session với Spring Data Redis |
| `spring-boot-starter-session-jdbc` | Starter để dùng Spring Session với JDBC |
| `spring-boot-starter-session-jdbc-test` | Starter để kiểm thử Spring Session với JDBC |
| `spring-boot-starter-test` | Starter để kiểm thử ứng dụng Spring Boot với các thư viện gồm JUnit Jupiter, Hamcrest và Mockito |
| `spring-boot-starter-test-classic` | Starter kiểu "classic" để kiểm thử ứng dụng Spring Boot với các thư viện gồm JUnit Jupiter, Hamcrest và Mockito |
| `spring-boot-starter-thymeleaf` | Starter để dùng Thymeleaf |
| `spring-boot-starter-thymeleaf-test` | Starter để kiểm thử Thymeleaf |
| `spring-boot-starter-tomcat` | Starter để dùng Tomcat làm embedded servlet container |
| `spring-boot-starter-validation` | Starter để dùng Java Bean Validation với Hibernate Validator |
| `spring-boot-starter-validation-test` | Starter để kiểm thử Java Bean Validation với Hibernate Validator |
| `spring-boot-starter-web` | Starter để xây dựng ứng dụng web, bao gồm RESTful, bằng Spring MVC. Dùng Tomcat làm embedded container mặc định (**deprecated**, thay bằng `spring-boot-starter-webmvc`) |
| `spring-boot-starter-web-server-test` | Starter để kiểm thử Spring Web Server |
| `spring-boot-starter-web-services` | Starter để dùng Spring Web Services (**deprecated**, thay bằng `spring-boot-starter-webservices`) |
| `spring-boot-starter-webclient` | Starter dùng các HTTP client reactive của Spring (WebClient và HTTP Service Clients) |
| `spring-boot-starter-webclient-test` | Starter để kiểm thử các HTTP client reactive của Spring (WebClient và HTTP Service Clients) |
| `spring-boot-starter-webflux` | Starter để dùng WebFlux và Reactor Netty |
| `spring-boot-starter-webflux-test` | Starter để kiểm thử WebFlux và Reactor Netty |
| `spring-boot-starter-webmvc` | Starter để dùng Spring MVC và Tomcat |
| `spring-boot-starter-webmvc-test` | Starter để kiểm thử Spring MVC và Tomcat |
| `spring-boot-starter-webservices` | Starter để dùng Spring Web Services |
| `spring-boot-starter-webservices-test` | Starter để kiểm thử Spring Web Services |
| `spring-boot-starter-websocket` | Starter để dùng hỗ trợ WebSocket của Spring MVC |
| `spring-boot-starter-websocket-test` | Starter để kiểm thử hỗ trợ WebSocket của Spring MVC |
| `spring-boot-starter-zipkin` | Starter để dùng Zipkin |
| `spring-boot-starter-zipkin-test` | Starter để kiểm thử Zipkin |

Ngoài các application starter, các starter sau có thể được dùng để thêm các tính năng [production ready](https://docs.spring.io/spring-boot/how-to/actuator.html) (sẵn sàng cho môi trường production):

**Bảng 2. Các production starter của Spring Boot**

| Tên | Mô tả |
|---|---|
| `spring-boot-starter-actuator` | Starter để dùng Actuator của Spring Boot, cung cấp các tính năng production-ready giúp bạn giám sát và quản lý ứng dụng |

Cuối cùng, Spring Boot cũng có các starter sau, dùng khi bạn muốn loại bỏ (exclude) hoặc thay thế (swap) một khía cạnh kỹ thuật cụ thể:

**Bảng 3. Các technical starter của Spring Boot**

| Tên | Mô tả |
|---|---|
| `spring-boot-starter-jetty-runtime` | Starter cho runtime Jetty |
| `spring-boot-starter-log4j2` | Starter để dùng Log4j2 |
| `spring-boot-starter-logback` | Starter để ghi log bằng Logback |
| `spring-boot-starter-logging` | Starter cho logging mặc định |
| `spring-boot-starter-restdocs` | Starter để dùng Spring REST Docs |
| `spring-boot-starter-tomcat-runtime` | Starter cho runtime Tomcat |

> **Mẹo:** Để biết cách thay thế các khía cạnh kỹ thuật, xem tài liệu how-to về [thay đổi web server](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.use-another) và [thay đổi hệ thống logging](https://docs.spring.io/spring-boot/how-to/logging.html#howto.logging.log4j).

> **Mẹo:** Để xem danh sách các starter khác do cộng đồng đóng góp, xem [file README](https://github.com/spring-projects/spring-boot/tree/main/starter/README.adoc) trong module `spring-boot-starters` trên GitHub.
