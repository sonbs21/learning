# Suy luận về mức dùng memory (Reasoning About Memory Footprint)

> Nguồn: <https://www.rabbitmq.com/docs/memory-use>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Người vận hành cần suy luận được về mức dùng memory của node, cả tuyệt đối lẫn tương đối ("cái gì dùng nhiều memory nhất"). Đây là một khía cạnh quan trọng của việc [giám sát hệ thống](../../how-to-monitor-rabbitmq/monitoring.md).

Hướng dẫn này tập trung vào việc suy luận về mức dùng memory được báo (giám sát) của một node RabbitMQ, gồm cả phần [page cache của kernel](#page-cache), rất quan trọng cần hiểu khi dùng [stream và partitioned stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md).

Đi kèm với nó là vài hướng dẫn liên quan chặt chẽ:

 * [Ngưỡng memory alarm](./08-04-memory.md)
 * [Resource alarm](./08-03-alarms.md)

RabbitMQ cung cấp các công cụ báo và giúp phân tích mức dùng memory của node:

 * [`rabbitmq-diagnostics memory_breakdown`](../01-cli/01-00-cli.md)
 * [`rabbitmqadmin show memory_breakdown_in_percent`](../01-cli/01-01-management-cli.md) và [`rabbitmqadmin show memory_breakdown_in_bytes`](../01-cli/01-01-management-cli.md)
 * [`rabbitmq-diagnostics observer`](../01-cli/01-00-cli.md) cho cái nhìn rất chi tiết về mức dùng memory ở mức tiến trình Erlang
 * Giám sát dựa trên [Prometheus và Grafana](../../how-to-monitor-rabbitmq/01-prometheus.md) cho phép quan sát phân rã memory theo thời gian
 * [Management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) cho cùng bản phân rã trên trang node như `rabbitmq-diagnostics status`
 * [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#http-api) cho cùng thông tin như management UI, hữu ích [cho việc giám sát](../../how-to-monitor-rabbitmq/monitoring.md)
 * [rabbitmq-top](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_top) và `rabbitmq-diagnostics observer` cho cái nhìn chi tiết hơn theo từng tiến trình Erlang, kiểu [top](https://en.wikipedia.org/wiki/Top_(software))

Lấy bản phân rã memory của node nên là bước đầu tiên khi suy luận về mức dùng memory của node.

Lưu ý mọi phép đo đều phần nào là xấp xỉ, dựa trên giá trị mà runtime bên dưới hoặc kernel trả về tại một thời điểm cụ thể, thường trong cửa sổ 5 giây.

<a id="containers"></a>
## Chạy RabbitMQ trong container và trên Kubernetes (Running RabbitMQ in Containers and on Kubernetes)

Khi RabbitMQ chạy trong môi trường dùng cgroups, cụ thể là các môi trường container và Kubernetes, phải tính tới một số khía cạnh liên quan tới [giới hạn memory](./08-04-memory.md#absolute-limit) và [page cache của kernel](#page-cache), đặc biệt trong cluster có dùng stream và super stream.

<a id="breakdown"></a>
## Phân rã mức dùng memory (Memory Use Breakdown)

Node RabbitMQ có thể báo phân rã mức dùng memory của nó. Bản phân rã là một danh sách các hạng mục (liệt kê bên dưới) kèm mức dùng memory của từng hạng mục.

Mỗi hạng mục là tổng mức dùng memory do runtime báo của mọi tiến trình hoặc bảng thuộc loại đó. Nghĩa là hạng mục connection là tổng memory mà mọi tiến trình connection dùng, hạng mục channel là tổng memory mà mọi tiến trình channel dùng, bảng ETS là tổng memory mà mọi bảng trong memory trên node dùng, v.v.

<a id="breakdown-intro"></a>
### Phân rã memory hoạt động thế nào (How Memory Breakdown Works)

Bản phân rã mức dùng memory báo phân bố memory đã cấp phát trên node đích, theo hạng mục:

 * [Connection](#breakdown-connections) (chia tiếp thành bốn hạng mục: reader, writer, channel, khác)
 * Replica của [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md)
 * Replica của [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md)
 * Kho message và index của classic queue
 * [Tham chiếu binary heap](#breakdown-binaries)
 * Metric cục bộ của node (cơ sở dữ liệu thống kê của [management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md))
 * Các bảng của cơ sở dữ liệu schema nội bộ
 * [Plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), gồm cả các giao thức chuyển message như [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) và [Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md), và các queue nội bộ của chúng
 * Memory [đã cấp phát nhưng chưa dùng](../09-operations/09-02-runtime.md#allocators)
 * Code (bytecode, metadata của module)
 * Các bảng ETS (kho key/value trong memory)
 * [Bảng atom](../09-operations/09-02-runtime.md)
 * Khác

Nói chung không có chồng lấn giữa các hạng mục (không tính hai lần cùng một vùng memory). Plugin và phiên bản runtime có thể ảnh hưởng tới điều này.

<a id="breakdown-cli"></a>
### Tạo bản phân rã memory bằng công cụ CLI (Producing Memory Use Breakdown Using CLI Tools)

Có thể tạo bản phân rã memory bằng công cụ CLI, cả `rabbitmq-diagnostics` và `rabbitmqadmin` v2:

**rabbitmq-diagnostics với bash**

```bash
rabbitmq-diagnostics memory_breakdown

rabbitmq-diagnostics -n rabbit@hostname memory_breakdown
```

**rabbitmqadmin với bash**

```bash
rabbitmqadmin show memory_breakdown_in_bytes --node rabbit@hostname

rabbitmqadmin show memory_breakdown_in_percent --node rabbit@hostname
```

**rabbitmq-diagnostics với PowerShell**

```PowerShell
rabbitmq-diagnostics.bat memory_breakdown

rabbitmq-diagnostics.bat -n rabbit@hostname memory_breakdown
```

**rabbitmqadmin với PowerShell**

```PowerShell
rabbitmqadmin.exe show memory_breakdown_in_bytes --node rabbit@hostname

rabbitmqadmin.exe show memory_breakdown_in_percent --node rabbit@hostname
```

Đây là ví dụ output của `rabbitmq-diagnostics memory_breakdown`:

```ini
quorum_queue_procs: 0.4181 gb (28.8%)
binary: 0.4129 gb (28.44%)
allocated_unused: 0.1959 gb (13.49%)
connection_other: 0.1894 gb (13.05%)
plugins: 0.0373 gb (2.57%)
other_proc: 0.0325 gb (2.24%)
code: 0.0305 gb (2.1%)
quorum_ets: 0.0303 gb (2.09%)
connection_readers: 0.0222 gb (1.53%)
other_system: 0.0209 gb (1.44%)
connection_channels: 0.017 gb (1.17%)
mgmt_db: 0.017 gb (1.17%)
metrics: 0.0109 gb (0.75%)
other_ets: 0.0073 gb (0.5%)
connection_writers: 0.007 gb (0.48%)
atom: 0.0015 gb (0.11%)
mnesia: 0.0006 gb (0.04%)
msg_index: 0.0002 gb (0.01%)
queue_procs: 0.0002 gb (0.01%)
reserved_unallocated: 0.0 gb (0.0%)
```

| Trường trong báo cáo | Hạng mục | Chi tiết |
|---|---|---|
| total | | Tổng lượng theo [chiến lược tính memory](#strategies) đang có hiệu lực |
| connection_readers | Connection | Các tiến trình phụ trách bộ phân tích của connection và phần lớn trạng thái connection. Phần lớn memory của chúng là buffer TCP. Node có càng nhiều connection client thì hạng mục này dùng càng nhiều memory. Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md) để biết thêm. |
| connection_writers | Connection | Các tiến trình phụ trách tuần tự hóa các frame giao thức gửi đi và ghi vào socket connection của client. Node có càng nhiều connection client thì hạng mục này dùng càng nhiều memory. Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md) để biết thêm. |
| connection_channels | Channel | Connection của client dùng càng nhiều channel thì hạng mục này dùng càng nhiều memory. |
| connection_other | Connection | Memory khác liên quan tới connection của client |
| quorum_queue_procs | Queue | Các tiến trình [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md), cả leader hiện được bầu lẫn follower. Có thể đặt trần mức dùng memory cho từng queue. Xem hướng dẫn [Quorum Queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) để biết thêm. |
| queue_procs | Queue | Leader, index của classic queue và các message được giữ trong memory. Nói chung càng nhiều message trong queue thì phần này càng lớn. Tuy nhiên, điều này phụ thuộc nhiều vào loại và thuộc tính của queue. Xem [Memory](./08-04-memory.md), [Classic Queue](../../how-to-use-rabbitmq/03-queues/03-02-classic-queues.md) để biết thêm. |
| metrics | [Stats DB](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) | Metric cục bộ của node. Node chứa càng nhiều connection, channel, queue thì càng có nhiều thống kê phải thu thập và giữ. Xem [hướng dẫn về management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) để biết thêm. |
| stats_db | Stats DB | Các metric đã tổng hợp và tính trước, cache request HTTP API giữa các node và mọi thứ khác liên quan tới stats DB. Xem [hướng dẫn về management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) để biết thêm. |
| binaries | Binary | Binary heap của runtime. Phần lớn thường là body và property (metadata) của message. |
| plugins | Plugin | Các plugin như [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md), [Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md), hoặc bản triển khai giao thức như [STOMP](../../how-to-use-rabbitmq/06-plugins/06-09-stomp.md) có thể tích lũy message trong memory. |
| allocated_unused | Memory cấp phát trước | Đã được runtime cấp phát nhưng chưa dùng. |
| reserved_unallocated | Memory cấp phát trước | Đã được kernel cấp phát/dành sẵn nhưng runtime thì chưa |
| metadata_store | Cơ sở dữ liệu nội bộ | Memory của tiến trình Khepri. |
| metadata_store_ets | Cơ sở dữ liệu nội bộ | Các bảng metadata của virtual host, user, quyền, queue, exchange và binding. |
| quorum_ets | Cơ sở dữ liệu nội bộ | WAL và các bảng memory khác của bản triển khai Raft. Phần lớn được định kỳ chuyển xuống đĩa. |
| other_ets | Cơ sở dữ liệu nội bộ | Một số plugin có thể dùng bảng ETS để lưu trạng thái |
| code | Code | Bytecode và metadata của module. Phần này chỉ nên chiếm tỷ lệ % hai chữ số của memory trên các node trống/chưa có gì. |
| other | Khác | Mọi tiến trình khác mà RabbitMQ không phân loại được |

<a id="breakdown-management-ui"></a>
## Tạo bản phân rã memory bằng Management UI (Producing Memory Use Breakdown Using Management UI)

Có thể dùng management UI để tạo biểu đồ phân rã memory. Thông tin này có trên trang metric của node, truy cập được từ Overview:

![Danh sách node của cluster trong management UI](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/mgmt-ui-node-list.png)

Trên trang metric của node, cuộn xuống các nút phân rã memory:

![Các nút phân rã mức dùng memory của node](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/mgmt-ui-memory-use-breakdown-buttons.png)

Phân rã memory và binary heap có thể tốn kém khi tính toán, nên chỉ được tạo theo yêu cầu khi nhấn nút `Update`:

![Biểu đồ phân rã mức dùng memory của node](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/mgmt-ui-memory-use-breakdown.png)

Cũng có thể hiển thị phân rã mức dùng binary heap theo các thành phần khác nhau trong hệ thống (vd. connection, queue):

![Biểu đồ phân rã mức dùng binary heap](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/mgmt-ui-binaries-breakdown.png)

<a id="breakdown-http-api-curl"></a>
## Tạo bản phân rã memory bằng HTTP API và curl (Producing Memory Use Breakdown Using HTTP API and curl)

Có thể tạo bản phân rã mức dùng memory qua [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) bằng cách gửi request `GET` tới endpoint `/api/nodes/{node}/memory`.

```json
curl -s -u guest:guest http://127.0.0.1:15672/api/nodes/rabbit@mercurio/memory | python -m json.tool

{
    "memory": {
        "atom": 1041593,
        "binary": 5133776,
        "code": 25299059,
        "connection_channels": 1823320,
        "connection_other": 150168,
        "connection_readers": 83760,
        "connection_writers": 113112,
        "metrics": 217816,
        "mgmt_db": 266560,
        "mnesia": 93344,
        "msg_index": 48880,
        "other_ets": 2294184,
        "other_proc": 27131728,
        "other_system": 21496756,
        "plugins": 3103424,
        "queue_procs": 2957624,
        "total": 89870336
    }
}
```

Cũng có thể lấy bản phân rã tương đối bằng request `GET` tới endpoint `/api/nodes/{node}/memory/relative`. Lưu ý các giá trị tương đối được làm tròn thành số nguyên. Endpoint này dùng để so sánh tương đối (xác định các hạng mục chiếm nhiều nhất), không phải để tính toán chính xác.

> *Ghi chú của người dịch:* phần chữ ở nguồn ghi endpoint là `/api/nodes/{node}/memory`, còn lệnh ví dụ bên dưới dùng `/memory/relative`; bản dịch theo lệnh ví dụ.

```json
curl -s -u guest:guest http://127.0.0.1:15672/api/nodes/rabbit@mercurio/memory/relative | python -m json.tool

{
    "memory": {
        "allocated_unused": 32,
        "atom": 1,
        "binary": 5,
        "code": 22,
        "connection_channels": 2,
        "connection_other": 1,
        "connection_readers": 1,
        "connection_writers": 1,
        "metrics": 1,
        "mgmt_db": 1,
        "mnesia": 1,
        "msg_index": 1,
        "other_ets": 2,
        "other_proc": 21,
        "other_system": 19,
        "plugins": 3,
        "queue_procs": 4,
        "reserved_unallocated": 0,
        "total": 100
    }
}
```

<a id="breakdown-categories"></a>
## Các hạng mục phân rã memory (Memory Breakdown Categories)

<a id="breakdown-connections"></a>
### Connection (Connections)

Hạng mục này gồm memory dùng bởi connection của client (gồm cả [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) và [link Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md)) và channel, cũng như các connection đi ra (Shovel và link tới federation upstream). Phần lớn memory thường dùng cho buffer TCP, mà trên Linux mặc định tự điều chỉnh tới khoảng 100 kB. Có thể giảm kích thước buffer TCP với cái giá là throughput của connection giảm theo tỷ lệ. Xem chi tiết ở [hướng dẫn về mạng](../06-networking/06-01-networking.md).

Channel cũng tốn RAM. Có thể giảm lượng này bằng cách tối ưu số channel mà ứng dụng dùng. Có thể đặt trần số channel tối đa trên một connection bằng thiết lập cấu hình `channel_max`:

```ini
channel_max = 16
```

Lưu ý một số thư viện và công cụ xây trên client RabbitMQ có thể ngầm yêu cầu một số channel nhất định. Tìm giá trị tối ưu thường phải thử và sai.

<a id="breakdown-queues"></a>
### Queue và message (Queues and Messages)

Memory dùng bởi queue, index của queue, trạng thái của queue. Các message trong queue đóng góp một phần vào hạng mục này.

Queue sẽ [chuyển nội dung xuống đĩa khi chịu áp lực memory](./08-04-memory.md). Hành vi cụ thể phụ thuộc vào [thuộc tính của queue](../../how-to-use-rabbitmq/03-queues/03-00-queues.md), việc client publish message dạng persistent hay transient, và [cấu hình lưu bền vững](../09-operations/09-03-persistence-conf.md) của node.

Body của message không hiện ở đây mà ở Binary.

<a id="breakdown-message-store-indexes"></a>
### Index của kho message (Message Store Indexes)

Theo mặc định kho message dùng index trong memory cho mọi message, gồm cả các message đã chuyển xuống đĩa. Plugin cho phép thay nó bằng các bản triển khai dựa trên đĩa.

<a id="breakdown-plugins"></a>
### Plugin (Plugins)

Memory dùng bởi plugin (trừ Erlang client được tính ở Connection, và cơ sở dữ liệu quản lý được tính riêng). Hạng mục này gồm một phần memory theo từng connection của các plugin giao thức như STOMP và MQTT, cũng như các message được xếp hàng bởi các plugin như Shovel và Federation.

<a id="breakdown-preallocated-memory"></a>
### Memory cấp phát trước (Preallocated Memory)

Memory được runtime (bộ cấp phát của VM) cấp phát trước nhưng chưa dùng. Phần bên dưới trình bày chi tiết hơn.

<a id="breakdown-internal-database"></a>
### Cơ sở dữ liệu nội bộ (Internal Database)

[Kho metadata](../05-metadata-store/05-00-metadata-store.md) giữ metadata của queue, exchange, binding, user và virtual host trong memory và lưu bền vững xuống đĩa. Mức dùng memory của nó tăng theo số lượng các thực thể này.

<a id="breakdown-management-stats-db"></a>
### Cơ sở dữ liệu quản lý (thống kê) (Management (Stats) Database)

Cơ sở dữ liệu thống kê (nếu management plugin được bật). Trong cluster, phần lớn thống kê được lưu cục bộ trên node. Các request giữa các node cần để tổng hợp thống kê trong cluster có thể được cache. Dữ liệu cache được báo ở hạng mục này.

<a id="breakdown-binaries"></a>
### Binary (Binaries)

Memory dùng bởi dữ liệu nhị phân dùng chung trong runtime. Phần lớn memory này là body và metadata của message.

Với một số workload, heap dữ liệu nhị phân có thể ít được dọn rác. Có thể dùng `rabbitmqctl force_gc` để buộc dọn. Cặp lệnh sau buộc dọn rác và báo các tiến trình đứng đầu về việc giải phóng nhiều tham chiếu binary heap nhất:

```bash
rabbitmqctl eval 'recon:bin_leak(10).'

rabbitmqctl force_gc
```

Với các phiên bản RabbitMQ không có `rabbitmqctl force_gc`, dùng

```bash
rabbitmqctl eval 'recon:bin_leak(10).'

rabbitmqctl eval '[garbage_collect(P) || P <- processes()].'
```

<a id="breakdown-ets-tables"></a>
### Các bảng ETS khác (Other ETS tables)

Các bảng trong memory khác ngoài các bảng thuộc cơ sở dữ liệu thống kê và cơ sở dữ liệu nội bộ.

<a id="breakdown-code"></a>
### Code (Code)

Memory dùng bởi code (bytecode, metadata của module). Phần này thường khá ổn định và tương đối nhỏ (trừ khi node hoàn toàn trống và không lưu dữ liệu nào).

<a id="breakdown-atoms"></a>
### Atom (Atoms)

Memory dùng bởi atom. Nên khá ổn định.

<a id="breakdown-top"></a>
### Phân tích từng tiến trình bằng rabbitmq-top (Per-process Analysis with rabbitmq-top)

[rabbitmq-top](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_top) là plugin giúp xác định các tiến trình runtime ("luồng nhẹ") dùng nhiều memory hoặc thời gian scheduler (CPU) nhất.

Plugin đi kèm RabbitMQ. Bật nó bằng

```bash
[sudo] rabbitmq-plugins enable rabbitmq_top
```

Plugin thêm các tab quản trị mới vào [management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md). Một tab hiển thị các tiến trình đứng đầu theo một trong các metric:

 * Memory đã dùng
 * Reduction (đơn vị tiêu thụ scheduler/CPU)
 * Độ dài mailbox Erlang
 * Với tiến trình `gen_server2`, độ dài buffer thao tác nội bộ

![Các tiến trình đứng đầu trong rabbitmq-top](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/rabbitmq-top-processes.png)

Tab thứ hai hiển thị các bảng ETS (kho key/value nội bộ). Có thể sắp xếp bảng theo lượng memory dùng hoặc số dòng:

![Các bảng ETS đứng đầu trong rabbitmq-top](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/rabbitmq-top-ets-tables.jpg)

<a id="preallocated-memory"></a>
## Memory cấp phát trước (Preallocated Memory)

Bản phân rã memory của Erlang chỉ báo memory hiện đang được dùng, không báo memory đã cấp phát để dùng sau hoặc được hệ điều hành dành sẵn. Các công cụ của hệ điều hành như `ps` có thể báo mức dùng memory cao hơn runtime.

Phần memory này gồm memory đã cấp phát nhưng không dùng, cũng như memory chưa cấp phát nhưng được hệ điều hành dành sẵn. Cả hai giá trị phụ thuộc vào hệ điều hành và thiết lập bộ cấp phát của Erlang VM, và có thể dao động đáng kể.

Cách tính giá trị của cả hai phần phụ thuộc vào thiết lập `vm_memory_calculation_strategy`. Nếu chiến lược là `erlang`, memory không dùng sẽ không được báo. Nếu chiến lược tính memory là `allocated`, memory do hệ điều hành dành sẵn sẽ không được báo. Vì vậy `rss` là chiến lược cho nhiều thông tin nhất từ cả kernel lẫn runtime.

Khi một node đã chạy lâu báo lượng lớn memory đã cấp phát nhưng không dùng, đó có thể là dấu hiệu phân mảnh memory của runtime. Một bộ thiết lập bộ cấp phát khác có thể giảm phân mảnh và tăng tỷ lệ memory được dùng hiệu quả. Bộ thiết lập phù hợp phụ thuộc vào workload và phân bố kích thước payload của message.

Có thể tinh chỉnh hành vi bộ cấp phát memory của runtime, xem [hướng dẫn về runtime](../09-operations/09-02-runtime.md#allocators), tài liệu [erl](http://erlang.org/doc/man/erl.html) và [erts_alloc](http://erlang.org/doc/man/erts_alloc.html).

<a id="page-cache"></a>
## Page cache của kernel (Kernel Page Cache)

Ngoài memory mà node RabbitMQ cấp phát và dùng trực tiếp, các file node đọc có thể được hệ điều hành cache. Cache này cải thiện hiệu quả thao tác I/O và bị thu hồi (xóa) khi hệ điều hành phát hiện tỷ lệ memory khả dụng đang dùng cao.

Các workload dùng [stream của RabbitMQ](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) thường khiến page cache của kernel lớn, đặc biệt khi consumer truy cập message trải trên nhiều ngày hoặc nhiều tuần.

> **Quan trọng (important)**
>
> Một số công cụ giám sát không tính page cache vào metric giám sát tiến trình. Số khác cộng nó vào resident set size (RSS) của tiến trình. Điều này có thể gây nhầm lẫn: **page cache không do node RabbitMQ duy trì hay điều khiển. Nó do kernel của hệ điều hành duy trì, điều khiển và thu hồi (xóa)**.

Điều này đặc biệt [phổ biến trong các bản triển khai trên Kubernetes](https://github.com/kubernetes/kubernetes/issues/43916) [không dùng cgroup v2](https://kubernetes.io/blog/2022/08/31/cgroupv2-ga-1-25/) và chạy RabbitMQ bằng container image dựa trên [các bản phân phối cũ](https://kubernetes.io/blog/2022/08/31/cgroupv2-ga-1-25/#how-do-you-use-cgroup-v2) dùng cgroups v1.

Rất nên dùng Kubernetes 1.25.0 (trở lên) và các bản phân phối sau vì chúng tính memory của page cache kernel theo cách hợp lý hơn:

 * CentOS Stream 9 trở lên
 * Fedora 31 trở lên
 * Ubuntu 21.10 trở lên
 * Debian 11 Bullseye trở lên

Các phiên bản Red Hat OpenShift từ 4.12 dựa trên Kubernetes 1.25 (hoặc mới hơn).

### Page cache lớn cho biết gì về workload? (What Does a Large Page Cache Size Tell Us About a Workload?)

Thường thì page cache lớn chỉ đơn giản cho thấy workload nặng về I/O và có lẽ dùng stream với tập dữ liệu lớn. Nó không cho thấy node bị rò rỉ memory: cache sẽ được kernel xóa khi phát hiện hệ thống sắp hết memory khả dụng.

### Xem page cache khi không dùng container (trên máy ảo hoặc máy vật lý) (Inspecting Page Cache without Containerization (in Virtual or Physical Machines))

Trong môi trường không dùng container (vd. node RabbitMQ chạy trên máy ảo hoặc phần cứng vật lý), dùng

```bash
cat /proc/meminfo | grep -we "Cached"
```

để xem kích thước page cache của kernel.

### Xem kích thước page cache trong môi trường container (Inspecting Page Cache Size in Containerized Environments)

Trong môi trường container như Kubernetes, có thể dùng hai đường dẫn của hệ thống file giả `/sys` sau để xem cả RSS và page cache:

```bash
cat /sys/fs/cgroup/memory/memory.stat
cat /sys/fs/cgroup/memory/memory.usage_in_bytes
```

Hai metric chính có tên `rss` (resident set size) và `cache` (page cache).

<a id="memory-breakdown-and-monitoring"></a>
## Giám sát mức dùng memory (Memory Use Monitoring)

Hệ thống production nên giám sát mức dùng memory của mọi node trong cluster, lý tưởng là kèm bản phân rã, cùng với [metric mức hạ tầng](../../how-to-monitor-rabbitmq/monitoring.md). Bằng cách đối chiếu các hạng mục phân rã với metric khác, vd. số connection đồng thời hoặc số message trong queue, có thể phát hiện các vấn đề xuất phát từ hành vi riêng của ứng dụng (vd. rò rỉ connection hoặc queue cứ lớn dần mà không có consumer).

<a id="queue-memory"></a>
## Memory của queue (Queue Memory)

<a id="message-memory-usage"></a>
### Một message dùng bao nhiêu memory? (How much memory does a message use?)

Một message có nhiều phần tốn memory:

 * Payload: >= 1 byte, kích thước thay đổi, thường từ vài trăm byte tới vài trăm kilobyte
 * Thuộc tính giao thức: >= 0 byte, kích thước thay đổi, chứa header, mức ưu tiên, timestamp, reply to, v.v.
 * Metadata của RabbitMQ: >= 720 byte, kích thước thay đổi, chứa exchange, routing key, property của message, tính persistent, trạng thái giao lại, v.v.
 * Cấu trúc sắp thứ tự message của RabbitMQ: 16 byte

Message có payload 1KB sẽ dùng 2KB memory khi tính cả thuộc tính và metadata.

Một số message có thể được lưu trên đĩa nhưng metadata vẫn được giữ trong memory.

<a id="queue-memory-usage"></a>
### Một queue dùng bao nhiêu memory? (How much memory does a queue use?)

Một message có nhiều phần tốn memory. Mỗi queue được chạy bởi một tiến trình Erlang. Nếu queue được nhân bản, mỗi replica là một tiến trình Erlang riêng chạy trên các node khác nhau của cluster.

Vì mỗi replica của queue, dù là leader hay follower, là một tiến trình Erlang duy nhất, thứ tự message được bảo đảm. Nhiều queue nghĩa là nhiều tiến trình Erlang được chia thời gian CPU đều nhau. Điều này bảo đảm không queue nào chặn được queue khác.

Có thể lấy mức dùng memory của một queue qua HTTP API:

```json
curl -s -u guest:guest http://127.0.0.1:15672/api/queues/%2f/queue-name |
  python -m json.tool

{
    ..
    "memory": 97921904,
    ...
    "message_bytes_ram": 2153429941,
    ...
}
```

 * `memory`: memory mà tiến trình của queue dùng, tính cả metadata của message (ít nhất 720 byte mỗi message), không tính payload của message trên 64 byte
 * `message_bytes_ram`: memory mà payload của message dùng, bất kể kích thước

Nếu message nhỏ, metadata của message có thể dùng nhiều memory hơn payload. 10.000 message có payload 1 byte sẽ dùng 10KB `message_bytes_ram` (payload) và 7MB `memory` (metadata).

Nếu payload của message lớn, chúng không được phản ánh trong memory của tiến trình queue. 10.000 message có payload 100 KB sẽ dùng 976MB `message_bytes_ram` (payload) và 7MB `memory` (metadata).

<a id="queue-memory-usage-dynamics"></a>
### Vì sao memory của queue tăng rồi giảm khi publish/tiêu thụ? (Why does the queue memory grow and shrink when publishing/consuming?)

Erlang dùng [dọn rác theo thế hệ](https://www.erlang-solutions.com/blog/erlang-garbage-collector/) cho mỗi tiến trình Erlang. Việc dọn rác được thực hiện theo từng queue, độc lập với mọi tiến trình Erlang khác.

Khi dọn rác chạy, nó sao chép memory đang dùng của tiến trình trước khi giải phóng memory không dùng. Điều này có thể khiến tiến trình queue dùng tới gấp đôi memory trong lúc dọn rác, như minh họa ở đây (queue chứa nhiều message):

![Mức dùng memory của queue khi chịu tải](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/memory-use/queue-memory-usage-spikes.png)

<a id="queue-memory-usage-gc"></a>
### Memory của queue tăng trong lúc dọn rác có đáng lo không? (Is queue memory growth during garbage collection a concern?)

Nếu Erlang VM cố cấp phát nhiều memory hơn mức khả dụng, chính VM sẽ crash hoặc bị OOM killer kết thúc. Khi Erlang VM crash, RabbitMQ mất mọi dữ liệu không persistent.

Việc dọn rác có thể khiến memory của một queue tăng gấp đôi trong chốc lát. Tuy nhiên, vì:
* quá trình dọn rác diễn ra trên các queue khác nhau vào các thời điểm khác nhau
* và trong các phiên bản RabbitMQ hiện đại, mọi loại queue (classic, quorum, stream) hoặc không lưu message trong memory, hoặc chỉ lưu một lượng message giới hạn

nên rất ít khả năng quá trình dọn rác gây tăng vọt đáng kể tổng mức dùng memory của node RabbitMQ.

<a id="strategies"></a>
## Các chiến lược tính tổng mức dùng memory (Total Memory Use Calculation Strategies)

RabbitMQ có thể dùng các chiến lược khác nhau để tính node dùng bao nhiêu memory. Trước đây, node lấy thông tin này từ runtime, báo bao nhiêu memory đang được dùng (không chỉ là được cấp phát). Chiến lược này, gọi là `legacy` (bí danh của `erlang`), có xu hướng báo thấp hơn thực tế và không được khuyến nghị.

Chiến lược có hiệu lực được cấu hình bằng khóa `vm_memory_calculation_strategy`. Có hai lựa chọn chính:

 * `rss` dùng cách riêng của từng hệ điều hành để hỏi kernel giá trị RSS (Resident Set Size) của tiến trình hệ điều hành của node. Chiến lược này chính xác nhất và là mặc định trên Linux, MacOS, BSD và Solaris. Khi dùng chiến lược này, RabbitMQ chạy các tiến trình con tồn tại ngắn mỗi giây một lần.

 * `allocated` là chiến lược hỏi thông tin từ bộ cấp phát memory của runtime. Nó thường khá gần với giá trị do chiến lược `rss` báo. Chiến lược này là mặc định trên Windows.

Thiết lập `vm_memory_calculation_strategy` cũng ảnh hưởng tới bản phân rã memory. Nếu đặt là `legacy` (`erlang`) hoặc `allocated`, một số trường của bản phân rã memory sẽ không được báo, như đã nói ở phần [Memory cấp phát trước](#preallocated-memory).

Ví dụ cấu hình sau dùng chiến lược `rss`:

```ini
vm_memory_calculation_strategy = rss
```

Tương tự, với chiến lược `allocated`, dùng:

```ini
vm_memory_calculation_strategy = allocated
```

Để biết node dùng chiến lược nào, xem [cấu hình có hiệu lực](../02-configuration/02-00-configure.md) của nó.
