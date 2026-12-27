# Khepri và việc nâng cấp (Khepri and Upgrades)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/how-to-enable-khepri>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

Khepri luôn được bật trong RabbitMQ 4.3 trở lên. Không cần cấu hình gì thêm.

<a id="migration"></a>
## Nâng cấp cluster dùng Mnesia (Upgrading a Mnesia-Based Cluster)

Trước khi nâng cấp một cluster RabbitMQ 4.2, hãy bật mọi [feature flag](https://www.rabbitmq.com/docs/feature-flags) ổn định, gồm cả `khepri_db`, và chờ việc di chuyển metadata hoàn tất. Xem [hướng dẫn di chuyển của RabbitMQ 4.2](https://www.rabbitmq.com/docs/4.2/metadata-store/how-to-enable-khepri) và [hướng dẫn nâng cấp](https://www.rabbitmq.com/docs/upgrade).
