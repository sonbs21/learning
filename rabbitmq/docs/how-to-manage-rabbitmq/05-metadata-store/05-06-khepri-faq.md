# Câu hỏi thường gặp về Khepri (Khepri FAQ)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/khepri-faq>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="supported-even-if-experimental"></a>
### Khepri có được hỗ trợ không? (Is Khepri supported?)

Có. Khepri là kho metadata duy nhất được hỗ trợ trong RabbitMQ 4.3 trở lên.

### Có thể tắt Khepri không? (Is it possible to disable Khepri?)

Không. RabbitMQ cần Khepri để lưu metadata.

### Có thể import definitions export từ các bản phát hành cũ không? (Can definitions exported from older releases be imported?)

Có. [Definitions](../04-policies-and-parameters/04-03-definitions.md) export từ node dùng Mnesia có thể import vào node dùng Khepri.

### Có thể nâng cấp tại chỗ một cluster RabbitMQ 3.13 đã bật Khepri không? (Can a RabbitMQ 3.13 cluster with Khepri enabled be upgraded in place?)

Không. Khepri là tính năng thử nghiệm trong RabbitMQ 3.13. Các cluster như vậy cần [nâng cấp blue-green](https://www.rabbitmq.com/docs/blue-green-upgrade).
