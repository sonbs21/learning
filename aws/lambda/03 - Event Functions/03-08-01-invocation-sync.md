# Invoke a Lambda Event Function synchronously

> Nguồn: **AWS Lambda Developer Guide — Invoke a Lambda Event Function synchronously**
> <https://docs.aws.amazon.com/lambda/latest/dg/invocation-sync.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn gọi một Lambda Event Function đồng bộ (synchronously), Lambda chạy function và chờ response. Khi function hoàn tất, Lambda trả về response từ code của function kèm dữ liệu bổ sung, chẳng hạn version của function đã được gọi. Để gọi function đồng bộ bằng AWS CLI, dùng lệnh `invoke`.

```bash
aws lambda invoke --function-name my-function \
    --cli-binary-format raw-in-base64-out \
    --payload '{ "key": "value" }' response.json
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

Bạn sẽ thấy output sau:

```
{
    "ExecutedVersion": "$LATEST",
    "StatusCode": 200
}
```

Sơ đồ sau cho thấy các client gọi Lambda Event Function đồng bộ. Lambda gửi event trực tiếp tới function và gửi response của function về lại cho bên gọi.

![Client gọi function đồng bộ và chờ response.](https://docs.aws.amazon.com/lambda/latest/dg/images/invocation-sync.png)

`payload` là một chuỗi chứa event ở định dạng JSON. File mà AWS CLI ghi response của function vào có tên `response.json`. Nếu Event Function trả về một object hoặc một lỗi, response body là object hoặc lỗi đó ở định dạng JSON. Nếu function kết thúc mà không có lỗi, response body là `null`.

> **Lưu ý**
>
> Lambda không chờ external extension hoàn tất trước khi gửi response. External extension chạy như các process độc lập trong execution environment và tiếp tục chạy sau khi function invocation hoàn tất. Xem thêm [Augment Lambda Event Functions using Lambda extensions](03-17-00-lambda-extensions.md).

Output của lệnh, hiển thị trong terminal, gồm thông tin lấy từ các header trong response của Lambda. Thông tin này gồm version đã xử lý event (hữu ích khi bạn dùng [alias](03-07-14-00-configuration-aliases.md)) và status code mà Lambda trả về. Nếu Lambda chạy được function thì status code là 200, kể cả khi function trả về lỗi.

> **Lưu ý**
>
> Synchronous invocation có thể chạy tới 30 phút. Với Event Function có timeout dài, client của bạn có thể bị ngắt kết nối trong lúc chờ response của synchronous invocation. Cấu hình HTTP client, SDK, firewall, proxy hoặc hệ điều hành để cho phép kết nối dài, bằng thiết lập timeout hoặc keep-alive. Đặt read timeout của client cao hơn timeout của function, và bật TCP keep-alive. Với AWS CLI, dùng tùy chọn `--cli-read-timeout`, ví dụ `--cli-read-timeout 0` để chờ không giới hạn thời gian.
>
> Một số dịch vụ AWS gọi function đồng bộ sẽ ngừng chờ response sớm hơn timeout của function. Xem thêm [Response timeouts for synchronous callers](03-11-00-lambda-services.md).

Nếu Lambda không chạy được Event Function, lỗi hiển thị trong output.

```bash
aws lambda invoke --function-name my-function \
    --cli-binary-format raw-in-base64-out \
    --payload value response.json
```

Bạn sẽ thấy output sau:

```
An error occurred (InvalidRequestContentException) when calling the Invoke operation: Could not parse request body into json: Unrecognized token 'value': was expecting ('true', 'false' or 'null')
 at [Source: (byte[])"value"; line: 1, column: 11]
```

AWS CLI là công cụ mã nguồn mở cho phép bạn tương tác với các dịch vụ AWS bằng lệnh trong command line shell. Để hoàn thành các bước trong mục này, bạn phải có [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

Bạn có thể dùng [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/cli-chap-welcome.html) để lấy log của một invocation bằng tùy chọn lệnh `--log-type`. Response có field `LogResult` chứa tối đa 4 KB log của invocation, mã hóa base64.

**Ví dụ: lấy log ID**

Ví dụ sau cho thấy cách lấy *log ID* từ field `LogResult` của một function tên `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail
```

Bạn sẽ thấy output sau:

```
{
    "StatusCode": 200,
    "LogResult": "U1RBUlQgUmVxdWVzdElkOiA4N2QwNDRiOC1mMTU0LTExZTgtOGNkYS0yOTc0YzVlNGZiMjEgVmVyc2lvb...",
    "ExecutedVersion": "$LATEST"
}
```

**Ví dụ: giải mã log**

Trong cùng command prompt, dùng tiện ích `base64` để giải mã log. Ví dụ sau cho thấy cách lấy log mã hóa base64 của `my-function`.

```
aws lambda invoke --function-name my-function out --log-type Tail \
--query 'LogResult' --output text --cli-binary-format raw-in-base64-out | base64 --decode
```

Tùy chọn **cli-binary-format** là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt nó làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Xem thêm [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list) trong *AWS Command Line Interface User Guide for Version 2*.

Bạn sẽ thấy output sau:

```
START RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8 Version: $LATEST
"AWS_SESSION_TOKEN": "AgoJb3JpZ2luX2VjELj...", "_X_AMZN_TRACE_ID": "Root=1-5d02e5ca-f5792818b6fe8368e5b51d50;Parent=191db58857df8395;Sampled=0"",ask/lib:/opt/lib",
END RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8
REPORT RequestId: 57f231fb-1730-4395-85cb-4f71bd2b87b8  Duration: 79.67 ms      Billed Duration: 80 ms         Memory Size: 128 MB     Max Memory Used: 73 MB
```

Tiện ích `base64` có sẵn trên Linux, macOS và [Ubuntu on Windows](https://docs.microsoft.com/en-us/windows/wsl/install-win10). Người dùng macOS có thể cần dùng `base64 -D`.

Để biết thêm về `Invoke` API, gồm danh sách đầy đủ tham số, header và lỗi, xem [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html).

Khi gọi trực tiếp một Event Function, bạn có thể kiểm tra lỗi trong response rồi retry. AWS CLI và AWS SDK cũng tự động retry khi gặp client timeout, throttling và service error. Xem thêm [Understanding retry behavior in Lambda Event Functions](03-08-07-invocation-retries.md).

**💡 Giải thích thêm**

Status code 200 không có nghĩa là function chạy thành công:

| Tình huống | Bạn thấy gì |
| --- | --- |
| Function chạy xong, không lỗi | Status code 200, kết quả nằm trong `response.json` |
| Function chạy nhưng trả về lỗi | Status code vẫn 200, lỗi nằm trong `response.json` |
| Lambda không chạy được function (ví dụ payload không phải JSON) | Lỗi hiện ngay trong output của lệnh |
