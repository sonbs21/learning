# Modulus Hash Exchange

> Nguồn: <https://www.rabbitmq.com/docs/modulus-hash-exchange>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Exchange `x-modulus-hash` là loại exchange dựng sẵn trong RabbitMQ, phân phối message tới các queue đã bind dựa trên giá trị hash của routing key. Nó được thiết kế để phân vùng message ra một số queue thông thường (shard) trong khi vẫn bảo đảm định tuyến ổn định.

Khi message được publish tới exchange này, nó hash routing key của message rồi áp dụng phép `Hash mod N` để chọn queue đích, trong đó `N` là tổng số đích đã bind.

**Lưu ý:** exchange này bỏ qua giá trị của binding key.

<a id="stable-routing"></a>
## Định tuyến ổn định (Stable Routing)

Đặc điểm quan trọng của exchange `x-modulus-hash` là bảo đảm **định tuyến ổn định**. Chừng nào các binding của exchange không đổi, message có cùng routing key luôn được định tuyến tới đúng cùng một queue đích, kể cả khi node khởi động lại.

Vì vậy nó rất phù hợp khi thứ tự message quan trọng với một thực thể nghiệp vụ cụ thể (ví dụ ID đơn hàng), nhưng bạn vẫn muốn xử lý message đồng thời bằng nhiều consumer.

### Xử lý đồng thời mà vẫn giữ thứ tự message (Concurrent Processing with Message Ordering)

Một mẫu phổ biến là bind `N` queue với exchange `x-modulus-hash` và bật tính năng [Single Active Consumer (SAC)](../02-consuming-messages/02-00-consumers.md#single-active-consumer) trên mỗi queue. Cách này mang lại:

- **Thứ tự message:** nhờ định tuyến ổn định, mọi message có cùng routing key đều vào cùng một queue. SAC bảo đảm chúng được xử lý theo thứ tự.
- **Tiêu thụ đồng thời:** `N` instance ứng dụng có thể xử lý message song song, mỗi instance tiêu thụ từ một queue khác nhau.
- **Khả năng chịu lỗi:** nếu consumer đang hoạt động bị crash, broker tự động giao message cho consumer khác đang gắn với queue đó.

<a id="weighted-routing"></a>
## Định tuyến có trọng số (Weighted Routing)

Exchange `x-modulus-hash` cũng ngầm hỗ trợ **định tuyến có trọng số**. Nếu người dùng bind cùng một queue `M` lần với cùng một exchange (dùng các binding key giả khác nhau, vì binding key bị bỏ qua khi định tuyến), queue đó có xác suất `M / N` nhận được một message bất kỳ. Nhờ vậy bạn dễ dàng dồn thêm tải cho những queue cụ thể khi cần.

## So sánh với Consistent Hash Exchange (Comparison with Consistent Hash Exchange)

RabbitMQ còn có plugin [Consistent Hash Exchange](https://github.com/rabbitmq/rabbitmq-server/blob/main/deps/rabbitmq_consistent_hash_exchange/README.md). Cả hai đều phân vùng được message theo routing key, nhưng có những đánh đổi khác nhau:

- **Modulus Hash Exchange:** đơn giản hơn, dựng sẵn và bảo đảm định tuyến ổn định. Tuy nhiên, nếu thêm hoặc bớt queue (làm `N` thay đổi), định tuyến của gần như mọi key sẽ bị xáo trộn.
- **Consistent Hash Exchange:** cần bật plugin và quản lý một vòng hash phức tạp hơn. Nó giảm thiểu sự xáo trộn khi thêm hoặc bớt queue, nên phù hợp hơn với topology thay đổi động.

Nếu topology của bạn cố định và bạn cần bảo đảm chặt chẽ thứ tự message, nên dùng exchange `x-modulus-hash`.
