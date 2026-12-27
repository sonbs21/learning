# Hướng dẫn xử lý sự cố (Troubleshooting Guidance)

> Nguồn: <https://www.rabbitmq.com/docs/troubleshooting>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này cho cái nhìn tổng quan về một số chủ đề liên quan tới xử lý sự cố của các bản cài RabbitMQ và hệ thống dựa trên nhắn tin:

 * [Giám sát và health check](#monitoring)
 * [Logging](#logging)
 * [Cấu hình node](#configuration)
 * [Kết nối của client](#networking)
 * [Xác thực client](#authentication) và phân quyền
 * [Kết nối của công cụ CLI](#cli) và xác thực
 * [Crash dump của runtime](#crash-dumps)
 * [Hình thành cluster](#cluster-formation)
 * [Mức dùng memory của node](#memory-usage)
 * [Connection](#connections) và rò rỉ connection
 * [Channel](#channels) và rò rỉ channel
 * [TLS](#tls)
 * [LDAP](#ldap)
 * [OAuth 2.0](#oauth2)
 * [Bắt gói lưu lượng](#capturing-traffic)

<a id="monitoring"></a>
## Giám sát, metric, health check (Monitoring, Metrics, Health Checks)

Một khía cạnh rất quan trọng khi xử lý sự cố hệ thống production là [giám sát và health check](../../how-to-monitor-rabbitmq/monitoring.md). Chúng thu thập dữ liệu có thể xem và phân tích, giúp nhận diện và phát hiện bất thường.

<a id="logging"></a>
## Logging (Logging)

Log là một nguồn thông tin quan trọng khác khi xử lý sự cố. [Hướng dẫn về logging](../02-configuration/02-02-logging.md) riêng giải thích tìm file log ở đâu, điều chỉnh mức log thế nào, có những loại log nào, các sự kiện vòng đời connection phát hiện được qua file log, v.v.

<a id="configuration"></a>
## Cấu hình node (Node Configuration)

[Hướng dẫn cấu hình](../02-configuration/02-00-configure.md) có phần về [tìm vị trí file cấu hình](../02-configuration/02-00-configure.md#verify-configuration-config-file-location).

Có thể xem cấu hình có hiệu lực của node bằng [`rabbitmqctl environment`](../01-cli/01-00-cli.md) cũng như một số lệnh [rabbitmq-diagnostics](../01-cli/01-00-cli.md).

<a id="cli"></a>
## Kết nối và xác thực của công cụ CLI (CLI Tools Connectivity and Authentication)

[Hướng dẫn về công cụ CLI](../01-cli/01-00-cli.md#erlang-cookie) giải thích công cụ CLI xác thực với node thế nào, file Erlang cookie là gì, và các lý do phổ biến nhất khiến công cụ CLI không thực hiện được thao tác trên node server.

<a id="cluster-formation"></a>
## Hình thành cluster (Cluster Formation)

[Hướng dẫn hình thành cluster](../07-clustering/07-02-cluster-formation.md) có [phần xử lý sự cố](../07-clustering/07-02-cluster-formation.md#troubleshooting).

<a id="memory-usage"></a>
## Phân tích mức dùng memory (Memory Usage Analysis)

[Suy luận về mức dùng memory](../08-resource-management/08-02-memory-use.md) là hướng dẫn riêng về chủ đề này.

<a id="networking"></a>
## Mạng và kết nối (Networking and Connectivity)

[Xử lý sự cố mạng](../06-networking/06-03-troubleshooting-networking.md) là hướng dẫn riêng về chủ đề mạng và kết nối.

<a id="authentication"></a>
## Xác thực và phân quyền (Authentication and Authorisation)

[Hướng dẫn kiểm soát truy cập](../03-authentication-and-authorization/03-00-access-control.md) có các phần về [xử lý sự cố xác thực client](../03-authentication-and-authorization/03-00-access-control.md#troubleshooting-authn) và [xử lý sự cố phân quyền](../03-authentication-and-authorization/03-00-access-control.md#troubleshooting-authz).

<a id="crash-dumps"></a>
## File crash dump của runtime (Runtime Crash Dump Files)

Khi hệ thống Erlang runtime thoát bất thường, một file tên `erl_crash.dump` được ghi vào thư mục nơi RabbitMQ được khởi động. File này chứa trạng thái của runtime tại thời điểm thoát bất thường. Lý do kết thúc nằm trong vài dòng đầu, bắt đầu bằng `Slogan`, vd.:

```bash
head -n 3 ./erl_crash.dump
# => =erl_crash_dump:0.5
# => Sun Aug 25 00:57:34 2019
# => Slogan: Kernel pid terminated (application_controller) ({application_start_failure,rabbit,{{timeout_waiting_for_tables,[rabbit_user,rabbit_user_permission,rabbit_topic_permission,rabbit_vhost,rabbit_durable_r
```

Trong ví dụ cụ thể này, slogan (thông báo ngoại lệ không được bắt) cho biết một node đã khởi động bị timeout khi [đồng bộ metadata schema từ các node khác](../07-clustering/07-01-clustering.md#restarting), có lẽ vì chúng không online trong khoảng thời gian được cấu hình.

Để hiểu rõ hơn trạng thái của Erlang runtime từ [file crash dump](http://erlang.org/doc/apps/erts/crash_dump.html), nên trực quan hóa nó. Công cụ Crash Dump Viewer, `cdv`, là một phần của bản cài Erlang. Đường dẫn file nhị phân `cdv` phụ thuộc vào phiên bản Erlang và nơi cài đặt.

Đây là ví dụ cách gọi nó:

```bash
/usr/local/lib/erlang/lib/observer-2.9.1/priv/bin/cdv ./erl_crash.dump
```

Nếu lệnh trên thành công, một cửa sổ ứng dụng mới sẽ mở ra tương tự như sau:

![Erlang Crash Dump Viewer](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/troubleshooting/erlang-crash-dump-viewer.png)

Để cách trên hoạt động, hệ thống phải có giao diện đồ họa, và Erlang phải được biên dịch với hỗ trợ cả observer lẫn Wx.

<a id="connections"></a>
## Connection (Connections)

[Hướng dẫn về connection](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) giải thích cách nhận ra ứng dụng rò rỉ connection và các chủ đề liên quan khác.

<a id="channels"></a>
## Channel (Channels)

[Hướng dẫn về channel](../../how-to-use-rabbitmq/05-channels-and-reliability/05-00-channels.md) giải thích ý nghĩa của [ngoại lệ mức channel](../../how-to-use-rabbitmq/05-channels-and-reliability/05-00-channels.md#error-handling), cách nhận ra ứng dụng rò rỉ channel và các chủ đề liên quan khác.

<a id="tls"></a>
## TLS (TLS)

[Xử lý sự cố TLS](../06-networking/06-04-troubleshooting-ssl.md) là hướng dẫn riêng về chủ đề TLS.

<a id="ldap"></a>
## LDAP (LDAP)

[Hướng dẫn LDAP](../03-authentication-and-authorization/03-14-ldap.md#troubleshooting) giải thích cách bật log quyết định và truy vấn LDAP.

<a id="oauth2"></a>
## OAuth 2.0 (OAuth 2.0)

[OAuth 2.0](../03-authentication-and-authorization/03-13-troubleshooting-oauth2.md) là hướng dẫn riêng về chủ đề OAuth 2.0.

<a id="capturing-traffic"></a>
## Bắt gói lưu lượng (Capturing Traffic)

[Bản bắt gói lưu lượng](https://www.rabbitmq.com/amqp-wireshark) có thể cung cấp nhiều thông tin hữu ích khi xử lý sự cố kết nối mạng, hành vi ứng dụng, rò rỉ connection, rò rỉ channel, v.v. tcpdump và Wireshark là các công cụ mã nguồn mở chuẩn trong ngành để bắt và phân tích lưu lượng mạng.
