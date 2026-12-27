# Invoke a Lambda Event Function with Amazon S3 batch events

> Nguồn: **AWS Lambda Developer Guide — Invoke a Lambda Event Function with Amazon S3 batch events**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-s3-batch.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Gọi Lambda Event Function từ Amazon S3 batch operations](#1-gọi-lambda-event-function-từ-amazon-s3-batch-operations)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Amazon S3 batch operations để gọi một Lambda Event Function trên một tập lớn các Amazon S3 object. Amazon S3 theo dõi tiến độ của batch operation, gửi thông báo, và lưu một completion report cho biết trạng thái của từng hành động.

Để chạy một batch operation, bạn tạo một Amazon S3 [batch operations job](https://docs.aws.amazon.com/AmazonS3/latest/dev/batch-ops-operations.html). Khi tạo job, bạn cung cấp một manifest (danh sách các object) và cấu hình hành động cần thực hiện trên các object đó.

Khi batch job bắt đầu, Amazon S3 gọi Lambda Event Function theo kiểu [đồng bộ](03-08-01-invocation-sync.md) cho từng object trong manifest. Tham số event chứa tên của bucket và object.

Ví dụ sau cho thấy event mà Amazon S3 gửi tới Lambda Event Function cho một object tên **customerImage1.jpg** trong bucket **amzn-s3-demo-bucket**.

**Ví dụ Amazon S3 batch request event**

```
{
"invocationSchemaVersion": "1.0",
    "invocationId": "YXNkbGZqYWRmaiBhc2RmdW9hZHNmZGpmaGFzbGtkaGZza2RmaAo",
    "job": {
        "id": "f3cc4f60-61f6-4a2b-8a21-d07600c373ce"
    },
    "tasks": [
        {
            "taskId": "dGFza2lkZ29lc2hlcmUK",
            "s3Key": "customerImage1.jpg",
            "s3VersionId": "1",
            "s3BucketArn": "arn:aws:s3:::amzn-s3-demo-bucket"
        }
    ]  
}
```

Lambda Event Function của bạn phải trả về một JSON object có các field như trong ví dụ sau. Bạn có thể sao chép `invocationId` và `taskId` từ tham số event. Bạn có thể trả về một chuỗi trong `resultString`. Amazon S3 lưu các giá trị `resultString` vào completion report.

**Ví dụ Amazon S3 batch request response**

```
{
  "invocationSchemaVersion": "1.0",
  "treatMissingKeysAs" : "PermanentFailure",
  "invocationId" : "YXNkbGZqYWRmaiBhc2RmdW9hZHNmZGpmaGFzbGtkaGZza2RmaAo",
  "results": [
    {
      "taskId": "dGFza2lkZ29lc2hlcmUK",
      "resultCode": "Succeeded",
      "resultString": "[\"Alice\", \"Bob\"]"
    }
  ]
}
```

**💡 Giải thích thêm**

Hai field nối response với request:

| Field trong response | Lấy từ đâu |
| --- | --- |
| `invocationId` | `invocationId` của event |
| `results[].taskId` | `tasks[].taskId` của event |
| `results[].resultCode` | Function tự quyết định |
| `results[].resultString` | Function tự đặt, được lưu vào completion report |

Với Java, thư viện `aws-lambda-java-events` có sẵn class `S3BatchEvent` và `S3BatchResponse` cho hai cấu trúc này. Method `S3BatchResponse.fromS3BatchEvent(event)` tạo builder của response từ event.

## 1. Gọi Lambda Event Function từ Amazon S3 batch operations

**📘 Theo docs AWS**

Bạn có thể gọi Lambda Event Function bằng một function ARN unqualified hoặc qualified. Nếu bạn muốn dùng cùng một function version cho toàn bộ batch job, cấu hình một function version cụ thể trong tham số `FunctionARN` khi tạo job. Nếu bạn cấu hình một alias hoặc qualifier $LATEST, batch job lập tức bắt đầu gọi version mới của function nếu alias hoặc $LATEST được cập nhật trong lúc job đang chạy.

Lưu ý rằng bạn không thể dùng lại một function có sẵn dựa trên Amazon S3 event cho batch operations. Đó là vì Amazon S3 batch operation truyền một tham số event khác tới Lambda Event Function và cần một message trả về có cấu trúc JSON cụ thể.

Trong [resource-based policy](03-23-02-02-00-access-control-resource-based.md) mà bạn tạo cho Amazon S3 batch job, đảm bảo rằng bạn đặt permission để job gọi Lambda Event Function.

Trong execution role của function, đặt một [trust policy để Amazon S3 assume role khi nó chạy function của bạn](https://docs.aws.amazon.com/AmazonS3/latest/userguide/batch-ops-iam-role-policies.html).

Nếu function dùng AWS SDK để quản lý các Amazon S3 resource, bạn cần thêm Amazon S3 permission vào execution role.

Khi job chạy, Amazon S3 khởi động nhiều function instance để xử lý các Amazon S3 object song song, cho tới [giới hạn concurrency](03-09-00-lambda-concurrency.md) của function. Amazon S3 giới hạn việc tăng số instance ban đầu để tránh chi phí dư thừa cho các job nhỏ.

Nếu Lambda Event Function trả về response code `TemporaryFailure`, Amazon S3 retry thao tác đó.

Để biết thêm về Amazon S3 batch operations, xem [Performing batch operations](https://docs.aws.amazon.com/AmazonS3/latest/dev/batch-ops.html) trong *Amazon S3 Developer Guide*.

Để xem ví dụ về cách dùng Lambda Event Function trong Amazon S3 batch operations, xem [Invoking a Lambda function from Amazon S3 batch operations](https://docs.aws.amazon.com/AmazonS3/latest/dev/batch-ops-invoke-lambda.html) trong *Amazon S3 Developer Guide*.

**💡 Giải thích thêm**

Nên cấu hình `FunctionARN` với một version cụ thể khi job xử lý nhiều object. Nếu dùng alias hoặc `$LATEST` và có người deploy giữa chừng, các object đầu và cuối của cùng một job sẽ được xử lý bằng code khác nhau.
