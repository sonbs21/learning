# Using AWS Lambda with AWS Infrastructure Composer

> Nguồn: **AWS Lambda Developer Guide — Using AWS Lambda with AWS Infrastructure Composer**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-appcomposer.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Export một Lambda Event Function sang Infrastructure Composer](#1-export-một-lambda-event-function-sang-infrastructure-composer)
   - [1.1. Cấu hình của Amazon S3 bucket trung chuyển](#11-cấu-hình-của-amazon-s3-bucket-trung-chuyển)
   - [1.2. Các permission cần có](#12-các-permission-cần-có)
2. [Tài nguyên khác](#2-tài-nguyên-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Infrastructure Composer là một công cụ trực quan để thiết kế các ứng dụng hiện đại trên AWS. Bạn thiết kế kiến trúc ứng dụng bằng cách kéo, gom nhóm và nối các AWS service trên một canvas trực quan. Infrastructure Composer tạo các infrastructure as code (IaC) template từ thiết kế của bạn, và bạn có thể deploy chúng bằng [AWS SAM](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/what-is-sam.html) hoặc [CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html).

## 1. Export một Lambda Event Function sang Infrastructure Composer

**📘 Theo docs AWS**

Bạn có thể bắt đầu dùng Infrastructure Composer bằng cách tạo một project mới dựa trên cấu hình của một Lambda Event Function có sẵn, ngay trong Lambda console. Để export cấu hình và code của function sang Infrastructure Composer nhằm tạo project mới, làm như sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn dùng làm nền cho project Infrastructure Composer.
3. Trong khung **Function overview**, chọn **Export to Infrastructure Composer**.

   Để export cấu hình và code của function sang Infrastructure Composer, Lambda tạo một Amazon S3 bucket trong account của bạn để lưu tạm dữ liệu này.

4. Trong hộp thoại, chọn **Confirm and create project** để chấp nhận tên mặc định cho bucket này và export cấu hình cùng code của function sang Infrastructure Composer.
5. (Tùy chọn) Để chọn tên khác cho Amazon S3 bucket mà Lambda tạo, nhập tên mới và chọn **Confirm and create project**. Tên Amazon S3 bucket phải là duy nhất trên toàn cầu và tuân theo [quy tắc đặt tên bucket](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html).
6. Để lưu project và các file của function trong Infrastructure Composer, kích hoạt [local sync mode](https://docs.aws.amazon.com/application-composer/latest/dg/reference-features-local-sync.html).

> **Lưu ý**
>
> Nếu bạn đã dùng tính năng **Export to Application Composer** trước đây và đã tạo một Amazon S3 bucket với tên mặc định, Lambda có thể dùng lại bucket này nếu nó vẫn còn. Chấp nhận tên bucket mặc định trong hộp thoại để dùng lại bucket có sẵn.

### 1.1. Cấu hình của Amazon S3 bucket trung chuyển

**📘 Theo docs AWS**

Amazon S3 bucket mà Lambda tạo để chuyển cấu hình của function tự động mã hóa các object bằng chuẩn mã hóa AES 256. Lambda cũng cấu hình bucket để dùng [bucket owner condition](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucket-owner-condition.html), đảm bảo chỉ AWS account của bạn thêm được object vào bucket.

Lambda cấu hình bucket để tự động xóa object sau 10 ngày kể từ khi upload. Tuy nhiên, Lambda không tự động xóa chính bucket đó. Để xóa bucket khỏi AWS account, làm theo hướng dẫn trong [Deleting a bucket](https://docs.aws.amazon.com/AmazonS3/latest/userguide/delete-bucket.html). Tên bucket mặc định dùng prefix `lambdasam`, một chuỗi 10 ký tự chữ và số, và AWS Region nơi bạn tạo function:

```
lambdasam-06f22da95b-us-east-1
```

Để tránh phát sinh thêm phí cho AWS account, chúng tôi khuyến nghị bạn xóa Amazon S3 bucket ngay khi đã export xong function sang Infrastructure Composer.

[Giá Amazon S3](https://aws.amazon.com/s3/pricing/) tiêu chuẩn được áp dụng.

### 1.2. Các permission cần có

**📘 Theo docs AWS**

Để dùng tính năng tích hợp Lambda với Infrastructure Composer, bạn cần một số permission để tải AWS SAM template và để ghi cấu hình của function vào Amazon S3.

Để tải AWS SAM template, bạn phải có permission dùng các API action sau:

- [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html)
- [iam:GetPolicyVersion](https://docs.aws.amazon.com/IAM/latest/APIReference/API_GetPolicyVersion.html)
- [iam:GetRole](https://docs.aws.amazon.com/IAM/latest/APIReference/API_GetRole.html)
- [iam:GetRolePolicy](https://docs.aws.amazon.com/IAM/latest/APIReference/API_GetRolePolicy.html)
- [iam:ListAttachedRolePolicies](https://docs.aws.amazon.com/IAM/latest/APIReference/API_ListAttachedRolePolicies.html)
- [iam:ListRolePolicies](https://docs.aws.amazon.com/IAM/latest/APIReference/API_ListRolePolicies.html)
- [iam:ListRoles](https://docs.aws.amazon.com/IAM/latest/APIReference/API_ListRoles.html)

Bạn có thể cấp permission dùng tất cả các action này bằng cách thêm AWS managed policy [AWSLambda\_ReadOnlyAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambda_ReadOnlyAccess.html) vào IAM user role của bạn.

Để Lambda ghi cấu hình của function vào Amazon S3, bạn phải có permission dùng các API action sau:

- [S3:PutObject](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutObject.html)
- [S3:CreateBucket](https://docs.aws.amazon.com/AmazonS3/latest/API/API_CreateBucket.html)
- [S3:PutBucketEncryption](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutBucketEncryption.html)
- [S3:PutBucketLifecycleConfiguration](https://docs.aws.amazon.com/AmazonS3/latest/API/API_PutBucketLifecycleConfiguration.html)

Nếu không export được cấu hình của function sang Infrastructure Composer, kiểm tra account của bạn có các permission cần cho những thao tác này không. Nếu đã có đủ permission mà vẫn không export được, kiểm tra xem có [resource-based policy](03-23-02-02-00-access-control-resource-based.md) nào giới hạn truy cập tới Amazon S3 không.

## 2. Tài nguyên khác

**📘 Theo docs AWS**

Để xem tutorial chi tiết hơn về cách thiết kế một ứng dụng serverless trong Infrastructure Composer dựa trên một Lambda Event Function có sẵn, xem [Using Lambda with infrastructure as code (IaC)](03-21-03-00-foundation-iac.md).

Để dùng Infrastructure Composer và AWS SAM thiết kế và deploy một ứng dụng serverless hoàn chỉnh dùng Lambda, bạn cũng có thể làm theo [tutorial AWS Infrastructure Composer](https://catalog.workshops.aws/serverless-patterns/en-US/dive-deeper/module1a) trong [AWS Serverless Patterns Workshop](https://catalog.workshops.aws/serverless-patterns/en-US).
