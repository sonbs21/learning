# Implement Lambda canary deployments using a weighted alias

> Nguồn: **AWS Lambda Developer Guide — Implement Lambda canary deployments using a weighted alias**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuring-alias-routing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo weighted alias](#1-tạo-weighted-alias)
2. [Xác định version nào đã được gọi](#2-xác-định-version-nào-đã-được-gọi)
3. [Tạo rolling deployment với weighted alias](#3-tạo-rolling-deployment-với-weighted-alias)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng weighted alias để chia traffic giữa hai [version](03-07-15-configuration-versions.md) khác nhau của cùng một function. Với cách này, bạn có thể test version mới của function với một tỷ lệ traffic nhỏ và nhanh chóng roll back nếu cần. Đây gọi là [canary deployment](https://docs.aws.amazon.com/whitepapers/latest/overview-deployment-options/canary-deployments.html). Canary deployment khác blue/green deployment ở chỗ chỉ đưa version mới ra cho một phần request, thay vì chuyển toàn bộ traffic cùng lúc.

Bạn có thể trỏ một alias tới tối đa hai Lambda function version. Các version phải đáp ứng các tiêu chí sau:

- Cả hai version phải có cùng [execution role](03-23-01-00-lambda-intro-execution-role.md).
- Cả hai version phải có cùng cấu hình [dead-letter queue](03-08-02-03-invocation-async-retain-records.md), hoặc không có cấu hình dead-letter queue.
- Cả hai version phải được publish. Alias không thể trỏ tới `$LATEST`.

> **Lưu ý**
>
> Lambda dùng một mô hình xác suất đơn giản để phân phối traffic giữa hai function version. Ở mức traffic thấp, bạn có thể thấy chênh lệch lớn giữa tỷ lệ traffic đã cấu hình và tỷ lệ thực tế trên mỗi version. Nếu function dùng provisioned concurrency, bạn có thể tránh [spillover invocation](03-10-01-02-monitoring-metrics-types.md) bằng cách cấu hình số provisioned concurrency instance cao hơn trong thời gian alias routing hoạt động.

## 1. Tạo weighted alias

**📘 Theo docs AWS**

### 1.1 Console

**Để cấu hình routing trên alias bằng console**

> **Lưu ý**
>
> Xác minh function có ít nhất hai version đã publish. Để tạo thêm version, làm theo hướng dẫn trong [Creating function versions](03-07-15-configuration-versions.md).

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn **Aliases** rồi chọn **Create alias**.
4. Trên trang **Create alias**, làm như sau:
   1. Nhập **Name** cho alias.
   2. (Tùy chọn) Nhập **Description** cho alias.
   3. Ở **Version**, chọn function version thứ nhất mà bạn muốn alias trỏ tới.
   4. Mở rộng **Weighted alias**.
   5. Ở **Additional version**, chọn function version thứ hai mà bạn muốn alias trỏ tới.
   6. Ở **Weight (%)**, nhập giá trị weight cho function. *Weight* là tỷ lệ phần trăm traffic được gán cho version đó khi alias được gọi. Version thứ nhất nhận phần weight còn lại. Ví dụ, nếu bạn chỉ định 10 phần trăm cho **Additional version**, version thứ nhất tự động được gán 90 phần trăm.
   7. Chọn **Save**.

### 1.2 AWS CLI

Dùng các lệnh AWS CLI [create-alias](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-alias.html) và [update-alias](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-alias.html) để cấu hình weight traffic giữa hai function version. Khi tạo hoặc cập nhật alias, bạn chỉ định weight traffic trong tham số `routing-config`.

Ví dụ sau tạo một Lambda function alias tên **routing-alias** trỏ tới version 1 của function. Version 2 của function nhận 3 phần trăm traffic. 97 phần trăm traffic còn lại được định tuyến tới version 1.

```
aws lambda create-alias \
  --name routing-alias \
  --function-name my-function \
  --function-version 1  \
  --routing-config AdditionalVersionWeights={"2"=0.03}
```

Dùng lệnh `update-alias` để tăng tỷ lệ traffic đi vào version 2. Trong ví dụ sau, bạn tăng traffic lên 5 phần trăm.

```
aws lambda update-alias \
  --name routing-alias \
  --function-name my-function \
  --routing-config AdditionalVersionWeights={"2"=0.05}
```

Để định tuyến toàn bộ traffic tới version 2, dùng lệnh `update-alias` để đổi thuộc tính `function-version` cho alias trỏ tới version 2. Lệnh này cũng đặt lại cấu hình routing.

```
aws lambda update-alias \
  --name routing-alias \
  --function-name my-function  \
  --function-version 2 \
  --routing-config AdditionalVersionWeights={}
```

Các lệnh AWS CLI ở các bước trên tương ứng với các thao tác Lambda API sau:

- [CreateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_CreateAlias.html)
- [UpdateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateAlias.html)

**💡 Giải thích thêm**

| Giai đoạn | Version 1 | Version 2 |
| --- | --- | --- |
| `create-alias` với `"2"=0.03` | 97% | 3% |
| `update-alias` với `"2"=0.05` | 95% | 5% |
| `update-alias` với `--function-version 2` và weight rỗng | 0% | 100% |

## 2. Xác định version nào đã được gọi

**📘 Theo docs AWS**

Khi bạn cấu hình weight traffic giữa hai function version, có hai cách để xác định Lambda function version đã được gọi:

- **CloudWatch Logs** – Lambda tự động phát một log entry `START` chứa ID của version được gọi cho mỗi function invocation. Ví dụ:

  `START RequestId: 1dh194d3759ed-4v8b-a7b4-1e541f60235f Version: 2`

  Với alias invocation, Lambda dùng dimension `ExecutedVersion` để lọc dữ liệu metric theo version được gọi. Xem thêm [Viewing metrics for Lambda Event Functions](03-10-01-01-monitoring-metrics-view.md).

- **Response payload (synchronous invocation)** – Response của synchronous function invocation có header `x-amz-executed-version` cho biết function version nào đã được gọi.

## 3. Tạo rolling deployment với weighted alias

**📘 Theo docs AWS**

Dùng AWS CodeDeploy và AWS Serverless Application Model (AWS SAM) để tạo một rolling deployment tự động phát hiện thay đổi trong code function, deploy một version mới của function, và tăng dần lượng traffic tới version mới. Lượng traffic và tốc độ tăng là các tham số bạn có thể cấu hình.

Trong một rolling deployment, AWS SAM thực hiện các việc sau:

- Cấu hình Lambda function và tạo một alias. Cấu hình weighted alias routing là khả năng nền tảng để thực hiện rolling deployment.
- Tạo một CodeDeploy application và deployment group. Deployment group quản lý rolling deployment và rollback, nếu cần.
- Phát hiện khi bạn tạo version mới của Lambda function.
- Kích hoạt CodeDeploy để bắt đầu deployment của version mới.

### 3.1 AWS SAM template ví dụ

Ví dụ sau cho thấy một [AWS SAM template](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-template-basics.html) cho một rolling deployment đơn giản.

```yaml
AWSTemplateFormatVersion : '2010-09-09'
Transform: AWS::Serverless-2016-10-31
Description: A sample SAM template for deploying Lambda functions

Resources:
# Details about the myDateTimeFunction Lambda function
  myDateTimeFunction:
    Type: AWS::Serverless::Function
    Properties:
      Handler: myDateTimeFunction.handler
      Runtime: nodejs24.x
# Creates an alias named "live" for the function, and automatically publishes when you update the function.
      AutoPublishAlias: live
      DeploymentPreference:
# Specifies the deployment configuration
          Type: Linear10PercentEvery2Minutes
```

Template này định nghĩa một Lambda function tên `myDateTimeFunction` với các thuộc tính sau.

- **AutoPublishAlias** – Thuộc tính `AutoPublishAlias` tạo một alias tên `live`. Ngoài ra, framework AWS SAM tự động phát hiện khi bạn lưu code mới cho function. Sau đó framework publish một function version mới và cập nhật alias `live` để trỏ tới version mới.
- **DeploymentPreference** – Thuộc tính `DeploymentPreference` quyết định tốc độ CodeDeploy application chuyển traffic từ version gốc của Lambda function sang version mới. Giá trị `Linear10PercentEvery2Minutes` chuyển thêm 10 phần trăm traffic sang version mới mỗi 2 phút. Để xem danh sách các cấu hình deployment định nghĩa sẵn, xem [Deployment configurations](https://docs.aws.amazon.com/codedeploy/latest/userguide/deployment-configurations.html).

Để biết thêm về cách tạo rolling deployment với CodeDeploy và AWS SAM, xem:

- [Tutorial: Deploy an updated Lambda function with CodeDeploy and the AWS Serverless Application Model](https://docs.aws.amazon.com/codedeploy/latest/userguide/tutorial-lambda-sam.html)
- [Deploying serverless applications gradually with AWS SAM](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/automating-updates-to-serverless-apps.html)
