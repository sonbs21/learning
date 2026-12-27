# Backend cache xác thực/phân quyền (Authentication/Authorization Cache Backend)

> Nguồn: <https://www.rabbitmq.com/docs/auth-cache-backend>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Plugin này cho phép cache kết quả của backend xác thực và phân quyền trong khoảng thời gian cấu hình được. Nó không phải backend độc lập mà là tầng cache cho các backend hiện có, như backend có sẵn, [LDAP](./03-14-ldap.md) hoặc [HTTP](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_auth_backend_http). Nó không hữu ích lắm với [backend xác thực và phân quyền](./03-00-access-control.md) có sẵn (nội bộ), nhưng có thể hữu ích với các backend dùng request mạng, như LDAP hoặc HTTP.

Hiện tại cache hết hạn theo thời gian.

<a id="table-of-contents"></a>
## Mục lục (Table of Contents)

 * [Cài đặt](#installation)
 * [Cấu hình backend](#configuration) phân quyền và xác thực
 * [Cấu hình plugin](#basic-configuration)
 * [Cấu hình plugin nâng cao](#advanced-configuration)

<a id="installation"></a>
## Cài đặt (Installation)

Plugin `rabbitmq_auth_backend_cache` có sẵn trong RabbitMQ.

Như mọi plugin, [phải bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) nó trước khi dùng, ví dụ bằng [`rabbitmq-plugins`](../01-cli/01-00-cli.md):

```bash
rabbitmq-plugins enable rabbitmq_auth_backend_cache
```

<a id="configuration"></a>
## Cấu hình backend phân quyền và xác thực (Authorization and Authentication Backend Configuration)

Để cấu hình plugin này cache mọi quyết định phân quyền và xác thực, trước tiên đặt backend cache làm `auth_backends` hoặc một trong số đó, rồi cấu hình backend xác thực nào thực sự được cache.

Ví dụ, để cache request tới backend `http`:

```ini
auth_backends.1 = cache
auth_cache.cached_backend = http

auth_http.http_method = post
```

Có thể dùng các backend khác nhau cho phân quyền và xác thực.

Ví dụ sau cấu hình plugin dùng backend LDAP để xác thực, nhưng backend nội bộ để phân quyền:

```ini 
auth_backends.1 = cache

auth_cache.cached_backend.authn = ldap
auth_cache.cached_backend.authz = internal
```

<a id="basic-configuration"></a>
## Cấu hình cache cơ bản (Basic Cache configuration)

Có thể cấu hình TTL cho các mục cache bằng biến cấu hình `cache_ttl`, tính bằng mili giây. Giá trị mặc định là `15000` mili giây:

```ini 
auth_cache.cached_backend = ldap
auth_cache.cache_ttl = 5000
```

Theo mặc định, quyết định từ chối xác thực và/hoặc phân quyền không được cache, chỉ quyết định chấp nhận được cache. Tuy nhiên có thể thay đổi hành vi này bằng cách đặt `cache_refusals` là `true` như dưới đây:

```ini
auth_cache.cache_refusals = true
```

<a id="advanced-configuration"></a>
## Cấu hình cache nâng cao (Advanced Cache configuration)

Cũng có thể dùng module cache tùy chỉnh để lưu các request đã cache. Module này phải là module Erlang hiện thực behavior `rabbit_auth_cache` và (tùy chọn) định nghĩa hàm `start_link` để khởi động process cache.

Repository này cung cấp một số hiện thực:

* `rabbit_auth_cache_dict` lưu mục cache trong process dictionary nội bộ. Module này chỉ để minh họa, không nên dùng trong production.
* `rabbit_auth_cache_ets` lưu mục cache trong bảng [ETS](https://learnyousomeerlang.com/ets) và dùng bộ hẹn giờ để vô hiệu cache. **Đây là hiện thực mặc định**.
* `rabbit_auth_cache_ets_segmented` lưu mục cache trong nhiều bảng ETS và không xóa từng mục mà dùng một process riêng để thu gom rác.
* `rabbit_auth_cache_ets_segmented_stateless` giống module trước, nhưng dùng tối thiểu trạng thái của `gen_server`, dùng bảng ets để lưu thông tin về các segment.

Để chỉ định module cache, dùng khóa cấu hình `cache_module`. Ví dụ này cấu hình module `rabbit_auth_backend_ets_segmented`.

```ini 
auth_cache.cache_module = rabbit_auth_backend_ets_segmented
```

> *Ghi chú của người dịch:* tên module trong ví dụ (`rabbit_auth_backend_ets_segmented`) khác với tên trong danh sách ở trên (`rabbit_auth_cache_ets_segmented`); nhiều khả năng tên trong danh sách mới đúng.

Khi dùng hiện thực `cache_module` tùy chỉnh, có thể chỉ định `start args` bằng `cache_module_args`. `Start args` phải là danh sách đối số truyền cho hàm `start_link` của module.

Tuy nhiên, chỉ có thể định nghĩa đối số bổ sung cho module cache qua [advanced.config](../02-configuration/02-00-configure.md#advanced-config-file).

```erlang 
[
 {rabbit, [
   %% ...
 ]},

 {rabbitmq_auth_backend_cache, [
    {cache_module, rabbit_auth_backend_ets_segmented},
    {cache_module_args, [10000]}
  ]}
].
```

<a id="how-to-clear-the-cache"></a>
## Cách xóa cache (How to Clear the Cache)

Có thể dùng lệnh `clear_auth_backend_cache` của [`rabbitmqctl`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8) để xóa cache trên mọi node của cluster:

```bash 
rabbitmqctl clear_auth_backend_cache
```
