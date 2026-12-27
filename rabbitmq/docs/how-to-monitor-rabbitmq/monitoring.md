# Giám sát (Monitoring)

> Nguồn: <https://www.rabbitmq.com/docs/monitoring>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Tài liệu này trình bày tổng quan các chủ đề liên quan tới giám sát RabbitMQ. Giám sát RabbitMQ và các ứng dụng dùng nó là cực kỳ quan trọng. Giám sát giúp phát hiện vấn đề trước khi chúng ảnh hưởng tới phần còn lại của môi trường và cuối cùng là người dùng cuối.

Kết hợp [Prometheus và Grafana](./01-prometheus.md) là lựa chọn rất được khuyến nghị để giám sát RabbitMQ.

Giám sát là chủ đề rộng. Hướng dẫn này trình bày một số nội dung:

 * [Giám sát là gì](#fundamentals), vì sao nó quan trọng, có những cách tiếp cận phổ biến nào
 * Các lựa chọn giám sát có sẵn:
     * Công cụ scrape bên ngoài [tương thích Prometheus](#with-prometheus) cho cluster production
     * Tính năng [giám sát của Kubernetes Operator](#on-kubernetes) cho người dùng Kubernetes
     * [Công cụ dòng lệnh tương tác](#with-cli-observer) để xử lý sự cố có trọng tâm
     * HTTP API của [management plugin](#with-management) cho môi trường phát triển
 * Những [metric hạ tầng và kernel](#system-metrics) nào quan trọng cần giám sát
 * Có những [metric RabbitMQ](#rabbitmq-metrics) nào:
     * [Metric của node](#node-metrics)
     * [Metric của queue](#queue-metrics)
     * [Metric toàn cluster](#cluster-wide-metrics)
 * Giám sát gây [chi phí phụ trội](#overhead) bao nhiêu và nên kiểm tra [thường xuyên thế nào](#monitoring-frequency)?
 * [Metric mức ứng dụng](#app-metrics)
 * Cách tiếp cận [kiểm tra sức khỏe node](#health-checks) và vì sao nó phức tạp hơn một lệnh CLI duy nhất
 * Dùng health check làm [readiness probe của node](#readiness-probes) khi triển khai hoặc nâng cấp
 * [Tổng hợp log](#log-aggregation) trên mọi node và ứng dụng liên quan chặt chẽ tới giám sát

Có thể dùng một số [công cụ phổ biến](#monitoring-tools), cả mã nguồn mở lẫn thương mại, để giám sát RabbitMQ. Như đã nói ở trên, kết hợp [Prometheus và Grafana](./01-prometheus.md) là điều đội ngũ RabbitMQ khuyến nghị cho phần lớn người dùng. [Trên Kubernetes](https://www.rabbitmq.com/kubernetes/operator/operator-monitoring), Prometheus plugin được Kubernetes RabbitMQ Operator tự động bật.

<a id="fundamentals"></a>
## Giám sát là gì? (What is Monitoring?)

Trong hướng dẫn này, chúng tôi định nghĩa giám sát là quá trình ghi lại hành vi của hệ thống theo thời gian qua health check và metric. Việc này giúp phát hiện bất thường: khi hệ thống không sẵn sàng, chịu tải bất thường, cạn một số tài nguyên, hoặc không hoạt động trong các tham số bình thường (dự kiến). Giám sát gồm việc thu thập và lưu metric lâu dài, điều quan trọng không chỉ để phát hiện bất thường mà còn để phân tích nguyên nhân gốc, phát hiện xu hướng và hoạch định năng lực.

Hệ thống giám sát thường tích hợp với hệ thống cảnh báo. Khi hệ thống giám sát phát hiện bất thường, một báo động nào đó thường được chuyển tới hệ thống cảnh báo, và hệ thống này thông báo cho các bên quan tâm như đội vận hành kỹ thuật.

Có giám sát nghĩa là các sai lệch quan trọng trong hành vi hệ thống, từ dịch vụ suy giảm ở một số phần tới mất hoàn toàn tính sẵn sàng, dễ phát hiện hơn và mất ít thời gian hơn nhiều để tìm nguyên nhân gốc. Vận hành một hệ thống phân tán mà không có dữ liệu giám sát hơi giống cố ra khỏi rừng mà không có thiết bị GPS hay la bàn. Dù người đó giỏi hay nhiều kinh nghiệm đến đâu, có thông tin liên quan vẫn rất quan trọng để có kết quả tốt.

### Vai trò của health check trong giám sát (Health Checks' Role in Monitoring)

[Health check](#health-checks) là một khía cạnh quan trọng khác của giám sát. Health check gồm một lệnh hoặc một tập lệnh thu thập vài metric thiết yếu của hệ thống được giám sát [theo thời gian](#monitoring-frequency) và khẳng định trạng thái (sức khỏe) của hệ thống dựa trên metric đó.

Ví dụ, Erlang VM của RabbitMQ có đang chạy không là một phép kiểm tra như vậy. Metric trong trường hợp này là "có tiến trình hệ điều hành nào đang chạy không?". Tham số hoạt động bình thường là "tiến trình phải đang chạy". Cuối cùng là bước đánh giá.

Dĩ nhiên còn nhiều loại health check khác. Loại nào phù hợp nhất tùy vào định nghĩa "node khỏe mạnh" được dùng. Vì vậy đây là quyết định riêng của từng hệ thống và từng đội. [Công cụ CLI của RabbitMQ](../how-to-manage-rabbitmq/01-cli/01-00-cli.md) cung cấp các lệnh có thể làm health check hữu ích. Chúng được trình bày [ở phần sau của hướng dẫn này](#health-checks).

Dù health check là công cụ hữu ích, chúng chỉ cho thấy được chừng đó về trạng thái hệ thống, vì theo thiết kế chúng tập trung vào một hoặc vài metric, thường kiểm tra một node duy nhất và chỉ suy luận được về trạng thái của node đó tại một thời điểm cụ thể. Để đánh giá toàn diện hơn, hãy thu thập nhiều metric hơn [theo thời gian](#monitoring-frequency). Việc này phát hiện được nhiều loại bất thường hơn, vì một số chỉ nhận ra được qua khoảng thời gian dài hơn. Nó thường do các công cụ gọi là công cụ giám sát thực hiện, và có rất nhiều loại. Hướng dẫn này trình bày một số công cụ dùng để giám sát RabbitMQ.

### Metric của hệ thống và của RabbitMQ (System and RabbitMQ Metrics)

Một số metric là riêng của RabbitMQ: chúng được [node RabbitMQ thu thập và báo cáo](#rabbitmq-metrics). Trong hướng dẫn này chúng tôi gọi chúng là "metric RabbitMQ". Ví dụ gồm số socket descriptor đang dùng, tổng số message trong queue hoặc tốc độ lưu lượng giữa các node. Các metric khác được [kernel hệ điều hành thu thập và báo cáo](#system-metrics). Chúng thường được gọi là metric hệ thống hoặc metric hạ tầng, và không riêng cho RabbitMQ. Ví dụ gồm mức sử dụng CPU, lượng memory các tiến trình dùng, tỷ lệ mất gói mạng, v.v. Cả hai loại đều quan trọng cần theo dõi. Từng metric riêng lẻ không phải lúc nào cũng hữu ích, nhưng khi phân tích cùng nhau, chúng cho cái nhìn đầy đủ hơn về trạng thái hệ thống. Khi đó người vận hành có thể đặt giả thuyết về điều đang xảy ra và điều cần xử lý.

<a id="system-metrics"></a>
### Metric hạ tầng và kernel (Infrastructure and Kernel Metrics)

Bước đầu tiên hướng tới một hệ thống giám sát hữu ích bắt đầu bằng metric hạ tầng và kernel. Có khá nhiều metric như vậy nhưng một số quan trọng hơn số khác. Hãy thu thập các metric sau trên mọi host chạy node RabbitMQ hoặc ứng dụng:

 * Thống kê CPU (tỷ lệ phần trăm user, system, iowait, idle)
 * Mức dùng memory (tỷ lệ phần trăm used, buffered, cached và free)
 * [Page cache của kernel](../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md#page-cache), đặc biệt trong các cluster có dùng [stream](../how-to-use-rabbitmq/04-streams/04-00-streams.md)
 * Thống kê [memory ảo](https://www.kernel.org/doc/Documentation/sysctl/vm.txt) (số lần flush trang bẩn, khối lượng writeback)
 * I/O đĩa (tần suất thao tác, lượng dữ liệu truyền trên đơn vị thời gian, phân bố thống kê của thời gian hoàn tất thao tác I/O, tỷ lệ thao tác I/O thất bại)
 * Dung lượng đĩa trống trên mount dùng cho [thư mục dữ liệu của node](../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md)
 * Số file descriptor `beam.smp` dùng so với [giới hạn tối đa của hệ thống](../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit)
 * Số connection TCP theo trạng thái (`ESTABLISHED`, `CLOSE_WAIT`, [`TIME_WAIT`](https://vincent.bernat.ch/en/blog/2014-tcp-time-wait-state-linux))
 * Throughput mạng (byte nhận, byte gửi) và throughput mạng tối đa
 * Độ trễ mạng (giữa mọi node RabbitMQ trong cluster cũng như tới/từ client)

Không thiếu công cụ hiện có (như Prometheus hoặc Datadog) thu thập metric hạ tầng và kernel, lưu và trực quan hóa chúng theo thời gian.

<a id="with-prometheus"></a>
## Giám sát bằng công cụ tương thích Prometheus (Monitoring with Prometheus-compatible Tools)

RabbitMQ đi kèm một plugin tích hợp cung cấp metric ở định dạng Prometheus: [`rabbitmq_prometheus`](./01-prometheus.md). Plugin cung cấp một số [metric RabbitMQ](#rabbitmq-metrics) về node, connection, queue, tốc độ message, v.v. Plugin này có chi phí phụ trội thấp và rất được khuyến nghị cho môi trường production.

[Prometheus kết hợp với Grafana](./01-prometheus.md) hoặc [bộ công cụ ELK](https://www.elastic.co/what-is/elk-stack) có một số lợi ích so với các lựa chọn giám sát khác:

 * Tách rời hệ thống giám sát khỏi hệ thống được giám sát
 * Chi phí phụ trội thấp hơn
 * Lưu metric lâu dài
 * Truy cập được các metric liên quan khác như metric của [runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md)
 * Giao diện người dùng mạnh và tùy biến được hơn
 * Dễ chia sẻ dữ liệu metric: cả trạng thái metric lẫn dashboard
 * Quyền truy cập metric không gắn riêng với RabbitMQ
 * Thu thập và tổng hợp metric theo từng node, chịu lỗi tốt hơn khi từng node gặp sự cố

### Cách bật (How to Enable It)

Để bật Prometheus plugin, dùng

```bash
rabbitmq-plugins enable rabbitmq_prometheus
```

hoặc [cấu hình sẵn](../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) plugin.

### Endpoint HTTP API (HTTP API Endpoint)

Plugin phục vụ metric cho các công cụ scrape tương thích Prometheus, mặc định trên cổng `15692`:

```bash
curl {hostname}:15692/metrics
```

Xem [hướng dẫn về Prometheus plugin](./01-prometheus.md) để biết thêm.

<a id="with-management"></a>
## Giám sát bằng management plugin (Monitoring using Management Plugin)

[Management plugin](../how-to-use-rabbitmq/06-plugins/06-01-management.md) tích hợp sẵn cũng thu thập được metric và hiển thị chúng trong UI. Đây là lựa chọn thuận tiện cho môi trường phát triển.

Plugin cũng phục vụ được metric cho các công cụ giám sát. Tuy nhiên nó có một số hạn chế đáng kể so với [giám sát bằng Prometheus](#with-prometheus):

 * Hệ thống giám sát gắn chặt với hệ thống được giám sát
 * Giám sát bằng management plugin thường có chi phí phụ trội cao hơn, đặc biệt là lượng RAM của node
 * Nó chỉ lưu dữ liệu gần đây (tính bằng giờ, không phải ngày hay tháng)
 * Nó chỉ có giao diện người dùng cơ bản
 * Thiết kế của nó [ưu tiên dễ dùng hơn là tính sẵn sàng tốt nhất có thể](../how-to-use-rabbitmq/06-plugins/06-01-management.md#clustering).
 * Quyền truy cập management UI được kiểm soát bằng [hệ thống tag quyền của RabbitMQ](../how-to-manage-rabbitmq/03-authentication-and-authorization/03-00-access-control.md) (hoặc một quy ước về scope của JWT token)

### Cách bật (How to Enable It)

Để bật management plugin, dùng

```bash
rabbitmq-plugins enable rabbitmq_management
```

hoặc [cấu hình sẵn](../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) plugin.

### Endpoint HTTP API (HTTP API Endpoint)

Plugin phục vụ metric qua HTTP API, mặc định trên cổng `15672`, và dùng Basic HTTP Authentication:

```bash
curl -u {username}:{password} {hostname}:15672/api/overview
```

Xem [hướng dẫn về management plugin](../how-to-use-rabbitmq/06-plugins/06-01-management.md) để biết thêm.

<a id="on-kubernetes"></a>
## Giám sát cluster triển khai bằng Kubernetes Operator (Monitoring of Kubernetes Operator-deployed Clusters)

Có thể giám sát các cluster RabbitMQ triển khai lên Kubernetes bằng [RabbitMQ Kubernetes Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) với Prometheus hoặc công cụ tương thích.

Nội dung này được trình bày ở hướng dẫn riêng về [giám sát RabbitMQ trong Kubernetes](https://www.rabbitmq.com/kubernetes/operator/operator-monitoring).

<a id="with-cli-observer"></a>
## Công cụ observer tương tác trên dòng lệnh (Interactive Command Line-Based Observer Tool)

`rabbitmq-diagnostics observer` là công cụ dòng lệnh tương tự `top`, `htop`, `vmstat`. Nó là lựa chọn dòng lệnh thay cho [ứng dụng Observer của Erlang](http://erlang.org/doc/man/observer.html). Nó cho truy cập nhiều metric, gồm cả trạng thái chi tiết của từng tiến trình [runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md):

 * Thông tin phiên bản runtime
 * Thống kê CPU và scheduler
 * Thống kê cấp phát và mức dùng memory
 * Các tiến trình đứng đầu theo CPU (reduction) và mức dùng memory
 * Thống kê đường truyền mạng
 * Thông tin chi tiết về tiến trình như thống kê cơ bản của socket TCP

và nhiều hơn nữa, trong giao diện dòng lệnh tương tác kiểu [ncurses](https://en.wikipedia.org/wiki/Ncurses) được cập nhật định kỳ.

Dưới đây là vài ảnh chụp màn hình minh họa loại thông tin công cụ cung cấp.

Trang tổng quan với các metric runtime chính:

![rabbitmq-diagnostics observer overview](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/monitoring/diagnostics-observer-overview.png)

Thống kê bộ cấp phát memory:

![rabbitmq-diagnostics memory breakdown](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/monitoring/diagnostics-observer-heap-inspector.png)

Metric của một tiến trình connection client:

![rabbitmq-diagnostics connection process](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/monitoring/diagnostics-observer-connection-process.png)

<a id="overhead"></a>
## Mức dùng tài nguyên và chi phí phụ trội của giám sát (Resource Use and Overhead of Monitoring)

Giám sát có thể xâm lấn và làm tăng tải trên hệ thống được giám sát. Điều này tùy vào số thực thể (connection, queue, v.v.) trong cluster được giám sát, nhưng cũng tùy các yếu tố khác: tần suất giám sát, công cụ giám sát yêu cầu bao nhiêu dữ liệu, v.v.

Nhiều hệ thống giám sát thăm dò định kỳ các dịch vụ chúng giám sát. Tần suất khác nhau tùy công cụ nhưng người vận hành thường cấu hình được.

Thăm dò rất thường xuyên có thể gây hậu quả xấu cho hệ thống được giám sát. Ví dụ, load balancer kiểm tra quá mức bằng cách mở connection TCP thử tới node có thể dẫn tới [connection churn cao](../how-to-manage-rabbitmq/06-networking/06-01-networking.md#dealing-with-high-connection-churn). Kiểm tra quá mức các channel và queue trong RabbitMQ sẽ tăng mức dùng CPU của nó. Khi trên node có nhiều (chẳng hạn hàng chục nghìn) channel và queue, khác biệt có thể đáng kể.

Một vấn đề phổ biến khác của các công cụ giám sát là chúng yêu cầu bao nhiêu dữ liệu từ node RabbitMQ. Một số công cụ truy vấn cả trang hoặc mọi queue chỉ để lấy một giá trị metric của một queue. Điều này có thể tăng đáng kể tải CPU do giám sát.

Có thể nhận ra các tình trạng như vậy bằng plugin `rabbitmq_top` hoặc `rabbitmq-diagnostics observer`. Các tiến trình đứng đầu theo số reduction (một đơn vị thời gian scheduler của runtime) thường là một trong các tiến trình sau:

 * `rabbit_mgmt_db_cache_connections`
 * `rabbit_mgmt_external_stats`
 * `queue_metrics_metrics_collector`
 * và các tiến trình khác có tên kết thúc bằng `_metrics_collector`

Để giảm tác động của giám sát, hãy giảm tần suất giám sát và bảo đảm công cụ giám sát chỉ truy vấn dữ liệu nó cần.

<a id="monitoring-frequency"></a>
### Tần suất giám sát (Frequency of Monitoring)

Khoảng thời gian thu thập metric khuyến nghị cho production là **30 giây**, hoặc một giá trị phù hợp khác trong khoảng 30 tới 60 giây. API exporter của [Prometheus](./01-prometheus.md) được thiết kế để scrape mỗi 15 tới 30 giây, kể cả trên hệ thống production.

Trong môi trường phát triển, để thu thập ở khoảng thời gian gần với thời gian thực hơn, dùng 5 giây, nhưng không thấp hơn!

Với các metric tốc độ, hãy dùng khoảng thời gian trải qua từ bốn lần thu thập metric trở lên để chịu được race condition và các lần scrape thất bại.

<a id="rabbitmq-metrics"></a>
## Metric RabbitMQ (RabbitMQ Metrics)

Phần này trình bày nhiều khía cạnh giám sát riêng của RabbitMQ. Phần lớn metric nêu ở đây được cả [Prometheus plugin](./01-prometheus.md) lẫn management UI cung cấp.

<a id="cluster-wide-metrics"></a>
### Metric toàn cluster (Cluster-wide Metrics)

Metric toàn cluster cho cái nhìn mức cao về trạng thái cluster. Một số mô tả tương tác giữa các node, ví dụ lưu lượng trên liên kết của cluster và các phân mảnh mạng phát hiện được. Số khác kết hợp metric trên mọi thành viên cluster, ví dụ danh sách đầy đủ các connection tới mọi node. Cả hai loại bổ sung cho metric hạ tầng và metric của node.

`GET /api/overview` là endpoint [HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) trả về metric toàn cluster.

| Metric | Tên trường JSON |
|---|---|
| Tên cluster | `cluster_name` |
| Tốc độ message toàn cluster | `message_stats` |
| Tổng số connection | `object_totals.connections` |
| Tổng số channel | `object_totals.channels` |
| Tổng số queue | `object_totals.queues` |
| Tổng số consumer | `object_totals.consumers` |
| Tổng số message (ready cộng unacknowledged) | `queue_totals.messages` |
| Số message sẵn sàng để giao | `queue_totals.messages_ready` |
| Số message [unacknowledged](../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) | `queue_totals.messages_unacknowledged` |
| Số message publish gần đây | `message_stats.publish` |
| Tốc độ publish message | `message_stats.publish_details.rate` |
| Số message giao cho consumer gần đây | `message_stats.deliver_get` |
| Tốc độ giao message | `message_stats.deliver_get_details.rate` |
| Các thống kê message khác | `message_stats.*` (xem [tài liệu tham chiếu HTTP API](https://www.rabbitmq.com/docs/http-api-reference)) |

<a id="node-metrics"></a>
### Metric của node (Node Metrics)

Có hai endpoint [HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) cho truy cập metric riêng của node:

 * `GET /api/nodes/{node}` trả về thống kê của một node
 * `GET /api/nodes` trả về thống kê của mọi thành viên cluster

Endpoint thứ hai trả về một mảng đối tượng. Công cụ giám sát hỗ trợ (hoặc có thể hỗ trợ) đầu vào đó nên ưu tiên endpoint này vì nó giảm số request. Nếu không, dùng endpoint đầu để lấy lần lượt thống kê của từng thành viên cluster. Điều đó đòi hỏi hệ thống giám sát biết danh sách thành viên cluster.

Phần lớn metric là giá trị tuyệt đối tại một thời điểm. Một số biểu diễn hoạt động trong một khoảng thời gian gần đây (ví dụ số lần chạy GC và số byte thu hồi). Loại sau hữu ích nhất khi so với giá trị trước đó và giá trị trung bình/phân vị trong quá khứ.

| Metric | Tên trường JSON |
|---|---|
| Tổng lượng [memory đã dùng](../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md) | `mem_used` |
| Ngưỡng trên của mức dùng memory | `mem_limit` |
| [Memory alarm](../how-to-manage-rabbitmq/08-resource-management/08-04-memory.md) có đang có hiệu lực không? | `mem_alarm` |
| Ngưỡng dưới của dung lượng đĩa trống | `disk_free_limit` |
| [Disk alarm](../how-to-manage-rabbitmq/08-resource-management/08-05-disk-alarms.md) có đang có hiệu lực không? | `disk_free_alarm` |
| [Số file descriptor khả dụng](../how-to-manage-rabbitmq/06-networking/06-01-networking.md#open-file-handle-limit) | `fd_total` |
| Số file descriptor đã dùng | `fd_used` |
| Số lần thử mở file descriptor | `io_file_handle_open_attempt_count` |
| Các liên kết giao tiếp giữa các node | `cluster_links` |
| Số lần chạy GC | `gc_num` |
| Số byte GC thu hồi | `gc_bytes_reclaimed` |
| Giới hạn tiến trình Erlang | `proc_total` |
| Số tiến trình Erlang đã dùng | `proc_used` |
| Run queue của runtime | `run_queue` |

<a id="queue-metrics"></a>
### Metric của từng queue (Individual Queue Metrics)

Metric của từng queue được cung cấp qua [HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) bằng endpoint `GET /api/queues/{vhost}/{qname}`.

Bảng dưới liệt kê một số metric chính có thể hữu ích để giám sát trạng thái queue. Nên coi một số metric khác (như trạng thái queue và "idle period") là **metric nội bộ** mà những người đóng góp cho RabbitMQ dùng.

| Metric | Tên trường JSON |
|---|---|
| Memory | `memory` |
| Tổng số message (ready cộng unacknowledged) | `messages` |
| Số message sẵn sàng để giao | `messages_ready` |
| Số message [unacknowledged](../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md) | `messages_unacknowledged` |
| Số message publish gần đây | `message_stats.publish` |
| Tốc độ publish message | `message_stats.publish_details.rate` |
| Số message giao gần đây | `message_stats.deliver_get` |
| Tốc độ giao message | `message_stats.deliver_get_details.rate` |
| Các thống kê message khác | `message_stats.*` (xem [tài liệu tham chiếu HTTP API](https://www.rabbitmq.com/docs/http-api-reference)) |

<a id="app-metrics"></a>
## Metric mức ứng dụng (Application-level Metrics)

Hệ thống dùng nhắn tin gần như luôn là hệ thống phân tán. Trong các hệ thống như vậy, thường không rõ ngay thành phần nào đang hoạt động sai. Nên giám sát và điều tra mọi phần của hệ thống, gồm cả ứng dụng.

Một số metric hạ tầng và metric RabbitMQ có thể cho thấy có hành vi bất thường hoặc vấn đề nhưng không chỉ ra được nguyên nhân gốc. Ví dụ, dễ biết một node sắp hết dung lượng đĩa nhưng không phải lúc nào cũng dễ biết vì sao. Đây là lúc metric ứng dụng phát huy tác dụng: chúng giúp nhận ra một publisher chạy mất kiểm soát, một consumer thất bại liên tục, một consumer không theo kịp tốc độ, hoặc thậm chí một dịch vụ phía sau đang chậm lại (vd. thiếu index trong cơ sở dữ liệu mà consumer dùng).

Một số client library và framework cung cấp cách đăng ký bộ thu thập metric hoặc thu thập metric sẵn. [RabbitMQ Java client](https://www.rabbitmq.com/client-libraries/java-api-guide), [Spring AMQP](http://spring.io/projects/spring-amqp) và [NServiceBus](https://docs.particular.net/transports/rabbitmq/) là một số ví dụ. Với các thư viện khác, nhà phát triển phải theo dõi metric trong code ứng dụng.

Ứng dụng theo dõi metric nào có thể tùy hệ thống, nhưng một số phù hợp với phần lớn hệ thống:

 * Tốc độ mở connection
 * Tốc độ mở channel
 * Tốc độ connection gặp sự cố (phục hồi)
 * Tốc độ publish
 * Tốc độ giao
 * Tốc độ acknowledge dương cho lần giao
 * Tốc độ acknowledge âm cho lần giao
 * Độ trễ xử lý lần giao trung bình/ở phân vị 95

<a id="health-checks"></a>
## Health check (Health Checks)

Health check là lệnh kiểm tra xem một khía cạnh của dịch vụ RabbitMQ có hoạt động như mong đợi không. Health check được [máy thực thi định kỳ](#monitoring-frequency) hoặc do người vận hành chạy tương tác.

Có thể dùng health check để đánh giá trạng thái và tính sống của node, và cũng để làm [readiness probe](#readiness-probes) cho các công cụ tự động hóa triển khai và điều phối, kể cả trong lúc nâng cấp.

Có thể thực hiện một loạt health check, bắt đầu từ loại cơ bản nhất, rất hiếm khi cho [kết quả dương tính giả](https://en.wikipedia.org/wiki/False_positives_and_false_negatives), tới các loại ngày càng toàn diện, xâm lấn và mang tính chủ quan hơn, có xác suất dương tính giả cao hơn. Nói cách khác, health check càng toàn diện thì kết quả càng kém chắc chắn.

Health check có thể kiểm tra trạng thái của từng node (node health check) hoặc của cả cluster (cluster health check).

<a id="individual-checks"></a>
### Kiểm tra từng node (Individual Node Checks)

Phần này trình bày vài ví dụ về health check của node. Chúng được sắp theo giai đoạn. Giai đoạn cao hơn thực hiện phép kiểm tra toàn diện và chủ quan hơn, nên có xác suất dương tính giả cao hơn. Một số giai đoạn có lệnh CLI riêng của RabbitMQ, số khác có thể cần thêm công cụ.

Dù các health check được sắp theo thứ tự, số lớn hơn không có nghĩa là phép kiểm tra "tốt hơn".

Có thể dùng các health check một cách chọn lọc và kết hợp chúng. Trừ khi có ghi chú khác, các phép kiểm tra nên theo cùng khuyến nghị [tần suất giám sát](#monitoring-frequency) như khi thu thập metric.

Các phiên bản RabbitMQ cũ dùng một [health check xâm lấn](#deprecations) nay đã bị ngừng khuyến nghị và nên tránh. Hãy dùng một trong các phép kiểm tra trình bày ở phần này (hoặc kết hợp chúng).

#### Giai đoạn 1 (Stage 1)

Phép kiểm tra cơ bản nhất bảo đảm [runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md) đang chạy và (gián tiếp) công cụ CLI [xác thực](../how-to-manage-rabbitmq/01-cli/01-00-cli.md#erlang-cookie) được với nó.

Trừ phần xác thực của công cụ CLI, có thể coi xác suất dương tính giả gần bằng `0`, ngoại trừ lúc nâng cấp và trong các khung giờ bảo trì.

[`rabbitmq-diagnostics ping`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) thực hiện phép kiểm tra này:

```bash
rabbitmq-diagnostics -q ping
# => Ping succeeded if exit code is 0
```

#### Giai đoạn 2 (Stage 2)

Phép kiểm tra toàn diện hơn một chút là chạy [`rabbitmq-diagnostics status`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8):

Nó gồm phép kiểm tra giai đoạn 1, cộng với việc lấy một số thông tin hệ thống thiết yếu, hữu ích cho các phép kiểm tra khác và luôn phải có nếu RabbitMQ đang chạy trên node (xem bên dưới).

```bash
rabbitmq-diagnostics -q status
# => [output elided for brevity]
```

Đây là cách phổ biến để kiểm tra nhanh một node. Có thể coi xác suất dương tính giả gần bằng `0`, ngoại trừ lúc nâng cấp và trong các khung giờ bảo trì.

#### Giai đoạn 3 (Stage 3)

Gồm các phép kiểm tra trước, và còn xác minh rằng ứng dụng RabbitMQ đang chạy (không bị dừng bằng [`rabbitmqctl stop_app`](https://www.rabbitmq.com/docs/man/rabbitmqctl.8#stop_app) hoặc bởi [chiến lược xử lý phân mảnh Pause Minority](../how-to-manage-rabbitmq/07-clustering/07-03-partitions.md)) và không có resource alarm nào.

> *Ghi chú của người dịch:* theo trang [phân mảnh mạng](../how-to-manage-rabbitmq/07-clustering/07-03-partitions.md), các chiến lược xử lý phân mảnh, gồm Pause Minority, đã bị gỡ từ RabbitMQ `4.3.0`.

```bash
# lists alarms in effect across the cluster, if any
rabbitmq-diagnostics -q alarms
```

[`rabbitmq-diagnostics check_running`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) là phép kiểm tra bảo đảm runtime đang chạy và ứng dụng RabbitMQ trên đó không bị dừng hay tạm ngưng.

[`rabbitmq-diagnostics check_local_alarms`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) kiểm tra rằng không có alarm cục bộ nào đang có hiệu lực trên node. Nếu có, nó thoát với mã trạng thái khác 0.

Hai lệnh kết hợp lại tạo thành phép kiểm tra giai đoạn 3:

```bash
rabbitmq-diagnostics -q check_running && rabbitmq-diagnostics -q check_local_alarms
# if both checks succeed, the exit code will be 0
```

Xác suất dương tính giả thấp. Hệ thống dao động quanh [ngưỡng trên memory của runtime](../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) sẽ có xác suất dương tính giả cao. Trong lúc nâng cấp và trong khung giờ bảo trì, xác suất này có thể tăng đáng kể.

Riêng với memory alarm, có thể dùng endpoint HTTP API `GET /api/nodes/{node}/memory` để kiểm tra thêm. Trong ví dụ sau, output của nó được chuyển qua [jq](https://stedolan.github.io/jq/manual/):

```bash
curl --silent -u guest:guest -X GET http://127.0.0.1:15672/api/nodes/rabbit@hostname/memory | jq
# => {
# =>     "memory": {
# =>         "connection_readers": 24100480,
# =>         "connection_writers": 1452000,
# =>         "connection_channels": 3924000,
# =>         "connection_other": 79830276,
# =>         "queue_procs": 17642024,
# =>         "plugins": 63119396,
# =>         "other_proc": 18043684,
# =>         "metrics": 7272108,
# =>         "mgmt_db": 21422904,
# =>         "mnesia": 1650072,
# =>         "other_ets": 5368160,
# =>         "binary": 4933624,
# =>         "msg_index": 31632,
# =>         "code": 24006696,
# =>         "atom": 1172689,
# =>         "other_system": 26788975,
# =>         "allocated_unused": 82315584,
# =>         "reserved_unallocated": 0,
# =>         "strategy": "rss",
# =>         "total": {
# =>             "erlang": 300758720,
# =>             "rss": 342409216,
# =>             "allocated": 383074304
# =>         }
# =>     }
# => }
```

Có thể rút gọn [thông tin phân rã](../how-to-manage-rabbitmq/08-resource-management/08-02-memory-use.md) mà nó tạo ra thành một giá trị duy nhất bằng [jq](https://stedolan.github.io/jq/manual/) hoặc công cụ tương tự:

```bash
curl --silent -u guest:guest -X GET http://127.0.0.1:15672/api/nodes/rabbit@hostname/memory | jq ".memory.total.allocated"
# => 397365248
```

[`rabbitmq-diagnostics -q memory_breakdown`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) cho truy cập cùng dữ liệu theo loại và hỗ trợ nhiều đơn vị:

```bash
rabbitmq-diagnostics -q memory_breakdown --unit "MB"
# => connection_other: 50.18 mb (22.1%)
# => allocated_unused: 43.7058 mb (19.25%)
# => other_proc: 26.1082 mb (11.5%)
# => other_system: 26.0714 mb (11.48%)
# => connection_readers: 22.34 mb (9.84%)
# => code: 20.4311 mb (9.0%)
# => queue_procs: 17.687 mb (7.79%)
# => other_ets: 4.3429 mb (1.91%)
# => connection_writers: 4.068 mb (1.79%)
# => connection_channels: 4.012 mb (1.77%)
# => metrics: 3.3802 mb (1.49%)
# => binary: 1.992 mb (0.88%)
# => mnesia: 1.6292 mb (0.72%)
# => atom: 1.0826 mb (0.48%)
# => msg_index: 0.0317 mb (0.01%)
# => plugins: 0.0119 mb (0.01%)
# => mgmt_db: 0.0 mb (0.0%)
# => reserved_unallocated: 0.0 mb (0.0%)
```

#### Giai đoạn 4 (Stage 4)

Gồm mọi phép kiểm tra ở giai đoạn 3 cộng với phép kiểm tra trên mọi listener đã bật (dùng một connection TCP tạm thời).

Để xem mọi listener đã bật trên node, dùng [`rabbitmq-diagnostics listeners`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8):

```bash
rabbitmq-diagnostics -q listeners --node rabbit@target-hostname
# => Interface: [::], port: 25672, protocol: clustering, purpose: inter-node and CLI tool communication
# => Interface: [::], port: 5672, protocol: amqp, purpose: AMQP 0-9-1 and AMQP 1.0
# => Interface: [::], port: 5671, protocol: amqp/ssl, purpose: AMQP 0-9-1 and AMQP 1.0 over TLS
# => Interface: [::], port: 15672, protocol: http, purpose: HTTP API
# => Interface: [::], port: 15671, protocol: https, purpose: HTTP API over TLS (HTTPS)
```

[`rabbitmq-diagnostics check_port_connectivity [--address <address>]`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) là lệnh thực hiện phép kiểm tra kết nối TCP cơ bản nêu trên:

```bash
# This check will try to open a TCP connection to the discovered listener ports.
# Since nodes can be configured to listen to specific interfaces, an --address should
# be provided, or CLI tools will have to rely on the configured hostname resolver to know where to connect.
rabbitmq-diagnostics -q check_port_connectivity --node rabbit@target-hostname --address <ip-address-to-connect-to>
# If the check succeeds, the exit code will be 0
```

Xác suất dương tính giả nói chung thấp, nhưng có thể tăng đáng kể trong lúc nâng cấp và trong khung giờ bảo trì.

#### Giai đoạn 5 (Stage 5)

Gồm mọi phép kiểm tra ở giai đoạn 4 cộng với việc kiểm tra rằng không có [virtual host](../how-to-manage-rabbitmq/02-configuration/02-03-vhosts.md) nào gặp sự cố.

[`rabbitmq-diagnostics check_virtual_hosts`](https://www.rabbitmq.com/docs/man/rabbitmq-diagnostics.8) là lệnh kiểm tra xem có thành phần phụ thuộc nào của virtual host đã gặp sự cố không. Việc này được làm cho mọi virtual host.

```bash
rabbitmq-diagnostics -q check_virtual_hosts --node rabbit@target-hostname
# if the check succeeded, exit code will be 0
```

Xác suất dương tính giả nói chung thấp, trừ các hệ thống đang chịu tải CPU cao.

<a id="readiness-probes"></a>
### Health check làm readiness probe (Health Checks as Readiness Probes)

Trong một số môi trường, việc khởi động lại node được điều khiển bằng một [health check](#health-checks) được chỉ định. Phép kiểm tra xác minh rằng một node đã khởi động và quy trình triển khai có thể chuyển sang node tiếp theo. Nếu phép kiểm tra không đạt, việc triển khai node bị coi là chưa hoàn tất, và quy trình triển khai thường sẽ chờ và thử lại trong một khoảng thời gian. Một ví dụ phổ biến về môi trường như vậy là Kubernetes, nơi [readiness probe](https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/#pod-readiness-gate) do người vận hành định nghĩa có thể ngăn việc triển khai tiếp tục khi dùng [pod management policy `OrderedReady`](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/#deployment-and-scaling-guarantees) (không được khuyến nghị dùng với RabbitMQ!) hoặc khi thực hiện rolling restart.

Vì [Khepri cần đa số node](../how-to-manage-rabbitmq/05-metadata-store/05-02-khepri-clustering.md#restarting-a-cluster-member) để hoàn tất khởi động, health check như vậy có thể ngăn việc khởi động lại toàn cluster hoàn tất. Các phép kiểm tra giả định, tường minh hoặc ngầm, rằng node đã khởi động đầy đủ và đã gia nhập lại với các node khác trong cluster sẽ thất bại và chặn việc triển khai các node tiếp theo.

Hơn nữa, phần lớn lệnh CLI (như `rabbitmq-diagnostics`) có ảnh hưởng hiệu năng vì CLI gia nhập [Erlang distribution](https://www.erlang.org/doc/system/distributed.html) (cùng cơ chế dùng để tạo cluster các node RabbitMQ). Gia nhập và rời cluster này ở mỗi lần chạy probe gây chi phí phụ trội không cần thiết.

[RabbitMQ Kubernetes Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) cấu hình một phép kiểm tra cổng TCP trên cổng AMQP làm `readinessProbe` và hoàn toàn không định nghĩa `livenessProbe`. Nên coi đây là cách làm tốt nhất.

<a id="clusters"></a>
## Giám sát cluster (Monitoring of Clusters)

Giám sát một node đơn lẻ thì dễ và đơn giản.

Khi giám sát cluster, điều quan trọng là hiểu các bảo đảm mà các endpoint API được dùng cung cấp. Trong môi trường cluster, mọi node đều phục vụ được request tới endpoint metric. Ngoài ra, một số metric là riêng của node còn số khác là toàn cluster.

Mỗi node cho truy cập [metric riêng của node](#node-metrics) của chính nó. Giống [metric hạ tầng và hệ điều hành](#system-metrics), metric riêng của node phải được thu thập cho từng node trong cluster.

Các endpoint API của Prometheus và management plugin có khác biệt quan trọng về việc chúng phục vụ metric nào và metric toàn cluster được tổng hợp thế nào.

### Prometheus (Prometheus)

Với Prometheus plugin, mỗi node cho truy cập [metric riêng của node](#node-metrics). Prometheus truy vấn endpoint metric `{hostname}:15692/metrics` và lưu kết quả. Metric toàn cluster sau đó được tính từ dữ liệu riêng của từng node này.

### Management plugin (Management Plugin)

Với management plugin, mỗi node cho truy cập [metric riêng của node](#node-metrics) của chính nó cũng như của các node khác trong cluster.

Có thể lấy metric toàn cluster từ bất kỳ node nào [liên lạc được với các node khác](../how-to-use-rabbitmq/06-plugins/06-01-management.md#clustering). Node đó sẽ thu thập và kết hợp dữ liệu từ các node khác khi cần trước khi tạo phản hồi.

Với management plugin, vấn đề kết nối giữa các node sẽ [ảnh hưởng tới hành vi của HTTP API](../how-to-use-rabbitmq/06-plugins/06-01-management.md#clustering). Hãy chọn ngẫu nhiên một node đang online cho các request giám sát. Ví dụ, dùng load balancer hoặc [DNS round-robin](https://en.wikipedia.org/wiki/Round-robin_DNS).

<a id="deprecations"></a>
## Các health check và tính năng giám sát đã ngừng khuyến nghị (Deprecated Health Checks and Monitoring Features)

### Health check xâm lấn cũ (Legacy Intrusive Health Check)

Các phiên bản RabbitMQ cũ cung cấp một lệnh health check duy nhất, mang tính chủ quan và xâm lấn (cùng endpoint HTTP API tương ứng):

```bash
# DO NOT USE: this health check is long deprecated and in modern versions it is a no-op
rabbitmq-diagnostics node_health_check
```

Lệnh trên đã **bị ngừng khuyến nghị**, sẽ **bị gỡ trong một phiên bản tương lai** của RabbitMQ và cần tránh. Hệ thống đang dùng nó nên chuyển sang một trong các [health check hiện đại chi tiết hơn](#health-checks).

Phép kiểm tra trên buộc mọi connection, replica leader của queue và channel trong hệ thống phát ra một số metric. Với số connection và queue đồng thời lớn, việc này có thể rất tốn tài nguyên và quá dễ cho kết quả dương tính giả.

Phép kiểm tra trên cũng không phù hợp để dùng làm [readiness probe](#readiness-probes) vì nó ngầm giả định node đã khởi động đầy đủ.

<a id="monitoring-tools"></a>
## Công cụ giám sát (Monitoring Tools)

Dưới đây là danh sách theo thứ tự chữ cái các công cụ của bên thứ ba thường dùng để thu thập metric RabbitMQ. Các công cụ này có khả năng khác nhau nhưng thường thu thập được cả [metric mức hạ tầng](#system-metrics) lẫn [metric RabbitMQ](#rabbitmq-metrics).

Lưu ý danh sách này chưa hề đầy đủ.

| Công cụ giám sát | Tài nguyên trực tuyến |
|---|---|
| AppDynamics | [AppDynamics](https://www.appdynamics.com/community/exchange/extension/rabbitmq-monitoring-extension/), [GitHub](https://github.com/Appdynamics/rabbitmq-monitoring-extension) |
| AWS CloudWatch | [GitHub](https://github.com/noxdafox/rabbitmq-cloudwatch-exporter) |
| collectd | [GitHub](https://github.com/signalfx/collectd-rabbitmq) |
| DataDog | [Tích hợp RabbitMQ của DataDog](https://docs.datadoghq.com/integrations/rabbitmq/), [GitHub](https://github.com/DataDog/integrations-core/tree/master/rabbitmq) |
| Dynatrace | [Giám sát RabbitMQ bằng Dynatrace](https://www.dynatrace.com/technologies/rabbitmq-monitoring/) |
| Ganglia | [GitHub](https://github.com/ganglia/gmond_python_modules/tree/master/rabbit) |
| Graphite | [Các công cụ dùng được với Graphite](http://graphite.readthedocs.io/en/latest/tools.html) |
| Munin | [Tài liệu Munin](http://munin-monitoring.org/), [GitHub](https://github.com/ask/rabbitmq-munin) |
| Nagios | [GitHub](https://github.com/nagios-plugins-rabbitmq/nagios-plugins-rabbitmq) |
| Nastel AutoPilot | [Giải pháp RabbitMQ của Nastel](https://www.nastel.com/rabbitmq/) |
| New Relic | [Giám sát RabbitMQ bằng New Relic](https://newrelic.com/instant-observability/rabbitmq) |
| Prometheus | [Hướng dẫn Prometheus](./01-prometheus.md), [GitHub](https://github.com/rabbitmq/rabbitmq-prometheus) |
| Sematext | [Tích hợp giám sát RabbitMQ của Sematext](https://sematext.com/docs/integration/rabbitmq/), [Tích hợp log RabbitMQ của Sematext](https://sematext.com/docs/integration/rabbitmq-logs/) |
| Zabbix | [Zabbix qua HTTP](https://git.zabbix.com/projects/ZBX/repos/zabbix/browse/templates/app/rabbitmq_http), [Zabbix qua Agent](https://git.zabbix.com/projects/ZBX/repos/zabbix/browse/templates/app/rabbitmq_agent), [Bài blog](http://blog.thomasvandoren.com/monitoring-rabbitmq-queues-with-zabbix.html) |
| Zenoss | [RabbitMQ ZenPack](https://www.zenoss.com/product/zenpacks/rabbitmq), [Video hướng dẫn](http://www.youtube.com/watch?v=CAak2ayFcV0) |

<a id="log-aggregation"></a>
## Tổng hợp log (Log Aggregation)

[Log](../how-to-manage-rabbitmq/02-configuration/02-02-logging.md) cũng rất quan trọng khi xử lý sự cố hệ thống phân tán. Giống metric, log có thể cung cấp manh mối quan trọng giúp nhận ra nguyên nhân gốc. Hãy thu thập log từ mọi node RabbitMQ cũng như mọi ứng dụng (nếu có thể).
