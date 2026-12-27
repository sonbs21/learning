# Hướng dẫn triển khai production (Production Deployment Guidelines)

> Nguồn: <https://www.rabbitmq.com/docs/production-checklist>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Các dịch vụ dữ liệu như RabbitMQ thường có nhiều tham số tinh chỉnh được. Một số cấu hình hoặc cách làm rất hợp lý khi phát triển nhưng không thực sự phù hợp cho production. Không có cấu hình duy nhất nào hợp với mọi trường hợp. Vì vậy, điều quan trọng là phải đánh giá cấu hình hệ thống và có kế hoạch cho các hoạt động "day two operations" như [nâng cấp](https://www.rabbitmq.com/docs/upgrade) trước khi đưa vào production.

<a id="toc"></a>
## Mục lục (Table of Contents)

Hệ thống production có những mối quan tâm vượt ra ngoài cấu hình: khả năng quan sát hệ thống, bảo mật, cách phát triển ứng dụng, mức dùng tài nguyên, [thời hạn hỗ trợ của bản phát hành](https://www.rabbitmq.com/release-information), v.v.

[Giám sát](../../how-to-monitor-rabbitmq/monitoring.md) và metric là nền tảng của một hệ thống cấp production. Ngoài việc giúp phát hiện vấn đề, chúng cung cấp cho người vận hành dữ liệu để định cỡ và cấu hình cả node RabbitMQ lẫn ứng dụng.

Hướng dẫn này đưa ra khuyến nghị trong vài lĩnh vực:

 * Các điểm cân nhắc về [lưu trữ](#storage) cho thư mục dữ liệu của node
 * Các khuyến nghị liên quan tới [mạng](#networking)
 * Các khuyến nghị liên quan tới [virtual host, user và quyền](#users-and-permissions)
 * [Giám sát và mức dùng tài nguyên](#monitoring-and-resource-usage)
 * [Giới hạn cấu hình được](#limits)
 * [Bảo mật](#security)
 * [Clustering](#clustering) và triển khai nhiều node
 * Các cách làm và điểm cân nhắc ở [mức ứng dụng](#apps)

và nhiều hơn nữa.

<a id="minimum-hardware"></a>
## Yêu cầu phần cứng tối thiểu (Minimum Hardware Requirements)

Có thể dùng RabbitMQ với rất nhiều loại workload. Một số rất nặng về I/O (stream), số khác cần nhiều CPU hơn (nhiều connection và queue đồng thời). Các workload đó có thể cần tỷ lệ CPU, lưu trữ và mạng khác nhau.

> **Mẹo (tip)**
>
> Phần này mô tả mức tài nguyên tối thiểu khuyến nghị cho hệ thống production.

Dưới đây là yêu cầu hệ thống tối thiểu cho triển khai production, tính trên mỗi node:

 * Không đặt chung với dịch vụ dữ liệu khác (vd. kho dữ liệu) hoặc ứng dụng nặng về I/O đĩa, mạng
 * 4 core CPU
 * 4 GiB RAM
 * Về lưu trữ, xem phần [Lưu trữ](#storage) bên dưới

Môi trường có cấu hình thấp hơn có thể chấp nhận được với một số môi trường ít tải, môi trường kiểm thử chất lượng và phát triển.

> **Nguy hiểm (danger)**
>
> RabbitMQ không được thiết kế để chạy trong môi trường chỉ có một core CPU, hoặc đặt chung với các công cụ khác nặng về I/O đĩa và mạng.

<a id="storage"></a>
## Các điểm cân nhắc về lưu trữ (Storage Considerations)

<a id="storage-durability"></a>
### Dùng lưu trữ bền vững (Use Durable Storage)

> **Quan trọng (important)**
>
> Các tính năng hiện đại của RabbitMQ, như [Khepri](../05-metadata-store/05-00-metadata-store.md), [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md), chỉ được thiết kế cho lưu trữ bền vững.

Các tính năng an toàn dữ liệu của [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md) đòi hỏi lưu trữ dữ liệu của node phải bền vững. Cả hai cấu trúc dữ liệu cũng giả định độ trễ thao tác I/O tương đối ổn định, điều mà lưu trữ gắn qua mạng không phải lúc nào cũng đáp ứng được trên thực tế.

Replica của quorum queue và stream trên các node khởi động lại mà dùng lưu trữ tạm thời sẽ phải đồng bộ đầy đủ toàn bộ tập dữ liệu từ replica leader. Điều này có thể dẫn tới truyền dữ liệu khổng lồ và quá tải đường truyền mạng, vốn tránh được nếu dùng lưu trữ bền vững.

Khi node khởi động lại, phần còn lại của cluster mong đợi chúng giữ được thông tin về các node khác trong cluster. Nếu không, node khởi động lại có thể gia nhập lại như node mới, nhưng phải bật một [cơ chế dọn node đặc biệt](../07-clustering/07-02-cluster-formation.md#node-health-checks-and-cleanup) để gỡ danh tính cũ của chúng.

Dùng durable queue hoặc exclusive queue. Queue không durable, không exclusive đã bị ngừng khuyến nghị và bị tắt mặc định từ RabbitMQ 4.3.

### Cấp dư dung lượng đĩa (Overprovision Disk Space)

> **Quan trọng (important)**
>
> Quy tắc chung là: khi không chắc, hãy cấp dư đĩa cho node RabbitMQ. Quorum queue và stream có thể chiếm dung lượng đĩa đáng kể.

Quorum queue và stream có thể chiếm dung lượng đĩa đáng kể. Tùy workload và thiết lập, chúng có thể thu hồi nhanh hoặc không nhanh dung lượng đĩa của các message đã tiêu thụ và xác nhận hoặc đã hết hạn.

[Khuyến nghị tỷ lệ dung lượng đĩa trên RAM](#resource-limits-disk-space) được liệt kê bên dưới. Quy tắc chung là: khi không chắc, hãy cấp dư đĩa cho node RabbitMQ.

<a id="storage-nas"></a>
### Lưu trữ gắn qua mạng (NAS) (Network-attached Storage (NAS))

Có thể dùng lưu trữ gắn qua mạng (NAS) cho thư mục dữ liệu của node RabbitMQ, với điều kiện NAS volume

 * Có độ trễ I/O thấp
 * Bảo đảm được không có đợt tăng độ trễ đáng kể (ví dụ do dùng chung với các dịch vụ nặng về I/O khác)

Quorum queue, stream và các tính năng khác của RabbitMQ sẽ hưởng lợi từ lưu trữ SSD và NVMe cục bộ nhanh. Khi có thể, hãy ưu tiên lưu trữ cục bộ hơn NAS.

<a id="storage-isolation"></a>
### Cô lập lưu trữ (Storage Isolation)

Các node RabbitMQ không bao giờ được dùng chung thư mục dữ liệu. Lý tưởng là không chia sẻ I/O đĩa với dịch vụ khác để có độ trễ và throughput dễ dự đoán nhất.

<a id="storage-filesystems"></a>
### Chọn hệ thống file (Choice of a Filesystem)

Node RabbitMQ dùng được phần lớn hệ thống file cục bộ phổ biến: ext4, btrfs, v.v.

Tránh dùng hệ thống file phân tán cho thư mục dữ liệu của node:

 * Hệ thống con lưu trữ của RabbitMQ giả định ngữ nghĩa chuẩn của hệ thống file cục bộ cho `fsync(2)` và các thao tác chính khác. Hệ thống file phân tán thường [lệch khỏi các bảo đảm chuẩn này](https://docs.ceph.com/en/latest/cephfs/posix/)
 * Hệ thống file phân tán thường được thiết kế để truy cập chung một tập con thư mục. Dùng chung thư mục dữ liệu giữa các node RabbitMQ là **điều tuyệt đối không được làm** và chắc chắn làm hỏng dữ liệu, vì các node không phối hợp việc ghi với nhau

<a id="users-and-permissions"></a>
## Virtual host, user, quyền (Virtual Hosts, Users, Permissions)

Thường cần khởi tạo cluster với virtual host, user, quyền, topology, policy, v.v. Cách khuyến nghị để làm việc này lúc triển khai là [qua import definition](../04-policies-and-parameters/04-03-definitions.md). Có thể import definition khi node khởi động hoặc bất cứ lúc nào sau khi triển khai cluster bằng `rabbitmqadmin` hoặc [endpoint HTTP API](../../how-to-use-rabbitmq/06-plugins/06-01-management.md) `POST /api/definitions`.

<a id="virtual-hosts"></a>
### Virtual host (Virtual Hosts)

Trong môi trường một tenant, ví dụ khi cluster RabbitMQ của bạn chỉ phục vụ một hệ thống duy nhất trong production, dùng virtual host mặc định (`/`) là hoàn toàn ổn.

Trong môi trường nhiều tenant, dùng vhost riêng cho mỗi tenant/môi trường, vd. `project1_development`, `project1_production`, `project2_development`, `project2_production`, v.v. Virtual host chỉ cung cấp [cô lập mềm](../02-configuration/02-03-vhosts.md#multi-tenancy). Các tenant không tin cậy nhau nên dùng cluster riêng.

<a id="users"></a>
### User (Users)

Với môi trường production, hãy xóa user mặc định (`guest`). Theo mặc định user này chỉ kết nối được từ localhost, vì thông tin đăng nhập của nó ai cũng biết. Thay vì cho phép kết nối từ xa, hãy cân nhắc tạo một user riêng có quyền quản trị và mật khẩu được sinh ra.

Nên dùng user riêng cho mỗi ứng dụng. Ví dụ, nếu bạn có ứng dụng di động, ứng dụng Web và hệ thống tổng hợp dữ liệu, bạn sẽ có 3 user riêng. Điều này giúp một số việc dễ hơn:

 * Liên hệ connection của client với ứng dụng
 * Dùng [quyền chi tiết](../03-authentication-and-authorization/03-00-access-control.md)
 * Luân chuyển thông tin đăng nhập (vd. định kỳ hoặc khi bị lộ)

Nếu có nhiều instance của cùng ứng dụng, phải đánh đổi giữa bảo mật tốt hơn (mỗi instance một bộ thông tin đăng nhập) và sự thuận tiện khi cấp phát (dùng chung một bộ thông tin đăng nhập cho một số hoặc mọi instance).

Với ứng dụng IoT có nhiều client thực hiện cùng chức năng hoặc chức năng tương tự và có địa chỉ IP cố định, có thể nên [xác thực bằng chứng chỉ x509](../06-networking/06-02-ssl.md) hoặc [dải địa chỉ IP nguồn](https://github.com/gotthardp/rabbitmq-auth-backend-ip-range).

<a id="anonymous-login"></a>
### Đăng nhập ẩn danh (Anonymous Login)

Với môi trường production, gần như luôn nên tắt đăng nhập ẩn danh.

Có thể tắt [cơ chế SASL](../03-authentication-and-authorization/03-00-access-control.md#mechanisms) `ANONYMOUS` trong [rabbitmq.conf](../02-configuration/02-00-configure.md#config-file) như sau:

``` ini
auth_mechanisms.1 = PLAIN
auth_mechanisms.2 = AMQPLAIN
# note: the ANONYMOUS mechanism is not listed

# Value none has a special meaning that no user is configured for anonymous logins.
anonymous_login_user = none
```

<a id="monitoring-and-resource-usage"></a>
## Giám sát và giới hạn tài nguyên (Monitoring and Resource Limits)

Node RabbitMQ bị giới hạn bởi nhiều tài nguyên, cả vật lý (vd. lượng RAM khả dụng) lẫn phần mềm (vd. số file handle tối đa mà một tiến trình mở được). Điều quan trọng là đánh giá cấu hình giới hạn tài nguyên trước khi đưa vào production và liên tục giám sát mức dùng tài nguyên sau đó.

<a id="monitoring"></a>
### Giám sát (Monitoring)

[Giám sát](../../how-to-monitor-rabbitmq/monitoring.md) nhiều khía cạnh của hệ thống, từ metric hạ tầng và kernel tới RabbitMQ và metric mức ứng dụng, là điều thiết yếu. Dù giám sát đòi hỏi đầu tư thời gian ban đầu, nó rất hiệu quả trong việc phát hiện vấn đề và nhận ra các xu hướng có thể gây vấn đề từ sớm (hoặc đơn giản là nhận ra được).

<a id="resource-limits-ram"></a>
### Memory (Memory)

RabbitMQ dùng [alarm theo tài nguyên](../08-resource-management/08-03-alarms.md) để hãm publisher khi consumer không theo kịp.

Theo mặc định, RabbitMQ không nhận message mới khi phát hiện nó đang dùng hơn 60% memory khả dụng (theo hệ điều hành báo): `vm_memory_high_watermark.relative = 0.6`. Đây là mặc định an toàn và nên cẩn thận khi sửa giá trị này, kể cả khi host chỉ dành riêng cho node RabbitMQ.

Hệ điều hành và hệ thống file dùng memory hệ thống để tăng tốc thao tác cho mọi tiến trình. Không chừa đủ memory trống cho mục đích này sẽ ảnh hưởng xấu tới hiệu năng hệ thống do hệ điều hành phải swap, và thậm chí có thể khiến tiến trình RabbitMQ bị kết thúc.

Một vài khuyến nghị khi điều chỉnh `vm_memory_high_watermark` mặc định:

 * Node chạy RabbitMQ nên có ít nhất **256 MiB** memory khả dụng ở mọi thời điểm. Triển khai có dùng [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) cần nhiều hơn, xem [quorum queue dùng tài nguyên thế nào](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#resource-use) để biết thêm.
 * Khoảng khuyến nghị của `vm_memory_high_watermark.relative` là `0.4 to 0.7`
 * Nên dùng giá trị trên `0.7` một cách cẩn thận và khi đã có [theo dõi mức dùng memory](../08-resource-management/08-02-memory-use.md) cùng [giám sát](../../how-to-monitor-rabbitmq/monitoring.md) mức hạ tầng vững chắc. Phải chừa cho hệ điều hành và hệ thống file ít nhất 30% memory, nếu không hiệu năng có thể giảm nghiêm trọng do paging.

Đây là các hướng dẫn rất khái quát. Như mọi tình huống tinh chỉnh, cần giám sát, benchmark và đo đạc để tìm thiết lập tốt nhất cho môi trường và workload.

Tìm hiểu thêm về [RabbitMQ và memory hệ thống](../08-resource-management/08-04-memory.md) ở hướng dẫn riêng.

<a id="resource-limits-disk-space"></a>
### Dung lượng đĩa (Disk Space)

Giá trị mặc định hiện tại 50MB của `disk_free_limit` hoạt động rất tốt cho phát triển và [tutorial](https://www.rabbitmq.com/tutorials). Triển khai production cần biên an toàn lớn hơn nhiều. Không đủ dung lượng đĩa sẽ khiến node gặp sự cố và có thể mất dữ liệu, vì mọi thao tác ghi đĩa sẽ thất bại.

Vậy vì sao mặc định là 50MB? Môi trường phát triển đôi khi dùng phân vùng rất nhỏ để chứa `/var/lib` chẳng hạn, nghĩa là node rơi vào trạng thái resource alarm ngay sau khi khởi động. Mặc định rất thấp này bảo đảm RabbitMQ chạy được ngay với mọi người. Với triển khai production, khuyến nghị như sau:

Giá trị ngưỡng dưới tối thiểu khuyến nghị của dung lượng đĩa trống bằng khoảng ngưỡng trên của memory. Ví dụ, trên node được cấu hình có ngưỡng memory 4GB, `disk_free_limit.absolute = 4G` là mức tối thiểu khuyến nghị.

> **Cảnh báo (warning)**
>
> Phải coi node hết dung lượng đĩa là vấn đề vận hành rất nghiêm trọng, thường dẫn tới ngừng dịch vụ và có thể mất dữ liệu trên node bị ảnh hưởng.
>
> Khi không chắc, hãy cấp dư dung lượng đĩa và/hoặc dùng `disk_free_limit` cao.

<a id="resource-limits-file-handle-limit"></a>
### Giới hạn file handle mở (Open File Handles Limit)

Hệ điều hành giới hạn số file handle mở đồng thời tối đa, gồm cả socket mạng. Hãy bảo đảm đặt giới hạn đủ cao cho số connection và queue đồng thời dự kiến.

Bảo đảm môi trường production cho phép ít nhất 50K file descriptor mở cho user thực tế chạy RabbitMQ, kể cả trong môi trường phát triển.

Để ước lượng giới hạn file handle mở khuyến nghị, lấy số connection đồng thời ở phân vị 95 nhân 2 rồi cộng tổng số queue. Giá trị cao tới 500K không phải là quá đáng và không tốn nhiều tài nguyên phần cứng, nên được khuyến nghị cho thiết lập production.

Xem [hướng dẫn về mạng](../06-networking/06-01-networking.md) để biết thêm.

<a id="logging"></a>
### Thu thập log (Log Collection)

Rất nên thu thập và tổng hợp log của mọi node RabbitMQ và ứng dụng (khi có thể). Log có thể cực kỳ quan trọng khi điều tra hành vi bất thường của hệ thống.

<a id="limits"></a>
## Giới hạn cấu hình được (Configurable Limits)

Cluster production nên áp dụng ít nhất một số giới hạn cấu hình được làm rào chắn, ngăn các ứng dụng hành xử kém làm rò rỉ tài nguyên và ảnh hưởng tới sự ổn định của cluster.

RabbitMQ cung cấp một tập [giới hạn cấu hình được](../08-resource-management/08-01-limits.md) toàn diện ở nhiều mức: từ toàn cluster tới [theo virtual host](../02-configuration/02-03-vhosts.md#limits) và [theo user](../03-authentication-and-authorization/03-17-user-limits.md), xuống từng connection, channel, queue và stream.

Áp dụng các giới hạn này đặc biệt quan trọng trong môi trường nhiều tenant hoặc khi RabbitMQ được cung cấp dưới dạng dịch vụ. Ngay cả khi triển khai một tenant, giới hạn giúp ngăn rò rỉ tài nguyên và phát hiện sớm vấn đề của ứng dụng.

Xem [hướng dẫn về giới hạn cấu hình được](../08-resource-management/08-01-limits.md) để biết chi tiết các giới hạn có sẵn và cách cấu hình.

<a id="security"></a>
## Các điểm cân nhắc về bảo mật (Security Considerations)

<a id="security-users-and-permissions"></a>
### User và quyền (Users and Permissions)

Xem phần về vhost, user và thông tin đăng nhập ở trên.

<a id="inter-node-authentication"></a>
### Xác thực giữa các node và của công cụ CLI (Inter-node and CLI Tool Authentication)

Các node RabbitMQ xác thực với nhau bằng một [bí mật chung](../07-clustering/07-01-clustering.md#erlang-cookie) lưu trong file. Trên Linux và các hệ thống giống UNIX khác, phải giới hạn quyền truy cập file cookie chỉ cho các user hệ điều hành chạy RabbitMQ và [công cụ CLI](../01-cli/01-00-cli.md).

Điều quan trọng là giá trị phải được sinh ra một cách đủ an toàn (vd. không tính từ một giá trị dễ đoán). Việc này thường được làm bằng công cụ tự động hóa triển khai lúc triển khai lần đầu. Các công cụ đó có thể dùng giá trị mặc định hoặc giá trị giữ chỗ: đừng dựa vào chúng. Để runtime sinh file cookie trên một node rồi sao chép sang mọi node khác cũng là cách làm kém: giá trị sinh ra dễ đoán hơn vì thuật toán sinh đã được biết.

Công cụ CLI dùng cùng cơ chế xác thực. Nên giới hạn quyền truy cập [cổng giao tiếp giữa các node và của CLI](../07-clustering/07-01-clustering.md#ports) cho các host chạy node RabbitMQ hoặc công cụ CLI.

Nên [bảo mật giao tiếp giữa các node bằng TLS](../07-clustering/07-04-clustering-ssl.md). Điều này kéo theo công cụ CLI cũng phải được cấu hình dùng TLS.

<a id="security-firewall-rules"></a>
### Cấu hình tường lửa (Firewall Configuration)

Có thể chia đại thể [các cổng RabbitMQ dùng](../06-networking/06-01-networking.md#ports) thành một trong hai loại:

 * Các cổng client library dùng (AMQP 0-9-1, AMQP 1.0, MQTT, STOMP, HTTP API)
 * Mọi cổng khác (giao tiếp giữa các node, công cụ CLI, v.v.)

Nói chung nên giới hạn quyền truy cập các cổng thuộc loại sau cho các host chạy node RabbitMQ hoặc công cụ CLI. Các cổng thuộc loại đầu nên truy cập được từ các host chạy ứng dụng, trong một số trường hợp có thể là mạng công cộng, ví dụ phía sau load balancer.

<a id="security-tls"></a>
### TLS (TLS)

Nên dùng [connection TLS](../06-networking/06-02-ssl.md) khi có thể, ít nhất để mã hóa lưu lượng. Cũng nên kiểm tra peer (xác thực). Môi trường phát triển và QA có thể dùng [chứng chỉ TLS tự ký](https://github.com/rabbitmq/tls-gen/). Chứng chỉ tự ký có thể phù hợp trong môi trường production khi RabbitMQ và mọi ứng dụng chạy trên mạng tin cậy hoặc được cô lập bằng các công nghệ như VMware NSX.

Dù RabbitMQ cố cung cấp cấu hình TLS mặc định đủ an toàn, rất nên đánh giá cấu hình TLS (phiên bản, cipher suite, v.v.) bằng các công cụ như [testssl.sh](https://testssl.sh/). Xem [hướng dẫn TLS](../06-networking/06-02-ssl.md) để biết thêm.

Lưu ý TLS có thể ảnh hưởng đáng kể tới throughput tổng thể của hệ thống, gồm cả mức dùng CPU của RabbitMQ lẫn các ứng dụng dùng nó.

<a id="security-encryption-at-rest"></a>
### Mã hóa dữ liệu lưu trữ (Encryption at Rest)

Bản thân RabbitMQ không mã hóa dữ liệu nó ghi xuống đĩa, như payload của message hay [metadata](../05-metadata-store/05-00-metadata-store.md). Đây là chủ ý thiết kế: mã hóa message ở phía server sẽ ảnh hưởng đáng kể tới hiệu năng, vì broker phải mã hóa và giải mã payload của mọi message đi qua nó. Chúng tôi khuyến nghị các cách thay thế sau, giải quyết việc mã hóa dữ liệu lưu trữ mà không tốn chi phí đó.

 * **Mã hóa lưu trữ bên dưới.** Mã hóa toàn bộ đĩa hoặc mức volume (ví dụ [LUKS](https://gitlab.com/cryptsetup/cryptsetup), hoặc lưu trữ khối đám mây có mã hóa) bảo vệ *mọi* dữ liệu lưu trữ với hiệu năng được phần cứng tăng tốc.
 * **Dùng mã hóa đầu cuối.** Ứng dụng client có thể mã hóa payload trước khi publish và giải mã sau khi tiêu thụ. Điều này bảo đảm nội dung message được giữ bí mật ngay cả với người có quyền truy cập broker, gồm cả quản trị viên của nó. Kết quả là broker chỉ thấy và lưu các byte đã mã hóa không đọc được.

Có thể dùng hai lựa chọn này độc lập hoặc bổ sung cho nhau để đạt kết quả bảo mật tốt nhất cho trường hợp của bạn.

<a id="networking"></a>
## Cấu hình mạng (Networking Configuration)

Môi trường production có thể cần tinh chỉnh cấu hình mạng, ví dụ để duy trì số client đồng thời cao. Xem chi tiết ở [hướng dẫn về mạng](../06-networking/06-01-networking.md).

<a id="networking-throughput"></a>
### Ước lượng throughput mạng khả dụng tối thiểu (Minimum Available Network Throughput Estimate)

Với tốc độ message cao và payload lớn, băng thông dành cho các node của cluster trở thành yếu tố quan trọng.

Có thể dùng công thức sau (cố ý đơn giản hóa quá mức) để tính **lượng băng thông tối thiểu** phải có cho các node của cluster, tính bằng bit trên giây:

``` ini
MR * MS * 110% * 8
```

trong đó

 * `MR`: tốc độ message mỗi giây ở phân vị 95
 * `MS`: kích thước message ở phân vị 95, tính bằng byte
 * 110%: tính thêm property của message, metadata giao thức và dữ liệu khác được truyền
 * 8: số bit trên byte

Ví dụ, với tốc độ message (`MR`) 20K mỗi giây và payload message 6 KB (`MS`):

``` ini
20K * 6 KB * 110% * 8 bit/B = 20000 * 6000 * 1.1 * 8 = 1.056 (gigabit/second)
```

Với các đầu vào trên, các node của cluster phải có đường truyền mạng với throughput ít nhất 1.056 gigabit mỗi giây.

Công thức này **là quy tắc ước lượng** và không tính tới các chi tiết riêng của giao thức hoặc workload.

<a id="clustering"></a>
## Các điểm cân nhắc về clustering (Clustering Considerations)

<a id="clustering-cluster-size"></a>
### Kích thước cluster (Cluster Size)

Số queue, hệ số nhân bản queue, số connection, lượng message tồn đọng tối đa và đôi khi throughput message là các yếu tố quyết định cluster nên lớn đến đâu.

Cluster một node có thể đủ khi sự đơn giản được ưu tiên hơn mọi thứ khác: phát triển, kiểm thử tích hợp và một số môi trường QA.

Cluster ba node là bước tiếp theo. Chúng chịu được một node gặp sự cố (hoặc không sẵn sàng) mà vẫn [giữ được quorum](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md). Sự đơn giản được đánh đổi lấy tính sẵn sàng, khả năng chịu lỗi và, trong một số trường hợp, throughput.

Nên dùng cluster có số node lẻ (3, 5, 7, v.v.) để khi một node không sẵn sàng, dịch vụ vẫn sẵn sàng và có thể xác định được đa số node rõ ràng.

Với phần lớn môi trường, cấu hình nhân bản queue tới hơn một nửa, nhưng không phải tất cả, số node của cluster là đủ.

#### Số node lẻ và đa số của cluster (Uneven Numbers of Nodes and Cluster Majority)

Điều quan trọng là chọn [chiến lược xử lý phân mảnh](../07-clustering/07-03-partitions.md) trước khi đưa vào production. Khi không chắc, dùng chiến lược `pause_minority` với số node lẻ (3, 5, 7, v.v.).

Số node lẻ khiến việc phục hồi sau phân mảnh mạng dễ dự đoán hơn, với lựa chọn phổ biến là phía thiểu số tự động từ chối phục vụ lệnh.

> *Ghi chú của người dịch:* đoạn về chiến lược xử lý phân mảnh đã lỗi thời. Theo trang [phân mảnh mạng](../07-clustering/07-03-partitions.md), từ RabbitMQ `4.3.0` các chiến lược này đã bị gỡ và khóa `cluster_partition_handling` không còn tác dụng. Khuyến nghị dùng số node lẻ vẫn đúng.

#### Các điểm cân nhắc về tính cục bộ của dữ liệu (Data Locality Considerations)

Với cluster nhiều node, tính cục bộ của dữ liệu trở thành điểm cân nhắc quan trọng. Vì [client kết nối được tới bất kỳ node nào](../07-clustering/07-01-clustering.md), node RabbitMQ có thể phải định tuyến message và thao tác nội bộ giữa các node trong cluster. Tính cục bộ tốt nhất khi producer (publisher) kết nối tới các node RabbitMQ nơi leader của queue đang chạy. Topology như vậy khó đạt được trên thực tế.

Với classic queue, mọi lần giao được thực hiện từ replica leader. Quorum queue cũng giao được message từ các replica của queue, nên miễn là consumer kết nối tới node có replica của quorum queue, message giao cho các consumer đó sẽ được thực hiện từ node cục bộ.

#### Tăng số node để phục vụ nhiều client đồng thời hơn (Growing Node Count to Sustain More Concurrent Clients)

Môi trường phải duy trì [số connection client đồng thời lớn](../06-networking/06-01-networking.md#tuning-for-large-number-of-connections) sẽ hưởng lợi khi có thêm node, miễn là connection được phân bố giữa chúng. Có thể đạt được điều này bằng load balancer hoặc cho client chọn ngẫu nhiên một node để kết nối từ danh sách node được cung cấp.

#### Tăng số node so với triển khai các cluster riêng cho các mục đích riêng (Increasing Node Counts vs. Deploying Separate Clusters for Separate Purposes)

Mọi metadata ([definition](../04-policies-and-parameters/04-03-definitions.md): virtual host, user, queue, exchange, binding, v.v.) được nhân bản trên mọi node trong cluster, và phần lớn thay đổi metadata có bản chất đồng bộ.

Chi phí lan truyền các thay đổi như vậy tăng theo số node của cluster, cả trong lúc hoạt động lẫn khi khởi động lại node. Nếu thấy mình cần cluster có số node hai chữ số, bạn nên **cân nhắc dùng các cluster độc lập cho các phần riêng của hệ thống** khi có thể.

<a id="clustering-ntp"></a>
### Đồng bộ thời gian giữa các node (Node Time Synchronization)

Cluster RabbitMQ thường hoạt động tốt mà không cần đồng bộ đồng hồ của các server tham gia. Tuy nhiên một số plugin, như management plugin, dùng timestamp cục bộ để xử lý metric và có thể hiển thị thống kê sai khi thời gian hiện tại của các node lệch nhau. Vì vậy nên cho các server dùng NTP hoặc tương tự để bảo đảm đồng hồ luôn đồng bộ.

<a id="apps"></a>
## Các điểm cân nhắc về ứng dụng (Application Considerations)

Cách ứng dụng được thiết kế và dùng client library của RabbitMQ đóng góp lớn vào khả năng chịu lỗi tổng thể của hệ thống. Ứng dụng dùng tài nguyên không hiệu quả hoặc làm rò rỉ chúng cuối cùng sẽ ảnh hưởng tới phần còn lại của hệ thống. Ví dụ, ứng dụng liên tục mở connection mà không bao giờ đóng sẽ làm các node của cluster cạn file descriptor, nên không nhận được connection mới nào. Vấn đề này và các vấn đề tương tự có thể biểu hiện trong các tình huống phức tạp hơn, vd. nhóm vấn đề gọi chung là thundering herd.

Phần này trình bày một số vấn đề phổ biến nhất. Phần lớn chúng không riêng cho giao thức nào và cũng không mới. Tuy nhiên chúng có thể khó phát hiện. [Giám sát](../../how-to-monitor-rabbitmq/monitoring.md) hệ thống đầy đủ là cực kỳ quan trọng vì đó là cách duy nhất để nhận ra sớm các xu hướng có vấn đề (vd. rò rỉ channel, mức dùng file descriptor tăng do quản lý connection kém).

<a id="apps-connection-management"></a>
### Quản lý connection (Connection Management)

Các giao thức nhắn tin nói chung giả định connection tồn tại lâu dài. Một số ứng dụng kết nối tới RabbitMQ khi khởi động và chỉ đóng connection khi phải kết thúc. Số khác mở và đóng connection linh động hơn. Với nhóm sau, điều quan trọng là phải đóng chúng khi không còn dùng.

Connection có thể bị đóng vì các lý do ngoài tầm kiểm soát của nhà phát triển ứng dụng. Các giao thức nhắn tin RabbitMQ hỗ trợ dùng một tính năng gọi là [heartbeat](../../how-to-use-rabbitmq/07-protocols/07-04-heartbeats.md) (tên có thể khác nhưng khái niệm thì không) để phát hiện các connection như vậy nhanh hơn TCP stack. Nhà phát triển nên cẩn thận khi dùng heartbeat timeout quá thấp (dưới 5 giây), vì có thể tạo phát hiện sai khi mạng tắc nghẽn hoặc tải hệ thống tăng.

Nên tránh connection tồn tại rất ngắn khi có thể. Phần sau trình bày chi tiết hơn.

Khi có thể, nên cho publisher và consumer dùng connection riêng để consumer được cô lập khỏi [flow control](../../how-to-use-rabbitmq/07-protocols/07-02-connections.md#flow-control) có thể áp dụng cho connection publish, vốn ảnh hưởng tới [acknowledge thủ công của consumer](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md).

<a id="apps-connection-churn"></a>
### Luân chuyển connection (Connection Churn)

Như đã nói ở trên, các giao thức nhắn tin nói chung giả định connection tồn tại lâu dài. Một số ứng dụng có thể mở connection mới để thực hiện một thao tác duy nhất (vd. publish một message) rồi đóng. Điều này rất kém hiệu quả vì mở connection là thao tác tốn kém (so với dùng lại connection hiện có). Workload như vậy còn dẫn tới [connection churn](../06-networking/06-01-networking.md#dealing-with-high-connection-churn). Node chịu connection churn cao phải được tinh chỉnh để giải phóng connection TCP nhanh hơn nhiều so với mặc định của kernel, nếu không cuối cùng chúng sẽ hết file handle hoặc memory và ngừng nhận connection mới.

Nếu không thể dùng một số ít connection tồn tại lâu dài, connection pooling có thể giúp giảm mức dùng tài nguyên lúc cao điểm.

<a id="apps-automatic-recovery"></a>
### Phục hồi khi connection gặp sự cố (Recovery from Connection Failures)

Một số client library, ví dụ [Java](https://www.rabbitmq.com/client-libraries/java-api-guide), [.NET](https://www.rabbitmq.com/client-libraries/dotnet-api-guide) và [Ruby](http://rubybunny.info), hỗ trợ tự động khôi phục connection sau sự cố mạng. Nếu client bạn dùng có tính năng này, nên dùng nó thay vì tự phát triển cơ chế khôi phục.

Các client khác (Go, Pika) không hỗ trợ tự động khôi phục connection như một tính năng, nhưng có ví dụ minh họa cách phục hồi khi connection gặp sự cố.

<a id="apps-excessive-channel-usage"></a>
### Dùng quá nhiều channel (Excessive Channel Usage)

Channel cũng tốn tài nguyên ở cả client lẫn server. Ứng dụng nên giảm thiểu số channel dùng khi có thể và đóng các channel không còn cần. Channel, giống connection, được thiết kế để tồn tại lâu dài.

Lưu ý đóng connection sẽ tự động đóng mọi channel trên đó.

<a id="apps-polling-consumers"></a>
### Consumer kiểu polling (Polling Consumers)

[Consumer kiểu polling](../../how-to-use-rabbitmq/02-consuming-messages/02-00-consumers.md#polling) (tiêu thụ bằng `basic.get`) là tính năng mà nhà phát triển ứng dụng nên tránh trong phần lớn trường hợp, vì polling vốn kém hiệu quả.
