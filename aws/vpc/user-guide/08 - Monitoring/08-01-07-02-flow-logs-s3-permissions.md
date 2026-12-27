# Amazon S3 bucket permissions for flow logs

> Nguồn: **Amazon VPC User Guide — Amazon S3 bucket permissions for flow logs**
> <https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-s3-permissions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, Amazon S3 bucket và các object trong đó là private. Chỉ chủ sở hữu bucket truy cập được bucket và các object lưu trong đó. Tuy nhiên, chủ sở hữu bucket có thể cấp quyền truy cập cho các tài nguyên và user khác bằng cách viết một access policy.

Nếu user tạo flow log sở hữu bucket và có quyền `PutBucketPolicy` và `GetBucketPolicy` trên bucket, AWS tự động gắn policy sau vào bucket. Policy này ghi đè mọi policy đang gắn với bucket.

Nếu không, chủ sở hữu bucket phải thêm policy này vào bucket, chỉ định AWS account ID của người tạo flow log, nếu không việc tạo flow log sẽ thất bại. Để biết thêm thông tin, xem [Using bucket policies](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucket-policies.html) trong *Amazon Simple Storage Service User Guide*.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Sid": "AWSLogDeliveryWrite",
            "Effect": "Allow",
            "Principal": {
                "Service": "delivery.logs.amazonaws.com"
            },
            "Action": "s3:PutObject",
            "Resource": "arn:aws:s3:::amzn-s3-demo-bucket/*",
            "Condition": {
                "StringEquals": {
                    "aws:SourceAccount": "123456789012",
                    "s3:x-amz-acl": "bucket-owner-full-control"
                },
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:logs:us-east-1:123456789012:*"
                }
            }
        },
        {
            "Sid": "AWSLogDeliveryAclCheck",
            "Effect": "Allow",
            "Principal": {
                "Service": "delivery.logs.amazonaws.com"
            },
            "Action": "s3:GetBucketAcl",
            "Resource": "arn:aws:s3:::amzn-s3-demo-bucket",
            "Condition": {
                "StringEquals": {
                    "aws:SourceAccount": "123456789012"
                },
                "ArnLike": {
                    "aws:SourceArn": "arn:aws:logs:us-east-1:123456789012:*"
                }
            }
        }
    ]
}
```

ARN bạn chỉ định cho *my-s3-arn* phụ thuộc vào việc bạn có dùng Hive-compatible S3 prefixes hay không.

- Prefix mặc định

  ```
  arn:aws:s3:::bucket_name/optional_folder/AWSLogs/account_id/*
  ```

- Hive-compatible S3 prefixes

  ```
  arn:aws:s3:::bucket_name/optional_folder/AWSLogs/aws-account-id=account_id/*
  ```

Best practice là cấp các quyền này cho log delivery service principal thay vì cho ARN của từng tài khoản AWS. Một best practice khác là dùng các condition key `aws:SourceAccount` và `aws:SourceArn` để bảo vệ trước [vấn đề confused deputy](https://docs.aws.amazon.com/IAM/latest/UserGuide/confused-deputy.html). Source account là chủ sở hữu flow log và source ARN là ARN wildcard (\*) của dịch vụ logs.

Lưu ý rằng log delivery service gọi API action `HeadBucket` của Amazon S3 để xác minh sự tồn tại và vị trí của S3 bucket. Bạn không bắt buộc phải cấp cho log delivery service quyền gọi action này. Dịch vụ vẫn phân phối VPC flow log kể cả khi không xác nhận được S3 bucket tồn tại. Tuy nhiên, sẽ có lỗi `AccessDenied` cho lần gọi `HeadBucket` trong CloudTrail log của bạn.

**💡 Giải thích thêm**

- Cẩn thận: khi bạn sở hữu bucket và có đủ quyền, policy tự động gắn vào sẽ **ghi đè** bucket policy đang có. Nên sao lưu policy cũ trước.
