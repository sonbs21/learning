# Cấu hình Consumer (Consumer Configs)

> Tài liệu tham khảo cấu hình Kafka consumer và share consumer.
>
> Nguồn: <https://kafka.apache.org/44/configuration/consumer-configs/> (Apache Kafka 4.4, Apache License 2.0)

Dưới đây là các cấu hình của consumer và share consumer.

> **Ghi chú của người dịch:** Bảng dưới được chuyển từ bảng sinh tự động <https://kafka.apache.org/44/generated/consumer_config.html>, giữ nguyên thứ tự gốc (sắp theo mức quan trọng `high` → `medium` → `low`, rồi theo tên). Tên cấu hình, giá trị và tên class giữ nguyên. Ô "Mặc định" để trống nghĩa là cấu hình này không có giá trị mặc định và bắt buộc phải đặt. Các cấu hình có mô tả giống hệt bên producer dùng chung bản dịch với trang [Cấu hình Producer](04-producer-configs.md).

## Danh sách cấu hình consumer

### `bootstrap.servers`

Danh sách các cặp host/port dùng để thiết lập kết nối ban đầu tới Kafka cluster. Client dùng danh sách này để khởi động (bootstrap) và khám phá toàn bộ tập Kafka broker. Thứ tự các server trong danh sách không quan trọng, nhưng chúng tôi khuyên nên đưa vào nhiều hơn một server để đảm bảo khả năng chống chịu khi có server bị down. Danh sách này không cần chứa toàn bộ các broker, vì Kafka client tự động quản lý và cập nhật kết nối tới cluster một cách hiệu quả. Danh sách phải có dạng `host1:port1,host2:port2,...`.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `key.deserializer`

Class deserializer cho key, hiện thực interface `org.apache.kafka.common.serialization.Deserializer`.

| | |
|---|---|
| Kiểu | `class` |
| Mặc định | |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `value.deserializer`

Class deserializer cho value, hiện thực interface `org.apache.kafka.common.serialization.Deserializer`.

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

### `fetch.min.bytes`

Lượng dữ liệu tối thiểu mà server nên trả về cho một fetch request. Nếu chưa đủ dữ liệu, request sẽ chờ cho đến khi tích luỹ đủ lượng dữ liệu đó rồi mới trả lời. Giá trị mặc định 1 byte nghĩa là fetch request được trả lời ngay khi có từng ấy byte dữ liệu, hoặc khi fetch request hết thời gian chờ dữ liệu. Đặt giá trị lớn hơn sẽ khiến server chờ tích luỹ lượng dữ liệu lớn hơn, có thể cải thiện throughput của server một chút, đổi lại tăng thêm độ trễ. Ngay cả khi tổng dữ liệu sẵn có trên broker vượt quá fetch.min.bytes, kích thước thực tế trả về vẫn có thể nhỏ hơn giá trị này do giới hạn theo partition max.partition.fetch.bytes và giới hạn trả về tối đa fetch.max.bytes.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `high` |

### `group.id`

Chuỗi duy nhất định danh consumer group mà consumer này thuộc về. Thuộc tính này là bắt buộc nếu consumer dùng chức năng quản lý group thông qua `subscribe(topic)`, hoặc dùng chiến lược quản lý offset dựa trên Kafka.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `group.protocol`

Giao thức group mà consumer sử dụng. Các giá trị được hỗ trợ là `classic` hoặc `consumer`. Giá trị mặc định là `classic`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `classic` |
| Giá trị hợp lệ | `(case insensitive) [CONSUMER, CLASSIC]` |
| Mức quan trọng | `high` |

### `heartbeat.interval.ms`

Khoảng thời gian dự kiến giữa các lần gửi heartbeat tới consumer coordinator khi dùng cơ chế quản lý group của Kafka. Heartbeat được dùng để đảm bảo phiên (session) của consumer luôn hoạt động và để hỗ trợ việc rebalance khi có consumer mới tham gia hoặc rời group. Cấu hình này chỉ được hỗ trợ nếu `group.protocol` được đặt là "classic". Khi đó, giá trị phải nhỏ hơn `session.timeout.ms`, và thường không nên cao hơn 1/3 giá trị đó. Có thể điều chỉnh thấp hơn nữa để kiểm soát thời gian dự kiến cho các lần rebalance thông thường.

Nếu `group.protocol` được đặt là "consumer", cấu hình này không được hỗ trợ, vì khoảng heartbeat do broker điều khiển qua `group.consumer.heartbeat.interval.ms`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `3000 (3 seconds)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `high` |

### `max.partition.fetch.bytes`

Lượng dữ liệu tối đa trên mỗi partition mà server sẽ trả về. Record được consumer fetch theo batch. Nếu record batch đầu tiên trong partition không rỗng đầu tiên của lần fetch lớn hơn giới hạn này, batch đó vẫn được trả về để đảm bảo consumer có thể tiếp tục tiến lên. Kích thước record batch tối đa mà broker chấp nhận được định nghĩa qua `message.max.bytes` (cấu hình broker) hoặc `max.message.bytes` (cấu hình topic). Xem fetch.max.bytes để giới hạn kích thước request của consumer.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `1048576 (1 mebibyte)` |
| Giá trị hợp lệ | `[0,...]` |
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

### `session.timeout.ms`

Timeout dùng để phát hiện client bị lỗi khi dùng cơ chế quản lý group của Kafka. Client gửi heartbeat định kỳ để báo cho broker biết nó vẫn còn sống. Nếu broker không nhận được heartbeat nào trước khi session timeout này hết hạn, broker sẽ loại client khỏi group và khởi động một lần rebalance. Lưu ý rằng giá trị phải nằm trong khoảng cho phép được cấu hình ở broker qua `group.min.session.timeout.ms` và `group.max.session.timeout.ms`. Lưu ý rằng cấu hình client này không được hỗ trợ khi `group.protocol` được đặt là "consumer". Khi đó, session timeout do cấu hình broker `group.consumer.session.timeout.ms` điều khiển.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `45000 (45 seconds)` |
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

### `allow.auto.create.topics`

Cho phép tự động tạo topic trên broker khi subscribe hoặc assign một topic. Topic đang được subscribe chỉ được tự động tạo nếu broker cho phép thông qua cấu hình broker `auto.create.topics.enable`.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `auto.offset.reset`

Hành vi khi không có offset ban đầu trong Kafka, hoặc khi offset hiện tại không còn tồn tại trên server (ví dụ vì dữ liệu đó đã bị xoá):

- earliest: tự động đặt lại offset về offset sớm nhất
- latest: tự động đặt lại offset về offset mới nhất
- `by_duration:<duration>`: tự động đặt lại offset về thời điểm cách timestamp hiện tại một khoảng `<duration>` đã cấu hình. `<duration>` phải được chỉ định theo định dạng ISO8601 (PnDTnHnMn.nS). Không cho phép duration âm.
- none: ném exception cho consumer nếu không tìm thấy offset trước đó cho group của consumer
- giá trị khác: ném exception cho consumer.

Lưu ý rằng tăng số partition của một topic trong khi cấu hình này đang là `latest` có thể gây mất message một cách âm thầm: producer có thể bắt đầu ghi record vào một partition mới tạo trước khi consumer phát hiện ra nó, và `latest` đặt lại vị trí về log end offset, bỏ qua mọi record được produce trong khoảng trống phát hiện đó.

Để tránh điều này, nên dùng `by_duration:<duration>`. Khi một partition chưa có offset đã commit, `by_duration` xác định vị trí bắt đầu bằng cách tra cứu `ListOffsets` cho thời điểm `now() - duration`. Nếu timestamp đích sớm hơn thời điểm tạo partition, việc tra cứu trả về start offset của partition, đảm bảo các record được produce trong khoảng thời gian phát hiện vẫn được tiêu thụ. Hãy chọn duration đủ để bao phủ độ trễ phát hiện partition trong trường hợp xấu nhất của giao thức group đang dùng:

- Với giao thức group `consumer` (KIP-848), các partition mới được phân công sẽ được đẩy xuống ở lần heartbeat group tiếp theo, nên một giá trị ít nhất bằng `group.consumer.heartbeat.interval.ms` (mặc định server là 5000 ms) là đủ, ví dụ `by_duration:PT5S`.
- Với giao thức group `classic`, partition mới được phát hiện qua việc làm mới metadata định kỳ và một lần rebalance sau đó, nên duration phải vượt quá `metadata.max.age.ms` (mặc định client là 300000 ms) cộng với thời gian rebalance, ví dụ `by_duration:PT6M`.

Consumer có offset đã commit hợp lệ không bị ảnh hưởng. Việc reset chỉ áp dụng cho các partition có offset bị thiếu hoặc nằm ngoài phạm vi, nên `by_duration` không buộc các consumer hiện có phải đọc lại dữ liệu lịch sử khi khởi động lại.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `latest` |
| Giá trị hợp lệ | `[latest, earliest, none, by_duration:PnDTnHnMn.nS]` |
| Mức quan trọng | `medium` |

### `client.dns.lookup`

Điều khiển cách client dùng việc tra cứu DNS. Nếu đặt là `use_all_dns_ips`, client kết nối lần lượt tới từng địa chỉ IP được trả về cho đến khi thiết lập được kết nối thành công. Sau khi mất kết nối, IP tiếp theo sẽ được dùng. Khi đã dùng hết mọi IP một lượt, client phân giải lại (các) IP từ hostname (tuy nhiên cả JVM lẫn hệ điều hành đều cache kết quả tra cứu DNS). Nếu đặt là `resolve_canonical_bootstrap_servers_only`, mỗi địa chỉ bootstrap sẽ được phân giải thành một danh sách tên chuẩn (canonical name). Sau giai đoạn bootstrap, hành vi giống như `use_all_dns_ips`.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `use_all_dns_ips` |
| Giá trị hợp lệ | `[use_all_dns_ips, resolve_canonical_bootstrap_servers_only]` |
| Mức quan trọng | `medium` |

### `connections.max.idle.ms`

Đóng các kết nối nhàn rỗi (idle) sau số mili giây được chỉ định bởi cấu hình này.

| | |
|---|---|
| Kiểu | `long` |
| Mặc định | `540000 (9 minutes)` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `default.api.timeout.ms`

Chỉ định timeout (tính bằng mili giây) cho các API của client. Cấu hình này được dùng làm timeout mặc định cho mọi thao tác client không chỉ định tham số `timeout`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `60000 (1 minute)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `enable.auto.commit`

Nếu là true, offset của consumer sẽ được commit định kỳ ở chế độ nền (background).

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `exclude.internal.topics`

Có loại các topic nội bộ khớp với pattern đã subscribe ra khỏi subscription hay không. Luôn có thể subscribe tường minh vào một topic nội bộ.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `fetch.max.bytes`

Lượng dữ liệu tối đa mà server nên trả về cho một fetch request. Record được consumer fetch theo batch, và nếu record batch đầu tiên trong partition không rỗng đầu tiên của lần fetch lớn hơn giá trị này, record batch đó vẫn được trả về để đảm bảo consumer có thể tiếp tục tiến lên. Vì vậy, đây không phải giới hạn tối đa tuyệt đối. Kích thước record batch tối đa mà broker chấp nhận được định nghĩa qua `message.max.bytes` (cấu hình broker) hoặc `max.message.bytes` (cấu hình topic). Một fetch request gồm nhiều partition, và có một thiết lập khác điều khiển lượng dữ liệu trả về cho mỗi partition trong một fetch request — xem `max.partition.fetch.bytes`. Lưu ý rằng consumer thực hiện nhiều lần fetch song song.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `52428800 (50 mebibytes)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `medium` |

### `group.instance.id`

Định danh duy nhất của instance consumer do người dùng cuối cung cấp. Chỉ cho phép chuỗi không rỗng. Nếu được đặt, consumer được coi là thành viên tĩnh (static member), nghĩa là tại mọi thời điểm chỉ một instance với ID này được phép có mặt trong consumer group. Có thể kết hợp với session timeout lớn hơn để tránh rebalance group do mất khả dụng tạm thời (ví dụ khởi động lại process). Nếu không đặt, consumer sẽ tham gia group như thành viên động (dynamic member) — hành vi truyền thống.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | `non-empty string` |
| Mức quan trọng | `medium` |

### `group.remote.assignor`

Tên của assignor phía server cần dùng. Nếu không chỉ định, group coordinator sẽ chọn assignor đầu tiên được định nghĩa trong cấu hình broker group.consumer.assignors. Cấu hình này chỉ được áp dụng nếu `group.protocol` được đặt là "consumer".

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `null` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `isolation.level`

Điều khiển cách đọc các message được ghi theo transaction. Nếu đặt là `read_committed`, consumer.poll() chỉ trả về các message transaction đã được commit. Nếu đặt là `read_uncommitted` (mặc định), consumer.poll() sẽ trả về mọi message, kể cả message transaction đã bị huỷ (abort). Message không thuộc transaction luôn được trả về ở cả hai chế độ.

Message luôn được trả về theo thứ tự offset. Do đó, ở chế độ `read_committed`, consumer.poll() chỉ trả về message cho đến last stable offset (LSO) — offset nhỏ hơn một đơn vị so với offset của transaction đang mở đầu tiên. Cụ thể, mọi message xuất hiện sau các message thuộc transaction đang diễn ra sẽ bị giữ lại cho đến khi transaction liên quan hoàn tất. Kết quả là consumer `read_committed` sẽ không thể đọc tới high watermark khi có transaction đang diễn ra.

Hơn nữa, ở chế độ `read_committed`, method seekToEnd sẽ trả về LSO.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `read_uncommitted` |
| Giá trị hợp lệ | `[read_committed, read_uncommitted]` |
| Mức quan trọng | `medium` |

### `max.poll.interval.ms`

Độ trễ tối đa giữa các lần gọi poll() khi dùng cơ chế quản lý consumer group. Giá trị này đặt giới hạn trên cho khoảng thời gian consumer có thể nhàn rỗi trước khi fetch thêm record. Nếu poll() không được gọi trước khi timeout này hết hạn, consumer được coi là đã lỗi và group sẽ rebalance để phân công lại các partition cho thành viên khác. Với consumer dùng `group.instance.id` khác null mà chạm tới timeout này, partition sẽ không được phân công lại ngay. Thay vào đó, consumer sẽ ngừng gửi heartbeat, và partition sẽ được phân công lại sau khi session timeout hết hạn (được định nghĩa bởi cấu hình client `session.timeout.ms` nếu dùng giao thức rebalance Classic, hoặc bởi cấu hình broker `group.consumer.session.timeout.ms` nếu dùng giao thức Consumer). Điều này giống hành vi của một static consumer đã tắt. Ở Classic consumer, `connections.max.idle.ms` nên được đặt lớn hơn hoặc bằng timeout này để tránh đóng kết nối tới group coordinator trong lúc đang rebalance. Điều này đặc biệt quan trọng với các group lớn, nơi một lần rebalance có thể mất nhiều thời gian hơn để hoàn tất trong khi coordinator chờ mọi thành viên tham gia lại.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `300000 (5 minutes)` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `max.poll.records`

Số record tối đa được trả về trong một lần gọi poll(). Lưu ý rằng `max.poll.records` không ảnh hưởng tới hành vi fetch bên dưới. Consumer sẽ cache các record từ mỗi fetch request và trả về chúng dần dần qua mỗi lần poll.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `500` |
| Giá trị hợp lệ | `[1,...]` |
| Mức quan trọng | `medium` |

### `partition.assignment.strategy`

Danh sách tên class hoặc kiểu class, sắp theo thứ tự ưu tiên, của các chiến lược phân công partition được hỗ trợ mà client sẽ dùng để phân chia quyền sở hữu partition giữa các instance consumer khi dùng cơ chế quản lý group. Các tuỳ chọn có sẵn:

- `org.apache.kafka.clients.consumer.RangeAssignor`: Phân công partition theo từng topic.
- `org.apache.kafka.clients.consumer.RoundRobinAssignor`: Phân công partition cho các consumer theo kiểu xoay vòng (round-robin).
- `org.apache.kafka.clients.consumer.StickyAssignor`: Đảm bảo một phân công cân bằng tối đa, đồng thời giữ lại càng nhiều phân công partition hiện có càng tốt.
- `org.apache.kafka.clients.consumer.CooperativeStickyAssignor`: Theo cùng logic của StickyAssignor, nhưng cho phép rebalance hợp tác (cooperative rebalancing).

Assignor mặc định là [RangeAssignor, CooperativeStickyAssignor]: mặc định sẽ dùng RangeAssignor, nhưng cho phép nâng cấp lên CooperativeStickyAssignor chỉ với một lần rolling bounce duy nhất để xoá RangeAssignor khỏi danh sách.

Hiện thực interface `org.apache.kafka.clients.consumer.ConsumerPartitionAssignor` cho phép bạn cắm (plug in) một chiến lược phân công tuỳ chỉnh.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `class org.apache.kafka.clients.consumer.RangeAssignor,class org.apache.kafka.clients.consumer.CooperativeStickyAssignor` |
| Giá trị hợp lệ | |
| Mức quan trọng | `medium` |

### `receive.buffer.bytes`

Kích thước buffer nhận TCP (SO_RCVBUF) dùng khi đọc dữ liệu. Nếu giá trị là -1, giá trị mặc định của hệ điều hành sẽ được dùng.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `65536 (64 kibibytes)` |
| Giá trị hợp lệ | `[-1,...]` |
| Mức quan trọng | `medium` |

### `request.timeout.ms`

Cấu hình này điều khiển thời gian tối đa client chờ phản hồi của một request. Nếu không nhận được phản hồi trước khi hết timeout, client sẽ gửi lại request nếu cần, hoặc đánh dấu request thất bại nếu đã hết số lần thử lại.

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

### `share.acknowledgement.mode`

Điều khiển chế độ xác nhận (acknowledgement mode) của share consumer. Nếu đặt là `implicit`, chế độ xác nhận của consumer là ngầm định và nó không được dùng `org.apache.kafka.clients.consumer.ShareConsumer.acknowledge()` để xác nhận việc giao record. Thay vào đó, việc giao được xác nhận ngầm ở lần gọi poll hoặc commit tiếp theo. Nếu đặt là `explicit`, chế độ xác nhận của consumer là tường minh và nó phải dùng `org.apache.kafka.clients.consumer.ShareConsumer.acknowledge()` để xác nhận việc giao record.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `implicit` |
| Giá trị hợp lệ | `[implicit, explicit]` |
| Mức quan trọng | `medium` |

### `share.acquire.mode`

Điều khiển chế độ nhận (acquire mode) của share consumer. Nếu đặt là `record_limit`, số record trả về trong mỗi lần poll() sẽ không vượt quá giá trị `max.poll.records`. Nếu đặt là `batch_optimized`, số record trả về trong mỗi lần gọi poll() có thể vượt quá `max.poll.records` để khớp với ranh giới batch nhằm tối ưu.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `BATCH_OPTIMIZED` |
| Giá trị hợp lệ | `[batch_optimized, record_limit]` |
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

### `auto.commit.interval.ms`

Tần suất, tính bằng mili giây, mà offset của consumer được tự động commit lên Kafka nếu `enable.auto.commit` được đặt là `true`.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `5000 (5 seconds)` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `check.crcs`

Tự động kiểm tra CRC32 của các record được tiêu thụ. Điều này đảm bảo message không bị hỏng khi truyền trên mạng hoặc khi lưu trên đĩa. Việc kiểm tra này thêm một chút overhead, nên có thể tắt trong các trường hợp cần hiệu năng cực cao.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `client.id`

Một chuỗi id gửi tới server khi thực hiện request. Mục đích là để có thể truy vết nguồn gốc request vượt ra ngoài ip/port, bằng cách cho phép đưa tên ứng dụng logic vào log request phía server.

| | |
|---|---|
| Kiểu | `string` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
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

### `enable.metrics.push`

Có bật việc đẩy (push) metrics của client lên cluster hay không, nếu cluster có một client metrics subscription khớp với client này.

| | |
|---|---|
| Kiểu | `boolean` |
| Mặc định | `true` |
| Giá trị hợp lệ | |
| Mức quan trọng | `low` |

### `fetch.max.wait.ms`

Thời gian tối đa server sẽ chặn (block) trước khi trả lời fetch request khi chưa có đủ dữ liệu để đáp ứng ngay yêu cầu của fetch.min.bytes. Cấu hình này chỉ dùng cho việc fetch log local. Để tinh chỉnh thời gian chờ tối đa khi fetch từ remote, hãy xem cấu hình broker 'remote.fetch.max.wait.ms'.

| | |
|---|---|
| Kiểu | `int` |
| Mặc định | `500` |
| Giá trị hợp lệ | `[0,...]` |
| Mức quan trọng | `low` |

### `interceptor.classes`

Danh sách các class dùng làm interceptor. Hiện thực interface `org.apache.kafka.clients.consumer.ConsumerInterceptor` cho phép bạn chặn (và có thể sửa đổi) các record mà consumer nhận được. Mặc định không có interceptor nào.

| | |
|---|---|
| Kiểu | `list` |
| Mặc định | `""` |
| Giá trị hợp lệ | |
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

---

Trang trước: [Cấu hình Producer](04-producer-configs.md) · Trang tiếp theo: [Cấu hình Kafka Connect](06-kafka-connect-configs.md)
