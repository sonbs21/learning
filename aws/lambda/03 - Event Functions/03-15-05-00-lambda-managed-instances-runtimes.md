# Lambda Managed Instances runtimes

> Nguồn: **AWS Lambda Developer Guide — Lambda Managed Instances runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-runtimes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các ngôn ngữ được hỗ trợ](#1-các-ngôn-ngữ-được-hỗ-trợ)
2. [Cân nhắc riêng theo ngôn ngữ](#2-cân-nhắc-riêng-theo-ngôn-ngữ)
3. [Bước tiếp theo](#3-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Event Function trên Lambda Managed Instances hỗ trợ cả deployment package dạng file `.zip` và container image, dùng định dạng Open Container Initiative (OCI). Để giảm thời gian khởi động cho các container image lớn, xem [Lazy-load container images with Seekable OCI (SOCI)](03-15-02-07-lambda-managed-instances-seekable-oci.md).

Lambda xử lý request khác đi khi dùng Lambda Managed Instances. Thay vì xử lý request tuần tự trong mỗi execution environment, Lambda Managed Instances xử lý nhiều request đồng thời trong mỗi execution environment. Thay đổi này trong mô hình thực thi có nghĩa là các Lambda Event Function dùng Lambda Managed Instances cần cân nhắc thread safety, quản lý trạng thái và cô lập context. Các vấn đề này không phát sinh trong mô hình single-concurrency của Lambda (default). Ngoài ra, cách hiện thực multi-concurrency khác nhau giữa các runtime.

## 1. Các ngôn ngữ được hỗ trợ

**📘 Theo docs AWS**

Lambda Managed Instances có thể dùng với các ngôn ngữ lập trình và runtime sau:

- **Java:** Java 21 trở lên.
- **Python:** Python 3.13 trở lên.
- **Node.js:** Node.js 22 trở lên.
- **.NET:** .NET 8 trở lên.
- **Rust:** Được hỗ trợ bằng OS-only runtime `provided.al2023` trở lên.
- **Customer-managed runtime:** Được hỗ trợ khi runtime khai báo hỗ trợ Lambda Managed Instances. Bạn có thể dùng customer-managed runtime để chạy các ngôn ngữ khác, hoặc bản build riêng của bạn cho các ngôn ngữ được hỗ trợ, trên Lambda Managed Instances. Để biết thêm thông tin, xem [Lambda Managed Instances](03-06-01-00-cmr-building-images.md).

## 2. Cân nhắc riêng theo ngôn ngữ

**📘 Theo docs AWS**

Mỗi ngôn ngữ lập trình hiện thực multi-concurrency theo cách khác nhau. Bạn cần hiểu multi-concurrency được hiện thực thế nào trong ngôn ngữ bạn chọn để áp dụng các best practice về concurrency phù hợp.

**Java**

Dùng một tiến trình duy nhất với các OS thread để xử lý đồng thời. Nhiều thread thực thi method handler cùng lúc, đòi hỏi xử lý trạng thái và tài nguyên dùng chung theo cách thread-safe.

**Python**

Dùng nhiều tiến trình Python, trong đó mỗi request đồng thời chạy trong một tiến trình riêng. Cách này bảo vệ khỏi hầu hết các vấn đề về concurrency, dù vẫn cần cẩn thận với các tài nguyên dùng chung như thư mục `/tmp`.

**Node.js**

Dùng [worker thread](https://nodejs.org/api/worker_threads.html) với thực thi bất đồng bộ. Các request đồng thời được phân phối cho các worker thread, và mỗi worker thread cũng có thể xử lý nhiều request đồng thời theo cách bất đồng bộ, đòi hỏi xử lý an toàn trạng thái và tài nguyên dùng chung.

**.NET**

Dùng .NET Task với xử lý bất đồng bộ nhiều request đồng thời. Đòi hỏi xử lý an toàn trạng thái và tài nguyên dùng chung.

**Rust**

Dùng một tiến trình duy nhất với các async task chạy trên [Tokio](https://tokio.rs/). Handler phải là `Clone` + `Send`.

**Customer-managed runtime**

Nhà phát hành runtime hiện thực multi-concurrency. Để biết mô hình concurrency và cách xử lý trạng thái an toàn, xem tài liệu của nhà phát hành runtime. Để biết các yêu cầu mà một runtime phải đáp ứng, xem [Supporting Lambda Managed Instances in your runtime](03-06-01-03-00-runtimes-custom.md).

**💡 Giải thích thêm**

Trong một execution environment, các request đồng thời dùng chung những gì:

| Ngôn ngữ | Bộ nhớ (biến static, field của handler) | Thư mục `/tmp` |
| --- | --- | --- |
| Java | **Dùng chung** (cùng tiến trình) | Dùng chung |
| Python | Riêng (mỗi request một tiến trình) | Dùng chung |

Vì vậy, code Java cần được rà soát kỹ hơn Python khi chuyển sang Managed Instances.

## 3. Bước tiếp theo

**📘 Theo docs AWS**

Để biết thông tin chi tiết về từng runtime, xem các chủ đề sau:

- [Java runtime for Lambda Managed Instances](03-15-05-01-lambda-managed-instances-java-runtime.md)
- [Node.js runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html)
- [Python runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- [.NET runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-dotnet-runtime.html)
- [Rust support for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-rust.html)
- [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md)

**💡 Giải thích thêm**

Bộ dịch này chỉ dịch trang Java; các trang ngôn ngữ khác dẫn tới bản gốc của AWS.
