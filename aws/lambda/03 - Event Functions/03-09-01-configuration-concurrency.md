# Configuring reserved concurrency for an Event Function

> Nguồn: **AWS Lambda Developer Guide — Configuring reserved concurrency for an Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-concurrency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình reserved concurrency](#1-cấu-hình-reserved-concurrency)
2. [Ước lượng chính xác reserved concurrency cần cho Event Function](#2-ước-lượng-chính-xác-reserved-concurrency-cần-cho-event-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong Lambda, [concurrency](03-09-00-lambda-concurrency.md) là số request in-flight mà Event Function đang xử lý. Có hai loại kiểm soát concurrency:

- Reserved concurrency – Đặt cả số concurrent instance tối đa lẫn tối thiểu cấp cho Event Function. Khi một Event Function có reserved concurrency, không Event Function nào khác dùng được phần concurrency đó. Reserved concurrency hữu ích để bảo đảm các function quan trọng nhất luôn có đủ concurrency xử lý request đến. Ngoài ra, reserved concurrency có thể dùng để giới hạn concurrency, tránh làm quá tải tài nguyên downstream, như kết nối database. Reserved concurrency đóng vai trò vừa là cận dưới vừa là cận trên: nó dành riêng capacity đã chỉ định cho function, đồng thời ngăn function scale vượt giới hạn đó. Cấu hình reserved concurrency cho function không phát sinh thêm phí.
- Provisioned concurrency – Số execution environment được khởi tạo trước, cấp cho Event Function. Các execution environment này sẵn sàng phản hồi ngay các function request đến. Provisioned concurrency hữu ích để giảm độ trễ cold start của function, và được thiết kế để function có sẵn với thời gian phản hồi ở mức hai chữ số mili giây. Nói chung, các workload tương tác hưởng lợi nhiều nhất từ tính năng này. Đó là các ứng dụng có user khởi tạo request, như web application và mobile application, và nhạy cảm nhất với độ trễ. Các workload bất đồng bộ, như pipeline xử lý dữ liệu, thường ít nhạy cảm với độ trễ hơn nên thường không cần provisioned concurrency. Cấu hình provisioned concurrency phát sinh thêm phí cho AWS account.

Chủ đề này trình bày chi tiết cách quản lý và cấu hình reserved concurrency. Để xem tổng quan khái niệm về hai loại kiểm soát concurrency này, xem [Reserved concurrency and provisioned concurrency](03-09-00-lambda-concurrency.md). Để biết cách cấu hình provisioned concurrency, xem [Configuring provisioned concurrency for an Event Function](03-09-02-provisioned-concurrency.md).

> **Lưu ý**
>
> Các Lambda Event Function gắn với Amazon MQ event source mapping có mức concurrency tối đa mặc định. Với Apache Active MQ, số concurrent instance tối đa là 5. Với Rabbit MQ, số concurrent instance tối đa là 1. Đặt reserved concurrency hoặc provisioned concurrency cho Event Function không thay đổi các giới hạn này. Để yêu cầu tăng mức concurrency tối đa mặc định khi dùng Amazon MQ, liên hệ Support.

## 1. Cấu hình reserved concurrency

**📘 Theo docs AWS**

Bạn có thể cấu hình thiết lập reserved concurrency cho Lambda Event Function bằng Lambda console hoặc Lambda API.

**Để reserve concurrency cho Event Function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function mà bạn muốn reserve concurrency.
3. Chọn **Configuration** rồi chọn **Concurrency**.
4. Trong **Concurrency**, chọn **Edit**.
5. Chọn **Reserve concurrency**. Nhập lượng concurrency cần reserve cho Event Function.
6. Chọn **Save**.

Bạn có thể reserve tối đa bằng giá trị **Unreserved account concurrency** trừ 100. 100 đơn vị concurrency còn lại dành cho các Event Function không dùng reserved concurrency. Ví dụ, nếu account có giới hạn concurrency là 1.000, bạn không thể reserve cả 1.000 đơn vị concurrency cho một Event Function duy nhất.

![Lỗi xảy ra nếu bạn cố reserve quá nhiều concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-reserve-over-limit.png)

Reserve concurrency cho một Event Function ảnh hưởng tới pool concurrency có sẵn cho các Event Function khác. Ví dụ, nếu bạn reserve 100 đơn vị concurrency cho `function-a`, các Event Function khác trong account phải dùng chung 900 đơn vị concurrency còn lại, kể cả khi `function-a` không dùng hết 100 đơn vị reserved concurrency.

Để cố ý throttle một Event Function, đặt reserved concurrency của nó về 0. Việc này khiến Event Function ngừng xử lý mọi event cho tới khi bạn gỡ giới hạn.

Để cấu hình reserved concurrency bằng Lambda API, dùng các thao tác API sau.

- [PutFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionConcurrency.html)
- [GetFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConcurrency.html)
- [DeleteFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionConcurrency.html)

Ví dụ, để cấu hình reserved concurrency bằng AWS Command Line Interface (CLI), dùng lệnh `put-function-concurrency`. Lệnh sau reserve 100 đơn vị concurrency cho một Event Function tên `my-function`:

```
aws lambda put-function-concurrency --function-name my-function \
    --reserved-concurrent-executions 100
```

Bạn sẽ thấy output tương tự như sau:

```
{
    "ReservedConcurrentExecutions": 100
}
```

## 2. Ước lượng chính xác reserved concurrency cần cho Event Function

**📘 Theo docs AWS**

Nếu Event Function đang phục vụ traffic, bạn dễ dàng xem được các concurrency metric của nó bằng [CloudWatch metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/working_with_metrics.html). Cụ thể, metric `ConcurrentExecutions` cho biết số concurrent invocation của từng Event Function trong account.

![Đồ thị cho thấy concurrency của một Event Function theo thời gian.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-concurrent-executions-metrics.png)

Đồ thị trên cho thấy Event Function này phục vụ trung bình từ 5 tới 10 request đồng thời tại bất kỳ thời điểm nào, và đạt đỉnh 20 request trong một ngày điển hình. Giả sử trong account còn nhiều Event Function khác. **Nếu Event Function này quan trọng với ứng dụng và bạn không muốn bỏ request nào**, dùng một số lớn hơn hoặc bằng 20 làm thiết lập reserved concurrency.

Ngoài ra, nhớ rằng bạn cũng có thể [tính concurrency](03-09-00-lambda-concurrency.md) bằng công thức sau:

```
Concurrency = (average requests per second) * (average request duration in seconds)
```

Nhân số request trung bình mỗi giây với thời gian xử lý trung bình của một request tính bằng giây cho bạn ước lượng thô về lượng concurrency cần reserve. Bạn có thể ước lượng số request trung bình mỗi giây bằng metric `Invocation`, và thời gian xử lý trung bình tính bằng giây bằng metric `Duration`. Xem thêm chi tiết trong [Using CloudWatch metrics with Lambda](03-10-01-00-monitoring-metrics.md).

Bạn cũng nên nắm rõ các ràng buộc về throughput phía upstream và downstream. Lambda Event Function scale liền mạch theo tải, nhưng các thành phần phụ thuộc phía upstream và downstream có thể không có cùng năng lực throughput. Nếu cần giới hạn Event Function scale cao tới đâu, hãy cấu hình reserved concurrency cho nó.

**💡 Giải thích thêm**

Reserved concurrency dùng cho ba mục đích khác nhau, chỉ khác ở con số bạn đặt:

| Mục đích | Đặt bao nhiêu |
| --- | --- |
| Bảo đảm function quan trọng không bị thiếu | Bằng hoặc cao hơn đỉnh `ConcurrentExecutions` |
| Bảo vệ downstream, như số kết nối database | Theo mức downstream chịu được |
| Tắt function tạm thời | 0 |
