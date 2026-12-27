# Troubleshoot deployment issues in Lambda

> Nguồn: **AWS Lambda Developer Guide — Troubleshoot deployment issues in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/troubleshooting-deployment.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các link hướng dẫn handler của Node.js, Python, Ruby, Go, C# và PowerShell ở mục 5.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [General: Bị từ chối quyền hoặc không nạp được file](#1-general-bị-từ-chối-quyền-hoặc-không-nạp-được-file)
2. [General: Lỗi khi gọi UpdateFunctionCode](#2-general-lỗi-khi-gọi-updatefunctioncode)
3. [Amazon S3: Error Code PermanentRedirect](#3-amazon-s3-error-code-permanentredirect)
4. [General: Không tìm thấy, không nạp được, không import được, class not found, no such file or directory](#4-general-không-tìm-thấy-không-nạp-được-không-import-được-class-not-found-no-such-file-or-directory)
5. [General: Không tìm thấy phương thức handler](#5-general-không-tìm-thấy-phương-thức-handler)
6. [General: Vượt giới hạn lưu trữ code của Lambda](#6-general-vượt-giới-hạn-lưu-trữ-code-của-lambda)
7. [Lambda: Chuyển đổi layer thất bại](#7-lambda-chuyển-đổi-layer-thất-bại)
8. [Lambda: InvalidParameterValueException hoặc RequestEntityTooLargeException](#8-lambda-invalidparametervalueexception-hoặc-requestentitytoolargeexception)
9. [Lambda: InvalidParameterValueException](#9-lambda-invalidparametervalueexception)
10. [Lambda: Quota concurrency và bộ nhớ](#10-lambda-quota-concurrency-và-bộ-nhớ)
11. [Lambda: Cấu hình alias không hợp lệ cho provisioned concurrency](#11-lambda-cấu-hình-alias-không-hợp-lệ-cho-provisioned-concurrency)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn cập nhật Lambda Event Function, Lambda deploy thay đổi bằng cách khởi chạy các instance mới của function với code hoặc cài đặt đã cập nhật. Lỗi deploy ngăn phiên bản mới được sử dụng, và có thể phát sinh từ vấn đề với deployment package, code, quyền hoặc công cụ.

Khi bạn deploy cập nhật cho function trực tiếp bằng Lambda API hoặc bằng một client như AWS CLI, bạn có thể thấy lỗi từ Lambda ngay trong output. Nếu bạn dùng các service như AWS CloudFormation, AWS CodeDeploy hoặc AWS CodePipeline, hãy tìm response của Lambda trong log hoặc luồng sự kiện của service đó.

Các chủ đề sau đưa ra lời khuyên xử lý sự cố cho các lỗi và vấn đề bạn có thể gặp khi dùng Lambda API, console hoặc các công cụ. Nếu bạn gặp một vấn đề không có trong danh sách ở đây, bạn có thể dùng nút **Feedback** trên trang này để báo cáo.

Để có thêm lời khuyên xử lý sự cố và câu trả lời cho các câu hỏi hỗ trợ thường gặp, truy cập [AWS Knowledge Center](https://aws.amazon.com/premiumsupport/knowledge-center/#AWS_Lambda).

Để biết thêm về debug và xử lý sự cố ứng dụng Lambda, xem [Debugging](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/debugging-ops) trên Serverless Land.

## 1. General: Bị từ chối quyền hoặc không nạp được file

**📘 Theo docs AWS**

**Lỗi:** *EACCES: permission denied, open '/var/task/index.js'*

**Lỗi:** *cannot load such file -- function*

**Lỗi:** *[Errno 13] Permission denied: '/var/task/function.py'*

Lambda runtime cần quyền đọc các file trong deployment package của bạn. Theo ký hiệu bát phân của quyền Linux, Lambda cần quyền 644 cho file không thực thi (rw-r--r--) và quyền 755 (rwxr-xr-x) cho thư mục và file thực thi.

Trên Linux và MacOS, dùng lệnh `chmod` để đổi quyền của file và thư mục trong deployment package. Ví dụ, để cấp đúng quyền cho một file không thực thi, chạy lệnh sau.

```
chmod 644 <filepath>
```

Để đổi quyền file trên Windows, xem [Set, View, Change, or Remove Permissions on an Object](<https://learn.microsoft.com/en-us/previous-versions/windows/it-pro/windows-server-2008-R2-and-2008/cc731667(v=ws.10)>) trong tài liệu Microsoft Windows.

> **Lưu ý**
>
> Nếu bạn không cấp cho Lambda quyền cần thiết để truy cập các thư mục trong deployment package, Lambda đặt quyền của các thư mục đó là 755 (rwxr-xr-x).

## 2. General: Lỗi khi gọi UpdateFunctionCode

**📘 Theo docs AWS**

**Lỗi:** *An error occurred (RequestEntityTooLargeException) when calling the UpdateFunctionCode operation*

Khi bạn upload một deployment package hoặc layer archive trực tiếp lên Lambda, kích thước file ZIP bị giới hạn ở 50 MB. Để upload một file lớn hơn, lưu nó trong Amazon S3 và dùng các tham số S3Bucket và S3Key.

> **Lưu ý**
>
> Khi bạn upload một file trực tiếp bằng AWS CLI, AWS SDK hoặc cách khác, file ZIP nhị phân được chuyển sang base64, làm tăng kích thước khoảng 30%. Để tính tới điều này, và kích thước của các tham số khác trong request, giới hạn kích thước request thực tế mà Lambda áp dụng lớn hơn. Do đó, giới hạn 50 MB chỉ là gần đúng.

## 3. Amazon S3: Error Code PermanentRedirect

**📘 Theo docs AWS**

**Lỗi:** *Error occurred while GetObject. S3 Error Code: PermanentRedirect. S3 Error Message: The bucket is in this region: us-east-2. Please use this region to retry the request*

Khi bạn upload deployment package của function từ một Amazon S3 bucket, bucket phải nằm cùng Region với function. Vấn đề này có thể xảy ra khi bạn chỉ định một Amazon S3 object trong lời gọi [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html), hoặc dùng các lệnh package và deploy trong AWS CLI hoặc AWS SAM CLI. Hãy tạo một deployment artifact bucket cho mỗi Region mà bạn phát triển ứng dụng.

## 4. General: Không tìm thấy, không nạp được, không import được, class not found, no such file or directory

**📘 Theo docs AWS**

**Lỗi:** *Cannot find module 'function'*

**Lỗi:** *cannot load such file -- function*

**Lỗi:** *Unable to import module 'function'*

**Lỗi:** *Class not found: function.Handler*

**Lỗi:** *fork/exec /var/task/function: no such file or directory*

**Lỗi:** *Unable to load type 'Function.Handler' from assembly 'Function'.*

Tên file hoặc class trong cấu hình handler của function không khớp với code. Xem mục tiếp theo để biết thêm thông tin.

**💡 Giải thích thêm**

Với Java, lỗi bạn gặp là `Class not found: ...`. Kiểm tra theo thứ tự:

1. Cấu hình handler có đủ tên package không, ví dụ `example.MyHandler::handleRequest`.
2. Class có nằm trong file deploy không: `jar tf my-function.jar | grep MyHandler`. Với JAR, class phải ở `example/MyHandler.class` tính từ gốc.
3. Bạn có upload nhầm JAR gốc không có dependency thay vì JAR do Maven Shade hoặc Gradle đóng gói không.

## 5. General: Không tìm thấy phương thức handler

**📘 Theo docs AWS**

**Lỗi:** *index.handler is undefined or not exported*

**Lỗi:** *Handler 'handler' missing on module 'function'*

**Lỗi:** *undefined method \`handler' for #\<LambdaHandler:0x000055b76ccebf98>*

**Lỗi:** *No public method named handleRequest with appropriate method signature found on class function.Handler*

**Lỗi:** *Unable to find method 'handleRequest' in type 'Function.Handler' from assembly 'Function'*

Tên phương thức handler trong cấu hình handler của function không khớp với code. Mỗi runtime định nghĩa một quy ước đặt tên cho handler, như *filename*.*methodname*. Handler là phương thức trong code function mà runtime chạy khi function được invoke.

Với một số ngôn ngữ, Lambda cung cấp một thư viện có interface đòi hỏi phương thức handler phải có một tên cụ thể. Để biết chi tiết về cách đặt tên handler cho từng ngôn ngữ, xem các chủ đề sau.

- [Building Lambda Event Functions with Java](03-04-05-00-lambda-java.md)

**💡 Giải thích thêm**

Lỗi của Java là `No public method named handleRequest...`. Nguyên nhân thường gặp: phương thức không `public`, sai tên, hoặc sai kiểu tham số. Implement `RequestHandler` hay `RequestStreamHandler` giúp compiler bắt các lỗi này ngay khi build.

## 6. General: Vượt giới hạn lưu trữ code của Lambda

**📘 Theo docs AWS**

**Lỗi:** *Code storage limit exceeded.*

Lambda lưu một bản sao code function trong một S3 bucket nội bộ, riêng tư cho account của bạn. Mỗi AWS account được cấp 300 GB lưu trữ code (đã giải nén) ở mỗi Region. Lưu trữ code gồm tổng dung lượng mà cả Lambda function và layer sử dụng. Nếu bạn đạt quota này, bạn nhận *CodeStorageExceededException* khi cố deploy function mới.

Để giải quyết vấn đề này, bạn có thể dọn các phiên bản function cũ, xóa code không dùng, hoặc dùng Lambda layer để tránh lặp code chung giữa các function. Ngoài ra, một thực hành tốt là [dùng các AWS account riêng cho các workload riêng](03-01-03-concepts-application-design.md) để giúp quản lý quota lưu trữ.

Một cách khác, bạn có thể cấu hình function và layer dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md). Với self-managed S3 code storage, Lambda tham chiếu code trực tiếp từ S3 bucket của bạn, và phần này không tính vào quota lưu trữ.

Bạn có thể xem tổng dung lượng lưu trữ đã dùng trong Lambda console, ở menu con **Dashboard**:

![Trang Dashboard của Lambda console cho thấy tổng dung lượng lưu trữ code của mọi function và layer.](https://docs.aws.amazon.com/lambda/latest/dg/images/monitoring-observability-figure-26.png)

## 7. Lambda: Chuyển đổi layer thất bại

**📘 Theo docs AWS**

**Lỗi:** *Lambda layer conversion failed. For advice on resolving this issue, see the Troubleshoot deployment issues in Lambda page in the Lambda User Guide.*

Khi bạn cấu hình một Lambda function với một layer, Lambda gộp layer với code function. Nếu quá trình này không hoàn tất, Lambda trả về lỗi này. Nếu bạn gặp lỗi này, hãy làm các bước sau:

- Xóa mọi file không dùng khỏi layer
- Xóa mọi symbolic link trong layer
- Đổi tên mọi file trùng tên với một thư mục trong bất kỳ layer nào của function

## 8. Lambda: InvalidParameterValueException hoặc RequestEntityTooLargeException

**📘 Theo docs AWS**

**Lỗi:** *InvalidParameterValueException: Lambda was unable to configure your environment variables because the environment variables you have provided exceeded the 4KB limit. String measured: {"A1":"uSFeY5cyPiPn7AtnX5BsM...*

**Lỗi:** *RequestEntityTooLargeException: Request must be smaller than 5120 bytes for the UpdateFunctionConfiguration operation*

Kích thước tối đa của đối tượng variables lưu trong cấu hình function không được vượt 4.096 byte. Con số này gồm tên key, giá trị, dấu nháy, dấu phẩy và dấu ngoặc. Tổng kích thước của HTTP request body cũng bị giới hạn.

```json
{
    "FunctionName": "my-function",
    "FunctionArn": "arn:aws:lambda:us-east-2:123456789012:function:my-function",
    "Runtime": "nodejs24.x",
    "Role": "arn:aws:iam::123456789012:role/lambda-role",
    "Environment": {
        "Variables": {
            "BUCKET": "amzn-s3-demo-bucket",
            "KEY": "file.txt"
        }
    },
    ...
}
```

Trong ví dụ này, đối tượng dài 39 ký tự và chiếm 39 byte khi được lưu (không có khoảng trắng) dưới dạng chuỗi `{"BUCKET":"amzn-s3-demo-bucket","KEY":"file.txt"}`. Các ký tự ASCII chuẩn trong giá trị biến môi trường dùng một byte mỗi ký tự. Các ký tự ASCII mở rộng và Unicode có thể dùng từ 2 tới 4 byte mỗi ký tự.

**💡 Giải thích thêm**

- Con số 39 của AWS không đúng: chuỗi trong ví dụ dài 49 ký tự.
- Nếu cấu hình của bạn gần chạm 4 KB, hãy chuyển nó sang AWS AppConfig hoặc Parameter Store, và chỉ giữ tên tham số trong biến môi trường.

## 9. Lambda: InvalidParameterValueException

**📘 Theo docs AWS**

**Lỗi:** *InvalidParameterValueException: Lambda was unable to configure your environment variables because the environment variables you have provided contains reserved keys that are currently not supported for modification.*

Lambda dành riêng một số key biến môi trường cho mục đích nội bộ. Ví dụ, `AWS_REGION` được runtime dùng để xác định Region hiện tại và không thể ghi đè. Các biến khác, như `PATH`, được runtime dùng nhưng có thể mở rộng trong cấu hình function. Để xem danh sách đầy đủ, xem [Defined runtime environment variables](03-07-08-00-configuration-envvars.md).

## 10. Lambda: Quota concurrency và bộ nhớ

**📘 Theo docs AWS**

**Lỗi:** *Specified ConcurrentExecutions for function decreases account's UnreservedConcurrentExecution below its minimum value*

**Lỗi:** *'MemorySize' value failed to satisfy constraint: Member must have value less than or equal to 3008*

Các lỗi này xảy ra khi bạn vượt [quota](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) concurrency hoặc bộ nhớ của account. Các AWS account mới có quota concurrency và bộ nhớ thấp hơn. Để giải quyết lỗi liên quan tới concurrency, bạn có thể [yêu cầu tăng quota](https://docs.aws.amazon.com/servicequotas/latest/userguide/request-quota-increase.html). Bạn không thể yêu cầu tăng quota bộ nhớ.

- **Concurrency:** Bạn có thể gặp lỗi nếu cố tạo một function dùng reserved concurrency hoặc provisioned concurrency, hoặc nếu yêu cầu concurrency cho từng function ([PutFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionConcurrency.html)) vượt quota concurrency của account.
- **Bộ nhớ:** Lỗi xảy ra nếu lượng bộ nhớ cấp cho function vượt quota bộ nhớ của account.

## 11. Lambda: Cấu hình alias không hợp lệ cho provisioned concurrency

**📘 Theo docs AWS**

**Lỗi:** *Invalid alias configuration for provisioned concurrency*

Lỗi này xảy ra khi bạn cố cập nhật code hoặc cấu hình của một Lambda function trong lúc một alias có provisioned concurrency đang trỏ tới một phiên bản có vấn đề. Lambda khởi tạo trước các execution environment cho provisioned concurrency, và nếu các environment này không thể khởi tạo đúng do lỗi code, hạn chế tài nguyên, hoặc stack và alias bị ảnh hưởng, việc deploy sẽ thất bại. Nếu bạn gặp vấn đề này, hãy làm các bước sau:

1. **Rollback alias:** Tạm thời cập nhật alias để trỏ tới phiên bản hoạt động tốt trước đó.

```bash
 aws lambda update-alias \
  --function-name <function-name> \
  --name <alias-name> \
  --function-version <known-good-version>
```

2. **Sửa code khởi tạo Lambda:** Đảm bảo code khởi tạo chạy ngoài handler không có exception nào không được bắt, và khởi tạo các client cùng kết nối.
3. **Deploy lại an toàn:** Deploy code đã sửa và publish một phiên bản mới. Sau đó, cập nhật alias để trỏ tới phiên bản đã sửa. Tùy chọn, bật lại [provisioned concurrency](03-09-02-provisioned-concurrency.md) nếu cần.

Nếu dùng AWS CloudFormation, cập nhật định nghĩa stack `FunctionVersion:!GetAtt version.Version` để alias trỏ tới phiên bản đang hoạt động:

```
alias:
 Type: AWS::Lambda::Alias
 Properties:
 FunctionName: !Ref function
FunctionVersion: !GetAtt version.Version
 Name: BLUE
 ProvisionedConcurrencyConfig:
 ProvisionedConcurrentExecutions: 1
```

**💡 Giải thích thêm**

YAML mẫu của AWS bị mất thụt lề nên không dùng được. Bản đã sửa thụt lề:

```yaml
alias:
  Type: AWS::Lambda::Alias
  Properties:
    FunctionName: !Ref function
    FunctionVersion: !GetAtt version.Version
    Name: BLUE
    ProvisionedConcurrencyConfig:
      ProvisionedConcurrentExecutions: 1
```

Với Java, "code khởi tạo ngoài handler" là khối `static`, field `static` và constructor của class handler. Một exception ở đây làm mọi environment khởi tạo thất bại.
