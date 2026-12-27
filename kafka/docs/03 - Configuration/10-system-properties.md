# Thuộc tính hệ thống (System Properties)

> Các Java system property dùng để cấu hình các thành phần của Kafka.
>
> Nguồn: <https://kafka.apache.org/44/configuration/system-properties/> (Apache Kafka 4.4, Apache License 2.0)

Kafka hỗ trợ một số cấu hình có thể bật qua Java system property. System property thường được đặt bằng cách truyền cờ `-D` cho máy ảo Java (JVM) đang chạy các thành phần Kafka. Dưới đây là các system property được hỗ trợ.

## `org.apache.kafka.sasl.oauthbearer.allowed.files`

System property này dùng để xác định những file nào (nếu có) được phép đọc bởi plugin SASL OAUTHBEARER. Thuộc tính này nhận một danh sách file phân tách bằng dấu phẩy. Mặc định giá trị là danh sách rỗng.

Nếu muốn cho phép một số file, người dùng cần đặt system property một cách tường minh như sau:

```bash
-Dorg.apache.kafka.sasl.oauthbearer.allowed.files=/tmp/token,/tmp/private_key.pem
```

| | |
|---|---|
| Có từ phiên bản (Since) | 4.1.0 |
| Giá trị mặc định | (rỗng) |

## `org.apache.kafka.sasl.oauthbearer.allowed.urls`

System property này dùng để đặt các URL được phép làm endpoint token hoặc endpoint JWKS cho SASL OAUTHBEARER. Thuộc tính này nhận một danh sách URL phân tách bằng dấu phẩy. Mặc định giá trị là danh sách rỗng.

Nếu muốn cho phép một số URL, người dùng cần đặt system property một cách tường minh như sau:

```bash
-Dorg.apache.kafka.sasl.oauthbearer.allowed.urls=https://www.example.com,file:///tmp/token
```

| | |
|---|---|
| Có từ phiên bản (Since) | 4.0.0 |
| Giá trị mặc định | (rỗng) |

## `org.apache.kafka.disallowed.login.modules`

System property này dùng để vô hiệu hoá việc sử dụng các login module có vấn đề trong cấu hình SASL JAAS. Thuộc tính này nhận một danh sách tên loginModule phân tách bằng dấu phẩy. Mặc định, loginModule **com.sun.security.auth.module.JndiLoginModule** và **com.sun.security.auth.module.LdapLoginModule** bị vô hiệu hoá.

Nếu muốn bật JndiLoginModule hoặc LdapLoginModule, người dùng cần đặt lại system property một cách tường minh như dưới đây. Chúng tôi khuyên người dùng kiểm tra kỹ cấu hình và chỉ cho phép các cấu hình JNDI đáng tin cậy. Xem thêm chi tiết tại [CVE-2023-25194](https://kafka.apache.org/community/cve-list/#CVE-2023-25194).

```bash
-Dorg.apache.kafka.disallowed.login.modules=
```

Để vô hiệu hoá thêm các loginModule khác, hãy cập nhật system property với danh sách tên loginModule phân tách bằng dấu phẩy. Hãy đảm bảo thêm tường minh tên module **JndiLoginModule** vào danh sách như dưới đây:

```bash
-Dorg.apache.kafka.disallowed.login.modules=com.sun.security.auth.module.JndiLoginModule,com.ibm.security.auth.module.LdapLoginModule,com.ibm.security.auth.module.Krb5LoginModule
```

Cấu hình này đã bị deprecated và sẽ bị loại bỏ trong một bản phát hành tương lai. Hãy dùng **org.apache.kafka.allowed.login.modules** thay thế.

| | |
|---|---|
| Có từ phiên bản (Since) | 3.4.0 |
| Bị deprecated từ | 4.2.0 |
| Giá trị mặc định | `com.sun.security.auth.module.JndiLoginModule,com.sun.security.auth.module.LdapLoginModule` |

## `org.apache.kafka.allowed.login.modules`

System property này dùng để cho phép tường minh các login module cụ thể trong cấu hình SASL JAAS. Nó nhận một danh sách tên class login module phân tách bằng dấu phẩy. Thuộc tính này cung cấp một phương án thay thế chặt chẽ hơn, dựa trên danh sách cho phép (allowed-list), cho thuộc tính đã deprecated `org.apache.kafka.disallowed.login.modules`. Nên dùng thuộc tính này để tăng cường bảo mật cho cấu hình JAAS.

Nếu cả hai thuộc tính đều được đặt, `org.apache.kafka.allowed.login.modules` được ưu tiên.

| | |
|---|---|
| Có từ phiên bản (Since) | 4.2.0 |
| Giá trị mặc định | (không ghi) |

## `org.apache.kafka.automatic.config.providers`

System property này điều khiển việc tự động nạp các hiện thực ConfigProvider trong Apache Kafka. ConfigProvider được dùng để cung cấp giá trị cấu hình một cách động từ các nguồn như file, thư mục hoặc biến môi trường. Thuộc tính này nhận một danh sách tên ConfigProvider phân tách bằng dấu phẩy. Mặc định, mọi ConfigProvider có sẵn đều được bật, bao gồm **FileConfigProvider**, **DirectoryConfigProvider** và **EnvVarConfigProvider**.

Nếu muốn tắt toàn bộ các ConfigProvider tự động, người dùng cần đặt system property một cách tường minh như dưới đây. Nên tắt các ConfigProvider tự động trong những môi trường mà dữ liệu cấu hình đến từ nguồn không đáng tin cậy, hoặc cần bảo mật cao hơn. Xem thêm chi tiết tại [CVE-2024-31141](https://kafka.apache.org/community/cve-list/#CVE-2024-31141).

```bash
-Dorg.apache.kafka.automatic.config.providers=none
```

Để chỉ cho phép một số ConfigProvider cụ thể, hãy cập nhật system property với danh sách tên class ConfigProvider đầy đủ (fully qualified), phân tách bằng dấu phẩy. Ví dụ, để chỉ bật **EnvVarConfigProvider**, đặt thuộc tính như sau:

```bash
-Dorg.apache.kafka.automatic.config.providers=org.apache.kafka.common.config.provider.EnvVarConfigProvider
```

Để dùng nhiều ConfigProvider, đưa tên của chúng vào một danh sách phân tách bằng dấu phẩy như dưới đây:

```bash
-Dorg.apache.kafka.automatic.config.providers=org.apache.kafka.common.config.provider.FileConfigProvider,org.apache.kafka.common.config.provider.EnvVarConfigProvider
```

| | |
|---|---|
| Có từ phiên bản (Since) | 3.8.0 |
| Giá trị mặc định | Mọi ConfigProvider có sẵn đều được bật |

---

Trang trước: [Cấu hình MirrorMaker](09-mirrormaker-configs.md) · Trang tiếp theo: [Cấu hình Tiered Storage](11-tiered-storage-configs.md)
