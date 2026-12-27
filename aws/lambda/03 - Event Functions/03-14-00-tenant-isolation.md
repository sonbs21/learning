# Tenant isolation

> Nguồn: **AWS Lambda Developer Guide — Tenant isolation**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng tenant isolation mode](#1-khi-nào-dùng-tenant-isolation-mode)
2. [Tính năng được hỗ trợ và giới hạn](#2-tính-năng-được-hỗ-trợ-và-giới-hạn)
3. [Các AWS Region được hỗ trợ](#3-các-aws-region-được-hỗ-trợ)
4. [Các điểm cần cân nhắc](#4-các-điểm-cần-cân-nhắc)
5. [Giá](#5-giá)
6. [Chế độ cô lập](#6-chế-độ-cô-lập)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hãy dùng tenant isolation mode khi bạn cần xử lý request một cách cô lập cho từng người dùng cuối hoặc tenant invoke một Lambda Event Function, trước đây gọi là Lambda function. Khả năng này đơn giản hóa việc xây dựng các ứng dụng multi-tenant xử lý code hoặc dữ liệu riêng của từng tenant, như các nền tảng SaaS cho tự động hóa workflow hoặc thực thi code, bằng cách loại bỏ nhu cầu quản lý các function resource riêng cho từng tenant và logic định tuyến request.

Các ứng dụng multi-tenant có yêu cầu cô lập nghiêm ngặt khi chạy code hoặc xử lý dữ liệu cho từng tenant hoặc người dùng cuối. Với tenant isolation mode, Lambda dùng một tenant identifier do khách hàng chỉ định để định tuyến request tới các execution environment bên dưới của function, đảm bảo rằng các execution environment của function chỉ được dùng để phục vụ invocation từ đúng người dùng cuối hoặc tenant đó. Các execution environment của Lambda dùng [Firecracker virtualization](https://firecracker-microvm.github.io/) để cô lập workload.

Khi một Event Function dùng tenant isolation mode nhận một lời gọi invoke kèm tenant identifier, trước tiên Lambda cố tìm một execution environment sẵn có gắn với tenant identifier đó. Nếu không có execution environment nào, Lambda tạo và gán một execution environment mới cho tenant đó. Khi số function invocation với tenant identifier được chỉ định tăng lên, Lambda tìm hoặc tạo các execution environment mới khi cần.

Để tìm hiểu cách dùng tenant isolation, xem [Enabling tenant isolation for Lambda Event Functions](03-14-01-tenant-isolation-configure.md). Để biết cách truy cập tenant context trong code, xem [Accessing tenant identifier in Lambda Event Function code](03-14-03-tenant-isolation-context.md). Để giám sát các function được cô lập theo tenant, xem [Monitoring Lambda Event Functions with tenant isolation](03-14-04-tenant-isolation-monitor.md). Để được trợ giúp xử lý sự cố, xem [Troubleshooting tenant isolation for Lambda Event Functions](03-14-05-tenant-isolation-troubleshooting.md).

**Các trang con**

- [Enabling tenant isolation for Lambda Event Functions](03-14-01-tenant-isolation-configure.md)
- [Invoking Lambda Event Functions with tenant isolation](03-14-02-tenant-isolation-invoke.md)
- [Accessing tenant identifier in Lambda Event Function code](03-14-03-tenant-isolation-context.md)
- [Monitoring Lambda Event Functions with tenant isolation](03-14-04-tenant-isolation-monitor.md)
- [Troubleshooting tenant isolation for Lambda Event Functions](03-14-05-tenant-isolation-troubleshooting.md)

**💡 Giải thích thêm**

*Tenant* là một khách hàng (hoặc người dùng cuối) dùng chung hệ thống của bạn. Ví dụ với hai tenant `blue` và `green`, gọi lần lượt vào cùng một function:

| Invocation | Execution environment được dùng |
| --- | --- |
| `blue` lần 1 | Tạo mới A, gán cho `blue` |
| `green` lần 1 | Tạo mới B, gán cho `green` (không dùng lại A dù A đang rảnh) |
| `blue` lần 2 | Dùng lại A |

## 1. Khi nào dùng tenant isolation mode

**📘 Theo docs AWS**

Hãy dùng tenant isolation mode khi bạn cần phục vụ nhiều người dùng cuối hoặc tenant bằng một Lambda Event Function duy nhất, đồng thời đảm bảo các execution environment dùng để xử lý invocation của từng tenant vẫn cô lập với nhau. Sự cô lập execution environment nghiêm ngặt này là cần thiết cho các ứng dụng multi-tenant mà:

- **Thực thi code do người dùng cuối cung cấp**: Duy trì execution environment riêng cho từng tenant có thể giới hạn tác động của việc thực thi code do người dùng cung cấp, vốn có thể sai hoặc độc hại.
- **Xử lý dữ liệu riêng của tenant**: Duy trì execution environment riêng cho từng tenant có thể ngăn dữ liệu nhạy cảm của một tenant bị lộ cho các tenant khác.

Nhiều request invocation từ cùng một tenant có thể dùng lại cùng một execution environment của function, giúp giảm cold start và cải thiện thời gian phản hồi cho các ứng dụng nhạy với độ trễ.

## 2. Tính năng được hỗ trợ và giới hạn

**📘 Theo docs AWS**

Tenant isolation mode không được hỗ trợ với các Event Function dùng [function URL](03-08-09-00-urls-configuration.md), [provisioned concurrency](03-09-02-provisioned-concurrency.md) hoặc [SnapStart](03-13-00-snapstart.md), hoặc với các Event Function chạy trên [Lambda Managed Instances](03-15-00-lambda-managed-instances.md). Bạn có thể gửi request tới một function được cô lập theo tenant bằng [invocation đồng bộ](03-08-01-invocation-sync.md), [invocation bất đồng bộ](03-08-02-00-invocation-async.md), hoặc bằng cách dùng [Amazon API Gateway làm event trigger](03-11-02-00-services-apigateway.md).

## 3. Các AWS Region được hỗ trợ

**📘 Theo docs AWS**

Tenant isolation mode được hỗ trợ ở mọi [Region thương mại](https://docs.aws.amazon.com/general/latest/gr/glos-chap.html#region) trừ Asia Pacific (New Zealand).

## 4. Các điểm cần cân nhắc

**📘 Theo docs AWS**

Khi dùng tenant isolation với các Lambda Event Function, hãy lưu ý các điểm sau:

- **Cấu hình bất biến**: Tenant isolation là một thuộc tính bất biến của function. Nó chỉ có thể được bật khi tạo function.
- **Tham số tenant-id bắt buộc**: Các Event Function dùng tenant isolation mode phải được invoke kèm tham số `tenant-id`. Bỏ qua tham số này khiến function invocation thất bại.
- **Execution role áp dụng cho mọi tenant**: Invocation từ mọi tenant dùng các quyền được định nghĩa trong [execution role](03-23-01-00-lambda-intro-execution-role.md) của Lambda Event Function.
- **Concurrency**: Không có thay đổi nào về [concurrency](03-09-00-lambda-concurrency.md) hoặc [hành vi scaling](03-09-03-scaling-behavior.md) của Event Function khi dùng tenant isolation. Lambda áp dụng giới hạn 2.500 execution environment được cô lập theo tenant (đang hoạt động hoặc rảnh) cho mỗi 1.000 [concurrent execution](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) được cấu hình cho Lambda Event Function.

**💡 Giải thích thêm**

Tenant isolation chỉ cô lập **execution environment** (bộ nhớ, `/tmp`). Vì mọi tenant dùng chung một execution role, nó không tự chặn code của tenant này đọc dữ liệu của tenant kia trong DynamoDB hay S3. Bạn vẫn phải tự lọc theo tenant ID trong code.

## 5. Giá

**📘 Theo docs AWS**

Bạn bị tính phí khi Lambda tạo một execution environment mới được cô lập theo tenant. Giá phụ thuộc vào lượng [bộ nhớ](03-07-04-configuration-memory.md) bạn cấp cho Event Function và [kiến trúc CPU](03-07-06-foundation-arch.md) bạn dùng. Để biết thêm thông tin, xem [AWS Lambda pricing](https://aws.amazon.com/lambda/pricing).

## 6. Chế độ cô lập

**📘 Theo docs AWS**

Bảng sau nêu các khác biệt giữa Lambda Event Function có và không có tenant isolation.

| Đặc điểm | Có tenant isolation | Không có tenant isolation |
| --- | --- | --- |
| Loại cô lập | Cô lập ở mức tenant | Cô lập ở mức function |
| Dùng lại environment | Execution environment không bao giờ được dùng lại giữa các tenant khác nhau | Execution environment có thể được dùng lại giữa các invocation của cùng một function |
| Cô lập dữ liệu | Không truy cập được dữ liệu từ các tenant khác | Có thể truy cập được dữ liệu từ các invocation trước của cùng một phiên bản function |
| Cold start | Nhiều cold start hơn do environment riêng cho từng tenant | Ít cold start hơn nhờ dùng lại environment |
| Giá | Có phụ phí ngoài giá Lambda tiêu chuẩn | Giá Lambda tiêu chuẩn |
