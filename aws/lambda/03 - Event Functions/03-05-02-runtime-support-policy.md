# Runtime deprecation

> Nguồn: **AWS Lambda Developer Guide — Runtime deprecation**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtime-support-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> **Phần đã lược:** trang gốc có 6 đoạn code dùng AWS SDK, chỉ viết bằng Node.js và Python, không có bản Java. Bản dịch bỏ 6 đoạn đó và ghi chú tại đúng vị trí. Lệnh AWS CLI được giữ nguyên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Chính sách deprecation của runtime](#1-chính-sách-deprecation-của-runtime)
2. [Shared responsibility model](#2-shared-responsibility-model)
3. [Dùng runtime sau khi deprecated](#3-dùng-runtime-sau-khi-deprecated)
4. [Nhận thông báo về runtime deprecation](#4-nhận-thông-báo-về-runtime-deprecation)
5. [Lấy dữ liệu về các Event Function dùng runtime deprecated](#5-lấy-dữ-liệu-về-các-event-function-dùng-runtime-deprecated)
6. [Các runtime đã deprecated](#6-các-runtime-đã-deprecated)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách Lambda deprecate các runtime, chuyện gì xảy ra với các Lambda Event Function dùng runtime đã deprecated, và cách nhận thông báo về các đợt deprecation sắp tới.

> **Lưu ý**
>
> Chủ đề này áp dụng cho Lambda-managed runtime. Nếu function của bạn dùng [customer-managed runtime](03-06-00-runtimes-customer-managed.md), runtime publisher đặt lịch deprecation, và Lambda không gửi thông báo deprecation cho nó. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

## 1. Chính sách deprecation của runtime

**📘 Theo docs AWS**

Các Lambda runtime dành cho file nén .zip kết hợp một hệ điều hành, một ngôn ngữ lập trình và các thư viện phần mềm. Những thành phần này nhận các bản cập nhật bảo trì và bảo mật. Lambda deprecate một runtime khi bất kỳ thành phần chính nào hết giai đoạn long-term support (LTS) của cộng đồng và không còn bản cập nhật bảo mật. Thành phần này thường là language runtime. Trong một số trường hợp, Lambda deprecate runtime vì hệ điều hành (OS) hết LTS.

Sau khi một runtime bị deprecated, chúng tôi có thể không còn áp dụng bản vá bảo mật hay bản cập nhật cho runtime đó, và các function dùng runtime đó không còn được hỗ trợ kỹ thuật. Các runtime deprecated này được cung cấp "nguyên trạng", không có bất kỳ bảo đảm nào, và có thể chứa bug, lỗi, khiếm khuyết hoặc lỗ hổng khác.

Để tìm hiểu thêm về quản lý việc nâng cấp và deprecation runtime, xem các phần sau và bài [Managing AWS Lambda runtime upgrades](https://aws.amazon.com/blogs/compute/managing-aws-lambda-runtime-upgrades/) trên *AWS Compute Blog*.

> **Quan trọng**
>
> Đôi khi Lambda trì hoãn việc deprecate một Lambda runtime trong một khoảng thời gian giới hạn sau ngày hết hỗ trợ của phiên bản ngôn ngữ mà runtime đó hỗ trợ. Trong khoảng thời gian này, Lambda chỉ áp dụng bản vá bảo mật cho OS của runtime. Lambda không áp dụng bản vá bảo mật cho language runtime sau khi chúng tới ngày hết hỗ trợ.

## 2. Shared responsibility model

**📘 Theo docs AWS**

Lambda tuyển chọn và publish các bản cập nhật bảo mật cho mọi managed runtime và container base image được hỗ trợ. Theo mặc định, Lambda tự động áp dụng các bản cập nhật này cho function dùng managed runtime. Nếu bạn đã đổi thiết lập cập nhật runtime tự động mặc định, xem [shared responsibility model của runtime management control](03-05-01-01-runtime-management-configure-settings.md). Với function deploy bằng container image, bạn chịu trách nhiệm về các bản cập nhật. Hãy build lại container image của function từ base image mới nhất, rồi deploy lại.

Khi một runtime bị deprecated, trách nhiệm của Lambda trong việc cập nhật managed runtime và container base image chấm dứt. Bạn chịu trách nhiệm nâng cấp function lên runtime hoặc base image được hỗ trợ.

Trong mọi trường hợp, bạn chịu trách nhiệm áp dụng các bản cập nhật cho code function, gồm cả dependency. Bảng sau tóm tắt trách nhiệm của bạn theo shared responsibility model.

| Giai đoạn vòng đời runtime | Trách nhiệm của Lambda | Trách nhiệm của bạn |
| --- | --- | --- |
| Managed runtime đang được hỗ trợ | Cung cấp bản cập nhật runtime thường xuyên, gồm bản vá bảo mật và các cập nhật khác.<br />Mặc định tự động áp dụng bản cập nhật runtime (xem [Runtime update modes](03-05-01-00-runtimes-update.md) để biết các hành vi khác mặc định). | Cập nhật code function, gồm cả dependency, để xử lý mọi lỗ hổng bảo mật. |
| Container image đang được hỗ trợ | Cung cấp bản cập nhật thường xuyên cho container base image, gồm bản vá bảo mật và các cập nhật khác. | Cập nhật code function, gồm cả dependency, để xử lý mọi lỗ hổng bảo mật.<br />Thường xuyên build lại và deploy lại container image bằng base image mới nhất. |
| Managed runtime sắp deprecated | Thông báo cho khách hàng trước khi runtime bị deprecated qua tài liệu, Health Dashboard, email và Trusted Advisor.<br />Trách nhiệm cập nhật runtime chấm dứt khi deprecation. | Theo dõi tài liệu Lambda, Health Dashboard, email hoặc Trusted Advisor để biết thông tin về runtime deprecation.<br />Nâng cấp function lên runtime được hỗ trợ trước khi runtime cũ bị deprecated. |
| Container image sắp deprecated | Không có thông báo deprecation cho function dùng container image.<br />Trách nhiệm cập nhật container base image chấm dứt khi deprecation. | Nắm lịch deprecation và nâng cấp function lên base image được hỗ trợ trước khi image cũ bị deprecated. |

**💡 Giải thích thêm**

Nếu bạn deploy bằng container image, AWS **không** gửi thông báo deprecation. Bạn phải tự theo dõi lịch.

## 3. Dùng runtime sau khi deprecated

**📘 Theo docs AWS**

Sau khi một runtime bị deprecated, chúng tôi có thể không còn áp dụng bản vá bảo mật hay bản cập nhật cho runtime đó, và các function dùng runtime đó không còn được hỗ trợ kỹ thuật. Bạn có thể tiếp tục gọi function vô thời hạn. Tuy nhiên, chúng tôi đặc biệt khuyến nghị bạn chuyển sang runtime được hỗ trợ. Các runtime deprecated được cung cấp "nguyên trạng", không có bất kỳ bảo đảm nào, và có thể chứa bug, lỗi, khiếm khuyết hoặc lỗ hổng khác. Function dùng runtime deprecated cũng có thể bị giảm hiệu năng hoặc gặp sự cố khác, như certificate hết hạn, khiến chúng ngừng hoạt động đúng.

Bạn có thể cập nhật function để dùng runtime mới hơn được hỗ trợ vào bất kỳ lúc nào sau khi runtime bị deprecated. Chúng tôi khuyến nghị test function với runtime mới trước khi áp dụng thay đổi ở môi trường production. Bạn sẽ không thể quay lại runtime deprecated sau khi việc cập nhật function bị chặn. Chúng tôi khuyến nghị dùng function [version](03-07-15-configuration-versions.md) và [alias](03-07-14-00-configuration-aliases.md) để deploy an toàn và có thể roll back.

Nếu bạn không thể chuyển function trước khi runtime bị deprecated, bạn có thể kéo dài hỗ trợ bằng cách tạo một [customer-managed runtime](03-06-00-runtimes-customer-managed.md) cho phiên bản ngôn ngữ đó. Khi đó bạn kiểm soát việc vá và lịch deprecation của runtime. Sau khi Lambda deprecate một runtime, Lambda không còn cập nhật base image tương ứng, nên bạn chịu trách nhiệm vá mọi thành phần của runtime, gồm cả language runtime. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).

Bảng sau mô tả theo trình tự thời gian những gì xảy ra khi một runtime bị deprecated:

| Giai đoạn vòng đời runtime | Khi nào | Chuyện gì xảy ra |
| --- | --- | --- |
| Thời gian báo trước deprecation | Ít nhất 180 ngày trước deprecation | • Chúng tôi gửi thông báo qua email và Health Dashboard tới các tài khoản có function dùng runtime này ở version `$LATEST`.<br />• Các function bị ảnh hưởng cũng được liệt kê trong [tab Scheduled changes của Health Dashboard](https://docs.aws.amazon.com/health/latest/ug/aws-health-account-views.html) và [mục kiểm tra deprecated runtimes của AWS Trusted Advisor](https://docs.aws.amazon.com/awssupport/latest/user/security-checks.html#aws-lambda-functions-deprecated-runtimes). |
| Deprecation | Ngày deprecation | • Chúng tôi có thể không còn áp dụng bản cập nhật bảo mật hay cập nhật khác.<br />• Function không còn được hỗ trợ kỹ thuật.<br />• Bạn không còn tạo hoặc cập nhật được function dùng runtime deprecated trong Lambda console. Bạn vẫn có thể tạo và cập nhật function qua AWS CLI, AWS SAM hoặc CloudFormation. |
| Chặn tạo function | Ít nhất 30 ngày sau deprecation | • Lambda bắt đầu chặn việc tạo function mới.<br />• Bạn vẫn có thể cập nhật code và cấu hình của function hiện có qua AWS CLI, AWS SAM hoặc CloudFormation. |
| Chặn cập nhật function | Ít nhất 60 ngày sau deprecation | • Lambda bắt đầu chặn việc cập nhật code và cấu hình của function hiện có.<br />• Bạn vẫn có thể nâng cấp cấu hình function lên runtime được hỗ trợ. Tuy nhiên, việc roll back về runtime deprecated có thể bị chặn. |

> **Lưu ý**
>
> Với một số runtime, chúng tôi lùi ngày chặn tạo function và chặn cập nhật function ra xa hơn mốc 30 và 60 ngày thông thường sau deprecation. Chúng tôi thay đổi như vậy theo phản hồi của khách hàng. Thay đổi này cho bạn thêm thời gian để nâng cấp function. Xem các bảng trong [Supported runtimes](03-05-00-lambda-runtimes.md) và [mục 6](#6-các-runtime-đã-deprecated) để biết ngày của runtime bạn dùng. Lambda sẽ không bắt đầu chặn việc tạo hay cập nhật function trước các ngày ghi trong những bảng này.

**💡 Giải thích thêm**

Function dùng runtime deprecated **không bị tắt**. Bạn mất dần các quyền theo thứ tự: hỗ trợ và bản vá → tạo function mới → cập nhật function cũ. Còn gọi function thì vẫn được vô thời hạn.

## 4. Nhận thông báo về runtime deprecation

**📘 Theo docs AWS**

Khi một runtime gần tới ngày deprecation, Lambda gửi email cảnh báo cho bạn nếu có function trong tài khoản AWS dùng runtime đó. Thông báo cũng hiển thị trong Health Dashboard và AWS Trusted Advisor.

- **Nhận thông báo qua email:**

  Lambda gửi email cảnh báo ít nhất **180 ngày** trước khi một runtime bị deprecated. Email này liệt kê các version $LATEST của mọi function dùng runtime đó. Để xem danh sách đầy đủ các function version bị ảnh hưởng, dùng Trusted Advisor hoặc xem [mục 5](#5-lấy-dữ-liệu-về-các-event-function-dùng-runtime-deprecated).

  Lambda gửi email thông báo tới primary account contact của tài khoản AWS. Để biết cách xem hoặc cập nhật địa chỉ email trong tài khoản, xem [Updating contact information](https://docs.aws.amazon.com/accounts/latest/reference/manage-acct-update-contact.html) trong *AWS General Reference*.

- **Nhận thông báo qua Health Dashboard:**

  Health Dashboard hiển thị thông báo ít nhất **180 ngày** trước khi một runtime bị deprecated. Thông báo xuất hiện trên trang **Your account health**, trong [Other notifications](https://health.aws.amazon.com/health/home#/account/dashboard/other-notifications). Tab **Affected resources** của thông báo liệt kê các version $LATEST của mọi function dùng runtime đó.

  > **Lưu ý**
  >
  > Để xem danh sách đầy đủ và cập nhật các function version bị ảnh hưởng, dùng Trusted Advisor hoặc xem [mục 5](#5-lấy-dữ-liệu-về-các-event-function-dùng-runtime-deprecated).

  Thông báo trong Health Dashboard hết hạn 90 ngày sau khi runtime bị ảnh hưởng deprecated.

- **Dùng AWS Trusted Advisor**

  Trusted Advisor hiển thị thông báo ít nhất **180 ngày** trước khi một runtime bị deprecated. Thông báo xuất hiện trên trang [Security](https://console.aws.amazon.com/trustedadvisor/home#/category/security). Danh sách các function bị ảnh hưởng hiển thị trong **AWS Lambda Functions Using Deprecated Runtimes**. Danh sách này cho thấy cả version $LATEST lẫn các version đã publish, và tự động cập nhật theo trạng thái hiện tại của function.

  Bạn có thể bật email thông báo hằng tuần từ Trusted Advisor trong trang [Preferences](https://console.aws.amazon.com/trustedadvisor/home?#/preferences) của Trusted Advisor console.

**💡 Giải thích thêm**

Email và Health Dashboard chỉ liệt kê version `$LATEST`. Nếu bạn có các version đã publish, hãy xem Trusted Advisor, vì chỉ nơi này liệt kê cả hai.

## 5. Lấy dữ liệu về các Event Function dùng runtime deprecated

**📘 Theo docs AWS**

Khi một Lambda runtime sắp deprecated, Lambda cảnh báo bạn qua email và đưa thông báo trong Health Dashboard và Trusted Advisor. Các email và thông báo này liệt kê version $LATEST của các function dùng runtime đó. Để liệt kê mọi Event Function version dùng một runtime cụ thể, bạn có thể dùng AWS Command Line Interface (AWS CLI) hoặc một trong các AWS SDK.

Nếu bạn có số lượng lớn function dùng một runtime sắp bị deprecated, bạn cũng có thể dùng AWS CLI hoặc AWS SDK để ưu tiên cập nhật những function được gọi nhiều nhất.

Xem các phần sau để biết cách dùng AWS CLI và AWS SDK thu thập dữ liệu về các Event Function dùng một runtime cụ thể.

### 5.1 Liệt kê các function version dùng một runtime cụ thể

Để liệt kê mọi version của Lambda Event Function dùng một runtime cụ thể, chạy lệnh AWS CLI sau. Lệnh này không trả về Lambda Web Function. Thay `RUNTIME_IDENTIFIER` bằng tên của runtime sắp bị deprecated và chọn AWS Region của bạn. Để chỉ liệt kê các function version $LATEST, bỏ `--function-version ALL` khỏi lệnh.

```
aws lambda list-functions --function-version ALL --region us-east-1 --output text --query "Functions[?Runtime=='RUNTIME_IDENTIFIER'].FunctionArn" 
```

> **Mẹo**
>
> Lệnh ví dụ liệt kê các function trong Region `us-east-1` của một tài khoản AWS cụ thể. Hãy lặp lại lệnh này cho từng Region mà tài khoản của bạn có function, và cho từng tài khoản AWS của bạn.

Ví dụ này chỉ áp dụng cho Lambda-managed runtime. Function dùng customer-managed runtime có giá trị `Runtime` là `custom`, nên lệnh không trả về chúng. Để tìm function dùng customer-managed runtime, xem [Find functions that use a customer-managed runtime](03-06-03-cmr-using.md).

Bạn cũng có thể liệt kê các Event Function dùng một runtime cụ thể bằng một trong các AWS SDK. Code ví dụ dùng V3 AWS SDK for JavaScript và AWS SDK for Python (Boto3) để trả về danh sách ARN của các function dùng một runtime cụ thể. Code ví dụ cũng trả về CloudWatch log group của từng function trong danh sách. Bạn có thể dùng log group này để tìm ngày function được gọi lần cuối. Xem thêm [mục 5.2](#52-xác-định-function-được-gọi-nhiều-nhất-và-gần-đây-nhất).

*(Bản dịch bỏ code Node.js và Python ở đây. Xem code tại [trang gốc](<https://docs.aws.amazon.com/lambda/latest/dg/runtime-support-policy.html#runtimes-list-deprecated-versions>).)*

Để tìm hiểu thêm về cách dùng AWS SDK để liệt kê function bằng action [ListFunctions](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctions.html), xem [tài liệu SDK](https://aws.amazon.com/developer/tools/) cho ngôn ngữ lập trình bạn chọn.

Bạn cũng có thể dùng tính năng AWS Config Advanced queries để liệt kê mọi Lambda Event Function dùng runtime bị ảnh hưởng. AWS Config không trả về Lambda Web Function. Truy vấn này chỉ trả về version $LATEST của function, nhưng bạn có thể gộp truy vấn để liệt kê function trên mọi Region và nhiều tài khoản AWS bằng một lệnh duy nhất. Tìm hiểu thêm trong [Querying the Current Configuration State of AWS Auto Scaling Resources](https://docs.aws.amazon.com/config/latest/developerguide/querying-AWS-resources.html) trong *AWS Config Developer Guide*.

### 5.2 Xác định function được gọi nhiều nhất và gần đây nhất

Nếu tài khoản AWS của bạn có function dùng một runtime sắp bị deprecated, bạn có thể muốn ưu tiên cập nhật các function được gọi thường xuyên hoặc mới được gọi gần đây.

Nếu chỉ có vài function, bạn có thể dùng CloudWatch Logs console để thu thập thông tin này bằng cách xem log stream của function. Xem thêm [View log data sent to CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html#ViewingLogData).

Để xem số lần function được gọi gần đây, bạn cũng có thể dùng thông tin CloudWatch metric hiển thị trong Lambda console. Để xem thông tin này, làm như sau:

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn function bạn muốn xem thống kê invocation.
3. Chọn tab **Monitor**.
4. Đặt khoảng thời gian bạn muốn xem thống kê bằng bộ chọn khoảng ngày. Các invocation gần đây hiển thị trong khung **Invocations**.

Với các tài khoản có nhiều function hơn, có thể hiệu quả hơn nếu thu thập dữ liệu này bằng chương trình, qua AWS CLI hoặc một trong các AWS SDK, với các API action [DescribeLogStreams](https://docs.aws.amazon.com/AmazonCloudWatchLogs/latest/APIReference/API_DescribeLogStreams.html) và [GetMetricStatistics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/API_GetMetricStatistics.html).

Các ví dụ trong trang gốc cung cấp đoạn code dùng V3 AWS SDK for JavaScript và AWS SDK for Python (Boto3) để xác định ngày gọi cuối cùng của một function cụ thể, và để xác định số lần gọi của một function cụ thể trong 14 ngày qua.

*(Bản dịch bỏ code Node.js và Python tìm thời điểm gọi cuối cùng. Xem code tại [trang gốc](<https://docs.aws.amazon.com/lambda/latest/dg/runtime-support-policy.html#runtimes-list-deprecated-statistics>).)*

> **Mẹo**
>
> Bạn có thể tìm tên log group của function bằng API operation [ListFunctions](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctions.html). Xem code trong [phần liệt kê function version của trang gốc](<https://docs.aws.amazon.com/lambda/latest/dg/runtime-support-policy.html#runtimes-list-deprecated-versions>) để có ví dụ cách làm.

*(Bản dịch bỏ code Node.js và Python đếm số lần gọi trong 14 ngày qua. Xem code tại [trang gốc](<https://docs.aws.amazon.com/lambda/latest/dg/runtime-support-policy.html#runtimes-list-deprecated-statistics>).)*

**💡 Giải thích thêm**

- Link "Querying the Current Configuration State of AWS **Auto Scaling** Resources" là tên docs gốc ghi. URL của nó trỏ tới trang truy vấn tài nguyên AWS nói chung của AWS Config.
- Ý tưởng của hai nhóm code đã lược: `DescribeLogStreams` cho biết function chạy lần cuối khi nào, `GetMetricStatistics` cho biết nó chạy bao nhiêu lần.

## 6. Các runtime đã deprecated

**📘 Theo docs AWS**

Các runtime sau đã hết hỗ trợ:

| Tên | Identifier | Hệ điều hành | Ngày deprecation | Chặn tạo function | Chặn cập nhật function |
| --- | --- | --- | --- | --- | --- |
| .NET 8 | `dotnet8` | Amazon Linux 2023 | 10/11/2026 | 29/07/2027 | 31/08/2027 |
| .NET 9 (container only) | `dotnet9` | Amazon Linux 2023 | 10/11/2026 | N/A | N/A |
| Python 3.10 | `python3.10` | Amazon Linux 2 | 31/10/2026 | 29/07/2027 | 31/08/2027 |
| OS-only Runtime | `provided.al2` | Amazon Linux 2 | 31/07/2026 | 29/07/2027 | 31/08/2027 |
| Node.js 20 | `nodejs20.x` | Amazon Linux 2023 | 30/04/2026 | 29/07/2027 | 31/08/2027 |
| Ruby 3.2 | `ruby3.2` | Amazon Linux 2 | 31/03/2026 | 29/07/2027 | 31/08/2027 |
| Python 3.9 | `python3.9` | Amazon Linux 2 | 15/12/2025 | 29/07/2027 | 31/08/2027 |
| Node.js 18 | `nodejs18.x` | Amazon Linux 2 | 01/09/2025 | 29/07/2027 | 31/08/2027 |
| .NET 6 | `dotnet6` | Amazon Linux 2 | 20/12/2024 | 29/07/2027 | 31/08/2027 |
| Python 3.8 | `python3.8` | Amazon Linux 2 | 14/10/2024 | 29/07/2027 | 31/08/2027 |
| Node.js 16 | `nodejs16.x` | Amazon Linux 2 | 12/06/2024 | 29/07/2027 | 31/08/2027 |
| .NET 7 (container only) | `dotnet7` | Amazon Linux 2 | 14/05/2024 | N/A | N/A |
| Java 8 | `java8` | Amazon Linux | 08/01/2024 | 08/02/2024 | 31/08/2027 |
| Go 1.x | `go1.x` | Amazon Linux | 08/01/2024 | 08/02/2024 | 31/08/2027 |
| OS-only Runtime | `provided` | Amazon Linux | 08/01/2024 | 08/02/2024 | 31/08/2027 |
| Ruby 2.7 | `ruby2.7` | Amazon Linux 2 | 07/12/2023 | 09/01/2024 | 31/08/2027 |
| Node.js 14 | `nodejs14.x` | Amazon Linux 2 | 04/12/2023 | 09/01/2024 | 31/08/2027 |
| Python 3.7 | `python3.7` | Amazon Linux | 04/12/2023 | 09/01/2024 | 31/08/2027 |
| .NET Core 3.1 | `dotnetcore3.1` | Amazon Linux 2 | 03/04/2023 | 03/04/2023 | 03/05/2023 |
| Node.js 12 | `nodejs12.x` | Amazon Linux 2 | 31/03/2023 | 31/03/2023 | 30/04/2023 |
| Python 3.6 | `python3.6` | Amazon Linux | 18/07/2022 | 18/07/2022 | 29/08/2022 |
| .NET 5 (container only) | `dotnet5.0` | Amazon Linux 2 | 10/05/2022 | N/A | N/A |
| .NET Core 2.1 | `dotnetcore2.1` | Amazon Linux | 05/01/2022 | 05/01/2022 | 13/04/2022 |
| Node.js 10 | `nodejs10.x` | Amazon Linux 2 | 30/07/2021 | 30/07/2021 | 14/02/2022 |
| Ruby 2.5 | `ruby2.5` | Amazon Linux | 30/07/2021 | 30/07/2021 | 31/03/2022 |
| Python 2.7 | `python2.7` | Amazon Linux | 15/07/2021 | 15/07/2021 | 30/05/2022 |
| Node.js 8.10 | `nodejs8.10` | Amazon Linux | 06/03/2020 | 04/02/2020 | 06/03/2020 |
| Node.js 4.3 | `nodejs4.3` | Amazon Linux | 05/03/2020 | 03/02/2020 | 05/03/2020 |
| Node.js 4.3 edge | `nodejs4.3-edge` | Amazon Linux | 05/03/2020 | 31/03/2019 | 30/04/2019 |
| Node.js 6.10 | `nodejs6.10` | Amazon Linux | 12/08/2019 | 12/07/2019 | 12/08/2019 |
| .NET Core 1.0 | `dotnetcore1.0` | Amazon Linux | 27/06/2019 | 30/06/2019 | 30/07/2019 |
| .NET Core 2.0 | `dotnetcore2.0` | Amazon Linux | 30/05/2019 | 30/04/2019 | 30/05/2019 |
| Node.js 0.10 | `nodejs` | Amazon Linux | 30/08/2016 | 30/09/2016 | 31/10/2016 |

Trong hầu hết trường hợp, ngày hết vòng đời của một phiên bản ngôn ngữ hoặc hệ điều hành được biết trước từ lâu. Các link sau cho biết lịch hết vòng đời của từng ngôn ngữ mà Lambda hỗ trợ dưới dạng managed runtime.

**Chính sách hỗ trợ ngôn ngữ và framework**

- **Node.js** – [github.com](https://github.com/nodejs/Release#release-schedule)
- **Python** – [devguide.python.org](https://devguide.python.org/versions/#versions)
- **Ruby** – [www.ruby-lang.org](https://www.ruby-lang.org/en/downloads/branches/)
- **Java** – [www.oracle.com](https://www.oracle.com/java/technologies/java-se-support-roadmap.html) và [Corretto FAQs](https://aws.amazon.com/corretto/faqs/)
- **Go** – [golang.org](https://golang.org/doc/devel/release.html)
- **.NET** – [dotnet.microsoft.com](https://dotnet.microsoft.com/platform/support/policy/dotnet-core)

**💡 Giải thích thêm**

Trong bảng, runtime Java duy nhất đã deprecated là `java8`, bản chạy trên Amazon Linux đời đầu.
