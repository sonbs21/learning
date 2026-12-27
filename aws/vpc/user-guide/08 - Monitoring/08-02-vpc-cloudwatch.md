# CloudWatch metrics for your VPCs

> Nguồn: **Amazon VPC User Guide — CloudWatch metrics for your VPCs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-cloudwatch.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [NAU metric và dimension](#1-nau-metric-và-dimension)
2. [Bật hoặc tắt giám sát NAU](#2-bật-hoặc-tắt-giám-sát-nau)
3. [Ví dụ NAU CloudWatch alarm](#3-ví-dụ-nau-cloudwatch-alarm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon VPC publish dữ liệu về các VPC của bạn tới Amazon CloudWatch. Bạn có thể lấy thống kê về các VPC dưới dạng một tập dữ liệu chuỗi thời gian có thứ tự, gọi là *metric*. Hãy coi metric là một biến cần giám sát và dữ liệu là giá trị của biến đó theo thời gian. Để biết thêm thông tin, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).

---

<a id="nau-cloudwatch"></a>

## 1. NAU metric và dimension

**📘 Theo docs AWS**

[Network Address Usage](../05%20-%20Virtual%20private%20clouds/05-09-network-address-usage.md) (NAU) là một metric áp dụng cho các tài nguyên trong mạng ảo, giúp bạn lập kế hoạch và giám sát kích thước VPC. Giám sát NAU không mất phí. Giám sát NAU có ích vì nếu dùng hết quota NAU hoặc peered NAU của VPC, bạn không thể khởi chạy EC2 instance mới hoặc cấp phát tài nguyên mới, chẳng hạn Network Load Balancer, VPC endpoint, Lambda function, transit gateway attachment và NAT gateway.

Nếu bạn đã bật giám sát Network Address Usage cho một VPC, Amazon VPC gửi các metric liên quan tới NAU tới Amazon CloudWatch. Kích thước của VPC được đo bằng số đơn vị Network Address Usage (NAU) mà VPC chứa.

Bạn có thể dùng các metric này để hiểu tốc độ tăng trưởng của VPC, dự báo khi nào VPC sẽ đạt giới hạn kích thước, hoặc tạo alarm khi vượt ngưỡng kích thước.

Namespace `AWS/EC2` gồm các metric sau để giám sát NAU.

| Metric | Mô tả |
| --- | --- |
| NetworkAddressUsage | Số NAU của mỗi VPC.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Per-VPC Metrics`, Value: VPC ID. |
| NetworkAddressUsagePeered | Số NAU của VPC và mọi VPC được peering với nó.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Per-VPC Metrics`, Value: VPC ID. |

Namespace `AWS/Usage` gồm các metric sau để giám sát NAU.

| Metric | Mô tả |
| --- | --- |
| ResourceCount | Số NAU của mỗi VPC.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Service`, Value: `EC2`<br />+ Name: `Type`, Value: `Resource`<br />+ Name: `Resource`, Value: VPC ID.<br />+ Name: `Class`, Value: `NetworkAddressUsage` |
| ResourceCount | Số NAU của VPC và mọi VPC được peering với nó.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Service`, Value: `EC2`<br />+ Name: `Type`, Value: `Resource`<br />+ Name: `Resource`, Value: VPC ID.<br />+ Name: `Class`, Value: `NetworkAddressUsagePeered` |
| ResourceCount | Góc nhìn kết hợp về mức dùng NAU trên các VPC.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Service`, Value: `EC2`<br />+ Name: `Type`, Value: `Resource`<br />+ Name: `Resource`, Value: `VPC`<br />+ Name: `Class`, Value: `NetworkAddressUsage` |
| ResourceCount | Góc nhìn kết hợp về mức dùng NAU trên các VPC được peering.<br />**Tiêu chí báo cáo**<br />+ Mỗi 24 giờ.<br />**Dimension**<br />+ Name: `Service`, Value: `EC2`<br />+ Name: `Type`, Value: `Resource`<br />+ Name: `Resource`, Value: `VPC`<br />+ Name: `Class`, Value: `NetworkAddressUsagePeered` |

---

<a id="nau-monitoring-enable"></a>

## 2. Bật hoặc tắt giám sát NAU

**📘 Theo docs AWS**

Để xem NAU metric trong CloudWatch, trước tiên bạn phải bật giám sát trên từng VPC cần giám sát.

**Bật hoặc tắt giám sát NAU**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Your VPCs**.
1. Tích checkbox của VPC.
1. Chọn **Actions**, **Edit VPC settings**.
1. Làm một trong các việc sau:
   - Để bật giám sát, chọn **Network mapping units metrics settings**, **Enable network address usage metrics**.
   - Để tắt giám sát, bỏ chọn **Network mapping units metrics settings**, **Enable network address usage metrics**.

**Bật hoặc tắt giám sát bằng dòng lệnh**

- [modify-vpc-attribute](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-attribute.html) (AWS CLI)
- [Edit-EC2VpcAttribute](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcAttribute.html) (AWS Tools for Windows PowerShell)

---

<a id="nau-cloudwatch-alarm-example"></a>

## 3. Ví dụ NAU CloudWatch alarm

**📘 Theo docs AWS**

Bạn có thể dùng lệnh AWS CLI và file `.json` ví dụ sau để tạo một Amazon CloudWatch alarm và thông báo SNS theo dõi mức dùng NAU của VPC, với ngưỡng là 50,000 NAU. Mẫu này yêu cầu bạn tạo một Amazon SNS topic trước. Để biết thêm thông tin, xem [Getting started with Amazon SNS](https://docs.aws.amazon.com/sns/latest/dg/sns-getting-started.html) trong *Amazon Simple Notification Service Developer Guide*.

```
aws cloudwatch put-metric-alarm --cli-input-json file://nau-alarm.json
```

Sau đây là ví dụ về `nau-alarm.json`.

```json
{
    "Namespace": "AWS/EC2",
    "MetricName": "NetworkAddressUsage",
    "Dimensions": [{
        "Name": "Per-VPC Metrics",
        "Value": "vpc-0123456798"
    }],
    "AlarmActions": ["arn:aws:sns:us-west-1:123456789012:my_sns_topic"],
    "ComparisonOperator": "GreaterThanThreshold",
    "Period": 86400,
    "EvaluationPeriods": 1,
    "Threshold": 50000,
    "AlarmDescription": "Tracks NAU utilization of the VPC with 50k NAUs as the threshold",
    "AlarmName": "VPC NAU Utilization",
    "Statistic": "Maximum"
}
```
