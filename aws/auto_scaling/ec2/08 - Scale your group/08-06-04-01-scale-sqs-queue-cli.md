# Configure scaling based on Amazon SQS

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure scaling based on Amazon SQS**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scale-sqs-queue-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Custom metric*, *namespace*, *dimension*, lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-06-04-00-as-using-sqs-queue.md](08-06-04-00-as-using-sqs-queue.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo CloudWatch custom metric](#1-bước-1-tạo-cloudwatch-custom-metric)
2. [Bước 2: Tạo target tracking scaling policy](#2-bước-2-tạo-target-tracking-scaling-policy)
3. [Bước 3: Kiểm thử scaling policy](#3-bước-3-kiểm-thử-scaling-policy)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Quy trình sau mô tả cách cấu hình automatic scaling dựa trên Amazon SQS. Bạn sẽ học cách tạo CloudWatch custom metric, cách thiết lập target tracking policy bằng AWS CLI, và cách kiểm thử cấu hình.

Trước khi bắt đầu, hãy đảm bảo bạn đã [cài đặt](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) và [cấu hình](https://docs.aws.amazon.com/cli/latest/userguide/cli-chap-configure.html) AWS CLI. Ngoài ra, bạn phải có một Amazon SQS queue để dùng. Các tác vụ sau giả định bạn đã có một queue (standard hoặc FIFO), một Auto Scaling group, và các EC2 instance chạy ứng dụng dùng queue đó.

Để biết thêm về Amazon SQS, xem [Amazon Simple Queue Service Developer Guide](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/).

**💡 Giải thích thêm**

Cần sẵn: AWS CLI đã cài và cấu hình, một SQS queue (standard hoặc FIFO), một Auto Scaling group với instance đang chạy ứng dụng dùng queue.

---

## 1. Bước 1: Tạo CloudWatch custom metric

**📘 Theo docs AWS**

Một custom metric được định nghĩa bằng metric name và namespace do bạn chọn. Namespace của custom metric không được bắt đầu bằng `AWS/`. Để biết thêm về việc publish custom metric, xem chủ đề [Publish custom metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/publishingMetrics.html) trong *Amazon CloudWatch User Guide*.

Làm theo quy trình này để tạo custom metric bằng cách trước tiên đọc thông tin từ AWS account. Sau đó, tính metric backlog per instance, như đã khuyến nghị ở phần trước. Cuối cùng, publish số này lên CloudWatch ở mức chi tiết 1 phút. Bất cứ khi nào có thể, AWS rất khuyến nghị bạn scale theo metric có mức chi tiết 1 phút để đảm bảo phản ứng nhanh hơn với thay đổi tải hệ thống.

**Để tạo CloudWatch custom metric (AWS CLI)**

1. Dùng lệnh SQS [get-queue-attributes](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/sqs/get-queue-attributes.html) để lấy số message đang chờ trong queue (`ApproximateNumberOfMessages`).

   ```bash
   aws sqs get-queue-attributes --queue-url https://sqs.region.amazonaws.com/123456789/MyQueue \
     --attribute-names ApproximateNumberOfMessages
   ```
2. Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) để lấy running capacity của group, tức số instance ở lifecycle state `InService`. Lệnh này trả về các instance của Auto Scaling group cùng lifecycle state của chúng.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-names my-asg
   ```
3. Tính backlog per instance bằng cách chia số message xấp xỉ có sẵn để lấy ra khỏi queue cho running capacity của group.
4. Tạo một script chạy mỗi phút để lấy giá trị backlog per instance và publish nó lên một CloudWatch custom metric. Khi publish custom metric, bạn chỉ định tên, namespace, unit, value của metric, và không hoặc nhiều dimension. Một dimension gồm một dimension name và một dimension value.

   Để publish custom metric, thay các giá trị mẫu bằng tên metric bạn muốn, giá trị của metric, một namespace (miễn là không bắt đầu bằng "`AWS`"), và dimension (tùy chọn), rồi chạy lệnh [put-metric-data](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/cloudwatch/put-metric-data.html) sau.

   ```bash
   aws cloudwatch put-metric-data --metric-name MyBacklogPerInstance --namespace MyNamespace \
     --unit None --value 20 --dimensions MyOptionalMetricDimensionName=MyOptionalMetricDimensionValue
   ```

Sau khi ứng dụng phát ra metric mong muốn, dữ liệu được gửi tới CloudWatch. Metric hiển thị trên CloudWatch console. Bạn có thể truy cập nó bằng cách đăng nhập AWS Management Console và vào trang CloudWatch. Sau đó, xem metric bằng cách vào trang metrics hoặc tìm nó bằng ô tìm kiếm. Để biết về việc xem metric, xem [View available metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/viewing_metrics_with_cloudwatch.html) trong *Amazon CloudWatch User Guide*.

**💡 Giải thích thêm**

Script chạy mỗi phút làm 4 việc:

```
1. get-queue-attributes        → ApproximateNumberOfMessages
2. describe-auto-scaling-groups → đếm instance InService
3. chia (1) ÷ (2)              → backlog per instance
4. put-metric-data             → publish lên custom metric (namespace không bắt đầu bằng AWS/)
```

---

## 2. Bước 2: Tạo target tracking scaling policy

**📘 Theo docs AWS**

Metric bạn đã tạo giờ có thể được thêm vào một target tracking scaling policy.

**Để tạo target tracking scaling policy (AWS CLI)**

1. Dùng lệnh `cat` sau để lưu target value cho scaling policy và một customized metric specification vào file JSON tên `config.json` trong thư mục home. Thay mỗi giá trị mẫu bằng thông tin của bạn. Ở `TargetValue`, tính metric acceptable backlog per instance và nhập vào đây. Để tính số này, chọn một giá trị độ trễ bình thường và chia cho thời gian trung bình để xử lý một message, như đã mô tả ở phần trước.

   Nếu bạn không chỉ định dimension nào cho metric đã tạo ở bước 1, đừng đưa dimension nào vào customized metric specification.

   ```
   $ cat ~/config.json
   {
      "TargetValue":100,
      "CustomizedMetricSpecification":{
         "MetricName":"MyBacklogPerInstance",
         "Namespace":"MyNamespace",
         "Dimensions":[
            {
               "Name":"MyOptionalMetricDimensionName",
               "Value":"MyOptionalMetricDimensionValue"
            }
         ],
         "Statistic":"Average",
         "Unit":"None"
      }
   }
   ```
2. Dùng lệnh [put-scaling-policy](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scaling-policy.html), cùng với file `config.json` đã tạo ở bước trước, để tạo scaling policy.

   ```bash
   aws autoscaling put-scaling-policy --policy-name sqs100-target-tracking-scaling-policy \
     --auto-scaling-group-name my-asg --policy-type TargetTrackingScaling \
     --target-tracking-configuration file://~/config.json
   ```

   Việc này tạo hai alarm: một cho scale out và một cho scale in. Nó cũng trả về Amazon Resource Name (ARN) của policy được đăng ký với CloudWatch, mà CloudWatch dùng để kích hoạt scaling bất cứ khi nào ngưỡng metric bị vượt.

**💡 Giải thích thêm**

- `MetricName`, `Namespace`, `Dimensions` trong `config.json` phải khớp với những gì script ở Bước 1 publish; không publish dimension thì bỏ hẳn `Dimensions`.
- `TargetValue` = acceptable backlog per instance (độ trễ bình thường ÷ thời gian xử lý một message).

---

## 3. Bước 3: Kiểm thử scaling policy

**📘 Theo docs AWS**

Sau khi thiết lập xong, hãy xác minh scaling policy hoạt động. Bạn có thể kiểm thử bằng cách tăng số message trong SQS queue rồi xác minh Auto Scaling group đã launch thêm một EC2 instance. Bạn cũng có thể kiểm thử bằng cách giảm số message trong SQS queue rồi xác minh Auto Scaling group đã terminate một EC2 instance.

**Để kiểm thử chức năng scale out**

1. Làm theo các bước trong [Creating an Amazon SQS standard queue and sending a message](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/creating-sqs-standard-queues.html) hoặc [Creating an Amazon SQS FIFO queue and sending a message](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/creating-sqs-fifo-queues.html) để thêm message vào queue. Đảm bảo bạn đã tăng số message trong queue để metric backlog per instance vượt target value.

   Có thể mất vài phút để thay đổi kích hoạt alarm.
2. Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) để xác minh group đã launch một instance.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

**Để kiểm thử chức năng scale in**

1. Làm theo các bước trong [Receive and delete a message (console)](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/step-receive-delete-message.html) để xóa message khỏi queue. Đảm bảo bạn đã giảm số message trong queue để metric backlog per instance thấp hơn target value.

   Có thể mất vài phút để thay đổi kích hoạt alarm.
2. Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) để xác minh group đã terminate một instance.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

**💡 Giải thích thêm**

| Kiểm thử | Làm gì với queue | Kỳ vọng (sau vài phút) |
|---|---|---|
| Scale out | Thêm message → backlog per instance > target | Group launch thêm instance |
| Scale in | Xóa message → backlog per instance < target | Group terminate một instance |

Ghi chú về chính trang gốc: Bước 1 dùng `--auto-scaling-group-names` (số nhiều), còn Bước 3 dùng `--auto-scaling-group-name` (số ít). Bản dịch giữ nguyên như trang gốc.
