# Lambda quotas

> Nguồn: **AWS Lambda Developer Guide — Lambda quotas**
> <https://docs.aws.amazon.com/lambda/latest/dg/gettingstarted-limits.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Compute và lưu trữ](#1-compute-và-lưu-trữ)
2. [Cấu hình, deploy và thực thi function](#2-cấu-hình-deploy-và-thực-thi-function)
3. [Lambda API request](#3-lambda-api-request)
4. [Durable function](#4-durable-function)
5. [Lambda MicroVMs](#5-lambda-microvms)
   - [5.1. Compute và lưu trữ](#51-compute-và-lưu-trữ)
   - [5.2. Image và phiên bản](#52-image-và-phiên-bản)
   - [5.3. Thông lượng mỗi MicroVM](#53-thông-lượng-mỗi-microvm)
   - [5.4. Giới hạn tốc độ API](#54-giới-hạn-tốc-độ-api)
6. [Lambda Web Functions](#6-lambda-web-functions)
   - [6.1. Quota của Web Function, revision và execution environment](#61-quota-của-web-function-revision-và-execution-environment)
   - [6.2. Quota của endpoint](#62-quota-của-endpoint)
   - [6.3. Quota của account](#63-quota-của-account)
   - [6.4. Ràng buộc về mạng](#64-ràng-buộc-về-mạng)
7. [Customer-managed runtime](#7-customer-managed-runtime)
8. [Các dịch vụ khác](#8-các-dịch-vụ-khác)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
>
> Các AWS account mới có quota concurrency và bộ nhớ thấp hơn cho Lambda Functions và Lambda MicroVMs, và có quota vCPU và tốc độ request thấp hơn cho Lambda Web Functions. AWS tự động tăng các quota này dựa trên mức sử dụng của bạn.

AWS Lambda được thiết kế để scale nhanh nhằm đáp ứng nhu cầu, cho phép function của bạn scale lên để phục vụ traffic trong ứng dụng. Lambda được thiết kế cho các tác vụ tính toán ngắn, không giữ hoặc phụ thuộc vào state giữa các lần invoke. Code có thể chạy tối đa 30 phút trong một lần invoke (tối đa 90 phút với các function Lambda Managed Instances được invoke bất đồng bộ hoặc qua bất kỳ event source mapping nào trừ Amazon MQ và Amazon DocumentDB), và một function có thể dùng tối đa 10.240 MB bộ nhớ.

Điều quan trọng là hiểu các guardrail được đặt ra để bảo vệ account của bạn và workload của các khách hàng khác. Service quota tồn tại trong mọi dịch vụ AWS và gồm các giới hạn cứng (hard limit), bạn không thể thay đổi, và các giới hạn mềm (soft limit), bạn có thể yêu cầu tăng. Theo mặc định, mọi account mới được gán một hồ sơ quota cho phép khám phá các dịch vụ AWS.

Để xem các quota áp dụng cho account của bạn, đi tới [Service Quotas dashboard](https://console.aws.amazon.com/servicequotas/home). Tại đây, bạn có thể xem service quota, yêu cầu tăng quota, và xem mức sử dụng hiện tại. Từ đây, bạn có thể đi sâu vào một dịch vụ AWS cụ thể, như Lambda:

![Service Quotas console hiển thị các quota của Lambda cùng mức sử dụng hiện tại.](https://docs.aws.amazon.com/lambda/latest/dg/images/application-design-figure-1.png)

Các phần sau liệt kê các quota và giới hạn mặc định trong Lambda theo danh mục.

**💡 Giải thích thêm**

Những con số hay gặp nhất khi viết Event Function bằng Java:

| Giới hạn | Giá trị | Tăng được không |
| --- | --- | --- |
| Concurrency mỗi Region | 1.000 | Có |
| Timeout | 30 phút | Không |
| Bộ nhớ | 128 MB đến 10.240 MB | Không |
| Payload đồng bộ | 6 MB mỗi chiều | Không |
| Payload bất đồng bộ | 1 MB | Không |
| Gói deploy sau giải nén, tính cả layer | 250 MB | Không |
| Container image | 10 GB | Không |
| Environment variable | 4 KB tổng cộng | Không |
| Số layer | 5 | Không |

Account mới có thể có concurrency thấp hơn 1.000. Hãy xem con số thật trong Service Quotas.

## 1. Compute và lưu trữ

**📘 Theo docs AWS**

Lambda đặt quota cho lượng tài nguyên compute và lưu trữ mà bạn có thể dùng để chạy và lưu function. Quota về số lần thực thi đồng thời và lưu trữ áp dụng theo từng AWS Region. Quota về elastic network interface (ENI) áp dụng theo từng virtual private cloud (VPC), bất kể Region. Các quota sau có thể được tăng từ giá trị mặc định. Để biết thêm thông tin, xem [Requesting a quota increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*.

| Tài nguyên | Quota mặc định | Có thể tăng tới |
| --- | --- | --- |
| Số lần thực thi đồng thời | 1.000 | Hàng chục nghìn |
| Lưu trữ cho các function đã upload (.zip file archive) và layer dùng lưu trữ do Lambda quản lý. Mỗi phiên bản function và phiên bản layer đều tiêu thụ dung lượng.<br>Để tránh giới hạn lưu trữ, bạn có thể cấu hình function và layer dùng [self-managed S3 code storage](../03%20-%20Event%20Functions/03-07-03-configuration-self-managed-storage.md).<br>Để xem các thực hành tốt nhất về quản lý lưu trữ code, xem [Monitoring Lambda code storage](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/code-storage) trên Serverless Land. | 300 GB (đã giải nén) | Không thể tăng. Dùng [self-managed S3 code storage](../03%20-%20Event%20Functions/03-07-03-configuration-self-managed-storage.md) để lưu trữ vượt quá giới hạn này. |
| Lưu trữ cho các function được định nghĩa dưới dạng container image. Các image này được lưu trong Amazon ECR. | Xem [Amazon ECR service quotas](https://docs.aws.amazon.com/AmazonECR/latest/userguide/service-quotas.html). | |
| [Elastic network interface mỗi virtual private cloud (VPC)](../03%20-%20Event%20Functions/03-07-09-configuration-vpc.md). Quota này được dùng chung với các dịch vụ khác, như Amazon Elastic File System (Amazon EFS). Xem [Amazon VPC quotas](https://docs.aws.amazon.com/vpc/latest/userguide/amazon-vpc-limits.html). | 3.000 | Hàng nghìn |

Để biết chi tiết về concurrency và cách Lambda scale concurrency của function theo traffic, xem [Understanding Lambda Event Function scaling](../03%20-%20Event%20Functions/03-09-00-lambda-concurrency.md).

**💡 Giải thích thêm**

Concurrency không phải là số request mỗi giây. Cách ước lượng:

> concurrency cần = số request mỗi giây × thời gian xử lý trung bình (giây)

Ví dụ 500 request mỗi giây, mỗi request mất 0,2 giây, cần khoảng 100 concurrency.

1.000 concurrency là dùng chung cho **mọi function** trong cùng Region của account, không phải cho từng function.

## 2. Cấu hình, deploy và thực thi function

**📘 Theo docs AWS**

Các quota sau áp dụng cho việc cấu hình, deploy và thực thi function. Trừ khi có ghi chú, chúng không thể thay đổi.

> **Lưu ý**
>
> Tài liệu Lambda, thông báo log và console dùng viết tắt MB (thay vì MiB) để chỉ 1.024 KB.

| Tài nguyên | Quota |
| --- | --- |
| [Cấp phát bộ nhớ](../03%20-%20Event%20Functions/03-07-04-configuration-memory.md) của function | 128 MB đến 10.240 MB, theo bước 1 MB.<br>**Lưu ý:** Lambda cấp phát sức mạnh CPU tỷ lệ với lượng bộ nhớ được cấu hình. Bạn có thể tăng hoặc giảm bộ nhớ và sức mạnh CPU cấp cho function bằng cài đặt **Memory (MB)**. Ở mức 1.769 MB, một function có tương đương một vCPU. |
| Timeout của function | 1.800 giây (30 phút). Với các function dùng AWS Lambda Managed Instances, các lần invoke bất đồng bộ và các lần invoke qua event source mapping (trừ Amazon MQ và Amazon DocumentDB) hỗ trợ giá trị tối đa 5.400 giây (90 phút). |
| [Environment variable](../03%20-%20Event%20Functions/03-07-08-00-configuration-envvars.md) của function | 4 KB, tính tổng cho mọi environment variable của function |
| [Resource-based policy](../03%20-%20Event%20Functions/03-23-02-02-00-access-control-resource-based.md) của function | 20 KB |
| [Layer](../03%20-%20Event%20Functions/03-16-00-chapter-layers.md) của function | 5 layer |
| [Giới hạn tốc độ scale concurrency](../03%20-%20Event%20Functions/03-09-03-scaling-behavior.md) của function | Với mỗi function, 1.000 execution environment mỗi 10 giây |
| [Payload khi invoke](../03%20-%20Event%20Functions/03-08-00-lambda-invocation.md) (request và response) | 6 MB cho mỗi request và mỗi response (đồng bộ)<br>200 MB cho mỗi [streamed response](../03%20-%20Event%20Functions/03-07-17-00-configuration-response-streaming.md) (đồng bộ)<br>1 MB (bất đồng bộ)<br>1 MB cho tổng kích thước cộng gộp của dòng request và các giá trị header |
| Băng thông cho [streamed response](../03%20-%20Event%20Functions/03-07-17-00-configuration-response-streaming.md) | Không giới hạn cho 6 MB đầu tiên của response<br>Với response lớn hơn 6 MB, 2 MBps cho phần còn lại của response |
| Băng thông mạng mỗi execution environment | 625 Mbps. Với các function không gắn vào VPC, bạn có thể yêu cầu tăng qua [Service Quotas console](https://console.aws.amazon.com/servicequotas/home/services/lambda/quotas). Sau khi được duyệt, băng thông mạng scale tỷ lệ với bộ nhớ, bắt đầu từ 2.048 MB bộ nhớ và đạt tối đa 3.000 Mbps ở 10.240 MB. |
| Kích thước [deployment package (.zip file archive)](../03%20-%20Event%20Functions/03-07-01-00-configuration-function-zip.md) | 50 MB (đã nén, khi upload qua Lambda API hoặc SDK). Upload các file lớn hơn bằng Amazon S3.<br>50 MB (khi upload qua Lambda console)<br>250 MB là kích thước tối đa của nội dung một deployment package, gồm cả layer và custom runtime (đã giải nén) |
| Kích thước cài đặt container image | 16 KB |
| Kích thước code package dạng [container image](../03%20-%20Event%20Functions/03-07-02-images-create.md) | 10 GB (kích thước image chưa nén tối đa, gồm mọi layer) |
| Test event (trình soạn thảo trong console) | 10 |
| Lưu trữ thư mục `/tmp` | Từ 512 MB đến 10.240 MB, theo bước 1 MB |
| File descriptor | 1.024. Lambda Managed Instances dùng giới hạn file descriptor cao hơn là 4.096. Để biết thêm thông tin, xem [Understanding the Lambda Managed Instances execution environment](../03%20-%20Event%20Functions/03-15-02-06-lambda-managed-instances-execution-environment.md). |
| Process/thread khi thực thi | 1.024. Lambda Managed Instances dùng giới hạn process và thread mặc định từ [Bottlerocket](https://aws.amazon.com/bottlerocket/). Để biết thêm thông tin, xem [Understanding the Lambda Managed Instances execution environment](../03%20-%20Event%20Functions/03-15-02-06-lambda-managed-instances-execution-environment.md). |

**💡 Giải thích thêm**

Những giới hạn mà dự án Java dễ chạm tới:

| Giới hạn | Thường gặp khi | Cách xử lý |
| --- | --- | --- |
| 250 MB đã giải nén | Fat jar kéo theo nhiều thư viện | Chỉ thêm các module cần dùng, hoặc chuyển sang container image (10 GB) |
| 6 MB payload | Trả file lớn trong response | Lưu file lên S3 rồi trả về URL, hoặc dùng response streaming |
| CPU tỷ lệ với bộ nhớ | Cold start chậm dù heap còn trống | Tăng bộ nhớ để có thêm CPU |
| 1.024 file descriptor | Tạo client hoặc connection mới trong mỗi lần gọi | Tạo một lần ở field của class rồi dùng lại |

## 3. Lambda API request

**📘 Theo docs AWS**

Các quota sau gắn với Lambda API request.

| Tài nguyên | Quota |
| --- | --- |
| Request invoke mỗi function mỗi Region (đồng bộ) | Mỗi instance của execution environment có thể phục vụ tối đa 10 request mỗi giây. Nói cách khác, tổng giới hạn invoke bằng 10 lần giới hạn concurrency của bạn. Xem [Understanding Lambda Event Function scaling](../03%20-%20Event%20Functions/03-09-00-lambda-concurrency.md). |
| Request invoke mỗi function mỗi Region (bất đồng bộ) | Mỗi instance của execution environment có thể phục vụ số request không giới hạn. Nói cách khác, tổng giới hạn invoke chỉ dựa trên concurrency có sẵn cho function. Xem [Understanding Lambda Event Function scaling](../03%20-%20Event%20Functions/03-09-00-lambda-concurrency.md). |
| Request invoke mỗi phiên bản hoặc alias của function (request mỗi giây) | 10 x [provisioned concurrency](../03%20-%20Event%20Functions/03-09-01-configuration-concurrency.md) được cấp phát. Quota này chỉ áp dụng cho các function dùng provisioned concurrency. |
| API request [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html) | 100 request mỗi giây. Không thể tăng. |
| API request [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html) | 15 request mỗi giây. Không thể tăng. |
| Các control plane API request còn lại (không gồm request invoke, GetFunction và GetPolicy) | 15 request mỗi giây tính trên mọi API (không phải 15 request mỗi giây cho mỗi API). Không thể tăng. |

**💡 Giải thích thêm**

Giới hạn 10 request mỗi giây cho mỗi environment chỉ đáng chú ý khi function chạy **dưới 100 ms**. Ví dụ function chạy 20 ms: tính theo thời gian, một environment làm được 50 request mỗi giây, nhưng Lambda chỉ cho 10. Với 1.000 concurrency, trần là 10.000 request mỗi giây.

*Control plane API* là các API quản lý, như tạo hoặc cập nhật function. Pipeline deploy rất nhiều function cùng lúc có thể chạm giới hạn 15 request mỗi giây.

## 4. Durable function

**📘 Theo docs AWS**

Các quota sau áp dụng cho [durable function](../03%20-%20Event%20Functions/03-12-00-durable-functions.md). Quota áp dụng theo từng AWS Region. Giá trị mặc định cao hơn áp dụng ở US East (N. Virginia), US West (Oregon) và Europe (Ireland), như ghi trong bảng. Trừ khi có ghi chú, các quota này có thể được tăng. Để biết thêm thông tin, xem [Requesting a quota increase](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html) trong *Service Quotas User Guide*.

| Tài nguyên | Quota mặc định |
| --- | --- |
| Số durable execution đang chạy tối đa | 5.000.000 mỗi Region.<br>10.000.000 ở US East (N. Virginia), US West (Oregon) và Europe (Ireland).<br>Các execution ở trạng thái `RUNNING`, `PAUSING` và `PAUSED` được tính vào quota này.<br>Đây là giới hạn mềm có thể được tăng. |
| Số durable operation tối đa mỗi durable execution | 30.000<br>Không thể tăng. Để biết thêm thông tin, xem [Available durable operations](../03%20-%20Event%20Functions/03-12-08-00-durable-execution-sdk.md). |
| Dung lượng durable execution được ghi, tính bằng megabyte | 100 MB<br>Không thể tăng. Kích thước payload tích lũy được durable function lưu trong mỗi execution. Để biết thêm thông tin, xem [persisted data per durable operation](../03%20-%20Event%20Functions/03-12-08-00-durable-execution-sdk.md). |
| Số job `StopDurableExecutionsByFunction` đang hoạt động tối đa | 5 mỗi account mỗi Region.<br>Các job ở trạng thái `IN_PROGRESS` và `CANCELLING`, gồm cả dry run, được tính vào quota này. Để biết thêm thông tin, xem [Stop job limits](../03%20-%20Event%20Functions/03-12-10-01-01-durable-execution-jobs-stop.md).<br>Không thể tăng. |
| Thời lượng tối đa của một job `StopDurableExecutionsByFunction` | 12 giờ<br>Không thể tăng. |
| Số request pause và resume tối đa mỗi durable execution | 1.000<br>Không thể tăng. Mọi request pause và resume đều được tính vào quota này, gồm cả các request không thay đổi trạng thái của execution. Sau khi một execution đạt quota, bạn không thể pause nó nữa, nhưng vẫn có thể resume nếu nó đang bị pause. Để biết thêm thông tin, xem [Pausing and resuming durable executions](../03%20-%20Event%20Functions/03-12-10-02-durable-pause-resume.md). |
| Kích thước payload tối đa mỗi durable operation | 1 MB<br>Không thể tăng. Áp dụng cho payload của checkpoint và callback. |
| Tốc độ invoke function để khởi tạo durable execution | 3.000 request mỗi giây.<br>6.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [CancelDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_CancelDurableExecutionJob.html) | 1 request mỗi giây.<br>Không thể tăng. |
| API request [CheckpointDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_CheckpointDurableExecution.html) | 10.000 request mỗi giây.<br>20.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [DeleteDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteDurableExecution.html) | 300 request mỗi giây.<br>600 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [GetDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecution.html) | 300 request mỗi giây.<br>600 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [GetDurableExecutionHistory](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionHistory.html) | 150 request mỗi giây.<br>300 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [GetDurableExecutionJob](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionJob.html) | 20 request mỗi giây.<br>Không thể tăng. |
| API request [GetDurableExecutionState](https://docs.aws.amazon.com/lambda/latest/api/API_GetDurableExecutionState.html) | 10.000 request mỗi giây.<br>20.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [ListDurableExecutionJobs](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionJobs.html) | 20 request mỗi giây.<br>Không thể tăng. |
| API request [ListDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_ListDurableExecutionsByFunction.html) | 150 request mỗi giây.<br>300 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [PauseDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_PauseDurableExecution.html) | 300 request mỗi giây.<br>600 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [ResumeDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_ResumeDurableExecution.html) | 300 request mỗi giây.<br>600 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [SendDurableExecutionCallbackFailure](https://docs.aws.amazon.com/lambda/latest/api/API_SendDurableExecutionCallbackFailure.html) | 3.000 request mỗi giây.<br>6.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [SendDurableExecutionCallbackHeartbeat](https://docs.aws.amazon.com/lambda/latest/api/API_SendDurableExecutionCallbackHeartbeat.html) | 3.000 request mỗi giây.<br>6.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [SendDurableExecutionCallbackSuccess](https://docs.aws.amazon.com/lambda/latest/api/API_SendDurableExecutionCallbackSuccess.html) | 3.000 request mỗi giây.<br>6.000 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [StopDurableExecution](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecution.html) | 300 request mỗi giây.<br>600 request mỗi giây ở US East (N. Virginia), US West (Oregon) và Europe (Ireland). |
| API request [StopDurableExecutionsByFunction](https://docs.aws.amazon.com/lambda/latest/api/API_StopDurableExecutionsByFunction.html) | 1 request mỗi giây.<br>Không thể tăng. |

**💡 Giải thích thêm**

Hai con số cần nhớ khi thiết kế một durable function: tối đa **30.000 operation** và **100 MB dữ liệu** được lưu cho mỗi execution. Cả hai đều không tăng được. Nếu các bước phải truyền dữ liệu lớn cho nhau, hãy lưu dữ liệu trên S3 và chỉ truyền key.

## 5. Lambda MicroVMs

**📘 Theo docs AWS**

Lambda MicroVMs đặt quota cho compute, lưu trữ và API request. Các quota được đánh dấu là điều chỉnh được có thể được tăng qua Service Quotas console.

**Các kiến trúc CPU được hỗ trợ**

Lambda MicroVMs hỗ trợ kiến trúc `x86_64` và `ARM64`.

### 5.1. Compute và lưu trữ

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Bộ nhớ được cấp phát trên mọi MicroVM (mỗi account, mỗi Region) | 800 GB (tức là 400 MicroVM với bộ nhớ cấu hình 2 GB mỗi máy, hoặc 800 MicroVM với bộ nhớ cấu hình 1 GB mỗi máy).<br>2.048 GB ở US East (N. Virginia), US West (Oregon), US East (Ohio), Asia Pacific (Tokyo), Europe (Ireland), Europe (Frankfurt) và Asia Pacific (Sydney) (tức là 1.024 MicroVM với bộ nhớ cấu hình 2 GB mỗi máy, hoặc 2.048 MicroVM với bộ nhớ cấu hình 1 GB mỗi máy).<br>Có thể burst tới bốn lần quota này. | Có |
| Thời lượng thực thi tối đa mỗi MicroVM | 8 giờ (28.800 giây) | Không |

### 5.2. Image và phiên bản

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Số MicroVM image mỗi account mỗi Region | 100 | Có |
| Số phiên bản mỗi MicroVM image | 50 | Có |
| Số image build đồng thời (mỗi account, mỗi Region) | 5<br>10 ở US East (N. Virginia), US West (Oregon), US East (Ohio) và Asia Pacific (Tokyo) | Có |

### 5.3. Thông lượng mỗi MicroVM

| Tài nguyên | Giới hạn | Điều chỉnh được |
| --- | --- | --- |
| Số kết nối đồng thời mỗi MicroVM | Mức sàn 150, cộng 50 cho mỗi vCPU thêm vào, tối đa 600 | Không |
| Request mỗi giây mỗi MicroVM | 40 (4 vCPU / 8 GB), 160 (16 vCPU / 32 GB) | Không |

### 5.4. Giới hạn tốc độ API

| Thao tác API | Tốc độ (TPS) | Burst | Điều chỉnh được |
| --- | --- | --- | --- |
| RunMicrovm | 5 | 5 | Có |
| ResumeMicrovm | 5 | 5 | Có |
| SuspendMicrovm | 2 | 2 | Có |
| TerminateMicrovm | 10 | 10 | Có |
| GetMicrovm | 100 | 100 | Có |
| CreateMicrovmAuthToken | 50 | 50 | Có |
| CreateMicrovmShellAuthToken | 5 | 5 | Có |

> **Lưu ý**
>
> TPS = số giao dịch mỗi giây (transactions per second). Các giới hạn tốc độ này tính theo từng account, từng Region. Retry các request bị throttle bằng exponential backoff có jitter.

## 6. Lambda Web Functions

**📘 Theo docs AWS**

Với AWS Lambda Web Functions, bạn chạy ứng dụng web và API backend dưới dạng HTTP server serverless. Quota là giá trị tối đa cho các tài nguyên và cài đặt của Web Functions. Ví dụ gồm số endpoint mỗi Web Function, bộ nhớ của một execution environment, và số request mỗi giây cho account của bạn. Biết trước các quota này trước khi deploy giúp bạn thiết kế ứng dụng và chọn cài đặt scale của endpoint cho phù hợp. Hầu hết quota có giá trị mặc định phù hợp với workload điển hình và không thể thay đổi. Bạn có thể yêu cầu tăng các quota account điều chỉnh được; các quota này có thể khác nhau theo account.

Quota của Web Function áp dụng ở các phạm vi sau:

- **Mỗi Web Function** – Endpoint và revision.
- **Mỗi endpoint** – Số environment tối đa, giới hạn tốc độ, và số revision chia sẻ traffic.
- **Mỗi revision** – Kích thước deployment package, kích thước environment variable và timeout của request.
- **Mỗi execution environment** – vCPU, bộ nhớ, số request đồng thời, kích thước thư mục `/tmp`, file descriptor, process và thread, và timeout khởi tạo.
- **Mỗi request** – Kích thước request header.
- **Mỗi account, trong từng AWS Region** – Số request mỗi giây và số vCPU Arm64.

> **Lưu ý**
>
> Để xem các giá trị quota account áp dụng cho account của bạn trong một Region, gọi `GetWebAccountSettings`. Để giám sát mức sử dụng so với các quota này, xem [Regional usage and throttling metrics](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-monitoring-metrics.html#web-functions-monitoring-metrics-usage).

### 6.1. Quota của Web Function, revision và execution environment

Bảng sau liệt kê các quota cho mỗi Web Function, revision, execution environment và request.

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Số endpoint mỗi Web Function | 10 | Không |
| Số revision mỗi Web Function | 50 (mục tiêu dọn dẹp tự động). Số lượng có thể tạm thời vượt quá 50. Xem [Revision limits and automatic cleanup](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-revisions.html#web-functions-revisions-limits). | Không |
| Kích thước deployment package | 512 MB (đã giải nén) | Không |
| Kích thước environment variable | 32 KB | Không |
| Kích thước request header | 128 KiB | Không |
| Kích thước thư mục /tmp | 512 MB | Không |
| Số vCPU mỗi execution environment | 2 | Không |
| Bộ nhớ mỗi execution environment | 2 GB | Không |
| Số request đồng thời mỗi environment (maxConcurrencyPerEnvironment) | 64 (khoảng 1–128). Xem [Dynamic per-environment concurrency limit](https://docs.aws.amazon.com/lambda/latest/dg/web-functions-scaling.html#web-functions-scaling-dynamic-concurrency). | Không |
| Timeout của request | 30 giây (khoảng 3–900) | Không |
| Timeout khởi tạo (thời gian để server bắt đầu lắng nghe) | 10 giây | Không |
| Số file descriptor mỗi execution environment | 1.024 | Không |
| Số process và thread mỗi execution environment | 1.024 | Không |

### 6.2. Quota của endpoint

Bảng sau liệt kê các quota của endpoint.

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Số environment tối đa mỗi endpoint (scalingConfig.maxEnvironments) | Tùy chọn. Không được đặt theo mặc định. Giá trị hợp lệ 2–10.000. Được áp dụng ở từng Region. Quota vCPU của account có thể giới hạn endpoint ở số execution environment ít hơn. | Không |
| Giới hạn tốc độ mỗi endpoint (throttleConfig.rateLimit) | Tùy chọn. Không được đặt theo mặc định. Giá trị hợp lệ là 0, 100–1.000 theo bước 100, và 2.000–10.000 theo bước 1.000 request mỗi giây. Lambda áp dụng giới hạn này riêng ở từng Region. Giá trị 0 chặn mọi traffic. Khi không được đặt, quota 10.000 request mỗi giây cho mỗi endpoint được áp dụng. | Không |
| Số revision tối đa mỗi endpoint (trọng số revision) | 2 | Không |
| Khoảng trọng số revision | 1–100 | Không |

### 6.3. Quota của account

Bảng sau liệt kê các quota của account, áp dụng ở từng AWS Region.

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Số request mỗi giây mỗi account | 100.000 | Có |
| Số vCPU Arm64 cho execution environment, mỗi account, mỗi Region | 2.000. Mỗi execution environment dùng 2 vCPU. | Có |

### 6.4. Ràng buộc về mạng

Các ràng buộc sau áp dụng cho mạng của Web Function.

| Mục | Ràng buộc |
| --- | --- |
| Số egress network connector mỗi revision | 0 hoặc 1 |
| Tham chiếu connector | ARN có kèm phiên bản |
| Account và Region của connector | Giống với Web Function |
| Loại tài nguyên compute của connector | Đúng một loại; dùng WebFunction |
| Thay đổi connector của một revision | Tạo một revision mới |
| Số revision được một endpoint định tuyến tới | 1 hoặc 2 |
| Các loại endpoint hỗ trợ egress network connector | Chỉ HomeRegion |
| Deploy tự động | LatestRevision hoặc Disabled với HomeRegion; chỉ Disabled với MultiRegion và PerRegion |
| Loại endpoint và tập Region | Cố định khi tạo endpoint |
| Truy cập trực tiếp ra internet công cộng | Chỉ IPv4 |
| Truy cập endpoint riêng tư bằng AWS PrivateLink | Không có |

**💡 Giải thích thêm**

Web Functions chưa có runtime Java (xem [Lambda Web Function runtimes](../04%20-%20Web%20Functions/04-08-00-web-functions-runtimes.md)), nên bạn có thể bỏ qua phần này.

## 7. Customer-managed runtime

**📘 Theo docs AWS**

Các quota sau áp dụng cho [customer-managed runtime](../03%20-%20Event%20Functions/03-06-00-runtimes-customer-managed.md) ở từng AWS Region của AWS account.

| Tài nguyên | Quota mặc định | Điều chỉnh được |
| --- | --- | --- |
| Runtime | 100 | Có |
| Số phiên bản runtime mỗi runtime | 200 | Có |
| Số alias runtime mỗi runtime | 100 | Có |
| Tốc độ API request ghi của runtime (cộng gộp mọi thao tác API ghi của runtime) | 10 request mỗi giây | Có |
| Tốc độ API request đọc của runtime (cộng gộp mọi thao tác API đọc của runtime) | 100 request mỗi giây | Có |
| Kích thước runtime image | 10 GB (kích thước image chưa nén tối đa, gồm mọi layer) | Không |

Các runtime, phiên bản runtime và alias runtime đã được lên lịch xóa vẫn được tính vào quota của chúng.

## 8. Các dịch vụ khác

**📘 Theo docs AWS**

Quota của các dịch vụ khác, như AWS Identity and Access Management (IAM), Amazon CloudFront (Lambda@Edge) và Amazon Virtual Private Cloud (Amazon VPC), có thể ảnh hưởng tới Lambda function của bạn. Để biết thêm thông tin, xem [AWS service quotas](https://docs.aws.amazon.com/general/latest/gr/aws_service_limits.html) trong *Amazon Web Services General Reference*, và [Invoking Lambda with events from other AWS services](../03%20-%20Event%20Functions/03-11-00-lambda-services.md).

Nhiều ứng dụng có Lambda dùng nhiều dịch vụ AWS. Vì các dịch vụ khác nhau có quota khác nhau cho các tính năng khác nhau, việc quản lý các quota này trên toàn bộ ứng dụng có thể khó khăn. Ví dụ, API Gateway có giới hạn throttle mặc định là 10.000 request mỗi giây, trong khi Lambda có giới hạn concurrency mặc định là 1.000. Vì sự không khớp này, có thể có nhiều request đến từ API Gateway hơn mức Lambda có thể xử lý. Bạn có thể giải quyết điều này bằng cách yêu cầu tăng giới hạn concurrency của Lambda để khớp với mức traffic dự kiến.

Load test ứng dụng giúp bạn giám sát hiệu năng của ứng dụng từ đầu tới cuối trước khi deploy lên production. Trong một lần load test, bạn có thể nhận diện các quota có thể trở thành yếu tố giới hạn cho mức traffic bạn dự kiến và hành động tương ứng.

**💡 Giải thích thêm**

Hai con số trong ví dụ có đơn vị khác nhau: API Gateway tính request **mỗi giây**, Lambda tính request **cùng lúc**. Với 10.000 request mỗi giây:

| Mỗi request mất | Concurrency cần | So với 1.000 |
| --- | --- | --- |
| 0,1 giây | 1.000 | Vừa đủ |
| 0,5 giây | 5.000 | Thiếu, sẽ bị throttle |

Vì vậy, làm function chạy nhanh hơn cũng là một cách để không phải xin tăng quota.
