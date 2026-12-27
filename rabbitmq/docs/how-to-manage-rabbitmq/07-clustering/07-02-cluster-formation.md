# Hình thành cluster và peer discovery (Cluster Formation and Peer Discovery)

> Nguồn: <https://www.rabbitmq.com/docs/cluster-formation>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày các tính năng hình thành cluster và peer discovery (tìm node khác) hướng tới tự động hóa. Để có cái nhìn tổng quan về clustering RabbitMQ, xem [Hướng dẫn clustering](./07-01-clustering.md).

Hướng dẫn này giả định bạn đã quen với [clustering RabbitMQ](./07-01-clustering.md) và tập trung vào hệ thống con peer discovery. Ví dụ, nó không trình bày [cổng nào phải mở](../06-networking/06-01-networking.md) cho giao tiếp giữa các node, các node xác thực với nhau thế nào, v.v. Ngoài các cơ chế discovery và [cấu hình của chúng](#configuring), hướng dẫn này cũng trình bày các chủ đề liên quan chặt chẽ: [tính năng nào sẵn sàng trong lúc hình thành cluster](#formation-and-availability), [node gia nhập lại](#rejoining), vấn đề [hình thành cluster lần đầu](#initial-formation-race-condition) khi các node khởi động song song, cũng như [các health check bổ sung](#node-health-checks-and-cleanup) mà một số bản triển khai discovery cung cấp.

Hướng dẫn cũng trình bày những điều cơ bản về [xử lý sự cố peer discovery](#troubleshooting).

<a id="peer-discovery"></a>
## Peer discovery là gì? (What is Peer Discovery?)

Để hình thành cluster, các node mới ("trống") cần tìm được các node khác. Có thể làm việc này bằng nhiều cơ chế (backend) khác nhau. Một số cơ chế giả định mọi thành viên cluster được biết trước (ví dụ liệt kê trong file cấu hình), số khác là động (node có thể đến và đi).

Mọi cơ chế peer discovery đều giả định các node mới gia nhập có thể liên lạc với các node khác trong cluster và xác thực thành công với chúng. Các cơ chế dựa vào dịch vụ bên ngoài (vd. DNS hoặc Consul) hoặc API (vd. AWS hoặc Kubernetes) cần dịch vụ hoặc API đó sẵn sàng và tới được trên các cổng chuẩn của chúng. Không tới được các dịch vụ này sẽ khiến node không gia nhập cluster được.

<a id="peer-discovery-plugins"></a>
### Các cơ chế discovery có sẵn (Available Discovery Mechanisms)

Các cơ chế sau được tích hợp trong lõi và luôn có sẵn:

 * [File cấu hình](#peer-discovery-classic-config)
 * [Bản ghi DNS A/AAAA cấu hình sẵn](#peer-discovery-dns)

Các cơ chế peer discovery khác có qua plugin. Các plugin peer discovery sau đi kèm [các phiên bản RabbitMQ được hỗ trợ](https://www.rabbitmq.com/release-information):

 * [AWS (EC2)](#peer-discovery-aws)
 * [Kubernetes](#peer-discovery-k8s)
 * [Consul](#peer-discovery-consul)
 * [etcd](#peer-discovery-etcd)

Không cần cài các plugin trên, nhưng như mọi [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), phải [bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#basics) hoặc [cấu hình sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) chúng trước khi dùng được.

Với plugin peer discovery, vốn phải sẵn sàng khi node khởi động, điều này nghĩa là phải bật chúng trước lần khởi động đầu tiên của node. Ví dụ dưới đây dùng chế độ `--offline` của [rabbitmq-plugins](../01-cli/01-00-cli.md):

```bash
rabbitmq-plugins --offline enable <plugin name>
```

Một ví dụ cụ thể hơn:

```bash
rabbitmq-plugins --offline enable rabbitmq_peer_discovery_k8s
```

Node có các thiết lập cấu hình thuộc về một plugin peer discovery chưa được bật sẽ không khởi động được và báo các thiết lập đó là không xác định.

<a id="peer-discovery-configuring-mechanism"></a>
### Chỉ định cơ chế peer discovery (Specifying the Peer Discovery Mechanism)

Cơ chế discovery được dùng chỉ định trong [file cấu hình](../02-configuration/02-00-configure.md), cùng với các thiết lập riêng của từng cơ chế, ví dụ hostname của dịch vụ discovery, thông tin đăng nhập, v.v. `cluster_formation.peer_discovery_backend` là khóa điều khiển module (bản triển khai) discovery nào được dùng:

```ini
cluster_formation.peer_discovery_backend = classic_config

# The backend can also be specified using its module name. Note that
# module names do not necessarily match plugin names exactly.
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_classic_config
```

Module phải triển khai behaviour [rabbit_peer_discovery_backend](https://github.com/rabbitmq/rabbitmq-common/blob/master/src/rabbit_peer_discovery_backend.erl). Vì vậy plugin có thể đưa vào cơ chế discovery của riêng mình.

<a id="peer-discovery-how-does-it-work"></a>
### Peer discovery hoạt động thế nào (How Peer Discovery Works)

Khi node khởi động và phát hiện nó chưa có cơ sở dữ liệu được khởi tạo trước đó, nó kiểm tra xem có cơ chế peer discovery nào được cấu hình không. Nếu có, nó thực hiện discovery và thử liên lạc lần lượt với từng node tìm được. Cuối cùng, nó thử gia nhập cluster của node đầu tiên tới được.

Tùy backend (cơ chế) được dùng, quá trình peer discovery có thể bao gồm việc liên lạc với dịch vụ bên ngoài, ví dụ một endpoint API của AWS, một node Consul, hoặc thực hiện truy vấn DNS. Một số backend yêu cầu node đăng ký (báo cho backend rằng node đang hoạt động và nên được tính là thành viên cluster): ví dụ Consul và etcd đều hỗ trợ đăng ký. Với các backend khác, danh sách node được cấu hình trước (vd. file cấu hình). Các backend đó được coi là không hỗ trợ đăng ký node.

Trong một số trường hợp, việc đăng ký node là ngầm hoặc do dịch vụ bên ngoài quản lý. AWS autoscaling group là ví dụ điển hình: AWS theo dõi thành viên của group, nên node không phải (hoặc không thể) đăng ký tường minh. Tuy nhiên, danh sách thành viên cluster không được định nghĩa trước. Các backend như vậy thường có một bước đăng ký không làm gì và áp dụng một trong các [cơ chế giảm race condition](#initial-formation-race-condition) mô tả bên dưới.

Nếu backend được cấu hình hỗ trợ đăng ký, node sẽ hủy đăng ký khi được yêu cầu dừng.

Có thể tắt hẳn việc đăng ký bằng tùy chọn cấu hình `cluster_formation.registration.enabled`:

```ini
cluster_formation.registration.enabled = false
```

Khi cấu hình như vậy, phải đăng ký node thủ công hoặc bằng cơ chế khác, vd. bởi một bộ điều phối container như [Nomad](https://developer.hashicorp.com/nomad/integrations/hashicorp/rabbitmq).

Nếu peer discovery không được cấu hình, hoặc [thất bại nhiều lần](#discovery-retries), hoặc không tới được node nào, thì node chưa từng là thành viên cluster sẽ khởi tạo từ đầu và tiếp tục như một node độc lập. Tiến trình và kết quả peer discovery được node [ghi log](../02-configuration/02-02-logging.md).

Nếu node từng là thành viên cluster, nó sẽ thử liên lạc và gia nhập lại node "thấy lần cuối" trong một khoảng thời gian. Khi đó không thực hiện peer discovery. Điều này đúng với mọi backend.

<a id="formation-and-availability"></a>
## Hình thành cluster và tính sẵn sàng của tính năng (Cluster Formation and Feature Availability)

Theo quy tắc chung, client **phải coi là hoàn toàn sẵn sàng** một cluster mới hình thành một phần, tức mới chỉ có một tập con node gia nhập.

Từng node nhận [connection của client](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md) trước khi cluster hình thành. Khi đó, client nên chuẩn bị cho việc một số tính năng chưa sẵn sàng. Ví dụ, [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) sẽ không sẵn sàng trừ khi số node của cluster bằng hoặc vượt quorum của số replica được cấu hình.

Các tính năng nằm sau [feature flag](https://www.rabbitmq.com/docs/feature-flags) cũng có thể chưa sẵn sàng cho tới khi cluster hình thành xong.

<a id="rejoining"></a>
## Node gia nhập lại cluster hiện có (Nodes Rejoining Their Existing Cluster)

Node mới gia nhập cluster chỉ là một trường hợp có thể xảy ra. Một tình huống phổ biến khác là một thành viên cluster hiện có tạm thời rời đi rồi gia nhập lại. Dù hệ thống con peer discovery không ảnh hưởng tới hành vi mô tả ở phần này, điều quan trọng là phải hiểu node hành xử thế nào khi gia nhập lại cluster sau khi khởi động lại hoặc gặp sự cố.

Các thành viên cluster hiện có **không thực hiện peer discovery**. Thay vào đó chúng thử liên lạc với các node đã biết trước đây.

Nếu node từng là thành viên cluster, khi khởi động nó sẽ thử liên lạc với node "thấy lần cuối" trong một khoảng thời gian. Nếu node đó chưa khởi động (vd. khi đang khởi động lại hoặc nâng cấp toàn cluster) hoặc không tới được, node sẽ thử lại một số lần.

Giá trị mặc định tương ứng là `10` lần thử lại và `30` giây mỗi lần, tức tổng cộng 5 phút. Trong môi trường mà node có thể mất nhiều thời gian và/hoặc thời gian không đều để khởi động, nên tăng số lần thử lại.

Nếu node bị reset sau khi mất liên lạc với cluster, nó sẽ hành xử [như một node trống](#peer-discovery-how-does-it-work). Lưu ý các thành viên khác có thể vẫn coi nó là thành viên cluster, khi đó hai bên không thống nhất và node sẽ không gia nhập được. Các node bị reset như vậy cũng phải được gỡ khỏi cluster bằng [`rabbitmqctl forget_cluster_node`](../01-cli/01-00-cli.md) chạy với một thành viên cluster hiện có.

Nếu node đã được người vận hành gỡ tường minh khỏi cluster rồi bị reset, nó sẽ gia nhập được cluster như một thành viên mới. Khi đó nó hành xử đúng [như một node trống](#peer-discovery-how-does-it-work).

Node gia nhập lại sau khi đổi tên node hoặc hostname có thể khởi động như [một node trống](#peer-discovery-how-does-it-work) nếu đường dẫn thư mục dữ liệu của nó thay đổi theo. Các node như vậy sẽ không gia nhập lại cluster được. Trong khi node offline, các node khác có thể bị reset hoặc khởi động với thư mục dữ liệu trống. Khi đó node đang phục hồi cũng không gia nhập lại được với node khác vì danh tính cluster trong kho dữ liệu nội bộ không còn khớp.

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

<a id="configuring"></a>
## Cách cấu hình peer discovery (How to Configure Peer Discovery)

Plugin peer discovery được cấu hình giống server lõi và các plugin khác: bằng [file cấu hình](../02-configuration/02-00-configure.md).

`cluster_formation.peer_discovery_backend` là khóa [điều khiển backend peer discovery nào được dùng](#peer-discovery-configuring-mechanism). Mỗi backend cũng có một số thiết lập cấu hình riêng. Phần còn lại của hướng dẫn trình bày các thiết lập riêng của từng cơ chế và đưa ví dụ cho mỗi cơ chế.

<a id="peer-discovery-classic-config"></a>
## Backend peer discovery bằng file cấu hình (Config File Peer Discovery Backend)

### Tổng quan về peer discovery bằng file cấu hình (Config File Peer Discovery Overview)

Cách cơ bản nhất để node tìm các node khác của cluster là đọc danh sách node từ file cấu hình. Tập thành viên cluster được giả định là biết trước lúc triển khai.

### Cấu hình (Configuration)

Các node được liệt kê bằng thiết lập cấu hình `cluster_formation.classic_config.nodes`:

```ini
cluster_formation.peer_discovery_backend = classic_config

# the backend can also be specified using its module name
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_classic_config

cluster_formation.classic_config.nodes.1 = rabbit@hostname1.eng.example.local
cluster_formation.classic_config.nodes.2 = rabbit@hostname2.eng.example.local
```

<a id="peer-discovery-dns"></a>
## Backend peer discovery bằng DNS (DNS Peer Discovery Backend)

> **Quan trọng (important)**
>
> Cơ chế peer discovery này nhạy với cấu hình hệ điều hành và RabbitMQ [ảnh hưởng tới việc phân giải hostname](../06-networking/06-01-networking.md#dns).
>
> Ví dụ, một công cụ triển khai sửa [file hosts cục bộ](https://en.wikipedia.org/wiki/Hosts_(file)) có thể ảnh hưởng (làm hỏng) cơ chế peer discovery này.

### Tổng quan về peer discovery bằng DNS (DNS Peer Discovery Overview)

Một cơ chế peer discovery tích hợp sẵn khác từ RabbitMQ 3.7.0 dựa trên DNS. Nó dựa vào một hostname cấu hình sẵn ("seed hostname") có các bản ghi DNS A (hoặc AAAA) và tra cứu DNS ngược để thực hiện peer discovery. Cụ thể, cơ chế này thực hiện các bước sau:

1. Truy vấn các bản ghi DNS A của seed hostname.
2. Với địa chỉ IP của mỗi bản ghi DNS trả về, thực hiện tra cứu DNS ngược.
3. Gắn tiền tố của node hiện tại (vd. `rabbit` trong `rabbit@hostname1.example.local`) vào mỗi hostname và trả về kết quả.

Ví dụ, xét seed hostname là `discovery.eng.example.local`. Nó có 2 bản ghi DNS A trả về hai địa chỉ IP: `192.168.100.1` và `192.168.100.2`. Tra cứu DNS ngược các địa chỉ IP đó trả về tương ứng `node1.eng.example.local` và `node2.eng.example.local`. Tên của node hiện tại không được đặt và mặc định là `rabbit@$(hostname)`. Danh sách cuối cùng các node tìm được sẽ có hai node: `rabbit@node1.eng.example.local` và `rabbit@node2.eng.example.local`.

### Cấu hình (Configuration)

Seed hostname được đặt bằng thiết lập cấu hình `cluster_formation.dns.hostname`:

```ini
cluster_formation.peer_discovery_backend = dns

# the backend can also be specified using its module name
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_dns

cluster_formation.dns.hostname = discovery.eng.example.local
```

### Peer discovery bằng DNS và race condition khi hình thành cluster song song (DNS Peer Discovery and the Parallel Cluster Formation Race Condition)

Backend peer discovery bằng DNS không dùng khóa để ngăn [race condition vốn có](#initial-formation-race-condition) khi hình thành cluster lần đầu song song, và cần công cụ triển khai chèn một độ trễ khởi động ngẫu nhiên.

Giá trị ngẫu nhiên trong khoảng 1 đến 20 giây được khuyến nghị cho phần lớn môi trường. Trong môi trường mà node được đăng ký động với hệ thống DNS và việc đó có thể mất thời gian, hãy dùng khoảng rộng hơn, như 1 đến 60 giây.

### File hosts bị sửa trong môi trường container (Host File Modifications in Containerized Environments)

> **Cảnh báo (warning)**
>
> Trong một số môi trường container, [file hosts cục bộ](https://en.wikipedia.org/wiki/Hosts_(file)) bị sửa lúc container khởi động. Điều này có thể ảnh hưởng tới việc phân giải hostname trên host và khiến cơ chế peer discovery này không làm được việc của nó.

Trong một số môi trường container, [file hosts cục bộ](https://en.wikipedia.org/wiki/Hosts_(file)) bị sửa lúc container khởi động, ví dụ có thể có một hostname cục bộ theo cấu hình hoặc theo quy ước được thêm vào.

Điều này có thể ảnh hưởng tới việc phân giải hostname trên host và khiến cơ chế peer discovery này không làm được việc của nó.

Podman là một ví dụ đã biết về công cụ có thể sửa file hosts như vậy. Để tránh điều này, phải đặt [thiết lập `host_containers_internal_ip`](https://github.com/containers/common/blob/main/docs/containers.conf.5.md) của nó thành chuỗi trống.

Trong môi trường không thể chỉnh thiết lập ở mức container, có thể [cấu hình runtime bỏ qua file hosts cục bộ chuẩn](../06-networking/06-01-networking.md#the-inetrc-file) và chỉ dùng DNS hoặc một tập ánh xạ hostname sang địa chỉ IP cấu hình sẵn.

<a id="peer-discovery-aws"></a>
## Peer discovery trên AWS (EC2) (Peer Discovery on AWS (EC2))

### Tổng quan về peer discovery trên AWS (AWS Peer Discovery Overview)

Có một cơ chế discovery [dành riêng cho AWS (EC2)](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_aws) qua plugin.

Như mọi [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), phải bật nó trước khi dùng được. Với plugin peer discovery, điều này nghĩa là phải [bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#basics) hoặc [cấu hình sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) chúng trước lần khởi động đầu tiên của node:

```bash
rabbitmq-plugins --offline enable rabbitmq_peer_discovery_aws
```

Plugin cung cấp hai cách để node tìm các node khác:

 * Dùng tag của EC2 instance
 * Dùng thành viên của AWS autoscaling group

Cả hai phương pháp dựa vào API (endpoint) và tính năng riêng của AWS, nên không hoạt động được trong môi trường IaaS khác. Khi đã lấy được danh sách instance là thành viên cluster, tên node cuối cùng được tính bằng hostname hoặc địa chỉ IP của instance.

<a id="peer-discovery-aws-credentials"></a>
### Cấu hình và thông tin đăng nhập (Configuration and Credentials)

Trước khi node thực hiện được bất kỳ thao tác nào trên AWS, cần cấu hình cho nó một bộ thông tin đăng nhập tài khoản AWS. Có thể làm theo hai cách:

1. Qua [file cấu hình](../02-configuration/02-00-configure.md)
2. Dùng các biến môi trường `AWS_ACCESS_KEY_ID` và `AWS_SECRET_ACCESS_KEY`

[Dịch vụ EC2 Instance Metadata](http://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-metadata.html) của region cũng sẽ được tham khảo.

Đoạn ví dụ sau cấu hình RabbitMQ dùng backend peer discovery AWS và cung cấp thông tin về region AWS cùng một bộ thông tin đăng nhập:

```ini
cluster_formation.peer_discovery_backend = aws

# the backend can also be specified using its module name
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_aws

cluster_formation.aws.region = us-east-1
cluster_formation.aws.access_key_id = ANIDEXAMPLE
cluster_formation.aws.secret_key = WjalrxuTnFEMI/K7MDENG+bPxRfiCYEXAMPLEKEY
```

Nếu không cấu hình region, `us-east-1` được dùng mặc định. Có thể tùy chọn [mã hóa](../02-configuration/02-00-configure.md#configuration-encryption) các giá trị nhạy cảm trong file cấu hình.

Nếu có [IAM role gán cho các EC2 instance](http://docs.aws.amazon.com/AWSEC2/latest/UserGuide/iam-roles-for-amazon-ec2.html) chạy node RabbitMQ, phải dùng một policy để [cho phép các instance đó dùng EC2 Instance Metadata Service](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeInstances.html). Khi plugin được cấu hình dùng thành viên của Autoscaling group, policy phải [cấp quyền mô tả các thành viên autoscaling group](https://docs.aws.amazon.com/autoscaling/ec2/userguide/control-access-using-iam.html) (instance). Dưới đây là ví dụ policy cho cả hai trường hợp:

```json
{
"Version": "2012-10-17",
"Statement": [
              {
              "Effect": "Allow",
              "Action": [
                         "autoscaling:DescribeAutoScalingInstances",
                         "ec2:DescribeInstances"
                         ],
              "Resource": [
                           "*"
                           ]
              }
              ]
}
```

<a id="peer-discovery-aws-autoscaling-group-membership"></a>
### Dùng thành viên của autoscaling group (Using Autoscaling Group Membership)

Khi dùng peer discovery dựa trên autoscaling, các thành viên trong autoscaling group của EC2 instance chứa node hiện tại được liệt kê và dùng để tạo danh sách node tìm được.

Để dùng thành viên autoscaling group, đặt khóa `cluster_formation.aws.use_autoscaling_group` là `true`:

```ini
cluster_formation.peer_discovery_backend = aws

cluster_formation.aws.region = us-east-1
cluster_formation.aws.access_key_id = ANIDEXAMPLE
cluster_formation.aws.secret_key = WjalrxuTnFEMI/K7MDENG+bPxRfiCYEXAMPLEKEY

cluster_formation.aws.use_autoscaling_group = true
```

<a id="peer-discovery-aws-tags"></a>
### Dùng tag của EC2 instance (Using EC2 Instance Tags)

Khi dùng peer discovery dựa trên tag, plugin liệt kê các EC2 instance bằng EC2 API và lọc chúng theo các tag instance được cấu hình. Tập instance kết quả được dùng để tạo danh sách node tìm được.

Tag được cấu hình bằng khóa `cluster_formation.aws.instance_tags`. Ví dụ dưới đây dùng ba tag: `region`, `service` và `environment`.

```ini
cluster_formation.peer_discovery_backend = aws

cluster_formation.aws.region = us-east-1
cluster_formation.aws.access_key_id = ANIDEXAMPLE
cluster_formation.aws.secret_key = WjalrxuTnFEMI/K7MDENG+bPxRfiCYEXAMPLEKEY

cluster_formation.aws.instance_tags.region = us-east-1
cluster_formation.aws.instance_tags.service = rabbitmq
cluster_formation.aws.instance_tags.environment = staging
```

<a id="peer-discovery-aws-other-settings"></a>
### Dùng IP riêng của EC2 instance (Using Private EC2 Instance IPs)

Theo mặc định peer discovery dùng hostname DNS riêng để tính tên node. Lựa chọn này thuận tiện nhất và **rất được khuyến nghị**.

Tuy nhiên, có thể chọn dùng IP riêng thay thế bằng cách đặt khóa `cluster_formation.aws.use_private_ip` là `true`. Để thiết lập này hoạt động, [phải đặt `RABBITMQ_NODENAME`](../02-configuration/02-00-configure.md#customise-environment) theo địa chỉ IP riêng lúc triển khai node.

Cũng phải đặt `RABBITMQ_USE_LONGNAME` là `true`, nếu không địa chỉ IP sẽ không được coi là phần hợp lệ của tên node.

```ini
cluster_formation.peer_discovery_backend = aws

cluster_formation.aws.region = us-east-1
cluster_formation.aws.access_key_id = ANIDEXAMPLE
cluster_formation.aws.secret_key = WjalrxuTnFEMI/K7MDENG+bPxRfiCYEXAMPLEKEY

cluster_formation.aws.use_autoscaling_group = true
cluster_formation.aws.use_private_ip = true
```

<a id="peer-discovery-k8s"></a>
## Peer discovery trên Kubernetes (Peer Discovery on Kubernetes)

> **Mẹo (tip)**
>
> Trong phần lớn trường hợp, bạn không cần bận tâm tới peer discovery khi triển khai lên Kubernetes.
>
> [Cluster Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) (cách khuyến nghị để triển khai lên Kubernetes) cũng như các Helm chart phổ biến cấu hình sẵn peer discovery cho bạn.

### Tổng quan về peer discovery trên Kubernetes (Kubernetes Peer Discovery Overview)

Có một cơ chế discovery dựa trên [Kubernetes](https://kubernetes.io/) qua [một plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_k8s).

Vì peer discovery diễn ra từ sớm khi node khởi động, bạn nên thêm `rabbitmq_peer_discovery_k8s` vào [file `enabled_plugins`](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file). Khi triển khai trên Kubernetes, đó thường là một `ConfigMap`.

Từ RabbitMQ 4.1, plugin này chỉ cho phép node có chỉ số thứ tự thấp nhất (gần như luôn là pod có hậu tố `-0`) hình thành cluster mới. Node này được gọi là seed node.

Mọi node khác sẽ gia nhập seed node, hoặc nếu không gia nhập được thì sẽ thử mãi.

Trong tình huống phổ biến nhất, điều này nghĩa là:
* pod có hậu tố `-0` khởi động ngay, thực chất hình thành một cluster mới một node
* mọi pod khác gia nhập pod có hậu tố `-0` và đồng bộ metadata của cluster với nó

### Cấu hình (Configuration)

**Trong phần lớn trường hợp, không cần cấu hình gì ngoài việc bật plugin này.**

Nếu bạn dùng [giá trị thứ tự bắt đầu khác trong StatefulSet](https://kubernetes.io/docs/concepts/workloads/controllers/statefulset/#ordinal-index), phải cấu hình plugin này dùng nó:

```
cluster_formation.k8s.ordinal_start = N
```

trong đó `N` khớp với giá trị `.spec.ordinals.start` của StatefulSet.

Nếu plugin không hoạt động vì bất kỳ lý do gì (cấu hình Kubernetes rất khác thường hoặc vấn đề phân giải hostname) và bạn phải buộc RabbitMQ dùng seed node khác với node nó tự chọn, có thể làm như sau:

```
cluster_formation.k8s.seed_node = rabbit@seed-node-hostname
```

Nếu cấu hình `cluster_formation.k8s.seed_node`, plugin này sẽ dùng đúng giá trị đó làm seed node. Nếu bạn làm vậy, hãy mở một GitHub issue và giải thích vì sao plugin không hoạt động với bạn, để chúng tôi cải thiện.

<a id="peer-discovery-consul"></a>
## Peer discovery bằng Consul (Peer Discovery Using Consul)

### Tổng quan về peer discovery bằng Consul (Consul Peer Discovery Overview)

Có một cơ chế discovery dựa trên [Consul](https://www.consul.io) qua [một plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_consul).

Như mọi [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), phải bật nó trước khi dùng được. Với plugin peer discovery, điều này nghĩa là phải [bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#basics) hoặc [cấu hình sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) chúng trước lần khởi động đầu tiên của node:

```bash
rabbitmq-plugins --offline enable rabbitmq_peer_discovery_consul
```

Plugin hỗ trợ Consul từ 0.8.0 trở lên.

Node đăng ký với Consul khi khởi động và hủy đăng ký khi rời đi. Trước khi đăng ký, node thử lấy một khóa trong Consul để giảm xác suất xảy ra [race condition khi hình thành cluster lần đầu](#initial-formation-race-condition). Khi node đăng ký với Consul, nó thiết lập một [health check](https://www.consul.io/docs/agent/checks.html) định kỳ cho chính nó (nói thêm bên dưới).

### Cấu hình (Configuration)

Để dùng Consul cho peer discovery, đặt `cluster_formation.peer_discovery_backend` là `consul` hoặc tên module của nó, `rabbit_peer_discovery_consul` (lưu ý: tên module hơi khác tên plugin):

```ini
cluster_formation.peer_discovery_backend = consul

# the backend can also be specified using its module name
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_consul

# Consul host (hostname or IP address). Default value is localhost
cluster_formation.consul.host = consul.eng.example.local
```

#### Endpoint của Consul (Consul Endpoint)

Có thể cấu hình cổng và URI scheme của Consul:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# 8500 is used by default
cluster_formation.consul.port = 8500
# http is used by default
cluster_formation.consul.scheme = http
```

#### Token ACL của Consul (Consul ACL Token)

Để cấu hình token [Consul ACL](https://www.consul.io/docs/guides/acl.html), dùng `cluster_formation.consul.acl_token`:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
cluster_formation.consul.acl_token = acl-token-value
```

Tên dịch vụ (như đăng ký trong Consul) mặc định là "rabbitmq" nhưng có thể ghi đè:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# rabbitmq is used by default
cluster_formation.consul.svc = rabbitmq
```

#### Địa chỉ dịch vụ (Service Address)

Hostname (địa chỉ) dịch vụ đăng ký trong Consul sẽ được các node khác lấy về, nên phải phân giải được trên mọi node. Hostname có thể do plugin tính hoặc do người dùng chỉ định. Khi tính tự động, có thể dùng một số thuộc tính của node và hệ điều hành:

 * Hostname (như `gethostname(2)` trả về)
 * Tên node (không có tiền tố `rabbit@`)
 * Địa chỉ IP của một NIC (network controller interface)

Khi `cluster_formation.consul.svc_addr_auto` là `false`, tên dịch vụ được lấy nguyên từ `cluster_formation.consul.svc_addr`. Khi là `true`, các tùy chọn khác giải thích bên dưới được áp dụng.

> **Quan trọng (important)**
>
> Đặt `cluster_formation.consul.use_longname` là `true` cấu hình plugin peer discovery Consul dùng tên node dài. Tuy nhiên, nó không khiến các node RabbitMQ dùng chúng.
>
> Để các node dùng tên dài, hãy bảo đảm [`RABBITMQ_USE_LONGNAME`](../02-configuration/02-00-configure.md#supported-environment-variables) được đặt là `true` cho mọi node của cluster, gồm cả các node có thể gia nhập sau này.
>
> Xem [Tên node](./07-01-clustering.md#node-names) trong hướng dẫn Clustering để biết thêm.

Trong ví dụ sau, địa chỉ dịch vụ báo cho Consul được ghi cứng là `hostname1.rmq.eng.example.local` thay vì tính tự động từ môi trường:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

cluster_formation.consul.svc = rabbitmq
# do not compute service address, it will be specified below
cluster_formation.consul.svc_addr_auto = false
# service address, will be communicated to other nodes
cluster_formation.consul.svc_addr = hostname1.rmq.eng.example.local
# use long RabbitMQ node names?
cluster_formation.consul.use_longname = true
```

Trong ví dụ này, địa chỉ dịch vụ báo cho Consul được phân tích từ tên node (bỏ tiền tố `rabbit@`):

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

cluster_formation.consul.svc = rabbitmq
# do compute service address
cluster_formation.consul.svc_addr_auto = true
# compute service address using node name
cluster_formation.consul.svc_addr_use_nodename = true
# use long RabbitMQ node names?
cluster_formation.consul.use_longname = true
```

`cluster_formation.consul.svc_addr_use_nodename` là trường boolean bảo backend peer discovery Consul tính địa chỉ dịch vụ bằng tên node RabbitMQ.

Trong ví dụ tiếp theo, địa chỉ dịch vụ được tính bằng hostname do hệ điều hành báo thay vì tên node:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

cluster_formation.consul.svc = rabbitmq
# do compute service address
cluster_formation.consul.svc_addr_auto = true
# compute service address using host name and not node name
cluster_formation.consul.svc_addr_use_nodename = false
# use long RabbitMQ node names?
cluster_formation.consul.use_longname = true
```

Trong ví dụ dưới đây, địa chỉ dịch vụ được tính bằng cách lấy địa chỉ IP của NIC được cung cấp, `en0`:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

cluster_formation.consul.svc = rabbitmq
# do compute service address
cluster_formation.consul.svc_addr_auto = true
# compute service address using the IP address of a NIC, en0
cluster_formation.consul.svc_addr_nic = en0
cluster_formation.consul.svc_addr_use_nodename = false
# use long RabbitMQ node names?
cluster_formation.consul.use_longname = true
```

#### Cổng dịch vụ (Service Port)

Có thể ghi đè cổng dịch vụ đăng ký trong Consul. Chỉ cần làm vậy nếu RabbitMQ dùng [cổng không chuẩn](../06-networking/06-01-networking.md) cho connection của client (về mặt kỹ thuật là AMQP 0-9-1 và AMQP 1.0), vì giá trị mặc định là 5672.

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# 5672 is used by default
cluster_formation.consul.svc_port = 6674
```

#### Tag và metadata của dịch vụ (Service Tags and Metadata)

Có thể cung cấp [tag dịch vụ Consul](https://www.consul.io/docs/agent/services):

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# Define tags for the RabbitMQ service: "qa" and "3.8"
cluster_formation.consul.svc_tags.1 = qa
cluster_formation.consul.svc_tags.2 = 3.8
```

Có thể cấu hình [metadata dịch vụ Consul](https://www.consul.io/docs/agent/services), là một map từ khóa chuỗi sang giá trị chuỗi với một số hạn chế (xem tài liệu Consul để biết thêm):

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

# Define metadata for the RabbitMQ service. Both keys and values have a
# maximum length limit enforced by Consul. This can be used to provide additional
# context about the service (RabbitMQ cluster) for operators or other tools.
cluster_formation.consul.svc_meta.owner = team-xyz
cluster_formation.consul.svc_meta.service = service-one
cluster_formation.consul.svc_meta.stats_url = https://service-one.eng.megacorp.local/stats/
```

#### Health check của dịch vụ (Service Health Checks)

Khi node đăng ký với Consul, nó thiết lập một [health check](https://www.consul.io/docs/agent/checks.html) định kỳ cho chính nó. Các node online định kỳ gửi cập nhật health check tới Consul để báo dịch vụ còn sẵn sàng. Có thể cấu hình khoảng thời gian này:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# health check interval (node TTL) in seconds
# default: 30
cluster_formation.consul.svc_ttl = 40
```

Node không đạt [health check](https://www.consul.io/docs/agent/checks.html) bị Consul coi là ở trạng thái cảnh báo. Consul có thể tự động hủy đăng ký các node như vậy sau một khoảng thời gian (lưu ý: đây là giá trị khoảng thời gian riêng, khác với TTL ở trên). Khoảng thời gian này không được nhỏ hơn 60 giây.

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# health check interval (node TTL) in seconds
cluster_formation.consul.svc_ttl = 30
# how soon should nodes that fail their health checks be unregistered by Consul?
# this value is in seconds and must not be lower than 60 (a Consul requirement)
cluster_formation.consul.deregister_after = 90
```

Xem phần [tự động dọn node](#node-health-checks-and-cleanup) bên dưới.

Theo mặc định, các node ở trạng thái cảnh báo bị loại khỏi kết quả peer discovery. Có thể chọn đưa chúng vào bằng cách đặt `cluster_formation.consul.include_nodes_with_warnings` là `true`:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# health check interval (node TTL) in seconds
cluster_formation.consul.svc_ttl = 30
# include node in the warning state into discovery result set
cluster_formation.consul.include_nodes_with_warnings = true
```

#### Tắt việc đăng ký (Opting Out of Registration)

Nếu backend được cấu hình hỗ trợ đăng ký, node sẽ hủy đăng ký khi được yêu cầu dừng.

Có thể tắt hẳn việc đăng ký bằng tùy chọn cấu hình `cluster_formation.registration.enabled`:

```ini
cluster_formation.registration.enabled = false
```

Khi cấu hình như vậy, phải đăng ký node thủ công hoặc bằng cơ chế khác, vd. bởi một bộ điều phối container như [Nomad](https://developer.hashicorp.com/nomad/integrations/hashicorp/rabbitmq).

#### Hậu tố tên node (Node Name Suffixes)

Nếu tên node được tính tự động và dùng tên node dài, có thể thêm hậu tố vào tên node lấy từ Consul. Định dạng là `.node.{domain_suffix}`. Điều này hữu ích trong môi trường có quy ước DNS, vd. khi mọi node dịch vụ được tổ chức trong một subdomain riêng. Đây là một ví dụ:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local

cluster_formation.consul.svc = rabbitmq
# do compute service address
cluster_formation.consul.svc_addr_auto = true
# compute service address using node name
cluster_formation.consul.svc_addr_use_nodename = true
# use long RabbitMQ node names?
cluster_formation.consul.use_longname = true
# append a suffix (node.rabbitmq.example.local) to node names retrieved from Consul
cluster_formation.consul.domain_suffix = example.local
```

Với thiết lập này, tên node sẽ được tính thành `rabbit@192.168.100.1.node.example.local` thay vì `rabbit@192.168.100.1`.

#### Lấy khóa phân tán (Distributed Lock Acquisition)

Khi node thử lấy khóa lúc khởi động mà khóa đã bị chiếm, nó chờ khóa được giải phóng trong một khoảng thời gian giới hạn. Giá trị mặc định là 300 giây nhưng có thể cấu hình:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
# lock acquisition timeout in seconds
# default: 300
# cluster_formation.consul.lock_wait_time is an alias
cluster_formation.consul.lock_timeout = 60
```

Tiền tố khóa mặc định là `rabbitmq`. Cũng có thể ghi đè:

```ini
cluster_formation.peer_discovery_backend = consul

cluster_formation.consul.host = consul.eng.example.local
cluster_formation.consul.lock_timeout = 60
# should the Consul key used for locking be prefixed with something
# other than "rabbitmq"?
cluster_formation.consul.lock_prefix = environments-qa
```

<a id="peer-discovery-etcd"></a>
## Peer discovery bằng etcd (Peer Discovery Using Etcd)

### Tổng quan về peer discovery bằng etcd (Etcd Peer Discovery Overview)

Có một cơ chế discovery dựa trên [etcd](https://etcd.io/) qua [một plugin](https://github.com/rabbitmq/rabbitmq-server/tree/main/deps/rabbitmq_peer_discovery_etcd).

Từ RabbitMQ `3.8.4`, plugin dùng client etcd dựa trên gRPC với API v3 và **cần etcd 3.4 trở lên**.

Như mọi [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), phải bật nó trước khi dùng được. Với plugin peer discovery, điều này nghĩa là phải [bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#basics) hoặc [cấu hình sẵn](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#enabled-plugins-file) chúng trước lần khởi động đầu tiên của node:

```bash
rabbitmq-plugins --offline enable rabbitmq_peer_discovery_etcd
```

Node đăng ký với etcd khi khởi động bằng cách tạo một khóa trong thư mục đặt tên theo quy ước. Các khóa có thời hạn ngắn (chẳng hạn một phút). Khóa bị xóa khi node dừng bình thường.

Trước khi đăng ký, node thử lấy một khóa (lock) trong etcd để giảm xác suất xảy ra [race condition khi hình thành cluster lần đầu](#initial-formation-race-condition).

Khóa của mỗi node có một [lease](https://etcd.io/docs/v3.4.0/dev-guide/interacting_v3/#grant-leases) đi kèm với TTL cấu hình được. Node giữ cho lease của khóa luôn còn hiệu lực. Nếu node mất kết nối và không cập nhật được lease, etcd sẽ dọn khóa của nó sau khi TTL hết hạn. Các node mới gia nhập sẽ không tìm thấy các node như vậy. Nếu được cấu hình, có thể gỡ bắt buộc các node như vậy khỏi cluster.

### Cấu hình (Configuration)

#### Endpoint và xác thực của etcd (etcd Endpoints and Authentication)

Để dùng etcd cho peer discovery, đặt `cluster_formation.peer_discovery_backend` là `etcd` hoặc tên module của nó, `rabbit_peer_discovery_etcd` (lưu ý: tên module hơi khác tên plugin).

Plugin cần một endpoint etcd được cấu hình để kết nối tới:

```ini
cluster_formation.peer_discovery_backend = etcd

# the backend can also be specified using its module name
# cluster_formation.peer_discovery_backend = rabbit_peer_discovery_etcd

# etcd endpoints. This property is required or peer discovery won't be performed.
cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
```

Có thể cấu hình nhiều endpoint etcd. Endpoint đầu tiên được chọn ngẫu nhiên mà plugin kết nối thành công sẽ được dùng.

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479
cluster_formation.etcd.endpoints.3 = three.etcd.eng.example.local:2579
```

Nếu [etcd có bật xác thực](https://etcd.io/docs/v3.4.0/op-guide/authentication/), có thể cấu hình plugin dùng một cặp thông tin đăng nhập:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479
cluster_formation.etcd.endpoints.3 = three.etcd.eng.example.local:2579

cluster_formation.etcd.username = rabbitmq
cluster_formation.etcd.password = s3kR37
```

Có thể dùng file [advanced.config](../02-configuration/02-00-configure.md#advanced-config-file) để [mã hóa giá trị mật khẩu](../02-configuration/02-00-configure.md#configuration-encryption) ghi trong cấu hình. Khi đó phải chuyển mọi thiết lập của plugin sang advanced config:

```erlang
%% advanced.config file
[
 {rabbit,
     [{cluster_formation,
          [{peer_discovery_etcd, [
                {endpoints, [
                  "one.etcd.eng.example.local:2379",
                  "two.etcd.eng.example.local:2479",
                  "three.etcd.eng.example.local:2579"
                ]},

                {etcd_prefix,   "rabbitmq"},
                {cluster_name,  "default"},

                {etcd_username, "etcd user"},
                {etcd_password, {encrypted, <<"cPAymwqmMnbPXXRVqVzpxJdrS8mHEKuo2V+3vt1u/fymexD9oztQ2G/oJ4PAaSb2c5N/hRJ2aqP/X0VAfx8xOQ==">>}
                }]
           }]
      }]
 },

  {config_entry_decoder, [
             {passphrase, <<"decryption key passphrase">>}
         ]}
].
```

#### Đặt tên khóa (Key Naming)

Thư mục và khóa mà cơ chế peer discovery dùng tuân theo một quy tắc đặt tên. Vì trong [API v3 của etcd, không gian khóa là phẳng](https://etcd.io/docs/v3.4.0/rfc/v3api/), một tiền tố cố định được dùng. Nó cho phép plugin thực hiện truy vấn dải khóa một cách dự đoán được bằng tiền tố đã biết:

```ini
# for node presence keys
/rabbitmq/discovery/{prefix}/clusters/{cluster name}/nodes/{node name}
```

```ini
# for registration lock keys
/rabbitmq/locks/{prefix}/clusters/{cluster name}/registration
```

Đây là ví dụ khóa mà node `rabbit@hostname1` sẽ dùng với tiền tố khóa và tên cluster mặc định:

```ini
/rabbitmq/discovery/rabbitmq/clusters/default/nodes/rabbit@hostname1
```

Tiền tố khóa mặc định đơn giản là "rabbitmq". Hiếm khi cần ghi đè nhưng có hỗ trợ:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479
cluster_formation.etcd.endpoints.3 = three.etcd.eng.example.local:2579

# rabbitmq is used by default
cluster_formation.etcd.key_prefix = rabbitmq_discovery
```

Nếu nhiều cluster RabbitMQ dùng chung một bản cài etcd, mỗi cluster phải dùng một tên duy nhất:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479
cluster_formation.etcd.endpoints.3 = three.etcd.eng.example.local:2579

# default name: "default"
cluster_formation.etcd.cluster_name = staging
```

#### Lease và TTL của khóa (Key Leases and TTL)

Khóa dùng để đăng ký node có một lease kèm TTL. Các node online định kỳ giữ cho lease còn hiệu lực (làm mới). Có thể cấu hình giá trị TTL:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479
cluster_formation.etcd.endpoints.3 = three.etcd.eng.example.local:2579

# node TTL in seconds
# default: 30
cluster_formation.etcd.node_ttl = 40
```

Lease của khóa được cập nhật định kỳ trong lúc node chạy và plugin vẫn được bật.

Có thể gỡ bắt buộc khỏi cluster các node không làm mới được khóa của mình. Điều này được trình bày ở phần sau của hướng dẫn này.

#### Khóa (lock) (Locks)

Khi node thử lấy khóa lúc khởi động mà khóa đã bị chiếm, nó chờ khóa được giải phóng trong một khoảng thời gian giới hạn. Giá trị mặc định là 300 giây nhưng có thể cấu hình:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479

# lock acquisition timeout in seconds
# default: 300
# cluster_formation.consul.lock_wait_time is an alias
cluster_formation.etcd.lock_timeout = 60
```

#### Xem các khóa (Inspecting Keys)

Để liệt kê mọi khóa mà cơ chế peer discovery dựa trên etcd dùng, dùng `etcdctl get` như sau:

```bash
etcdctl get --prefix=true "/rabbitmq"
```

#### TLS (TLS)

Có thể cấu hình plugin [dùng TLS](../06-networking/06-02-ssl.md) khi kết nối tới etcd. TLS được bật nếu có cấu hình bất kỳ tùy chọn TLS nào liệt kê bên dưới, nếu không connection sẽ dùng "TCP thường" không có TLS.

Plugin đóng vai trò client TLS. Phải cung cấp file [CA certificate tin cậy](../06-networking/06-02-ssl.md#peer-verification) cũng như một cặp chứng chỉ client và khóa riêng:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479

# trusted CA certificate file path
cluster_formation.etcd.ssl_options.cacertfile = /path/to/ca_certificate.pem
# client certificate (public key) file path
cluster_formation.etcd.ssl_options.certfile   = /path/to/client_certificate.pem
# client private key file path
cluster_formation.etcd.ssl_options.keyfile    = /path/to/client_key.pem

# use TLSv1.2 for connections
cluster_formation.etcd.ssl_options.versions.1 = tlsv1.2

# enables peer verification (the plugin will verify the certificate chain of the server)
cluster_formation.etcd.ssl_options.verify               = verify_peer
cluster_formation.etcd.ssl_options.fail_if_no_peer_cert = true
```

Cũng hỗ trợ thêm các [tùy chọn TLS](../06-networking/06-02-ssl.md) khác như cipher suite và tùy chọn renegotiation phiên ở phía client:

```ini
cluster_formation.peer_discovery_backend = etcd

cluster_formation.etcd.endpoints.1 = one.etcd.eng.example.local:2379
cluster_formation.etcd.endpoints.2 = two.etcd.eng.example.local:2479

# trusted CA certificate file path
cluster_formation.etcd.ssl_options.cacertfile = /path/to/ca_certificate.pem
# client certificate (public key) file path
cluster_formation.etcd.ssl_options.certfile   = /path/to/client_certificate.pem
# client private key file path
cluster_formation.etcd.ssl_options.keyfile    = /path/to/client_key.pem

# use TLSv1.2 for connections
cluster_formation.etcd.ssl_options.versions.1 = tlsv1.2

# enables peer verification (the plugin will verify the certificate chain of the server)
cluster_formation.etcd.ssl_options.verify               = verify_peer
cluster_formation.etcd.ssl_options.fail_if_no_peer_cert = true

# use secure session renegotiation
cluster_formation.etcd.ssl_options.secure_renegotiate   = true

# Explicitly list enabled cipher suites. This can break connectivity
# and is not necessary most of the time.
cluster_formation.etcd.ssl_options.ciphers.1  = ECDHE-ECDSA-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.2  = ECDHE-RSA-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.3  = ECDH-ECDSA-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.4  = ECDH-RSA-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.5  = DHE-RSA-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.6  = DHE-DSS-AES256-GCM-SHA384
cluster_formation.etcd.ssl_options.ciphers.7  = ECDHE-ECDSA-AES128-GCM-SHA256
cluster_formation.etcd.ssl_options.ciphers.8  = ECDHE-RSA-AES128-GCM-SHA256
cluster_formation.etcd.ssl_options.ciphers.9  = ECDH-ECDSA-AES128-GCM-SHA256
cluster_formation.etcd.ssl_options.ciphers.10 = ECDH-RSA-AES128-GCM-SHA256
cluster_formation.etcd.ssl_options.ciphers.11 = DHE-RSA-AES128-GCM-SHA256
cluster_formation.etcd.ssl_options.ciphers.12 = DHE-DSS-AES128-GCM-SHA256
```

<a id="initial-formation-race-condition"></a>
## Race condition khi hình thành cluster lần đầu (Race Conditions During Initial Cluster Formation)

Để hình thành cluster thành công, ban đầu chỉ một node được hình thành cluster, tức khởi động như node độc lập và khởi tạo cơ sở dữ liệu của nó. Nếu không, nhiều cluster sẽ được hình thành thay vì chỉ một, trái với mong đợi của người vận hành.

Xét một lần triển khai mà cả cluster được cấp phát cùng lúc và mọi node khởi động song song. Khi đó xảy ra một race condition tự nhiên giữa các node đang khởi động. Để ngăn nhiều node hình thành các cluster riêng, các backend peer discovery thử lấy một khóa khi hình thành cluster (seeding) hoặc gia nhập một node khác. Dùng khóa nào thì khác nhau giữa các backend:

 * Backend file cấu hình cổ điển, K8s và AWS dùng [thư viện khóa](https://erlang.org/doc/man/global.html#set_lock-3) tích hợp do runtime cung cấp
 * Backend peer discovery Consul đặt một khóa trong Consul
 * Backend peer discovery etcd đặt một khóa trong etcd

[Cơ chế peer discovery bằng DNS](#peer-discovery-dns) không dùng khóa và cần công cụ triển khai chèn một độ trễ khởi động ngẫu nhiên. Giá trị ngẫu nhiên trong khoảng 1 đến 20 giây được khuyến nghị cho phần lớn môi trường. Trong môi trường mà node được đăng ký động với hệ thống DNS và việc đó có thể mất thời gian, hãy dùng khoảng rộng hơn, như 1 đến 60 giây.

<a id="node-health-checks-and-cleanup"></a>
## Health check node và gỡ bắt buộc (Node Health Checks and Forced Removal)

Các node trong cluster hình thành bằng peer discovery có thể gặp sự cố, trở nên không sẵn sàng hoặc bị gỡ vĩnh viễn (ngừng sử dụng). Một số người vận hành có thể muốn các node như vậy tự động bị gỡ khỏi cluster sau một khoảng thời gian. Việc gỡ bắt buộc tự động như vậy cũng có thể gây tác dụng phụ không lường trước, nên RabbitMQ không áp đặt hành vi này. **Nên dùng nó hết sức cẩn thận** và chỉ khi đã hiểu và cân nhắc đầy đủ các tác dụng phụ.

Ví dụ, xét một cluster dùng backend AWS được cấu hình dùng thành viên autoscaling group. Nếu một EC2 instance trong group đó gặp sự cố và sau đó được tạo lại thành node mới, "kiếp trước" của nó sẽ được coi là một node riêng, giờ vĩnh viễn không sẵn sàng, trong cùng cluster.

Với các backend peer discovery có quản lý node động (trái với danh sách node cố định trong file cấu hình chẳng hạn), có thể ghi log hoặc gỡ bắt buộc các node không biết như vậy khỏi cluster.

Các backend đó là

 * [AWS (EC2)](#peer-discovery-aws)
 * [Kubernetes](#peer-discovery-k8s)
 * [Consul](#peer-discovery-consul)
 * [etcd](#peer-discovery-etcd)

Gỡ node bắt buộc có thể nguy hiểm và cần được cân nhắc kỹ. Ví dụ, một node tạm thời không sẵn sàng nhưng sẽ gia nhập lại (hoặc được tạo lại với lưu trữ bền vững gắn lại từ kiếp trước) có thể bị việc dọn tự động đuổi vĩnh viễn khỏi cluster, và do đó không gia nhập lại được.

Trước khi bật các khóa cấu hình trình bày bên dưới, hãy bảo đảm đã bật một plugin peer discovery tương thích. Nếu không, node sẽ báo các thiết lập là không xác định và không khởi động được.

Để ghi log cảnh báo cho các node không biết, đặt `cluster_formation.node_cleanup.only_log_warning` là `true`:

```ini
# Don't remove cluster members unknown to the peer discovery backend but log
# warnings.
#
# This setting can only be used if a compatible peer discovery plugin is enabled.
cluster_formation.node_cleanup.only_log_warning = true
```

Đây là hành vi mặc định.

Để xóa bắt buộc các node không biết khỏi cluster, đặt `cluster_formation.node_cleanup.only_log_warning` là `false`.

```ini
# Forcefully remove cluster members unknown to the peer discovery backend. Once removed,
# the nodes won't be able to rejoin. Use this mode with great care!
#
# This setting can only be used if a compatible peer discovery plugin is enabled.
cluster_formation.node_cleanup.only_log_warning = false
```

Lưu ý nên dùng tùy chọn này cẩn thận, đặc biệt với các backend discovery không phải AWS.

Các kiểm tra dọn dẹp được thực hiện định kỳ. Khoảng thời gian mặc định là 60 giây và có thể ghi đè:

```ini
# perform the check every 90 seconds
cluster_formation.node_cleanup.interval = 90
```

Một số backend (Consul, etcd) hỗ trợ health check hoặc TTL của node. Không nên nhầm các kiểm tra này với [health check giám sát](../../how-to-monitor-rabbitmq/monitoring.md#health-checks). Chúng cho phép dịch vụ peer discovery (như etcd hoặc Consul) theo dõi node nào vẫn còn (đã báo danh gần đây).

Với health check của dịch vụ discovery, node đặt TTL trên khóa của mình và/hoặc định kỳ báo cho dịch vụ discovery tương ứng rằng nó vẫn còn. Nếu sau một khoảng thời gian không có thông báo nào từ node, khóa của node cuối cùng sẽ hết hạn (với Consul, các node như vậy bị coi là ở trạng thái cảnh báo).

Với etcd, các node như vậy không còn xuất hiện trong kết quả discovery. Với Consul, có thể gỡ chúng (hủy đăng ký) hoặc báo trạng thái cảnh báo của chúng. Xem tài liệu của các backend đó để biết thêm.

Tự động dọn các node vắng mặt hợp lý nhất trong môi trường mà node gặp sự cố/ngừng dùng sẽ được thay bằng node hoàn toàn mới (gồm cả trường hợp không gắn lại lưu trữ bền vững).

Khi tắt việc tự động dọn node (chuyển sang chế độ cảnh báo), người vận hành phải gỡ tường minh các node vắng mặt khỏi cluster bằng [`rabbitmqctl forget_cluster_node`](../01-cli/01-00-cli.md).

### Tác dụng phụ tiêu cực của việc gỡ tự động (Negative Side Effects of Automatic Removal)

Việc gỡ node tự động có một số tác dụng phụ tiêu cực mà người vận hành nên biết. Một node tạm thời không tới được, ví dụ vì mất kết nối với phần còn lại của mạng hoặc VM của nó bị tạm ngưng, sẽ bị gỡ rồi quay lại. Node như vậy không [gia nhập lại cluster](#rejoining) được và sẽ ghi log một thông báo tương tự:

```
Node 'rabbit@node1.local' thinks it's clustered with node 'rabbit@node2.local', but 'rabbit@node2.local' disagrees
```

Ngoài ra, các node như vậy có thể bắt đầu không đạt [health check giám sát](../../how-to-monitor-rabbitmq/monitoring.md#health-checks), vì chúng ở trạng thái "bị phân mảnh" vĩnh viễn. Dù các node như vậy có thể đã được thay bằng node mới và cluster hoạt động như mong đợi, các node bị gỡ tự động và thay thế này có thể tạo cảnh báo giám sát sai.

Danh sách tác dụng phụ không chỉ giới hạn ở hai tình huống đó, nhưng chúng đều có cùng nguyên nhân gốc: node bị gỡ tự động có thể quay lại mà không nhận ra mình đã bị đuổi khỏi cluster. Hệ thống giám sát và người vận hành cũng không biết ngay về sự kiện đó.

<a id="discovery-retries"></a>
## Peer discovery thất bại và thử lại (Peer Discovery Failures and Retries)

Ở các bản phát hành mới nhất, nếu một lần peer discovery thất bại, nó sẽ được thử lại tới một số lần nhất định với độ trễ giữa mỗi lần. Điều này tương tự việc thử lại đồng bộ mà node thực hiện [khi online trở lại sau khi khởi động lại](./07-01-clustering.md#restarting).

Ví dụ, với [cơ chế peer discovery Kubernetes](#peer-discovery-k8s), điều này nghĩa là các request Kubernetes API liệt kê pod sẽ được thử lại nếu thất bại. Với cơ chế AWS, các request EC2 API được thử lại, v.v.

Việc thử lại như vậy hoàn toàn không xử lý được mọi tình huống sự cố có thể, nhưng chúng cải thiện khả năng chịu lỗi của peer discovery, và do đó của việc triển khai cluster và node trên thực tế. Tuy nhiên, nếu các node [không xác thực được](./07-01-clustering.md#erlang-cookie) với nhau, việc thử lại chỉ đơn thuần trì hoãn việc hình thành cluster thất bại không tránh khỏi.

Node không thực hiện được peer discovery sẽ [ghi log](../02-configuration/02-02-logging.md) số lần thử phục hồi còn lại:

```
2020-06-27 06:35:36.426 [error] <0.277.0> Trying to join discovered peers failed. Will retry after a delay of 500 ms, 4 retries left...
2020-06-27 06:35:36.928 [warning] <0.277.0> Could not auto-cluster with node rabbit@hostname2: {badrpc,nodedown}
2020-06-27 06:35:36.930 [warning] <0.277.0> Could not auto-cluster with node rabbit@hostname3: {badrpc,nodedown}
2020-06-27 06:35:36.930 [error] <0.277.0> Trying to join discovered peers failed. Will retry after a delay of 500 ms, 3 retries left...
2020-06-27 06:35:37.432 [warning] <0.277.0> Could not auto-cluster with node rabbit@hostname2: {badrpc,nodedown}
2020-06-27 06:35:37.434 [warning] <0.277.0> Could not auto-cluster with node rabbit@hostname3: {badrpc,nodedown}
```

Nếu node không thực hiện được peer discovery và hết mọi lần thử, rất nên [bật debug logging](../02-configuration/02-02-logging.md#debug-logging) để [xử lý sự cố](#troubleshooting).

Có thể cấu hình số lần thử lại và độ trễ:

```ini
# These are the default values

# Retry peer discovery operations up to ten times
cluster_formation.discovery_retry_limit = 10

# 500 milliseconds
cluster_formation.discovery_retry_interval = 500
```

Giá trị mặc định đủ cho năm giây không sẵn sàng của các dịch vụ, endpoint API hoặc node liên quan tới peer discovery. Các giá trị này đủ để xử lý sự cố lẻ tẻ. Cần tăng chúng trong môi trường mà các dịch vụ phụ thuộc (DNS, etcd, Consul, v.v.) có thể được cấp phát đồng thời với việc triển khai cluster RabbitMQ và do đó chỉ sẵn sàng sau một khoảng thời gian.

<a id="http-proxy-settings"></a>
## Thiết lập HTTP proxy (HTTP Proxy Settings)

Các cơ chế peer discovery dùng HTTP để tương tác với các phụ thuộc (vd. AWS, Consul và etcd) có thể gửi request qua một HTTP proxy.

Có thiết lập proxy riêng cho HTTP và HTTPS:

```ini
# example HTTP and HTTPS proxy servers, values in your environment
# will vary
cluster_formation.proxy.http_proxy = 192.168.0.98
cluster_formation.proxy.https_proxy = 192.168.0.98
```

Có thể loại một số host khỏi proxy, vd. địa chỉ IP link-local của dịch vụ metadata instance AWS:

```ini
# example HTTP and HTTPS proxy servers, values in your environment
# will vary
cluster_formation.proxy.http_proxy = 192.168.0.98
cluster_formation.proxy.https_proxy = 192.168.0.98

# requests to these hosts won't go via proxy
cluster_formation.proxy.proxy_exclusions.1 = 169.254.169.254
cluster_formation.proxy.proxy_exclusions.2 = excluded.example.local
```

<a id="troubleshooting"></a>
## Xử lý sự cố (Troubleshooting)

Hệ thống con peer discovery và các bản triển khai cơ chế cụ thể ghi log các bước discovery quan trọng ở mức log `info`. Có log chi tiết hơn ở mức `debug`. Các cơ chế phụ thuộc vào dịch vụ bên ngoài truy cập qua HTTP sẽ ghi log mọi request HTTP gửi đi và mã phản hồi ở mức `debug`. Xem [hướng dẫn về logging](../02-configuration/02-02-logging.md) để biết thêm về cấu hình logging.

Nếu log không có mục nào cho thấy tiến trình peer discovery, ví dụ danh sách node mà cơ chế lấy được hoặc các lần thử ghép cluster, có thể node đã có thư mục dữ liệu được khởi tạo hoặc đã là thành viên của cluster. Trong các trường hợp đó, peer discovery không được thực hiện.

Peer discovery dựa vào kết nối mạng giữa các node và việc xác thực thành công qua một bí mật chung. Hãy xác nhận rằng các node giao tiếp được với nhau và dùng đúng giá trị Erlang cookie mong đợi (giá trị này cũng giống nhau trên mọi node của cluster). Xem [hướng dẫn Clustering](./07-01-clustering.md) chính để biết thêm.

Phương pháp xử lý sự cố kết nối mạng và các công cụ thường dùng được trình bày ở hướng dẫn [Xử lý sự cố kết nối mạng](../06-networking/06-03-troubleshooting-networking.md).
