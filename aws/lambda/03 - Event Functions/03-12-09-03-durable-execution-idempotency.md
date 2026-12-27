# Idempotency

> Nguồn: **AWS Lambda Developer Guide — Idempotency**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-execution-idempotency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Execution name](#1-execution-name)
2. [Hành vi idempotency](#2-hành-vi-idempotency)
3. [Idempotency của step](#3-idempotency-của-step)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable functions cung cấp idempotency dựng sẵn cho việc khởi động execution thông qua execution name. Khi bạn cung cấp một execution name, Lambda dùng nó để ngăn các execution trùng lặp và cho phép retry an toàn các request invoke. Step mặc định có ngữ nghĩa thực thi ít nhất một lần (at-least-once). Trong lúc replay, SDK trả về kết quả đã checkpoint mà không thực thi lại các step đã hoàn thành, nhưng business logic của bạn phải idempotent để xử lý các lần retry có thể xảy ra trước khi hoàn thành.

> **Lưu ý**
>
> Lambda event source mapping (ESM) chưa hỗ trợ idempotency tại thời điểm tính năng ra mắt. Vì vậy, mỗi invocation (kể cả retry) khởi động một durable execution mới. Để đảm bảo thực thi idempotent với event source mapping, hãy hiện thực logic idempotency trong code function, chẳng hạn bằng [Powertools for AWS Lambda](https://docs.aws.amazon.com/powertools/), hoặc dùng một Lambda function thông thường làm proxy (dispatcher) để invoke durable function với một idempotency key (tham số execution name).

## 1. Execution name

**📘 Theo docs AWS**

Bạn có thể cung cấp một execution name khi invoke durable function. Execution name đóng vai trò idempotency key, cho phép bạn retry an toàn các request invoke mà không tạo execution trùng lặp. Nếu bạn không cung cấp tên, Lambda tự động sinh một execution ID duy nhất.

Execution name phải là duy nhất trong account và Region của bạn. Khi bạn invoke function với một execution name đã tồn tại, hành vi của Lambda phụ thuộc vào trạng thái của execution hiện có và việc payload có khớp hay không.

**💡 Giải thích thêm**

Trang này không nêu tên tham số. Trong AWS CLI, đó là `--durable-execution-name`:

```bash
aws lambda invoke \
  --function-name my-durable-function:1 \
  --invocation-type Event \
  --durable-execution-name order-12345 \
  --cli-binary-format raw-in-base64-out \
  --payload '{"orderId": "12345"}' \
  response.json
```

Với Java, xem `durableExecutionName(...)` trong mẫu ở trang [Invoking Lambda durable functions](03-12-09-00-durable-invoking.md).

## 2. Hành vi idempotency

**📘 Theo docs AWS**

Bảng sau mô tả cách Lambda xử lý request invoke dựa trên việc bạn có cung cấp execution name hay không, trạng thái của execution hiện có và payload có khớp hay không:

| Tình huống | Có cung cấp tên? | Trạng thái execution hiện có | Payload giống nhau? | Hành vi |
| --- | --- | --- | --- | --- |
| 1 | Không | Không áp dụng | Không áp dụng | Khởi động execution mới: Lambda sinh một execution ID duy nhất và khởi động execution mới |
| 2 | Có | Chưa từng tồn tại hoặc đã hết retention | Không áp dụng | Khởi động execution mới: Lambda khởi động execution mới với tên đã cung cấp |
| 3 | Có | Đang chạy, đang pause hoặc đã pause | Có | Khởi động idempotent: Lambda trả về thông tin execution hiện có mà không khởi động bản trùng lặp. Với invocation đồng bộ, việc này đóng vai trò gắn lại (reattach) vào execution đang chạy |
| 4 | Có | Đang chạy, đang pause hoặc đã pause | Không | Lỗi: Lambda trả về lỗi DurableExecutionAlreadyStartedException vì một execution cùng tên đang chạy với payload khác |
| 5 | Có | Đã đóng (thành công, thất bại, bị stop hoặc timeout) | Có | Khởi động idempotent: Lambda trả về thông tin execution hiện có mà không khởi động execution mới. Kết quả của execution đã đóng được trả về |
| 6 | Có | Đã đóng (thành công, thất bại, bị stop hoặc timeout) | Không | Lỗi: Lambda trả về lỗi DurableExecutionAlreadyStartedException vì một execution cùng tên đã hoàn thành với payload khác |

> **Lưu ý**
>
> Tình huống 3 và 5 minh họa hành vi idempotent, trong đó Lambda xử lý an toàn các request invoke trùng lặp bằng cách trả về thông tin execution hiện có thay vì tạo bản trùng lặp.

**💡 Giải thích thêm**

- Cùng tên, cùng payload: nhận lại execution cũ, kể cả khi execution cũ đã **thất bại** (tình huống 5). Muốn chạy lại sau thất bại, dùng tên khác.
- Cùng tên, khác payload: luôn lỗi, cho tới khi execution cũ hết retention.

## 3. Idempotency của step

**📘 Theo docs AWS**

Step mặc định có ngữ nghĩa thực thi ít nhất một lần. Khi function của bạn replay sau một wait, callback hoặc lỗi, SDK kiểm tra từng step với checkpoint log. Với các step đã hoàn thành, SDK trả về kết quả đã checkpoint mà không thực thi lại logic của step. Tuy nhiên, nếu một step thất bại hoặc function bị gián đoạn trước khi step hoàn thành, step có thể thực thi nhiều lần.

Business logic bên trong step phải idempotent để xử lý các lần retry có thể xảy ra. Hãy dùng idempotency key để đảm bảo các thao tác như thanh toán hoặc ghi database chỉ thực thi một lần, kể cả khi step retry. Xem [Idempotency and retries](https://docs.aws.amazon.com/durable-execution/patterns/best-practices/idempotency/) trong AWS Durable Execution SDK Developer Guide để biết chi tiết về cách viết code cho idempotency.

**💡 Giải thích thêm**

| Mức | Chống trùng bằng | Ai lo |
| --- | --- | --- |
| Khởi động execution | Execution name | Lambda |
| Step đã hoàn thành | Checkpoint | SDK |
| Step bị ngắt giữa chừng | Idempotency key trong lời gọi thanh toán, ghi database... | Code của bạn |
