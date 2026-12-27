# Packaging your layer content

> Nguồn: **AWS Lambda Developer Guide — Packaging your layer content**
> <https://docs.aws.amazon.com/lambda/latest/dg/packaging-layers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** đường dẫn và ví dụ cấu trúc file cho Node.js, Python và Ruby. Giữ lại Java và phần dùng chung cho mọi runtime.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đường dẫn layer cho từng Lambda runtime](#1-đường-dẫn-layer-cho-từng-lambda-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda layer là một file .zip chứa code hoặc dữ liệu bổ sung. Layer thường chứa thư viện dependency, một runtime cho [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md), hoặc file cấu hình.

Mục này giải thích cách đóng gói nội dung layer đúng. Để biết thêm về khái niệm layer và lý do nên cân nhắc dùng chúng, xem [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

Trước khi publish một layer version, hãy gói toàn bộ nội dung layer vào một file .zip. Vì Lambda function chạy trên [Amazon Linux](https://docs.aws.amazon.com/linux/al2023/ug/what-is-amazon-linux.html), nội dung layer phải biên dịch và build được trong môi trường Linux.

Để đảm bảo nội dung layer hoạt động đúng trong môi trường Linux, chúng tôi khuyến nghị tạo nội dung layer bằng một công cụ như [Docker](https://docs.docker.com/get-docker).

**💡 Giải thích thêm**

File JAR thuần Java chạy được trên mọi hệ điều hành, nên không cần Docker để build. Chỉ cần để ý các thư viện có phần native (ví dụ một số thư viện nén, xử lý ảnh): bản native phải dành cho Linux và đúng kiến trúc của function (x86_64 hoặc arm64).

## 1. Đường dẫn layer cho từng Lambda runtime

**📘 Theo docs AWS**

Khi bạn thêm một layer vào function, Lambda nạp nội dung layer vào thư mục `/opt` của execution environment đó. Với mỗi Lambda runtime, biến `PATH` đã có sẵn đường dẫn tới các thư mục cụ thể trong `/opt`. Để đảm bảo Lambda nhận được nội dung layer, file .zip của layer phải đặt dependency trong một trong các đường dẫn thư mục sau:

- **Java**
  - `java/lib` (`CLASSPATH`)
- **Mọi runtime**
  - `bin` (`PATH`)
  - `lib` (`LD_LIBRARY_PATH`)

Các ví dụ sau cho thấy cách bạn có thể cấu trúc các thư mục trong file .zip của layer.

**Java – Ví dụ cấu trúc file cho file JAR Jackson**

```
layer_content.zip
└ java
    └ lib
        └ jackson-core-2.17.0.jar
        └ <other potential dependencies>
        └ ...
```

**Mọi runtime – Ví dụ cấu trúc file cho thư viện jq**

```
jq.zip
└ bin/jq
```

Để xem hướng dẫn riêng theo ngôn ngữ về đóng gói, tạo và thêm layer, xem các trang sau:

- **Node.js** – [Working with layers for Node.js Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-layers.html)
- **Python** – [Working with layers for Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-layers.html)
- **Ruby** – [Working with layers for Ruby Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/ruby-layers.html)
- **Java** – [Working with layers for Java Lambda Event Functions](03-04-05-04-java-layers.md)

Chúng tôi khuyến nghị **không** dùng layer để quản lý dependency cho Lambda Event Function viết bằng Go và Rust. Lý do là Lambda Event Function viết bằng các ngôn ngữ này được biên dịch thành một file thực thi duy nhất, là file bạn cung cấp cho Lambda khi deploy Event Function. File thực thi này chứa code Event Function đã biên dịch cùng mọi dependency của nó. Dùng layer không chỉ làm quá trình này phức tạp hơn, mà còn làm tăng thời gian cold start vì Event Function phải tự nạp thêm các assembly vào bộ nhớ trong giai đoạn khởi tạo.

Để dùng dependency bên ngoài với Lambda Event Function Go và Rust, hãy đưa chúng trực tiếp vào deployment package.

**💡 Giải thích thêm**

Hai lỗi hay gặp với Java, đều dẫn tới `ClassNotFoundException` hoặc `NoClassDefFoundError`:

- **Nén sai cấp thư mục.** Trong file .zip phải là `java/lib/x.jar`, không phải `lib/x.jar` hay `layer/java/lib/x.jar`. Kiểm tra bằng `unzip -l layer.zip`.
- **Đặt cả project vào layer dưới dạng `.class`.** Thư mục `java/lib` nhận file JAR.

Khi dependency đã nằm trong layer, khai báo nó với scope `provided` trong `pom.xml` của function để không bị đóng gói thêm lần nữa:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.17.0</version>
    <scope>provided</scope>
</dependency>
```
