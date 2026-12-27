# Deploying and updating Lambda Managed Instances functions

> Nguồn: **AWS Lambda Developer Guide — Deploying and updating Lambda Managed Instances functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-deployments.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các chiến lược deploy](#1-các-chiến-lược-deploy)
   - [1.1. Rolling update](#11-rolling-update)
   - [1.2. Deploy blue/green bằng weighted alias](#12-deploy-bluegreen-bằng-weighted-alias)
   - [1.3. Deploy canary bằng AWS CodeDeploy](#13-deploy-canary-bằng-aws-codedeploy)
2. [Chọn giữa $LATEST.PUBLISHED và phiên bản đánh số với alias](#2-chọn-giữa-latestpublished-và-phiên-bản-đánh-số-với-alias)
   - [2.1. Cách rollout $LATEST.PUBLISHED diễn ra](#21-cách-rollout-latestpublished-diễn-ra)
   - [2.2. Cách phiên bản đánh số với alias diễn ra](#22-cách-phiên-bản-đánh-số-với-alias-diễn-ra)
   - [2.3. Cách rollout $LATEST.PUBLISHED diễn ra với function tăng tốc GPU khi không có sẵn capacity](#23-cách-rollout-latestpublished-diễn-ra-với-function-tăng-tốc-gpu-khi-không-có-sẵn-capacity)
3. [Cấu hình scaling sau khi deploy](#3-cấu-hình-scaling-sau-khi-deploy)
4. [Quản lý deploy bằng infrastructure as code](#4-quản-lý-deploy-bằng-infrastructure-as-code)
   - [4.1. Ví dụ: template CloudFormation](#41-ví-dụ-template-cloudformation)
   - [4.2. Ví dụ: CDK](#42-ví-dụ-cdk)
   - [4.3. Ví dụ: deploy canary bằng AWS CodeDeploy](#43-ví-dụ-deploy-canary-bằng-aws-codedeploy)
5. [Bước tiếp theo](#5-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi bạn cập nhật một function Lambda Managed Instances, Lambda cấp phát các execution environment cho phiên bản function mới trên các managed instance của bạn trước khi chuyển traffic sang nó. Bạn có thể kiểm soát tốc độ và độ an toàn của việc deploy bằng cách chọn một chiến lược deploy. Chủ đề này mô tả các chiến lược deploy có sẵn cho function Lambda Managed Instances và cách định nghĩa chúng bằng infrastructure as code (IaC).

> **Lưu ý**
>
> Trước khi deploy một function, bạn phải có một capacity provider. Để biết thêm thông tin, xem [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md).

## 1. Các chiến lược deploy

**📘 Theo docs AWS**

Lambda Managed Instances hỗ trợ các chiến lược sau để phát hành một phiên bản function mới. Hãy chọn chiến lược khớp với mức kiểm soát bạn muốn giữ đối với quá trình rollout. Rolling update là lựa chọn đơn giản nhất. Deploy blue/green và canary cho bạn kiểm soát nhiều hơn cách traffic chuyển sang phiên bản mới.

**💡 Giải thích thêm**

| Chiến lược | Bạn phải làm | Quay lui |
| --- | --- | --- |
| Rolling update | Publish lại `$LATEST.PUBLISHED` | Publish lại code cũ |
| Blue/green | Tự đổi trọng số của alias | Đổi trọng số về phiên bản cũ |
| Canary với CodeDeploy | Cấu hình một lần | Tự động khi CloudWatch alarm báo động |

### 1.1. Rolling update

**📘 Theo docs AWS**

Để thực hiện một rolling update, bạn publish các thay đổi vào phiên bản `$LATEST.PUBLISHED` của function. `$LATEST.PUBLISHED` là một loại phiên bản riêng của Lambda Managed Instances mà bạn publish lại với code hoặc cấu hình mới, thay vì duy trì các phiên bản đánh số. Khi bạn invoke một function Lambda Managed Instances bằng unqualified Amazon Resource Name (ARN), Lambda invoke phiên bản `$LATEST.PUBLISHED`. Để biết thêm thông tin, xem [$LATEST.PUBLISHED version in Lambda Managed Instances](03-15-02-08-lambda-managed-instances-version-publishing.md).

Mỗi lần bạn publish lại `$LATEST.PUBLISHED`, Lambda dần thay các execution environment trên managed instance của bạn bằng phiên bản mới, không yêu cầu bạn trực tiếp quản lý việc chuyển traffic qua function alias. Đây là chiến lược đơn giản nhất.

Dùng rolling update khi bạn muốn traffic được chuyển dần tự động từ phiên bản cũ sang phiên bản mới, và không cần kiểm soát trực tiếp phần trăm traffic gửi tới từng phiên bản để quản lý việc deploy hoặc quay lui.

### 1.2. Deploy blue/green bằng weighted alias

**📘 Theo docs AWS**

Trong deploy blue/green, bạn publish phiên bản mới song song với phiên bản hiện tại và dùng một [alias](03-07-14-00-configuration-aliases.md) có cấu hình định tuyến để gửi một phần trăm traffic tới phiên bản mới. Bạn invoke function qua ARN có qualifier là alias. Để tiến hành tiếp việc deploy, bạn tăng trọng số của phiên bản mới; để quay lui, bạn chuyển trọng số về phiên bản trước.

Ví dụ sau dùng AWS CLI để gửi 10 phần trăm traffic tới version `2` trong khi version `1` tiếp tục phục vụ 90 phần trăm còn lại.

```bash
aws lambda update-alias \
  --function-name my-managed-instance-function \
  --name production \
  --function-version 1 \
  --routing-config AdditionalVersionWeights={"2"=0.1}
```

Trong lệnh này:

- `my-managed-instance-function` là tên function của bạn.
- `production` là tên alias mà bạn invoke.
- `--function-version 1` là phiên bản tiếp tục nhận phần traffic còn lại.
- `AdditionalVersionWeights={"2"=0.1}` gửi 10 phần trăm traffic tới version `2`.

Để quay lui, xóa cấu hình định tuyến để mọi traffic trở về phiên bản ổn định.

```bash
aws lambda update-alias \
  --function-name my-managed-instance-function \
  --name production \
  --function-version 1 \
  --routing-config '{}'
```

Trong lệnh này, `--routing-config '{}'` xóa cấu hình định tuyến để mọi traffic trở về phiên bản trong `--function-version`, tức version `1`.

### 1.3. Deploy canary bằng AWS CodeDeploy

**📘 Theo docs AWS**

Để tự động hóa việc chuyển traffic blue/green, dùng AWS CodeDeploy. CodeDeploy chuyển traffic từ phiên bản hiện tại sang phiên bản mới theo một deployment configuration; ví dụ, gửi 10 phần trăm traffic tới phiên bản mới, chờ năm phút, rồi chuyển phần còn lại. Nếu một CloudWatch alarm gắn với lần deploy chuyển sang trạng thái báo động trong lúc chuyển, CodeDeploy tự động quay lui.

Để biết thêm về các deployment configuration của CodeDeploy cho Lambda, xem [Deployment configurations on an Lambda compute platform](https://docs.aws.amazon.com/codedeploy/latest/userguide/deployment-configurations.html) trong *AWS CodeDeploy User Guide*.

## 2. Chọn giữa $LATEST.PUBLISHED và phiên bản đánh số với alias

**📘 Theo docs AWS**

Cả hai mô hình deploy đều đưa thay đổi ra *dần dần*. Dù bạn cập nhật `$LATEST.PUBLISHED` hay chuyển traffic bằng weighted alias, Lambda Managed Instances thay các execution environment của phiên bản cũ bằng phiên bản mới theo từng bước, không phải tất cả cùng lúc. Cách này giữ mức sử dụng instance hiệu quả trong lúc rollout. Thay vì cấp phát trước đủ một bộ execution environment thứ hai, Lambda thay chúng theo từng phần: ở mỗi bước, nó thu hồi capacity từ phiên bản cũ trước khi khởi động lô tiếp theo của phiên bản mới, nên rollout tránh được việc đạt tới gấp đôi capacity nền.

### 2.1. Cách rollout $LATEST.PUBLISHED diễn ra

**📘 Theo docs AWS**

Khi bạn publish một bản cập nhật vào `$LATEST.PUBLISHED`, Lambda bắt đầu đưa phiên bản mới ra theo từng bước. Ở mỗi bước, Lambda tạo các execution environment mới, tối đa 20 phần trăm tổng số của phiên bản cũ, và dần thay các execution environment của phiên bản cũ.

Hai yếu tố quyết định rollout mất bao lâu:

- **Thời gian khởi tạo** - Mỗi bước chờ các execution environment mới khởi tạo xong rồi mới tiếp tục. Nếu việc khởi tạo mất 10 phút, mỗi bước chờ ít nhất 10 phút.
- **Thời lượng invoke** - Trước khi Lambda có thể gỡ một execution environment cũ, các invocation đang xử lý của nó phải kết thúc (drain). Nếu thời lượng invoke trung bình của bạn là 5 phút, việc drain trung bình mất khoảng 5 phút ở mỗi bước.

Vì Lambda Managed Instances giữ mức sử dụng instance cao, cả khởi tạo và drain đều góp vào tổng thời gian deploy. Các function có thời gian khởi tạo dài hoặc invocation chạy lâu mất nhiều thời gian hơn để rollout hoàn toàn.

**💡 Giải thích thêm**

Ước lượng: mỗi bước tối đa 20% nên cần khoảng 5 bước. Với khởi tạo 10 phút và drain 5 phút, tổng thời gian khoảng 5 × 15 = 75 phút. Giảm thời gian khởi tạo là cách trực tiếp nhất để deploy nhanh hơn.

### 2.2. Cách phiên bản đánh số với alias diễn ra

**📘 Theo docs AWS**

Việc cập nhật weighted alias cũng diễn ra dần dần theo cách tương tự. Khi bạn đổi trọng số định tuyến trên một alias, ví dụ từ 90 phần trăm version 1 và 10 phần trăm version 2 thành 100 phần trăm version 2, Lambda Managed Instances từ từ thay các execution environment của version 1 bằng version 2, không cấp phát thừa instance capacity.

Dùng phiên bản đánh số với alias khi bạn muốn kiểm soát chặt hơn việc rollout dần và khả năng quan sát riêng theo phiên bản. Vì mỗi phiên bản là một qualifier riêng, bạn có thể so sánh metric theo từng phiên bản giữa canary và phiên bản ổn định trước khi đưa thay đổi lên chính thức. Để biết thêm thông tin, xem [viewing metrics for your Lambda functions](03-10-01-01-monitoring-metrics-view.md).

### 2.3. Cách rollout $LATEST.PUBLISHED diễn ra với function tăng tốc GPU khi không có sẵn capacity

**📘 Theo docs AWS**

Mỗi bước của một rollout `$LATEST.PUBLISHED` khởi động các execution environment cho phiên bản mới trước khi Lambda gỡ các cái cũ. Với một function tăng tốc GPU, điều này thường có nghĩa là khởi chạy một GPU instance mới từ capacity provider của bạn. Vì GPU instance khan hiếm, các Lambda function không dùng ODCR (Amazon EC2 On-Demand Capacity Reservation) hoặc đang dùng hết capacity của một ODCR có thể không khởi động được instance mới trong lúc deploy. Trong các trường hợp này, việc deploy function GPU sẽ chuyển sang chế độ deploy tại chỗ (in-place).

Trong một lần deploy tại chỗ, Lambda thay các execution environment của phiên bản cũ theo ba lô, mỗi lô khoảng một phần ba. Với mỗi lô, Lambda ngừng định tuyến invocation tới các execution environment đó, chờ các invocation đang xử lý của chúng hoàn thành, rồi khởi động phiên bản mới vào chỗ đó. Trong lúc ấy, các execution environment còn lại phục vụ mọi invocation, nên function chạy với capacity giảm và throttle các invocation mà nó không phục vụ được. Một function chỉ có một execution environment sẽ không phục vụ được invocation nào cho tới khi phiên bản mới sẵn sàng. Lambda tạm dừng việc scale của capacity provider cho tới khi rollout kết thúc. Vì mỗi lô phải drain xong trước khi lô tiếp theo bắt đầu, một rollout tại chỗ có thể mất lâu hơn rollout thông thường, và các invocation chạy lâu còn kéo dài nó thêm.

Rollout tại chỗ chỉ áp dụng cho `$LATEST.PUBLISHED`. Một phiên bản đánh số vẫn cần thêm capacity để kích hoạt phiên bản mới, vì weighted alias giữ cả hai phiên bản hoạt động cùng lúc. Nếu Lambda không khởi chạy được số execution environment tối thiểu, phiên bản không kích hoạt được và state reason của nó báo `InsufficientCapacityException`. Để giữ một function tăng tốc GPU ở đủ capacity trong lúc rollout, hãy đặt kích thước ODCR bằng capacity của function cộng một lô execution environment, tức thêm ít nhất một phần ba, để Lambda không chuyển sang rollout tại chỗ.

## 3. Cấu hình scaling sau khi deploy

**📘 Theo docs AWS**

Mỗi phiên bản function mà bạn deploy có cấu hình scaling riêng, kiểm soát số execution environment tối thiểu và tối đa mà Lambda duy trì cho phiên bản đó. Hãy đặt cấu hình scaling sau khi publish một phiên bản để phiên bản mới có thể phục vụ traffic ở mức capacity bạn mong đợi.

Ví dụ sau đặt cấu hình scaling cho một phiên bản cụ thể. Thay `2` bằng số phiên bản của bạn hoặc bằng `$LATEST.PUBLISHED`.

```bash
aws lambda put-function-scaling-config \
  --function-name my-managed-instance-function \
  --qualifier 2 \
  --function-scaling-config MinExecutionEnvironments=3,MaxExecutionEnvironments=20
```

**💡 Giải thích thêm**

Dễ quên nhất với blue/green: version 2 **không** thừa hưởng cấu hình scaling của version 1 mà nhận giá trị mặc định. Hãy đặt cấu hình cho version 2 trước khi tăng trọng số cho nó.

## 4. Quản lý deploy bằng infrastructure as code

**📘 Theo docs AWS**

Bạn có thể định nghĩa và deploy các function Lambda Managed Instances cùng capacity provider của chúng bằng infrastructure as code, gồm AWS CloudFormation, AWS Cloud Development Kit (AWS CDK) và các công cụ bên thứ ba như HashiCorp Terraform. Hãy mô hình hóa capacity provider, function, các phiên bản và alias thành resource để chiến lược deploy của bạn tái lập được và review được.

Hãy lưu ý các điểm sau khi quản lý việc deploy Lambda Managed Instances bằng IaC:

- **Publish một phiên bản để kích hoạt thay đổi.** Một phiên bản function mới chỉ trở nên active trên các instance của capacity provider sau khi được publish. Hãy mô hình hóa mỗi phiên bản bạn muốn giữ hoạt động, ví dụ cả hai phía của một lần chuyển blue/green, thành một resource riêng.
- **Cấu hình scaling theo từng phiên bản.** Áp dụng các cài đặt số execution environment tối thiểu và tối đa cho từng phiên bản hoặc cho `$LATEST.PUBLISHED`. Nếu công cụ IaC của bạn không mô hình hóa trực tiếp cấu hình scaling, hãy đặt nó bằng lệnh AWS CLI `put-function-scaling-config` sau khi deploy.
- **Deployment package phải đến từ Amazon S3 khi bạn dùng AWS Cloud Control API.** AWS Cloud Control API chỉ nhận code của function dưới dạng một vị trí Amazon S3 hoặc một container image URI, không nhận file .zip upload từ máy. Nếu công cụ IaC của bạn dùng API này, trước tiên hãy upload deployment package lên một S3 bucket và tham chiếu nó bằng bucket và key. Dùng một bucket có versioning để các cập nhật của object được phát hiện.

### 4.1. Ví dụ: template CloudFormation

**📘 Theo docs AWS**

Template CloudFormation sau minh họa một lần deploy blue/green. Nó tạo một capacity provider, một function Lambda Managed Instances, hai phiên bản đã publish (mỗi phiên bản có cấu hình scaling riêng), và một alias tên `production` định tuyến 90 phần trăm traffic tới phiên bản ổn định và 10 phần trăm tới phiên bản canary. Để đưa canary lên chính thức, đặt `FunctionVersion` của alias là phiên bản canary và xóa `RoutingConfig`. Để quay lui, xóa `RoutingConfig` để mọi traffic trở về phiên bản ổn định. Thay các giá trị subnet, security group, role và Amazon S3 bằng giá trị của bạn.

```YAML
AWSTemplateFormatVersion: '2010-09-09'
Description: Lambda Managed Instances blue/green deployment with a weighted alias

Resources:
  MyCapacityProvider:
    Type: AWS::Lambda::CapacityProvider
    Properties:
      CapacityProviderName: my-capacity-provider
      VpcConfig:
        SubnetIds:
          - subnet-0123456789abcdef0
        SecurityGroupIds:
          - sg-0123456789abcdef0
      PermissionsConfig:
        CapacityProviderOperatorRoleArn: arn:aws:iam::111122223333:role/my-capacity-provider-operator-role
      InstanceRequirements:
        Architectures:
          - arm64

  MyFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: my-managed-instance-function
      Role: arn:aws:iam::111122223333:role/my-function-execution-role
      Runtime: python3.13
      Handler: index.lambda_handler
      Architectures:
        - arm64
      Code:
        S3Bucket: my-deployment-bucket
        S3Key: function.zip
      CapacityProviderConfig:
        LambdaManagedInstancesCapacityProviderConfig:
          CapacityProviderArn: !GetAtt MyCapacityProvider.Arn

  # Stable version - receives the majority of traffic
  StableVersion:
    Type: AWS::Lambda::Version
    Properties:
      FunctionName: !Ref MyFunction
      FunctionScalingConfig:
        MinExecutionEnvironments: 10
        MaxExecutionEnvironments: 50

  # Canary version - receives a small percentage of traffic
  CanaryVersion:
    Type: AWS::Lambda::Version
    Properties:
      FunctionName: !Ref MyFunction
      FunctionScalingConfig:
        MinExecutionEnvironments: 3
        MaxExecutionEnvironments: 20

  ProductionAlias:
    Type: AWS::Lambda::Alias
    Properties:
      FunctionName: !Ref MyFunction
      Name: production
      FunctionVersion: !GetAtt StableVersion.Version
      RoutingConfig:
        AdditionalVersionWeights:
          - FunctionVersion: !GetAtt CanaryVersion.Version
            FunctionWeight: 0.1
```

**💡 Giải thích thêm**

- **Mẫu này khó chạy được nếu tạo cả stack một lần.** Lambda không tạo phiên bản mới khi code và cấu hình không đổi so với phiên bản trước, mà ở đây `StableVersion` và `CanaryVersion` cùng publish từ một function y hệt nhau. Cách làm thực tế: deploy lần đầu chỉ có `StableVersion`; lần sau đổi code trong `MyFunction` rồi mới thêm `CanaryVersion`.
- Với Java, đổi `Runtime: java21` (hoặc mới hơn) và `Handler: example.HelloHandler`, rồi trỏ `S3Key` tới file JAR.

### 4.2. Ví dụ: CDK

**📘 Theo docs AWS**

Ví dụ CDK sau (TypeScript) định nghĩa cùng capacity provider và function đó bằng các level 1 (L1) construct từ module `aws-cdk-lib/aws-lambda`. `operatorRole` và `executionRole` là các IAM role được định nghĩa ở nơi khác trong stack của bạn.

```typescript
import * as cdk from 'aws-cdk-lib';
import * as lambda from 'aws-cdk-lib/aws-lambda';

const capacityProvider = new lambda.CfnCapacityProvider(this, 'MyCapacityProvider', {
  capacityProviderName: 'my-capacity-provider',
  vpcConfig: {
    subnetIds: ['subnet-0123456789abcdef0'],
    securityGroupIds: ['sg-0123456789abcdef0'],
  },
  permissionsConfig: {
    capacityProviderOperatorRoleArn: operatorRole.roleArn,
  },
  instanceRequirements: {
    architectures: ['arm64'],
  },
});

const fn = new lambda.CfnFunction(this, 'MyFunction', {
  functionName: 'my-managed-instance-function',
  role: executionRole.roleArn,
  runtime: 'python3.13',
  handler: 'index.lambda_handler',
  architectures: ['arm64'],
  code: { s3Bucket: 'my-deployment-bucket', s3Key: 'function.zip' },
  capacityProviderConfig: {
    lambdaManagedInstancesCapacityProviderConfig: {
      capacityProviderArn: capacityProvider.attrArn,
    },
  },
  functionScalingConfig: {
    minExecutionEnvironments: 3,
    maxExecutionEnvironments: 20,
  },
  publishToLatestPublished: true,
});
fn.addDependency(capacityProvider);
```

### 4.3. Ví dụ: deploy canary bằng AWS CodeDeploy

**📘 Theo docs AWS**

Ví dụ CDK sau (TypeScript) dùng AWS CodeDeploy để tự động chuyển traffic sang một phiên bản function mới. `LambdaDeploymentGroup` gửi 10 phần trăm traffic tới phiên bản mới trong năm phút rồi chuyển phần còn lại. Nếu CloudWatch alarm chuyển sang trạng thái báo động trong lúc deploy, CodeDeploy quay lui về phiên bản trước.

`fn` là L1 `CfnFunction` từ ví dụ trước. Vì `LambdaDeploymentGroup` của CodeDeploy làm việc với các level 2 (L2) construct của alias và function, hãy import function L1 theo ARN và dựng phiên bản cùng alias từ nó.

```typescript
import * as cdk from 'aws-cdk-lib';
import * as lambda from 'aws-cdk-lib/aws-lambda';
import * as codedeploy from 'aws-cdk-lib/aws-codedeploy';
import * as cloudwatch from 'aws-cdk-lib/aws-cloudwatch';

// Import the L1 function so that L2 constructs can reference it.
const importedFn = lambda.Function.fromFunctionArn(this, 'ImportedFunction', fn.attrArn);

// Publish the version that CodeDeploy shifts traffic to.
const canaryVersion = new lambda.CfnVersion(this, 'CanaryVersion', {
  functionName: fn.ref,
});

// Create the alias that CodeDeploy shifts traffic on.
const alias = new lambda.Alias(this, 'ProductionAlias', {
  aliasName: 'production',
  version: lambda.Version.fromVersionAttributes(this, 'CanaryVersionRef', {
    lambda: importedFn,
    version: canaryVersion.attrVersion,
  }),
});

// Roll back automatically if this alarm fires during the deployment.
const errorAlarm = new cloudwatch.Alarm(this, 'ErrorAlarm', {
  metric: importedFn.metricErrors({ period: cdk.Duration.minutes(1) }),
  threshold: 5,
  evaluationPeriods: 1,
  comparisonOperator: cloudwatch.ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD,
});

new codedeploy.LambdaDeploymentGroup(this, 'CanaryDeployment', {
  alias,
  deploymentConfig: codedeploy.LambdaDeploymentConfig.CANARY_10PERCENT_5MINUTES,
  alarms: [errorAlarm],
  autoRollback: {
    failedDeployment: true,
    deploymentInAlarm: true,
  },
});
```

## 5. Bước tiếp theo

**📘 Theo docs AWS**

- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Xem lại [best practice cho Lambda Managed Instances](03-15-10-lambda-managed-instances-best-practices.md)
