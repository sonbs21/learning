# Configuring Amazon MSK event sources for Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring Amazon MSK event sources for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-msk-configure.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Dùng Amazon MSK cluster làm event source](#1-dùng-amazon-msk-cluster-làm-event-source)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để dùng một Amazon MSK cluster làm event source cho Lambda Event Function, bạn tạo một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) kết nối hai resource này. Trang này mô tả cách tạo event source mapping cho Amazon MSK.

Trang này giả định bạn đã cấu hình đúng MSK cluster và [Amazon Virtual Private Cloud (VPC)](https://docs.aws.amazon.com/vpc/latest/userguide/what-is-amazon-vpc.html) chứa nó. Nếu bạn cần thiết lập cluster hoặc VPC, xem [Configuring your Amazon MSK cluster and Amazon VPC network for Lambda](03-11-01-01-01-with-msk-cluster-network.md). Để cấu hình hành vi retry cho việc xử lý lỗi, xem [Configuring error handling controls for Kafka event sources](03-11-01-10-kafka-retry-configurations.md).

**Các trang con**

- [Configuring Amazon MSK cluster authentication methods in Lambda](03-11-01-01-03-01-msk-cluster-auth.md)
- [Creating a Lambda event source mapping for an Amazon MSK event source](03-11-01-01-03-02-msk-esm-create.md)
- [Creating cross-account event source mappings in Lambda](03-11-01-01-03-03-msk-cross-account.md)
- [All Amazon MSK event source configuration parameters in Lambda](03-11-01-01-03-04-msk-esm-parameters.md)

## 1. Dùng Amazon MSK cluster làm event source

**📘 Theo docs AWS**

Khi bạn thêm Apache Kafka hoặc Amazon MSK cluster làm trigger cho Lambda Event Function, cluster đó được dùng làm [event source](03-08-03-00-invocation-eventsourcemapping.md).

Lambda đọc dữ liệu event từ các Kafka topic mà bạn chỉ định ở `Topics` trong request [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html), dựa trên [starting position](03-11-01-04-kafka-starting-positions.md) mà bạn chỉ định. Sau khi xử lý thành công, Kafka topic của bạn được commit vào Kafka cluster.

Lambda đọc message tuần tự cho từng partition của Kafka topic. Một Lambda payload có thể chứa message từ nhiều partition. Khi còn record, Lambda tiếp tục xử lý record theo batch, dựa trên giá trị BatchSize bạn chỉ định trong request [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html), cho tới khi function bắt kịp topic.

Sau khi Lambda xử lý mỗi batch, nó commit offset của các message trong batch đó. Nếu function trả về lỗi cho bất kỳ message nào trong batch, Lambda retry cả batch message cho tới khi xử lý thành công hoặc các message hết hạn. Bạn có thể gửi các record thất bại sau mọi lần retry tới một on-failure destination để xử lý sau.

> **Lưu ý**
>
> Dù Lambda Event Function thường có giới hạn timeout tối đa 30 phút, các on-demand Kafka event source mapping được tạo trước khi có timeout 30 phút chỉ hỗ trợ function timeout tối đa 14 phút. Kafka event source mapping ở [provisioned mode](03-11-01-03-kafka-scaling-modes.md), và các on-demand Kafka event source mapping được tạo sau thời điểm đó, hỗ trợ function timeout tối đa 30 phút. Để dùng timeout dài hơn với một on-demand event source mapping đã có, hãy bật provisioned mode. Với function dùng Lambda Managed Instances, Kafka event source mapping hỗ trợ function timeout tối đa 90 phút.

**💡 Giải thích thêm**

| Điểm cần nhớ | Ý nghĩa |
| --- | --- |
| Tuần tự trong từng partition | Thứ tự chỉ được giữ trong một partition |
| Một payload có thể gồm nhiều partition | Code phải duyệt hết các key trong `records` |
| Một message lỗi thì retry cả batch | Message đã xử lý xong trong batch đó có thể bị xử lý lại |
