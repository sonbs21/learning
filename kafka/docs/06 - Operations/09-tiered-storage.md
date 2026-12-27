# Tiered Storage (Lưu trữ phân tầng)

> Tổng quan, cấu hình, ví dụ khởi động nhanh và các giới hạn của tính năng Tiered Storage trong Kafka.
>
> Nguồn: <https://kafka.apache.org/44/operations/tiered-storage/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan về Tiered Storage (Tiered Storage Overview)

Dữ liệu Kafka phần lớn được tiêu thụ theo kiểu streaming bằng tail read (đọc phần đuôi — đọc những dữ liệu mới nhất vừa được ghi). Tail read tận dụng page cache của hệ điều hành để phục vụ dữ liệu thay vì đọc từ đĩa. Dữ liệu cũ hơn thường được đọc từ đĩa cho mục đích backfill (nạp bù dữ liệu) hoặc khôi phục sau sự cố, và hiếm khi xảy ra.

Trong cách tiếp cận lưu trữ phân tầng, Kafka cluster được cấu hình với hai tầng lưu trữ: local (cục bộ) và remote (từ xa). Tầng local giống như Kafka hiện tại, dùng các đĩa cục bộ trên Kafka broker để lưu các log segment. Tầng remote mới dùng các hệ thống lưu trữ bên ngoài, như HDFS hoặc S3, để lưu các log segment đã hoàn tất. Vui lòng xem [KIP-405](https://cwiki.apache.org/confluence/x/KJDQBQ) để biết thêm thông tin.

## Cấu hình (Configuration)

### Cấu hình broker (Broker Configurations)

Mặc định, Kafka server không bật tính năng tiered storage. `remote.log.storage.system.enable` là thuộc tính điều khiển việc có bật chức năng tiered storage trên một broker hay không. Đặt nó thành "true" sẽ bật tính năng này.

`RemoteStorageManager` là một interface đảm nhận vòng đời của các log segment và index ở tầng remote. Kafka server không cung cấp sẵn hiện thực (implementation) nào của RemoteStorageManager. Người dùng phải cấu hình `remote.log.storage.manager.class.name` và `remote.log.storage.manager.class.path` để chỉ định hiện thực của RemoteStorageManager.

`RemoteLogMetadataManager` là một interface đảm nhận vòng đời của metadata về các log segment ở tầng remote, với ngữ nghĩa nhất quán mạnh (strongly consistent). Mặc định, Kafka cung cấp một hiện thực lưu trữ bằng một internal topic (topic nội bộ). Có thể thay hiện thực này bằng cách cấu hình `remote.log.metadata.manager.class.name` và `remote.log.metadata.manager.class.path`. Khi dùng hiện thực mặc định dựa trên internal topic của Kafka, `remote.log.metadata.manager.listener.name` là thuộc tính bắt buộc, dùng để chỉ định listener mà các client do hiện thực RemoteLogMetadataManager mặc định tạo ra sẽ sử dụng.

### Cấu hình topic (Topic Configurations)

Sau khi cấu hình đúng phía broker cho tính năng tiered storage, vẫn còn các cấu hình ở cấp topic cần được đặt. `remote.storage.enable` là công tắc quyết định một topic có muốn dùng tiered storage hay không. Mặc định nó được đặt là false. Sau khi bật thuộc tính `remote.storage.enable`, điều tiếp theo cần cân nhắc là log retention (thời gian/dung lượng lưu giữ log). Khi tiered storage được bật cho một topic, có 2 cấu hình log retention bổ sung cần đặt:

  * `local.retention.ms`
  * `retention.ms`
  * `local.retention.bytes`
  * `retention.bytes`

Các cấu hình có tiền tố `local` dùng để chỉ định thời gian/kích thước mà file log "cục bộ" có thể giữ trước khi được chuyển lên remote storage rồi bị xóa. Nếu không đặt, giá trị trong `retention.ms` và `retention.bytes` sẽ được dùng.

## Ví dụ khởi động nhanh (Quick Start Example)

Apache Kafka không cung cấp sẵn hiện thực RemoteStorageManager nào. Để xem trước tính năng tiered storage, có thể dùng [LocalTieredStorage](https://github.com/apache/kafka/blob/trunk/storage/src/testFixtures/java/org/apache/kafka/server/log/remote/storage/LocalTieredStorage.java) — được viết cho kiểm thử tích hợp (integration test) — hiện thực này sẽ tạo một thư mục tạm trong bộ lưu trữ cục bộ để giả lập remote storage.

Để dùng `LocalTieredStorage`, cần build thư viện test ở máy cục bộ:

```bash
# please checkout to the specific version tag you're using before building it
# ex: `git checkout 4.4.0`
$ ./gradlew clean :storage:testFixturesJar
```

Sau khi build thành công, sẽ có file `kafka-storage-x.x.x-test-fixtures.jar` trong `storage/build/libs`. Tiếp theo, đặt các cấu hình phía broker để bật tính năng tiered storage.

```properties
# Sample KRaft broker server.properties listening on PLAINTEXT://:9092
remote.log.storage.system.enable=true

# Setting the listener for the clients in RemoteLogMetadataManager to talk to the brokers.
remote.log.metadata.manager.listener.name=PLAINTEXT

# Please provide the implementation info for remoteStorageManager.
# This is the mandatory configuration for tiered storage.
# Here, we use the `LocalTieredStorage` built above.
remote.log.storage.manager.class.name=org.apache.kafka.server.log.remote.storage.LocalTieredStorage
remote.log.storage.manager.class.path=/PATH/TO/kafka-storage-4.4.0-test-fixtures.jar

# These 2 prefix are default values, but customizable
remote.log.storage.manager.impl.prefix=rsm.config.
remote.log.metadata.manager.impl.prefix=rlmm.config.

# Configure the directory used for `LocalTieredStorage`
# Note, please make sure the brokers need to have access to this directory
rsm.config.dir=/tmp/kafka-remote-storage

# For single broker cluster, set this to 1. Default is 3 for clusters with 3 or more brokers.
rlmm.config.remote.log.metadata.topic.replication.factor=1

# The minimum number of replicas that must acknowledge a write to remote log metadata topic.
# Default value is 2. For single broker cluster (replication factor = 1), set this to 1.
rlmm.config.remote.log.metadata.topic.min.isr=1

# Try to speed up the log retention check interval for testing
log.retention.check.interval.ms=1000
```

Làm theo hướng dẫn quick start để khởi động môi trường Kafka. Sau đó, tạo một topic có bật tiered storage với các cấu hình:

```bash
# remote.storage.enable=true -> enables tiered storage on the topic
# local.retention.ms=1000 -> The number of milliseconds to keep the local log segment before it gets deleted.
# Note that a local log segment is eligible for deletion only after it gets uploaded to remote.
# retention.ms=3600000 -> when segments exceed this time, the segments in remote storage will be deleted
# segment.bytes=1048576 -> for test only, to speed up the log segment rolling interval
# file.delete.delay.ms=10000 -> for test only, to speed up the local-log segment file delete delay

$ bin/kafka-topics.sh --create --topic tieredTopic --bootstrap-server localhost:9092 \
--config remote.storage.enable=true --config local.retention.ms=1000 --config retention.ms=3600000 \
--config segment.bytes=1048576 --config file.delete.delay.ms=1000
```

Thử gửi message vào topic `tieredTopic` để roll (chuyển sang segment mới) log segment:

```bash
$ bin/kafka-producer-perf-test.sh --bootstrap-server localhost:9092 --topic tieredTopic --num-records 1200 --record-size 1024 --throughput -1
```

Sau đó, khi active segment (segment đang được ghi) đã được roll, segment cũ sẽ được chuyển lên remote storage và bị xóa ở local. Có thể kiểm chứng điều này bằng cách kiểm tra thư mục remote log đã cấu hình ở trên. Ví dụ:

```bash
$ ls /tmp/kafka-remote-storage/kafka-tiered-storage/tieredTopic-0-jF8s79t9SrG_PNqlwv7bAA
00000000000000000000-knnxbs3FSRyKdPcSAOQC-w.index
00000000000000000000-knnxbs3FSRyKdPcSAOQC-w.snapshot
00000000000000000000-knnxbs3FSRyKdPcSAOQC-w.leader_epoch_checkpoint
00000000000000000000-knnxbs3FSRyKdPcSAOQC-w.timeindex
00000000000000000000-knnxbs3FSRyKdPcSAOQC-w.log
```

Cuối cùng, ta có thể thử consume một ít dữ liệu từ đầu và in ra số offset, để chắc chắn rằng nó sẽ fetch thành công offset 0 từ remote storage.

```bash
$ bin/kafka-console-consumer.sh --topic tieredTopic --from-beginning --max-messages 1 --bootstrap-server localhost:9092 --formatter-property print.offset=true
```

Ở chế độ KRaft, bạn có thể tắt tiered storage ở cấp topic để biến remote log thành log chỉ đọc (read-only), hoặc xóa hoàn toàn mọi remote log.

Nếu bạn muốn remote log trở thành chỉ đọc và không còn log cục bộ nào được sao chép lên remote storage nữa, bạn có thể đặt `remote.storage.enable=true,remote.log.copy.disable=true` cho topic.

Lưu ý: Bạn cũng cần đặt `local.retention.ms` và `local.retention.bytes` bằng đúng giá trị của `retention.ms` và `retention.bytes`, hoặc đặt thành "-2". Lý do là sau khi tắt việc sao chép remote log, các chính sách retention cục bộ sẽ không còn được áp dụng nữa, điều này có thể gây nhầm lẫn cho người dùng và khiến đĩa bị đầy ngoài dự kiến.

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 \
   --alter --entity-type topics --entity-name tieredTopic \
   --add-config 'remote.storage.enable=true,remote.log.copy.disable=true,local.retention.ms=-2,local.retention.bytes=-2'
```

Nếu bạn muốn tắt hoàn toàn tiered storage ở cấp topic và xóa mọi remote log, bạn có thể đặt `remote.storage.enable=false,remote.log.delete.on.disable=true` cho topic.

```bash
$ bin/kafka-configs.sh --bootstrap-server localhost:9092 \
   --alter --entity-type topics --entity-name tieredTopic \
   --add-config 'remote.storage.enable=false,remote.log.delete.on.disable=true'
```

Bạn cũng có thể bật lại tính năng tiered storage ở cấp topic. Xin lưu ý, nếu muốn tắt tiered storage ở cấp cluster, bạn phải xóa tường minh các topic đang bật tiered storage. Cố tắt tiered storage ở cấp cluster mà không xóa các topic đang dùng tiered storage sẽ gây ra exception khi khởi động.

```bash
$ bin/kafka-topics.sh --delete --topic tieredTopic --bootstrap-server localhost:9092
```

Sau khi các topic đã bị xóa, bạn có thể an toàn đặt `remote.log.storage.system.enable=false` trong cấu hình broker.

## Trì hoãn upload (Delay Upload)

Mặc định, các log segment không còn active sẽ được upload lên remote storage ngay khi chúng đủ điều kiện, giữ cho dữ liệu trên remote storage mới nhất có thể. Hệ quả là một số segment, trước khi hết hạn retention cục bộ, được lưu dư thừa ở cả tầng local lẫn tầng remote. Nếu bạn không cần remote storage lúc nào cũng giữ dữ liệu mới nhất, bạn có thể trì hoãn upload bằng `remote.copy.lag.ms` và `remote.copy.lag.bytes` để giảm sự dư thừa này và tiết kiệm dung lượng remote storage. Remote log manager dùng các tham số độ trễ (lag) theo thời gian và theo kích thước này để quyết định khi nào một segment đủ điều kiện upload; các thiết lập tương tự cũng có ở cấp broker dưới tên `log.remote.copy.lag.ms` và `log.remote.copy.lag.bytes`.

Ví dụ, giả sử một topic có retention tổng thể 7 ngày, retention cục bộ 3 ngày, và không giới hạn kích thước:

```properties
retention.ms=604800000
retention.bytes=-1
local.retention.ms=259200000
local.retention.bytes=-1
```

* Trì hoãn upload 1 ngày (để remote storage không giữ bản sao dư thừa của dữ liệu ngày mới nhất). Vì `local.retention.bytes` không giới hạn, giá trị mặc định `remote.copy.lag.bytes=-1` không bật việc kiểm tra theo kích thước:

```properties
# 1 day. Default is 0 (upload immediately).
remote.copy.lag.ms=86400000
```

* Trì hoãn upload cho đến khi có ít nhất 10 GiB dữ liệu cục bộ mới hơn nằm sau một segment. Đừng để `remote.copy.lag.ms` ở giá trị mặc định 0, nếu không các lần upload vẫn đủ điều kiện ngay lập tức; hãy đặt nó thành `-1` để việc kiểm tra theo thời gian đi theo `local.retention.ms` (3 ngày). Một segment trở nên đủ điều kiện khi thỏa mãn hoặc độ trễ theo kích thước, hoặc độ trễ theo thời gian:

```properties
# Follow local.retention.ms (3 days). Default is 0 (upload immediately).
remote.copy.lag.ms=-1
# 10 GiB. Default is -1 (follow local.retention.bytes).
remote.copy.lag.bytes=10737418240
```

Để xem thêm ví dụ và thông tin, vui lòng xem [KIP-1241](https://cwiki.apache.org/confluence/x/A4LMFw).

## Giới hạn (Limitations)

Dù Tiered Storage hoạt động tốt với phần lớn trường hợp sử dụng, vẫn cần lưu ý các giới hạn sau:

  * Không hỗ trợ compacted topic (topic dùng log compaction)
  * Phải tắt tiered storage trên tất cả các topic đang bật nó trước khi tắt tiered storage ở cấp broker
  * Các thao tác quản trị (admin) liên quan đến tính năng tiered storage chỉ được hỗ trợ trên client từ phiên bản 3.0 trở lên
  * Không hỗ trợ các log segment thiếu file producer snapshot. Điều này có thể xảy ra khi topic được tạo trước v2.8.0.

Để biết thêm thông tin, vui lòng xem [Kafka Tiered Storage GA Release Notes](https://cwiki.apache.org/confluence/x/9xDOEg).

---

Trang trước: [KRaft](08-kraft.md) · Trang tiếp theo: [Giao thức rebalance của consumer](10-consumer-rebalance-protocol.md)
