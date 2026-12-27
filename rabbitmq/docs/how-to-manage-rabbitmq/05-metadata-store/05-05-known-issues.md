# Các vấn đề đã biết với Khepri (Known Issues with Khepri)

> Nguồn: <https://www.rabbitmq.com/docs/metadata-store/known-issues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="metadata-operation-timeouts"></a>
## Timeout của thao tác metadata (Metadata Operation Timeouts)

Thao tác metadata có thể timeout khi đa số node của cluster không sẵn sàng. Client có thể thử lại các thao tác thất bại sau khi kết nối hoặc tính sẵn sàng của cluster được khôi phục. Xem [phục hồi sau sự cố](./05-04-failure-recovery.md).

<a id="recovery-after-permanent-loss-of-node-data"></a>
## Phục hồi sau khi mất vĩnh viễn dữ liệu của node (Recovery After Permanent Loss of Node Data)

Node bị mất dữ liệu cũng mất luôn trạng thái thành viên cluster. Hãy gỡ tư cách thành viên cũ của nó trước khi thêm node thay thế. Xem [gỡ node khỏi cluster](../07-clustering/07-01-clustering.md#removing-nodes) và [sao lưu và khôi phục](../09-operations/09-01-backup.md).
