# Create Auto Scaling groups with AWS CloudFormation

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create Auto Scaling groups with AWS CloudFormation**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/creating-auto-scaling-groups-with-cloudformation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Template*, *stack*, tên resource type CloudFormation giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Amazon EC2 Auto Scaling và CloudFormation template](#1-amazon-ec2-auto-scaling-và-cloudformation-template)
2. [Tìm hiểu thêm về CloudFormation](#2-tìm-hiểu-thêm-về-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling được tích hợp với AWS CloudFormation, một service giúp bạn mô hình hóa và thiết lập các tài nguyên AWS để bạn tốn ít thời gian hơn cho việc tạo và quản lý tài nguyên và hạ tầng. Bạn tạo một template mô tả tất cả các tài nguyên AWS bạn muốn (chẳng hạn Auto Scaling group), và CloudFormation provision và cấu hình các tài nguyên đó cho bạn.

Khi dùng CloudFormation, bạn có thể tái sử dụng template để thiết lập các tài nguyên Amazon EC2 Auto Scaling một cách nhất quán và lặp lại. Mô tả tài nguyên một lần, rồi provision cùng những tài nguyên đó nhiều lần trên nhiều AWS account và Region.

---

## 1. Amazon EC2 Auto Scaling và CloudFormation template

**📘 Theo docs AWS**

Để provision và cấu hình tài nguyên cho Amazon EC2 Auto Scaling và các service liên quan, bạn phải hiểu [CloudFormation templates](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/template-guide.html). Template là các file văn bản định dạng JSON hoặc YAML. Các template này mô tả những tài nguyên bạn muốn provision trong CloudFormation stack. Nếu chưa quen với JSON hoặc YAML, bạn có thể dùng CloudFormation Designer để bắt đầu với CloudFormation template. Để biết thêm thông tin, xem [What is CloudFormation Designer?](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/working-with-templates-cfn-designer.html) trong *AWS CloudFormation User Guide*.

Để bắt đầu tạo stack template của riêng bạn cho Amazon EC2 Auto Scaling, hãy hoàn thành các việc sau:
- Tạo launch template bằng [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html).
- Tạo Auto Scaling group bằng [AWS::AutoScaling::AutoScalingGroup](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-autoscaling-autoscalinggroup.html).

Để xem walkthrough hướng dẫn triển khai một Auto Scaling group phía sau Application Load Balancer, xem [Walkthrough: Create a scaled and load-balanced application](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/walkthrough-autoscaling.html) trong *AWS CloudFormation User Guide*.

Bạn có thể tìm thêm các ví dụ hữu ích về template snippet tạo Auto Scaling group và các tài nguyên liên quan trong các mục sau của *AWS CloudFormation User Guide*:
- [Amazon EC2 Auto Scaling resource type reference](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/AWS_AutoScaling.html)
- [Configure Amazon EC2 Auto Scaling resources with AWS CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/quickref-ec2-auto-scaling.html)

**💡 Giải thích thêm**

Luồng làm việc theo trang này:

```
Viết template (JSON/YAML)
  ├─ AWS::EC2::LaunchTemplate           → launch template
  └─ AWS::AutoScaling::AutoScalingGroup → Auto Scaling group
        ↓
CloudFormation tạo stack → provision + cấu hình tài nguyên
        ↓
Dùng lại template cho account / Region khác → tài nguyên giống nhau
```

---

## 2. Tìm hiểu thêm về CloudFormation

**📘 Theo docs AWS**

Để tìm hiểu thêm về CloudFormation, xem các tài nguyên sau:
- [AWS CloudFormation](https://aws.amazon.com/cloudformation/)
- [AWS CloudFormation User Guide](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html)
- [CloudFormation API Reference](https://docs.aws.amazon.com/AWSCloudFormation/latest/APIReference/Welcome.html)
- [AWS CloudFormation Command Line Interface User Guide](https://docs.aws.amazon.com/cloudformation-cli/latest/userguide/what-is-cloudformation-cli.html)
