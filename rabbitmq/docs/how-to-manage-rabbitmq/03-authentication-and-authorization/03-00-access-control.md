# Xác thực, phân quyền, kiểm soát truy cập (Authentication, Authorisation, Access Control)

> Nguồn: <https://www.rabbitmq.com/docs/access-control>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Tài liệu này mô tả các tính năng [xác thực](#authentication) và [phân quyền](#authorisation) của RabbitMQ. Kết hợp lại, chúng cho phép người vận hành kiểm soát việc truy cập hệ thống.

Có thể chỉ cấp cho từng user quyền truy cập một số [virtual host](../02-configuration/02-03-vhosts.md) cụ thể. Quyền của họ trong từng virtual host cũng có thể bị giới hạn.

RabbitMQ hỗ trợ hai [cơ chế xác thực](#mechanisms) chính cũng như một số [backend xác thực và phân quyền](#backends).

Hướng dẫn này trình bày nhiều chủ đề về xác thực, phân quyền và quản lý user như

 * [Những điều cốt yếu về kiểm soát truy cập](#basics)
 * [Virtual host và user mặc định](#default-state)
 * [Giới hạn kết nối](#loopback-users) áp đặt cho user mặc định
 * [Phân quyền và quyền trên tài nguyên](#authorisation)
 * Cách [quản lý user và quyền](#user-management) bằng công cụ CLI
 * Cách thay đổi [backend](#backends) xác thực hoặc phân quyền, hoặc kết hợp nhiều backend
 * Cách [xác thực client bằng thông tin chứng chỉ TLS](#certificate-authentication)
 * Cách giới hạn [truy cập topic trên topic exchange](#topic-authorisation)
 * [Tag của user](#user-tags) và cách dùng
 * Cách xoay vòng thông tin đăng nhập và [thu hồi quyền truy cập](#revoke) của user
 * [Escape ký tự trong shell](#passwords-and-shell-escaping) với mật khẩu được sinh ra
 * Cách [tạo sẵn user](#seeding) và quyền của họ
 * Xử lý sự cố [xác thực](#troubleshooting-authn) và [phân quyền](#troubleshooting-authz)

Xác thực [bằng mật khẩu](./03-01-passwords.md) có hướng dẫn đi kèm riêng. Hai chủ đề liên quan chặt chẽ là [hỗ trợ OAuth 2](./03-02-oauth2.md) và [hỗ trợ TLS](../06-networking/06-02-ssl.md), gồm cả xác thực bằng chứng chỉ x.509, được trình bày trong các hướng dẫn riêng.

<a id="terminology-and-definitions"></a>
## Thuật ngữ và định nghĩa (Terminology and Definitions)

Xác thực (authentication) và phân quyền (authorisation) thường bị nhầm hoặc dùng lẫn. Điều đó là sai, và trong RabbitMQ hai khái niệm này tách biệt. Để đơn giản, ta định nghĩa xác thực là "xác định user là ai" và phân quyền là "xác định user được và không được làm gì".

<a id="basics"></a>
## Những điều cơ bản (The Basics)

Khi client [kết nối](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) tới RabbitMQ, nó chỉ định một bộ thông tin đăng nhập: cặp username-password, [JWT token](./03-02-oauth2.md) hoặc [chứng chỉ x.509](../06-networking/06-02-ssl.md). Mỗi connection gắn với một user đã được xác thực. Nó cũng nhắm tới một [virtual host](../02-configuration/02-03-vhosts.md) mà user phải có một số quyền nhất định.

Thông tin đăng nhập của user, virtual host đích và (tùy chọn) [chứng chỉ](../06-networking/06-02-ssl.md) của client được chỉ định khi khởi tạo connection.

Có một cặp thông tin đăng nhập mặc định gọi là [user mặc định](#default-state). Theo mặc định, user này chỉ [dùng được cho **connection từ chính máy đó**](#loopback-users). Connection từ xa dùng user mặc định sẽ bị từ chối.

[Môi trường production](../09-operations/09-04-production-checklist.md) không nên dùng user mặc định. Thay vào đó, hãy tạo user mới với thông tin đăng nhập được sinh ra.

<a id="default-state"></a>
## Virtual host và user mặc định (Default Virtual Host and User)

Khi server khởi động lần đầu và phát hiện cơ sở dữ liệu chưa được khởi tạo hoặc đã bị reset hay xóa (node "trắng"), nó khởi tạo một cơ sở dữ liệu mới với các tài nguyên sau:

 * một [virtual host](../02-configuration/02-03-vhosts.md) tên `/` (dấu gạch chéo)
 * một user tên `guest` với mật khẩu mặc định `guest`, được cấp toàn quyền trên virtual host `/`

Nếu node trắng [import definition khi khởi động](../04-policies-and-parameters/04-03-definitions.md#import-on-boot-nuances), user mặc định này sẽ không được tạo.

**Rất khuyến nghị** [cấu hình sẵn một user mới với username và mật khẩu được sinh ra](#seeding), hoặc [xóa](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#delete_user) user `guest`, hoặc ít nhất [đổi mật khẩu của nó](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#change_password) thành một giá trị được sinh ra đủ an toàn mà công chúng không biết.

<a id="authentication"></a>
## Xác thực: bạn nói bạn là ai? (Authentication: Who Do You Say You Are?)

Sau khi ứng dụng kết nối tới RabbitMQ và trước khi thực hiện được thao tác, nó phải xác thực, tức là trình ra và chứng minh danh tính. Với danh tính đó, node RabbitMQ có thể tra cứu quyền và [cho phép](#authorisation) truy cập các tài nguyên như [virtual host](../02-configuration/02-03-vhosts.md), queue, exchange, v.v.

Hai cách chính để xác thực client là [cặp username/password](./03-01-passwords.md) và [chứng chỉ X.509](https://en.wikipedia.org/wiki/X.509). Có thể dùng cặp username/password với nhiều [backend xác thực](#backends) khác nhau để kiểm tra thông tin đăng nhập.

Connection xác thực thất bại bị đóng kèm thông báo lỗi trong [log của server](../02-configuration/02-02-logging.md).

<a id="certificate-authentication"></a>
### Xác thực bằng dữ liệu chứng chỉ TLS (x.509) của client (Authentication using Client TLS (x.509) Certificate Data)

Để xác thực connection của client bằng chứng chỉ X.509, phải bật plugin có sẵn [rabbitmq-auth-mechanism-ssl](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl), và client phải được [cấu hình dùng cơ chế EXTERNAL](#mechanisms). Với cơ chế này, mọi mật khẩu do client cung cấp đều bị bỏ qua.

<a id="loopback-users"></a>
## User "guest" chỉ kết nối được từ localhost ("guest" user can only connect from localhost)

Theo mặc định, user `guest` bị cấm kết nối từ máy khác; nó chỉ kết nối được qua giao diện loopback (`localhost`). Điều này áp dụng cho [connection bất kể giao thức](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md). Các user khác (theo mặc định) không bị giới hạn như vậy.

Connection từ xa dùng user mặc định sẽ bị từ chối với [thông điệp log](../02-configuration/02-02-logging.md) tương tự như sau:

```
[error] <0.918.0> PLAIN login refused: user 'guest' can only connect via localhost
```

> **Mẹo (tip)**
>
> Cách được khuyến nghị để xử lý điều này trong hệ thống production là tạo một hoặc nhiều user mới với thông tin đăng nhập được sinh ra, có quyền truy cập các virtual host cần thiết. Có thể làm bằng [file definition](../04-policies-and-parameters/04-03-definitions.md#import-on-boot), [công cụ CLI](../01-cli/01-00-cli.md) hoặc [HTTP API](https://www.rabbitmq.com/docs/http-api-reference).

Danh sách user loopback được cấu hình qua mục `loopback_users` trong [file cấu hình](../02-configuration/02-00-configure.md#configuration-files). Theo mặc định nó có một mục: user `guest`, có thông tin đăng nhập mặc định ai cũng biết.

> **Nguy hiểm (danger)**
>
> Có thể cho phép user `guest` kết nối từ máy khác bằng cách đặt khóa cấu hình `loopback_users` là `none`.
>
> Rất không nên cho phép connection từ xa với user mặc định có thông tin đăng nhập ai cũng biết: làm vậy sẽ giảm mạnh mức độ bảo mật của cluster.

Một [file cấu hình RabbitMQ](../02-configuration/02-00-configure.md) tối giản cho phép `guest` kết nối từ xa trông như sau:

```ini
# DANGER ZONE!
#
# allowing remote connections for default user is highly discouraged
# as it dramatically decreases the security of the cluster. Delete the default user
# instead and create a new one with generated secure credentials, or use JWT tokens,
# or x.509 certificates for clients to authenticate themselves
loopback_users = none
```

<a id="user-management"></a>
## Quản lý user và quyền (Managing Users and Permissions)

Có thể quản lý user và quyền bằng [công cụ CLI](../01-cli/01-00-cli.md) và import definition (trình bày bên dưới).

<a id="passwords-and-shell-escaping"></a>
### Trước khi bắt đầu: escape trong shell và mật khẩu được sinh ra (Before We Start: Shell Escaping and Generated Passwords)

Một thực hành bảo mật phổ biến là sinh mật khẩu phức tạp, thường gồm các ký tự không phải chữ và số. Cách làm này hoàn toàn áp dụng được cho user RabbitMQ.

Shell (`bash`, `zsh`, v.v.) hiểu một số ký tự (`!`, `?`, `&`, `^`, `"`, `'`, `*`, `~`, và các ký tự khác) là ký tự điều khiển.

Khi chỉ định mật khẩu trên dòng lệnh cho `rabbitmqctl add_user`, `rabbitmqctl change_password` và các lệnh khác nhận mật khẩu, phải escape các ký tự điều khiển đó theo đúng shell đang dùng. Nếu escape sai, lệnh sẽ thất bại, hoặc công cụ CLI của RabbitMQ nhận được giá trị khác từ shell.

Khi sinh mật khẩu sẽ được truyền trên dòng lệnh, an toàn nhất là dùng giá trị dài (chẳng hạn 40 tới 100 ký tự) gồm chữ và số, với rất ít loại ký hiệu (ví dụ `:`, `=`).

Khi tạo user qua [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) mà không dùng shell (ví dụ không dùng `curl`), giới hạn về ký tự điều khiển không áp dụng. Tuy nhiên có thể cần quy tắc escape khác tùy ngôn ngữ lập trình được dùng.

### Thêm user (Adding a User)

Để thêm user, dùng `rabbitmqctl add_user` hoặc `rabbitmqadmin users declare`. Cả hai có nhiều cách chỉ định [mật khẩu](./03-01-passwords.md):

**rabbitmqctl với bash**

```bash
# will prompt for password, only use this option interactively
rabbitmqctl add_user "username"

# Password is provided via standard input.
# Note that certain characters such as !, &, $, #, and so on must be escaped to avoid
# special interpretation by the shell.
echo '2a55f70a841f18b97c3a7db939b7adc9e34a0f1b' | rabbitmqctl add_user 'username'

# Password is provided as a command line argument.
# Note that certain characters such as !, &, $, #, and so on must be escaped to avoid
# special interpretation by the shell.
rabbitmqctl add_user 'username' '2a55f70a841f18b97c3a7db939b7adc9e34a0f1b'

# This example uses a salted password hash instead of a plaintext value.
# To produce a salted hash of a password, use
# 'rabbitmqctl hash_password "my-secret-password"'
rabbitmqctl add_user --pre-hashed-password 'username' '{value produced by "rabbitmqctl hash_password"}'
```

**rabbitmqadmin với bash**

```bash
# Password is provided as a command line argument.
# Note that certain characters such as !, &, $, #, and so on must be escaped to avoid
# special interpretation by the shell.
rabbitmqadmin users declare \
    --name 'username' \
    --password '2a55f70a841f18b97c3a7db939b7adc9e34a0f1b'

# This exampel uses a salted password hash instead of a plaintext value.
# To produce a salted hash of a password, use
# 'rabbitmqadmin passwords salt_and_hash "my-secret-password"'
rabbitmqadmin users declare \
    --name 'username' \
    --password-hash "{value producted by 'rabbitmqadmin passwords salt_and_hash'}"
```

**rabbitmqctl với PowerShell**

```PowerShell
# password is provided as a command line argument
rabbitmqctl.bat add_user 'username' '9a55f70a841f18b97c3a7db939b7adc9e34a0f1d'

# passwords with special characters must be quoted correctly
rabbitmqctl.bat add_user 'username' '"w63pnZ&LnYMO(t"'

# This example uses a salted password hash instead of a plaintext value.
# To produce a salted hash of a password, use
# 'rabbitmqctl.bat hash_password "my-secret-password"'
rabbitmqctl.bat add_user --pre-hashed-password 'username' '{value produced by "rabbitmqctl.bat hash_password"}'
```

**rabbitmqadmin với PowerShell**

```PowerShell
# Password is provided as a command line argument.
# Passwords with special characters must be quoted correctly.
rabbitmqadmin.exe users declare ^
    --name "username" ^
    --password "9a55f70a841f18b97c3a7db939b7adc9e34a0f1d"

# This exampel uses a salted password hash instead of a plaintext value.
# To produce a salted hash of a password, use
# 'rabbitmqadmin.exe passwords salt_and_hash "my-secret-password"'
rabbitmqadmin.exe users declare ^
    --name "username" ^
    --password-hash "{value producted by 'rabbitmqadmin.exe passwords salt_and_hash'}"
```

**cmd**

```batch
rem password is provided as a command line argument
rabbitmqctl.bat add_user "username" "9a55f70a841f18b97c3a7db939b7adc9e34a0f1d"

rem passwords with special characters must be quoted correctly
rabbitmqctl.bat add_user "username" "w63pnZ&LnYMO(t"
```

User mới thêm phải được [cấp quyền](#grant-permissions) cho một hoặc nhiều virtual host, nếu không connection của nó sẽ bị từ chối.

### Liệt kê user (Listing Users)

Để liệt kê user trong cluster, dùng `rabbitmqctl list_users` hoặc `rabbitmqadmin users list`:

**rabbitmqctl với bash**

```bash
rabbitmqctl list_users
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin users list
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat list_users
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe users list
```

### Xóa user (Deleting a User)

Để xóa user, dùng `rabbitmqctl delete_user` hoặc `rabbitmqadmin users delete`:

**rabbitmqctl với bash**

```bash
rabbitmqctl delete_user 'username'
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin users delete --name 'username'
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat delete_user 'username'
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe users delete --name "username"
```

<a id="grant-permissions"></a>
### Cấp quyền cho user (Granting Permissions to a User)

Để cấp [quyền](#authorisation) cho user trong một [virtual host](../02-configuration/02-03-vhosts.md), dùng `rabbitmqctl set_permissions` hoặc `rabbitmqadmin declare permissions`:

**rabbitmqctl với bash**

```bash
# First ".*" for configure permission on every entity
# Second ".*" for write permission on every entity
# Third ".*" for read permission on every entity
rabbitmqctl set_permissions -p "custom-vhost" "username" ".*" ".*" ".*"
```

**rabbitmqadmin với bash**

```bash
# Grant full permissions to a user in a virtual host
rabbitmqadmin declare permissions \
    --vhost "custom-vhost" \
    --user "username" \
    --configure ".*" \
    --write ".*" \
    --read ".*"
```

**rabbitmqctl với PowerShell**

```PowerShell
# First ".*" for configure permission on every entity
# Second ".*" for write permission on every entity
# Third ".*" for read permission on every entity
rabbitmqctl.bat set_permissions -p 'custom-vhost' 'username' '.*' '.*' '.*'
```

**rabbitmqadmin với PowerShell**

```PowerShell
# Grant full permissions to a user in a virtual host
rabbitmqadmin.exe declare permissions ^
    --vhost "custom-vhost" ^
    --user "username" ^
    --configure ".*" ^
    --write ".*" ^
    --read ".*"
```

### Xóa quyền của user trong một virtual host (Clearing Permissions of a User in a Virtual Host)

Để thu hồi [quyền](#authorisation) của user trong một [virtual host](../02-configuration/02-03-vhosts.md), dùng `rabbitmqctl clear_permissions` hoặc `rabbitmqadmin delete permissions`:

**rabbitmqctl với bash**

```bash
# Revokes permissions in a virtual host
rabbitmqctl clear_permissions -p "custom-vhost" "username"
```

**rabbitmqadmin với bash**

```bash
# Revokes permissions from a user in a virtual host
rabbitmqadmin delete permissions \
    --vhost "custom-vhost" \
    --user "username"
```

**rabbitmqctl với PowerShell**

```PowerShell
# Revokes permissions in a virtual host
rabbitmqctl.bat clear_permissions -p 'custom-vhost' 'username'
```

**rabbitmqadmin với PowerShell**

```PowerShell
# Revokes permissions from a user in a virtual host
rabbitmqadmin.exe delete permissions ^
    --vhost "custom-vhost" ^
    --user "username"
```

### Cấu hình sẵn quyền mặc định của user cho virtual host mới (Pre-configuring Default User Permissions for New Virtual Hosts)

Có thể cấu hình sẵn quyền mặc định của user trong [`rabbitmq.conf`](../02-configuration/02-00-configure.md) để tự động cấp quyền khi tạo virtual host mới có tên khớp một mẫu.

```ini
## Grants user 'monitoring' access to all virtual hosts
## with certain permissions
default_users.monitoring.vhost_pattern = .*
default_users.monitoring.tags = monitoring
default_users.monitoring.configure = ^$
default_users.monitoring.read = .*
default_users.monitoring.write = ^$
```

Chỉ nên dùng tính năng này để cấp quyền truy cập virtual host cho tài khoản dịch vụ (như công cụ giám sát và tự động hóa).

### Thao tác trên nhiều virtual host (Operations on Multiple Virtual Hosts)

Mọi thao tác quản lý quyền của `rabbitmqctl` và `rabbitmqadmin` chỉ có phạm vi một virtual host. Phải viết script cho các thao tác hàng loạt, với danh sách virtual host lấy từ `rabbitmqctl list_vhosts --silent` hoặc `rabbitmqadmin vhosts list`:

**rabbitmqctl với bash**

```bash
# Assumes a Linux shell.
# Grants a user permissions to all virtual hosts.
for v in $(rabbitmqctl list_vhosts --silent); do rabbitmqctl set_permissions -p $v "a-user" ".*" ".*" ".*"; done
```

**rabbitmqadmin với bash**

```bash
# Assumes a Linux shell.
# Grants a user permissions to all virtual hosts using rabbitmqadmin.
# Note: this example assumes rabbitmqadmin vhosts list outputs one vhost name per line
for v in $(rabbitmqadmin vhosts list --quiet | awk '{print $1}' | tail -n +2); do
  rabbitmqadmin declare permissions --vhost "$v" --user "a-user" --configure ".*" --write ".*" --read ".*"
done
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat list_vhosts --silent | %{ rabbitmqctl.bat set_permissions -p $_ 'a-user' '.*' '.*' '.*' }
```

**rabbitmqadmin với PowerShell**

```PowerShell
# Grants a user permissions to all virtual hosts using rabbitmqadmin
# This approach uses rabbitmqctl for vhost listing as it's more straightforward for scripting
rabbitmqctl.bat list_vhosts --silent | %{ rabbitmqadmin.exe declare permissions --vhost $_ --user 'a-user' --configure '.*' --write '.*' --read '.*' }
```

<a id="seeding"></a>
## Tạo sẵn user và quyền (Seeding (Pre-creating) Users and Permissions)

[Môi trường production](../09-operations/09-04-production-checklist.md) thường cần cấu hình sẵn (seed) một số virtual host, user và quyền.

Có vài cách làm:

 * Dùng [công cụ CLI](../01-cli/01-00-cli.md)
 * [Export definition rồi import khi node khởi động](../04-policies-and-parameters/04-03-definitions.md) (khuyến nghị)
 * Ghi đè [thông tin đăng nhập mặc định](#default-state) trong (các) file cấu hình

### Công cụ CLI (CLI Tools)

Xem phần [Quản lý user](#user-management).

### Import definition khi node khởi động (Definition Import at Node Boot Time)

Quy trình này gồm các bước sau:

 * Dựng một node tạm và tạo virtual host, user, quyền, v.v. cần thiết bằng công cụ CLI
 * Export definition ra file definition
 * Bỏ các phần không liên quan trong file
 * Cấu hình node để import file khi khởi động hoặc sau đó

Xem thêm [import definition khi node khởi động](../04-policies-and-parameters/04-03-definitions.md#import-on-boot) trong hướng dẫn về definition.

### Import definition sau khi node khởi động (Definition Import After Node Boot)

Xem [import definition sau khi node khởi động](../04-policies-and-parameters/04-03-definitions.md#import) trong hướng dẫn về definition.

### Ghi đè thông tin đăng nhập của user mặc định (Override Default User Credentials)

Có thể dùng hai tùy chọn cấu hình để ghi đè thông tin đăng nhập của user mặc định. User này chỉ được tạo **khi node khởi động lần đầu**, nên các tùy chọn phải có trong file cấu hình trước lần khởi động đầu tiên.

Các thiết lập là:

```ini
# default is "guest", and its access is limited to localhost only.
# See ./access-control#default-state
default_user = a-user
# default is "guest"
default_pass = 768a852ed69ce916fa7faa278c962de3e4275e5f
```

Như mọi giá trị trong [`rabbitmq.conf`](../02-configuration/02-00-configure.md#config-file), ký tự `#` bắt đầu một chú thích, nên phải tránh ký tự này trong thông tin đăng nhập được sinh ra.

Cũng có thể mã hóa thông tin đăng nhập của user mặc định. Chủ đề này được trình bày chi tiết hơn ở [Mã hóa giá trị cấu hình](../02-configuration/02-00-configure.md#configuration-encryption).

<a id="authorisation"></a>
## Phân quyền: quyền hoạt động thế nào (Authorisation: How Permissions Work)

Khi client RabbitMQ thiết lập connection tới server và [xác thực](#authentication), nó chỉ định virtual host muốn thao tác. Tầng kiểm soát truy cập đầu tiên được áp dụng tại đây: server kiểm tra xem user có quyền nào truy cập virtual host không, nếu không thì từ chối kết nối.

Tài nguyên, tức exchange và queue, là các thực thể có tên bên trong một virtual host; cùng một tên chỉ các tài nguyên khác nhau ở các virtual host khác nhau. Tầng kiểm soát truy cập thứ hai được áp dụng khi thực hiện một số thao tác trên tài nguyên.

RabbitMQ phân biệt các thao tác `configure`, `write` và `read` trên tài nguyên. Thao tác `configure` tạo hoặc hủy tài nguyên, hoặc thay đổi hành vi của chúng. Thao tác `write` đưa message vào tài nguyên. Thao tác `read` lấy message từ tài nguyên.

Để thực hiện một thao tác trên tài nguyên, user phải được cấp quyền phù hợp.

**AMQP 0-9-1**

Bảng sau cho thấy cần quyền gì trên loại tài nguyên nào với mọi lệnh AMQP 0-9-1 có kiểm tra quyền.

| Thao tác AMQP 0-9-1 | | configure | write | read |
|---|---|---|---|---|
| exchange.declare | | exchange | | |
| exchange.declare | (với [AE](../../how-to-use-rabbitmq/01-publishing-messages/01-07-ae.md)) | exchange | exchange (AE) | exchange |
| exchange.delete | | exchange | | |
| queue.declare | | queue | | |
| queue.declare | (với [DLX](../../how-to-use-rabbitmq/03-queues/03-06-dlx.md)) | queue | exchange (DLX) | queue |
| queue.delete | | queue | | |
| exchange.bind | | | exchange (đích) | exchange (nguồn) |
| exchange.unbind | | | exchange (đích) | exchange (nguồn) |
| queue.bind | | | queue | exchange |
| queue.unbind | | | queue | exchange |
| basic.publish | | | exchange | |
| basic.get | | | | queue |
| basic.consume | | | | queue |
| queue.purge | | | | queue |

<a id="passive-declarations"></a>
#### Về khai báo thụ động (On Passive Declarations)

Khai báo thụ động (`exchange.declare` và `queue.declare` với trường `passive` đặt là `true`) thường được client dùng để xác minh một tài nguyên tồn tại trước khi dùng, mà không sửa đổi gì.

Từ RabbitMQ `4.3.1`, khai báo thụ động đòi hỏi user có **ít nhất một quyền** trên tài nguyên đích (exchange hoặc queue). Bất kỳ quyền nào trong `configure`, `write` hay `read` đều đủ; khác với khai báo không thụ động, vốn đòi hỏi đúng quyền `configure` vì nó khai báo (lại) tài nguyên.

**AMQP 1.0**

Bảng sau cho thấy cần quyền gì trên loại tài nguyên nào với mọi lệnh AMQP 1.0 có kiểm tra quyền.

| Thao tác AMQP | | configure | write | read |
|---|---|---|---|---|
| khai báo exchange | | exchange | | |
| khai báo exchange | với [AE](../../how-to-use-rabbitmq/01-publishing-messages/01-07-ae.md) | exchange | exchange (AE) | exchange |
| xóa exchange | | exchange | | |
| bind exchange với exchange | | | exchange (đích) | exchange (nguồn) |
| unbind exchange khỏi exchange | | | exchange (đích) | exchange (nguồn) |
| khai báo queue | | queue | | |
| khai báo queue | với [DLX](../../how-to-use-rabbitmq/03-queues/03-06-dlx.md) | queue | exchange (DLX) | queue |
| xóa queue | | queue | | |
| xóa sạch queue (purge) | | | | queue |
| bind queue với exchange | | | queue | exchange |
| unbind queue khỏi exchange | | | queue | exchange |
| lấy thông tin queue (get) | | | | |
| attach (bên gửi) | địa chỉ exchange | | exchange | |
| attach (bên gửi) | địa chỉ queue | | exchange (amq.default) | |
| attach (bên nhận) | | | | queue |

**MQTT**

Giao thức MQTT không có khái niệm exchange, queue và binding. MQTT plugin được xây trên giao thức AMQP và dùng cùng hệ thống quyền. Đọc thêm ở [hướng dẫn MQTT plugin](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md).

Bảng sau cho thấy cần quyền gì trên loại tài nguyên nào với mọi lệnh MQTT có kiểm tra quyền.

| Thao tác MQTT | | configure | write | read |
|---|---|---|---|---|
| SUBSCRIBE | | queue | queue | exchange |
| PUBLISH | | | amq.topic | |
| PUBLISH | exchange không mặc định | | exchange | |

Thao tác `PUBLISH` cũng phải qua [phân quyền theo topic](#topic-authorisation).

Quyền được biểu diễn bằng bộ ba biểu thức chính quy, mỗi biểu thức cho configure, write và read, theo từng vhost. User được cấp quyền tương ứng cho thao tác trên mọi tài nguyên có tên khớp biểu thức chính quy.

Ví dụ, bảng trên cho thấy thao tác giao thức `queue.bind` đòi hỏi quyền `write` trên `queue` đích và quyền `read` trên `exchange` đích.

Nói cách khác, để cho phép user bind queue tên `queueA` với exchange tên `exchangeB`, biểu thức chính quy của quyền `write` (cho đúng virtual host) phải khớp `queueA`, và biểu thức của quyền `read` phải khớp `exchangeB`.

Để tiện, RabbitMQ ánh xạ tên rỗng của default exchange trong AMQP 0-9-1 thành 'amq.default' khi kiểm tra quyền.

Biểu thức chính quy `'^$'`, tức chỉ khớp chuỗi rỗng, bao phủ mọi tài nguyên và thực tế ngăn user thực hiện bất kỳ thao tác nào. Tên tài nguyên có sẵn của AMQP 0-9-1 có tiền tố `amq.` và tên do server sinh ra có tiền tố `amq.gen`.

Ví dụ, `'^(amq\\.gen.*|amq\\.default)$'` cho user truy cập các tên do server sinh ra và default exchange. Chuỗi rỗng `''` đồng nghĩa với `'^$'` và hạn chế quyền theo đúng cách đó.

RabbitMQ có thể [cache](./03-15-auth-cache-backend.md) kết quả kiểm tra quyền truy cập theo từng connection hoặc từng channel. Vì vậy thay đổi quyền của user có thể chỉ có hiệu lực khi user kết nối lại.

Xem chi tiết về cách thiết lập kiểm soát truy cập ở phần [Quản lý user](#user-management) cũng như [trang man của rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8).

<a id="user-tags"></a>
### Tag của user và quyền truy cập management UI (User Tags and Management UI Access)

Ngoài các quyền ở trên, user có thể có các tag đi kèm. Hiện chỉ có quyền truy cập management UI được điều khiển bằng tag.

Tag được quản lý bằng [rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#set_user_tags). Theo mặc định, user mới tạo không có tag nào.

Xem [hướng dẫn management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#permissions) để biết các tag được hỗ trợ và cách chúng giới hạn quyền truy cập management UI.

<a id="topic-authorisation"></a>
## Phân quyền theo topic (Topic Authorisation)

RabbitMQ hỗ trợ phân quyền theo topic cho topic exchange. Routing key của message được publish vào topic exchange được xét tới khi phân quyền publish (ví dụ trong backend phân quyền mặc định của RabbitMQ, routing key được so với một biểu thức chính quy để quyết định message có được định tuyến tiếp hay không). Phân quyền theo topic nhắm tới các giao thức như STOMP và MQTT, vốn xoay quanh topic và dùng topic exchange bên dưới.

Phân quyền theo topic là một tầng bổ sung trên các kiểm tra hiện có cho publisher. Publish message vào exchange kiểu topic sẽ qua cả kiểm tra `basic.publish` lẫn kiểm tra routing key. Kiểm tra sau không bao giờ được gọi nếu kiểm tra trước từ chối.

Cũng có thể áp dụng phân quyền theo topic cho consumer của topic. Lưu ý rằng nó hoạt động khác nhau với từng giao thức. Khái niệm này chỉ thật sự có ý nghĩa với các giao thức hướng topic như MQTT và STOMP. Ví dụ trong AMQP 0-9-1, consumer tiêu thụ từ queue nên áp dụng quyền tài nguyên thông thường. Ngoài ra với AMQP 0-9-1, binding key giữa một topic exchange AMQP 0-9-1 và một queue/exchange được kiểm tra theo quyền topic đã cấu hình, nếu có. Để biết thêm cách RabbitMQ xử lý phân quyền cho topic, xem hướng dẫn [STOMP](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md) và [MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md).

Khi dùng backend phân quyền mặc định, publish vào topic exchange hoặc tiêu thụ từ topic luôn được phép nếu không định nghĩa quyền topic nào (như ở bản cài RabbitMQ mới). Với backend này, phân quyền theo topic là tùy chọn: bạn không cần phê duyệt exchange nào. Vì vậy, để dùng phân quyền theo topic, bạn cần chủ động bật và định nghĩa quyền topic cho một hoặc nhiều exchange. Xem chi tiết ở [trang man của rabbitmqctl](https://www.rabbitmq.com/docs/man/rabbitmqctl.8).

Backend phân quyền nội bộ (mặc định) hỗ trợ thay thế biến trong mẫu quyền. Ba biến được hỗ trợ là `username`, `vhost` và `client_id`. Lưu ý rằng `client_id` chỉ áp dụng cho MQTT. Ví dụ, nếu `tonyg` là user đang kết nối, quyền `^{username}-.*` được mở rộng thành `^tonyg-.*`

Nếu dùng backend phân quyền khác (ví dụ [LDAP](./03-14-ldap.md), [HTTP](https://github.com/rabbitmq/rabbitmq-server/tree/v4.1.x/deps/rabbitmq_auth_backend_http), [OAuth 2](./03-02-oauth2.md)), hãy xem tài liệu của backend đó.

Nếu dùng backend phân quyền tùy chỉnh, phân quyền theo topic được áp dụng bằng cách hiện thực callback `check_topic_access` của behavior `rabbit_authz_backend`.

<a id="revoke"></a>
## Thu hồi quyền truy cập và xoay vòng thông tin đăng nhập (Revoking User Access and Credential Rotation)

### Thu hồi quyền truy cập của user (Revoking User Access)

Để thu hồi quyền truy cập của user, quy trình được khuyến nghị là [xóa user](#user-management). Mọi connection đang mở của user bị xóa sẽ bị đóng.

Cũng có thể xóa quyền của user, nhưng việc đó không ảnh hưởng tới các connection đang mở. Connection dùng cache thao tác phân quyền, nên thao tác của client rồi cũng sẽ bị từ chối. Khoảng thời gian đó tùy [backend phân quyền](#backends) được dùng.

### Xoay vòng thông tin đăng nhập (Credential Rotation)

Xoay vòng thông tin đăng nhập của user lưu trong kho dữ liệu nội bộ thường gồm các bước sau:

 * [Đổi mật khẩu user](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#change_password) bằng công cụ CLI, hoặc cập nhật bằng endpoint [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `PUT /api/users/{user}`
 * Dùng `rabbitmqctl close_all_user_connections` hoặc `rabbitmqctl close_all_connections` để đóng mọi connection hiện có
 * Bảo đảm ứng dụng nhận được thông tin đăng nhập mới và kết nối lại, ví dụ bằng cách khởi động lại chúng

Khi nghi ngờ lộ thông tin đăng nhập, có thể dùng quy trình xoay vòng kỹ hơn:

 * Đánh giá quyền của user và [lấy file definition đầy đủ của cluster](../04-policies-and-parameters/04-03-definitions.md)
 * [Xóa user](#user-management), nhờ đó thu hồi quyền truy cập và đóng mọi connection đã dùng thông tin đăng nhập đó
 * Thêm lại user với mật khẩu mới được sinh ra
 * Cấp lại cho user quyền truy cập mọi virtual host trước đây
 * Bảo đảm ứng dụng nhận được thông tin đăng nhập mới và kết nối lại, ví dụ bằng cách khởi động lại chúng

Với [backend xác thực](#backends) bên ngoài như [LDAP](./03-14-ldap.md), tài khoản user được quản lý bên ngoài RabbitMQ, nên việc xoay vòng thông tin đăng nhập cũng diễn ra bên ngoài RabbitMQ.

<a id="backends"></a>
## Backend xác thực và phân quyền (Authentication and Authorisation Backends)

Xác thực và phân quyền có thể thay thế (pluggable). Plugin có thể cung cấp hiện thực của:

 * backend xác thực ("authn"): xác định danh tính client và quyết định client có được phép kết nối không
 * backend phân quyền ("authz"): xác định client đã được nhận diện (xác thực) có được phép thực hiện một thao tác không

Một plugin có thể và thường cung cấp cả hai backend. RabbitMQ có [các plugin có sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) sau, cung cấp cả backend xác thực lẫn phân quyền:

* [LDAP](./03-14-ldap.md)
* [HTTP](https://github.com/rabbitmq/rabbitmq-server/tree/v3.13.x/deps/rabbitmq_auth_backend_http)

Các plugin có sẵn sau cung cấp hiện thực backend phân quyền:

* [OAuth2](./03-02-oauth2.md)

Một số plugin, như [plugin dải IP nguồn](https://github.com/gotthardp/rabbitmq-auth-backend-ip-range), cũng chỉ cung cấp backend phân quyền.

Khi đó xác thực được cho là do cơ sở dữ liệu nội bộ, LDAP, v.v. đảm nhận.

Có thể [kết hợp](#combined-backends) một [backend cache](./03-15-auth-cache-backend.md) đặc biệt với các backend khác để giảm đáng kể tải mà chúng gây ra cho dịch vụ bên ngoài, như server LDAP hoặc HTTP.

<a id="combined-backends"></a>
### Kết hợp các backend (Combining Backends)

Có thể dùng nhiều backend cho `authn` hoặc `authz` bằng khóa cấu hình `auth_backends`. Khi dùng nhiều backend xác thực, kết quả dương tính đầu tiên mà một backend trong chuỗi trả về được coi là kết quả cuối cùng. Không nên nhầm điều này với backend hỗn hợp (ví dụ dùng LDAP để xác thực và backend nội bộ để phân quyền).

Ví dụ sau cấu hình RabbitMQ chỉ dùng backend nội bộ (và là mặc định):

```ini
# rabbitmq.conf
#
# 1 here is a backend name. It can be anything.
# Since we only really care about backend
# ordering, we use numbers throughout this guide.
#
# "internal" is an alias for rabbit_auth_backend_internal
auth_backends.1 = internal
```

Ví dụ trên dùng bí danh `internal` cho `rabbit_auth_backend_internal`. Có các bí danh sau:

 * `internal` cho `rabbit_auth_backend_internal`
 * `ldap` cho `rabbit_auth_backend_ldap` (từ [LDAP plugin](./03-14-ldap.md))
 * `oauth` hoặc `oauth2` cho `rabbit_auth_backend_oauth2` (từ [OAuth 2.0 plugin](./03-02-oauth2.md))
 * `http` cho `rabbit_auth_backend_http` (từ [HTTP auth backend plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_backend_http))
 * `dummy` cho `rabbit_auth_backend_dummy`

Với plugin không có bí danh, phải dùng tên module đầy đủ (không phải tên plugin!):

```ini
# note that the module name begins with a "rabbit_", not "rabbitmq_", like plugin
# names usually do
auth_backends.1 = rabbit_auth_backend_ip_range
```

Khi dùng plugin của bên thứ ba, cần cung cấp tên module đầy đủ.

Ví dụ sau cấu hình RabbitMQ dùng [backend LDAP](./03-14-ldap.md) cho cả xác thực lẫn phân quyền. Cơ sở dữ liệu nội bộ sẽ không được tra cứu:

```ini
auth_backends.1 = ldap
```

Ví dụ sau kiểm tra LDAP trước, rồi chuyển sang cơ sở dữ liệu nội bộ nếu không xác thực được user qua LDAP:

```ini
auth_backends.1 = ldap
auth_backends.2 = internal
```

Giống trên nhưng chuyển sang [backend HTTP](https://github.com/rabbitmq/rabbitmq-server/tree/v3.13.x/deps/rabbitmq_auth_backend_http):

```ini
# rabbitmq.conf
#
auth_backends.1 = ldap
# uses module name instead of a short alias, "http"
auth_backends.2 = rabbit_auth_backend_http

# See HTTP backend docs for details
auth_http.user_path = http://my-authenticator-app/auth/user
auth_http.vhost_path = http://my-authenticator-app/auth/vhost
auth_http.resource_path = http://my-authenticator-app/auth/resource
auth_http.topic_path = http://my-authenticator-app/auth/topic
```

Ví dụ sau cấu hình RabbitMQ dùng cơ sở dữ liệu nội bộ để xác thực và [backend dải IP nguồn](https://github.com/gotthardp/rabbitmq-auth-backend-ip-range) để phân quyền:

```ini
# rabbitmq.conf
#
auth_backends.1.authn = internal
# uses module name because this backend is from a 3rd party
auth_backends.1.authz = rabbit_auth_backend_ip_range
```

Ví dụ sau cấu hình RabbitMQ dùng [backend LDAP](./03-14-ldap.md) để xác thực và backend nội bộ để phân quyền:

```ini
# rabbitmq.conf
#
auth_backends.1.authn = ldap
auth_backends.1.authz = internal
```

Ví dụ dưới đây khá nâng cao. Nó kiểm tra LDAP trước. Nếu tìm thấy user trong LDAP, mật khẩu được kiểm tra với LDAP, và các kiểm tra phân quyền sau đó được thực hiện với cơ sở dữ liệu nội bộ (vì vậy user trong LDAP cũng phải tồn tại trong cơ sở dữ liệu nội bộ, nhưng không cần mật khẩu ở đó). Nếu không tìm thấy user trong LDAP, lần thử thứ hai chỉ dùng cơ sở dữ liệu nội bộ:

```ini
# rabbitmq.conf
#
auth_backends.1.authn = ldap
auth_backends.1.authz = internal
auth_backends.2       = internal
```

<a id="mechanisms"></a>
## Cơ chế xác thực (Authentication Mechanisms)

RabbitMQ hỗ trợ nhiều cơ chế xác thực SASL. Có bốn cơ chế có sẵn trong server: `PLAIN`, `AMQPLAIN`, `ANONYMOUS` và `RABBIT-CR-DEMO`, và một cơ chế, `EXTERNAL`, có dưới dạng [plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl).

Plugin có thể cung cấp thêm cơ chế xác thực. Xem [hướng dẫn phát triển plugin](https://www.rabbitmq.com/plugin-development) để biết về việc phát triển plugin nói chung.

<a id="available-mechanisms"></a>
### Các cơ chế xác thực có sẵn (Built-in Authentication Mechanisms)

Các cơ chế có sẵn là:

| Cơ chế | Mô tả |
|---|---|
| PLAIN | Xác thực SASL PLAIN. Được bật theo mặc định trong server và client RabbitMQ, và là mặc định của phần lớn client khác. |
| AMQPLAIN | Phiên bản không chuẩn của PLAIN, giữ lại để tương thích ngược. Được bật theo mặc định trong server RabbitMQ. |
| ANONYMOUS | Cơ chế này được bật theo mặc định, cho phép client ẩn danh kết nối mà không cần thông tin đăng nhập. RabbitMQ sẽ xác thực và phân quyền client nội bộ bằng thông tin đăng nhập cấu hình trong `anonymous_login_user` và `anonymous_login_pass` (cả hai mặc định là `guest`). Nói cách khác, mọi client chưa xác thực đều có thể kết nối và hành động với tư cách `anonymous_login_user` đã cấu hình. **Với môi trường production, hãy bỏ cơ chế này.** Xem [Hướng dẫn triển khai](../09-operations/09-04-production-checklist.md#anonymous-login). |
| EXTERNAL | Xác thực diễn ra bằng cơ chế ngoài luồng như [xác minh chứng chỉ x509 của phía đối diện](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_mechanism_ssl), dải địa chỉ IP của client, hoặc tương tự. Các cơ chế như vậy thường do plugin của RabbitMQ cung cấp. |
| RABBIT-CR-DEMO | Cơ chế không chuẩn minh họa xác thực kiểu thách thức-phản hồi. Cơ chế này có mức bảo mật tương đương `PLAIN`, và **không** được bật theo mặc định trong server RabbitMQ. |

<a id="server-mechanism-configuration"></a>
### Cấu hình cơ chế ở server (Mechanism Configuration in the Server)

Khóa cấu hình `auth_mechanisms` quyết định những cơ chế đã cài nào được đưa ra cho client kết nối.

Biến này phải là danh sách các giá trị tương ứng với tên cơ chế, ví dụ danh sách sau

``` ini
auth_mechanisms.1 = PLAIN
auth_mechanisms.2 = AMQPLAIN
auth_mechanisms.3 = ANONYMOUS
```

được dùng theo mặc định.

Các cơ chế của server được xếp theo thứ tự ưu tiên giảm dần. Xem tài liệu về [file cấu hình](../02-configuration/02-00-configure.md#configuration-files).

<a id="client-mechanism-configuration"></a>
### Cấu hình cơ chế ở client (Mechanism Configuration in the Client)

Ứng dụng phải chủ động chọn dùng cơ chế xác thực khác, như `EXTERNAL`.

<a id="client-mechanism-configuration-java"></a>
#### Cấu hình cơ chế trong Java (Mechanism Configuration in Java)

Theo mặc định, Java client không dùng package `javax.security.sasl`, vì nó có thể khó lường trên các JDK không phải của Oracle và hoàn toàn không có trên Android. Có một hiện thực SASL riêng của RabbitMQ, cấu hình qua interface `SaslConfig`. Class `DefaultSaslConfig` được cung cấp để cấu hình SASL tiện hơn trong trường hợp phổ biến. Class `JDKSaslConfig` đóng vai trò cầu nối tới `javax.security.sasl`.

`ConnectionFactory.getSaslConfig()` và `ConnectionFactory.setSaslConfig(SaslConfig)` là các method chính để tương tác với cơ chế xác thực.

<a id="client-mechanism-configuration-dotnet"></a>
#### Cấu hình cơ chế trong .NET (Mechanism Configuration in .NET)

.NET client có hiện thực cơ chế SASL riêng, dựa trên các interface `AuthMechanism` và `AuthMechanismFactory`. Thuộc tính `ConnectionFactory.AuthMechanisms` là danh sách factory của cơ chế xác thực theo thứ tự ưu tiên.

<a id="client-mechanism-configuration-erlang"></a>
#### Cấu hình cơ chế trong Erlang (Mechanism Configuration in Erlang)

Erlang client có hiện thực cơ chế SASL riêng trong module `amqp_auth_mechanisms`. Có thể cung cấp cho record `#amqp_params{}` một danh sách hàm xác thực theo thứ tự ưu tiên cho các connection mạng.

<a id="troubleshooting-authn"></a>
## Xử lý sự cố xác thực (Troubleshooting Authentication)

Phần này trình bày vài vấn đề rất thường gặp liên quan tới xác thực. Với lỗi phân quyền (quyền), xem [phần khác bên dưới](#troubleshooting-authz).

> **Mẹo (tip)**
>
> Xem [log của server](../02-configuration/02-02-logging.md) là cực kỳ quan trọng khi điều tra vấn đề liên quan tới xác thực.

### Thông tin đăng nhập sai (Incorrect Permissions)

> *Ghi chú của người dịch:* tiêu đề gốc là "Incorrect Permissions" (quyền sai), nhưng nội dung nói về thông tin đăng nhập sai.

Một lần xác thực thất bại, tức khi client chỉ định sai thông tin đăng nhập, sẽ tạo ra [thông điệp log của server](../02-configuration/02-02-logging.md) trông như sau:

```ini
2019-03-25 12:28:19.047 [info] <0.1613.0> accepting AMQP connection <0.1613.0> (127.0.0.1:63839 -> 127.0.0.1:5672)
2019-03-25 12:28:19.056 [error] <0.1613.0> Error on AMQP connection <0.1613.0> (127.0.0.1:63839 -> 127.0.0.1:5672, state: starting):
PLAIN login refused: user 'user2' - invalid credentials
2019-03-25 12:28:22.057 [info] <0.1613.0> closing AMQP connection <0.1613.0> (127.0.0.1:63839 -> 127.0.0.1:5672)
```

Xác thực thất bại trên connection [xác thực bằng chứng chỉ X.509](#authentication) được ghi log khác. Xem chi tiết ở [hướng dẫn xử lý sự cố TLS](../06-networking/06-04-troubleshooting-ssl.md).

Có thể dùng [rabbitmqctl authenticate_user](../01-cli/01-00-cli.md) để thử xác thực một cặp username và password:

**rabbitmqctl với bash**

```bash
rabbitmqctl authenticate_user "a-username" "a/password"
```

**rabbitmqctl với PowerShell**

```PowerShell
# note that double quotes are required due to the & character
rabbitmqctl.bat authenticate_user 'a-username' '"a/p&assword"'
```

Nếu xác thực thành công, lệnh thoát với mã 0. Nếu thất bại, lệnh thoát với mã khác 0 và in thông báo lỗi.

`rabbitmqctl authenticate_user` dùng connection giao tiếp giữa CLI và node để thử xác thực cặp username/password với một endpoint API nội bộ. Connection này được giả định là tin cậy. Nếu không phải vậy, có thể [mã hóa lưu lượng của nó bằng TLS](../07-clustering/07-04-clustering-ssl.md).

### Connection của user mặc định từ máy khác bị từ chối (Default User's Connection From Remote Hosts are Refused)

> **Nguy hiểm (danger)**
>
> [User mặc định không thể kết nối từ máy khác](#loopback-users) là có lý do. Cho phép các connection như vậy có thể giảm mạnh mức độ bảo mật của cluster. Hãy cân nhắc tạo [user riêng với thông tin đăng nhập được sinh ra](#user-management) cho mọi cluster production.

Nếu thông tin đăng nhập được báo là đúng, connection từ localhost thành công nhưng connection từ xa thất bại, thì vấn đề là [giới hạn kết nối của user mặc định](#loopback-users).

Trong trường hợp này, lỗi trông như sau:

```
2024-08-24 17:28:32.153698-04:00 [error] <0.1567.0> PLAIN login refused: user 'guest' can only connect via localhost
```

Phải [tạo](#user-management) một user riêng với thông tin đăng nhập được sinh ra cho các client (gồm [shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) và [link federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md)) kết nối từ máy khác.

### Thông báo xác thực thất bại trong AMQP 0-9-1 (Authentication Failure Notifications in AMQP 0-9-1)

Theo đặc tả AMQP 0-9-1, khi xác thực thất bại, server nên đóng connection TCP ngay. Tuy nhiên với RabbitMQ, client có thể chủ động chọn nhận thông báo cụ thể hơn bằng phần mở rộng [thông báo xác thực thất bại](./03-16-auth-notification.md) của AMQP 0-9-1. Các thư viện client hiện đại hỗ trợ phần mở rộng này một cách trong suốt với người dùng: không cần cấu hình, và xác thực thất bại sẽ cho ra lỗi trả về, exception hoặc cách báo lỗi khác thấy được trong ngôn ngữ hay môi trường lập trình cụ thể.

<a id="troubleshooting-authz"></a>
## Xử lý sự cố phân quyền (Troubleshooting Authorisation)

> **Mẹo (tip)**
>
> Xem [log của server](../02-configuration/02-02-logging.md) là cực kỳ quan trọng khi điều tra vấn đề liên quan tới phân quyền.

### Thiếu quyền (Missing Permissions)

Tình huống lỗi phân quyền phổ biến nhất là user đã được tạo nhưng chưa được [cấp quyền](#grant-permissions) cho virtual host mà client cố kết nối.

Trong trường hợp này, connection bị từ chối với thông điệp trông như sau:

```ini
2019-03-25 12:26:16.301 [info] <0.1594.0> accepting AMQP connection <0.1594.0> (127.0.0.1:63793 -> 127.0.0.1:5672)
2019-03-25 12:26:16.309 [error] <0.1594.0> Error on AMQP connection <0.1594.0> (127.0.0.1:63793 -> 127.0.0.1:5672, user: 'user2', state: opening):
access to vhost '/' refused for user 'user2'
2019-03-25 12:26:16.310 [info] <0.1594.0> closing AMQP connection <0.1594.0> (127.0.0.1:63793 -> 127.0.0.1:5672, vhost: 'none', user: 'user2')
```

### Quyền không đủ (Insufficient Permissions)

Một tình huống rất phổ biến khác là quyền đã được định nghĩa nhưng [không đủ cho các thao tác mà client cố thực hiện](#authorisation).

Trong trường hợp này connection vẫn được chấp nhận.

Có thể dùng [rabbitmqctl list_permissions](../01-cli/01-00-cli.md) và `rabbitmqadmin users permissions` để xem quyền của user trong một virtual host:

**rabbitmqctl với bash**

```bash
rabbitmqctl list_permissions --vhost /
# => Listing permissions for vhost "/" ...
# => user	configure	write	read
# => user2	.*	.*	.*
# => guest	.*	.*	.*
# => temp-user	.*	.*	.*

rabbitmqctl list_permissions --vhost gw1
# => Listing permissions for vhost "gw1" ...
# => user	configure	write	read
# => guest	.*	.*	.*
# => user2	^user2	^user2	^user2
```

**rabbitmqadmin với bash**

```bash
# List permissions for all users in the default virtual host
rabbitmqadmin users permissions --vhost /

# List permissions for all users in a specific virtual host
rabbitmqadmin users permissions --vhost gw1
```

**rabbitmqctl với PowerShell**

```PowerShell
rabbitmqctl.bat list_permissions --vhost /
rabbitmqctl.bat list_permissions --vhost gw1
```

**rabbitmqadmin với PowerShell**

```PowerShell
# List permissions for all users in the default virtual host
rabbitmqadmin.exe users permissions --vhost "/"

# List permissions for all users in a specific virtual host
rabbitmqadmin.exe users permissions --vhost "gw1"
```

Lỗi phân quyền (vi phạm quyền) được ghi log với các thông điệp sau:

```ini
2019-03-25 12:30:05.209 [error] <0.1627.0> Channel error on connection <0.1618.0> (127.0.0.1:63881 -> 127.0.0.1:5672, vhost: 'gw1', user: 'user2'), channel 1:
operation queue.declare caused a channel exception access_refused: access to queue 'user3.q1' in vhost 'gw1' refused for user 'user2'
```
