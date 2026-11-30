# Phần cứng và hệ điều hành (Hardware and OS)

> Khuyến nghị về phần cứng, hệ điều hành, đĩa và hệ thống file cho Kafka.
>
> Nguồn: <https://kafka.apache.org/44/operations/hardware-and-os/> (Apache Kafka 4.4, Apache License 2.0)

Chúng tôi đang dùng các máy Intel Xeon hai CPU lõi tứ (dual quad-core) với 24GB bộ nhớ.

Bạn cần đủ bộ nhớ để đệm cho các reader và writer đang hoạt động. Bạn có thể ước tính nhanh nhu cầu bộ nhớ bằng cách giả định muốn đệm được trong 30 giây, và tính nhu cầu bộ nhớ là write_throughput*30.

Throughput của đĩa rất quan trọng. Chúng tôi có 8 ổ SATA 7200 rpm. Nói chung, throughput của đĩa là nút thắt cổ chai về hiệu năng, và càng nhiều đĩa càng tốt. Tuỳ vào cách bạn cấu hình hành vi flush, bạn có thể được hưởng lợi hoặc không từ các ổ đĩa đắt tiền hơn (nếu bạn ép flush thường xuyên thì các ổ SAS có RPM cao hơn có thể tốt hơn).

## Hệ điều hành (OS)

Kafka nên chạy tốt trên mọi hệ thống unix, và đã được kiểm thử trên Linux và Solaris.

Chúng tôi đã thấy một vài vấn đề khi chạy trên Windows, và Windows hiện không phải nền tảng được hỗ trợ tốt, dù chúng tôi rất sẵn lòng thay đổi điều đó.

Nhiều khả năng không cần tinh chỉnh nhiều ở cấp hệ điều hành, nhưng có ba cấu hình cấp hệ điều hành có thể quan trọng:

  * Giới hạn file descriptor: Kafka dùng file descriptor cho các log segment và các kết nối đang mở. Nếu một broker host nhiều partition, hãy lưu ý rằng broker cần ít nhất (number_of_partitions)*(partition_size/segment_size) file descriptor để theo dõi mọi log segment, cộng thêm số kết nối mà broker tạo ra. Chúng tôi khuyến nghị cho phép ít nhất 100000 file descriptor cho các process broker làm điểm khởi đầu. Lưu ý: Hàm mmap() thêm một tham chiếu phụ tới file gắn với file descriptor fildes, và tham chiếu này không bị gỡ bỏ bởi lần close() sau đó trên file descriptor đó. Tham chiếu này chỉ bị gỡ bỏ khi không còn ánh xạ nào tới file.
  * Kích thước socket buffer tối đa: có thể tăng để cho phép truyền dữ liệu hiệu năng cao giữa các datacenter, như [mô tả tại đây](https://www.psc.edu/index.php/networking/641-tcp-tune).
  * Số vùng ánh xạ bộ nhớ (memory map area) tối đa mà một process có thể có (còn gọi là vm.max_map_count). [Xem tài liệu Linux kernel](https://kernel.org/doc/Documentation/sysctl/vm.txt). Bạn nên để ý thuộc tính cấp hệ điều hành này khi cân nhắc số partition tối đa mà một broker có thể có. Mặc định, trên nhiều hệ thống Linux, giá trị vm.max_map_count vào khoảng 65535. Mỗi log segment, được cấp phát theo partition, cần một cặp file index/timeindex, và mỗi file này tiêu tốn 1 vùng map. Nói cách khác, mỗi log segment dùng 2 vùng map. Do đó, mỗi partition cần tối thiểu 2 vùng map, miễn là nó chỉ host một log segment. Tức là, tạo 50000 partition trên một broker sẽ dẫn tới cấp phát 100000 vùng map, và nhiều khả năng gây crash broker với OutOfMemoryError (Map failed) trên một hệ thống có vm.max_map_count mặc định. Lưu ý rằng số log segment trên mỗi partition thay đổi tuỳ theo kích thước segment, cường độ tải, chính sách lưu giữ, và nói chung thường nhiều hơn một.


## Đĩa và hệ thống file

Chúng tôi khuyến nghị dùng nhiều ổ đĩa để có throughput tốt, và không dùng chung ổ đĩa chứa dữ liệu Kafka với log ứng dụng hay hoạt động hệ thống file khác của hệ điều hành, để đảm bảo độ trễ tốt. Bạn có thể ghép các ổ đĩa này thành RAID thành một volume duy nhất, hoặc format và mount mỗi ổ đĩa thành một thư mục riêng. Vì Kafka có replication, sự dư thừa mà RAID cung cấp cũng có thể được cung cấp ở cấp ứng dụng. Lựa chọn này có nhiều sự đánh đổi.

Nếu bạn cấu hình nhiều thư mục dữ liệu, partition sẽ được phân xoay vòng (round-robin) cho các thư mục dữ liệu. Mỗi partition sẽ nằm trọn trong một thư mục dữ liệu. Nếu dữ liệu không được cân bằng tốt giữa các partition, điều này có thể dẫn tới mất cân bằng tải giữa các đĩa.

RAID có thể cân bằng tải giữa các đĩa tốt hơn (dù không phải lúc nào cũng vậy), vì nó cân bằng tải ở cấp thấp hơn. Nhược điểm chính của RAID là nó thường làm giảm mạnh hiệu năng throughput ghi và giảm dung lượng đĩa khả dụng.

Một lợi ích tiềm năng khác của RAID là khả năng chịu được hỏng đĩa. Tuy nhiên, kinh nghiệm của chúng tôi là việc dựng lại (rebuild) mảng RAID tốn I/O đến mức thực chất làm server tê liệt, nên điều này không thực sự cải thiện nhiều tính sẵn sàng.

## Quản lý flush: ứng dụng hay hệ điều hành

Kafka luôn ghi ngay mọi dữ liệu vào hệ thống file, và hỗ trợ cấu hình chính sách flush, điều khiển khi nào dữ liệu bị ép ra khỏi cache của hệ điều hành và xuống đĩa bằng thao tác flush. Chính sách flush này có thể được điều khiển để ép dữ liệu xuống đĩa sau một khoảng thời gian, hoặc sau khi một số lượng message nhất định đã được ghi. Có nhiều lựa chọn cho cấu hình này.

Rốt cuộc Kafka phải gọi fsync để biết dữ liệu đã được flush. Khi phục hồi sau crash, với mọi log segment không biết là đã được fsync, Kafka sẽ kiểm tra tính toàn vẹn của từng message bằng cách kiểm tra CRC, và cũng dựng lại file offset index đi kèm, như một phần của quá trình phục hồi chạy khi khởi động.

Lưu ý rằng độ bền trong Kafka không đòi hỏi đồng bộ dữ liệu xuống đĩa, vì một node bị lỗi luôn có thể phục hồi từ các replica của nó.

Chúng tôi khuyến nghị dùng thiết lập flush mặc định, vốn tắt hoàn toàn fsync ở cấp ứng dụng. Điều này có nghĩa là dựa vào việc flush nền của hệ điều hành và việc flush nền của chính Kafka. Cách này mang lại điều tốt nhất cho hầu hết các trường hợp sử dụng: không có tham số nào phải tinh chỉnh, throughput và độ trễ rất tốt, và đảm bảo phục hồi đầy đủ. Nói chung, chúng tôi cho rằng các đảm bảo mà replication cung cấp mạnh hơn việc đồng bộ xuống đĩa local; tuy nhiên những người quá thận trọng vẫn có thể muốn có cả hai, và các chính sách fsync cấp ứng dụng vẫn được hỗ trợ.

Nhược điểm của việc dùng thiết lập flush cấp ứng dụng là cách sử dụng đĩa kém hiệu quả hơn (nó cho hệ điều hành ít tự do hơn để sắp xếp lại các lần ghi), và có thể gây độ trễ, vì fsync trong hầu hết các hệ thống file Linux chặn việc ghi vào file, trong khi flush nền dùng khoá ở mức trang (page) chi tiết hơn nhiều.

Nói chung bạn không cần tinh chỉnh cấp thấp gì cho hệ thống file, nhưng trong vài phần tiếp theo, chúng tôi sẽ điểm qua một số điều phòng khi hữu ích.

## Hiểu hành vi flush của Linux

Trên Linux, dữ liệu ghi vào hệ thống file được giữ trong [pagecache](https://en.wikipedia.org/wiki/Page_cache) cho đến khi buộc phải ghi ra đĩa (do fsync cấp ứng dụng hoặc chính sách flush của hệ điều hành). Việc flush dữ liệu được thực hiện bởi một tập thread nền gọi là pdflush (hoặc ở các kernel sau 2.6.32 là "flusher thread").

Pdflush có một chính sách có thể cấu hình, điều khiển lượng dữ liệu "bẩn" (dirty) có thể giữ trong cache và trong bao lâu trước khi phải ghi lại xuống đĩa. Chính sách này được mô tả [tại đây](https://web.archive.org/web/20160518040713/http://www.westnet.com/~gsmith/content/linux-pdflush.htm). Khi pdflush không theo kịp tốc độ dữ liệu được ghi, cuối cùng nó sẽ khiến process đang ghi bị chặn, gây độ trễ cho các lần ghi để làm chậm việc tích luỹ dữ liệu.

Bạn có thể xem trạng thái hiện tại của việc sử dụng bộ nhớ hệ điều hành bằng cách chạy:

```bash
$ cat /proc/meminfo
```

Ý nghĩa của các giá trị này được mô tả trong link ở trên.

Dùng pagecache có nhiều ưu điểm so với cache trong process để lưu dữ liệu sẽ được ghi ra đĩa:

  * I/O scheduler sẽ gom các lần ghi nhỏ liên tiếp thành các lần ghi vật lý lớn hơn, cải thiện throughput.
  * I/O scheduler sẽ cố sắp xếp lại thứ tự các lần ghi để giảm thiểu việc di chuyển đầu đọc đĩa, cải thiện throughput.
  * Nó tự động dùng toàn bộ bộ nhớ trống trên máy.


## Chọn hệ thống file

Kafka dùng các file thông thường trên đĩa, vì vậy nó không phụ thuộc cứng vào một hệ thống file cụ thể. Tuy nhiên, hai hệ thống file được dùng nhiều nhất là EXT4 và XFS. Trước đây EXT4 được dùng nhiều hơn, nhưng những cải tiến gần đây của hệ thống file XFS cho thấy nó có đặc tính hiệu năng tốt hơn với workload của Kafka, mà không ảnh hưởng tới tính ổn định.

Thử nghiệm so sánh được thực hiện trên một cluster có tải message đáng kể, dùng nhiều tuỳ chọn tạo và mount hệ thống file khác nhau. Metric chính trong Kafka được theo dõi là "Request Local Time", cho biết thời gian các thao tác append mất bao lâu. XFS cho thời gian local tốt hơn nhiều (160ms so với hơn 250ms của cấu hình EXT4 tốt nhất), cũng như thời gian chờ trung bình thấp hơn. Hiệu năng XFS cũng cho thấy hiệu năng đĩa ít biến động hơn.

### Ghi chú chung về hệ thống file

Với mọi hệ thống file dùng cho thư mục dữ liệu, trên hệ thống Linux, nên dùng các tuỳ chọn sau khi mount:

  * noatime: Tuỳ chọn này tắt việc cập nhật thuộc tính atime (thời điểm truy cập cuối) của file khi file được đọc. Điều này có thể loại bỏ một lượng đáng kể các lần ghi hệ thống file, đặc biệt trong trường hợp các consumer đang bootstrap. Kafka hoàn toàn không dựa vào thuộc tính atime, nên tắt nó là an toàn.



### Ghi chú về XFS

Hệ thống file XFS có rất nhiều cơ chế tự tinh chỉnh, nên không cần thay đổi gì ở thiết lập mặc định, cả lúc tạo hệ thống file lẫn lúc mount. Các tham số tinh chỉnh duy nhất đáng cân nhắc là:

  * largeio: Ảnh hưởng tới kích thước I/O ưu tiên được lời gọi stat báo cáo. Dù điều này có thể cho phép hiệu năng cao hơn với các lần ghi đĩa lớn, trên thực tế nó có rất ít hoặc không có tác động tới hiệu năng.
  * nobarrier: Với các thiết bị bên dưới có cache được pin dự phòng (battery-backed cache), tuỳ chọn này có thể tăng thêm một chút hiệu năng bằng cách tắt các lần flush ghi định kỳ. Tuy nhiên, nếu thiết bị bên dưới hoạt động đúng chuẩn, nó sẽ báo với hệ thống file rằng nó không cần flush, và tuỳ chọn này sẽ không có tác dụng.



### Ghi chú về EXT4

EXT4 là một lựa chọn hệ thống file dùng được cho thư mục dữ liệu Kafka, tuy nhiên để tận dụng tối đa hiệu năng, cần điều chỉnh một số tuỳ chọn mount. Ngoài ra, các tuỳ chọn này nói chung không an toàn trong kịch bản lỗi, và sẽ dẫn tới mất và hỏng dữ liệu nhiều hơn rất nhiều. Với lỗi của một broker đơn lẻ, đây không phải vấn đề lớn, vì có thể xoá sạch đĩa và dựng lại các replica từ cluster. Trong kịch bản nhiều lỗi cùng lúc, như mất điện, điều này có thể đồng nghĩa với hỏng hệ thống file bên dưới (và do đó hỏng dữ liệu), không dễ phục hồi. Có thể điều chỉnh các tuỳ chọn sau:

  * data=writeback: Ext4 mặc định dùng data=ordered, áp đặt thứ tự chặt chẽ cho một số lần ghi. Kafka không cần thứ tự này vì nó phục hồi dữ liệu rất cẩn thận trên mọi log chưa flush. Thiết lập này gỡ bỏ ràng buộc thứ tự và dường như giảm đáng kể độ trễ.
  * Tắt journaling: Journaling là một sự đánh đổi: nó giúp khởi động lại nhanh hơn sau khi server crash, nhưng đưa vào rất nhiều khoá bổ sung, làm hiệu năng ghi kém ổn định hơn. Những ai không quan tâm tới thời gian khởi động lại và muốn giảm một nguồn chính gây đột biến độ trễ ghi có thể tắt hoàn toàn journaling.
  * commit=num_secs: Tinh chỉnh tần suất ext4 commit vào metadata journal. Đặt giá trị thấp hơn sẽ giảm lượng dữ liệu chưa flush bị mất khi crash. Đặt giá trị cao hơn sẽ cải thiện throughput.
  * nobh: Thiết lập này điều khiển các đảm bảo thứ tự bổ sung khi dùng chế độ data=writeback. Nó nên an toàn với Kafka vì chúng tôi không phụ thuộc vào thứ tự ghi, và nó cải thiện throughput lẫn độ trễ.
  * delalloc: Cấp phát trễ (delayed allocation) nghĩa là hệ thống file tránh cấp phát bất kỳ block nào cho đến khi lần ghi vật lý xảy ra. Điều này cho phép ext4 cấp phát một extent lớn thay vì các trang nhỏ hơn, và giúp đảm bảo dữ liệu được ghi tuần tự. Tính năng này rất tốt cho throughput. Nó dường như có dùng một số khoá trong hệ thống file, làm tăng thêm chút biến động độ trễ.
  * fast_commit: Được thêm vào từ Linux 5.10, [fast_commit](https://lwn.net/Articles/842385/) là một phương pháp journaling nhẹ hơn, có thể dùng với chế độ journaling data=ordered. Bật nó dường như giảm đáng kể độ trễ.


## Thay đĩa của KRaft controller

Khi Kafka được cấu hình dùng KRaft, các controller lưu metadata của cluster trong thư mục chỉ định bởi `metadata.log.dir` — hoặc thư mục log đầu tiên, nếu `metadata.log.dir` không được cấu hình. Xem tài liệu của `metadata.log.dir` để biết chi tiết.

Nếu dữ liệu trong thư mục metadata của cluster bị mất, do phần cứng hỏng hoặc phần cứng cần được thay, cần cẩn thận khi chuẩn bị node controller mới. Node controller mới không nên được format và khởi động cho đến khi đa số controller đã có toàn bộ dữ liệu đã commit. Để xác định đa số controller đã có dữ liệu đã commit hay chưa, chạy công cụ kafka-metadata-quorum.sh để mô tả trạng thái replication:

```bash
$ bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --replication
NodeId	DirectoryId           	LogEndOffset	Lag	LastFetchTimestamp	LastCaughtUpTimestamp	Status
1     	dDo1k_pRSD-VmReEpu383g	966         	0  	1732367153528     	1732367153528        	Leader
2     	wQWaQMJYpcifUPMBGeRHqg	966         	0  	1732367153304     	1732367153304        	Observer
...     ...             ...     ...                     ...                     ...
```

Kiểm tra và chờ cho đến khi `Lag` nhỏ đối với đa số controller. Nếu end offset của leader không tăng, bạn có thể chờ cho đến khi lag bằng 0 đối với đa số; ngược lại, bạn có thể chọn end offset mới nhất của leader và chờ cho đến khi mọi replica đạt tới nó. Kiểm tra và chờ cho đến khi `LastFetchTimestamp` và `LastCaughtUpTimestamp` gần nhau đối với đa số controller. Lúc này, việc format thư mục metadata log của controller đã an toàn hơn. Có thể làm việc này bằng lệnh kafka-storage.sh.

```bash
$ bin/kafka-storage.sh format --cluster-id uuid --config config/server.properties
```

Lệnh `bin/kafka-storage.sh format` ở trên có thể thất bại với thông báo kiểu `Log directory ... is already formatted`. Điều này có thể xảy ra khi dùng chế độ combined và chỉ thư mục metadata log bị mất, các thư mục khác thì không. Trong trường hợp đó, và chỉ trong trường hợp đó, bạn mới có thể chạy lệnh `bin/kafka-storage.sh format` với tuỳ chọn `--ignore-formatted`.

Khởi động KRaft controller sau khi format các thư mục log.

```bash
$ bin/kafka-server-start.sh config/server.properties
```

---

Trang trước: [Phiên bản Java](05-java-version.md) · Trang tiếp theo: [Giám sát](07-monitoring.md)
