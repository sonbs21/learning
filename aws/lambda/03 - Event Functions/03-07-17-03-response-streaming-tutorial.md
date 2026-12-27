# Tutorial: Creating a response streaming Lambda function with a function URL

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Creating a response streaming Lambda function with a function URL**
> <https://docs.aws.amazon.com/lambda/latest/dg/response-streaming-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** tutorial này chỉ có bản Node.js, nên bản dịch giữ code Node.js.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo execution role](#2-tạo-execution-role)
3. [Tạo function response streaming (AWS CLI)](#3-tạo-function-response-streaming-aws-cli)
4. [Test function URL endpoint](#4-test-function-url-endpoint)
5. [Dọn dẹp tài nguyên](#5-dọn-dẹp-tài-nguyên)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo một Lambda function định nghĩa bằng file nén .zip, với một function URL endpoint trả về response stream. Để biết thêm về cấu hình function URL, xem [Function URLs](03-08-09-00-urls-configuration.md).

## 1. Điều kiện cần có

**📘 Theo docs AWS**

Tutorial này giả định bạn có một chút kiến thức về các thao tác Lambda cơ bản và Lambda console. Nếu chưa, làm theo hướng dẫn trong [Create a Lambda function with the console](03-02-getting-started.md) để tạo Lambda function đầu tiên.

Để hoàn thành các bước sau, bạn cần [AWS CLI version 2](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html). Lệnh và output mong đợi được liệt kê trong các khối riêng:

```
aws --version
```

Bạn sẽ thấy output sau:

```
aws-cli/2.13.27 Python/3.11.6 Linux/4.14.328-248.540.amzn2.x86_64 exe/x86_64.amzn.2
```

Với lệnh dài, một ký tự escape (`\`) được dùng để chia lệnh thành nhiều dòng.

Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI mà bạn thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10). Các lệnh CLI ví dụ trong hướng dẫn này dùng định dạng Linux. Các lệnh chứa tài liệu JSON inline phải được định dạng lại nếu bạn dùng Windows CLI.

## 2. Tạo execution role

**📘 Theo docs AWS**

Tạo [execution role](03-23-01-00-lambda-intro-execution-role.md) cấp cho Lambda function permission truy cập tài nguyên AWS.

**Để tạo execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của AWS Identity and Access Management (IAM) console.
2. Chọn **Create role**.
3. Tạo một role với các thuộc tính sau:
   - **Trusted entity type** – **AWS service**
   - **Use case** – **Lambda**
   - **Permissions** – **AWSLambdaBasicExecutionRole**
   - **Role name** – **response-streaming-role**

Policy **AWSLambdaBasicExecutionRole** có các permission mà function cần để ghi log vào Amazon CloudWatch Logs. Sau khi tạo role, ghi lại Amazon Resource Name (ARN) của nó. Bạn sẽ cần nó ở bước sau.

## 3. Tạo function response streaming (AWS CLI)

**📘 Theo docs AWS**

Tạo một Lambda function response streaming với function URL endpoint bằng AWS Command Line Interface (AWS CLI).

**Để tạo function có thể stream response**

1. Copy code ví dụ sau vào một file tên `index.js`. Function này stream ba response, cách nhau 1 giây.

```nodejs
exports.handler = awslambda.streamifyResponse(
	async (event, responseStream, _context) => {
		// Metadata is a JSON serializable JS object. Its shape is not defined here.
		const metadata = {
		statusCode: 200,
		headers: {
			"Content-Type": "application/json",
			"CustomHeader": "outerspace"
		}
		};
	
		// Assign to the responseStream parameter to prevent accidental reuse of the non-wrapped stream.
		responseStream = awslambda.HttpResponseStream.from(responseStream, metadata);
	
		responseStream.write("Streaming with Helper \n");
		await new Promise(r => setTimeout(r, 1000));
		responseStream.write("Hello 0 \n");
		await new Promise(r => setTimeout(r, 1000));
		responseStream.write("Hello 1 \n");
		await new Promise(r => setTimeout(r, 1000));
		responseStream.write("Hello 2 \n");
		await new Promise(r => setTimeout(r, 1000));
		responseStream.end();
		await responseStream.finished();
	}
  );
```

2. Tạo deployment package.

```bash
zip function.zip index.js
```

3. Tạo Lambda function bằng lệnh `create-function`. Thay giá trị của `--role` bằng ARN của role ở bước trước. Lệnh này đặt function timeout là 10 giây, cho phép function stream ba response.

```bash
aws lambda create-function \
  --function-name my-streaming-function \
  --runtime nodejs24.x \
  --zip-file fileb://function.zip \
  --handler index.handler \
  --timeout 10 \
  --role arn:aws:iam::123456789012:role/response-streaming-role
```

**Để tạo function URL**

1. Thêm vào function một resource-based policy cấp các permission `lambda:InvokeFunctionUrl` và `lambda:InvokeFunction`. Mỗi statement phải được thêm bằng một lệnh riêng. Thay giá trị của `--principal` bằng AWS account ID của bạn.

```bash
aws lambda add-permission \
  --function-name my-streaming-function \
  --action lambda:InvokeFunctionUrl \
  --statement-id UrlPolicyInvokeURL \
  --principal 123456789012 \
  --function-url-auth-type AWS_IAM
```

```bash
aws lambda add-permission \
    --function-name my-streaming-function \
    --action lambda:InvokeFunction \
    --statement-id UrlPolicyInvokeFunction \
    --principal 123456789012
```

2. Tạo một URL endpoint cho function bằng lệnh `create-function-url-config`.

```bash
aws lambda create-function-url-config \
  --function-name my-streaming-function \
  --auth-type AWS_IAM \
  --invoke-mode RESPONSE_STREAM
```

> **Lưu ý**
>
> Nếu bạn gặp lỗi về `--invoke-mode`, có thể bạn cần nâng cấp lên [phiên bản mới hơn của AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).

## 4. Test function URL endpoint

**📘 Theo docs AWS**

Test tích hợp bằng cách gọi function. Bạn có thể mở function URL trong trình duyệt, hoặc dùng curl.

```
curl --request GET "https://abcdefghijklm7nop7qrs740abcd.lambda-url.us-east-1.on.aws/" --user "AKIAIOSFODNN7EXAMPLE" --aws-sigv4 "aws:amz:us-east-1:lambda" --no-buffer
```

Function URL của chúng ta dùng loại xác thực `IAM_AUTH`. Nghĩa là bạn cần ký request bằng cả [AWS access key và secret key](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_access-keys.html). Trong lệnh trên, thay `AKIAIOSFODNN7EXAMPLE` bằng AWS access key ID. Nhập AWS secret key khi được hỏi. Nếu bạn không có AWS secret key, bạn có thể [dùng AWS credential tạm thời](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_temp_request.html) thay thế.

Bạn sẽ thấy response như sau:

```
Streaming with Helper 
Hello 0 
Hello 1
Hello 2
```

## 5. Dọn dẹp tài nguyên

**📘 Theo docs AWS**

Giờ bạn có thể xóa các tài nguyên đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các tài nguyên AWS không còn dùng, bạn tránh các khoản phí không cần thiết cho tài khoản AWS.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên role vào ô nhập văn bản và chọn **Delete**.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập văn bản và chọn **Delete**.
