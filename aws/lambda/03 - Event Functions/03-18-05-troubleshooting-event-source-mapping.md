# Troubleshoot event source mapping issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot event source mapping issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-event-source-mapping.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Nhận ra và quản lý throttling](#1-nhận-ra-và-quản-lý-throttling)
2. [Lỗi trong function xử lý](#2-lỗi-trong-function-xử-lý)
3. [Nhận ra và xử lý backpressure](#3-nhận-ra-và-xử-lý-backpressure)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các vấn đề trong Lambda liên quan tới một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) có thể phức tạp hơn vì chúng đòi hỏi debug qua nhiều service. Hơn nữa, hành vi của event source có thể khác nhau tùy theo event source cụ thể được dùng. Mục này liệt kê các vấn đề thường gặp liên quan tới event source mapping, và hướng dẫn cách nhận ra và xử lý chúng.

> **Lưu ý**
>
> Mục này dùng Amazon SQS event source để minh họa, nhưng các nguyên tắc áp dụng được cho các event source mapping khác có xếp hàng message cho Lambda Event Function.

**💡 Giải thích thêm**

Nhìn metric để biết bạn đang gặp vấn đề nào:

| Vấn đề | Throttles | Error count | Tuổi message cũ nhất |
| --- | --- | --- | --- |
| Throttling (mục 1) | Tăng | 0 | Tăng |
| Lỗi trong function (mục 2) | Đã dừng | Tăng | Tăng |
| Backpressure (mục 3) | Có thể có | 0 | Tăng đều |

## 1. Nhận ra và quản lý throttling

**📘 Theo docs AWS**

Trong Lambda, throttling xảy ra khi bạn đạt giới hạn concurrency của function hoặc account. Xét ví dụ sau, có một Lambda function đọc message từ một Amazon SQS queue. Lambda function này mô phỏng các invocation 30 giây, và có batch size là 1. Nghĩa là function chỉ xử lý 1 message mỗi 30 giây:

```
const doWork = (ms) => new Promise(resolve => setTimeout(resolve, ms))

exports.handler = async (event) => {
    await doWork(30000)

}
```

Với thời gian invocation dài như vậy, message bắt đầu tới queue nhanh hơn tốc độ chúng được xử lý. Nếu unreserved concurrency của account là 100, Lambda scale lên tới 100 lần thực thi đồng thời, rồi throttling xảy ra. Bạn có thể thấy mẫu này trong các CloudWatch metric của function:

![CloudWatch metric cho thấy số lần thực thi đồng thời đạt 100 và throttle tăng khi function chạm giới hạn.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-10.png)

Các CloudWatch metric của function không cho thấy lỗi nào, nhưng biểu đồ **Concurrent executions** cho thấy đã đạt concurrency tối đa là 100. Do đó, biểu đồ **Throttles** cho thấy throttling đang diễn ra.

Bạn có thể phát hiện throttling bằng CloudWatch alarm, đặt một alarm mỗi khi metric throttling của một function lớn hơn 0. Sau khi nhận ra vấn đề throttling, bạn có một số lựa chọn để giải quyết:

- Yêu cầu AWS Support tăng concurrency ở Region này.
- Tìm các vấn đề hiệu năng trong function để cải thiện tốc độ xử lý và nhờ đó cải thiện throughput.
- Tăng batch size của function, để mỗi invocation xử lý được nhiều message hơn.

**💡 Giải thích thêm**

Tính nhanh cho ví dụ trên: 100 lần thực thi đồng thời, mỗi lần 1 message trong 30 giây, tức tối đa khoảng 3,3 message mỗi giây. Message tới nhanh hơn mức đó thì queue sẽ dài ra.

Tăng batch size chỉ có ích nếu xử lý một batch nhanh hơn xử lý từng message riêng lẻ, ví dụ ghi database theo lô.

## 2. Lỗi trong function xử lý

**📘 Theo docs AWS**

Nếu function xử lý ném ra lỗi, Lambda trả message về SQS queue. Lambda ngăn function scale để tránh lỗi ở quy mô lớn. Các SQS metric sau trong CloudWatch cho thấy có vấn đề với việc xử lý queue:

![SQS CloudWatch metric cho thấy tuổi của message cũ nhất và số message hiển thị tăng trong khi không message nào bị xóa.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-11.png)

Cụ thể, cả tuổi của message cũ nhất và số message hiển thị đều tăng, trong khi không message nào bị xóa. Queue tiếp tục dài ra nhưng message không được xử lý. Các CloudWatch metric của Lambda function xử lý cũng cho thấy có vấn đề:

![Lambda CloudWatch metric cho thấy số lỗi tăng, concurrency giảm và không còn throttling, tức việc scale đã dừng.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-12.png)

Metric **Error count** khác 0 và đang tăng, trong khi **Concurrent executions** đã giảm và throttling đã dừng. Điều này cho thấy Lambda đã dừng scale function do có lỗi. CloudWatch log của function cung cấp chi tiết về loại lỗi.

Bạn có thể giải quyết vấn đề này bằng cách xác định function gây ra lỗi, rồi tìm và sửa lỗi. Sau khi bạn sửa lỗi và deploy code function mới, các CloudWatch metric sẽ cho thấy việc xử lý phục hồi:

![Lambda CloudWatch metric cho thấy số lỗi về 0 và tỷ lệ thành công trở lại 100% sau khi deploy bản sửa.](https://docs.aws.amazon.com/lambda/latest/dg/images/debugging-ops-figure-13.png)

Ở đây, metric **Error count** giảm về 0 và metric **Success rate** trở lại 100%. Lambda bắt đầu scale function trở lại, như thấy trong đồ thị **Concurrent executions**.

**💡 Giải thích thêm**

Một message hỏng có thể làm cả batch bị xử lý lại nhiều lần. Hai cách phòng, chi tiết ở trang [Using Lambda with Amazon SQS](03-11-17-00-with-sqs.md):

- Gắn dead-letter queue cho SQS queue, để message lỗi quá số lần cho phép được tách ra.
- Bật `ReportBatchItemFailures` và trả về `SQSBatchResponse`, để chỉ message lỗi được thử lại.

## 3. Nhận ra và xử lý backpressure

**📘 Theo docs AWS**

Nếu một event producer liên tục tạo message cho một SQS queue nhanh hơn tốc độ Lambda function có thể xử lý, backpressure xảy ra. Trong trường hợp này, việc giám sát SQS sẽ cho thấy tuổi của message cũ nhất tăng tuyến tính, cùng với số message hiển thị gần đúng. Bạn có thể phát hiện backpressure trong queue bằng CloudWatch alarm.

Các bước giải quyết backpressure phụ thuộc vào workload của bạn. Nếu mục tiêu chính là tăng năng lực xử lý và throughput của Lambda function, bạn có một số lựa chọn:

- Yêu cầu tăng qua console [Service Quotas](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) nếu function đang đạt quota concurrency của account.
- Bật provisioned mode để scale event source mapping lên concurrency cao hơn. Để biết thêm thông tin, xem [Using provisioned mode with Amazon SQS event source mappings](03-11-17-00-with-sqs.md).
- Tăng batch size của function, để mỗi invocation xử lý được nhiều message hơn.
