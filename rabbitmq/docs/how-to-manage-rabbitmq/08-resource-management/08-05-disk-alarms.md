# Alarm dung lượng đĩa trống (Free Disk Space Alarms)

> Nguồn: <https://www.rabbitmq.com/docs/disk-alarms>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Khi dung lượng đĩa trống xuống dưới giới hạn được cấu hình (mặc định 50 MB), một alarm được kích hoạt và mọi producer bị chặn.

Mục tiêu là tránh làm đầy cả đĩa, vì điều đó khiến mọi thao tác ghi trên node thất bại và có thể khiến RabbitMQ bị dừng.

<a id="how-it-works"></a>
## Cách hoạt động (How it Works)

Để giảm nguy cơ đầy đĩa, mọi message đến đều bị chặn. Message transient, vốn bình thường không được lưu bền vững, vẫn bị chuyển xuống đĩa khi chịu áp lực memory, và sẽ chiếm phần dung lượng đĩa vốn đã hạn chế.

Nếu đặt disk alarm quá thấp và message bị chuyển xuống đĩa nhanh, có thể hết dung lượng đĩa và làm RabbitMQ crash giữa hai lần kiểm tra dung lượng đĩa (cách nhau ít nhất 10 giây). Cách thận trọng hơn là đặt giới hạn bằng lượng memory được lắp trên hệ thống (xem cấu hình [bên dưới](#configure)).

Alarm được kích hoạt nếu dung lượng đĩa trống xuống dưới giới hạn được cấu hình.

Dung lượng trống của ổ đĩa hoặc phân vùng mà cơ sở dữ liệu của broker dùng được giám sát ít nhất mỗi 10 giây để xác định nên phát hay gỡ disk alarm.

Việc giám sát bắt đầu khi node khởi động. Nó để lại một [mục log](../02-configuration/02-02-logging.md) như sau:

```ini
2019-04-01 12:02:11.564 [info] <0.329.0> Enabling free disk space monitoring
2019-04-01 12:02:11.564 [info] <0.329.0> Disk free limit set to 950MB
```

Trên các nền tảng không nhận ra, việc giám sát dung lượng đĩa trống bị tắt, tạo ra mục log như dưới đây:

```ini
2019-04-01 11:04:54.002 [info] <0.329.0> Disabling disk free space monitoring
```

Khi chạy RabbitMQ trong cluster, disk alarm có phạm vi toàn cluster; nếu một node xuống dưới giới hạn thì mọi node đều chặn message đến.

RabbitMQ định kỳ kiểm tra dung lượng đĩa trống. Tần suất kiểm tra liên quan tới dung lượng ở lần kiểm tra trước. Điều này nhằm bảo đảm disk alarm phát kịp thời khi hết dung lượng. Bình thường dung lượng đĩa được kiểm tra mỗi 10 giây, nhưng khi tới gần giới hạn thì tần suất tăng lên. Khi rất gần giới hạn, RabbitMQ kiểm tra tới 10 lần mỗi giây. Điều này có thể ảnh hưởng phần nào tới tải hệ thống.

Khi dung lượng đĩa trống xuống dưới giới hạn được cấu hình, RabbitMQ chặn producer và ngăn message trong memory bị chuyển xuống đĩa. Điều này giảm khả năng crash do hết dung lượng đĩa, nhưng không loại bỏ hoàn toàn. Cụ thể, nếu message đang được chuyển xuống đĩa nhanh, có thể hết dung lượng đĩa và crash trong khoảng giữa hai lần chạy của bộ giám sát. Cách thận trọng hơn là đặt giới hạn bằng lượng memory được lắp trên hệ thống (xem phần cấu hình bên dưới).

<a id="configure"></a>
## Cấu hình giới hạn dung lượng đĩa trống (Configuring Disk Free Space Limit)

Giới hạn dung lượng đĩa trống được cấu hình bằng thiết lập `disk_free_limit`. Theo mặc định phân vùng chứa cơ sở dữ liệu phải còn trống 50MB (vị trí mặc định của cơ sở dữ liệu xem mô tả [vị trí file](../02-configuration/02-01-relocate.md)). File cấu hình này đặt giới hạn dung lượng đĩa trống là 1GB:

```ini
disk_free_limit.absolute = 1000000000
```

Cũng có thể đặt giá trị bằng đơn vị memory (KB, MB, GB, v.v.) như sau:

```ini
disk_free_limit.absolute = 1GB
```

Có thể thay đổi giới hạn trong lúc broker chạy bằng lệnh `rabbitmqctl set_disk_free_limit`. Lệnh này có hiệu lực tới lần khởi động lại node tiếp theo.

Nếu muốn giữ hiệu lực sau khi node khởi động lại, cũng phải thay đổi thiết lập cấu hình tương ứng.

### Ngưỡng dưới tuyệt đối và tương đối của dung lượng đĩa trống (Absolute and Relative Free Disk Space Low Watermark)

Khi vô tình đặt cả hai giá trị `disk_free_limit.absolute` và `disk_free_limit.relative`, trong mọi [phiên bản RabbitMQ được hỗ trợ](https://www.rabbitmq.com/release-information), giá trị đầu được ưu tiên.

Trong hai tùy chọn, nên dùng `disk_free_limit.absolute` vì dễ suy luận hơn.
