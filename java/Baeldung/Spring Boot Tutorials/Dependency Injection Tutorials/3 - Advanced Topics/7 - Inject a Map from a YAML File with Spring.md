# Inject một `Map` từ file YAML với Spring

> Nguồn: [Baeldung – Inject a Map from a YAML File with Spring](https://www.baeldung.com/spring-yaml-inject-map) (cập nhật lần cuối: 28/10/2026)

## 1. Tổng quan

Trong bài hướng dẫn ngắn này, chúng ta sẽ học cách **inject một map từ file YAML** trong Spring Boot.

Đầu tiên, ta sẽ tìm hiểu sơ qua về file YAML trong Spring Framework. Sau đó, ta sẽ minh họa cách **bind (gắn) các property YAML vào một `Map`** qua một ví dụ thực tế.

## 2. File YAML trong Spring Framework

Dùng file YAML để lưu **dữ liệu cấu hình bên ngoài (external configuration)** là thói quen phổ biến của các developer Spring. Về cơ bản, **Spring hỗ trợ tài liệu YAML như một lựa chọn thay thế cho file properties**, và bên dưới dùng thư viện **SnakeYAML** để parse chúng.

Không dài dòng nữa, hãy xem một file YAML điển hình trông như thế nào:

```yaml
server:
  port: 8090
  application:
    name: myapplication
    url: http://myapplication.com
```

Như ta thấy, file YAML **tự giải thích được** và **dễ đọc với con người** hơn. Thực tế, YAML cung cấp một cách gọn gàng và đẹp mắt để lưu **dữ liệu cấu hình phân cấp**.

Mặc định, Spring Boot đọc các property cấu hình từ **`application.properties`** hoặc **`application.yml`** lúc ứng dụng khởi động. Tuy nhiên, ta có thể dùng `@PropertySource` để nạp một file YAML tùy chỉnh.

> *(Ghi chú người dịch: mặc định `@PropertySource` **chỉ đọc được file `.properties`**. Muốn dùng nó với file YAML, cần thêm một `PropertySourceFactory` tùy chỉnh, ví dụ `@PropertySource(value = "classpath:foo.yml", factory = YamlPropertySourceFactory.class)` – trong đó `YamlPropertySourceFactory` là class ta tự viết.)*

Giờ đã quen với file YAML, hãy xem cách inject các property YAML thành một `Map` trong Spring Boot.

## 3. Cách inject một `Map` từ file YAML

Spring Boot đã nâng việc **ngoại hóa dữ liệu (data externalization)** lên một tầm cao mới nhờ annotation tiện dụng **`@ConfigurationProperties`**. Annotation này được tạo ra để **dễ dàng inject các property bên ngoài từ file cấu hình trực tiếp vào đối tượng Java**.

Trong phần này, ta sẽ tập trung vào cách bind các property YAML vào một bean class bằng annotation `@ConfigurationProperties`.

Đầu tiên, ta định nghĩa một số property dạng key-value trong `application.yml`:

```yaml
server:
  application:
    name: InjectMapFromYAML
    url: http://injectmapfromyaml.dev
    description: How To Inject a map from a YAML File in Spring Boot
  config:
    ips:
      - 10.10.10.10
      - 10.10.10.11
      - 10.10.10.12
      - 10.10.10.13
    filesystem:
      - /dev/root
      - /dev/md2
      - /dev/md4
  users:
    root:
      username: root
      password: rootpass
    guest:
      username: guest
      password: guestpass
```

Trong ví dụ này, ta sẽ cố gắng map:

- **`application`** thành một `Map<String, String>` đơn giản
- **`config`** thành một `Map<String, List<String>>`
- **`users`** thành một `Map` với key kiểu `String`, và value là đối tượng thuộc một class do ta tự định nghĩa (`Credential`)

Sau đó, ta tạo một bean class `ServerProperties` để đóng gói logic bind các property cấu hình vào các `Map`:

```java
@Component
@ConfigurationProperties(prefix = "server")
public class ServerProperties {

    private Map<String, String> application;
    private Map<String, List<String>> config;
    private Map<String, Credential> users;

    // getters and setters

    public static class Credential {
    	
        private String username;
        private String password;
        
        // getters and setters
        
    }
}
```

Như ta thấy, ta đã gắn `@ConfigurationProperties` lên class `ServerProperties`. Bằng cách đó, ta bảo Spring **map tất cả property có prefix chỉ định** (`server`) vào một đối tượng `ServerProperties`.

Lưu ý rằng ứng dụng cũng cần được **bật hỗ trợ configuration properties**, dù việc này được làm **tự động** trong hầu hết ứng dụng Spring Boot.

Cuối cùng, ta kiểm tra xem các property YAML có được inject đúng thành các `Map` không:

```java
@RunWith(SpringRunner.class)
@SpringBootTest
class MapFromYamlIntegrationTest {

    @Autowired
    private ServerProperties serverProperties;

    @Test
    public void whenYamlFileProvidedThenInjectSimpleMap() {
        assertThat(serverProperties.getApplication())
          .containsOnlyKeys("name", "url", "description");

        assertThat(serverProperties.getApplication()
          .get("name")).isEqualTo("InjectMapFromYAML");
    }

    @Test
    public void whenYamlFileProvidedThenInjectComplexMap() {
        assertThat(serverProperties.getConfig()).hasSize(2);

        assertThat(serverProperties.getConfig()
          .get("ips")
          .get(0)).isEqualTo("10.10.10.10");

        assertThat(serverProperties.getUsers()
          .get("root")
          .getUsername()).isEqualTo("root");
    }

}
```

## 4. `@ConfigurationProperties` vs `@Value`

Giờ hãy so sánh nhanh `@ConfigurationProperties` và `@Value`.

Mặc dù cả hai annotation đều dùng được để inject property từ file cấu hình, chúng **khá khác nhau**. Khác biệt chính là **mỗi annotation phục vụ một mục đích khác nhau**.

Nói ngắn gọn:

- **`@Value`** cho phép inject **trực tiếp giá trị của một property cụ thể** theo key của nó.
- **`@ConfigurationProperties`** **bind nhiều property vào một đối tượng cụ thể**, và cho phép truy cập các property thông qua đối tượng đã được map.

Nói chung, **Spring khuyến nghị dùng `@ConfigurationProperties` thay vì `@Value`** khi inject dữ liệu cấu hình. `@ConfigurationProperties` là cách rất tốt để **tập trung và gom nhóm các property cấu hình** vào một đối tượng có cấu trúc, mà sau này ta có thể inject vào các bean khác.

Xem thêm: `1 - Basics/6 - Injecting a Value in a Static Field in Spring.md` và `2 - Annotations/1 - Spring Core Annotations.md` (mục `@Value`).

## 5. Kết luận

Trong bài viết ngắn này, chúng ta đã bàn về cách inject một `Map` từ file YAML trong Spring Boot. Sau đó, ta đã làm rõ sự khác nhau giữa `@ConfigurationProperties` và `@Value`.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
