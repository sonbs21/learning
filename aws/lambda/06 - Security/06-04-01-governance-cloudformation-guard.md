# Proactive controls for Lambda with AWS CloudFormation Guard

> Nguồn: **AWS Lambda Developer Guide — Proactive controls for Lambda with AWS CloudFormation Guard**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-cloudformation-guard.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các điểm cần lưu ý](#1-các-điểm-cần-lưu-ý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

[AWS CloudFormation Guard](https://docs.aws.amazon.com/cfn-guard/latest/ug/what-is-guard.html) là một công cụ đánh giá policy-as-code mã nguồn mở, đa dụng. Nó có thể được dùng cho governance và tuân thủ mang tính phòng ngừa, bằng cách kiểm tra các template Infrastructure as Code (IaC) và các tổ hợp dịch vụ theo các quy tắc policy. Các quy tắc này có thể được tùy chỉnh theo yêu cầu của đội hoặc tổ chức. Với Lambda function, các quy tắc Guard có thể được dùng để kiểm soát việc tạo tài nguyên và cập nhật cấu hình, bằng cách định nghĩa các cài đặt thuộc tính bắt buộc khi tạo hoặc cập nhật một Lambda function.

Quản trị viên tuân thủ định nghĩa danh sách các biện pháp kiểm soát và policy governance bắt buộc cho việc deploy và cập nhật Lambda function. Quản trị viên platform triển khai các biện pháp kiểm soát trong CI/CD pipeline, dưới dạng webhook kiểm tra pre-commit với các code repository, và cung cấp cho lập trình viên các công cụ dòng lệnh để kiểm tra template và code trên máy cá nhân. Lập trình viên viết code, kiểm tra template bằng công cụ dòng lệnh, rồi commit code vào repository; sau đó code được tự động kiểm tra qua CI/CD pipeline trước khi deploy vào một môi trường AWS.

Với Guard, bạn có thể [viết các quy tắc](https://docs.aws.amazon.com/cfn-guard/latest/ug/writing-rules.html) và triển khai các biện pháp kiểm soát bằng một ngôn ngữ chuyên biệt (domain-specific language) như sau.

![Quy tắc Guard gồm loại tài nguyên, tên thuộc tính, toán tử, giá trị biểu thức và chú thích tùy chọn.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-cloudformation-guard.png)

Ví dụ, giả sử bạn muốn đảm bảo lập trình viên chỉ chọn các runtime mới nhất. Bạn có thể chỉ định hai policy khác nhau, một để nhận diện các [runtime](../03%20-%20Event%20Functions/03-05-00-lambda-runtimes.md) đã bị deprecated và một để nhận diện các runtime sắp bị deprecated. Để làm vậy, bạn có thể viết file `etc/rules.guard` sau:

```
let lambda_functions = Resources.*[
    Type == "AWS::Lambda::Function"
]

rule lambda_already_deprecated_runtime when %lambda_functions !empty {
    %lambda_functions {
        Properties {
            when Runtime exists {
                Runtime !in ["dotnetcore3.1", "nodejs12.x", "python3.6", "python2.7", "dotnet5.0", "dotnetcore2.1", "ruby2.5", "nodejs10.x", "nodejs8.10", "nodejs4.3", "nodejs6.10", "dotnetcore1.0", "dotnetcore2.0", "nodejs4.3-edge", "nodejs"] <<Lambda function is using a deprecated runtime.>>
            }
        }
    }
}

rule lambda_soon_to_be_deprecated_runtime when %lambda_functions !empty {
    %lambda_functions {
        Properties {
            when Runtime exists {
                Runtime !in ["nodejs16.x", "nodejs14.x", "python3.7", "java8", "dotnet7", "go1.x", "ruby2.7", "provided"] <<Lambda function is using a runtime that is targeted for deprecation.>>
            }
        }
    }
}
```

Bây giờ giả sử bạn viết CloudFormation template `iac/lambda.yaml` sau, định nghĩa một Lambda function:

```yaml
  Fn:
    Type: AWS::Lambda::Function
    Properties:
      Runtime: python3.7
      CodeUri: src
      Handler: fn.handler
      Role: !GetAtt FnRole.Arn
      Layers:
        - arn:aws:lambda:us-east-1:111122223333:layer:LambdaInsightsExtension:35
```

Sau khi [cài đặt](https://docs.aws.amazon.com/cfn-guard/latest/ug/setting-up.html) tiện ích Guard, kiểm tra template của bạn:

```
cfn-guard validate --rules etc/rules.guard --data iac/lambda.yaml
```

Output trông như sau:

```
lambda.yaml Status = FAIL
FAILED rules
rules.guard/lambda_soon_to_be_deprecated_runtime
---
Evaluating data lambda.yaml against rules rules.guard
Number of non-compliant resources 1
Resource = Fn {
  Type      = AWS::Lambda::Function
  Rule = lambda_soon_to_be_deprecated_runtime {
    ALL {
      Check =  Runtime not IN  ["nodejs16.x","nodejs14.x","python3.7","java8","dotnet7","go1.x","ruby2.7","provided"] {
        ComparisonError {
          Message          = Lambda function is using a runtime that is targeted for deprecation.
          Error            = Check was not compliant as property [/Resources/Fn/Properties/Runtime[L:88,C:15]] was not present in [(resolved, Path=[L:0,C:0] Value=["nodejs16.x","nodejs14.x","python3.7","java8","dotnet7","go1.x","ruby2.7","provided"])]
        }
          PropertyPath    = /Resources/Fn/Properties/Runtime[L:88,C:15]
          Operator        = NOT IN
          Value           = "python3.7"
          ComparedWith    = [["nodejs16.x","nodejs14.x","python3.7","java8","dotnet7","go1.x","ruby2.7","provided"]]
          Code:
               86.  Fn:
               87.    Type: AWS::Lambda::Function
               88.    Properties:
               89.      Runtime: python3.7
               90.      CodeUri: src
               91.      Handler: fn.handler

      }
    }
  }
}
```

Với Guard, lập trình viên có thể thấy ngay trên máy cá nhân rằng họ cần cập nhật template để dùng một runtime được tổ chức cho phép. Việc này diễn ra trước khi commit vào code repository rồi thất bại ở các bước kiểm tra trong CI/CD pipeline. Nhờ vậy, lập trình viên nhận được phản hồi về cách phát triển template tuân thủ và dành thời gian viết code mang lại giá trị kinh doanh. Biện pháp kiểm soát này có thể được áp dụng trên máy cá nhân của lập trình viên, trong webhook kiểm tra pre-commit, và/hoặc trong CI/CD pipeline trước khi deploy.

**💡 Giải thích thêm**

Cách đọc quy tắc trong ví dụ:

1. `let lambda_functions = …` lọc ra mọi tài nguyên kiểu Lambda function.
2. `when %lambda_functions !empty` chỉ chạy quy tắc nếu template có function.
3. `Runtime !in […]` báo lỗi nếu runtime nằm trong danh sách cấm.
4. Phần trong `<<…>>` là thông báo lỗi.

Với Java, chỉ cần kiểm tra runtime của bạn không nằm trong danh sách. Danh sách trong ví dụ đã cũ, hãy lấy ngày thật từ trang [Lambda runtimes](../03%20-%20Event%20Functions/03-05-00-lambda-runtimes.md).

Template ví dụ có chỗ chưa khớp: `CodeUri` là thuộc tính của `AWS::Serverless::Function` (SAM), còn `AWS::Lambda::Function` dùng `Code`. Điều này không ảnh hưởng tới Guard vì quy tắc chỉ xét `Runtime`.

## 1. Các điểm cần lưu ý

**📘 Theo docs AWS**

Nếu bạn dùng template AWS Serverless Application Model (AWS SAM) để định nghĩa Lambda function, hãy lưu ý rằng bạn cần cập nhật quy tắc Guard để tìm loại tài nguyên `AWS::Serverless::Function` như sau.

```
let lambda_functions = Resources.*[
    Type == "AWS::Serverless::Function"
]
```

Guard cũng yêu cầu các thuộc tính nằm trong định nghĩa tài nguyên. Trong khi đó, template AWS SAM cho phép chỉ định thuộc tính trong một phần [Globals](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-specification-template-anatomy-globals.html) riêng. Các thuộc tính được định nghĩa trong phần Globals không được kiểm tra bằng các quy tắc Guard của bạn.

Như nêu trong [tài liệu](https://docs.aws.amazon.com/cfn-guard/latest/ug/troubleshooting.html) xử lý sự cố của Guard, hãy lưu ý rằng Guard không hỗ trợ các intrinsic dạng viết tắt như `!GetAtt` hoặc `!Sub`, mà yêu cầu dùng dạng đầy đủ: `Fn::GetAtt` và `Fn::Sub`. ([Ví dụ ở trên](#0-phần-mở-đầu) không đánh giá thuộc tính Role, nên intrinsic dạng viết tắt được dùng cho đơn giản.)

**💡 Giải thích thêm**

Điểm về `Globals` dễ bỏ sót: nhiều dự án SAM đặt `Runtime` ở `Globals`. Khi đó Guard không thấy `Runtime` trong function, bỏ qua quy tắc (`when Runtime exists`) và vẫn báo đạt.
