# Giám sát (Monitoring)

> Metrics và giám sát JMX cho broker, client và các thành phần của Kafka.
>
> Nguồn: <https://kafka.apache.org/44/operations/monitoring/> (Apache Kafka 4.4, Apache License 2.0)

> **Ghi chú của người dịch:** Các bảng metric giữ nguyên tên metric/thuộc tính và tên MBean; chỉ cột mô tả (và cột "giá trị bình thường") được dịch. Ba bảng Producer Sender, Consumer Fetch và Connect được chuyển từ các bảng sinh tự động [producer_metrics.html](https://kafka.apache.org/44/generated/producer_metrics.html), [consumer_metrics.html](https://kafka.apache.org/44/generated/consumer_metrics.html) và [connect_metrics.html](https://kafka.apache.org/44/generated/connect_metrics.html).

Kafka dùng Yammer Metrics để báo cáo metrics ở phía server. Các Java client dùng Kafka Metrics, một registry metrics tích hợp sẵn giúp giảm thiểu các dependency bắc cầu bị kéo vào ứng dụng client. Cả hai đều cung cấp metrics qua JMX, và có thể được cấu hình để báo cáo số liệu thống kê bằng các stats reporter có thể cắm (pluggable) để kết nối với hệ thống giám sát của bạn.

Mọi metric dạng tốc độ (rate) của Kafka đều có một metric đếm tích luỹ tương ứng với hậu tố `-total`. Ví dụ, `records-consumed-rate` có metric tương ứng tên `records-consumed-total`.

Cách dễ nhất để xem các metric có sẵn là khởi chạy jconsole và trỏ nó tới một Kafka client hoặc server đang chạy; cách này cho phép duyệt mọi metric qua JMX.

## Cân nhắc bảo mật khi giám sát từ xa bằng JMX

Apache Kafka mặc định tắt JMX từ xa. Bạn có thể bật giám sát từ xa bằng JMX bằng cách đặt biến môi trường `JMX_PORT` cho các process được khởi động bằng CLI, hoặc dùng các Java system property chuẩn để bật JMX từ xa bằng code. Bạn phải bật bảo mật khi bật JMX từ xa trong môi trường production, để đảm bảo người dùng không có quyền không thể giám sát hay điều khiển broker hoặc ứng dụng của bạn, cũng như nền tảng mà chúng đang chạy. Lưu ý rằng trong Kafka, xác thực cho JMX mặc định bị tắt, và các cấu hình bảo mật phải được ghi đè cho triển khai production bằng cách đặt biến môi trường `KAFKA_JMX_OPTS` cho các process được khởi động bằng CLI, hoặc đặt các Java system property phù hợp. Xem [Monitoring and Management Using JMX Technology](https://docs.oracle.com/javase/8/docs/technotes/guides/management/agent.html) để biết chi tiết về bảo mật JMX.

Chúng tôi vẽ biểu đồ và đặt cảnh báo dựa trên các metric sau:

| Mô tả | Mbean name | Giá trị bình thường |
|---|---|---|
| Tốc độ message đi vào | kafka.server:type=BrokerTopicMetrics,name=MessagesInPerSec,topic=([-.\w]+) | Tốc độ message đi vào theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ byte đi vào từ client | kafka.server:type=BrokerTopicMetrics,name=BytesInPerSec,topic=([-.\w]+) | Tốc độ byte đi vào (từ client) theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ byte đi vào từ các broker khác | kafka.server:type=BrokerTopicMetrics,name=ReplicationBytesInPerSec | Tốc độ byte đi vào (từ các broker khác) trên mọi topic. |
| Tốc độ request từ controller tới broker | kafka.controller:type=ControllerChannelManager,name=RequestRateAndQueueTimeMs,brokerId=([0-9]+) | Tốc độ (số request mỗi giây) mà ControllerChannelManager lấy request từ hàng đợi của broker đã cho. Và thời gian một request nằm trong hàng đợi này trước khi được lấy ra. |
| Kích thước hàng đợi event của controller | kafka.controller:type=ControllerEventManager,name=EventQueueSize | Kích thước hàng đợi của ControllerEventManager. |
| Thời gian trong hàng đợi event của controller | kafka.controller:type=ControllerEventManager,name=EventQueueTimeMs | Thời gian mà mọi event (trừ event Idle) chờ trong hàng đợi của ControllerEventManager trước khi được xử lý |
| Tốc độ request | kafka.network:type=RequestMetrics,name=RequestsPerSec,request={Produce\|FetchConsumer\|FetchFollower},version=([0-9]+) |  |
| Tốc độ lỗi | kafka.network:type=RequestMetrics,name=ErrorsPerSec,request=([-.\w]+),error=([-.\w]+) | Số lỗi trong response, đếm theo từng loại request và từng mã lỗi. Nếu một response chứa nhiều lỗi, tất cả đều được đếm. error=NONE cho biết response thành công. |
| Tốc độ produce request | kafka.server:type=BrokerTopicMetrics,name=TotalProduceRequestsPerSec,topic=([-.\w]+) | Tốc độ produce request theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ fetch request | kafka.server:type=BrokerTopicMetrics,name=TotalFetchRequestsPerSec,topic=([-.\w]+) | Tốc độ fetch request (từ client hoặc follower) theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ produce request thất bại | kafka.server:type=BrokerTopicMetrics,name=FailedProduceRequestsPerSec,topic=([-.\w]+) | Tốc độ produce request thất bại theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ fetch request thất bại | kafka.server:type=BrokerTopicMetrics,name=FailedFetchRequestsPerSec,topic=([-.\w]+) | Tốc độ fetch request thất bại (từ client hoặc follower) theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Kích thước request tính bằng byte | kafka.network:type=RequestMetrics,name=RequestBytes,request=([-.\w]+) | Kích thước request cho mỗi loại request. |
| Kích thước bộ nhớ tạm tính bằng byte | kafka.network:type=RequestMetrics,name=TemporaryMemoryBytes,request={Produce\|Fetch} | Bộ nhớ tạm dùng cho việc chuyển đổi định dạng message và giải nén. |
| Thời gian chuyển đổi message | kafka.network:type=RequestMetrics,name=MessageConversionsTimeMs,request={Produce\|Fetch} | Thời gian, tính bằng mili giây, dành cho việc chuyển đổi định dạng message. |
| Tốc độ chuyển đổi message | kafka.server:type=BrokerTopicMetrics,name={Produce\|Fetch}MessageConversionsPerSec,topic=([-.\w]+) | Tốc độ chuyển đổi định dạng message, cho request Produce hoặc Fetch, theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Kích thước hàng đợi request | kafka.network:type=RequestChannel,name=RequestQueueSize | Kích thước của hàng đợi request. |
| Tốc độ byte đi ra tới client | kafka.server:type=BrokerTopicMetrics,name=BytesOutPerSec,topic=([-.\w]+) | Tốc độ byte đi ra (tới client) theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ byte đi ra tới các broker khác | kafka.server:type=BrokerTopicMetrics,name=ReplicationBytesOutPerSec | Tốc độ byte đi ra (tới các broker khác) trên mọi topic |
| Tốc độ byte bị từ chối | kafka.server:type=BrokerTopicMetrics,name=BytesRejectedPerSec,topic=([-.\w]+) | Tốc độ byte bị từ chối theo từng topic, do kích thước record batch lớn hơn cấu hình max.message.bytes. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic. |
| Tốc độ kiểm tra message thất bại do không chỉ định key cho topic compacted | kafka.server:type=BrokerTopicMetrics,name=NoKeyCompactedTopicRecordsPerSec | 0 |
| Tốc độ kiểm tra message thất bại do magic number không hợp lệ | kafka.server:type=BrokerTopicMetrics,name=InvalidMagicNumberRecordsPerSec | 0 |
| Tốc độ kiểm tra message thất bại do crc checksum không đúng | kafka.server:type=BrokerTopicMetrics,name=InvalidMessageCrcRecordsPerSec | 0 |
| Tốc độ kiểm tra message thất bại do offset hoặc sequence number không liên tục trong batch | kafka.server:type=BrokerTopicMetrics,name=InvalidOffsetOrSequenceRecordsPerSec | 0 |
| Tốc độ và thời gian flush log | kafka.log:type=LogFlushStats,name=LogFlushRateAndTimeMs |  |
| \# số thư mục log offline | kafka.log:type=LogManager,name=OfflineLogDirectoryCount | 0 |
| Tốc độ bầu leader | kafka.controller:type=ControllerStats,name=LeaderElectionRateAndTimeMs | khác 0 khi có broker bị lỗi |
| Tốc độ bầu leader không sạch (unclean) | kafka.controller:type=ControllerStats,name=UncleanLeaderElectionsPerSec | 0 |
| Tốc độ bầu từ Eligible leader replica | kafka.controller:type=ControllerStats,name=ElectionFromEligibleLeaderReplicasPerSec | 0 |
| Controller có đang hoạt động trên broker hay không | kafka.controller:type=KafkaController,name=ActiveControllerCount | chỉ một broker trong cluster nên có giá trị 1 |
| Số lần xoá topic đang chờ | kafka.controller:type=KafkaController,name=TopicsToDeleteCount |  |
| Số lần xoá replica đang chờ | kafka.controller:type=KafkaController,name=ReplicasToDeleteCount |  |
| Số lần xoá topic đang chờ nhưng không đủ điều kiện | kafka.controller:type=KafkaController,name=TopicsIneligibleToDeleteCount |  |
| Số lần xoá replica đang chờ nhưng không đủ điều kiện | kafka.controller:type=KafkaController,name=ReplicasIneligibleToDeleteCount |  |
| \# số partition thiếu replica (under replicated) (\|ISR\| < \|all replicas\|) | kafka.server:type=ReplicaManager,name=UnderReplicatedPartitions | 0 |
| \# số partition dưới minIsr (\|ISR\| < min.insync.replicas) | kafka.server:type=ReplicaManager,name=UnderMinIsrPartitionCount | 0 |
| \# số partition đúng bằng minIsr (\|ISR\| = min.insync.replicas) | kafka.server:type=ReplicaManager,name=AtMinIsrPartitionCount | 0 |
| Số producer Id | kafka.server:type=ReplicaManager,name=ProducerIdCount | Tổng số producer id được tạo bởi các producer transactional và idempotent trong mỗi replica trên broker |
| Số partition | kafka.server:type=ReplicaManager,name=PartitionCount | phần lớn đều nhau giữa các broker |
| Số replica offline | kafka.server:type=ReplicaManager,name=OfflineReplicaCount | 0 |
| Số replica leader | kafka.server:type=ReplicaManager,name=LeaderCount | phần lớn đều nhau giữa các broker |
| Tốc độ thu hẹp ISR | kafka.server:type=ReplicaManager,name=IsrShrinksPerSec | Nếu một broker bị down, ISR của một số partition sẽ bị thu hẹp. Khi broker đó hoạt động lại, ISR sẽ được mở rộng khi các replica đã bắt kịp hoàn toàn. Ngoài trường hợp đó, giá trị mong đợi của cả tốc độ thu hẹp lẫn tốc độ mở rộng ISR đều là 0. |
| Tốc độ mở rộng ISR | kafka.server:type=ReplicaManager,name=IsrExpandsPerSec | Xem ở trên |
| Tốc độ cập nhật ISR thất bại | kafka.server:type=ReplicaManager,name=FailedIsrUpdatesPerSec | 0 |
| Độ trễ tối đa tính theo message giữa follower và leader replica | kafka.server:type=ReplicaFetcherManager,name=MaxLag,clientId=Replica | độ trễ nên tỷ lệ với kích thước batch tối đa của một produce request. |
| Độ trễ tính theo message của mỗi follower replica | kafka.server:type=FetcherLagMetrics,name=ConsumerLag,clientId=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | độ trễ nên tỷ lệ với kích thước batch tối đa của một produce request. |
| Số request đang chờ trong producer purgatory | kafka.server:type=DelayedOperationPurgatory,name=PurgatorySize,delayedOperation=Produce | khác 0 nếu dùng ack=-1 |
| Số request đang chờ trong fetch purgatory | kafka.server:type=DelayedOperationPurgatory,name=PurgatorySize,delayedOperation=Fetch | kích thước phụ thuộc vào fetch.wait.max.ms ở consumer |
| Tổng thời gian request | kafka.network:type=RequestMetrics,name=TotalTimeMs,request={Produce\|FetchConsumer\|FetchFollower} | chia thành thời gian queue, local, remote và gửi response |
| Thời gian request chờ trong hàng đợi request | kafka.network:type=RequestMetrics,name=RequestQueueTimeMs,request={Produce\|FetchConsumer\|FetchFollower} |  |
| Thời gian request được xử lý tại leader | kafka.network:type=RequestMetrics,name=LocalTimeMs,request={Produce\|FetchConsumer\|FetchFollower} |  |
| Thời gian request chờ follower | kafka.network:type=RequestMetrics,name=RemoteTimeMs,request={Produce\|FetchConsumer\|FetchFollower} | khác 0 với produce request khi ack=-1 |
| Thời gian request chờ trong hàng đợi response | kafka.network:type=RequestMetrics,name=ResponseQueueTimeMs,request={Produce\|FetchConsumer\|FetchFollower} |  |
| Thời gian gửi response | kafka.network:type=RequestMetrics,name=ResponseSendTimeMs,request={Produce\|FetchConsumer\|FetchFollower} |  |
| Số message mà consumer bị tụt lại so với producer. Được consumer công bố, không phải broker. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id={client-id} Attribute: records-lag-max |  |
| Tỷ lệ thời gian trung bình các network processor nhàn rỗi | kafka.network:type=SocketServer,name=NetworkProcessorAvgIdlePercent | trong khoảng 0 đến 1, lý tưởng là > 0.3 |
| Số kết nối bị ngắt trên một processor do client không xác thực lại, rồi tiếp tục dùng kết nối quá thời hạn của nó cho việc khác ngoài xác thực lại | kafka.server:type=socket-server-metrics,listener=[SASL_PLAINTEXT\|SASL_SSL],networkProcessor= ,name=expired-connections-killed-count | lý tưởng là 0 khi bật xác thực lại, nghĩa là không còn client cũ (trước 2.2.0) nào kết nối tới tổ hợp (listener, processor) này |
| Tổng số kết nối bị ngắt trên mọi processor, do client không xác thực lại rồi tiếp tục dùng kết nối quá thời hạn của nó cho việc khác ngoài xác thực lại | kafka.network:type=SocketServer,name=ExpiredConnectionsKilledCount | lý tưởng là 0 khi bật xác thực lại, nghĩa là không còn client cũ (trước 2.2.0) nào kết nối tới broker này |
| Tỷ lệ thời gian trung bình các thread xử lý request nhàn rỗi | kafka.server:type=KafkaRequestHandlerPool,name=RequestHandlerAvgIdlePercent | trong khoảng 0 đến 1, lý tưởng là > 0.3 |
| Metrics quota băng thông theo (user, client-id), user hoặc client-id | kafka.server:type={Produce\|Fetch},user=([-.\w]+),client-id=([-.\w]+) | Hai thuộc tính. throttle-time cho biết thời gian (ms) client bị throttle. Lý tưởng = 0. byte-rate cho biết tốc độ produce/tiêu thụ dữ liệu của client tính bằng byte/giây. Với quota (user, client-id), cả user và client-id đều được chỉ định. Nếu quota theo client-id được áp dụng cho client, user không được chỉ định. Nếu quota theo user được áp dụng, client-id không được chỉ định. |
| Metrics quota request theo (user, client-id), user hoặc client-id | kafka.server:type=Request,user=([-.\w]+),client-id=([-.\w]+) | Hai thuộc tính. throttle-time cho biết thời gian (ms) client bị throttle. Lý tưởng = 0. request-time cho biết phần trăm thời gian dành cho các thread network và I/O của broker để xử lý request từ nhóm client. Với quota (user, client-id), cả user và client-id đều được chỉ định. Nếu quota theo client-id được áp dụng cho client, user không được chỉ định. Nếu quota theo user được áp dụng, client-id không được chỉ định. |
| Request được miễn throttle | kafka.server:type=Request | exempt-throttle-time cho biết phần trăm thời gian dành cho các thread network và I/O của broker để xử lý các request được miễn throttle. |
| Thời gian tối đa để nạp metadata của group | kafka.server:type=group-coordinator-metrics,name=partition-load-time-max | thời gian tối đa, tính bằng mili giây, để nạp offset và metadata của group từ các partition consumer offset được nạp trong 30 giây gần nhất (bao gồm thời gian chờ task nạp được lên lịch) |
| Thời gian trung bình để nạp metadata của group | kafka.server:type=group-coordinator-metrics,name=partition-load-time-avg | thời gian trung bình, tính bằng mili giây, để nạp offset và metadata của group từ các partition consumer offset được nạp trong 30 giây gần nhất (bao gồm thời gian chờ task nạp được lên lịch) |
| Thời gian tối đa để nạp metadata của transaction | kafka.server:type=transaction-coordinator-metrics,name=partition-load-time-max | thời gian tối đa, tính bằng mili giây, để nạp metadata của transaction từ các partition consumer offset được nạp trong 30 giây gần nhất (bao gồm thời gian chờ task nạp được lên lịch) |
| Thời gian trung bình để nạp metadata của transaction | kafka.server:type=transaction-coordinator-metrics,name=partition-load-time-avg | thời gian trung bình, tính bằng mili giây, để nạp metadata của transaction từ các partition consumer offset được nạp trong 30 giây gần nhất (bao gồm thời gian chờ task nạp được lên lịch) |
| Tốc độ lỗi xác minh transaction | kafka.server:type=AddPartitionsToTxnManager,name=VerificationFailureRate | Tốc độ các lần xác minh trả về thất bại, từ response của API AddPartitionsToTxn hoặc do lỗi trong AddPartitionsToTxnManager. Ở trạng thái ổn định là 0, nhưng lỗi tạm thời là bình thường trong lúc roll và phân công lại partition trạng thái transaction. |
| Thời gian xác minh một request transaction | kafka.server:type=AddPartitionsToTxnManager,name=VerificationTimeMs | Thời gian xếp hàng khi có thể có một request trước đó đang xử lý, cộng thời gian một vòng tới transaction coordinator để xác minh (hoặc không xác minh) |
| Số partition đang được phân công lại | kafka.server:type=ReplicaManager,name=ReassigningPartitions | Số partition leader đang được phân công lại trên một broker. |
| Tốc độ byte đi ra của traffic phân công lại | kafka.server:type=BrokerTopicMetrics,name=ReassignmentBytesOutPerSec | 0; khác 0 khi đang có phân công lại partition. |
| Tốc độ byte đi vào của traffic phân công lại | kafka.server:type=BrokerTopicMetrics,name=ReassignmentBytesInPerSec | 0; khác 0 khi đang có phân công lại partition. |
| Kích thước của partition trên đĩa (tính bằng byte) | kafka.log:type=Log,name=Size,topic=([-.\w]+),partition=([0-9]+) | Kích thước của một partition trên đĩa, đo bằng byte. |
| Kích thước partition tính theo phần trăm giới hạn retention bytes | kafka.log:type=Log,name=RetentionSizeInPercent,topic=([-.\w]+),partition=([0-9]+) | Kích thước partition tính theo phần trăm của giới hạn retention.bytes đã cấu hình. Trả về 0 với các topic bật tiered storage (khi đó metric do RemoteLogManager báo cáo) hoặc khi retention bytes không giới hạn. Có thể vượt quá 100% nếu việc dọn dẹp theo retention bị trễ. |
| Số log segment trong một partition | kafka.log:type=Log,name=NumLogSegments,topic=([-.\w]+),partition=([0-9]+) | Số log segment trong một partition. |
| Offset đầu tiên trong một partition | kafka.log:type=Log,name=LogStartOffset,topic=([-.\w]+),partition=([0-9]+) | Offset đầu tiên trong một partition. |
| Offset cuối cùng trong một partition | kafka.log:type=Log,name=LogEndOffset,topic=([-.\w]+),partition=([0-9]+) | Offset cuối cùng trong một partition. |
| Số log còn lại cần phục hồi | kafka.log:type=LogManager,name=remainingLogsToRecover | Số log còn lại cần phục hồi của mỗi log.dir. Metric này cho cái nhìn tổng quan về tiến độ phục hồi của một thư mục log. |
| Số segment còn lại cần phục hồi của thread phục hồi hiện tại | kafka.log:type=LogManager,name=remainingSegmentsToRecover | Số segment còn lại được giao cho thread phục hồi đang hoạt động. |
| Trạng thái offline của thư mục log | kafka.log:type=LogManager,name=LogDirectoryOffline | Cho biết một thư mục log đang offline (1) hay online (0). |

## Giám sát Group Coordinator

Tập metric sau có sẵn để giám sát group coordinator:

| Metric | Mbean name | Mô tả |
|---|---|---|
| Số partition theo từng trạng thái | kafka.server:type=group-coordinator-metrics,name=num-partitions,state={loading\|active\|failed} | Số partition `__consumer_offsets` được broker host, chia theo trạng thái |
| Thời gian nạp tối đa của partition | kafka.server:type=group-coordinator-metrics,name=partition-load-time-max | Thời gian nạp tối đa cần thiết để đọc trạng thái từ các partition `__consumer_offsets` |
| Thời gian nạp trung bình của partition | kafka.server:type=group-coordinator-metrics,name=partition-load-time-avg | Thời gian nạp trung bình cần thiết để đọc trạng thái từ các partition `__consumer_offsets` |
| Tỷ lệ nhàn rỗi trung bình của thread | kafka.server:type=group-coordinator-metrics,name=thread-idle-ratio-avg | Tỷ lệ nhàn rỗi trung bình của các thread coordinator |
| Kích thước hàng đợi event | kafka.server:type=group-coordinator-metrics,name=event-queue-size | Số event đang chờ được xử lý trong hàng đợi |
| Thời gian trong hàng đợi event (ms) | kafka.server:type=group-coordinator-metrics,name=event-queue-time-ms-[max\|p50\|p95\|p99\|p999] | Thời gian một event chờ trong hàng đợi trước khi được xử lý |
| Thời gian xử lý event (ms) | kafka.server:type=group-coordinator-metrics,name=event-processing-time-ms-[max\|p50\|p95\|p99\|p999] | Thời gian xử lý một event |
| Thời gian event trong purgatory (ms) | kafka.server:type=group-coordinator-metrics,name=event-purgatory-time-ms-[max\|p50\|p95\|p99\|p999] | Thời gian một event chờ trong purgatory trước khi hoàn tất |
| Thời gian linger của batch (ms) | kafka.server:type=group-coordinator-metrics,name=batch-linger-time-ms-[max\|p50\|p95\|p99\|p999] | Thời gian linger thực tế của một batch trước khi được flush vào partition local |
| Thời gian flush batch (ms) | kafka.server:type=group-coordinator-metrics,name=batch-flush-time-ms-[max\|p50\|p95\|p99\|p999] | Thời gian flush một batch vào partition local |
| Tốc độ flush batch | kafka.server:type=group-coordinator-metrics,name=batch-flush-rate | Số batch được flush mỗi giây |
| Kích thước cache của batch buffer | kafka.server:type=group-coordinator-metrics,name=batch-buffer-cache-size-bytes | Tổng kích thước, tính bằng byte, của các append buffer hiện đang được giữ trong cache của coordinator |
| Số lần huỷ batch buffer trong cache | kafka.server:type=group-coordinator-metrics,name=batch-buffer-cache-discard-count | Tổng số append buffer quá khổ bị huỷ khi giải phóng |
| Số group theo từng loại group | kafka.server:type=group-coordinator-metrics,name=group-count,protocol={consumer\|classic\|streams} | Tổng số group theo từng loại: Classic, Consumer hoặc Streams |
| Số consumer group theo từng trạng thái | kafka.server:type=group-coordinator-metrics,name=consumer-group-count,state=[Empty\|Assigning\|Reconciling\|Stable\|Dead] | Tổng số Consumer Group ở mỗi trạng thái: Empty, Assigning, Reconciling, Stable, Dead |
| Tốc độ rebalance của consumer group | kafka.server:type=group-coordinator-metrics,name=consumer-group-rebalance-rate | Tốc độ rebalance của các consumer group |
| Số lần rebalance của consumer group | kafka.server:type=group-coordinator-metrics,name=consumer-group-rebalance-count | Tổng số lần rebalance của Consumer Group |
| Số streams group theo từng trạng thái | kafka.server:type=group-coordinator-metrics,name=streams-group-count,state=[Empty\|NotReady\|Assigning\|Reconciling\|Stable\|Dead] | Tổng số Streams Group ở mỗi trạng thái: Empty, NotReady, Assigning, Reconciling, Stable, Dead |
| Tốc độ rebalance của streams group | kafka.server:type=group-coordinator-metrics,name=streams-group-rebalance-rate | Tốc độ rebalance của các streams group |
| Số lần rebalance của streams group | kafka.server:type=group-coordinator-metrics,name=streams-group-rebalance-count | Tổng số lần rebalance của Streams Group |
| Tốc độ đặt mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-set-success-rate | Tốc độ các lần gọi plugin setTopology thành công (do client đẩy mô tả topology) |
| Số lần đặt mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-set-success-count | Tổng số lần gọi plugin setTopology thành công |
| Tốc độ đặt mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-set-error-rate | Tốc độ các lần gọi plugin setTopology thất bại |
| Số lần đặt mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-set-error-count | Tổng số lần gọi plugin setTopology thất bại |
| Tốc độ lấy mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-get-success-rate | Tốc độ các lần gọi plugin getTopology thành công (do các describe request) |
| Số lần lấy mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-get-success-count | Tổng số lần gọi plugin getTopology thành công |
| Tốc độ lấy mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-get-error-rate | Tốc độ các lần gọi plugin getTopology thất bại |
| Số lần lấy mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-get-error-count | Tổng số lần gọi plugin getTopology thất bại |
| Tốc độ xoá mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-delete-success-rate | Tốc độ các lần gọi plugin deleteTopology thành công (do việc xoá group và dọn dẹp) |
| Số lần xoá mô tả topology thành công | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-delete-success-count | Tổng số lần gọi plugin deleteTopology thành công |
| Tốc độ xoá mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-delete-error-rate | Tốc độ các lần gọi plugin deleteTopology thất bại |
| Số lần xoá mô tả topology lỗi | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-delete-error-count | Tổng số lần gọi plugin deleteTopology thất bại |
| Tốc độ chu kỳ dọn dẹp mô tả topology | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-cleanup-cycle-rate | Tốc độ các chu kỳ dọn dẹp mô tả topology định kỳ do coordinator chạy |
| Số chu kỳ dọn dẹp mô tả topology | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-cleanup-cycle-count | Tổng số chu kỳ dọn dẹp mô tả topology định kỳ do coordinator chạy |
| Tốc độ group đủ điều kiện dọn dẹp mô tả topology | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-cleanup-eligible-rate | Tốc độ các group được quá trình quét dọn dẹp xác định là đủ điều kiện xoá trạng thái của plugin |
| Số group đủ điều kiện dọn dẹp mô tả topology | kafka.server:type=group-coordinator-metrics,name=streams-group-topology-description-cleanup-eligible-count | Tổng số group được quá trình quét dọn dẹp xác định là đủ điều kiện xoá trạng thái của plugin |
| Số Classic Group (deprecated) | kafka.server:type=GroupMetadataManager,name=NumGroups | Tổng số Classic Group. Deprecated: hãy dùng group-count với protocol=classic thay thế |
| Số Classic Group theo từng trạng thái (deprecated) | kafka.server:type=GroupMetadataManager,name=NumGroups[PreparingRebalance,CompletingRebalance,Empty,Stable,Dead] | Số Classic Group ở mỗi trạng thái: PreparingRebalance, CompletingRebalance, Empty, Stable, Dead. Deprecated: hãy dùng classic-group-count thay thế |
| Số Classic Group theo từng trạng thái | kafka.server:type=group-coordinator-metrics,name=classic-group-count,state=[Empty\|PreparingRebalance\|CompletingRebalance\|Stable\|Dead] | Tổng số Classic Group ở mỗi trạng thái: Empty, PreparingRebalance, CompletingRebalance, Stable, Dead |
| Tốc độ rebalance hoàn tất của Classic Group | kafka.server:type=group-coordinator-metrics,name=group-completed-rebalance-rate | Tốc độ các lần rebalance hoàn tất của classic group |
| Số lần rebalance hoàn tất của Classic Group | kafka.server:type=group-coordinator-metrics,name=group-completed-rebalance-count | Tổng số lần rebalance hoàn tất của classic group |
| Số offset của group (deprecated) | kafka.server:type=GroupMetadataManager,name=NumOffsets | Tổng số offset đã commit của Classic Group và Consumer Group. Deprecated: hãy dùng offset-count thay thế |
| Số offset của group | kafka.server:type=group-coordinator-metrics,name=offset-count | Số offset hiện đang được giữ cho Classic Group, Consumer Group và Streams Group |
| Tốc độ commit offset | kafka.server:type=group-coordinator-metrics,name=offset-commit-rate | Tốc độ các offset được commit |
| Số lần commit offset | kafka.server:type=group-coordinator-metrics,name=offset-commit-count | Tổng số offset đã commit |
| Tốc độ offset hết hạn | kafka.server:type=group-coordinator-metrics,name=offset-expiration-rate | Tốc độ các offset hết hạn |
| Số offset hết hạn | kafka.server:type=group-coordinator-metrics,name=offset-expiration-count | Tổng số offset đã hết hạn |
| Tốc độ xoá offset | kafka.server:type=group-coordinator-metrics,name=offset-deletion-rate | Tốc độ các offset bị xoá bởi thao tác quản trị |
| Số offset bị xoá | kafka.server:type=group-coordinator-metrics,name=offset-deletion-count | Tổng số offset bị xoá bởi thao tác quản trị |

## Giám sát Tiered Storage

Tập metric sau có sẵn để giám sát tính năng tiered storage:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| Remote Fetch Bytes Per Sec | Tốc độ byte đọc từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteFetchBytesPerSec,topic=([-.\w]+) |
| Remote Fetch Requests Per Sec | Tốc độ request đọc từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteFetchRequestsPerSec,topic=([-.\w]+) |
| Remote Fetch Errors Per Sec | Tốc độ lỗi đọc từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteFetchErrorsPerSec,topic=([-.\w]+) |
| Remote Copy Bytes Per Sec | Tốc độ byte được sao chép lên remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteCopyBytesPerSec,topic=([-.\w]+) |
| Remote Copy Requests Per Sec | Tốc độ request ghi lên remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteCopyRequestsPerSec,topic=([-.\w]+) |
| Remote Copy Errors Per Sec | Tốc độ lỗi ghi từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteCopyErrorsPerSec,topic=([-.\w]+) |
| Remote Copy Lag Bytes | Số byte đủ điều kiện để tier nhưng chưa có trên remote storage. Bỏ 'topic=(...)' sẽ cho tổng của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteCopyLagBytes,topic=([-.\w]+) |
| Remote Copy Lag Segments | Số segment đủ điều kiện để tier nhưng chưa có trên remote storage. Bỏ 'topic=(...)' sẽ cho tổng số của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteCopyLagSegments,topic=([-.\w]+) |
| Remote Delete Requests Per Sec | Tốc độ request xoá trên remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteDeleteRequestsPerSec,topic=([-.\w]+) |
| Remote Delete Errors Per Sec | Tốc độ lỗi xoá từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteDeleteErrorsPerSec,topic=([-.\w]+) |
| Remote Delete Lag Bytes | Số byte đã tier đủ điều kiện xoá nhưng chưa bị xoá. Bỏ 'topic=(...)' sẽ cho tổng của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteDeleteLagBytes,topic=([-.\w]+) |
| Remote Delete Lag Segments | Số segment đã tier đủ điều kiện xoá nhưng chưa bị xoá. Bỏ 'topic=(...)' sẽ cho tổng số của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteDeleteLagSegments,topic=([-.\w]+) |
| Build Remote Log Aux State Requests Per Sec | Tốc độ request dựng lại trạng thái phụ trợ từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=BuildRemoteLogAuxStateRequestsPerSec,topic=([-.\w]+) |
| Build Remote Log Aux State Errors Per Sec | Tốc độ lỗi khi dựng lại trạng thái phụ trợ từ remote storage theo từng topic. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=BrokerTopicMetrics,name=BuildRemoteLogAuxStateErrorsPerSec,topic=([-.\w]+) |
| Remote Log Size Computation Time | Thời gian cần để tính kích thước của remote log. Bỏ 'topic=(...)' sẽ cho thời gian của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteLogSizeComputationTime,topic=([-.\w]+) |
| Remote Log Size Bytes | Tổng kích thước của một remote log tính bằng byte. Bỏ 'topic=(...)' sẽ cho tổng của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteLogSizeBytes,topic=([-.\w]+) |
| Remote Log Metadata Count | Tổng số mục metadata cho remote storage. Bỏ 'topic=(...)' sẽ cho tổng số của mọi topic | kafka.server:type=BrokerTopicMetrics,name=RemoteLogMetadataCount,topic=([-.\w]+) |
| Delayed Remote Fetch Expires Per Sec | Số lần fetch từ remote hết hạn mỗi giây. Bỏ 'topic=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=DelayedRemoteFetchMetrics,name=ExpiresPerSec,topic=([-.\w]+) |
| RemoteLogReader Task Queue Size | Kích thước hàng đợi chứa các task đọc từ remote storage | org.apache.kafka.storage.internals.log:type=RemoteStorageThreadPool,name=RemoteLogReaderTaskQueueSize |
| RemoteLogReader Avg Idle Percent | Phần trăm nhàn rỗi trung bình của thread pool xử lý task đọc từ remote storage | org.apache.kafka.storage.internals.log:type=RemoteStorageThreadPool,name=RemoteLogReaderAvgIdlePercent |
| RemoteLogManager Tasks Avg Idle Percent | Phần trăm nhàn rỗi trung bình của thread pool sao chép dữ liệu lên remote storage | kafka.log.remote:type=RemoteLogManager,name=RemoteLogManagerTasksAvgIdlePercent |
| RemoteLogManager Avg Broker Fetch Throttle Time | Thời gian trung bình (ms) các lần fetch từ remote bị broker throttle | kafka.server:type=RemoteLogManager, name=remote-fetch-throttle-time-avg |
| RemoteLogManager Max Broker Fetch Throttle Time | Thời gian tối đa (ms) các lần fetch từ remote bị broker throttle | kafka.server:type=RemoteLogManager, name=remote-fetch-throttle-time-max |
| RemoteLogManager Avg Broker Copy Throttle Time | Thời gian trung bình (ms) các lần sao chép lên remote bị broker throttle | kafka.server:type=RemoteLogManager, name=remote-copy-throttle-time-avg |
| RemoteLogManager Max Broker Copy Throttle Time | Thời gian tối đa (ms) các lần sao chép lên remote bị broker throttle | kafka.server:type=RemoteLogManager, name=remote-copy-throttle-time-max |
| RemoteLogReader Fetch Rate And Time | Thời gian broker đọc dữ liệu từ remote storage | kafka.log.remote:type=RemoteLogManager,name=RemoteLogReaderFetchRateAndTimeMs |
| Retention Size In Percent | Tổng kích thước partition (local + remote) tính theo phần trăm của giới hạn retention.bytes đã cấu hình. Có cho các topic tiered storage. Có thể vượt quá 100% nếu việc dọn dẹp theo retention bị trễ. Trả về 0 khi retention bytes không giới hạn. | kafka.log.remote:type=RemoteLogManager,name=RetentionSizeInPercent,topic=([-.\w]+),partition=([0-9]+) |
| Local Retention Size In Percent | Kích thước log local tính theo phần trăm của giới hạn local.retention.bytes đã cấu hình. Có cho các topic tiered storage. Giúp người vận hành theo dõi áp lực lên đĩa local độc lập với remote storage. Có thể vượt quá 100% nếu việc dọn dẹp theo retention bị trễ. Trả về 0 khi local retention bytes không giới hạn. | kafka.log.remote:type=RemoteLogManager,name=LocalRetentionSizeInPercent,topic=([-.\w]+),partition=([0-9]+) |
| Delayed Remote List Offsets Expires Per Sec | Số lần list offsets từ remote hết hạn mỗi giây. Bỏ 'topic=(...), partition=(...)' sẽ cho tốc độ của mọi topic | kafka.server:type=DelayedRemoteListOffsetsMetrics,name=ExpiresPerSec,topic=([-.\w]+),partition=([0-9]+) |

## Metrics giám sát KRaft

Tập metric cho phép giám sát KRaft quorum và metadata log.
Lưu ý rằng một số metric được cung cấp phụ thuộc vào vai trò của node, như được định nghĩa bởi `process.roles`.

### Metrics giám sát KRaft Quorum

Các metric này được báo cáo trên cả Controller lẫn Broker trong một KRaft Cluster.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| Current State | Trạng thái hiện tại của thành viên này; các giá trị có thể là leader, candidate, voted, follower, unattached, observer. | kafka.server:type=raft-metrics |
| Current Leader | Id của leader quorum hiện tại; -1 nghĩa là chưa biết. | kafka.server:type=raft-metrics |
| Current Voted | Id của leader đã được bỏ phiếu hiện tại; -1 nghĩa là chưa bỏ phiếu cho ai. | kafka.server:type=raft-metrics |
| Current Epoch | Epoch hiện tại của quorum. | kafka.server:type=raft-metrics |
| High Watermark | High watermark được duy trì trên thành viên này; -1 nếu chưa biết. | kafka.server:type=raft-metrics |
| Log End Offset | Log end offset hiện tại của raft log. | kafka.server:type=raft-metrics |
| Number of Unknown Voter Connections | Số voter chưa biết, chưa có thông tin kết nối trong cache. Giá trị của metric này luôn là 0. | kafka.server:type=raft-metrics |
| Average Commit Latency | Thời gian trung bình, tính bằng mili giây, để commit một mục vào raft log. | kafka.server:type=raft-metrics |
| Maximum Commit Latency | Thời gian tối đa, tính bằng mili giây, để commit một mục vào raft log. | kafka.server:type=raft-metrics |
| Average Election Latency | Thời gian trung bình, tính bằng mili giây, dành cho việc bầu leader mới. | kafka.server:type=raft-metrics |
| Maximum Election Latency | Thời gian tối đa, tính bằng mili giây, dành cho việc bầu leader mới. | kafka.server:type=raft-metrics |
| Fetch Records Rate | Số record trung bình được fetch từ leader của raft quorum. | kafka.server:type=raft-metrics |
| Append Records Rate | Số record trung bình được leader của raft quorum append mỗi giây. | kafka.server:type=raft-metrics |
| Average Poll Idle Ratio | Tỷ lệ thời gian thread Raft IO nhàn rỗi so với thời gian làm việc (ví dụ xử lý request hoặc replicate từ leader) | kafka.server:type=raft-metrics |
| Current Metadata Version | Cho biết feature level của metadata version hiệu lực hiện tại. | kafka.server:type=MetadataLoader,name=CurrentMetadataVersion |
| Metadata Snapshot Load Count | Tổng số lần đã nạp một KRaft snapshot kể từ khi process khởi động. | kafka.server:type=MetadataLoader,name=HandleLoadSnapshotCount |
| Latest Metadata Snapshot Size | Tổng kích thước, tính bằng byte, của snapshot mới nhất mà node đã tạo. Nếu chưa tạo snapshot nào, đây là kích thước của snapshot mới nhất được nạp. Nếu chưa tạo hay nạp snapshot nào, giá trị là 0. | kafka.server:type=SnapshotEmitter,name=LatestSnapshotGeneratedBytes |
| Latest Metadata Snapshot Age | Khoảng thời gian, tính bằng mili giây, kể từ snapshot mới nhất mà node đã tạo. Nếu chưa tạo snapshot nào, đây xấp xỉ là khoảng thời gian kể từ khi process khởi động. | kafka.server:type=SnapshotEmitter,name=LatestSnapshotGeneratedAgeMs |

### Metrics giám sát KRaft Controller

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| Active Controller Count | Số Active Controller trên node này. Giá trị hợp lệ là '0' hoặc '1'. | kafka.controller:type=KafkaController,name=ActiveControllerCount |
| Event Queue Time Ms | Histogram thời gian, tính bằng mili giây, mà request chờ trong Controller Event Queue. | kafka.controller:type=ControllerEventManager,name=EventQueueTimeMs |
| Event Queue Processing Time Ms | Histogram thời gian, tính bằng mili giây, mà request được xử lý trong Controller Event Queue. | kafka.controller:type=ControllerEventManager,name=EventQueueProcessingTimeMs |
| Fenced Broker Count | Số broker bị fence mà Controller này quan sát được. | kafka.controller:type=KafkaController,name=FencedBrokerCount |
| Active Broker Count | Số broker đang hoạt động mà Controller này quan sát được. | kafka.controller:type=KafkaController,name=ActiveBrokerCount |
| Global Topic Count | Số topic toàn cục mà Controller này quan sát được. | kafka.controller:type=KafkaController,name=GlobalTopicCount |
| Global Partition Count | Số partition toàn cục mà Controller này quan sát được. | kafka.controller:type=KafkaController,name=GlobalPartitionCount |
| Offline Partition Count | Số topic partition offline (không phải nội bộ) mà Controller này quan sát được. | kafka.controller:type=KafkaController,name=OfflinePartitionsCount |
| Preferred Replica Imbalance Count | Số topic partition có leader không phải là preferred leader. | kafka.controller:type=KafkaController,name=PreferredReplicaImbalanceCount |
| Metadata Error Count | Số lần node controller này gặp lỗi trong lúc xử lý metadata log. | kafka.controller:type=KafkaController,name=MetadataErrorCount |
| Last Applied Record Offset | Offset của record cuối cùng từ partition metadata của cluster đã được Controller áp dụng. | kafka.controller:type=KafkaController,name=LastAppliedRecordOffset |
| Last Committed Record Offset | Offset của record cuối cùng đã được commit vào Controller này. | kafka.controller:type=KafkaController,name=LastCommittedRecordOffset |
| Last Applied Record Timestamp | Timestamp của record cuối cùng từ partition metadata của cluster đã được Controller áp dụng. | kafka.controller:type=KafkaController,name=LastAppliedRecordTimestamp |
| Last Applied Record Lag Ms | Khoảng chênh lệch giữa hiện tại và timestamp của record cuối cùng từ partition metadata của cluster đã được controller áp dụng. Với Controller đang active, độ trễ này luôn bằng 0. | kafka.controller:type=KafkaController,name=LastAppliedRecordLagMs |
| Timed-out Broker Heartbeat Count | Số heartbeat của broker bị timeout trên controller này kể từ khi process khởi động. Lưu ý rằng chỉ controller đang active mới xử lý heartbeat, nên chỉ chúng mới thấy metric này tăng. | kafka.controller:type=KafkaController,name=TimedOutBrokerHeartbeatCount |
| Number Of Operations Started In Event Queue | Tổng số thao tác trên hàng đợi event của controller đã được bắt đầu. Bao gồm cả các thao tác bị trì hoãn. | kafka.controller:type=KafkaController,name=EventQueueOperationsStartedCount |
| Number of Operations Timed Out In Event Queue | Tổng số thao tác trên hàng đợi event của controller bị timeout trước khi kịp thực hiện. | kafka.controller:type=KafkaController,name=EventQueueOperationsTimedOutCount |
| Number Of New Controller Elections | Đếm số lần node này thấy một controller mới được bầu. Việc chuyển sang trạng thái "không có leader" không được tính ở đây. Nếu chính controller cũ trở lại active, vẫn được tính. | kafka.controller:type=KafkaController,name=NewActiveControllersCount |

### Metrics giám sát KRaft Broker

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| Last Applied Record Offset | Offset của record cuối cùng từ partition metadata của cluster đã được broker áp dụng | kafka.server:type=broker-metadata-metrics |
| Last Applied Record Timestamp | Timestamp của record cuối cùng từ partition metadata của cluster đã được broker áp dụng. | kafka.server:type=broker-metadata-metrics |
| Last Applied Record Lag Ms | Khoảng chênh lệch giữa hiện tại và timestamp của record cuối cùng từ partition metadata của cluster đã được broker áp dụng | kafka.server:type=broker-metadata-metrics |
| Metadata Load Error Count | Số lỗi BrokerMetadataListener gặp phải khi nạp metadata log và tạo một MetadataDelta mới dựa trên nó. | kafka.server:type=broker-metadata-metrics |
| Metadata Apply Error Count | Số lỗi BrokerMetadataPublisher gặp phải khi áp dụng một MetadataImage mới dựa trên MetadataDelta mới nhất. | kafka.server:type=broker-metadata-metrics |

## Metrics giám sát chung cho producer/consumer/connect/streams

Các metric sau có sẵn trên các instance producer/consumer/connector/streams. Với các metric cụ thể, vui lòng xem các phần tiếp theo.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| connection-close-rate | Số kết nối bị đóng mỗi giây trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| connection-close-total | Tổng số kết nối bị đóng trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| connection-creation-rate | Số kết nối mới được thiết lập mỗi giây trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| connection-creation-total | Tổng số kết nối mới được thiết lập trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| network-io-rate | Số thao tác mạng (đọc hoặc ghi) trung bình mỗi giây trên mọi kết nối. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| network-io-total | Tổng số thao tác mạng (đọc hoặc ghi) trên mọi kết nối. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| outgoing-byte-rate | Số byte đi ra trung bình mỗi giây gửi tới mọi server. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| outgoing-byte-total | Tổng số byte đi ra gửi tới mọi server. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| request-rate | Số request trung bình được gửi mỗi giây. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| request-total | Tổng số request đã gửi. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| request-size-avg | Kích thước trung bình của mọi request trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| request-size-max | Kích thước tối đa của bất kỳ request nào được gửi trong cửa sổ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| incoming-byte-rate | Số byte/giây đọc từ mọi socket. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| incoming-byte-total | Tổng số byte đọc từ mọi socket. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| response-rate | Số response nhận được mỗi giây. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| response-total | Tổng số response đã nhận. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| select-rate | Số lần mỗi giây tầng I/O kiểm tra xem có I/O mới cần thực hiện không. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| select-total | Tổng số lần tầng I/O kiểm tra xem có I/O mới cần thực hiện không. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-wait-time-ns-avg | Thời gian trung bình, tính bằng nano giây, mà thread I/O chờ một socket sẵn sàng để đọc hoặc ghi. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-wait-time-ns-total | Tổng thời gian, tính bằng nano giây, mà thread I/O chờ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-wait-ratio | Tỷ lệ thời gian thread I/O dành để chờ. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-time-ns-avg | Thời gian I/O trung bình cho mỗi lời gọi select, tính bằng nano giây. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-time-ns-total | Tổng thời gian, tính bằng nano giây, mà thread I/O dành để làm I/O. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| io-ratio | Tỷ lệ thời gian thread I/O dành để làm I/O. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| connection-count | Số kết nối đang hoạt động hiện tại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| successful-authentication-rate | Số kết nối mỗi giây được xác thực thành công bằng SASL hoặc SSL. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| successful-authentication-total | Tổng số kết nối được xác thực thành công bằng SASL hoặc SSL. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| failed-authentication-rate | Số kết nối mỗi giây xác thực thất bại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| failed-authentication-total | Tổng số kết nối xác thực thất bại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| successful-reauthentication-rate | Số kết nối mỗi giây được xác thực lại thành công bằng SASL. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| successful-reauthentication-total | Tổng số kết nối được xác thực lại thành công bằng SASL. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| reauthentication-latency-max | Độ trễ tối đa (ms) quan sát được do việc xác thực lại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| reauthentication-latency-avg | Độ trễ trung bình (ms) quan sát được do việc xác thực lại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| failed-reauthentication-rate | Số kết nối mỗi giây xác thực lại thất bại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| failed-reauthentication-total | Tổng số kết nối xác thực lại thất bại. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |
| successful-authentication-no-reauth-total | Tổng số kết nối được xác thực thành công bởi các SASL client cũ (trước 2.2.0) không hỗ trợ xác thực lại. Chỉ có thể khác 0. | kafka.[producer\|consumer\|connect]:type=[producer\|consumer\|connect]-metrics,client-id=([-.\w]+) |

## Metrics chung theo từng broker cho producer/consumer/connect/streams

Các metric sau có sẵn trên các instance producer/consumer/connector/streams. Với các metric cụ thể, vui lòng xem các phần tiếp theo.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| outgoing-byte-rate | Số byte đi ra trung bình mỗi giây gửi tới một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| outgoing-byte-total | Tổng số byte đi ra gửi tới một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-rate | Số request trung bình được gửi mỗi giây tới một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-total | Tổng số request đã gửi tới một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-size-avg | Kích thước trung bình của mọi request trong cửa sổ cho một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-size-max | Kích thước tối đa của bất kỳ request nào được gửi trong cửa sổ cho một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| incoming-byte-rate | Số byte nhận được trung bình mỗi giây từ một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| incoming-byte-total | Tổng số byte nhận được từ một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-latency-avg | Độ trễ request trung bình (ms) cho một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| request-latency-max | Độ trễ request tối đa (ms) cho một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| response-rate | Số response nhận được mỗi giây từ một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |
| response-total | Tổng số response đã nhận từ một node. | kafka.[producer\|consumer\|connect]:type=[consumer\|producer\|connect]-node-metrics,client-id=([-.\w]+),node-id=([0-9]+) |

## Giám sát producer

Các metric sau có sẵn trên các instance producer.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| waiting-threads | Số thread người dùng bị chặn để chờ bộ nhớ buffer nhằm đưa record vào hàng đợi. | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| buffer-total-bytes | Lượng bộ nhớ buffer tối đa mà client có thể dùng (dù hiện có đang dùng hay không). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| buffer-available-bytes | Tổng lượng bộ nhớ buffer không được dùng (chưa cấp phát hoặc nằm trong danh sách trống). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| buffer-exhausted-rate | Số lần gửi record bị bỏ trung bình mỗi giây do cạn bộ nhớ buffer | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| buffer-exhausted-total | Tổng số lần gửi record bị bỏ do cạn bộ nhớ buffer | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| bufferpool-wait-time | Tỷ lệ thời gian một appender chờ cấp phát không gian. | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| bufferpool-wait-ratio | Tỷ lệ thời gian một appender chờ cấp phát không gian. | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| bufferpool-wait-time-ns-total | Tổng thời gian, tính bằng nano giây, một appender chờ cấp phát không gian. | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| flush-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành trong Producer.flush. | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| txn-init-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành để khởi tạo transaction (cho EOS). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| txn-begin-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành trong beginTransaction (cho EOS). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| txn-send-offsets-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành để gửi offset vào transaction (cho EOS). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| txn-commit-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành để commit transaction (cho EOS). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| txn-abort-time-ns-total | Tổng thời gian, tính bằng nano giây, Producer dành để huỷ transaction (cho EOS). | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |
| metadata-wait-time-ns-total | tổng thời gian, tính bằng nano giây, đã dành để chờ metadata từ Kafka broker | kafka.producer:type=producer-metrics,client-id=([-.\w]+) |

### Metrics của Producer Sender

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| batch-size-avg | Số byte trung bình được gửi cho mỗi partition trong mỗi request. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| batch-size-max | Số byte tối đa được gửi cho mỗi partition trong mỗi request. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| batch-split-rate | Số lần tách batch trung bình mỗi giây | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| batch-split-total | Tổng số lần tách batch | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| compression-rate-avg | Tỷ lệ nén trung bình của các record batch, được định nghĩa là tỷ lệ trung bình giữa kích thước batch sau nén và kích thước chưa nén. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| metadata-age | Tuổi, tính bằng giây, của metadata producer hiện đang được dùng. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| produce-throttle-time-avg | Thời gian trung bình (ms) một request bị broker throttle | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| produce-throttle-time-max | Thời gian tối đa (ms) một request bị broker throttle | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-error-rate | Số lần gửi record gặp lỗi trung bình mỗi giây | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-error-total | Tổng số lần gửi record gặp lỗi | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-queue-time-avg | Thời gian trung bình (ms) record batch nằm trong send buffer. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-queue-time-max | Thời gian tối đa (ms) record batch nằm trong send buffer. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-retry-rate | Số lần gửi lại record trung bình mỗi giây | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-retry-total | Tổng số lần gửi lại record | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-send-rate | Số record trung bình được gửi mỗi giây. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-send-total | Tổng số record đã gửi. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-size-avg | Kích thước record trung bình | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| record-size-max | Kích thước record tối đa | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| records-per-request-avg | Số record trung bình trong mỗi request. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| request-latency-avg | Độ trễ request trung bình (ms) | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| request-latency-max | Độ trễ request tối đa (ms) | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| requests-in-flight | Số request đang dở (in-flight) hiện tại đang chờ response. | kafka.producer:type=producer-metrics,client-id="{client-id}" |
| byte-rate | Số byte trung bình được gửi mỗi giây cho một topic. | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| byte-total | Tổng số byte đã gửi cho một topic. | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| compression-rate | Tỷ lệ nén trung bình của các record batch cho một topic, được định nghĩa là tỷ lệ trung bình giữa kích thước batch sau nén và kích thước chưa nén. | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-error-rate | Số lần gửi record gặp lỗi trung bình mỗi giây cho một topic | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-error-total | Tổng số lần gửi record gặp lỗi cho một topic | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-retry-rate | Số lần gửi lại record trung bình mỗi giây cho một topic | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-retry-total | Tổng số lần gửi lại record cho một topic | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-send-rate | Số record trung bình được gửi mỗi giây cho một topic. | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |
| record-send-total | Tổng số record đã gửi cho một topic. | kafka.producer:type=producer-topic-metrics,client-id="{client-id}",topic="{topic}" |

## Giám sát consumer

Các metric sau có sẵn trên các instance consumer.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| time-between-poll-avg | Độ trễ trung bình giữa các lần gọi poll(). | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| time-between-poll-max | Độ trễ tối đa giữa các lần gọi poll(). | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| last-poll-seconds-ago | Số giây kể từ lần gọi poll() gần nhất. | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| poll-idle-ratio-avg | Tỷ lệ thời gian trung bình poll() của consumer nhàn rỗi, so với thời gian chờ code người dùng xử lý record. | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| committed-time-ns-total | Tổng thời gian, tính bằng nano giây, Consumer dành trong committed. | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| commit-sync-time-ns-total | Tổng thời gian, tính bằng nano giây, Consumer dành để commit offset (cho AOS). | kafka.consumer:type=consumer-metrics,client-id=([-.\w]+) |
| application-event-queue-size | Số event hiện có trong hàng đợi chờ gửi từ thread ứng dụng sang thread nền (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| application-event-queue-time-avg | Thời gian trung bình (ms) để các event ứng dụng được lấy ra khỏi hàng đợi (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| application-event-queue-time-max | Thời gian tối đa (ms) để các event ứng dụng được lấy ra khỏi hàng đợi (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| application-event-queue-processing-time-avg | Thời gian trung bình (ms) thread nền dùng để xử lý mọi event ứng dụng có sẵn (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| application-event-queue-processing-time-max | Thời gian tối đa (ms) thread nền dùng để xử lý mọi event ứng dụng có sẵn (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| application-events-expired-count | Số event ứng dụng đã hết hạn hiện tại (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| background-event-queue-size | Số event hiện có trong hàng đợi chờ gửi từ thread nền sang thread ứng dụng (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| background-event-queue-time-avg | Thời gian trung bình (ms) để các event nền được lấy ra khỏi hàng đợi (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| background-event-queue-time-max | Thời gian tối đa (ms) để các event nền được lấy ra khỏi hàng đợi (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| background-event-queue-processing-time-avg | Thời gian trung bình (ms) consumer dùng để xử lý mọi event nền có sẵn (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| background-event-queue-processing-time-max | Thời gian tối đa (ms) consumer dùng để xử lý mọi event nền có sẵn (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| time-between-network-thread-poll-max | Độ trễ tối đa (ms) giữa các lần gọi poll trong thread mạng (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| time-between-network-thread-poll-avg | Độ trễ trung bình (ms) giữa các lần gọi poll trong thread mạng (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| unsent-requests-queue-size | Số request chưa gửi hiện tại trong thread nền (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| unsent-requests-queue-time-max | Thời gian tối đa (ms) một request nằm chưa gửi trong thread nền (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |
| unsent-requests-queue-time-avg | Thời gian trung bình (ms) để gửi request trong thread nền (giao thức consumer). | kafka.consumer:type=consumer-metrics,client-id=([-\.\w]+) |

### Metrics của Consumer Group

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| commit-latency-avg | Thời gian trung bình cho một commit request | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| commit-latency-max | Thời gian tối đa cho một commit request | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| commit-rate | Số lần gọi commit mỗi giây | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| commit-total | Tổng số lần gọi commit | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| assigned-partitions | Số partition hiện đang được phân công cho consumer này | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| heartbeat-response-time-max | Thời gian tối đa để nhận response cho một heartbeat request | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| heartbeat-rate | Số heartbeat trung bình mỗi giây | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| heartbeat-total | Tổng số heartbeat | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| join-time-avg | Thời gian trung bình để tham gia lại group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| join-time-max | Thời gian tối đa để tham gia lại group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| join-rate | Số lần tham gia group mỗi giây | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| join-total | Tổng số lần tham gia group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| sync-time-avg | Thời gian trung bình cho một lần đồng bộ group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| sync-time-max | Thời gian tối đa cho một lần đồng bộ group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| sync-rate | Số lần đồng bộ group mỗi giây | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| sync-total | Tổng số lần đồng bộ group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| rebalance-latency-avg | Thời gian trung bình cho một lần rebalance group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| rebalance-latency-max | Thời gian tối đa cho một lần rebalance group | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| rebalance-latency-total | Tổng thời gian dành cho các lần rebalance group tính đến hiện tại | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| rebalance-total | Tổng số lần rebalance group đã tham gia | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| rebalance-rate-per-hour | Số lần rebalance group đã tham gia mỗi giờ | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| failed-rebalance-total | Tổng số lần rebalance group thất bại | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| failed-rebalance-rate-per-hour | Số event rebalance group thất bại mỗi giờ | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| last-rebalance-seconds-ago | Số giây kể từ event rebalance gần nhất | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| last-heartbeat-seconds-ago | Số giây kể từ heartbeat gần nhất tới controller | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-revoked-latency-avg | Thời gian trung bình của callback on-partitions-revoked trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-revoked-latency-max | Thời gian tối đa của callback on-partitions-revoked trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-assigned-latency-avg | Thời gian trung bình của callback on-partitions-assigned trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-assigned-latency-max | Thời gian tối đa của callback on-partitions-assigned trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-lost-latency-avg | Thời gian trung bình của callback on-partitions-lost trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| partitions-lost-latency-max | Thời gian tối đa của callback on-partitions-lost trong rebalance listener | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |

### Metrics của Consumer Fetch

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| bytes-consumed-rate | Số byte trung bình được tiêu thụ mỗi giây | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| bytes-consumed-total | Tổng số byte đã tiêu thụ | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-latency-avg | Thời gian trung bình cho một fetch request. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-latency-max | Thời gian tối đa cho bất kỳ fetch request nào. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-rate | Số fetch request mỗi giây. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-size-avg | Số byte trung bình được fetch trong mỗi request | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-size-max | Số byte tối đa được fetch trong mỗi request | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-throttle-time-avg | Thời gian throttle trung bình (ms) | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-throttle-time-max | Thời gian throttle tối đa (ms) | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| fetch-total | Tổng số fetch request. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| records-consumed-rate | Số record trung bình được tiêu thụ mỗi giây | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| records-consumed-total | Tổng số record đã tiêu thụ | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| records-lag-max | Độ trễ (lag) tối đa tính theo số record của bất kỳ partition nào trong cửa sổ này. LƯU Ý: Giá trị này dựa trên offset hiện tại, không phải offset đã commit | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| records-lead-min | Độ dẫn (lead) tối thiểu tính theo số record của bất kỳ partition nào trong cửa sổ này | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| records-per-request-avg | Số record trung bình trong mỗi request | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}" |
| bytes-consumed-rate | Số byte trung bình được tiêu thụ mỗi giây cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| bytes-consumed-total | Tổng số byte đã tiêu thụ cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| fetch-size-avg | Số byte trung bình được fetch trong mỗi request cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| fetch-size-max | Số byte tối đa được fetch trong mỗi request cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| records-consumed-rate | Số record trung bình được tiêu thụ mỗi giây cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| records-consumed-total | Tổng số record đã tiêu thụ cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| records-per-request-avg | Số record trung bình trong mỗi request cho một topic. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,client-id="{client-id}",topic="{topic}" |
| preferred-read-replica | Replica đang được đọc hiện tại của partition, hoặc -1 nếu đang đọc từ leader. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lag | Độ trễ (lag) gần nhất của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lag-avg | Độ trễ (lag) trung bình của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lag-max | Độ trễ (lag) tối đa của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lead | Độ dẫn (lead) gần nhất của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lead-avg | Độ dẫn (lead) trung bình của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |
| records-lead-min | Độ dẫn (lead) tối thiểu của partition. Lưu ý: Với tên topic có dấu chấm (.), một metric bổ sung dùng dấu gạch dưới cũng được phát ra. Tuy nhiên, metric thay dấu chấm đó đã deprecated. Hãy dùng metric với tên topic thực. | kafka.consumer:type=consumer-fetch-manager-metrics,partition="{partition}",topic="{topic}",client-id="{client-id}" |

## Giám sát Connect

Một process Connect worker chứa mọi metric của producer và consumer, cũng như các metric riêng của Connect. Bản thân process worker có một số metric, trong khi mỗi connector và task có thêm các metric khác.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| connector-count | Số connector chạy trong worker này. | kafka.connect:type=connect-worker-metrics |
| connector-startup-attempts-total | Tổng số lần khởi động connector mà worker này đã thử. | kafka.connect:type=connect-worker-metrics |
| connector-startup-failure-percentage | Phần trăm trung bình các lần khởi động connector của worker này bị thất bại. | kafka.connect:type=connect-worker-metrics |
| connector-startup-failure-total | Tổng số lần khởi động connector bị thất bại. | kafka.connect:type=connect-worker-metrics |
| connector-startup-success-percentage | Phần trăm trung bình các lần khởi động connector của worker này thành công. | kafka.connect:type=connect-worker-metrics |
| connector-startup-success-total | Tổng số lần khởi động connector thành công. | kafka.connect:type=connect-worker-metrics |
| task-count | Số task chạy trong worker này. | kafka.connect:type=connect-worker-metrics |
| task-startup-attempts-total | Tổng số lần khởi động task mà worker này đã thử. | kafka.connect:type=connect-worker-metrics |
| task-startup-failure-percentage | Phần trăm trung bình các lần khởi động task của worker này bị thất bại. | kafka.connect:type=connect-worker-metrics |
| task-startup-failure-total | Tổng số lần khởi động task bị thất bại. | kafka.connect:type=connect-worker-metrics |
| task-startup-success-percentage | Phần trăm trung bình các lần khởi động task của worker này thành công. | kafka.connect:type=connect-worker-metrics |
| task-startup-success-total | Tổng số lần khởi động task thành công. | kafka.connect:type=connect-worker-metrics |
| connector-destroyed-task-count | Số task đã bị huỷ của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-failed-task-count | Số task bị lỗi của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-paused-task-count | Số task đang tạm dừng của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-restarting-task-count | Số task đang khởi động lại của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-running-task-count | Số task đang chạy của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-total-task-count | Số task của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| connector-unassigned-task-count | Số task chưa được phân công của connector trên worker. | kafka.connect:type=connect-worker-metrics,connector="{connector}" |
| completed-rebalances-total | Tổng số lần rebalance mà worker này đã hoàn tất. | kafka.connect:type=connect-worker-rebalance-metrics |
| connect-protocol | Giao thức Connect mà cluster này dùng | kafka.connect:type=connect-worker-rebalance-metrics |
| epoch | Epoch hay số thế hệ (generation) của worker này. | kafka.connect:type=connect-worker-rebalance-metrics |
| leader-name | Tên của group leader. | kafka.connect:type=connect-worker-rebalance-metrics |
| rebalance-avg-time-ms | Thời gian trung bình, tính bằng mili giây, worker này dành để rebalance. | kafka.connect:type=connect-worker-rebalance-metrics |
| rebalance-max-time-ms | Thời gian tối đa, tính bằng mili giây, worker này dành để rebalance. | kafka.connect:type=connect-worker-rebalance-metrics |
| rebalancing | Worker này hiện có đang rebalance hay không. | kafka.connect:type=connect-worker-rebalance-metrics |
| time-since-last-rebalance-ms | Thời gian, tính bằng mili giây, kể từ khi worker này hoàn tất lần rebalance gần nhất. | kafka.connect:type=connect-worker-rebalance-metrics |
| connector-class | Tên của class connector. | kafka.connect:type=connector-metrics,connector="{connector}" |
| connector-type | Loại connector. Một trong 'source' hoặc 'sink'. | kafka.connect:type=connector-metrics,connector="{connector}" |
| connector-version | Phiên bản của class connector, do connector báo cáo. | kafka.connect:type=connector-metrics,connector="{connector}" |
| status | Trạng thái của connector. Một trong 'unassigned', 'running', 'paused', 'stopped', 'failed' hoặc 'restarting'. | kafka.connect:type=connector-metrics,connector="{connector}" |
| predicate-class | Tên class của predicate | kafka.connect:type=connector-predicate-metrics,connector="{connector}",task="{task}",predicate="{predicate}" |
| predicate-version | Phiên bản của class predicate | kafka.connect:type=connector-predicate-metrics,connector="{connector}",task="{task}",predicate="{predicate}" |
| batch-size-avg | Số record trung bình trong các batch mà task đã xử lý tính đến hiện tại. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| batch-size-max | Số record trong batch lớn nhất mà task đã xử lý tính đến hiện tại. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| connector-class | Tên của class connector. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| connector-type | Loại connector. Một trong 'source' hoặc 'sink'. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| connector-version | Phiên bản của class connector, do connector báo cáo. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| header-converter-class | Tên class đầy đủ lấy từ header.converter | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| header-converter-version | Phiên bản được khởi tạo cho header.converter. Có thể không xác định | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| key-converter-class | Tên class đầy đủ lấy từ key.converter | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| key-converter-version | Phiên bản được khởi tạo cho key.converter. Có thể không xác định | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-avg-time-ms | Thời gian trung bình, tính bằng mili giây, task này dùng để commit offset. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-failure-percentage | Phần trăm trung bình các lần thử commit offset của task này bị thất bại. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-max-time-ms | Thời gian tối đa, tính bằng mili giây, task này dùng để commit offset. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-success-percentage | Phần trăm trung bình các lần thử commit offset của task này thành công. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| pause-ratio | Tỷ lệ thời gian task này ở trạng thái tạm dừng. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| running-ratio | Tỷ lệ thời gian task này ở trạng thái đang chạy. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| status | Trạng thái của task connector. Một trong 'unassigned', 'running', 'paused', 'failed' hoặc 'restarting'. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| task-class | Tên class của task. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| task-version | Phiên bản của task. | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| value-converter-class | Tên class đầy đủ lấy từ value.converter | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| value-converter-version | Phiên bản được khởi tạo cho value.converter. Có thể không xác định | kafka.connect:type=connector-task-metrics,connector="{connector}",task="{task}" |
| transform-class | Tên class của transformation | kafka.connect:type=connector-transform-metrics,connector="{connector}",task="{task}",transform="{transform}" |
| transform-version | Phiên bản của class transformation | kafka.connect:type=connector-transform-metrics,connector="{connector}",task="{task}",transform="{transform}" |
| offset-commit-completion-rate | Số lần hoàn tất commit offset thành công trung bình mỗi giây. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-completion-total | Tổng số lần hoàn tất commit offset thành công. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-seq-no | Sequence number hiện tại của các lần commit offset. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-skip-rate | Số lần hoàn tất commit offset trung bình mỗi giây đến quá muộn và bị bỏ qua. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| offset-commit-skip-total | Tổng số lần hoàn tất commit offset đến quá muộn và bị bỏ qua. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| partition-count | Số topic partition được phân công cho task này, thuộc sink connector có tên tương ứng trong worker này. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| put-batch-avg-time-ms | Thời gian trung bình task này dùng để put một batch sink record. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| put-batch-max-time-ms | Thời gian tối đa task này dùng để put một batch sink record. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-active-count | Số record đã được đọc từ Kafka nhưng chưa được sink task commit/flush/xác nhận hoàn toàn. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-active-count-avg | Số record trung bình đã được đọc từ Kafka nhưng chưa được sink task commit/flush/xác nhận hoàn toàn. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-active-count-max | Số record tối đa đã được đọc từ Kafka nhưng chưa được sink task commit/flush/xác nhận hoàn toàn. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-lag-max | Độ trễ (lag) tối đa tính theo số record mà sink task bị tụt lại so với vị trí của consumer, trên bất kỳ topic partition nào. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-read-rate | Số record trung bình mỗi giây được đọc từ Kafka cho task này, thuộc sink connector có tên tương ứng trong worker này. Đây là số liệu trước khi áp dụng transformation. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-read-total | Tổng số record được task này (thuộc sink connector có tên tương ứng trong worker này) đọc từ Kafka, kể từ lần khởi động lại gần nhất của task. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-send-rate | Số record trung bình mỗi giây được xuất ra từ các transformation và gửi/put tới task này, thuộc sink connector có tên tương ứng trong worker này. Đây là số liệu sau khi áp dụng transformation, không tính các record bị transformation lọc bỏ. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| sink-record-send-total | Tổng số record được xuất ra từ các transformation và gửi/put tới task này (thuộc sink connector có tên tương ứng trong worker này), kể từ lần khởi động lại gần nhất của task. | kafka.connect:type=sink-task-metrics,connector="{connector}",task="{task}" |
| poll-batch-avg-time-ms | Thời gian trung bình, tính bằng mili giây, task này dùng để poll một batch source record. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| poll-batch-max-time-ms | Thời gian tối đa, tính bằng mili giây, task này dùng để poll một batch source record. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-active-count | Số record đã được task này produce nhưng chưa được ghi hoàn toàn vào Kafka. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-active-count-avg | Số record trung bình đã được task này produce nhưng chưa được ghi hoàn toàn vào Kafka. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-active-count-max | Số record tối đa đã được task này produce nhưng chưa được ghi hoàn toàn vào Kafka. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-poll-rate | Số record trung bình mỗi giây được task này (thuộc source connector có tên tương ứng trong worker này) produce/poll (trước transformation). | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-poll-total | Tổng số record được task này (thuộc source connector có tên tương ứng trong worker này) produce/poll (trước transformation). | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-write-rate | Số record trung bình mỗi giây được ghi vào Kafka cho task này (thuộc source connector có tên tương ứng trong worker này), kể từ lần khởi động lại gần nhất của task. Đây là số liệu sau khi áp dụng transformation, không tính các record bị transformation lọc bỏ. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| source-record-write-total | Số record được ghi vào Kafka cho task này (thuộc source connector có tên tương ứng trong worker này), kể từ lần khởi động lại gần nhất của task. Đây là số liệu sau khi áp dụng transformation, không tính các record bị transformation lọc bỏ. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| transaction-size-avg | Số record trung bình trong các transaction mà task đã commit tính đến hiện tại. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| transaction-size-max | Số record trong transaction lớn nhất mà task đã commit tính đến hiện tại. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| transaction-size-min | Số record trong transaction nhỏ nhất mà task đã commit tính đến hiện tại. | kafka.connect:type=source-task-metrics,connector="{connector}",task="{task}" |
| deadletterqueue-produce-failures | Số lần ghi vào dead letter queue bị thất bại. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| deadletterqueue-produce-requests | Số lần đã thử ghi vào dead letter queue. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| last-error-timestamp | Timestamp epoch của lần gần nhất task này gặp lỗi. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| total-errors-logged | Số lỗi đã được ghi log. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| total-record-errors | Số lỗi xử lý record trong task này. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| total-record-failures | Số lần xử lý record thất bại trong task này. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| total-records-skipped | Số record bị bỏ qua do lỗi. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |
| total-retries | Số thao tác đã được thử lại. | kafka.connect:type=task-error-metrics,connector="{connector}",task="{task}" |

## Giám sát Streams

Một instance Kafka Streams chứa mọi metric của producer và consumer, cũng như các metric bổ sung riêng của Streams. Metrics có ba mức ghi nhận (recording level): `info`, `debug` và `trace`.

Lưu ý rằng metrics có cấu trúc phân cấp 4 tầng. Ở tầng trên cùng là các metric cấp client cho mỗi Kafka Streams client đã khởi động. Mỗi client có các stream thread, với metric riêng. Mỗi stream thread có các task, với metric riêng. Mỗi task có một số processor node, với metric riêng. Mỗi task cũng có một số state store và record cache, tất cả đều có metric riêng.

Dùng tuỳ chọn cấu hình sau để chỉ định những metric bạn muốn thu thập:

```properties
metrics.recording.level="info"
```

### Metrics cấp client

Mọi metric sau đều có mức ghi nhận `info`:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| version | Phiên bản của Kafka Streams client. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| commit-id | Commit ID trong hệ thống quản lý phiên bản của Kafka Streams client. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| application-id | Application ID của Kafka Streams client. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| topology-description | Mô tả topology được thực thi trong Kafka Streams client. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| state | Trạng thái của Kafka Streams client dưới dạng chuỗi. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| client-state | Trạng thái của Kafka Streams client dưới dạng số (`ordinal()` của enum tương ứng). | kafka.streams:type=stream-metrics,client-id=([-.\w]+),process-id=([-.\w]+),application-id=([-.\w]+) |
| alive-stream-threads | Số stream thread đang sống hiện tại, đang chạy hoặc đang tham gia rebalance. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| failed-stream-threads | Số stream thread bị lỗi kể từ khi Kafka Streams client khởi động. | kafka.streams:type=stream-metrics,client-id=([-.\w]+) |
| recording-level | Mức ghi nhận metric dưới dạng số (0 = INFO, 1 = DEBUG, 2 = TRACE). | kafka.streams:type=stream-metrics,client-id=([-.\w]+),process-id=([-.\w]+) |

### Metrics cấp thread

Mọi metric sau đều có mức ghi nhận `info`:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| state | Trạng thái của thread dưới dạng chuỗi. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| thread-state | Trạng thái của thread dưới dạng số (`ordinal()` của enum tương ứng). | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+),process-id=([-.\w]+) |
| commit-latency-avg | Thời gian thực thi trung bình (ms) cho việc commit, trên mọi task đang chạy của thread này. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| commit-latency-max | Thời gian thực thi tối đa (ms) cho việc commit, trên mọi task đang chạy của thread này. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-latency-avg | Thời gian thực thi trung bình (ms) cho việc poll của consumer. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-latency-max | Thời gian thực thi tối đa (ms) cho việc poll của consumer. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-latency-avg | Thời gian thực thi trung bình (ms) cho việc xử lý. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-latency-max | Thời gian thực thi tối đa (ms) cho việc xử lý. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| punctuate-latency-avg | Thời gian thực thi trung bình (ms) cho việc punctuate. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| punctuate-latency-max | Thời gian thực thi tối đa (ms) cho việc punctuate. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| commit-ratio | Tỷ lệ thời gian thread dành để commit mọi task | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| commit-rate | Số lần commit trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| commit-total | Tổng số lần gọi commit. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-ratio | Tỷ lệ thời gian thread dành để poll record từ consumer | kafka.consumer:type=consumer-coordinator-metrics,client-id=([-.\w]+) |
| poll-rate | Số lần gọi poll của consumer trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-total | Tổng số lần gọi poll của consumer. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-records-avg | Số record trung bình được poll từ consumer trong một vòng lặp. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| poll-records-max | Số record tối đa được poll từ consumer trong một vòng lặp. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-ratio | Tỷ lệ thời gian thread dành để xử lý các active task | kafka.streams:type=type=stream-thread-metrics,client-id=([-.\w]+) |
| process-rate | Số record được xử lý trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-total | Tổng số record đã xử lý. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-records-avg | Số record trung bình được xử lý trong một vòng lặp (tổng số record đã xử lý chia cho tổng số vòng lặp). | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| process-records-max | Số record tối đa được xử lý trong một vòng lặp. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| punctuate-ratio | Tỷ lệ thời gian thread dành để thực hiện các hành động punctuate trên active task | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| punctuate-rate | Số lần gọi punctuate trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| punctuate-total | Tổng số lần gọi punctuate. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| task-created-rate | Số task được tạo trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| task-created-total | Tổng số task đã tạo. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| task-closed-rate | Số task được đóng trung bình mỗi giây. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| task-closed-total | Tổng số task đã đóng. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| blocked-time-ns-total | Tổng thời gian, tính bằng ns, thread bị chặn khi chờ Kafka broker. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| thread-start-time | Timestamp hệ thống (ms) lúc thread được khởi động. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-revoked-latency-avg | Thời gian trung bình (ms) của callback tasks-revoked trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-revoked-latency-max | Thời gian tối đa (ms) của callback tasks-revoked trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-assigned-latency-avg | Thời gian trung bình (ms) của callback tasks-assigned trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-assigned-latency-max | Thời gian tối đa (ms) của callback tasks-assigned trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-lost-latency-avg | Thời gian trung bình (ms) của callback tasks-lost trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |
| tasks-lost-latency-max | Thời gian tối đa (ms) của callback tasks-lost trong rebalance listener. | kafka.streams:type=stream-thread-metrics,thread-id=([-.\w]+) |

### Metrics cấp task

Mọi metric sau đều có mức ghi nhận `debug`, ngoại trừ các metric dropped-records-* và active-process-ratio có mức ghi nhận `info`:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| process-latency-avg | Thời gian thực thi trung bình (ns) cho việc xử lý. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| process-latency-max | Thời gian thực thi tối đa (ns) cho việc xử lý. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| process-rate | Số record được xử lý trung bình mỗi giây trên mọi source processor node của task này. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| process-total | Tổng số record đã xử lý trên mọi source processor node của task này. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| punctuate-latency-avg | Thời gian trung bình để thực thi các tác vụ định kỳ cho mỗi lần gọi punctuate | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| punctuate-latency-max | Thời gian tối đa để bất kỳ lần gọi punctuate nào hoàn tất. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| punctuate-total | Tổng số lần method punctuate được gọi để kích hoạt các hành động định kỳ trong lúc xử lý task. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| punctuate-rate | Số lần gọi punctuate trung bình mỗi giây. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| record-lateness-avg | Độ trễ đến (lateness) trung bình (ms) quan sát được của record (stream time - timestamp của record). | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| record-lateness-max | Độ trễ đến (lateness) tối đa (ms) quan sát được của record (stream time - timestamp của record). | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| enforced-processing-rate | Số lần xử lý cưỡng bức (enforced processing) trung bình mỗi giây. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| enforced-processing-total | Tổng số lần xử lý cưỡng bức. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| dropped-records-rate | Số record bị bỏ trung bình mỗi giây trong task này. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| dropped-records-total | Tổng số record bị bỏ trong task này. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| active-process-ratio | Tỷ lệ thời gian stream thread dành để xử lý task này, trong số mọi active task được phân công. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| active-buffer-count | Số record đã đệm, được poll từ consumer nhưng chưa được xử lý, cho active task này. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| input-buffer-bytes-total | Tổng số byte được task này tích luỹ. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| cache-size-bytes-total | Kích thước cache, tính bằng byte, được task này tích luỹ. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| record-rate | Số record được khôi phục trung bình mỗi giây. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| record-total | Tổng số record đã khôi phục | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| update-rate | Số record được cập nhật trung bình mỗi giây. | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |
| update-total | Tổng số record đã cập nhật | kafka.streams:type=stream-task-metrics,thread-id=([-.\w]+),task-id=([-.\w]+) |

### Metrics của processor node

Các metric sau chỉ có trên một số loại node nhất định, tức là: các metric process-* chỉ có trên source processor node, các metric `suppression-emit-*` chỉ có trên các node thao tác suppression, các metric `emit-final-*` chỉ có trên các node aggregation theo cửa sổ (windowed aggregation), và các metric `record-e2e-latency-*` chỉ có trên source processor node và terminal node (node không có node kế tiếp). Ở terminal node, mọi record được xử lý trong cùng một batch được gán một thời điểm hoàn tất duy nhất, lấy ở cuối batch đó, nên các giá trị này là giới hạn trên của độ trễ thực tế của từng record, bị lệch lên tối đa bằng thời lượng của batch; đặc biệt, `record-e2e-latency-min` không phải giới hạn dưới cho bất kỳ record riêng lẻ nào. Mọi metric đều có mức ghi nhận `debug`, ngoại trừ các metric `record-e2e-latency-*` có mức ghi nhận `info`:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| bytes-consumed-total | Tổng số byte được một source processor node tiêu thụ. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |
| bytes-produced-total | Tổng số byte được một sink processor node produce. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |
| process-rate | Số record trung bình mỗi giây được một source processor node xử lý. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| process-total | Tổng số record được một source processor node xử lý mỗi giây. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| suppression-emit-rate | Tốc độ record được phát ra mỗi giây xuống phía dưới từ các node thao tác suppression. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| suppression-emit-total | Tổng số record đã được phát ra xuống phía dưới từ các node thao tác suppression. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| emit-final-latency-max | Độ trễ tối đa (ms) để phát ra record cuối cùng khi một record có thể được phát ra. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| emit-final-latency-avg | Độ trễ trung bình (ms) để phát ra record cuối cùng khi một record có thể được phát ra. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| emit-final-records-rate | Tốc độ record được phát ra mỗi giây khi record có thể được phát ra. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| emit-final-records-total | Tổng số record đã phát ra. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| record-e2e-latency-avg | Độ trễ đầu-cuối (end-to-end) trung bình (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| record-e2e-latency-max | Độ trễ đầu-cuối tối đa (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| record-e2e-latency-min | Độ trễ đầu-cuối tối thiểu (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-processor-node-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+) |
| records-consumed-total | Tổng số record được một source processor node tiêu thụ. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |
| records-produced-total | Tổng số record được một sink processor node produce. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |
| Idempotent-update-skip-rate | Số cập nhật idempotent bị bỏ qua trung bình mỗi giây. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |
| Idempotent-update-skip-total | Tổng số cập nhật bị bỏ qua. | kafka.streams:type=stream-topic-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),processor-node-id=([-.\w]+),topic=([-.\w]+) |

### Metrics của state store

Mọi metric sau đều có mức ghi nhận `debug`, ngoại trừ các metric `record-e2e-latency-*` có mức ghi nhận `trace`, và `num-open-iterators` cùng `num-keys` có mức ghi nhận `info`. Lưu ý rằng giá trị `store-scope` được chỉ định trong `StoreSupplier#metricsScope()` đối với state store tuỳ chỉnh của người dùng; với các state store có sẵn, hiện có:

  * `in-memory-state`
  * `in-memory-lru-state`
  * `in-memory-window-state`
  * `in-memory-suppression` (cho suppression buffer)
  * `rocksdb-state` (cho key-value store dựa trên RocksDB)
  * `rocksdb-window-state` (cho window store dựa trên RocksDB)
  * `rocksdb-session-state` (cho session store dựa trên RocksDB)

Các metric suppression-buffer-size-avg, suppression-buffer-size-max, suppression-buffer-count-avg và suppression-buffer-count-max chỉ có cho suppression buffer. Mọi metric khác đều không có cho suppression buffer.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| put-latency-avg | Thời gian thực thi put trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-latency-max | Thời gian thực thi put tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-if-absent-latency-avg | Thời gian thực thi put-if-absent trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-if-absent-latency-max | Thời gian thực thi put-if-absent tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| get-latency-avg | Thời gian thực thi get trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| get-latency-max | Thời gian thực thi get tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| delete-latency-avg | Thời gian thực thi delete trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| delete-latency-max | Thời gian thực thi delete tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-all-latency-avg | Thời gian thực thi put-all trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-all-latency-max | Thời gian thực thi put-all tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| all-latency-avg | Thời gian thực thi trung bình (ns), tính từ lúc tạo iterator tới lúc đóng. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| all-latency-max, from iterator create to close time. | Thời gian thực thi tối đa (ns) của thao tác all. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| range-latency-avg, from iterator create to close time. | Thời gian thực thi range trung bình (ns), tính từ lúc tạo iterator tới lúc đóng. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| range-latency-max, from iterator create to close time. | Thời gian thực thi range tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| prefix-scan-latency-avg | Thời gian thực thi prefix-scan trung bình (ns), tính từ lúc tạo iterator tới lúc đóng. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| prefix-scan-latency-max | Thời gian thực thi prefix-scan tối đa (ns), tính từ lúc tạo iterator tới lúc đóng. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| flush-latency-avg (deprecated) | Thời gian thực thi flush trung bình (ns). Deprecated: hãy dùng commit-latency-avg thay thế. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| flush-latency-max (deprecated) | Thời gian thực thi flush tối đa (ns). Deprecated: hãy dùng commit-latency-max thay thế. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| commit-latency-avg | Thời gian thực thi commit trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| commit-latency-max | Thời gian thực thi commit tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| restore-latency-avg | Thời gian thực thi restore trung bình (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| restore-latency-max | Thời gian thực thi restore tối đa (ns). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-rate | Tốc độ put trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-if-absent-rate | Tốc độ put-if-absent trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| get-rate | Tốc độ get trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| delete-rate | Tốc độ delete trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| put-all-rate | Tốc độ put-all trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| all-rate | Tốc độ thao tác all trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| range-rate | Tốc độ range trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| prefix-scan-rate | Tốc độ prefix-scan trung bình mỗi giây cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| flush-rate (deprecated) | Tốc độ flush trung bình cho store này. Deprecated: hãy dùng commit-rate thay thế. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| commit-rate | Tốc độ commit trung bình cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| restore-rate | Tốc độ restore trung bình cho store này. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| suppression-buffer-size-avg | Tổng kích thước trung bình (byte) của dữ liệu được đệm trong cửa sổ lấy mẫu. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),in-memory-suppression-id=([-.\w]+) |
| suppression-buffer-size-max | Tổng kích thước tối đa (byte) của dữ liệu được đệm trong cửa sổ lấy mẫu. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),in-memory-suppression-id=([-.\w]+) |
| suppression-buffer-count-avg | Số record trung bình được đệm trong cửa sổ lấy mẫu. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),in-memory-suppression-id=([-.\w]+) |
| suppression-buffer-count-max | Số record tối đa được đệm trong cửa sổ lấy mẫu. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),in-memory-suppression-id=([-.\w]+) |
| record-e2e-latency-avg | Độ trễ đầu-cuối (end-to-end) trung bình (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| record-e2e-latency-max | Độ trễ đầu-cuối tối đa (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| record-e2e-latency-min | Độ trễ đầu-cuối tối thiểu (ms) của một record, đo bằng cách so sánh timestamp của record với thời gian hệ thống lúc nó đã được node xử lý xong hoàn toàn. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-open-iterators | Số iterator hiện tại trên store đã được tạo nhưng chưa được đóng. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-keys | Số key hiện tại trong in-memory state store. Chỉ được báo cáo cho in-memory state store; không có cho store dựa trên RocksDB. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| iterator-duration-avg | Thời gian trung bình (ns) từ lúc tạo một iterator tới lúc đóng nó. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| iterator-duration-max | Thời gian tối đa (ns) từ lúc tạo một iterator tới lúc đóng nó. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| oldest-iterator-open-since-ms | Timestamp hệ thống (ms) lúc iterator cũ nhất còn mở được tạo. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |

### Metrics của RocksDB

Metrics của RocksDB được chia thành metric dựa trên thống kê (statistics-based) và metric dựa trên thuộc tính (properties-based). Loại thứ nhất được ghi nhận từ các số liệu thống kê mà một RocksDB state store thu thập, còn loại thứ hai được ghi nhận từ các thuộc tính mà RocksDB cung cấp. Số liệu thống kê do RocksDB thu thập cho các phép đo tích luỹ theo thời gian, ví dụ số byte đã ghi vào state store. Thuộc tính do RocksDB cung cấp cho các phép đo hiện tại, ví dụ lượng bộ nhớ đang được dùng. Lưu ý rằng `store-scope` cho các RocksDB state store có sẵn hiện gồm:

  * `rocksdb-state` (cho key-value store dựa trên RocksDB)
  * `rocksdb-window-state` (cho window store dựa trên RocksDB)
  * `rocksdb-session-state` (cho session store dựa trên RocksDB)

**Metrics RocksDB dựa trên thống kê:** Mọi metric dựa trên thống kê sau đều có mức ghi nhận `debug`, vì việc thu thập số liệu thống kê trong [RocksDB có thể ảnh hưởng tới hiệu năng](https://github.com/facebook/rocksdb/wiki/Statistics#stats-level-and-performance-costs). Metric dựa trên thống kê được thu thập mỗi phút từ các RocksDB state store. Nếu một state store gồm nhiều instance RocksDB, như trường hợp của WindowStore và SessionStore, mỗi metric báo cáo giá trị tổng hợp trên các instance RocksDB của state store đó.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| bytes-written-rate | Số byte trung bình được ghi mỗi giây vào RocksDB state store. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| bytes-written-total | Tổng số byte đã ghi vào RocksDB state store. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| bytes-read-rate | Số byte trung bình được đọc mỗi giây từ RocksDB state store. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| bytes-read-total | Tổng số byte đã đọc từ RocksDB state store. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-bytes-flushed-rate | Số byte trung bình được flush mỗi giây từ memtable xuống đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-bytes-flushed-total | Tổng số byte đã flush từ memtable xuống đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-hit-ratio | Tỷ lệ trúng (hit) memtable so với mọi lần tra cứu memtable. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-flush-time-avg | Thời lượng trung bình (ms) của các lần flush memtable xuống đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-flush-time-min | Thời lượng tối thiểu (ms) của các lần flush memtable xuống đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| memtable-flush-time-max | Thời lượng tối đa (ms) của các lần flush memtable xuống đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-data-hit-ratio | Tỷ lệ trúng block cache với data block so với mọi lần tra cứu data block trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-index-hit-ratio | Tỷ lệ trúng block cache với index block so với mọi lần tra cứu index block trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-filter-hit-ratio | Tỷ lệ trúng block cache với filter block so với mọi lần tra cứu filter block trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| write-stall-duration-avg | Thời lượng trung bình (ms) của các lần nghẽn ghi (write stall). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| write-stall-duration-total | Tổng thời lượng (ms) của các lần nghẽn ghi (write stall). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| bytes-read-compaction-rate | Số byte trung bình được đọc mỗi giây trong lúc compaction. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| bytes-written-compaction-rate | Số byte trung bình được ghi mỗi giây trong lúc compaction. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| compaction-time-avg | Thời lượng trung bình (ms) của các lần compaction trên đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| compaction-time-min | Thời lượng tối thiểu (ms) của các lần compaction trên đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| compaction-time-max | Thời lượng tối đa (ms) của các lần compaction trên đĩa. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| number-open-files | Metric này luôn trả về hằng số -1, vì counter NO_FILE_CLOSES của RocksDB đã bị loại bỏ từ RocksDB 9.7.3 | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| number-file-errors-total | Tổng số lỗi file đã xảy ra. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |

**Metrics RocksDB dựa trên thuộc tính:** Mọi metric dựa trên thuộc tính sau đều có mức ghi nhận `info` và được ghi nhận khi metric được truy cập. Nếu một state store gồm nhiều instance RocksDB, như trường hợp của WindowStore và SessionStore, mỗi metric báo cáo tổng trên mọi instance RocksDB của state store đó, ngoại trừ các metric block cache `block-cache-*`. Các metric block cache báo cáo tổng trên mọi instance RocksDB nếu mỗi instance dùng block cache riêng, và báo cáo giá trị ghi nhận từ chỉ một instance nếu một block cache duy nhất được dùng chung giữa mọi instance.

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| num-immutable-mem-table | Số immutable memtable chưa được flush. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| cur-size-active-mem-table | Kích thước xấp xỉ (byte) của active memtable. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| cur-size-all-mem-tables | Kích thước xấp xỉ (byte) của active memtable và các immutable memtable chưa flush. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| size-all-mem-tables | Kích thước xấp xỉ (byte) của active memtable, các immutable memtable chưa flush và các immutable memtable bị pin. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-entries-active-mem-table | Số mục trong active memtable. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-entries-imm-mem-tables | Số mục trong các immutable memtable chưa flush. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-deletes-active-mem-table | Số mục xoá trong active memtable. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-deletes-imm-mem-tables | Số mục xoá trong các immutable memtable chưa flush. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| mem-table-flush-pending | Metric này báo 1 nếu có một lần flush memtable đang chờ, ngược lại báo 0. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-running-flushes | Số lần flush đang chạy hiện tại. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| compaction-pending | Metric này báo 1 nếu có ít nhất một lần compaction đang chờ, ngược lại báo 0. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-running-compactions | Số lần compaction đang chạy hiện tại. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| estimate-pending-compaction-bytes | Tổng số byte ước tính mà compaction cần ghi lại trên đĩa để đưa mọi level xuống dưới kích thước mục tiêu (chỉ hợp lệ với level compaction). | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| total-sst-files-size | Tổng kích thước (byte) của mọi file SST. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| live-sst-files-size | Tổng kích thước (byte) của mọi file SST thuộc LSM tree mới nhất. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| num-live-versions | Số phiên bản còn sống của LSM tree. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-capacity | Dung lượng (byte) của block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-usage | Kích thước bộ nhớ (byte) của các mục nằm trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| block-cache-pinned-usage | Kích thước bộ nhớ (byte) của các mục đang bị pin trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| estimate-num-keys | Số key ước tính trong active memtable, các immutable memtable chưa flush và trong storage. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| estimate-table-readers-mem | Bộ nhớ ước tính (byte) dùng để đọc các bảng SST, không tính bộ nhớ dùng trong block cache. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |
| background-errors | Tổng số lỗi nền. | kafka.streams:type=stream-state-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),[store-scope]-id=([-.\w]+) |

### Metrics của record cache

Mọi metric sau đều có mức ghi nhận `debug`:

| Tên metric/thuộc tính | Mô tả | Mbean name |
|---|---|---|
| hit-ratio-avg | Tỷ lệ trúng cache trung bình, được định nghĩa là tỷ lệ số lần đọc trúng cache trên tổng số request đọc cache. | kafka.streams:type=stream-record-cache-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),record-cache-id=([-.\w]+) |
| hit-ratio-min | Tỷ lệ trúng cache tối thiểu. | kafka.streams:type=stream-record-cache-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),record-cache-id=([-.\w]+) |
| hit-ratio-max | Tỷ lệ trúng cache tối đa. | kafka.streams:type=stream-record-cache-metrics,thread-id=([-.\w]+),task-id=([-.\w]+),record-cache-id=([-.\w]+) |

## Giám sát share group

Tập metric sau có sẵn để giám sát share group:

| Tên metric/thuộc tính | Mbean name | Mô tả |
|---|---|---|
| TotalShareFetchRequestsPerSec | kafka.server:type=BrokerTopicMetrics,name=TotalShareFetchRequestsPerSec,topic=([-.\w]+) | Tốc độ fetch request mỗi giây. |
| FailedShareFetchRequestsPerSec | kafka.server:type=BrokerTopicMetrics,name=FailedShareFetchRequestsPerSec,topic=([-.\w]+) | Tốc độ share fetch request thất bại. |
| TotalShareAcknowledgementRequestsPerSec | kafka.server:type=BrokerTopicMetrics,name=TotalShareAcknowledgementRequestsPerSec,topic=([-.\w]+) | Tốc độ acknowledgement request mỗi giây. |
| FailedShareAcknowledgementRequestsPerSec | kafka.server:type=BrokerTopicMetrics,name=FailedShareAcknowledgementRequestsPerSec,topic=([-.\w]+) | Tốc độ share acknowledgement request thất bại. |
| RecordAcknowledgementsPerSec | kafka.server:type=ShareGroupMetrics,name=RecordAcknowledgementsPerSec,ackType={Accept\|Release\|Reject\|Renew} | Tốc độ record được xác nhận mỗi giây, theo từng loại xác nhận. |
| PartitionLoadTimeMs | kafka.server:type=ShareGroupMetrics,name=PartitionLoadTimeMs | Thời gian để nạp các share partition. |
| RequestTopicPartitionsFetchRatio | kafka.server:type=ShareGroupMetrics,name=RequestTopicPartitionsFetchRatio,group=([-.\w]+) | Tỷ lệ topic-partition được nhận (acquire) so với tổng số topic-partition trong share fetch request. |
| TopicPartitionsAcquireTimeMs | kafka.server:type=ShareGroupMetrics,name=TopicPartitionsAcquireTimeMs,group=([-.\w]+) | Thời gian đã trôi qua (mili giây) để nhận bất kỳ topic partition nào cho việc fetch. |
| AcquisitionLockTimeoutPerSec | kafka.server:type=SharePartitionMetrics,name=AcquisitionLockTimeoutPerSec,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Tốc độ các khoá nhận (acquisition lock) của record không được xác nhận trong khoảng timeout. |
| InFlightMessageCount | kafka.server:type=SharePartitionMetrics,name=InFlightMessageCount,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Số message đang dở (in-flight) của share partition. |
| InFlightBatchCount | kafka.server:type=SharePartitionMetrics,name=InFlightBatchCount,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Số batch đang dở (in-flight) của share partition. |
| InFlightBatchMessageCount | kafka.server:type=SharePartitionMetrics,name=InFlightBatchMessageCount,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Số message trong batch đang dở. |
| FetchLockTimeMs | kafka.server:type=SharePartitionMetrics,name=FetchLockTimeMs,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Thời gian đã trôi qua (mili giây) trong khi một share partition bị giữ khoá để fetch message. |
| FetchLockRatio | kafka.server:type=SharePartitionMetrics,name=FetchLockRatio,group=([-.\w]+),topic=([-.\w]+),partition=([0-9]+) | Tỷ lệ thời gian share partition bị giữ khoá. |
| ShareSessionEvictionsPerSec | kafka.server:type=ShareSessionCache,name=ShareSessionEvictionsPerSec | Tốc độ loại bỏ (eviction) share session mỗi giây. |
| SharePartitionsCount | kafka.server:type=ShareSessionCache,name=SharePartitionsCount | Số share partition được cache. |
| ShareSessionsCount | kafka.server:type=ShareSessionCache,name=ShareSessionsCount | Số share session được cache. |
| NumDelayedOperations (ShareFetch) | kafka.server:type=DelayedOperationPurgatory,name=NumDelayedOperations,delayedOperation=ShareFetch | Số thao tác bị trì hoãn trong share fetch purgatory. |
| PurgatorySize (ShareFetch) | kafka.server:type=DelayedOperationPurgatory,name=PurgatorySize,delayedOperation=ShareFetch | Số request đang chờ trong share fetch purgatory. Giá trị này cao nếu share consumer dùng giá trị lớn cho fetch.wait.max.ms. |
| ExpiresPerSec | kafka.server:type=DelayedShareFetchMetrics,name=ExpiresPerSec | Tốc độ thao tác share fetch bị trì hoãn đã hết hạn mỗi giây. |

### Metrics của coordinator

| Tên metric/thuộc tính | Mbean name | Mô tả |
|---|---|---|
| group-count | kafka.server:type=group-coordinator-metrics,name=group-count,protocol=share | Tổng số share group được group coordinator quản lý. |
| share-group-rebalance-rate | kafka.server:type=group-coordinator-metrics,name=share-group-rebalance-rate | Tổng số lần rebalance của share group. |
| share-group-rebalance-count | kafka.server:type=group-coordinator-metrics,name=share-group-rebalance-count | Tổng số lần rebalance của share group. |
| group-count | kafka.server:type=group-coordinator-metrics,name=group-count,protocol=share | Tổng số share group được group coordinator quản lý. |
| partition-load-time-max | kafka.server:type=share-coordinator-metrics,name=partition-load-time-max | Thời gian tối đa (mili giây) để nạp trạng thái share-group từ các partition trạng thái share-group. |
| partition-load-time-avg | kafka.server:type=share-coordinator-metrics,name=partition-load-time-avg | Thời gian trung bình (mili giây) để nạp trạng thái share-group từ các partition trạng thái share-group. |
| thread-idle-ratio-min | kafka.server:type=share-coordinator-metrics,name=thread-idle-ratio-min | Tỷ lệ thời gian tối thiểu thread share coordinator nhàn rỗi. |
| thread-idle-ratio-avg | kafka.server:type=share-coordinator-metrics,name=thread-idle-ratio-avg | Tỷ lệ thời gian trung bình thread share coordinator nhàn rỗi. |
| write-rate | kafka.server:type=share-coordinator-metrics,name=write-rate | Số lần gọi ghi trạng thái share-group mỗi giây. |
| write-total | kafka.server:type=share-coordinator-metrics,name=write-total | Tổng số lần gọi ghi trạng thái share-group. |
| write-latency-avg | kafka.server:type=share-coordinator-metrics,name=write-latency-avg | Thời gian trung bình cho một lần gọi ghi trạng thái share-group, bao gồm thời gian ghi vào topic trạng thái share-group. |
| write-latency-max | kafka.server:type=share-coordinator-metrics,name=write-latency-max | Thời gian tối đa cho một lần gọi ghi trạng thái share-group, bao gồm thời gian ghi vào topic trạng thái share-group. |
| num-partitions | kafka.server:type=share-coordinator-metrics,name=num-partitions,state={loading\|active\|failed} | Số partition trong topic share-state theo từng trạng thái. |
| last-pruned-offset | kafka.server:type=share-coordinator-metrics,name=last-pruned-offset,topic=([-.\w]+),partition=([0-9]+) | Offset tại đó topic trạng thái share-group được cắt tỉa (prune) lần gần nhất. |
| batch-buffer-cache-size-bytes | kafka.server:type=share-coordinator-metrics,name=batch-buffer-cache-size-bytes | Tổng kích thước (byte) của các append buffer hiện đang được giữ trong cache của share coordinator |
| batch-buffer-cache-discard-count | kafka.server:type=share-coordinator-metrics,name=batch-buffer-cache-discard-count | Tổng số append buffer quá khổ bị huỷ khi giải phóng |

### Metrics phía client

Các metric sau có sẵn trên các instance share consumer:

| Tên metric/thuộc tính | Mbean name | Mô tả |
|---|---|---|
| last-poll-seconds-ago | kafka.consumer:type=consumer-share-metrics,name=last-poll-seconds-ago,client-id=([-.\w]+) | Số giây kể từ lần gọi poll() gần nhất. |
| time-between-poll-avg | kafka.consumer:type=consumer-share-metrics,name=time-between-poll-avg,client-id=([-.\w]+) | Độ trễ trung bình (mili giây) giữa các lần gọi poll(). |
| time-between-poll-max | kafka.consumer:type=consumer-share-metrics,name=time-between-poll-max,client-id=([-.\w]+) | Độ trễ tối đa (mili giây) giữa các lần gọi poll(). |
| poll-idle-ratio-avg | kafka.consumer:type=consumer-share-metrics,name=poll-idle-ratio-avg,client-id=([-.\w]+) | Tỷ lệ thời gian trung bình poll() của consumer nhàn rỗi, so với thời gian chờ code người dùng xử lý record. |
| heartbeat-response-time-max | kafka.consumer:type=consumer-share-coordinator-metrics,name=heartbeat-response-time-max,client-id=([-.\w]+) | Thời gian tối đa (mili giây) để nhận response cho một heartbeat request. |
| heartbeat-rate | kafka.consumer:type=consumer-share-coordinator-metrics,name=heartbeat-rate,client-id=([-.\w]+) | Số heartbeat mỗi giây. |
| heartbeat-total | kafka.consumer:type=consumer-share-coordinator-metrics,name=heartbeat-total,client-id=([-.\w]+) | Tổng số heartbeat. |
| last-heartbeat-seconds-ago | kafka.consumer:type=consumer-share-coordinator-metrics,name=last-heartbeat-seconds-ago,client-id=([-.\w]+) | Số giây kể từ lần gửi heartbeat tới coordinator gần nhất. |
| rebalance-total | kafka.consumer:type=consumer-share-coordinator-metrics,name=rebalance-total,client-id=([-.\w]+) | Tổng số lần rebalance của share group. |
| rebalance-rate-per-hour | kafka.consumer:type=consumer-share-coordinator-metrics,name=rebalance-rate-per-hour,client-id=([-.\w]+) | Số event rebalance của share group mỗi giờ. |
| fetch-size-avg | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-size-avg,client-id=([-.\w]+) | Số byte trung bình được fetch trong mỗi request. |
| fetch-size-max | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-size-max,client-id=([-.\w]+) | Số byte tối đa được fetch trong mỗi request. |
| records-per-request-avg | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=records-per-request-avg,client-id=([-.\w]+) | Số record trung bình trong mỗi request. |
| records-per-request-max | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=records-per-request-max,client-id=([-.\w]+) | Số record tối đa trong một request. |
| bytes-consumed-rate | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=bytes-consumed-rate,client-id=([-.\w]+) | Số byte trung bình được tiêu thụ mỗi giây. |
| bytes-consumed-total | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=bytes-consumed-total,client-id=([-.\w]+) | Tổng số byte đã tiêu thụ. |
| records-consumed-rate | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=records-consumed-rate,client-id=([-.\w]+) | Số record trung bình được fetch mỗi giây. |
| records-consumed-total | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=records-consumed-total,client-id=([-.\w]+) | Tổng số record đã fetch. |
| acknowledgements-send-rate | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=acknowledgements-send-rate,client-id=([-.\w]+) | Số lần xác nhận record trung bình được gửi mỗi giây. |
| acknowledgements-send-total | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=acknowledgements-send-total,client-id=([-.\w]+) | Tổng số lần xác nhận record đã gửi. |
| acknowledgements-error-rate | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=acknowledgements-error-rate,client-id=([-.\w]+) | Số lần xác nhận record gặp lỗi trung bình mỗi giây. |
| acknowledgements-error-total | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=acknowledgements-error-total,client-id=([-.\w]+) | Tổng số lần xác nhận record gặp lỗi. |
| fetch-latency-avg | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-latency-avg,client-id=([-.\w]+) | Thời gian trung bình cho một fetch request. |
| fetch-latency-max | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-latency-max,client-id=([-.\w]+) | Thời gian tối đa cho bất kỳ fetch request nào. |
| fetch-rate | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-rate,client-id=([-.\w]+) | Số fetch request mỗi giây. |
| fetch-total | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-total,client-id=([-.\w]+) | Tổng số fetch request. |
| fetch-throttle-time-avg | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-throttle-time-avg,client-id=([-.\w]+) | Thời gian throttle trung bình (mili giây). |
| fetch-throttle-time-max | kafka.consumer:type=consumer-share-fetch-manager-metrics,name=fetch-throttle-time-max,client-id=([-.\w]+) | Thời gian throttle tối đa (mili giây). |

## Khác

Chúng tôi khuyến nghị giám sát thời gian GC và các số liệu khác, cùng nhiều số liệu server như mức sử dụng CPU, thời gian phục vụ I/O, v.v. Ở phía client, chúng tôi khuyến nghị giám sát tốc độ message/byte (toàn cục và theo từng topic), tốc độ/kích thước/thời gian request; và ở phía consumer, độ trễ (lag) tối đa tính theo message trên mọi partition, cùng tốc độ fetch request tối thiểu. Để một consumer theo kịp, lag tối đa cần nhỏ hơn một ngưỡng và tốc độ fetch tối thiểu cần lớn hơn 0.

---

Trang trước: [Phần cứng và hệ điều hành](06-hardware-and-os.md) · Trang tiếp theo: [KRaft](08-kraft.md)
