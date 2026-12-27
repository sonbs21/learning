# Giao thức (Protocol)

> Giao thức truyền thông của Kafka, định dạng request, phiên bản API và chi tiết hiện thực client.
>
> Nguồn: <https://kafka.apache.org/44/design/protocol/> (Apache Kafka 4.4, Apache License 2.0)

> **Ghi chú của người dịch:** Trang gốc nhúng bốn bảng sinh tự động. Ba bảng (kiểu dữ liệu nguyên thuỷ, mã lỗi, API key) được chuyển và dịch bên dưới. Bảng thứ tư — ngữ pháp BNF chi tiết của từng request/response (khoảng 6000 dòng, bản chất là đặc tả dạng code) — không được chép vào đây; xem bản gốc tại mục [The Messages](https://kafka.apache.org/44/design/protocol/#The_Messages) hoặc <https://kafka.apache.org/44/generated/protocol_messages.html>.

## Hướng dẫn giao thức Kafka (Kafka protocol guide)

Tài liệu này đề cập tới giao thức truyền trên dây (wire protocol) được hiện thực trong Kafka. Mục đích là cung cấp một hướng dẫn dễ đọc về giao thức, bao gồm các request có sẵn, định dạng nhị phân của chúng, và cách dùng đúng để hiện thực một client. Tài liệu này giả định bạn đã hiểu thiết kế cơ bản và thuật ngữ được mô tả [tại đây](https://kafka.apache.org/documentation.html#design).

## Kiến thức nền (Preliminaries)

### Mạng (Network)

Kafka dùng một giao thức nhị phân qua TCP. Giao thức định nghĩa mọi API dưới dạng các cặp message request–response. Mọi message đều được phân tách theo kích thước và được tạo từ các kiểu nguyên thuỷ được mô tả bên dưới.

Client khởi tạo một kết nối socket, rồi ghi một chuỗi message request và đọc lại các message response tương ứng. Không cần bắt tay (handshake) khi kết nối hay ngắt kết nối. TCP hoạt động tốt hơn nếu bạn duy trì các kết nối lâu dài dùng cho nhiều request để phân bổ chi phí bắt tay TCP, nhưng ngoài chi phí này ra, việc kết nối khá rẻ.

Client nhiều khả năng sẽ cần duy trì kết nối tới nhiều broker, vì dữ liệu được phân partition và client cần nói chuyện với server đang giữ dữ liệu của mình. Tuy nhiên, nói chung không cần duy trì nhiều kết nối tới cùng một broker từ một instance client (tức connection pooling).

Server đảm bảo rằng trên một kết nối TCP, request sẽ được xử lý theo thứ tự chúng được gửi, và response cũng trả về theo thứ tự đó. Việc xử lý request của broker chỉ cho phép một request đang xử lý (in-flight) trên mỗi kết nối để đảm bảo thứ tự này. Lưu ý rằng client có thể (và lý tưởng là nên) dùng IO không chặn (non-blocking) để hiện thực pipelining request và đạt throughput cao hơn, tức là client có thể gửi request ngay cả khi đang chờ response của các request trước, vì các request đang chờ sẽ được đệm trong socket buffer của hệ điều hành bên dưới. Mọi request đều do client khởi tạo, và dẫn tới một message response tương ứng từ server, trừ khi có ghi chú khác.

Server có một giới hạn tối đa có thể cấu hình cho kích thước request, và mọi request vượt quá giới hạn này sẽ khiến socket bị ngắt kết nối.

### Phân partition và bootstrap (Partitioning and bootstrapping)

Kafka là một hệ thống phân partition, nên không phải server nào cũng có toàn bộ tập dữ liệu. Thay vào đó, nhớ rằng topic được chia thành một số partition định trước, P, và mỗi partition được replicate với một replication factor, N. Bản thân các topic partition chỉ là các "commit log" có thứ tự, được đánh số 0, 1, ..., P-1.

Mọi hệ thống kiểu này đều có câu hỏi: một phần dữ liệu cụ thể được gán cho partition nào. Kafka client trực tiếp kiểm soát việc gán này; bản thân broker không áp đặt ngữ nghĩa nào về việc message nào nên được publish vào partition nào. Thay vào đó, để publish message, client gửi message trực tiếp tới một partition cụ thể, và khi fetch message thì fetch từ một partition cụ thể. Nếu hai client muốn dùng cùng một sơ đồ phân partition, chúng phải dùng cùng một phương pháp để tính ánh xạ từ key sang partition.

Các request publish hoặc fetch dữ liệu này phải được gửi tới broker đang là leader của partition tương ứng. Điều kiện này được broker áp đặt, nên một request cho một partition gửi nhầm broker sẽ nhận mã lỗi NotLeaderForPartition (mô tả bên dưới).

Làm sao client biết có những topic nào, chúng có những partition nào, và broker nào đang host các partition đó, để định hướng request tới đúng host? Thông tin này thay đổi động, nên bạn không thể chỉ cấu hình cho mỗi client một file ánh xạ tĩnh. Thay vào đó, mọi Kafka broker đều có thể trả lời một metadata request mô tả trạng thái hiện tại của cluster: có những topic nào, các topic đó có những partition nào, broker nào là leader của các partition đó, và thông tin host, port của các broker này.

Nói cách khác, client cần tìm được bằng cách nào đó một broker, và broker đó sẽ cho client biết về mọi broker khác đang tồn tại cùng những partition chúng host. Bản thân broker đầu tiên này cũng có thể bị down, nên thực hành tốt nhất cho một hiện thực client là nhận một danh sách hai hoặc ba URL để bootstrap. Người dùng sau đó có thể chọn dùng một load balancer, hoặc chỉ cấu hình tĩnh hai hoặc ba Kafka host trong client.

Client không cần liên tục poll để xem cluster có thay đổi không; nó có thể fetch metadata một lần khi được khởi tạo, rồi cache metadata đó cho đến khi nhận được lỗi cho biết metadata đã lỗi thời. Lỗi này có thể đến dưới hai dạng: (1) một lỗi socket cho biết client không thể giao tiếp với một broker cụ thể, (2) một mã lỗi trong response cho biết broker này không còn host partition mà dữ liệu được yêu cầu.

1. Duyệt lần lượt qua một danh sách URL Kafka "bootstrap" cho đến khi tìm được một URL kết nối được. Fetch metadata của cluster.
2. Xử lý các request fetch hoặc produce, định hướng chúng tới broker phù hợp dựa trên topic/partition mà chúng gửi tới hoặc fetch từ.
3. Nếu nhận được lỗi phù hợp, làm mới metadata và thử lại.

### Chiến lược phân partition (Partitioning Strategies)

Như đã nói ở trên, việc gán message vào partition là điều mà client produce kiểm soát. Vậy chức năng này nên được cung cấp cho người dùng cuối như thế nào?

Phân partition thực sự phục vụ hai mục đích trong Kafka:

1. Cân bằng dữ liệu và tải request giữa các broker
2. Là cách chia việc xử lý giữa các process consumer, đồng thời cho phép state local và giữ thứ tự bên trong partition. Chúng tôi gọi đây là phân partition theo ngữ nghĩa (semantic partitioning).

Với một trường hợp sử dụng cụ thể, bạn có thể chỉ quan tâm tới một trong hai mục đích này, hoặc cả hai.

Để đạt cân bằng tải đơn giản, một cách đơn giản là client phân phối request xoay vòng (round robin) giữa mọi broker. Một lựa chọn khác, trong môi trường có nhiều producer hơn broker rất nhiều, là để mỗi client chọn ngẫu nhiên một partition duy nhất và publish vào đó. Chiến lược sau này sẽ cho ra ít kết nối TCP hơn nhiều.

Phân partition theo ngữ nghĩa nghĩa là dùng một key nào đó trong message để gán message vào partition. Ví dụ, nếu bạn đang xử lý một luồng message click, bạn có thể muốn phân partition luồng theo user id, để mọi dữ liệu của một user cụ thể đi tới một consumer duy nhất. Để làm được điều này, client có thể lấy key gắn với message và dùng một giá trị băm (hash) của key này để chọn partition sẽ giao message tới.

### Gom batch (Batching)

API của chúng tôi khuyến khích gom các thứ nhỏ lại với nhau để tăng hiệu quả. Chúng tôi nhận thấy đây là một lợi thế hiệu năng rất đáng kể. Cả API gửi message lẫn API fetch message đều luôn làm việc với một chuỗi message thay vì một message đơn lẻ, để khuyến khích điều này. Một client thông minh có thể tận dụng điều này và hỗ trợ chế độ "bất đồng bộ", trong đó nó gom các message được gửi riêng lẻ lại và gửi thành các cụm lớn hơn. Chúng tôi còn đi xa hơn và cho phép gom batch trên nhiều topic và partition, nên một produce request có thể chứa dữ liệu để append vào nhiều partition, và một fetch request có thể kéo dữ liệu từ nhiều partition cùng lúc.

Người hiện thực client có thể chọn bỏ qua điều này và gửi từng thứ một nếu muốn.

### Tương thích (Compatibility)

Kafka có chính sách tương thích client "hai chiều". Nói cách khác, client mới có thể nói chuyện với server cũ, và client cũ có thể nói chuyện với server mới. Điều này cho phép người dùng nâng cấp client hoặc server mà không bị gián đoạn dịch vụ.

Vì giao thức Kafka đã thay đổi theo thời gian, client và server cần thống nhất về schema của message mà chúng gửi qua dây. Việc này được thực hiện qua cơ chế đánh phiên bản API (API versioning).

Trước mỗi request được gửi, client gửi API key và API version. Hai số 16-bit này, khi kết hợp lại, định danh duy nhất schema của message theo sau.

Ý định là client sẽ hỗ trợ một khoảng phiên bản API. Khi giao tiếp với một broker cụ thể, client nên dùng phiên bản API cao nhất mà cả hai bên cùng hỗ trợ, và ghi rõ phiên bản này trong request của mình.

Server sẽ từ chối các request có phiên bản nó không hỗ trợ, và sẽ luôn phản hồi client với đúng định dạng giao thức mà client mong đợi dựa trên phiên bản ghi trong request. Lộ trình nâng cấp dự kiến là các tính năng mới trước tiên được triển khai trên server (với các client cũ chưa dùng tới chúng), rồi khi các client mới hơn được triển khai, các tính năng mới này sẽ dần được tận dụng. Lưu ý có một trường hợp ngoại lệ khi lấy các phiên bản API được hỗ trợ, trong đó server có thể phản hồi với một phiên bản khác.

Lưu ý rằng [tagged field của KIP-482](https://cwiki.apache.org/confluence/x/OhMyBw) có thể được thêm vào request mà không cần tăng số phiên bản. Điều này cung cấp thêm một cách để phát triển schema message mà không phá vỡ tính tương thích. Tagged field không chiếm dung lượng nào khi field không được đặt. Vì vậy, nếu một field hiếm khi được dùng, biến nó thành tagged field sẽ hiệu quả hơn là đưa vào schema bắt buộc. Tuy nhiên, tagged field bị bỏ qua bởi những bên nhận không biết về chúng, điều này có thể gây khó khăn nếu đó không phải hành vi bên gửi mong muốn. Trong những trường hợp như vậy, tăng phiên bản có thể phù hợp hơn.

### Lấy các phiên bản API được hỗ trợ (Retrieving Supported API versions)

Để làm việc với nhiều phiên bản broker, client cần biết broker hỗ trợ những phiên bản nào của các API. Broker cung cấp thông tin này từ 0.10.0.0, như được mô tả trong [KIP-35](https://cwiki.apache.org/confluence/x/KK6nAw). Client nên dùng thông tin về các phiên bản API được hỗ trợ để chọn phiên bản API cao nhất mà cả client và broker cùng hỗ trợ. Nếu không có phiên bản nào như vậy, cần báo lỗi cho người dùng.

Client có thể dùng trình tự sau để lấy các phiên bản API được hỗ trợ từ broker:

1. Client gửi `ApiVersionsRequest` tới broker sau khi đã thiết lập kết nối với broker. Nếu bật SSL, việc này diễn ra sau khi kết nối SSL đã được thiết lập.
2. Khi nhận `ApiVersionsRequest`, broker trả về danh sách đầy đủ các ApiKey và phiên bản nó hỗ trợ, bất kể trạng thái xác thực hiện tại (ví dụ, trước khi xác thực SASL trên một SASL listener; lưu ý rằng không request giao thức Kafka nào có thể diễn ra trên SSL listener trước khi SSL handshake hoàn tất). Nếu việc này bị coi là làm lộ thông tin về phiên bản broker, một cách khắc phục là dùng SSL với xác thực client, vốn được thực hiện ở giai đoạn sớm hơn của kết nối, khi `ApiVersionRequest` chưa khả dụng. Cũng lưu ý rằng các broker phiên bản cũ hơn 0.10.0.0 không hỗ trợ API này, và sẽ bỏ qua request hoặc đóng kết nối khi nhận request. Cũng lưu ý rằng nếu phiên bản `ApiVersionsRequest` của client không được broker hỗ trợ (client mới hơn), và broker có phiên bản 2.4.0 trở lên, broker sẽ phản hồi bằng một ApiVersionsResponse phiên bản 0 với mã lỗi `UNSUPPORTED_VERSION` và trường `api_versions` chứa phiên bản được hỗ trợ của `ApiVersionsRequest`. Khi đó client sẽ tự thử lại, gửi một `ApiVersionsRequest` khác với phiên bản cao nhất mà cả client và broker cùng hỗ trợ. Xem [KIP-511: Collect and Expose Client's Name and Version in the Brokers](https://cwiki.apache.org/confluence/x/qRJ4Bw).
3. Nếu cả broker và client cùng hỗ trợ nhiều phiên bản của một API, client nên dùng phiên bản mới nhất mà broker và chính nó cùng hỗ trợ.
4. Việc deprecate một phiên bản giao thức được thực hiện bằng cách đánh dấu phiên bản API đó là deprecated trong tài liệu giao thức.
5. Các phiên bản API được hỗ trợ lấy từ broker chỉ có hiệu lực trên kết nối mà thông tin đó được lấy. Khi ngắt kết nối, client nên lấy lại thông tin từ broker, vì trong lúc đó broker có thể đã được nâng cấp/hạ cấp.

### Trình tự xác thực SASL (SASL Authentication Sequence)

Trình tự sau được dùng cho xác thực SASL:

1. Client có thể gửi `ApiVersionsRequest` của Kafka để lấy các khoảng phiên bản request mà broker hỗ trợ. Bước này là tuỳ chọn.
2. Client gửi `SaslHandshakeRequest` của Kafka chứa SASL mechanism dùng để xác thực. Nếu mechanism được yêu cầu không được bật trên server, server phản hồi với danh sách các mechanism được hỗ trợ và đóng kết nối của client. Nếu mechanism được bật trên server, server gửi một response thành công và tiếp tục xác thực SASL.
3. Bây giờ việc xác thực SASL thực sự được thực hiện. Nếu `SaslHandshakeRequest` là phiên bản v0, một chuỗi token SASL của client và server tương ứng với mechanism được gửi dưới dạng các gói tin mờ (opaque) mà không bọc message trong header giao thức Kafka. Nếu `SaslHandshakeRequest` là phiên bản v1, request/response `SaslAuthenticate` được dùng, trong đó các token SASL thực sự được bọc trong giao thức Kafka. Mã lỗi trong message cuối cùng từ broker sẽ cho biết xác thực thành công hay thất bại.
4. Nếu xác thực thành công, các gói tin tiếp theo được xử lý như các request API Kafka. Ngược lại, kết nối của client bị đóng.

Để tương thích với client 0.9.0.x, gói tin đầu tiên server nhận được sẽ được xử lý như một token client SASL/GSSAPI nếu nó không phải một request Kafka hợp lệ. Xác thực SASL/GSSAPI được thực hiện bắt đầu từ gói tin này, bỏ qua hai bước đầu ở trên.

## Giao thức (The Protocol)

### Các kiểu nguyên thuỷ của giao thức (Protocol Primitive Types)

Giao thức được xây dựng từ các kiểu nguyên thuỷ sau.

| Kiểu (Type) | Mô tả |
|---|---|
| BOOLEAN | Biểu diễn một giá trị boolean trong một byte. Các giá trị 0 và 1 lần lượt biểu diễn false và true. Khi đọc giá trị boolean, mọi giá trị khác 0 đều được coi là true. |
| INT8 | Biểu diễn một số nguyên trong khoảng từ -2^7 đến 2^7-1, tính cả hai đầu. |
| INT16 | Biểu diễn một số nguyên trong khoảng từ -2^15 đến 2^15-1, tính cả hai đầu. Giá trị được mã hoá bằng hai byte theo thứ tự byte mạng (big-endian). |
| INT32 | Biểu diễn một số nguyên trong khoảng từ -2^31 đến 2^31-1, tính cả hai đầu. Giá trị được mã hoá bằng bốn byte theo thứ tự byte mạng (big-endian). |
| INT64 | Biểu diễn một số nguyên trong khoảng từ -2^63 đến 2^63-1, tính cả hai đầu. Giá trị được mã hoá bằng tám byte theo thứ tự byte mạng (big-endian). |
| UINT16 | Biểu diễn một số nguyên trong khoảng từ 0 đến 65535, tính cả hai đầu. Giá trị được mã hoá bằng hai byte theo thứ tự byte mạng (big-endian). |
| UINT32 | Biểu diễn một số nguyên trong khoảng từ 0 đến 2^32-1, tính cả hai đầu. Giá trị được mã hoá bằng bốn byte theo thứ tự byte mạng (big-endian). |
| VARINT | Biểu diễn một số nguyên trong khoảng từ -2^31 đến 2^31-1, tính cả hai đầu. Việc mã hoá theo kiểu zig-zag độ dài thay đổi của [Google Protocol Buffers](https://code.google.com/apis/protocolbuffers/docs/encoding.html). |
| VARLONG | Biểu diễn một số nguyên trong khoảng từ -2^63 đến 2^63-1, tính cả hai đầu. Việc mã hoá theo kiểu zig-zag độ dài thay đổi của [Google Protocol Buffers](https://code.google.com/apis/protocolbuffers/docs/encoding.html). |
| UUID | Biểu diễn một định danh duy nhất toàn cục (Uuid) loại 4, bất biến. Giá trị được mã hoá bằng mười sáu byte theo thứ tự byte mạng (big-endian). |
| FLOAT64 | Biểu diễn một giá trị IEEE 754 định dạng 64-bit độ chính xác kép. Giá trị được mã hoá bằng tám byte theo thứ tự byte mạng (big-endian). |
| STRING | Biểu diễn một chuỗi ký tự. Đầu tiên là độ dài N dưới dạng INT16. Tiếp theo là N byte mã hoá UTF-8 của chuỗi ký tự. Độ dài không được âm. |
| COMPACT_STRING | Biểu diễn một chuỗi ký tự. Đầu tiên là độ dài N + 1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N byte mã hoá UTF-8 của chuỗi ký tự. |
| NULLABLE_STRING | Biểu diễn một chuỗi ký tự hoặc null. Với chuỗi khác null, đầu tiên là độ dài N dưới dạng INT16, tiếp theo là N byte mã hoá UTF-8 của chuỗi ký tự. Giá trị null được mã hoá với độ dài -1 và không có byte nào theo sau. |
| COMPACT_NULLABLE_STRING | Biểu diễn một chuỗi ký tự. Đầu tiên là độ dài N + 1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N byte mã hoá UTF-8 của chuỗi ký tự. Chuỗi null được biểu diễn với độ dài 0. |
| BYTES | Biểu diễn một chuỗi byte thô. Đầu tiên là độ dài N dưới dạng INT32. Tiếp theo là N byte. |
| COMPACT_BYTES | Biểu diễn một chuỗi byte thô. Đầu tiên là độ dài N+1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N byte. |
| NULLABLE_BYTES | Biểu diễn một chuỗi byte thô hoặc null. Với giá trị khác null, đầu tiên là độ dài N dưới dạng INT32, tiếp theo là N byte. Giá trị null được mã hoá với độ dài -1 và không có byte nào theo sau. |
| COMPACT_NULLABLE_BYTES | Biểu diễn một chuỗi byte thô. Đầu tiên là độ dài N+1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N byte. Object null được biểu diễn với độ dài 0. |
| RECORDS | Biểu diễn một chuỗi Kafka record dưới dạng BYTES. Để biết mô tả chi tiết về record, xem [Message Sets](https://kafka.apache.org/documentation/#messageformat). |
| COMPACT_RECORDS | Biểu diễn một chuỗi Kafka record dưới dạng COMPACT_BYTES. Để biết mô tả chi tiết về record, xem [Message Sets](https://kafka.apache.org/documentation/#messageformat). |
| NULLABLE_RECORDS | Biểu diễn một chuỗi Kafka record dưới dạng NULLABLE_BYTES. Để biết mô tả chi tiết về record, xem [Message Sets](https://kafka.apache.org/documentation/#messageformat). |
| COMPACT_NULLABLE_RECORDS | Biểu diễn một chuỗi Kafka record dưới dạng COMPACT_NULLABLE_BYTES. Để biết mô tả chi tiết về record, xem [Message Sets](https://kafka.apache.org/documentation/#messageformat). |
| ARRAY | Biểu diễn một chuỗi object có kiểu T cho trước. Kiểu T có thể là kiểu nguyên thuỷ (ví dụ STRING) hoặc một structure. Đầu tiên là độ dài N dưới dạng INT32. Tiếp theo là N instance kiểu T. Trong tài liệu giao thức, một mảng các instance kiểu T được ký hiệu là [T]. |
| COMPACT_ARRAY | Biểu diễn một chuỗi object có kiểu T cho trước. Kiểu T có thể là kiểu nguyên thuỷ (ví dụ STRING) hoặc một structure. Đầu tiên là độ dài N + 1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N instance kiểu T. Trong tài liệu giao thức, một mảng compact các instance kiểu T được ký hiệu là (T). |
| NULLABLE_ARRAY | Biểu diễn một chuỗi object có kiểu T cho trước. Kiểu T có thể là kiểu nguyên thuỷ (ví dụ STRING) hoặc một structure. Đầu tiên là độ dài N dưới dạng INT32. Tiếp theo là N instance kiểu T. Mảng null được biểu diễn với độ dài -1. Trong tài liệu giao thức, một mảng nullable các instance kiểu T được ký hiệu là ?[T]. |
| COMPACT_NULLABLE_ARRAY | Biểu diễn một chuỗi object có kiểu T cho trước. Kiểu T có thể là kiểu nguyên thuỷ (ví dụ STRING) hoặc một structure. Đầu tiên là độ dài N + 1 dưới dạng UNSIGNED_VARINT. Tiếp theo là N instance kiểu T. Mảng null được biểu diễn với độ dài 0. Trong tài liệu giao thức, một mảng compact nullable các instance kiểu T được ký hiệu là ?(T). |
| STRUCT | Một struct được đặt tên bằng một chuỗi viết hoa chữ cái đầu và gồm một hoặc nhiều field. Nó biểu diễn một object phức hợp, được mã hoá bằng cách serialize từng field theo thứ tự chúng được định nghĩa. Trong tài liệu giao thức, một struct chứa nhiều field được bao trong { và }. |
| NULLABLE_STRUCT | Một nullable struct được đặt tên bằng một chuỗi viết hoa chữ cái đầu và gồm một hoặc nhiều field. Nó biểu diễn một object phức hợp hoặc null. Với giá trị khác null, byte đầu tiên có giá trị 1, tiếp theo là phần serialize của từng field theo thứ tự chúng được định nghĩa. Giá trị null được mã hoá thành một byte có giá trị -1 và không có byte nào theo sau. Trong tài liệu giao thức, một nullable struct chứa nhiều field được bao trong ?{ và }. |

Các phiên bản message được đánh dấu là flexible dùng mã hoá compact cho các field có độ dài thay đổi. Cụ thể, mảng dùng `COMPACT_ARRAY` thay vì `ARRAY`; chuỗi và mảng byte cũng dùng các kiểu `COMPACT_*` tương ứng. Mã hoá compact lưu độ dài dưới dạng số nguyên không dấu độ dài thay đổi, thay vì số nguyên độ rộng cố định. Các phiên bản flexible cũng có thêm một phần tagged-field ở cuối mỗi thành phần request và response.

### Lưu ý khi đọc ngữ pháp định dạng request (Notes on reading the request format grammars)

Các [BNF](https://en.wikipedia.org/wiki/Backus%E2%80%93Naur_Form) bên dưới đưa ra một ngữ pháp phi ngữ cảnh chính xác cho định dạng nhị phân của request và response. BNF được cố ý viết không gọn để đặt các tên dễ đọc cho con người. Như thường lệ trong BNF, một chuỗi các luật sinh (production) biểu thị phép nối. Khi có nhiều luật sinh khả dĩ, chúng được phân tách bằng '|' và có thể được bao trong ngoặc đơn để nhóm lại. Định nghĩa cấp cao nhất luôn được đưa ra trước, và các phần con tiếp theo được thụt lề.

### Cấu trúc chung của request và response (Common Request and Response Structure)

Mọi request và response đều bắt nguồn từ ngữ pháp sau, sẽ được mô tả dần trong phần còn lại của tài liệu này:

```text
RequestOrResponse => Size (RequestMessage | ResponseMessage)
  Size => int32
```

| Field | Mô tả |
|---|---|
| message_size | Field message_size cho biết kích thước, tính bằng byte, của message request hoặc response theo sau. Client có thể đọc request bằng cách trước tiên đọc kích thước 4 byte này dưới dạng số nguyên N, rồi đọc và phân tích N byte tiếp theo của request. |

### Header của request và response (Request and Response Headers)

Các phiên bản request và response khác nhau yêu cầu các phiên bản header tương ứng khác nhau. Các phiên bản header này được chỉ định bên dưới cùng với mô tả message của API.

### Record Batch

Mô tả về định dạng record batch có [tại đây](https://kafka.apache.org/documentation/#recordbatch).

## Hằng số (Constants)

### Mã lỗi (Error Codes)

Chúng tôi dùng mã số để cho biết vấn đề gì đã xảy ra trên server. Client có thể chuyển các mã này thành exception hoặc bất kỳ cơ chế xử lý lỗi phù hợp nào trong ngôn ngữ của client. Dưới đây là bảng các mã lỗi hiện đang được dùng:

| Lỗi (Error) | Mã (Code) | Có thể thử lại (Retriable) | Mô tả |
|---|---|---|---|
| UNKNOWN_SERVER_ERROR | -1 | False | Server gặp lỗi không mong đợi khi xử lý request. |
| NONE | 0 | False |  |
| OFFSET_OUT_OF_RANGE | 1 | False | Offset được yêu cầu không nằm trong phạm vi offset mà server đang duy trì. |
| CORRUPT_MESSAGE | 2 | True | Message này không qua được kiểm tra CRC checksum, vượt quá kích thước hợp lệ, có key null trong một topic compacted, hoặc bị hỏng theo cách khác. |
| UNKNOWN_TOPIC_OR_PARTITION | 3 | True | Server này không host topic-partition này. |
| INVALID_FETCH_SIZE | 4 | False | Kích thước fetch được yêu cầu không hợp lệ. |
| LEADER_NOT_AVAILABLE | 5 | True | Không có leader cho topic-partition này vì đang trong quá trình bầu leader. |
| NOT_LEADER_OR_FOLLOWER | 6 | True | Với các request chỉ dành cho leader, lỗi này cho biết broker không phải leader hiện tại. Với các request dành cho bất kỳ replica nào, lỗi này cho biết broker không phải là replica của topic partition. |
| REQUEST_TIMED_OUT | 7 | True | Request bị timeout. |
| BROKER_NOT_AVAILABLE | 8 | False | Broker không khả dụng. |
| REPLICA_NOT_AVAILABLE | 9 | True | Replica không khả dụng cho topic-partition được yêu cầu. Request Produce/Fetch và các request khác chỉ dành cho leader hoặc follower sẽ trả về NOT_LEADER_OR_FOLLOWER nếu broker không phải là replica của topic-partition. |
| MESSAGE_TOO_LARGE | 10 | False | Request chứa một message lớn hơn kích thước message tối đa mà server chấp nhận. |
| STALE_CONTROLLER_EPOCH | 11 | False | Controller đã chuyển sang broker khác. |
| OFFSET_METADATA_TOO_LARGE | 12 | False | Trường metadata của offset request quá lớn. |
| NETWORK_EXCEPTION | 13 | True | Server ngắt kết nối trước khi nhận được phản hồi. |
| COORDINATOR_LOAD_IN_PROGRESS | 14 | True | Coordinator đang nạp dữ liệu nên không thể xử lý request. |
| COORDINATOR_NOT_AVAILABLE | 15 | True | Coordinator không khả dụng. |
| NOT_COORDINATOR | 16 | True | Đây không phải coordinator đúng. |
| INVALID_TOPIC_EXCEPTION | 17 | False | Request cố thực hiện thao tác trên một topic không hợp lệ. |
| RECORD_LIST_TOO_LARGE | 18 | False | Request chứa message batch lớn hơn kích thước segment đã cấu hình trên server. |
| NOT_ENOUGH_REPLICAS | 19 | True | Message bị từ chối vì số in-sync replica ít hơn mức yêu cầu. |
| NOT_ENOUGH_REPLICAS_AFTER_APPEND | 20 | True | Message đã được ghi vào log, nhưng vào ít in-sync replica hơn mức yêu cầu. |
| INVALID_REQUIRED_ACKS | 21 | False | Produce request chỉ định giá trị không hợp lệ cho required acks. |
| ILLEGAL_GENERATION | 22 | False | Generation id của group được chỉ định không hợp lệ. |
| INCONSISTENT_GROUP_PROTOCOL | 23 | False | Các giao thức mà thành viên group hỗ trợ không tương thích với các thành viên hiện có, hoặc thành viên đầu tiên của group cố tham gia với protocol type rỗng hoặc danh sách protocol rỗng. |
| INVALID_GROUP_ID | 24 | False | Group id không hợp lệ. |
| UNKNOWN_MEMBER_ID | 25 | False | Coordinator không biết thành viên này. |
| INVALID_SESSION_TIMEOUT | 26 | False | Session timeout không nằm trong khoảng broker cho phép (được cấu hình bởi group.min.session.timeout.ms và group.max.session.timeout.ms). |
| REBALANCE_IN_PROGRESS | 27 | False | Group đang rebalance, nên cần tham gia lại. |
| INVALID_COMMIT_OFFSET_SIZE | 28 | False | Kích thước dữ liệu offset đang commit không hợp lệ. |
| TOPIC_AUTHORIZATION_FAILED | 29 | False | Phân quyền topic thất bại. |
| GROUP_AUTHORIZATION_FAILED | 30 | False | Phân quyền group thất bại. |
| CLUSTER_AUTHORIZATION_FAILED | 31 | False | Phân quyền cluster thất bại. |
| INVALID_TIMESTAMP | 32 | False | Timestamp của message nằm ngoài khoảng chấp nhận được. |
| UNSUPPORTED_SASL_MECHANISM | 33 | False | Broker không hỗ trợ SASL mechanism được yêu cầu. |
| ILLEGAL_SASL_STATE | 34 | False | Request không hợp lệ với trạng thái SASL hiện tại. |
| UNSUPPORTED_VERSION | 35 | False | Phiên bản API không được hỗ trợ. |
| TOPIC_ALREADY_EXISTS | 36 | False | Topic với tên này đã tồn tại. |
| INVALID_PARTITIONS | 37 | False | Số partition nhỏ hơn 1. |
| INVALID_REPLICATION_FACTOR | 38 | False | Replication factor nhỏ hơn 1 hoặc lớn hơn số broker khả dụng. |
| INVALID_REPLICA_ASSIGNMENT | 39 | False | Phân công replica không hợp lệ. |
| INVALID_CONFIG | 40 | False | Cấu hình không hợp lệ. |
| NOT_CONTROLLER | 41 | True | Đây không phải controller đúng của cluster này. |
| INVALID_REQUEST | 42 | False | Lỗi này nhiều khả năng xảy ra do thư viện client tạo request sai định dạng, hoặc message được gửi tới một broker không tương thích. Xem log của broker để biết thêm chi tiết. |
| UNSUPPORTED_FOR_MESSAGE_FORMAT | 43 | False | Phiên bản định dạng message trên broker không hỗ trợ request này. |
| POLICY_VIOLATION | 44 | False | Tham số của request không thoả mãn chính sách (policy) đã cấu hình. |
| OUT_OF_ORDER_SEQUENCE_NUMBER | 45 | False | Broker nhận được một sequence number sai thứ tự. |
| DUPLICATE_SEQUENCE_NUMBER | 46 | False | Broker nhận được một sequence number bị trùng. |
| INVALID_PRODUCER_EPOCH | 47 | False | Producer cố produce với một epoch cũ. |
| INVALID_TXN_STATE | 48 | False | Producer cố thực hiện một thao tác transaction ở trạng thái không hợp lệ. |
| INVALID_PRODUCER_ID_MAPPING | 49 | False | Producer cố dùng một producer id hiện không được gán cho transactional id của nó. |
| INVALID_TRANSACTION_TIMEOUT | 50 | False | Transaction timeout lớn hơn giá trị tối đa broker cho phép (được cấu hình bởi transaction.max.timeout.ms). |
| CONCURRENT_TRANSACTIONS | 51 | True | Producer cố cập nhật một transaction trong khi một thao tác đồng thời khác trên cùng transaction đang diễn ra. |
| TRANSACTION_COORDINATOR_FENCED | 52 | False | Cho biết transaction coordinator gửi WriteTxnMarker không còn là coordinator hiện tại của producer đó. |
| TRANSACTIONAL_ID_AUTHORIZATION_FAILED | 53 | False | Phân quyền transactional Id thất bại. |
| SECURITY_DISABLED | 54 | False | Các tính năng bảo mật bị tắt. |
| OPERATION_NOT_ATTEMPTED | 55 | False | Broker không thử thực hiện thao tác này. Điều này có thể xảy ra với các RPC theo batch, khi một số thao tác trong batch thất bại khiến broker phản hồi mà không thử phần còn lại. |
| KAFKA_STORAGE_ERROR | 56 | True | Lỗi đĩa khi cố truy cập file log trên đĩa. |
| LOG_DIR_NOT_FOUND | 57 | False | Thư mục log do người dùng chỉ định không có trong cấu hình broker. |
| SASL_AUTHENTICATION_FAILED | 58 | False | Xác thực SASL thất bại. |
| UNKNOWN_PRODUCER_ID | 59 | False | Exception này được broker ném ra nếu nó không tìm được metadata producer gắn với producerId tương ứng. Điều này có thể xảy ra nếu, chẳng hạn, các record của producer đã bị xoá vì hết thời gian lưu giữ. Khi các record cuối cùng của producerId bị xoá, metadata của producer cũng bị xoá khỏi broker, và các lần append sau đó của producer sẽ trả về exception này. |
| REASSIGNMENT_IN_PROGRESS | 60 | False | Đang có một lần phân công lại partition diễn ra. |
| DELEGATION_TOKEN_AUTH_DISABLED | 61 | False | Tính năng Delegation Token chưa được bật. |
| DELEGATION_TOKEN_NOT_FOUND | 62 | False | Không tìm thấy Delegation Token trên server. |
| DELEGATION_TOKEN_OWNER_MISMATCH | 63 | False | Principal được chỉ định không phải Owner/Renewer hợp lệ. |
| DELEGATION_TOKEN_REQUEST_NOT_ALLOWED | 64 | False | Không cho phép request Delegation Token trên kênh PLAINTEXT/SSL một chiều và trên các kênh được xác thực bằng delegation token. |
| DELEGATION_TOKEN_AUTHORIZATION_FAILED | 65 | False | Phân quyền Delegation Token thất bại. |
| DELEGATION_TOKEN_EXPIRED | 66 | False | Delegation Token đã hết hạn. |
| INVALID_PRINCIPAL_TYPE | 67 | False | principalType được cung cấp không được hỗ trợ. |
| NON_EMPTY_GROUP | 68 | False | Group không rỗng. |
| GROUP_ID_NOT_FOUND | 69 | False | Group id không tồn tại. |
| FETCH_SESSION_ID_NOT_FOUND | 70 | True | Không tìm thấy fetch session ID. |
| INVALID_FETCH_SESSION_EPOCH | 71 | True | Epoch của fetch session không hợp lệ. |
| LISTENER_NOT_FOUND | 72 | True | Không có listener nào trên leader broker khớp với listener mà metadata request đã được xử lý trên đó. |
| TOPIC_DELETION_DISABLED | 73 | False | Việc xoá topic bị tắt. |
| FENCED_LEADER_EPOCH | 74 | True | Leader epoch trong request cũ hơn epoch trên broker. |
| UNKNOWN_LEADER_EPOCH | 75 | True | Leader epoch trong request mới hơn epoch trên broker. |
| UNSUPPORTED_COMPRESSION_TYPE | 76 | False | Client gửi request không hỗ trợ kiểu nén của partition đã cho. |
| STALE_BROKER_EPOCH | 77 | False | Broker epoch đã thay đổi. |
| OFFSET_NOT_AVAILABLE | 78 | True | High watermark của leader chưa bắt kịp sau một lần bầu leader gần đây, nên không thể đảm bảo offset tăng đơn điệu. |
| MEMBER_ID_REQUIRED | 79 | False | Thành viên group cần có member id hợp lệ trước khi thực sự tham gia consumer group. |
| PREFERRED_LEADER_NOT_AVAILABLE | 80 | True | Preferred leader không khả dụng. |
| GROUP_MAX_SIZE_REACHED | 81 | False | Group đã đạt kích thước tối đa. |
| FENCED_INSTANCE_ID | 82 | False | Broker từ chối static consumer này vì một consumer khác với cùng group.instance.id đã đăng ký với member.id khác. |
| ELIGIBLE_LEADERS_NOT_AVAILABLE | 83 | True | Không có leader đủ điều kiện cho topic partition. |
| ELECTION_NOT_NEEDED | 84 | True | Không cần bầu leader cho topic partition. |
| NO_REASSIGNMENT_IN_PROGRESS | 85 | False | Không có lần phân công lại partition nào đang diễn ra. |
| GROUP_SUBSCRIBED_TO_TOPIC | 86 | False | Không được phép xoá offset của một topic trong khi consumer group đang subscribe topic đó. |
| INVALID_RECORD | 87 | False | Record này không qua được kiểm tra trên broker nên sẽ bị từ chối. |
| UNSTABLE_OFFSET_COMMIT | 88 | True | Có các offset chưa ổn định cần được giải quyết. |
| THROTTLING_QUOTA_EXCEEDED | 89 | True | Đã vượt quá throttling quota. |
| PRODUCER_FENCED | 90 | False | Có một producer mới hơn với cùng transactionalId đã chặn (fence) producer hiện tại. |
| RESOURCE_NOT_FOUND | 91 | False | Request tham chiếu không hợp lệ tới một tài nguyên không tồn tại. |
| DUPLICATE_RESOURCE | 92 | False | Request tham chiếu không hợp lệ tới cùng một tài nguyên hai lần. |
| UNACCEPTABLE_CREDENTIAL | 93 | False | Thông tin xác thực được yêu cầu không đáp ứng tiêu chí chấp nhận. |
| INCONSISTENT_VOTER_SET | 94 | False | Cho biết bên gửi hoặc bên nhận của một request chỉ dành cho voter không phải là một trong các voter mong đợi. |
| INVALID_UPDATE_VERSION | 95 | False | Phiên bản cập nhật đã cho không hợp lệ. |
| FEATURE_UPDATE_FAILED | 96 | False | Không thể cập nhật các feature đã chốt (finalized) do lỗi server không mong đợi. |
| PRINCIPAL_DESERIALIZATION_FAILURE | 97 | False | Deserialize principal của request thất bại trong lúc chuyển tiếp. Điều này cho thấy có lỗi nội bộ trong thiết lập bảo mật của broker cluster. |
| SNAPSHOT_NOT_FOUND | 98 | False | Không tìm thấy snapshot được yêu cầu. |
| POSITION_OUT_OF_RANGE | 99 | False | Vị trí được yêu cầu không lớn hơn hoặc bằng 0 và nhỏ hơn kích thước snapshot. |
| UNKNOWN_TOPIC_ID | 100 | True | Server này không host topic ID này. |
| DUPLICATE_BROKER_REGISTRATION | 101 | False | Broker ID này đã được sử dụng. |
| BROKER_ID_NOT_REGISTERED | 102 | False | Broker ID đã cho chưa được đăng ký. |
| INCONSISTENT_TOPIC_ID | 103 | True | Topic ID của log không khớp với topic ID trong request. |
| INCONSISTENT_CLUSTER_ID | 104 | False | clusterId trong request không khớp với clusterId trên server. |
| TRANSACTIONAL_ID_NOT_FOUND | 105 | False | Không tìm thấy transactionalId. |
| FETCH_SESSION_TOPIC_ID_ERROR | 106 | True | Fetch session gặp việc dùng topic ID không nhất quán. |
| INELIGIBLE_REPLICA | 107 | False | ISR mới chứa ít nhất một replica không đủ điều kiện. |
| NEW_LEADER_ELECTED | 108 | False | Request AlterPartition đã cập nhật thành công trạng thái partition nhưng leader đã thay đổi. |
| OFFSET_MOVED_TO_TIERED_STORAGE | 109 | False | Offset được yêu cầu đã được chuyển sang tiered storage. |
| FENCED_MEMBER_EPOCH | 110 | False | Member epoch bị group coordinator chặn (fence). Thành viên phải bỏ mọi partition của mình và tham gia lại. |
| UNRELEASED_INSTANCE_ID | 111 | False | Instance ID vẫn đang được một thành viên khác trong consumer group sử dụng. Thành viên đó phải rời đi trước. |
| UNSUPPORTED_ASSIGNOR | 112 | False | Assignor hoặc khoảng phiên bản của nó không được consumer group hỗ trợ. |
| STALE_MEMBER_EPOCH | 113 | False | Member epoch đã cũ. Thành viên phải thử lại sau khi nhận member epoch đã cập nhật qua API ConsumerGroupHeartbeat. |
| MISMATCHED_ENDPOINT_TYPE | 114 | False | Request được gửi tới endpoint sai loại. |
| UNSUPPORTED_ENDPOINT_TYPE | 115 | False | Loại endpoint này chưa được hỗ trợ. |
| UNKNOWN_CONTROLLER_ID | 116 | False | Không biết controller ID này. |
| UNKNOWN_SUBSCRIPTION_ID | 117 | False | Client gửi request push telemetry với subscription ID không hợp lệ hoặc đã lỗi thời. |
| TELEMETRY_TOO_LARGE | 118 | False | Client gửi request push telemetry lớn hơn kích thước tối đa broker chấp nhận. |
| INVALID_REGISTRATION | 119 | False | Controller coi việc đăng ký broker là không hợp lệ. |
| TRANSACTION_ABORTABLE | 120 | False | Server gặp lỗi với transaction. Client có thể huỷ (abort) transaction để tiếp tục dùng transactional ID này. |
| INVALID_RECORD_STATE | 121 | False | Trạng thái record không hợp lệ. Không thể hoàn tất việc xác nhận giao. |
| SHARE_SESSION_NOT_FOUND | 122 | True | Không tìm thấy share session. |
| INVALID_SHARE_SESSION_EPOCH | 123 | True | Epoch của share session không hợp lệ. |
| FENCED_STATE_EPOCH | 124 | False | Coordinator từ chối request vì state epoch không khớp. |
| INVALID_VOTER_KEY | 125 | False | Voter key không khớp với key của replica nhận. |
| DUPLICATE_VOTER | 126 | False | Voter đã nằm trong tập voter. |
| VOTER_NOT_FOUND | 127 | False | Voter không nằm trong tập voter. |
| INVALID_REGULAR_EXPRESSION | 128 | False | Biểu thức chính quy (regex) không hợp lệ. |
| REBOOTSTRAP_REQUIRED | 129 | False | Metadata của client đã cũ. Client nên rebootstrap để lấy metadata mới. |
| STREAMS_INVALID_TOPOLOGY | 130 | False | Topology được cung cấp không hợp lệ. |
| STREAMS_INVALID_TOPOLOGY_EPOCH | 131 | False | Topology epoch được cung cấp không hợp lệ. |
| STREAMS_TOPOLOGY_FENCED | 132 | False | Topology epoch được cung cấp đã lỗi thời. |
| SHARE_SESSION_LIMIT_REACHED | 133 | True | Đã đạt giới hạn số share session. |
| GROUP_DELETION_FAILED | 134 | False | DeleteGroups không thể hoàn tất; xem thông báo lỗi trong kết quả của từng group để biết chi tiết. |
| STREAMS_TOPOLOGY_DESCRIPTION_UPDATE_FAILED | 135 | False | Broker không thể xử lý việc cập nhật mô tả topology; xem thông báo lỗi để biết chi tiết. |
| CONTROLLER_ID_NOT_REGISTERED | 136 | False | Controller ID đã cho chưa được đăng ký. |

### API Key

Dưới đây là các mã số mà ApiKey ổn định trong request có thể nhận, cho từng loại request bên dưới.

| Tên (Name) | Key |
|---|---|
| [Produce](https://kafka.apache.org/44/design/protocol/#The_Messages_Produce) | 0 |
| [Fetch](https://kafka.apache.org/44/design/protocol/#The_Messages_Fetch) | 1 |
| [ListOffsets](https://kafka.apache.org/44/design/protocol/#The_Messages_ListOffsets) | 2 |
| [Metadata](https://kafka.apache.org/44/design/protocol/#The_Messages_Metadata) | 3 |
| [OffsetCommit](https://kafka.apache.org/44/design/protocol/#The_Messages_OffsetCommit) | 8 |
| [OffsetFetch](https://kafka.apache.org/44/design/protocol/#The_Messages_OffsetFetch) | 9 |
| [FindCoordinator](https://kafka.apache.org/44/design/protocol/#The_Messages_FindCoordinator) | 10 |
| [JoinGroup](https://kafka.apache.org/44/design/protocol/#The_Messages_JoinGroup) | 11 |
| [Heartbeat](https://kafka.apache.org/44/design/protocol/#The_Messages_Heartbeat) | 12 |
| [LeaveGroup](https://kafka.apache.org/44/design/protocol/#The_Messages_LeaveGroup) | 13 |
| [SyncGroup](https://kafka.apache.org/44/design/protocol/#The_Messages_SyncGroup) | 14 |
| [DescribeGroups](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeGroups) | 15 |
| [ListGroups](https://kafka.apache.org/44/design/protocol/#The_Messages_ListGroups) | 16 |
| [SaslHandshake](https://kafka.apache.org/44/design/protocol/#The_Messages_SaslHandshake) | 17 |
| [ApiVersions](https://kafka.apache.org/44/design/protocol/#The_Messages_ApiVersions) | 18 |
| [CreateTopics](https://kafka.apache.org/44/design/protocol/#The_Messages_CreateTopics) | 19 |
| [DeleteTopics](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteTopics) | 20 |
| [DeleteRecords](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteRecords) | 21 |
| [InitProducerId](https://kafka.apache.org/44/design/protocol/#The_Messages_InitProducerId) | 22 |
| [OffsetForLeaderEpoch](https://kafka.apache.org/44/design/protocol/#The_Messages_OffsetForLeaderEpoch) | 23 |
| [AddPartitionsToTxn](https://kafka.apache.org/44/design/protocol/#The_Messages_AddPartitionsToTxn) | 24 |
| [AddOffsetsToTxn](https://kafka.apache.org/44/design/protocol/#The_Messages_AddOffsetsToTxn) | 25 |
| [EndTxn](https://kafka.apache.org/44/design/protocol/#The_Messages_EndTxn) | 26 |
| [WriteTxnMarkers](https://kafka.apache.org/44/design/protocol/#The_Messages_WriteTxnMarkers) | 27 |
| [TxnOffsetCommit](https://kafka.apache.org/44/design/protocol/#The_Messages_TxnOffsetCommit) | 28 |
| [DescribeAcls](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeAcls) | 29 |
| [CreateAcls](https://kafka.apache.org/44/design/protocol/#The_Messages_CreateAcls) | 30 |
| [DeleteAcls](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteAcls) | 31 |
| [DescribeConfigs](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeConfigs) | 32 |
| [AlterConfigs](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterConfigs) | 33 |
| [AlterReplicaLogDirs](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterReplicaLogDirs) | 34 |
| [DescribeLogDirs](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeLogDirs) | 35 |
| [SaslAuthenticate](https://kafka.apache.org/44/design/protocol/#The_Messages_SaslAuthenticate) | 36 |
| [CreatePartitions](https://kafka.apache.org/44/design/protocol/#The_Messages_CreatePartitions) | 37 |
| [CreateDelegationToken](https://kafka.apache.org/44/design/protocol/#The_Messages_CreateDelegationToken) | 38 |
| [RenewDelegationToken](https://kafka.apache.org/44/design/protocol/#The_Messages_RenewDelegationToken) | 39 |
| [ExpireDelegationToken](https://kafka.apache.org/44/design/protocol/#The_Messages_ExpireDelegationToken) | 40 |
| [DescribeDelegationToken](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeDelegationToken) | 41 |
| [DeleteGroups](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteGroups) | 42 |
| [ElectLeaders](https://kafka.apache.org/44/design/protocol/#The_Messages_ElectLeaders) | 43 |
| [IncrementalAlterConfigs](https://kafka.apache.org/44/design/protocol/#The_Messages_IncrementalAlterConfigs) | 44 |
| [AlterPartitionReassignments](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterPartitionReassignments) | 45 |
| [ListPartitionReassignments](https://kafka.apache.org/44/design/protocol/#The_Messages_ListPartitionReassignments) | 46 |
| [OffsetDelete](https://kafka.apache.org/44/design/protocol/#The_Messages_OffsetDelete) | 47 |
| [DescribeClientQuotas](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeClientQuotas) | 48 |
| [AlterClientQuotas](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterClientQuotas) | 49 |
| [DescribeUserScramCredentials](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeUserScramCredentials) | 50 |
| [AlterUserScramCredentials](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterUserScramCredentials) | 51 |
| [DescribeQuorum](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeQuorum) | 55 |
| [UpdateFeatures](https://kafka.apache.org/44/design/protocol/#The_Messages_UpdateFeatures) | 57 |
| [DescribeCluster](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeCluster) | 60 |
| [DescribeProducers](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeProducers) | 61 |
| [UnregisterBroker](https://kafka.apache.org/44/design/protocol/#The_Messages_UnregisterBroker) | 64 |
| [DescribeTransactions](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeTransactions) | 65 |
| [ListTransactions](https://kafka.apache.org/44/design/protocol/#The_Messages_ListTransactions) | 66 |
| [ConsumerGroupHeartbeat](https://kafka.apache.org/44/design/protocol/#The_Messages_ConsumerGroupHeartbeat) | 68 |
| [ConsumerGroupDescribe](https://kafka.apache.org/44/design/protocol/#The_Messages_ConsumerGroupDescribe) | 69 |
| [GetTelemetrySubscriptions](https://kafka.apache.org/44/design/protocol/#The_Messages_GetTelemetrySubscriptions) | 71 |
| [PushTelemetry](https://kafka.apache.org/44/design/protocol/#The_Messages_PushTelemetry) | 72 |
| [ListConfigResources](https://kafka.apache.org/44/design/protocol/#The_Messages_ListConfigResources) | 74 |
| [DescribeTopicPartitions](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeTopicPartitions) | 75 |
| [ShareGroupHeartbeat](https://kafka.apache.org/44/design/protocol/#The_Messages_ShareGroupHeartbeat) | 76 |
| [ShareGroupDescribe](https://kafka.apache.org/44/design/protocol/#The_Messages_ShareGroupDescribe) | 77 |
| [ShareFetch](https://kafka.apache.org/44/design/protocol/#The_Messages_ShareFetch) | 78 |
| [ShareAcknowledge](https://kafka.apache.org/44/design/protocol/#The_Messages_ShareAcknowledge) | 79 |
| [AddRaftVoter](https://kafka.apache.org/44/design/protocol/#The_Messages_AddRaftVoter) | 80 |
| [RemoveRaftVoter](https://kafka.apache.org/44/design/protocol/#The_Messages_RemoveRaftVoter) | 81 |
| [InitializeShareGroupState](https://kafka.apache.org/44/design/protocol/#The_Messages_InitializeShareGroupState) | 83 |
| [ReadShareGroupState](https://kafka.apache.org/44/design/protocol/#The_Messages_ReadShareGroupState) | 84 |
| [WriteShareGroupState](https://kafka.apache.org/44/design/protocol/#The_Messages_WriteShareGroupState) | 85 |
| [DeleteShareGroupState](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteShareGroupState) | 86 |
| [ReadShareGroupStateSummary](https://kafka.apache.org/44/design/protocol/#The_Messages_ReadShareGroupStateSummary) | 87 |
| [StreamsGroupHeartbeat](https://kafka.apache.org/44/design/protocol/#The_Messages_StreamsGroupHeartbeat) | 88 |
| [StreamsGroupDescribe](https://kafka.apache.org/44/design/protocol/#The_Messages_StreamsGroupDescribe) | 89 |
| [DescribeShareGroupOffsets](https://kafka.apache.org/44/design/protocol/#The_Messages_DescribeShareGroupOffsets) | 90 |
| [AlterShareGroupOffsets](https://kafka.apache.org/44/design/protocol/#The_Messages_AlterShareGroupOffsets) | 91 |
| [DeleteShareGroupOffsets](https://kafka.apache.org/44/design/protocol/#The_Messages_DeleteShareGroupOffsets) | 92 |
| [StreamsGroupTopologyDescriptionUpdate](https://kafka.apache.org/44/design/protocol/#The_Messages_StreamsGroupTopologyDescriptionUpdate) | 93 |
| [UnregisterController](https://kafka.apache.org/44/design/protocol/#The_Messages_UnregisterController) | 94 |

## Các message (The Messages)

Phần này đưa ra chi tiết về từng API Message riêng lẻ: cách dùng, định dạng nhị phân, và ý nghĩa các field của chúng.

Message gồm header và body:

```text
Message => RequestOrResponseHeader Body
```

`RequestOrResponseHeader` là header của request hoặc response, có đánh phiên bản. `Body` là phần thân riêng của từng message.

> **Ghi chú của người dịch:** Đặc tả chi tiết của từng message (ngữ pháp BNF của mọi phiên bản request/response cùng mô tả field) không được chép vào bản dịch này. Xem bản gốc tại <https://kafka.apache.org/44/design/protocol/#The_Messages>.

## Một số câu hỏi mang tính triết lý thường gặp (Some Common Philosophical Questions)

Một số người hỏi vì sao chúng tôi không dùng HTTP. Có nhiều lý do, lý do tốt nhất là người hiện thực client có thể tận dụng một số tính năng TCP nâng cao hơn — khả năng ghép kênh (multiplex) request, khả năng poll nhiều kết nối đồng thời, v.v. Chúng tôi cũng nhận thấy thư viện HTTP ở nhiều ngôn ngữ kém chất lượng một cách đáng ngạc nhiên.

Những người khác hỏi liệu có nên hỗ trợ nhiều giao thức khác nhau không. Kinh nghiệm trước đây với việc này cho thấy rất khó thêm và kiểm thử tính năng mới nếu chúng phải được chuyển qua nhiều hiện thực giao thức. Cảm nhận của chúng tôi là phần lớn người dùng không thực sự coi việc có nhiều giao thức là một tính năng; họ chỉ muốn một client tốt, tin cậy trong ngôn ngữ họ chọn.

Một câu hỏi khác là vì sao chúng tôi không dùng XMPP, STOMP, AMQP hay một giao thức có sẵn. Câu trả lời tuỳ vào từng giao thức, nhưng nói chung vấn đề là giao thức quyết định phần lớn cách hiện thực, và chúng tôi không thể làm được những gì đang làm nếu không kiểm soát giao thức. Chúng tôi tin rằng có thể làm tốt hơn các hệ thống messaging hiện có trong việc cung cấp một hệ thống messaging thực sự phân tán, và để làm vậy, chúng tôi cần xây dựng thứ gì đó hoạt động theo cách khác.

Câu hỏi cuối cùng là vì sao chúng tôi không dùng một hệ thống như Protocol Buffers hay Thrift để định nghĩa các message request. Các gói này rất giỏi trong việc giúp bạn quản lý rất nhiều message được serialize. Tuy nhiên chúng tôi chỉ có một vài message. Hỗ trợ đa ngôn ngữ của chúng không đồng đều (tuỳ gói). Cuối cùng, ánh xạ giữa định dạng log nhị phân và giao thức trên dây là thứ chúng tôi quản lý khá cẩn thận, và điều này sẽ không thể làm được với các hệ thống đó. Cuối cùng nữa, chúng tôi thích phong cách đánh phiên bản API tường minh và kiểm tra phiên bản, hơn là suy ra giá trị mới là null, vì nó cho phép kiểm soát tính tương thích tinh tế hơn.

## Khuyến nghị cho client bên thứ ba: Định dạng Member ID (Recommendations for 3rd‑party Clients: Member ID Format)

Khi một Kafka client tham gia các giao thức group (ví dụ RPC `ConsumerGroupHeartbeat`), nó phải sinh một **member ID** để tự định danh với broker. Dù giao thức không áp đặt nghiêm ngặt định dạng của ID này, chúng tôi đặc biệt khuyến nghị như sau:

1. **Dùng một UUID mã hoá base64** làm member ID.
2. **Mã hoá UUID bằng base64 an toàn cho URL** (URL‑safe base64, không có ký tự `+` hay `/`).
3. **Bỏ dấu gạch ngang** — chuỗi kết quả nên là một dãy ký tự chữ và số liên tục (ví dụ `abc123def456`).

**Ví dụ**
Một UUID chuẩn (`00000000-0000-0000-0000-000000000000`) nên được chuyển thành một chuỗi base64 an toàn cho URL như: `YzYxNjQ4OTItZDE1Mi00Y2E4LWIyNzUtYmIwMzAwMDAwMDAw`

*(Lưu ý: Đây chỉ là minh hoạ; kết quả mã hoá thực tế phụ thuộc vào các byte của UUID.)*

**Quan trọng**
Dù đây là khuyến nghị mạnh, giao thức **không** từ chối các member ID lệch khỏi định dạng này.

---

Trang trước: [Thiết kế](01-design.md) · Trang tiếp theo: [Tầng mạng](<../05 - Implementation/01-network-layer.md>)
