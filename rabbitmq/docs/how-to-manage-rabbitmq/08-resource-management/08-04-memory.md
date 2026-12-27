# Ngưỡng memory alarm (Memory Alarm Threshold)

> Nguồn: <https://www.rabbitmq.com/docs/memory>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này trình bày các thiết lập ngưỡng memory (watermark) của RabbitMQ. Đi kèm với nó là vài hướng dẫn liên quan chặt chẽ:

 * [Suy luận về mức dùng memory](./08-02-memory-use.md)
 * [Giám sát](../../how-to-monitor-rabbitmq/monitoring.md)
 * [Resource alarm](./08-03-alarms.md)

<a id="threshold"></a>
## Ngưỡng memory: là gì và hoạt động thế nào (Memory Threshold: What it is and How it Works)

Có thể cung cấp cho node RabbitMQ một gợi ý về giới hạn mức dùng memory. Nếu mức dùng memory của node vượt giá trị đó, một [resource alarm](./08-03-alarms.md) được kích hoạt trên node này và cuối cùng trên mọi node khác của cluster để chặn publisher.

Có thể cấu hình giới hạn bằng giá trị tuyệt đối hoặc tương đối. Với giá trị tương đối, RabbitMQ sẽ thử phát hiện tổng lượng RAM khả dụng khi khởi động và khi chạy `rabbitmqctl set_vm_memory_high_watermark value`.

Theo mặc định, kể cả khi không cấu hình gợi ý giới hạn, khi node RabbitMQ dùng khoảng 60% RAM khả dụng, nó phát memory [alarm](./08-03-alarms.md) và chặn mọi connection đang publish message. Khi [memory alarm](./08-03-alarms.md) được gỡ (vd. do đã giao một số message cho các client tiêu thụ và [acknowledge](../../how-to-use-rabbitmq/05-channels-and-reliability/05-02-confirms.md)), dịch vụ hoạt động bình thường trở lại.

> **Cảnh báo (warning)**
>
> Giới hạn không ngăn node RabbitMQ dùng nhiều hơn mức đã tính, nó chỉ là điểm mà tại đó publisher bị hãm

<a id="configuring-threshold"></a>
## Cấu hình giới hạn (hoặc ngưỡng) memory (Configuring the Memory Limit (or Threshold))

<a id="absolute-limit"></a>
### Giới hạn memory tuyệt đối (Absolute Memory Limit)

> **Mẹo (tip)**
>
> Rất nên dùng ngưỡng memory tuyệt đối trong môi trường container như Kubernetes. Node RabbitMQ không phải lúc nào cũng phát hiện được giới hạn cgroups đang có hiệu lực

Có thể điều chỉnh ngưỡng memory bằng cách đặt giới hạn tuyệt đối lượng RAM mà node dùng. Ví dụ dưới đây đặt ngưỡng là 1073741824 byte (1024 MiB):

```ini
vm_memory_high_watermark.absolute = 1073741824
```

Cùng ví dụ nhưng dùng đơn vị memory:

```ini
vm_memory_high_watermark.absolute = 1024MiB
```

```ini
vm_memory_high_watermark.absolute = 4Gi
```

```ini
vm_memory_high_watermark.absolute = 1Ti
```

Các đơn vị memory thập phân (lũy thừa của mười) được hỗ trợ là:

 * `GB` cho [gigabyte](https://en.wikipedia.org/wiki/Gigabyte) (1000^3 hay 10^9 byte)
 * `MB` cho megabyte (1000^2)
 * `TB` cho terabyte (1000^4)
 * `PB` cho petabyte

Các đơn vị memory nhị phân (lũy thừa của hai) được hỗ trợ là:

 * `Gi` cho [gibibyte](https://en.wikipedia.org/wiki/Byte#Multiple-byte_units) (1024^3 hay 2^30 byte)
 * `Mi` cho mebibyte (1024^2)
 * `Ti` cho tebibyte (1024^4)
 * `Pi` cho pebibyte

Cũng hỗ trợ các [đơn vị kiểu Kubernetes](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/#meaning-of-memory):

 * `Gi` cho [gibibyte](https://en.wikipedia.org/wiki/Byte#Multiple-byte_units) (1024^3 hay 2^30 byte)
 * `Mi` cho mebibyte
 * `Ti` cho tebibyte
 * `Pi` cho pebibyte

> *Ghi chú của người dịch:* hai danh sách đơn vị nhị phân ở nguồn trùng nhau; ví dụ phía trên dùng `MiB`, nên có lẽ danh sách đầu định viết `GiB`, `MiB`, `TiB`, `PiB`.

Nếu giới hạn tuyệt đối lớn hơn RAM được lắp hoặc không gian địa chỉ ảo khả dụng, ngưỡng được đặt bằng giới hạn nào nhỏ hơn.

Giới hạn memory được ghi vào [file log](../02-configuration/02-02-logging.md) khi node RabbitMQ khởi động:

```ini
2023-06-10 23:17:05.976 [info] <0.308.0> Memory high watermark set to 1024 MiB (1073741824 bytes) of 8192 MiB (8589934592 bytes) total
```

Cũng có thể xem giới hạn memory bằng lệnh `rabbitmq-diagnostics memory_breakdown` và `rabbitmq-diagnostics status`.

<a id="relative-threshold"></a>
### Ngưỡng memory tương đối (Relative Memory Threshold)

> **Cảnh báo (warning)**
>
> Không nên dùng ngưỡng memory tương đối trong môi trường container như Kubernetes. Hãy ưu tiên [ngưỡng tuyệt đối](#absolute-limit).

Có thể điều chỉnh ngưỡng memory kích hoạt flow control bằng cách sửa [file cấu hình](../02-configuration/02-00-configure.md#configuration-files).

Ví dụ dưới đây đặt ngưỡng bằng giá trị mặc định 0.6:

```ini
vm_memory_high_watermark.relative = 0.6
```

Giá trị mặc định 0.6 nghĩa là 60% RAM khả dụng (phát hiện được).

### Cập nhật ngưỡng memory trên node đang chạy (Updating Memory Threshold on a Running Node)

Có thể thay đổi ngưỡng trong lúc broker chạy bằng lệnh

```bash
rabbitmqctl set_vm_memory_high_watermark <fraction>
```

hoặc

```bash
rabbitmqctl set_vm_memory_high_watermark absolute <em><memory_limit></em>
```

Ví dụ:

```bash
rabbitmqctl set_vm_memory_high_watermark 0.7
```

và

```bash
rabbitmqctl set_vm_memory_high_watermark absolute "4G"
```

Về các đơn vị memory được hỗ trợ, xem [Ngưỡng tuyệt đối](#absolute-limit)

Cả hai lệnh có hiệu lực tới khi node dừng. Để thiết lập còn giữ sau khi node khởi động lại, hãy dùng thiết lập cấu hình.

Trên hệ thống có RAM tháo lắp nóng, giới hạn memory có thể thay đổi khi chạy lệnh này mà không đổi ngưỡng, vì tổng lượng RAM của hệ thống được truy vấn lại.

<a id="allocators"></a>
## Bộ cấp phát memory (Memory Allocators)

Thiết lập cấp phát memory của runtime có thể ảnh hưởng tới mức dùng memory của node. Chủ đề này được trình bày ở [hướng dẫn về runtime](../09-operations/09-02-runtime.md).

<a id="containers"></a>
## Chạy RabbitMQ trong container và trên Kubernetes (Running RabbitMQ in Containers and on Kubernetes)

> **Mẹo (tip)**
>
> [RabbitMQ Cluster Operator cho Kubernetes](https://www.rabbitmq.com/kubernetes/operator/operator-overview) tự động cấu hình giới hạn memory. Dùng Operator là cách khuyến nghị để chạy RabbitMQ trên Kubernetes.

Khi node RabbitMQ chạy trong container, khả năng [phát hiện lượng memory khả dụng](./08-04-memory.md) của nó phụ thuộc vào các yếu tố bên ngoài: phiên bản [runtime được dùng](../09-operations/09-02-runtime.md), phiên bản hệ điều hành và thiết lập mà image dùng, phiên bản cgroups được dùng, và cuối cùng là phiên bản Kubernetes.

Nghĩa là trong môi trường container, lựa chọn tối ưu là cấu hình [giới hạn memory tuyệt đối](./08-04-memory.md#absolute-limit).

Một khía cạnh khác về mức dùng memory riêng của Kubernetes là [page cache của kernel](./08-02-memory-use.md#page-cache) do hệ điều hành quản lý, đặc biệt trong cluster có dùng stream và super stream.

<a id="stop-publishing"></a>
## Cách tạm dừng mọi việc publish (How to Temporarily Stop All Publishing)

Khi đặt ngưỡng hoặc giới hạn tuyệt đối là `0`, memory alarm phát ngay lập tức và do đó cuối cùng chặn mọi connection publish. Điều này có thể hữu ích nếu bạn muốn tắt việc publish trên toàn hệ thống:

```bash
rabbitmqctl set_vm_memory_high_watermark 0
```

<a id="address-space"></a>
## Không gian địa chỉ giới hạn (Limited Address Space)

> **Nguy hiểm (danger)**
>
> RabbitMQ chỉ hướng tới hệ điều hành 64 bit và [Erlang runtime](https://www.rabbitmq.com/docs/which-erlang) 64 bit

Khi chạy RabbitMQ trong Erlang VM 32 bit trên hệ điều hành 64 bit (hoặc hệ điều hành 32 bit có PAE), memory định địa chỉ được bị giới hạn. Server sẽ phát hiện điều này và ghi log thông báo như:

```
2018-11-22 10:44:33.654 [warning] Only 2048MB of 12037MB memory usable due to limited address space.
```

<a id="unrecognised-platforms"></a>
## Nền tảng không nhận ra (Unrecognised Platforms)

Nếu server RabbitMQ không phát hiện được hệ điều hành mà nó đang chạy, nó ghi một cảnh báo vào [file log](../02-configuration/02-02-logging.md). Sau đó nó giả định hệ thống có 1GB RAM:

```ini
2018-11-22 10:44:33.654 [warning] Unknown total memory size for your OS {unix,magic_homegrown_os}. Assuming memory size is 1024MB.
```

Khi đó, đặt `total_memory_available_override_value` bằng lượng memory thực sự khả dụng trên hệ thống của bạn. `vm_memory_high_watermark.relative` sẽ được tính tương đối theo giá trị đặt trong `total_memory_available_override_value`.

Về khuyến nghị thiết lập ngưỡng RAM, xem [Hướng dẫn triển khai](../09-operations/09-04-production-checklist.md#resource-limits-ram).
