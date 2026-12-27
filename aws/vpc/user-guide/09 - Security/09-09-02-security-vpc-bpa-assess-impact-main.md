# Assess impact of VPC BPA and monitor VPC BPA

> Nguồn: **Amazon VPC User Guide — Assess impact of VPC BPA and monitor VPC BPA**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-vpc-bpa-assess-impact-main.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đánh giá ảnh hưởng của VPC BPA bằng Network Access Analyzer](#1-đánh-giá-ảnh-hưởng-của-vpc-bpa-bằng-network-access-analyzer)
2. [Giám sát ảnh hưởng của VPC BPA bằng flow log](#2-giám-sát-ảnh-hưởng-của-vpc-bpa-bằng-flow-log)
3. [Theo dõi việc xóa exclusion bằng CloudTrail](#3-theo-dõi-việc-xóa-exclusion-bằng-cloudtrail)
4. [Xác minh kết nối bị chặn bằng Reachability Analyzer](#4-xác-minh-kết-nối-bị-chặn-bằng-reachability-analyzer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này có thông tin về cách đánh giá ảnh hưởng của VPC BPA trước khi bật, và cách giám sát traffic có bị chặn hay không sau khi bật.

---

<a id="security-vpc-bpa-assess-impact"></a>

## 1. Đánh giá ảnh hưởng của VPC BPA bằng Network Access Analyzer

**📘 Theo docs AWS**

Trong phần này, bạn dùng Network Access Analyzer để xem các tài nguyên trong tài khoản dùng internet gateway *trước khi* bật VPC BPA và chặn truy cập. Dùng phân tích này để hiểu ảnh hưởng của việc bật VPC BPA trong tài khoản và chặn traffic.

> **Lưu ý**
>
> Network Access Analyzer không hỗ trợ IPv6; vì vậy bạn không thể dùng nó để xem ảnh hưởng có thể có của VPC BPA lên outbound IPv6 traffic của egress-only internet gateway.
> Bạn bị tính phí cho các phân tích thực hiện bằng Network Access Analyzer. Để biết thêm thông tin, xem [Pricing](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/what-is-network-access-analyzer.html#pricing) trong *Network Access Analyzer Guide*.
> Để biết các Region có Network Access Analyzer, xem [Limitations](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/how-network-access-analyzer-works.html#analyzer-limitations) trong *Network Access Analyzer Guide*.

**AWS Management Console**

1. Mở AWS Network Insights console tại [https://console.aws.amazon.com/networkinsights/](https://console.aws.amazon.com/networkinsights/).
1. Chọn **Network Access Analyzer**.
1. Chọn **Create Network Access Scope**.
1. Chọn **Assess impact of VPC Block Public Access** rồi chọn **Next**.
1. Template đã được cấu hình sẵn để phân tích traffic tới và từ các internet gateway trong tài khoản. Bạn có thể xem điều này trong **Source** và **Destination**.
1. Chọn **Next**.
1. Chọn **Create Network Access Scope**.
1. Chọn scope bạn vừa tạo rồi chọn **Analyze**.
1. Chờ phân tích hoàn thành.
1. Xem các finding của phân tích. Mỗi dòng trong **Findings** cho thấy một network path mà gói tin có thể đi trong mạng tới hoặc từ một internet gateway trong tài khoản. Trong trường hợp này, nếu bạn bật VPC BPA và không VPC hay subnet nào xuất hiện trong các finding này được cấu hình làm VPC BPA exclusion, traffic tới các VPC và subnet đó sẽ bị hạn chế.
1. Phân tích từng finding để hiểu ảnh hưởng của VPC BPA lên các tài nguyên trong VPC.

Việc phân tích ảnh hưởng đã hoàn thành.

**AWS CLI**

1. Tạo network access scope:

   ```
   aws ec2 create-network-insights-access-scope --region us-east-2 --match-paths "Source={ResourceStatement={ResourceTypes=["AWS::EC2::InternetGateway"]}}" "Destination={ResourceStatement={ResourceTypes=["AWS::EC2::InternetGateway"]}}"
   ```

1. Bắt đầu phân tích scope:

   ```
   aws ec2 start-network-insights-access-scope-analysis  --region us-east-2 --network-insights-access-scope-id nis-id
   ```

1. Lấy kết quả phân tích:

   ```
   aws ec2 get-network-insights-access-scope-analysis-findings  --region us-east-2 --network-insights-access-scope-analysis-id nisa-0aa383a1938f94cd1 --max-items 1
   ```

   Kết quả cho thấy traffic tới và từ các internet gateway trong mọi VPC của tài khoản. Kết quả được tổ chức thành các "finding". "FindingId": "AnalysisFinding-1" cho biết đây là finding đầu tiên trong phân tích. Lưu ý rằng có nhiều finding, và mỗi finding cho biết một luồng traffic sẽ bị ảnh hưởng khi bật VPC BPA. Finding đầu tiên cho thấy traffic bắt đầu ở một internet gateway ("SequenceNumber": 1), đi qua một NACL ("SequenceNumber": 2) tới một security group ("SequenceNumber": 3) và kết thúc ở một instance ("SequenceNumber": 4).
1. Phân tích các finding để hiểu ảnh hưởng của VPC BPA lên các tài nguyên trong VPC.

Việc phân tích ảnh hưởng đã hoàn thành.

---

<a id="security-vpc-bpa-fl"></a>

## 2. Giám sát ảnh hưởng của VPC BPA bằng flow log

**📘 Theo docs AWS**

VPC Flow Logs là tính năng cho phép bạn ghi lại thông tin về IP traffic đi tới và đi từ các Elastic network interface trong VPC. Bạn có thể dùng tính năng này để giám sát traffic bị VPC BPA chặn, không cho tới network interface của instance.

Tạo flow log cho VPC theo các bước trong [Work with flow logs](../08%20-%20Monitoring/08-01-05-working-with-flow-logs.md).

Khi tạo flow log, đảm bảo bạn dùng định dạng tùy chỉnh có field `reject-reason`.

Khi xem flow log, nếu traffic tới một ENI bị từ chối do VPC BPA, bạn sẽ thấy `reject-reason` là `BPA` trong mục flow log.

Ngoài [các giới hạn](../08%20-%20Monitoring/08-01-04-flow-logs-limitations.md) tiêu chuẩn của VPC flow log, lưu ý các giới hạn sau riêng cho VPC BPA:

- Flow log cho VPC BPA không gồm [các record bị bỏ qua](../08%20-%20Monitoring/08-01-03-flow-logs-records-examples.md#flow-log-example-no-data).
- Flow log cho VPC BPA không gồm [`bytes`](../08%20-%20Monitoring/08-01-02-flow-log-records.md#flow-logs-fields), kể cả khi bạn đưa field `bytes` vào flow log.

---

<a id="security-vpc-bpa-cloudtrail"></a>

## 3. Theo dõi việc xóa exclusion bằng CloudTrail

**📘 Theo docs AWS**

Phần này giải thích cách dùng AWS CloudTrail để giám sát và theo dõi việc xóa VPC BPA exclusion.

**AWS Management Console**

Bạn có thể xem các exclusion đã xóa trong **CloudTrail Event history** bằng cách tra **Resource type** > `AWS::EC2::VPCBlockPublicAccessExclusion` trong AWS CloudTrail console tại [https://console.aws.amazon.com/cloudtrailv2/](https://console.aws.amazon.com/cloudtrailv2/).

**AWS CLI**

Bạn có thể dùng lệnh `lookup-events` để xem các event liên quan tới việc xóa exclusion:

```
aws cloudtrail lookup-events --lookup-attributes AttributeKey=ResourceType,AttributeValue=AWS::EC2::VPCBlockPublicAccessExclusion
```

---

<a id="security-vpc-bpa-verify-RA"></a>

## 4. Xác minh kết nối bị chặn bằng Reachability Analyzer

**📘 Theo docs AWS**

[VPC Reachability Analyzer](https://docs.aws.amazon.com/vpc/latest/reachability/what-is-reachability-analyzer.html) có thể được dùng để đánh giá các network path nhất định có tới được hay không với cấu hình mạng của bạn, gồm cả thiết lập VPC BPA.

Để biết các Region có Reachability Analyzer, xem [Considerations](https://docs.aws.amazon.com/vpc/latest/reachability/how-reachability-analyzer-works.html#considerations) trong *Reachability Analyzer Guide*.

**AWS Management Console**

1. Mở AWS Network Insights console tại [https://console.aws.amazon.com/networkinsights/home#ReachabilityAnalyzer](https://console.aws.amazon.com/networkinsights/home#ReachabilityAnalyzer).
1. Chọn **Create and analyze path**.
1. Với **Source Type**, chọn **Internet Gateways** rồi chọn internet gateway bạn muốn chặn traffic từ đó trong dropdown **Source**.
1. Với **Destination Type**, chọn **Instances** rồi chọn instance bạn muốn chặn traffic tới đó trong dropdown **Destination**.
1. Chọn **Create and analyze path**.
1. Chờ phân tích hoàn thành. Có thể mất vài phút.
1. Khi hoàn thành, bạn sẽ thấy **Reachability Status** là **Not reachable**, và **Path details** cho thấy `VPC_BLOCK_PUBLIC_ACCESS_ENABLED` là nguyên nhân không kết nối được.

**AWS CLI**

1. Tạo network path bằng ID của Internet Gateway bạn muốn chặn traffic từ đó (nguồn) và ID của instance bạn muốn chặn traffic tới đó (đích):

   ```
   aws ec2 --region us-east-2 create-network-insights-path --source igw-id --destination instance-id --protocol TCP
   ```

1. Bắt đầu phân tích network path:

   ```
   aws ec2 --region us-east-2 start-network-insights-analysis --network-insights-path-id nip-id
   ```

1. Lấy kết quả phân tích:

   ```
   aws ec2 --region us-east-2 describe-network-insights-analyses --network-insights-analysis-ids nia-id
   ```

1. Xác minh `VPC_BLOCK_PUBLIC_ACCESS_ENABLED` là `ExplanationCode` của việc không kết nối được.
