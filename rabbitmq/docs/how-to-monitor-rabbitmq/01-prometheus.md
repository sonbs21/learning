# Giám sát bằng Prometheus và Grafana (Monitoring with Prometheus and Grafana)

> Nguồn: <https://www.rabbitmq.com/docs/prometheus>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày việc giám sát RabbitMQ bằng hai công cụ phổ biến: [Prometheus](https://prometheus.io/docs/introduction/overview/), bộ công cụ giám sát; và [Grafana](https://grafana.com/grafana), hệ thống trực quan hóa metric.

Hai công cụ này cùng nhau tạo thành một bộ công cụ mạnh để thu thập metric lâu dài và giám sát cluster RabbitMQ. Dù [management UI của RabbitMQ](../how-to-use-rabbitmq/06-plugins/06-01-management.md) cũng cho truy cập một tập con metric, theo thiết kế nó không cố trở thành giải pháp thu thập metric lâu dài.

Hãy đọc hết [hướng dẫn giám sát](./monitoring.md) chính trước. Các nguyên tắc giám sát và metric có sẵn phần lớn vẫn đúng khi dùng Prometheus và Grafana.

Một số chủ đề chính của hướng dẫn này là

 * [Cơ bản về hỗ trợ Prometheus](#overview-prometheus)
 * [Cơ bản về hỗ trợ Grafana](#overview-grafana)
 * [Bắt đầu nhanh](#quick-start) để thử nghiệm cục bộ
 * [Các bước cài đặt](#installation) cho hệ thống production
 * Hai loại phản hồi của endpoint scrape: [metric tổng hợp và metric theo từng thực thể](#metric-aggregation)

Các dashboard Grafana theo một số quy ước để hệ thống dễ quan sát hơn và dễ nhận ra anti-pattern hơn. Các quyết định thiết kế được giải thích ở một số phần:

 * [Dashboard RabbitMQ Overview](#rabbitmq-overview-dashboard)
 * [Chỉ báo sức khỏe](#health-indicators) trên dashboard Overview
 * Quy ước [gán màu trên đồ thị](#graph-colour-labelling)
 * [Ngưỡng trên đồ thị](#graph-thresholds)
 * [Tài liệu liên quan](#graph-documentation) cho mỗi đồ thị (metric)
 * [Nhận ra anti-pattern](#spot-anti-patterns)
 * [Các dashboard khác](#other-dashboards)
 * [Hỗ trợ TLS](#tls) cho endpoint scrape của Prometheus

<a id="overview-prometheus"></a>
### Hỗ trợ Prometheus tích hợp sẵn (Built-in Prometheus Support)

RabbitMQ đi kèm hỗ trợ Prometheus và Grafana tích hợp sẵn.

Hỗ trợ bộ thu thập metric Prometheus nằm trong plugin `rabbitmq_prometheus`. Plugin cung cấp mọi metric RabbitMQ trên một cổng TCP riêng, ở định dạng văn bản của Prometheus.

Các metric này cho hiểu biết sâu về trạng thái của node RabbitMQ và [runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md). Chúng giúp việc suy luận về hành vi của RabbitMQ, các ứng dụng dùng nó và các thành phần hạ tầng có cơ sở hơn nhiều.

<a id="overview-grafana"></a>
### Hỗ trợ Grafana (Grafana Support)

Metric thu thập được không mấy hữu ích nếu không được trực quan hóa. Đội ngũ RabbitMQ cung cấp [bộ dashboard Grafana dựng sẵn](https://grafana.com/orgs/rabbitmq), trực quan hóa một số lượng lớn metric RabbitMQ và [runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md) theo từng ngữ cảnh.

Có một số dashboard:

 * dashboard tổng quan
 * dashboard về [bộ cấp phát memory](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md#allocators) của runtime
 * dashboard về [giao tiếp giữa các node](../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md#cluster-membership) (Erlang distribution)
 * dashboard metric Raft

và các dashboard khác. Mỗi dashboard nhằm cho hiểu biết về một phần cụ thể của hệ thống. Khi dùng cùng nhau, chúng giải thích chi tiết được hành vi của RabbitMQ và ứng dụng.

Lưu ý các dashboard Grafana này mang tính chủ quan và dùng một số quy ước, ví dụ để [nhận ra vấn đề sức khỏe hệ thống nhanh hơn](#health-indicators) hoặc để [đối chiếu giữa các đồ thị](#graph-colour-labelling). Như mọi dashboard Grafana, chúng cũng tùy biến được rất nhiều. Các quy ước chúng giả định được coi là cách làm tốt và do đó được khuyến nghị.

<a id="overview-example"></a>
### Một ví dụ (An Example)

Khi tích hợp RabbitMQ với Prometheus và Grafana, dashboard RabbitMQ Overview trông như sau:

![RabbitMQ Overview Dashboard](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard.png)

<a id="quick-start"></a>
## Bắt đầu nhanh (Quick Start)

### Trước khi bắt đầu (Before We Start)

Phần này giải thích cách thiết lập một cluster RabbitMQ với dashboard Prometheus và Grafana, cùng một số ứng dụng tạo ra hoạt động và metric có ý nghĩa.

Với thiết lập này, bạn tương tác được với RabbitMQ, Prometheus và Grafana chạy cục bộ. Bạn cũng có thể thử các kiểu tải khác nhau để xem mọi thứ khớp với nhau thế nào, hiểu các dashboard, panel, v.v.

Đây chỉ là ví dụ; plugin `rabbitmq_prometheus` và các dashboard Grafana của chúng tôi không đòi hỏi dùng Docker Compose như minh họa bên dưới.

### Điều kiện cần (Prerequisites)

Các chỉ dẫn bên dưới giả định máy host đã cài một số công cụ:

 * Một terminal để chạy lệnh
 * [Git](https://git-scm.com/) để clone repository
 * [Docker Desktop](https://www.docker.com/products/docker-desktop) để dùng Docker Compose cục bộ
 * Một trình duyệt Web để xem dashboard

Việc cài đặt chúng nằm ngoài phạm vi hướng dẫn này. Dùng

```bash
git version
```

> docker-compose CLI đã bị ngừng khuyến nghị, hãy dùng `docker compose`

```bash
docker info && docker compose version
```

trên dòng lệnh để kiểm tra các công cụ cần thiết đã sẵn sàng.

### Clone repository có các manifest (Clone a Repository with Manifests)

Bước đầu tiên là clone một repository Git, [rabbitmq-server](https://github.com/rabbitmq/rabbitmq-server), có các manifest và thành phần khác cần để chạy một cluster RabbitMQ, Prometheus và một bộ ứng dụng:

```bash
git clone https://github.com/rabbitmq/rabbitmq-server.git
cd rabbitmq-server/deps/rabbitmq_prometheus/docker
```

### Chạy Docker Compose (Run Docker Compose)

Tiếp theo, dùng các manifest Docker Compose để chạy một cluster RabbitMQ cấu hình sẵn, một instance Prometheus và một workload cơ bản tạo ra các metric hiển thị trong dashboard RabbitMQ Overview:

```bash
docker compose -f docker-compose-metrics.yml up -d
docker compose -f docker-compose-overview.yml up -d
```

Cũng có thể chạy các lệnh `docker compose` trên bằng một target của `make`:

```bash
make metrics overview
```

Khi các lệnh trên thành công, sẽ có một cluster RabbitMQ hoạt động và một instance Prometheus thu thập metric từ nó, chạy trong một bộ container.

### Truy cập dashboard Grafana RabbitMQ Overview (Access RabbitMQ Overview Grafana Dashboard)

Giờ mở [http://localhost:3000/dashboards](http://localhost:3000/dashboards) trong trình duyệt Web. Trang đăng nhập sẽ hiện ra. Dùng `admin` cho cả tên người dùng lẫn mật khẩu. Ở lần đăng nhập đầu tiên, Grafana sẽ gợi ý đổi mật khẩu. Với ví dụ này, chúng tôi đề nghị bỏ qua bước đó.

Mở dashboard **RabbitMQ-Overview**, trông như sau:

![RabbitMQ Overview Dashboard Localhost](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-localhost.png)

Chúc mừng! Giờ bạn đã có một cluster RabbitMQ 3 node tích hợp với Prometheus và Grafana chạy cục bộ. Đây là lúc lý tưởng để tìm hiểu thêm về các dashboard có sẵn.

<a id="rabbitmq-overview-dashboard"></a>
## Dashboard RabbitMQ Overview (RabbitMQ Overview Dashboard)

Mọi metric có trên trang Overview của [management UI](../how-to-use-rabbitmq/06-plugins/06-01-management.md) đều có trong dashboard Grafana Overview. Chúng được nhóm theo loại đối tượng, tập trung vào node RabbitMQ và tốc độ message.

<a id="health-indicators"></a>
### Chỉ báo sức khỏe (Health Indicators)

Các [metric single stat](https://grafana.com/docs/features/panels/singlestat/) ở đầu dashboard thể hiện sức khỏe của một cluster RabbitMQ. Trong trường hợp này có một cluster RabbitMQ, **rabbitmq-overview**, như thấy trong menu thả xuống **Cluster** ngay dưới tiêu đề dashboard.

Các panel trên mọi dashboard Grafana của RabbitMQ dùng màu khác nhau để thể hiện các trạng thái metric sau:

* **Xanh lá** nghĩa là giá trị metric nằm trong khoảng khỏe mạnh
* **Xanh dương** nghĩa là chưa tận dụng hết hoặc có suy giảm nào đó
* **Đỏ** nghĩa là giá trị metric thấp hơn hoặc cao hơn khoảng được coi là khỏe mạnh

![RabbitMQ Overview Dashboard Single-stat](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-single-stat.png)

Khoảng mặc định của các [metric single stat](https://grafana.com/docs/features/panels/singlestat/) **sẽ không tối ưu cho mọi** bản triển khai RabbitMQ. Ví dụ, trong môi trường có nhiều consumer và/hoặc giá trị prefetch cao, có hơn 1.000 message unacknowledged có thể hoàn toàn ổn. Có thể dễ dàng điều chỉnh các ngưỡng mặc định cho hợp với workload và hệ thống. Người dùng nên xem lại các khoảng này và tinh chỉnh theo workload, cách giám sát và vận hành, cùng mức chấp nhận dương tính giả của mình.

<a id="graphs"></a>
### Metric và đồ thị (Metrics and Graphs)

Phần lớn metric RabbitMQ và runtime được biểu diễn bằng đồ thị trong Grafana: chúng là các giá trị thay đổi theo thời gian. Đây là cách đơn giản và rõ ràng nhất để trực quan hóa sự thay đổi của một khía cạnh nào đó trong hệ thống. Biểu đồ theo thời gian giúp dễ hiểu sự thay đổi của các metric chính: tốc độ message, memory mỗi node trong cluster dùng, hoặc số connection đồng thời. Mọi metric trừ chỉ báo sức khỏe đều **riêng theo node**, nghĩa là chúng biểu diễn giá trị của metric trên một node.

Một số metric, như các panel nhóm dưới **CONNECTIONS**, được xếp chồng để thể hiện trạng thái của **cả cluster**. Các metric này được thu thập trên từng node và nhóm lại về mặt hiển thị, giúp dễ nhận ra khi, ví dụ, một node phục vụ số connection không cân xứng.

Chúng tôi gọi cluster RabbitMQ như vậy là **mất cân bằng**, nghĩa là ít nhất ở một số mặt, thiểu số node làm phần lớn công việc.

Trong ví dụ dưới đây, connection được phân bố đều trên mọi node phần lớn thời gian:

![RabbitMQ Overview Dashboard CONNECTIONS](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-connections.png)

<a id="graph-colour-labelling"></a>
### Gán màu trên đồ thị (Colour Labelling in Graphs)

Mọi metric trên mọi đồ thị gắn với tên node cụ thể. Ví dụ, mọi metric vẽ màu xanh lá thuộc về node có `0` trong tên, vd. `rabbit@rmq0`. Điều này giúp dễ liên hệ metric của một node cụ thể giữa các đồ thị. Metric của node đầu tiên, được giả định có `0` trong tên, luôn hiện màu xanh lá trên mọi đồ thị.

Cần nhớ khía cạnh này khi dùng dashboard RabbitMQ Overview. **Nếu dùng quy ước đặt tên node khác, màu sẽ không nhất quán giữa các đồ thị**: xanh lá có thể đại diện cho `rabbit@foo` trên đồ thị này và `rabbit@bar` trên đồ thị khác.

Khi đó phải cập nhật các panel để dùng cách đặt tên node khác.

<a id="graph-thresholds"></a>
### Ngưỡng trên đồ thị (Thresholds in Graphs)

Phần lớn metric có ngưỡng cấu hình sẵn. Chúng xác định ranh giới hoạt động dự kiến của metric. Trên đồ thị, chúng hiện thành các vùng cam hoặc đỏ bán trong suốt, như trong ví dụ dưới đây.

![RabbitMQ Overview Dashboard Single-stat](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-memory-threshold.png)

Giá trị metric trong vùng **cam** báo hiệu một ngưỡng định trước đã bị vượt. Điều này có thể chấp nhận được, đặc biệt nếu metric hồi phục. Metric tới gần vùng cam được coi là ở trạng thái khỏe mạnh.

Giá trị metric trong vùng **đỏ** cần được chú ý và có thể cho thấy dịch vụ suy giảm ở dạng nào đó. Ví dụ, metric trong vùng đỏ có thể cho biết một [alarm](../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) đang có hiệu lực, hoặc node đã [hết file descriptor](../how-to-manage-rabbitmq/06-networking/06-01-networking.md) và không nhận thêm connection hay mở file mới được nữa.

Trong ví dụ trên, ta có một cluster RabbitMQ chạy ở mức memory tối ưu, ngay trên ngưỡng cảnh báo. Nếu có đợt tăng message publish cần lưu trong RAM, lượng memory node dùng tăng lên và metric trên đồ thị đi xuống (vì nó biểu thị lượng memory **khả dụng**).

Vì hệ thống có nhiều memory khả dụng hơn lượng cấp cho node RabbitMQ chạy trên đó, ta thấy đường đồ thị tụt xuống dưới **0 B**. Điều này nhấn mạnh tầm quan trọng của việc chừa memory dự phòng cho hệ điều hành, các tác vụ nội bộ gây đợt tăng memory ngắn, và các tiến trình khác. Khi node RabbitMQ dùng hết memory được phép dùng, một [memory alarm](../how-to-manage-rabbitmq/08-resource-management/08-03-alarms.md) được kích hoạt và publisher trên cả cluster bị chặn.

Ở phía phải đồ thị, ta thấy consumer đuổi kịp và lượng memory dùng giảm xuống. Điều đó xóa memory alarm trên node và nhờ vậy publisher được bỏ chặn. Metric này và các metric liên quan trên cluster sau đó sẽ trở về trạng thái tối ưu.

<a id="graph-thresholds-are-system-specific"></a>
### Nhiều metric không có ngưỡng "đúng" (There is No "Right" Threshold for Many Metrics)

Lưu ý các ngưỡng dashboard Grafana dùng phải có giá trị mặc định. Dù người phát triển dashboard chọn giá trị nào, nó **sẽ không phù hợp với mọi môi trường và workload**.

Một số workload có thể cần ngưỡng cao hơn, số khác có thể chọn hạ xuống. Dù các mặc định sẽ đủ tốt trong nhiều trường hợp, **người vận hành phải xem lại và điều chỉnh ngưỡng** theo yêu cầu cụ thể của mình.

<a id="graph-documentation"></a>
### Tài liệu liên quan cho đồ thị (Relevant Documentation for Graphs)

Phần lớn metric có biểu tượng trợ giúp ở góc trên bên trái của panel.

![RabbitMQ Overview Dashboard Single-stat](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-disk-documentation.png)

Một số, như metric dung lượng đĩa khả dụng, có link tới trang riêng trong [tài liệu RabbitMQ](https://www.rabbitmq.com/docs). Các trang này chứa thông tin liên quan tới metric. Rất nên làm quen với các hướng dẫn được link tới; chúng giúp người vận hành hiểu rõ hơn ý nghĩa của metric.

<a id="spot-anti-patterns"></a>
### Dùng đồ thị để nhận ra anti-pattern (Using Graphs to Spot Anti-patterns)

Mọi metric vẽ màu đỏ gợi ý một anti-pattern trong hệ thống. Các đồ thị như vậy cố làm nổi bật cách dùng RabbitMQ chưa tối ưu. **Nên điều tra đồ thị đỏ có metric khác 0**. Các metric đó có thể cho thấy vấn đề trong cấu hình RabbitMQ hoặc hành động chưa tối ưu của client ([publisher](../how-to-use-rabbitmq/01-publishing-messages/01-00-publishers.md) hoặc [consumer](../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md)).

Trong ví dụ dưới đây, ta thấy việc dùng [consumer kiểu polling](../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md#polling) rất kém hiệu quả, chúng liên tục thăm dò dù phần lớn hoặc thậm chí mọi thao tác thăm dò không trả về message nào. Như mọi thuật toán dựa trên polling, cách này lãng phí và nên tránh khi có thể.

Để RabbitMQ [đẩy message tới consumer](../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md) hiệu quả hơn nhiều.

![RabbitMQ Overview Dashboard Antipatterns](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/rabbitmq-overview-dashboard-antipattern.png)

<a id="example-workloads"></a>
### Các workload ví dụ (Example Workloads)

[Repository của Prometheus plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_prometheus/docker) chứa các workload ví dụ dùng [PerfTest](https://rabbitmq.github.io/rabbitmq-perf-test/stable/htmlsingle/) để mô phỏng các workload khác nhau. Mục tiêu của chúng là làm mọi metric trong dashboard RabbitMQ Overview hoạt động. Các ví dụ này được làm ra để nhà phát triển và người vận hành sửa và mở rộng tùy ý khi khám phá các metric, ngưỡng và hành vi của chúng.

Để triển khai một ứng dụng workload, chạy `docker compose -f docker-compose-overview.yml up -d`. Cùng lệnh đó sẽ triển khai lại ứng dụng sau khi file được cập nhật.

Để xóa mọi container workload, chạy `docker compose -f docker-compose-overview.yml down` hoặc

```bash
gmake down
```

<a id="other-dashboards"></a>
## Các dashboard khác: connection (liên kết) giữa các node, Raft và Erlang runtime (More Dashboards: Inter-Node Connections (Links), Raft and Erlang Runtime)

Còn hai dashboard Grafana nữa: **RabbitMQ-Raft** và **Erlang-Distribution**. Chúng thu thập và trực quan hóa metric liên quan tới thuật toán đồng thuận Raft (được [quorum queue](../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và các tính năng khác dùng) cũng như các [metric runtime](../how-to-manage-rabbitmq/09-operations/09-02-runtime.md) chi tiết hơn như trạng thái connection giữa các node (liên kết giao tiếp), ví dụ buffer của chúng.

Các dashboard này có cluster RabbitMQ và instance PerfTest tương ứng, khởi động và dừng giống dashboard Overview. Bạn cứ thoải mái thử các workload khác nằm trong [cùng thư mục `docker`](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_prometheus/docker).

Ví dụ, manifest Compose `docker-compose-dist-tls.yml` nhằm tạo áp lực lên [liên kết giao tiếp giữa các node](../how-to-manage-rabbitmq/07-clustering/07-01-clustering.md). Workload này dùng nhiều tài nguyên hệ thống. `docker-compose-qq.yml` chứa một workload quorum queue.

Để dừng và xóa mọi container các workload dùng, chạy `docker compose -f [file] down` hoặc

```bash
make down
```

<a id="installation"></a>
## Cài đặt (Installation)

Khác với phần [Bắt đầu nhanh](#quick-start) ở trên, phần này trình bày thiết lập giám sát hướng tới production.

Chúng tôi giả định các công cụ sau đã được cấp phát và đang chạy:

 * Một [cluster RabbitMQ 3.11 gồm 3 node](../how-to-manage-rabbitmq/07-clustering/07-02-cluster-formation.md)
 * Prometheus, gồm cả kết nối mạng tới mọi node của cluster RabbitMQ
 * Grafana, gồm cả cấu hình khai báo instance Prometheus trên là một trong các nguồn dữ liệu

<a id="rabbitmq-configuration"></a>
### Cấu hình RabbitMQ (RabbitMQ Configuration)

#### Tên cluster (Cluster Name)

Bước đầu tiên là đặt cho cluster RabbitMQ một tên mô tả để phân biệt được với các cluster khác.

Để biết tên hiện tại của cluster, dùng

```bash
rabbitmq-diagnostics -q cluster_status
```

Có thể chạy lệnh này với bất kỳ node nào của cluster. Nếu tên cluster hiện tại đã dễ phân biệt và phù hợp, bỏ qua phần còn lại của đoạn này. Để đổi tên cluster, chạy lệnh sau (tên dùng ở đây chỉ là ví dụ):

```bash
rabbitmqctl -q set_cluster_name testing-prometheus
```

### Bật `rabbitmq_prometheus` (Enable `rabbitmq_prometheus`)

Tiếp theo, bật [plugin](../how-to-use-rabbitmq/06-plugins/06-00-plugins.md) **rabbitmq_prometheus** trên mọi node:

```bash
rabbitmq-plugins enable rabbitmq_prometheus
```

Output sẽ tương tự như sau:

```ini
rabbitmq-plugins enable rabbitmq_prometheus

Enabling plugins on node rabbit@ed9618ea17c9:
rabbitmq_prometheus
The following plugins have been configured:
  rabbitmq_management_agent
  rabbitmq_prometheus
  rabbitmq_web_dispatch
Applying plugin configuration to rabbit@ed9618ea17c9...
The following plugins have been enabled:
  rabbitmq_management_agent
  rabbitmq_prometheus
  rabbitmq_web_dispatch

started 3 plugins.
```

Để xác nhận RabbitMQ giờ đã cung cấp metric ở định dạng Prometheus, lấy vài dòng đầu bằng `curl` hoặc công cụ tương tự:

```bash
curl -s localhost:15692/metrics | head -n 3
# TYPE erlang_mnesia_held_locks gauge
# HELP erlang_mnesia_held_locks Number of held locks.
erlang_mnesia_held_locks{node="rabbit@65f1a10aaffa",cluster="rabbit@65f1a10aaffa"} 0
```

Lưu ý RabbitMQ cung cấp metric trên một cổng TCP riêng, mặc định là `15692`.

### Bật xác thực (tùy chọn) (Enable Authentication (Optional))

Có thể tùy chọn bật xác thực HTTP cho endpoint metric. Nếu muốn, thêm:

```
prometheus.authentication.enabled = true
```

vào file cấu hình RabbitMQ.

<a id="prometheus-configuration"></a>
### Cấu hình Prometheus (Prometheus Configuration)

Khi RabbitMQ đã được cấu hình cung cấp metric cho Prometheus, phải cho Prometheus biết nên scrape metric RabbitMQ từ đâu. Có một số cách làm việc này. Xem [tài liệu cấu hình Prometheus](https://prometheus.io/docs/prometheus/latest/configuration/configuration/) chính thức. Cũng có hướng dẫn [những bước đầu với Prometheus](https://prometheus.io/docs/introduction/first_steps/) cho người mới.

#### Khoảng thời gian thu thập và scrape metric (Metric Collection and Scraping Intervals)

Prometheus định kỳ scrape (đọc) metric từ các hệ thống nó giám sát, mặc định mỗi 60 giây. Metric RabbitMQ cũng được cập nhật định kỳ, mặc định mỗi 5 giây. Vì [giá trị này cấu hình được](../how-to-use-rabbitmq/06-plugins/06-01-management.md#statistics-interval), hãy kiểm tra khoảng thời gian cập nhật metric bằng cách chạy lệnh sau trên bất kỳ node nào:

```bash
rabbitmq-diagnostics environment | grep collect_statistics_interval
# => {collect_statistics_interval,5000}
```

Giá trị trả về **tính bằng mili giây**.

Với hệ thống production, chúng tôi khuyến nghị giá trị tối thiểu `15s` cho khoảng scrape của Prometheus và `10000` (10s) cho `collect_statistics_interval` của RabbitMQ. Với các giá trị này, Prometheus không scrape RabbitMQ quá thường xuyên, và RabbitMQ không cập nhật metric một cách không cần thiết. Nếu bạn cấu hình giá trị khác cho khoảng scrape của Prometheus, nhớ đặt khoảng thời gian phù hợp khi trực quan hóa metric trong Grafana bằng `rate()`: [4 lần khoảng scrape được coi là an toàn](https://www.robustperception.io/what-range-should-i-use-with-rate).

Khi dùng tự động làm mới mặc định 5 giây của Management UI, giữ giá trị mặc định của `collect_statistics_interval` là tối ưu. Vì lý do này, cả hai khoảng mặc định đều là `5000` ms (5 giây).

Để xác nhận Prometheus đang scrape metric RabbitMQ từ mọi node, bảo đảm mọi endpoint RabbitMQ đều ở trạng thái **Up** trên trang Targets của Prometheus, như dưới đây:

![Prometheus RabbitMQ Targets](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/prometheus-targets.png)

<a id="port"></a>
### Giao diện mạng và cổng (Network Interface and Port)

Cổng được cấu hình bằng khóa `prometheus.tcp.port`:

```ini
prometheus.tcp.port = 15692
```

Có thể cấu hình giao diện mạng mà endpoint API của Prometheus plugin dùng, tương tự [listener của giao thức nhắn tin](../how-to-manage-rabbitmq/06-networking/06-01-networking.md#interfaces), bằng khóa `prometheus.tcp.ip`:

```ini
prometheus.tcp.ip = 0.0.0.0
```

Để kiểm tra node đang chạy dùng giao diện và cổng nào, dùng `rabbitmq-diagnostics`:

```bash
rabbitmq-diagnostics -s listeners
# => Interface: [::], port: 15692, protocol: http/prometheus, purpose: Prometheus exporter API over HTTP
```

hoặc [các công cụ như `lsof`, `ss` hay `netstat`](../how-to-manage-rabbitmq/06-networking/06-03-troubleshooting-networking.md#ports).

<a id="metric-aggregation"></a>
### Metric tổng hợp và metric theo từng đối tượng (Aggregated and Per-Object Metrics)

RabbitMQ trả về được metric Prometheus ở hai chế độ:

1. Tổng hợp: metric được tổng hợp theo tên. Chế độ này có chi phí hiệu năng thấp hơn, kích thước output không đổi kể cả khi số đối tượng (vd. connection và queue) tăng.
2. Theo từng đối tượng: một metric riêng cho **mỗi cặp đối tượng-metric**. Với số lượng lớn thực thể phát thống kê, vd. nhiều connection và queue, chế độ này có thể cho payload rất lớn và tốn nhiều tài nguyên CPU để serialize dữ liệu ra output.

Tổng hợp metric là lựa chọn dễ dự đoán và thực tế hơn cho các bản triển khai lớn. Nó mở rộng rất tốt theo số đối tượng phát metric trong hệ thống (connection, channel, queue, consumer, v.v.) nhờ giữ kích thước và thời gian phản hồi nhỏ. Nó cũng dễ trực quan hóa.

Nhược điểm của tổng hợp metric là mất độ chi tiết của dữ liệu. Không thể có metric và cảnh báo theo từng đối tượng khi tổng hợp. Metric của từng đối tượng, dù rất hữu ích trong một số trường hợp, cũng khó trực quan hóa. Hãy thử hình dung một biểu đồ vẽ 200K connection trông thế nào và người vận hành có hiểu được nó không.

<a id="default-endpoint"></a>
### Endpoint Prometheus: `/metrics` (Prometheus endpoints: `/metrics`)

Theo mặc định, Prometheus (và các giải pháp tương thích Prometheus khác) mong đợi metric có ở đường dẫn `/metrics`. RabbitMQ mặc định trả về metric tổng hợp trên endpoint này.

Nếu bạn muốn trả về metric theo từng đối tượng (không tổng hợp) trên endpoint `/metrics`, đặt `prometheus.return_per_object_metrics` là `true`:

```ini
# can result in a really excessive output produced,
# only suitable for environments with a relatively small
# number of metrics-emitting objects such as connections and queues
prometheus.return_per_object_metrics = true
```

<a id="memory-breakdown-endpoint"></a>
### Endpoint Prometheus: `/metrics/memory-breakdown` (Prometheus endpoints: `/metrics/memory-breakdown`)

Endpoint này cung cấp metric tương tự output của `rabbitmq-diagnostics memory_breakdown`. Nó tổng hợp mức dùng memory theo các thành phần khác nhau để cho cái nhìn chi tiết hơn về nơi memory được cấp phát.

Phân rã memory là endpoint riêng, vì cung cấp thông tin này cần duyệt qua mọi tiến trình Erlang. Điều này không thành vấn đề trong phần lớn hệ thống, nhưng trở nên tương đối tốn kém trong các bản triển khai lớn. Trong hệ thống có hàng chục nghìn (hoặc nhiều hơn) connection và/hoặc queue (mỗi connection và queue là ít nhất 1 tiến trình), nên hoặc không dùng endpoint này, hoặc scrape nó không thường xuyên.

<a id="per-object-endpoint"></a>
### Endpoint Prometheus: `/metrics/per-object` (Prometheus endpoints: `/metrics/per-object`)

RabbitMQ cung cấp một endpoint riêng

```
GET /metrics/per-object
```

luôn trả về metric theo từng đối tượng, bất kể giá trị của `prometheus.return_per_object_metrics`. Vì vậy bạn có thể giữ giá trị mặc định của `prometheus.return_per_object_metrics`, là `false`, mà vẫn scrape metric theo từng đối tượng khi cần, bằng cách đặt `metrics_path = /metrics/per-object` trong cấu hình target của Prometheus (xem thêm ở [tài liệu Prometheus](https://prometheus.io/docs/prometheus/latest/configuration/configuration/#scrape_config)).

<a id="detailed-endpoint"></a>
### Endpoint Prometheus: `/metrics/detailed` (Prometheus endpoints: `/metrics/detailed`)

Như đã nói, dùng metric theo từng đối tượng trong môi trường có nhiều thực thể rất tốn tính toán. Ví dụ, `/metrics/per-object` trả về mọi metric của mọi thực thể trong hệ thống, kể cả khi nhiều metric không được phần lớn client (như công cụ giám sát) dùng.

Vì vậy có một endpoint riêng cho metric theo từng đối tượng, cho phép bên gọi chỉ truy vấn những metric họ cần:

```
GET /metrics/detailed
```

Theo mặc định nó không trả về metric nào. Phải cung cấp mọi nhóm metric và bộ lọc cần dùng qua tham số truy vấn. Ví dụ,

```
GET /metrics/detailed?vhost=vhost-1&vhost=vhost-2&family=queue_coarse_metrics&family=queue_consumer_count
```

sẽ chỉ trả về các metric được yêu cầu và bỏ đi, chẳng hạn, mọi metric channel mà client này không quan tâm.

Endpoint này hỗ trợ các tham số sau:

* Không hoặc nhiều giá trị `family`. Chỉ các nhóm metric được yêu cầu mới được trả về. Danh sách đầy đủ ở bên dưới
* Không hoặc nhiều giá trị `vhost`: khi được cung cấp, các metric liên quan tới queue và exchange (`queue_coarse_metrics`, `queue_consumer_count`, `queue_metrics`, `queue_delivery_metrics`, `exchange_metrics`, `queue_exchange_metrics` và `ra_metrics`) chỉ được trả về cho các queue trong các virtual host đã cho
* Không hoặc một giá trị `queue`: một biểu thức chính quy. Khi được cung cấp, chỉ queue có tên khớp regex mới nằm trong phản hồi. Điều này áp dụng cho mọi nhóm metric liên quan tới queue. Chỉ nhận một tham số `queue`

Metric trả về dùng tiền tố khác: `rabbitmq_detailed_` (thay cho `rabbitmq_` mà các endpoint khác dùng). Nghĩa là có thể dùng endpoint này cùng `GET /metrics`, và các công cụ dựa vào endpoint khác không bị ảnh hưởng.

Vì gần như luôn truy vấn và phục vụ ít dữ liệu hơn, endpoint này gây ít tải hơn cho hệ thống. Ví dụ,

```
GET /metrics/detailed?family=queue_coarse_metrics&family=queue_consumer_count
```

cung cấp vừa đủ metric để xác định có bao nhiêu message trong queue và các queue đó có bao nhiêu consumer. Trong một số môi trường, truy vấn này **hiệu quả hơn tới 60 lần** so với truy vấn `GET /metrics/per-object` chỉ để lấy vài metric từ phản hồi.

<a id="detailed-endpoint-queue-filter"></a>
#### Lọc theo tên queue (Filtering by Queue Name)

Tham số `queue` nhận một biểu thức chính quy và kết hợp được với tham số `vhost`.

Để chỉ trả về metric của các queue có tên bắt đầu bằng `orders-`:

```
GET /metrics/detailed?family=queue_coarse_metrics&queue=^orders-
```

Để kết hợp lọc theo tên queue và virtual host:

```
GET /metrics/detailed?family=queue_coarse_metrics&vhost=production&queue=^orders-
```

#### Metric chung (Generic metrics)

Đây là một số metric chung, không nói tới queue/connection/v.v. cụ thể nào.

##### Luân chuyển connection/channel/queue (Connection/channel/queue churn)

Nhóm dưới `connection_churn_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_connections_opened_total | Tổng số connection đã mở |
| rabbitmq_detailed_connections_closed_total | Tổng số connection đã đóng hoặc bị kết thúc |
| rabbitmq_detailed_channels_opened_total | Tổng số channel đã mở |
| rabbitmq_detailed_channels_closed_total | Tổng số channel đã đóng |
| rabbitmq_detailed_queues_declared_total | Tổng số queue đã declare |
| rabbitmq_detailed_queues_created_total | Tổng số queue đã tạo |
| rabbitmq_detailed_queues_deleted_total | Tổng số queue đã xóa |

##### Erlang VM/I/O đĩa qua RabbitMQ (Erlang VM/Disk IO via RabbitMQ)

Nhóm dưới `node_coarse_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_process_open_fds | Số file descriptor đang mở |
| rabbitmq_detailed_process_open_tcp_sockets | Số socket TCP đang mở |
| rabbitmq_detailed_process_resident_memory_bytes | Memory đã dùng, tính bằng byte |
| rabbitmq_detailed_disk_space_available_bytes | Dung lượng đĩa khả dụng, tính bằng byte |
| rabbitmq_detailed_erlang_processes_used | Số tiến trình Erlang đã dùng |
| rabbitmq_detailed_erlang_gc_runs_total | Tổng số lần chạy bộ dọn rác của Erlang |
| rabbitmq_detailed_erlang_gc_reclaimed_bytes_total | Tổng số byte memory bộ dọn rác của Erlang thu hồi |
| rabbitmq_detailed_erlang_scheduler_context_switches_total | Tổng số lần chuyển ngữ cảnh của scheduler Erlang |

Nhóm dưới `node_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_process_max_fds | Giới hạn file descriptor mở |
| rabbitmq_detailed_process_max_tcp_sockets | Giới hạn socket TCP mở |
| rabbitmq_detailed_resident_memory_limit_bytes | Ngưỡng trên của memory, tính bằng byte |
| rabbitmq_detailed_disk_space_available_limit_bytes | Ngưỡng dưới của dung lượng đĩa trống, tính bằng byte |
| rabbitmq_detailed_erlang_processes_limit | Giới hạn tiến trình Erlang |
| rabbitmq_detailed_erlang_scheduler_run_queue | Run queue của scheduler Erlang |
| rabbitmq_detailed_erlang_net_ticktime_seconds | Khoảng heartbeat giữa các node |
| rabbitmq_detailed_erlang_uptime_seconds | Thời gian hoạt động của node |

Nhóm dưới `node_persister_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_io_read_ops_total | Tổng số thao tác đọc I/O |
| rabbitmq_detailed_io_read_bytes_total | Tổng số byte I/O đã đọc |
| rabbitmq_detailed_io_write_ops_total | Tổng số thao tác ghi I/O |
| rabbitmq_detailed_io_write_bytes_total | Tổng số byte I/O đã ghi |
| rabbitmq_detailed_io_sync_ops_total | Tổng số thao tác sync I/O |
| rabbitmq_detailed_io_seek_ops_total | Tổng số thao tác seek I/O |
| rabbitmq_detailed_io_reopen_ops_total | Tổng số lần file được mở lại |
| rabbitmq_detailed_schema_db_ram_tx_total | Tổng số transaction trong memory của Schema DB |
| rabbitmq_detailed_schema_db_disk_tx_total | Tổng số transaction trên đĩa của Schema DB |
| rabbitmq_detailed_msg_store_read_total | Tổng số thao tác đọc của Message Store |
| rabbitmq_detailed_msg_store_write_total | Tổng số thao tác ghi của Message Store |
| rabbitmq_detailed_queue_index_read_ops_total | Tổng số thao tác đọc của Queue Index |
| rabbitmq_detailed_queue_index_write_ops_total | Tổng số thao tác ghi của Queue Index |
| rabbitmq_detailed_io_read_time_seconds_total | Tổng thời gian đọc I/O |
| rabbitmq_detailed_io_write_time_seconds_total | Tổng thời gian ghi I/O |
| rabbitmq_detailed_io_sync_time_seconds_total | Tổng thời gian sync I/O |
| rabbitmq_detailed_io_seek_time_seconds_total | Tổng thời gian seek I/O |

##### Metric liên quan tới Raft (quorum queue, stream) (Raft-related (Quorum queues, streams) metrics)

Nhóm dưới `ra_metrics`:

> *Ghi chú của người dịch:* bảng ở nguồn lặp lại vài dòng (`raft_segments`, `raft_wal_files`, `raft_bytes_written`, `raft_entries`, `raft_mem_tables`). Bản dịch chỉ giữ mỗi metric một dòng.

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_raft_bytes_written | Số byte đã ghi |
| rabbitmq_detailed_raft_entries | Số entry đã ghi |
| rabbitmq_detailed_raft_mem_tables | Số bảng trong memory đã xử lý |
| rabbitmq_detailed_raft_segments | Số segment đã ghi |
| rabbitmq_detailed_raft_wal_files | Số file write-ahead log đã tạo |
| rabbitmq_detailed_raft_forced_gcs | Số lần buộc chạy dọn rác |
| rabbitmq_detailed_raft_commit_index | Commit index hiện tại. |
| rabbitmq_detailed_raft_commands | Tổng số lệnh leader nhận |
| rabbitmq_detailed_raft_term_and_voted_for_updates | Tổng số lần cập nhật term và voted for |
| rabbitmq_detailed_raft_aux_commands | Tổng số lệnh aux đã nhận |
| rabbitmq_detailed_raft_num_segments | Số file segment không rỗng. |
| rabbitmq_detailed_raft_read_segment | Tổng số segment đã đọc |
| rabbitmq_detailed_raft_last_written_index | Index cuối cùng của log đã được ghi và fsync đầy đủ. |
| rabbitmq_detailed_raft_read_ops | Tổng số thao tác đọc |
| rabbitmq_detailed_raft_term | Term hiện tại. |
| rabbitmq_detailed_raft_snapshot_bytes_written | Số byte snapshot đã ghi (không tính đã cài đặt) |
| rabbitmq_detailed_raft_command_flushes | Tổng số lô lệnh ưu tiên thấp đã ghi |
| rabbitmq_detailed_raft_commit_latency_seconds | Thời gian xấp xỉ từ lúc một entry được ghi vào log tới khi nó được commit. |
| rabbitmq_detailed_raft_local_queries | Tổng số truy vấn cục bộ |
| rabbitmq_detailed_raft_aer_received_follower_empty | Tổng số append entries rỗng mà follower nhận |
| rabbitmq_detailed_raft_msgs_sent | Mọi message đã gửi (trừ message gửi tới wal) |
| rabbitmq_detailed_raft_aer_replies_success | Tổng số append entries thành công đã nhận |
| rabbitmq_detailed_raft_write_ops | Tổng số thao tác ghi |
| rabbitmq_detailed_raft_checkpoint_bytes_written | Số byte checkpoint đã ghi |
| rabbitmq_detailed_raft_read_mem_table | Tổng số lần đọc từ mem table |
| rabbitmq_detailed_raft_read_cache | Không dùng. Tổng số lần đọc cache |
| rabbitmq_detailed_raft_open_segments | Số segment đang mở |
| rabbitmq_detailed_raft_snapshots_written | Tổng số snapshot đã ghi |
| rabbitmq_detailed_raft_last_applied | Index được áp dụng cuối cùng. Có thể lùi lại nếu ra server khởi động lại. |
| rabbitmq_detailed_raft_invalid_reply_mode_commands | Tổng số lệnh nhận được có reply-mode không hợp lệ |
| rabbitmq_detailed_raft_snapshots_sent | Tổng số snapshot đã gửi |
| rabbitmq_detailed_raft_checkpoints_written | Tổng số checkpoint đã ghi |
| rabbitmq_detailed_raft_send_msg_effects_sent | Tổng số effect send_msg đã thực thi |
| rabbitmq_detailed_raft_write_resends | Tổng số lần gửi lại thao tác ghi |
| rabbitmq_detailed_raft_last_index | Index cuối cùng của log. |
| rabbitmq_detailed_raft_checkpoint_index | Checkpoint index hiện tại. |
| rabbitmq_detailed_raft_read_closed_mem_tbl | Không dùng. Tổng số bảng memory đã đóng |
| rabbitmq_detailed_raft_rpcs_sent | Tổng số rpc, gồm cả append_entries_rpcs |
| rabbitmq_detailed_raft_dropped_sends | Tổng số lần gửi message bị bỏ do trả về noconnect hoặc nosuspend |
| rabbitmq_detailed_raft_effective_machine_version | Số phiên bản hiệu lực hiện tại của machine. |
| rabbitmq_detailed_raft_batches | Số lô đã ghi |
| rabbitmq_detailed_raft_release_cursors | Tổng số lần cập nhật release cursor |
| rabbitmq_detailed_raft_checkpoints | Số effect checkpoint đã thực thi |
| rabbitmq_detailed_raft_snapshot_installed | Tổng số snapshot đã cài đặt |
| rabbitmq_detailed_raft_pre_vote_elections | Tổng số cuộc bầu cử pre-vote |
| rabbitmq_detailed_raft_aer_replies_fail | Tổng số append entries thất bại |
| rabbitmq_detailed_raft_snapshot_index | Snapshot index hiện tại. |
| rabbitmq_detailed_raft_fetch_term | Tổng số term đã lấy |
| rabbitmq_detailed_raft_reserved_2 | Bộ đếm dành sẵn |
| rabbitmq_detailed_raft_reserved_1 | Bộ đếm dành sẵn |
| rabbitmq_detailed_raft_consistent_queries | Tổng số yêu cầu truy vấn nhất quán |
| rabbitmq_detailed_raft_checkpoints_promoted | Số checkpoint được nâng thành snapshot |
| rabbitmq_detailed_raft_writes | Số entry đã ghi |
| rabbitmq_detailed_raft_aer_received_follower | Tổng số append entries mà follower nhận |
| rabbitmq_detailed_raft_elections | Tổng số cuộc bầu cử |

##### Metric xác thực (Auth metrics)

Nhóm dưới `auth_attempt_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_auth_attempts_total | Tổng số lần thử phân quyền |
| rabbitmq_detailed_auth_attempts_succeeded_total | Tổng số lần thử xác thực thành công |
| rabbitmq_detailed_auth_attempts_failed_total | Tổng số lần thử xác thực thất bại |

Nhóm dưới `auth_attempt_detailed_metrics`. Khi tổng hợp, chúng cộng lại bằng đúng các con số của `auth_attempt_metrics`.

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_auth_attempts_detailed_total | Tổng số lần thử phân quyền, kèm thông tin nguồn |
| rabbitmq_detailed_auth_attempts_detailed_succeeded_total | Tổng số lần thử phân quyền thành công, kèm thông tin nguồn |
| rabbitmq_detailed_auth_attempts_detailed_failed_total | Tổng số lần thử phân quyền thất bại, kèm thông tin nguồn |

> *Ghi chú của người dịch:* nguồn dùng lẫn "authorization" (phân quyền) và "authentication" (xác thực) cho cùng một nhóm metric; hai bảng trên dịch đúng theo nguồn.

#### Metric của queue (Queue metrics)

Mỗi metric trong nhóm này trỏ tới một queue qua label của nó. Vì vậy kích thước phản hồi ở đây tỷ lệ thuận với số queue nằm trên node.

Các metric dưới đây được liệt kê từ ít tốn kém nhất tới tốn kém nhất khi thu thập.

##### Metric thô của queue (Queue coarse metrics)

Nhóm dưới `queue_coarse_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_messages_ready | Số message sẵn sàng giao cho consumer |
| rabbitmq_detailed_queue_messages_unacked | Số message đã giao cho consumer nhưng chưa được acknowledge |
| rabbitmq_detailed_queue_messages | Tổng message ready và unacknowledged, tức tổng độ sâu của queue |
| rabbitmq_detailed_queue_process_reductions_total | Tổng số reduction của tiến trình queue |

##### Metric giao message của queue (Queue delivery metrics)

Các metric này tương tự nhóm `channel_queue_metrics` nhưng không có channel ID trong label. Chúng hữu ích để giám sát trạng thái của từng queue.

Nhóm dưới `queue_delivery_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_get_ack_total | Tổng số message lấy từ queue bằng basic.get ở chế độ acknowledge thủ công |
| rabbitmq_detailed_queue_get_total | Tổng số message lấy từ queue bằng basic.get ở chế độ acknowledge tự động |
| rabbitmq_detailed_queue_messages_delivered_ack_total | Tổng số message giao từ queue tới consumer ở chế độ acknowledge thủ công |
| rabbitmq_detailed_queue_messages_delivered_total | Tổng số message giao từ queue tới consumer ở chế độ acknowledge tự động |
| rabbitmq_detailed_queue_messages_redelivered_total | Tổng số message giao lại từ queue tới consumer |
| rabbitmq_detailed_queue_messages_acked_total | Tổng số message consumer đã acknowledge trên queue |
| rabbitmq_detailed_queue_get_empty_total | Tổng số lần thao tác basic.get không lấy được message nào từ queue |

##### Số consumer theo queue (Per-queue consumer count)

Nhóm dưới `queue_consumer_count`. Đây là tập con của `queue_metrics` và bị bỏ qua nếu `queue_metrics` được yêu cầu:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_consumers | Số consumer trên queue |

Metric này hữu ích để phát hiện nhanh vấn đề với consumer (vd. khi không có consumer nào online). Vì vậy nó được cung cấp riêng.

##### Metric chi tiết của queue (Detailed queue metrics)

Nhóm dưới `queue_metrics`. Nhóm này chứa mọi metric của mọi queue và có thể tương đối tốn kém khi tạo ra:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_consumers | Số consumer trên queue |
| rabbitmq_detailed_queue_consumer_capacity | Consumer capacity |
| rabbitmq_detailed_queue_consumer_utilisation | Giống consumer capacity |
| rabbitmq_detailed_queue_process_memory_bytes | Memory tiến trình Erlang của queue dùng, tính bằng byte |
| rabbitmq_detailed_queue_messages_ram | Số message ready và unacknowledged lưu trong memory |
| rabbitmq_detailed_queue_messages_ram_bytes | Kích thước message ready và unacknowledged lưu trong memory |
| rabbitmq_detailed_queue_messages_ready_ram | Số message ready lưu trong memory |
| rabbitmq_detailed_queue_messages_unacked_ram | Số message unacknowledged lưu trong memory |
| rabbitmq_detailed_queue_messages_persistent | Số message persistent |
| rabbitmq_detailed_queue_messages_persistent_bytes | Kích thước message persistent, tính bằng byte |
| rabbitmq_detailed_queue_messages_bytes | Kích thước message ready và unacknowledged, tính bằng byte |
| rabbitmq_detailed_queue_messages_ready_bytes | Kích thước message ready, tính bằng byte |
| rabbitmq_detailed_queue_messages_unacked_bytes | Kích thước mọi message unacknowledged, tính bằng byte |
| rabbitmq_detailed_queue_messages_paged_out | Số message đã chuyển xuống đĩa |
| rabbitmq_detailed_queue_messages_paged_out_bytes | Kích thước message đã chuyển xuống đĩa, tính bằng byte |
| rabbitmq_detailed_queue_head_message_timestamp | Timestamp của message đầu tiên trong queue, nếu có |
| rabbitmq_detailed_queue_disk_reads_total | Tổng số lần queue đọc message từ đĩa |
| rabbitmq_detailed_queue_disk_writes_total | Tổng số lần queue ghi message xuống đĩa |
| rabbitmq_detailed_stream_segments | Tổng số file segment của stream |

#### Metric của exchange (Exchange metrics)

Mỗi metric trong nhóm này trỏ tới một exchange qua label của nó. Vì vậy kích thước phản hồi ở đây tỷ lệ thuận với số exchange nằm trên node.

Các metric này tương tự nhóm `channel_exchange_metrics` nhưng không có channel ID trong label. Chúng hữu ích để giám sát trạng thái của từng exchange.

Nhóm dưới `exchange_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_exchange_messages_published_total | Tổng số message publish tới exchange |
| rabbitmq_detailed_exchange_messages_confirmed_total | Tổng số message publish tới exchange và [đã được confirm](../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md#publisher-confirms) |
| rabbitmq_detailed_exchange_messages_unroutable_returned_total | Tổng số message publish dạng mandatory tới exchange và bị trả về publisher vì [không định tuyến được](../how-to-use-rabbitmq/01-publishing-messages/01-00-publishers.md#unroutable) |
| rabbitmq_detailed_exchange_messages_unroutable_dropped_total | Tổng số message publish dạng không mandatory tới exchange và bị bỏ vì [không định tuyến được](../how-to-use-rabbitmq/01-publishing-messages/01-00-publishers.md#unroutable) |

#### Metric queue-exchange (Queue-Exchange metrics)

Mỗi metric trong nhóm này trỏ tới một cặp queue-exchange qua label của nó.

Các metric này tương tự nhóm `channel_queue_exchange_metrics` nhưng không có channel ID trong label. Chúng hữu ích để giám sát trạng thái của từng cặp queue-exchange.

Nhóm dưới `queue_exchange_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_exchange_messages_published_total | Tổng số message publish vào queue qua một exchange |

#### Metric của connection/channel (Connection/channel metrics)

Mọi metric ở đây có Erlang process ID của channel trong label. Dữ liệu này không đặc biệt hữu ích và chỉ có để phân biệt metric của các channel khác nhau.

Đây là các metric tốn kém nhất khi tạo ra.

##### Metric của connection (Connection metrics)

Nhóm dưới `connection_coarse_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_connection_incoming_bytes_total | Tổng số byte nhận trên connection |
| rabbitmq_detailed_connection_outgoing_bytes_total | Tổng số byte gửi trên connection |
| rabbitmq_detailed_connection_process_reductions_total | Tổng số reduction của tiến trình connection |

Nhóm dưới `connection_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_connection_incoming_packets_total | Tổng số gói nhận trên connection |
| rabbitmq_detailed_connection_outgoing_packets_total | Tổng số gói gửi trên connection |
| rabbitmq_detailed_connection_pending_packets | Số gói đang chờ gửi trên connection |
| rabbitmq_detailed_connection_channels | Số channel trên connection |

##### Metric chung của channel (General channel metrics)

Nhóm dưới `channel_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_channel_consumers | Số consumer trên channel |
| rabbitmq_detailed_channel_messages_unacked | Số message đã giao nhưng chưa được acknowledge |
| rabbitmq_detailed_channel_messages_unconfirmed | Số message đã publish nhưng chưa được confirm |
| rabbitmq_detailed_channel_messages_uncommitted | Số message nhận trong transaction nhưng chưa commit |
| rabbitmq_detailed_channel_acks_uncommitted | Số acknowledge message trong transaction chưa commit |
| rabbitmq_detailed_consumer_prefetch | Giới hạn message unacknowledged cho mỗi consumer |
| rabbitmq_detailed_channel_prefetch | Tổng giới hạn message unacknowledged cho mọi consumer trên channel |

Nhóm dưới `channel_process_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_channel_process_reductions_total | Tổng số reduction của tiến trình channel |

##### Metric của channel phân rã theo queue/exchange (Channel metrics with queue/exchange breakdowns)

Nhóm dưới `channel_exchange_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_channel_messages_published_total | Tổng số message publish tới exchange trên channel |
| rabbitmq_detailed_channel_messages_confirmed_total | Tổng số message publish tới exchange và được confirm trên channel |
| rabbitmq_detailed_channel_messages_unroutable_returned_total | Tổng số message publish dạng mandatory tới exchange và bị trả về publisher vì không định tuyến được |
| rabbitmq_detailed_channel_messages_unroutable_dropped_total | Tổng số message publish dạng không mandatory tới exchange và bị bỏ vì không định tuyến được |

Nhóm dưới `channel_queue_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_channel_get_ack_total | Tổng số message lấy bằng basic.get ở chế độ acknowledge thủ công |
| rabbitmq_detailed_channel_get_total | Tổng số message lấy bằng basic.get ở chế độ acknowledge tự động |
| rabbitmq_detailed_channel_messages_delivered_ack_total | Tổng số message giao cho consumer ở chế độ acknowledge thủ công |
| rabbitmq_detailed_channel_messages_delivered_total | Tổng số message giao cho consumer ở chế độ acknowledge tự động |
| rabbitmq_detailed_channel_messages_redelivered_total | Tổng số message giao lại cho consumer |
| rabbitmq_detailed_channel_messages_acked_total | Tổng số message consumer đã acknowledge |
| rabbitmq_detailed_channel_get_empty_total | Tổng số lần thao tác basic.get không lấy được message nào |

Nhóm dưới `channel_queue_exchange_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_queue_messages_published_total | Tổng số message publish tới các queue |

#### Metric của virtual host và exchange (Virtual hosts and exchange metrics)

Các metric bổ sung này có thể hữu ích khi virtual host hoặc exchange được tạo trong một cluster dùng chung. **Các metric này là toàn cluster, không phải cục bộ của node**. Vì vậy **không được tổng hợp** chúng trên các node của cluster.

Nhóm dưới `vhost_status`:

| Metric | Mô tả |
|---|---|
| rabbitmq_cluster_vhost_status | Một vhost cho trước có đang chạy không |

Nhóm dưới `exchange_names`:

| Metric | Mô tả |
|---|---|
| rabbitmq_cluster_exchange_name | Liệt kê các exchange mà không kèm thông tin nào khác. Giá trị này là toàn cluster. Lựa chọn ít tốn kém hơn thay cho `exchange_bindings` |

Nhóm dưới `exchange_bindings`:

| Metric | Mô tả |
|---|---|
| rabbitmq_cluster_exchange_bindings | Số binding của exchange. Giá trị này là toàn cluster. |

#### Metric của stream consumer (Stream consumer metrics)

Nhóm dưới `stream_consumer_metrics`:

| Metric | Mô tả |
|---|---|
| rabbitmq_detailed_stream_consumer_max_offset_lag | Độ trễ offset cao nhất của consumer với một stream cho trước |

<a id="timeout-configuration"></a>
### Timeout của endpoint scrape (Scraping Endpoint Timeouts)

Trong một số môi trường không có nhiều thực thể phát thống kê (queue, connection, channel); trong môi trường khác, endpoint HTTP để scrape có thể phải trả về cho client một tập dữ liệu khá lớn (vd. hàng nghìn dòng). Khi đó thời gian xử lý request có thể vượt quá một số timeout trong server HTTP nhúng và HTTP client mà Prometheus dùng.

Có thể tăng timeout của request HTTP phía plugin bằng các thiết lập `prometheus.tcp.idle_timeout`, `prometheus.tcp.inactivity_timeout`, `prometheus.tcp.request_timeout`.

 * `prometheus.tcp.inactivity_timeout` điều khiển timeout không hoạt động của connection TCP của HTTP(S) client. Khi chạm mức này, server HTTP sẽ đóng connection.
 * `prometheus.tcp.request_timeout` điều khiển khoảng thời gian client phải gửi một request HTTP.
 * `prometheus.tcp.idle_timeout` điều khiển khoảng thời gian client phải gửi thêm dữ liệu (nếu có) trong ngữ cảnh của một request HTTP.

Nếu dùng load balancer hoặc proxy giữa node Prometheus và các node RabbitMQ mà nó scrape, giá trị `inactivity_timeout` và `idle_timeout` nên ít nhất bằng, và thường lớn hơn, các giá trị timeout và không hoạt động mà load balancer dùng.

Đây là đoạn cấu hình ví dụ sửa các timeout:

```ini
prometheus.tcp.idle_timeout = 120000
prometheus.tcp.inactivity_timeout = 120000
prometheus.tcp.request_timeout = 120000
```

<a id="grafana-configuration"></a>
### Cấu hình Grafana (Grafana Configuration)

Thành phần cuối trong thiết lập này là Grafana. Nếu đây là lần đầu bạn tích hợp Grafana với Prometheus, hãy làm theo [hướng dẫn tích hợp chính thức](https://prometheus.io/docs/visualization/grafana/).

Sau khi Grafana được tích hợp với instance Prometheus đọc và lưu metric RabbitMQ, đã tới lúc import các dashboard Grafana do đội ngũ RabbitMQ duy trì. Xem [tutorial chính thức của Grafana](https://grafana.com/docs/reference/export_import/#importing-a-dashboard) về import dashboard.

Các dashboard Grafana cho RabbitMQ và Erlang là mã nguồn mở và có công khai trong repository GitHub [rabbitmq-server](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_prometheus/docker/grafana/dashboards).

Để import dashboard **RabbitMQ-Overview** vào Grafana:

1. Vào [trang web Grafana](https://grafana.com/orgs/rabbitmq) để xem danh sách dashboard Grafana chính thức của RabbitMQ.
1. Chọn [dashboard](https://grafana.com/grafana/dashboards/10991) **RabbitMQ-Overview**.
1. Bấm link **Download JSON** hoặc sao chép ID của dashboard.
1. Dán nội dung file vào Grafana, rồi bấm **Load**, như dưới đây:
    - Hoặc dán ID của dashboard vào trường **Grafana.com Dashboard**.

![Grafana Import Dashboard](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/prometheus/grafana-import-dashboard.png)

Lặp lại quy trình cho mọi dashboard Grafana khác mà bạn muốn dùng với bản triển khai RabbitMQ này.

Cuối cùng, đổi nguồn dữ liệu mặc định Grafana dùng thành `prometheus`.

Chúc mừng! RabbitMQ của bạn giờ đã được giám sát bằng Prometheus và Grafana!

<a id="tls"></a>
## Bảo mật endpoint scrape của Prometheus bằng TLS (Securing Prometheus Scraping Endpoint with TLS)

Có thể bảo mật metric Prometheus bằng TLS tương tự các listener khác. Ví dụ, trong [file cấu hình](../how-to-manage-rabbitmq/02-configuration/02-00-configure.md#configuration-files)

```ini
prometheus.ssl.port       = 15691
prometheus.ssl.cacertfile = /full/path/to/ca_certificate.pem
prometheus.ssl.certfile   = /full/path/to/server_certificate.pem
prometheus.ssl.keyfile    = /full/path/to/server_key.pem
prometheus.ssl.password   = password-if-keyfile-is-encrypted
## To enforce TLS (disable the non-TLS port):
# prometheus.tcp.listener = none
```

Để bật TLS có [kiểm tra peer](../how-to-manage-rabbitmq/06-networking/06-02-ssl.md#peer-verification), dùng cấu hình tương tự

```ini
prometheus.ssl.port       = 15691
prometheus.ssl.cacertfile = /full/path/to/ca_certificate.pem
prometheus.ssl.certfile   = /full/path/to/server_certificate.pem
prometheus.ssl.keyfile    = /full/path/to/server_key.pem
prometheus.ssl.password   = password-if-keyfile-is-encrypted
prometheus.ssl.verify     = verify_peer
prometheus.ssl.depth      = 2
prometheus.ssl.fail_if_no_peer_cert = true
## To enforce TLS (disable the non-TLS port):
# prometheus.tcp.listener = none
```
