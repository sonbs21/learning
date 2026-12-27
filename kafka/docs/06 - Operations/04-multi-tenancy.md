# Đa người thuê (Multi-Tenancy)

> Lập kế hoạch và thực hành vận hành cho Kafka cluster đa người thuê.
>
> Nguồn: <https://kafka.apache.org/44/operations/multi-tenancy/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan về Multi-Tenancy

Là một nền tảng event streaming có khả năng mở rộng cao, Kafka được nhiều người dùng như hệ thần kinh trung ương của mình, kết nối theo thời gian thực rất nhiều hệ thống và ứng dụng khác nhau từ nhiều nhóm và mảng kinh doanh. Những môi trường cluster đa người thuê (multi-tenant) như vậy đòi hỏi kiểm soát và quản lý phù hợp để đảm bảo các nhu cầu khác nhau này cùng tồn tại hoà bình. Phần này nêu bật các tính năng và thực hành tốt để thiết lập các môi trường dùng chung như vậy, giúp bạn vận hành các cluster đáp ứng SLA/OLA và giảm thiểu thiệt hại phụ có thể gây ra bởi "hàng xóm ồn ào" (noisy neighbors).

Multi-tenancy là một chủ đề nhiều mặt, bao gồm nhưng không giới hạn ở:

  * Tạo không gian người dùng cho các tenant (đôi khi gọi là namespace)
  * Cấu hình topic với chính sách lưu giữ dữ liệu và các thiết lập khác
  * Bảo mật topic và cluster bằng mã hoá, xác thực và phân quyền
  * Cô lập tenant bằng quota và giới hạn tốc độ
  * Giám sát và đo lường (metering)
  * Chia sẻ dữ liệu giữa các cluster (xem geo-replication)



## Tạo không gian người dùng (namespace) cho tenant bằng cách đặt tên topic

Quản trị viên Kafka vận hành một cluster đa người thuê thường cần định nghĩa không gian người dùng cho mỗi tenant. Trong phạm vi phần này, "không gian người dùng" là một tập các topic được nhóm lại dưới sự quản lý của một thực thể hoặc người dùng duy nhất.

Trong Kafka, đơn vị dữ liệu chính là topic. Người dùng có thể tạo và đặt tên cho từng topic. Họ cũng có thể xoá topic, nhưng không thể đổi tên topic trực tiếp. Thay vào đó, để đổi tên một topic, người dùng phải tạo topic mới, chuyển message từ topic gốc sang topic mới, rồi xoá topic gốc. Với điều này trong đầu, nên định nghĩa các không gian logic dựa trên một cấu trúc đặt tên topic phân cấp. Thiết lập này sau đó có thể kết hợp với các tính năng bảo mật, như ACL theo tiền tố (prefixed ACL), để cô lập các không gian và tenant khác nhau, đồng thời giảm thiểu chi phí quản trị cho việc bảo mật dữ liệu trong cluster.

Các không gian người dùng logic này có thể được nhóm theo nhiều cách, và lựa chọn cụ thể tuỳ thuộc vào cách tổ chức của bạn muốn sử dụng Kafka cluster. Các cách nhóm phổ biến nhất như sau.

_Theo nhóm hoặc đơn vị tổ chức:_ Ở đây, nhóm (team) là đơn vị tổng hợp chính. Trong một tổ chức mà các nhóm là người dùng chính của hạ tầng Kafka, đây có thể là cách nhóm tốt nhất.

Ví dụ cấu trúc đặt tên topic:

  * `<organization>.<team>.<dataset>.<event-name>`
(ví dụ "acme.infosec.telemetry.logins")



_Theo dự án hoặc sản phẩm:_ Ở đây, một nhóm quản lý nhiều hơn một dự án. Thông tin xác thực của họ sẽ khác nhau cho mỗi dự án, nên mọi kiểm soát và thiết lập luôn gắn với dự án.

Ví dụ cấu trúc đặt tên topic:

  * `<project>.<product>.<event-name>`
(ví dụ "mobility.payments.suspicious")



Thông thường không nên đưa một số thông tin vào tên topic, như thông tin có khả năng thay đổi theo thời gian (ví dụ tên của consumer dự kiến), hoặc là chi tiết kỹ thuật hay metadata đã có ở nơi khác (ví dụ số partition của topic và các thiết lập cấu hình khác).

Để áp đặt một cấu trúc đặt tên topic, có nhiều lựa chọn:

  * Dùng prefix ACL (xem [KIP-290](https://cwiki.apache.org/confluence/x/QpvLB)) để áp đặt một tiền tố chung cho tên topic. Ví dụ, nhóm A có thể chỉ được phép tạo các topic có tên bắt đầu bằng `payments.teamA.`.
  * Định nghĩa một `CreateTopicPolicy` tuỳ chỉnh (xem [KIP-108](https://cwiki.apache.org/confluence/x/Iw8IB) và thiết lập create.topic.policy.class.name) để áp đặt các mẫu đặt tên nghiêm ngặt. Các policy này linh hoạt nhất và có thể bao quát các mẫu và quy tắc phức tạp để phù hợp với nhu cầu của tổ chức.
  * Tắt quyền tạo topic cho người dùng thông thường bằng cách từ chối qua ACL, rồi dựa vào một quy trình bên ngoài để tạo topic thay cho người dùng (ví dụ bằng script hoặc bộ công cụ tự động hoá bạn ưa thích).
  * Cũng có thể hữu ích khi tắt tính năng tự động tạo topic theo nhu cầu của Kafka bằng cách đặt `auto.create.topics.enable=false` trong cấu hình broker. Lưu ý rằng bạn không nên chỉ dựa vào tuỳ chọn này.



## Cấu hình topic: lưu giữ dữ liệu và các thiết lập khác

Cấu hình của Kafka rất linh hoạt nhờ độ chi tiết cao, và hỗ trợ rất nhiều thiết lập cấu hình theo từng topic để giúp quản trị viên thiết lập cluster đa người thuê. Ví dụ, quản trị viên thường cần định nghĩa chính sách lưu giữ dữ liệu để kiểm soát lượng dữ liệu và/hoặc thời gian dữ liệu được lưu trong một topic, bằng các thiết lập như retention.bytes (kích thước) và retention.ms (thời gian). Điều này giới hạn mức tiêu thụ lưu trữ trong cluster, và giúp tuân thủ các yêu cầu pháp lý như GDPR.

## Bảo mật cluster và topic: xác thực, phân quyền, mã hoá

Vì tài liệu đã có một chương riêng về bảo mật, áp dụng cho mọi triển khai Kafka, phần này tập trung vào các cân nhắc bổ sung cho môi trường đa người thuê.

Thiết lập bảo mật cho Kafka chia thành ba nhóm chính, tương tự cách quản trị viên bảo mật các hệ thống dữ liệu client-server khác như cơ sở dữ liệu quan hệ và hệ thống messaging truyền thống.

  1. **Mã hoá** dữ liệu truyền giữa Kafka broker và Kafka client, giữa các broker, và giữa broker với các công cụ tuỳ chọn khác.
  2. **Xác thực** các kết nối từ Kafka client và ứng dụng tới Kafka broker, cũng như kết nối giữa các Kafka broker.
  3. **Phân quyền** các thao tác của client như tạo, xoá và thay đổi cấu hình topic; ghi event vào hoặc đọc event từ một topic; tạo và xoá ACL. Quản trị viên cũng có thể định nghĩa các policy tuỳ chỉnh để đặt thêm các hạn chế, như `CreateTopicPolicy` và `AlterConfigPolicy` (xem [KIP-108](https://cwiki.apache.org/confluence/x/Iw8IB) và các thiết lập create.topic.policy.class.name, alter.config.policy.class.name).



Khi bảo mật một môi trường Kafka đa người thuê, tác vụ quản trị phổ biến nhất thuộc nhóm thứ ba (phân quyền), tức là quản lý quyền của người dùng/client để cho phép hoặc từ chối truy cập vào một số topic, và qua đó vào dữ liệu do người dùng lưu trong cluster. Tác vụ này chủ yếu được thực hiện qua việc đặt danh sách kiểm soát truy cập (ACL). Ở đây, quản trị viên của môi trường đa người thuê đặc biệt được hưởng lợi từ việc áp dụng một cấu trúc đặt tên topic phân cấp như mô tả ở phần trước, vì họ có thể kiểm soát truy cập vào topic một cách thuận tiện qua prefixed ACL (`--resource-pattern-type Prefixed`). Điều này giảm đáng kể chi phí quản trị cho việc bảo mật topic trong môi trường đa người thuê: quản trị viên có thể tự cân nhắc giữa sự thuận tiện cao hơn cho developer (quyền thoáng hơn, dùng ít ACL hơn và rộng hơn) với bảo mật chặt chẽ hơn (quyền nghiêm ngặt hơn, dùng nhiều ACL hơn và hẹp hơn).

Trong ví dụ sau, người dùng Alice — thành viên mới của nhóm InfoSec thuộc tập đoàn ACME — được cấp quyền ghi vào mọi topic có tên bắt đầu bằng "acme.infosec.", như "acme.infosec.telemetry.logins" và "acme.infosec.syslogs.events".

```bash
# Grant permissions to user Alice
$ bin/kafka-acls.sh \
    --bootstrap-server localhost:9092 \
    --add --allow-principal User:Alice \
    --producer \
    --resource-pattern-type prefixed --topic acme.infosec.
```

Bạn có thể dùng cách tiếp cận tương tự để cô lập các khách hàng khác nhau trên cùng một cluster dùng chung.

## Cô lập tenant: quota, giới hạn tốc độ, throttle

Cluster đa người thuê nói chung nên được cấu hình quota, để bảo vệ khỏi việc người dùng (tenant) tiêu tốn quá nhiều tài nguyên cluster, chẳng hạn khi họ cố ghi hoặc đọc khối lượng dữ liệu rất lớn, hoặc gửi request tới broker với tốc độ quá cao. Điều này có thể gây nghẽn mạng, độc chiếm tài nguyên broker và ảnh hưởng tới các client khác — tất cả những điều bạn muốn tránh trong một môi trường dùng chung.

**Quota client:** Kafka hỗ trợ nhiều loại quota client (theo user principal). Vì quota của một client áp dụng bất kể client đó ghi vào hay đọc từ topic nào, chúng là công cụ thuận tiện và hiệu quả để phân bổ tài nguyên trong cluster đa người thuê. Ví dụ, quota tốc độ request giúp hạn chế ảnh hưởng của một người dùng tới mức sử dụng CPU của broker, bằng cách giới hạn thời gian broker dành cho [đường xử lý request](https://kafka.apache.org/protocol.html) của người dùng đó, vượt quá thì throttle bắt đầu có hiệu lực. Trong nhiều tình huống, cô lập người dùng bằng quota tốc độ request có tác động lớn hơn trong cluster đa người thuê so với đặt quota băng thông mạng vào/ra, vì việc broker dùng quá nhiều CPU để xử lý request sẽ làm giảm băng thông thực tế mà broker có thể phục vụ. Ngoài ra, quản trị viên cũng có thể định nghĩa quota cho các thao tác trên topic — như tạo, xoá và thay đổi — để tránh Kafka cluster bị quá tải bởi các thao tác topic đồng thời ở mức cao (xem [KIP-599](https://cwiki.apache.org/confluence/x/6DLcC) và loại quota `controller_mutation_rate`).

**Quota server:** Kafka cũng hỗ trợ nhiều loại quota phía broker. Ví dụ, quản trị viên có thể đặt giới hạn cho tốc độ broker chấp nhận kết nối mới, đặt số kết nối tối đa trên mỗi broker, hoặc đặt số kết nối tối đa được phép từ một địa chỉ IP cụ thể.

Để biết thêm thông tin, vui lòng xem phần tổng quan về quota và cách đặt quota.

## Giám sát và đo lường (Monitoring and Metering)

Giám sát là một chủ đề rộng hơn, được đề cập ở phần khác trong tài liệu. Quản trị viên của bất kỳ môi trường Kafka nào, nhưng đặc biệt là môi trường đa người thuê, nên thiết lập giám sát theo các hướng dẫn đó. Kafka hỗ trợ rất nhiều metric, như tốc độ các lần xác thực thất bại, độ trễ request, độ trễ (lag) của consumer, tổng số consumer group, các metric về quota mô tả ở phần trước, và nhiều metric khác.

Ví dụ, có thể cấu hình giám sát để theo dõi kích thước của các topic-partition (bằng metric JMX `kafka.log.Log.Size.<TOPIC-NAME>`), và qua đó tổng kích thước dữ liệu lưu trong một topic. Sau đó bạn có thể định nghĩa cảnh báo khi các tenant trên cluster dùng chung sắp dùng quá nhiều dung lượng lưu trữ.

## Multi-Tenancy và Geo-Replication

Kafka cho phép bạn chia sẻ dữ liệu giữa các cluster khác nhau, có thể nằm ở các vùng địa lý, datacenter khác nhau, v.v. Ngoài các trường hợp sử dụng như khôi phục sau thảm hoạ, chức năng này hữu ích khi một thiết lập đa người thuê cần chia sẻ dữ liệu giữa các cluster. Xem phần [Geo-Replication (Mirror dữ liệu giữa các cluster)](03-geo-replication.md) để biết thêm thông tin.

## Các cân nhắc khác

**Hợp đồng dữ liệu (data contract):** Bạn có thể cần định nghĩa hợp đồng dữ liệu giữa producer và consumer của dữ liệu trong một cluster, bằng cách dùng event schema. Điều này đảm bảo các event được ghi vào Kafka luôn có thể được đọc lại đúng cách, và ngăn các event sai định dạng hoặc bị hỏng bị ghi vào. Cách tốt nhất để đạt được điều này là triển khai một schema registry cùng với cluster. (Kafka không đi kèm schema registry, nhưng có các hiện thực của bên thứ ba.) Schema registry quản lý các event schema và ánh xạ schema tới topic, để producer biết topic nào chấp nhận loại event (schema) nào, và consumer biết cách đọc và phân tích event trong một topic. Một số hiện thực registry còn cung cấp thêm chức năng, như tiến hoá schema (schema evolution), lưu lịch sử mọi schema, và thiết lập tương thích schema.

---

Trang trước: [Geo-Replication](03-geo-replication.md) · Trang tiếp theo: [Phiên bản Java](05-java-version.md)
