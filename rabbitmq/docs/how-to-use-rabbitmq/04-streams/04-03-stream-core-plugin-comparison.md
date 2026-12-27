# So sánh RabbitMQ Core và Stream Plugin (RabbitMQ Core vs Stream Plugin)

> Nguồn: <https://www.rabbitmq.com/docs/stream-core-plugin-comparison>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Phần này trình bày khác biệt giữa [RabbitMQ core](./04-00-streams.md) và [stream plugin](./04-01-stream.md). Stream core chỉ các tính năng stream trong broker khi chỉ bật những plugin mặc định, và dùng qua các giao thức như AMQP 0.9.1, AMQP 1.0, MQTT và STOMP.

### Bảng tính năng (Feature Matrix)

| Tính năng | RabbitMQ Core | Stream Plugin |
|-|-|-|
| Kích hoạt | Có sẵn | [Phải bật](./04-01-stream.md#enabling-plugin) |
| Giao thức | AMQP 0.9.1 và AMQP 1.0 | [RabbitMQ Stream](https://github.com/rabbitmq/rabbitmq-server/blob/v3.12.x/deps/rabbitmq_stream/docs/PROTOCOL.adoc) |
| Client | Client AMQP 0.9.1 ([tài liệu](./04-00-streams.md#usage)). Client AMQP 1.0 ([tài liệu](https://www.rabbitmq.com/client-libraries/amqp-client-libraries#support-for-streams)) | [Các RabbitMQ stream client](./04-01-stream.md#overview) |
| Cổng | 5672 | 5552 |
| Định dạng | Mã hóa và giải mã định dạng message AMQP 1.0 ở phía server | Mã hóa và giải mã định dạng message AMQP 1.0 ở phía client |
| Sub-entry batching | Có hỗ trợ (không nén) | Có hỗ trợ ([ví dụ Java](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#sub-entry-batching-and-compression)). [Các tùy chọn nén của client](#stream-clients-sub-entry-batching-compression-options) |
| Theo dõi offset | Dùng kho lưu trữ ngoài | Có sẵn phía server ([ví dụ Java](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#consumer-offset-tracking)) hoặc dùng kho lưu trữ ngoài |
| Loại trùng khi publish | Không hỗ trợ | Có hỗ trợ ([ví dụ Java](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#outbound-message-deduplication)) |
| [Super stream](https://www.rabbitmq.com/blog/2022/07/13/rabbitmq-3-11-feature-preview-super-streams) | Không hỗ trợ | Có hỗ trợ |
| [Single Active Consumer](./04-00-streams.md#single-active-consumer) | Không hỗ trợ | Có hỗ trợ |
| Thông lượng | Hàng trăm nghìn message mỗi giây | Hàng triệu message mỗi giây |
| TLS | Có hỗ trợ (cổng mặc định: 5671) | Có hỗ trợ (cổng mặc định: 5551) |

### Khả năng tương tác (Interoperabilty)

Stream lưu message theo định dạng message AMQP 1.0.

* Các client library RabbitMQ Stream được kỳ vọng hỗ trợ định dạng message AMQP 1.0
* Broker xử lý việc [chuyển đổi](../07-protocols/07-03-conversions.md) giữa AMQP 1.0 và AMQP 0.9.1 cho client AMQP 0.9.1
* Client AMQP 0.9.1, AMQP 1.0 và stream có thể ghi vào và đọc từ cùng một stream. [Sub-Entry Batching](https://rabbitmq.github.io/rabbitmq-stream-java-client/snapshot/htmlsingle/#sub-entry-batching-and-compression) được hỗ trợ khi không nén.
* RabbitMQ Stream hỗ trợ các section sau của định dạng message AMQP 1.0:
     * properties
     * application properties
     * application data
     * message annotations

<a id="stream-clients-sub-entry-batching-compression-options"></a>
### Tùy chọn nén sub-entry batching của các stream client (Stream Clients Sub-entry Batching Compression Options)

Việc nén diễn ra phía client. Các cách nén có thể dùng:
- Không nén
- Gzip
- Snappy
- LZ4
- Zstd

Bảng dưới cho biết các client giao thức RabbitMQ Stream hỗ trợ những tùy chọn nào:

| Client | Có hỗ trợ | Không nén | Gzip | Snappy | LZ4 | Zstd |
|-|-|-|-|-|-|-|
| [Java](https://github.com/rabbitmq/rabbitmq-stream-java-client) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| [.NET](https://github.com/rabbitmq/rabbitmq-stream-dotnet-client) | ✅ | ✅ | ✅ | ✅ [qua interface](https://rabbitmq.github.io/rabbitmq-stream-dotnet-client/stable/htmlsingle/index.html#sub-entry-batching-and-compression) | ✅ [qua interface](https://rabbitmq.github.io/rabbitmq-stream-dotnet-client/stable/htmlsingle/index.html#sub-entry-batching-and-compression) | ✅ [qua interface](https://rabbitmq.github.io/rabbitmq-stream-dotnet-client/stable/htmlsingle/index.html#sub-entry-batching-and-compression) |
| [Go](https://github.com/rabbitmq/rabbitmq-stream-go-client) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| [Python](https://github.com/rabbitmq-community/rstream) | ✅ | ✅ | ✅ | ✅ [qua interface](https://github.com/rabbitmq-community/rstream?tab=readme-ov-file#sub-entry-batching-and-compression) | ✅ [qua interface](https://github.com/rabbitmq-community/rstream?tab=readme-ov-file#sub-entry-batching-and-compression) | ✅ [qua interface](https://github.com/rabbitmq-community/rstream?tab=readme-ov-file#sub-entry-batching-and-compression) |
| [NodeJS](https://github.com/coders51/rabbitmq-stream-js-client) | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| [Rust](https://github.com/rabbitmq/rabbitmq-stream-rust-client) | ❌ | ❌ | ❌ | ❌ | ❌ | |

> *Ghi chú của người dịch:* ở trang gốc, dòng Rust thiếu một cột nên ô cuối (Zstd) để trống.
