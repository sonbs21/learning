# Using AWS CloudFormation with layers

> Nguồn: **AWS Lambda Developer Guide — Using AWS CloudFormation with layers**
> <https://docs.aws.amazon.com/lambda/latest/dg/layers-cfn.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Định nghĩa layer bằng CloudFormation](#1-định-nghĩa-layer-bằng-cloudformation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng CloudFormation để tạo một layer, publish một layer version của layer, và thêm layer version vào Event Function. Chúng tôi khuyến nghị định nghĩa layer bằng resource type `AWS::Lambda::Layer`, để bạn có thể thêm mô tả và tag và dùng policy dựa trên tag. Template ví dụ sau tạo một layer tên `my-layer` kèm một tag, publish một layer version của layer đó, và thêm layer version vào một Event Function bằng thuộc tính **Layers**.

Trong ví dụ này, template chỉ định Amazon Resource Name (ARN) của một IAM [execution role](03-23-01-00-lambda-intro-execution-role.md) có sẵn. Bạn cũng có thể tạo execution role mới trong template bằng resource CloudFormation [AWS::IAM::Role](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-iam-role.html). Để biết các quyền tạo layer và dùng layer version, xem [Controlling access to Lambda layers](03-16-05-layers-permissions.md).

```yaml
---
Description: CloudFormation template for a Lambda layer, a layer version, and an Event Function that uses it
Resources:
  MyLayer:
    Type: AWS::Lambda::Layer
    Properties:
      LayerName: my-layer
      Description: Shared libraries for my Event Functions
      Tags:
        - Key: team
          Value: platform

  MyLayerVersion:
    Type: AWS::Lambda::LayerVersion
    Properties:
      LayerName: !Ref MyLayer
      Description: First release
      Content:
        S3Bucket: amzn-s3-demo-bucket
        S3Key: my-layer.zip
      CompatibleRuntimes:
        - python3.11

  MyFunction:
    Type: AWS::Lambda::Function
    Properties:
      FunctionName: my-function
      Runtime: python3.11
      Handler: index.handler
      Timeout: 10
      Role: arn:aws:iam::111122223333:role/my_lambda_role
      Code:
        S3Bucket: amzn-s3-demo-bucket
        S3Key: my-function.zip
      Layers:
        - !Ref MyLayerVersion

Outputs:
  LayerArn:
    Value: !GetAtt MyLayer.Arn
```

> **Lưu ý**
>
> Việc định nghĩa layer là tùy chọn. Template chỉ định nghĩa các resource `AWS::Lambda::LayerVersion` vẫn hoạt động, nhưng các layer version đó không có layer, nên bạn không thể thêm mô tả hay tag của layer, hoặc dùng policy dựa trên tag cho chúng.

Bạn cũng có thể dùng AWS Serverless Application Model để quản lý layer. Để biết thêm thông tin, xem [Using AWS SAM with layers](03-16-07-layers-sam.md).

**💡 Giải thích thêm**

Để dùng template trên cho Java, chỉ cần đổi các dòng sau:

| Resource | Python trong ví dụ | Java |
| --- | --- | --- |
| `MyLayerVersion` | `CompatibleRuntimes: python3.11` | `CompatibleRuntimes: java21` |
| `MyFunction` | `Runtime: python3.11` | `Runtime: java21` |
| `MyFunction` | `Handler: index.handler` | `Handler: example.MyHandler::handleRequest` |
| `MyFunction` | `S3Key: my-function.zip` | `S3Key: my-function.jar` |

File `my-layer.zip` phải có JAR trong `java/lib`.

## 1. Định nghĩa layer bằng CloudFormation

**📘 Theo docs AWS**

Để định nghĩa layer, dùng resource type `AWS::Lambda::Layer`. Sau đó, đặt thuộc tính `LayerName` của từng resource `AWS::Lambda::LayerVersion` là layer đó, như trong ví dụ trên. Bạn gắn tag cho layer. Khi một policy có điều kiện tag, Lambda kiểm tra tag trên layer cho các action trên layer và trên từng layer version của nó. Resource type `AWS::Lambda::LayerVersion` không có thuộc tính `Tags`. Để biết thêm về việc tạo và quản lý layer, xem [Creating and managing a layer](03-16-01-layers-resource.md).

Resource type `AWS::Lambda::Layer` có các thuộc tính sau. Để xem tham chiếu đầy đủ, xem [AWS::Lambda::Layer](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-lambda-layer.html) trong *CloudFormation Template Reference Guide*.

- `LayerName` – (Tùy chọn) Tên của layer. Nếu bạn không chỉ định tên, CloudFormation tự tạo một tên. Nếu bạn đổi tên, CloudFormation thay thế layer.
- `Description` – (Tùy chọn) Mô tả của layer, tối đa 256 ký tự.
- `Tags` – (Tùy chọn) Danh sách tag. Mỗi tag có một `Key` và một `Value`.

Khi bạn truyền logical ID của một resource `AWS::Lambda::Layer` cho intrinsic function `Ref`, `Ref` trả về ARN của layer. Intrinsic function `Fn::GetAtt` hỗ trợ thuộc tính `Arn`, như trong phần `Outputs` của ví dụ trên.

> **Quan trọng**
>
> Lambda xóa layer và mọi layer version của nó khi CloudFormation xóa một resource `AWS::Lambda::Layer` ngoài một lần rollback. CloudFormation xóa resource trong các trường hợp sau:
>
> - Bạn xóa stack.
> - Bạn gỡ resource khỏi template.
> - Bạn đổi `LayerName`, nên CloudFormation thay thế layer.
> - Stack tạo thất bại, và CloudFormation xóa stack thay vì rollback nó (`OnFailure` đặt là `DELETE`).
> - Bạn xóa một stack đang ở trạng thái `CREATE_FAILED` hoặc `ROLLBACK_FAILED`.
>
> Thuộc tính `DeletionPolicy` hoặc `UpdateReplacePolicy` trên một resource `AWS::Lambda::LayerVersion` không giữ được layer version đó khi CloudFormation xóa resource `AWS::Lambda::Layer` trong các trường hợp này. Để giữ layer và các layer version của nó, đặt các thuộc tính này trên resource `AWS::Lambda::Layer` và trên từng resource `AWS::Lambda::LayerVersion` trong stack:
>
> - Để giữ layer và các layer version khi bạn xóa stack hoặc gỡ resource khỏi template, đặt `DeletionPolicy` là `Retain`.
> - Để giữ layer và các layer version khi CloudFormation thay thế resource, đặt `UpdateReplacePolicy` là `Retain`.
>
> Để biết thêm về các thuộc tính này, xem [DeletionPolicy attribute](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-attribute-deletionpolicy.html) và [UpdateReplacePolicy attribute](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-attribute-updatereplacepolicy.html) trong *CloudFormation Template Reference Guide*.

Nếu việc tạo hoặc cập nhật stack bị rollback, CloudFormation gỡ layer mà không xóa các layer version. Đây là ngoại lệ so với hành vi `DeleteLayer` thông thường. CloudFormation xử lý các resource `AWS::Lambda::LayerVersion` mà thao tác stack đã tạo theo thuộc tính `DeletionPolicy` của chúng.

> **Lưu ý**
>
> Để xóa một resource `AWS::Lambda::Layer`, CloudFormation cần quyền cho các action `lambda:DeleteLayer`, `lambda:GetLayer` và `cloudformation:DescribeStacks`. Với nested stack, CloudFormation cũng cần quyền describe từng stack cha. Nếu bạn dùng service role cho stack, hãy cấp các quyền này cho role đó. Nếu CloudFormation không đọc được trạng thái stack, việc xóa thất bại.

Nếu bạn đặt `LayerName` là tên layer của các layer version có sẵn chưa có layer, CloudFormation tạo layer cho các layer version đó. Các layer version có sẵn trở thành layer version của layer trong stack của bạn. Nếu sau đó bạn xóa stack hoặc resource, hoặc nếu stack tạo thất bại và CloudFormation xóa stack, Lambda cũng xóa các layer version đó. Nếu đã có một layer với tên đó, thao tác stack thất bại.

> **Quan trọng**
>
> Sau khi CloudFormation tạo layer cho các layer version có sẵn, Lambda đánh giá các điều kiện tag trong IAM policy và SCP của bạn theo tag trên layer, kể cả với các request trên các layer version có sẵn. Trước khi đặt `LayerName` là tên của các layer version có sẵn, hãy đảm bảo các tag trong template đáp ứng các policy đó.

**💡 Giải thích thêm**

Để layer dùng chung ở production không bị xóa nhầm cùng stack, đặt cả hai thuộc tính trên **cả** layer lẫn layer version:

```yaml
MyLayer:
  Type: AWS::Lambda::Layer
  DeletionPolicy: Retain
  UpdateReplacePolicy: Retain
  Properties:
    LayerName: my-layer

MyLayerVersion:
  Type: AWS::Lambda::LayerVersion
  DeletionPolicy: Retain
  UpdateReplacePolicy: Retain
  Properties:
    LayerName: !Ref MyLayer
    Content:
      S3Bucket: amzn-s3-demo-bucket
      S3Key: my-layer.zip
```
