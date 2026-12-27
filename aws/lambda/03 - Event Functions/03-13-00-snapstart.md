# Improving startup performance with Lambda SnapStart

> Nguồn: **AWS Lambda Developer Guide — Improving startup performance with Lambda SnapStart**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng SnapStart](#1-khi-nào-dùng-snapstart)
2. [Tính năng được hỗ trợ và giới hạn](#2-tính-năng-được-hỗ-trợ-và-giới-hạn)
3. [Các Region được hỗ trợ](#3-các-region-được-hỗ-trợ)
4. [Cân nhắc về tính tương thích](#4-cân-nhắc-về-tính-tương-thích)
5. [Giá SnapStart](#5-giá-snapstart)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda SnapStart có thể giúp thời gian khởi động xuống tới dưới một giây, thường không cần thay đổi gì trong code Event Function của bạn. SnapStart giúp việc xây dựng các ứng dụng phản hồi nhanh và scale tốt trở nên dễ hơn, mà không cần cấp phát tài nguyên hay hiện thực các tối ưu hiệu năng phức tạp.

Phần lớn nhất của độ trễ khởi động (thường gọi là thời gian cold start) là thời gian Lambda khởi tạo function, gồm việc nạp code của function, khởi động runtime và khởi tạo code của function. Với SnapStart, Lambda khởi tạo Event Function khi bạn publish một phiên bản function. Lambda chụp một snapshot [Firecracker MicroVM](https://aws.amazon.com/blogs/opensource/firecracker-open-source-secure-fast-microvm-serverless/) của trạng thái bộ nhớ và đĩa của [execution environment](03-01-01-02-lambda-runtime-environment.md) đã khởi tạo, mã hóa snapshot, và cache nó một cách thông minh để tối ưu độ trễ khi lấy ra.

Để đảm bảo khả năng chống chịu, Lambda duy trì nhiều bản sao của mỗi snapshot. Lambda tự động vá các snapshot và bản sao của chúng với các bản cập nhật runtime và bảo mật mới nhất. Để biết các bản cập nhật runtime áp dụng thế nào cho các phiên bản function dùng SnapStart, xem [Tính năng được hỗ trợ và giới hạn](#2-tính-năng-được-hỗ-trợ-và-giới-hạn). Khi bạn invoke phiên bản Event Function lần đầu, và khi số invocation tăng lên, Lambda khôi phục các execution environment mới từ snapshot đã cache thay vì khởi tạo chúng từ đầu, nhờ đó cải thiện độ trễ khởi động.

> **Quan trọng**
>
> Nếu ứng dụng của bạn phụ thuộc vào tính duy nhất của trạng thái, bạn phải đánh giá code function và xác nhận rằng nó chịu được các thao tác snapshot. Để biết thêm thông tin, xem [Handling uniqueness with Lambda SnapStart](03-13-02-snapstart-uniqueness.md).

Nếu bạn gặp vấn đề, xem [Troubleshooting SnapStart errors for Lambda Event Functions](03-13-07-snapstart-troubleshooting.md).

**Các trang con**

- [Activating and managing Lambda SnapStart](03-13-01-snapstart-activate.md)
- [Handling uniqueness with Lambda SnapStart](03-13-02-snapstart-uniqueness.md)
- [Implement code before or after Lambda Event Function snapshots](03-13-03-00-snapstart-runtime-hooks.md)
- [Monitoring for Lambda SnapStart](03-13-04-snapstart-monitoring.md)
- [Security model for Lambda SnapStart](03-13-05-snapstart-security.md)
- [Maximize Lambda SnapStart performance](03-13-06-snapstart-best-practices.md)
- [Troubleshooting SnapStart errors for Lambda Event Functions](03-13-07-snapstart-troubleshooting.md)

**💡 Giải thích thêm**

| | Function thường | Function dùng SnapStart |
| --- | --- | --- |
| Khởi tạo (nạp code, runtime, code khởi tạo) | Lúc invoke, mỗi khi cần execution environment mới | Lúc publish phiên bản |
| Khi cần execution environment mới | Khởi tạo lại từ đầu | Khôi phục từ snapshot |
| Điểm phải để ý | Cold start | Nhiều execution environment có cùng trạng thái ban đầu |

## 1. Khi nào dùng SnapStart

**📘 Theo docs AWS**

Lambda SnapStart được thiết kế để giải quyết sự dao động độ trễ do code khởi tạo chạy một lần gây ra, như việc nạp các dependency hoặc framework. Các thao tác này đôi khi mất vài giây trong invocation đầu tiên. Hãy dùng SnapStart để giảm độ trễ này từ vài giây xuống tới dưới một giây trong các tình huống tối ưu. SnapStart hoạt động tốt nhất với các function được invoke ở quy mô lớn. Các function ít được invoke có thể không đạt được cùng mức cải thiện hiệu năng.

SnapStart đặc biệt có lợi cho hai loại ứng dụng chính:

- **API và luồng người dùng nhạy với độ trễ:** Các function thuộc các API endpoint quan trọng hoặc các luồng hướng tới người dùng có thể hưởng lợi từ độ trễ thấp hơn và thời gian phản hồi tốt hơn của SnapStart.
- **Workflow xử lý dữ liệu nhạy với độ trễ:** Các workflow xử lý dữ liệu bị giới hạn thời gian dùng Lambda Event Function có thể đạt thông lượng tốt hơn nhờ giảm các trường hợp độ trễ khởi tạo function cao bất thường.

[Provisioned concurrency](03-09-02-provisioned-concurrency.md) giữ cho Event Function được khởi tạo sẵn và sẵn sàng phản hồi trong vài chục mili giây. Hãy dùng provisioned concurrency nếu ứng dụng của bạn có yêu cầu nghiêm ngặt về độ trễ cold start mà SnapStart không đáp ứng đủ.

## 2. Tính năng được hỗ trợ và giới hạn

**📘 Theo docs AWS**

SnapStart hỗ trợ các [Lambda managed runtime](03-05-00-lambda-runtimes.md) sau và các AWS Lambda base image tương ứng, ở cả định dạng deploy ZIP và container image:

- Java 11 trở lên
- Python 3.12 trở lên
- .NET 8 trở lên. Nếu bạn dùng [Lambda Annotations framework for .NET](https://docs.aws.amazon.com/lambda/latest/dg/csharp-handler.html#csharp-handler-annotations), hãy nâng cấp lên [Amazon.Lambda.Annotations](https://www.nuget.org/packages/Amazon.Lambda.Annotations) phiên bản 1.6.0 trở lên để đảm bảo tương thích với SnapStart.

Với container image được build trên AWS Lambda base image hoặc base image tùy chỉnh, hãy tham khảo [Implementing SnapStart hooks for container images](03-13-03-04-snapstart-runtime-hooks-custom.md) và xác nhận code function của bạn đáp ứng [các yêu cầu về tính duy nhất](03-13-02-snapstart-uniqueness.md) của SnapStart.

Các managed runtime khác (như `nodejs24.x` và `ruby4.0`) và [OS-only runtime](03-05-00-lambda-runtimes.md) không được hỗ trợ. SnapStart không hỗ trợ [provisioned concurrency](03-09-02-provisioned-concurrency.md), [Amazon Elastic File System (Amazon EFS)](https://docs.aws.amazon.com/efs/latest/ug/accessing-fs.html), [Amazon S3 Files](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files.html), hoặc ephemeral storage lớn hơn 512 MB.

> **Lưu ý**
>
> Bạn chỉ có thể dùng SnapStart trên [các phiên bản function đã publish](03-07-15-configuration-versions.md) và [các alias](03-07-14-00-configuration-aliases.md) trỏ tới phiên bản. Bạn không thể dùng SnapStart trên phiên bản chưa publish của function ($LATEST).

> **Lưu ý**
>
> Khi bạn publish một phiên bản function có bật SnapStart, phiên bản đó lấy [runtime update mode](03-05-01-00-runtimes-update.md) từ `$LATEST` tại thời điểm đó, và ở chế độ **Manual** thì lấy cả phiên bản runtime. Bạn không thể đổi các cài đặt này trên phiên bản đã publish. Để đổi chúng, hãy đổi `$LATEST`, publish một phiên bản function mới từ `$LATEST`, rồi chuyển traffic sang phiên bản mới. Để publish một phiên bản function mới, bạn phải thay đổi code hoặc cấu hình của function (như một biến môi trường). Chỉ thay đổi runtime, như đổi runtime update mode hoặc phiên bản runtime, là chưa đủ. Để biết thêm thông tin, xem [Two-phase runtime version rollout](03-05-01-00-runtimes-update.md) và [Roll back a runtime version using Manual runtime update mode](03-05-01-01-runtime-management-configure-settings.md).

## 3. Các Region được hỗ trợ

**📘 Theo docs AWS**

Lambda SnapStart có sẵn ở mọi [Region thương mại](https://docs.aws.amazon.com/glossary/latest/reference/glos-chap.html#region) trừ Asia Pacific (New Zealand) và Asia Pacific (Taipei).

## 4. Cân nhắc về tính tương thích

**📘 Theo docs AWS**

Với SnapStart, Lambda dùng một snapshot duy nhất làm trạng thái ban đầu cho nhiều execution environment. Nếu function của bạn dùng bất kỳ điều nào sau đây trong [giai đoạn khởi tạo](03-01-01-02-lambda-runtime-environment.md), bạn có thể cần thay đổi một số thứ trước khi dùng SnapStart:

**Tính duy nhất**

Nếu code khởi tạo của bạn sinh ra nội dung duy nhất được đưa vào snapshot, nội dung đó có thể không còn duy nhất khi được dùng lại ở nhiều execution environment. Để giữ tính duy nhất khi dùng SnapStart, bạn phải sinh nội dung duy nhất sau khi khởi tạo. Điều này gồm ID duy nhất, secret duy nhất và entropy dùng để sinh số giả ngẫu nhiên. Để tìm hiểu cách khôi phục tính duy nhất, xem [Handling uniqueness with Lambda SnapStart](03-13-02-snapstart-uniqueness.md).

**Kết nối mạng**

Trạng thái các kết nối mà Event Function của bạn thiết lập trong giai đoạn khởi tạo không được đảm bảo khi Lambda khôi phục function từ một snapshot. Hãy kiểm tra trạng thái các kết nối mạng và thiết lập lại chúng khi cần. Trong hầu hết trường hợp, các kết nối mạng do AWS SDK thiết lập sẽ tự động tiếp tục. Với các kết nối khác, hãy xem [các best practice](03-13-06-snapstart-best-practices.md).

**Dữ liệu tạm thời**

Một số function tải về hoặc khởi tạo dữ liệu ngắn hạn, như credential tạm thời hoặc timestamp đã cache, trong giai đoạn khởi tạo. Hãy làm mới dữ liệu ngắn hạn trong function handler trước khi dùng, kể cả khi không dùng SnapStart.

**💡 Giải thích thêm**

| Thứ tạo trong giai đoạn khởi tạo | Vấn đề sau khi khôi phục | Cách xử lý |
| --- | --- | --- |
| UUID, seed ngẫu nhiên, secret | Trùng nhau giữa các execution environment | Sinh trong handler hoặc sau khi khôi phục |
| Kết nối mạng (ngoài AWS SDK) | Có thể đã đứt | Kiểm tra và kết nối lại |
| Credential tạm, timestamp | Có thể đã cũ | Làm mới trong handler |

## 5. Giá SnapStart

**📘 Theo docs AWS**

> **Lưu ý**
>
> Với các managed runtime Java, SnapStart không tính thêm phí. Bạn bị tính phí dựa trên số request tới function, thời gian code của bạn chạy và lượng bộ nhớ cấu hình cho function.

Chi phí dùng SnapStart gồm:

- **Caching:** Với mỗi phiên bản function bạn publish có bật SnapStart, bạn trả phí cho việc cache và duy trì snapshot. Giá phụ thuộc vào lượng [bộ nhớ](03-07-04-configuration-memory.md) bạn cấp cho function. Bạn bị tính phí tối thiểu 3 giờ.

  Bạn tiếp tục bị tính phí chừng nào function còn [active](03-13-01-snapstart-activate.md). Dùng API action [ListVersionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListVersionsByFunction.html) để xác định các phiên bản function, rồi dùng [DeleteFunction](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunction.html) để xóa các phiên bản không dùng. Để tự động xóa các phiên bản function không dùng, xem pattern [Lambda Version Cleanup](https://serverlessland.com/workflows/step-functions-lambda-version-cleanup) trên Serverless Land.
- **Restoration:** Mỗi lần một function instance được khôi phục từ snapshot, bạn trả một khoản phí khôi phục. Giá phụ thuộc vào lượng bộ nhớ bạn cấp cho function.

Như mọi Lambda Event Function, phí thời lượng (duration) áp dụng cho code chạy trong function handler. Với function dùng SnapStart, phí thời lượng cũng áp dụng cho code khởi tạo khai báo ngoài handler, thời gian để runtime nạp, và mọi code chạy trong một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md). Thời lượng được tính từ lúc code của bạn bắt đầu chạy tới khi nó trả về hoặc kết thúc, làm tròn lên 1 ms gần nhất. Lambda duy trì các bản sao đã cache của snapshot để chống chịu lỗi và tự động áp dụng các bản cập nhật phần mềm, như nâng cấp runtime và bản vá bảo mật, cho chúng. Phí áp dụng mỗi lần Lambda chạy lại code khởi tạo của bạn để áp dụng các bản cập nhật phần mềm.

Để biết thêm về chi phí dùng SnapStart, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/#SnapStart_Pricing).

**💡 Giải thích thêm**

Với **managed runtime Java**, hai khoản Caching và Restoration không bị tính. Nhưng phí thời lượng vẫn áp dụng cho code khởi tạo, runtime hook và thời gian nạp runtime.
