# Lambda Managed Instances quotas

> Nguồn: **AWS Lambda Developer Guide — Lambda Managed Instances quotas**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-quotas.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quota request của Lambda API](#1-quota-request-của-lambda-api)
2. [Quota resource của Lambda Managed Instances](#2-quota-resource-của-lambda-managed-instances)
3. [Quota event source mapping](#3-quota-event-source-mapping)
4. [Yêu cầu tăng quota](#4-yêu-cầu-tăng-quota)
5. [Các bước tiếp theo](#5-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này mô tả các service quota của AWS Lambda Managed Instances. Các quota này tách biệt với quota của AWS Lambda (default). Một số quota có thể tăng khi yêu cầu.

Ngoài các quota trên trang này, Lambda Managed Instances còn chịu [service quota của Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-resource-limits.html) áp dụng cho account của bạn. Các quota thường ảnh hưởng tới khách hàng dùng Lambda Managed Instances gồm [giới hạn vCPU theo EC2 instance type](https://docs.aws.amazon.com/ec2/latest/instancetypes/ec2-instance-quotas.html), [giới hạn Amazon EBS volume](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ebs-resource-quotas.html) và [số địa chỉ IP còn trống trong các VPC subnet của bạn](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html).

## 1. Quota request của Lambda API

**📘 Theo docs AWS**

Các quota này kiểm soát tốc độ bạn có thể gọi API để quản lý capacity provider của Lambda Managed Instances. Giới hạn tốc độ API đọc và ghi áp dụng cho mọi thao tác capacity provider cộng lại, gồm tạo, cập nhật, mô tả và xóa capacity provider.

| Resource | Quota |
| --- | --- |
| Tốc độ cộng gộp tối đa (request mỗi giây) cho mọi API đọc của capacity provider | 15 request mỗi giây. Không thể tăng. |
| Tốc độ cộng gộp tối đa (request mỗi giây) cho mọi API ghi của capacity provider | 1 request mỗi giây. Không thể tăng. |

## 2. Quota resource của Lambda Managed Instances

**📘 Theo docs AWS**

Các quota này định nghĩa giới hạn cho các resource cốt lõi của Lambda Managed Instances trong AWS account. Chúng chi phối số capacity provider bạn có thể tạo và số phiên bản function có thể gắn với mỗi capacity provider.

| Resource | Quota |
| --- | --- |
| Capacity provider | 1.000. Số capacity provider tối đa được tạo trong một account. |
| Phiên bản function mỗi capacity provider | 100. Số phiên bản function tối đa mỗi capacity provider. Không thể tăng. |
| vCPU mỗi capacity provider | 15.000. Số vCPU tối đa mỗi capacity provider. |

**💡 Giải thích thêm**

Giới hạn 100 phiên bản dễ chạm tới nếu CI/CD publish phiên bản đánh số ở mỗi lần deploy. Hãy xóa phiên bản cũ, hoặc dùng `$LATEST.PUBLISHED`.

## 3. Quota event source mapping

**📘 Theo docs AWS**

Các quota này kiểm soát giới hạn thông lượng và cấu hình khi xử lý event từ các AWS service khác nhau trên Lambda Managed Instances. Giới hạn thông lượng đảm bảo hiệu năng dễ dự đoán, còn giới hạn số mapping giúp duy trì sự ổn định của service. Event source mapping trên Lambda Managed Instances hỗ trợ Amazon SQS, DynamoDB Streams, Amazon Kinesis Data Streams, Amazon MSK và Apache Kafka tự quản lý làm event source.

| Resource | Quota |
| --- | --- |
| Thông lượng event source mapping SQS tiêu chuẩn trên Lambda Managed Instances | 5 MB mỗi giây. Không thể tăng. |
| Thông lượng event source mapping Kafka tiêu chuẩn trên Lambda Managed Instances | 1 MB mỗi giây. Không thể tăng. |
| Số event source mapping Kafka tiêu chuẩn trên Lambda Managed Instances | 100 event source mapping. Không thể tăng. |
| Thông lượng event source mapping Kinesis trên Lambda Managed Instances | 25 MB mỗi giây. Có thể tăng. |
| Thông lượng event source mapping DynamoDB trên Lambda Managed Instances | 10 MB mỗi giây. Có thể tăng. |
| Thông lượng request invoke cho invocation bất đồng bộ trên Lambda Managed Instances | 5 MB mỗi giây. Có thể tăng. |

## 4. Yêu cầu tăng quota

**📘 Theo docs AWS**

Với các quota có thể tăng, bạn có thể yêu cầu tăng qua Service Quotas console.

**Để yêu cầu tăng quota, làm theo:**

1. Mở Service Quotas console tại [console.aws.amazon.com/servicequotas/](http://console.aws.amazon.com/servicequotas/).
2. Trong khung điều hướng, chọn **AWS services**.
3. Chọn **AWS Lambda**.
4. Chọn quota bạn muốn tăng.
5. Chọn **Request quota increase**.
6. Nhập giá trị quota mới và cung cấp lý do cần tăng.
7. Chọn **Request**.

## 5. Các bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
