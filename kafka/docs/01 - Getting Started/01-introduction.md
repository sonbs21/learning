# Giới thiệu (Introduction)

> Tìm hiểu event streaming là gì, Kafka hoạt động ra sao, cùng các khái niệm và API cốt lõi của Kafka.
>
> Nguồn: <https://kafka.apache.org/44/getting-started/introduction/> (Apache Kafka 4.4, Apache License 2.0)

## Event streaming là gì?

Event streaming (truyền luồng sự kiện) là phiên bản số của hệ thần kinh trung ương trong cơ thể người. Nó là nền tảng công nghệ cho một thế giới "luôn hoạt động" (always-on), nơi doanh nghiệp ngày càng được định nghĩa và tự động hoá bằng phần mềm, và người dùng phần mềm lại ngày càng là phần mềm khác.

Về mặt kỹ thuật, event streaming là việc:

- **thu thập** dữ liệu theo thời gian thực từ các nguồn sự kiện như cơ sở dữ liệu, cảm biến, thiết bị di động, dịch vụ cloud và ứng dụng phần mềm, dưới dạng các luồng sự kiện (stream of events);
- **lưu trữ** bền vững (durably) các luồng sự kiện này để truy xuất về sau;
- **thao tác, xử lý và phản ứng** với các luồng sự kiện theo thời gian thực cũng như hồi cứu (retrospectively);
- **định tuyến** các luồng sự kiện tới những công nghệ đích khác nhau khi cần.

Nhờ vậy, event streaming đảm bảo dữ liệu luôn được truyền và diễn giải liên tục, để đúng thông tin có mặt ở đúng nơi, vào đúng lúc.

## Có thể dùng event streaming để làm gì?

Event streaming được áp dụng cho [rất nhiều trường hợp sử dụng](https://kafka.apache.org/powered-by) trong vô số ngành và tổ chức. Ví dụ:

- Xử lý thanh toán và giao dịch tài chính theo thời gian thực, như ở sàn chứng khoán, ngân hàng và bảo hiểm.
- Theo dõi và giám sát ô tô, xe tải, đội xe và lô hàng theo thời gian thực, như trong ngành logistics và ô tô.
- Liên tục thu thập và phân tích dữ liệu cảm biến từ thiết bị IoT hoặc máy móc khác, như ở nhà máy và trang trại điện gió.
- Thu thập và phản ứng ngay lập tức với tương tác và đơn hàng của khách, như trong bán lẻ, khách sạn – du lịch và ứng dụng di động.
- Theo dõi bệnh nhân trong bệnh viện và dự đoán thay đổi tình trạng sức khoẻ để kịp thời điều trị trong trường hợp khẩn cấp.
- Kết nối, lưu trữ và cung cấp dữ liệu do các bộ phận khác nhau của một công ty tạo ra.
- Làm nền tảng cho các nền tảng dữ liệu (data platform), kiến trúc hướng sự kiện (event-driven architecture) và microservices.

## Apache Kafka® là một nền tảng event streaming. Điều đó nghĩa là gì?

Kafka kết hợp ba khả năng then chốt để bạn có thể hiện thực [các trường hợp sử dụng của mình](https://kafka.apache.org/powered-by) cho event streaming từ đầu đến cuối với một giải pháp duy nhất, đã được kiểm chứng thực chiến:

1. **Publish** (ghi) và **subscribe** (đọc) các luồng sự kiện, bao gồm cả việc liên tục import/export dữ liệu từ các hệ thống khác.
2. **Lưu trữ** các luồng sự kiện một cách bền vững và tin cậy, trong bao lâu tuỳ bạn muốn.
3. **Xử lý** các luồng sự kiện ngay khi chúng xảy ra hoặc hồi cứu về sau.

Toàn bộ chức năng này được cung cấp theo cách phân tán, khả năng mở rộng cao (highly scalable), co giãn (elastic), chịu lỗi (fault-tolerant) và bảo mật. Kafka có thể triển khai trên phần cứng vật lý (bare-metal), máy ảo và container, cả on-premises lẫn trên cloud. Bạn có thể chọn tự quản lý môi trường Kafka hoặc dùng các dịch vụ được quản lý hoàn toàn (fully managed) từ nhiều nhà cung cấp.

## Tóm lược cách Kafka hoạt động

Kafka là một hệ thống phân tán gồm **server** và **client**, giao tiếp với nhau qua một [giao thức mạng TCP](https://kafka.apache.org/protocol.html) hiệu năng cao. Nó có thể triển khai trên phần cứng vật lý, máy ảo và container, ở môi trường on-premise cũng như cloud.

**Server**: Kafka chạy dưới dạng một cluster gồm một hoặc nhiều server, có thể trải rộng trên nhiều datacenter hoặc cloud region. Một số server tạo thành tầng lưu trữ, gọi là **broker**. Các server khác chạy [Kafka Connect](https://kafka.apache.org/documentation/#connect) để liên tục import và export dữ liệu dưới dạng luồng sự kiện, giúp tích hợp Kafka với các hệ thống sẵn có như cơ sở dữ liệu quan hệ hay các Kafka cluster khác. Để bạn có thể hiện thực các bài toán trọng yếu (mission-critical), Kafka cluster có khả năng mở rộng cao và chịu lỗi: nếu bất kỳ server nào hỏng, các server còn lại sẽ tiếp quản công việc để đảm bảo hoạt động liên tục mà không mất dữ liệu.

**Client**: Cho phép bạn viết các ứng dụng phân tán và microservices đọc, ghi và xử lý luồng sự kiện một cách song song, ở quy mô lớn và chịu lỗi, kể cả khi gặp sự cố mạng hay hỏng máy. Kafka đi kèm sẵn một số client như vậy, và được bổ sung bởi [hàng chục client](https://cwiki.apache.org/confluence/x/3gDVAQ) do cộng đồng Kafka cung cấp: có client cho Java và Scala (bao gồm thư viện cấp cao hơn [Kafka Streams](https://kafka.apache.org/documentation/streams/)), cho Go, Python, C/C++ và nhiều ngôn ngữ lập trình khác, cũng như REST API.

## Các khái niệm và thuật ngữ chính

Một **event** (sự kiện) ghi lại sự thật rằng "có điều gì đó đã xảy ra" trong thế giới hoặc trong nghiệp vụ của bạn. Trong tài liệu, nó còn được gọi là **record** hoặc **message**. Khi đọc hoặc ghi dữ liệu vào Kafka, bạn làm việc đó dưới dạng event. Về mặt khái niệm, một event có **key**, **value**, **timestamp** và các **header** metadata tuỳ chọn. Ví dụ một event:

- Event key: "Alice"
- Event value: "Đã thanh toán $200 cho Bob"
- Event timestamp: "25/06/2020 lúc 14:06"

**Producer** là các ứng dụng client publish (ghi) event vào Kafka, còn **consumer** là các ứng dụng subscribe (đọc và xử lý) những event đó. Trong Kafka, producer và consumer hoàn toàn tách rời (decoupled) và không cần biết về nhau — đây là yếu tố thiết kế then chốt để đạt được khả năng mở rộng cao mà Kafka nổi tiếng. Ví dụ, producer không bao giờ phải chờ consumer. Kafka cung cấp nhiều [đảm bảo (guarantee)](https://kafka.apache.org/documentation/#semantics), chẳng hạn khả năng xử lý event đúng một lần (exactly-once).

Event được tổ chức và lưu trữ bền vững trong các **topic**. Nói rất đơn giản, topic giống một thư mục trong hệ thống file, còn event là các file trong thư mục đó. Ví dụ tên topic có thể là "payments". Topic trong Kafka luôn là multi-producer và multi-subscriber: một topic có thể có không, một hoặc nhiều producer ghi event vào, và không, một hoặc nhiều consumer subscribe các event đó. Event trong topic có thể được đọc bao nhiêu lần tuỳ ý — khác với các hệ thống messaging truyền thống, event **không bị xoá sau khi được tiêu thụ**. Thay vào đó, bạn cấu hình Kafka giữ event trong bao lâu thông qua một thiết lập riêng cho từng topic; sau thời gian đó event cũ sẽ bị loại bỏ. Hiệu năng của Kafka gần như không đổi theo kích thước dữ liệu, nên lưu dữ liệu trong thời gian dài là hoàn toàn ổn.

Topic được **partition** (phân vùng), nghĩa là một topic được trải ra trên nhiều "bucket" nằm ở các Kafka broker khác nhau. Việc phân bổ dữ liệu phân tán này rất quan trọng cho khả năng mở rộng, vì nó cho phép ứng dụng client đọc và ghi dữ liệu từ/tới nhiều broker cùng lúc. Khi một event mới được publish vào topic, thực chất nó được nối thêm (append) vào một trong các partition của topic. Các event có cùng event key (ví dụ ID khách hàng hoặc ID xe) sẽ được ghi vào cùng một partition, và Kafka [đảm bảo](https://kafka.apache.org/documentation/#semantics) rằng mọi consumer của một topic-partition sẽ luôn đọc các event của partition đó theo đúng thứ tự chúng được ghi.

![Topic có bốn partition P1–P4](https://kafka.apache.org/images/streams-and-tables-p1_p4.png)

*Hình: Topic ví dụ này có bốn partition P1–P4. Hai producer client khác nhau đang publish event mới vào topic một cách độc lập với nhau, bằng cách ghi event qua mạng tới các partition của topic. Các event có cùng key (thể hiện bằng màu trong hình) được ghi vào cùng một partition. Lưu ý rằng cả hai producer đều có thể ghi vào cùng một partition nếu phù hợp.*

Để dữ liệu chịu lỗi và có tính sẵn sàng cao (highly-available), mọi topic đều có thể được **replicate** (sao chép), thậm chí qua nhiều vùng địa lý hoặc datacenter, để luôn có nhiều broker giữ bản sao dữ liệu phòng khi có sự cố, khi cần bảo trì broker, v.v. Thiết lập phổ biến trong production là replication factor bằng 3, tức là luôn có ba bản sao dữ liệu của bạn. Việc replication này được thực hiện ở cấp topic-partition.

Phần sơ lược này đủ cho một bài giới thiệu. Nếu quan tâm, mục [Design](https://kafka.apache.org/documentation/#design) trong tài liệu sẽ giải thích chi tiết đầy đủ các khái niệm của Kafka.

## Các API của Kafka

Ngoài công cụ dòng lệnh cho các tác vụ quản lý và quản trị, Kafka có năm API cốt lõi cho Java và Scala:

- [Admin API](https://kafka.apache.org/documentation.html#adminapi): quản lý và kiểm tra topic, broker và các đối tượng Kafka khác.
- [Producer API](https://kafka.apache.org/documentation.html#producerapi): publish (ghi) một luồng event tới một hoặc nhiều Kafka topic.
- [Consumer API](https://kafka.apache.org/documentation.html#consumerapi): subscribe (đọc) một hoặc nhiều topic và xử lý luồng event được ghi vào đó.
- [Kafka Streams API](https://kafka.apache.org/documentation/streams): hiện thực các ứng dụng xử lý luồng (stream processing) và microservices. API này cung cấp các hàm cấp cao để xử lý luồng event, gồm biến đổi (transformation), các thao tác có trạng thái (stateful) như aggregation và join, windowing, xử lý dựa trên event-time, v.v. Đầu vào được đọc từ một hoặc nhiều topic để sinh đầu ra tới một hoặc nhiều topic — thực chất là biến đổi luồng đầu vào thành luồng đầu ra.
- [Kafka Connect API](https://kafka.apache.org/documentation.html#connect): xây dựng và chạy các connector import/export dữ liệu có thể tái sử dụng, tiêu thụ (đọc) hoặc sinh ra (ghi) luồng event từ/tới các hệ thống và ứng dụng bên ngoài để tích hợp với Kafka. Ví dụ, một connector tới cơ sở dữ liệu quan hệ như PostgreSQL có thể bắt mọi thay đổi trên một tập bảng. Tuy nhiên, trên thực tế bạn thường không cần tự viết connector, vì cộng đồng Kafka đã cung cấp sẵn hàng trăm connector dùng ngay được.

## Tiếp theo nên đi đâu

- Để thực hành với Kafka, hãy làm theo [Quickstart](https://kafka.apache.org/quickstart).
- Để hiểu Kafka chi tiết hơn, hãy đọc [Documentation](https://kafka.apache.org/documentation/). Bạn cũng có thể chọn đọc [sách và bài báo khoa học về Kafka](https://kafka.apache.org/books-and-papers).
- Duyệt qua các [Use Case](https://kafka.apache.org/powered-by) để xem người dùng trong cộng đồng toàn cầu đang khai thác giá trị từ Kafka như thế nào.
- Tham gia một [nhóm meetup Kafka tại địa phương](https://kafka.apache.org/events) và [xem các bài nói tại Kafka Summit](https://kafka-summit.org/past-events/), hội nghị chính của cộng đồng Kafka.

---

Trang tiếp theo: [Các trường hợp sử dụng](02-uses.md)
