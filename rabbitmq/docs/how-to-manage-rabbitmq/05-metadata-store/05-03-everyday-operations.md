# Vận hành hằng ngày với Khepri (Everyday Operations with Khepri)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/everyday-operations>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Dù kho metadata không lưu message, hành vi của nó vẫn ảnh hưởng tới hoạt động hằng ngày và các thao tác kỹ thuật của RabbitMQ dùng nó, ít nhất là chừng nào ứng dụng dùng cluster này còn cần xác thực và khai báo hoặc xóa các tài nguyên như queue hay stream.

Như đã nói ở [các điểm cần lưu ý về clustering](./05-02-khepri-clustering.md#caveats), Khepri là hệ thống dựa trên Raft, và như mọi hệ thống dựa trên Raft, số thành viên cluster đạt quorum phải online và sẵn sàng thì kho metadata mới chấp nhận cập nhật (ghi/xóa hoặc thay đổi thành viên cluster).

<a id="consistency-model-and-visibility-guarantees"></a>
## Mô hình nhất quán và bảo đảm về khả năng nhìn thấy (Consistency Model and Visibility Guarantees)

Thay đổi metadata được commit bởi đa số node trong cluster. Các node khác có thể thấy thay đổi sau một độ trễ ngắn.

### Các tình huống ví dụ (Example Scenarios)

Xét hai tình huống A và B.

**Tình huống A**

Chỉ có một client. Client thực hiện các bước sau:

1. Khai báo một queue Q.
2. Bind Q vào một exchange X.
3. Publish một message M vào exchange X.
4. Mong message được định tuyến tới queue Q.
5. Tiêu thụ message.

Trong tình huống này, kỳ vọng của client được đáp ứng.

**Tình huống B**

Có hai client, Một và Hai, kết nối tới node R1 và R3, dùng cùng một virtual host. Node R2 không có connection của client nào.

1. Client Một khai báo một queue Q.
2. Nó bind Q vào một exchange X.
3. Nó nhận lại xác nhận khai báo queue và binding.
4. Nó báo cho Client Hai, hoặc Client Hai ngầm biết, rằng nó đã xong các bước trên (ví dụ trong integration test).
5. Client Hai publish một message M vào X.
6. Client Một và Hai mong message được định tuyến tới Q.

Trong tình huống này, bước ba hoàn tất khi **đa số** node, gồm cả node xử lý thao tác của Client Một, đã commit cập nhật.

Đa số này có thể gồm node R1 và R2 nhưng không có node R3, nghĩa là message M do Client Hai (kết nối tới node R3) publish trong ví dụ trên **không được bảo đảm sẽ được định tuyến**.

Khi mọi thay đổi schema đã lan tới node R3, các lần publish tiếp theo của Client Hai trên node R3 **được bảo đảm** sẽ được định tuyến.

Đây là sự đánh đổi của hệ thống dựa trên Raft, vốn coi một thao tác ghi được đa số node chấp nhận là thành công.

### Các chiến lược khắc phục (Workaround Strategies)

Để đáp ứng kỳ vọng của Client Hai trong tình huống B, Khepri có thể thực hiện truy vấn binding **nhất quán** (có sự tham gia của đa số replica) khi định tuyến message, nhưng điều đó sẽ ảnh hưởng **đáng kể** tới throughput của một số giao thức (như MQTT) và loại exchange/đích (bất cứ thứ gì giống topic exchange trong AMQP 0-9-1).

Các ứng dụng dùng nhiều connection cùng phụ thuộc vào một topology chung có một số chiến lược đối phó.

Nếu ứng dụng dùng hai connection trở lên tới các node khác nhau, nó có thể khai báo topology lúc khởi động rồi chèn một khoảng nghỉ ngắn (1-2 giây) trước khi tiếp tục các thao tác khác.

Các ứng dụng dựa vào topology động có thể chuyển sang dùng một tập exchange và binding "tĩnh".

Các thành phần ứng dụng không cần dùng topology chung có thể tự cấu hình queue/stream/binding riêng.

Các bộ test dùng nhiều connection tới các node khác nhau có thể chọn chỉ dùng một connection, hoặc kết nối tới cùng một node, hoặc chèn một khoảng nghỉ, hoặc chờ một điều kiện nhất định cho biết topology đã sẵn sàng.

<a id="client-resource-declaration-on-the-cluster-minority-side"></a>
## Client khai báo tài nguyên ở phía thiểu số của cluster (Client Resource Declaration on the Cluster Minority Side)

Khai báo tài nguyên đòi hỏi đa số node của cluster sẵn sàng. Nếu node không liên lạc được với đa số, thao tác sẽ timeout.

Đây là ví dụ công cụ PerfTest thử khai báo exchange và queue nó cần trong một cluster chỉ có 1 trên 5 node đang chạy:

```bash
./scripts/PerfTest

# => id: test-161339-979, starting consumer #0
# => id: test-161339-979, starting consumer #0, channel #0
# =>  Main thread caught exception: java.io.IOException
# =>  16:14:10.638 [com.rabbitmq.perf.PerfTest.main()] ERROR com.rabbitmq.perf.PerfTest - Main thread caught exception
# =>  (...)
```

Cùng lúc đó, node RabbitMQ ghi các thông báo log sau:

```
[error] <0.1373.0> Error on AMQP connection <0.1373.0> (127.0.0.1:55165 -> 127.0.0.1:5672 - perf-test-consumer-0, vhost: '/', user: 'guest', state: running), channel 1:
[error] <0.1373.0>  operation exchange.declare caused a connection exception internal_error: "failed to declare exchange 'direct' in vhost '/' because the operation timed out"
```
