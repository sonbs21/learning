# Tinh chỉnh runtime (Runtime Tuning)

> Nguồn: <https://www.rabbitmq.com/docs/runtime>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

RabbitMQ chạy trên [máy ảo Erlang](https://erlang.org) và runtime. Phải cài một [phiên bản Erlang tương thích](https://www.rabbitmq.com/docs/which-erlang) để chạy RabbitMQ.

Erlang runtime gồm một số thành phần RabbitMQ dùng. Các thành phần quan trọng nhất với hướng dẫn này là

 * Máy ảo Erlang thực thi code
 * `epmd` phân giải tên node trên một host thành [cổng giao tiếp giữa các node](../06-networking/06-01-networking.md)

Hướng dẫn này tập trung vào máy ảo. Để có cái nhìn tổng quan về `epmd`, xem [hướng dẫn về mạng](../06-networking/06-01-networking.md#distribution-port-range).

Các chủ đề gồm:

 * Cách [cấu hình thiết lập Erlang VM cho node RabbitMQ](#vm-settings)
 * [Scheduler của runtime](#scheduling): là gì, liên quan tới core CPU thế nào, v.v.
 * [Metric hoạt động của thread](#thread-stats) trong runtime: thời gian scheduler và CPU được dùng vào đâu
 * Các tính năng của runtime ảnh hưởng tới [mức sử dụng CPU](#cpu)
 * Cách [giảm mức sử dụng CPU](#cpu-reduce-idle-usage) trên node chịu tải vừa hoặc nhẹ
 * Thiết lập [bộ cấp phát memory](#allocators)
 * [Giới hạn file handle mở](#open-file-handle-limit)
 * Kích thước [buffer giao tiếp giữa các node](#distribution-buffer)
 * [Giới hạn tiến trình Erlang](#erlang-process-limit)
 * [Crash dump của Erlang](#crash-dumps)
 * [Việc dùng atom](#atom-usage)

<a id="vm-settings"></a>
## Thiết lập VM (VM Settings)

Erlang VM có rất nhiều [tùy chọn cấu hình được](https://erlang.org/doc/man/erl.html), gồm thiết lập scheduler của tiến trình, cấp phát memory, dọn rác, I/O, v.v. Tinh chỉnh các cờ này có thể thay đổi đáng kể hành vi runtime của node.

<a id="configure"></a>
### Cấu hình các cờ (Configuring Flags)

Có thể cấu hình phần lớn thiết lập bằng [biến môi trường](../02-configuration/02-00-configure.md#supported-environment-variables). Một số thiết lập có biến riêng, số khác chỉ thay đổi được bằng các biến chung sau, điều khiển những cờ mà script khởi động của RabbitMQ truyền cho máy ảo Erlang.

Các biến chung là

 * `RABBITMQ_SERVER_ERL_ARGS` cho phép ghi đè mọi cờ VM, kể cả các mặc định do script của RabbitMQ đặt
 * `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` cho phép thêm một tập cờ vào các mặc định do script của RabbitMQ đặt
 * `RABBITMQ_CTL_ERL_ARGS` điều khiển cờ VM của [công cụ CLI](../01-cli/01-00-cli.md)

Trong phần lớn trường hợp, `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` là lựa chọn khuyến nghị. Có thể dùng nó để ghi đè mặc định một cách an toàn. Ví dụ, nếu bỏ sót một cờ quan trọng trong `RABBITMQ_SERVER_ERL_ARGS`, đặc tính hiệu năng của runtime hoặc giới hạn hệ thống có thể bị ảnh hưởng ngoài ý muốn.

Như các biến môi trường khác RabbitMQ dùng, có thể [đặt `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` và các biến tương tự bằng một file biến môi trường riêng](../02-configuration/02-00-configure.md#customise-environment).

<a id="cpu"></a>
## Mức sử dụng CPU (CPU Utilisation)

Mức sử dụng CPU là chủ đề tùy thuộc workload. Nói chung, khi workload có nhiều queue, connection và channel hơn số core CPU, mọi core sẽ được dùng mà không cần cấu hình gì.

Runtime cung cấp một số tính năng điều khiển cách dùng các core.

<a id="scheduling"></a>
### Scheduler của runtime (Runtime Schedulers)

Scheduler trong runtime giao việc cho các kernel thread thực hiện. Chúng thực thi code, thực hiện I/O, chạy timer, v.v. Scheduler có một số thiết lập có thể ảnh hưởng tới hiệu năng tổng thể của hệ thống, mức sử dụng CPU, độ trễ và các đặc tính runtime khác của node.

Theo mặc định runtime khởi động một scheduler cho mỗi core CPU phát hiện được. Từ Erlang 23, việc này [có tính tới hạn mức CPU](http://blog.erlang.org/OTP-23-Highlights/) trong môi trường container như Docker và Kubernetes.

Có thể đặt tường minh số scheduler bằng cờ `+S`. Ví dụ sau cấu hình node khởi động 4 scheduler kể cả khi nó phát hiện có nhiều core hơn:

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+S 4:4"
```

Phần lớn thời gian hành vi mặc định hoạt động tốt. Trong môi trường dùng chung hoặc hạn chế CPU (gồm cả môi trường container), có thể cần cấu hình tường minh số scheduler.

<a id="cpu-contention"></a>
### Tranh chấp tài nguyên CPU (CPU Resource Contention)

Runtime giả định nó không chia sẻ tài nguyên CPU với công cụ hoặc tenant khác. Nếu thực tế có chia sẻ, cơ chế lập lịch được dùng có thể trở nên rất kém hiệu quả và khiến độ trễ của một số thao tác tăng đáng kể (tới vài bậc độ lớn).

Nghĩa là trong phần lớn trường hợp, rất không nên đặt node RabbitMQ chung với các công cụ khác hoặc áp dụng chia lát thời gian CPU, vì sẽ cho hiệu năng dưới mức tối ưu.

<a id="busy-waiting"></a>
### Chờ bận của scheduler (Scheduler Busy Waiting)

Runtime có thể cho scheduler ngủ khi hết việc để thực thi. Đưa chúng hoạt động trở lại tốn một chi phí nhất định, nên với một số workload, không làm vậy có thể có lợi.

Có thể so sánh với một nhà máy có nhiều băng chuyền. Khi một băng hết hàng, có thể dừng nó. Nhưng khi lại có việc cho nó, khởi động lại sẽ mất thời gian. Thay vào đó, có thể để băng chuyền chạy phỏng đoán thêm một khoảng thời gian.

Theo mặc định, node RabbitMQ cấu hình scheduler của runtime tắt việc chờ phỏng đoán. Điều này có lợi cho các workload có thể có những khoảng không hoạt động trên một connection, channel, session, queue hoặc replica của stream.

Việc chờ bận phỏng đoán được điều khiển bằng [`+sbwt` và các cờ runtime liên quan](https://erlang.org/doc/man/erl.html):

```bash
# This is the default used by modern RabbitMQ versions: it disables speculative
# busy waiting.
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+sbwt none +sbwtdcpu none +sbwtdio none"
```

Tắt chờ phỏng đoán giúp giảm mức dùng CPU trên hệ thống có tài nguyên CPU hạn chế hoặc kiểu burstable.

Để xác định scheduler dành bao nhiêu thời gian cho chờ bận, xem [metric hoạt động của thread](#thread-stats). Chờ bận thường được tính là thời gian system trong output của các công cụ như `top` và `pidstat`.

<a id="scheduler-bind-type"></a>
### Gắn scheduler với core CPU (Scheduler-to-CPU Core Binding)

Số scheduler không phải lúc nào cũng khớp số core CPU khả dụng, và số core CPU không nhất thiết tương ứng với số hardware thread (ví dụ do hyperthreading). Vì vậy runtime phải quyết định cách gắn scheduler với hardware thread, core CPU và NUMA node.

Có vài chiến lược gắn. Có thể chỉ định chiến lược mong muốn bằng biến môi trường `RABBITMQ_SCHEDULER_BIND_TYPE` hoặc giá trị của [cờ runtime `+stbt`](http://erlang.org/doc/man/erl.html).

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+stbt nnts"
```

```bash
RABBITMQ_SCHEDULER_BIND_TYPE="nnts"
```

Lưu ý chiến lược chỉ có hiệu lực nếu runtime phát hiện được topology CPU trong môi trường đó.

Các giá trị hợp lệ là:

 * `db` (mặc định, bí danh của `tnnps` trong dòng phát hành Erlang hiện tại)
 * `tnnps`
 * `nnts`
 * `nnps`
 * `ts`
 * `ps`
 * `s`
 * `ns`

Xem mô tả chi tiết hơn ở [tài liệu về cờ VM](http://erlang.org/doc/man/erl.html).

<a id="cpu-reduce-idle-usage"></a>
### Giảm mức dùng CPU (Reducing CPU Usage)

Mức dùng CPU về bản chất là metric phụ thuộc nhiều vào workload. Một số workload tự nhiên dùng nhiều CPU hơn. Số khác dùng [các tính năng nặng về đĩa như quorum queue](https://www.rabbitmq.com/blog/2020/04/21/quorum-queues-and-why-disks-matter), và nếu throughput I/O đĩa không đủ, tài nguyên CPU sẽ bị lãng phí trong lúc node chờ bận các thao tác I/O hoàn tất.

Có thể áp dụng vài khuyến nghị chung cho các hệ thống "chịu tải vừa", nơi một tỷ lệ lớn hoặc phần lớn connection và queue thỉnh thoảng không hoạt động. Nói cách khác, trong phần này ta coi mọi hệ thống không chạy quanh công suất đỉnh là "chịu tải vừa".

Hệ thống như vậy thường giảm được mức dùng CPU bằng vài bước đơn giản. Các khuyến nghị này có thể giảm đáng kể mức dùng CPU với một số workload: xem [ví dụ từ cộng đồng này](https://groups.google.com/forum/#!msg/rabbitmq-users/6jGtaHINmNM/rc1rR1PqAwAJ).

#### Thu thập thống kê thread của runtime (Collect Runtime Thread Statistics)

Thu thập dữ liệu [thống kê hoạt động thread của runtime](#thread-stats) để hiểu thời gian scheduler và CPU được dùng thế nào. Đây là bước cực kỳ quan trọng để ra quyết định có cơ sở.

#### Tắt chờ bận phỏng đoán của scheduler (Turn off Speculative Scheduler Busy Waiting)

Nếu việc [chờ bận phỏng đoán của scheduler](#busy-waiting) đã bị tùy chỉnh, hãy tắt nó bằng [`+sbwt` và các cờ runtime liên quan](https://erlang.org/doc/man/erl.html):

```bash
# This is the default used by modern RabbitMQ versions: it disables speculative
# busy waiting.
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+sbwt none +sbwtdcpu none +sbwtdio none"
```

#### Giảm tần suất phát thống kê (tăng khoảng thời gian phát thống kê) (Reduce Statistics Emission Frequency (Increase the Statistics Emission Interval))

Tăng [khoảng thời gian phát thống kê](../../how-to-use-rabbitmq/06-plugins/06-01-management.md#statistics-interval) từ mặc định 5 giây lên 15 hoặc 30 giây. Việc này giảm hoạt động định kỳ mà mọi connection, channel và queue thực hiện, kể cả khi chúng không có thao tác nào từ client. Với phần lớn công cụ giám sát, [tần suất giám sát](../../how-to-monitor-rabbitmq/monitoring.md#monitoring-frequency) như vậy là đủ hoặc thậm chí tối ưu.

<a id="thread-stats"></a>
## Thống kê thread (Thread Statistics)

Công cụ CLI của RabbitMQ cung cấp một số [metric](../../how-to-monitor-rabbitmq/monitoring.md) giúp dễ suy luận hơn về hoạt động thread của runtime.

```bash
rabbitmq-diagnostics runtime_thread_stats
```

là lệnh tạo bản phân rã cách các thread dùng thời gian của mình.

Output của lệnh là một bảng có tỷ lệ phần trăm theo hoạt động của thread:

 * `emulator`: thực thi code nói chung
 * `port`: hoạt động I/O bên ngoài (I/O socket, I/O file, tiến trình con)
 * `gc`: thực hiện dọn rác
 * `check_io`: kiểm tra sự kiện I/O
 * `other`, `aux`: chờ bận, quản lý timer, mọi tác vụ khác
 * `sleep`: ngủ (trạng thái rảnh)

Tỷ lệ hoạt động đáng kể ở trạng thái I/O bên ngoài có thể cho thấy node và/hoặc client đã dùng hết năng lực đường truyền mạng. Có thể xác nhận bằng [metric hạ tầng](../../how-to-monitor-rabbitmq/monitoring.md).

Tỷ lệ hoạt động đáng kể ở trạng thái ngủ có thể cho thấy node chịu tải nhẹ, hoặc cấu hình scheduler của runtime chưa tối ưu với phần cứng và workload hiện có.

<a id="allocators"></a>
## Thiết lập bộ cấp phát memory (Memory Allocator Settings)

Runtime quản lý (cấp phát và giải phóng) memory. Quản lý memory của runtime là chủ đề phức tạp với [nhiều tham số tinh chỉnh được](http://erlang.org/doc/man/erts_alloc.html). Phần này chỉ trình bày những điều cơ bản.

Memory được cấp phát theo block từ các vùng lớn hơn đã cấp phát trước gọi là carrier. Các thiết lập điều khiển kích thước carrier, kích thước block, chiến lược cấp phát memory, v.v. thường được gọi là thiết lập bộ cấp phát.

Tùy thiết lập bộ cấp phát được dùng và workload, RabbitMQ có thể gặp [phân mảnh memory](https://en.wikipedia.org/wiki/Fragmentation_(computing)) ở các mức độ khác nhau. Tìm ra thiết lập hợp nhất với workload của bạn là việc thử, đo (thu thập metric) và sai. Lưu ý không tránh được một mức độ phân mảnh nào đó.

Đây là các đối số bộ cấp phát được dùng mặc định:

```bash
RABBITMQ_DEFAULT_ALLOC_ARGS="+MBas ageffcbf +MHas ageffcbf +MBlmbcs 512 +MHlmbcs 512 +MMmcs 30"
```

<a id="allocator-tuning"></a>
### Khuyến nghị tinh chỉnh chung (General Tuning Recommendations)

Thay vì ghi đè `RABBITMQ_DEFAULT_ALLOC_ARGS`, hãy thêm các cờ cần ghi đè vào `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS`. Chúng được ưu tiên hơn các cờ mặc định. Vì vậy node khởi động với giá trị `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS` sau

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+MHlmbcs 8192"
```

sẽ có các thiết lập bộ cấp phát hiệu lực như sau:

```bash
"+MBas ageffcbf +MHas ageffcbf +MBlmbcs 512 +MHlmbcs 8192 +MMmcs 30"
```

<a id="allocator-super-carriers"></a>
### Dùng các vùng memory liền kề lớn hơn (super carrier) (Using Larger Contiguous Memory Blocks (Super Carriers))

Có thể cấu hình runtime cấp phát trước một vùng memory lớn khi node khởi động. Với một số workload, điều này có thể giảm đáng kể phân mảnh memory và độ trễ cấp phát, tăng throughput.

Để cấu hình node dùng một vùng cấp phát trước 1 GiB (1024 MiB), thêm `+MMscs 1024` vào đối số khởi động VM bằng `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS`:

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+MMscs 1024"
```

Giá trị tính bằng MiB. Ví dụ sau cấp phát trước một vùng lớn hơn, 4 GiB:

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+MMscs 4096"
```

Một cờ bổ sung, `+MMscrpm`, điều khiển cách memory cấp phát trước được dành sẵn khi node khởi động:

 * Với `+MMscrpm true` (mặc định), memory vật lý được dành sẵn khi node khởi động
 * Với `+MMscrpm false`, chỉ không gian địa chỉ ảo được dành sẵn (trên Linux, [dùng `MAP_NORESERVE`](https://man7.org/linux/man-pages/man2/mmap.2.html)); memory vật lý được cấp phát khi cần

<a id="allocator-carrier-size"></a>
### Giới hạn kích thước carrier (Carrier Size Limits)

Các cờ `+MBlmbcs` và `+MHlmbcs` (viết tắt của "largest multiblock carrier size") điều khiển các khối memory do runtime cấp phát (gọi là carrier) được lớn tới đâu.

Workload có message lớn hơn có thể hưởng lợi khi tăng giới hạn:

```bash
# Increases binary carrier limit to 2048 KiB (2 MiB)
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+MBlmbcs 2048"

# Increases binary carrier limit to 8192 KiB (8 MiB) for workloads with even larger messages
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+MBlmbcs 8192"
```

Để biết các thiết lập khác, xem [tài liệu runtime về bộ cấp phát](http://erlang.org/doc/man/erts_alloc.html).

<a id="open-file-handle-limit"></a>
## Giới hạn file handle mở (Open File Handle Limit)

Phần lớn hệ điều hành giới hạn số file handle có thể mở cùng lúc. Khi một tiến trình hệ điều hành (như Erlang VM của RabbitMQ) chạm giới hạn, nó không mở được file mới hay nhận thêm connection TCP nào nữa.

Giới hạn này được trình bày chi tiết ở [hướng dẫn về mạng](../06-networking/06-01-networking.md#open-file-handle-limit). Lưu ý không thể cấu hình nó bằng cờ Erlang VM.

<a id="distribution-buffer"></a>
## Kích thước buffer giao tiếp giữa các node (Inter-node Communication Buffer Size)

Lưu lượng giữa một cặp node dùng một connection TCP với một buffer gọi là buffer giao tiếp giữa các node. Kích thước mặc định là 128 MB. Đây là mặc định hợp lý cho phần lớn workload. Trong một số môi trường, lưu lượng giữa các node có thể rất nặng và chạm dung lượng của buffer. Các workload khác mà mặc định không phù hợp là khi truyền message rất lớn (chẳng hạn hàng trăm megabyte) không vừa buffer.

Khi đó có thể tăng giá trị bằng biến môi trường `RABBITMQ_DISTRIBUTION_BUFFER_SIZE` hoặc [cờ VM `+zdbbl`](http://erlang.org/doc/man/erl.html). Giá trị tính bằng kilobyte:

```bash
RABBITMQ_DISTRIBUTION_BUFFER_SIZE=192000
```

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+zdbbl 192000"
```

Khi buffer dao động quanh mức đầy, node sẽ [ghi log](../02-configuration/02-02-logging.md) một cảnh báo nhắc tới cổng phân tán bận (`busy_dist_port`):

```ini
2019-04-06 22:48:19.031 [warning] <0.242.0> rabbit_sysmon_handler busy_dist_port <0.1401.0>
```

Tăng kích thước buffer có thể giúp tăng throughput và/hoặc giảm độ trễ.

<a id="erlang-process-limit"></a>
## Giới hạn tiến trình Erlang (Erlang Process Limit)

Runtime có giới hạn số tiến trình Erlang ("luồng nhẹ") có thể tồn tại trên một node. Mặc định khoảng 1 triệu. Trong phần lớn môi trường, mức này là đủ với biên an toàn rộng.

Với môi trường có [số connection đồng thời](../06-networking/06-01-networking.md#tuning-for-large-number-of-connections) đặc biệt cao hoặc số queue rất lớn (chẳng hạn hàng trăm nghìn), có thể cần điều chỉnh giới hạn này. Làm việc này bằng biến môi trường `RABBITMQ_MAX_NUMBER_OF_PROCESSES`, một cách thuận tiện để đặt cờ Erlang VM `+P`:

```bash
RABBITMQ_MAX_NUMBER_OF_PROCESSES=2000000
```

Để đặt cờ trực tiếp, dùng biến môi trường `RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS`:

```bash
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+P 2000000"
```

<a id="atom-usage"></a>
## Việc dùng atom (Atom Usage)

Tương tự [giới hạn tiến trình Erlang](#erlang-process-limit), runtime có giới hạn số atom có thể tồn tại trên một node. Node RabbitMQ dùng mặc định 5 triệu. Giới hạn này đủ cho đa số trường hợp. Tuy nhiên, trong môi trường có số lượng quorum queue rất lớn, có thể cần nâng giới hạn. Các workload như vậy [không được khuyến nghị](../../how-to-use-rabbitmq/03-queues/03-01-quorum-queues.md#atom-use).

Để tăng giới hạn, dùng đối số runtime `+t`:

```bash
# sets the limit to 9M
RABBITMQ_SERVER_ADDITIONAL_ERL_ARGS="+t 9000000"
```

Hoặc biến môi trường `RABBITMQ_MAX_NUMBER_OF_ATOMS`:

```bash
# sets the limit to 9M
RABBITMQ_MAX_NUMBER_OF_ATOMS=9000000
```

Giá trị phải là lũy thừa của 10.

> *Ghi chú của người dịch:* câu trên mâu thuẫn với chính ví dụ ở nguồn (9000000 không phải lũy thừa của 10).

<a id="crash-dumps"></a>
## Crash dump của Erlang (Erlang Crash Dumps)

Khi runtime kết thúc bất thường, hoặc nhận tín hiệu `SIGUSER1`, nó tạo một file cục bộ gọi là [crash dump](https://erlef.github.io/security-wg/secure_coding_and_deployment_hardening/crash_dumps).

File chứa một số thông tin runtime tại thời điểm kết thúc. File này có thể hữu ích khi gỡ lỗi một số loại vấn đề. Nó cũng có thể rất lớn trên các node dùng nhiều memory.

Để tắt file crash dump, đặt [biến môi trường](../02-configuration/02-00-configure.md#customise-environment) `ERL_CRASH_DUMP_BYTES` là 0.
