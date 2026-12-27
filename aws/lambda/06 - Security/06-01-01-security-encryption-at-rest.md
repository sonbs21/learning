# Data encryption at rest for AWS Lambda

> Nguồn: **AWS Lambda Developer Guide — Data encryption at rest for AWS Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/security-encryption-at-rest.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giám sát encryption key cho Lambda](#1-giám-sát-encryption-key-cho-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda luôn mã hóa khi lưu trữ các tài nguyên sau:

- Environment variable
- Các file bạn upload lên Lambda, gồm deployment package và layer archive
- Các đối tượng filter criteria của event source mapping
- Dữ liệu durable execution

> **Lưu ý**
>
> Với các function và layer dùng [self-managed S3 code storage](../03%20-%20Event%20Functions/03-07-03-configuration-self-managed-storage.md), Lambda không lưu một bản sao mã nguồn của bạn. Code vẫn nằm trong S3 bucket của bạn, và việc mã hóa khi lưu trữ cho mã nguồn được quản lý bởi cấu hình S3 bucket. Lambda sẽ dùng `KMSKeyArn` để mã hóa phiên bản đã giải nén của package mà Lambda dùng để invoke function. Để biết thêm thông tin, xem [Protecting data with server-side encryption](https://docs.aws.amazon.com/AmazonS3/latest/userguide/serv-side-encryption.html) trong *Amazon Simple Storage Service User Guide*.

Bạn có thể tùy chọn cấu hình Lambda dùng một customer managed key để mã hóa [environment variable](../03%20-%20Event%20Functions/03-07-08-01-configuration-envvars-encryption.md), [.zip deployment package](../03%20-%20Event%20Functions/03-07-01-01-encrypt-zip-package.md), [các đối tượng filter criteria](../03%20-%20Event%20Functions/03-08-04-invocation-eventfiltering.md) và [dữ liệu durable execution](../03%20-%20Event%20Functions/03-12-07-durable-encryption.md).

Amazon CloudWatch Logs và AWS X-Ray cũng mã hóa dữ liệu theo mặc định, và có thể được cấu hình để dùng một customer managed key. Để biết chi tiết, xem [Encrypt log data in CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/encrypt-log-data-kms.html) và [Data protection in AWS X-Ray](https://docs.aws.amazon.com/xray/latest/devguide/xray-console-encryption.html).

**💡 Giải thích thêm**

Mã hóa khi lưu trữ **luôn bật**, bạn không phải làm gì. Customer managed key chỉ là lựa chọn thêm, dùng khi bạn muốn tự kiểm soát key: ai được dùng, khi nào vô hiệu hóa, và xem được log mỗi lần key được dùng.

## 1. Giám sát encryption key cho Lambda

**📘 Theo docs AWS**

Khi bạn dùng một AWS KMS customer managed key với Lambda, bạn có thể dùng [AWS CloudTrail](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html). Các ví dụ sau là CloudTrail event cho các lời gọi `Decrypt`, `DescribeKey` và `GenerateDataKey` do Lambda thực hiện để truy cập dữ liệu được mã hóa bằng customer managed key của bạn.

Để xem các ví dụ CloudTrail riêng cho dữ liệu durable execution, xem [Monitoring KMS keys for durable functions](../03%20-%20Event%20Functions/03-12-07-durable-encryption.md).

**Decrypt**

Nếu bạn đã dùng một AWS KMS customer managed key để mã hóa đối tượng [filter criteria](../03%20-%20Event%20Functions/03-08-04-invocation-eventfiltering.md), Lambda gửi một request `Decrypt` thay mặt bạn khi bạn cố truy cập nó ở dạng plaintext (ví dụ, từ một lời gọi `ListEventSourceMappings`). Event ví dụ sau ghi lại thao tác `Decrypt`:

```
{
    "eventVersion": "1.09",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::123456789012:assumed-role/role-name/example",
        "accountId": "123456789012",
        "accessKeyId": "ASIAIOSFODNN7EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::123456789012:role/role-name",
                "accountId": "123456789012",
                "userName": "role-name"
            },
            "attributes": {
                "creationDate": "2024-05-30T00:45:23Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "lambda.amazonaws.com"
    },
    "eventTime": "2024-05-30T01:05:46Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "Decrypt",
    "awsRegion": "eu-west-1",
    "sourceIPAddress": "lambda.amazonaws.com",
    "userAgent": "lambda.amazonaws.com",
    "requestParameters": {
        "keyId": "arn:aws:kms:eu-west-1:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
        "encryptionContext": {
            "aws-crypto-public-key": "ABCD+7876787678+CDEFGHIJKL/888666888999888555444111555222888333111==",
            "aws:lambda:EventSourceArn": "arn:aws:sqs:eu-west-1:123456789012:sample-source",
            "aws:lambda:FunctionArn": "arn:aws:lambda:eu-west-1:123456789012:function:sample-function"
        },
        "encryptionAlgorithm": "SYMMETRIC_DEFAULT"
    },
    "responseElements": null,
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "AWS Internal",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:eu-west-1:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "123456789012",
    "eventCategory": "Management",
    "sessionCredentialFromConsole": "true"
}
```

**DescribeKey**

Nếu bạn đã dùng một AWS KMS customer managed key để mã hóa đối tượng [filter criteria](../03%20-%20Event%20Functions/03-08-04-invocation-eventfiltering.md), Lambda gửi một request `DescribeKey` thay mặt bạn khi bạn cố truy cập nó (ví dụ, từ một lời gọi `GetEventSourceMapping`). Event ví dụ sau ghi lại thao tác `DescribeKey`:

```
{
    "eventVersion": "1.09",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::123456789012:assumed-role/role-name/example",
        "accountId": "123456789012",
        "accessKeyId": "ASIAIOSFODNN7EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::123456789012:role/role-name",
                "accountId": "123456789012",
                "userName": "role-name"
            },
            "attributes": {
                "creationDate": "2024-05-30T00:45:23Z",
                "mfaAuthenticated": "false"
            }
        }
    },
    "eventTime": "2024-05-30T01:09:40Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "DescribeKey",
    "awsRegion": "eu-west-1",
    "sourceIPAddress": "54.240.197.238",
    "userAgent": "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36",
    "requestParameters": {
        "keyId": "a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
    },
    "responseElements": null,
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "AWS Internal",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:eu-west-1:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "123456789012",
    "eventCategory": "Management",
    "tlsDetails": {
        "tlsVersion": "TLSv1.3",
        "cipherSuite": "TLS_AES_256_GCM_SHA384",
        "clientProvidedHostHeader": "kms.eu-west-1.amazonaws.com"
    },
    "sessionCredentialFromConsole": "true"
}
```

**GenerateDataKey**

Khi bạn dùng một AWS KMS customer managed key để mã hóa đối tượng [filter criteria](../03%20-%20Event%20Functions/03-08-04-invocation-eventfiltering.md) trong một lời gọi `CreateEventSourceMapping` hoặc `UpdateEventSourceMapping`, Lambda gửi một request `GenerateDataKey` thay mặt bạn để tạo một data key dùng để mã hóa filter criteria ([envelope encryption](https://docs.aws.amazon.com/kms/latest/developerguide/concepts.html#enveloping)). Event ví dụ sau ghi lại thao tác `GenerateDataKey`:

```
{
    "eventVersion": "1.09",
    "userIdentity": {
        "type": "AssumedRole",
        "principalId": "AROA123456789EXAMPLE:example",
        "arn": "arn:aws:sts::123456789012:assumed-role/role-name/example",
        "accountId": "123456789012",
        "accessKeyId": "ASIAIOSFODNN7EXAMPLE",
        "sessionContext": {
            "sessionIssuer": {
                "type": "Role",
                "principalId": "AROA123456789EXAMPLE",
                "arn": "arn:aws:iam::123456789012:role/role-name",
                "accountId": "123456789012",
                "userName": "role-name"
            },
            "attributes": {
                "creationDate": "2024-05-30T00:06:07Z",
                "mfaAuthenticated": "false"
            }
        },
        "invokedBy": "lambda.amazonaws.com"
    },
    "eventTime": "2024-05-30T01:04:18Z",
    "eventSource": "kms.amazonaws.com",
    "eventName": "GenerateDataKey",
    "awsRegion": "eu-west-1",
    "sourceIPAddress": "lambda.amazonaws.com",
    "userAgent": "lambda.amazonaws.com",
    "requestParameters": {
        "numberOfBytes": 32,
        "keyId": "arn:aws:kms:eu-west-1:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111",
        "encryptionContext": {
            "aws-crypto-public-key": "ABCD+7876787678+CDEFGHIJKL/888666888999888555444111555222888333111==",
            "aws:lambda:EventSourceArn": "arn:aws:sqs:eu-west-1:123456789012:sample-source",
            "aws:lambda:FunctionArn": "arn:aws:lambda:eu-west-1:123456789012:function:sample-function"
        },
    },
    "responseElements": null,
    "requestID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEaaaaa",
    "eventID": "a1b2c3d4-5678-90ab-cdef-EXAMPLEbbbbb",
    "readOnly": true,
    "resources": [
        {
            "accountId": "AWS Internal",
            "type": "AWS::KMS::Key",
            "ARN": "arn:aws:kms:eu-west-1:123456789012:key/a1b2c3d4-5678-90ab-cdef-EXAMPLE11111"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "123456789012",
    "eventCategory": "Management"
}
```

**💡 Giải thích thêm**

| Bạn làm | Lambda gọi KMS |
| --- | --- |
| Tạo hoặc cập nhật event source mapping có filter criteria | `GenerateDataKey` |
| Đọc lại filter criteria ở dạng plaintext | `Decrypt` |
| Xem một event source mapping | `DescribeKey` |

Khi đọc các event này, hãy nhìn `encryptionContext`: nó cho biết key được dùng cho function nào (`aws:lambda:FunctionArn`) và event source nào (`aws:lambda:EventSourceArn`).

*Envelope encryption*: dữ liệu được mã hóa bằng một data key, rồi chính data key đó được mã hóa bằng KMS key của bạn.

Ví dụ `GenerateDataKey` trong bản gốc có một dấu phẩy thừa trước dấu `}` đóng `requestParameters`, nên không phải JSON hợp lệ.
