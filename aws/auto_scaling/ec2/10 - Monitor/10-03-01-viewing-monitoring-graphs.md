# View monitoring graphs in the Amazon EC2 Auto Scaling console

> Nguồn: **Amazon EC2 Auto Scaling User Guide — View monitoring graphs in the Amazon EC2 Auto Scaling console**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/viewing-monitoring-graphs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên metric, display name trên console, tên nút/menu giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md](10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Graph metric cho Auto Scaling group](#1-graph-metric-cho-auto-scaling-group)
   - [1.1 Tài liệu liên quan](#11-tài-liệu-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong phần Amazon EC2 Auto Scaling của Amazon EC2 console, bạn có thể giám sát tiến trình từng phút của từng Auto Scaling group bằng CloudWatch metric.

Bạn có thể giám sát các loại metric sau:
- **Auto Scaling metrics** – Auto Scaling metric chỉ được bật khi bạn enable chúng. Để biết thêm thông tin, xem [Enable Auto Scaling group metrics (console)](10-03-02-ec2-auto-scaling-metrics.md#4-bật-auto-scaling-group-metrics-console). Khi Auto Scaling metric được bật, các biểu đồ giám sát hiển thị dữ liệu được publish với độ chi tiết (granularity) một phút cho Auto Scaling metric.
- **EC2 metrics** – Amazon EC2 instance metric luôn được bật. Khi detailed monitoring được bật, các biểu đồ giám sát hiển thị dữ liệu được publish với granularity một phút cho instance metric. Để biết thêm thông tin, xem [Configure monitoring for Auto Scaling instances](10-03-03-enable-as-instance-metrics.md).

**Xem biểu đồ giám sát bằng Amazon EC2 Auto Scaling console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group mà bạn muốn xem metric.

   Một split pane mở ra ở phần dưới của trang **Auto Scaling groups**.
3. Chọn tab **Monitoring**.

   Amazon EC2 Auto Scaling hiển thị biểu đồ giám sát cho các metric **Auto Scaling**.
4. Để xem biểu đồ giám sát của instance metric đã aggregate cho group, chọn **EC2**.

**Thao tác với biểu đồ**
- Di chuột lên một data point để xem pop-up dữ liệu tại một thời điểm cụ thể theo UTC.
- Để phóng to biểu đồ, chọn **Enlarge** từ menu tool (ba chấm dọc) ở góc trên bên phải biểu đồ. Hoặc chọn biểu tượng maximize ở đầu biểu đồ.
- Điều chỉnh khoảng thời gian dữ liệu hiển thị trên biểu đồ bằng cách chọn một trong các giá trị khoảng thời gian định sẵn. Nếu biểu đồ đang được phóng to, bạn có thể chọn **Custom** để tự định nghĩa khoảng thời gian.
- Chọn **Refresh** từ menu tool để cập nhật dữ liệu trên biểu đồ.
- Kéo con trỏ trên dữ liệu biểu đồ để chọn một khoảng cụ thể. Sau đó bạn có thể chọn **Apply time range** trong menu tool.
- Chọn **View logs** từ menu tool để xem các log stream liên quan (nếu có) trong CloudWatch console.
- Để xem một biểu đồ trong CloudWatch, chọn **View in metrics** từ menu tool. Thao tác này đưa bạn tới trang CloudWatch của biểu đồ đó. Tại đó, bạn có thể xem thêm thông tin hoặc truy cập thông tin lịch sử để hiểu rõ hơn Auto Scaling group của bạn đã thay đổi thế nào trong một khoảng thời gian dài.

**💡 Giải thích thêm**

| Loại metric | Mặc định | Granularity 1 phút khi |
|---|---|---|
| Auto Scaling metrics | Tắt — phải tự enable | Đã enable group metrics |
| EC2 metrics | Luôn bật | Đã bật detailed monitoring |

---

## 1. Graph metric cho Auto Scaling group

**📘 Theo docs AWS**

Sau khi tạo Auto Scaling group, bạn có thể mở Amazon EC2 Auto Scaling console và xem biểu đồ giám sát của group trên tab **Monitoring**.

Trong phần **Auto Scaling**, các graph metric gồm những metric sau. Các metric này cung cấp số đo có thể là dấu hiệu của một vấn đề tiềm ẩn, chẳng hạn số instance đang terminate hoặc số instance đang pending. Bạn có thể tìm định nghĩa của các metric này trong [Amazon CloudWatch metrics for Amazon EC2 Auto Scaling](10-03-02-ec2-auto-scaling-metrics.md).

| Display name | Tên CloudWatch metric |
| --- | --- |
| Minimum Group Size | GroupMinSize |
| Maximum Group Size | GroupMaxSize |
| Desired Capacity | GroupDesiredCapacity |
| In Service Instances | GroupInServiceInstances |
| Pending Instances | GroupPendingInstances |
| Standby Instances | GroupStandbyInstances |
| Terminating Instances | GroupTerminatingInstances |
| Total Instances | GroupTotalInstances |

Trong phần **EC2**, bạn có thể tìm thấy các graph metric sau, dựa trên các metric hiệu năng chính của Amazon EC2 instance. Các EC2 metric này là tổng hợp (aggregate) metric của tất cả instance trong group. Bạn có thể tìm định nghĩa của các metric này trong [List the available CloudWatch metrics for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/viewing_metrics_with_cloudwatch.html) trong *Amazon EC2 User Guide*.

| Display name | Tên CloudWatch metric |
| --- | --- |
| CPU Utilization | CPUUtilization |
| Disk Reads | DiskReadBytes |
| Disk Read Operations | DiskReadOps |
| Disk Writes | DiskWriteBytes |
| Disk Write Operations | DiskWriteOps |
| Network In | NetworkIn |
| Network Out | NetworkOut |
| Status Check Failed (Any) | StatusCheckFailed |
| Status Check Failed (Instance) | StatusCheckFailed\_Instance |
| Status Check Failed (System) | StatusCheckFailed\_System |

Ngoài ra, một số metric có sẵn cho các trường hợp sử dụng cụ thể trong graph metric **Auto Scaling**.

Các metric sau hữu ích nếu group của bạn dùng weight để định nghĩa mỗi instance đóng góp bao nhiêu đơn vị vào desired capacity của group. Bạn có thể tìm định nghĩa của các metric này trong [Amazon CloudWatch metrics for Amazon EC2 Auto Scaling](10-03-02-ec2-auto-scaling-metrics.md).

| Display name | Tên CloudWatch metric |
| --- | --- |
| In Service Capacity Units | GroupInServiceCapacity |
| Pending Capacity Units | GroupPendingCapacity |
| Standby Capacity Units | GroupStandbyCapacity |
| Terminating Capacity Units | GroupTerminatingCapacity |
| Total Capacity Units | GroupTotalCapacity |

Các metric sau hữu ích nếu group của bạn dùng tính năng [warm pool](../07%20-%20Auto%20Scaling%20groups/07-08-00-ec2-auto-scaling-warm-pools.md). Bạn có thể tìm định nghĩa của các metric này trong [Amazon CloudWatch metrics for Amazon EC2 Auto Scaling](10-03-02-ec2-auto-scaling-metrics.md).

| Display name | Tên CloudWatch metric |
| --- | --- |
| Warm Pool Minimum Size | WarmPoolMinSize |
| Warm Pool Desired Capacity | WarmPoolDesiredCapacity |
| Warm Pool Pending Capacity Units | WarmPoolPendingCapacity |
| Warm Pool Terminating Capacity Units | WarmPoolTerminatingCapacity |
| Warm Pool Warmed Capacity Units | WarmPoolWarmedCapacity |
| Warm Pool Total Capacity Units Launched | WarmPoolTotalCapacity |
| Group and Warm Pool Desired Capacity | GroupAndWarmPoolDesiredCapacity |
| Group and Warm Pool Total Capacity Units Launched | GroupAndWarmPoolTotalCapacity |

**💡 Giải thích thêm**

| Phần trên tab **Monitoring** | Nhóm metric | Dùng khi |
|---|---|---|
| **Auto Scaling** | `Group...Instances`, min/max/desired | Mọi group (đã enable group metrics) |
| **Auto Scaling** | `Group...Capacity` (capacity units) | Group dùng weight |
| **Auto Scaling** | `WarmPool...`, `GroupAndWarmPool...` | Group dùng warm pool |
| **EC2** | CPU, disk, network, status check | Tổng hợp của mọi instance trong group |

### 1.1 Tài liệu liên quan

**📘 Theo docs AWS**

- Để giám sát metric theo từng instance, xem [Graph metrics for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/graphs-in-the-aws-management-console.html) trong *Amazon EC2 User Guide*.
- CloudWatch dashboard là các trang chủ có thể tùy chỉnh trong CloudWatch console. Bạn có thể dùng các trang này để giám sát tài nguyên trong một màn hình duy nhất, kể cả tài nguyên trải trên nhiều Region khác nhau. Bạn có thể dùng CloudWatch dashboard để tạo các view tùy chỉnh về metric và alarm cho tài nguyên AWS của mình. Để biết thêm thông tin, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).
