# Creating a Lambda event source mapping for a self-managed Apache Kafka event source

> Nguồn: **AWS Lambda Developer Guide — Creating a Lambda event source mapping for a self-managed Apache Kafka event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-esm-create.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
2. [Thêm self-managed Kafka cluster (console)](#2-thêm-self-managed-kafka-cluster-console)
3. [Thêm self-managed Kafka cluster (AWS CLI)](#3-thêm-self-managed-kafka-cluster-aws-cli)
   - [3.1. Dùng SASL/SCRAM](#31-dùng-saslscram)
   - [3.2. Dùng VPC](#32-dùng-vpc)
   - [3.3. Xem trạng thái bằng AWS CLI](#33-xem-trạng-thái-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để tạo event source mapping, bạn có thể dùng Lambda console, [AWS Command Line Interface (CLI)](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) hoặc một [AWS SDK](https://aws.amazon.com/getting-started/tools-sdks/).

Các bước console sau thêm một self-managed Apache Kafka cluster làm trigger cho Lambda Event Function. Bên dưới, thao tác này tạo một resource event source mapping.

## 1. Điều kiện cần

**📘 Theo docs AWS**

- Một self-managed Apache Kafka cluster. Lambda hỗ trợ Apache Kafka phiên bản 0.10.1.0 trở lên.
- Một [execution role](03-23-01-00-lambda-intro-execution-role.md) có permission truy cập các AWS resource mà self-managed Kafka cluster dùng.

## 2. Thêm self-managed Kafka cluster (console)

**📘 Theo docs AWS**

Làm theo các bước sau để thêm self-managed Apache Kafka cluster và một Kafka topic làm trigger cho Lambda Event Function.

**Để thêm Apache Kafka trigger vào Lambda Event Function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Lambda Event Function của bạn.
3. Trong **Function overview**, chọn **Add trigger**.
4. Trong **Trigger configuration**, làm như sau:
   1. Chọn loại trigger **Apache Kafka**.
   2. Với **Bootstrap servers**, nhập địa chỉ cặp host và port của một Kafka broker trong cluster, rồi chọn **Add**. Lặp lại cho từng Kafka broker trong cluster.
   3. Với **Topic name**, nhập tên Kafka topic dùng để lưu record trong cluster.
   4. Nếu bạn cấu hình provisioned mode, nhập giá trị cho **Minimum event pollers**, giá trị cho **Maximum event pollers**, và một giá trị tùy chọn cho PollerGroupName để chỉ định việc gom nhóm nhiều ESM trong cùng VPC của event source.
   5. (Tùy chọn) Với **Batch size**, nhập số record tối đa nhận trong một batch.
   6. Với **Batch window**, nhập số giây tối đa mà Lambda dành để gom record trước khi gọi function.
   7. (Tùy chọn) Với **Consumer group ID**, nhập ID của một Kafka consumer group cần tham gia.
   8. (Tùy chọn) Với **Starting position**, chọn **Latest** để bắt đầu đọc stream từ record mới nhất, **Trim horizon** để bắt đầu từ record sớm nhất còn lại, hoặc **At timestamp** để chỉ định một timestamp bắt đầu đọc.
   9. (Tùy chọn) Với **VPC**, chọn Amazon VPC cho Kafka cluster. Sau đó, chọn **VPC subnets** và **VPC security groups**.

      Cài đặt này là bắt buộc nếu chỉ người dùng trong VPC mới truy cập được broker.
   10. (Tùy chọn) Với **Authentication**, chọn **Add**, rồi làm như sau:
       1. Chọn giao thức truy cập hoặc xác thực của các Kafka broker trong cluster.
          - Nếu Kafka broker dùng SASL/PLAIN authentication, chọn **BASIC\_AUTH**.
          - Nếu broker dùng SASL/SCRAM authentication, chọn một trong các giao thức **SASL\_SCRAM**.
          - Nếu bạn cấu hình mTLS authentication, chọn giao thức **CLIENT\_CERTIFICATE\_TLS\_AUTH**.
          - Nếu broker dùng OAuth 2.0, chọn **OAUTHBEARER\_AUTH**.
          - Nếu broker dùng IAM access control, chọn **IAM\_AUTH**.
          - Nếu broker chấp nhận AWS web identity token qua OAuth 2.0, chọn **IAM\_OAUTHBEARER\_AUTH**.
       2. Với SASL/SCRAM, mTLS hoặc OAuth 2.0 authentication, chọn Secrets Manager secret key chứa credential cho Kafka cluster. IAM authentication và IAM với SASL/OAUTHBEARER authentication không dùng secret.
   11. (Tùy chọn) Với **Encryption**, chọn Secrets Manager secret chứa root CA certificate mà Kafka broker dùng cho mã hóa TLS, nếu Kafka broker dùng certificate do private CA ký.

       Cài đặt này áp dụng cho mã hóa TLS của SASL/SCRAM hoặc SASL/PLAIN, và cho mTLS authentication.
   12. Để tạo trigger ở trạng thái tắt nhằm kiểm thử (khuyến nghị), bỏ chọn **Enable trigger**. Hoặc để bật trigger ngay, chọn **Enable trigger**.
5. Để tạo trigger, chọn **Add**.

## 3. Thêm self-managed Kafka cluster (AWS CLI)

**📘 Theo docs AWS**

Dùng các lệnh AWS CLI ví dụ sau để tạo và xem một self-managed Apache Kafka trigger cho Lambda Event Function.

### 3.1. Dùng SASL/SCRAM

**📘 Theo docs AWS**

Nếu người dùng Kafka truy cập Kafka broker qua internet, hãy chỉ định Secrets Manager secret bạn đã tạo cho SASL/SCRAM authentication. Ví dụ sau dùng lệnh AWS CLI [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) để ánh xạ một Lambda Event Function tên `my-kafka-function` với một Kafka topic tên `AWSKafkaTopic`.

```
aws lambda create-event-source-mapping \
  --topics AWSKafkaTopic \
  --source-access-configuration Type=SASL_SCRAM_512_AUTH,URI=arn:aws:secretsmanager:us-east-1:111122223333:secret:MyBrokerSecretName \
  --function-name arn:aws:lambda:us-east-1:111122223333:function:my-kafka-function \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["abc3.xyz.com:9092", "abc2.xyz.com:9092"]}}'
```

### 3.2. Dùng VPC

**📘 Theo docs AWS**

Nếu chỉ người dùng Kafka trong VPC truy cập Kafka broker, bạn phải chỉ định VPC, subnet và VPC security group. Ví dụ sau dùng lệnh AWS CLI [create-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) để ánh xạ một Lambda Event Function tên `my-kafka-function` với một Kafka topic tên `AWSKafkaTopic`.

```
aws lambda create-event-source-mapping \
  --topics AWSKafkaTopic \
  --source-access-configuration '[{"Type": "VPC_SUBNET", "URI": "subnet:subnet-0011001100"}, {"Type": "VPC_SUBNET", "URI": "subnet:subnet-0022002200"}, {"Type": "VPC_SECURITY_GROUP", "URI": "security_group:sg-0123456789"}]' \
  --function-name arn:aws:lambda:us-east-1:111122223333:function:my-kafka-function \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["abc3.xyz.com:9092", "abc2.xyz.com:9092"]}}'
```

### 3.3. Xem trạng thái bằng AWS CLI

**📘 Theo docs AWS**

Ví dụ sau dùng lệnh AWS CLI [get-event-source-mapping](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/get-event-source-mapping.html) để mô tả trạng thái của event source mapping bạn đã tạo.

```
aws lambda get-event-source-mapping
              --uuid dh38738e-992b-343a-1077-3478934hjkfd7
```

**💡 Giải thích thêm**

Các lệnh mẫu của trang này cần sửa trước khi chạy:

| Lệnh | Vấn đề | Cách sửa |
| --- | --- | --- |
| 3.3 | Dòng đầu thiếu `\` nên `--uuid` bị tách thành lệnh khác | Thêm ` \` sau `get-event-source-mapping` |
| 3.1 và 3.2 | Không có `--starting-position` | Bảng tham số của self-managed Kafka ghi `StartingPosition` là bắt buộc ở Stream mode, nên cần thêm tham số này |
