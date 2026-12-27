# Lambda Telemetry API reference

> Nguồn: **AWS Lambda Developer Guide — Lambda Telemetry API reference**
> <https://docs.aws.amazon.com/lambda/latest/dg/telemetry-api-reference.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Subscribe](#1-subscribe)
   - [1.1. Ví dụ request Subscribe API](#11-ví-dụ-request-subscribe-api)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng endpoint của Lambda Telemetry API để cho extension subscribe các luồng telemetry. Bạn có thể lấy endpoint của Telemetry API từ biến môi trường `AWS_LAMBDA_RUNTIME_API`. Để gửi một API request, nối thêm phiên bản API (`2022-07-01/`) và `telemetry/`. Ví dụ:

```
http://${AWS_LAMBDA_RUNTIME_API}/2022-07-01/telemetry/
```

Để xem định nghĩa OpenAPI Specification (OAS) của các subscription response phiên bản `2025-01-29`, xem:

- **HTTP** – [telemetry-api-http-schema.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/events_http_schema_v2025_01_29.zip)
- **TCP** – [telemetry-api-tcp-schema.zip](https://docs.aws.amazon.com/lambda/latest/dg/samples/events_tcp_schema_v2025_01_29.zip)

## 1. Subscribe

**📘 Theo docs AWS**

Để subscribe một luồng telemetry, Lambda extension có thể gửi một request Subscribe API.

- **Path** – `/telemetry`
- **Method** – `PUT`
- **Header**
  - `Content-Type`: `application/json`
- **Tham số request body**
  - **schemaVersion**
    - Bắt buộc: Có
    - Kiểu: String
    - Giá trị hợp lệ: `"2025-01-29"`, `"2022-12-13"` hoặc `"2022-07-01"`
    - **Lưu ý:** Lambda Managed Instances yêu cầu `"2025-01-29"`. Phiên bản này tương thích ngược với function Lambda (default).
  - **destination** – Các cài đặt cấu hình định nghĩa đích của telemetry event và protocol để gửi sự kiện.
    - Bắt buộc: Có
    - Kiểu: Object

```
{
    "protocol": "HTTP",
    "URI": "http://sandbox.localdomain:8080"
}
```

    - **protocol** – Protocol mà Lambda dùng để gửi dữ liệu telemetry.
      - Bắt buộc: Có
      - Kiểu: String
      - Giá trị hợp lệ: `"HTTP"`\|`"TCP"`
    - **URI** – URI để gửi dữ liệu telemetry tới.
      - Bắt buộc: Có
      - Kiểu: String
    - Để biết thêm thông tin, xem [Specifying a destination protocol](03-17-04-00-telemetry-api.md).
  - **types** – Các loại telemetry mà bạn muốn extension subscribe.
    - Bắt buộc: Có
    - Kiểu: Mảng string
    - Giá trị hợp lệ: `"platform"`\|`"function"`\|`"extension"`
  - **buffering** – Các cài đặt cấu hình cho việc buffer sự kiện.
    - Bắt buộc: Không
    - Kiểu: Object

```
{
   "buffering": {
        "maxItems": 1000,
        "maxBytes": 256*1024,
        "timeoutMs": 100
   }
}
```

    - **maxItems** – Số sự kiện tối đa được buffer trong bộ nhớ.
      - Bắt buộc: Không
      - Kiểu: Integer
      - Mặc định: 1.000
      - Tối thiểu: 1.000
      - Tối đa: 10.000
    - **maxBytes** – Dung lượng telemetry tối đa (tính bằng byte) được buffer trong bộ nhớ.
      - Bắt buộc: Không
      - Kiểu: Integer
      - Mặc định: 262.144
      - Tối thiểu: 262.144
      - Tối đa: 1.048.576
    - **timeoutMs** – Thời gian tối đa (tính bằng mili giây) để buffer một batch.
      - Bắt buộc: Không
      - Kiểu: Integer
      - Mặc định: 1.000
      - Tối thiểu: 25
      - Tối đa: 30.000
    - Để biết thêm thông tin, xem [Configuring memory usage and buffering](03-17-04-00-telemetry-api.md).

**💡 Giải thích thêm**

- Docs AWS không thống nhất về giá trị mặc định của `maxItems`: trang này ghi 1.000, trang Telemetry API ghi 10.000. Hãy ghi rõ giá trị trong request để khỏi phụ thuộc vào mặc định.
- Trang này không liệt kê header `Lambda-Extension-Identifier`, nhưng trang Telemetry API nói bạn phải có extension ID trước khi subscribe. Hãy gửi kèm header này.

### 1.1. Ví dụ request Subscribe API

**📘 Theo docs AWS**

```
PUT http://${AWS_LAMBDA_RUNTIME_API}/2022-07-01/telemetry HTTP/1.1
{
   "schemaVersion": "2025-01-29",
   "types": [
        "platform",
        "function",
        "extension"
   ],
   "buffering": {
        "maxItems": 1000,
        "maxBytes": 256*1024,
        "timeoutMs": 100
   },
   "destination": {
        "protocol": "HTTP",
        "URI": "http://sandbox.localdomain:8080"
   }
}
```

Nếu request Subscribe thành công, extension nhận một response thành công HTTP 200:

```
HTTP/1.1 200 OK
"OK"
```

Nếu request Subscribe thất bại, extension nhận một response lỗi. Ví dụ:

```
HTTP/1.1 400 OK
{
    "errorType": "ValidationError",
    "errorMessage": "URI port is not provided; types should not be empty"
}
```

Đây là một số response code khác mà extension có thể nhận:

- 200 – Request hoàn tất thành công
- 202 – Request được chấp nhận. Response cho request subscribe trong môi trường test local
- 400 – Bad request
- 500 – Lỗi service
