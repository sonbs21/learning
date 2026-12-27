# Khepri xử lý việc phục hồi sau sự cố thế nào (How Khepri Approaches Failure Recovery)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/failure-recovery>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Phần này mô tả cách tiếp cận dựa trên Raft của Khepri để xử lý và phục hồi sau sự cố.

<a id="behavior-in-cluster-minority"></a>
## Hành vi ở phía thiểu số của cluster (Behavior in Cluster Minority)

Khepri, quorum queue và stream dùng Raft. Cập nhật metadata đòi hỏi xác nhận từ đa số thành viên cluster.

Khi một thành viên Khepri muốn cập nhật kho metadata, hoặc cần thực hiện truy vấn trải trên mọi thành viên đang online của cluster, hoặc thậm chí muốn thay đổi thành viên cluster, request đi qua replica leader được bầu trong cluster Khepri đó.

Nếu leader không nhận được xác nhận từ đa số tuyệt đối các thành viên, **request bị chặn và có thể timeout**. Lưu ý đây là mô tả rất đơn giản hóa về cách Raft xử lý và phục hồi sau sự cố, nhưng cũng là khía cạnh quan trọng nhất cần hiểu.

Vì vậy, nếu một node RabbitMQ ở phía thiểu số của một phân mảnh mạng muốn khai báo exchange, queue hoặc binding chẳng hạn, request sẽ timeout nếu phân mảnh không được giải quyết kịp thời.

### Các node RabbitMQ bị dừng (Stopped RabbitMQ Nodes)

Tình trạng thiểu số này cũng xảy ra nếu hơn một nửa số node RabbitMQ đang dừng hoặc bị mất: các node còn chạy không liên lạc được với các node kia và Raft không đạt được đồng thuận.

### Hành vi này có cấu hình được không? (Is the Behavior Configurable?)

Hành vi phục hồi của Khepri do Raft quyết định và không cấu hình được.

<a id="nodes-failing-and-recovering"></a>
## Node gặp sự cố và phục hồi (Nodes Failing and Recovering)

Khi node đang giữ replica leader của Khepri gặp sự cố, một leader mới được chọn theo ngữ nghĩa bầu leader của Raft. Khi node giữ leader trước đó gia nhập lại, nó nhận ra đã có leader mới dùng nhiệm kỳ bầu cử (election term) mới, và tự lùi xuống làm follower.

Các thay đổi schema được commit trong cluster khi node này ngừng hoạt động sẽ được áp dụng lên nó, bắt đầu từ điểm chung đầu tiên trong log (lịch sử thay đổi) giữa nó và leader mới. Việc này hoàn toàn trong suốt với ứng dụng và không thực sự khác với cách một node mới thêm bắt kịp replica leader Khepri hiện có.
