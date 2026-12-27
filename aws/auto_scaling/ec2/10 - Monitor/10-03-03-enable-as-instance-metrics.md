# Configure monitoring for Auto Scaling instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure monitoring for Auto Scaling instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/enable-as-instance-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Basic monitoring*, *detailed monitoring*, *CloudWatch agent*, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md](10-03-00-ec2-auto-scaling-cloudwatch-monitoring.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật detailed monitoring (console)](#1-bật-detailed-monitoring-console)
2. [Bật detailed monitoring (AWS CLI)](#2-bật-detailed-monitoring-aws-cli)
3. [Chuyển đổi giữa basic và detailed monitoring](#3-chuyển-đổi-giữa-basic-và-detailed-monitoring)
4. [Thu thập thêm metric bằng CloudWatch agent](#4-thu-thập-thêm-metric-bằng-cloudwatch-agent)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 thu thập và xử lý dữ liệu thô từ các instance thành các metric dễ đọc, gần thời gian thực, mô tả dữ liệu CPU và các dữ liệu sử dụng khác cho Auto Scaling group của bạn. Bạn có thể cấu hình khoảng thời gian giám sát các metric này bằng cách chọn granularity một phút hoặc năm phút.

Instance monitoring được bật mỗi khi một instance được launch, dùng basic monitoring (granularity năm phút) hoặc detailed monitoring (granularity một phút). Với detailed monitoring, sẽ phát sinh thêm phí. Để biết thêm thông tin, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/) và [Monitoring your instances using CloudWatch](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-cloudwatch.html) trong *Amazon EC2 User Guide*.

Trước khi tạo Auto Scaling group, bạn nên tạo một launch template hoặc launch configuration cho phép loại monitoring phù hợp với ứng dụng của bạn. Nếu bạn thêm scaling policy cho group, chúng tôi đặc biệt khuyến nghị dùng detailed monitoring để có dữ liệu metric của EC2 instance ở granularity một phút, vì như vậy sẽ phản ứng nhanh hơn với thay đổi về load.

**💡 Giải thích thêm**

| | Basic monitoring | Detailed monitoring |
|---|---|---|
| Granularity | 5 phút | 1 phút |
| Phí | — | Phát sinh thêm phí |
| Khuyến nghị khi | — | Group có scaling policy (phản ứng nhanh hơn) |

---

## 1. Bật detailed monitoring (console)

**📘 Theo docs AWS**

Theo mặc định, basic monitoring được bật khi bạn dùng AWS Management Console để tạo launch template hoặc launch configuration.

**Bật detailed monitoring trong launch template**
Khi tạo launch template bằng AWS Management Console, trong phần **Advanced details**, tại **Detailed CloudWatch monitoring**, chọn **Enable**. Nếu không, basic monitoring sẽ được bật. Để biết thêm thông tin, xem [Create a launch template using advanced settings](../05%20-%20Launch%20templates/05-02-00-advanced-settings-for-launch-template.md).

**Bật detailed monitoring trong launch configuration**
Khi tạo launch configuration bằng AWS Management Console, trong phần **Additional configuration**, chọn **Enable EC2 instance detailed monitoring within CloudWatch**. Nếu không, basic monitoring sẽ được bật. Để biết thêm thông tin, xem [Create a launch configuration](../06%20-%20Launch%20configurations/06-01-create-launch-config.md).

---

## 2. Bật detailed monitoring (AWS CLI)

**📘 Theo docs AWS**

Theo mặc định, basic monitoring được bật khi bạn tạo launch template bằng AWS CLI. Detailed monitoring được bật theo mặc định khi bạn tạo launch configuration bằng AWS CLI.

**Bật detailed monitoring trong launch template**
Với launch template, dùng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) và truyền một file JSON chứa thông tin để tạo launch template. Đặt thuộc tính monitoring thành `"Monitoring":{"Enabled":true}` để bật detailed monitoring hoặc `"Monitoring":{"Enabled":false}` để bật basic monitoring.

**Bật detailed monitoring trong launch configuration**
Với launch configuration, dùng lệnh [create-launch-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-launch-configuration.html) với tùy chọn `--instance-monitoring`. Đặt tùy chọn này thành `true` để bật detailed monitoring hoặc `false` để bật basic monitoring.

```
--instance-monitoring Enabled=true
```

**💡 Giải thích thêm**

Mặc định khác nhau tùy công cụ và loại cấu hình:

| | Console | AWS CLI | Cách bật detailed |
|---|---|---|---|
| Launch template | Basic | Basic | Console: **Detailed CloudWatch monitoring** = **Enable**; CLI: `"Monitoring":{"Enabled":true}` |
| Launch configuration | Basic | **Detailed** | Console: **Enable EC2 instance detailed monitoring within CloudWatch**; CLI: `--instance-monitoring Enabled=true` |

---

## 3. Chuyển đổi giữa basic và detailed monitoring

**📘 Theo docs AWS**

Để thay đổi loại monitoring được bật trên các EC2 instance mới, hãy cập nhật launch template hoặc cập nhật Auto Scaling group để dùng một launch template hoặc launch configuration mới. Các instance hiện có tiếp tục dùng loại monitoring đã bật trước đó. Để cập nhật tất cả instance, hãy terminate chúng để Auto Scaling group thay thế, hoặc cập nhật từng instance bằng [monitor-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/monitor-instances.html) và [unmonitor-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/unmonitor-instances.html).

> **Lưu ý**
> Với các tính năng instance refresh và maximum instance lifetime, bạn cũng có thể thay thế tất cả instance trong Auto Scaling group để launch các instance mới dùng thiết lập mới. Để biết thêm thông tin, xem [Replace the instances in your Auto Scaling group](../09%20-%20Replace%20your%20instances/09-00-ec2-auto-scaling-group-replacing-instances.md).

Khi bạn chuyển đổi giữa basic và detailed monitoring:

Nếu bạn có CloudWatch alarm gắn với step scaling policy hoặc simple scaling policy của Auto Scaling group, hãy dùng lệnh [put-metric-alarm](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/put-metric-alarm.html) để cập nhật từng alarm. Cho mỗi period khớp với loại monitoring (300 giây cho basic monitoring và 60 giây cho detailed monitoring). Nếu bạn chuyển từ detailed monitoring sang basic monitoring nhưng không cập nhật alarm cho khớp với period năm phút, chúng vẫn tiếp tục kiểm tra statistic mỗi phút. Chúng có thể không tìm thấy dữ liệu ở tới bốn trong mỗi năm period.

**💡 Giải thích thêm**

```
Đổi loại monitoring:
  cập nhật launch template / cho group dùng LT hoặc LC mới
     → chỉ instance MỚI có loại monitoring mới
  instance cũ: terminate để group thay, hoặc monitor-instances / unmonitor-instances,
               hoặc instance refresh / maximum instance lifetime

Sau khi đổi: sửa period của alarm (step/simple scaling) bằng put-metric-alarm
  basic → 300 giây, detailed → 60 giây
  (detailed → basic mà giữ 60 giây: tới 4/5 period không có dữ liệu)
```

---

## 4. Thu thập thêm metric bằng CloudWatch agent

**📘 Theo docs AWS**

Để thu thập các metric ở cấp hệ điều hành như bộ nhớ khả dụng và bộ nhớ đã dùng, bạn phải cài CloudWatch agent. Có thể phát sinh thêm phí. Bạn có thể dùng CloudWatch agent để thu thập cả system metric lẫn log file từ Amazon EC2 instance. Để biết thêm thông tin, xem [Metrics collected by the CloudWatch agent](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/metrics-collected-by-CloudWatch-agent.html) trong *Amazon CloudWatch User Guide*.
