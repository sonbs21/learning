# Understanding the Lambda execution environment lifecycle

> Nguồn: **AWS Lambda Developer Guide — Understanding the Lambda execution environment lifecycle**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-runtime-environment.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vòng đời của execution environment](#1-vòng-đời-của-execution-environment)
2. [Cold start và độ trễ](#2-cold-start-và-độ-trễ)
3. [Giảm cold start bằng Provisioned Concurrency](#3-giảm-cold-start-bằng-provisioned-concurrency)
4. [Tối ưu static initialization](#4-tối-ưu-static-initialization)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda execution environment chạy các invocation của function tối đa 30 phút, còn durable functions có thể chạy tới một năm. Durable functions có cùng vòng đời cơ bản và bổ sung khả năng quản lý state cho các workflow chạy dài.

Lambda gọi function của bạn trong một execution environment, cung cấp môi trường chạy an toàn và cô lập. Execution environment quản lý các tài nguyên cần để chạy function. Nó cũng hỗ trợ vòng đời cho runtime của function và mọi [external extension](03-17-00-lambda-extensions.md) gắn với function.

**Với Durable Functions, execution environment có thêm các thành phần để:**

- Lưu state giữa các bước
- Quản lý checkpoint
- Điều phối trạng thái chờ
- Theo dõi tiến độ

> **Execution environment của Lambda Managed Instances**
>
> Nếu bạn dùng [Lambda Managed Instances](03-15-02-06-lambda-managed-instances-execution-environment.md), execution environment có những khác biệt quan trọng so với function Lambda (default). Managed Instances hỗ trợ các invocation đồng thời, dùng mô hình vòng đời khác, và chạy trên hạ tầng do khách hàng sở hữu. Xem chi tiết tại [Understanding the Lambda Managed Instances execution environment](03-15-02-06-lambda-managed-instances-execution-environment.md).

Runtime của function giao tiếp với Lambda bằng [Runtime API](03-06-01-03-01-runtimes-api.md). Extension giao tiếp với Lambda bằng [Extensions API](03-17-03-runtimes-extensions-api.md). Extension cũng có thể nhận log message và các telemetry khác từ function bằng [Telemetry API](03-17-04-00-telemetry-api.md).

![Sơ đồ kiến trúc của execution environment.](https://docs.aws.amazon.com/lambda/latest/dg/images/telemetry-api-concept-diagram.png)

Khi tạo Lambda function, bạn chỉ định thông tin cấu hình, như lượng memory khả dụng và thời gian thực thi tối đa cho phép. Lambda dùng thông tin này để thiết lập execution environment.

Runtime của function và mỗi external extension là các process chạy bên trong execution environment. Permission, tài nguyên, credential và environment variable được chia sẻ giữa function và các extension.

## 1. Vòng đời của execution environment

**📘 Theo docs AWS**

![Các pha trong vòng đời Lambda: Init, Invoke, Shutdown.](https://docs.aws.amazon.com/lambda/latest/dg/images/Overview-Successful-Invokes.png)

Mỗi pha bắt đầu bằng một event mà Lambda gửi tới runtime và tất cả extension đã đăng ký. Runtime và mỗi extension báo hiệu đã hoàn thành bằng cách gửi một API request `Next`. Lambda đóng băng (freeze) execution environment khi runtime và mọi extension đã hoàn thành và không còn event nào đang chờ.

**Các pha vòng đời của Durable Functions gồm:**

- **Init:** Khởi tạo như thông thường, cộng với thiết lập durable state
- **Invoke:** Có thể gồm nhiều lần thực thi step, với checkpoint tự động
- **Wait:** Function có thể tạm dừng thực thi mà không tiêu tốn tài nguyên
- **Resume:** Function khởi động lại từ checkpoint cuối cùng
- **Shutdown:** Dọn dẹp durable state và tài nguyên

### 1.1 Pha Init

Trong pha `Init`, Lambda thực hiện ba tác vụ:

- Khởi động tất cả extension (`Extension init`)
- Bootstrap runtime (`Runtime init`)
- Chạy static code của function (`Function init`)
- Chạy mọi [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) before-checkpoint (chỉ với Lambda SnapStart)

Pha `Init` kết thúc khi runtime và tất cả extension báo hiệu đã sẵn sàng bằng cách gửi API request `Next`. Pha `Init` bị giới hạn ở 10 giây. Nếu cả ba tác vụ không hoàn thành trong 10 giây, Lambda thử lại pha `Init` vào lúc function được gọi lần đầu, với function timeout đã cấu hình.

Khi [SnapStart](03-13-00-snapstart.md) được bật, pha `Init` diễn ra khi bạn publish một function version. Lambda lưu snapshot trạng thái memory và disk của execution environment đã khởi tạo, lưu bền vững snapshot đã mã hóa, và cache nó để truy cập với độ trễ thấp. Nếu bạn có [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) before-checkpoint, code đó chạy ở cuối pha `Init`.

> **Lưu ý**
>
> Giới hạn 10 giây không áp dụng cho các function dùng provisioned concurrency, SnapStart hoặc Lambda Managed Instances. Với các function này, initialization code có thể chạy tới 15 phút. Giới hạn thời gian là 130 giây hoặc function timeout đã cấu hình (tối đa 900 giây, kể cả khi function timeout dài hơn), tùy giá trị nào cao hơn.

Khi bạn dùng [provisioned concurrency](03-09-02-provisioned-concurrency.md), Lambda khởi tạo execution environment lúc bạn cấu hình các thiết lập PC cho function. Lambda cũng đảm bảo các execution environment đã khởi tạo luôn sẵn sàng trước khi có invocation. Bạn có thể thấy khoảng trống giữa pha invocation và pha initialization của function. Tùy runtime và cấu hình memory của function, bạn cũng có thể thấy độ trễ biến động ở invocation đầu tiên trên một execution environment đã khởi tạo.

Với function dùng on-demand concurrency, Lambda đôi khi có thể khởi tạo execution environment trước khi có invocation request. Khi đó, bạn cũng có thể thấy một khoảng thời gian giữa pha initialization và pha invocation. Chúng tôi khuyến nghị bạn không phụ thuộc vào hành vi này.

### 1.2 Lỗi trong pha Init

Nếu function crash hoặc timeout trong pha `Init`, Lambda phát ra thông tin lỗi trong log `INIT_REPORT`.

**Ví dụ — log INIT_REPORT khi timeout**

```
INIT_REPORT Init Duration: 1236.04 ms Phase: init Status: timeout
```

**Ví dụ — log INIT_REPORT khi extension lỗi**

```
INIT_REPORT Init Duration: 1236.04 ms Phase: init Status: error Error Type: Extension.Crash
```

Nếu pha `Init` thành công, Lambda không phát ra log `INIT_REPORT`, trừ khi [SnapStart](03-13-00-snapstart.md) hoặc [provisioned concurrency](03-09-02-provisioned-concurrency.md) được bật. Function dùng SnapStart và provisioned concurrency luôn phát ra `INIT_REPORT`. Xem thêm [Monitoring for Lambda SnapStart](03-13-04-snapstart-monitoring.md).

### 1.3 Pha Restore (chỉ với Lambda SnapStart)

Khi bạn gọi một function [SnapStart](03-13-00-snapstart.md) lần đầu và khi function scale lên, Lambda resume các execution environment mới từ snapshot đã lưu, thay vì khởi tạo function từ đầu. Nếu bạn có [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) after-restore, code đó chạy ở cuối pha `Restore`. Bạn bị tính tiền cho thời lượng của runtime hook after-restore. Runtime phải nạp xong và các runtime hook after-restore phải hoàn thành trong giới hạn timeout (10 giây). Nếu không, bạn sẽ nhận SnapStartTimeoutException. Khi pha `Restore` hoàn tất, Lambda gọi function handler ([pha Invoke](#14-pha-invoke)).

#### Lỗi trong pha Restore

Nếu pha `Restore` lỗi, Lambda phát ra thông tin lỗi trong log `RESTORE_REPORT`.

**Ví dụ — log RESTORE_REPORT khi timeout**

```
RESTORE_REPORT Restore Duration: 1236.04 ms Status: timeout
```

**Ví dụ — log RESTORE_REPORT khi runtime hook lỗi**

```
RESTORE_REPORT Restore Duration: 1236.04 ms Status: error Error Type: Runtime.ExitError
```

Để biết thêm về log `RESTORE_REPORT`, xem [Monitoring for Lambda SnapStart](03-13-04-snapstart-monitoring.md).

### 1.4 Pha Invoke

Khi một Lambda function được gọi để phản hồi API request `Next`, Lambda gửi event `Invoke` tới runtime và tới mỗi extension.

Thiết lập timeout của function giới hạn thời lượng của toàn bộ pha `Invoke`. Ví dụ, nếu bạn đặt function timeout là 360 giây, function và tất cả extension phải hoàn thành trong 360 giây. Lưu ý rằng không có pha post-invoke riêng biệt. Thời lượng là tổng toàn bộ thời gian invocation (runtime + extension) và chỉ được tính khi function và tất cả extension đã thực thi xong.

Pha invoke kết thúc sau khi runtime và tất cả extension báo hiệu đã xong bằng cách gửi API request `Next`.

### 1.5 Lỗi trong pha Invoke

Nếu Lambda function crash hoặc timeout trong pha `Invoke`, Lambda reset execution environment. Sơ đồ sau minh họa hành vi của execution environment khi có lỗi invoke:

![Ví dụ execution environment: Init, Invoke, Invoke with Error, Invoke, Shutdown.](https://docs.aws.amazon.com/lambda/latest/dg/images/Overview-Invoke-with-Error.png)

Trong sơ đồ trên:

**Pha thứ nhất** là pha **INIT**, chạy không có lỗi.

**Pha thứ hai** là pha **INVOKE**, chạy không có lỗi.

**Pha thứ ba**, có nhãn **INVOKE WITH ERROR**, minh họa tình huống sau: tại một thời điểm nào đó, function gặp lỗi invoke (nguyên nhân thường gặp gồm function timeout, lỗi runtime, hết memory, vấn đề kết nối VPC, lỗi permission, giới hạn concurrency và nhiều vấn đề cấu hình khác). Để xem danh sách đầy đủ các lỗi có thể xảy ra, xem [Troubleshoot invocation issues in Lambda](03-18-03-troubleshooting-invocation.md).

Khi điều này xảy ra, dịch vụ Lambda thực hiện reset. Việc reset hoạt động như một event `Shutdown`. Đầu tiên, Lambda tắt runtime, sau đó gửi event `Shutdown` tới mỗi external extension đã đăng ký. Event này có kèm lý do shutdown. Nếu environment này được dùng cho một invocation mới, Lambda khởi tạo lại extension và runtime cùng với invocation tiếp theo.

Lưu ý rằng việc reset không xóa nội dung thư mục `/tmp` trước pha init tiếp theo. Hành vi này nhất quán với pha shutdown thông thường.

> **Lưu ý**
>
> AWS hiện đang triển khai các thay đổi đối với dịch vụ Lambda. Do đó, bạn có thể thấy những khác biệt nhỏ về cấu trúc và nội dung của system log message và trace segment do các Lambda Event Function khác nhau trong tài khoản phát ra.
>
> Nếu cấu hình system log của function được đặt là plain text, thay đổi này ảnh hưởng tới các log message được ghi vào CloudWatch Logs khi function gặp lỗi invoke. Các ví dụ sau cho thấy log output ở cả định dạng cũ và mới.
>
> Những thay đổi này sẽ được triển khai trong các tuần tới, và mọi function ở tất cả AWS Region, trừ các Region Trung Quốc và GovCloud, sẽ chuyển sang dùng log message và trace segment định dạng mới.

**Ví dụ log CloudWatch Logs (runtime hoặc extension crash) - kiểu cũ**

```
START RequestId: c3252230-c73d-49f6-8844-968c01d1e2e1 Version: $LATEST
RequestId: c3252230-c73d-49f6-8844-968c01d1e2e1 Error: Runtime exited without providing a reason
Runtime.ExitError
END RequestId: c3252230-c73d-49f6-8844-968c01d1e2e1
REPORT RequestId: c3252230-c73d-49f6-8844-968c01d1e2e1 Duration: 933.59 ms Billed Duration: 934 ms Memory Size: 128 MB Max Memory Used: 9 MB
```

**Ví dụ log CloudWatch Logs (function timeout) - kiểu cũ**

```
START RequestId: b70435cc-261c-4438-b9b6-efe4c8f04b21 Version: $LATEST
2024-03-04T17:22:38.033Z b70435cc-261c-4438-b9b6-efe4c8f04b21 Task timed out after 3.00 seconds
END RequestId: b70435cc-261c-4438-b9b6-efe4c8f04b21
REPORT RequestId: b70435cc-261c-4438-b9b6-efe4c8f04b21 Duration: 3004.92 ms Billed Duration: 3117 ms Memory Size: 128 MB Max Memory Used: 33 MB Init Duration: 111.23 ms
```

Định dạng mới của CloudWatch log có thêm trường `status` trong dòng `REPORT`. Khi runtime hoặc extension crash, dòng `REPORT` còn có thêm trường `ErrorType`.

**Ví dụ log CloudWatch Logs (runtime hoặc extension crash) - kiểu mới**

```
START RequestId: 5b866fb1-7154-4af6-8078-6ef6ca4c2ddd Version: $LATEST
END RequestId: 5b866fb1-7154-4af6-8078-6ef6ca4c2ddd
REPORT RequestId: 5b866fb1-7154-4af6-8078-6ef6ca4c2ddd Duration: 133.61 ms Billed Duration: 214 ms Memory Size: 128 MB Max Memory Used: 31 MB Init Duration: 80.00 ms Status: error Error Type: Runtime.ExitError
```

**Ví dụ log CloudWatch Logs (function timeout) - kiểu mới**

```
START RequestId: 527cb862-4f5e-49a9-9ae4-a7edc90f0fda Version: $LATEST
END RequestId: 527cb862-4f5e-49a9-9ae4-a7edc90f0fda
REPORT RequestId: 527cb862-4f5e-49a9-9ae4-a7edc90f0fda Duration: 3016.78 ms Billed Duration: 3101 ms Memory Size: 128 MB Max Memory Used: 31 MB Init Duration: 84.00 ms Status: timeout
```

**Pha thứ tư** là pha **INVOKE** ngay sau một lỗi invoke. Ở đây, Lambda khởi tạo lại environment bằng cách chạy lại pha **INIT**. Đây gọi là *suppressed init*.

Khi xảy ra suppressed init, Lambda không báo cáo tường minh một pha **INIT** bổ sung trong CloudWatch Logs. Thay vào đó, bạn có thể nhận thấy thời lượng trong dòng REPORT bao gồm thời lượng **INIT** bổ sung + thời lượng **INVOKE**. Ví dụ, giả sử bạn thấy log sau trong CloudWatch:

```
2022-12-20T01:00:00.000-08:00 START RequestId: XXX Version: $LATEST 
2022-12-20T01:00:02.500-08:00 END RequestId: XXX 
2022-12-20T01:00:02.500-08:00 REPORT RequestId: XXX Duration: 3022.91 ms 
Billed Duration: 3000 ms Memory Size: 512 MB Max Memory Used: 157 MB
```

Trong ví dụ này, chênh lệch giữa timestamp của REPORT và START là 2,5 giây. Con số này không khớp với thời lượng được báo cáo là 3022,91 mili giây, vì nó không tính phần **INIT** thêm (suppressed init) mà Lambda đã thực hiện. Từ đó bạn có thể suy ra pha **INVOKE** thực tế mất 2,5 giây.

Để hiểu rõ hơn về hành vi này, bạn có thể dùng [Telemetry API](03-17-04-00-telemetry-api.md). Telemetry API phát ra các event `INIT_START`, `INIT_RUNTIME_DONE` và `INIT_REPORT` với `phase=invoke` mỗi khi có suppressed init xảy ra giữa các pha invoke.

**Pha thứ năm** là pha **SHUTDOWN**, chạy không có lỗi.

### 1.6 Pha Shutdown

Khi Lambda sắp tắt runtime, nó gửi event `Shutdown` tới mỗi external extension đã đăng ký. Extension có thể dùng khoảng thời gian này cho các tác vụ dọn dẹp cuối cùng. Event `Shutdown` là response cho một API request `Next`.

**Giới hạn thời lượng**: Thời lượng tối đa của pha `Shutdown` phụ thuộc vào cấu hình các extension đã đăng ký:

- 0 ms – Function không có extension nào đăng ký
- 500 ms – Function có một internal extension đăng ký
- 2.000 ms – Function có một hoặc nhiều external extension đăng ký

Nếu runtime hoặc một extension không phản hồi event `Shutdown` trong giới hạn này, Lambda kết thúc process bằng tín hiệu `SIGKILL`.

Sau khi function và tất cả extension hoàn thành, Lambda giữ execution environment thêm một thời gian để chờ một lần gọi function khác. Tuy nhiên, Lambda terminate các execution environment vài giờ một lần để cập nhật và bảo trì runtime — kể cả với function được gọi liên tục. Bạn không nên giả định execution environment sẽ tồn tại vô thời hạn. Xem thêm [Implement statelessness in functions](03-01-03-concepts-application-design.md).

Khi function được gọi lại, Lambda rã đông (thaw) environment để tái sử dụng. Việc tái sử dụng execution environment có những hệ quả sau:

- Các object khai báo bên ngoài handler method vẫn giữ trạng thái đã khởi tạo, giúp tối ưu thêm khi function được gọi lại. Ví dụ, nếu Lambda function thiết lập một kết nối database, các invocation sau sẽ dùng kết nối ban đầu thay vì thiết lập lại. Chúng tôi khuyến nghị thêm logic kiểm tra xem kết nối đã tồn tại chưa trước khi tạo kết nối mới.
- Mỗi execution environment cung cấp từ 512 MB đến 10.240 MB dung lượng disk trong thư mục `/tmp`, theo bước 1 MB. Nội dung thư mục vẫn còn khi execution environment bị đóng băng, tạo thành một cache tạm thời dùng được cho nhiều invocation. Bạn có thể thêm code để kiểm tra xem cache có dữ liệu bạn đã lưu không. Để biết thêm về giới hạn kích thước deployment, xem [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).
- Các background process hoặc callback do Lambda function khởi chạy mà chưa hoàn thành khi function kết thúc sẽ chạy tiếp nếu Lambda tái sử dụng execution environment. Hãy đảm bảo mọi background process hoặc callback trong code đã hoàn thành trước khi code thoát.

**💡 Giải thích thêm**

- Vòng đời thông thường: **Init** (một lần) → **Invoke** (lặp lại nhiều lần) → **Shutdown**. Giữa các lần Invoke, environment bị **đóng băng**.
- Ở mục Init, trang gốc viết "ba tác vụ" nhưng liệt kê bốn gạch đầu dòng. Gạch thứ tư chỉ áp dụng cho SnapStart.
- **Sau một lỗi invoke**: memory được khởi tạo lại, nhưng `/tmp` **không** bị xóa. File ghi dở của lần chạy lỗi vì thế có thể vẫn còn.
- **Background process chưa xong** bị đóng băng cùng environment, và có thể "sống dậy" ở một lần gọi khác. Vì vậy docs yêu cầu chờ chúng xong trước khi thoát.

## 2. Cold start và độ trễ

**📘 Theo docs AWS**

Khi Lambda nhận request chạy function qua Lambda API, dịch vụ trước tiên chuẩn bị một execution environment. Trong pha khởi tạo này, dịch vụ tải code của bạn về, khởi động environment và chạy mọi initialization code nằm ngoài handler chính. Cuối cùng, Lambda chạy handler code.

![Sơ đồ các bước của một Lambda cold start, gồm tải code và thiết lập execution environment.](https://docs.aws.amazon.com/lambda/latest/dg/images/perf-optimize-figure-1.png)

Trong sơ đồ này, hai bước đầu là tải code và thiết lập environment thường được gọi là "cold start". Bạn [bị tính tiền cho thời gian này](https://aws.amazon.com/blogs/compute/aws-lambda-standardizes-billing-for-init-phase/), và nó làm tăng độ trễ của tổng thời lượng invocation.

Sau khi invocation hoàn tất, execution environment bị đóng băng. Để cải thiện việc quản lý tài nguyên và hiệu năng, Lambda giữ lại execution environment trong một khoảng thời gian. Trong thời gian này, nếu có request khác tới cùng function, Lambda có thể tái sử dụng environment. Request thứ hai này thường xong nhanh hơn, vì execution environment đã được thiết lập đầy đủ. Đây gọi là "warm start".

Cold start thường xảy ra ở dưới 1% số invocation. Thời lượng của một cold start dao động từ dưới 100 ms đến hơn 1 giây. Nhìn chung, cold start thường phổ biến ở function phát triển và test hơn là ở workload production. Lý do là function phát triển và test thường được gọi ít hơn.

## 3. Giảm cold start bằng Provisioned Concurrency

**📘 Theo docs AWS**

Nếu workload của bạn cần thời gian khởi động function dự đoán được, [provisioned concurrency](03-09-02-provisioned-concurrency.md) là giải pháp được khuyến nghị để đảm bảo độ trễ thấp nhất có thể. Tính năng này khởi tạo trước các execution environment, giúp giảm cold start.

Ví dụ, một function có provisioned concurrency bằng 6 sẽ có 6 execution environment được làm nóng sẵn.

![Sơ đồ tối ưu execution environment của Lambda với chi phí khởi tạo được giảm.](https://docs.aws.amazon.com/lambda/latest/dg/images/perf-optimize-figure-4.png)

## 4. Tối ưu static initialization

**📘 Theo docs AWS**

Static initialization diễn ra trước khi handler code bắt đầu chạy trong function. Đây là initialization code do bạn cung cấp, nằm ngoài handler chính. Code này thường dùng để import thư viện và dependency, thiết lập cấu hình và khởi tạo kết nối tới các dịch vụ khác.

Ví dụ Python sau cho thấy việc import và cấu hình module, cùng việc tạo Amazon S3 client trong pha khởi tạo, trước khi function `lambda_handler` chạy lúc invoke.

```python
import os
import json
import cv2
import logging
import boto3

s3 = boto3.client('s3')
logger = logging.getLogger()
logger.setLevel(logging.INFO)

def lambda_handler(event, context):

  # Handler logic...
```

Yếu tố đóng góp nhiều nhất vào độ trễ trước khi function thực thi đến từ initialization code. Code này chạy khi một execution environment mới được tạo lần đầu. Nó không chạy lại nếu invocation dùng một execution environment đang warm. Các yếu tố ảnh hưởng tới độ trễ của initialization code gồm:

- Kích thước của function package, tính theo các thư viện và dependency được import, cùng các Lambda layer.
- Lượng code và khối lượng công việc khởi tạo.
- Hiệu năng của các thư viện và dịch vụ khác khi thiết lập kết nối và các tài nguyên khác.

Có một số bước developer có thể làm để tối ưu độ trễ static initialization. Nếu function có nhiều object và kết nối, bạn có thể tái kiến trúc một function thành nhiều function chuyên biệt. Từng function sẽ nhỏ hơn và có ít initialization code hơn.

Điều quan trọng là function chỉ import những thư viện và dependency mà nó cần. Ví dụ, nếu bạn chỉ dùng Amazon DynamoDB trong AWS SDK, bạn có thể require một dịch vụ riêng lẻ thay vì toàn bộ SDK. So sánh ba ví dụ sau:

```
// Instead of const AWS = require('aws-sdk'), use:
const DynamoDB = require('aws-sdk/clients/dynamodb')

// Instead of const AWSXRay = require('aws-xray-sdk'), use:
const AWSXRay = require('aws-xray-sdk-core')

// Instead of const AWS = AWSXRay.captureAWS(require('aws-sdk')), use:
const dynamodb = new DynamoDB.DocumentClient()
AWSXRay.captureAWSClient(dynamodb.service)
```

Static initialization cũng thường là nơi tốt nhất để mở kết nối database, cho phép function tái sử dụng kết nối qua nhiều invocation trên cùng một execution environment. Tuy nhiên, có thể bạn có rất nhiều object chỉ dùng trong một số nhánh thực thi của function. Khi đó, bạn có thể lazy load các biến ở global scope để giảm thời lượng static initialization.

Tránh dùng biến global cho thông tin gắn với context cụ thể. Nếu function có một biến global chỉ dùng trong thời gian sống của một invocation và được reset cho invocation tiếp theo, hãy dùng biến có phạm vi cục bộ trong handler. Cách này không chỉ ngăn rò rỉ biến global giữa các invocation, mà còn cải thiện hiệu năng static initialization.

**💡 Giải thích thêm**

| Đặt ở đâu | Đặt cái gì | Vì sao |
| --- | --- | --- |
| Ngoài handler | SDK client, kết nối database | Tạo một lần, các lần gọi sau dùng lại |
| Ngoài handler, nhưng lazy load | Object chỉ dùng ở một số nhánh | Không làm chậm cold start khi không cần đến |
| Trong handler | Dữ liệu của riêng một request | Tránh rò rỉ sang lần gọi khác |
