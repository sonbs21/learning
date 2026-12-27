# Create your first Lambda function

> Nguồn: **AWS Lambda Developer Guide — Create your first Lambda function**
> <https://docs.aws.amazon.com/lambda/latest/dg/getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đăng ký tài khoản AWS](#1-đăng-ký-tài-khoản-aws)
2. [Tạo Lambda function bằng console](#2-tạo-lambda-function-bằng-console)
3. [Gọi Lambda function bằng code editor trên console](#3-gọi-lambda-function-bằng-code-editor-trên-console)
4. [Dọn dẹp](#4-dọn-dẹp)
5. [Tài nguyên thêm và các bước tiếp theo](#5-tài-nguyên-thêm-và-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để bắt đầu với Lambda, hãy dùng Lambda console để tạo một function. Chỉ trong vài phút, bạn có thể tạo và deploy một function, rồi test nó ngay trên console.

Khi làm theo tutorial này, bạn sẽ học một số khái niệm Lambda cơ bản, như cách truyền tham số vào function bằng *event object* của Lambda. Bạn cũng sẽ học cách trả log output từ function, và cách xem log của các invocation trong Amazon CloudWatch Logs.

Để đơn giản, bạn tạo function bằng runtime Python hoặc Node.js. Với các ngôn ngữ thông dịch này, bạn có thể sửa code function trực tiếp trong code editor có sẵn của console. Với các ngôn ngữ biên dịch như Java và C#, bạn phải tạo deployment package trên máy build local rồi upload lên Lambda. Để tìm hiểu cách deploy function với runtime khác, xem các link trong phần [Tài nguyên thêm và các bước tiếp theo](#5-tài-nguyên-thêm-và-các-bước-tiếp-theo).

> **Mẹo**
>
> Để học cách xây dựng **giải pháp serverless**, xem [Serverless Developer Guide](https://docs.aws.amazon.com/serverless/latest/devguide/).

## 1. Đăng ký tài khoản AWS

**📘 Theo docs AWS**

Để bắt đầu với AWS, bạn cần một tài khoản AWS. Có hai cách đăng ký. Nếu bạn muốn kiểm soát hoàn toàn cấu hình tài khoản và nơi lưu nội dung, hoặc bạn có các workload chịu quy định như HIPAA hay FedRAMP, hãy dùng [Sign up for AWS (advanced)](https://docs.aws.amazon.com/accounts/latest/reference/getting-started.html). Nếu bạn là người dùng mới và muốn dùng một tài khoản đăng nhập sẵn có để đăng nhập AWS và tạo một môi trường AWS với các mặc định cấu hình sẵn ở một số [AWS Region](https://docs.aws.amazon.com/accounts/latest/reference/project-regions.html), hãy dùng [Sign up for AWS](https://docs.aws.amazon.com/accounts/latest/reference/sign-in-new.html).

## 2. Tạo Lambda function bằng console

**📘 Theo docs AWS**

Trong ví dụ này, function nhận một JSON object chứa hai giá trị số nguyên có nhãn `"length"` và `"width"`. Function nhân hai giá trị này để tính diện tích và trả kết quả về dưới dạng chuỗi JSON.

Function cũng in ra diện tích đã tính, cùng tên CloudWatch log group của nó. Ở phần sau của tutorial, bạn sẽ học cách dùng [CloudWatch Logs](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/WhatIsCloudWatchLogs.html) để xem bản ghi các lần gọi function.

**Để tạo Lambda function Hello world bằng console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch**.
4. Trong khung **Basic information**, ở mục **Function name**, nhập `myLambdaFunction`.
5. Ở mục **Runtime**, chọn **Node.js 24** hoặc **Python 3.14**.
6. Để **architecture** là **x86_64**, rồi chọn **Create Event Function**.

Ngoài một function đơn giản trả về thông điệp `Hello from Lambda!`, Lambda còn tạo một [execution role](03-23-01-00-lambda-intro-execution-role.md) cho function. Execution role là một AWS Identity and Access Management (IAM) role cấp cho Lambda function quyền truy cập các dịch vụ và tài nguyên AWS. Với function của bạn, role do Lambda tạo cấp các permission cơ bản để ghi vào CloudWatch Logs.

Khi bạn tạo function, Lambda gửi một event thay đổi trạng thái tới Amazon EventBridge mỗi khi function version đổi trạng thái, ví dụ khi nó chuyển thành `Active` và sẵn sàng để gọi. Bạn không cần bật gì cả. Để xử lý các event này, hãy tạo một EventBridge rule trên default event bus của tài khoản AWS. Xem thêm [Lambda Function state events in Amazon EventBridge](03-10-05-monitoring-eventbridge-function-state.md).

Dùng code editor có sẵn của console để thay code Hello world do Lambda tạo bằng code function của bạn.

### 2.1 Node.js

**Để sửa code trong console**

1. Chọn tab **Code**.

   Trong code editor có sẵn của console, bạn sẽ thấy code function do Lambda tạo. Nếu không thấy tab **index.mjs**, hãy chọn **index.mjs** trong file explorer như hình sau.

   ![Code editor của console và file index.mjs trong file explorer.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/nodejs_code_editor.png)

2. Dán code sau vào tab **index.mjs**, thay cho code do Lambda tạo.

```javascript
export const handler = async (event, context) => {
  
  const length = event.length;
  const width = event.width;
  let area = calculateArea(length, width);
  console.log(`The area is ${area}`);
        
  console.log('CloudWatch log group: ', context.logGroupName);
  
  let data = {
    "area": area,
  };
    return JSON.stringify(data);
    
  function calculateArea(length, width) {
    return length * width;
  }
};
```

3. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**Hiểu code của function**

Trước khi sang bước tiếp theo, hãy dành chút thời gian xem code function và nắm một số khái niệm chính của Lambda.

- **Lambda handler:**

  Lambda function của bạn chứa một function Node.js tên `handler`. Một Lambda function trong Node.js có thể chứa nhiều function Node.js, nhưng function *handler* luôn là điểm vào của code. Khi function được gọi, Lambda chạy method này.

  Khi bạn tạo function Hello world bằng console, Lambda tự động đặt tên handler method của function là `handler`. Đừng sửa tên của function Node.js này. Nếu sửa, Lambda sẽ không chạy được code khi bạn gọi function.

  Để tìm hiểu thêm về Lambda handler trong Node.js, xem [Define Lambda Event Function handler in Node.js](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-handler.html).

- **Lambda event object:**

  Function `handler` nhận hai tham số là `event` và `context`. *Event* trong Lambda là một tài liệu định dạng JSON chứa dữ liệu để function xử lý.

  Nếu function được một dịch vụ AWS khác gọi, event object chứa thông tin về event gây ra invocation. Ví dụ, nếu function được gọi khi một object được upload lên bucket Amazon Simple Storage Service (Amazon S3), event chứa tên bucket và object key.

  Trong ví dụ này, bạn sẽ tạo một event trên console bằng cách nhập một tài liệu JSON có hai cặp key-value.

- **Lambda context object:**

  Tham số thứ hai mà function nhận là `context`. Lambda tự động truyền *context object* vào function. Context object chứa thông tin về invocation và execution environment.

  Bạn có thể dùng context object để xuất thông tin về invocation cho mục đích giám sát. Trong ví dụ này, function dùng tham số `logGroupName` để xuất tên CloudWatch log group của nó.

  Để tìm hiểu thêm về context object trong Node.js, xem [Using the Lambda context object to retrieve Node.js Event Function information](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-context.html).

- **Logging trong Lambda:**

  Với Node.js, bạn có thể dùng các console method như `console.log` và `console.error` để gửi thông tin vào log của function. Code ví dụ dùng `console.log` để xuất diện tích đã tính và tên CloudWatch Logs group của function. Bạn cũng có thể dùng bất kỳ thư viện logging nào ghi ra `stdout` hoặc `stderr`.

  Để tìm hiểu thêm, xem [Log and monitor Node.js Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-logging.html). Để tìm hiểu logging trong runtime khác, xem các trang 'Building with' của runtime bạn quan tâm.

### 2.2 Python

**Để sửa code trong console**

1. Chọn tab **Code**.

   Trong code editor có sẵn của console, bạn sẽ thấy code function do Lambda tạo. Nếu không thấy tab **lambda_function.py**, hãy chọn **lambda_function.py** trong file explorer như hình sau.

   ![Code editor của console và file lambda_function.py trong file explorer.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/python_code_editor.png)

2. Dán code sau vào tab **lambda_function.py**, thay cho code do Lambda tạo.

```python
import json
import logging

logger = logging.getLogger()
logger.setLevel(logging.INFO)

def lambda_handler(event, context):
    
    # Get the length and width parameters from the event object. The 
    # runtime converts the event object to a Python dictionary
    length = event['length']
    width = event['width']
    
    area = calculate_area(length, width)
    print(f"The area is {area}")
        
    logger.info(f"CloudWatch logs group: {context.log_group_name}")
    
    # return the calculated area as a JSON string
    data = {"area": area}
    return json.dumps(data)
    
def calculate_area(length, width):
    return length*width
```

3. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**Hiểu code của function**

Trước khi sang bước tiếp theo, hãy dành chút thời gian xem code function và nắm một số khái niệm chính của Lambda.

- **Lambda handler:**

  Lambda function của bạn chứa một function Python tên `lambda_handler`. Một Lambda function trong Python có thể chứa nhiều function Python, nhưng function *handler* luôn là điểm vào của code. Khi function được gọi, Lambda chạy method này.

  Khi bạn tạo function Hello world bằng console, Lambda tự động đặt tên handler method của function là `lambda_handler`. Đừng sửa tên của function Python này. Nếu sửa, Lambda sẽ không chạy được code khi bạn gọi function.

  Để tìm hiểu thêm về Lambda handler trong Python, xem [Define Lambda Event Function handler in Python](https://docs.aws.amazon.com/lambda/latest/dg/python-handler.html).

- **Lambda event object:**

  Function `lambda_handler` nhận hai tham số là `event` và `context`. *Event* trong Lambda là một tài liệu định dạng JSON chứa dữ liệu để function xử lý.

  Nếu function được một dịch vụ AWS khác gọi, event object chứa thông tin về event gây ra invocation. Ví dụ, nếu function được gọi khi một object được upload lên bucket Amazon Simple Storage Service (Amazon S3), event chứa tên bucket và object key.

  Trong ví dụ này, bạn sẽ tạo một event trên console bằng cách nhập một tài liệu JSON có hai cặp key-value.

- **Lambda context object:**

  Tham số thứ hai mà function nhận là `context`. Lambda tự động truyền *context object* vào function. Context object chứa thông tin về invocation và execution environment.

  Bạn có thể dùng context object để xuất thông tin về invocation cho mục đích giám sát. Trong ví dụ này, function dùng tham số `log_group_name` để xuất tên CloudWatch log group của nó.

  Để tìm hiểu thêm về context object trong Python, xem [Using the Lambda context object to retrieve Python Event Function information](https://docs.aws.amazon.com/lambda/latest/dg/python-context.html).

- **Logging trong Lambda:**

  Với Python, bạn có thể dùng câu lệnh `print` hoặc một thư viện logging của Python để gửi thông tin vào log của function. Để minh họa sự khác nhau về những gì được ghi lại, code ví dụ dùng cả hai cách. Trong ứng dụng production, chúng tôi khuyến nghị dùng thư viện logging.

  Để tìm hiểu thêm, xem [Log and monitor Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-logging.html). Để tìm hiểu logging trong runtime khác, xem các trang 'Building with' của runtime bạn quan tâm.

## 3. Gọi Lambda function bằng code editor trên console

**📘 Theo docs AWS**

Để gọi function bằng code editor của Lambda console, hãy tạo một test event để gửi tới function. Event là một tài liệu JSON chứa hai cặp key-value với key là `"length"` và `"width"`.

**Để tạo test event**

1. Trong phần **TEST EVENTS** của code editor, chọn **Create test event**.

   ![Nút Create test event trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/test-event.png)

2. Ở mục **Event Name**, nhập **myTestEvent**.
3. Trong phần **Event JSON**, thay JSON mặc định bằng nội dung sau:

```json
{
  "length": 6,
  "width": 7
}
```

4. Chọn **Save**.

**Để test function và xem bản ghi invocation**

Trong phần **TEST EVENTS** của code editor, chọn biểu tượng run bên cạnh test event của bạn:

![Nút Run test event trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/run-test-event.png)

Khi function chạy xong, response và function log được hiển thị trong tab **OUTPUT**. Bạn sẽ thấy kết quả tương tự như sau:

**Node.js**

```
Status: Succeeded
Test Event Name: myTestEvent

Response
"{\"area\":42}"

Function Logs
START RequestId: 5c012b0a-18f7-4805-b2f6-40912935034a Version: $LATEST
2024-08-31T23:39:45.313Z	5c012b0a-18f7-4805-b2f6-40912935034a	INFO	The area is 42
2024-08-31T23:39:45.331Z	5c012b0a-18f7-4805-b2f6-40912935034a	INFO	CloudWatch log group:  /aws/lambda/myLambdaFunction
END RequestId: 5c012b0a-18f7-4805-b2f6-40912935034a
REPORT RequestId: 5c012b0a-18f7-4805-b2f6-40912935034a	Duration: 20.67 ms	Billed Duration: 21 ms	Memory Size: 128 MB	Max Memory Used: 66 MB	Init Duration: 163.87 ms

Request ID
5c012b0a-18f7-4805-b2f6-40912935034a
```

**Python**

```
Status: Succeeded
Test Event Name: myTestEvent

Response
"{\"area\": 42}"

Function Logs
START RequestId: 2d0b1579-46fb-4bf7-a6e1-8e08840eae5b Version: $LATEST
The area is 42
[INFO]	2024-08-31T23:43:26.428Z	2d0b1579-46fb-4bf7-a6e1-8e08840eae5b	CloudWatch logs group: /aws/lambda/myLambdaFunction
END RequestId: 2d0b1579-46fb-4bf7-a6e1-8e08840eae5b
REPORT RequestId: 2d0b1579-46fb-4bf7-a6e1-8e08840eae5b	Duration: 1.42 ms	Billed Duration: 2 ms	Memory Size: 128 MB	Max Memory Used: 39 MB	Init Duration: 123.74 ms

Request ID
2d0b1579-46fb-4bf7-a6e1-8e08840eae5b
```

Khi gọi function bên ngoài Lambda console, bạn phải dùng CloudWatch Logs để xem kết quả thực thi của function.

**Để xem bản ghi invocation của function trong CloudWatch Logs**

1. Mở trang [Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn log group của function (`/aws/lambda/myLambdaFunction`). Đây là tên log group mà function đã in ra console.
3. Cuộn xuống và chọn **Log stream** của những invocation bạn muốn xem.

   ![Danh sách log stream của một Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/log-stream.png)

   Bạn sẽ thấy output tương tự như sau:

**Node.js**

```
INIT_START Runtime Version: nodejs:22.v13    Runtime Version ARN: arn:aws:lambda:us-west-2::runtime:e3aaabf6b92ef8755eaae2f4bfdcb7eb8c4536a5e044900570a42bdba7b869d9
START RequestId: aba6c0fc-cf99-49d7-a77d-26d805dacd20 Version: $LATEST
2024-08-23T22:04:15.809Z    5c012b0a-18f7-4805-b2f6-40912935034a  INFO	The area is 42
2024-08-23T22:04:15.810Z    aba6c0fc-cf99-49d7-a77d-26d805dacd20  INFO  CloudWatch log group:  /aws/lambda/myLambdaFunction
END RequestId: aba6c0fc-cf99-49d7-a77d-26d805dacd20
REPORT RequestId: aba6c0fc-cf99-49d7-a77d-26d805dacd20    Duration: 17.77 ms    Billed Duration: 18 ms    Memory Size: 128 MB    Max Memory Used: 67 MB    Init Duration: 178.85 ms
```

**Python**

```
INIT_START Runtime Version: python:3.13.v16    Runtime Version ARN: arn:aws:lambda:us-west-2::runtime:ca202755c87b9ec2b58856efb7374b4f7b655a0ea3deb1d5acc9aee9e297b072
START RequestId: 9d4096ee-acb3-4c25-be10-8a210f0a9d8e Version: $LATEST
The area is 42
[INFO]	2024-09-01T00:05:22.464Z	9315ab6b-354a-486e-884a-2fb2972b7d84	CloudWatch logs group: /aws/lambda/myLambdaFunction
END RequestId: 9d4096ee-acb3-4c25-be10-8a210f0a9d8e 
REPORT RequestId: 9d4096ee-acb3-4c25-be10-8a210f0a9d8e    Duration: 1.15 ms    Billed Duration: 2 ms    Memory Size: 128 MB    Max Memory Used: 40 MB
```

**💡 Giải thích thêm**

- Test event gửi `length = 6`, `width = 7`, nên response chứa `area` bằng 42.
- Đọc dòng `REPORT`: **Duration** là thời gian chạy, **Billed Duration** là thời gian tính tiền, **Memory Size** là memory được cấp, **Max Memory Used** là memory thực dùng, **Init Duration** là thời gian khởi tạo.
- Log Python ở CloudWatch không có `Init Duration` trong dòng `REPORT`, dù có dòng `INIT_START`. Đây là output mẫu nguyên văn của docs.
- Log mẫu của docs chạy trên Node.js 22 và Python 3.13, còn hướng dẫn chọn Node.js 24 và Python 3.14, nên số phiên bản bạn thấy khi tự chạy sẽ khác.

## 4. Dọn dẹp

**📘 Theo docs AWS**

Khi làm xong với function ví dụ, hãy xóa nó. Bạn cũng có thể xóa log group lưu log của function và [execution role](03-23-01-00-lambda-intro-execution-role.md) mà console đã tạo.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa log group**

1. Mở trang [Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn log group của function (`/aws/lambda/myLambdaFunction`).
3. Chọn **Actions**, **Delete log group(s)**.
4. Trong hộp thoại **Delete log group(s)**, chọn **Delete**.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home?#/roles) của AWS Identity and Access Management (IAM) console.
2. Chọn execution role của function (ví dụ, `myLambdaFunction-role-31exxmpl`).
3. Chọn **Delete**.
4. Trong hộp thoại **Delete role**, nhập tên role, rồi chọn **Delete**.

## 5. Tài nguyên thêm và các bước tiếp theo

**📘 Theo docs AWS**

Giờ bạn đã tạo và test một Lambda function đơn giản bằng console, hãy làm các bước tiếp theo:

- Học cách thêm dependency vào function và deploy bằng deployment package .zip. Chọn ngôn ngữ bạn thích từ các link sau:
  - **Node.js**: [Deploy Node.js Lambda Event Functions with .zip file archives](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-package.html)
  - **TypeScript**: [Deploy transpiled TypeScript code in Lambda with .zip file archives](https://docs.aws.amazon.com/lambda/latest/dg/typescript-package.html)
  - **Python**: [Working with .zip file archives for Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-package.html)
  - **Ruby**: [Deploy Ruby Lambda Event Functions with .zip file archives](https://docs.aws.amazon.com/lambda/latest/dg/ruby-package.html)
  - **Java**: [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md)
  - **Go**: [Deploy Go Lambda Event Functions with .zip file archives](https://docs.aws.amazon.com/lambda/latest/dg/golang-package.html)
  - **C#**: [Build and deploy C# Lambda Event Functions with .zip file archives](https://docs.aws.amazon.com/lambda/latest/dg/csharp-package.html)
- Để học cách gọi Lambda function bằng một dịch vụ AWS khác, xem [Tutorial: Using an Amazon S3 trigger to invoke a Lambda Event Function](03-11-15-01-with-s3-example.md).
- Chọn một trong các tutorial sau để xem ví dụ phức tạp hơn về việc dùng Lambda với các dịch vụ AWS khác.
  - [Tutorial: Using Lambda with API Gateway](03-11-02-01-services-apigateway-tutorial.md): Tạo một Amazon API Gateway REST API gọi Lambda function.
  - [Using a Lambda function to access an Amazon RDS database](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-lambda-tutorial.html): Dùng Lambda function ghi dữ liệu vào database Amazon Relational Database Service (Amazon RDS) thông qua RDS Proxy.
  - [Using an Amazon S3 trigger to create thumbnail images](03-11-15-02-with-s3-tutorial.md): Dùng Lambda function tạo thumbnail mỗi khi một file ảnh được upload lên Amazon S3 bucket.
