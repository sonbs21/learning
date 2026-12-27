# Creating cross-account event source mappings in Lambda

> Nguồn: **AWS Lambda Developer Guide — Creating cross-account event source mappings in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/msk-cross-account.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Bạn có thể dùng [multi-VPC private connectivity](https://docs.aws.amazon.com/msk/latest/developerguide/aws-access-mult-vpc.html) để kết nối một Lambda Event Function với một provisioned MSK cluster ở AWS account khác. Multi-VPC connectivity dùng AWS PrivateLink, giữ mọi traffic trong mạng của AWS.

> **Lưu ý**
>
> Bạn không thể tạo cross-account event source mapping cho serverless MSK cluster.

Để tạo cross-account event source mapping, trước tiên bạn phải [cấu hình multi-VPC connectivity cho MSK cluster](https://docs.aws.amazon.com/msk/latest/developerguide/aws-access-mult-vpc.html#mvpc-cluster-owner-action-turn-on). Khi tạo event source mapping, dùng managed VPC connection ARN thay cho cluster ARN, như trong các ví dụ sau. Thao tác [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) cũng khác nhau tùy loại authentication mà MSK cluster dùng.

**Ví dụ — Tạo cross-account event source mapping cho cluster dùng IAM authentication**

Khi cluster dùng [IAM role-based authentication](03-11-01-01-03-01-msk-cluster-auth.md), bạn không cần object [SourceAccessConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_SourceAccessConfiguration.html). Ví dụ:

```bash
aws lambda create-event-source-mapping \
  --event-source-arn arn:aws:kafka:us-east-1:111122223333:vpc-connection/444455556666/my-cluster-name/51jn98b4-0a61-46cc-b0a6-61g9a3d797d5-7 \
  --topics AWSKafkaTopic \
  --starting-position LATEST \
  --function-name my-kafka-function
```

**Ví dụ — Tạo cross-account event source mapping cho cluster dùng SASL/SCRAM authentication**

Nếu cluster dùng [SASL/SCRAM authentication](03-11-01-01-03-01-msk-cluster-auth.md), bạn phải thêm một object [SourceAccessConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_SourceAccessConfiguration.html) chỉ định `SASL_SCRAM_512_AUTH` và một Secrets Manager secret ARN.

Có hai cách dùng secret cho cross-account Amazon MSK event source mapping với SASL/SCRAM authentication:

- Tạo một secret trong account của Lambda Event Function và đồng bộ nó với secret của cluster. [Tạo một rotation](https://docs.aws.amazon.com/secretsmanager/latest/userguide/rotating-secrets.html) để giữ hai secret đồng bộ. Cách này cho bạn quyền kiểm soát secret từ account của function.
- Dùng secret gắn với MSK cluster. Secret này phải cho phép truy cập cross-account tới account của Lambda Event Function. Để biết thêm thông tin, xem [Permissions to AWS Secrets Manager secrets for users in a different account](https://docs.aws.amazon.com/secretsmanager/latest/userguide/auth-and-access_examples_cross.html).

```
aws lambda create-event-source-mapping \
  --event-source-arn arn:aws:kafka:us-east-1:111122223333:vpc-connection/444455556666/my-cluster-name/51jn98b4-0a61-46cc-b0a6-61g9a3d797d5-7 \
  --topics AWSKafkaTopic \
  --starting-position LATEST \
  --function-name my-kafka-function \
  --source-access-configurations '[{"Type": "SASL_SCRAM_512_AUTH","URI": "arn:aws:secretsmanager:us-east-1:444455556666:secret:my-secret"}]'
```

**Ví dụ — Tạo cross-account event source mapping cho cluster dùng mTLS authentication**

Nếu cluster dùng [mTLS authentication](03-11-01-01-03-01-msk-cluster-auth.md), bạn phải thêm một object [SourceAccessConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_SourceAccessConfiguration.html) chỉ định `CLIENT_CERTIFICATE_TLS_AUTH` và một Secrets Manager secret ARN. Secret có thể được lưu trong account của cluster hoặc account của Lambda Event Function.

```
aws lambda create-event-source-mapping \
  --event-source-arn arn:aws:kafka:us-east-1:111122223333:vpc-connection/444455556666/my-cluster-name/51jn98b4-0a61-46cc-b0a6-61g9a3d797d5-7 \
  --topics AWSKafkaTopic \
  --starting-position LATEST \
  --function-name my-kafka-function \
  --source-access-configurations '[{"Type": "CLIENT_CERTIFICATE_TLS_AUTH","URI": "arn:aws:secretsmanager:us-east-1:444455556666:secret:my-secret"}]'
```

**💡 Giải thích thêm**

| | Cùng account | Khác account |
| --- | --- | --- |
| Giá trị `--event-source-arn` | ARN của cluster (`…:cluster/…`) | ARN của VPC connection (`…:vpc-connection/…`) |
| Chuẩn bị trước | | Bật multi-VPC connectivity trên MSK cluster |
| Serverless MSK cluster | | Không hỗ trợ |
