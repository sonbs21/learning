# Managing durable executions

> Nguồn: **AWS Lambda Developer Guide — Managing durable executions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-managing-executions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Stop một execution](#1-stop-một-execution)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi một durable execution bắt đầu, bạn có thể thay đổi điều xảy ra với nó mà không cần đổi code function. Mỗi thao tác sau tác động lên một execution, được xác định bằng execution ARN. Các invocation mới của function và các execution khác không bị ảnh hưởng.

- **Stop** – Kết thúc vĩnh viễn một execution. Stop một execution không hoàn tác công việc mà các step đã hoàn thành đã làm. Để biết thêm thông tin, xem [Stop một execution](#1-stop-một-execution).
- **Pause và resume** – Tạm thời ngăn một execution tiếp tục, rồi cho nó tiếp tục sau từ checkpoint cuối cùng. Để biết thêm thông tin, xem [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md).
- **Delete** – Gỡ vĩnh viễn một execution đã kết thúc cùng dữ liệu của nó. Để biết thêm thông tin, xem [Deleting durable executions](03-12-10-03-durable-delete.md).

Để tác động lên nhiều execution của một durable function bằng một request, hãy khởi động một durable execution job. Ví dụ, để stop hàng loạt các execution đang chạy hoặc đã pause, dùng [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html). Để biết thêm thông tin, xem [Durable execution jobs](03-12-10-01-00-durable-execution-jobs.md).

Để tìm các execution cần tác động, dùng [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html). Bạn có thể lọc danh sách theo trạng thái và theo thời điểm bắt đầu.

**Các trang con**

- [Durable execution jobs](03-12-10-01-00-durable-execution-jobs.md)
- [Pausing and resuming durable executions](03-12-10-02-durable-pause-resume.md)
- [Deleting durable executions](03-12-10-03-durable-delete.md)

**💡 Giải thích thêm**

| Thao tác | Dùng khi execution | Tiếp tục lại được không |
| --- | --- | --- |
| Stop | Đang chạy hoặc đã pause | Không |
| Pause | Đang chạy | Có, bằng resume |
| Delete | Đã kết thúc | Không, mất luôn dữ liệu |

## 1. Stop một execution

**📘 Theo docs AWS**

Để kết thúc vĩnh viễn một execution đang chạy hoặc đã pause, gọi [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html). Trạng thái execution chuyển thành `STOPPED`, và Lambda không invoke function của bạn cho execution đó nữa. Bạn không thể resume một execution đã stop.

```bash
aws lambda stop-durable-execution \
  --durable-execution-arn arn:aws:lambda:us-east-1:123456789012:function:myDurableFunction:my-function-version/durable-execution/my-execution-name/my-execution-id
```
