# Handling Lambda errors with an API Gateway API

> Nguồn: **AWS Lambda Developer Guide — Handling Lambda errors with an API Gateway API**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-apigateway-errors.html>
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

API Gateway coi mọi lỗi invocation và lỗi của Event Function là internal error. Nếu Lambda API từ chối invocation request, API Gateway trả về error code 500. Nếu Event Function chạy nhưng trả về lỗi, hoặc trả về response sai định dạng, API Gateway trả về 502. Trong cả hai trường hợp, body của response từ API Gateway là `{"message": "Internal server error"}`.

> **Lưu ý**
>
> API Gateway không retry bất kỳ Lambda invocation nào. Nếu Lambda trả về lỗi, API Gateway trả về một error response cho client.

Ví dụ sau cho thấy một X-Ray trace map của một request dẫn tới function error và lỗi 502 từ API Gateway. Client nhận được thông báo lỗi chung chung.

![Trace map của một function error với API Gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/tracemap-apig-502.png)

Để tùy biến error response, bạn phải bắt lỗi trong code và định dạng response theo đúng định dạng yêu cầu.

**Ví dụ [index.mjs](https://github.com/awsdocs/aws-lambda-developer-guide/tree/main/sample-apps/nodejs-apig/function/index.mjs) – Định dạng lỗi**

```javascript
var formatError = function(error){
  var response = {
    "statusCode": error.statusCode,
    "headers": {
      "Content-Type": "text/plain",
      "x-amzn-ErrorType": error.code
    },
    "isBase64Encoded": false,
    "body": error.code + ": " + error.message
  }
  return response
}
```

API Gateway chuyển response này thành một HTTP error với status code và body tùy chỉnh. Trong trace map, node của function có màu xanh lá vì nó đã xử lý lỗi.

![Trace map của một lỗi đã được định dạng với API Gateway.](https://docs.aws.amazon.com/lambda/latest/dg/images/tracemap-apig-404.png)

**💡 Giải thích thêm**

| Chuyện gì xảy ra | Client nhận |
| --- | --- |
| Lambda API từ chối invocation request, function chưa chạy | 500, `Internal server error` |
| Function chạy nhưng trả về lỗi | 502, `Internal server error` |
| Function chạy xong nhưng response sai định dạng | 502, `Internal server error` |
| Function bắt lỗi và trả response đúng định dạng | Status code và body do bạn đặt |

Với hàng cuối, function kết thúc bình thường và trả về một response có `statusCode` là mã lỗi, chứ không để exception thoát ra ngoài.
