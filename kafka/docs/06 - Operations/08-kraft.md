# KRaft

> Cấu hình, nâng cấp, khởi tạo (provisioning) node và quản lý quorum trong chế độ KRaft của Kafka.
>
> Nguồn: <https://kafka.apache.org/44/operations/kraft/> (Apache Kafka 4.4, Apache License 2.0)

## Cấu hình (Configuration)

### Vai trò của tiến trình (Process Roles)

Ở chế độ KRaft, mỗi Kafka server có thể được cấu hình làm controller (bộ điều khiển — node quản lý metadata của cluster), làm broker, hoặc cả hai, thông qua thuộc tính `process.roles`. Thuộc tính này có thể nhận các giá trị sau:

  * Nếu `process.roles` được đặt là `broker`, server hoạt động như một broker.
  * Nếu `process.roles` được đặt là `controller`, server hoạt động như một controller.
  * Nếu `process.roles` được đặt là `broker,controller`, server vừa là broker vừa là controller.

Các Kafka server vừa là broker vừa là controller được gọi là server "kết hợp" (combined). Server kết hợp đơn giản hơn để vận hành cho các trường hợp nhỏ như môi trường phát triển. Nhược điểm chính là controller sẽ kém tách biệt hơn với phần còn lại của hệ thống. Ví dụ, ở chế độ kết hợp không thể khởi động lại lần lượt (roll) hay mở rộng (scale) các controller tách riêng khỏi broker. Chế độ kết hợp không được khuyến nghị cho các môi trường triển khai quan trọng.

### Controller

Ở chế độ KRaft, một số Kafka server cụ thể được chọn làm controller. Các server được chọn làm controller sẽ tham gia vào metadata quorum (nhóm bỏ phiếu đồng thuận về metadata). Mỗi controller hoặc là controller đang hoạt động (active), hoặc là bản dự phòng nóng (hot standby) cho controller đang hoạt động hiện tại.

Người quản trị Kafka thường chọn 3 hoặc 5 server cho vai trò này, tùy vào các yếu tố như chi phí và số lỗi đồng thời mà hệ thống cần chịu được mà không ảnh hưởng đến tính sẵn sàng (availability). Phải có đa số (majority) controller còn sống để duy trì tính sẵn sàng. Với 3 controller, cluster chịu được 1 controller hỏng; với 5 controller, cluster chịu được 2 controller hỏng.

Mọi server trong một Kafka cluster tìm ra controller đang hoạt động thông qua thuộc tính `controller.quorum.bootstrap.servers`. Tất cả controller nên được liệt kê trong thuộc tính này. Mỗi controller được xác định bằng thông tin `host` và `port` của nó. Ví dụ:

```properties
controller.quorum.bootstrap.servers=host1:port1,host2:port2,host3:port3
```

Nếu một Kafka cluster có 3 controller tên là controller1, controller2 và controller3, thì controller1 có thể có cấu hình như sau:

```properties
process.roles=controller
node.id=1
listeners=CONTROLLER://controller1.example.com:9093
controller.quorum.bootstrap.servers=controller1.example.com:9093,controller2.example.com:9093,controller3.example.com:9093
controller.listener.names=CONTROLLER
```

Mọi broker và controller đều phải đặt thuộc tính `controller.quorum.bootstrap.servers`.

## Nâng cấp (Upgrade)

Apache Kafka 4.1 bổ sung khả năng nâng cấp một cluster từ cấu hình controller tĩnh (static) sang cấu hình controller động (dynamic). Cấu hình controller động cho phép người dùng thêm controller vào và gỡ controller khỏi cluster. Xem mục Thay đổi thành viên controller để biết thêm chi tiết.

Việc nâng cấp tính năng này được thực hiện bằng cách nâng phiên bản tính năng (feature version) KRaft và cập nhật cấu hình của các node.

### Xem phiên bản KRaft (Describe KRaft Version)

Cluster controller động được thêm vào từ `kraft.version=1` hay `release-version 4.1`. Để xác định cluster đang dùng phiên bản tính năng kraft nào, bạn có thể chạy lệnh CLI sau:

```bash
$ bin/kafka-features.sh --bootstrap-controller localhost:9093 describe
...
Feature: kraft.version  SupportedMinVersion: 0  SupportedMaxVersion: 1  FinalizedVersionLevel: 0        Epoch: 7
Feature: metadata.version       SupportedMinVersion: 3.3-IV3    SupportedMaxVersion: 4.0-IV3    FinalizedVersionLevel: 4.0-IV3  Epoch: 7
```

Nếu `FinalizedVersionLevel` của `Feature: kraft.version` là `0`, cần nâng phiên bản lên ít nhất `1` để hỗ trợ cluster controller động.

### Nâng cấp phiên bản KRaft (Upgrade KRaft Version)

Có thể nâng phiên bản tính năng KRaft để hỗ trợ cluster controller động bằng lệnh CLI `kafka-feature`. Để nâng tất cả phiên bản tính năng lên bản mới nhất:

```bash
$ bin/kafka-features.sh --bootstrap-server localhost:9092 upgrade --release-version 4.1
```

Để chỉ nâng phiên bản tính năng KRaft:

```bash
$ bin/kafka-features.sh --bootstrap-server localhost:9092 upgrade --feature kraft.version=1
```

### Cập nhật cấu hình KRaft (Update KRaft Config)

KRaft phiên bản 1 đánh dấu lỗi thời (deprecated) thuộc tính `controller.quorum.voters` và bổ sung thuộc tính `controller.quorum.bootstrap.servers`. Sau khi kiểm tra rằng phiên bản KRaft đã được nâng thành công lên ít nhất là `1`, hãy xóa thuộc tính `controller.quorum.voters` và thêm `controller.quorum.bootstrap.servers` vào tất cả các node (controller và broker) trong cluster.

```properties
process.roles=...
node.id=...
controller.quorum.bootstrap.servers=controller1.example.com:9093,controller2.example.com:9093,controller3.example.com:9093
controller.listener.names=CONTROLLER
```

## Khởi tạo node (Provisioning Nodes)

Lệnh `bin/kafka-storage.sh random-uuid` có thể dùng để sinh cluster ID cho cluster mới của bạn. Cluster ID này phải được dùng khi định dạng (format) từng server trong cluster bằng lệnh `bin/kafka-storage.sh format`.

Điều này khác với cách Kafka hoạt động trước đây. Trước kia, Kafka tự động định dạng các thư mục lưu trữ trống và cũng tự động sinh cluster ID mới. Một lý do cho thay đổi này là việc tự động định dạng đôi khi có thể che giấu một tình trạng lỗi. Điều này đặc biệt quan trọng với metadata log (log metadata) do các server controller và broker duy trì. Nếu đa số controller có thể khởi động với thư mục log trống, một leader có thể được bầu ra trong khi thiếu dữ liệu đã commit.

### Khởi tạo một controller độc lập (Bootstrap a Standalone Controller)

Cách được khuyến nghị để tạo một cluster controller KRaft mới là khởi tạo (bootstrap) nó với một voter (thành viên bỏ phiếu) rồi thêm động các controller còn lại. Việc khởi tạo controller đầu tiên có thể thực hiện bằng lệnh CLI sau:

```bash
$ bin/kafka-storage.sh format --cluster-id <CLUSTER_ID> --standalone --config config/controller.properties
```

Lệnh này sẽ 1) tạo file meta.properties trong metadata.log.dir với một directory.id được sinh ngẫu nhiên, 2) tạo một snapshot tại 00000000000000000000-0000000000.checkpoint chứa các control record cần thiết (KRaftVersionRecord và VotersRecord) để node Kafka này trở thành voter duy nhất của quorum.

### Khởi tạo với nhiều controller (Bootstrap with Multiple Controllers)

Partition metadata của cluster KRaft cũng có thể được khởi tạo với nhiều hơn một voter. Việc này thực hiện bằng cờ --initial-controllers:

```bash
CLUSTER_ID="$(bin/kafka-storage.sh random-uuid)"
CONTROLLER_0_UUID="$(bin/kafka-storage.sh random-uuid)"
CONTROLLER_1_UUID="$(bin/kafka-storage.sh random-uuid)"
CONTROLLER_2_UUID="$(bin/kafka-storage.sh random-uuid)"

# In each controller execute
bin/kafka-storage.sh format --cluster-id ${CLUSTER_ID} \
                     --initial-controllers "0@controller-0:1234:${CONTROLLER_0_UUID},1@controller-1:1234:${CONTROLLER_1_UUID},2@controller-2:1234:${CONTROLLER_2_UUID}" \
                     --config config/controller.properties
```

Lệnh này tương tự phiên bản standalone, nhưng snapshot tại 00000000000000000000-0000000000.checkpoint sẽ chứa một VotersRecord gồm thông tin của tất cả controller được chỉ định trong --initial-controllers. Điều quan trọng là giá trị của cờ này phải giống nhau trên tất cả controller có cùng cluster id. Trong mô tả replica 0@controller-0:1234:3Db5QLSqSZieL3rJBUUegA, 0 là replica id, 3Db5QLSqSZieL3rJBUUegA là replica directory id, controller-0 là host của replica và 1234 là port của replica.

### Định dạng broker mới (Formatting New Brokers)

Khi khởi tạo các node broker mới muốn thêm vào một Kafka cluster đã có, hãy dùng lệnh `kafka-storage.sh format` không kèm cờ bổ sung nào.

```bash
$ bin/kafka-storage.sh format --cluster-id <CLUSTER_ID> --config config/server.properties
```

### Định dạng controller mới (Formatting New Controllers)

Khi khởi tạo các node controller mới muốn thêm vào một Kafka cluster đã có, hãy dùng lệnh `kafka-storage.sh format` với cờ --no-initial-controllers.

```bash
$ bin/kafka-storage.sh format --cluster-id <CLUSTER_ID> --config config/server.properties --no-initial-controllers
```

## Thay đổi thành viên controller (Controller membership changes)

### Quorum KRaft tĩnh và động (Static versus Dynamic KRaft Quorums)

Có hai cách chạy KRaft: dùng quorum controller động theo KIP-853, hoặc cách cũ là dùng quorum controller tĩnh.

Khi dùng quorum động, `controller.quorum.voters` không được đặt, thay vào đó đặt `controller.quorum.bootstrap.servers`. Khóa cấu hình này không cần chứa tất cả controller, nhưng nên chứa càng nhiều càng tốt để mọi server đều tìm được quorum. Nói cách khác, chức năng của nó khá giống cấu hình `bootstrap.servers` mà các Kafka client sử dụng.

Khi dùng quorum tĩnh, file cấu hình của từng broker và controller phải chỉ định ID, hostname và port của tất cả controller trong `controller.quorum.voters`.

Nếu không chắc mình đang dùng quorum tĩnh hay động, bạn có thể xác định bằng cách chạy lệnh kiểu như sau:

```bash
$ bin/kafka-features.sh --bootstrap-controller localhost:9093 describe
```

Nếu trường `kraft.version` ở mức 0 hoặc không có, bạn đang dùng quorum tĩnh. Nếu nó là 1 trở lên, bạn đang dùng quorum động. Ví dụ, đây là một ví dụ về quorum tĩnh:

```text
Feature: kraft.version  SupportedMinVersion: 0  SupportedMaxVersion: 1  FinalizedVersionLevel: 0 Epoch: 5
Feature: metadata.version       SupportedMinVersion: 3.3-IV3    SupportedMaxVersion: 3.9-IV0 FinalizedVersionLevel: 3.9-IV0  Epoch: 5
```

Đây là một ví dụ khác về quorum tĩnh:

```text
Feature: metadata.version       SupportedMinVersion: 3.3-IV3    SupportedMaxVersion: 3.8-IV0 FinalizedVersionLevel: 3.8-IV0  Epoch: 5
```

Đây là một ví dụ về quorum động:

```text
Feature: kraft.version  SupportedMinVersion: 0  SupportedMaxVersion: 1  FinalizedVersionLevel: 1 Epoch: 5
Feature: metadata.version       SupportedMinVersion: 3.3-IV3    SupportedMaxVersion: 3.9-IV0 FinalizedVersionLevel: 3.9-IV0  Epoch: 5
```

Tính tĩnh hay động của quorum được quyết định tại thời điểm định dạng. Cụ thể, quorum sẽ được định dạng là động nếu `controller.quorum.voters` **không** có mặt, và một trong các cờ --standalone, --initial-controllers hoặc --no-initial-controllers được đặt. Nếu bạn đã làm theo hướng dẫn ở phần trước của tài liệu này, bạn sẽ có một quorum động.

Lưu ý: Để chuyển từ tập voter tĩnh sang tập voter động, vui lòng tham khảo mục Nâng cấp.

### Thêm controller mới (Add New Controller)

Nếu một cluster controller động đã tồn tại, có thể mở rộng nó bằng cách trước tiên khởi tạo một controller mới bằng công cụ kafka-storage.sh rồi khởi động controller đó. Sau khi khởi động controller, có thể theo dõi việc sao chép (replication) sang controller mới bằng lệnh `bin/kafka-metadata-quorum.sh describe --replication`. Khi controller mới đã bắt kịp (caught up) controller đang hoạt động, có thể thêm nó vào cluster bằng lệnh `bin/kafka-metadata-quorum.sh add-controller`. Khi dùng endpoint của broker, hãy dùng cờ --bootstrap-server:

```bash
$ bin/kafka-metadata-quorum.sh --command-config config/controller.properties --bootstrap-server localhost:9092 add-controller
```

Khi dùng endpoint của controller, hãy dùng cờ --bootstrap-controller:

```bash
$ bin/kafka-metadata-quorum.sh --command-config config/controller.properties --bootstrap-controller localhost:9093 add-controller
```

Lưu ý rằng nếu có cấu hình nào cần truyền cho Admin Client, ví dụ cấu hình xác thực (authentication), hãy đưa chúng vào "controller.properties".

`--command-config` cần trỏ tới file cấu hình của controller sắp được thêm vào.

Hãy chắc chắn rằng thuộc tính `controller.quorum.bootstrap.servers` trong file `--command-config` được chỉ định chứa ít nhất một controller hiện đang nằm trong quorum.

### Gỡ controller (Remove Controller)

Nếu cluster controller động đã tồn tại, có thể thu nhỏ nó bằng lệnh `bin/kafka-metadata-quorum.sh remove-controller`. Hãy dùng lệnh remove-controller trước khi tắt controller để nó được gỡ khỏi quorum trước. Khi dùng endpoint của broker, hãy dùng cờ --bootstrap-server:

```bash
$ bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 remove-controller --controller-id <id> --controller-directory-id <directory-id>
```

Khi dùng endpoint của controller, hãy dùng cờ --bootstrap-controller:

```bash
$ bin/kafka-metadata-quorum.sh --bootstrap-controller localhost:9093 remove-controller --controller-id <id> --controller-directory-id <directory-id>
```

Để gỡ một voter KRaft rồi hủy đăng ký (unregister) controller đó khỏi cluster, hãy truyền cờ `--unregister`:

```bash
$ bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 remove-controller --controller-id <id> --controller-directory-id <directory-id> --unregister
```

### Hủy đăng ký controller (Unregister Controller)

Một controller đã bị gỡ khỏi tập voter có thể được hủy đăng ký khỏi metadata của cluster bằng lệnh `bin/kafka-cluster.sh unregister-controller`. Controller phải được gỡ khỏi tập voter trước (và nên được tắt đi) — một controller đang chạy sẽ tự đăng ký lại. Khi dùng endpoint của broker, hãy dùng cờ --bootstrap-server:

```bash
$ bin/kafka-cluster.sh unregister-controller --bootstrap-server localhost:9092 --id <id>
```

Khi dùng endpoint của controller, hãy dùng cờ --bootstrap-controller:

```bash
$ bin/kafka-cluster.sh unregister-controller --bootstrap-controller localhost:9093 --id <id>
```

## Gỡ lỗi (Debugging)

### Công cụ Metadata Quorum (Metadata Quorum Tool)

Công cụ kafka-metadata-quorum.sh có thể dùng để mô tả trạng thái lúc chạy (runtime) của partition metadata của cluster. Ví dụ, lệnh sau hiển thị bản tóm tắt về metadata quorum:

```bash
$ bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status
ClusterId:              fMCL8kv1SWm87L_Md-I2hg
LeaderId:               3002
LeaderEpoch:            2
HighWatermark:          10
MaxFollowerLag:         0
MaxFollowerLagTimeMs:   -1
CurrentVoters:          [{"id": 3000, "directoryId": "ILZ5MPTeRWakmJu99uBJCA", "endpoints": ["CONTROLLER://localhost:9093"]},
                         {"id": 3001, "directoryId": "b-DwmhtOheTqZzPoh52kfA", "endpoints": ["CONTROLLER://localhost:9094"]},
                         {"id": 3002, "directoryId": "g42deArWBTRM5A1yuVpMCg", "endpoints": ["CONTROLLER://localhost:9095"]}]
CurrentObservers:       [{"id": 0, "directoryId": "3Db5QLSqSZieL3rJBUUegA"},
                         {"id": 1, "directoryId": "UegA3Db5QLSqSZieL3rJBU"},
                         {"id": 2, "directoryId": "L3rJBUUegA3Db5QLSqSZie"}]
```

### Công cụ Dump Log (Dump Log Tool)

Công cụ kafka-dump-log.sh có thể dùng để gỡ lỗi các log segment và snapshot trong thư mục metadata của cluster. Công cụ sẽ quét các file được cung cấp và giải mã các metadata record. Ví dụ, lệnh này giải mã và in ra các record trong log segment đầu tiên:

```bash
$ bin/kafka-dump-log.sh --cluster-metadata-decoder --files metadata_log_dir/__cluster_metadata-0/00000000000000000000.log
```

Lệnh này giải mã và in ra các record trong một snapshot metadata của cluster:

```bash
$ bin/kafka-dump-log.sh --cluster-metadata-decoder --files metadata_log_dir/__cluster_metadata-0/00000000000000000100-0000000001.checkpoint
```

### Metadata Shell

Công cụ kafka-metadata-shell.sh có thể dùng để kiểm tra một cách tương tác trạng thái của partition metadata của cluster:

```bash
$ bin/kafka-metadata-shell.sh --snapshot metadata_log_dir/__cluster_metadata-0/00000000000000007228-0000000001.checkpoint
>> ls /
brokers  local  metadataQuorum  topicIds  topics
>> ls /topics
foo
>> cat /topics/foo/0/data
{
  "partitionId" : 0,
  "topicId" : "5zoAlv-xEh9xRANKXt1Lbg",
  "replicas" : [ 1 ],
  "isr" : [ 1 ],
  "removingReplicas" : null,
  "addingReplicas" : null,
  "leader" : 1,
  "leaderEpoch" : 0,
  "partitionEpoch" : 0
}
>> exit
```

Lưu ý: `00000000000000000000-0000000000.checkpoint` không chứa metadata của cluster. Hãy dùng một file snapshot hợp lệ khi kiểm tra metadata bằng công cụ `kafka-metadata-shell.sh`.

## Những điều cần cân nhắc khi triển khai (Deploying Considerations)

  * `process.roles` của Kafka server nên được đặt là `broker` hoặc `controller`, không đặt cả hai. Chế độ kết hợp có thể dùng trong môi trường phát triển, nhưng nên tránh trong các môi trường triển khai quan trọng.
  * Để có dư thừa (redundancy), một Kafka cluster nên dùng 3 controller trở lên, tùy vào các yếu tố như chi phí và số lỗi đồng thời mà hệ thống cần chịu được mà không ảnh hưởng đến tính sẵn sàng. Để cluster controller KRaft chịu được `N` lỗi đồng thời, cluster controller phải có `2N + 1` controller.
  * Các Kafka controller lưu toàn bộ metadata của cluster trong bộ nhớ và trên đĩa. Chúng tôi cho rằng với một Kafka cluster điển hình, 5GB bộ nhớ chính và 5GB dung lượng đĩa cho thư mục metadata log là đủ.

## Chuyển đổi từ ZooKeeper sang KRaft (ZooKeeper to KRaft Migration)

Để chuyển từ ZooKeeper sang KRaft, bạn cần dùng một bản phát hành cầu nối (bridge release). Bản phát hành cầu nối cuối cùng là Kafka 3.9. Xem [các bước chuyển đổi từ ZooKeeper sang KRaft](https://kafka.apache.org/39/operations/kraft/#zookeeper-to-kraft-migration) trong tài liệu 3.9.

---

Trang trước: [Giám sát](07-monitoring.md) · Trang tiếp theo: [Tiered Storage](09-tiered-storage.md)
