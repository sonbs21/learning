# Thông tin đăng nhập và mật khẩu (Credentials and Passwords)

> Nguồn: <https://www.rabbitmq.com/docs/passwords>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày nhiều chủ đề liên quan tới thông tin đăng nhập và mật khẩu mà backend xác thực nội bộ dùng. Nếu dùng backend xác thực khác, phần lớn nội dung ở đây không áp dụng.

RabbitMQ hỗ trợ nhiều [cơ chế xác thực](./03-00-access-control.md#mechanisms). Một số dùng cặp username/password. Các cặp này sau đó được chuyển cho [backend xác thực](./03-00-access-control.md#backends) để thực hiện xác thực. Một trong các backend, gọi là backend nội bộ hay có sẵn, dùng kho dữ liệu nội bộ của RabbitMQ để lưu thông tin đăng nhập. Khi thêm user mới bằng `rabbitmqctl`, mật khẩu của user được kết hợp với một giá trị salt rồi băm.

Có thể cấu hình RabbitMQ dùng các hàm băm mật khẩu khác nhau:

 * SHA-256
 * SHA-512

Mặc định là SHA-256. Plugin có thể cung cấp thêm thuật toán.

<a id="changing-algorithm"></a>
## Cấu hình thuật toán cần dùng (Configuring Algorithm to Use)

Có thể thay đổi thuật toán được dùng qua [file cấu hình RabbitMQ](../02-configuration/02-00-configure.md#config-file), ví dụ để dùng SHA-512:

```
password_hashing_module = rabbit_password_hashing_sha512
```

Các module băm sau có sẵn:

 * `rabbit_password_hashing_sha256` (mặc định)
 * `rabbit_password_hashing_sha512`
 * `rabbit_password_hashing_md5` (để tương thích ngược)

Thuật toán băm mới được áp dụng cho user mới tạo hoặc khi đổi mật khẩu bằng [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8).

<a id="credential-validation"></a>
## Kiểm tra thông tin đăng nhập (Credential Validation)

RabbitMQ hỗ trợ bộ kiểm tra thông tin đăng nhập (credential validator). Bộ kiểm tra chỉ ảnh hưởng tới backend xác thực nội bộ, và chạy khi thêm user mới hoặc đổi mật khẩu của user hiện có.

Bộ kiểm tra là module hiện thực một hàm kiểm tra. Để dùng, cần chỉ định nó cùng các thiết lập bổ sung trong [file cấu hình](../02-configuration/02-00-configure.md).

Có ba bộ kiểm tra có sẵn:

 * `rabbit_credential_validator_accept_everything`: chấp nhận vô điều kiện mọi giá trị. Đây là mặc định, để tương thích ngược.
 * `rabbit_credential_validator_min_password_length`: kiểm tra độ dài mật khẩu
 * `rabbit_credential_validator_password_regexp`: kiểm tra mật khẩu có khớp biểu thức chính quy không (có một số hạn chế, xem bên dưới)

Ví dụ sau minh họa cách dùng `rabbit_credential_validator_min_password_length`:

```ini
credential_validator.validation_backend = rabbit_credential_validator_min_password_length
credential_validator.min_length = 30
```

Ví dụ sau minh họa cách dùng `rabbit_credential_validator_password_regexp`:

```ini
credential_validator.validation_backend = rabbit_credential_validator_password_regexp
credential_validator.regexp = ^[a-bA-Z0-9$]{20,100}
```

<a id="credential-validation-limitations"></a>
### Hạn chế của bộ kiểm tra (Credential Validator Limitations)

Bộ kiểm tra có các hạn chế liên quan tới cả ngữ pháp file cấu hình lẫn cách shell hiểu một số ký tự khi chỉ định thông tin đăng nhập trên dòng lệnh.

[Định dạng cấu hình mới](../02-configuration/02-00-configure.md) dùng `#` làm ký tự chú thích. Nghĩa là quy tắc kiểm tra không thể dùng `#` trong giá trị biểu thức chính quy. Bộ phân tích file cấu hình cũng cắt bỏ dấu cách ở đầu và cuối giá trị.

Cũng lưu ý rằng khi dùng mật khẩu với các lệnh CLI [quản lý user](./03-00-access-control.md#user-management), [phải tính tới](./03-00-access-control.md#passwords-and-shell-escaping) việc escape một số ký tự trong shell.

<a id="custom-credential-validation"></a>
### Bộ kiểm tra tùy chỉnh (Custom Credential Validators)

Mỗi bộ kiểm tra là một module hiện thực behaviour chỉ có một hàm, [rabbit_credential_validator](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbit/src/rabbit_credential_validator.erl). Vì vậy plugin có thể cung cấp thêm hiện thực.

Bộ kiểm tra cũng có thể kiểm tra username hoặc áp dụng logic khác (ví dụ bảo đảm username và mật khẩu không giống nhau).

<a id="passwordless-users"></a>
## User không có mật khẩu (Passwordless Users)

[Backend xác thực nội bộ](./03-00-access-control.md) cho phép user không có mật khẩu hoặc có mật khẩu rỗng (giả sử bộ kiểm tra cũng cho phép). User như vậy chỉ dành cho các [cơ chế xác thực](./03-18-authentication.md) không dùng mật khẩu, như [xác thực bằng chứng chỉ x509](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl).

Để tạo user không có mật khẩu, tạo user với mật khẩu bất kỳ qua được kiểm tra rồi xóa mật khẩu bằng lệnh `clear_password` của [rabbitmqctl](../01-cli/01-00-cli.md):

```bash
rabbitmqctl add_user passwordless-user "pa$$wordless"
rabbitmqctl clear_password passwordless-user
# don't forget to grant the user virtual host access permissions using set_permissions
# ...
```

> *Ghi chú của người dịch:* trong bash, `$$` trong dấu nháy kép bị thay bằng PID của shell; nên dùng dấu nháy đơn: `'pa$$wordless'`.

Các lần xác thực dùng mật khẩu rỗng bị [backend xác thực nội bộ](./03-00-access-control.md) từ chối vô điều kiện, với thông báo lỗi riêng trong [log của server](../02-configuration/02-02-logging.md). Connection xác thực bằng chứng chỉ x509 hoặc dùng dịch vụ bên ngoài để xác thực (ví dụ [LDAP](./03-14-ldap.md)) có thể dùng mật khẩu rỗng.

<a id="x509-certificate-authentication"></a>
## Xác thực bằng chứng chỉ TLS (x509) (Authentication Using TLS (x509) Certificates)

Có thể [xác thực connection bằng chứng chỉ x509](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl) và tránh hoàn toàn việc dùng mật khẩu. Khi đó quá trình xác thực dựa vào việc [kiểm tra chuỗi chứng chỉ của phía đối diện](https://tools.ietf.org/html/rfc5280#section-6) trong TLS.

Để làm vậy:

 * Tạo user không có mật khẩu (xem ở trên)
 * Bật plugin [rabbitmq-auth-mechanism-ssl](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl)
 * Làm theo hướng dẫn cấu hình của plugin
 * Cấu hình connection của client dùng TLS và cơ chế xác thực `EXTERNAL`
 * Cấu hình connection của client để cung cấp cặp chứng chỉ/khóa và chứng chỉ CA (hoặc chuỗi chứng chỉ). Server sẽ xác minh chuỗi chứng chỉ, nên node đích phải tin cậy ít nhất một chứng chỉ trong đó.

<a id="computing-password-hash"></a>
## Tính giá trị băm của mật khẩu (Computing Password Hashes)

Đôi khi cần tính giá trị băm mật khẩu của user để cập nhật qua [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) hoặc để sinh [file definition](../04-policies-and-parameters/04-03-definitions.md) cho việc import.

### Băm bằng [`rabbitmqctl`](../01-cli/01-00-cli.md) (Hash via `rabbitmqctl`)

```bash
rabbitmqctl hash_password foobarbaz

# Outputs
# Will hash password foobarbaz
# 27cx5+wEi8R8uwTeTr3hk5azuV3yYxxAtwPPhCyrbdsxVhqq
```

### Băm bằng [`rabbitmqadmin`](../01-cli/01-01-management-cli.md) (Hash via `rabbitmqadmin`)

```bash
rabbitmqadmin passwords salt_and_hash foobarbaz
# Outputs
# ┌───────────────┬──────────────────────────────────────────────────┐
# │ Result                                                           │
# ├───────────────┼──────────────────────────────────────────────────┤
# │ key           │ value                                            │
# ├───────────────┼──────────────────────────────────────────────────┤
# │ password hash │ 5ZbXJB3OWQlCzUNybwJ/XcL6ZqJA9zNQvXlwYnWQikQSP3lz │
# └───────────────┴──────────────────────────────────────────────────┘
```

### Băm bằng HTTP API (Hash via HTTP API)

```bash
curl -su guest:guest -H "Content-Type: application/json" \
  -X POST http://localhost:15672/api/auth/hash_password \
  -d '{"password":"foobarbaz"}'

# Output:
# {"ok":"TBybOvomyVw6BqBU/fHCEpVhDO7fLdQ4kxZDUpt6hagCxV8I"}
```

### Đây là thuật toán: (This is the algorithm:)

 * Sinh một salt ngẫu nhiên 32 bit. Trong ví dụ này dùng `908D C60A`. Khi RabbitMQ tạo hoặc cập nhật user, một salt ngẫu nhiên được sinh ra.
 * Ghép salt vào trước biểu diễn UTF-8 của mật khẩu mong muốn. Nếu mật khẩu là `test12`, kết quả trung gian ở bước này là `908D C60A 7465 7374 3132`
 * Lấy giá trị băm (ví dụ này giả sử dùng [hàm băm](#changing-algorithm) mặc định, SHA-256): `A5B9 24B3 096B 8897 D65A 3B5F 80FA 5DB62 A94 B831 22CD F4F8 FEAD 10D5 15D8 F391`
 * Lại ghép salt vào trước: `908D C60A A5B9 24B3 096B 8897 D65A 3B5F 80FA 5DB62 A94 B831 22CD F4F8 FEAD 10D5 15D8 F391`
 * Chuyển giá trị sang mã base64: `kI3GCqW5JLMJa4iX1lo7X4D6XbYqlLgxIs30+P6tENUV2POR`
 * Dùng giá trị base64 cuối cùng làm `password_hash` trong request HTTP API và file definition được sinh ra
