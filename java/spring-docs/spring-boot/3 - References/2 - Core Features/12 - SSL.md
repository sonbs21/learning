# SSL

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/ssl.html>

Spring Boot cho phép cấu hình trust material (dữ liệu tin cậy: chứng chỉ, khóa) cho SSL, có thể áp dụng cho nhiều loại kết nối khác nhau để hỗ trợ giao tiếp an toàn. Các configuration property có tiền tố `spring.ssl.bundle` có thể được dùng để chỉ định các tập trust material có đặt tên, cùng thông tin liên quan.

## Cấu hình SSL với file Java KeyStore (Configuring SSL With Java KeyStore Files)

Các configuration property có tiền tố `spring.ssl.bundle.jks` có thể được dùng để cấu hình các bundle trust material được tạo bằng công cụ `keytool` của Java và lưu trong file Java KeyStore ở định dạng JKS hoặc PKCS12. Mỗi bundle có một tên do người dùng đặt, có thể dùng để tham chiếu tới bundle đó.

Khi dùng để bảo mật một web server nhúng, `keystore` thường được cấu hình với một Java KeyStore chứa chứng chỉ (certificate) và private key, như ví dụ sau:

**Properties**

```properties
spring.ssl.bundle.jks.mybundle.key.alias=application
spring.ssl.bundle.jks.mybundle.keystore.location=classpath:application.p12
spring.ssl.bundle.jks.mybundle.keystore.password=secret
spring.ssl.bundle.jks.mybundle.keystore.type=PKCS12
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      jks:
        mybundle:
          key:
            alias: "application"
          keystore:
            location: "classpath:application.p12"
            password: "secret"
            type: "PKCS12"
```

Khi dùng để bảo mật một kết nối phía client, `truststore` thường được cấu hình với một Java KeyStore chứa chứng chỉ của server, như ví dụ sau:

**Properties**

```properties
spring.ssl.bundle.jks.mybundle.truststore.location=classpath:server.p12
spring.ssl.bundle.jks.mybundle.truststore.password=secret
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      jks:
        mybundle:
          truststore:
            location: "classpath:server.p12"
            password: "secret"
```

> **TIP:** Thay vì vị trí của một file, có thể cung cấp [nội dung đã mã hóa Base64](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.conversion.base64) của nó. Nếu chọn cách này, giá trị của property phải bắt đầu bằng `base64:`.

Xem [`JksSslBundleProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/ssl/JksSslBundleProperties.html) để biết đầy đủ các property được hỗ trợ.

> **NOTE:** Nếu bạn dùng biến môi trường để cấu hình bundle, tên của bundle [luôn được chuyển thành chữ thường](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.relaxed-binding.maps-from-environment-variables).

## Cấu hình SSL với chứng chỉ mã hóa PEM (Configuring SSL With PEM-encoded Certificates)

Các configuration property có tiền tố `spring.ssl.bundle.pem` có thể được dùng để cấu hình các bundle trust material dưới dạng văn bản mã hóa PEM. Mỗi bundle có một tên do người dùng đặt, có thể dùng để tham chiếu tới bundle đó.

Khi dùng để bảo mật một web server nhúng, `keystore` thường được cấu hình với một chứng chỉ và private key, như ví dụ sau:

**Properties**

```properties
spring.ssl.bundle.pem.mybundle.keystore.certificate=classpath:application.crt
spring.ssl.bundle.pem.mybundle.keystore.private-key=classpath:application.key
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      pem:
        mybundle:
          keystore:
            certificate: "classpath:application.crt"
            private-key: "classpath:application.key"
```

Khi dùng để bảo mật một kết nối phía client, `truststore` thường được cấu hình với chứng chỉ của server, như ví dụ sau:

**Properties**

```properties
spring.ssl.bundle.pem.mybundle.truststore.certificate=classpath:server.crt
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      pem:
        mybundle:
          truststore:
            certificate: "classpath:server.crt"
```

> **TIP:** Thay vì vị trí của một file, có thể cung cấp [nội dung đã mã hóa Base64](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.conversion.base64) của nó. Nếu chọn cách này, giá trị của property phải bắt đầu bằng `base64:`.
>
> Nội dung PEM cũng có thể được dùng trực tiếp cho cả hai property `certificate` và `private-key`. Nếu giá trị property chứa các dấu `BEGIN` và `END`, chúng sẽ được coi là nội dung PEM chứ không phải vị trí resource.
>
> Ví dụ sau cho thấy cách định nghĩa chứng chỉ cho truststore:
>
> **Properties**
>
> ```properties
> spring.ssl.bundle.pem.mybundle.truststore.certificate=\
> -----BEGIN CERTIFICATE-----\n\
> MIID1zCCAr+gAwIBAgIUNM5QQv8IzVQsgSmmdPQNaqyzWs4wDQYJKoZIhvcNAQEL\n\
> BQAwezELMAkGA1UEBhMCWFgxEjAQBgNVBAgMCVN0YXRlTmFtZTERMA8GA1UEBwwI\n\
> ...\n\
> V0IJjcmYjEZbTvpjFKznvaFiOUv+8L7jHQ1/Yf+9c3C8gSjdUfv88m17pqYXd+Ds\n\
> HEmfmNNjht130UyjNCITmLVXyy5p35vWmdf95U3uEbJSnNVtXH8qRmN9oK9mUpDb\n\
> ngX6JBJI7fw7tXoqWSLHNiBODM88fUlQSho8\n\
> -----END CERTIFICATE-----
> ```
>
> **YAML**
>
> ```yaml
> spring:
>   ssl:
>     bundle:
>       pem:
>         mybundle:
>           truststore:
>             certificate: |
>               -----BEGIN CERTIFICATE-----
>               MIID1zCCAr+gAwIBAgIUNM5QQv8IzVQsgSmmdPQNaqyzWs4wDQYJKoZIhvcNAQEL
>               BQAwezELMAkGA1UEBhMCWFgxEjAQBgNVBAgMCVN0YXRlTmFtZTERMA8GA1UEBwwI
>               ...
>               V0IJjcmYjEZbTvpjFKznvaFiOUv+8L7jHQ1/Yf+9c3C8gSjdUfv88m17pqYXd+Ds
>               HEmfmNNjht130UyjNCITmLVXyy5p35vWmdf95U3uEbJSnNVtXH8qRmN9oK9mUpDb
>               ngX6JBJI7fw7tXoqWSLHNiBODM88fUlQSho8
>               -----END CERTIFICATE-----
> ```

Xem [`PemSslBundleProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/autoconfigure/ssl/PemSslBundleProperties.html) để biết đầy đủ các property được hỗ trợ.

> **NOTE:** Nếu bạn dùng biến môi trường để cấu hình bundle, tên của bundle [luôn được chuyển thành chữ thường](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.relaxed-binding.maps-from-environment-variables).

## Áp dụng SSL bundle (Applying SSL Bundles)

Sau khi được cấu hình bằng property, các SSL bundle có thể được tham chiếu theo tên trong configuration property của nhiều loại kết nối được Spring Boot auto-configure. Xem các mục về [web server nhúng](https://docs.spring.io/spring-boot/how-to/webserver.html#howto.webserver.configure-ssl), [các công nghệ dữ liệu](https://docs.spring.io/spring-boot/reference/data/index.html) và [REST client](https://docs.spring.io/spring-boot/reference/io/rest-client.html) để biết thêm thông tin.

## Sử dụng SSL bundle (Using SSL Bundles)

Spring Boot auto-configure một bean kiểu [`SslBundles`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundles.html), cho phép truy cập từng bundle có tên đã được cấu hình bằng các property `spring.ssl.bundle`.

Có thể lấy một [`SslBundle`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundle.html) từ bean [`SslBundles`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundles.html) được auto-configure và dùng nó để tạo các object dùng để cấu hình kết nối SSL trong các thư viện client. [`SslBundle`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundle.html) cung cấp cách lấy các object SSL này theo từng tầng:

- `getStores()` cho phép truy cập các instance [`KeyStore`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/security/KeyStore.html) của key store và trust store, cũng như mật khẩu key store cần thiết.
- `getManagers()` cho phép truy cập các instance [`KeyManagerFactory`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/KeyManagerFactory.html) và [`TrustManagerFactory`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/TrustManagerFactory.html), cũng như các mảng [`KeyManager`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/KeyManager.html) và [`TrustManager`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/TrustManager.html) mà chúng tạo ra.
- `createSslContext()` cung cấp một cách tiện lợi để lấy một instance [`SSLContext`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/SSLContext.html) mới.

Ngoài ra, [`SslBundle`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundle.html) còn cung cấp thông tin về key đang được dùng, protocol cần dùng và mọi option cần áp dụng cho SSL engine.

Ví dụ sau cho thấy cách lấy một [`SslBundle`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/ssl/SslBundle.html) và dùng nó để tạo một [`SSLContext`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/net/ssl/SSLContext.html):

**Java**

```java
import javax.net.ssl.SSLContext;

import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.stereotype.Component;

@Component
public class MyComponent {

	public MyComponent(SslBundles sslBundles) {
		SslBundle sslBundle = sslBundles.getBundle("mybundle");
		SSLContext sslContext = sslBundle.createSslContext();
		// do something with the created sslContext
	}

}
```

**Kotlin**

```kotlin
import org.springframework.boot.ssl.SslBundles
import org.springframework.stereotype.Component

@Component
class MyComponent(sslBundles: SslBundles) {

    init {
        val sslBundle = sslBundles.getBundle("mybundle")
        val sslContext = sslBundle.createSslContext()
        // do something with the created sslContext
    }

}
```

*(Ghi chú người dịch: `// do something with the created sslContext` = "làm gì đó với sslContext vừa tạo".)*

## Reload SSL bundle (Reloading SSL bundles)

SSL bundle có thể được reload (nạp lại) khi key material thay đổi. Component sử dụng bundle phải tương thích với SSL bundle có thể reload. Hiện tại các component sau tương thích:

- Tomcat web server
- Netty web server

Để bật việc reload, bạn cần chủ động bật (opt-in) qua một configuration property, như ví dụ sau:

**Properties**

```properties
spring.ssl.bundle.pem.mybundle.reload-on-update=true
spring.ssl.bundle.pem.mybundle.keystore.certificate=file:/some/directory/application.crt
spring.ssl.bundle.pem.mybundle.keystore.private-key=file:/some/directory/application.key
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      pem:
        mybundle:
          reload-on-update: true
          keystore:
            certificate: "file:/some/directory/application.crt"
            private-key: "file:/some/directory/application.key"
```

Khi đó một file watcher sẽ theo dõi các file, và nếu chúng thay đổi, SSL bundle sẽ được reload. Việc này lại kích hoạt reload ở component sử dụng bundle, ví dụ Tomcat sẽ xoay vòng (rotate) chứng chỉ trong các connector có bật SSL.

Bạn có thể cấu hình quiet period (khoảng thời gian chờ yên, để đảm bảo không còn thay đổi nào nữa) của file watcher bằng property `spring.ssl.bundle.watch.file.quiet-period`.

### Reload SSL bundle với Let's Encrypt (Reloading SSL Bundles With Let's Encrypt)

Nếu bạn dùng chứng chỉ do [Let's Encrypt](https://letsencrypt.org/) cấp và được gia hạn bởi một công cụ bên ngoài, chẳng hạn [Certbot](https://certbot.eff.org/), bạn có thể cấu hình một PEM bundle dùng các file được sinh ra và bật việc reload. Certbot thường lưu các file này trong `/etc/letsencrypt/live/`, trong một thư mục được đặt theo tên domain của bạn. Ví dụ sau cho thấy cách cấu hình một PEM bundle cho `example.com`:

**Properties**

```properties
spring.ssl.bundle.pem.webserver.reload-on-update=true
spring.ssl.bundle.pem.webserver.keystore.certificate=file:/etc/letsencrypt/live/example.com/fullchain.pem
spring.ssl.bundle.pem.webserver.keystore.private-key=file:/etc/letsencrypt/live/example.com/privkey.pem
server.ssl.bundle=webserver
```

**YAML**

```yaml
spring:
  ssl:
    bundle:
      pem:
        webserver:
          reload-on-update: true
          keystore:
            certificate: "file:/etc/letsencrypt/live/example.com/fullchain.pem"
            private-key: "file:/etc/letsencrypt/live/example.com/privkey.pem"
server:
  ssl:
    bundle: "webserver"
```

Spring Boot không yêu cầu cấp hay gia hạn chứng chỉ Let's Encrypt. Khi Certbot hoặc một ACME client khác cập nhật các file đã cấu hình, SSL bundle sẽ được reload. Các component tương thích, như Tomcat và Netty web server, khi đó có thể dùng chứng chỉ đã cập nhật mà không cần khởi động lại ứng dụng.

Các file trong `/etc/letsencrypt/live` thường là symbolic link trỏ tới các file trong `/etc/letsencrypt/archive`. File watcher đi theo các symbolic link, nên việc cập nhật các file đích có thể kích hoạt reload.
