# Lambda Event Function states

> Nguồn: **AWS Lambda Developer Guide — Lambda Event Function states**
> <https://docs.aws.amazon.com/lambda/latest/dg/functions-states.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [State của Event Function trong lúc cập nhật](#1-state-của-event-function-trong-lúc-cập-nhật)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda có một field [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) trong cấu hình function của mọi Event Function, cho biết khi nào function sẵn sàng để gọi. `State` cung cấp thông tin về trạng thái hiện tại của function, gồm cả việc bạn có gọi được function hay không. State của Event Function không thay đổi hành vi của function invocation hay cách function chạy code.

> **Lưu ý**
>
> Định nghĩa state của Event Function hơi khác với function dùng [SnapStart](03-13-00-snapstart.md). Xem thêm [Lambda SnapStart and Event Function states](03-13-01-snapstart-activate.md).

Trong nhiều trường hợp, một DynamoDB table là cách lý tưởng để giữ state giữa các invocation, vì nó cho truy cập dữ liệu độ trễ thấp và scale được cùng dịch vụ Lambda. Bạn cũng có thể lưu dữ liệu trong [Amazon EFS for Lambda](https://aws.amazon.com/blogs/compute/using-amazon-efs-for-aws-lambda-in-your-serverless-applications/) nếu đang dùng dịch vụ này, và nó cho truy cập file system storage với độ trễ thấp.

Các state của Event Function gồm:

- `Pending` – Sau khi Lambda tạo function, nó đặt state thành pending. Trong state pending, Lambda cố tạo hoặc cấu hình tài nguyên cho function, như tài nguyên VPC hoặc EFS. Lambda không gọi function trong state pending. Mọi invocation hoặc thao tác API khác tác động lên function đều thất bại.
- `Active` – Function chuyển sang state active sau khi Lambda hoàn tất việc cấu hình và cấp phát tài nguyên. Event Function chỉ gọi được thành công khi đang active.
- `Failed` – Cho biết việc cấu hình hoặc cấp phát tài nguyên gặp lỗi. Khi tạo function thất bại, Lambda đặt state của function thành failed, và bạn phải xóa rồi tạo lại function.
- `Inactive` – Function trở thành inactive khi nó idle đủ lâu để Lambda thu hồi các tài nguyên bên ngoài đã cấu hình cho nó. Khi bạn cố gọi một function đang inactive, invocation thất bại và Lambda đặt function về state pending cho tới khi tài nguyên của function được tạo lại. Nếu Lambda không tạo lại được tài nguyên, function quay về state inactive. Bạn có thể cần xử lý lỗi và deploy lại function để đưa nó về state active.

  Function cũng chuyển sang state `Inactive` nếu Lambda mất quyền truy cập source artifact của function. Điều này áp dụng cho function dạng [container image](03-07-02-images-create.md) khi image bị xóa khỏi Amazon ECR hoặc permission bị thu hồi, và cho function dạng .zip dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md) khi source object bị xóa hoặc permission trong bucket policy bị thu hồi. Để khôi phục function, khôi phục quyền truy cập source artifact rồi cập nhật function.

Nếu bạn dùng workflow tự động hóa dựa trên SDK hoặc gọi trực tiếp service API của Lambda, hãy bảo đảm bạn kiểm tra state của function trước khi gọi để xác nhận nó đang active. Bạn có thể làm việc này bằng thao tác Lambda API [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html), hoặc bằng cách cấu hình một waiter với [AWS SDK for Java 2.0](https://github.com/aws/aws-sdk-java-v2).

```
aws lambda get-function --function-name my-function --query 'Configuration.[State, LastUpdateStatus]'
```

Bạn sẽ thấy output sau:

```
[
 "Active",
 "Successful" 
]
```

Các thao tác sau thất bại trong lúc việc tạo function còn pending:

- [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html)
- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html)
- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
- [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html)

Thay vì poll [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html), bạn có thể nhận một Amazon EventBridge event mỗi khi `State` hoặc `LastUpdateStatus` của một Event Function version thay đổi do hành động của khách hàng. Việc này bao gồm activation, cập nhật, deactivation và xóa. Lambda gửi các event này tới default event bus của AWS account mà không tính thêm phí, nên pipeline và công cụ của bạn có thể phản ứng khi một function version trở thành `Active`, một lần cập nhật hoàn tất, hoặc một lần cập nhật thất bại. Để biết các loại event, event ví dụ và hành vi gửi, xem [Lambda Function state events in Amazon EventBridge](03-10-05-monitoring-eventbridge-function-state.md).

**💡 Giải thích thêm**

| State | Gọi được không | Bạn cần làm gì |
| --- | --- | --- |
| `Pending` | Không | Chờ Lambda chuẩn bị xong tài nguyên |
| `Active` | Có | Không cần làm gì |
| `Failed` | Không | Xóa rồi tạo lại function |
| `Inactive` | Không, nhưng lần gọi này khiến Lambda bắt đầu tạo lại tài nguyên | Chờ function active rồi gọi lại. Nếu do mất source artifact, khôi phục quyền truy cập rồi cập nhật function |

## 1. State của Event Function trong lúc cập nhật

**📘 Theo docs AWS**

Lambda có hai thao tác để cập nhật Event Function:

- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html): Cập nhật deployment package của function
- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html): Cập nhật cấu hình của function

Lambda dùng attribute [LastUpdateStatus](https://docs.aws.amazon.com/lambda/latest/api/API_FunctionConfiguration.html#lambda-Type-FunctionConfiguration-LastUpdateStatus) để theo dõi tiến độ của các thao tác cập nhật này. Trong lúc một lần cập nhật đang diễn ra (khi `"LastUpdateStatus": "InProgress"`):

- [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) của function vẫn là `Active`.
- Các invocation tiếp tục dùng code và cấu hình trước đó của function cho tới khi cập nhật hoàn tất.
- Các thao tác sau thất bại:
  - [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html)
  - [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html)
  - [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html)
  - [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html)

Khi một lần cập nhật thất bại (khi `"LastUpdateStatus": "Failed"`):

- [State](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html#lambda-GetFunctionConfiguration-response-State) của function vẫn là `Active`.
- Các invocation tiếp tục dùng code và cấu hình trước đó của function.

**Ví dụ response của GetFunctionConfiguration**

Ví dụ sau là kết quả của request [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html) trên một function đang được cập nhật.

```
{
    "FunctionName": "my-function",
    "FunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function",
    "Runtime": "nodejs24.x",
    "VpcConfig": {
        "SubnetIds": [
            "subnet-071f712345678e7c8",
            "subnet-07fd123456788a036",
            "subnet-0804f77612345cacf"
        ],
        "SecurityGroupIds": [
            "sg-085912345678492fb"
        ],
        "VpcId": "vpc-08e1234569e011e83"
    },
    "State": "Active",
    "LastUpdateStatus": "InProgress",
    ...
}
```

**💡 Giải thích thêm**

`State` là `Active` chưa đủ để kết luận bản mới đã chạy. Trong lúc cập nhật và cả khi cập nhật thất bại, `State` vẫn là `Active` nhưng function chạy code cũ. Script deploy cần kiểm tra thêm `LastUpdateStatus`.
