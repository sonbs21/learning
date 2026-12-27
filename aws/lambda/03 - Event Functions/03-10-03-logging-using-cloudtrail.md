# Logging AWS Lambda API calls using AWS CloudTrail

> Nguồn: **AWS Lambda Developer Guide — Logging AWS Lambda API calls using AWS CloudTrail**
> <https://docs.aws.amazon.com/lambda/latest/dg/logging-using-cloudtrail.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lambda data event trong CloudTrail](#1-lambda-data-event-trong-cloudtrail)
2. [Lambda management event trong CloudTrail](#2-lambda-management-event-trong-cloudtrail)
3. [Dùng CloudTrail để xử lý sự cố Lambda event source bị tắt](#3-dùng-cloudtrail-để-xử-lý-sự-cố-lambda-event-source-bị-tắt)
4. [Ví dụ về Lambda event](#4-ví-dụ-về-lambda-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda tích hợp với [AWS CloudTrail](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html), một service ghi lại các action do user, role hoặc một AWS service thực hiện. CloudTrail thu các API call tới Lambda dưới dạng event. Các call được thu gồm call từ Lambda console và call bằng code tới các thao tác Lambda API. Với thông tin CloudTrail thu thập, bạn có thể xác định request nào đã được gửi tới Lambda, địa chỉ IP gửi request, thời điểm gửi, và các chi tiết khác.

Mỗi event hoặc log entry chứa thông tin về ai đã tạo request. Thông tin danh tính giúp bạn xác định:

- Request được gửi bằng thông tin xác thực của root user hay của user.
- Request có được gửi thay mặt một IAM Identity Center user hay không.
- Request có được gửi bằng thông tin xác thực bảo mật tạm thời của một role hoặc federated user hay không.
- Request có được gửi bởi một AWS service khác hay không.

CloudTrail hoạt động trong AWS account ngay khi bạn tạo account, và bạn tự động có quyền xem **Event history** của CloudTrail. **Event history** của CloudTrail cung cấp bản ghi xem được, tìm kiếm được, tải về được và bất biến của 90 ngày management event gần nhất đã ghi trong một AWS Region. Xem thêm [Working with CloudTrail Event history](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/view-cloudtrail-events.html) trong *AWS CloudTrail User Guide*. Xem **Event history** không mất phí CloudTrail.

Để ghi lại liên tục các event trong AWS account quá 90 ngày, tạo một trail hoặc một event data store [CloudTrail Lake](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake.html).

**CloudTrail trail**

Một *trail* cho phép CloudTrail gửi file log tới Amazon S3 bucket. Mọi trail tạo bằng AWS Management Console đều là multi-Region. Bạn có thể tạo trail single-Region hoặc multi-Region bằng AWS CLI. Nên tạo trail multi-Region vì bạn thu được hoạt động ở mọi AWS Region trong account. Nếu bạn tạo trail single-Region, bạn chỉ xem được event ghi trong AWS Region của trail đó. Để biết thêm về trail, xem [Creating a trail for your AWS account](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-create-and-update-a-trail.html) và [Creating a trail for an organization](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/creating-trail-organization.html) trong *AWS CloudTrail User Guide*.

Bạn có thể gửi miễn phí một bản sao các management event đang diễn ra tới Amazon S3 bucket từ CloudTrail bằng cách tạo một trail, tuy nhiên vẫn có phí lưu trữ Amazon S3. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/). Để biết về giá Amazon S3, xem [Amazon S3 Pricing](https://aws.amazon.com/s3/pricing/).

**CloudTrail Lake event data store**

*CloudTrail Lake* cho phép bạn chạy query dạng SQL trên event. CloudTrail Lake chuyển event có sẵn ở định dạng JSON theo hàng sang định dạng [Apache ORC](https://orc.apache.org/). ORC là định dạng lưu trữ theo cột được tối ưu để lấy dữ liệu nhanh. Event được tổng hợp vào *event data store*, là các tập event bất biến dựa trên tiêu chí bạn chọn bằng cách áp dụng [advanced event selector](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-concepts.html#adv-event-selectors). Các selector bạn áp dụng cho một event data store kiểm soát event nào được lưu lại và có sẵn để query. Để biết thêm về CloudTrail Lake, xem [Working with AWS CloudTrail Lake](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake.html) trong *AWS CloudTrail User Guide*.

CloudTrail Lake event data store và query có tính phí. Khi tạo event data store, bạn chọn [pricing option](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-manage-costs.html#cloudtrail-lake-manage-costs-pricing-option) muốn dùng cho event data store đó. Pricing option quyết định chi phí nạp và lưu event, cùng thời gian giữ mặc định và tối đa của event data store. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/).

## 1. Lambda data event trong CloudTrail

**📘 Theo docs AWS**

[Data event](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#logging-data-events) cung cấp thông tin về các thao tác tài nguyên được thực hiện trên hoặc trong một tài nguyên (ví dụ đọc hoặc ghi vào một Amazon S3 object). Chúng còn được gọi là data plane operation. Data event thường là hoạt động có khối lượng lớn. Mặc định, CloudTrail không ghi hầu hết data event, và **Event history** của CloudTrail không ghi lại chúng.

Một CloudTrail data event được ghi mặc định cho các service được hỗ trợ là `LambdaESMDisabled`. Để biết thêm về cách dùng event này để giúp xử lý sự cố Lambda event source mapping, xem [Dùng CloudTrail để xử lý sự cố Lambda event source bị tắt](#3-dùng-cloudtrail-để-xử-lý-sự-cố-lambda-event-source-bị-tắt).

Data event có tính thêm phí. Để biết thêm về giá CloudTrail, xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/).

Bạn có thể ghi data event cho loại tài nguyên `AWS::Lambda::Function` bằng CloudTrail console, AWS CLI hoặc các thao tác CloudTrail API. Để biết thêm về cách ghi data event, xem [Logging data events with the AWS Management Console](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#logging-data-events-console) và [Logging data events with the AWS Command Line Interface](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-data-events-with-cloudtrail.html#creating-data-event-selectors-with-the-AWS-CLI) trong *AWS CloudTrail User Guide*.

Bảng sau liệt kê loại tài nguyên Lambda mà bạn có thể ghi data event. Cột **Data event type (console)** cho biết giá trị cần chọn từ danh sách **Data event type** trên CloudTrail console. Cột **Giá trị resources.type** cho biết giá trị `resources.type` mà bạn chỉ định khi cấu hình advanced event selector bằng AWS CLI hoặc CloudTrail API. Cột **Data API được ghi vào CloudTrail** cho biết các API call được ghi vào CloudTrail cho loại tài nguyên đó.

| Data event type (console) | Giá trị resources.type | Data API được ghi vào CloudTrail |
| --- | --- | --- |
| Lambda | AWS::Lambda::Function | [Invoke](https://docs.aws.amazon.com/lambda/latest/api/API_Invoke.html) |

Bạn có thể cấu hình advanced event selector để lọc theo các field `eventName`, `readOnly` và `resources.ARN` để chỉ ghi những event quan trọng với bạn. Ví dụ sau là dạng JSON của một cấu hình data event chỉ ghi event của một Event Function cụ thể. Để biết thêm về các field này, xem [AdvancedFieldSelector](https://docs.aws.amazon.com/awscloudtrail/latest/APIReference/API_AdvancedFieldSelector.html) trong *AWS CloudTrail API Reference*.

```
[
  {
    "name": "function-invokes",
    "fieldSelectors": [
      {
        "field": "eventCategory",
        "equals": [
          "Data"
        ]
      },
      {
        "field": "resources.type",
        "equals": [
          "AWS::Lambda::Function"
        ]
      },
      {
        "field": "resources.ARN",
        "equals": [
          "arn:aws:lambda:us-east-1:111122223333:function:hello-world"
        ]
      }
    ]
  }
]
```

## 2. Lambda management event trong CloudTrail

**📘 Theo docs AWS**

[Management event](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-management-events-with-cloudtrail.html#logging-management-events) cung cấp thông tin về các thao tác quản lý được thực hiện trên tài nguyên trong AWS account. Chúng còn được gọi là control plane operation. Mặc định, CloudTrail ghi management event.

Lambda hỗ trợ ghi các action sau dưới dạng management event trong file log CloudTrail.

> **Lưu ý**
>
> Trong file log CloudTrail, `eventName` có thể chứa thông tin ngày và phiên bản, nhưng vẫn chỉ cùng một public API action. Ví dụ, action `GetFunction` xuất hiện là `GetFunction20150331v2`. Danh sách sau chỉ rõ khi nào tên event khác tên API action.

- [AddLayerVersionPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddLayerVersionPermission.html)
- [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html) (tên event: `AddPermission20150331v2`)
- [CreateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_CreateAlias.html) (tên event: `CreateAlias20150331`)
- [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html) (tên event: `CreateEventSourceMapping20150331`)
- [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) (tên event: `CreateFunction20150331`)

  (Tham số `Environment` và `ZipFile` bị lược khỏi CloudTrail log của `CreateFunction`.)
- [CreateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunctionUrlConfig.html)
- [CreateLayer](https://docs.aws.amazon.com/lambda/latest/api/API_CreateLayer.html)
- [DeleteAlias](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteAlias.html) (tên event: `DeleteAlias20150331`)
- [DeleteCodeSigningConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteCodeSigningConfig.html)
- [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html) (tên event: `DeleteEventSourceMapping20150331`)
- [DeleteFunction](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunction.html) (tên event: `DeleteFunction20150331`)
- [DeleteFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionConcurrency.html) (tên event: `DeleteFunctionConcurrency20171031`)
- [DeleteFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunctionUrlConfig.html)
- [DeleteLayer](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayer.html) (Lambda ghi một event `DeleteLayer` cho mỗi call. Các layer version mà Lambda xóa cùng layer không có event `DeleteLayerVersion20181031` riêng.)
- [DeleteProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteProvisionedConcurrencyConfig.html)
- [GetAlias](https://docs.aws.amazon.com/lambda/latest/api/API_GetAlias.html) (tên event: `GetAlias20150331`)
- [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html)
- [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html)
- [GetFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionUrlConfig.html)
- [GetFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunctionConfiguration.html)
- [GetLayer](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayer.html)
- [GetLayerVersionPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetLayerVersionPolicy.html)
- [GetPolicy](https://docs.aws.amazon.com/lambda/latest/api/API_GetPolicy.html)
- [ListEventSourceMappings](https://docs.aws.amazon.com/lambda/latest/api/API_ListEventSourceMappings.html)
- [ListFunctions](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctions.html)
- [ListFunctionUrlConfigs](https://docs.aws.amazon.com/lambda/latest/api/API_ListFunctionUrlConfigs.html)
- [PublishLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishLayerVersion.html) (tên event: `PublishLayerVersion20181031`)

  (Tham số `ZipFile` bị lược khỏi CloudTrail log của `PublishLayerVersion`.)
- [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html) (tên event: `PublishVersion20150331`)
- [PutFunctionConcurrency](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionConcurrency.html) (tên event: `PutFunctionConcurrency20171031`)
- [PutFunctionCodeSigningConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionCodeSigningConfig.html)
- [PutFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutFunctionEventInvokeConfig.html)
- [PutProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutProvisionedConcurrencyConfig.html)
- [PutRuntimeManagementConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutRuntimeManagementConfig.html)
- [RemovePermission](https://docs.aws.amazon.com/lambda/latest/api/API_RemovePermission.html) (tên event: `RemovePermission20150331v2`)
- [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html) (tên event: `TagResource20170331v2`)
- [UntagResource](https://docs.aws.amazon.com/lambda/latest/api/API_UntagResource.html) (tên event: `UntagResource20170331v2`)
- [UpdateAlias](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateAlias.html) (tên event: `UpdateAlias20150331`)
- [UpdateCodeSigningConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateCodeSigningConfig.html)
- [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html) (tên event: `UpdateEventSourceMapping20150331`)
- [UpdateFunctionCode](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionCode.html) (tên event: `UpdateFunctionCode20150331v2`)

  (Tham số `ZipFile` bị lược khỏi CloudTrail log của `UpdateFunctionCode`.)
- [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html) (tên event: `UpdateFunctionConfiguration20150331v2`)

  (Tham số `Environment` bị lược khỏi CloudTrail log của `UpdateFunctionConfiguration`.)
- [UpdateFunctionEventInvokeConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionEventInvokeConfig.html)
- [UpdateFunctionUrlConfig](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionUrlConfig.html)
- [UpdateLayer](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateLayer.html)

Lambda cũng ghi các API action của customer-managed runtime dưới dạng management event. Để biết chi tiết, xem [Logging customer-managed runtime API calls with CloudTrail](03-06-05-cmr-monitoring.md).

**💡 Giải thích thêm**

| | Management event | Data event |
| --- | --- | --- |
| Trả lời câu hỏi | Ai đã tạo, sửa, xóa function | Ai đã gọi (`Invoke`) function |
| Ghi mặc định | Có | Không, trừ `LambdaESMDisabled` |
| Thêm phí | Xem **Event history** không mất phí | Có |

## 3. Dùng CloudTrail để xử lý sự cố Lambda event source bị tắt

**📘 Theo docs AWS**

Khi bạn đổi state của một event source mapping bằng API action [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html), API call được ghi dưới dạng management event trong CloudTrail. Event source mapping cũng có thể chuyển thẳng sang state `Disabled` do lỗi.

Với các service sau, Lambda phát data event `LambdaESMDisabled` tới CloudTrail khi event source chuyển sang state Disabled:

- Amazon Simple Queue Service (Amazon SQS)
- Amazon DynamoDB
- Amazon Kinesis

Lambda không hỗ trợ event này cho bất kỳ loại event source mapping nào khác.

Để nhận cảnh báo khi event source mapping của các service được hỗ trợ chuyển sang state `Disabled`, thiết lập một alarm trong Amazon CloudWatch bằng CloudTrail event `LambdaESMDisabled`. Để biết thêm về cách thiết lập CloudWatch alarm, xem [Creating CloudWatch alarms for CloudTrail events: examples](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudwatch-alarms-for-cloudtrail.html).

Entity `serviceEventDetails` trong event message `LambdaESMDisabled` chứa một trong các error code sau.

**`RESOURCE_NOT_FOUND`**

Tài nguyên chỉ định trong request không tồn tại.

**`FUNCTION_NOT_FOUND`**

Event Function gắn với event source không tồn tại.

**`REGION_NAME_NOT_VALID`**

Tên Region cung cấp cho event source hoặc Event Function không hợp lệ.

**`AUTHORIZATION_ERROR`**

Permission chưa được đặt, hoặc cấu hình sai.

**`FUNCTION_IN_FAILED_STATE`**

Code Event Function không compile được, đã gặp exception không phục hồi được, hoặc một lần deploy lỗi đã xảy ra.

## 4. Ví dụ về Lambda event

**📘 Theo docs AWS**

Một event đại diện cho một request từ bất kỳ nguồn nào và chứa thông tin về thao tác API được yêu cầu, ngày giờ của thao tác, tham số request, v.v. File log CloudTrail không phải stack trace có thứ tự của các public API call, nên event không xuất hiện theo thứ tự cụ thể nào.

Ví dụ sau cho thấy các CloudTrail log entry của action `GetFunction` và `DeleteFunction`.

> **Lưu ý**
>
> `eventName` có thể chứa thông tin ngày và phiên bản, như `"GetFunction20150331"`, nhưng vẫn chỉ cùng một public API.

```
{
  "Records": [
    {
      "eventVersion": "1.03",
      "userIdentity": {
        "type": "IAMUser",
        "principalId": "A1B2C3D4E5F6G7EXAMPLE",
        "arn": "arn:aws:iam::111122223333:user/myUserName",
        "accountId": "111122223333",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "myUserName"
      },
      "eventTime": "2015-03-18T19:03:36Z",
      "eventSource": "lambda.amazonaws.com",
      "eventName": "GetFunction",
      "awsRegion": "us-east-1",
      "sourceIPAddress": "127.0.0.1",
      "userAgent": "Python-httplib2/0.8 (gzip)",
      "errorCode": "AccessDenied",
      "errorMessage": "User: arn:aws:iam::111122223333:user/myUserName is not authorized to perform: lambda:GetFunction on resource: arn:aws:lambda:us-west-2:111122223333:function:other-acct-function",
      "requestParameters": null,
      "responseElements": null,
      "requestID": "7aebcd0f-cda1-11e4-aaa2-e356da31e4ff",
      "eventID": "e92a3e85-8ecd-4d23-8074-843aabfe89bf",
      "eventType": "AwsApiCall",
      "recipientAccountId": "111122223333"
    },
    {
      "eventVersion": "1.03",
      "userIdentity": {
        "type": "IAMUser",
        "principalId": "A1B2C3D4E5F6G7EXAMPLE",
        "arn": "arn:aws:iam::111122223333:user/myUserName",
        "accountId": "111122223333",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "myUserName"
      },
      "eventTime": "2015-03-18T19:04:42Z",
      "eventSource": "lambda.amazonaws.com",
      "eventName": "DeleteFunction20150331",
      "awsRegion": "us-east-1",
      "sourceIPAddress": "127.0.0.1",
      "userAgent": "Python-httplib2/0.8 (gzip)",
      "requestParameters": {
        "functionName": "basic-node-task"
      },
      "responseElements": null,
      "requestID": "a2198ecc-cda1-11e4-aaa2-e356da31e4ff",
      "eventID": "20b84ce5-730f-482e-b2b2-e8fcc87ceb22",
      "eventType": "AwsApiCall",
      "recipientAccountId": "111122223333"
    }
  ]
}
```

Để biết về nội dung record của CloudTrail, xem [CloudTrail record contents](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-event-reference-record-contents.html) trong *AWS CloudTrail User Guide*.
