# Deploy Lambda durable functions with Infrastructure as Code

> Nguồn: **AWS Lambda Developer Guide — Deploy Lambda durable functions with Infrastructure as Code**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-getting-started-iac.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** tab Python của ví dụ AWS CDK ở mục 1.2. Trang gốc không có ví dụ Java nên giữ TypeScript.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Durable functions từ file ZIP](#1-durable-functions-từ-file-zip)
   - [1.1. AWS CloudFormation](#11-aws-cloudformation)
   - [1.2. AWS CDK](#12-aws-cdk)
   - [1.3. AWS Serverless Application Model](#13-aws-serverless-application-model)
   - [1.4. Terraform](#14-terraform)
2. [Durable functions từ OCI container image](#2-durable-functions-từ-oci-container-image)
   - [2.1. AWS CDK](#21-aws-cdk)
   - [2.2. AWS Serverless Application Model](#22-aws-serverless-application-model)
3. [Các pattern cấu hình chung](#3-các-pattern-cấu-hình-chung)
4. [Bước tiếp theo](#4-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể deploy Lambda durable functions bằng các công cụ Infrastructure as Code (IaC) như AWS CloudFormation, AWS CDK, AWS Serverless Application Model hoặc Terraform. Các công cụ này cho phép bạn định nghĩa function, execution role và quyền bằng code, giúp việc deploy lặp lại được và quản lý được bằng version control.

Cả ba công cụ đều yêu cầu bạn:

- Bật durable execution trên function
- Cấp quyền checkpoint cho execution role
- Publish một phiên bản hoặc tạo một alias (durable functions yêu cầu qualified ARN)

**💡 Giải thích thêm**

Trang gốc viết "cả ba công cụ" nhưng liệt kê bốn; ba yêu cầu trên áp dụng cho cả bốn.

## 1. Durable functions từ file ZIP

### 1.1. AWS CloudFormation

**📘 Theo docs AWS**

Dùng CloudFormation để định nghĩa durable function trong một template. Ví dụ sau tạo một durable function với các quyền cần thiết.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: Lambda durable function example

Resources:
  DurableFunctionRole:
    Type: AWS::IAM::Role
    Properties:
      AssumeRolePolicyDocument:
        Version: '2012-10-17'		 	 	 
        Statement:
          - Effect: Allow
            Principal:
              Service: lambda.amazonaws.com
            Action: sts:AssumeRole
      ManagedPolicyArns:
        - arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy

  DurableFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: myDurableFunction
      Runtime: nodejs22.x
      Handler: index.handler
      Role: !GetAtt DurableFunctionRole.Arn
      Code:
        ZipFile: |
          // Your durable function code here
          export const handler = async (event, context) => {
            return { statusCode: 200 };
          };
      DurableConfig:
        ExecutionTimeout: 3600
        RetentionPeriodInDays: 7

  DurableFunctionVersion:
    Type: AWS::Lambda::Version
    Properties:
      FunctionName: !Ref DurableFunction
      Description: Initial version

  DurableFunctionAlias:
    Type: AWS::Lambda::Alias
    Properties:
      FunctionName: !Ref DurableFunction
      FunctionVersion: !GetAtt DurableFunctionVersion.Version
      Name: prod

Outputs:
  FunctionArn:
    Description: Durable function ARN
    Value: !GetAtt DurableFunction.Arn
  AliasArn:
    Description: Function alias ARN (use this for invocations)
    Value: !Ref DurableFunctionAlias
```

**Để deploy template**

```bash
aws cloudformation deploy \
  --template-file template.yaml \
  --stack-name my-durable-function-stack \
  --capabilities CAPABILITY_IAM
```

**💡 Giải thích thêm**

Code trong `ZipFile` của template chỉ để giữ chỗ: handler chưa được bọc bằng `withDurableExecution`, nên bạn cần thay bằng code durable function thật.

### 1.2. AWS CDK

**📘 Theo docs AWS**

Với AWS CDK, bạn có thể định nghĩa hạ tầng bằng ngôn ngữ lập trình. Các ví dụ sau cho thấy cách tạo một durable function bằng TypeScript và Python.

**TypeScript**

```typescript
import * as cdk from 'aws-cdk-lib';
import * as lambda from 'aws-cdk-lib/aws-lambda';
import * as iam from 'aws-cdk-lib/aws-iam';
import { Construct } from 'constructs';

export class DurableFunctionStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props?: cdk.StackProps) {
    super(scope, id, props);

    // Create the durable function
    const durableFunction = new lambda.Function(this, 'DurableFunction', {
      runtime: lambda.Runtime.NODEJS_22_X,
      handler: 'index.handler',
      code: lambda.Code.fromAsset('lambda'),
      functionName: 'myDurableFunction',
      durableConfig: { executionTimeout: Duration.hours(1), retentionPeriod: Duration.days(30) },
    });

    // Create version and alias
    const version = durableFunction.currentVersion;
    const alias = new lambda.Alias(this, 'ProdAlias', {
      aliasName: 'prod',
      version: version,
    });

    // Output the alias ARN
    new cdk.CfnOutput(this, 'FunctionAliasArn', {
      value: alias.functionArn,
      description: 'Use this ARN to invoke the durable function',
    });
  }
}
```

**Để deploy CDK stack**

```bash
cdk deploy
```

### 1.3. AWS Serverless Application Model

**📘 Theo docs AWS**

AWS SAM đơn giản hóa CloudFormation template cho các ứng dụng serverless. Template sau tạo một durable function bằng AWS SAM.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: Lambda durable function with SAM

Resources:
  DurableFunction:
    Type: AWS::Serverless::Function
    Properties:
      FunctionName: myDurableFunction
      Runtime: nodejs22.x
      Handler: index.handler
      CodeUri: ./src
      DurableConfig:
        ExecutionTimeout: 3600
        RetentionPeriodInDays: 7
      Policies:
        - arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy
      AutoPublishAlias: prod

Outputs:
  FunctionArn:
    Description: Durable function ARN
    Value: !GetAtt DurableFunction.Arn
  AliasArn:
    Description: Function alias ARN (use this for invocations)
    Value: !Ref DurableFunction.Alias
```

**Để deploy SAM template**

```bash
sam build
sam deploy --guided
```

### 1.4. Terraform

**📘 Theo docs AWS**

Terraform là một công cụ IaC mã nguồn mở phổ biến có hỗ trợ AWS resource. Ví dụ sau tạo một durable function bằng Terraform, dùng AWS provider phiên bản 6.25.0 trở lên.

```hcl
terraform {
  required_version = ">= 1.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = ">= 6.25.0"
    }
  }
}

provider "aws" {
  region = "us-east-2"
}

# IAM Role for Lambda Function
resource "aws_iam_role" "lambda_role" {
  name = "durable-function-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action = "sts:AssumeRole"
      Effect = "Allow"
      Principal = {
        Service = "lambda.amazonaws.com"
      }
    }]
  })
}

# Attach durable execution policy for checkpoint operations
resource "aws_iam_role_policy_attachment" "lambda_durable" {
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy"
  role       = aws_iam_role.lambda_role.name
}

# Lambda Function with Durable Execution enabled
resource "aws_lambda_function" "durable_function" {
  filename      = "function.zip"
  function_name = "myDurableFunction"
  role          = aws_iam_role.lambda_role.arn
  handler       = "index.handler"
  runtime       = "nodejs22.x"
  timeout       = 30
  memory_size   = 512

  durable_config {
    execution_timeout = 900
    retention_period  = 7
  }
}

# Publish a version
resource "aws_lambda_alias" "prod" {
  name             = "prod"
  function_name    = aws_lambda_function.durable_function.function_name
  function_version = aws_lambda_function.durable_function.version
}

output "function_arn" {
  description = "ARN of the Lambda function"
  value       = aws_lambda_function.durable_function.arn
}

output "alias_arn" {
  description = "ARN of the function alias (use this for invocations)"
  value       = aws_lambda_alias.prod.arn
}
```

**Để deploy bằng Terraform**

```bash
terraform init
terraform plan
terraform apply
```

> **Lưu ý**
>
> Việc Terraform hỗ trợ Lambda durable functions yêu cầu AWS provider phiên bản 6.25.0 trở lên. Hãy cập nhật phiên bản provider nếu bạn đang dùng bản cũ hơn.

**💡 Giải thích thêm**

Mẫu Terraform không đặt `publish = true` cho `aws_lambda_function`, nên `aws_lambda_function.durable_function.version` là `$LATEST` và alias trỏ tới `$LATEST` chứ không phải một phiên bản cố định. Muốn đúng yêu cầu "publish một phiên bản" ở phần mở đầu, thêm `publish = true` vào resource function.

## 2. Durable functions từ OCI container image

**📘 Theo docs AWS**

Bạn cũng có thể tạo durable functions dựa trên container image. Để xem hướng dẫn build container image, xem [Supported runtimes for durable functions](03-12-08-01-durable-supported-runtimes.md).

### 2.1. AWS CDK

**📘 Theo docs AWS**

Với AWS CDK, bạn có thể định nghĩa hạ tầng bằng ngôn ngữ lập trình. Các ví dụ sau cho thấy cách tạo một durable function bằng TypeScript từ một container image.

```typescript
import * as cdk from 'aws-cdk-lib';
import * as lambda from 'aws-cdk-lib/aws-lambda';
import * as iam from 'aws-cdk-lib/aws-iam';
import { Construct } from 'constructs';

export class DurableFunctionStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props?: cdk.StackProps) {
    super(scope, id, props);

    // Create the durable function
    const durableFunction = new lambda.DockerImageFunction(this, 'DurableFunction', {
      code: lambda.DockerImageCode.fromImageAsset('./lambda', {
        platform: cdk.aws_ecr_assets.Platform.LINUX_AMD64,
      }),
      functionName: 'myDurableFunction',
      memorySize: 512,
      timeout: cdk.Duration.seconds(30),
      durableConfig: { executionTimeout: cdk.Duration.hours(1), retentionPeriod: cdk.Duration.days(30) },
    });

    // Create version and alias
    const version = durableFunction.currentVersion;
    const alias = new lambda.Alias(this, 'ProdAlias', {
      aliasName: 'prod',
      version: version,
    });

    // Output the alias ARN
    new cdk.CfnOutput(this, 'FunctionAliasArn', {
      value: alias.functionArn,
      description: 'Use this ARN to invoke the durable function',
    });
  }
}
```

**Để deploy CDK stack**

```bash
cdk deploy
```

### 2.2. AWS Serverless Application Model

**📘 Theo docs AWS**

AWS SAM đơn giản hóa CloudFormation template cho các ứng dụng serverless. Template sau tạo một durable function bằng AWS SAM.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: Lambda durable function with SAM

Resources:
  DurableFunction:
    Type: AWS::Serverless::Function
    Properties:
      FunctionName: myDurableFunction
      PackageType: Image
      ImageUri: ./src
      DurableConfig:
        ExecutionTimeout: 3600
        RetentionPeriodInDays: 7
      Policies:
        - arn:aws:iam::aws:policy/service-role/AWSLambdaBasicDurableExecutionRolePolicy
      AutoPublishAlias: prod
    Metadata:
      DockerTag: latest
      DockerContext: ./src
      Dockerfile: Dockerfile

Outputs:
  FunctionArn:
    Description: Durable function ARN
    Value: !GetAtt DurableFunction.Arn
  AliasArn:
    Description: Function alias ARN (use this for invocations)
    Value: !Ref DurableFunction.Alias
```

**Để deploy SAM template**

```bash
sam build
sam deploy --guided
```

## 3. Các pattern cấu hình chung

**📘 Theo docs AWS**

Dù dùng công cụ IaC nào, hãy làm theo các pattern sau cho durable functions:

**Bật durable execution**

Đặt property `DurableConfig` trên function để bật durable execution. Property này chỉ có khi tạo function. Bạn không thể bật durable execution trên function đã có.

**Cấp quyền checkpoint**

Gắn managed policy `AWSLambdaBasicDurableExecutionRolePolicy` vào execution role. Policy này gồm các quyền cần thiết `lambda:CheckpointDurableExecution` và `lambda:GetDurableExecutionState`.

**Dùng qualified ARN**

Tạo một phiên bản hoặc alias cho function. Durable functions yêu cầu qualified ARN (có phiên bản hoặc alias) để invoke. Dùng `AutoPublishAlias` trong AWS SAM hoặc tạo phiên bản tường minh trong CloudFormation, AWS CDK và Terraform.

**Đóng gói dependency**

Đưa durable execution SDK vào deployment package của bạn. Với Node.js, cài `@aws/durable-execution-sdk-js`. Với Python, cài `aws-durable-execution-sdk-python`.

**💡 Giải thích thêm**

Với Java, SDK là `software.amazon.lambda.durable:aws-durable-execution-sdk-java`. Trong các template ở trên, đổi runtime (vd `java21`), handler (vd `example.OrderProcessor`) và trỏ phần code tới JAR của bạn; `DurableConfig`, quyền và alias giữ nguyên.

## 4. Bước tiếp theo

**📘 Theo docs AWS**

Sau khi deploy durable function:

- Test function bằng qualified ARN (phiên bản hoặc alias)
- Giám sát tiến độ execution trong Lambda console ở tab Durable executions
- Xem các thao tác checkpoint trong data event của AWS CloudTrail
- Xem CloudWatch Logs để biết output của function và hành vi replay

Để biết thêm về việc deploy Lambda function bằng các công cụ IaC, xem:

- [CloudFormation AWS::Lambda::Function reference](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-lambda-function.html)
- [AWS CDK Lambda module documentation](https://docs.aws.amazon.com/cdk/api/v2/docs/aws-cdk-lib.aws_lambda-readme.html)
- [AWS SAM Developer Guide](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/what-is-sam.html)
