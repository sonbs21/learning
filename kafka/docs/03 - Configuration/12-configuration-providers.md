# Configuration Provider (Configuration Providers)

> Các configuration provider của Kafka dùng để nạp giá trị cấu hình từ nguồn bên ngoài.
>
> Nguồn: <https://kafka.apache.org/44/configuration/configuration-providers/> (Apache Kafka 4.4, Apache License 2.0)

Dùng configuration provider để nạp dữ liệu cấu hình từ các nguồn bên ngoài. Dữ liệu này có thể bao gồm thông tin nhạy cảm, như mật khẩu, API key hoặc các thông tin xác thực khác.

Bạn có các lựa chọn sau:

- Dùng một provider tuỳ chỉnh, bằng cách tạo một class hiện thực interface [`ConfigProvider`](https://kafka.apache.org/44/javadoc/org/apache/kafka/common/config/provider/ConfigProvider.html) và đóng gói nó thành file JAR.
- Dùng một provider có sẵn:
  - [`DirectoryConfigProvider`](https://kafka.apache.org/44/javadoc/org/apache/kafka/common/config/provider/DirectoryConfigProvider.html)
  - [`EnvVarConfigProvider`](https://kafka.apache.org/44/javadoc/org/apache/kafka/common/config/provider/EnvVarConfigProvider.html)
  - [`FileConfigProvider`](https://kafka.apache.org/44/javadoc/org/apache/kafka/common/config/provider/FileConfigProvider.html)

Để dùng một configuration provider, hãy chỉ định nó trong cấu hình của bạn bằng thuộc tính `config.providers`.

## Sử dụng Configuration Provider

Configuration provider cho phép bạn truyền tham số và lấy dữ liệu cấu hình từ nhiều nguồn khác nhau.

Để chỉ định configuration provider, bạn dùng một danh sách bí danh (alias) phân tách bằng dấu phẩy, cùng tên class đầy đủ (fully-qualified) của các class hiện thực configuration provider:

```properties
config.providers=provider1,provider2
config.providers.provider1.class=com.example.Provider1
config.providers.provider2.class=com.example.Provider2
```

Mỗi provider có thể có bộ tham số riêng, được truyền theo định dạng cụ thể:

```properties
config.providers.<provider_alias>.param.<name>=<value>
```

Interface `ConfigProvider` là nền tảng cho mọi configuration provider. Có thể tạo các hiện thực tuỳ chỉnh của interface này để lấy dữ liệu cấu hình từ nhiều nguồn khác nhau. Bạn có thể đóng gói hiện thực thành file JAR, thêm JAR vào classpath, và tham chiếu tới class của provider trong cấu hình.

**Ví dụ cấu hình provider tuỳ chỉnh**

```properties
config.providers=customProvider
config.providers.customProvider.class=com.example.customProvider
config.providers.customProvider.param.param1=value1
config.providers.customProvider.param.param2=value2
```

## DirectoryConfigProvider

`DirectoryConfigProvider` lấy dữ liệu cấu hình từ các file được lưu trong một thư mục chỉ định.

Mỗi file đại diện cho một key, và nội dung của file là value. Provider này hữu ích để nạp nhiều file cấu hình và để tổ chức dữ liệu cấu hình thành các file riêng biệt.

Để giới hạn những file mà `DirectoryConfigProvider` được truy cập, hãy dùng tham số `allowed.paths`. Tham số này nhận một danh sách đường dẫn phân tách bằng dấu phẩy mà provider được phép truy cập. Nếu không đặt, mọi đường dẫn đều được phép.

**Ví dụ cấu hình `DirectoryConfigProvider`**

```properties
config.providers=dirProvider
config.providers.dirProvider.class=org.apache.kafka.common.config.provider.DirectoryConfigProvider
config.providers.dirProvider.param.allowed.paths=/path/to/dir1,/path/to/dir2
```

Để tham chiếu tới một giá trị do `DirectoryConfigProvider` cung cấp, hãy dùng đúng cú pháp placeholder:

```text
${dirProvider:<path_to_file>:<file_name>}
```

## EnvVarConfigProvider

`EnvVarConfigProvider` lấy dữ liệu cấu hình từ biến môi trường.

Không cần tham số cụ thể nào, vì nó đọc trực tiếp từ các biến môi trường được chỉ định.

Provider này hữu ích để cấu hình các ứng dụng chạy trong container, ví dụ để nạp chứng chỉ hoặc cấu hình JAAS từ các biến môi trường được ánh xạ từ secret.

Để giới hạn những biến môi trường mà `EnvVarConfigProvider` được truy cập, hãy dùng tham số `allowlist.pattern`. Tham số này nhận một biểu thức chính quy (regex) mà tên biến môi trường phải khớp thì provider mới được dùng.

**Ví dụ cấu hình `EnvVarConfigProvider`**

```properties
config.providers=envVarProvider
config.providers.envVarProvider.class=org.apache.kafka.common.config.provider.EnvVarConfigProvider
config.providers.envVarProvider.param.allowlist.pattern=^MY_ENVAR1_.*
```

Để tham chiếu tới một giá trị do `EnvVarConfigProvider` cung cấp, hãy dùng đúng cú pháp placeholder:

```text
${envVarProvider:<enVar_name>}
```

## FileConfigProvider

`FileConfigProvider` lấy dữ liệu cấu hình từ một file properties duy nhất.

Provider này hữu ích để nạp dữ liệu cấu hình từ các file được mount vào.

Để giới hạn những đường dẫn file mà `FileConfigProvider` được truy cập, hãy dùng tham số `allowed.paths`. Tham số này nhận một danh sách đường dẫn phân tách bằng dấu phẩy mà provider được phép truy cập. Nếu không đặt, mọi đường dẫn đều được phép.

**Ví dụ cấu hình `FileConfigProvider`**

```properties
config.providers=fileProvider
config.providers.fileProvider.class=org.apache.kafka.common.config.provider.FileConfigProvider
config.providers.fileProvider.param.allowed.paths=/path/to/config1,/path/to/config2
```

Để tham chiếu tới một giá trị do `FileConfigProvider` cung cấp, hãy dùng đúng cú pháp placeholder:

```text
${fileProvider:<path_and_filename>:<property>}
```

## Ví dụ: Tham chiếu tới file

Dưới đây là một ví dụ dùng file configuration provider với Kafka Connect để cung cấp thông tin xác thực cơ sở dữ liệu cho một connector.

Trước tiên, tạo một file cấu hình `connector-credentials.properties` chứa các thông tin xác thực sau:

```properties
dbUsername=my-username
dbPassword=my-password
```

Chỉ định một `FileConfigProvider` trong cấu hình Kafka Connect:

**Ví dụ cấu hình Kafka Connect với `FileConfigProvider`**

```properties
config.providers=fileProvider
config.providers.fileProvider.class=org.apache.kafka.common.config.provider.FileConfigProvider
```

Tiếp theo, tham chiếu tới các thuộc tính trong file từ cấu hình connector.

**Ví dụ cấu hình connector tham chiếu tới thuộc tính trong file**

```properties
database.user=${fileProvider:/path/to/connector-credentials.properties:dbUsername}
database.password=${fileProvider:/path/to/connector-credentials.properties:dbPassword}
```

Lúc chạy (runtime), configuration provider sẽ đọc và trích xuất các giá trị từ file properties.

---

Trang trước: [Cấu hình Tiered Storage](11-tiered-storage-configs.md) · Trang tiếp theo: [Thiết kế](<../04 - Design/01-design.md>)
