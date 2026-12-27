# Select a database service for your Lambda-based applications

> Nguồn: **AWS Lambda Developer Guide — Select a database service for your Lambda-based applications**
> <https://docs.aws.amazon.com/lambda/latest/dg/ddb-rds-database-decision.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Có những lựa chọn nào khi chọn database service cho Lambda?](#1-có-những-lựa-chọn-nào-khi-chọn-database-service-cho-lambda)
2. [Khuyến nghị nếu bạn đã biết rõ yêu cầu](#2-khuyến-nghị-nếu-bạn-đã-biết-rõ-yêu-cầu)
3. [Cần cân nhắc gì khi chọn database service](#3-cần-cân-nhắc-gì-khi-chọn-database-service)
   - [3.1. Quản lý kết nối và cold start](#31-quản-lý-kết-nối-và-cold-start)
   - [3.2. Kiểu truy cập dữ liệu](#32-kiểu-truy-cập-dữ-liệu)
   - [3.3. Độ phức tạp của query](#33-độ-phức-tạp-của-query)
   - [3.4. Yêu cầu về tính nhất quán dữ liệu](#34-yêu-cầu-về-tính-nhất-quán-dữ-liệu)
   - [3.5. Đặc điểm scaling](#35-đặc-điểm-scaling)
   - [3.6. Mô hình chi phí](#36-mô-hình-chi-phí)
4. [Bắt đầu với database service đã chọn](#4-bắt-đầu-với-database-service-đã-chọn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nhiều ứng dụng serverless cần lưu và lấy dữ liệu. AWS có nhiều lựa chọn database hoạt động được với Lambda Event Function. Hai lựa chọn phổ biến nhất là Amazon DynamoDB, một NoSQL database service, và Amazon RDS, một giải pháp relational database truyền thống. Các phần sau giải thích những khác biệt chính giữa hai service này khi dùng với Lambda, và giúp bạn chọn đúng database service cho ứng dụng serverless.

Để tìm hiểu thêm về các database service khác của AWS, và hiểu chung hơn về use case cùng đánh đổi của chúng, xem [Choosing an AWS database service](https://docs.aws.amazon.com/decision-guides/latest/databases-on-aws-how-to-choose/databases-on-aws-how-to-choose.html). Mọi AWS database service đều tương thích với Lambda, nhưng không phải tất cả đều hợp với use case cụ thể của bạn.

## 1. Có những lựa chọn nào khi chọn database service cho Lambda?

**📘 Theo docs AWS**

AWS có nhiều database service. Với ứng dụng serverless, hai lựa chọn phổ biến nhất là DynamoDB và Amazon RDS.

- **DynamoDB** là một NoSQL database service được quản lý hoàn toàn, tối ưu cho ứng dụng serverless. Nó scale liền mạch và cho hiệu năng ổn định dưới 10 mili giây ở mọi quy mô.
- **Amazon RDS** là một relational database service được quản lý, hỗ trợ nhiều database engine gồm MySQL và PostgreSQL. Nó cung cấp các khả năng SQL quen thuộc trên hạ tầng được quản lý.

## 2. Khuyến nghị nếu bạn đã biết rõ yêu cầu

**📘 Theo docs AWS**

Nếu bạn đã rõ yêu cầu của mình, đây là các khuyến nghị cơ bản của chúng tôi:

Chúng tôi khuyến nghị [DynamoDB](03-11-06-00-with-ddb.md) cho các ứng dụng serverless cần hiệu năng độ trễ thấp ổn định, tự động scale, và không cần join hay transaction phức tạp. Nó đặc biệt hợp với các ứng dụng dựa trên Lambda nhờ bản chất serverless.

[Amazon RDS](03-11-14-00-services-rds.md) là lựa chọn tốt hơn khi bạn cần các SQL query phức tạp, join, hoặc có sẵn các ứng dụng dùng relational database. Tuy nhiên, lưu ý rằng kết nối Lambda Event Function tới Amazon RDS cần cấu hình thêm và có thể ảnh hưởng tới thời gian cold start.

## 3. Cần cân nhắc gì khi chọn database service

**📘 Theo docs AWS**

Khi chọn giữa DynamoDB và Amazon RDS cho ứng dụng Lambda, cân nhắc các yếu tố sau:

- Quản lý kết nối và cold start
- Kiểu truy cập dữ liệu
- Độ phức tạp của query
- Yêu cầu về tính nhất quán dữ liệu
- Đặc điểm scaling
- Mô hình chi phí

Khi hiểu các yếu tố này, bạn có thể chọn phương án đáp ứng tốt nhất nhu cầu của use case cụ thể.

### 3.1. Quản lý kết nối và cold start

**📘 Theo docs AWS**

- DynamoDB dùng HTTP API cho mọi thao tác. Lambda Event Function có thể gửi request ngay mà không phải duy trì kết nối, nên hiệu năng cold start tốt hơn. Mỗi request được authenticate bằng AWS credential mà không tốn chi phí kết nối.
- Amazon RDS cần quản lý connection pool vì nó dùng kết nối database truyền thống. Điều này có thể ảnh hưởng tới cold start vì các Lambda instance mới cần thiết lập kết nối. Bạn sẽ cần triển khai các chiến lược connection pooling và có thể dùng [Amazon RDS Proxy](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-proxy.html) để quản lý kết nối hiệu quả. Lưu ý rằng dùng Amazon RDS Proxy phát sinh thêm chi phí.

### 3.2. Kiểu truy cập dữ liệu

**📘 Theo docs AWS**

- DynamoDB hoạt động tốt nhất với các access pattern đã biết trước và thiết kế single-table. Nó lý tưởng cho các ứng dụng Lambda cần truy cập dữ liệu độ trễ thấp ổn định dựa trên primary key hoặc secondary index.
- Amazon RDS linh hoạt cho các query phức tạp và access pattern hay thay đổi. Nó hợp hơn khi Lambda Event Function cần thực hiện các query riêng biệt, tùy chỉnh hoặc các join phức tạp giữa nhiều table.

### 3.3. Độ phức tạp của query

**📘 Theo docs AWS**

- DynamoDB rất tốt với các thao tác đơn giản dựa trên key và các access pattern định sẵn. Query phức tạp phải được thiết kế xoay quanh cấu trúc index, và join phải được xử lý trong code ứng dụng.
- Amazon RDS hỗ trợ SQL query phức tạp với join, subquery và aggregation. Điều này có thể làm Lambda Event Function code đơn giản hơn khi cần các thao tác dữ liệu phức tạp.

### 3.4. Yêu cầu về tính nhất quán dữ liệu

**📘 Theo docs AWS**

- DynamoDB có cả tùy chọn eventual consistency và strong consistency, trong đó strong consistency có cho các lần đọc một item. Transaction được hỗ trợ nhưng có một số giới hạn.
- Amazon RDS tuân thủ đầy đủ atomicity, consistency, isolation và durability (ACID), và hỗ trợ transaction phức tạp. Nếu Lambda Event Function cần transaction phức tạp hoặc strong consistency trên nhiều record, Amazon RDS có thể hợp hơn.

### 3.5. Đặc điểm scaling

**📘 Theo docs AWS**

- DynamoDB tự động scale theo workload. Nó có thể xử lý các đợt tăng traffic đột ngột từ Lambda Event Function mà không cần cấp phát trước. Bạn có thể dùng on-demand capacity mode để chỉ trả tiền cho những gì dùng, rất khớp với mô hình scaling của Lambda.
- Amazon RDS có công suất cố định dựa trên kích thước instance bạn chọn. Nếu nhiều Lambda Event Function cùng cố kết nối, bạn có thể vượt connection quota. Bạn cần quản lý connection pool cẩn thận và có thể phải viết retry logic.

### 3.6. Mô hình chi phí

**📘 Theo docs AWS**

- Giá của DynamoDB khớp tốt với ứng dụng serverless. Với on-demand capacity, bạn chỉ trả tiền cho các lần đọc và ghi thực tế do Lambda Event Function thực hiện. Không tính phí thời gian rảnh.
- Amazon RDS tính phí cho instance đang chạy bất kể mức sử dụng. Điều này có thể kém hiệu quả chi phí hơn với các workload không đều, vốn hay gặp ở ứng dụng serverless. Tuy nhiên, nó có thể kinh tế hơn với các workload throughput cao và mức sử dụng ổn định.

**💡 Giải thích thêm**

Tóm tắt các yếu tố ở trên:

| Yếu tố | DynamoDB | Amazon RDS |
| --- | --- | --- |
| Kết nối | HTTP API, không cần giữ kết nối | Cần connection pool, có thể cần RDS Proxy |
| Truy cập dữ liệu | Access pattern biết trước, theo key hoặc index | Linh hoạt, thay đổi được |
| Query | Đơn giản, join làm trong code | SQL đầy đủ, có join và aggregation |
| Nhất quán | Eventual hoặc strong, transaction có giới hạn | ACID đầy đủ |
| Scaling | Tự động | Cố định theo kích thước instance |
| Chi phí | Theo lần đọc và ghi (on-demand) | Theo thời gian instance chạy |

## 4. Bắt đầu với database service đã chọn

**📘 Theo docs AWS**

Giờ bạn đã đọc về các tiêu chí chọn giữa DynamoDB và Amazon RDS cùng những khác biệt chính giữa chúng, bạn có thể chọn phương án khớp nhất với nhu cầu và dùng các tài liệu sau để bắt đầu.

**DynamoDB**

**Bắt đầu với DynamoDB bằng các tài liệu sau**

- Để xem giới thiệu về DynamoDB service, đọc [What is DynamoDB?](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Introduction.html) trong *Amazon DynamoDB Developer Guide*.
- Làm theo tutorial [Using Lambda with API Gateway](03-11-02-01-services-apigateway-tutorial.md) để xem ví dụ dùng Lambda Event Function thực hiện các thao tác CRUD trên một DynamoDB table khi có API request.
- Đọc [Programming with DynamoDB and the AWS SDKs](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Programming.html) trong *Amazon DynamoDB Developer Guide* để tìm hiểu thêm về cách truy cập DynamoDB từ bên trong Lambda Event Function bằng một trong các AWS SDK.

**Amazon RDS**

**Bắt đầu với Amazon RDS bằng các tài liệu sau**

- Để xem giới thiệu về Amazon RDS service, đọc [What is Amazon Relational Database Service (Amazon RDS)?](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html) trong *Amazon Relational Database Service User Guide*.
- Làm theo tutorial [Using a Lambda function to access an Amazon RDS database](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-lambda-tutorial.html) trong *Amazon Relational Database Service User Guide*.
- Tìm hiểu thêm về cách dùng Lambda với Amazon RDS bằng cách đọc [Using AWS Lambda with Amazon RDS](03-11-14-00-services-rds.md).
