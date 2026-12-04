# Làm việc với YAML (Working With YAML)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.yaml>

[YAML](https://yaml.org) là một superset (tập cha) của JSON, và vì vậy là một định dạng tiện lợi để mô tả dữ liệu cấu hình có cấu trúc phân cấp. Class [`SpringApplication`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/SpringApplication.html) tự động hỗ trợ YAML như một lựa chọn thay thế cho properties bất cứ khi nào bạn có thư viện [SnakeYAML](https://github.com/snakeyaml/snakeyaml) trên classpath.

> **NOTE:** Nếu bạn dùng các starter, SnakeYAML được cung cấp tự động bởi `spring-boot-starter`.

## Ánh xạ YAML sang Properties (Mapping YAML to Properties)

Các document YAML cần được chuyển từ định dạng phân cấp sang một cấu trúc phẳng để có thể dùng với Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html). Ví dụ, xét document YAML sau:

```yaml
environments:
  dev:
    url: "https://dev.example.com"
    name: "Developer Setup"
  prod:
    url: "https://another.example.com"
    name: "My Cool App"
```

Để truy cập các property này từ [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html), chúng sẽ được làm phẳng như sau:

```properties
environments.dev.url=https://dev.example.com
environments.dev.name=Developer Setup
environments.prod.url=https://another.example.com
environments.prod.name=My Cool App
```

Tương tự, list trong YAML cũng cần được làm phẳng. Chúng được biểu diễn thành các key property có chỉ số `[index]`. Ví dụ, xét YAML sau:

```yaml
 my:
  servers:
  - "dev.example.com"
  - "another.example.com"
```

Ví dụ trên sẽ được chuyển thành các property sau:

```properties
my.servers[0]=dev.example.com
my.servers[1]=another.example.com
```

> **TIP:** Các property dùng ký hiệu `[index]` có thể được bind vào các object Java [`List`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/List.html) hoặc [`Set`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Set.html) bằng class [`Binder`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/bind/Binder.html) của Spring Boot. Để biết thêm chi tiết, xem mục [Type-safe Configuration Properties](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties) bên dưới.

> **WARNING:** File YAML không thể được load bằng các annotation [`@PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/PropertySource.html) hoặc [`@TestPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/TestPropertySource.html). Vì vậy, nếu bạn cần load giá trị theo cách đó, bạn cần dùng file properties.

## Load YAML trực tiếp (Directly Loading YAML)

Spring Framework cung cấp hai class tiện lợi có thể dùng để load các document YAML. [`YamlPropertiesFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/config/YamlPropertiesFactoryBean.html) load YAML thành [`Properties`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Properties.html), còn [`YamlMapFactoryBean`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/beans/factory/config/YamlMapFactoryBean.html) load YAML thành một [`Map`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Map.html).

Bạn cũng có thể dùng class [`YamlPropertySourceLoader`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/env/YamlPropertySourceLoader.html) nếu muốn load YAML thành một Spring [`PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/PropertySource.html).
