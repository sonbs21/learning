# Giao thức transaction (Transaction Protocol)

> Giao thức transaction được tăng cường (KIP-890): cách bật, nâng cấp/hạ cấp và ảnh hưởng đến hiệu năng.
>
> Nguồn: <https://kafka.apache.org/44/operations/transaction-protocol/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan (Overview)

Kể từ Apache Kafka 4.0, Transactions Server Side Defense (phòng vệ transaction phía server — [KIP-890](https://cwiki.apache.org/confluence/x/B40ODg)) mang đến một giao thức transaction (giao dịch) được tăng cường. Khi được bật và dùng producer client phiên bản 4.0, producer epoch (số thế hệ của producer) được tăng lên ở mỗi transaction, để đảm bảo mỗi transaction chứa đúng các message dự định và các bản trùng lặp (duplicate) không bị ghi vào như một phần của transaction kế tiếp.

Giao thức này được bật tự động trên server kể từ Apache Kafka 4.0. Việc bật và tắt giao thức được điều khiển bởi feature flag `transaction.version`. Flag này có thể được đặt bằng storage tool khi tạo cluster mới, hoặc đặt động cho một cluster đã có thông qua features tool. Producer client từ phiên bản 4.0 trở lên sẽ dùng giao thức transaction mới miễn là nó được bật trên server.

## Nâng cấp & hạ cấp (Upgrade & Downgrade)

Để bật giao thức mới trên server, đặt `transaction.version=2`. Các producer client không cần khởi động lại, và sẽ tự động nâng cấp vào lần kế tiếp chúng kết nối hoặc kết nối lại tới một broker. (Ngoài ra, có thể khởi động lại client để buộc kết nối này xảy ra.) Producer sẽ không nâng cấp giữa chừng một transaction, mà nâng cấp khi bắt đầu transaction kế tiếp sau khi nó biết về việc nâng cấp phía server.

Việc hạ cấp là an toàn và diễn ra tương tự. Client sẽ dùng giao thức cũ ở transaction đầu tiên sau khi producer biết giao thức đã bị hạ cấp.

## Hiệu năng (Performance)

Giao thức transaction mới cải thiện hiệu năng so với cơ chế xác minh (verification) bằng cách chỉ gửi một lời gọi duy nhất để thêm partition ở phía server, thay vì một lời gọi từ client để thêm và một lời gọi từ server để xác minh.

Một hệ quả của thay đổi này là ta không còn có thể dùng retry backoff (thời gian chờ trước khi thử lại) được hardcode, vốn được giới thiệu bởi [KAFKA-5477](https://issues.apache.org/jira/browse/KAFKA-5477). Do bản chất bất đồng bộ của API `endTransaction`, client có thể bắt đầu thêm partition vào transaction kế tiếp trước khi các marker (bản ghi đánh dấu kết thúc transaction) được ghi. Khi điều này xảy ra, server sẽ trả về `CONCURRENT_TRANSACTIONS` cho đến khi transaction trước đó hoàn tất. Thay vì dùng backoff mặc định của client cho các lần thử lại này, trước đây có một retry backoff ngắn hơn là 20ms.

Giờ đây với request phía server, server sẽ thử lại việc thêm partition vài lần khi gặp lỗi `CONCURRENT_TRANSACTIONS` trước khi trả lỗi về cho client. Điều này có thể khiến độ trễ produce (produce latency) được ghi nhận trên các request này cao hơn. Độ trễ đầu-cuối của transaction (đo từ lúc client bắt đầu transaction đến lúc commit) nhìn chung không tăng với thay đổi này. Khoảng thời gian đó chỉ chuyển từ backoff phía client sang được tính vào độ trễ produce.

Backoff phía server và tổng thời gian thử lại có thể được cấu hình bằng các cấu hình mới sau:

  * `add.partitions.to.txn.retry.backoff.ms`
  * `add.partitions.to.txn.retry.backoff.max.ms`

---

Trang trước: [Giao thức rebalance của consumer](10-consumer-rebalance-protocol.md) · Trang tiếp theo: [Eligible Leader Replicas](12-eligible-leader-replicas.md)
