# Thiết kế (Design)

> Thiết kế kiến trúc của Kafka và các nguyên tắc đằng sau những tính năng cốt lõi của nó.
>
> Nguồn: <https://kafka.apache.org/44/design/design/> (Apache Kafka 4.4, Apache License 2.0)

## Động lực (Motivation)

Chúng tôi thiết kế Kafka để có thể đóng vai trò một nền tảng hợp nhất, xử lý mọi luồng dữ liệu thời gian thực (real-time data feed) mà một công ty lớn có thể có. Để làm được điều này, chúng tôi phải cân nhắc một tập trường hợp sử dụng khá rộng.

Nó phải có throughput cao để hỗ trợ các luồng sự kiện khối lượng lớn, như tổng hợp log thời gian thực.

Nó cần xử lý êm các lượng dữ liệu tồn đọng (backlog) lớn để hỗ trợ việc nạp dữ liệu định kỳ từ các hệ thống offline.

Điều đó cũng có nghĩa là hệ thống phải giao dữ liệu với độ trễ thấp để đáp ứng các trường hợp messaging truyền thống hơn.

Chúng tôi muốn hỗ trợ xử lý các luồng này theo cách phân vùng (partitioned), phân tán và thời gian thực, để tạo ra các luồng mới được dẫn xuất. Điều này dẫn tới mô hình partitioning và consumer của chúng tôi.

Cuối cùng, trong trường hợp luồng dữ liệu được đưa vào các hệ thống dữ liệu khác để phục vụ, chúng tôi biết hệ thống phải đảm bảo khả năng chịu lỗi khi có máy hỏng.

Việc hỗ trợ các trường hợp này dẫn chúng tôi tới một thiết kế có nhiều yếu tố đặc thù, giống một database log hơn là một hệ thống messaging truyền thống. Chúng tôi sẽ phác thảo một số yếu tố của thiết kế trong các phần sau.

## Lưu trữ bền vững (Persistence)

### Đừng sợ hệ thống file!

Kafka dựa rất nhiều vào hệ thống file để lưu trữ và cache message. Có một nhận thức phổ biến rằng "đĩa thì chậm", khiến người ta nghi ngờ rằng một cấu trúc lưu trữ bền vững có thể đạt hiệu năng cạnh tranh. Thực tế, đĩa vừa chậm hơn rất nhiều vừa nhanh hơn rất nhiều so với người ta nghĩ, tuỳ vào cách sử dụng; và một cấu trúc đĩa được thiết kế đúng thường có thể nhanh ngang mạng.

Điều then chốt về hiệu năng đĩa là throughput của ổ cứng đã ngày càng tách xa độ trễ của thao tác seek trên đĩa trong thập kỷ qua. Kết quả là hiệu năng ghi tuần tự (linear write) trên cấu hình [JBOD](https://en.wikipedia.org/wiki/Non-RAID_drive_architectures) với sáu ổ SATA 7200rpm dạng mảng RAID-5 vào khoảng 600MB/giây, nhưng hiệu năng ghi ngẫu nhiên chỉ khoảng 100kB/giây — chênh lệch hơn 6000 lần. Đọc và ghi tuần tự là kiểu truy cập dễ dự đoán nhất, và được hệ điều hành tối ưu rất mạnh. Một hệ điều hành hiện đại cung cấp các kỹ thuật read-ahead và write-behind, tải trước dữ liệu theo các khối lớn và gom các lần ghi logic nhỏ thành các lần ghi vật lý lớn. Có thể tìm thảo luận sâu hơn về vấn đề này trong [bài báo trên ACM Queue](https://queue.acm.org/detail.cfm?id=1563874); họ thực sự phát hiện rằng [truy cập đĩa tuần tự trong một số trường hợp có thể nhanh hơn truy cập bộ nhớ ngẫu nhiên!](https://deliveryimages.acm.org/10.1145/1570000/1563874/jacobs3.jpg)

Để bù cho sự chênh lệch hiệu năng này, các hệ điều hành hiện đại ngày càng tận dụng mạnh bộ nhớ chính để cache đĩa. Một hệ điều hành hiện đại sẵn sàng dành _toàn bộ_ bộ nhớ trống cho việc cache đĩa, với rất ít thiệt hại hiệu năng khi bộ nhớ cần được thu hồi. Mọi lần đọc và ghi đĩa đều đi qua cache hợp nhất này. Tính năng này không dễ tắt nếu không dùng direct I/O, nên ngay cả khi một process tự duy trì cache dữ liệu trong process, dữ liệu này nhiều khả năng sẽ bị lặp lại trong pagecache của hệ điều hành, thực chất là lưu mọi thứ hai lần.

Hơn nữa, chúng tôi xây dựng trên JVM, và bất kỳ ai từng làm việc với việc sử dụng bộ nhớ trong Java đều biết hai điều:

1. Overhead bộ nhớ của object rất cao, thường làm kích thước dữ liệu lưu trữ tăng gấp đôi (hoặc tệ hơn).
2. Garbage collection của Java ngày càng rắc rối và chậm khi dữ liệu trong heap tăng lên.

Do các yếu tố này, dùng hệ thống file và dựa vào pagecache tốt hơn so với duy trì một cache trong bộ nhớ hay cấu trúc khác — ít nhất chúng tôi gấp đôi lượng cache khả dụng nhờ tự động dùng được toàn bộ bộ nhớ trống, và có thể gấp đôi lần nữa nhờ lưu một cấu trúc byte gọn thay vì các object riêng lẻ. Làm vậy cho ra một cache lên tới 28-30GB trên máy 32GB mà không bị ảnh hưởng bởi GC. Hơn nữa, cache này vẫn "nóng" (warm) ngay cả khi dịch vụ khởi động lại, trong khi cache trong process sẽ cần được dựng lại trong bộ nhớ (với cache 10GB có thể mất 10 phút), hoặc phải bắt đầu với cache hoàn toàn "lạnh" (nghĩa là hiệu năng ban đầu rất tệ). Điều này cũng đơn giản hoá code rất nhiều, vì toàn bộ logic duy trì tính nhất quán giữa cache và hệ thống file giờ nằm trong hệ điều hành — thứ thường làm việc này hiệu quả và chính xác hơn các nỗ lực tự làm trong process. Nếu việc dùng đĩa của bạn thiên về đọc tuần tự, thì read-ahead thực chất đang nạp sẵn dữ liệu hữu ích vào cache này ở mỗi lần đọc đĩa.

Điều này gợi ý một thiết kế rất đơn giản: thay vì giữ càng nhiều càng tốt trong bộ nhớ rồi hối hả flush tất cả ra hệ thống file khi hết chỗ, chúng tôi làm ngược lại. Mọi dữ liệu được ghi ngay vào một log bền vững trên hệ thống file mà không nhất thiết phải flush xuống đĩa. Thực chất, điều này chỉ có nghĩa là dữ liệu được chuyển vào pagecache của kernel.

Phong cách thiết kế lấy pagecache làm trung tâm này được mô tả trong một [bài viết](https://varnish-cache.org/wiki/ArchitectNotes) về thiết kế của Varnish (kèm theo một liều kiêu ngạo vừa phải).

### Thời gian hằng số là đủ

Cấu trúc dữ liệu bền vững dùng trong các hệ thống messaging thường là một hàng đợi riêng cho mỗi consumer, kèm một BTree hoặc cấu trúc dữ liệu truy cập ngẫu nhiên đa dụng khác để duy trì metadata về message. BTree là cấu trúc dữ liệu linh hoạt nhất hiện có, cho phép hỗ trợ nhiều loại ngữ nghĩa có transaction và không có transaction trong hệ thống messaging. Tuy nhiên chúng có chi phí khá cao: các thao tác trên BTree là O(log N). Thông thường O(log N) được coi là gần như tương đương thời gian hằng số, nhưng điều này không đúng với thao tác đĩa. Mỗi lần seek đĩa tốn 10 ms, và mỗi đĩa chỉ seek được một lần tại một thời điểm, nên khả năng song song bị hạn chế. Do đó, chỉ vài lần seek đĩa cũng đã gây overhead rất cao. Vì các hệ thống lưu trữ trộn lẫn các thao tác cache rất nhanh với các thao tác đĩa vật lý rất chậm, hiệu năng quan sát được của cấu trúc cây thường tệ hơn tuyến tính khi dữ liệu tăng mà cache cố định — tức là gấp đôi dữ liệu làm mọi thứ chậm đi nhiều hơn gấp đôi.

Về mặt trực giác, một hàng đợi bền vững có thể được xây dựng trên các thao tác đọc và nối thêm (append) vào file đơn giản, như thường thấy ở các giải pháp logging. Cấu trúc này có ưu điểm là mọi thao tác đều O(1) và việc đọc không chặn việc ghi hay chặn lẫn nhau. Điều này có lợi thế hiệu năng rõ ràng, vì hiệu năng hoàn toàn tách rời khỏi kích thước dữ liệu — một server giờ có thể tận dụng tối đa nhiều ổ SATA giá rẻ, tốc độ quay thấp, dung lượng 1+TB. Dù hiệu năng seek kém, các ổ này có hiệu năng chấp nhận được với các lần đọc và ghi lớn, giá chỉ bằng 1/3 và dung lượng gấp 3 lần.

Có được dung lượng đĩa gần như không giới hạn mà không bị thiệt hại hiệu năng nghĩa là chúng tôi có thể cung cấp một số tính năng thường không có trong hệ thống messaging. Ví dụ, trong Kafka, thay vì cố xoá message ngay khi chúng được tiêu thụ, chúng tôi có thể giữ message trong một khoảng thời gian tương đối dài (ví dụ một tuần). Điều này mang lại rất nhiều sự linh hoạt cho consumer, như chúng tôi sẽ mô tả.

## Hiệu quả (Efficiency)

Chúng tôi đã đầu tư đáng kể công sức vào hiệu quả. Một trong những trường hợp sử dụng chính của chúng tôi là xử lý dữ liệu hoạt động web, với khối lượng rất lớn: mỗi lượt xem trang có thể sinh ra hàng chục lần ghi. Hơn nữa, chúng tôi giả định mỗi message được publish sẽ được đọc bởi ít nhất một consumer (thường là nhiều), vì vậy chúng tôi cố gắng làm cho việc tiêu thụ càng rẻ càng tốt.

Từ kinh nghiệm xây dựng và vận hành nhiều hệ thống tương tự, chúng tôi cũng nhận thấy hiệu quả là chìa khoá cho vận hành đa người thuê (multi-tenant) hiệu quả. Nếu dịch vụ hạ tầng phía dưới dễ dàng trở thành nút thắt cổ chai chỉ vì một chút tăng nhẹ trong mức sử dụng của ứng dụng, những thay đổi nhỏ như vậy thường sẽ gây ra sự cố. Bằng cách rất nhanh, chúng tôi giúp đảm bảo ứng dụng sẽ quá tải trước hạ tầng. Điều này đặc biệt quan trọng khi vận hành một dịch vụ tập trung hỗ trợ hàng chục hoặc hàng trăm ứng dụng trên một cluster tập trung, vì thay đổi trong cách sử dụng diễn ra gần như hằng ngày.

Chúng tôi đã thảo luận về hiệu quả đĩa ở phần trước. Khi đã loại bỏ các kiểu truy cập đĩa kém, có hai nguyên nhân phổ biến gây kém hiệu quả trong loại hệ thống này: quá nhiều thao tác I/O nhỏ, và sao chép byte quá mức.

Vấn đề I/O nhỏ xảy ra cả giữa client với server lẫn trong các thao tác lưu trữ của chính server.

Để tránh điều này, giao thức của chúng tôi được xây dựng quanh khái niệm trừu tượng "message set", tự nhiên gom các message lại với nhau. Điều này cho phép các request mạng gom message lại và phân bổ (amortize) overhead của một vòng mạng, thay vì gửi từng message một. Đến lượt mình, server nối thêm cả khối message vào log trong một lần, và consumer fetch các khối tuần tự lớn mỗi lần.

Tối ưu đơn giản này mang lại tốc độ tăng lên nhiều bậc độ lớn. Việc gom batch dẫn tới gói tin mạng lớn hơn, thao tác đĩa tuần tự lớn hơn, khối bộ nhớ liền kề, v.v., tất cả cho phép Kafka biến một luồng ghi message ngẫu nhiên, bùng nổ thành các lần ghi tuần tự chảy tới consumer.

Nguồn kém hiệu quả còn lại là sao chép byte. Ở tốc độ message thấp, đây không phải vấn đề, nhưng khi tải cao, ảnh hưởng là đáng kể. Để tránh điều này, chúng tôi dùng một định dạng message nhị phân chuẩn hoá, dùng chung cho producer, broker và consumer (nhờ vậy các khối dữ liệu có thể được chuyển giữa chúng mà không cần sửa đổi).

Bản thân message log do broker duy trì chỉ là một thư mục chứa các file, mỗi file chứa một chuỗi message set đã được ghi xuống đĩa theo đúng định dạng mà producer và consumer dùng. Việc duy trì định dạng chung này cho phép tối ưu thao tác quan trọng nhất: truyền qua mạng các khối log bền vững. Các hệ điều hành Unix hiện đại cung cấp một đường đi code được tối ưu cao để chuyển dữ liệu từ pagecache ra socket; trên Linux, điều này được thực hiện bằng [system call sendfile](https://man7.org/linux/man-pages/man2/sendfile.2.html).

Để hiểu tác động của sendfile, cần hiểu đường đi dữ liệu thông thường khi chuyển dữ liệu từ file ra socket:

1. Hệ điều hành đọc dữ liệu từ đĩa vào pagecache trong kernel space
2. Ứng dụng đọc dữ liệu từ kernel space vào một buffer trong user space
3. Ứng dụng ghi dữ liệu ngược lại vào kernel space, vào socket buffer
4. Hệ điều hành sao chép dữ liệu từ socket buffer sang buffer của NIC, nơi dữ liệu được gửi qua mạng

Rõ ràng điều này kém hiệu quả: có bốn lần sao chép và hai system call. Dùng sendfile, việc sao chép lại này được tránh bằng cách cho phép hệ điều hành gửi dữ liệu trực tiếp từ pagecache ra mạng. Vì vậy, trên đường đi đã tối ưu này, chỉ cần lần sao chép cuối cùng vào buffer của NIC.

Chúng tôi dự đoán một trường hợp phổ biến là nhiều consumer trên cùng một topic. Nhờ tối ưu zero-copy ở trên, dữ liệu được sao chép vào pagecache đúng một lần và được tái sử dụng ở mỗi lần tiêu thụ, thay vì được lưu trong bộ nhớ và sao chép ra user space mỗi lần đọc. Điều này cho phép message được tiêu thụ với tốc độ tiệm cận giới hạn của kết nối mạng.

Sự kết hợp giữa pagecache và sendfile nghĩa là trên một Kafka cluster mà consumer hầu như đã bắt kịp, bạn sẽ không thấy bất kỳ hoạt động đọc đĩa nào, vì dữ liệu được phục vụ hoàn toàn từ cache.

Các thư viện TLS/SSL hoạt động ở user space (`SSL_sendfile` trong kernel hiện chưa được Kafka hỗ trợ). Do hạn chế này, `sendfile` không được dùng khi bật SSL. Để bật cấu hình SSL, xem `security.protocol` và `security.inter.broker.protocol`.

Để tìm hiểu thêm về sendfile và hỗ trợ zero-copy trong Java, xem [bài viết](https://developer.ibm.com/articles/j-zerocopy/) này.

### Nén theo batch từ đầu đến cuối (End-to-end Batch Compression)

Trong một số trường hợp, nút thắt cổ chai thực ra không phải CPU hay đĩa, mà là băng thông mạng. Điều này đặc biệt đúng với một data pipeline cần gửi message giữa các datacenter qua mạng diện rộng (WAN). Tất nhiên, người dùng luôn có thể tự nén từng message mà không cần Kafka hỗ trợ gì, nhưng làm vậy có thể cho tỷ lệ nén rất kém, vì phần lớn sự dư thừa đến từ việc lặp lại giữa các message cùng loại (ví dụ tên field trong JSON, user agent trong web log, hay các giá trị chuỗi phổ biến). Nén hiệu quả đòi hỏi nén nhiều message cùng lúc thay vì nén từng message riêng lẻ.

Kafka hỗ trợ điều này bằng một định dạng batch hiệu quả. Một batch message có thể được gom lại, nén, và gửi tới server dưới dạng đó. Broker giải nén batch để kiểm tra nó. Ví dụ, broker kiểm tra số record trong batch có khớp với số ghi trong header của batch hay không. Batch message này sau đó được ghi xuống đĩa ở dạng nén. Batch sẽ giữ nguyên dạng nén trong log và cũng được truyền tới consumer ở dạng nén. Consumer giải nén mọi dữ liệu nén mà nó nhận được.

Kafka hỗ trợ các giao thức nén GZIP, Snappy, LZ4 và ZStandard. Chi tiết hơn về nén có thể xem [tại đây](https://cwiki.apache.org/confluence/x/S5qoAQ).

## Producer

### Cân bằng tải (Load balancing)

Producer gửi dữ liệu trực tiếp tới broker đang là leader của partition, không qua tầng định tuyến trung gian nào. Để giúp producer làm được điều này, mọi node Kafka đều có thể trả lời request lấy metadata về những server nào đang sống và leader của các partition trong một topic đang ở đâu tại bất kỳ thời điểm nào, để producer định hướng request của mình cho phù hợp.

Client điều khiển việc publish message vào partition nào. Việc này có thể làm ngẫu nhiên, hiện thực một dạng cân bằng tải ngẫu nhiên, hoặc bằng một hàm phân partition theo ngữ nghĩa (semantic partitioning). Chúng tôi cung cấp interface cho phân partition theo ngữ nghĩa bằng cách cho phép người dùng chỉ định một key để phân partition, và dùng key này để băm (hash) ra partition (cũng có tuỳ chọn ghi đè hàm phân partition nếu cần). Ví dụ, nếu key được chọn là user id thì mọi dữ liệu của một user sẽ được gửi tới cùng một partition. Đến lượt mình, điều này cho phép consumer đưa ra giả định về tính cục bộ (locality) khi tiêu thụ. Kiểu phân partition này được thiết kế rõ ràng để cho phép xử lý nhạy với tính cục bộ ở phía consumer.

### Gửi bất đồng bộ (Asynchronous send)

Gom batch là một trong những động lực lớn cho hiệu quả, và để gom batch, Kafka producer sẽ cố tích luỹ dữ liệu trong bộ nhớ và gửi các batch lớn hơn trong một request duy nhất. Việc gom batch có thể được cấu hình để tích luỹ không quá một số lượng message cố định và chờ không quá một giới hạn độ trễ cố định (ví dụ 64kB hoặc 10 ms). Điều này cho phép tích luỹ nhiều byte hơn để gửi, và ít thao tác I/O lớn hơn trên server. Việc đệm này có thể cấu hình được, và cung cấp một cơ chế đánh đổi một chút độ trễ bổ sung lấy throughput tốt hơn.

Chi tiết về cấu hình và API của producer có thể tìm ở các phần khác trong tài liệu.

## Consumer

Kafka consumer hoạt động bằng cách gửi các request "fetch" tới các broker đang là leader của những partition mà nó muốn tiêu thụ. Consumer chỉ định offset của mình trong log ở mỗi request và nhận lại một khối log bắt đầu từ vị trí đó. Nhờ vậy consumer có quyền kiểm soát đáng kể đối với vị trí này, và có thể tua lại (rewind) để tiêu thụ lại dữ liệu nếu cần.

### Push và pull

Một câu hỏi ban đầu chúng tôi cân nhắc là consumer nên kéo (pull) dữ liệu từ broker, hay broker nên đẩy (push) dữ liệu tới consumer. Về mặt này, Kafka theo một thiết kế truyền thống hơn, được phần lớn các hệ thống messaging dùng chung: dữ liệu được producer đẩy tới broker, và được consumer kéo từ broker. Một số hệ thống xoay quanh logging, như [Scribe](https://github.com/facebook/scribe) và [Apache Flume](https://flume.apache.org/), theo một hướng rất khác dựa trên push, nơi dữ liệu được đẩy xuống phía dưới. Cả hai cách tiếp cận đều có ưu và nhược điểm. Tuy nhiên, một hệ thống dựa trên push gặp khó khăn khi xử lý các consumer đa dạng, vì broker kiểm soát tốc độ truyền dữ liệu. Mục tiêu thường là consumer có thể tiêu thụ ở tốc độ tối đa có thể; tiếc là trong hệ thống push, điều này có nghĩa consumer dễ bị quá tải khi tốc độ tiêu thụ của nó thấp hơn tốc độ sản xuất (về bản chất là một cuộc tấn công từ chối dịch vụ). Hệ thống dựa trên pull có đặc tính tốt hơn: consumer chỉ đơn giản là bị tụt lại và bắt kịp khi có thể. Có thể giảm nhẹ vấn đề này bằng một dạng giao thức backoff để consumer báo rằng nó đang bị quá tải, nhưng việc điều chỉnh tốc độ truyền để tận dụng tối đa (nhưng không bao giờ vượt quá) khả năng của consumer khó hơn vẻ ngoài. Những lần thử xây dựng hệ thống theo kiểu này trước đây đã khiến chúng tôi chọn mô hình pull truyền thống hơn.

Một lợi thế khác của hệ thống dựa trên pull là nó phù hợp với việc gom batch mạnh mẽ dữ liệu gửi tới consumer. Một hệ thống dựa trên push phải chọn hoặc gửi request ngay lập tức, hoặc tích luỹ thêm dữ liệu rồi gửi sau, mà không biết consumer phía dưới có xử lý ngay được hay không. Nếu tinh chỉnh cho độ trễ thấp, điều này sẽ dẫn tới gửi từng message một, để rồi việc truyền cuối cùng vẫn bị đệm lại — rất lãng phí. Thiết kế dựa trên pull khắc phục điều này, vì consumer luôn kéo mọi message có sẵn sau vị trí hiện tại của nó trong log (hoặc tới một kích thước tối đa có thể cấu hình). Nhờ vậy ta có việc gom batch tối ưu mà không gây độ trễ không cần thiết.

Điểm yếu của một hệ thống pull ngây thơ là nếu broker không có dữ liệu, consumer có thể rơi vào vòng lặp poll dày đặc, thực chất là chờ bận (busy-waiting) cho tới khi dữ liệu đến. Để tránh điều này, chúng tôi có các tham số trong pull request cho phép request của consumer bị chặn ở trạng thái "long poll", chờ cho tới khi dữ liệu đến (và tuỳ chọn chờ cho tới khi có đủ một số byte nhất định, để đảm bảo kích thước truyền lớn).

Bạn có thể hình dung những thiết kế khả dĩ khác chỉ dùng pull từ đầu đến cuối. Producer sẽ ghi vào một log local, broker sẽ kéo từ đó, và consumer kéo từ broker. Một kiểu producer "store-and-forward" tương tự cũng thường được đề xuất. Ý tưởng này thú vị, nhưng chúng tôi thấy nó không phù hợp lắm với các trường hợp sử dụng mục tiêu, vốn có hàng nghìn producer. Kinh nghiệm vận hành các hệ thống dữ liệu bền vững ở quy mô lớn khiến chúng tôi cảm thấy việc đưa hàng nghìn đĩa của nhiều ứng dụng vào hệ thống sẽ không thực sự làm mọi thứ tin cậy hơn, mà còn là cơn ác mộng khi vận hành. Và trên thực tế, chúng tôi thấy có thể vận hành một pipeline với SLA chặt chẽ ở quy mô lớn mà không cần producer lưu trữ bền vững.

### Vị trí của consumer (Consumer Position)

Việc theo dõi _những gì_ đã được tiêu thụ, đáng ngạc nhiên, lại là một trong những điểm then chốt về hiệu năng của một hệ thống messaging.

Phần lớn các hệ thống messaging lưu metadata về những message đã được tiêu thụ ngay trên broker. Tức là, khi một message được giao cho consumer, broker hoặc ghi nhận ngay sự việc đó ở local, hoặc có thể chờ xác nhận từ consumer. Đây là một lựa chọn khá trực giác, và thật vậy, với một server chạy trên một máy duy nhất, không rõ trạng thái này còn có thể nằm ở đâu khác. Vì cấu trúc dữ liệu dùng để lưu trữ trong nhiều hệ thống messaging mở rộng kém, đây cũng là một lựa chọn thực dụng — vì broker biết những gì đã được tiêu thụ, nó có thể xoá ngay, giữ cho kích thước dữ liệu nhỏ.

Điều có lẽ không hiển nhiên là việc khiến broker và consumer thống nhất về những gì đã được tiêu thụ không phải bài toán đơn giản. Nếu broker ghi nhận một message là **đã tiêu thụ** (consumed) ngay mỗi khi nó được giao qua mạng, thì nếu consumer xử lý message thất bại (chẳng hạn vì bị crash, request bị timeout, hay lý do gì khác), message đó sẽ bị mất. Để giải quyết vấn đề này, nhiều hệ thống messaging thêm tính năng xác nhận (acknowledgement), nghĩa là message chỉ được đánh dấu là **đã gửi** (sent) chứ không phải **đã tiêu thụ** khi được gửi đi; broker chờ một xác nhận cụ thể từ consumer để ghi nhận message là **đã tiêu thụ**. Chiến lược này khắc phục vấn đề mất message, nhưng lại tạo ra vấn đề mới. Thứ nhất, nếu consumer xử lý message nhưng bị lỗi trước khi kịp gửi xác nhận, message sẽ bị tiêu thụ hai lần. Vấn đề thứ hai liên quan tới hiệu năng: giờ broker phải lưu nhiều trạng thái cho từng message (trước tiên là khoá nó để không giao lần thứ hai, sau đó đánh dấu là đã tiêu thụ vĩnh viễn để có thể xoá). Còn phải xử lý những vấn đề khó, như làm gì với những message đã gửi nhưng không bao giờ được xác nhận.

Kafka xử lý việc này theo cách khác. Topic của chúng tôi được chia thành một tập các partition có thứ tự hoàn toàn, mỗi partition được tiêu thụ bởi đúng một consumer trong mỗi consumer group đang subscribe tại bất kỳ thời điểm nào. Điều này có nghĩa vị trí của một consumer trong mỗi partition chỉ là một số nguyên duy nhất: offset của message tiếp theo cần tiêu thụ. Nhờ vậy trạng thái về những gì đã được tiêu thụ rất nhỏ, chỉ một con số cho mỗi partition. Trạng thái này có thể được lưu checkpoint định kỳ. Điều này khiến thứ tương đương với việc xác nhận message trở nên rất rẻ.

Quyết định này có một lợi ích phụ. Consumer có thể chủ động _tua lại_ (rewind) về một offset cũ và tiêu thụ lại dữ liệu. Điều này vi phạm hợp đồng thông thường của một hàng đợi, nhưng hoá ra lại là tính năng thiết yếu với nhiều consumer. Ví dụ, nếu code của consumer có bug và bug được phát hiện sau khi một số message đã được tiêu thụ, consumer có thể tiêu thụ lại những message đó sau khi sửa bug.

### Nạp dữ liệu offline (Offline Data Load)

Khả năng lưu trữ bền vững có thể mở rộng cho phép có những consumer chỉ tiêu thụ định kỳ, như các tác vụ nạp dữ liệu theo lô (batch) định kỳ nạp hàng loạt dữ liệu vào một hệ thống offline như Hadoop hay data warehouse quan hệ.

Với Hadoop, chúng tôi song song hoá việc nạp dữ liệu bằng cách chia việc nạp cho các map task riêng lẻ, mỗi task cho một tổ hợp node/topic/partition, cho phép song song hoàn toàn khi nạp. Hadoop cung cấp việc quản lý task, và các task thất bại có thể khởi động lại mà không lo trùng lặp dữ liệu — chúng chỉ đơn giản khởi động lại từ vị trí ban đầu.

### Thành viên tĩnh (Static Membership)

Static membership nhằm cải thiện tính sẵn sàng của các ứng dụng stream, consumer group và các ứng dụng khác xây dựng trên giao thức rebalance của group. Giao thức rebalance dựa vào group coordinator để cấp entity id cho các thành viên của group. Các id được sinh ra này là tạm thời (ephemeral) và sẽ thay đổi khi thành viên khởi động lại và tham gia lại group. Với các ứng dụng dựa trên consumer, "dynamic membership" (thành viên động) này có thể khiến một tỷ lệ lớn task bị phân công lại cho các instance khác trong các thao tác quản trị như deploy code, cập nhật cấu hình và khởi động lại định kỳ. Với các ứng dụng có state lớn, các task bị xáo trộn cần nhiều thời gian để khôi phục state local trước khi xử lý, khiến ứng dụng mất khả dụng một phần hoặc toàn bộ. Xuất phát từ quan sát này, giao thức quản lý group của Kafka cho phép thành viên của group cung cấp entity id bền vững. Thành viên của group giữ nguyên dựa trên các id đó, nên sẽ không có rebalance nào bị kích hoạt.

Nếu bạn muốn dùng static membership:

- Nâng cấp cả broker cluster lẫn ứng dụng client lên 2.3 trở lên, và cũng đảm bảo các broker đã nâng cấp dùng `inter.broker.protocol.version` từ 2.3 trở lên.
- Đặt cấu hình `ConsumerConfig#GROUP_INSTANCE_ID_CONFIG` thành một giá trị duy nhất cho mỗi instance consumer trong một group.
- Với ứng dụng Kafka Streams, chỉ cần đặt một `ConsumerConfig#GROUP_INSTANCE_ID_CONFIG` duy nhất cho mỗi instance KafkaStreams, không phụ thuộc vào số thread mà instance đó dùng.

Nếu broker của bạn ở phiên bản cũ hơn 2.3 nhưng bạn vẫn đặt `ConsumerConfig#GROUP_INSTANCE_ID_CONFIG` ở phía client, ứng dụng sẽ phát hiện phiên bản broker và ném ra UnsupportedException. Nếu bạn vô tình cấu hình id trùng nhau cho các instance khác nhau, một cơ chế chặn (fencing) ở phía broker sẽ yêu cầu client bị trùng tắt ngay lập tức bằng cách ném ra `org.apache.kafka.common.errors.FencedInstanceIdException`. Để biết thêm chi tiết, xem [KIP-345](https://cwiki.apache.org/confluence/x/kRg0BQ).

## Ngữ nghĩa giao message (Message Delivery Semantics)

Giờ ta đã hiểu đôi chút về cách producer và consumer hoạt động, hãy cùng thảo luận về các đảm bảo ngữ nghĩa mà Kafka cung cấp giữa producer và consumer. Rõ ràng có nhiều mức đảm bảo giao message khả dĩ:

- _At most once_ (nhiều nhất một lần) — Message có thể bị mất nhưng không bao giờ được giao lại.
- _At least once_ (ít nhất một lần) — Message không bao giờ bị mất nhưng có thể được giao lại.
- _Exactly once_ (đúng một lần) — Mỗi message được xử lý một lần và chỉ một lần.

Cần lưu ý rằng vấn đề này tách thành hai bài toán: đảm bảo độ bền khi publish message, và đảm bảo khi tiêu thụ message.

Nhiều hệ thống tuyên bố cung cấp ngữ nghĩa giao "exactly-once", nhưng cần đọc kỹ phần chữ nhỏ, vì đôi khi các tuyên bố này gây hiểu lầm (tức là chúng không còn đúng trong trường hợp consumer hoặc producer có thể bị lỗi, khi có nhiều process consumer, hoặc khi dữ liệu đã ghi xuống đĩa có thể bị mất).

Ngữ nghĩa của Kafka rất rõ ràng. Khi publish một message, ta có khái niệm message được "commit" vào log. Một message chỉ được coi là đã commit khi mọi replica trong tập in-sync replica (ISR) của partition đó đã áp dụng nó vào log của mình. Một khi message đã publish được commit, nó sẽ không bị mất miễn là còn một broker replicate partition chứa message đó vẫn "sống". Định nghĩa về message đã commit và partition còn sống, cũng như mô tả về những loại lỗi mà chúng tôi cố gắng xử lý, sẽ được trình bày chi tiết hơn ở phần sau. Hiện tại, hãy giả định một broker hoàn hảo, không mất dữ liệu, và thử tìm hiểu các đảm bảo dành cho producer và consumer. Nếu producer cố publish một message và gặp lỗi mạng, nó không thể chắc chắn lỗi này xảy ra trước hay sau khi message được commit. Điều này tương tự ngữ nghĩa của việc insert vào một bảng cơ sở dữ liệu có key tự sinh.

Trước 0.11.0.0, nếu producer không nhận được phản hồi cho biết message đã được commit, nó gần như không có lựa chọn nào khác ngoài gửi lại message. Điều này cho ngữ nghĩa giao at-least-once, vì message có thể bị ghi lại vào log trong lần gửi lại nếu request ban đầu thực ra đã thành công. Từ 0.11.0.0, Kafka producer cũng hỗ trợ tuỳ chọn giao idempotent, đảm bảo việc gửi lại sẽ không tạo ra các mục trùng lặp trong log. Để làm được điều này, broker cấp cho mỗi producer một ID và loại bỏ trùng lặp message bằng một số thứ tự (sequence number) mà producer gửi kèm mỗi message. Cũng từ 0.11.0.0, producer hỗ trợ khả năng gửi message một cách nguyên tử (atomic) tới nhiều topic partition bằng transaction, sao cho hoặc mọi message đều được ghi thành công, hoặc không message nào được ghi.

Không phải trường hợp sử dụng nào cũng cần đảm bảo mạnh như vậy. Với các trường hợp nhạy cảm với độ trễ, chúng tôi cho phép producer chỉ định mức độ bền mong muốn. Nếu producer chỉ định muốn chờ message được commit, việc này có thể mất cỡ 10 ms. Tuy nhiên producer cũng có thể chỉ định muốn gửi hoàn toàn bất đồng bộ, hoặc chỉ muốn chờ đến khi leader (nhưng không nhất thiết các follower) có message.

Giờ hãy mô tả ngữ nghĩa từ góc nhìn của consumer. Mọi replica có log hoàn toàn giống nhau với cùng các offset. Consumer kiểm soát vị trí của mình trong log này. Nếu consumer không bao giờ crash, nó có thể chỉ lưu vị trí này trong bộ nhớ; nhưng nếu consumer bị lỗi và ta muốn topic partition này được một process khác tiếp quản, process mới sẽ cần chọn một vị trí phù hợp để bắt đầu xử lý. Giả sử consumer đọc một số message — nó có vài lựa chọn để xử lý message và cập nhật vị trí:

1. Nó có thể đọc message, rồi lưu vị trí trong log, và cuối cùng xử lý message. Trong trường hợp này, có khả năng process consumer bị crash sau khi lưu vị trí nhưng trước khi lưu kết quả xử lý message. Khi đó, process tiếp quản sẽ bắt đầu từ vị trí đã lưu, dù một vài message trước vị trí đó chưa được xử lý. Điều này tương ứng với ngữ nghĩa "at-most-once", vì khi consumer bị lỗi, message có thể không được xử lý.
2. Nó có thể đọc message, xử lý message, và cuối cùng lưu vị trí. Trong trường hợp này, có khả năng process consumer bị crash sau khi xử lý message nhưng trước khi lưu vị trí. Khi đó, lúc process mới tiếp quản, vài message đầu tiên nó nhận được sẽ là những message đã được xử lý. Điều này tương ứng với ngữ nghĩa "at-least-once" khi consumer bị lỗi. Trong nhiều trường hợp, message có primary key nên việc cập nhật là idempotent (nhận cùng một message hai lần chỉ ghi đè một record bằng một bản sao của chính nó).

Vậy còn ngữ nghĩa exactly-once thì sao? Khi tiêu thụ từ một Kafka topic và produce vào một topic khác (như trong một ứng dụng [Kafka Streams](https://kafka.apache.org/documentation/streams)), ta có thể tận dụng khả năng transactional producer mới từ 0.11.0.0 đã nói ở trên. Vị trí của consumer được lưu dưới dạng một message trong một topic nội bộ, nên ta có thể ghi offset vào Kafka trong cùng transaction với các output topic nhận dữ liệu đã xử lý. Nếu transaction bị huỷ (abort), vị trí đã lưu của consumer sẽ quay về giá trị cũ (dù consumer phải fetch lại offset đã commit vì nó không tự động tua lại), và dữ liệu đã produce trên output topic sẽ không hiển thị với các consumer khác, tuỳ vào "isolation level" của chúng. Với isolation level mặc định "read_uncommitted", mọi message đều hiển thị với consumer kể cả khi chúng thuộc một transaction đã bị huỷ; còn với isolation level "read_committed", consumer chỉ trả về message từ các transaction đã được commit (và mọi message không thuộc transaction nào).

Khi ghi vào một hệ thống bên ngoài, hạn chế nằm ở nhu cầu phối hợp vị trí của consumer với những gì thực sự được lưu làm output. Cách cổ điển để đạt được điều này là đưa vào cơ chế commit hai pha (two-phase commit) giữa việc lưu vị trí consumer và việc lưu output của consumer. Việc này có thể xử lý đơn giản và tổng quát hơn bằng cách để consumer lưu offset ở cùng chỗ với output của nó. Cách này tốt hơn vì nhiều hệ thống output mà consumer muốn ghi vào sẽ không hỗ trợ commit hai pha. Ví dụ, hãy xem một connector [Kafka Connect](https://kafka.apache.org/documentation/#connect) ghi dữ liệu vào HDFS cùng với offset của dữ liệu nó đọc, để đảm bảo hoặc cả dữ liệu lẫn offset đều được cập nhật, hoặc không cái nào được cập nhật. Chúng tôi theo các mẫu tương tự cho nhiều hệ thống dữ liệu khác cần ngữ nghĩa mạnh hơn và nơi message không có primary key để loại bỏ trùng lặp.

Kết quả là Kafka hỗ trợ giao exactly-once trong [Kafka Streams](https://kafka.apache.org/documentation/streams), và transactional producer cùng consumer dùng isolation level read-committed có thể được dùng một cách tổng quát để cung cấp giao exactly-once khi đọc, xử lý và ghi dữ liệu trên Kafka topic. Giao exactly-once tới các hệ thống đích khác nói chung đòi hỏi sự phối hợp với các hệ thống đó, nhưng Kafka cung cấp các primitive giúp việc hiện thực điều này khả thi (xem thêm [Kafka Connect](https://kafka.apache.org/documentation/#connect)). Ngoài ra, Kafka mặc định đảm bảo giao at-least-once, và cho phép người dùng hiện thực giao at-most-once bằng cách tắt retry ở producer và commit offset ở consumer trước khi xử lý một batch message.

## Sử dụng transaction (Using Transactions)

Như đã nói ở trên, cách đơn giản nhất để có ngữ nghĩa exactly-once từ Kafka là dùng [Kafka Streams](https://kafka.apache.org/documentation/streams). Tuy nhiên, cũng có thể đạt được cùng các đảm bảo transaction bằng cách dùng trực tiếp Kafka producer và consumer theo đúng cách Kafka Streams dùng chúng.

Transaction của Kafka hơi khác so với transaction trong các hệ thống messaging khác. Trong Kafka, consumer và producer tách biệt, và chỉ producer mới có transaction. Tuy nhiên, producer có thể cập nhật vị trí của consumer theo transaction (vị trí này được gọi một cách dễ gây nhầm lẫn là "committed offset"), và chính điều này tạo nên hành vi exactly-once tổng thể.

Có ba khía cạnh then chốt của xử lý exactly-once bằng producer và consumer, khớp với cách Kafka Streams hoạt động:

1. Consumer dùng cơ chế phân công partition để đảm bảo nó là consumer duy nhất trong consumer group đang xử lý mỗi partition.
2. Producer dùng transaction để mọi record nó produce, và mọi offset nó cập nhật thay cho consumer, đều được thực hiện một cách nguyên tử.
3. Để xử lý transaction đúng khi kết hợp với rebalance, nên dùng một instance producer cho mỗi instance consumer. Có thể có những sơ đồ phức tạp và hiệu quả hơn, nhưng phải trả giá bằng độ phức tạp cao hơn.

Ngoài ra, nói chung nên dùng isolation level read-committed nếu muốn đạt xử lý exactly-once. Nói chính xác, consumer không bắt buộc phải dùng isolation level read-committed, nhưng nếu không dùng, nó sẽ thấy record từ các transaction đã bị huỷ, và cả các transaction đang mở chưa hoàn tất.

Cấu hình consumer phải gồm `isolation.level=read_committed` và `enable.auto.commit=false`. Cấu hình producer phải đặt `transactional.id` thành tên transactional ID sẽ dùng; điều này cấu hình producer cho việc giao theo transaction, đồng thời đảm bảo khi ứng dụng khởi động lại, mọi transaction đang dở của instance trước sẽ bị huỷ. Chỉ producer mới có cấu hình `transactional.id`.

Đây là ví dụ về một [transactional message copier](https://github.com/apache/kafka/blob/trunk/tools/src/main/java/org/apache/kafka/tools/TransactionalMessageCopier.java) dùng các nguyên tắc này. Nó dùng một `KafkaConsumer` để tiêu thụ record từ một topic và một `KafkaProducer` để produce record sang một topic khác. Nó dùng transaction để đảm bảo không có record nào bị trùng lặp hay mất khi sao chép, miễn là tuỳ chọn `--use-group-metadata` được đặt.

Việc xử lý exception và transaction bị huỷ một cách đúng đắn là rất quan trọng. Mọi record do transactional producer ghi sẽ được đánh dấu là thuộc transaction, và khi transaction commit hoặc bị huỷ, các record đánh dấu transaction (transaction marker) sẽ được ghi để cho biết kết quả của transaction. Đây là cách consumer read-committed không nhìn thấy record từ các transaction bị huỷ. Tuy nhiên, khi transaction bị huỷ, state của ứng dụng — đặc biệt là vị trí hiện tại của consumer — phải được đặt lại một cách tường minh để có thể xử lý lại các record mà transaction bị huỷ đã xử lý.

Việc xử lý lỗi cho transactional producer đã được chuẩn hoá, đảm bảo hành vi nhất quán và các mẫu xử lý lỗi rõ ràng hơn. Các loại exception giờ được định nghĩa chính xác hơn:

1. **RetriableException**: Exception tạm thời, được client tự động thử lại. Chúng được xử lý nội bộ và không bị đẩy lên ứng dụng.
2. **RefreshRetriableException**: Exception cần làm mới metadata trước khi thử lại. Chúng được client xử lý nội bộ sau khi làm mới metadata và không bị đẩy lên ứng dụng.
3. **AbortableException**: Exception đòi hỏi huỷ transaction và xử lý lại. Chúng bị đẩy lên ứng dụng, và ứng dụng phải xử lý bằng cách huỷ transaction và đặt lại vị trí của consumer.
4. **ApplicationRecoverableException**: Exception bị đẩy lên ứng dụng và cần ứng dụng xử lý. Ứng dụng phải hiện thực chiến lược phục hồi riêng, trong đó phải có việc khởi động lại producer.
5. **InvalidConfigurationException**: Exception liên quan tới cấu hình, bị đẩy lên ứng dụng và cần ứng dụng xử lý. Producer không cần khởi động lại, nhưng ứng dụng có thể chọn khởi động lại nó.
6. **KafkaException**: Exception Kafka chung, không thuộc các loại trên. Chúng bị đẩy lên ứng dụng để xử lý.

Link tới code mẫu xử lý exception của transaction: [Transaction Client Demo](https://github.com/apache/kafka/blob/trunk/examples/src/main/java/kafka/examples/TransactionalClientDemo.java)

Một chính sách đơn giản để xử lý exception và transaction bị huỷ là bỏ đi rồi tạo lại các object Kafka producer và consumer, và bắt đầu lại từ đầu. Trong quá trình tạo lại consumer, consumer group sẽ rebalance và fetch offset đã commit gần nhất, có tác dụng tua về trạng thái trước khi transaction bị huỷ. Ngoài ra, một ứng dụng tinh vi hơn (như transactional message copier) có thể chọn không làm vậy, mà dùng `KafkaConsumer.committed` để lấy offset đã commit từ Kafka, rồi dùng `KafkaConsumer.seek` để tua lại vị trí hiện tại.

## Share Consumer

Phần lớn việc tiêu thụ dữ liệu từ Kafka được thực hiện bởi các consumer trong consumer group. Cách consumer group phân công partition cho các thành viên mang lại sự kết hợp mạnh mẽ giữa thứ tự và khả năng mở rộng. Tuy nhiên, một số workload messaging truyền thống không phù hợp lắm với consumer group.

Share group là một loại group khác, tồn tại song song với consumer group truyền thống. Chúng là một lựa chọn thay thế cho consumer group, đặc biệt khi ứng dụng cần chia sẻ partition và record ở mức chi tiết hơn. Share group cho phép các consumer cùng phối hợp tiêu thụ và xử lý record từ topic. Các consumer trong một share group được gọi là share consumer, và chúng dùng một interface lập trình quen thuộc nhưng khác biệt.

Những khác biệt cơ bản giữa share group và consumer group là:

- Các consumer trong một share group cùng phối hợp tiêu thụ record, và một partition có thể được phân công cho nhiều consumer.
- Số consumer trong một share group có thể vượt quá số partition của một topic.
- Record được xác nhận (acknowledge) riêng lẻ, dù hệ thống được tối ưu cho xử lý theo batch để tăng hiệu quả.
- Số lần thử giao tới các consumer trong share group được đếm, cho phép tự động xử lý các record không thể xử lý.

Mọi share consumer trong cùng một share group subscribe cùng một topic sẽ cùng phối hợp tiêu thụ record của topic đó. Nếu một topic được truy cập bởi consumer thuộc nhiều share group, mỗi share group tiêu thụ topic đó độc lập với các group khác.

Mỗi share consumer có thể thay đổi động danh sách topic mà nó subscribe. Trên thực tế, mọi consumer trong một share group thường subscribe cùng một hoặc cùng một số topic.

Khi một share consumer fetch record, nó nhận các record có sẵn từ bất kỳ topic-partition nào khớp với subscription của nó. Record được nhận (acquire) để giao cho share consumer này kèm một khoá nhận (acquisition lock) có thời hạn. Trong khi một record đang được nhận, nó không khả dụng với các consumer khác trong cùng share group trong suốt thời hạn của khoá.

Mặc định, thời hạn khoá là 30 giây, nhưng bạn có thể điều khiển nó bằng tham số cấu hình group `share.record.lock.duration.ms`. Khoá được tự động giải phóng khi hết thời hạn, khiến record khả dụng cho một lần thử giao khác. Một share consumer đang giữ khoá có thể xử lý record theo các cách sau:

- Xác nhận (acknowledge) đã xử lý record thành công.
- Giải phóng (release) record, khiến nó khả dụng cho một lần thử giao khác.
- Từ chối (reject) record, cho biết record không thể xử lý và ngăn các lần thử giao tiếp theo cho record đó.
- Gia hạn (renew) record, kéo dài lần thử giao vì record vẫn đang được xử lý.
- Không làm gì, khi đó khoá sẽ tự động được giải phóng khi hết thời hạn.

Kafka cluster giới hạn số record của mỗi topic-partition được các share consumer trong mỗi share group nhận. Khi đạt giới hạn này, các thao tác fetch sẽ tạm thời không trả thêm record nào cho đến khi số record đang được nhận giảm xuống (khi các khoá tự hết hạn). Giới hạn này được điều khiển bởi thuộc tính cấu hình broker `group.share.partition.max.record.locks`. Bằng cách giới hạn thời hạn khoá nhận và tự động giải phóng khoá, broker đảm bảo việc giao vẫn tiến triển ngay cả khi consumer bị lỗi.

## Replication

Kafka replicate log của các partition của mỗi topic trên một số lượng server có thể cấu hình (bạn có thể đặt replication factor này cho từng topic). Điều này cho phép tự động chuyển đổi dự phòng (failover) sang các replica này khi một server trong cluster bị lỗi, nhờ đó message vẫn khả dụng khi có sự cố.

Các hệ thống messaging khác cũng cung cấp một số tính năng liên quan tới replication, nhưng theo quan điểm (hoàn toàn thiên vị) của chúng tôi, đó dường như là thứ được gắn thêm vào, ít được dùng, và có nhiều nhược điểm lớn: replica không hoạt động, throughput bị ảnh hưởng nặng, đòi hỏi cấu hình thủ công rắc rối, v.v. Kafka được thiết kế để dùng với replication theo mặc định — thực tế, chúng tôi hiện thực các topic không replicate như các topic có replicate với replication factor bằng một.

Đơn vị replication là topic partition. Trong điều kiện không có lỗi, mỗi partition trong Kafka có một leader duy nhất và không hoặc nhiều follower. Tổng số replica, tính cả leader, tạo thành replication factor. Mọi lần ghi đều đi tới leader của partition, còn việc đọc có thể đi tới leader hoặc follower của partition. Thông thường, số partition nhiều hơn số broker rất nhiều, và các leader được phân bổ đều giữa các broker. Log trên các follower giống hệt log của leader — tất cả có cùng offset và message theo cùng thứ tự (dù tất nhiên, tại bất kỳ thời điểm nào, leader có thể có vài message chưa được replicate ở cuối log).

Follower tiêu thụ message từ leader giống như một Kafka consumer thông thường và áp dụng chúng vào log của mình. Việc để follower kéo (pull) từ leader có đặc tính tốt là cho phép follower tự nhiên gom batch các mục log mà nó áp dụng vào log của mình.

Như phần lớn các hệ thống phân tán, việc tự động xử lý lỗi đòi hỏi một định nghĩa chính xác về việc một node "còn sống" nghĩa là gì. Trong Kafka, một node đặc biệt gọi là "controller" chịu trách nhiệm quản lý việc đăng ký broker trong cluster. Trạng thái còn sống của broker có hai điều kiện:

1. Broker phải duy trì một phiên (session) hoạt động với controller để nhận các cập nhật metadata định kỳ.
2. Broker đóng vai trò follower phải replicate các lần ghi từ leader và không tụt lại "quá xa".

Thế nào là một "phiên hoạt động" phụ thuộc vào cấu hình cluster. Với KRaft cluster, phiên hoạt động được duy trì bằng cách gửi heartbeat định kỳ tới controller. Nếu controller không nhận được heartbeat trước khi timeout cấu hình bởi `broker.session.timeout.ms` hết hạn, node đó được coi là offline.

Chúng tôi gọi các node thoả mãn hai điều kiện này là "đồng bộ" (in sync) để tránh sự mơ hồ của "còn sống" hay "bị lỗi". Leader theo dõi tập các replica "đồng bộ", gọi là ISR. Nếu một trong hai điều kiện không được thoả mãn, broker sẽ bị loại khỏi ISR. Ví dụ, nếu một follower chết, controller sẽ nhận ra lỗi qua việc mất phiên của nó, và sẽ loại broker khỏi ISR. Mặt khác, nếu follower tụt quá xa so với leader nhưng vẫn có phiên hoạt động, leader cũng có thể loại nó khỏi ISR. Việc xác định replica bị tụt lại được điều khiển qua cấu hình `replica.lag.time.max.ms`. Các replica không thể bắt kịp tới cuối log trên leader trong khoảng thời gian tối đa đặt bởi cấu hình này sẽ bị loại khỏi ISR.

Theo thuật ngữ hệ thống phân tán, chúng tôi chỉ cố gắng xử lý mô hình lỗi "fail/recover" (hỏng/phục hồi), trong đó node đột ngột ngừng hoạt động rồi sau đó phục hồi (có thể không biết rằng mình đã chết). Kafka không xử lý các lỗi gọi là "Byzantine", trong đó node đưa ra phản hồi tuỳ tiện hoặc độc hại (có thể do bug hoặc hành vi xấu).

Chỉ những message đã commit mới được giao cho consumer. Điều này có nghĩa consumer không cần lo việc có thể nhìn thấy một message có khả năng bị mất nếu leader bị lỗi. Ngược lại, producer có tuỳ chọn chờ hoặc không chờ message được commit, tuỳ vào lựa chọn đánh đổi giữa độ trễ và độ bền. Lựa chọn này được điều khiển bởi thiết lập `acks` mà producer dùng. Lưu ý rằng topic có một thiết lập về số in-sync replica tối thiểu (`min.insync.replicas`), được kiểm tra khi producer yêu cầu xác nhận rằng message đã được ghi vào toàn bộ tập in-sync replica. Nếu producer yêu cầu mức xác nhận ít khắt khe hơn, message sẽ được commit bất đồng bộ trên tập in-sync replica nếu `acks=0`, hoặc đồng bộ chỉ trên leader nếu `acks=1`. Bất kể thiết lập `acks` là gì, message sẽ không hiển thị với consumer cho đến khi mọi điều kiện sau được đáp ứng:

1. Message đã được replicate tới mọi in-sync replica.
2. Số in-sync replica không nhỏ hơn thiết lập `min.insync.replicas`.

Đảm bảo mà Kafka cung cấp là một message đã commit sẽ không bị mất, miễn là tại mọi thời điểm luôn có ít nhất một in-sync replica còn sống.

Kafka sẽ vẫn khả dụng khi có node bị lỗi sau một khoảng thời gian chuyển đổi dự phòng ngắn, nhưng có thể không còn khả dụng khi xảy ra phân mảnh mạng (network partition).

### Log được replicate: Quorum, ISR và State Machine (Ôi trời!)

Về bản chất, một Kafka partition là một log được replicate. Log được replicate là một trong những primitive cơ bản nhất trong các hệ thống dữ liệu phân tán, và có nhiều cách tiếp cận để hiện thực nó. Các hệ thống khác có thể dùng log được replicate làm primitive để hiện thực các hệ thống phân tán khác theo [phong cách state machine](https://en.wikipedia.org/wiki/State_machine_replication).

Một log được replicate mô hình hoá quá trình đi đến đồng thuận về thứ tự của một chuỗi giá trị (thường đánh số các mục log là 0, 1, 2, ...). Có nhiều cách hiện thực điều này, nhưng cách đơn giản và nhanh nhất là có một leader chọn thứ tự cho các giá trị được cung cấp cho nó. Miễn là leader còn sống, mọi follower chỉ cần sao chép các giá trị và thứ tự mà leader chọn.

Tất nhiên, nếu leader không bao giờ hỏng thì ta đã chẳng cần follower! Khi leader chết, ta cần chọn một leader mới trong số các follower. Nhưng bản thân follower cũng có thể bị tụt lại hoặc crash, nên ta phải đảm bảo chọn một follower đã cập nhật đầy đủ. Đảm bảo cơ bản mà một thuật toán replicate log phải cung cấp là: nếu ta báo với client rằng một message đã được commit, và leader bị lỗi, thì leader mới được bầu cũng phải có message đó. Điều này dẫn tới một sự đánh đổi: nếu leader chờ nhiều follower xác nhận message hơn trước khi tuyên bố nó đã commit, sẽ có nhiều ứng viên leader tiềm năng hơn.

Nếu bạn chọn số lượng xác nhận cần thiết và số log phải so sánh để bầu leader sao cho chắc chắn có phần giao nhau, thì đó được gọi là một Quorum.

Một cách tiếp cận phổ biến cho sự đánh đổi này là dùng bỏ phiếu đa số (majority vote) cho cả quyết định commit lẫn việc bầu leader. Đây không phải cách Kafka làm, nhưng hãy cùng tìm hiểu nó để hiểu các sự đánh đổi. Giả sử ta có 2 _f_ +1 replica. Nếu _f_ +1 replica phải nhận được message trước khi leader tuyên bố commit, và nếu ta bầu leader mới bằng cách chọn follower có log đầy đủ nhất trong ít nhất _f_ +1 replica, thì với không quá _f_ lỗi, leader chắc chắn có mọi message đã commit. Lý do là trong bất kỳ _f_ +1 replica nào, phải có ít nhất một replica chứa mọi message đã commit. Log của replica đó sẽ đầy đủ nhất và do đó sẽ được chọn làm leader mới. Còn nhiều chi tiết mà mỗi thuật toán phải xử lý (như định nghĩa chính xác thế nào là một log đầy đủ hơn, đảm bảo tính nhất quán của log khi leader lỗi, hay thay đổi tập server trong tập replica), nhưng hiện tại ta sẽ bỏ qua chúng.

Cách tiếp cận bỏ phiếu đa số này có một đặc tính rất tốt: độ trễ chỉ phụ thuộc vào các server nhanh nhất. Tức là, nếu replication factor là ba, độ trễ được quyết định bởi follower nhanh hơn chứ không phải follower chậm hơn.

Có rất nhiều thuật toán thuộc họ này, bao gồm [Zab](https://web.archive.org/web/20140602093727/https://www.stanford.edu/class/cs347/reading/zab.pdf) của ZooKeeper, [Raft](https://www.usenix.org/system/files/conference/atc14/atc14-paper-ongaro.pdf), và [Viewstamped Replication](https://pmg.csail.mit.edu/papers/vr-revisited.pdf). Công trình học thuật gần giống nhất với cách hiện thực thực tế của Kafka mà chúng tôi biết là [PacificA](https://research.microsoft.com/apps/pubs/default.aspx?id=66814) của Microsoft.

Nhược điểm của bỏ phiếu đa số là không cần nhiều lỗi để bạn không còn leader nào có thể bầu. Để chịu được một lỗi cần ba bản sao dữ liệu, và để chịu được hai lỗi cần năm bản sao dữ liệu. Theo kinh nghiệm của chúng tôi, chỉ có đủ dư thừa để chịu một lỗi là không đủ cho một hệ thống thực tế, nhưng thực hiện mỗi lần ghi năm lần — với dung lượng đĩa gấp 5 và throughput chỉ bằng 1/5 — không thực tế lắm cho các bài toán dữ liệu khối lượng lớn. Đây có lẽ là lý do các thuật toán quorum thường xuất hiện hơn ở cấu hình cluster dùng chung như ZooKeeper, nhưng ít phổ biến hơn cho việc lưu trữ dữ liệu chính. Ví dụ, trong HDFS, tính năng sẵn sàng cao của namenode được xây dựng trên một [journal dựa trên bỏ phiếu đa số](https://blog.cloudera.com/blog/2012/10/quorum-based-journaling-in-cdh4-1), nhưng cách tiếp cận đắt đỏ hơn này không được dùng cho chính dữ liệu.

Kafka có cách tiếp cận hơi khác trong việc chọn tập quorum. Thay vì bỏ phiếu đa số, Kafka duy trì động một tập in-sync replica (ISR) đã bắt kịp leader. Chỉ thành viên của tập này mới đủ điều kiện được bầu làm leader. Một lần ghi vào Kafka partition không được coi là đã commit cho đến khi _mọi_ in-sync replica đã nhận được lần ghi đó. Tập ISR này được lưu bền vững trong metadata của cluster mỗi khi nó thay đổi. Nhờ vậy, bất kỳ replica nào trong ISR cũng đủ điều kiện được bầu làm leader. Đây là một yếu tố quan trọng với mô hình sử dụng của Kafka, nơi có rất nhiều partition và việc đảm bảo cân bằng leader là quan trọng. Với mô hình ISR này và _f+1_ replica, một Kafka topic có thể chịu được _f_ lỗi mà không mất message đã commit.

Với phần lớn các trường hợp sử dụng mà chúng tôi mong muốn xử lý, chúng tôi nghĩ đây là một sự đánh đổi hợp lý. Trên thực tế, để chịu được _f_ lỗi, cả cách bỏ phiếu đa số lẫn cách ISR đều sẽ chờ cùng một số replica xác nhận trước khi commit message (ví dụ, để sống sót qua một lỗi, quorum đa số cần ba replica và một xác nhận, còn cách ISR cần hai replica và một xác nhận). Khả năng commit mà không cần chờ các server chậm nhất là một ưu điểm của cách bỏ phiếu đa số. Tuy nhiên, chúng tôi nghĩ ưu điểm này được bù đắp bằng việc cho phép client chọn có chặn chờ message được commit hay không, và throughput cùng dung lượng đĩa tiết kiệm được nhờ replication factor yêu cầu thấp hơn là xứng đáng.

Một khác biệt thiết kế quan trọng khác là Kafka không yêu cầu các node bị crash phải phục hồi với toàn bộ dữ liệu còn nguyên vẹn. Không hiếm các thuật toán replication trong lĩnh vực này dựa vào sự tồn tại của "bộ lưu trữ ổn định" (stable storage), thứ không thể bị mất trong bất kỳ kịch bản lỗi-phục hồi nào mà không có nguy cơ vi phạm tính nhất quán. Có hai vấn đề chính với giả định này. Thứ nhất, lỗi đĩa là vấn đề phổ biến nhất chúng tôi quan sát được khi vận hành thực tế các hệ thống dữ liệu bền vững, và chúng thường không để dữ liệu nguyên vẹn. Thứ hai, ngay cả khi đây không phải vấn đề, chúng tôi không muốn đòi hỏi dùng fsync ở mỗi lần ghi để đảm bảo tính nhất quán, vì điều này có thể làm giảm hiệu năng hai đến ba bậc độ lớn. Giao thức của chúng tôi để cho phép một replica tham gia lại ISR đảm bảo rằng trước khi tham gia lại, nó phải đồng bộ lại hoàn toàn, ngay cả khi đã mất dữ liệu chưa flush trong lần crash.

### Bầu leader không sạch (Unclean leader election): Nếu tất cả đều chết thì sao?

Lưu ý rằng đảm bảo của Kafka về việc không mất dữ liệu dựa trên điều kiện có ít nhất một replica còn đồng bộ. Nếu mọi node replicate một partition đều chết, đảm bảo này không còn đúng.

Tuy nhiên, một hệ thống thực tế cần làm điều gì đó hợp lý khi mọi replica đều chết. Nếu bạn đủ xui xẻo để gặp chuyện này, cần cân nhắc điều gì sẽ xảy ra. Có hai hành vi có thể hiện thực:

1. Chờ một replica trong ISR sống lại và chọn replica này làm leader (hy vọng nó vẫn còn đủ dữ liệu).
2. Chọn replica đầu tiên sống lại (không nhất thiết nằm trong ISR) làm leader.

Đây là một sự đánh đổi đơn giản giữa tính sẵn sàng và tính nhất quán. Nếu ta chờ các replica trong ISR, ta sẽ không khả dụng chừng nào các replica đó còn down. Nếu các replica đó bị phá huỷ hoặc dữ liệu của chúng bị mất, ta sẽ down vĩnh viễn. Ngược lại, nếu một replica không đồng bộ sống lại và ta cho phép nó trở thành leader, log của nó sẽ trở thành nguồn sự thật, dù nó không chắc chắn có mọi message đã commit. Mặc định từ phiên bản 0.11.0.0, Kafka chọn chiến lược thứ nhất và ưu tiên chờ một replica nhất quán. Hành vi này có thể thay đổi bằng thuộc tính cấu hình `unclean.leader.election.enable`, để hỗ trợ các trường hợp sử dụng mà thời gian hoạt động (uptime) được ưu tiên hơn tính nhất quán.

Tình thế khó xử này không chỉ riêng Kafka mới có. Nó tồn tại trong mọi sơ đồ dựa trên quorum. Ví dụ, trong sơ đồ bỏ phiếu đa số, nếu đa số server bị lỗi vĩnh viễn, bạn phải chọn hoặc mất 100% dữ liệu, hoặc vi phạm tính nhất quán bằng cách lấy những gì còn lại trên một server hiện có làm nguồn sự thật mới.

### Đảm bảo về tính sẵn sàng và độ bền (Availability and Durability Guarantees)

Khi ghi vào Kafka, producer có thể chọn chờ message được xác nhận bởi 0, 1 hay tất cả (-1) replica. Lưu ý rằng "được xác nhận bởi tất cả replica" không đảm bảo toàn bộ tập replica được phân công đều đã nhận message. Mặc định, khi acks=all, việc xác nhận xảy ra ngay khi mọi in-sync replica hiện tại đã nhận được message. Ví dụ, nếu một topic chỉ được cấu hình hai replica và một replica bị lỗi (tức chỉ còn một in-sync replica), thì các lần ghi chỉ định acks=all vẫn thành công. Tuy nhiên, các lần ghi này có thể bị mất nếu replica còn lại cũng bị lỗi. Dù điều này đảm bảo tính sẵn sàng tối đa cho partition, hành vi này có thể không mong muốn với một số người dùng ưu tiên độ bền hơn tính sẵn sàng. Vì vậy, chúng tôi cung cấp hai cấu hình topic có thể dùng để ưu tiên độ bền của message hơn tính sẵn sàng:

1. Tắt unclean leader election — nếu mọi replica đều không khả dụng, partition sẽ vẫn không khả dụng cho đến khi leader gần nhất khả dụng trở lại. Điều này thực chất là ưu tiên việc không khả dụng hơn rủi ro mất message. Xem phần trước về Unclean Leader Election để hiểu rõ hơn.
2. Chỉ định kích thước ISR tối thiểu — partition chỉ chấp nhận ghi nếu kích thước ISR lớn hơn một mức tối thiểu nhất định, để tránh mất các message chỉ được ghi vào một replica duy nhất mà sau đó replica này trở nên không khả dụng. Thiết lập này chỉ có hiệu lực nếu producer dùng acks=all, và đảm bảo message sẽ được xác nhận bởi ít nhất từng ấy in-sync replica. Thiết lập này mang lại sự đánh đổi giữa tính nhất quán và tính sẵn sàng. Kích thước ISR tối thiểu cao hơn đảm bảo tính nhất quán tốt hơn, vì message chắc chắn được ghi vào nhiều replica hơn, giảm khả năng bị mất. Tuy nhiên, nó làm giảm tính sẵn sàng, vì partition sẽ không khả dụng cho việc ghi nếu số in-sync replica giảm xuống dưới ngưỡng tối thiểu.

### Quản lý replica (Replica Management)

Phần thảo luận ở trên về log được replicate thực ra chỉ đề cập tới một log duy nhất, tức một topic partition. Tuy nhiên, một Kafka cluster sẽ quản lý hàng trăm hoặc hàng nghìn partition như vậy. Chúng tôi cố gắng cân bằng partition trong cluster theo kiểu xoay vòng (round-robin) để tránh dồn mọi partition của các topic khối lượng lớn vào một số ít node. Tương tự, chúng tôi cố gắng cân bằng leader để mỗi node là leader cho một phần tương ứng các partition của nó.

Việc tối ưu quá trình bầu leader cũng rất quan trọng, vì đó là khoảng thời gian không khả dụng then chốt. Một cách hiện thực bầu leader ngây thơ sẽ chạy một cuộc bầu chọn cho từng partition, với mọi partition mà một node đang host khi node đó bị lỗi. Như đã thảo luận ở phần replication, Kafka cluster có một vai trò đặc biệt gọi là "controller", chịu trách nhiệm quản lý việc đăng ký broker. Nếu controller phát hiện một broker bị lỗi, nó chịu trách nhiệm bầu một trong các thành viên còn lại của ISR làm leader mới. Kết quả là chúng tôi có thể gom nhiều thông báo thay đổi leader cần thiết lại với nhau, khiến quá trình bầu chọn rẻ hơn và nhanh hơn rất nhiều với số lượng partition lớn. Nếu bản thân controller bị lỗi, một controller khác sẽ được bầu.

## Log Compaction

Log compaction đảm bảo Kafka sẽ luôn giữ lại ít nhất giá trị cuối cùng đã biết của mỗi key message trong log dữ liệu của một topic partition. Nó giải quyết các trường hợp sử dụng và kịch bản như khôi phục state sau khi ứng dụng crash hoặc hệ thống lỗi, hay nạp lại cache sau khi ứng dụng khởi động lại trong quá trình bảo trì vận hành. Hãy đi sâu vào các trường hợp sử dụng này, rồi mô tả cách compaction hoạt động.

Đến giờ, chúng tôi mới chỉ mô tả cách tiếp cận đơn giản hơn cho việc lưu giữ dữ liệu, trong đó dữ liệu log cũ bị loại bỏ sau một khoảng thời gian cố định hoặc khi log đạt một kích thước định trước. Cách này hoạt động tốt với dữ liệu sự kiện mang tính thời điểm như logging, nơi mỗi record đứng độc lập. Tuy nhiên, một loại luồng dữ liệu quan trọng là log các thay đổi của dữ liệu có key và có thể thay đổi (ví dụ, các thay đổi của một bảng cơ sở dữ liệu).

Hãy thảo luận một ví dụ cụ thể về một luồng như vậy. Giả sử ta có một topic chứa địa chỉ email của người dùng; mỗi khi người dùng cập nhật địa chỉ email, ta gửi một message vào topic này với user id làm primary key. Giờ giả sử trong một khoảng thời gian, ta gửi các message sau cho user có id 123, mỗi message tương ứng với một lần đổi địa chỉ email (message của các id khác được lược bỏ):

```text
123 => bill@microsoft.com
        .
        .
        .
123 => bill@gatesfoundation.org
        .
        .
        .
123 => bill@gmail.com
```

Log compaction cho ta một cơ chế lưu giữ chi tiết hơn, đảm bảo giữ lại ít nhất lần cập nhật cuối cùng cho mỗi primary key (ví dụ `bill@gmail.com`). Nhờ vậy, chúng tôi đảm bảo log chứa một snapshot đầy đủ giá trị cuối cùng của mọi key, chứ không chỉ các key thay đổi gần đây. Điều này có nghĩa các consumer phía dưới có thể khôi phục state của chính mình từ topic này mà chúng tôi không phải giữ một log đầy đủ mọi thay đổi.

Hãy bắt đầu bằng việc xem một vài trường hợp sử dụng mà điều này hữu ích, rồi ta sẽ xem cách dùng nó.

1. _Subscribe thay đổi của cơ sở dữ liệu_ (Database change subscription). Thường cần có một tập dữ liệu ở nhiều hệ thống dữ liệu, và thường một trong số đó là một loại cơ sở dữ liệu (RDBMS hoặc có thể là một key-value store kiểu mới). Ví dụ, bạn có thể có một cơ sở dữ liệu, một cache, một search cluster và một Hadoop cluster. Mỗi thay đổi trong cơ sở dữ liệu sẽ cần được phản ánh vào cache, search cluster, và cuối cùng vào Hadoop. Nếu chỉ xử lý các cập nhật thời gian thực, bạn chỉ cần log gần đây. Nhưng nếu muốn có thể nạp lại cache hoặc khôi phục một search node bị lỗi, bạn có thể cần một tập dữ liệu đầy đủ.
2. _Event sourcing_. Đây là một phong cách thiết kế ứng dụng đặt việc xử lý truy vấn cùng chỗ với thiết kế ứng dụng, và dùng một log các thay đổi làm kho lưu trữ chính của ứng dụng.
3. _Ghi nhật ký (journaling) cho tính sẵn sàng cao_. Một process thực hiện tính toán local có thể được làm cho chịu lỗi bằng cách ghi ra log các thay đổi nó thực hiện trên state local, để một process khác có thể nạp lại các thay đổi này và tiếp tục nếu process ban đầu bị lỗi. Một ví dụ cụ thể là xử lý việc đếm, tổng hợp (aggregation) và các xử lý kiểu "group by" khác trong một hệ thống truy vấn luồng. Samza, một framework xử lý luồng thời gian thực, [dùng tính năng này](https://samza.apache.org/learn/documentation/0.7.0/container/state-management.html) cho đúng mục đích đó.

Trong mỗi trường hợp này, chủ yếu cần xử lý luồng thay đổi thời gian thực; nhưng thỉnh thoảng, khi một máy bị crash hoặc dữ liệu cần được nạp lại hay xử lý lại, cần thực hiện một lần nạp đầy đủ. Log compaction cho phép phục vụ cả hai trường hợp sử dụng này từ cùng một topic nền. Phong cách sử dụng log này được mô tả chi tiết hơn trong [bài blog này](https://engineering.linkedin.com/distributed-systems/log-what-every-software-engineer-should-know-about-real-time-datas-unifying).

Ý tưởng chung khá đơn giản. Nếu ta có thời gian lưu giữ log vô hạn, và ta ghi log mọi thay đổi trong các trường hợp trên, thì ta đã nắm được state của hệ thống tại mọi thời điểm kể từ khi nó bắt đầu. Dùng log đầy đủ này, ta có thể khôi phục về bất kỳ thời điểm nào bằng cách phát lại N record đầu tiên trong log. Log đầy đủ giả định này không thực tế lắm với các hệ thống cập nhật một record nhiều lần, vì log sẽ tăng không giới hạn ngay cả với một tập dữ liệu ổn định. Cơ chế lưu giữ log đơn giản — loại bỏ các cập nhật cũ — sẽ giới hạn dung lượng, nhưng log không còn là cách để khôi phục state hiện tại nữa: giờ khôi phục từ đầu log không còn tái tạo được state hiện tại, vì các cập nhật cũ có thể hoàn toàn không còn.

Log compaction là một cơ chế cho phép lưu giữ chi tiết hơn theo từng record, thay vì lưu giữ thô theo thời gian. Ý tưởng là xoá có chọn lọc những record mà ta đã có một cập nhật mới hơn với cùng primary key. Bằng cách này, log được đảm bảo có ít nhất state cuối cùng của mỗi key.

Chính sách lưu giữ này có thể đặt cho từng topic, nên một cluster có thể có một số topic áp dụng lưu giữ theo kích thước hoặc thời gian, và các topic khác áp dụng lưu giữ bằng compaction.

Chức năng này lấy cảm hứng từ một trong những thành phần hạ tầng lâu đời và thành công nhất của LinkedIn — một dịch vụ cache changelog cơ sở dữ liệu tên là [Databus](https://github.com/linkedin/databus). Khác với phần lớn các hệ thống lưu trữ dạng log, Kafka được xây dựng cho việc subscribe và tổ chức dữ liệu cho việc đọc ghi tuần tự nhanh. Khác với Databus, Kafka đóng vai trò kho lưu trữ nguồn sự thật (source-of-truth), nên nó hữu ích cả trong những tình huống mà nguồn dữ liệu phía trên không thể phát lại được.

### Cơ bản về Log Compaction

Dưới đây là hình tổng quan cho thấy cấu trúc logic của một Kafka log cùng offset của mỗi message.

![Cấu trúc log cleaner](https://kafka.apache.org/44/images/log_cleaner_anatomy.png)

Phần đầu (head) của log giống hệt một Kafka log truyền thống. Nó có các offset dày đặc, tuần tự và giữ lại mọi message. Log compaction thêm một tuỳ chọn để xử lý phần đuôi (tail) của log. Hình trên cho thấy một log có phần đuôi đã được compact. Lưu ý rằng message trong phần đuôi của log vẫn giữ offset ban đầu được cấp khi chúng được ghi lần đầu — offset đó không bao giờ thay đổi. Cũng lưu ý rằng mọi offset vẫn là vị trí hợp lệ trong log, ngay cả khi message có offset đó đã bị compact mất; trong trường hợp này, vị trí đó không thể phân biệt với offset cao hơn kế tiếp có xuất hiện trong log. Ví dụ, trong hình trên, các offset 36, 37 và 38 đều là các vị trí tương đương, và một lần đọc bắt đầu ở bất kỳ offset nào trong số này sẽ trả về một message set bắt đầu từ 38.

Compaction cũng cho phép xoá. Một message có key và payload null sẽ được coi là lệnh xoá khỏi log. Record như vậy đôi khi được gọi là _tombstone_ (bia mộ). Dấu xoá này sẽ khiến mọi message trước đó có cùng key bị xoá (cũng như mọi message mới có key đó), nhưng dấu xoá đặc biệt ở chỗ bản thân chúng cũng sẽ bị dọn khỏi log sau một khoảng thời gian để giải phóng dung lượng. Thời điểm mà dấu xoá không còn được giữ lại được đánh dấu là "delete retention point" trong sơ đồ trên.

Compaction được thực hiện ở chế độ nền bằng cách định kỳ sao chép lại các log segment. Việc dọn dẹp không chặn việc đọc, và có thể được giới hạn tốc độ để không dùng quá một lượng throughput I/O có thể cấu hình, tránh ảnh hưởng tới producer và consumer. Quá trình thực tế compact một log segment trông như sau:

![Quá trình log compaction](https://kafka.apache.org/44/images/log_compaction.png)

### Log compaction cung cấp những đảm bảo gì?

Log compaction đảm bảo những điều sau:

1. Mọi consumer luôn bắt kịp trong phạm vi phần đầu (head) của log sẽ thấy mọi message được ghi; các message này sẽ có offset tuần tự. Cấu hình `min.compaction.lag.ms` của topic có thể dùng để đảm bảo khoảng thời gian tối thiểu phải trôi qua sau khi một message được ghi trước khi nó có thể bị compact, tức là nó đặt giới hạn dưới cho thời gian mỗi message ở lại trong phần đầu (chưa compact). Cấu hình `max.compaction.lag.ms` của topic có thể dùng để đảm bảo độ trễ tối đa giữa thời điểm một message được ghi và thời điểm message đủ điều kiện bị compact.
2. Thứ tự của message luôn được giữ nguyên. Compaction sẽ không bao giờ sắp xếp lại message, chỉ xoá bớt một số.
3. Offset của một message không bao giờ thay đổi. Nó là định danh vĩnh viễn cho một vị trí trong log.
4. Mọi consumer đi từ đầu log sẽ thấy ít nhất state cuối cùng của mọi record theo thứ tự chúng được ghi. Ngoài ra, mọi dấu xoá của các record đã bị xoá đều sẽ được thấy, với điều kiện consumer tới được phần đầu của log trong khoảng thời gian ngắn hơn thiết lập `delete.retention.ms` của topic (mặc định là 24 giờ). Nói cách khác: vì việc xoá dấu xoá diễn ra đồng thời với việc đọc, consumer có thể bỏ lỡ dấu xoá nếu nó tụt lại quá `delete.retention.ms`.

### Chi tiết về Log Compaction

Log compaction được xử lý bởi log cleaner, một pool các thread nền sao chép lại các file log segment, xoá những record có key xuất hiện trong phần đầu của log. Mỗi thread compactor hoạt động như sau:

1. Nó chọn log có tỷ lệ phần đầu so với phần đuôi cao nhất.
2. Nó tạo một bản tóm tắt ngắn gọn về offset cuối cùng của mỗi key trong phần đầu của log.
3. Nó sao chép lại log từ đầu đến cuối, xoá những key có lần xuất hiện muộn hơn trong log. Các segment mới, đã được dọn sạch, được hoán đổi vào log ngay lập tức, nên dung lượng đĩa bổ sung cần thiết chỉ là một log segment thêm (chứ không phải một bản sao đầy đủ của log).
4. Bản tóm tắt của phần đầu log về cơ bản chỉ là một hash table gọn về dung lượng. Nó dùng đúng 24 byte cho mỗi mục. Kết quả là với 8GB cleaner buffer, một lượt dọn có thể dọn khoảng 366GB phần đầu log (giả sử message 1kB).

### Cấu hình Log Cleaner

Log cleaner được bật mặc định, khởi động pool các thread cleaner. Compaction chỉ chạy với các topic có cleanup policy bao gồm `compact`. Để biến compaction thành mặc định của broker cho các topic không tự đặt cleanup policy, thêm cấu hình broker sau vào `server.properties`:

```properties
log.cleanup.policy=compact
```

Để bật compaction cho một topic riêng lẻ, đặt cấu hình topic `cleanup.policy=compact` khi tạo hoặc thay đổi topic. Cấu hình cấp topic ghi đè giá trị mặc định của broker, như được ghi trong tài liệu [tại đây](https://kafka.apache.org/documentation.html#topicconfigs). Log cleaner có thể được cấu hình để giữ lại một lượng tối thiểu phần "đầu" chưa compact của log. Điều này được bật bằng cách đặt độ trễ compaction theo thời gian.

```properties
log.cleaner.min.compaction.lag.ms
```

Cấu hình này có thể dùng để ngăn các message mới hơn một độ tuổi message tối thiểu bị compact. Nếu không đặt, mọi log segment đều đủ điều kiện compaction, trừ segment cuối cùng, tức segment đang được ghi vào. Segment đang hoạt động (active segment) sẽ không bị compact ngay cả khi mọi message của nó đều cũ hơn độ trễ compaction tối thiểu. Log cleaner có thể được cấu hình để đảm bảo một độ trễ tối đa, sau đó phần "đầu" chưa compact của log trở nên đủ điều kiện log compaction.

```properties
log.cleaner.max.compaction.lag.ms
```

Cấu hình này có thể dùng để ngăn các log có tốc độ produce thấp không đủ điều kiện compaction trong một khoảng thời gian không giới hạn. Nếu không đặt, các log không vượt quá min.cleanable.dirty.ratio sẽ không được compact.

Vì active segment không bao giờ bị compact (như đã nói ở trên), record chỉ trở nên đủ điều kiện compaction thông qua việc roll active segment. Với một topic compacted, active segment được roll khi một trong các điều kiện sau xảy ra trước: nó tăng tới segment.bytes, hoặc tuổi của nó đạt giá trị nhỏ hơn giữa segment.ms và max.compaction.lag.ms. Vì vậy max.compaction.lag.ms chi phối hai điều khác nhau. Thứ nhất, nó kích hoạt việc roll active segment bằng cách hạ ngưỡng roll theo thời gian thực tế xuống giá trị nhỏ hơn giữa segment.ms và max.compaction.lag.ms, đưa các record cũ hơn ra khỏi active segment. Thứ hai, sau đó max.compaction.lag.ms khiến các record đã được roll đủ điều kiện compaction, ngay cả khi dirty ratio của log thấp hơn min.cleanable.dirty.ratio.

Lưu ý rằng hạn chót compaction này không phải một đảm bảo cứng, vì nó vẫn phụ thuộc vào việc có sẵn thread log cleaner và thời gian compaction thực tế. Bạn nên theo dõi các metric uncleanable-partitions-count, max-clean-time-secs và max-compaction-delay-secs.

Các cấu hình cleaner khác được mô tả [tại đây](https://kafka.apache.org/documentation.html#brokerconfigs).

## Quota

Kafka cluster có khả năng áp đặt quota lên các request để kiểm soát tài nguyên broker mà client sử dụng. Kafka broker có thể áp đặt hai loại quota client cho mỗi nhóm client dùng chung một quota:

1. Quota băng thông mạng định nghĩa ngưỡng tốc độ byte (từ 0.9)
2. Quota tốc độ request định nghĩa ngưỡng sử dụng CPU dưới dạng phần trăm của các thread network và I/O (từ 0.11)

### Vì sao cần quota?

Producer và consumer có thể produce/tiêu thụ khối lượng dữ liệu rất lớn, hoặc sinh request với tốc độ rất cao, từ đó độc chiếm tài nguyên broker, gây nghẽn mạng, và nói chung gây từ chối dịch vụ (DOS) cho các client khác lẫn chính các broker. Có quota sẽ bảo vệ khỏi những vấn đề này, và càng quan trọng hơn trong các cluster đa người thuê lớn, nơi một nhóm nhỏ client cư xử không tốt có thể làm giảm trải nghiệm của những client cư xử tốt. Thực tế, khi vận hành Kafka như một dịch vụ, quota còn giúp áp đặt giới hạn API theo một hợp đồng đã thoả thuận.

### Nhóm client (Client groups)

Danh tính của Kafka client là user principal, đại diện cho một người dùng đã xác thực trong một cluster bảo mật. Trong cluster hỗ trợ client chưa xác thực, user principal là một nhóm người dùng chưa xác thực do broker chọn bằng một `PrincipalBuilder` có thể cấu hình. Client-id là một nhóm logic các client với một tên có ý nghĩa do ứng dụng client chọn. Bộ (user, client-id) định nghĩa một nhóm logic an toàn các client dùng chung cả user principal lẫn client-id.

Quota có thể được áp dụng cho các nhóm (user, client-id), user hoặc client-id. Với một kết nối nhất định, quota cụ thể nhất khớp với kết nối sẽ được áp dụng. Mọi kết nối của một nhóm quota dùng chung quota cấu hình cho nhóm đó. Ví dụ, nếu (user="test-user", client-id="test-client") có quota produce là 10MB/giây, quota này được chia sẻ giữa mọi instance producer của user "test-user" với client-id "test-client".

### Cấu hình quota (Quota Configuration)

Cấu hình quota có thể được định nghĩa cho các nhóm (user, client-id), user và client-id. Có thể ghi đè quota mặc định ở bất kỳ mức quota nào cần quota cao hơn (hoặc thậm chí thấp hơn). Cơ chế này tương tự việc ghi đè cấu hình log theo từng topic. Các giá trị ghi đè quota cho user và (user, client-id) được ghi vào metadata log. Các giá trị ghi đè này được mọi broker đọc và có hiệu lực ngay lập tức. Điều này cho phép thay đổi quota mà không cần rolling restart toàn bộ cluster. Xem tại đây để biết chi tiết. Quota mặc định cho mỗi nhóm cũng có thể được cập nhật động bằng cùng cơ chế.

Thứ tự ưu tiên của cấu hình quota là:

1. quota khớp cả user và client-id
2. quota khớp user và client-id mặc định
3. quota khớp user
4. quota user mặc định và khớp client-id
5. quota user mặc định và client-id mặc định
6. quota user mặc định
7. quota khớp client-id
8. quota client-id mặc định

### Quota băng thông mạng (Network Bandwidth Quotas)

Quota băng thông mạng được định nghĩa là ngưỡng tốc độ byte cho mỗi nhóm client dùng chung một quota. Mặc định, mỗi nhóm client riêng biệt nhận một quota cố định tính bằng byte/giây do cluster cấu hình. Quota này được định nghĩa theo từng broker. Mỗi nhóm client có thể publish/fetch tối đa X byte/giây trên mỗi broker trước khi client bị giới hạn tốc độ (throttle).

### Quota tốc độ request (Request Rate Quotas)

Quota tốc độ request được định nghĩa là phần trăm thời gian một client có thể dùng trên các thread I/O xử lý request và các thread network của mỗi broker trong một cửa sổ quota. Quota `n%` đại diện cho `n%` của một thread, nên quota được tính trên tổng năng lực `((num.io.threads + num.network.threads) * 100)%`. Mỗi nhóm client có thể dùng tổng phần trăm tối đa `n%` trên mọi thread I/O và network trong một cửa sổ quota trước khi bị throttle. Vì số thread cấp cho I/O và network thường dựa trên số core có trên máy broker, quota tốc độ request đại diện cho tổng phần trăm CPU mà mỗi nhóm client dùng chung quota có thể sử dụng.

### Thực thi (Enforcement)

Mặc định, mỗi nhóm client riêng biệt nhận một quota cố định do cluster cấu hình. Quota này được định nghĩa theo từng broker. Mỗi client có thể dùng quota này trên mỗi broker trước khi bị throttle. Chúng tôi quyết định rằng định nghĩa quota theo từng broker tốt hơn nhiều so với có một băng thông cố định toàn cluster cho mỗi client, vì cách đó sẽ cần một cơ chế chia sẻ mức sử dụng quota của client giữa mọi broker. Việc làm đúng điều này có thể khó hơn cả việc hiện thực quota!

Broker phản ứng thế nào khi phát hiện vi phạm quota? Trong giải pháp của chúng tôi, trước tiên broker tính lượng độ trễ cần thiết để đưa client vi phạm về dưới quota, và trả về ngay một phản hồi kèm độ trễ đó. Với fetch request, phản hồi sẽ không chứa dữ liệu nào. Sau đó, broker tắt tiếng (mute) kênh tới client, không xử lý request từ client nữa, cho đến khi hết độ trễ. Khi nhận được phản hồi có độ trễ khác 0, Kafka client cũng sẽ không gửi thêm request tới broker trong suốt thời gian trễ. Vì vậy, request từ một client bị throttle thực chất bị chặn từ cả hai phía. Ngay cả với các hiện thực client cũ không tôn trọng phản hồi độ trễ từ broker, áp lực ngược (back pressure) mà broker áp dụng bằng cách mute socket channel vẫn có thể xử lý việc throttle các client cư xử không tốt. Những client gửi thêm request tới kênh bị throttle sẽ chỉ nhận được phản hồi sau khi hết độ trễ.

Tốc độ byte và mức sử dụng thread được đo trên nhiều cửa sổ nhỏ (ví dụ 30 cửa sổ, mỗi cửa sổ 1 giây) để phát hiện và khắc phục vi phạm quota nhanh chóng. Thông thường, cửa sổ đo lớn (ví dụ 10 cửa sổ, mỗi cửa sổ 30 giây) dẫn tới những đợt traffic bùng nổ lớn, theo sau là độ trễ dài, không tốt về mặt trải nghiệm người dùng.

---

Trang trước: [Configuration Provider](<../03 - Configuration/12-configuration-providers.md>) · Trang tiếp theo: [Giao thức](02-protocol.md)
