# Geo-Replication (Mirror dữ liệu giữa các cluster)

> Geo-replication và mirror dữ liệu giữa các Kafka cluster bằng MirrorMaker.
>
> Nguồn: <https://kafka.apache.org/44/operations/geo-replication-cross-cluster-data-mirroring/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan về Geo-Replication

Quản trị viên Kafka có thể định nghĩa các luồng dữ liệu vượt qua ranh giới của từng Kafka cluster, datacenter hoặc vùng địa lý. Những thiết lập event streaming như vậy thường cần thiết vì các yêu cầu về tổ chức, kỹ thuật hoặc pháp lý. Các kịch bản phổ biến gồm:

  * Geo-replication (replicate dữ liệu giữa các vùng địa lý)
  * Khôi phục sau thảm hoạ (disaster recovery)
  * Đưa dữ liệu từ các cluster biên (edge) về một cluster tổng hợp trung tâm
  * Cô lập vật lý giữa các cluster (như production và testing)
  * Di chuyển lên cloud hoặc triển khai hybrid cloud
  * Các yêu cầu pháp lý và tuân thủ



Quản trị viên có thể thiết lập các luồng dữ liệu giữa các cluster như vậy bằng MirrorMaker (phiên bản 2) của Kafka, một công cụ replicate dữ liệu giữa các môi trường Kafka khác nhau theo kiểu streaming. MirrorMaker được xây dựng trên framework Kafka Connect và hỗ trợ các tính năng như:

  * Replicate topic (dữ liệu cùng cấu hình)
  * Replicate consumer group, bao gồm cả offset, để di chuyển ứng dụng giữa các cluster
  * Replicate ACL
  * Giữ nguyên cách phân partition
  * Tự động phát hiện topic và partition mới
  * Cung cấp nhiều loại metrics, như độ trễ replication đầu-cuối giữa nhiều datacenter/cluster
  * Hoạt động chịu lỗi và có thể mở rộng theo chiều ngang



_Lưu ý: Geo-replication bằng MirrorMaker replicate dữ liệu giữa các Kafka cluster. Việc replicate giữa các cluster (inter-cluster) này khác với replication bên trong cluster (intra-cluster) của Kafka, vốn replicate dữ liệu trong cùng một Kafka cluster._

## Replication flow là gì

Với MirrorMaker, quản trị viên Kafka có thể replicate topic, cấu hình topic, consumer group cùng offset của chúng, và ACL từ một hoặc nhiều Kafka cluster nguồn sang một hoặc nhiều Kafka cluster đích, tức là giữa các môi trường cluster. Nói ngắn gọn, MirrorMaker dùng các Connector để tiêu thụ từ cluster nguồn và produce sang cluster đích.

Những luồng có hướng này, từ cluster nguồn tới cluster đích, được gọi là replication flow. Chúng được định nghĩa theo định dạng `{source_cluster}->{target_cluster}` trong file cấu hình MirrorMaker như mô tả ở phần sau. Quản trị viên có thể tạo các topology replication phức tạp dựa trên các flow này.

Dưới đây là một số mẫu ví dụ:

  * Triển khai sẵn sàng cao Active/Active: `A->B, B->A`
  * Triển khai sẵn sàng cao Active/Passive hoặc Active/Standby: `A->B`
  * Tổng hợp (ví dụ từ nhiều cluster về một): `A->K, B->K, C->K`
  * Toả ra (fan-out, ví dụ từ một tới nhiều cluster): `K->A, K->B, K->C`
  * Chuyển tiếp (forwarding): `A->B, B->C, C->D`



Mặc định, một flow replicate mọi topic và consumer group (trừ những cái bị loại trừ). Tuy nhiên, mỗi replication flow có thể được cấu hình độc lập. Ví dụ, bạn có thể quy định chỉ một số topic hoặc consumer group cụ thể được replicate từ cluster nguồn sang cluster đích.

Đây là ví dụ đầu tiên về cách cấu hình replicate dữ liệu từ cluster `primary` sang cluster `secondary` (một thiết lập active/passive):

```properties
# Basic settings
clusters = primary, secondary
primary.bootstrap.servers = broker3-primary:9092
secondary.bootstrap.servers = broker5-secondary:9092

# Define replication flows
primary->secondary.enabled = true
primary->secondary.topics = foobar-topic, quux-.*
```

## Cấu hình Geo-Replication

Các phần sau mô tả cách cấu hình và chạy một MirrorMaker cluster chuyên dụng. Nếu bạn muốn chạy MirrorMaker bên trong một Kafka Connect cluster có sẵn hoặc các thiết lập triển khai khác được hỗ trợ, vui lòng xem [KIP-382: MirrorMaker 2.0](https://cwiki.apache.org/confluence/x/ooOzBQ), và lưu ý rằng tên các thiết lập cấu hình có thể khác nhau giữa các chế độ triển khai.

Ngoài những gì được đề cập trong các phần sau, có thể tìm thêm ví dụ và thông tin về các thiết lập cấu hình tại:

  * [MirrorMakerConfig](https://github.com/apache/kafka/blob/trunk/connect/mirror/src/main/java/org/apache/kafka/connect/mirror/MirrorMakerConfig.java), [MirrorConnectorConfig](https://github.com/apache/kafka/blob/trunk/connect/mirror/src/main/java/org/apache/kafka/connect/mirror/MirrorConnectorConfig.java)
  * [DefaultTopicFilter](https://github.com/apache/kafka/blob/trunk/connect/mirror/src/main/java/org/apache/kafka/connect/mirror/DefaultTopicFilter.java) cho topic, [DefaultGroupFilter](https://github.com/apache/kafka/blob/trunk/connect/mirror/src/main/java/org/apache/kafka/connect/mirror/DefaultGroupFilter.java) cho consumer group
  * Ví dụ thiết lập cấu hình trong [connect-mirror-maker.properties](https://github.com/apache/kafka/blob/trunk/config/connect-mirror-maker.properties), [KIP-382: MirrorMaker 2.0](https://cwiki.apache.org/confluence/x/ooOzBQ)



### Cú pháp file cấu hình

File cấu hình MirrorMaker thường có tên `connect-mirror-maker.properties`. Bạn có thể cấu hình nhiều thành phần trong file này:

  * Thiết lập MirrorMaker: thiết lập toàn cục bao gồm định nghĩa cluster (alias), cùng các thiết lập tuỳ chỉnh cho từng replication flow
  * Thiết lập Kafka Connect và connector
  * Thiết lập Kafka producer, consumer và admin client



Ví dụ: Định nghĩa các thiết lập MirrorMaker (sẽ được giải thích chi tiết hơn ở phần sau).

```properties
# Global settings
clusters = us-west, us-east   # defines cluster aliases
us-west.bootstrap.servers = broker3-west:9092
us-east.bootstrap.servers = broker5-east:9092

topics = .*   # all topics to be replicated by default

# Specific replication flow settings (here: flow from us-west to us-east)
us-west->us-east.enabled = true
us-west->us.east.topics = foo.*, bar.*  # override the default above
```

MirrorMaker dựa trên framework Kafka Connect. Mọi thiết lập Kafka Connect, source connector và sink connector như mô tả trong chương tài liệu về Kafka Connect đều có thể dùng trực tiếp trong cấu hình MirrorMaker, không cần đổi tên hay thêm tiền tố cho thiết lập cấu hình.

Ví dụ: Định nghĩa các thiết lập Kafka Connect tuỳ chỉnh để MirrorMaker sử dụng.

```properties
# Setting Kafka Connect defaults for MirrorMaker
tasks.max = 5
```

Phần lớn các thiết lập Kafka Connect mặc định hoạt động tốt với MirrorMaker ngay từ đầu, ngoại trừ `tasks.max`. Để phân bổ đều khối lượng công việc trên nhiều process MirrorMaker, khuyến nghị đặt `tasks.max` ít nhất là `2` (tốt nhất là cao hơn), tuỳ vào tài nguyên phần cứng sẵn có và tổng số topic-partition cần replicate.

Bạn có thể tuỳ chỉnh thêm các thiết lập Kafka Connect của MirrorMaker _theo từng cluster nguồn hoặc đích_ (chính xác hơn, bạn có thể chỉ định các thiết lập cấu hình cấp worker của Kafka Connect "theo từng connector"). Dùng định dạng `{cluster}.{config_name}` trong file cấu hình MirrorMaker.

Ví dụ: Định nghĩa các thiết lập connector tuỳ chỉnh cho cluster `us-west`.

```properties
# us-west custom settings
us-west.offset.storage.topic = my-mirrormaker-offsets
```

Bên trong, MirrorMaker dùng Kafka producer, consumer và admin client. Thường cần các thiết lập tuỳ chỉnh cho các client này. Để ghi đè giá trị mặc định, dùng định dạng sau trong file cấu hình MirrorMaker:

  * `{source}.consumer.{consumer_config_name}`
  * `{target}.producer.{producer_config_name}`
  * `{source_or_target}.admin.{admin_config_name}`



Ví dụ: Định nghĩa các thiết lập tuỳ chỉnh cho producer, consumer, admin client.

```properties
# us-west cluster (from which to consume)
us-west.consumer.isolation.level = read_committed
us-west.admin.bootstrap.servers = broker57-primary:9092

# us-east cluster (to which to produce)
us-east.producer.compression.type = gzip
us-east.producer.buffer.memory = 32768
us-east.admin.bootstrap.servers = broker8-secondary:9092
```

### Exactly once

Ngữ nghĩa exactly-once được hỗ trợ cho các MirrorMaker cluster chuyên dụng từ phiên bản 3.5.0.

Với MirrorMaker cluster mới, đặt thuộc tính `exactly.once.source.support` thành enabled cho mọi Kafka cluster đích cần được ghi với ngữ nghĩa exactly-once. Ví dụ, để bật exactly-once cho việc ghi vào cluster `us-east`, có thể dùng cấu hình sau:

```properties
us-east.exactly.once.source.support = enabled
```

Với MirrorMaker cluster đang có, cần nâng cấp theo hai bước. Thay vì đặt ngay thuộc tính `exactly.once.source.support` thành enabled, trước tiên đặt nó thành `preparing` trên mọi node trong cluster. Khi xong, có thể đặt nó thành `enabled` trên mọi node trong cluster, ở lượt khởi động lại thứ hai.

Trong cả hai trường hợp, cũng cần bật giao tiếp nội bộ cluster giữa các node MirrorMaker, như mô tả trong [KIP-710](https://cwiki.apache.org/confluence/x/4g5RCg). Để làm vậy, thuộc tính `dedicated.mode.enable.internal.rest` phải được đặt là `true`. Ngoài ra, nhiều [thuộc tính cấu hình liên quan tới REST có sẵn cho Kafka Connect](https://kafka.apache.org/documentation/#connectconfigs) có thể được chỉ định trong cấu hình MirrorMaker. Ví dụ, để bật giao tiếp nội bộ trong MirrorMaker cluster với mỗi node lắng nghe trên port 8080 của máy local, nên thêm nội dung sau vào file cấu hình MirrorMaker:

```properties
dedicated.mode.enable.internal.rest = true
listeners = http://localhost:8080
```

**Lưu ý rằng, nếu bật giao tiếp nội bộ cluster trong môi trường production, rất nên bảo mật các REST server do mỗi node MirrorMaker khởi chạy. Xem [các thuộc tính cấu hình của Kafka Connect](https://kafka.apache.org/documentation/#connectconfigs) để biết cách làm.**

Cũng nên lọc bỏ các record từ transaction bị huỷ khỏi dữ liệu được replicate khi chạy MirrorMaker. Để làm vậy, hãy đảm bảo consumer dùng để đọc từ cluster nguồn được cấu hình `isolation.level` là `read_committed`. Nếu replicate dữ liệu từ cluster `us-west`, có thể làm điều này cho mọi replication flow đọc từ cluster đó bằng cách thêm nội dung sau vào file cấu hình MirrorMaker:

```properties
us-west.consumer.isolation.level = read_committed
```

Lưu ý cuối cùng: bên dưới, MirrorMaker dùng source connector của Kafka Connect để replicate dữ liệu. Để biết thêm về hỗ trợ exactly-once cho loại connector này, xem [trang tài liệu liên quan](https://kafka.apache.org/documentation/#connect_exactlyoncesource).

### Tạo và bật replication flow

Để định nghĩa một replication flow, trước tiên bạn phải định nghĩa các Kafka cluster nguồn và đích tương ứng trong file cấu hình MirrorMaker.

  * `clusters` (bắt buộc): danh sách "alias" của các Kafka cluster, phân tách bằng dấu phẩy
  * `{clusterAlias}.bootstrap.servers` (bắt buộc): thông tin kết nối của cluster cụ thể; danh sách các Kafka broker "bootstrap", phân tách bằng dấu phẩy


Ví dụ: Định nghĩa hai alias cluster `primary` và `secondary`, kèm thông tin kết nối của chúng.

```properties
clusters = primary, secondary
primary.bootstrap.servers = broker10-primary:9092,broker-11-primary:9092
secondary.bootstrap.servers = broker5-secondary:9092,broker6-secondary:9092
```

Tiếp theo, bạn phải bật tường minh từng replication flow bằng `{source}->{target}.enabled = true` khi cần. Nhớ rằng flow có hướng: nếu cần replicate hai chiều, bạn phải bật flow theo cả hai hướng.

```properties
# Enable replication from primary to secondary
primary->secondary.enabled = true
```

Mặc định, một replication flow sẽ replicate mọi topic và consumer group từ cluster nguồn sang cluster đích, trừ một vài topic và group đặc biệt, và tự động phát hiện mọi topic và group mới được tạo. Tên các topic được replicate trong cluster đích sẽ có tiền tố là tên cluster nguồn (xem phần bên dưới). Ví dụ, topic `foo` trong cluster nguồn `us-west` sẽ được replicate thành topic tên `us-west.foo` trong cluster đích `us-east`.

Các phần tiếp theo giải thích cách tuỳ chỉnh thiết lập cơ bản này theo nhu cầu của bạn.

### Cấu hình replication flow

Cấu hình của một replication flow là sự kết hợp giữa các thiết lập mặc định cấp cao nhất (ví dụ `topics`), và bên trên đó là các thiết lập riêng của flow nếu có (ví dụ `us-west->us-east.topics`). Để thay đổi giá trị mặc định cấp cao nhất, thêm thiết lập cấp cao nhất tương ứng vào file cấu hình MirrorMaker. Để chỉ ghi đè giá trị mặc định cho một replication flow cụ thể, dùng cú pháp `{source}->{target}.{config.name}`.

Các thiết lập quan trọng nhất là:

  * `topics`: danh sách topic hoặc một biểu thức chính quy xác định những topic nào trong cluster nguồn sẽ được replicate (mặc định: `topics = .*`)
  * `topics.exclude`: danh sách topic hoặc một biểu thức chính quy để loại trừ tiếp những topic đã khớp với thiết lập `topics` (mặc định: `topics.exclude = .*[\-\.]internal, .*\.replica, __.*`)
  * `groups`: danh sách topic hoặc biểu thức chính quy xác định những consumer group nào trong cluster nguồn sẽ được replicate (mặc định: `groups = .*`)
  * `groups.exclude`: danh sách topic hoặc một biểu thức chính quy để loại trừ tiếp những consumer group đã khớp với thiết lập `groups` (mặc định: `groups.exclude = console-consumer-.*, connect-.*, __.*`)
  * `{source}->{target}.enable`: đặt là `true` để bật replication flow (mặc định: `false`)


Ví dụ:

```properties
# Custom top-level defaults that apply to all replication flows
topics = .*
groups = consumer-group1, consumer-group2

# Don't forget to enable a flow!
us-west->us-east.enabled = true

# Custom settings for specific replication flows
us-west->us-east.topics = foo.*
us-west->us-east.groups = bar.*
us-west->us-east.emit.heartbeats = false
```

Còn có các thiết lập cấu hình bổ sung khác, trong hầu hết trường hợp có thể để giá trị mặc định. Xem [MirrorMaker Configs](https://kafka.apache.org/documentation/#mirrormakerconfigs).

### Bảo mật replication flow

MirrorMaker hỗ trợ các thiết lập bảo mật giống Kafka Connect, vì vậy vui lòng xem phần tài liệu tương ứng để biết thêm thông tin.

Ví dụ: Mã hoá giao tiếp giữa MirrorMaker và cluster `us-east`.

```properties
us-east.security.protocol=SSL
us-east.ssl.truststore.location=/path/to/truststore.jks
us-east.ssl.truststore.password=my-secret-password
us-east.ssl.keystore.location=/path/to/keystore.jks
us-east.ssl.keystore.password=my-secret-password
us-east.ssl.key.password=my-secret-password
```

### Đặt tên tuỳ chỉnh cho topic được replicate trong cluster đích

Các topic được replicate trong cluster đích — đôi khi gọi là topic _remote_ — được đổi tên theo một replication policy. MirrorMaker dùng policy này để đảm bảo các event (còn gọi là record, message) từ các cluster khác nhau không bị ghi vào cùng một topic-partition. Mặc định, theo [DefaultReplicationPolicy](https://github.com/apache/kafka/blob/trunk/connect/mirror-client/src/main/java/org/apache/kafka/connect/mirror/DefaultReplicationPolicy.java), tên các topic được replicate trong cluster đích có định dạng `{source}.{source_topic_name}`:

```text
us-west         us-east
=========       =================
                bar-topic
foo-topic  -->  us-west.foo-topic
```

Bạn có thể tuỳ chỉnh ký tự phân tách (mặc định: `.`) bằng thiết lập `replication.policy.separator`:

```properties
# Defining a custom separator
us-west->us-east.replication.policy.separator = _
```

Nếu cần kiểm soát nhiều hơn cách đặt tên các topic được replicate, bạn có thể hiện thực một `ReplicationPolicy` tuỳ chỉnh và ghi đè `replication.policy.class` (mặc định là `DefaultReplicationPolicy`) trong cấu hình MirrorMaker.

### Ngăn xung đột cấu hình

Các process MirrorMaker chia sẻ cấu hình thông qua Kafka cluster đích của chúng. Hành vi này có thể gây xung đột khi cấu hình khác nhau giữa các process MirrorMaker cùng làm việc với một cluster đích.

Ví dụ, hai process MirrorMaker sau sẽ bị tranh chấp (racy):

```properties
# Configuration of process 1
A->B.enabled = true
A->B.topics = foo

# Configuration of process 2
A->B.enabled = true
A->B.topics = bar
```

Trong trường hợp này, hai process sẽ chia sẻ cấu hình qua cluster `B`, gây ra xung đột. Tuỳ vào process nào trong hai được bầu làm "leader", kết quả sẽ là hoặc topic `foo` hoặc topic `bar` được replicate, nhưng không phải cả hai.

Vì vậy, điều quan trọng là giữ cấu hình MirrorMaker nhất quán giữa các replication flow tới cùng một cluster đích. Có thể đạt được điều này, chẳng hạn, bằng công cụ tự động hoá hoặc dùng một file cấu hình MirrorMaker duy nhất, dùng chung cho toàn bộ tổ chức.

### Thực hành tốt: Tiêu thụ từ xa, produce tại chỗ

Để giảm thiểu độ trễ ("producer lag"), nên đặt các process MirrorMaker càng gần cluster đích của chúng càng tốt, tức là các cluster mà nó produce dữ liệu vào. Lý do là Kafka producer thường gặp nhiều khó khăn hơn Kafka consumer với các kết nối mạng không ổn định hoặc có độ trễ cao.

```text
First DC          Second DC
==========        =========================
primary --------- MirrorMaker --> secondary
(remote)                           (local)
```

Để chạy một thiết lập "tiêu thụ từ xa, produce tại chỗ" như vậy, hãy chạy các process MirrorMaker gần, và tốt nhất là cùng vị trí với, các cluster đích, và đặt tường minh các cluster "local" này trong tham số dòng lệnh `--clusters` (danh sách alias cluster phân tách bằng dấu cách):

```bash
# Run in secondary's data center, reading from the remote `primary` cluster
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties --clusters secondary
```

`--clusters secondary` cho process MirrorMaker biết (các) cluster đã cho ở gần, và ngăn nó replicate dữ liệu hoặc gửi cấu hình tới các cluster ở những vị trí xa khác.

### Ví dụ: Triển khai sẵn sàng cao Active/Passive

Ví dụ sau cho thấy các thiết lập cơ bản để replicate topic từ môi trường Kafka primary sang secondary, nhưng không replicate ngược từ secondary về primary. Lưu ý rằng phần lớn các thiết lập production sẽ cần thêm cấu hình, như thiết lập bảo mật.

```properties
# Unidirectional flow (one-way) from primary to secondary cluster
primary.bootstrap.servers = broker1-primary:9092
secondary.bootstrap.servers = broker2-secondary:9092

primary->secondary.enabled = true
secondary->primary.enabled = false

primary->secondary.topics = foo.*  # only replicate some topics
```

### Ví dụ: Triển khai sẵn sàng cao Active/Active

Ví dụ sau cho thấy các thiết lập cơ bản để replicate topic giữa hai cluster theo cả hai chiều. Lưu ý rằng phần lớn các thiết lập production sẽ cần thêm cấu hình, như thiết lập bảo mật.

```properties
# Bidirectional flow (two-way) between us-west and us-east clusters
clusters = us-west, us-east
us-west.bootstrap.servers = broker1-west:9092,broker2-west:9092
Us-east.bootstrap.servers = broker3-east:9092,broker4-east:9092

us-west->us-east.enabled = true
us-east->us-west.enabled = true
```

_Lưu ý về việc ngăn "vòng lặp" replication (khi topic ban đầu được replicate từ A sang B, rồi topic đã replicate lại được replicate tiếp từ B về A, và cứ thế)_: Miễn là bạn định nghĩa các flow trên trong cùng một file cấu hình MirrorMaker, bạn không cần thêm tường minh thiết lập `topics.exclude` để ngăn vòng lặp replication giữa hai cluster.

### Ví dụ: Geo-Replication nhiều cluster

Hãy kết hợp mọi thông tin từ các phần trước vào một ví dụ lớn hơn. Giả sử có ba datacenter (west, east, north), mỗi datacenter có hai Kafka cluster (ví dụ `west-1`, `west-2`). Ví dụ trong phần này cho thấy cách cấu hình MirrorMaker (1) cho replication Active/Active bên trong mỗi datacenter, và (2) cho replication giữa các datacenter (Cross Data Center Replication — XDCR).

Trước tiên, định nghĩa các cluster nguồn và đích cùng các replication flow của chúng trong cấu hình:

```properties
# Basic settings
clusters: west-1, west-2, east-1, east-2, north-1, north-2
west-1.bootstrap.servers = ...
west-2.bootstrap.servers = ...
east-1.bootstrap.servers = ...
east-2.bootstrap.servers = ...
north-1.bootstrap.servers = ...
north-2.bootstrap.servers = ...

# Replication flows for Active/Active in West DC
west-1->west-2.enabled = true
west-2->west-1.enabled = true

# Replication flows for Active/Active in East DC
east-1->east-2.enabled = true
east-2->east-1.enabled = true

# Replication flows for Active/Active in North DC
north-1->north-2.enabled = true
north-2->north-1.enabled = true

# Replication flows for XDCR via west-1, east-1, north-1
west-1->east-1.enabled  = true
west-1->north-1.enabled = true
east-1->west-1.enabled  = true
east-1->north-1.enabled = true
north-1->west-1.enabled = true
north-1->east-1.enabled = true
```

Sau đó, ở mỗi datacenter, khởi chạy một hoặc nhiều MirrorMaker như sau:

```bash
# In West DC:
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties --clusters west-1 west-2

# In East DC:
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties --clusters east-1 east-2

# In North DC:
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties --clusters north-1 north-2
```

Với cấu hình này, record được produce vào bất kỳ cluster nào sẽ được replicate bên trong datacenter, cũng như sang các datacenter khác. Bằng cách cung cấp tham số `--clusters`, ta đảm bảo mỗi process MirrorMaker chỉ produce dữ liệu vào các cluster ở gần.

_Lưu ý:_ Về mặt kỹ thuật, tham số `--clusters` không bắt buộc ở đây. MirrorMaker vẫn hoạt động tốt khi không có nó. Tuy nhiên, throughput có thể bị ảnh hưởng bởi "producer lag" giữa các datacenter, và bạn có thể phải chịu chi phí truyền dữ liệu không cần thiết.

## Khởi động Geo-Replication

Bạn có thể chạy ít hay nhiều process MirrorMaker (hình dung như node, server) tuỳ nhu cầu. Vì MirrorMaker dựa trên Kafka Connect, các process MirrorMaker được cấu hình để replicate cùng các Kafka cluster sẽ chạy theo thiết lập phân tán: chúng sẽ tìm thấy nhau, chia sẻ cấu hình (xem phần bên dưới), cân bằng tải công việc, v.v. Ví dụ, nếu bạn muốn tăng throughput của các replication flow, một lựa chọn là chạy thêm các process MirrorMaker song song.

Để khởi động một process MirrorMaker, chạy lệnh:

```bash
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties
```

Sau khi khởi động, có thể mất vài phút trước khi một process MirrorMaker bắt đầu replicate dữ liệu lần đầu.

Tuỳ chọn, như đã mô tả trước đó, bạn có thể đặt tham số `--clusters` để đảm bảo process MirrorMaker chỉ produce dữ liệu vào các cluster ở gần.

```bash
# Note: The cluster alias us-west must be defined in the configuration file
$ bin/connect-mirror-maker.sh connect-mirror-maker.properties --clusters us-west
```

_Lưu ý khi kiểm thử việc replicate consumer group:_ Mặc định, MirrorMaker không replicate các consumer group được tạo bởi công cụ kafka-console-consumer.sh, công cụ bạn có thể dùng để kiểm thử thiết lập MirrorMaker trên dòng lệnh. Nếu bạn cũng muốn replicate các consumer group này, hãy đặt cấu hình `groups.exclude` tương ứng (mặc định: `groups.exclude = console-consumer-.*, connect-.*, __.*`). Nhớ cập nhật lại cấu hình sau khi kiểm thử xong.

## Dừng Geo-Replication

Bạn có thể dừng một process MirrorMaker đang chạy bằng cách gửi tín hiệu SIGTERM bằng lệnh:

```bash
$ kill <MirrorMaker pid>
```

## Áp dụng thay đổi cấu hình

Để thay đổi cấu hình có hiệu lực, (các) process MirrorMaker phải được khởi động lại.

## Giám sát Geo-Replication

Nên giám sát các process MirrorMaker để đảm bảo mọi replication flow đã định nghĩa đều đang chạy đúng. MirrorMaker được xây dựng trên framework Connect và kế thừa mọi metric của Connect, như `source-record-poll-rate`. Ngoài ra, MirrorMaker sinh ra các metric riêng trong nhóm metric `kafka.connect.mirror`. Các metric được gắn tag với các thuộc tính sau:

  * `source`: alias của cluster nguồn (ví dụ `primary`)
  * `target`: alias của cluster đích (ví dụ `secondary`)
  * `topic`: topic được replicate trên cluster đích
  * `partition`: partition đang được replicate



Metric được theo dõi cho mỗi topic được replicate. Cluster nguồn có thể được suy ra từ tên topic. Ví dụ, replicate `topic1` từ `primary->secondary` sẽ cho ra các metric như:

  * `target=secondary`
  * `topic=primary.topic1`
  * `partition=1`


Các metric sau được phát ra:

```text
# MBean: kafka.connect.mirror:type=MirrorSourceConnector,target=([-.w]+),topic=([-.w]+),partition=([0-9]+)
record-count            # number of records replicated source -> target
record-rate             # average number of records/sec in replicated records
record-age-ms           # age of records when they are replicated
record-age-ms-min
record-age-ms-max
record-age-ms-avg
replication-latency-ms  # time it takes records to propagate source->target
replication-latency-ms-min
replication-latency-ms-max
replication-latency-ms-avg
byte-rate               # average number of bytes/sec in replicated records
byte-count              # number of bytes replicated source -> target

# MBean: kafka.connect.mirror:type=MirrorCheckpointConnector,source=([-.w]+),target=([-.w]+),group=([-.w]+),topic=([-.w]+),partition=([0-9]+)

checkpoint-latency-ms   # time it takes to replicate consumer offsets
checkpoint-latency-ms-min
checkpoint-latency-ms-max
checkpoint-latency-ms-avg
```

Các metric này không phân biệt giữa timestamp lúc tạo (created-at) và timestamp lúc ghi vào log (log-append).

---

Trang trước: [Datacenter](02-datacenters.md) · Trang tiếp theo: [Đa người thuê](04-multi-tenancy.md)
