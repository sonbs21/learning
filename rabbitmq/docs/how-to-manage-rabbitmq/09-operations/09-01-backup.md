# Sao lưu và khôi phục (Backup and Restore)

> Nguồn: <https://www.rabbitmq.com/docs/backup>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Các phiên bản RabbitMQ hiện đại (từ 3.8.0) chỉ hỗ trợ khôi phục bản sao lưu từ đĩa khi khôi phục vào một node RabbitMQ có tên node giống hệt node mà dữ liệu được sao lưu từ đó. Không hỗ trợ đổi tên node nếu có dùng quorum queue hoặc stream.

Tốt hơn là dựa vào các giải pháp phục hồi thảm họa khác, hoặc dùng một cluster dự phòng riêng để phục hồi thảm họa. [VMware Tanzu RabbitMQ](https://www.vmware.com/products/rabbitmq.html) có một số phần mở rộng cho việc nhân bản dự phòng ấm (warm standby) tới một cluster phục hồi thảm họa chuyên dụng.

Hướng dẫn này trình bày các quy trình sao lưu và khôi phục cho các loại dữ liệu khác nhau mà một node RabbitMQ có thể chứa.

<a id="rabbitmq-data"></a>
## Hai loại dữ liệu của node (Two Types of Node Data)

Mỗi node RabbitMQ có một thư mục dữ liệu lưu mọi thông tin nằm trên node đó.

Thư mục dữ liệu chứa hai loại dữ liệu: definition (metadata, schema/topology) và message.

<a id="rabbitmq-definitions"></a>
### Definition (topology) (Definitions (Topology))

Node và cluster lưu thông tin có thể xem như schema, metadata hoặc topology. User, vhost, queue, exchange, binding, tham số runtime đều thuộc loại này.

Có thể [export và import](../04-policies-and-parameters/04-03-definitions.md) definition dưới dạng file JSON.

Definition được lưu trong một cơ sở dữ liệu nội bộ và nhân bản trên mọi node của cluster. Mỗi node trong cluster có replica riêng của mọi definition. Khi một phần definition thay đổi, việc cập nhật được thực hiện trên mọi node trong một transaction duy nhất. Với việc sao lưu, điều này nghĩa là trên thực tế có thể export definition từ bất kỳ node nào của cluster với cùng kết quả.

<a id="rabbitmq-messages"></a>
### Message (Messages)

Mỗi node có thư mục dữ liệu riêng và lưu message của các queue và stream có thành viên đặt trên node đó. Message được lưu trong các thư mục con của thư mục dữ liệu của node.

Mỗi loại queue có thư mục con riêng:
* `msg_stores` chứa message của classic queue.
* `quorum` chứa message của quorum queue.
* `stream` chứa message của stream.

<a id="data-lifespan"></a>
### Vòng đời dữ liệu (Data Lifecycle)

Definition thường gần như tĩnh, còn message liên tục chảy từ publisher tới consumer.

Khi thực hiện sao lưu, bước đầu tiên là quyết định chỉ sao lưu definition hay sao lưu cả kho message. Vì message thường tồn tại ngắn và có thể là transient, rất không nên sao lưu chúng từ một node đang chạy, vì có thể cho ra ảnh chụp dữ liệu không nhất quán.

Chỉ có thể sao lưu definition từ node đang chạy.

> *Ghi chú của người dịch:* câu trên nói về việc export definition. Phần [sao lưu definition thủ công](#manual-definitions-backup) bên dưới mô tả cả cách sao chép thư mục dữ liệu khi node không chạy.

<a id="definitions-backup"></a>
## Sao lưu definition (Backing Up Definitions)

Có thể export definition ra file JSON. Đây là cách sao lưu khuyến nghị.

<a id="definitions-export"></a>
### Export definition (Exporting Definitions)

Việc export definition được trình bày ở [hướng dẫn Definition](../04-policies-and-parameters/04-03-definitions.md#export) riêng.

<a id="definitions-import"></a>
### Import definition (Importing Definitions)

Việc import definition được trình bày ở [hướng dẫn Definition](../04-policies-and-parameters/04-03-definitions.md#import) riêng.

Import một file definition là đủ để tạo một broker có tập definition giống hệt (vd. user, vhost, quyền, policy, topology, v.v.).

<a id="manual-definitions-backup"></a>
### Sao lưu definition thủ công (Manually Backing Up Definitions)

Definition được lưu trong một cơ sở dữ liệu nội bộ nằm trong thư mục dữ liệu của node. Để lấy đường dẫn thư mục, chạy lệnh sau với một node RabbitMQ đang chạy:

```bash
rabbitmq-diagnostics status | grep -A 2 -B 2 "Node data directory"
```

Nếu node không chạy, có thể xem [các thư mục dữ liệu mặc định](../02-configuration/02-01-relocate.md).

* Với gói Debian và RPM: `/var/lib/rabbitmq/mnesia`
* Với Windows: `%APPDATA%\RabbitMQ\db`
* Với bản build nhị phân chung: `{installation_root}/var/lib/rabbitmq/mnesia`

Thư mục dữ liệu trên cũng chứa dữ liệu kho message trong một thư mục con. Nếu bạn không muốn sao chép message, hãy bỏ qua các [thư mục message](#manual-messages-backup).

<a id="manual-definitions-restore"></a>
### Khôi phục từ bản sao lưu definition thủ công (Restoring from a Manual Definitions Backup)

Để khôi phục, một node mới khởi động với thư mục đã sao lưu và tên node ban đầu. Sau đó node sẽ thực hiện các bước nâng cấp nếu cần và tiếp tục khởi động.

<a id="messages-backup"></a>
## Sao lưu message (Backing Up Messages)

Để sao lưu message trên một node, **trước hết phải dừng node đó**.

Với cluster có [queue nhân bản](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md), rất nên dừng cả cluster trong một khoảng thời gian để sao lưu. Nếu thay vào đó dừng lần lượt từng node, queue có thể tích lũy bản trùng lặp, đúng như khi bạn sao lưu một node đang chạy.

Nếu đa số node của cluster bị dừng nhanh, quorum queue có thể mất tính sẵn sàng, và do đó bỏ lỡ một tỷ lệ nhỏ các message vừa publish tới chúng.

<a id="manual-messages-backup"></a>
### Sao lưu message thủ công (Manually Backing Up Messages)

Hiện tại đây là cách duy nhất để sao lưu message. Bạn có thể sao chép [các thư mục nêu ở trên](#rabbitmq-messages).

<a id="manual-messages-restore"></a>
### Khôi phục từ bản sao lưu message thủ công (Restoring from a Manual Messages Backup)

Khi node khởi động, nó tính vị trí thư mục dữ liệu của mình và khôi phục message. Để message được khôi phục, broker phải có sẵn mọi definition. Dữ liệu message của các vhost và queue không biết sẽ không được nạp và có thể bị node xóa. Vì vậy khi sao lưu thủ công các thư mục message, điều quan trọng là phải bảo đảm definition đã có sẵn trên node đích (node được khôi phục), bằng cách import file definition hoặc sao lưu cả thư mục dữ liệu của node.

Nếu thư mục dữ liệu của node đã được sao lưu thủ công (sao chép), node sẽ khởi động với đủ mọi definition và message. Không cần import definition trước.
