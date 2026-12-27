# Writing response streaming-enabled Lambda functions

> Nguồn: **AWS Lambda Developer Guide — Writing response streaming-enabled Lambda functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/config-rs-write-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** toàn bộ trang này dành cho Node.js. `awslambda.streamifyResponse()` do Node.js runtime của Lambda cung cấp.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình handler function để stream response](#1-cấu-hình-handler-function-để-stream-response)
2. [Kết thúc stream](#2-kết-thúc-stream)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Viết handler cho function dùng response streaming khác với các kiểu handler thông thường. Khi viết function streaming, đảm bảo làm các việc sau:

- Bọc function bằng decorator `awslambda.streamifyResponse()`. Đối tượng global `awslambda` do môi trường Node.js runtime của Lambda cung cấp.
- Kết thúc stream đúng cách để đảm bảo mọi việc xử lý dữ liệu đã hoàn thành.

## 1. Cấu hình handler function để stream response

**📘 Theo docs AWS**

Để báo cho runtime biết Lambda cần stream response của function, bạn phải bọc function bằng decorator `streamifyResponse()`. Việc này bảo runtime dùng đúng nhánh logic cho streaming response và cho phép function stream response.

Decorator `streamifyResponse()` nhận một function, function đó nhận các tham số sau:

- `event` – Cung cấp thông tin về invocation event của function URL, như HTTP method, query parameter và request body.
- `responseStream` – Cung cấp một writable stream.
- `context` – Cung cấp các method và property chứa thông tin về invocation, function và execution environment.

Đối tượng `responseStream` là một [Node.js `writableStream`](https://nodesource.com/blog/understanding-streams-in-nodejs/). Như với mọi stream loại này, bạn nên dùng method `pipeline()`.

> **Lưu ý**
>
> Đối tượng global `awslambda` được Node.js runtime của Lambda tự động cung cấp và không cần import.

**Ví dụ: Handler hỗ trợ response streaming**

```
import { pipeline } from 'node:stream/promises';
import { Readable } from 'node:stream';

export const echo = awslambda.streamifyResponse(async (event, responseStream, _context) => {
  // As an example, convert event to a readable stream.
  const requestStream = Readable.from(Buffer.from(JSON.stringify(event)));

  await pipeline(requestStream, responseStream);
});
```

Dù `responseStream` có method `write()` để ghi vào stream, chúng tôi khuyến nghị dùng [`pipeline()`](https://nodejs.org/api/stream.html#streampipelinesource-transforms-destination-callback) bất cứ khi nào có thể. Dùng `pipeline()` đảm bảo writable stream không bị quá tải bởi một readable stream nhanh hơn.

## 2. Kết thúc stream

**📘 Theo docs AWS**

Đảm bảo bạn kết thúc stream đúng cách trước khi handler trả về. Method `pipeline()` tự động xử lý việc này.

Với các trường hợp khác, gọi method `responseStream.end()` để kết thúc stream đúng cách. Method này báo hiệu không còn dữ liệu nào được ghi vào stream. Method này không cần thiết nếu bạn ghi vào stream bằng `pipeline()` hoặc `pipe()`.

Từ Node.js 24, Lambda không còn chờ các promise chưa resolve hoàn thành sau khi handler trả về hoặc response stream kết thúc. Nếu function phụ thuộc vào các thao tác bất đồng bộ bổ sung, như timer hoặc fetch, bạn nên `await` chúng trong handler.

**Ví dụ: Kết thúc stream với pipeline()**

```
import { pipeline } from 'node:stream/promises';

export const handler = awslambda.streamifyResponse(async (event, responseStream, _context) => {
  await pipeline(requestStream, responseStream);
});
```

**Ví dụ: Kết thúc stream không dùng pipeline()**

```
export const handler = awslambda.streamifyResponse(async (event, responseStream, _context) => {
  responseStream.write("Hello ");
  responseStream.write("world ");
  responseStream.write("from ");
  responseStream.write("Lambda!");
  responseStream.end();
});
```

**💡 Giải thích thêm**

| Cách ghi vào stream | Phải gọi `responseStream.end()` |
| --- | --- |
| `pipeline()` hoặc `pipe()` | Không |
| `responseStream.write()` | Có |
