# Troubleshoot invocation issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot invocation issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-invocation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** mục "Unexpected Node.js exit in runtime (Runtime.NodejsExit)", chỉ áp dụng cho Node.js.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lambda: Function timeout trong giai đoạn Init (Sandbox.Timedout)](#1-lambda-function-timeout-trong-giai-đoạn-init-sandboxtimedout)
2. [IAM: Không được phép lambda:InvokeFunction](#2-iam-không-được-phép-lambdainvokefunction)
3. [Lambda: Không tìm thấy bootstrap hợp lệ (Runtime.InvalidEntrypoint)](#3-lambda-không-tìm-thấy-bootstrap-hợp-lệ-runtimeinvalidentrypoint)
4. [Lambda: Không thực hiện được thao tác, ResourceConflictException](#4-lambda-không-thực-hiện-được-thao-tác-resourceconflictexception)
5. [Lambda: Function kẹt ở Pending](#5-lambda-function-kẹt-ở-pending)
6. [Lambda: Một function dùng hết concurrency](#6-lambda-một-function-dùng-hết-concurrency)
7. [General: Không invoke được function từ account hoặc service khác](#7-general-không-invoke-được-function-từ-account-hoặc-service-khác)
8. [General: Function invocation bị lặp](#8-general-function-invocation-bị-lặp)
9. [Lambda: Alias routing với provisioned concurrency](#9-lambda-alias-routing-với-provisioned-concurrency)
10. [Lambda: Cold start khi có provisioned concurrency](#10-lambda-cold-start-khi-có-provisioned-concurrency)
11. [Lambda: Cold start với phiên bản mới](#11-lambda-cold-start-với-phiên-bản-mới)
12. [EFS: Function không mount được EFS file system](#12-efs-function-không-mount-được-efs-file-system)
13. [EFS: Function không kết nối được tới EFS file system](#13-efs-function-không-kết-nối-được-tới-efs-file-system)
14. [EFS: Function không mount được EFS file system do timeout](#14-efs-function-không-mount-được-efs-file-system-do-timeout)
15. [S3 Files: Function không mount được S3 file system](#15-s3-files-function-không-mount-được-s3-file-system)
16. [S3 Files: Function không kết nối được tới S3 file system](#16-s3-files-function-không-kết-nối-được-tới-s3-file-system)
17. [S3 Files: Function không mount được S3 file system do timeout](#17-s3-files-function-không-mount-được-s3-file-system-do-timeout)
18. [Lambda: Lambda phát hiện một IO process mất quá nhiều thời gian](#18-lambda-lambda-phát-hiện-một-io-process-mất-quá-nhiều-thời-gian)
19. [Container: Lỗi CodeArtifactUserException](#19-container-lỗi-codeartifactuserexception)
20. [Container: Lỗi InvalidEntrypoint](#20-container-lỗi-invalidentrypoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn invoke một Lambda Event Function, Lambda xác thực request và kiểm tra khả năng scale trước khi gửi event tới function hoặc, với asynchronous invocation, tới event queue. Lỗi invocation có thể do vấn đề với tham số request, cấu trúc event, cài đặt function, quyền của user, quyền trên tài nguyên, hoặc các giới hạn.

Nếu bạn invoke function trực tiếp, bạn thấy mọi lỗi invocation trong response từ Lambda. Nếu bạn invoke function bất đồng bộ, bằng một event source mapping hoặc qua một service khác, bạn có thể tìm thấy lỗi trong log, dead-letter queue, hoặc failed-event destination. Các tùy chọn xử lý lỗi và hành vi retry khác nhau tùy theo cách bạn invoke function và loại lỗi.

Để xem danh sách các loại lỗi mà thao tác `Invoke` có thể trả về, xem [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html).

## 1. Lambda: Function timeout trong giai đoạn Init (Sandbox.Timedout)

**📘 Theo docs AWS**

**Lỗi:** *Task timed out after 3.00 seconds*

Khi giai đoạn [Init](03-01-01-02-lambda-runtime-environment.md) bị timeout, Lambda khởi tạo lại execution environment bằng cách chạy lại giai đoạn `Init` khi request invoke tiếp theo tới. Đây gọi là [suppressed init](03-01-01-02-lambda-runtime-environment.md). Tuy nhiên, nếu function được cấu hình với [thời lượng timeout](03-07-07-configuration-timeout.md) ngắn (thường khoảng 3 giây), suppressed init có thể không hoàn tất trong thời lượng timeout được cấp, khiến giai đoạn `Init` lại bị timeout. Hoặc, suppressed init hoàn tất nhưng không để lại đủ thời gian cho giai đoạn [Invoke](03-01-01-02-lambda-runtime-environment.md) hoàn tất, khiến giai đoạn `Invoke` bị timeout.

Để giảm lỗi timeout, dùng một hoặc nhiều chiến lược sau:

- **Tăng thời lượng timeout của function**: Kéo dài [timeout](03-07-07-configuration-timeout.md) để các giai đoạn `Init` và `Invoke` có thời gian hoàn tất thành công.
- **Tăng bộ nhớ cấp cho function**: Nhiều [bộ nhớ](03-07-04-configuration-memory.md) hơn cũng có nghĩa là được cấp nhiều CPU hơn theo tỷ lệ, có thể tăng tốc cả giai đoạn `Init` và `Invoke`.
- **Tối ưu code khởi tạo của function**: Giảm thời gian cần cho việc khởi tạo để đảm bảo giai đoạn `Init` và `Invoke` có thể hoàn tất trong timeout đã cấu hình.

**💡 Giải thích thêm**

Java dễ gặp lỗi này nhất, vì khởi động JVM và framework như Spring mất nhiều giây, trong khi timeout mặc định chỉ là 3 giây. Ngoài ba cách trên, hãy cân nhắc [SnapStart](03-13-00-snapstart.md), vốn khôi phục function từ snapshot thay vì khởi tạo lại từ đầu.

## 2. IAM: Không được phép lambda:InvokeFunction

**📘 Theo docs AWS**

**Lỗi:** *User: arn:aws:iam::123456789012:user/developer is not authorized to perform: lambda:InvokeFunction on resource: my-function*

User của bạn, hoặc role bạn assume, phải có quyền invoke function. Yêu cầu này cũng áp dụng cho các Lambda function và tài nguyên tính toán khác invoke function. Thêm AWS managed policy **AWSLambdaRole** vào user, hoặc thêm một custom policy cho phép action `lambda:InvokeFunction` trên function đích.

> **Lưu ý**
>
> Tên của IAM action (`lambda:InvokeFunction`) chỉ thao tác `Invoke` của Lambda API.

Để biết thêm thông tin, xem [Managing permissions in AWS Lambda](03-23-00-lambda-permissions.md).

## 3. Lambda: Không tìm thấy bootstrap hợp lệ (Runtime.InvalidEntrypoint)

**📘 Theo docs AWS**

**Lỗi:** *Couldn't find valid bootstrap(s): [/var/task/bootstrap /opt/bootstrap]*

Lỗi này thường xảy ra khi thư mục gốc của deployment package không chứa file thực thi tên `bootstrap`. Ví dụ, nếu bạn deploy một function `provided.al2023` bằng file .zip, file `bootstrap` phải nằm ở gốc của file .zip, không nằm trong một thư mục.

**💡 Giải thích thêm**

Java chạy trên runtime `java21` hay tương tự không cần file này. Bạn chỉ gặp lỗi khi biên dịch Java thành native image (GraalVM) và chạy trên `provided.al2023`.

## 4. Lambda: Không thực hiện được thao tác, ResourceConflictException

**📘 Theo docs AWS**

**Lỗi:** *ResourceConflictException: The operation cannot be performed at this time. The function is currently in the following state: Pending*

Khi bạn kết nối một function tới một virtual private cloud (VPC) lúc tạo, function chuyển sang trạng thái `Pending` trong khi Lambda tạo các elastic network interface. Trong thời gian này, bạn không thể invoke hoặc sửa function. Nếu bạn kết nối function tới một VPC sau khi tạo, bạn có thể invoke nó trong khi cập nhật đang chờ, nhưng không thể sửa code hoặc cấu hình.

Để biết thêm thông tin, xem [Lambda Event Function states](03-08-06-functions-states.md).

## 5. Lambda: Function kẹt ở Pending

**📘 Theo docs AWS**

**Lỗi:** *Một function kẹt ở trạng thái `Pending` trong nhiều phút.*

Nếu một function kẹt ở trạng thái `Pending` hơn sáu phút, gọi một trong các thao tác API sau để gỡ kẹt:

- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html)
- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
- [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html)

Lambda hủy thao tác đang chờ và đưa function vào trạng thái `Failed`. Sau đó bạn có thể thử một cập nhật khác.

## 6. Lambda: Một function dùng hết concurrency

**📘 Theo docs AWS**

**Vấn đề:** *Một function dùng hết concurrency khả dụng, khiến các function khác bị throttle.*

Để chia concurrency khả dụng của AWS account trong một AWS Region thành các pool, dùng [reserved concurrency](03-09-01-configuration-concurrency.md). Reserved concurrency đảm bảo một function luôn có thể scale tới mức concurrency được gán, và không scale vượt quá mức đó.

## 7. General: Không invoke được function từ account hoặc service khác

**📘 Theo docs AWS**

**Vấn đề:** *Bạn có thể invoke function trực tiếp, nhưng nó không chạy khi một service hoặc account khác invoke.*

Bạn cấp cho [các service khác](03-11-00-lambda-services.md) và account khác quyền invoke một function trong [resource-based policy](03-23-02-02-00-access-control-resource-based.md) của function. Nếu bên gọi ở một account khác, user đó cũng phải có [quyền invoke function](03-23-02-01-00-access-control-identity-based.md).

## 8. General: Function invocation bị lặp

**📘 Theo docs AWS**

**Vấn đề:** *Function bị invoke liên tục theo vòng lặp.*

Điều này thường xảy ra khi function quản lý tài nguyên trong cùng AWS service kích hoạt nó. Ví dụ, có thể tạo một function lưu một object vào một Amazon Simple Storage Service (Amazon S3) bucket được cấu hình với một [thông báo invoke lại chính function đó](03-11-15-00-with-s3.md). Để dừng function, giảm [concurrency](03-09-00-lambda-concurrency.md) khả dụng xuống 0, việc này throttle mọi invocation trong tương lai.

Sau đó, xác định đường chạy code hoặc lỗi cấu hình đã gây ra invocation đệ quy. Lambda tự động phát hiện và dừng các vòng lặp đệ quy với một số AWS service và SDK. Để biết thêm thông tin, xem [Use Lambda recursive loop detection to prevent infinite loops](03-08-08-invocation-recursion.md).

**💡 Giải thích thêm**

Lệnh dừng khẩn cấp:

```bash
aws lambda put-function-concurrency --function-name my-function --reserved-concurrent-executions 0
```

Sửa xong, gỡ giới hạn bằng `aws lambda delete-function-concurrency --function-name my-function`. Nếu trước đó function đã có reserved concurrency, hãy đặt lại giá trị cũ thay vì gỡ.

## 9. Lambda: Alias routing với provisioned concurrency

**📘 Theo docs AWS**

**Vấn đề:** *Có spillover invocation của provisioned concurrency trong lúc alias routing.*

Lambda dùng một mô hình xác suất đơn giản để phân phối traffic giữa hai phiên bản function. Ở mức traffic thấp, bạn có thể thấy chênh lệch lớn giữa tỷ lệ traffic đã cấu hình và tỷ lệ thực tế trên mỗi phiên bản. Nếu function dùng provisioned concurrency, bạn có thể tránh [spillover invocation](03-10-01-02-monitoring-metrics-types.md) bằng cách cấu hình số instance provisioned concurrency cao hơn trong thời gian alias routing hoạt động.

## 10. Lambda: Cold start khi có provisioned concurrency

**📘 Theo docs AWS**

**Vấn đề:** *Bạn thấy cold start sau khi bật provisioned concurrency.*

Khi số lần thực thi đồng thời trên một function nhỏ hơn hoặc bằng [mức provisioned concurrency đã cấu hình](03-09-02-provisioned-concurrency.md), sẽ không có cold start nào. Để giúp xác nhận provisioned concurrency đang hoạt động bình thường, làm như sau:

- [Kiểm tra provisioned concurrency đã được bật](03-09-02-provisioned-concurrency.md) trên phiên bản hoặc alias của function.

> **Lưu ý**
>
> Không thể cấu hình provisioned concurrency trên [phiên bản function](03-07-15-configuration-versions.md) chưa publish ($LATEST).

- Đảm bảo trigger invoke đúng phiên bản hoặc alias của function. Ví dụ, nếu bạn dùng Amazon API Gateway, kiểm tra rằng API Gateway invoke phiên bản hoặc alias có provisioned concurrency, không phải $LATEST. Để xác nhận provisioned concurrency đang được dùng, bạn có thể kiểm tra [Amazon CloudWatch metric ProvisionedConcurrencyInvocations](03-09-04-monitoring-concurrency.md). Giá trị khác 0 cho biết function đang xử lý invocation trên các execution environment đã khởi tạo.
- Xác định concurrency của function có vượt mức provisioned concurrency đã cấu hình hay không bằng cách kiểm tra [CloudWatch metric ProvisionedConcurrencySpilloverInvocations](03-09-04-monitoring-concurrency.md). Giá trị khác 0 cho biết toàn bộ provisioned concurrency đang được dùng và một số invocation đã diễn ra với cold start.
- Kiểm tra [tần suất invocation](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) (số request mỗi giây). Function có provisioned concurrency có tốc độ tối đa 10 request mỗi giây cho mỗi provisioned concurrency. Ví dụ, một function cấu hình 100 provisioned concurrency có thể xử lý 1.000 request mỗi giây. Nếu tốc độ invocation vượt 1.000 request mỗi giây, có thể xảy ra một số cold start.

## 11. Lambda: Cold start với phiên bản mới

**📘 Theo docs AWS**

**Vấn đề:** *Bạn thấy cold start trong lúc deploy phiên bản mới của function.*

Khi bạn cập nhật một function alias, Lambda tự động chuyển provisioned concurrency sang phiên bản mới dựa trên các trọng số cấu hình trên alias.

**Lỗi:** *KMSDisabledException: Lambda was unable to decrypt the environment variables because the KMS key used is disabled. Please check the function's KMS key settings.*

Lỗi này có thể xảy ra nếu AWS Key Management Service (AWS KMS) key của bạn bị vô hiệu hóa, hoặc nếu grant cho phép Lambda dùng key bị thu hồi. Nếu thiếu grant, cấu hình function dùng một key khác. Sau đó, gán lại custom key để tạo lại grant.

**💡 Giải thích thêm**

`KMSDisabledException` không liên quan tới cold start. Đây là một lỗi riêng về key mã hóa biến môi trường, được AWS đặt chung vào mục này.

## 12. EFS: Function không mount được EFS file system

**📘 Theo docs AWS**

**Lỗi:** *EFSMountFailureException: The function could not mount the EFS file system with access point arn:aws:elasticfilesystem:us-east-2:123456789012:access-point/fsap-015cxmplb72b405fd.*

Request mount tới file system của function bị từ chối. Kiểm tra quyền của function, và xác nhận file system cùng access point của nó tồn tại và sẵn sàng sử dụng.

## 13. EFS: Function không kết nối được tới EFS file system

**📘 Theo docs AWS**

**Lỗi:** *EFSMountConnectivityException: The function couldn't connect to the Amazon EFS file system with access point arn:aws:elasticfilesystem:us-east-2:123456789012:access-point/fsap-015cxmplb72b405fd. Check your network configuration and try again.*

Function không thiết lập được kết nối tới file system của function bằng protocol NFS (cổng TCP 2049). Kiểm tra [cấu hình security group và routing](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html) cho các subnet của VPC.

Nếu bạn gặp các lỗi này sau khi cập nhật cài đặt cấu hình VPC của function, hãy thử unmount rồi mount lại file system.

**💡 Giải thích thêm**

Link trên của AWS trỏ tới tài liệu S3 Files, không phải EFS. Điều cần kiểm tra vẫn như nhau: security group của function cho phép đi ra cổng 2049, và security group của mount target cho phép đi vào cổng 2049 từ function.

## 14. EFS: Function không mount được EFS file system do timeout

**📘 Theo docs AWS**

**Lỗi:** *EFSMountTimeoutException: The function could not mount the EFS file system with access point {arn:aws:elasticfilesystem:us-east-2:123456789012:access-point/fsap-015cxmplb72b405fd} due to mount time out.*

Function kết nối được tới file system của function, nhưng thao tác mount bị timeout. Thử lại sau một khoảng ngắn và cân nhắc giới hạn [concurrency](03-09-01-configuration-concurrency.md) của function để giảm tải cho file system.

## 15. S3 Files: Function không mount được S3 file system

**📘 Theo docs AWS**

**Lỗi:** *S3FilesMountFailureException: The function could not mount the Amazon S3 file system with access point arn:aws:s3files:us-east-2:123456789012:access-point/fsap-123456789abcde.*

Request mount tới file system của function bị từ chối. Kiểm tra quyền của function, và xác nhận file system cùng access point của nó tồn tại và sẵn sàng sử dụng.

## 16. S3 Files: Function không kết nối được tới S3 file system

**📘 Theo docs AWS**

**Lỗi:** *S3FilesMountConnectivityException: The function couldn't connect to the Amazon S3 file system with access point arn:aws:s3files:us-east-2:123456789012:access-point/fsap-123456789abcde. Check your network configuration and try again.*

Function không thiết lập được kết nối tới file system của function bằng protocol NFS (cổng TCP 2049). Kiểm tra [cấu hình security group và routing](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html) cho các subnet của VPC.

Nếu bạn gặp các lỗi này sau khi cập nhật cài đặt cấu hình VPC của function, hãy thử unmount rồi mount lại file system.

## 17. S3 Files: Function không mount được S3 file system do timeout

**📘 Theo docs AWS**

**Lỗi:** *S3FilesMountTimeoutException: The function could not mount the S3 file system with access point {arn:aws:s3files:us-east-2:123456789012:access-point/fsap-123456789abcde} due to mount time out.*

Function kết nối được tới file system của function, nhưng thao tác mount bị timeout. Thử lại sau một khoảng ngắn và cân nhắc giới hạn [concurrency](03-09-01-configuration-concurrency.md) của function để giảm tải cho file system.

## 18. Lambda: Lambda phát hiện một IO process mất quá nhiều thời gian

**📘 Theo docs AWS**

*EFSIOException: This function instance was stopped because Lambda detected an IO process that was taking too long.*

Một invocation trước đó đã timeout và Lambda không thể kết thúc function handler. Vấn đề này có thể xảy ra khi một file system đính kèm hết burst credit và throughput cơ bản không đủ. Để tăng throughput, bạn có thể tăng kích thước file system hoặc dùng provisioned throughput.

## 19. Container: Lỗi CodeArtifactUserException

**📘 Theo docs AWS**

**Lỗi:** *Thông báo lỗi CodeArtifactUserPendingException*

CodeArtifact đang chờ tối ưu. Function chuyển sang [trạng thái Active](03-08-06-functions-states.md) khi Lambda hoàn tất việc tối ưu. HTTP response code 409.

**Lỗi:** *Thông báo lỗi CodeArtifactUserDeletedException*

CodeArtifact đã được lên lịch xóa. HTTP response code 409.

**Lỗi:** *Thông báo lỗi CodeArtifactUserFailedException*

Lambda không tối ưu được code. Bạn cần sửa code và upload lại. HTTP response code 409.

**💡 Giải thích thêm**

"CodeArtifact" ở đây là container image bạn đã deploy, không phải service AWS CodeArtifact.

## 20. Container: Lỗi InvalidEntrypoint

**📘 Theo docs AWS**

**Lỗi:** *Runtime.ExitError hoặc "errorType": "Runtime.InvalidEntrypoint"*

Xác nhận ENTRYPOINT của container image có đường dẫn tuyệt đối làm vị trí. Đồng thời xác nhận image không chứa symlink làm ENTRYPOINT.

**Lỗi:** *Bạn đang dùng một CloudFormation template, và ENTRYPOINT của container bị ghi đè bằng giá trị null hoặc rỗng.*

Xem lại tài nguyên [ImageConfig](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-properties-lambda-function-imageconfig.html) trong CloudFormation template. Nếu bạn khai báo một tài nguyên `ImageConfig` trong template, bạn phải cung cấp giá trị không rỗng cho cả ba thuộc tính.
