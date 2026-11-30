# Cấu hình Producer (Producer Configs)

> Tài liệu tham khảo cấu hình Kafka producer.
>
> Nguồn: <https://kafka.apache.org/44/configuration/producer-configs/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là các cấu hình producer.

> **Ghi chú của người dịch:** Bảng dưới được chuyển từ bảng sinh tự động <https://kafka.apache.org/44/generated/producer_config.html>, giữ nguyên thứ tự gốc (sắp theo mức quan trọng `high` → `medium` → `low`, rồi theo tên). Tên cấu hình, giá trị và tên class giữ nguyên. Ô "Mặc định" để trống nghĩa là cấu hình này không có giá trị mặc định và bắt buộc phải đặt.

## Danh sách cấu hình producer

### `bootstrap.servers`

Danh sách các cặp host/port dùng để thiết lập kết nối ban đầu tới Kafka cluster. Client dùng danh sách này để khởi động (bootstrap) và khám phá toàn bộ tập Kafka broker. Thứ tự các server trong danh sách không quan trọng, nhưng chúng tôi khuyên nên đưa vào nhiều hơn một server để đảm bảo khả năng chống chịu khi có server bị down. Danh sách này không cần chứa toàn bộ các broker, vì Kafka client tự động quản lý và cập nhật kết nối tới cluster một cách hiệu quả. Danh sách phải có dạng `host1:port1,host2:port2,...`.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `key.serializer`

Class serializer cho key, hiện thực interface `org.apache.kafka.common.serialization.Serializer`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `value.serializer`

Class serializer cho value, hiện thực interface `org.apache.kafka.common.serialization.Serializer`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `bootstrap.resolve.timeout.ms`

Chọn chế độ phân giải DNS lúc bootstrap của client. Khi đặt là `0` (mặc định), DNS được phân giải đồng bộ trong lúc khởi tạo client; mọi lỗi sẽ được báo dưới dạng `ConfigException` và không có instance client nào được tạo. Khi đặt là giá trị dương, DNS được phân giải bất đồng bộ, và đây là khoảng thời gian tối đa client dành để thử phân giải lại trước khi thất bại với lỗi không thể phục hồi `BootstrapResolutionException` ở các lời gọi API tiếp theo (khi đó phải đóng client và tạo lại sau khi sửa vấn đề về DNS hoặc cấu hình `bootstrap.servers`). Đặt cấu hình này thành giá trị dương sẽ bật một tính năng đang phát triển (evolving), có thể bị phá vỡ tương thích trong một bản phát hành minor.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `high` |

### `buffer.memory`

Tổng số byte bộ nhớ mà producer có thể dùng để đệm các record đang chờ gửi tới server. Nếu record được gửi nhanh hơn tốc độ chúng có thể được chuyển tới server, producer sẽ bị chặn (block) trong `max.block.ms`, sau đó thất bại với một exception. Thiết lập này nên tương ứng gần đúng với tổng bộ nhớ producer sẽ dùng, nhưng không phải giới hạn cứng, vì không phải toàn bộ bộ nhớ producer dùng đều dành cho việc đệm. Một phần bộ nhớ bổ sung sẽ được dùng cho việc nén (nếu bật nén) cũng như để duy trì các request đang gửi dở (in-flight).

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `33554432` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `high` |

### `compression.type`

Kiểu nén cho toàn bộ dữ liệu do producer sinh ra. Mặc định là none (tức không nén). Các giá trị hợp lệ là `none`, `gzip`, `snappy`, `lz4` hoặc `zstd`. Việc nén được thực hiện trên toàn bộ batch dữ liệu, nên hiệu quả của việc gom batch cũng ảnh hưởng tới tỷ lệ nén (gom batch nhiều hơn nghĩa là nén tốt hơn).

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `none` |
| Giá trị hợp lệ | `[none, gzip, snappy, lz4, zstd]` |
| Mức quan trọng | `high` |

### `retries`

Số lần thử lại một request thất bại do lỗi tạm thời (transient error). Đặt giá trị lớn hơn 0 sẽ khiến client gửi lại mọi record mà việc gửi thất bại với một lỗi có khả năng là tạm thời. Request sẽ được thử lại tối đa số lần này cho đến khi thành công, thất bại với lỗi không phải tạm thời, hoặc `delivery.timeout.ms` hết hạn. Lưu ý rằng việc tự động thử lại này chỉ đơn giản là gửi lại cùng record khi nhận lỗi. Đặt giá trị 0 sẽ tắt hành vi tự động thử lại, để các lỗi tạm thời được chuyển lên ứng dụng xử lý. Nói chung, người dùng nên để trống cấu hình này và dùng `delivery.timeout.ms` để điều khiển hành vi thử lại.

Bật idempotence yêu cầu giá trị cấu hình này lớn hơn 0. Nếu đặt các cấu hình xung đột nhau và idempotence không được bật tường minh, idempotence sẽ bị tắt.

Cho phép thử lại trong khi đặt `enable.idempotence` là `false` và `max.in.flight.requests.per.connection` lớn hơn 1 có thể làm thay đổi thứ tự record: nếu hai batch được gửi tới cùng một partition, batch đầu thất bại và được thử lại còn batch thứ hai thành công, thì các record của batch thứ hai có thể xuất hiện trước.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2147483647` |
| Giá trị hợp lệ | `[0,...,2147483647]` |
| Mức quan trọng | `high` |

### `sasl.oauthbearer.expected.audience`

Thiết lập (phân tách bằng dấu phẩy) để broker dùng nhằm xác minh rằng JWT được cấp cho một trong các audience mong đợi. JWT sẽ được kiểm tra claim OAuth chuẩn "aud", và broker sẽ so khớp (các) giá trị trong claim "aud" của JWT xem có trùng khớp chính xác không. Nếu không khớp, broker sẽ từ chối JWT và xác thực thất bại. Bắt buộc nếu đặt sasl.oauthbearer.jwks.endpoint.url, có thể bỏ qua bằng sasl.oauthbearer.allow.unverified.audience.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `sasl.oauthbearer.expected.issuer`

Thiết lập để broker dùng nhằm xác minh rằng JWT được tạo bởi issuer mong đợi. JWT sẽ được kiểm tra claim OAuth chuẩn "iss", và broker sẽ so khớp chính xác với giá trị trong claim "iss" của JWT. Nếu không khớp, broker sẽ từ chối JWT và xác thực thất bại. Bắt buộc nếu đặt sasl.oauthbearer.jwks.endpoint.url, có thể bỏ qua bằng sasl.oauthbearer.allow.unverified.issuer.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.key.password`

Mật khẩu của private key trong file key store, hoặc của PEM key được chỉ định trong 'ssl.keystore.key'.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.certificate.chain`

Chuỗi chứng chỉ (certificate chain) theo định dạng chỉ định bởi 'ssl.keystore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với danh sách chứng chỉ X.509.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.key`

Private key theo định dạng chỉ định bởi 'ssl.keystore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với key PKCS#8. Nếu key được mã hoá, mật khẩu key phải được chỉ định qua 'ssl.key.password'.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.location`

Vị trí file key store. Với client đây là tuỳ chọn, có thể dùng cho xác thực hai chiều (two-way authentication) của client.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.keystore.password`

Mật khẩu store của file key store. Với client đây là tuỳ chọn, chỉ cần khi đã cấu hình 'ssl.keystore.location'. Mật khẩu key store không được hỗ trợ với định dạng PEM.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.certificates`

Các chứng chỉ tin cậy theo định dạng chỉ định bởi 'ssl.truststore.type'. SSL engine factory mặc định chỉ hỗ trợ định dạng PEM với chứng chỉ X.509.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.location`

Vị trí file trust store.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `ssl.truststore.password`

Mật khẩu của file trust store. Nếu không đặt mật khẩu, file trust store đã cấu hình vẫn được dùng, nhưng việc kiểm tra tính toàn vẹn (integrity checking) bị tắt. Mật khẩu trust store không được hỗ trợ với định dạng PEM.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `batch.size`

Producer sẽ cố gom các record thành ít request hơn mỗi khi có nhiều record được gửi tới cùng một partition. Điều này giúp tăng hiệu năng ở cả client lẫn server. Cấu hình này điều khiển kích thước batch mặc định tính bằng byte. Record lớn hơn kích thước này sẽ không được gom batch. Request gửi tới broker sẽ chứa nhiều batch, mỗi batch cho một partition có dữ liệu sẵn sàng để gửi. Kích thước batch nhỏ sẽ khiến việc gom batch ít xảy ra hơn và có thể làm giảm throughput (kích thước batch bằng 0 sẽ tắt hoàn toàn việc gom batch). Kích thước batch rất lớn có thể dùng bộ nhớ lãng phí hơn một chút, vì Kafka luôn cấp phát một buffer có kích thước batch đã chỉ định để đón các record tiếp theo.

Lưu ý: Thiết lập này là giới hạn trên của kích thước batch được gửi. Nếu lượng byte tích luỹ cho partition này ít hơn giá trị đó, producer sẽ "nán lại" (linger) trong thời gian `linger.ms` để chờ thêm record. `linger.ms` mặc định là 5, nghĩa là producer sẽ chờ 5ms hoặc cho đến khi record batch đạt `batch.size` (tuỳ điều kiện nào đến trước) rồi mới gửi batch. Lưu ý rằng áp lực ngược (backpressure) từ broker có thể khiến thời gian linger thực tế cao hơn thiết lập này. Giá trị mặc định đổi từ 0 sang 5 trong Apache Kafka 4.0, vì lợi ích hiệu quả từ batch lớn hơn thường mang lại độ trễ producer tương đương hoặc thấp hơn, dù thời gian linger tăng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `16384` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `client.dns.lookup`

Điều khiển cách client dùng việc tra cứu DNS. Nếu đặt là `use_all_dns_ips`, client kết nối lần lượt tới từng địa chỉ IP được trả về cho đến khi thiết lập được kết nối thành công. Sau khi mất kết nối, IP tiếp theo sẽ được dùng. Khi đã dùng hết mọi IP một lượt, client phân giải lại (các) IP từ hostname (tuy nhiên cả JVM lẫn hệ điều hành đều cache kết quả tra cứu DNS). Nếu đặt là `resolve_canonical_bootstrap_servers_only`, mỗi địa chỉ bootstrap sẽ được phân giải thành một danh sách tên chuẩn (canonical name). Sau giai đoạn bootstrap, hành vi giống như `use_all_dns_ips`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `use_all_dns_ips` |
| Giá trị hợp lệ | `[use_all_dns_ips, resolve_canonical_bootstrap_servers_only]` |
| Mức quan trọng | `medium` |

### `client.id`

Một chuỗi id gửi tới server khi thực hiện request. Mục đích là để có thể truy vết nguồn gốc request vượt ra ngoài ip/port, bằng cách cho phép đưa tên ứng dụng logic vào log request phía server.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `compression.gzip.level`

Mức nén dùng khi compression.type được đặt là `gzip`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `-1` |
| Giá trị hợp lệ | `[1,...,9] or -1` |
| Mức quan trọng | `medium` |

### `compression.lz4.level`

Mức nén dùng khi compression.type được đặt là `lz4`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `9` |
| Giá trị hợp lệ | `[1,...,17]` |
| Mức quan trọng | `medium` |

### `compression.zstd.level`

Mức nén dùng khi compression.type được đặt là `zstd`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3` |
| Giá trị hợp lệ | `[-131072,...,22]` |
| Mức quan trọng | `medium` |

### `connections.max.idle.ms`

Đóng các kết nối nhàn rỗi (idle) sau số mili giây được chỉ định bởi cấu hình này.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `540000 (9 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `delivery.timeout.ms`

Giới hạn trên của thời gian để báo thành công hoặc thất bại sau khi lời gọi `send()` trả về. Giá trị này giới hạn tổng thời gian một record bị trì hoãn trước khi gửi, thời gian chờ xác nhận từ broker (nếu có), và thời gian cho phép các lỗi gửi có thể thử lại. Producer có thể báo thất bại sớm hơn cấu hình này nếu gặp lỗi không thể phục hồi, đã hết số lần thử lại, hoặc record được thêm vào một batch có hạn chót giao (delivery expiration deadline) sớm hơn. Giá trị cấu hình này nên lớn hơn hoặc bằng tổng `request.timeout.ms` và `linger.ms`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `120000 (2 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `linger.ms`

Producer gom mọi record đến trong khoảng giữa các lần truyền request thành một request theo batch duy nhất. Thông thường việc này chỉ xảy ra khi tải cao, lúc record đến nhanh hơn tốc độ có thể gửi đi. Tuy nhiên, trong một số trường hợp client muốn giảm số request ngay cả khi tải vừa phải. Thiết lập này làm được điều đó bằng cách thêm một chút độ trễ nhân tạo — nghĩa là thay vì gửi record ngay lập tức, producer sẽ chờ tối đa khoảng trễ đã cho để các record khác được gửi tới, nhờ đó các lần gửi được gom batch với nhau. Có thể coi điều này tương tự thuật toán Nagle trong TCP. Thiết lập này là giới hạn trên của độ trễ khi gom batch: khi đã có đủ `batch.size` record cho một partition, batch sẽ được gửi ngay bất kể thiết lập này; còn nếu lượng byte tích luỹ cho partition ít hơn, producer sẽ "nán lại" trong thời gian chỉ định để chờ thêm record. Thiết lập này mặc định là 5 (tức trễ 5ms). Ví dụ, tăng lên `linger.ms=50` sẽ giảm số request được gửi nhưng thêm tối đa 50ms độ trễ cho các record được gửi khi không có tải.

Giá trị mặc định đổi từ 0 sang 5 trong Apache Kafka 4.0, vì lợi ích hiệu quả từ batch lớn hơn thường mang lại độ trễ producer tương đương hoặc thấp hơn, dù thời gian linger tăng.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `5` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `max.block.ms`

Cấu hình này điều khiển thời gian các method `send()`, `partitionsFor()`, `initTransactions()`, `sendOffsetsToTransaction()`, `commitTransaction()` và `abortTransaction()` của `KafkaProducer` bị chặn (block). Với `send()`, timeout này giới hạn tổng thời gian chờ cả việc lấy metadata lẫn cấp phát buffer (thời gian bị chặn trong serializer hoặc partitioner do người dùng cung cấp không tính vào timeout này). Với `partitionsFor()`, timeout này giới hạn thời gian chờ metadata nếu metadata chưa có. Các method liên quan đến transaction luôn bị chặn, nhưng có thể timeout nếu không tìm được transaction coordinator hoặc coordinator không phản hồi trong khoảng timeout.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `max.request.size`

Kích thước tối đa của một request tính bằng byte. Thiết lập này giới hạn số record batch mà producer gửi trong một request để tránh gửi các request khổng lồ. Trên thực tế, đây cũng là giới hạn trên cho kích thước tối đa của một record batch chưa nén. Lưu ý rằng server có giới hạn riêng cho kích thước record batch (tính sau khi nén, nếu có bật nén), có thể khác với giá trị này.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1048576` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `partitioner.class`

Xác định partition sẽ nhận record khi record được produce. Các tuỳ chọn có sẵn:

- Nếu không đặt, logic phân partition mặc định sẽ được dùng. Chiến lược này gửi record tới một partition cho đến khi ít nhất batch.size byte đã được produce vào partition đó. Nó hoạt động theo chiến lược:
  1. Nếu không chỉ định partition nhưng có key, chọn partition dựa trên hash của key.
  2. Nếu không có partition lẫn key, chọn sticky partition — partition này đổi khi ít nhất `batch.size` byte đã được produce vào nó.
  3. Nếu đặt `client.rack` và `partitioner.rack.aware=true`, sticky partition được chọn trong số các partition có leader broker nằm cùng rack, nếu có ít nhất một partition như vậy. Nếu không có, sẽ quay về chọn trong mọi partition khả dụng.
- `org.apache.kafka.clients.producer.RoundRobinPartitioner`: chiến lược phân partition trong đó mỗi record trong một chuỗi record liên tiếp được gửi tới một partition khác nhau, bất kể có cung cấp 'key' hay không, cho đến khi hết partition thì quay lại từ đầu. Lưu ý: Có một lỗi đã biết gây phân bổ không đều khi một batch mới được tạo. Xem KAFKA-9965 để biết chi tiết.

Hiện thực interface `org.apache.kafka.clients.producer.Partitioner` cho phép bạn cắm (plug in) một partitioner tuỳ chỉnh.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `partitioner.ignore.keys`

Khi đặt là 'true', producer sẽ không dùng key của record để chọn partition. Nếu là 'false', producer sẽ chọn partition dựa trên hash của key khi có key. Lưu ý: thiết lập này không có tác dụng nếu dùng partitioner tuỳ chỉnh.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `receive.buffer.bytes`

Kích thước buffer nhận TCP (SO_RCVBUF) dùng khi đọc dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `32768 (32 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `request.timeout.ms`

Cấu hình này điều khiển thời gian tối đa client chờ phản hồi của một request. Nếu không nhận được phản hồi trước khi hết timeout, client sẽ gửi lại request nếu cần, hoặc đánh dấu request thất bại nếu đã hết số lần thử lại. Giá trị này nên lớn hơn `replica.lag.time.max.ms` (một cấu hình broker) để giảm khả năng trùng lặp message do producer thử lại không cần thiết.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `sasl.client.callback.handler.class`

Tên đầy đủ (fully qualified) của class SASL client callback handler hiện thực interface AuthenticateCallbackHandler.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.jaas.config`

Các tham số JAAS login context cho kết nối SASL, theo định dạng dùng trong file cấu hình JAAS. Định dạng file cấu hình JAAS được mô tả [tại đây](https://docs.oracle.com/javase/8/docs/technotes/guides/security/jgss/tutorials/LoginConfigFile.html). Định dạng của giá trị là: `loginModuleClass controlFlag (optionName=optionValue)*;`. Với broker, cấu hình phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.jaas.config=com.example.ScramLoginModule required;

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.kerberos.service.name`

Tên Kerberos principal mà Kafka chạy dưới danh nghĩa. Có thể định nghĩa trong cấu hình JAAS của Kafka hoặc trong cấu hình Kafka.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.login.callback.handler.class`

Tên đầy đủ của class SASL login callback handler hiện thực interface AuthenticateCallbackHandler. Với broker, cấu hình login callback handler phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.login.callback.handler.class=com.example.CustomScramLoginCallbackHandler

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.login.class`

Tên đầy đủ của class hiện thực interface Login. Với broker, cấu hình login phải có tiền tố listener và tên SASL mechanism viết thường. Ví dụ: listener.name.sasl_ssl.scram-sha-256.sasl.login.class=com.example.CustomScramLogin

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.mechanism`

SASL mechanism dùng cho kết nối của client. Có thể là bất kỳ mechanism nào có security provider hỗ trợ. GSSAPI là mechanism mặc định.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `GSSAPI` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.allow.unverified.audience`

Thiết lập (tuỳ chọn) cho phép broker kiểm tra JWT mà không xác minh audience. Mặc định, broker yêu cầu phải đặt sasl.oauthbearer.expected.audience mỗi khi cấu hình sasl.oauthbearer.jwks.endpoint.url, và từ chối mọi JWT có claim "aud" không khớp một trong các audience mong đợi. Khi đặt là true, yêu cầu đó được gỡ bỏ: claim "aud" không còn được kiểm tra và JWT mang bất kỳ audience nào (hoặc không có) đều được chấp nhận. Để audience không được xác minh là không an toàn và rất không được khuyến khích; chỉ bật cho những hệ thống chủ ý chấp nhận token bất kể audience mà token nhắm tới. Giá trị mặc định là 'false'.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.allow.unverified.issuer`

Thiết lập (tuỳ chọn) cho phép broker kiểm tra JWT mà không xác minh issuer. Mặc định, broker yêu cầu phải đặt sasl.oauthbearer.expected.issuer mỗi khi cấu hình sasl.oauthbearer.jwks.endpoint.url, và từ chối mọi JWT có claim "iss" không khớp issuer mong đợi. Khi đặt là true, yêu cầu đó được gỡ bỏ: claim "iss" không còn được kiểm tra và JWT mang bất kỳ issuer nào (hoặc không có) đều được chấp nhận. Để issuer không được xác minh là không an toàn và rất không được khuyến khích; chỉ bật cho những hệ thống chủ ý chấp nhận token bất kể issuer nào đã phát hành chúng. Giá trị mặc định là 'false'.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.algorithm`

Thuật toán mà Apache Kafka client dùng để ký assertion gửi tới identity provider. Nó cũng được dùng làm giá trị của header OAuth `alg` (Algorithm) trong JWT assertion.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `RS256` |
| Giá trị hợp lệ | `(case insensitive) [ES256, RS256]` |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.aud`

Claim JWT `aud` (Audience) sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.iss`

Giá trị dùng làm claim `iss` (Issuer), sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.jti.include`

Cờ xác định JWT assertion có sinh một ID duy nhất cho JWT và đưa nó vào claim `jti` (JWT ID) hay không.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.claim.sub`

Giá trị dùng làm claim `sub` (Subject), sẽ được đưa vào JWT assertion của client tạo ra ở local.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.file`

File chứa một JWT assertion _được sinh sẵn_.

Phần hiện thực bên dưới cache nội dung file để tránh tốn hiệu năng khi nạp file ở mỗi lần truy cập. Cơ chế cache sẽ phát hiện khi file thay đổi để nạp lại file khi có sửa đổi. Điều này cho phép xoay vòng (rotation) assertion "trực tiếp" mà không cần khởi động lại Kafka client.

File chứa assertion ở định dạng JWT ba phần đã serialize:

1. Phần _header_ là JWT header mã hoá base 64, chứa các giá trị như `alg` (Algorithm), `typ` (Type, luôn là giá trị literal `JWT`), v.v.
2. Phần _payload_ gồm tập các JWT claim mã hoá base 64, như `aud` (Audience), `iss` (Issuer), `sub` (Subject), v.v.
3. Phần _signature_ là phần _header_ và _payload_ nối lại rồi được ký bằng một private key.

Xem [RFC 7519](https://datatracker.ietf.org/doc/html/rfc7519) và [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) để biết thêm chi tiết về định dạng JWT và JWS.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, mọi cấu hình `sasl.oauthbearer.assertion.`* khác đều bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.private.key.file`

File chứa một private key theo định dạng PEM chuẩn, dùng để ký JWT assertion gửi tới identity provider.

Phần hiện thực bên dưới cache nội dung file để tránh tốn hiệu năng khi nạp file ở mỗi lần truy cập. Cơ chế cache sẽ phát hiện khi file thay đổi để nạp lại file khi có sửa đổi. Điều này cho phép xoay vòng private key "trực tiếp" mà không cần khởi động lại Kafka client.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.private.key.passphrase`

Passphrase (tuỳ chọn) để giải mã file private key được chỉ định bởi `sasl.oauthbearer.assertion.private.key.file`.

_Lưu ý_: Nếu file được trỏ tới bởi `sasl.oauthbearer.assertion.private.key.file` bị sửa trên hệ thống file lúc đang chạy và được tạo với passphrase khác trước, client sẽ không thể truy cập file private key vì passphrase giờ đã lỗi thời. Vì vậy, khi dùng passphrase cho private key, hoặc dùng cùng một passphrase mỗi lần, hoặc — để an toàn hơn — khởi động lại Kafka client với cấu hình passphrase mới.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.assertion.template.file`

Cấu hình tuỳ chọn này chỉ định file chứa các JWT header và/hoặc payload claim sẽ được dùng khi tạo JWT assertion.

Không phải identity provider nào cũng yêu cầu cùng một tập claim; có provider yêu cầu một claim nhất định, trong khi provider khác lại cấm nó. Để linh hoạt nhất, cấu hình này cho phép người dùng cung cấp các giá trị header tĩnh và các claim sẽ được đưa vào JWT.

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.client.credentials.client.id`

ID (được định nghĩa trong/bởi OAuth identity provider) để định danh client đang yêu cầu token.

Trước đây client ID được lưu như một phần của cấu hình `sasl.jaas.config` với key `clientId`. Để tương thích ngược, tuỳ chọn JAAS `clientId` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.client.credentials.client.id` từ cấu hình
- `clientId` từ JAAS

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.client.credentials.client.secret`

Secret (do người dùng định nghĩa hoặc được cấp sẵn, tuỳ identity provider) của client đang yêu cầu token.

Trước đây client secret được lưu như một phần của cấu hình `sasl.jaas.config` với key `clientSecret`. Để tương thích ngược, tuỳ chọn JAAS `clientSecret` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.client.credentials.client.secret` từ cấu hình
- `clientSecret` từ JAAS

| | |
|---|---|
| Kiểu | `password` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwks.endpoint.url`

URL của OAuth/OIDC provider, nơi có thể lấy [JWKS (JSON Web Key Set)](https://datatracker.ietf.org/doc/html/rfc7517#section-5) của provider. URL có thể dựa trên HTTP(S) hoặc dựa trên file. Nếu URL dựa trên HTTP(S), dữ liệu JWKS sẽ được lấy từ OAuth/OIDC provider qua URL đã cấu hình khi broker khởi động. Mọi key hiện có lúc đó sẽ được cache trên broker cho các request đến. Nếu nhận được một request xác thực cho JWT có giá trị claim header "kid" chưa có trong cache, endpoint JWKS sẽ được truy vấn lại theo nhu cầu. Tuy nhiên, broker poll URL này mỗi sasl.oauthbearer.jwks.endpoint.refresh.ms mili giây để làm mới cache với các key sắp tới, trước khi nhận bất kỳ request JWT nào có chứa chúng. Nếu URL dựa trên file, broker sẽ nạp file JWKS từ vị trí đã cấu hình khi khởi động. Trong trường hợp JWT chứa giá trị header "kid" không có trong file JWKS, broker sẽ từ chối JWT và xác thực thất bại.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwt.retriever.class`

Tên class đầy đủ của một hiện thực `JwtRetriever`, dùng để yêu cầu token từ identity provider.

Giá trị cấu hình mặc định là một class duy trì tương thích ngược với các phiên bản Apache Kafka trước. Hiện thực mặc định dùng cấu hình để quyết định hiện thực cụ thể nào sẽ được tạo.

Các hiện thực khác được cung cấp gồm:

- `org.apache.kafka.common.security.oauthbearer.ClientCredentialsJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.DefaultJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.FileJwtRetriever`
- `org.apache.kafka.common.security.oauthbearer.JwtBearerJwtRetriever`

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.common.security.oauthbearer.DefaultJwtRetriever` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.jwt.validator.class`

Tên class đầy đủ của một hiện thực `JwtValidator`, dùng để kiểm tra JWT từ identity provider.

Validator mặc định (`org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator`) duy trì tương thích ngược với các phiên bản Apache Kafka trước. Validator mặc định dùng cấu hình để quyết định hiện thực cụ thể nào sẽ được tạo.

Các hiện thực `JwtValidator` có sẵn gồm:

- `org.apache.kafka.common.security.oauthbearer.BrokerJwtValidator`
- `org.apache.kafka.common.security.oauthbearer.ClientJwtValidator`
- `org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator`

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `org.apache.kafka.common.security.oauthbearer.DefaultJwtValidator` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.scope`

Đây là mức truy cập mà một ứng dụng client được cấp đối với một tài nguyên hoặc API, được đưa vào request lấy token. Nếu cung cấp, nó nên khớp với một hoặc nhiều scope đã cấu hình trong identity provider.

Trước đây scope được lưu như một phần của cấu hình `sasl.jaas.config` với key `scope`. Để tương thích ngược, tuỳ chọn JAAS `scope` vẫn có thể dùng, nhưng đã bị deprecated và sẽ bị loại bỏ ở một phiên bản tương lai.

Thứ tự ưu tiên:

- `sasl.oauthbearer.scope` từ cấu hình
- `scope` từ JAAS

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `sasl.oauthbearer.token.endpoint.url`

URL của OAuth/OIDC identity provider. Nếu URL dựa trên HTTP(S), đó là URL token endpoint của issuer, nơi các request đăng nhập sẽ được gửi tới dựa trên cấu hình trong `sasl.oauthbearer.jwt.retriever.class`. Nếu URL dựa trên file, nó chỉ định một file chứa access token (ở dạng JWT đã serialize) do OAuth/OIDC identity provider cấp, dùng cho việc phân quyền.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `security.protocol`

Giao thức dùng để giao tiếp với broker.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `PLAINTEXT` |
| Giá trị hợp lệ | `(case insensitive) [SASL_SSL, PLAINTEXT, SSL, SASL_PLAINTEXT]` |
| Mức quan trọng | `medium` |

### `send.buffer.bytes`

Kích thước buffer gửi TCP (SO_SNDBUF) dùng khi gửi dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `131072 (128 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `socket.connection.setup.timeout.max.ms`

Thời gian tối đa client chờ kết nối socket được thiết lập. Timeout thiết lập kết nối sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, cho đến giá trị tối đa này. Để tránh bão kết nối (connection storm), một hệ số ngẫu nhiên 0.2 sẽ được áp vào timeout, cho ra một khoảng ngẫu nhiên từ thấp hơn 20% đến cao hơn 20% so với giá trị tính được.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `socket.connection.setup.timeout.ms`

Thời gian client chờ kết nối socket được thiết lập. Nếu kết nối không được tạo trước khi hết timeout, client sẽ đóng socket channel. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, tối đa tới giá trị `socket.connection.setup.timeout.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.enabled.protocols`

Danh sách các giao thức được bật cho kết nối SSL. Mặc định là 'TLSv1.2,TLSv1.3'. Nghĩa là client và server sẽ ưu tiên TLSv1.3 nếu cả hai cùng hỗ trợ, và ngược lại sẽ quay về TLSv1.2 (giả sử cả hai đều hỗ trợ ít nhất TLSv1.2). Giá trị mặc định này phù hợp với hầu hết các trường hợp. Nếu cấu hình này được đặt là danh sách rỗng, Kafka sẽ dùng các giao thức được bật mặc định trong SSLEngine bên dưới, có thể bao gồm thêm các giao thức khác tuỳ phiên bản JVM. Xem thêm tài liệu cấu hình `ssl.protocol` để hiểu nó ảnh hưởng thế nào tới hành vi thương lượng phiên bản TLS.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `TLSv1.2,TLSv1.3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.keystore.type`

Định dạng file của file key store. Với client đây là tuỳ chọn. Các giá trị hiện được hỗ trợ bởi `ssl.engine.factory.class` mặc định là [JKS, PKCS12, PEM].

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `JKS` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.protocol`

Giao thức SSL dùng để tạo SSLContext. Mặc định là 'TLSv1.3', phù hợp với hầu hết các trường hợp. Lựa chọn thay thế phổ biến là 'TLSv1.2'. Các giá trị cho phép của cấu hình này phụ thuộc vào JVM. Client dùng giá trị mặc định cho cấu hình này và cho 'ssl.enabled.protocols' sẽ hạ xuống 'TLSv1.2' nếu server không hỗ trợ 'TLSv1.3'. Tuy nhiên, nếu cấu hình này được đặt là 'TLSv1.2', client sẽ không dùng 'TLSv1.3' ngay cả khi nó nằm trong `ssl.enabled.protocols` và server chỉ hỗ trợ 'TLSv1.3'.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `TLSv1.3` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.provider`

Tên security provider dùng cho kết nối SSL. Giá trị mặc định là security provider mặc định của JVM.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `ssl.truststore.type`

Định dạng file của file trust store. Các giá trị hiện được hỗ trợ bởi `ssl.engine.factory.class` mặc định là [JKS, PKCS12, PEM].

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `JKS` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `acks`

Số lượng xác nhận (acknowledgment) mà producer yêu cầu leader phải nhận được trước khi coi một request là hoàn tất. Cấu hình này điều khiển độ bền (durability) của các record được gửi. Các thiết lập được phép:

- `acks=0` Nếu đặt là 0, producer sẽ hoàn toàn không chờ bất kỳ xác nhận nào từ server. Record sẽ được thêm ngay vào socket buffer và được coi là đã gửi. Trong trường hợp này không thể đảm bảo server đã nhận được record, và cấu hình `retries` sẽ không có tác dụng (vì client nói chung không biết về lỗi nào). Offset trả về cho mỗi record sẽ luôn là `-1`.
- `acks=1` Nghĩa là leader sẽ ghi record vào log local của mình nhưng phản hồi mà không chờ xác nhận đầy đủ từ mọi follower. Trong trường hợp này, nếu leader hỏng ngay sau khi xác nhận record nhưng trước khi các follower replicate nó, record sẽ bị mất.
- `acks=all` Nghĩa là leader sẽ chờ toàn bộ tập in-sync replica xác nhận record. Điều này đảm bảo record sẽ không bị mất miễn là còn ít nhất một in-sync replica hoạt động. Đây là đảm bảo mạnh nhất hiện có. Thiết lập này tương đương với acks=-1.

Lưu ý rằng bật idempotence yêu cầu giá trị cấu hình này là 'all'. Nếu đặt các cấu hình xung đột nhau và idempotence không được bật tường minh, idempotence sẽ bị tắt.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `all` |
| Giá trị hợp lệ | `[all, -1, 0, 1]` |
| Mức quan trọng | `low` |

### `client.rack`

Định danh rack cho client này. Có thể là bất kỳ chuỗi nào cho biết vị trí vật lý của client. Nó tương ứng với cấu hình broker 'broker.rack'.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `config.providers`

Các tên bí danh (alias), phân tách bằng dấu phẩy, cho các class hiện thực interface `ConfigProvider`. Điều này cho phép nạp dữ liệu cấu hình (như mật khẩu, API key và các thông tin xác thực khác) từ nguồn bên ngoài. Ví dụ, xem [Configuration Providers](https://kafka.apache.org/documentation/#config_providers).

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `enable.idempotence`

Khi đặt là 'true', producer sẽ đảm bảo mỗi message được ghi vào stream đúng một bản. Nếu là 'false', việc producer thử lại do broker lỗi, v.v., có thể ghi các bản trùng của message được thử lại vào stream. Lưu ý rằng bật idempotence yêu cầu `max.in.flight.requests.per.connection` nhỏ hơn hoặc bằng 5 (thứ tự message được giữ nguyên với mọi giá trị cho phép), `retries` lớn hơn 0, và `acks` phải là 'all'. Idempotence được bật mặc định nếu không có cấu hình xung đột nào được đặt. Nếu đặt các cấu hình xung đột và idempotence không được bật tường minh, idempotence sẽ bị tắt. Nếu idempotence được bật tường minh và có cấu hình xung đột, một `ConfigException` sẽ được ném ra.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `enable.metrics.push`

Có bật việc đẩy (push) metrics của client lên cluster hay không, nếu cluster có một client metrics subscription khớp với client này.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `interceptor.classes`

Danh sách các class dùng làm interceptor. Hiện thực interface `org.apache.kafka.clients.producer.ProducerInterceptor` cho phép bạn chặn (và có thể sửa đổi) các record mà producer nhận được trước khi chúng được publish lên Kafka cluster. Mặc định không có interceptor nào.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `max.in.flight.requests.per.connection`

Số request chưa được xác nhận tối đa mà client gửi trên một kết nối trước khi bị chặn. Lưu ý rằng nếu cấu hình này lớn hơn 1 và `enable.idempotence` là false, có nguy cơ message bị đổi thứ tự sau một lần gửi thất bại do thử lại (tức là nếu bật retries); nếu tắt retries hoặc `enable.idempotence` là true, thứ tự sẽ được giữ nguyên. Ngoài ra, bật idempotence yêu cầu giá trị cấu hình này nhỏ hơn hoặc bằng 5, vì broker chỉ giữ tối đa 5 batch cho mỗi producer. Nếu giá trị lớn hơn 5, các batch trước đó có thể bị xoá ở phía broker.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `metadata.cluster.check.enable`

Client có gửi thông tin cluster và node khi kết nối tới broker hay không, để broker có thể kiểm tra kết nối bị định tuyến sai (misrouted). Cấu hình này bị bỏ qua nếu việc rebootstrap bị tắt bằng cấu hình `metadata.recovery.strategy=none`. Nếu client kết nối tới broker cũ hơn Apache Kafka 4.4, không có kiểm tra nào được thực hiện và cấu hình này không có tác dụng.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metadata.max.age.ms`

Khoảng thời gian tính bằng mili giây mà sau đó Kafka ép làm mới metadata, ngay cả khi chưa thấy thay đổi leader của partition nào, để chủ động phát hiện broker hoặc partition mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.max.idle.ms`

Điều khiển thời gian producer cache metadata của một topic đang nhàn rỗi. Nếu thời gian trôi qua kể từ lần cuối produce vào topic vượt quá khoảng idle của metadata, metadata của topic sẽ bị quên và lần truy cập tiếp theo sẽ buộc phải gửi request lấy metadata.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[5000,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.rebootstrap.trigger.ms`

Nếu một client được cấu hình rebootstrap bằng `metadata.recovery.strategy=rebootstrap` không thể lấy metadata từ bất kỳ broker nào trong metadata đã biết gần nhất trong khoảng thời gian này, client sẽ lặp lại quá trình bootstrap bằng cấu hình `bootstrap.servers`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `metadata.recovery.strategy`

Điều khiển cách client phục hồi khi không broker nào mà nó biết còn khả dụng. Nếu đặt là `none`, client sẽ thất bại. Nếu đặt là `rebootstrap`, client lặp lại quá trình bootstrap bằng `bootstrap.servers`. Rebootstrap hữu ích khi client giao tiếp với broker thưa thớt đến mức tập broker có thể thay đổi hoàn toàn trước khi client làm mới metadata. Việc phục hồi metadata được kích hoạt khi mọi broker đã biết gần nhất đồng thời có vẻ không khả dụng. Broker được coi là không khả dụng khi bị ngắt kết nối và không có lần thử lại nào đang diễn ra. Hãy cân nhắc tăng `reconnect.backoff.ms` và `reconnect.backoff.max.ms`, đồng thời giảm `socket.connection.setup.timeout.ms` và `socket.connection.setup.timeout.max.ms` cho client. Rebootstrap cũng được kích hoạt nếu không thể thiết lập kết nối tới bất kỳ broker nào trong `metadata.recovery.rebootstrap.trigger.ms` mili giây, hoặc nếu server yêu cầu rebootstrap.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `rebootstrap` |
| Giá trị hợp lệ | `(case insensitive) [REBOOTSTRAP, NONE]` |
| Mức quan trọng | `low` |

### `metric.reporters`

Danh sách các class dùng làm metrics reporter. Hiện thực interface `org.apache.kafka.common.metrics.MetricsReporter` cho phép cắm các class sẽ được thông báo khi có metric mới được tạo. Khi đặt reporter tuỳ chỉnh mà vẫn cần `org.apache.kafka.common.metrics.JmxReporter`, phải thêm nó vào danh sách một cách tường minh.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `org.apache.kafka.common.metrics.JmxReporter` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `metrics.num.samples`

Số mẫu (sample) được duy trì để tính metrics.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `2` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `low` |

### `metrics.recording.level`

Mức ghi nhận cao nhất cho metrics. Có ba mức ghi nhận metrics — info, debug và trace. Mức INFO chỉ ghi các metric thiết yếu cần cho việc giám sát hiệu năng và sức khoẻ hệ thống. Nó thu thập dữ liệu quan trọng mà không thu quá nhiều chi tiết, phù hợp cho môi trường production nơi muốn overhead tối thiểu. Mức DEBUG ghi hầu hết các metric, cung cấp thông tin chi tiết hơn về hoạt động của hệ thống. Nó hữu ích cho môi trường phát triển và kiểm thử, nơi bạn cần hiểu sâu hơn để debug và tinh chỉnh ứng dụng. Mức TRACE ghi mọi metric có thể, nắm bắt mọi chi tiết về hiệu năng và hoạt động của hệ thống. Nó phù hợp nhất cho môi trường được kiểm soát cần phân tích chuyên sâu, dù có thể gây overhead đáng kể.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `INFO` |
| Giá trị hợp lệ | `[INFO, DEBUG, TRACE]` |
| Mức quan trọng | `low` |

### `metrics.sample.window.ms`

Cửa sổ thời gian dùng để tính một mẫu metrics.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `30000 (30 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `partitioner.adaptive.partitioning.enable`

Khi đặt là 'true', producer sẽ cố thích ứng với hiệu năng của broker và produce nhiều message hơn tới các partition nằm trên broker nhanh hơn. Nếu là 'false', producer sẽ cố phân bổ message đồng đều. Lưu ý: thiết lập này không có tác dụng nếu dùng partitioner tuỳ chỉnh.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `partitioner.availability.timeout.ms`

Nếu một broker không thể xử lý produce request từ một partition trong khoảng thời gian `partitioner.availability.timeout.ms`, partitioner sẽ coi partition đó là không khả dụng. Nếu giá trị là 0, logic này bị tắt. Lưu ý: thiết lập này không có tác dụng nếu dùng partitioner tuỳ chỉnh hoặc `partitioner.adaptive.partitioning.enable` được đặt là 'false'.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `0` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `partitioner.rack.aware`

Điều khiển partitioner mặc định có nhận biết rack (rack-aware) hay không. Không có tác dụng khi dùng partitioner tuỳ chỉnh.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `reconnect.backoff.max.ms`

Thời gian tối đa tính bằng mili giây phải chờ khi kết nối lại tới một broker đã liên tục kết nối thất bại. Nếu được cung cấp, backoff cho mỗi host sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, cho đến giá trị tối đa này. Sau khi tính mức tăng backoff, 20% jitter ngẫu nhiên được thêm vào để tránh bão kết nối.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `reconnect.backoff.ms`

Thời gian cơ sở phải chờ trước khi thử kết nối lại tới một host. Điều này tránh việc kết nối lặp đi lặp lại tới một host trong một vòng lặp dày đặc. Backoff này áp dụng cho mọi lần client thử kết nối tới broker. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi lần kết nối thất bại liên tiếp, tối đa tới giá trị `reconnect.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `50` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `retry.backoff.max.ms`

Thời gian tối đa tính bằng mili giây phải chờ khi thử lại một request tới broker đã liên tục thất bại. Nếu được cung cấp, backoff cho mỗi client sẽ tăng theo cấp số nhân sau mỗi request thất bại, cho đến giá trị tối đa này. Để tránh mọi client cùng thử lại đồng loạt, một jitter ngẫu nhiên với hệ số 0.2 sẽ được áp vào backoff, khiến backoff rơi vào khoảng từ thấp hơn 20% đến cao hơn 20% so với giá trị tính được. Nếu `retry.backoff.ms` được đặt cao hơn `retry.backoff.max.ms`, thì `retry.backoff.max.ms` sẽ được dùng làm backoff cố định ngay từ đầu, không tăng theo cấp số nhân.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `1000 (1 second)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `retry.backoff.ms`

Thời gian chờ trước khi thử lại một request thất bại tới một topic partition. Điều này tránh việc gửi request lặp đi lặp lại trong một vòng lặp dày đặc ở một số kịch bản lỗi. Đây là giá trị backoff ban đầu và sẽ tăng theo cấp số nhân sau mỗi request thất bại, tối đa tới giá trị `retry.backoff.max.ms`.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `sasl.kerberos.kinit.cmd`

Đường dẫn lệnh kinit của Kerberos.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `/usr/bin/kinit` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.min.time.before.relogin`

Thời gian ngủ của login thread giữa các lần thử làm mới.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `60000` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.ticket.renew.jitter`

Phần trăm jitter ngẫu nhiên được thêm vào thời gian gia hạn.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.05` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.kerberos.ticket.renew.window.factor`

Login thread sẽ ngủ cho đến khi đạt tỷ lệ (window factor) chỉ định của khoảng thời gian từ lần làm mới gần nhất tới lúc ticket hết hạn, khi đó nó sẽ thử gia hạn ticket.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.8` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.connect.timeout.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho timeout kết nối tới nhà cung cấp xác thực bên ngoài. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.read.timeout.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho timeout đọc từ nhà cung cấp xác thực bên ngoài. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.refresh.buffer.seconds`

Khoảng thời gian đệm (buffer) trước khi thông tin xác thực (credential) hết hạn cần duy trì khi làm mới credential, tính bằng giây. Nếu một lần làm mới đáng lẽ xảy ra gần thời điểm hết hạn hơn số giây đệm này, lần làm mới sẽ được dời lên sớm hơn để giữ được nhiều thời gian đệm nhất có thể. Giá trị hợp lệ từ 0 đến 3600 (1 giờ); nếu không chỉ định, giá trị mặc định 300 (5 phút) được dùng. Giá trị này và sasl.login.refresh.min.period.seconds đều bị bỏ qua nếu tổng của chúng vượt quá thời gian sống còn lại của credential. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `300` |
| Giá trị hợp lệ | `[0,...,3600]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.min.period.seconds`

Thời gian tối thiểu mong muốn mà login refresh thread chờ trước khi làm mới credential, tính bằng giây. Giá trị hợp lệ từ 0 đến 900 (15 phút); nếu không chỉ định, giá trị mặc định 60 (1 phút) được dùng. Giá trị này và sasl.login.refresh.buffer.seconds đều bị bỏ qua nếu tổng của chúng vượt quá thời gian sống còn lại của credential. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `short` |
| Mặc định | `60` |
| Giá trị hợp lệ | `[0,...,900]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.window.factor`

Login refresh thread sẽ ngủ cho đến khi đạt tỷ lệ (window factor) chỉ định so với thời gian sống của credential, khi đó nó sẽ thử làm mới credential. Giá trị hợp lệ từ 0.5 (50%) đến 1.0 (100%), tính cả hai đầu; nếu không chỉ định, giá trị mặc định 0.8 (80%) được dùng. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.8` |
| Giá trị hợp lệ | `[0.5,...,1.0]` |
| Mức quan trọng | `low` |

### `sasl.login.refresh.window.jitter`

Lượng jitter ngẫu nhiên tối đa, tương đối so với thời gian sống của credential, được thêm vào thời gian ngủ của login refresh thread. Giá trị hợp lệ từ 0 đến 0.25 (25%), tính cả hai đầu; nếu không chỉ định, giá trị mặc định 0.05 (5%) được dùng. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `double` |
| Mặc định | `0.05` |
| Giá trị hợp lệ | `[0.0,...,0.25]` |
| Mức quan trọng | `low` |

### `sasl.login.retry.backoff.max.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ tối đa giữa các lần thử đăng nhập tới nhà cung cấp xác thực bên ngoài. Việc đăng nhập dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.login.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.login.retry.backoff.max.ms chỉ định. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.login.retry.backoff.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ ban đầu giữa các lần thử đăng nhập tới nhà cung cấp xác thực bên ngoài. Việc đăng nhập dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.login.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.login.retry.backoff.max.ms chỉ định. Hiện chỉ áp dụng cho OAUTHBEARER.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.assertion.claim.exp.seconds`

Số giây _trong tương lai_ mà JWT còn hiệu lực. Giá trị này được dùng để xác định claim JWT `exp` (Expiration) dựa trên thời gian hệ thống hiện tại lúc tạo JWT.

Công thức sinh claim `exp` rất đơn giản:

```text
Let:

  x = the current timestamp in seconds, on client
  y = the value of this configuration

Then:

  exp = x + y
```

(Tức là: gọi x là timestamp hiện tại tính bằng giây trên client, y là giá trị cấu hình này; khi đó exp = x + y.)

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `300` |
| Giá trị hợp lệ | `[0,...,86400]` |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.assertion.claim.nbf.seconds`

Số giây _trong quá khứ_ mà từ đó JWT bắt đầu có hiệu lực. Giá trị này được dùng để xác định claim JWT `nbf` (Not Before) dựa trên thời gian hệ thống hiện tại lúc tạo JWT.

Công thức sinh claim `nbf` rất đơn giản:

```text
Let:

  x = the current timestamp in seconds, on client
  y = the value of this configuration

Then:

  nbf = x - y
```

(Tức là: gọi x là timestamp hiện tại tính bằng giây trên client, y là giá trị cấu hình này; khi đó nbf = x - y.)

_Lưu ý_: Nếu có giá trị cho `sasl.oauthbearer.assertion.file`, cấu hình này sẽ bị bỏ qua.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `60` |
| Giá trị hợp lệ | `[0,...,3600]` |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.clock.skew.seconds`

Giá trị (tuỳ chọn) tính bằng giây cho phép độ lệch thời gian giữa OAuth/OIDC identity provider và broker.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `30` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.header.urlencode`

Thiết lập (tuỳ chọn) cho phép OAuth client mã hoá URL (URL-encode) client_id và client_secret trong authorization header theo RFC6749, xem [tại đây](https://datatracker.ietf.org/doc/html/rfc6749#section-2.3.1) để biết thêm chi tiết. Giá trị mặc định là 'false' để tương thích ngược.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.refresh.ms`

Giá trị (tuỳ chọn) tính bằng mili giây mà broker chờ giữa các lần làm mới cache JWKS (JSON Web Key Set) chứa các key dùng để xác minh chữ ký của JWT.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `3600000 (1 hour)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ tối đa giữa các lần thử lấy JWKS (JSON Web Key Set) từ nhà cung cấp xác thực bên ngoài. Việc lấy JWKS dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms chỉ định.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `10000 (10 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.jwks.endpoint.retry.backoff.ms`

Giá trị (tuỳ chọn) tính bằng mili giây cho thời gian chờ ban đầu giữa các lần thử lấy JWKS (JSON Web Key Set) từ nhà cung cấp xác thực bên ngoài. Việc lấy JWKS dùng thuật toán backoff theo cấp số nhân, với thời gian chờ ban đầu dựa trên thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.ms, và thời gian chờ sẽ nhân đôi giữa các lần thử cho đến thời gian chờ tối đa do thiết lập sasl.oauthbearer.jwks.endpoint.retry.backoff.max.ms chỉ định.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `100` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.scope.claim.name`

Claim OAuth cho scope thường có tên "scope", nhưng thiết lập (tuỳ chọn) này có thể cung cấp một tên khác cho scope trong các claim của JWT payload, nếu OAuth/OIDC provider dùng tên khác cho claim đó.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `scope` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `sasl.oauthbearer.sub.claim.name`

Claim OAuth cho subject thường có tên "sub", nhưng thiết lập (tuỳ chọn) này có thể cung cấp một tên khác cho subject trong các claim của JWT payload, nếu OAuth/OIDC provider dùng tên khác cho claim đó.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `sub` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `security.providers`

Danh sách các class creator có thể cấu hình, mỗi class trả về một provider hiện thực các thuật toán bảo mật. Các class này phải hiện thực interface `org.apache.kafka.common.security.auth.SecurityProviderCreator`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.cipher.suites`

Danh sách các cipher suite. Cipher suite là một tổ hợp có tên của các thuật toán xác thực, mã hoá, MAC và trao đổi khoá, dùng để thương lượng các thiết lập bảo mật cho một kết nối mạng dùng giao thức TLS hoặc SSL. Mặc định, mọi cipher suite có sẵn đều được hỗ trợ.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.endpoint.identification.algorithm`

Thuật toán định danh endpoint, dùng để xác minh hostname của server bằng chứng chỉ của server.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `https` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.engine.factory.class`

Class kiểu org.apache.kafka.common.security.auth.SslEngineFactory để cung cấp các đối tượng SSLEngine. Giá trị mặc định là org.apache.kafka.common.security.ssl.DefaultSslEngineFactory. Ngoài ra, đặt giá trị này là org.apache.kafka.common.security.ssl.CommonNameLoggingSslEngineFactory sẽ ghi log, ở mức INFO, common name của các chứng chỉ SSL đã hết hạn mà client dùng để xác thực tại bất kỳ broker nào. Lưu ý rằng việc này sẽ gây một độ trễ nhỏ khi thiết lập kết nối mới từ client mTLS tới broker, do có thêm code để kiểm tra chuỗi chứng chỉ client cung cấp. Lưu ý thêm rằng hiện thực này dùng một truststore tuỳ chỉnh dựa trên truststore Java chuẩn, do đó có thể bị coi là rủi ro bảo mật vì chưa trưởng thành bằng truststore chuẩn.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.keymanager.algorithm`

Thuật toán mà key manager factory dùng cho kết nối SSL. Giá trị mặc định là thuật toán key manager factory được cấu hình cho Java Virtual Machine.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `SunX509` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.secure.random.implementation`

Hiện thực SecureRandom PRNG dùng cho các thao tác mật mã SSL.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `ssl.trustmanager.algorithm`

Thuật toán mà trust manager factory dùng cho kết nối SSL. Giá trị mặc định là thuật toán trust manager factory được cấu hình cho Java Virtual Machine.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `PKIX` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `transaction.timeout.ms`

Thời gian tối đa tính bằng mili giây mà một transaction được để mở trước khi coordinator chủ động huỷ (abort) nó. Thời điểm bắt đầu transaction được tính từ lúc partition đầu tiên được thêm vào transaction. Nếu giá trị này lớn hơn thiết lập `transaction.max.timeout.ms` của broker, request sẽ thất bại với lỗi `InvalidTxnTimeoutException`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `transaction.two.phase.commit.enable`

Nếu đặt là true, broker sẽ được thông báo rằng client đang tham gia giao thức two phase commit (commit hai pha), và các transaction mà client này bắt đầu sẽ không bao giờ hết hạn.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `false` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `transactional.id`

TransactionalId dùng cho việc giao theo transaction. Nó cho phép các ngữ nghĩa tin cậy (reliability semantics) trải dài qua nhiều phiên producer, vì client có thể đảm bảo rằng các transaction dùng cùng TransactionalId đã hoàn tất trước khi bắt đầu bất kỳ transaction mới nào. Nếu không cung cấp TransactionalId, producer bị giới hạn ở mức giao idempotent. Nếu cấu hình TransactionalId, `enable.idempotence` được ngầm bật. Mặc định TransactionId không được cấu hình, nghĩa là không thể dùng transaction. Lưu ý rằng mặc định, transaction yêu cầu cluster có ít nhất ba broker — đây là thiết lập khuyến nghị cho production; khi phát triển, bạn có thể thay đổi điều này bằng cách điều chỉnh thiết lập broker `transaction.state.log.replication.factor`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `low` |

---

Trang trước: [Cấu hình Group](03-group-configs.md) · Trang tiếp theo: [Cấu hình Consumer](05-consumer-configs.md)
