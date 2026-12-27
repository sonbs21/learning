# Heartbeat trong giao tiếp giữa các node (Net Tick Time) (Inter-node Communication Heartbeats (Net Tick Time))

> Nguồn: <https://www.rabbitmq.com/docs/nettick>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày cơ chế mà node RabbitMQ và công cụ CLI (đúng hơn là các node Erlang) dùng để xác định bên kia có sẵn sàng hay không, gọi là `"net ticks"` hoặc `kernel.net_ticktime`.

Mỗi cặp node trong cluster được kết nối bằng tầng truyền tải. Các message tick định kỳ được trao đổi giữa mọi cặp node để duy trì connection và phát hiện mất kết nối. Nếu không, gián đoạn mạng có thể không bị phát hiện trong một khoảng thời gian khá dài (tùy thiết lập của tầng truyền tải và kernel hệ điều hành, vd. với TCP). Về bản chất đây là cùng vấn đề mà [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) tìm cách giải quyết trong các giao thức nhắn tin, chỉ khác là giữa các bên khác: node trong cluster RabbitMQ và công cụ CLI.

Các node và công cụ CLI đang kết nối định kỳ gửi cho nhau các frame dữ liệu nhỏ. Nếu không nhận được dữ liệu từ một bên trong một khoảng thời gian cho trước, bên đó được coi là không sẵn sàng ("down").

Khi một node RabbitMQ xác định node khác đã ngừng, nó ghi log tên node kia cùng lý do, như:

```ini
2018-11-22 10:44:33.654 [info] node rabbit@peer-hostname down: net_tick_timeout
```

Trong trường hợp này, sự kiện `net_tick_timeout` cho biết node kia bị phát hiện đã ngừng do vượt net ticktime. Một lý do phổ biến khác là `connection_closed`, nghĩa là connection bị đóng tường minh ở tầng TCP.

[Tài liệu Erlang](https://www.erlang.org/doc/apps/kernel/net_kernel.html) có thêm chi tiết về hệ thống con này.

<a id="frequency"></a>
## Tần suất tick (Tick Frequency)

Tần suất của cả message tick và việc phát hiện sự cố được điều khiển bằng thiết lập cấu hình `net_ticktime`. Thông thường bốn tick được trao đổi giữa một cặp node trong mỗi `net_ticktime` giây. Nếu không nhận được giao tiếp nào từ một node trong vòng `net_ticktime` (± 25%) giây, node đó được coi là đã ngừng và không còn là thành viên của cluster.

Tăng `net_ticktime` trên mọi node trong cluster khiến cluster chịu được các gián đoạn mạng ngắn tốt hơn, nhưng các node còn lại sẽ mất nhiều thời gian hơn để phát hiện node bị crash. Ngược lại, giảm `net_ticktime` trên mọi node trong cluster sẽ giảm độ trễ phát hiện, nhưng tăng rủi ro phát hiện nhầm [phân mảnh mạng](../07-clustering/07-03-partitions.md).

Nên cân nhắc kỹ tác động của việc thay đổi `net_ticktime` mặc định. Mọi node trong cluster phải dùng cùng `net_ticktime`. Cấu hình [advanced.config](../02-configuration/02-00-configure.md#advanced-config-file) mẫu sau minh họa việc tăng gấp đôi `net_ticktime` mặc định từ 60 lên 120 giây:

```erlang
[
  {kernel, [{net_ticktime,  120}]}
].
```

<a id="http-api"></a>
## Ảnh hưởng tới HTTP API (Effects on HTTP API)

HTTP API thường cần thực hiện truy vấn trên toàn cluster, nên UI có thể trông như không phản hồi cho tới khi phân mảnh được phát hiện và xử lý. Giảm `net_ticktime` có thể giúp cải thiện khả năng phản hồi trong các sự kiện như vậy, nhưng mọi quyết định thay đổi `net_ticktime` nên được cân nhắc kỹ như nhấn mạnh ở trên.

<a id="windows-configuration"></a>
## Cấu hình trên Windows (Windows Configuration)

Do cách RabbitMQ khởi động dưới dạng dịch vụ Windows, bạn không thể dùng file cấu hình để đặt `net_ticktime`. Xem [phần này](https://www.rabbitmq.com/docs/windows-configuration#net-ticktime) trong tài liệu [Cấu hình trên Windows](https://www.rabbitmq.com/docs/windows-configuration) để đặt `net_ticktime` khi chạy RabbitMQ dưới dạng dịch vụ Windows.
