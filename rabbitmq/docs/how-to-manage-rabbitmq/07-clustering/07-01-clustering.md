# Hướng dẫn clustering (Clustering Guide)

> Nguồn: <https://www.rabbitmq.com/docs/clustering>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

> **Quan trọng (important)**
>
> Hướng dẫn này giờ chủ yếu hướng tới [Khepri](../05-metadata-store/05-00-metadata-store.md), kho metadata mới trong RabbitMQ 4.x.

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày các chủ đề nền tảng về clustering RabbitMQ:

 * Node RabbitMQ được định danh thế nào: [tên node](#node-names)
 * [Các yêu cầu](#cluster-formation-requirements) để ghép cluster
 * Dữ liệu nào được và không được [nhân bản giữa các node trong cluster](#cluster-membership)
 * Clustering [có ý nghĩa gì với client](#clustering-and-clients)
 * [Cluster được hình thành thế nào](#cluster-formation)
 * Các node [xác thực với nhau](#erlang-cookie) (và với công cụ CLI) thế nào
 * Vì sao cần [dùng số node lẻ](#node-count) và **rất không nên dùng cluster hai node**
 * Các chiến lược [đặt replica leader của queue và stream](#replica-placement)
 * [Khởi động lại node](#restarting) và cách node gia nhập lại cluster
 * [Readiness probe của node](#restarting-readiness-probes) và ảnh hưởng của chúng tới việc khởi động lại cluster lần lượt
 * Cách [gỡ một node khỏi cluster](#removing-nodes)
 * Cách [reset một node của cluster](#resetting-nodes) về trạng thái ban đầu (trống)

và nhiều hơn nữa. [Hình thành cluster và peer discovery](./07-02-cluster-formation.md) là hướng dẫn liên quan chặt chẽ, tập trung vào peer discovery và tự động hóa việc hình thành cluster. Về nhân bản nội dung queue và stream (message), xem các hướng dẫn [Quorum Queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [Stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md).

[VMware Tanzu RabbitMQ](https://docs.vmware.com/en/VMware-RabbitMQ-for-Kubernetes/index.html) có tính năng [nén trong cluster](https://docs.vmware.com/en/VMware-Tanzu-RabbitMQ-for-Kubernetes/3.13/tanzu-rabbitmq-kubernetes/clustering-compression-rabbitmq.html).

## Cluster là gì? (What is a Cluster?)

Cluster RabbitMQ là một nhóm logic gồm một hoặc nhiều node (ba, năm, bảy hoặc hơn), dùng chung user, virtual host, queue, stream, exchange, binding, tham số runtime và các trạng thái phân tán khác.

Để hình thành cluster, các node phải được cấu hình theo cách nhất định và đáp ứng một số [yêu cầu](#cluster-formation-requirements) như mở các cổng cần thiết.

Sau khi cluster hình thành, mọi node trong cluster đều biết các thành viên khác.

Ứng dụng client có thể biết hoặc không biết rằng cluster có nhiều node, và kết nối tới bất kỳ node nào, hoặc tùy giao thức, tới một tập con trong số đó. Ví dụ, client dùng RabbitMQ Stream Protocol [có thể kết nối tới nhiều node cùng lúc](../../how-to-use-rabbitmq/04-streams/04-02-stream-connections.md). Điều này được trình bày chi tiết hơn [ở phần sau](#clustering-and-clients).

<a id="cluster-formation"></a>
## Hình thành cluster (Cluster Formation)

<a id="cluster-formation-options"></a>
### Các cách hình thành cluster (Ways of Forming a Cluster)

Có thể hình thành cluster RabbitMQ theo nhiều cách:

 * Khai báo bằng cách liệt kê các node của cluster trong [file cấu hình](../02-configuration/02-00-configure.md)
 * Khai báo bằng discovery dựa trên DNS
 * Khai báo bằng [discovery instance AWS (EC2)](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_aws) (qua plugin)
 * Khai báo bằng [discovery Kubernetes](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_k8s) (qua plugin)
 * Khai báo bằng [discovery dựa trên Consul](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_consul) (qua plugin)
 * Khai báo bằng [discovery dựa trên etcd](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_etcd) (qua plugin)
 * Thủ công bằng `rabbitmqctl join_cluster`

Các cơ chế này được trình bày chi tiết hơn ở [hướng dẫn hình thành cluster](./07-02-cluster-formation.md).

Có thể thay đổi động thành phần của cluster. Mọi broker RabbitMQ đều bắt đầu chạy trên một node duy nhất. Có thể ghép các node này thành cluster, và sau đó tách lại thành các broker riêng lẻ.

<a id="node-names"></a>
### Tên node (định danh) (Node Names (Identifiers))

Node RabbitMQ được định danh bằng tên node. Tên node gồm hai phần, một tiền tố (thường là `rabbit`) và hostname. Ví dụ, `rabbit@node1.messaging.svc.local` là tên node có tiền tố `rabbit` và hostname `node1.messaging.svc.local`.

Tên node trong cluster phải là duy nhất. Nếu có hơn một node chạy trên cùng host (thường gặp trong môi trường phát triển và QA), chúng phải dùng tiền tố khác nhau, vd. `rabbit1@hostname` và `rabbit2@hostname`.

Trong cluster, các node định danh và liên lạc với nhau bằng tên node. Nghĩa là phần hostname của mọi tên node [phải phân giải được](#hostname-resolution-requirement). [Công cụ CLI](../01-cli/01-00-cli.md) cũng định danh và trỏ tới node bằng tên node.

Khi node khởi động, nó kiểm tra xem đã được gán tên node chưa, qua [biến môi trường](../02-configuration/02-00-configure.md#supported-environment-variables) `RABBITMQ_NODENAME`. Nếu không có giá trị nào được cấu hình tường minh, node phân giải hostname của nó và thêm `rabbit` vào trước để tính ra tên node.

Nếu hệ thống dùng tên miền đầy đủ (FQDN) làm hostname, phải cấu hình node RabbitMQ và công cụ CLI dùng cái gọi là tên node dài. Với node server, làm việc này bằng cách đặt [biến môi trường](../02-configuration/02-00-configure.md#supported-environment-variables) `RABBITMQ_USE_LONGNAME` là `true`.

Với công cụ CLI, phải đặt `RABBITMQ_USE_LONGNAME` hoặc chỉ định tùy chọn `--longnames`.

<a id="cluster-formation-requirements"></a>
## Các yêu cầu để hình thành cluster (Cluster Formation Requirements)

<a id="hostname-resolution-requirement"></a>
### Phân giải hostname (Hostname Resolution)

Các node RabbitMQ trỏ tới nhau bằng **tên node**, kết hợp của một tiền tố và tên miền, ngắn hoặc đầy đủ (FQDN).

Vì vậy mỗi thành viên cluster **phải phân giải được hostname của mọi thành viên khác**, hostname của chính nó, cũng như của các máy có thể dùng công cụ dòng lệnh như `rabbitmqctl`.

Node phân giải hostname ngay từ sớm khi khởi động. Trong môi trường dùng container, điều quan trọng là việc phân giải hostname phải sẵn sàng trước khi container khởi động. Với người dùng Kubernetes, điều này nghĩa là đặt [khoảng thời gian cache DNS của CoreDNS](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/#stable-network-id) ở giá trị trong khoảng 5-10 giây.

Việc phân giải hostname có thể dùng bất kỳ phương pháp chuẩn nào của hệ điều hành:

 * Bản ghi DNS
 * File hosts cục bộ (vd. `/etc/hosts`)

Trong môi trường hạn chế hơn, nơi việc sửa bản ghi DNS hoặc file hosts bị hạn chế, không thể hoặc không mong muốn, [có thể cấu hình Erlang VM dùng các phương pháp phân giải hostname khác](http://erlang.org/doc/apps/erts/inet_cfg.html), như một DNS server khác, một file cục bộ, vị trí file hosts không chuẩn, hoặc kết hợp nhiều phương pháp. Các phương pháp đó có thể hoạt động cùng với các phương pháp phân giải hostname chuẩn của hệ điều hành.

Để dùng FQDN, xem `RABBITMQ_USE_LONGNAME` trong [Hướng dẫn cấu hình](../02-configuration/02-00-configure.md#supported-environment-variables). Xem [Tên node](#node-names) ở trên.

<a id="ports"></a>
## Các cổng phải mở cho clustering và nhân bản (Ports That Must Be Opened for Clustering and Replication)

Node RabbitMQ [bind vào các cổng](../06-networking/06-01-networking.md#ports) (mở socket TCP server) để nhận connection của client và công cụ CLI. Các tiến trình và công cụ khác như SELinux có thể ngăn RabbitMQ bind vào một cổng. Khi đó, node sẽ không khởi động được.

Công cụ CLI, client library và node RabbitMQ cũng mở connection (socket TCP client). Tường lửa có thể ngăn node và công cụ CLI giao tiếp với nhau. Các cổng sau liên quan nhiều nhất tới giao tiếp giữa các node trong cluster:

 * 4369: [epmd](../06-networking/06-01-networking.md#epmd), daemon discovery phụ trợ dùng bởi node RabbitMQ và công cụ CLI
 * 6000 đến 6500: dùng cho việc nhân bản của [RabbitMQ Stream](../../how-to-use-rabbitmq/04-streams/04-01-stream.md)
 * 25672: dùng cho giao tiếp giữa các node và với công cụ CLI (cổng server phân tán của Erlang), được cấp từ một dải động (mặc định giới hạn ở một cổng duy nhất, tính bằng cổng AMQP + 20000). Trừ khi thực sự cần connection từ bên ngoài trên các cổng này (vd. cluster dùng [federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) hoặc công cụ CLI được dùng trên máy ngoài subnet), không nên để lộ công khai các cổng này. Xem chi tiết ở [hướng dẫn về mạng](../06-networking/06-01-networking.md).
 * 35672-35682: dùng bởi công cụ CLI (các cổng client phân tán của Erlang) để giao tiếp với node, được cấp từ một dải động (tính từ cổng phân tán của server + 10000 đến cổng phân tán của server + 10010).

Có thể [cấu hình RabbitMQ](../02-configuration/02-00-configure.md) dùng các cổng khác và các interface mạng cụ thể. Xem [hướng dẫn về mạng của RabbitMQ](../06-networking/06-01-networking.md) để biết thêm.

<a id="cluster-membership"></a>
## Các node trong cluster (Nodes in a Cluster)

<a id="overview-what-is-replicated"></a>
### Cái gì được nhân bản? (What is Replicated?)

Mọi dữ liệu/trạng thái cần cho hoạt động của broker RabbitMQ đều được nhân bản trên mọi node. Ngoại lệ là các queue message, theo mặc định chỉ nằm trên một node, dù mọi node đều nhìn thấy và truy cập được chúng. Để nhân bản queue giữa các node trong cluster, dùng loại queue hỗ trợ nhân bản. Chủ đề này được trình bày ở hướng dẫn [Quorum Queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md).

<a id="peer-equality"></a>
### Các node ngang hàng nhau (Nodes are Equal Peers)

Một số hệ thống phân tán có node leader và follower. Nói chung RabbitMQ không như vậy. Mọi node trong cluster RabbitMQ đều ngang hàng: không có node đặc biệt nào trong lõi RabbitMQ. Chủ đề này có nhiều sắc thái hơn khi xét tới [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và plugin, nhưng trong phần lớn trường hợp nên coi mọi node trong cluster là như nhau.

Nhiều thao tác của [công cụ CLI](../01-cli/01-00-cli.md) có thể thực hiện với bất kỳ node nào. Client [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) có thể trỏ tới bất kỳ node nào trong cluster.

Từng plugin có thể chỉ định (bầu) một số node là "đặc biệt" trong một khoảng thời gian. Ví dụ, các [link federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) được đặt cùng trên một node cụ thể của cluster. Nếu node đó gặp sự cố, các link sẽ được khởi động lại trên node khác.

Ở các phiên bản cũ (đã lâu không được bảo trì), [RabbitMQ management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) dùng một node riêng để thu thập và tổng hợp thống kê.

> *Ghi chú của người dịch:* nguồn viết "long maintained"; phần [Metric và thống kê](#clustering-and-stats) bên dưới viết đúng là "long unmaintained" nên bản dịch theo nghĩa đó.

<a id="erlang-cookie"></a>
### Công cụ CLI xác thực với node (và các node với nhau) thế nào: Erlang cookie (How CLI Tools Authenticate to Nodes (and Nodes to Each Other): the Erlang Cookie)

Node RabbitMQ và công cụ CLI (vd. `rabbitmqctl`) dùng một cookie để xác định chúng có được phép giao tiếp với nhau không. Để hai node giao tiếp được, chúng phải có cùng một bí mật chung gọi là Erlang cookie. Cookie chỉ là một chuỗi ký tự chữ và số dài tối đa 255 ký tự. Nó thường được lưu trong một file cục bộ. Chỉ chủ sở hữu được truy cập file (vd. có quyền UNIX `600` hoặc tương tự). Mọi node trong cluster phải có cùng cookie.

Nếu file không tồn tại, Erlang VM sẽ thử tạo một file với giá trị ngẫu nhiên khi server RabbitMQ khởi động. Dùng file cookie tự tạo như vậy chỉ phù hợp trong môi trường phát triển. Vì mỗi node tự tạo giá trị riêng độc lập, chiến lược này không thực sự khả thi trong [môi trường cluster](./07-01-clustering.md).

Nên tạo Erlang cookie ở giai đoạn triển khai cluster, tốt nhất là bằng công cụ tự động hóa và điều phối.

> *Ghi chú của người dịch:* đoạn này ở nguồn kết thúc bằng một câu bỏ dở ("In distributed deployment").

<a id="cookie-file-locations"></a>
### Vị trí file cookie (Cookie File Locations)

#### Linux, MacOS, *BSD (Linux, MacOS, *BSD)

Trên hệ thống UNIX, cookie thường nằm ở `/var/lib/rabbitmq/.erlang.cookie` (server dùng) và `$HOME/.erlang.cookie` (công cụ CLI dùng). Lưu ý vì giá trị `$HOME` khác nhau giữa các user, cần đặt một bản sao file cookie cho mỗi user sẽ dùng công cụ CLI. Điều này áp dụng cho cả user không đặc quyền và `root`.

Node RabbitMQ ghi log vị trí thư mục home của user thực tế chạy nó từ sớm khi khởi động.

#### Docker image cộng đồng và Kubernetes (Community Docker Image and Kubernetes)

[Docker image RabbitMQ của cộng đồng](https://github.com/docker-library/rabbitmq/) dùng giá trị biến môi trường `RABBITMQ_ERLANG_COOKIE` để ghi vào file cookie.

Các công cụ quản lý cấu hình và điều phối container dùng image này phải bảo đảm mọi container node RabbitMQ trong cluster dùng cùng một giá trị.

Trong ngữ cảnh Kubernetes, phải chỉ định giá trị này trong phần pod template của [stateful set](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/). Có thể xem ví dụ ở [repository ví dụ RabbitMQ trên Kubernetes](https://github.com/rabbitmq/diy-kubernetes-examples).

#### Windows (Windows)

Trên Windows, vị trí cookie phụ thuộc vào một số yếu tố:

 * Cả hai biến môi trường `HOMEDRIVE` và `HOMEPATH` có được đặt không
 * Phiên bản Erlang: trước 20.2 (không còn được bất kỳ [dòng phát hành RabbitMQ nào đang bảo trì](https://www.rabbitmq.com/release-information) hỗ trợ) hoặc từ 20.2 trở lên

##### Erlang 20.2 trở lên (Erlang 20.2 or later)

Với các phiên bản Erlang từ 20.2, vị trí file cookie là:

 * `%HOMEDRIVE%%HOMEPATH%\.erlang.cookie` (thường là `C:\Users\%USERNAME%\.erlang.cookie` với user `%USERNAME%`) nếu cả hai biến môi trường `HOMEDRIVE` và `HOMEPATH` đều được đặt
 * `%USERPROFILE%\.erlang.cookie` (thường là `C:\Users\%USERNAME%\.erlang.cookie`) nếu `HOMEDRIVE` và `HOMEPATH` không được đặt cả hai
 * Với dịch vụ Windows của RabbitMQ - `%USERPROFILE%\.erlang.cookie` (thường là `C:\WINDOWS\system32\config\systemprofile`)

Nếu dùng dịch vụ Windows, nên sao chép cookie từ `C:\Windows\system32\config\systemprofile\.erlang.cookie` tới vị trí mong đợi của các user chạy lệnh như `rabbitmqctl.bat`.

### Ghi đè bằng đối số dòng lệnh của CLI và runtime (Overriding Using CLI and Runtime Command Line Arguments)

Một cách khác là thêm tùy chọn "`-setcookie <value>`" vào [giá trị biến môi trường](../02-configuration/02-00-configure.md) `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` để ghi đè giá trị cookie mà node RabbitMQ dùng:

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="-setcookie cookie-value"
```

Công cụ CLI có thể nhận giá trị cookie bằng một cờ dòng lệnh:

```bash
rabbitmq-diagnostics status --erlang-cookie "cookie-value"
```

Cả hai là **các lựa chọn kém an toàn nhất** và nói chung **không được khuyến nghị**.

<a id="cookie-file-troubleshooting"></a>
### Xử lý sự cố (Troubleshooting)

Khi node khởi động, nó [ghi log](../02-configuration/02-02-logging.md) vị trí thư mục home của user thực tế chạy nó:

```
node           : rabbit@cdbf4de5f22d
home dir       : /var/lib/rabbitmq
```

Trừ khi có [thư mục server](../02-configuration/02-01-relocate.md) nào bị ghi đè, đó là thư mục mà file cookie sẽ được tìm, và được node tạo ở lần khởi động đầu tiên nếu chưa tồn tại.

Trong ví dụ trên, vị trí file cookie là `/var/lib/rabbitmq/.erlang.cookie`.

<a id="peer-authentication-failures"></a>
### Xác thực thất bại (Authentication Failures)

Khi cookie bị cấu hình sai (ví dụ không giống nhau), node RabbitMQ ghi các lỗi như "Connection attempt from disallowed node", "Could not auto-cluster".

Ví dụ, khi công cụ CLI kết nối và thử xác thực bằng giá trị bí mật không khớp:

```
2020-06-15 13:03:33 [error] <0.1187.0> ** Connection attempt from node 'rabbitmqcli-99391-rabbit@warp10' rejected. Invalid challenge reply. **
```

Khi công cụ CLI như `rabbitmqctl` không xác thực được với RabbitMQ, thông báo thường ghi

```
* epmd reports node 'rabbit' running on port 25672
* TCP connection succeeded but Erlang distribution failed
* suggestion: hostname mismatch?
* suggestion: is the cookie set correctly?
* suggestion: is the Erlang distribution using TLS?
```

File cookie đặt sai chỗ hoặc giá trị cookie không khớp là các tình huống phổ biến nhất gây ra thất bại như vậy.

Khi dùng phiên bản Erlang/OTP gần đây, lỗi xác thực chứa nhiều thông tin hơn và dễ nhận ra việc cookie không khớp hơn:

```ini
* connected to epmd (port 4369) on warp10
* epmd reports node 'rabbit' running on port 25672
* TCP connection succeeded but Erlang distribution failed

* Authentication failed (rejected by the remote node), please check the Erlang cookie
```

Xem [hướng dẫn về công cụ CLI](../01-cli/01-00-cli.md) để biết thêm.

#### Phân giải hostname (Hostname Resolution)

Vì phân giải hostname là [điều kiện tiên quyết để các node giao tiếp thành công](#hostname-resolution-requirement), từ [RabbitMQ `3.8.6`](https://www.rabbitmq.com/release-information), công cụ CLI có hai lệnh giúp kiểm tra việc phân giải hostname trên node hoạt động như mong đợi. Các lệnh này không nhằm thay thế [`dig`](https://en.wikipedia.org/wiki/Dig_(command)) và các công cụ DNS chuyên biệt khác, mà cho cách thực hiện các kiểm tra cơ bản nhất, có tính tới [các tính năng phân giải hostname của Erlang runtime](https://erlang.org/doc/apps/erts/inet_cfg.html).

Các lệnh này được trình bày ở [hướng dẫn về mạng](../06-networking/06-01-networking.md#dns-verify-resolution).

#### Công cụ CLI (CLI Tools)

Từ [phiên bản `3.8.6`](https://www.rabbitmq.com/release-information), `rabbitmq-diagnostics` có một lệnh cung cấp thông tin liên quan về file Erlang cookie mà công cụ CLI dùng:

```bash
rabbitmq-diagnostics erlang_cookie_sources
```

Lệnh báo user thực tế, thư mục home của user và vị trí mong đợi của file cookie:

```
Cookie File

Effective user: antares
Effective home directory: /home/cli-user
Cookie file path: /home/cli-user/.erlang.cookie
Cookie file exists? true
Cookie file type: regular
Cookie file access: read
Cookie file size: 20

Cookie CLI Switch

--erlang-cookie value set? false
--erlang-cookie value length: 0

Env variable

RABBITMQ_ERLANG_COOKIE value set? false
RABBITMQ_ERLANG_COOKIE value length: 0
```

<a id="node-count"></a>
## Số node và quorum (Node Counts and Quorum)

Vì một số tính năng (vd. [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md), [theo dõi client trong MQTT](../../how-to-use-rabbitmq/06-plugins/06-11-mqtt.md)) cần đồng thuận giữa các thành viên cluster, rất nên dùng số node lẻ: 1, 3, 5, 7, v.v.

**Rất không nên** dùng cluster hai node vì khi mất kết nối, các node không thể xác định đa số và đạt đồng thuận. Ví dụ, khi hai node mất kết nối với nhau, connection của client MQTT sẽ không được chấp nhận, quorum queue mất tính sẵn sàng, v.v.

Xét về đồng thuận, cluster bốn hoặc sáu node có đặc tính sẵn sàng giống cluster ba và năm node.

[Hướng dẫn Quorum Queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) trình bày chi tiết hơn về chủ đề này.

<a id="clustering-and-clients"></a>
## Clustering và client (Clustering and Clients)

### Các giao thức nhắn tin (Messaging Protocols)

Giả sử mọi thành viên cluster sẵn sàng, client nhắn tin (AMQP 0-9-1, AMQP 1.0, MQTT, STOMP) có thể kết nối tới bất kỳ node nào và thực hiện mọi thao tác. Node định tuyến thao tác tới [leader của quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) một cách trong suốt với client.

Với mọi giao thức nhắn tin được hỗ trợ, mỗi lúc client chỉ kết nối tới một node.

Khi một node gặp sự cố, client phải có khả năng kết nối lại tới node khác, khôi phục topology và tiếp tục hoạt động. Vì lý do này, phần lớn client library nhận một danh sách endpoint (hostname hoặc địa chỉ IP) làm tùy chọn kết nối. Danh sách host được dùng khi kết nối lần đầu cũng như khi khôi phục connection, nếu client hỗ trợ. Xem tài liệu của từng client để biết thêm.

Với [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md), client chỉ thực hiện được thao tác trên các queue có số replica online đạt quorum.

### Client stream (Stream Clients)

Client của giao thức RabbitMQ Stream **hoạt động khác với client của các giao thức nhắn tin**: chúng biết nhiều hơn về topology của cluster. Để publish, chúng có thể kết nối tới bất kỳ node nào, và node đó chuyển tiếp mọi thao tác liên quan tới node giữ replica leader của stream.

Tuy nhiên, consumer của stream nên kết nối tới một trong các node giữ replica của stream đích. Giao thức có một thao tác khám phá topology, nên client library được viết tốt sẽ chọn một trong các node phù hợp. Nhưng điều này không đúng khi dùng load balancer.

Xem [hướng dẫn về connection của client stream](../../how-to-use-rabbitmq/04-streams/04-02-stream-connections.md) để biết thêm.

<a id="replica-placement"></a>
### Vị trí đặt replica leader của queue và stream (Queue and Stream Leader Replica Placement)

Mỗi queue và stream trong RabbitMQ có một replica chính (với classic queue, đó là replica duy nhất). Replica đó gọi là *leader*. Mọi thao tác publish trên queue và stream đi qua replica leader trước rồi được nhân bản tới các follower (replica phụ). Điều này cần thiết để bảo đảm thứ tự FIFO của message.

Để tránh việc một số node trong cluster giữ phần lớn replica leader của queue và do đó xử lý phần lớn tải, các leader của queue nên được phân bố tương đối đều giữa các node.

Có thể điều khiển việc phân bố leader của queue theo ba cách:
1. một policy, bằng cách đặt `queue-leader-locator`
2. [file cấu hình](../02-configuration/02-00-configure.md#configuration-files), bằng cách đặt `queue_leader_locator`
3. [đối số queue tùy chọn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#optional-arguments), bằng cách đặt `x-queue-leader-locator` ([không khuyến nghị](../04-policies-and-parameters/04-02-parameters.md))

Có hai lựa chọn:

 * `client-local`, mặc định, luôn chọn node mà client đang kết nối tới
 * `balanced`, tính tới số queue/leader đang chạy trên mỗi node trong cluster; khi cluster có tương đối ít queue, nó chọn node có ít queue nhất; khi có nhiều (mặc định hơn 1000), nó chỉ chọn một node ngẫu nhiên (tính số chính xác có thể chậm khi có nhiều queue, và chọn ngẫu nhiên nói chung cũng tốt không kém)

> **Mẹo (tip)**
>
> Dùng chiến lược `client-local` thường là lựa chọn tốt nếu các connection khai báo queue phân bố đều giữa các node. Khi đó, dù queue/leader được đặt cục bộ (nơi có connection), chúng vẫn cân bằng trong cluster. Nếu không, nên dùng chiến lược `balanced`. Nhược điểm của `balanced` là connection đã khai báo queue có thể không có hiệu năng tốt nhất khi dùng queue đó, nếu một node khác được chọn. Ví dụ, [với queue tồn tại ngắn](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#temporary-queues), `client-local` có lẽ là lựa chọn tốt hơn. [Queue exclusive](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#exclusive-queues) luôn được khai báo cục bộ.

Ví dụ sau đặt thiết lập `queue_leader_locator` trong `rabbitmq.conf` để bảo đảm phân bố queue cân bằng:

``` ini
queue_leader_locator = balanced
```

Khi dùng cả hai, đối số queue do client cung cấp được ưu tiên.

Lưu ý mọi tính năng dựa trên Raft, cụ thể là quorum queue và stream, coi giá trị này là gợi ý. Thuật toán bầu leader của Raft có yếu tố ngẫu nhiên, nên node được gợi ý sẽ có một replica đặt trên đó nhưng không phải lúc nào cũng là replica leader.

> **Lưu ý (note)**
>
> Để tương thích ngược, `queue-master-locator` (đối số policy), `x-queue-master-locator` (đối số queue) và `queue_master_locator` (tùy chọn cấu hình) vẫn được classic queue hỗ trợ. Tuy nhiên, chúng đã bị ngừng khuyến nghị, thay bằng các tùy chọn nêu trên.
>
> Các tùy chọn này cho phép các giá trị khác: `client-local`, `random` và `min-masters`. Hai giá trị sau giờ được ánh xạ nội bộ thành `balanced`.

<a id="clustering-and-observability"></a>
## Clustering và khả năng quan sát (Clustering and Observability)

Connection, channel và queue của client được phân bố giữa các node trong cluster. Người vận hành cần xem và [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) được các tài nguyên đó trên mọi node.

[Công cụ CLI](../01-cli/01-00-cli.md) của RabbitMQ như `rabbitmq-diagnostics` và `rabbitmqctl` có các lệnh xem tài nguyên và trạng thái toàn cluster. Một số lệnh tập trung vào trạng thái của một node (vd. `rabbitmq-diagnostics environment` và `rabbitmq-diagnostics status`), số khác xem trạng thái toàn cluster. Ví dụ về loại sau gồm `rabbitmqctl list_connections`, `rabbitmqctl list_mqtt_connections`, `rabbitmqctl list_stomp_connections`, `rabbitmqctl list_users`, `rabbitmqctl list_vhosts`, v.v.

Các lệnh "toàn cluster" như vậy thường liên lạc với một node trước, tìm ra các thành viên cluster rồi liên lạc với tất cả để lấy và kết hợp trạng thái của chúng. Ví dụ, `rabbitmqctl list_connections` liên lạc với mọi node, lấy các connection AMQP 0-9-1 và AMQP 1.0 của chúng và hiển thị tất cả cho người dùng. Người dùng không phải liên lạc thủ công với mọi node. Giả sử trạng thái cluster không đổi (vd. không có connection nào đóng hay mở), hai lệnh CLI chạy lần lượt trên hai node khác nhau sẽ cho kết quả giống hệt hoặc giống nhau về ngữ nghĩa. Tuy nhiên, các lệnh "cục bộ của node" sẽ không cho kết quả giống nhau vì hiếm khi hai node có trạng thái giống hệt: ít nhất thì tên node của chúng đã khác nhau!

[Management UI](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) hoạt động tương tự: node phải trả lời một request HTTP API sẽ gửi tiếp tới các thành viên khác của cluster và tổng hợp phản hồi của chúng. Trong cluster nhiều node có bật management plugin, người vận hành có thể dùng bất kỳ node nào để truy cập management UI. Điều tương tự áp dụng cho các công cụ giám sát dùng HTTP API để thu thập dữ liệu về trạng thái cluster. Không cần gửi request tới lần lượt từng node.

<a id="clustering-dealing-with-failure"></a>
### Xử lý sự cố node (Node Failure Handling)

Broker RabbitMQ chịu được sự cố của từng node. Có thể khởi động và dừng node tùy ý, miễn là chúng liên lạc được với một node thành viên cluster đã biết lúc tắt.

[Quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) cho phép nhân bản nội dung queue trên nhiều node của cluster, với việc nhân bản song song cùng hành vi [bầu leader](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#leader-election) và [an toàn dữ liệu](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#data-safety) dự đoán được, miễn là đa số replica online.

Classic queue không nhân bản cũng dùng được trong cluster. Hành vi của chúng khi node gặp sự cố phụ thuộc vào [tính durable của queue](../../how-to-use-rabbitmq/03-queues/03-00-queues.md#durability).

Clustering của RabbitMQ có một số chế độ xử lý [phân mảnh mạng](./07-03-partitions.md), chủ yếu hướng tới tính nhất quán.

<a id="clustering-and-stats"></a>
### Metric và thống kê (Metrics and Statistics)

Mỗi node lưu và tổng hợp metric cùng thống kê của riêng nó, và cung cấp API cho các node khác truy cập. Một số thống kê là toàn cluster, số khác riêng cho từng node. Node trả lời request [HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) liên lạc với các node khác để lấy dữ liệu của chúng rồi tạo kết quả tổng hợp.

Ở các phiên bản cũ (đã lâu không được bảo trì), [RabbitMQ management plugin](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) dùng một node riêng để thu thập và tổng hợp thống kê.

<a id="wan"></a>
## Cluster trải trên nhiều data center (Clusters Spanning Multiple Data Centers)

Clustering của RabbitMQ được thiết kế cho mạng cục bộ (LAN), nơi thời gian khứ hồi (RTT) giữa các node thấp hơn hẳn một mili giây. Đây vẫn là mô hình triển khai khuyến nghị.

Một số thành phần nhân bản dữ liệu giữa các node bằng thuật toán đồng thuận Raft, gồm [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [kho metadata Khepri](../05-metadata-store/05-00-metadata-store.md). Vì vậy cũng có thể trải một cluster trên nhiều availability zone hoặc data center để chịu được việc mất cả một địa điểm. Cách này hoạt động được nhưng cần lập kế hoạch kỹ: nó thay đổi đặc tính độ trễ của cluster, và chỉ đạt khả năng chịu lỗi mong muốn nếu các node được phân bố đúng.

<a id="wan-latency"></a>
### Độ trễ bao nhiêu là chấp nhận được? (How Much Latency Is Acceptable?)

*Tính ổn định* của đường truyền quan trọng hơn độ trễ tuyệt đối. Đường truyền có RTT ổn định 50 ms là nền tảng tốt hơn cho cluster so với đường truyền 10 ms thỉnh thoảng đứng vài giây. Hãy đo p99 và RTT tối đa trong nhiều ngày thay vì giá trị trung bình trong vài phút, và theo dõi việc mất gói.

Quy tắc chung:

| p99 RTT giữa các node | Đánh giá |
|---|---|
| Dưới 1 ms | Mạng LAN, mô hình triển khai khuyến nghị |
| 1 ms đến 10 ms | Điển hình giữa các availability zone trong cùng một region đám mây. Hoạt động tốt với thiết lập mặc định |
| 10 ms đến 100 ms | Khả thi giữa các data center hoặc region. Tính trước chi phí độ trễ mô tả bên dưới và theo dõi các lần bầu leader không cần thiết |
| Trên 100 ms, hoặc bất kỳ đường truyền nào có mất gói rõ rệt | Không khuyến nghị cho clustering. Dùng [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) hoặc [Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md) để kết nối các cluster riêng |

<a id="wan-topology"></a>
### Dùng ít nhất ba data center (Use at Least Three Data Centers)

Các thành phần dựa trên Raft chỉ sẵn sàng chừng nào còn liên lạc được với *đa số* replica của chúng. Điều này có hệ quả trực tiếp tới cách bố trí địa điểm:

 * **Hai data center không bảo vệ được trước sự cố cả địa điểm.** Một trong hai địa điểm luôn giữ đa số node. Nếu mất địa điểm đó, quorum queue và kho metadata không còn sẵn sàng, nên cluster không sống sót qua sự cố của chính địa điểm quan trọng
 * **Ba data center là mức tối thiểu thực tế.** Cluster ba node với mỗi địa điểm một node (hoặc cluster năm node phân bố 2/2/1) chịu được việc mất bất kỳ một địa điểm nào

<a id="wan-latency-cost"></a>
### Cái giá của độ trễ cao hơn (The Cost of Higher Latency)

Độ trễ giữa các địa điểm phải trả ở mọi thao tác nhân bản:

 * **Publisher confirm.** Quorum queue xác nhận message khi đa số replica đã lưu bền vững message. Với quorum queue ba replica, leader cần một follower, nên độ trễ publisher confirm luôn cao hơn RTT tới replica khác *gần nhất* cộng thời gian hai node ghi đĩa.
 * **Thao tác metadata.** Việc khai báo topology gồm queue, exchange và binding được nhân bản qua kho metadata và phải trả cùng chi phí khứ hồi.

Không thể tinh chỉnh để loại bỏ những điều này. Đó là bản chất của việc nhân bản dữ liệu qua khoảng cách.

<a id="wan-tuning"></a>
### Có cần tinh chỉnh cấu hình không? (Does the Configuration Need Tuning?)

**Thường là không.** RabbitMQ phát hiện các node không phản hồi trong cluster bằng một bộ phát hiện sự cố *thích ứng*: nó liên tục đo mức độ đều đặn mà nó nghe được từ mỗi node khác và so khoảng im lặng hiện tại với lịch sử đó. Vì nó học được hành vi bình thường của đường truyền, nó thích nghi với độ trễ cao hơn và biến động hơn của WAN mà không cần thay đổi cấu hình.

Ngoài ra, bộ phát hiện chỉ được hỏi mỗi năm giây, và một node bị coi là không tới được trong chốc lát thường được thấy là tới được trở lại trước khi việc bầu leader bắt đầu. Vì vậy các đợt tăng độ trễ ngắn hiếm khi gây đổi leader.

Chỉ tinh chỉnh để phản ứng với một vấn đề đã quan sát được. Triệu chứng cần tìm là các lần bầu leader lặp đi lặp lại trong [log của server](../02-configuration/02-02-logging.md) vào những lúc không có node nào thực sự được khởi động lại hay không tới được:

```
queue 'orders' in vhost '/': detected a new leader {'%2F_orders',rabbit@node2} in term 7
```

Một thông báo đơn lẻ như vậy đi kèm mỗi lần đổi leader chính đáng và hoàn toàn bình thường. Các thông báo lặp lại cho cùng các queue trên một cluster mà node chưa từng ngừng cho thấy bộ phát hiện sự cố đang phản ứng với các đợt tăng độ trễ trên đường truyền giữa các địa điểm. Khi đó, tăng khoảng thời gian thăm dò của nó trong `rabbitmq.conf`:

```ini
# How often the failure detector re-evaluates its peers, in milliseconds.
# The default is 5000 (5 seconds). Increase it if latency spikes on the
# inter-site link cause leader elections while all nodes are healthy.
raft.adaptive_failure_detector.poll_interval = 10000
```

Đây là một sự đánh đổi, và cái giá là tính sẵn sàng khi có sự cố mạng *im lặng*: sự cố mà gói tin ngừng được chuyển nhưng connection giữa các node không bị đóng. Chỉ trong trường hợp đó cluster mới phụ thuộc hoàn toàn vào bộ phát hiện sự cố, và khi đó có thể mất tới khoảng hai lần khoảng thời gian thăm dò trước khi bắt đầu bầu leader mới. Với khoảng thời gian thăm dò 10 giây, các quorum queue có leader ở địa điểm bị cô lập có thể không sẵn sàng trong khoảng 20 giây.

Các sự cố đóng connection rõ ràng, như node bị crash, broker khởi động lại hoặc host tắt, được phát hiện ngay bất kể thiết lập này, và leader mới thường được bầu trong khoảng một giây.

<a id="wan-other"></a>
### Các điểm cân nhắc khác (Other Considerations)

 * **Bật TLS cho lưu lượng giữa các node.** Lưu lượng giữa các data center thường ra khỏi mạng tin cậy. Xem [TLS cho giao tiếp giữa các node](./07-04-clustering-ssl.md)
 * **Không hạ `net_ticktime`.** [Thiết lập này](../06-networking/06-05-nettick.md) điều khiển việc giám sát connection của chính runtime và mặc định là 60 giây. Bộ phát hiện sự cố mô tả ở trên đã giúp chuyển đổi dự phòng nhanh hơn, và hạ `net_ticktime` trên đường truyền có độ trễ biến động có nguy cơ làm rớt connection giữa các node một cách không cần thiết, điều này gây gián đoạn nhiều hơn đáng kể
 * **Giám sát buffer giao tiếp giữa các node.** Trên đường truyền có độ trễ cao, tại mọi thời điểm có nhiều dữ liệu đang truyền hơn. Nếu buffer này đầy, lưu lượng giữa các node bị trễ, gồm cả tín hiệu sống của bộ phát hiện sự cố. Kích thước của nó được [Prometheus plugin](../../how-to-monitor-rabbitmq/01-prometheus.md) báo và có thể tăng như mô tả ở [Kích thước buffer giao tiếp giữa các node](../09-operations/09-02-runtime.md#distribution-buffer)

<a id="wan-alternatives"></a>
### Khi nào nên dùng Shovel hoặc Federation thay thế (When to Use Shovel or Federation Instead)

Nếu đường truyền giữa các địa điểm không cung cấp được kết nối ổn định, ít mất gói và độ trễ thấp, hãy kết nối các cluster độc lập bằng plugin [Shovel](../../how-to-use-rabbitmq/06-plugins/06-06-shovel.md) hoặc [Federation](../../how-to-use-rabbitmq/06-plugins/06-02-federation.md). Cả hai chuyển message bất đồng bộ và không cần đồng thuận qua đường truyền, nên chịu được độ trễ cao, mất gói và gián đoạn kéo dài tốt hơn một cluster trải rộng.

<a id="manual-transcript"></a>
## Ghi chép ghép cluster bằng `rabbitmqctl` (Clustering Transcript with `rabbitmqctl`)

Một số phần tiếp theo ghi lại việc thiết lập và thao tác thủ công một cluster RabbitMQ trên ba máy: `rabbit1`, `rabbit2`, `rabbit3`. Nên nghiên cứu ví dụ này trước khi dùng các cách hình thành cluster [thân thiện với tự động hóa hơn](./07-02-cluster-formation.md).

Ta giả định người dùng đã đăng nhập vào cả ba máy, RabbitMQ đã được cài trên các máy, và script rabbitmq-server cùng rabbitmqctl có trong PATH của người dùng.

Có thể sửa ghi chép này để chạy trên một host duy nhất, như giải thích chi tiết hơn bên dưới.

<a id="starting"></a>
## Khởi động các node độc lập (Starting Independent Nodes)

Cluster được thiết lập bằng cách cấu hình lại các node RabbitMQ hiện có thành cấu hình cluster. Vì vậy bước đầu tiên là khởi động RabbitMQ trên mọi node theo cách thông thường:

```bash
# on rabbit1
rabbitmq-server -detached
# on rabbit2
rabbitmq-server -detached
# on rabbit3
rabbitmq-server -detached
```

Việc này tạo ba broker RabbitMQ *độc lập*, mỗi node một broker, như lệnh *cluster_status* xác nhận:

```bash
# on rabbit1
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# => [{nodes,[{disc,[rabbit@rabbit1]}]},{running_nodes,[rabbit@rabbit1]}]
# => ...done.

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# => [{nodes,[{disc,[rabbit@rabbit2]}]},{running_nodes,[rabbit@rabbit2]}]
# => ...done.

# on rabbit3
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit3 ...
# => [{nodes,[{disc,[rabbit@rabbit3]}]},{running_nodes,[rabbit@rabbit3]}]
# => ...done.
```

Tên node của broker RabbitMQ khởi động từ shell script `rabbitmq-server` là `rabbit@shorthostname`, trong đó tên node ngắn viết thường (như `rabbit@rabbit1` ở trên). Trên Windows, nếu dùng file batch `rabbitmq-server.bat`, tên node ngắn viết hoa (như `rabbit@RABBIT1`). Khi gõ tên node, chữ hoa/thường có ý nghĩa và các chuỗi này phải khớp chính xác.

<a id="creating"></a>
## Tạo cluster không dùng [peer discovery](./07-02-cluster-formation.md) (Creating a Cluster without Peer Discovery)

> **Quan trọng (important)**
>
> Từ RabbitMQ `4.1.0`, không cần dừng và reset node trước khi cho nó gia nhập node khác nữa.
>
> `rabbitmqctl join_cluster` thực hiện các bước chuẩn bị cần thiết.

> **Mẹo (tip)**
>
> Với môi trường production, rất nên dùng một trong các [cơ chế peer discovery](./07-02-cluster-formation.md) tự động thay vì hình thành cluster thủ công bằng công cụ CLI.
>
> Hình thành cluster thủ công (`rabbitmqctl join_cluster`) rất dễ bị lỗi do con người và race condition. Chỉ nên dùng việc gia nhập thủ công bằng CLI cho phát triển cục bộ, test, hoặc các tình huống phục hồi đặc biệt.

Để liên kết ba node thành cluster, ta bảo hai node, chẳng hạn `rabbit@rabbit2` và `rabbit@rabbit3`, gia nhập cluster của node thứ ba, chẳng hạn `rabbit@rabbit1`.

Trước hết cho `rabbit@rabbit2` gia nhập cluster với `rabbit@rabbit1`.

> **Nguy hiểm (danger)**
>
> Quan trọng: không thể vừa cho một node làm thành viên của cluster khác vừa giữ dữ liệu hiện có của nó. Vì vậy, nên coi việc cho node gia nhập cluster là một **thao tác phá hủy dữ liệu**.
>
> Để di chuyển dữ liệu hiện có, xem [chiến lược triển khai Blue/Green](https://www.rabbitmq.com/docs/blue-green-upgrade) hoặc [sao lưu và khôi phục](../09-operations/09-01-backup.md).

```bash
# on rabbit2
## Note: the original 'rabbitmqctl stop_app/reset/start_app' steps
##       are no longer necessary starting with RabbitMQ 4.1.

rabbitmqctl join_cluster rabbit@rabbit1
# => Clustering node rabbit@rabbit2 with [rabbit@rabbit1] ...done.
```

Có thể thấy hai node đã được ghép cluster bằng cách chạy lệnh *cluster_status* trên một trong hai node:

```bash
# on rabbit1
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# ...
# Running Nodes
# rabbit@rabbit1
# rabbit@rabbit2
# ...

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# ...
```

Giờ ta cho `rabbit@rabbit3` gia nhập cùng cluster. Các bước giống hệt ở trên, chỉ khác lần này ta ghép với `rabbit2` để minh họa rằng chọn node nào để ghép không quan trọng: chỉ cần chỉ ra một node đang online, và node sẽ được ghép vào cluster mà node đó thuộc về.

```bash
# on rabbit3
## Note: the original 'rabbitmqctl stop_app/reset/start_app' steps
##       are no longer necessary with RabbitMQ 4.2 and Khepri.

rabbitmqctl join_cluster rabbit@rabbit2
# => Clustering node rabbit@rabbit3 with rabbit@rabbit2 ...done.
```

Có thể thấy ba node đã được ghép cluster bằng cách chạy lệnh `cluster_status` trên bất kỳ node nào:

```bash
# on rabbit1
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...

# on rabbit3
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit3 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...
```

Theo các bước trên, ta có thể thêm node mới vào cluster bất cứ lúc nào, khi cluster đang chạy.

<a id="restarting"></a>
## Khởi động lại các node của cluster (Restarting Cluster Nodes)

> **Quan trọng (important)**
>
> Người dùng chạy RabbitMQ trên Kubernetes cũng phải đọc [phần sau](#restarting-readiness-probes), phần giải thích cách tránh một tình huống deadlock nổi tiếng khi khởi động lại cluster, riêng của Kubernetes.

Có thể dừng các node đã gia nhập cluster bất cứ lúc nào. Chúng cũng có thể gặp sự cố hoặc bị hệ điều hành kết thúc.

Nói chung, nếu đa số node vẫn online sau khi một node dừng, phần còn lại của cluster không bị ảnh hưởng, dù việc phân bố connection của client, vị trí replica của queue và phân bố tải của cluster sẽ thay đổi.

<a id="restarting-schema-sync"></a>
### Khởi động cluster (Cluster Startup)

Cluster đang khởi động lại cần đa số node online để Khepri bầu leader và hoàn tất quá trình khởi động. Xem [clustering của kho metadata](../05-metadata-store/05-02-khepri-clustering.md#restarting-a-cluster-member).

<a id="restarting-readiness-probes"></a>
### Khởi động lại node, quản lý pod trong Kubernetes và health check (readiness probe) (Node Restarts, Kubernetes Pod Management and Health Checks (Readiness Probes))

> **Quan trọng (important)**
>
> Dùng policy quản lý pod `Parallel` khi chạy RabbitMQ trên Kubernetes.

Trong một số môi trường, việc khởi động lại node được điều khiển bằng một [health check](../../how-to-monitor-rabbitmq/monitoring.md#health-checks) chỉ định. Các kiểm tra này xác nhận một node đã khởi động và quá trình triển khai có thể chuyển sang node tiếp theo. Nếu kiểm tra không đạt, việc triển khai node bị coi là chưa hoàn tất và quá trình triển khai thường chờ và thử lại trong một khoảng thời gian. Một ví dụ phổ biến là Kubernetes, nơi [readiness probe](https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/#pod-readiness-gate) do người vận hành định nghĩa có thể ngăn việc triển khai tiếp tục khi dùng [policy quản lý pod `OrderedReady`](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/#deployment-and-scaling-guarantees). Dùng policy quản lý pod `Parallel` giúp tránh vấn đề này.

Vì [Khepri cần đa số node](../05-metadata-store/05-02-khepri-clustering.md#restarting-a-cluster-member) để hoàn tất việc khởi động, một health check như vậy có thể khiến việc khởi động lại toàn cluster không hoàn tất được. Các kiểm tra giả định, tường minh hoặc ngầm, rằng node đã khởi động hoàn toàn và đã gia nhập lại các node khác sẽ thất bại và chặn việc triển khai các node tiếp theo.

[Phần lớn health check](../../how-to-monitor-rabbitmq/monitoring.md#health-checks), kể cả loại tương đối cơ bản, ngầm giả định node đã khởi động xong. Chúng không phù hợp với các node đang chờ đa số của cluster trong lúc khởi động.

Một ví dụ rất thường gặp về kiểm tra như vậy là

```bash
# will exit with an error for the nodes that are currently waiting for
# a cluster majority during startup
rabbitmq-diagnostics check_running
```

Một health check không yêu cầu node đã khởi động xong là

```bash
# a very basic check that will succeed for the nodes that are currently waiting for
# a cluster majority during startup
rabbitmq-diagnostics ping
```

Kiểm tra cơ bản này cho phép việc triển khai tiếp tục và các node cuối cùng gia nhập lại với nhau, giả sử chúng [tương thích](https://www.rabbitmq.com/docs/upgrade).

<a id="restarting-with-hostname-changes"></a>
### Hostname thay đổi giữa các lần khởi động lại (Hostname Changes Between Restarts)

Node gia nhập lại sau khi đổi tên node hoặc hostname có thể khởi động như [một node trống](./07-02-cluster-formation.md#peer-discovery-how-does-it-work) nếu đường dẫn thư mục dữ liệu của nó thay đổi theo. Các node như vậy sẽ không gia nhập lại cluster được. Trong khi node offline, các node khác có thể bị reset hoặc khởi động với thư mục dữ liệu trống. Khi đó node đang phục hồi cũng không gia nhập lại được với node khác vì danh tính cluster trong kho dữ liệu nội bộ không còn khớp.

Xét tình huống sau:

1. Một cluster 3 node A, B và C được hình thành
2. Node A bị tắt
3. Node B bị reset
4. Node A được khởi động
5. Node A thử gia nhập lại B nhưng danh tính cluster của B đã thay đổi
6. Node B không nhận ra A là thành viên cluster đã biết vì nó đã bị reset

trong trường hợp này node B từ chối yêu cầu ghép cluster từ A với thông báo lỗi tương ứng trong log:

```
Node 'rabbit@node1.local' thinks it's clustered with node 'rabbit@node2.local', but 'rabbit@node2.local' disagrees
```

Khi đó có thể reset B lần nữa rồi nó sẽ gia nhập được A, hoặc reset A và nó sẽ gia nhập được B.

<a id="restarting-transcript"></a>
### Ví dụ khởi động lại node của cluster (Cluster Node Restart Example)

Ví dụ dưới đây dùng công cụ CLI để tắt node `rabbit@rabbit1` và `rabbit@rabbit3`, và kiểm tra trạng thái cluster ở mỗi bước:

```bash
# on rabbit1
rabbitmqctl stop
# => Stopping and halting node rabbit@rabbit1 ...done.

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# ...
# => Running Nodes
# => Running Nodes
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...

# on rabbit3
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit3 ...
# ...
# => Running Nodes
# => Running Nodes
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...

# on rabbit3
rabbitmqctl stop
# => Stopping and halting node rabbit@rabbit3 ...done.

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# ...
# => Running Nodes
# => rabbit@rabbit2
# ...
```

Trong ví dụ dưới đây, các node được khởi động trở lại, đồng thời kiểm tra trạng thái cluster:

```bash
# on rabbit1
rabbitmq-server -detached
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# ...

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# ...

# on rabbit3
rabbitmq-server -detached

# on rabbit1
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3
# ...

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3

# on rabbit3
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit3 ...
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# => rabbit@rabbit3
```

<a id="removing-nodes"></a>
## Cách gỡ một node khỏi cluster (How to Remove a Node from the Cluster)

Đôi khi cần gỡ một node khỏi cluster.

Trình tự thao tác hơi khác nhau với các tình huống thường gặp nhất sau:

 * Node online và tới được
 * Node offline và không thể phục hồi

Ngoài ra, một số [cơ chế peer discovery](./07-02-cluster-formation.md) của cluster hỗ trợ health check node và [gỡ bắt buộc các node](./07-02-cluster-formation.md#node-health-checks-and-cleanup) mà backend discovery không biết.

Tính năng đó phải được chủ động bật (mặc định tắt).

Tiếp tục với ví dụ cluster ba node dùng trong hướng dẫn này, hãy xem cách gỡ `rabbit@rabbit3` khỏi cluster, đưa nó về hoạt động độc lập.

### Gỡ một node tới được (Removal of a Reachable Node)

Bước đầu tiên trước khi gỡ node khỏi cluster là dừng nó:

```bash
# on rabbit3
rabbitmqctl stop_app
# => Stopping node rabbit@rabbit3 ...done.
```

Sau đó dùng `rabbitmqctl forget_cluster_node` trên một node khác và chỉ định node cần gỡ làm **đối số vị trí đầu tiên**:

```bash
# on rabbit2
rabbitmqctl forget_cluster_node rabbit@rabbit3
# => Removing node rabbit@rabbit3 from cluster ...
```

Chạy lệnh

```shell
rabbitmq-diagnostics cluster_status
```

trên các node xác nhận `rabbit@rabbit3` giờ không còn thuộc cluster và hoạt động độc lập:

```bash
# on rabbit1
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit1 ...
# => Disk Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# =>
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2

# on rabbit2
rabbitmqctl cluster_status
# => Cluster status of node rabbit@rabbit2 ...
# => Disk Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
# =>
# => Running Nodes
# => rabbit@rabbit1
# => rabbit@rabbit2
```

Giờ có thể reset node `rabbit@rabbit3` đã rút khỏi cluster và khởi động nó như một node độc lập:

```shell
# on rabbit3
rabbitmqctl stop_app
rabbitmqctl reset

rabbitmqctl start_app
# => Starting node rabbit@rabbit3 ...

rabbitmqctl cluster_status -n rabbit@rabbit3
# => Cluster status of node rabbit@rabbit3 ...
# => Disk Nodes
# => rabbit@rabbit3
# =>
# => Running Nodes
# => rabbit@rabbit3
```

Có thể gỡ node từ xa, tức từ một host khác, miễn là công cụ CLI trên host đó [kết nối và xác thực](../01-cli/01-00-cli.md) được với node đích.

Điều này hữu ích chẳng hạn khi phải xử lý một host không truy cập được.

Trong phần còn lại của ví dụ này, `rabbit@rabbit1` sẽ bị gỡ khỏi cluster hai node còn lại với `rabbit@rabbit2`:

```bash
# on rabbit1
rabbitmqctl stop_app
# => Stopping node rabbit@rabbit1 ...done.

# on rabbit2
rabbitmqctl forget_cluster_node rabbit@rabbit1
# => Removing node rabbit@rabbit1 from cluster ...
# => ...done.
```

### Gỡ các node không phản hồi và không thể phục hồi (Removal of Unresponsive and Unrecoverable Nodes)

Khi node đích không chạy, vẫn có thể gỡ nó khỏi cluster bằng `rabbitmqctl forget_cluster_node`:

```bash
# Tell rabbit@rabbit1 to permanently remove rabbit@rabbit2
rabbitmqctl forget_cluster_node -n rabbit@rabbit1 rabbit@rabbit2
# => Removing node rabbit@rabbit1 from cluster ...
# => ...done.
```

### Điều gì xảy ra với replica của quorum queue và stream? (What Happens to Quorum Queue and Stream Replicas?)

Khi một node bị gỡ khỏi cluster bằng công cụ CLI, mọi [replica quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#member-management) và [replica stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md#member-management) trên node đó đều bị gỡ, kể cả khi điều đó khiến queue và stream tạm thời có số replica chẵn (vd. hai).

### Việc gỡ node là tường minh (thủ công) hoặc phải chủ động bật (Node Removal is Explicit (Manual) or Opt-in)

Ngoài `rabbitmqctl forget_cluster_node` và việc tự động dọn các node không biết của một số plugin [peer discovery](./07-02-cluster-formation.md), không có tình huống nào mà một node RabbitMQ gỡ vĩnh viễn node khác khỏi cluster.

<a id="resetting-nodes"></a>
## Cách reset một node (How to Reset a Node)

> **Nguy hiểm (danger)**
>
> Reset một node sẽ xóa mọi dữ liệu của nó, thông tin thành viên cluster, các [tham số runtime](../04-policies-and-parameters/04-02-parameters.md) đã cấu hình, user, virtual host và mọi dữ liệu khác của node. Nó cũng thay đổi danh tính nội bộ của node.

Đôi khi có thể cần reset một node (ý nghĩa cụ thể xem bên dưới), rồi sau đó cho nó gia nhập lại cluster như một node mới.

Nói chung có hai tình huống: khi node đang chạy, và khi node không khởi động được hoặc không phản hồi lệnh của công cụ CLI vì bất kỳ lý do gì.

### Reset một node đang chạy và có phản hồi (Reset a Running and Responsive Node)

Để reset một node đang chạy và có phản hồi, trước hết dừng RabbitMQ trên đó bằng `rabbitmqctl stop_app` rồi reset bằng `rabbitmqctl reset`:

```bash
# on rabbit1
rabbitmqctl stop_app
# => Stopping node rabbit@rabbit1 ...done.
rabbitmqctl reset
# => Resetting node rabbit@rabbit1 ...done.
```

> **Thông tin (info)**
>
> Nếu node bị reset đang online và tới được các node khác trong cluster, trước hết nó sẽ thử tự gỡ vĩnh viễn khỏi cluster.

### Reset một node không phản hồi (Reset an Unresponsive Node)

Với node không phản hồi, trước hết phải dừng nó bằng mọi cách cần thiết. Với node không khởi động được thì điều này đã đúng sẵn. Sau đó [ghi đè](../02-configuration/02-01-relocate.md) vị trí thư mục dữ liệu của node hoặc xóa kho dữ liệu hiện có. Việc này khiến node khởi động như một node trống. Phải chỉ định cho nó [gia nhập lại cluster ban đầu](#cluster-formation), nếu có.

### Reset một node để thêm lại vào cluster ban đầu như node hoàn toàn mới (Resetting a Node to Re-add It as a Brand New Node to Its Original Cluster)

Node đã reset và đã bị [gỡ khỏi cluster](#removing-nodes) có thể được thêm lại vào cluster ban đầu như một node hoàn toàn mới.

Khi đó nó sẽ đồng bộ mọi virtual host, user, quyền và topology (queue, exchange, binding), tham số runtime và policy.

Để nội dung [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) được nhân bản tới node mới (được thêm lại), phải thêm node vào danh sách các node đặt replica bằng `rabbitmq-queues grow`.

Nội dung queue và stream không nhân bản trên node bị reset sẽ mất.

<a id="forced-boot"></a>
## Buộc node khởi động khi các node khác không sẵn sàng (Forcing Node Boot in Case of Unavailable Peers)

Khepri cần đa số node của cluster sẵn sàng. `force_boot` không được hỗ trợ. Xem [phục hồi sau sự cố của kho metadata](../05-metadata-store/05-04-failure-recovery.md) để biết hành vi phục hồi và [gỡ node](#removing-nodes) để thay các thành viên đã mất.

<a id="upgrading"></a>
## Nâng cấp cluster (Upgrading clusters)

Xem hướng dẫn nâng cấp cluster ở [hướng dẫn nâng cấp](https://www.rabbitmq.com/docs/upgrade).

<a id="single-machine"></a>
## Cluster trên một máy (A Cluster on a Single Machine)

Trong một số hoàn cảnh, chạy một cluster node RabbitMQ trên một máy có thể hữu ích. Điều này thường dùng để thử nghiệm việc hình thành cluster và nhiều node trên một host.

> **Quan trọng (important)**
>
> Vì lý do lịch sử, hướng dẫn này trình bày việc hình thành cluster trên một máy không dùng container.
>
> Để test client library và ứng dụng với nhiều node, hãy cân nhắc dùng [OCI image của cộng đồng](https://github.com/docker-library/rabbitmq), vài container và chuyển tiếp cổng container.

Để chạy nhiều node RabbitMQ trên một máy, cần bảo đảm các node có tên node, vị trí kho dữ liệu, vị trí file log khác nhau, và bind vào các cổng khác nhau, gồm cả các cổng plugin dùng. Xem `RABBITMQ_NODENAME`, `RABBITMQ_NODE_PORT` và `RABBITMQ_DIST_PORT` trong [Hướng dẫn cấu hình](../02-configuration/02-00-configure.md#supported-environment-variables), cũng như `RABBITMQ_MNESIA_DIR`, `RABBITMQ_CONFIG_FILE` và `RABBITMQ_LOG_BASE` trong [hướng dẫn về vị trí file và thư mục](../02-configuration/02-01-relocate.md).

Có thể khởi động thủ công nhiều node trên cùng host bằng cách gọi lặp lại `rabbitmq-server` (`rabbitmq-server.bat` trên Windows). Ví dụ:

```bash
RABBITMQ_NODE_PORT=5672 RABBITMQ_NODENAME=rabbit rabbitmq-server -detached
RABBITMQ_NODE_PORT=5673 RABBITMQ_NODENAME=hare rabbitmq-server -detached

rabbitmqctl -n hare join_cluster rabbit@`hostname -s`
```

sẽ thiết lập một cluster hai node, cả hai đều là disc node. Lưu ý nếu node [lắng nghe trên cổng nào](../06-networking/06-01-networking.md) khác ngoài các cổng AMQP 0-9-1 và AMQP 1.0, cũng phải cấu hình các cổng đó để tránh xung đột. Có thể làm qua dòng lệnh:

```bash
RABBITMQ_NODE_PORT=5672 RABBITMQ_SERVER_START_ARGS="-rabbitmq_management listener [{port,15672}]" RABBITMQ_NODENAME=rabbit rabbitmq-server -detached
RABBITMQ_NODE_PORT=5673 RABBITMQ_SERVER_START_ARGS="-rabbitmq_management listener [{port,15673}]" RABBITMQ_NODENAME=hare rabbitmq-server -detached
```

sẽ khởi động hai node (sau đó có thể ghép cluster) khi management plugin đã được cài.

<a id="issues-hostname"></a>
## Thay đổi hostname (Hostname Changes)

Node RabbitMQ dùng hostname để giao tiếp với nhau. Vì vậy mọi node phải phân giải được tên của mọi node khác trong cluster. Điều này cũng đúng với các công cụ như `rabbitmqctl`.

Ngoài ra, theo mặc định RabbitMQ đặt tên thư mục cơ sở dữ liệu theo hostname hiện tại của hệ thống. Nếu hostname thay đổi, một cơ sở dữ liệu trống mới sẽ được tạo. Để tránh mất dữ liệu, điều quan trọng là thiết lập một hostname cố định và phân giải được.

Mỗi khi hostname thay đổi, phải khởi động lại node RabbitMQ.

Có thể đạt hiệu quả tương tự bằng cách dùng `rabbit@localhost` làm tên node của broker. Hệ quả của giải pháp này là clustering không hoạt động, vì hostname đã chọn không phân giải được thành địa chỉ định tuyến được từ các host ở xa. Lệnh `rabbitmqctl` cũng thất bại khi gọi từ host ở xa. Giải pháp tốt hơn là dùng DNS, ví dụ [Amazon Route 53](http://aws.amazon.com/route53/) nếu chạy trên EC2. Nếu muốn dùng hostname đầy đủ cho tên node (RabbitMQ mặc định dùng tên ngắn), và hostname đầy đủ đó phân giải được bằng DNS, bạn có thể xem xét đặt biến môi trường `RABBITMQ_USE_LONGNAME=true`.

Xem phần [phân giải hostname](./07-01-clustering.md#hostname-resolution-requirement) để biết thêm.

<a id="firewall"></a>
## Node có tường lửa (Firewalled Nodes)

Node có thể bật tường lửa. Khi đó tường lửa phải cho phép lưu lượng trên một số cổng theo cả hai chiều, nếu không các node sẽ không gia nhập được với nhau và không thực hiện được mọi thao tác chúng mong đợi có trên các node khác của cluster.

Xem thêm ở [phần về các cổng](#ports) ở trên và [hướng dẫn về mạng của RabbitMQ](../06-networking/06-01-networking.md).

<a id="erlang"></a>
## Phiên bản Erlang trong cluster (Erlang Versions Across the Cluster)

*Rất nên* để mọi node trong cluster chạy cùng [phiên bản Erlang](https://www.rabbitmq.com/docs/which-erlang) chính: có thể trộn `26.2.0` và `26.1.2`, nhưng `25.3.2.8` và `26.2.0` có thể có thay đổi không tương thích trong giao thức giao tiếp giữa các node. Dù các thay đổi như vậy hiếm, chúng vẫn có thể xảy ra.

Không tương thích giữa các bản vá của phiên bản Erlang/OTP là rất hiếm.
