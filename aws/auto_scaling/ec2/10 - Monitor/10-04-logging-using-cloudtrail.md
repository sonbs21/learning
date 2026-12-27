# Log Amazon EC2 Auto Scaling API calls with AWS CloudTrail

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Log Amazon EC2 Auto Scaling API calls with AWS CloudTrail**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/logging-using-cloudtrail.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Event history*, *trail*, *management event*, *control plane*, tên API và trường JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-00-as-monitoring-features.md](10-00-as-monitoring-features.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Auto Scaling management event trong CloudTrail](#1-auto-scaling-management-event-trong-cloudtrail)
2. [Ví dụ event của Auto Scaling](#2-ví-dụ-event-của-auto-scaling)
3. [Lời gọi RemoveAction của Auto Scaling tới CloudWatch](#3-lời-gọi-removeaction-của-auto-scaling-tới-cloudwatch)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling được tích hợp với [AWS CloudTrail](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html), một dịch vụ cung cấp bản ghi các hành động do một user, role hoặc một dịch vụ AWS thực hiện. CloudTrail ghi lại các API call tới Auto Scaling dưới dạng event. Các call được ghi lại bao gồm call từ AWS Management Console và call từ code tới các API operation của Auto Scaling. Dùng thông tin CloudTrail thu thập, bạn có thể xác định request nào đã được gửi tới Auto Scaling, địa chỉ IP gửi request, thời điểm gửi, và các chi tiết khác.

Mỗi event hoặc log entry chứa thông tin về ai đã tạo request. Thông tin danh tính giúp bạn xác định:
- Request được thực hiện bằng credential của root user hay của user.
- Request có được thực hiện thay mặt cho một user IAM Identity Center hay không.
- Request có được thực hiện bằng temporary security credential của một role hoặc federated user hay không.
- Request có được thực hiện bởi một dịch vụ AWS khác hay không.

CloudTrail hoạt động trong tài khoản AWS của bạn ngay khi bạn tạo tài khoản, và bạn tự động có quyền truy cập **Event history** của CloudTrail. **Event history** của CloudTrail cung cấp bản ghi có thể xem, tìm kiếm, tải xuống và không thể thay đổi (immutable) về các management event được ghi lại trong 90 ngày qua trong một AWS Region. Để biết thêm thông tin, xem [Working with CloudTrail Event history](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/view-cloudtrail-events.html) trong *AWS CloudTrail User Guide*. Xem **Event history** không tốn phí CloudTrail.

Để có bản ghi liên tục về các event trong tài khoản AWS vượt quá 90 ngày, hãy tạo một trail.

**CloudTrail trail**
Một *trail* cho phép CloudTrail gửi log file tới một Amazon S3 bucket. Mọi trail được tạo bằng AWS Management Console đều là multi-Region. Bạn có thể tạo trail single-Region hoặc multi-Region bằng AWS CLI. Nên tạo trail multi-Region vì bạn sẽ ghi lại hoạt động ở tất cả AWS Region trong tài khoản. Nếu tạo trail single-Region, bạn chỉ xem được các event được ghi trong AWS Region của trail đó. Để biết thêm thông tin về trail, xem [Creating a trail for your AWS account](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-create-and-update-a-trail.html) và [Creating a trail for an organization](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/creating-trail-organization.html) trong *AWS CloudTrail User Guide*.
Bạn có thể gửi một bản sao các management event liên tục tới Amazon S3 bucket của mình mà không tốn phí CloudTrail bằng cách tạo trail, tuy nhiên sẽ có phí lưu trữ Amazon S3. Để biết thêm thông tin về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/). Để biết thông tin về giá Amazon S3, xem [Amazon S3 Pricing](https://aws.amazon.com/s3/pricing/).

**💡 Giải thích thêm**

| | Event history | Trail |
|---|---|---|
| Cần thiết lập | Không — có sẵn khi tạo tài khoản | Phải tạo |
| Thời gian lưu | 90 ngày gần nhất, theo từng Region | Liên tục, vượt quá 90 ngày (log file vào S3 bucket) |
| Phí | Không tốn phí CloudTrail để xem | Bản sao management event đầu tiên không tốn phí CloudTrail; có phí lưu trữ S3 |
| Phạm vi Region | Một Region | Console: luôn multi-Region; CLI: single hoặc multi (khuyến nghị multi) |

---

## 1. Auto Scaling management event trong CloudTrail

**📘 Theo docs AWS**

[Management event](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-management-events-with-cloudtrail.html#logging-management-events) cung cấp thông tin về các thao tác quản lý được thực hiện trên tài nguyên trong tài khoản AWS của bạn. Chúng còn được gọi là các thao tác control plane. Theo mặc định, CloudTrail ghi log management event.

Amazon EC2 Auto Scaling ghi log tất cả thao tác control plane của Auto Scaling dưới dạng management event. Để xem danh sách các thao tác control plane của Amazon EC2 Auto Scaling mà Auto Scaling ghi log vào CloudTrail, xem [Amazon EC2 Auto Scaling API Reference](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/Welcome.html).

---

## 2. Ví dụ event của Auto Scaling

**📘 Theo docs AWS**

Một event đại diện cho một request đơn lẻ từ bất kỳ nguồn nào và bao gồm thông tin về API operation được yêu cầu, ngày giờ của operation, các request parameter, v.v. CloudTrail log file không phải là một stack trace có thứ tự của các public API call, nên các event không xuất hiện theo thứ tự cụ thể nào.

Ví dụ sau cho thấy một CloudTrail event minh họa operation `CreateLaunchConfiguration`.

```json
{
    "eventVersion": "1.05",
    "userIdentity": {
        "type": "Root",
        "principalId": "123456789012",
        "arn": "arn:aws:iam::123456789012:root",
        "accountId": "123456789012",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "sessionContext": {
            "attributes": {
                "mfaAuthenticated": "false",
                "creationDate": "2018-08-21T17:05:42Z"
            }
        }
    },
    "eventTime": "2018-08-21T17:07:49Z",
    "eventSource": "autoscaling.amazonaws.com",
    "eventName": "CreateLaunchConfiguration",
    "awsRegion": "us-west-2",
    "sourceIPAddress": "192.0.2.0",
    "userAgent": "Coral/Jakarta",
    "requestParameters": {
        "ebsOptimized": false,
        "instanceMonitoring": {
            "enabled": false
        },
        "instanceType": "t2.micro",
        "keyName": "EC2-key-pair-oregon",
        "blockDeviceMappings": [
            {
                "deviceName": "/dev/xvda",
                "ebs": {
                    "deleteOnTermination": true,
                    "volumeSize": 8,
                    "snapshotId": "snap-01676e0a2c3c7de9e",
                    "volumeType": "gp2"
                }
            }
        ],
        "launchConfigurationName": "launch_configuration_1",
        "imageId": "ami-6cd6f714d79675a5",
        "securityGroups": [
            "sg-00c429965fd921483"
        ]
    },
    "responseElements": null,
    "requestID": "0737e2ea-fb2d-11e3-bfd8-99133058e7bb",
    "eventID": "3fcfb182-98f8-4744-bd45-b38835ab61cb",
    "eventType": "AwsApiCall",
    "recipientAccountId": "123456789012"
}
```

Để biết thông tin về nội dung của một CloudTrail record, xem [CloudTrail record contents](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-event-reference-record-contents.html) trong *AWS CloudTrail User Guide*.

**💡 Giải thích thêm**

Đối chiếu event mẫu với những gì phần mở đầu nói CloudTrail ghi lại:

| Thông tin | Trường trong event |
|---|---|
| Ai gửi request (ở đây là root user) | `userIdentity.type` = `Root` |
| Request gì | `eventSource`, `eventName` = `CreateLaunchConfiguration` |
| Từ IP nào | `sourceIPAddress` |
| Khi nào | `eventTime` |
| Chi tiết request | `requestParameters` |

---

## 3. Lời gọi RemoveAction của Auto Scaling tới CloudWatch

**📘 Theo docs AWS**

AWS CloudTrail log của bạn có thể cho thấy Auto Scaling gọi CloudWatch API `RemoveAction` khi Auto Scaling yêu cầu CloudWatch xóa automatic scaling action khỏi một alarm. Điều này có thể xảy ra nếu bạn deregister một scalable target, xóa một scaling policy, hoặc nếu một alarm gọi tới một scaling policy không tồn tại.

**💡 Giải thích thêm**

Thấy `RemoveAction` trong log là bình thường trong 3 trường hợp: deregister scalable target, xóa scaling policy, alarm gọi scaling policy không tồn tại.
