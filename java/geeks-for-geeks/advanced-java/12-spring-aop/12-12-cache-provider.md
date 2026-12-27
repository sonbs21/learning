# Spring Boot – Cache Provider

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-cache-provider/

[Spring Boot](../08-spring-boot/08-01-introduction-to-spring-boot.md) có sẵn hỗ trợ caching thông qua Spring Cache Abstraction, cho phép ứng dụng lưu dữ liệu hay được truy cập vào bộ nhớ. Điều này giúp cải thiện hiệu năng nhờ tránh các truy vấn cơ sở dữ liệu hay lời gọi API bên ngoài lặp đi lặp lại.

- Cải thiện hiệu năng ứng dụng nhờ giảm việc truy cập cơ sở dữ liệu lặp lại.
- Hỗ trợ nhiều cache provider như EhCache, Redis, Guava, Caffeine, Hazelcast, …

*Ghi chú của người dịch: giống `@Transactional`, các annotation cache như `@Cacheable` được cài đặt bằng AOP proxy, nên đó là lý do bài này nằm trong mục AOP. Lời gọi từ bên trong cùng một lớp sẽ không đi qua cache.*

### Triển khai từng bước

Làm theo các bước dưới đây để hiểu caching hoạt động thế nào trong Spring Boot và cách cấu hình các cache provider khác nhau.

#### Bước 1: Hiểu Spring Boot Cache Abstraction

Caching trong Spring Boot được xây dựng trên Spring Cache Abstraction, một lớp trừu tượng cung cấp cách làm việc thống nhất với nhiều hệ thống cache khác nhau.

Lớp trừu tượng này dựa trên hai interface chính:

- **Interface `Cache`:** đại diện cho cache thật sự, nơi lưu dữ liệu.
- **Interface `CacheManager`:** quản lý và tạo các instance cache.

Nhờ các interface này, lập trình viên có thể dễ dàng chuyển đổi giữa các cache provider mà không phải thay đổi code của ứng dụng.

**Lưu ý:** caching thường được dùng cho dữ liệu ít thay đổi.

#### Bước 2: Bật caching trong Spring Boot

Để dùng caching trong ứng dụng Spring Boot, cần bật caching bằng annotation `@EnableCaching`.

```java
package com.gfg.cache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(CacheApplication.class, args);
    }
}
```

Annotation `@EnableCaching` bật khả năng quản lý cache dựa trên annotation của Spring Boot.

#### Bước 3: Thêm dependency cache

Để dùng các tính năng caching trong Spring Boot, thêm dependency sau vào file `pom.xml`.

```xml
<dependency>
 <groupId>org.springframework.boot</groupId>
 <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

Dependency này bật hạ tầng caching trong Spring Boot. Nếu cần thêm các thư viện cache khác (như EhCache hoặc Guava), ta có thể thêm:

```xml
<dependency>
 <groupId>org.springframework</groupId>
 <artifactId>spring-context-support</artifactId>
</dependency>
```

*Ghi chú của người dịch: `spring-boot-starter-cache` đã kéo theo `spring-context-support`, nên không cần khai báo thêm.*

#### Bước 4: Dùng annotation `@Cacheable`

Annotation `@Cacheable` được dùng để cache kết quả của một phương thức. Khi phương thức được gọi lại với cùng tham số, kết quả đã cache được trả về thay vì thực thi lại phương thức.

```java
package com.gfg.cache;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
public class Student {

    @Cacheable("Names")
    public String getName(String name) {

        System.out.println("Fetching data from database...");
        return name;
    }
}
```

#### Cách hoạt động

Trước khi gọi phương thức `getName()`, Spring kiểm tra xem dữ liệu được yêu cầu đã có trong cache `Names` hay chưa.

- Nếu tìm thấy dữ liệu trong cache -> trả về kết quả đã cache.
- Nếu không tìm thấy -> phương thức được thực thi và kết quả được lưu vào cache.

Quá trình này giảm việc tính toán lặp lại và cải thiện hiệu năng.

*Ghi chú của người dịch: khóa cache mặc định được tạo từ các tham số của phương thức (ở đây là `name`). Gọi `getName("A")` hai lần thì dòng "Fetching data from database..." chỉ in ra lần đầu.*

#### Bước 5: Auto-configuration cho caching

Spring Boot đơn giản hóa việc cấu hình caching bằng auto-configuration.

Khi caching được bật:

- Spring Boot quét classpath để tìm các thư viện cache.
- Nó tự động cấu hình `CacheManager` phù hợp.
- Các bean cache cần thiết được khởi tạo khi ứng dụng khởi động.

*Ghi chú của người dịch: nếu không tìm thấy thư viện cache nào, Spring Boot dùng provider "Simple" – một `ConcurrentHashMap` trong bộ nhớ, không có thời hạn hết hạn (TTL) hay giới hạn kích thước.*

## Các cache provider thường dùng

Dưới đây là một số cache provider thường được dùng trong Spring Boot.

#### 1. Generic

Generic caching được dùng khi ứng dụng định nghĩa ít nhất một bean `Cache`. Spring Boot tạo một `CacheManager` bọc tất cả các bean cache này.

#### 2. JCache (JSR-107)

JCache là một đặc tả caching chuẩn của Java. Spring Boot tự động bật nó khi có một `CachingProvider` trên classpath.

Cấu hình ví dụ:

```properties
spring.cache.jcache.provider=com.acme.MyCachingProvider
spring.cache.jcache.config=classpath:acme.xml
```

#### 3. EhCache

EhCache là một thư viện cache Java được dùng rộng rãi, giúp cải thiện hiệu năng và khả năng mở rộng của ứng dụng.

Cấu hình ví dụ:

```properties
spring.cache.ehcache.config=classpath:config/demo-config.xml
```

Dependency:

```xml
<dependency>
    <groupId>org.ehcache</groupId>
    <artifactId>ehcache</artifactId>
</dependency>
```

*Ghi chú của người dịch: thuộc tính `spring.cache.ehcache.config` dành cho EhCache 2 và đã bị bỏ ở Spring Boot 3. Dependency `org.ehcache:ehcache` ở trên là EhCache 3, được dùng qua JCache: cấu hình bằng `spring.cache.jcache.config=classpath:ehcache.xml` (cần thêm `javax.cache:cache-api`).*

#### 4. Hazelcast

Hazelcast là một nền tảng dữ liệu trong bộ nhớ, dùng cho cache phân tán và xử lý dữ liệu thời gian thực.

Cấu hình ví dụ:

```properties
spring.hazelcast.config=classpath:config/demo-hazelcast.xml
```

#### 5. Guava

Guava cung cấp caching cùng nhiều tiện ích Java hữu ích khác.

Cấu hình ví dụ:

```xml
<bean id="cacheManager"
      class="org.springframework.cache.guava.GuavaCacheManager"/>
```

Tuy nhiên, hiện nay Caffeine được ưu tiên hơn Guava vì hiệu năng tốt hơn.

*Ghi chú của người dịch: `GuavaCacheManager` đã bị gỡ khỏi Spring từ Spring Framework 5.0, nên cấu hình trên không còn dùng được; hãy dùng Caffeine (mục 9).*

#### 6. Infinispan

Infinispan là một data grid trong bộ nhớ mã nguồn mở, dùng cho cache phân tán và các ứng dụng quy mô lớn.

Cấu hình ví dụ:

```properties
spring.cache.infinispan.config=infinispan.xml
```

#### 7. Couchbase

Spring Boot tự động cấu hình `CouchbaseCacheManager` nếu có các dependency của Couchbase.

Cấu hình ví dụ:

```properties
spring.cache.cache-names=cache1,cache2
```

#### 8. Redis

Redis là một hệ thống cache phân tán hiệu năng cao, được dùng rộng rãi trong kiến trúc microservices.

Cấu hình ví dụ:

```properties
spring.cache.cache-names=cache1,cache2
spring.cache.redis.time-to-live=60000
```

Cấu hình này tạo hai cache với thời gian hết hạn 1 phút.

#### 9. Caffeine

Caffeine là một thư viện cache hiện đại, hiệu năng cao, thay thế cho caching của Guava.

Cấu hình ví dụ:

```properties
spring.cache.cache-names=cache1,cache2
spring.cache.caffeine.spec=maximumSize=100,expireAfterAccess=60s
```

Dependency:

```xml
<dependency>
    <groupId>com.github.ben-manes.caffeine</groupId>
    <artifactId>caffeine</artifactId>
</dependency>
```
