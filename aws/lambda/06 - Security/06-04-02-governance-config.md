# Implement preventative controls for Lambda with AWS Config

> Nguồn: **AWS Lambda Developer Guide — Implement preventative controls for Lambda with AWS Config**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-config.html>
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

Điều thiết yếu là đảm bảo tuân thủ trong các ứng dụng serverless càng sớm càng tốt trong quy trình phát triển. Trong chủ đề này, chúng tôi trình bày cách triển khai các biện pháp kiểm soát phòng ngừa bằng [AWS Config](https://docs.aws.amazon.com/config/latest/developerguide/WhatIsConfig.html). Với AWS Config, bạn có thể triển khai các kiểm tra tuân thủ sớm hơn trong quy trình phát triển và triển khai cùng các biện pháp kiểm soát đó trong CI/CD pipeline. Việc này cũng chuẩn hóa các biện pháp kiểm soát trong một kho quy tắc được quản lý tập trung, để bạn có thể áp dụng chúng nhất quán trên các AWS account.

Ví dụ, giả sử các quản trị viên tuân thủ của bạn định nghĩa một yêu cầu để đảm bảo mọi Lambda function đều có AWS X-Ray tracing. Với chế độ proactive của AWS Config, bạn có thể chạy các kiểm tra tuân thủ trên tài nguyên Lambda function trước khi deploy, giảm rủi ro deploy các Lambda function cấu hình sai và tiết kiệm thời gian cho lập trình viên nhờ phản hồi nhanh hơn về các template infrastructure as code. Dưới đây là hình minh họa luồng kiểm soát phòng ngừa với AWS Config:

![Các request CloudFormation phải vượt qua các AWS Config rule trước khi cấp phát tài nguyên.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-1.png)

Xét một yêu cầu rằng mọi Lambda function phải bật tracing. Đáp lại, đội platform xác định cần có một AWS Config rule cụ thể chạy ở chế độ proactive trên mọi account. Rule này đánh dấu bất kỳ Lambda function nào thiếu cấu hình X-Ray tracing là một tài nguyên không tuân thủ. Đội phát triển một rule, đóng gói nó trong một [conformance pack](https://docs.aws.amazon.com/config/latest/developerguide/conformance-packs.html), và deploy conformance pack trên mọi AWS account để đảm bảo mọi account trong tổ chức áp dụng đồng nhất các biện pháp kiểm soát này. Bạn có thể viết rule bằng cú pháp AWS CloudFormation Guard 2.x.x, có dạng sau:

```
rule name when condition { assertion }
```

Dưới đây là một Guard rule mẫu kiểm tra để đảm bảo Lambda function đã bật tracing:

```
rule lambda_tracing_check {
  when configuration.tracingConfig exists {
      configuration.tracingConfig.mode == "Active"
  }
}
```

Đội platform tiến thêm một bước bằng cách bắt buộc mọi lần deploy AWS CloudFormation đều invoke một [hook](https://docs.aws.amazon.com/cloudformation-cli/latest/userguide/hooks-structure.html) pre-create/update. Họ chịu hoàn toàn trách nhiệm phát triển hook này và cấu hình pipeline, tăng cường kiểm soát tập trung các quy tắc tuân thủ và duy trì việc áp dụng nhất quán trên mọi lần deploy. Để phát triển, đóng gói và đăng ký một hook, xem [Developing AWS CloudFormation Hooks](https://docs.aws.amazon.com/cloudformation-cli/latest/hooks-userguide/hooks-develop.html) trong tài liệu CloudFormation Command Line Interface (CFN-CLI). Bạn có thể dùng [CloudFormation CLI](https://docs.aws.amazon.com/cloudformation-cli/latest/userguide/initiating-hooks-project-python.html) để tạo project hook:

```
cfn init
```

Lệnh này hỏi bạn một số thông tin cơ bản về project hook và tạo một project có các file sau:

```
README.md
<hook-name>.json
rpdk.log
src/handler.py
template.yml
hook-role.yaml
```

Là người phát triển hook, bạn cần thêm loại tài nguyên đích mong muốn vào file cấu hình `<hook-name>.json`. Trong cấu hình dưới đây, một hook được cấu hình để thực thi trước khi bất kỳ Lambda function nào được tạo bằng CloudFormation. Bạn cũng có thể thêm các handler tương tự cho các action `preUpdate` và `preDelete`.

```
    "handlers": {
        "preCreate": {
            "targetNames": [
                "AWS::Lambda::Function"
            ],
            "permissions": []
        }
    }
```

Bạn cũng cần đảm bảo CloudFormation hook có quyền phù hợp để gọi các AWS Config API. Bạn có thể làm điều đó bằng cách cập nhật file định nghĩa role tên `hook-role.yaml`. File định nghĩa role có trust policy sau theo mặc định, cho phép CloudFormation assume role.

```yaml
      AssumeRolePolicyDocument:
        Version: '2012-10-17'
        Statement:
          - Effect: Allow
            Principal:
              Service:
                - hooks.cloudformation.amazonaws.com
                - resources.cloudformation.amazonaws.com
```

Để cho phép hook này gọi các config API, bạn phải thêm các quyền sau vào Policy statement. Sau đó bạn submit project hook bằng lệnh `cfn submit`, khi đó CloudFormation tạo một role cho bạn với các quyền cần thiết.

```yaml
      Policies:
        - PolicyName: HookTypePolicy
          PolicyDocument:
            Version: '2012-10-17'
            Statement:
              - Effect: Allow
                Action:
                  - "config:Describe*"
                  - "config:Get*"
                  - "config:List*"
                  - "config:SelectResourceConfig"
                Resource: "*
```

Tiếp theo, bạn cần viết một Lambda function trong file `src/handler.py`. Trong file này, bạn thấy các method tên `preCreate`, `preUpdate` và `preDelete` đã được tạo sẵn khi bạn khởi tạo project. Mục tiêu của bạn là viết một function chung, tái sử dụng được, gọi API `StartResourceEvaluation` của AWS Config ở chế độ proactive bằng AWS SDK for Python (Boto3). Lời gọi API này nhận thuộc tính tài nguyên làm input và đánh giá tài nguyên theo định nghĩa rule.

```python
def validate_lambda_tracing_config(resource_type, function_properties: MutableMapping[str, Any]) -> ProgressEvent:
  LOG.info("Fetching proactive data")
  config_client = boto3.client('config')
  resource_specs = {
      'ResourceId': 'MyFunction',
      'ResourceType': resource_type,
      'ResourceConfiguration': json.dumps(function_properties),
      'ResourceConfigurationSchemaType': 'CFN_RESOURCE_SCHEMA'
  }
  LOG.info("Resource Specifications:", resource_specs)
  eval_response = config_client.start_resource_evaluation(EvaluationMode='PROACTIVE', ResourceDetails=resource_specs, EvaluationTimeout=60)
  ResourceEvaluationId = eval_response.ResourceEvaluationId
  compliance_response = config_client.get_compliance_details_by_resource(ResourceEvaluationId=ResourceEvaluationId)
  LOG.info("Compliance Verification:", compliance_response.EvaluationResults[0].ComplianceType)
  if "NON_COMPLIANT" == compliance_response.EvaluationResults[0].ComplianceType:
      return ProgressEvent(status=OperationStatus.FAILED, message="Lambda function found with no tracing enabled : FAILED", errorCode=HandlerErrorCode.NonCompliant)
  else:
      return ProgressEvent(status=OperationStatus.SUCCESS, message="Lambda function found with tracing enabled : PASS.")
```

Bây giờ bạn có thể gọi function chung từ handler cho hook pre-create. Dưới đây là một ví dụ về handler:

```python
@hook.handler(HookInvocationPoint.CREATE_PRE_PROVISION)
def pre_create_handler(
        session: Optional[SessionProxy],
        request: HookHandlerRequest,
        callback_context: MutableMapping[str, Any],
        type_configuration: TypeConfigurationModel
) -> ProgressEvent:
    LOG.info("Starting execution of the hook")
    target_name = request.hookContext.targetName
    LOG.info("Target Name:", target_name)
    if "AWS::Lambda::Function" == target_name:
        return validate_lambda_tracing_config(target_name,
            request.hookContext.targetModel.get("resourceProperties")
        )
    else:
        raise exceptions.InvalidRequest(f"Unknown target type: {target_name}")
```

Sau bước này, bạn có thể đăng ký hook và cấu hình nó để lắng nghe mọi event tạo AWS Lambda function.

Một lập trình viên chuẩn bị template infrastructure as code (IaC) cho một microservice serverless dùng Lambda. Việc chuẩn bị này gồm tuân thủ các tiêu chuẩn nội bộ, sau đó test cục bộ và commit template vào repository. Dưới đây là một IaC template ví dụ:

```yaml
  MyLambdaFunction:
  Type: 'AWS::Lambda::Function'
  Properties:
    Handler: index.handler
    Role: !GetAtt LambdaExecutionRole.Arn
    FunctionName: MyLambdaFunction
    Code:
      ZipFile: |
        import json

        def handler(event, context):
            return {
                'statusCode': 200,
                'body': json.dumps('Hello World!')
            }
    Runtime: python3.14
    TracingConfig:
        Mode: PassThrough
    MemorySize: 256
    Timeout: 10
```

Trong quy trình CI/CD, khi CloudFormation template được deploy, dịch vụ CloudFormation invoke hook pre-create/update ngay trước khi cấp phát loại tài nguyên `AWS::Lambda::Function`. Hook dùng các AWS Config rule chạy ở chế độ proactive để xác minh rằng cấu hình Lambda function có cấu hình tracing bắt buộc. Response từ hook quyết định bước tiếp theo.

Nếu tuân thủ, hook báo thành công, và CloudFormation tiếp tục cấp phát tài nguyên. Nếu không, việc deploy CloudFormation stack thất bại, pipeline dừng ngay lập tức, và hệ thống ghi lại chi tiết để xem xét sau. Các thông báo tuân thủ được gửi tới các bên liên quan.

Bạn có thể tìm thông tin hook thành công/thất bại trong CloudFormation console:

![Thông tin hook thành công/thất bại trong CloudFormation console.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-2.png)

Nếu bạn đã bật log cho CloudFormation hook, bạn có thể thu được kết quả đánh giá của hook. Dưới đây là một log mẫu cho một hook có trạng thái failed, cho biết Lambda function chưa bật X-Ray:

![Log mẫu cho một hook có trạng thái failed.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-3.png)

Nếu lập trình viên chọn thay đổi IaC để cập nhật giá trị `TracingConfig Mode` thành `Active` và deploy lại, hook thực thi thành công và stack tiếp tục tạo tài nguyên Lambda.

![CloudFormation console hiển thị việc deploy tài nguyên thành công.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-4.png)

Bằng cách này, bạn có thể triển khai các biện pháp kiểm soát phòng ngừa với AWS Config ở chế độ proactive khi phát triển và deploy tài nguyên serverless trong AWS account. Bằng cách tích hợp các AWS Config rule vào CI/CD pipeline, bạn có thể nhận diện và tùy chọn chặn các lần deploy tài nguyên không tuân thủ, như Lambda function thiếu cấu hình tracing đang hoạt động. Điều này đảm bảo chỉ các tài nguyên tuân thủ các policy governance mới nhất được deploy vào môi trường AWS của bạn.

**💡 Giải thích thêm**

Luồng của cả trang, rút gọn:

1. Lập trình viên deploy một CloudFormation template.
2. Trước khi tạo function, CloudFormation gọi hook.
3. Hook hỏi AWS Config: cấu hình này có đạt không?
4. Đạt thì tạo function, không đạt thì stack thất bại.

Khác với [Guard chạy trên máy](06-04-01-governance-cloudformation-guard.md), hook chạy phía AWS nên lập trình viên không bỏ qua được.

Code mẫu trong trang chỉ nên xem để hiểu ý tưởng, vì có vài lỗi:

| Chỗ | Vấn đề |
| --- | --- |
| Quyền trong `hook-role.yaml` | `Resource: "*` thiếu dấu ngoặc kép đóng. Danh sách action cũng không có `config:StartResourceEvaluation`, là API mà code gọi |
| `eval_response.ResourceEvaluationId` | Boto3 trả về dict, phải viết `eval_response["ResourceEvaluationId"]` |
| Đọc kết quả ngay sau khi bắt đầu đánh giá | Việc đánh giá chạy bất đồng bộ, cần chờ tới khi có kết quả |
| Template cuối | `Type` và `Properties` phải thụt vào dưới `MyLambdaFunction` |
