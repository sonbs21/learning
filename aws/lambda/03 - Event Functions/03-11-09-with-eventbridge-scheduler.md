# Invoke a Lambda Event Function on a schedule

> Nguồn: **AWS Lambda Developer Guide — Invoke a Lambda Event Function on a schedule**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-eventbridge-scheduler.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thiết lập execution role](#1-thiết-lập-execution-role)
2. [Tạo schedule từ Lambda console](#2-tạo-schedule-từ-lambda-console)
3. [Xem các EventBridge Scheduler trigger](#3-xem-các-eventbridge-scheduler-trigger)
4. [Tài nguyên liên quan](#4-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

[Amazon EventBridge Scheduler](https://docs.aws.amazon.com/scheduler/latest/UserGuide/what-is-scheduler.html) là một serverless scheduler mà bạn có thể dùng để tạo, chạy và quản lý các tác vụ từ một service tập trung, được quản lý. Với EventBridge Scheduler, bạn có thể tạo schedule bằng cron expression và rate expression cho các mẫu lặp lại, hoặc cấu hình các lần gọi một lần. Bạn có thể thiết lập flexible time window cho việc gửi, định nghĩa giới hạn retry, và đặt thời gian lưu giữ tối đa cho các event chưa xử lý.

Khi bạn thiết lập EventBridge Scheduler với Lambda, EventBridge Scheduler gọi Lambda Event Function theo kiểu bất đồng bộ. Bạn có thể tạo schedule từ Lambda console (bằng luồng Add trigger), EventBridge Scheduler console, AWS CLI hoặc CloudFormation. Trang này giải thích cách dùng EventBridge Scheduler để gọi một Lambda Event Function theo lịch.

Nếu bạn đang thay thế các cron job chạy trên server, lưu ý rằng một dòng crontab không phải là cron expression hợp lệ của EventBridge Scheduler: nó có năm field thay vì sáu, và đánh số các ngày trong tuần theo cách khác. Để biết cách chuyển đổi, cũng như cách lưu lại từng lần chạy, xử lý một lần chạy bị lỡ hoặc thất bại, và roll back một mục, xem [Migrate cron jobs to EventBridge Scheduler and Lambda](https://docs.aws.amazon.com/scheduler/latest/UserGuide/migrate-from-cron.html) trong *EventBridge Scheduler User Guide*.

## 1. Thiết lập execution role

**📘 Theo docs AWS**

Khi bạn tạo một schedule mới, EventBridge Scheduler phải có permission gọi API operation đích thay cho bạn. Bạn cấp các permission này cho EventBridge Scheduler bằng một *execution role*. Permission policy mà bạn gắn vào execution role của schedule định nghĩa các permission cần có. Các permission này phụ thuộc vào API đích mà bạn muốn EventBridge Scheduler gọi.

Khi bạn tạo schedule bằng Lambda console hoặc EventBridge Scheduler console, EventBridge Scheduler tự động thiết lập một execution role dựa trên target bạn đã chọn. Nếu bạn muốn tạo schedule bằng một trong các EventBridge Scheduler SDK, AWS CLI hoặc CloudFormation, bạn phải có sẵn một execution role cấp các permission mà EventBridge Scheduler cần để gọi target. Để biết thêm thông tin về cách tự thiết lập execution role cho schedule, xem [Setting up an execution role](https://docs.aws.amazon.com/scheduler/latest/UserGuide/setting-up.html#setting-up-execution-role) trong *EventBridge Scheduler User Guide*.

**💡 Giải thích thêm**

Execution role nói ở đây là của **schedule**, để Scheduler được phép gọi function. Nó khác với execution role của **function**, thứ quyết định code của bạn được truy cập AWS resource nào.

## 2. Tạo schedule từ Lambda console

**📘 Theo docs AWS**

Dùng luồng **Add trigger** trong Lambda console để tạo một EventBridge Scheduler schedule mà không cần rời console.

**Để tạo Scheduler trigger bằng Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn lên lịch.
3. Trong khung **Function overview**, chọn **Add trigger**.
4. Trong danh sách trigger source thả xuống, chọn **Scheduler**.
5. Cấu hình các thiết lập của schedule:
   1. **Schedule name** – Nhập tên cho schedule.
   2. **Schedule group** – Chọn một schedule group hoặc dùng `default`.
   3. **Schedule type** – Chọn một trong các loại sau:
      - **One-time schedule** – Gọi function một lần vào ngày giờ đã chỉ định.
      - **Recurring schedule** – Gọi function lặp lại theo một cron expression hoặc rate expression.
   4. (Tùy chọn) Nhập một JSON payload. Nếu bạn không nhập payload, EventBridge Scheduler dùng một event rỗng để gọi function.
   5. Cấu hình execution role. Để EventBridge Scheduler tạo một execution role mới cho bạn, chọn **Create new role for this schedule**. Sau đó, nhập tên vào **Role name**. Nếu bạn chọn tùy chọn này, EventBridge Scheduler tạo một policy với các permission cần có và gắn nó vào role.
6. Chọn **Add**.

> **Mẹo**
>
> Bạn cũng có thể tìm **schedule**, **cron**, **time** hoặc **recurring** để thấy trigger này trong luồng Add trigger.

Bạn cũng có thể dùng [EventBridge Scheduler console](https://console.aws.amazon.com/scheduler/home) để tạo schedule. Với EventBridge Scheduler console, bạn có thể cấu hình thêm các tùy chọn như flexible time window và dead-letter queue.

## 3. Xem các EventBridge Scheduler trigger

**📘 Theo docs AWS**

Mọi EventBridge Scheduler schedule nhắm tới function của bạn xuất hiện trong phần **Triggers** của trang cấu hình function, dưới nhãn **Scheduler**. Điều này gồm cả các schedule được tạo từ bất kỳ nguồn nào sau đây:

- Lambda console (luồng Add trigger)
- EventBridge Scheduler console
- AWS CLI, SDK, CloudFormation, AWS SAM (dùng event type `ScheduleV2`), hoặc AWS CDK (dùng module `aws-scheduler`)

> **Lưu ý**
>
> Nếu một schedule dùng customer managed key để mã hóa với một Universal Target Invocation (UTI) target, nó có thể không xuất hiện trong danh sách trigger. Để xem các schedule này, dùng [EventBridge Scheduler console](https://console.aws.amazon.com/scheduler/home).

Để xác nhận EventBridge Scheduler đã gọi function, [kiểm tra Amazon CloudWatch log của function](03-10-02-03-02-monitoring-cloudwatchlogs-view.md).

## 4. Tài nguyên liên quan

**📘 Theo docs AWS**

Để biết thêm thông tin về EventBridge Scheduler, xem các tài liệu sau:

- [EventBridge Scheduler User Guide](https://docs.aws.amazon.com/scheduler/latest/UserGuide/what-is-scheduler.html)
- [Migrate cron jobs to EventBridge Scheduler and Lambda](https://docs.aws.amazon.com/scheduler/latest/UserGuide/migrate-from-cron.html)
- [EventBridge Scheduler API Reference](https://docs.aws.amazon.com/scheduler/latest/APIReference/Welcome.html)
- [EventBridge Scheduler Pricing](https://aws.amazon.com/eventbridge/pricing/#Scheduler)
