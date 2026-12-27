# Using AWS Lambda with CloudFormation

> Nguồn: **AWS Lambda Developer Guide — Using AWS Lambda with CloudFormation**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-cloudformation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Trong một AWS CloudFormation template, bạn có thể chỉ định một Lambda Event Function làm đích của một custom resource. Dùng custom resource để xử lý tham số, lấy giá trị cấu hình, hoặc gọi các AWS service khác trong các sự kiện vòng đời của stack.

Ví dụ sau gọi một function được định nghĩa ở chỗ khác trong template.

**Ví dụ – Định nghĩa custom resource**

```
Resources:
  primerinvoke:
    Type: AWS::CloudFormation::CustomResource
    Version: "1.0"
    Properties:
      ServiceToken: !GetAtt primer.Arn
      FunctionName: !Ref randomerror
```

Service token là Amazon Resource Name (ARN) của function mà CloudFormation gọi khi bạn tạo, cập nhật hoặc xóa stack. Bạn cũng có thể thêm các property khác như `FunctionName`, và CloudFormation truyền chúng nguyên vẹn tới function.

CloudFormation gọi Lambda Event Function của bạn theo kiểu [bất đồng bộ](03-08-02-00-invocation-async.md), với một event chứa callback URL.

**Ví dụ – Message event của CloudFormation**

```
{
    "RequestType": "Create",
    "ServiceToken": "arn:aws:lambda:us-east-1:123456789012:function:lambda-error-processor-primer-14ROR2T3JKU66",
    "ResponseURL": "https://cloudformation-custom-resource-response-useast1.s3-us-east-1.amazonaws.com/arn%3Aaws%3Acloudformation%3Aus-east-1%3A123456789012%3Astack/lambda-error-processor/1134083a-2608-1e91-9897-022501a2c456%7Cprimerinvoke%7C5d478078-13e9-baf0-464a-7ef285ecc786?AWSAccessKeyId=AKIAIOSFODNN7EXAMPLE&Expires=1555451971&Signature=28UijZePE5I4dvukKQqM%2F9Rf1o4%3D",
    "StackId": "arn:aws:cloudformation:us-east-1:123456789012:stack/lambda-error-processor/1134083a-2608-1e91-9897-022501a2c456",
    "RequestId": "5d478078-13e9-baf0-464a-7ef285ecc786",
    "LogicalResourceId": "primerinvoke",
    "ResourceType": "AWS::CloudFormation::CustomResource",
    "ResourceProperties": {
        "ServiceToken": "arn:aws:lambda:us-east-1:123456789012:function:lambda-error-processor-primer-14ROR2T3JKU66",
        "FunctionName": "lambda-error-processor-randomerror-ZWUC391MQAJK"
    }
}
```

Function chịu trách nhiệm trả một response về callback URL để báo thành công hay thất bại. Để xem cú pháp response đầy đủ, xem [Custom resource response objects](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/crpg-ref-responses.html).

**Ví dụ – Response của CloudFormation custom resource**

```
{
    "Status": "SUCCESS",
    "PhysicalResourceId": "2019/04/18/[$LATEST]b3d1bfc65f19ec610654e4d9b9de47a0",
    "StackId": "arn:aws:cloudformation:us-east-1:123456789012:stack/lambda-error-processor/1134083a-2608-1e91-9897-022501a2c456",
    "RequestId": "5d478078-13e9-baf0-464a-7ef285ecc786",
    "LogicalResourceId": "primerinvoke"
}
```

CloudFormation cung cấp một library tên là `cfn-response` lo việc gửi response. Nếu bạn định nghĩa function ngay trong template, bạn có thể require library này theo tên. Khi đó CloudFormation thêm library vào deployment package mà nó tạo cho function.

Nếu function mà Custom Resource dùng có gắn [Elastic Network Interface](03-07-09-configuration-vpc.md), thêm các resource sau vào VPC policy, trong đó **region** là Region của function, bỏ các dấu gạch ngang. Ví dụ, `us-east-1` thành `useast1`. Việc này cho phép Custom Resource phản hồi tới callback URL, nơi gửi tín hiệu trở lại CloudFormation stack.

```
arn:aws:s3:::cloudformation-custom-resource-response-region",
"arn:aws:s3:::cloudformation-custom-resource-response-region/*",
```

Function ví dụ sau gọi một function thứ hai. Nếu lời gọi thành công, function gửi response thành công tới CloudFormation và việc cập nhật stack tiếp tục. Template dùng resource type [AWS::Serverless::Function](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-resource-function.html) do AWS Serverless Application Model cung cấp.

**Ví dụ – Function của custom resource**

```
Transform: 'AWS::Serverless-2016-10-31'
Resources:
  primer:
    Type: AWS::Serverless::Function
    Properties:
      Handler: index.handler
      Runtime: nodejs16.x
      InlineCode: |
        var aws = require('aws-sdk');
        var response = require('cfn-response');
        exports.handler = function(event, context) {
            // For Delete requests, immediately send a SUCCESS response.
            if (event.RequestType == "Delete") {
                response.send(event, context, "SUCCESS");
                return;
            }
            var responseStatus = "FAILED";
            var responseData = {};
            var functionName = event.ResourceProperties.FunctionName
            var lambda = new aws.Lambda();
            lambda.invoke({ FunctionName: functionName }, function(err, invokeResult) {
                if (err) {
                    responseData = {Error: "Invoke call failed"};
                    console.log(responseData.Error + ":\n", err);
                }
                else responseStatus = "SUCCESS";
                response.send(event, context, responseStatus, responseData);
            });
        };
      Description: Invoke a function to create a log stream.
      MemorySize: 128
      Timeout: 8
      Role: !GetAtt role.Arn
      Tracing: Active
```

Nếu function mà custom resource gọi không được định nghĩa trong template, bạn có thể lấy source code của `cfn-response` từ [cfn-response module](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/cfn-lambda-function-code-cfnresponsemodule.html) trong AWS CloudFormation User Guide.

Để biết thêm thông tin về custom resource, xem [Custom resources](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/template-custom-resources.html) trong *AWS CloudFormation User Guide*.

**💡 Giải thích thêm**

Luồng hoạt động:

1. Bạn tạo, cập nhật hoặc xóa stack.
2. CloudFormation gọi bất đồng bộ function có ARN trong `ServiceToken`, kèm `RequestType` và `ResponseURL`.
3. Function làm việc của nó, rồi gửi `SUCCESS` hoặc `FAILED` tới `ResponseURL`.
4. Nhận được `SUCCESS`, CloudFormation tiếp tục.

Vì lời gọi là bất đồng bộ, giá trị function `return` không tới được CloudFormation. Response phải được gửi tới callback URL, kể cả khi có lỗi và kể cả với `RequestType` là `Delete`, như code mẫu làm.

Hai điểm cần sửa trong mẫu của AWS:

- Đoạn S3 ARN bị thiếu dấu `"` mở ở dòng đầu.
- Function mẫu dùng `nodejs16.x`, một runtime cũ. Xem [Lambda runtimes](03-05-00-lambda-runtimes.md) để chọn runtime còn được hỗ trợ.
