# Clustering và Khepri (Clustering and Khepri)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/clustering>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Khi các node RabbitMQ được [ghép cluster](../07-clustering/07-01-clustering.md), Khepri nhân bản metadata của chúng và theo dõi thành viên cluster.

![Việc ghép cluster RabbitMQ diễn ra ở tầng kho metadata](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/metadata-store/metadata-store-cluster.svg)

*Việc ghép cluster RabbitMQ diễn ra ở tầng kho metadata*

<a id="ways-of-forming-a-cluster"></a>
## Các cách hình thành cluster (Ways of Forming a Cluster)

Với Khepri, có thể hình thành cluster bằng các cách thông thường:

* dùng một [cơ chế peer discovery](../07-clustering/07-02-cluster-formation.md) (rất nên dùng để tự động hóa triển khai)
* thủ công bằng [công cụ CLI](../01-cli/01-00-cli.md) (phù hợp nhất với môi trường phát triển và test)

Xem mô tả đầy đủ ở [hướng dẫn clustering](../07-clustering/07-01-clustering.md).

> **Quan trọng (important)**
>
> Khi hình thành cluster bằng công cụ CLI, lưu ý từ RabbitMQ 4.1.0, không cần dừng và reset node trước khi cho nó gia nhập node khác nữa.
>
> `rabbitmqctl join_cluster` thực hiện các bước chuẩn bị cần thiết.

Đây là ví dụ dùng CLI:

```bash
rabbitmqctl join_cluster rabbit@remote-host
```

<a id="removing-a-node-from-a-cluster"></a>
## Gỡ một node khỏi cluster (Removing a Node from a Cluster)

Cũng như khi hình thành cluster, có thể dùng các cách thông thường để gỡ một node khỏi cluster.

Đây là ví dụ dùng công cụ CLI:

```bash
# Stop RabbitMQ without stopping the runtime (its OS process).
rabbitmqctl stop_app

# Reset it.
rabbitmqctl reset

# Restart the node as a blank one.
rabbitmqctl start_app
```

<a id="caveats"></a>
## Các điểm cần lưu ý (Caveats)

Vì dùng thuật toán đồng thuận Raft, mọi thao tác có cập nhật kho metadata — và đôi khi cả truy vấn — đòi hỏi số node đạt quorum phải sẵn sàng.

![Cần quorum để cập nhật kho và thay đổi cluster](https://raw.githubusercontent.com/rabbitmq/rabbitmq-website/main/docs/metadata-store/metadata-store-minority.svg)

*Cần quorum để cập nhật kho và thay đổi cluster*

Điều này đúng với Khepri cũng như với các tính năng dựa trên Raft khác, cụ thể là [quorum queue](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md) và [stream](../../how-to-use-rabbitmq/04-streams/04-00-streams.md).

<a id="restarting-a-cluster-member"></a>
### Khởi động lại một thành viên cluster (Restarting a Cluster Member)

Khi một thành viên cluster được khởi động lại hoặc bị dừng, các node còn lại có thể mất quorum. Điều này có thể ảnh hưởng tới khả năng khởi động một node.

Ví dụ, trong cluster 5 node mà mọi node đều đã dừng, hai node khởi động đầu tiên sẽ chờ node thứ ba khởi động rồi mới hoàn tất quá trình khởi động và bắt đầu phục vụ message. Lý do là trong ví dụ này kho metadata cần ít nhất 3 node để bầu leader và hoàn tất quá trình khởi tạo. Trong lúc đó, hai node đầu chờ và có thể timeout nếu node thứ ba không xuất hiện.

### Thêm hoặc gỡ một thành viên cluster (Adding or Removing a Cluster Member)

Tương tự, phải có một Raft leader, do đó phải có số node đạt quorum, để kiểm tra và commit mọi thay đổi về thành viên cluster, dù là thêm hay gỡ thành viên. Cũng vậy, thao tác sẽ timeout nếu điều kiện đó không được đáp ứng.

Đây là ví dụ một node gia nhập cluster 4 node có 3 node đã dừng:

**bash**

```bash
rabbitmqctl -n rabbit@host-5 join_cluster rabbit@host-4

# => Error:
# => Khepri has timed out on node rabbit@host-5.
# => Khepri cluster could be in minority.
```

**PowerShell**

```PowerShell
rabbitmqctl.bat -n rabbit@host-5 join_cluster rabbit@host-4

# => Error:
# => Khepri has timed out on node rabbit@host-5.
# => Khepri cluster could be in minority.
```
