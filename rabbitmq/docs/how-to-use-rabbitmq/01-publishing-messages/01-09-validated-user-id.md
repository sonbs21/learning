# User-ID được xác thực (Validated User-ID)

> Nguồn: <https://www.rabbitmq.com/docs/validated-user-id>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Trong một số tình huống, consumer cần biết danh tính của người dùng đã publish message.

Để làm được điều này, RabbitMQ xác thực thuộc tính `user-id` của message nếu nó được đặt. Nói cách khác, nếu publisher đặt thuộc tính này, giá trị phải trùng với tên người dùng của connection.

Nếu không đặt `user-id`, danh tính của publisher được giữ kín và không có bước xác thực nào.

## Ví dụ bằng Java (Example (in Java))

```java
AMQP.BasicProperties properties = new AMQP.BasicProperties();
properties.setUserId("guest");
channel.basicPublish("amq.fanout", "", properties, "test".getBytes());
```

Message này chỉ được publish thành công nếu người dùng là "guest".

## Thêm một lớp xác thực (Additional Layer of Authentication)

Nếu bảo mật là mối quan tâm lớn, bạn nên kết hợp tính năng này với connection [bật TLS](../../how-to-manage-rabbitmq/06-networking/06-02-ssl.md), có thể kèm việc server xác minh chuỗi chứng chỉ của client.

## Trường hợp đặc biệt: tag impersonator (Special Cases: the Impersonator Tag)

Thỉnh thoảng, việc cho phép ứng dụng giả mạo `user-id` có thể hữu ích. Để cho phép, người dùng thực hiện publish có thể được gắn tag `impersonator`. Mặc định không người dùng nào có tag này. Đặc biệt, tag `administrator` không cho phép làm điều đó.

## Tương tác với federation (Federation Interactions)

[Federation plugin](../06-plugins/06-02-federation.md) có thể giao message từ một upstream có đặt thuộc tính `user-id`. Mặc định plugin xóa thuộc tính này, vì không có cách nào biết broker upstream có đáng tin hay không. Nếu upstream được đặt thuộc tính `trust-user-id`, plugin sẽ giữ nguyên `user-id` từ broker upstream và coi như nó đã được xác thực ở đó.
