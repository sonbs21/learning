# Kho metadata (Metadata store)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="role-of-the-metadata-store"></a>
## Vai trò của kho metadata (Role of the metadata store)

Kho metadata là cơ sở dữ liệu nơi RabbitMQ ghi lại mọi thứ ngoại trừ message của queue và stream:

* user và quyền trong [backend xác thực nội bộ](../03-authentication-and-authorization/03-00-access-control.md)
* [virtual host](../02-configuration/02-03-vhosts.md)
* topology: exchange, queue, stream, binding
* [tham số runtime](../04-policies-and-parameters/04-02-parameters.md)
* [policy](../04-policies-and-parameters/04-01-policies.md)

![Vai trò của kho metadata](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/metadata-store/metadata-store-role.svg)

Trong một cluster, kho metadata nhân bản thông tin này trên mọi node RabbitMQ.

<a id="khepri"></a>
## Khepri (Khepri)

RabbitMQ dùng [Khepri](https://rabbitmq.github.io/khepri/), một kho metadata do đội RabbitMQ phát triển. Khepri là kho metadata duy nhất được hỗ trợ từ RabbitMQ 4.3. Nó thay thế Mnesia, kho metadata dùng ở các bản phát hành trước.

Giống [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md), Khepri dùng [thuật toán đồng thuận Raft](https://raft.github.io/). Phải có đa số node của cluster sẵn sàng thì mới cập nhật được metadata và thay đổi được thành viên cluster.

Các hướng dẫn sau trình bày về [clustering](./05-02-khepri-clustering.md), [vận hành hằng ngày](./05-03-everyday-operations.md) và [phục hồi sau sự cố](./05-04-failure-recovery.md) với Khepri.
