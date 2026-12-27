# Các thao tác Kafka cơ bản (Basic Kafka Operations)

> Các tác vụ quản trị Kafka cluster thường gặp và các công cụ dòng lệnh.
>
> Nguồn: <https://kafka.apache.org/44/operations/basic-kafka-operations/> (Apache Kafka 4.4, Apache License 2.0)

Phần này điểm qua các thao tác phổ biến nhất mà bạn sẽ thực hiện trên Kafka cluster. Mọi công cụ được nhắc tới trong phần này đều có trong thư mục `bin/` của bản phân phối Kafka, và mỗi công cụ sẽ in chi tiết mọi tuỳ chọn dòng lệnh có thể dùng nếu được chạy mà không có tham số.

## Thêm và xoá topic

Bạn có thể thêm topic thủ công, hoặc để topic được tự động tạo khi dữ liệu lần đầu được publish vào một topic chưa tồn tại. Nếu topic được tự động tạo, bạn có thể muốn tinh chỉnh các cấu hình topic mặc định dùng cho topic tự động tạo.

Topic được thêm và sửa đổi bằng công cụ topic:

```bash
$ bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic my_topic_name \
    --partitions 20 --replication-factor 3 --config x=y
```

Replication factor điều khiển số server sẽ replicate mỗi message được ghi. Nếu replication factor là 3 thì tối đa 2 server có thể hỏng trước khi bạn mất quyền truy cập dữ liệu. Chúng tôi khuyên dùng replication factor 2 hoặc 3 để bạn có thể khởi động lại máy một cách trong suốt mà không làm gián đoạn việc tiêu thụ dữ liệu.

Số partition điều khiển số log mà topic sẽ được chia nhỏ (shard) thành. Số partition có nhiều ảnh hưởng. Trước hết, mỗi partition phải nằm gọn trên một server duy nhất. Vì vậy nếu bạn có 20 partition, toàn bộ tập dữ liệu (cùng tải đọc và ghi) sẽ được xử lý bởi không quá 20 server (không tính replica). Cuối cùng, số partition ảnh hưởng tới mức song song tối đa của consumer. Điều này được thảo luận chi tiết hơn trong phần khái niệm.

Mỗi log partition đã chia nhỏ được đặt trong thư mục riêng dưới thư mục log của Kafka. Tên thư mục gồm tên topic, nối thêm dấu gạch ngang (-) và partition id. Vì tên thư mục thông thường không được dài quá 255 ký tự, độ dài tên topic sẽ bị giới hạn. Chúng tôi giả định số partition sẽ không bao giờ vượt quá 100.000. Do đó, tên topic không được dài quá 249 ký tự. Như vậy tên thư mục còn vừa đủ chỗ cho một dấu gạch ngang và partition id có thể dài tới 5 chữ số.

Các cấu hình thêm vào trên dòng lệnh sẽ ghi đè các thiết lập mặc định của server, ví dụ như thời gian lưu giữ dữ liệu. Toàn bộ các cấu hình theo topic được ghi trong tài liệu tại đây.

## Sửa đổi topic

Bạn có thể thay đổi cấu hình hoặc cách phân partition của một topic bằng cùng công cụ topic.

Để thêm partition, bạn có thể làm:

```bash
$ bin/kafka-topics.sh --bootstrap-server localhost:9092 --alter --topic my_topic_name \
    --partitions 40
```

**Lưu ý:** Việc tăng số partition của một topic một cách động có nhiều điểm cần cân nhắc quan trọng và tác dụng phụ tiềm ẩn:

  * **Thay đổi phân bổ key**: Nếu dữ liệu được phân partition theo `hash(key) % number_of_partitions`, logic ánh xạ của partitioner mặc định sẽ thay đổi khi số partition tăng. Điều này có nghĩa các message có cùng key có thể được định tuyến tới partition khác sau khi mở rộng, có thể ảnh hưởng tới đảm bảo thứ tự message của các key hiện có. Kafka sẽ không cố tự động phân bổ lại dữ liệu hiện có.
  * **Nguy cơ mất dữ liệu với `auto.offset.reset=latest`**: Các consumer hiện có được cấu hình `auto.offset.reset=latest` có thể bỏ lỡ các message được produce vào partition mới trong khoảng thời gian giữa lúc tạo partition và lúc consumer phát hiện ra nó. Điều này xảy ra vì consumer có thể không phát hiện ngay các partition mới, và mọi message được produce vào các partition đó trước khi consumer rebalance sẽ bị bỏ qua.
    **Khuyến nghị:** Dùng `auto.offset.reset=by_duration:<duration>` thay cho `latest` với các consumer đọc từ topic mà số partition có thể tăng. Khi một partition chưa có offset đã commit, `by_duration` thực hiện tra cứu `ListOffsets` cho thời điểm `now() - duration` để xác định vị trí bắt đầu. Nếu timestamp đích sớm hơn thời điểm tạo partition, việc tra cứu trả về offset sớm nhất có sẵn của partition (log start offset), đảm bảo các record được produce trong khoảng trống phát hiện partition vẫn được tiêu thụ. Consumer có offset đã commit hợp lệ không bị ảnh hưởng, nên việc khởi động lại không phát lại dữ liệu lịch sử.

    Chọn `<duration>` đủ để bao phủ độ trễ phát hiện partition trong trường hợp xấu nhất của giao thức group đang dùng:

    | Giao thức group | Cơ chế phát hiện | Cấu hình chi phối (mặc định) | Giá trị by_duration khuyến nghị |
    |----------------------|------------------------------------------------|-----------------------------------------------------------------|-------------------------------------------------------|
    | `consumer` (KIP-848) | Server đẩy phân công ở lần heartbeat tiếp theo | `group.consumer.heartbeat.interval.ms` (`5000` ms, phía server) | `PT5S` hoặc cao hơn khoảng heartbeat một chút |
    | `classic`            | Client định kỳ làm mới metadata                | `metadata.max.age.ms` (`300000` ms, phía client)                | `PT6M` hoặc cao hơn `metadata.max.age.ms` một chút  |

    Nếu khoảng heartbeat hoặc `metadata.max.age.ms` được chỉnh khác giá trị mặc định, hãy tăng `<duration>` tương ứng. **Hãy lưu ý sự đánh đổi:** khác với `latest`, `by_duration` khiến consumer đọc lùi xa hơn vào phần dữ liệu tồn đọng. Mỗi khi một partition chưa có offset đã commit — bao gồm cả consumer group hoàn toàn mới hoặc partition được phân công lần đầu — consumer sẽ bắt đầu tại `now() - duration` và do đó phát lại tối đa lượng record đã produce trong khoảng `<duration>`, thay vì nhảy thẳng tới cuối log. Hãy giữ `<duration>` nhỏ nhất mà độ trễ phát hiện cho phép để lượng phát lại này có giới hạn; dù vậy, nó vẫn không đáng kể so với việc phát lại toàn bộ lịch sử từ log start offset của partition.

    **Yêu cầu đồng bộ đồng hồ:** `by_duration` tính timestamp đích bằng thời gian đồng hồ của client (`now() - duration`), trong khi việc tra cứu `ListOffsets` so sánh nó với timestamp của message phía broker. Vì vậy cần đồng bộ đồng hồ chính xác giữa client và broker. Nếu đồng hồ client chạy nhanh hơn broker, consumer có thể bắt đầu từ một vị trí quá gần hiện tại và bỏ qua record. Nếu đồng hồ client chạy chậm hơn, consumer có thể bắt đầu quá sớm và phát lại dữ liệu lịch sử.
  * **Độ trễ lan truyền metadata**: Partition mới không hiển thị ngay với producer và consumer do khoảng thời gian làm mới metadata (điều khiển bởi `metadata.max.age.ms`). Sẽ có một khoảng ngắn client không biết về partition mới, có thể dẫn tới phân bổ message không đều hoặc consumer bị trễ (lag).
  * **Rủi ro với topic nội bộ**: Người dùng **không bao giờ** được tự tăng số partition của các topic state nội bộ của Kafka như `__consumer_offsets`, `__transaction_state`, `__share_group_state` hay `__cluster_metadata`. Làm vậy có thể phá vỡ logic ánh xạ coordinator, gây không nhất quán trạng thái, và dẫn tới hỏng dữ liệu hoặc hệ thống bị lỗi. Các topic này được Kafka quản lý tự động và không nên bị sửa đổi thủ công.

Để thêm cấu hình:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type topics --entity-name my_topic_name --alter --add-config x=y
```

Để xoá một cấu hình:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --entity-type topics --entity-name my_topic_name --alter --delete-config x
```

Và cuối cùng là xoá một topic:

```bash
$ bin/kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic my_topic_name
```

Kafka hiện không hỗ trợ giảm số partition của một topic.

Hướng dẫn thay đổi replication factor của một topic có tại đây.

## Tắt máy êm (Graceful shutdown)

Kafka cluster sẽ tự động phát hiện mọi broker bị tắt hoặc bị lỗi, và bầu leader mới cho các partition trên máy đó. Điều này xảy ra dù server bị lỗi hay được chủ động tắt để bảo trì hoặc thay đổi cấu hình. Với các trường hợp chủ động, Kafka hỗ trợ một cơ chế dừng server êm hơn là chỉ kill nó. Khi một server được dừng êm, nó sẽ tận dụng hai tối ưu:

  1. Nó sẽ đồng bộ (sync) mọi log xuống đĩa để tránh phải phục hồi log khi khởi động lại (tức là kiểm tra checksum của mọi message ở phần đuôi log). Việc phục hồi log tốn thời gian, nên điều này giúp tăng tốc các lần khởi động lại có chủ đích.
  2. Nó sẽ chuyển mọi partition mà server đang làm leader sang các replica khác trước khi tắt. Điều này giúp chuyển giao leader nhanh hơn và giảm thời gian mỗi partition không khả dụng xuống chỉ còn vài mili giây.

Việc đồng bộ log sẽ tự động diễn ra mỗi khi server được dừng theo cách khác với hard kill, nhưng việc chuyển leader có kiểm soát đòi hỏi dùng một thiết lập đặc biệt:

```properties
controlled.shutdown.enable=true
```

Lưu ý rằng controlled shutdown chỉ thành công nếu _mọi_ partition được host trên broker đều có replica (tức replication factor lớn hơn 1 _và_ ít nhất một trong các replica đó còn sống). Đây nói chung là điều bạn muốn, vì tắt replica cuối cùng sẽ khiến topic partition đó không khả dụng.

## Cân bằng leader (Balancing leadership)

Mỗi khi một broker dừng hoặc crash, vai trò leader của các partition trên broker đó được chuyển sang các replica khác. Khi broker được khởi động lại, nó sẽ chỉ là follower cho mọi partition của mình, nghĩa là nó sẽ không được dùng cho việc đọc và ghi của client.

Để tránh sự mất cân bằng này, Kafka có khái niệm preferred replica (replica ưu tiên). Nếu danh sách replica của một partition là 1,5,9 thì node 1 được ưu tiên làm leader hơn node 5 hoặc 9, vì nó đứng trước trong danh sách replica. Mặc định, Kafka cluster sẽ cố trả lại vai trò leader cho các preferred replica. Hành vi này được cấu hình bằng:

```properties
auto.leader.rebalance.enable=true
```

Bạn cũng có thể đặt giá trị này là false, nhưng khi đó bạn sẽ cần tự trả lại vai trò leader cho các replica đã khôi phục bằng cách chạy lệnh:

```bash
$ bin/kafka-leader-election.sh --bootstrap-server localhost:9092 --election-type preferred --all-topic-partitions
```

## Cân bằng replica giữa các rack

Tính năng nhận biết rack (rack awareness) phân tán các replica của cùng một partition trên các rack khác nhau. Điều này mở rộng các đảm bảo mà Kafka cung cấp khi broker bị lỗi sang cả trường hợp rack bị lỗi, hạn chế rủi ro mất dữ liệu nếu mọi broker trên một rack cùng hỏng. Tính năng này cũng có thể áp dụng cho các cách nhóm broker khác, như availability zone trên EC2.

Bạn có thể chỉ định một broker thuộc một rack cụ thể bằng cách thêm thuộc tính vào cấu hình broker:

```properties
broker.rack=my-rack-id
```

Khi một topic được tạo, sửa đổi, hoặc replica được phân bổ lại, ràng buộc về rack sẽ được tôn trọng, đảm bảo replica trải trên nhiều rack nhất có thể (một partition sẽ trải trên min(#rack, replication-factor) rack khác nhau).

Thuật toán dùng để phân replica cho broker đảm bảo số leader trên mỗi broker là không đổi, bất kể broker được phân bổ giữa các rack thế nào. Điều này đảm bảo throughput cân bằng.

Tuy nhiên, nếu các rack được gán số broker khác nhau, việc phân bổ replica sẽ không đều. Rack có ít broker hơn sẽ nhận nhiều replica hơn, nghĩa là chúng dùng nhiều dung lượng lưu trữ hơn và tốn nhiều tài nguyên hơn cho replication. Vì vậy, nên cấu hình số broker bằng nhau trên mỗi rack.

## Mirror dữ liệu giữa các cluster và Geo-replication

Quản trị viên Kafka có thể định nghĩa các luồng dữ liệu vượt qua ranh giới của từng Kafka cluster, datacenter hoặc vùng địa lý. Vui lòng xem phần Geo-Replication để biết thêm thông tin.

## Kiểm tra vị trí của consumer

Đôi khi việc xem vị trí của consumer là hữu ích. Chúng tôi có một công cụ hiển thị vị trí của mọi consumer trong một consumer group, cũng như chúng đang tụt lại bao xa so với cuối log. Chạy công cụ này trên consumer group tên _my-group_ đang tiêu thụ topic tên _my-topic_ sẽ trông như sau:

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group my-group
TOPIC                          PARTITION  CURRENT-OFFSET  LOG-END-OFFSET  LAG        CONSUMER-ID                                       HOST                           CLIENT-ID
my-topic                       0          2               4               2          consumer-1-029af89c-873c-4751-a720-cefd41a669d6   /127.0.0.1                     consumer-1
my-topic                       1          2               3               1          consumer-1-029af89c-873c-4751-a720-cefd41a669d6   /127.0.0.1                     consumer-1
my-topic                       2          2               3               1          consumer-2-42c1abd4-e3b2-425d-a8bb-e1ea49b29bb2   /127.0.0.1                     consumer-2
```

## Quản lý group

Với công cụ GroupCommand, ta có thể liệt kê group của mọi loại, bao gồm consumer group, share group và streams group. Mỗi loại group có công cụ riêng để quản trị group loại đó. Với streams group, hãy dùng công cụ [bin/kafka-streams-groups.sh](https://kafka.apache.org/44/streams/developer-guide/kafka-streams-group-sh/) để liệt kê, mô tả (bao gồm cả topology xử lý của group qua `--describe --topology`, khi broker có cấu hình [topology description plugin](https://kafka.apache.org/44/streams/developer-guide/topology-description-plugin/)), và xoá streams group. Ví dụ, để liệt kê mọi group trong cluster:

```bash
$ bin/kafka-groups.sh --bootstrap-server localhost:9092 --list
GROUP                    TYPE                     PROTOCOL
my-consumer-group        Consumer                 consumer
my-share-group           Share                    share
```

## Quản lý consumer group

Với công cụ ConsumerGroupCommand, ta có thể liệt kê, mô tả hoặc xoá consumer group. Consumer group có thể được xoá thủ công, hoặc tự động khi offset đã commit gần nhất của group đó hết hạn. Việc xoá thủ công chỉ hoạt động nếu group không có thành viên nào đang hoạt động. Ví dụ, để liệt kê mọi consumer group trên mọi topic:

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list
test-consumer-group
```

Để xem offset, như đã nói trước đó, ta "describe" consumer group như sau:

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group my-group
TOPIC           PARTITION  CURRENT-OFFSET  LOG-END-OFFSET  LAG             CONSUMER-ID                                    HOST            CLIENT-ID
topic3          0          241019          395308          154289          consumer2-e76ea8c3-5d30-4299-9005-47eb41f3d3c4 /127.0.0.1      consumer2
topic2          1          520678          803288          282610          consumer2-e76ea8c3-5d30-4299-9005-47eb41f3d3c4 /127.0.0.1      consumer2
topic3          1          241018          398817          157799          consumer2-e76ea8c3-5d30-4299-9005-47eb41f3d3c4 /127.0.0.1      consumer2
topic1          0          854144          855809          1665            consumer1-3fc8d6f1-581a-4472-bdf3-3515b4aee8c1 /127.0.0.1      consumer1
topic2          0          460537          803290          342753          consumer1-3fc8d6f1-581a-4472-bdf3-3515b4aee8c1 /127.0.0.1      consumer1
topic3          2          243655          398812          155157          consumer4-117fe4d3-c6c1-4178-8ee9-eb4a3954bee0 /127.0.0.1      consumer4
```

Lưu ý rằng nếu consumer group dùng giao thức consumer, admin client cần quyền DESCRIBE trên mọi topic được dùng trong group (các topic mà thành viên subscribe). Ngược lại, giao thức classic không yêu cầu quyền DESCRIBE trên mọi topic. Có một số tuỳ chọn "describe" bổ sung có thể dùng để cung cấp thông tin chi tiết hơn về một consumer group:

  * \--members: Tuỳ chọn này cung cấp danh sách mọi thành viên đang hoạt động trong consumer group.

    ```bash
    $ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group my-group --members
    CONSUMER-ID                                    HOST            CLIENT-ID       #PARTITIONS
    consumer1-3fc8d6f1-581a-4472-bdf3-3515b4aee8c1 /127.0.0.1      consumer1       2
    consumer4-117fe4d3-c6c1-4178-8ee9-eb4a3954bee0 /127.0.0.1      consumer4       1
    consumer2-e76ea8c3-5d30-4299-9005-47eb41f3d3c4 /127.0.0.1      consumer2       3
    consumer3-ecea43e4-1f01-479f-8349-f9130b75d8ee /127.0.0.1      consumer3       0
    ```

  * \--members --verbose: Ngoài thông tin do tuỳ chọn "--members" ở trên cung cấp, tuỳ chọn này còn cho biết các partition được phân công cho mỗi thành viên.

    ```bash
    $ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group my-group --members --verbose
    CONSUMER-ID                                    HOST            CLIENT-ID       #PARTITIONS     ASSIGNMENT
    consumer1-3fc8d6f1-581a-4472-bdf3-3515b4aee8c1 /127.0.0.1      consumer1       2               topic1(0), topic2(0)
    consumer4-117fe4d3-c6c1-4178-8ee9-eb4a3954bee0 /127.0.0.1      consumer4       1               topic3(2)
    consumer2-e76ea8c3-5d30-4299-9005-47eb41f3d3c4 /127.0.0.1      consumer2       3               topic2(1), topic3(0,1)
    consumer3-ecea43e4-1f01-479f-8349-f9130b75d8ee /127.0.0.1      consumer3       0               -
    ```

  * \--offsets: Đây là tuỳ chọn describe mặc định, cho cùng kết quả với tuỳ chọn "--describe".
  * \--state: Tuỳ chọn này cung cấp thông tin hữu ích ở cấp group.

    ```bash
    $ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group my-group --state
    COORDINATOR (ID)          ASSIGNMENT-STRATEGY       STATE                #MEMBERS
    localhost:9092 (0)        range                     Stable               4
    ```


Để xoá thủ công một hoặc nhiều consumer group, có thể dùng tuỳ chọn "--delete":

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --delete --group my-group --group my-other-group
Deletion of requested consumer groups ('my-group', 'my-other-group') was successful.
```

Để đặt lại offset của một consumer group, có thể dùng tuỳ chọn "--reset-offsets". Tuỳ chọn này hỗ trợ một consumer group mỗi lần. Nó yêu cầu xác định một trong các phạm vi sau: --all-topics hoặc --topic. Phải chọn một phạm vi, trừ khi bạn dùng kịch bản '--from-file'. Ngoài ra, trước hết hãy đảm bảo các instance consumer không hoạt động. Xem [KIP-122](https://cwiki.apache.org/confluence/x/_iEIB) để biết thêm chi tiết.

Nó có 3 tuỳ chọn thực thi:

  * \--dry-run : hiển thị những offset sẽ được đặt lại (mặc định).
  * \--execute : thực thi quá trình --reset-offsets.
  * \--export : sinh thông tin đặt lại offset ở định dạng CSV để xuất ra file.



\--reset-offsets cũng có các kịch bản sau để lựa chọn:

  * \--to-datetime <String: datetime> : Đặt lại offset về offset tại thời điểm datetime. Định dạng: 'YYYY-MM-DDThh:mm:ss.sss'
  * \--to-earliest : Đặt lại offset về offset sớm nhất.
  * \--to-latest : Đặt lại offset về offset mới nhất.
  * \--shift-by <Long: number-of-offsets> : Đặt lại offset bằng cách dịch offset hiện tại đi 'n', trong đó 'n' có thể dương hoặc âm.
  * \--from-file : Đặt lại offset về các giá trị được định nghĩa trong file CSV.
  * \--to-current : Đặt lại offset về offset hiện tại.
  * \--by-duration <String: duration> : Đặt lại offset về offset cách timestamp hiện tại một khoảng duration. Định dạng: 'PnDTnHnMnS'
  * \--to-offset : Đặt lại offset về một offset cụ thể.

Lưu ý rằng các offset nằm ngoài phạm vi sẽ được điều chỉnh về cuối offset có sẵn. Ví dụ, nếu offset cuối là 10 và yêu cầu dịch offset là 15, thì offset 10 sẽ thực sự được chọn.

Ví dụ, để đặt lại offset của một consumer group về offset mới nhất:

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --reset-offsets --group my-group --topic topic1 --to-latest
TOPIC                          PARTITION  NEW-OFFSET
topic1                         0          0
```

## Quản lý share group

Dùng công cụ ShareGroupCommand để liệt kê, mô tả hoặc xoá share group. Chỉ những share group không có thành viên nào đang hoạt động mới có thể bị xoá. Ví dụ, để liệt kê mọi share group trong cluster:

```bash
$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --list
my-share-group
```

Để xem start offset và độ trễ (lag) hiện tại, dùng tuỳ chọn "--describe":

```bash
$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --describe --group my-share-group
GROUP           TOPIC           PARTITION  START-OFFSET  LAG
my-share-group  topic1          0          4             0
```

Start offset là offset sớm nhất của các record đang dở (in-flight) đang được xem xét để giao cho share consumer. Một số record sau start offset có thể đã hoàn tất việc giao. LƯU Ý: Admin client cần quyền DESCRIBE trên mọi topic được dùng trong group. Có nhiều tuỳ chọn --describe cung cấp thông tin chi tiết hơn về một share group:

  * \--members: Mô tả các thành viên đang hoạt động trong share group.

    ```bash
    $ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --describe --group my-share-group --members
    GROUP           CONSUMER-ID            HOST            CLIENT-ID              #PARTITIONS  ASSIGNMENT
    my-share-group  94wrSQNmRda9Q6sk6jMO6Q /127.0.0.1      console-share-consumer 1            topic1:0
    my-share-group  EfI0sha8QSKSrL_-I_zaTA /127.0.0.1      console-share-consumer 1            topic1:0
    ```

Bạn có thể thấy cả hai thành viên đều được phân công cùng một partition mà chúng đang chia sẻ.
  * \--offsets: Tuỳ chọn describe mặc định. Cho cùng kết quả với tuỳ chọn "--describe".
  * \--state: Mô tả tóm tắt trạng thái của share group.

    ```bash
    $ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --describe --group my-share-group --state
    GROUP           COORDINATOR (ID)          STATE           #MEMBERS
    my-share-group  localhost:9092  (1)       Stable          2
    ```




Để đặt lại offset của một share group, dùng tuỳ chọn "--reset-offsets":

Nó có 3 tuỳ chọn thực thi:

  * \--dry-run : hiển thị những offset sẽ được đặt lại.
  * \--execute : thực thi quá trình --reset-offsets.
  * \--export : sinh thông tin đặt lại offset ở định dạng CSV để xuất ra file.



\--reset-offsets cũng có các kịch bản sau để lựa chọn:

  * \--to-datetime <String: datetime> : Đặt lại offset về offset tại thời điểm datetime. Định dạng: 'YYYY-MM-DDThh:mm:ss.sss'
  * \--to-earliest : Đặt lại offset về offset sớm nhất.
  * \--to-latest : Đặt lại offset về offset mới nhất.
  * \--from-file : Đặt lại offset về các giá trị được định nghĩa trong file CSV.
  * \--to-current : Đặt lại offset về offset hiện tại.
  * \--to-offset : Đặt lại offset về một offset cụ thể.



Ví dụ, để đặt lại offset của một share group về offset mới nhất:

```bash
$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --reset-offsets --group my-share-group --topic topic1 --to-latest --execute
GROUP           TOPIC           PARTITION  NEW-OFFSET
my-share-group  topic1          0          10
```

Ví dụ, bạn có thể xuất offset hiện tại từ một consumer group không hoạt động và dùng chúng để đặt offset cho một share group:

```bash
$ bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --reset-offsets --group my-group --all-topics --to-current --dry-run --export > FILE.CSV

$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --reset-offsets --group my-share-group --from-file FILE.CSV --execute
GROUP           TOPIC           PARTITION  NEW-OFFSET
my-share-group  topic1          0          10
```


Để xoá offset của từng topic trong share group, dùng tuỳ chọn "--delete-offsets":

```bash
$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --delete-offsets --group my-share-group --topic topic1
TOPIC           STATUS
topic1          Successful
```

Để xoá một hoặc nhiều share group, dùng tuỳ chọn "--delete":

```bash
$ bin/kafka-share-groups.sh --bootstrap-server localhost:9092 --delete --group my-share-group
Deletion of requested share groups ('my-share-group') was successful.
```

## Cấu hình dead-letter queue (DLQ) cho share group

Dead-letter queue của share group được bật nếu feature `share.version` ít nhất là 2:

```bash
$ bin/kafka-features.sh --bootstrap-server localhost:9092 describe | grep share.version
Feature: share.version                             SupportedMinVersion: 0                SupportedMaxVersion: 2                FinalizedVersionLevel: 2                Epoch: 106
```

Đặt topic DLQ cho share group:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config "errors.deadletterqueue.topic.name=dlq.gs1dlqtopic" --entity-type groups --entity-name my-share-group
Completed updating config for group my-share-group.
```

Để bật việc tự động tạo topic DLQ cho share group (mặc định tắt):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config "errors.deadletterqueue.auto.create.topics.enable=true" --entity-type brokers --entity-default
Completed updating default config for brokers in the cluster.
```

Để dùng một Kafka topic của riêng bạn làm topic DLQ cho share group, bạn phải đặt một số cấu hình động trên topic DLQ sau khi tạo. Nếu cấu hình động cấp cluster để tự động tạo topic DLQ cho share group được bật (`errors.deadletterqueue.auto.create.topics.enable=true`), các cấu hình này sẽ được tự động gắn vào các topic được tự động tạo.

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config "errors.deadletterqueue.group.enable=true" --entity-type topics --entity-name dlq.gs1dlqtopic
Completed updating config for topic dlq.gs1dlqtopic.
```

Để đổi tiền tố topic DLQ mặc định `dlq.` của share group, đặt cấu hình cluster động `errors.deadletterqueue.topic.name.prefix` thành giá trị mong muốn. Giá trị mặc định là `dlq.`.

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config "errors.deadletterqueue.topic.name.prefix=com.mycompany.dlq." --entity-type brokers --entity-default
Completed updating default config for brokers in the cluster.
```

Mặc định, các record ghi vào topic DLQ chỉ chứa metadata về record nguồn như topic, partition và offset. Bạn có thể đặt cấu hình `errors.deadletterqueue.copy.record.enable` cho share group để key và value của record nguồn được sao chép vào topic DLQ.

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config "errors.deadletterqueue.copy.record.enable=true" --entity-type groups --entity-name my-share-group
Completed updating config for group my-share-group.
```

## Mở rộng cluster

Thêm server vào Kafka cluster rất dễ, chỉ cần gán cho chúng một broker id duy nhất và khởi động Kafka trên các server mới. Tuy nhiên, các server mới này sẽ không tự động được phân công partition dữ liệu nào, nên trừ khi partition được chuyển sang chúng, chúng sẽ không làm việc gì cho đến khi có topic mới được tạo. Vì vậy, thường khi thêm máy vào cluster, bạn sẽ muốn chuyển một phần dữ liệu hiện có sang các máy này.

Quá trình chuyển dữ liệu được khởi động thủ công nhưng hoàn toàn tự động. Bên dưới, Kafka sẽ thêm server mới làm follower của partition đang được chuyển và cho phép nó replicate đầy đủ dữ liệu hiện có trong partition đó. Khi server mới đã replicate đầy đủ nội dung của partition này và tham gia vào tập in-sync replica, một trong các replica hiện có sẽ xoá dữ liệu partition của mình.

Công cụ phân công lại partition (partition reassignment tool) có thể dùng để di chuyển partition giữa các broker. Một phân bổ partition lý tưởng sẽ đảm bảo tải dữ liệu và kích thước partition đồng đều trên mọi broker. Công cụ phân công lại partition không có khả năng tự động nghiên cứu phân bổ dữ liệu trong Kafka cluster và di chuyển partition để đạt phân bổ tải đồng đều. Vì vậy, quản trị viên phải tự xác định những topic hay partition nào cần được di chuyển.

Công cụ phân công lại partition có thể chạy ở 3 chế độ loại trừ lẫn nhau:

  * \--generate: Ở chế độ này, với một danh sách topic và một danh sách broker cho trước, công cụ sinh ra một phương án phân công lại ứng viên để chuyển mọi partition của các topic chỉ định sang các broker mới. Tuỳ chọn này chỉ đơn thuần cung cấp một cách tiện lợi để sinh kế hoạch phân công lại partition từ danh sách topic và broker đích.
  * \--execute: Ở chế độ này, công cụ khởi động việc phân công lại partition dựa trên kế hoạch phân công lại do người dùng cung cấp (qua tuỳ chọn --reassignment-json-file). Đây có thể là một kế hoạch tuỳ chỉnh do quản trị viên tự soạn, hoặc được sinh ra bằng tuỳ chọn --generate.
  * \--verify: Ở chế độ này, công cụ kiểm tra trạng thái phân công lại của mọi partition được liệt kê trong lần --execute gần nhất. Trạng thái có thể là hoàn tất thành công, thất bại, hoặc đang diễn ra.



### Tự động chuyển dữ liệu sang máy mới

Công cụ phân công lại partition có thể dùng để chuyển một số topic khỏi tập broker hiện tại sang các broker mới thêm. Điều này thường hữu ích khi mở rộng một cluster hiện có, vì chuyển toàn bộ topic sang tập broker mới dễ hơn chuyển từng partition một. Khi dùng cho mục đích này, người dùng cần cung cấp danh sách topic cần chuyển sang tập broker mới và danh sách broker mới đích. Công cụ sau đó phân bổ đều mọi partition của danh sách topic đã cho trên tập broker mới. Trong quá trình chuyển, replication factor của topic được giữ nguyên. Thực chất, replica của mọi partition thuộc danh sách topic đầu vào được chuyển từ tập broker cũ sang các broker mới thêm.

Ví dụ, ví dụ sau sẽ chuyển mọi partition của các topic foo1, foo2 sang tập broker mới 5,6. Khi kết thúc, mọi partition của topic foo1 và foo2 sẽ _chỉ_ tồn tại trên broker 5,6.

Vì công cụ nhận danh sách topic đầu vào dưới dạng file json, trước tiên bạn cần xác định các topic muốn chuyển và tạo file json như sau:

```bash
$ cat topics-to-move.json
{
  "topics": [
    { "topic": "foo1" },
    { "topic": "foo2" }
  ],
  "version": 1
}
```

Khi file json đã sẵn sàng, dùng công cụ phân công lại partition để sinh một phương án phân công ứng viên:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --topics-to-move-json-file topics-to-move.json --broker-list "5,6" --generate
Current partition replica assignment
{"version":1,
 "partitions":[{"topic":"foo1","partition":0,"replicas":[2,1],"log_dirs":["any"]},
               {"topic":"foo1","partition":1,"replicas":[1,3],"log_dirs":["any"]},
               {"topic":"foo1","partition":2,"replicas":[3,4],"log_dirs":["any"]},
               {"topic":"foo2","partition":0,"replicas":[4,2],"log_dirs":["any"]},
               {"topic":"foo2","partition":1,"replicas":[2,1],"log_dirs":["any"]},
               {"topic":"foo2","partition":2,"replicas":[1,3],"log_dirs":["any"]}]
}

Proposed partition reassignment configuration
{"version":1,
 "partitions":[{"topic":"foo1","partition":0,"replicas":[6,5],"log_dirs":["any"]},
               {"topic":"foo1","partition":1,"replicas":[5,6],"log_dirs":["any"]},
               {"topic":"foo1","partition":2,"replicas":[6,5],"log_dirs":["any"]},
               {"topic":"foo2","partition":0,"replicas":[5,6],"log_dirs":["any"]},
               {"topic":"foo2","partition":1,"replicas":[6,5],"log_dirs":["any"]},
               {"topic":"foo2","partition":2,"replicas":[5,6],"log_dirs":["any"]}]
}
```

Công cụ sinh ra một phương án phân công ứng viên sẽ chuyển mọi partition của topic foo1, foo2 sang broker 5,6. Tuy nhiên lưu ý rằng tại thời điểm này, việc di chuyển partition chưa bắt đầu; công cụ chỉ cho bạn biết phân công hiện tại và phân công mới được đề xuất. Nên lưu lại phân công hiện tại phòng khi bạn muốn quay lui (rollback) về nó. Phân công mới nên được lưu vào một file json (ví dụ expand-cluster-reassignment.json) để làm đầu vào cho công cụ với tuỳ chọn --execute như sau:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file expand-cluster-reassignment.json --execute
Current partition replica assignment

{"version":1,
 "partitions":[{"topic":"foo1","partition":0,"replicas":[2,1],"log_dirs":["any"]},
               {"topic":"foo1","partition":1,"replicas":[1,3],"log_dirs":["any"]},
               {"topic":"foo1","partition":2,"replicas":[3,4],"log_dirs":["any"]},
               {"topic":"foo2","partition":0,"replicas":[4,2],"log_dirs":["any"]},
               {"topic":"foo2","partition":1,"replicas":[2,1],"log_dirs":["any"]},
               {"topic":"foo2","partition":2,"replicas":[1,3],"log_dirs":["any"]}]
}

Save this to use as the --reassignment-json-file option during rollback
Successfully started partition reassignments for foo1-0,foo1-1,foo1-2,foo2-0,foo2-1,foo2-2
```

Cuối cùng, có thể dùng tuỳ chọn --verify với công cụ để kiểm tra trạng thái phân công lại partition. Lưu ý rằng phải dùng cùng file expand-cluster-reassignment.json (đã dùng với tuỳ chọn --execute) cho tuỳ chọn --verify:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file expand-cluster-reassignment.json --verify
Status of partition reassignment:
Reassignment of partition [foo1,0] is completed
Reassignment of partition [foo1,1] is still in progress
Reassignment of partition [foo1,2] is still in progress
Reassignment of partition [foo2,0] is completed
Reassignment of partition [foo2,1] is completed
Reassignment of partition [foo2,2] is completed
```

### Phân công và di chuyển partition tuỳ chỉnh

Công cụ phân công lại partition cũng có thể dùng để chuyển có chọn lọc các replica của một partition sang một tập broker cụ thể. Khi dùng theo cách này, giả định rằng người dùng đã biết kế hoạch phân công lại và không cần công cụ sinh phương án ứng viên, thực chất là bỏ qua bước --generate và đi thẳng tới bước --execute.

Ví dụ, ví dụ sau chuyển partition 0 của topic foo1 sang broker 5,6 và partition 1 của topic foo2 sang broker 2,3:

Bước đầu tiên là tự soạn kế hoạch phân công lại tuỳ chỉnh trong một file json:

```bash
$ cat custom-reassignment.json
{"version":1,"partitions":[{"topic":"foo1","partition":0,"replicas":[5,6]},{"topic":"foo2","partition":1,"replicas":[2,3]}]}
```

Sau đó, dùng file json với tuỳ chọn --execute để bắt đầu quá trình phân công lại:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file custom-reassignment.json --execute
Current partition replica assignment

{"version":1,
 "partitions":[{"topic":"foo1","partition":0,"replicas":[1,2],"log_dirs":["any"]},
               {"topic":"foo2","partition":1,"replicas":[3,4],"log_dirs":["any"]}]
}

Save this to use as the --reassignment-json-file option during rollback
Successfully started partition reassignments for foo1-0,foo2-1
```

Có thể dùng tuỳ chọn --verify với công cụ để kiểm tra trạng thái phân công lại partition. Lưu ý rằng phải dùng cùng file custom-reassignment.json (đã dùng với tuỳ chọn --execute) cho tuỳ chọn --verify:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file custom-reassignment.json --verify
Status of partition reassignment:
Reassignment of partition [foo1,0] is completed
Reassignment of partition [foo2,1] is completed
```

## Ngừng sử dụng broker và thư mục log (Decommissioning brokers and log directories)

### Ngừng sử dụng broker

Bước đầu tiên để ngừng sử dụng broker là đánh dấu chúng là cordoned (cách ly) qua Admin API.

Ví dụ, để cordon broker 1:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config cordoned.log.dirs="*" --entity-type brokers --entity-name 1
Completed updating config for broker 1.
```

Sau đó phân công lại mọi partition từ broker đó sang các broker khác trong cluster.
Công cụ phân công lại partition hiện chưa có khả năng tự động sinh kế hoạch phân công lại cho việc ngừng sử dụng broker.
Vì vậy, quản trị viên phải tự lập một kế hoạch phân công lại để chuyển replica của mọi partition được host trên broker sắp ngừng sử dụng
sang các broker còn lại.

Khi việc phân công lại đã xong, tắt broker và huỷ đăng ký (unregister) nó để loại khỏi cluster.

Ví dụ, để huỷ đăng ký broker 1:

```bash
$ bin/kafka-cluster.sh unregister --bootstrap-server localhost:9092 --id 1
```

### Ngừng sử dụng thư mục log

Bước đầu tiên để ngừng sử dụng thư mục log là đánh dấu chúng là cordoned qua Admin API.

Ví dụ, để cordon /data/dir1 của broker 1:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config cordoned.log.dirs=/data/dir1 --entity-type brokers --entity-name 1
Completed updating config for broker 1.
```

Sau đó phân công lại mọi partition từ thư mục log sắp ngừng sử dụng sang các thư mục log hoặc broker khác trong cluster.
Công cụ phân công lại partition hiện chưa có khả năng tự động sinh kế hoạch phân công lại cho việc ngừng sử dụng một thư mục log.
Vì vậy, quản trị viên phải tự lập một kế hoạch phân công lại để chuyển replica của mọi partition được host trên thư mục log sắp ngừng sử dụng.

Khi việc phân công lại đã xong, tắt broker.

Sau đó bỏ cordon (uncordon) thư mục log. Vì broker host thư mục đó đang offline, hãy dùng --bootstrap-controller để làm việc này.

Ví dụ:

```bash
$ bin/kafka-configs.sh --bootstrap-controller localhost:9093 --alter --delete-config cordoned.log.dirs --entity-type brokers --entity-name 1
Completed updating config for broker 1.
```

Cập nhật cấu hình của broker và xoá thư mục log sắp ngừng sử dụng khỏi log.dir hoặc log.dirs.

Ví dụ, nếu cấu hình broker có:

```properties
log.dirs=/data/dir1,/data/dir2
```

Cập nhật thành:

```properties
log.dirs=/data/dir2
```

Cuối cùng khởi động lại broker.

## Tăng replication factor

Tăng replication factor của một partition hiện có rất dễ. Chỉ cần chỉ định thêm replica trong file json phân công lại tuỳ chỉnh và dùng nó với tuỳ chọn --execute để tăng replication factor của các partition chỉ định.

Ví dụ, ví dụ sau tăng replication factor của partition 0 thuộc topic foo từ 1 lên 3. Trước khi tăng replication factor, replica duy nhất của partition nằm trên broker 5. Trong quá trình tăng replication factor, ta sẽ thêm replica trên broker 6 và 7.

Bước đầu tiên là tự soạn kế hoạch phân công lại tuỳ chỉnh trong một file json:

```bash
$ cat increase-replication-factor.json
{"version":1,
 "partitions":[{"topic":"foo","partition":0,"replicas":[5,6,7]}]}
```

Sau đó, dùng file json với tuỳ chọn --execute để bắt đầu quá trình phân công lại:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file increase-replication-factor.json --execute
Current partition replica assignment

{"version":1,
 "partitions":[{"topic":"foo","partition":0,"replicas":[5],"log_dirs":["any"]}]}

Save this to use as the --reassignment-json-file option during rollback
Successfully started partition reassignment for foo-0
```

Có thể dùng tuỳ chọn --verify với công cụ để kiểm tra trạng thái phân công lại partition. Lưu ý rằng phải dùng cùng file increase-replication-factor.json (đã dùng với tuỳ chọn --execute) cho tuỳ chọn --verify:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --reassignment-json-file increase-replication-factor.json --verify
Status of partition reassignment:
Reassignment of partition [foo,0] is completed
```

Bạn cũng có thể kiểm tra việc tăng replication factor bằng công cụ kafka-topics.sh:

```bash
$ bin/kafka-topics.sh --bootstrap-server localhost:9092 --topic foo --describe
Topic:foo	PartitionCount:1	ReplicationFactor:3	Configs:
  Topic: foo	Partition: 0	Leader: 5	Replicas: 5,6,7	Isr: 5,6,7
```

## Giới hạn băng thông khi di chuyển dữ liệu

Kafka cho phép bạn áp đặt giới hạn tốc độ (throttle) lên traffic replication, đặt giới hạn trên cho băng thông dùng để di chuyển replica giữa các máy và giữa các đĩa. Điều này hữu ích khi cân bằng lại cluster, thêm hoặc bớt broker, hay thêm hoặc bớt đĩa, vì nó hạn chế ảnh hưởng của các thao tác nặng về dữ liệu này tới người dùng.

Có hai interface có thể dùng để áp dụng throttle. Cách đơn giản và an toàn nhất là áp dụng throttle khi gọi kafka-reassign-partitions.sh, nhưng kafka-configs.sh cũng có thể dùng để xem và thay đổi trực tiếp các giá trị throttle.

Ví dụ, nếu bạn thực hiện cân bằng lại với lệnh dưới đây, nó sẽ di chuyển partition với tốc độ không quá 50MB/giây giữa các broker, và không quá 100MB/giây giữa các đĩa trên một broker.

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --execute --reassignment-json-file bigger-cluster.json --throttle 50000000 --replica-alter-log-dirs-throttle 100000000
```

Khi chạy script này, bạn sẽ thấy throttle được áp dụng:

```text
The inter-broker throttle limit was set to 50000000 B/s
The replica-alter-dir throttle limit was set to 100000000 B/s
Successfully started partition reassignment for foo1-0
```

Nếu muốn thay đổi throttle trong lúc cân bằng lại, chẳng hạn tăng throughput giữa các broker để hoàn tất nhanh hơn, bạn có thể chạy lại lệnh execute với tuỳ chọn --additional, truyền cùng reassignment-json-file:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --additional --execute --reassignment-json-file bigger-cluster.json --throttle 700000000
The inter-broker throttle limit was set to 700000000 B/s
```

Khi việc cân bằng lại hoàn tất, quản trị viên có thể kiểm tra trạng thái bằng tuỳ chọn --verify. Nếu việc cân bằng lại đã hoàn tất, throttle sẽ được gỡ bỏ thông qua lệnh --verify. Quản trị viên cần gỡ throttle kịp thời sau khi cân bằng lại hoàn tất bằng cách chạy lệnh với tuỳ chọn --verify. Nếu không làm vậy, traffic replication thông thường có thể bị throttle.

Khi chạy tuỳ chọn --verify và việc phân công lại đã hoàn tất, script sẽ xác nhận throttle đã được gỡ bỏ:

```bash
$ bin/kafka-reassign-partitions.sh --bootstrap-server localhost:9092 --verify --reassignment-json-file bigger-cluster.json
Status of partition reassignment:
Reassignment of partition [my-topic,1] is completed
Reassignment of partition [my-topic,0] is completed

Clearing broker-level throttles on brokers 1,2,3
Clearing topic-level throttles on topic my-topic
```

Quản trị viên cũng có thể kiểm tra các cấu hình đã gán bằng kafka-configs.sh. Có hai nhóm cấu hình throttle dùng để quản lý quá trình throttle. Nhóm thứ nhất là chính giá trị throttle. Nhóm này được cấu hình ở cấp broker, bằng các thuộc tính động:

```properties
leader.replication.throttled.rate
follower.replication.throttled.rate
replica.alter.log.dirs.io.max.bytes.per.second
```

Tiếp theo là cặp cấu hình gồm các tập replica bị throttle được liệt kê:

```properties
leader.replication.throttled.replicas
follower.replication.throttled.replicas
```

Các cấu hình này được đặt theo từng topic.

Cả năm giá trị cấu hình đều được kafka-reassign-partitions.sh tự động gán (sẽ thảo luận bên dưới).

Để xem cấu hình giới hạn throttle:

```bash
$ bin/kafka-configs.sh --describe --bootstrap-server localhost:9092 --entity-type brokers
Configs for brokers '2' are leader.replication.throttled.rate=700000000,follower.replication.throttled.rate=700000000,replica.alter.log.dirs.io.max.bytes.per.second=1000000000
Configs for brokers '1' are leader.replication.throttled.rate=700000000,follower.replication.throttled.rate=700000000,replica.alter.log.dirs.io.max.bytes.per.second=1000000000
```

Kết quả cho thấy throttle được áp dụng cho cả phía leader lẫn phía follower của giao thức replication (mặc định cả hai phía được gán cùng giá trị throughput throttle), cũng như throttle cho đĩa.

Để xem danh sách replica bị throttle:

```bash
$ bin/kafka-configs.sh --describe --bootstrap-server localhost:9092 --entity-type topics
Configs for topic 'my-topic' are leader.replication.throttled.replicas=1:102,0:101,
    follower.replication.throttled.replicas=1:101,0:102
```

Ở đây ta thấy throttle phía leader được áp dụng cho partition 1 trên broker 102 và partition 0 trên broker 101. Tương tự, throttle phía follower được áp dụng cho partition 1 trên broker 101 và partition 0 trên broker 102.

Mặc định, kafka-reassign-partitions.sh sẽ áp dụng throttle phía leader cho mọi replica tồn tại trước khi cân bằng lại, vì bất kỳ replica nào trong số đó cũng có thể là leader. Nó sẽ áp dụng throttle phía follower cho mọi đích di chuyển. Vì vậy nếu có một partition với replica trên broker 101,102 đang được phân công lại sang 102,103, throttle phía leader của partition đó sẽ được áp dụng cho 101,102, còn throttle phía follower chỉ được áp dụng cho 103.

Nếu cần, bạn cũng có thể dùng switch --alter của kafka-configs.sh để thay đổi cấu hình throttle thủ công.

### Sử dụng replication có throttle một cách an toàn

Cần cẩn thận khi dùng replication có throttle. Cụ thể:

_(1) Gỡ bỏ throttle:_

Throttle nên được gỡ bỏ kịp thời sau khi việc phân công lại hoàn tất (bằng cách chạy `bin/kafka-reassign-partitions.sh --verify`).

_(2) Đảm bảo tiến triển:_

Nếu throttle được đặt quá thấp so với tốc độ ghi đến, replication có thể không tiến triển được. Điều này xảy ra khi:

```text
max(BytesInPerSec) > throttle
```

Trong đó BytesInPerSec là metric theo dõi throughput ghi của producer vào mỗi broker.

Quản trị viên có thể theo dõi replication có đang tiến triển trong lúc cân bằng lại hay không bằng metric:

```text
kafka.server:type=FetcherLagMetrics,name=ConsumerLag,clientId=([-.\w]+),topic=([-.\w]+),partition=([0-9]+)
```

Độ trễ (lag) phải liên tục giảm trong quá trình replication. Nếu metric không giảm, quản trị viên nên tăng throughput của throttle như mô tả ở trên.

## Đặt quota

Giá trị ghi đè và giá trị mặc định của quota có thể được cấu hình ở cấp (user, client-id), user hoặc client-id như mô tả tại đây. Mặc định, client nhận quota không giới hạn. Có thể đặt quota tuỳ chỉnh cho mỗi nhóm (user, client-id), user hoặc client-id.

Cấu hình quota tuỳ chỉnh cho (user=user1, client-id=clientA):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type users --entity-name user1 --entity-type clients --entity-name clientA
Updated config for entity: user-principal 'user1', client-id 'clientA'.
```

Cấu hình quota tuỳ chỉnh cho user=user1:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type users --entity-name user1
Updated config for entity: user-principal 'user1'.
```

Cấu hình quota tuỳ chỉnh cho client-id=clientA:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type clients --entity-name clientA
Updated config for entity: client-id 'clientA'.
```

Có thể đặt quota mặc định cho mỗi nhóm (user, client-id), user hoặc client-id bằng cách chỉ định tuỳ chọn _\--entity-default_ thay cho _\--entity-name_.

Cấu hình quota client-id mặc định cho user=user1:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type users --entity-name user1 --entity-type clients --entity-default
Updated config for entity: user-principal 'user1', default client-id.
```

Cấu hình quota mặc định cho user:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type users --entity-default
Updated config for entity: default user-principal.
```

Cấu hình quota mặc định cho client-id:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --alter --add-config 'producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200' --entity-type clients --entity-default
Updated config for entity: default client-id.
```

Cách mô tả quota cho một (user, client-id) cụ thể:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type users --entity-name user1 --entity-type clients --entity-name clientA
Configs for user-principal 'user1', client-id 'clientA' are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
```

Mô tả quota cho một user cụ thể:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type users --entity-name user1
Configs for user-principal 'user1' are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
```

Mô tả quota cho một client-id cụ thể:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type clients --entity-name clientA
Configs for client-id 'clientA' are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
```

Mô tả quota mặc định cho user:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type users --entity-default
Quota configs for the default user-principal are consumer_byte_rate=2048.0, request_percentage=200.0, producer_byte_rate=1024.0
```

Mô tả quota mặc định cho client-id:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type clients --entity-default
Quota configs for the default client-id are consumer_byte_rate=2048.0, request_percentage=200.0, producer_byte_rate=1024.0
```

Nếu không chỉ định tên entity, mọi entity thuộc loại chỉ định sẽ được mô tả. Ví dụ, mô tả mọi user:

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type users
Configs for user-principal 'user1' are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
Configs for default user-principal are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
```

Tương tự cho (user, client):

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 --describe --entity-type users --entity-type clients
Configs for user-principal 'user1', default client-id are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
Configs for user-principal 'user1', client-id 'clientA' are producer_byte_rate=1024,consumer_byte_rate=2048,request_percentage=200
```

---

Trang trước: [Phân tán](<../05 - Implementation/05-distribution.md>) · Trang tiếp theo: [Datacenter](02-datacenters.md)
