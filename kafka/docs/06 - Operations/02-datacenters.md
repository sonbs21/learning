# Datacenter

> Các mô hình triển khai Kafka trên nhiều datacenter.
>
> Nguồn: <https://kafka.apache.org/44/operations/datacenters/> (Apache Kafka 4.4, Apache License 2.0)

Một số hệ thống triển khai sẽ cần quản lý một data pipeline trải trên nhiều datacenter. Cách tiếp cận chúng tôi khuyến nghị là triển khai một Kafka cluster local ở mỗi datacenter, trong đó các instance ứng dụng ở mỗi datacenter chỉ tương tác với cluster local của mình, và dữ liệu được mirror giữa các cluster (xem tài liệu về Geo-Replication để biết cách làm).

Mô hình triển khai này cho phép các datacenter hoạt động như những thực thể độc lập, và cho phép chúng tôi quản lý cũng như tinh chỉnh việc replicate giữa các datacenter một cách tập trung. Nhờ vậy mỗi cơ sở có thể tự đứng vững và hoạt động ngay cả khi đường kết nối giữa các datacenter không khả dụng: khi điều này xảy ra, việc mirror sẽ bị tụt lại cho đến khi đường kết nối được khôi phục, lúc đó nó sẽ bắt kịp.

Với các ứng dụng cần cái nhìn toàn cục về mọi dữ liệu, bạn có thể dùng mirroring để cung cấp các cluster chứa dữ liệu tổng hợp được mirror từ các cluster local ở _mọi_ datacenter. Các cluster tổng hợp này được dùng cho việc đọc bởi các ứng dụng cần toàn bộ tập dữ liệu.

Đây không phải mô hình triển khai duy nhất có thể dùng. Hoàn toàn có thể đọc từ hoặc ghi vào một Kafka cluster ở xa qua mạng diện rộng (WAN), dù rõ ràng việc này sẽ cộng thêm độ trễ cần thiết để tới được cluster.

Kafka tự nhiên gom batch dữ liệu ở cả producer lẫn consumer, nên có thể đạt throughput cao ngay cả trên kết nối có độ trễ cao. Tuy nhiên, để làm được điều này, có thể cần tăng kích thước TCP socket buffer cho producer, consumer và broker bằng các cấu hình `socket.send.buffer.bytes` và `socket.receive.buffer.bytes`. Cách đặt giá trị phù hợp được mô tả [tại đây](https://en.wikipedia.org/wiki/Bandwidth-delay_product).

Nói chung _không_ nên chạy _một_ Kafka cluster duy nhất trải trên nhiều datacenter qua một đường kết nối có độ trễ cao. Điều này sẽ gây độ trễ replication rất cao cho các lần ghi vào Kafka, và Kafka sẽ không còn khả dụng ở mọi địa điểm nếu mạng giữa các địa điểm không khả dụng.

---

Trang trước: [Các thao tác Kafka cơ bản](01-basic-kafka-operations.md) · Trang tiếp theo: [Geo-Replication](03-geo-replication.md)
