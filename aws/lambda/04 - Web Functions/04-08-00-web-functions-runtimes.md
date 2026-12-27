# Lambda Web Function runtimes

> Nguồn: **AWS Lambda Developer Guide — Lambda Web Function runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/web-functions-runtimes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các runtime có sẵn](#1-các-runtime-có-sẵn)
2. [Tự động vá runtime](#2-tự-động-vá-runtime)
3. [Định tuyến request và TLS](#3-định-tuyến-request-và-tls)
4. [Các lưu ý theo ngôn ngữ](#4-các-lưu-ý-theo-ngôn-ngữ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Web Functions dùng các language runtime được quản lý. Chọn runtime khớp với code ứng dụng khi bạn tạo một revision. Runtime identifier là bất biến với revision đó.

## 1. Các runtime có sẵn

**📘 Theo docs AWS**

> **Lưu ý**
>
> Runtime `python3.15` đang ở giai đoạn **public preview**. Các runtime preview không thuộc phạm vi của Lambda SLA hoặc Technical Support, và không nên dùng cho workload production.
>
> Mục đích của runtime preview là thu thập phản hồi từ khách hàng, đối tác và cộng đồng ngôn ngữ upstream trước khi General Availability, trong khi vẫn có thể có các thay đổi phá vỡ tương thích. Bạn có thể gửi phản hồi qua [issue riêng về hỗ trợ Python runtime cho Lambda Web Functions trên trang GitHub](https://github.com/aws/aws-lambda-roadmap/issues/102).

| Runtime identifier | Phiên bản ngôn ngữ | Trạng thái |
| --- | --- | --- |
| nodejs24.x | Node.js 24 | Được hỗ trợ |
| nodejs26.x | Node.js 26 | Được hỗ trợ |
| python3.15 | Python 3.15 | Preview |

Chỉ định runtime identifier trong phần `runtimeConfig` khi bạn tạo một revision. Ví dụ:

```json
"runtimeConfig": { "runtime": "python3.15" }
```

Mỗi Web Function runtime theo cùng chu kỳ deprecation với runtime Lambda Event Functions tương ứng. Để biết ngày deprecation và quy trình deprecation, xem [Runtime deprecation](../03%20-%20Event%20Functions/03-05-02-runtime-support-policy.md).

**💡 Giải thích thêm**

Bảng này không có Java. Muốn chạy ứng dụng web Java trên Lambda, bạn vẫn phải dùng Event Function.

## 2. Tự động vá runtime

**📘 Theo docs AWS**

Lambda tự động vá các Web Function runtime được quản lý bằng các bản cập nhật bảo mật và sửa lỗi. Việc vá áp dụng cho lớp runtime bên dưới và không thay đổi code ứng dụng. Identifier `runtime` của revision luôn trỏ tới phiên bản đã vá mới nhất của major runtime đó.

> **Lưu ý**
>
> Runtime management controls không được hỗ trợ cho Web Functions. Bạn không thể chọn một phiên bản vá cụ thể hoặc tắt việc vá tự động. Lambda luôn dùng phiên bản đã vá mới nhất của runtime bạn chỉ định.
>
> Web Functions cũng không dùng [Two-phase runtime version rollout](../03%20-%20Event%20Functions/03-05-01-00-runtimes-update.md) áp dụng cho Lambda Event Functions. Một phiên bản runtime đã vá mới tới Web Function trong một đợt rollout duy nhất, và một revision không bao giờ ở lại một phiên bản vá cũ hơn.

Để biết thêm về cách Lambda quản lý cập nhật runtime, xem [Understanding how Lambda manages runtime updates](../03%20-%20Event%20Functions/03-05-01-00-runtimes-update.md).

## 3. Định tuyến request và TLS

**📘 Theo docs AWS**

Web Function endpoint chỉ chấp nhận HTTPS traffic, trên port 443. HTTP thường không được phục vụ, nên bạn không cần chuyển hướng HTTP sang HTTPS hoặc cấu hình TLS trong ứng dụng.

Lambda kết thúc TLS ở endpoint và chuyển tiếp mỗi request tới HTTP server trong execution environment. Server trả response của ứng dụng về Lambda, và Lambda trả nó về client.

Lambda thêm header `lambda-web-request-id` vào mọi request và trả cùng giá trị đó dưới dạng response header, nên bạn có thể đối chiếu một request của client với log ứng dụng.

Mỗi request bị giới hạn bởi cài đặt `timeoutSeconds` của revision. Để biết trình tự khởi động và tắt, xem [Execution environment lifecycle](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-env-lifecycle.html). Để biết cách cấu hình `timeoutSeconds`, xem [Managing Web Function revisions](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-revisions.html).

**💡 Giải thích thêm**

"Kết thúc TLS" nghĩa là việc mã hóa và giải mã HTTPS dừng ở endpoint. Server của bạn chỉ cần nhận HTTP thường, không phải tự quản lý chứng chỉ.

## 4. Các lưu ý theo ngôn ngữ

**📘 Theo docs AWS**

Để xem hướng dẫn về ứng dụng và concurrency, xem chủ đề cho ngôn ngữ của bạn:

- [Building Lambda Web Functions with Node.js](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-nodejs.html)
- [Building Lambda Web Functions with Python](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-python.html)
