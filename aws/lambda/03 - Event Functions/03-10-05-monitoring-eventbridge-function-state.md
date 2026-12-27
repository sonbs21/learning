# Lambda Function state events in Amazon EventBridge

> Nguồn: **AWS Lambda Developer Guide — Lambda Function state events in Amazon EventBridge**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-eventbridge-function-state.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại event](#1-các-loại-event)
2. [Event khi xóa](#2-event-khi-xóa)
3. [Event ví dụ](#3-event-ví-dụ)
4. [Ví dụ: chạy một function khi một version sẵn sàng](#4-ví-dụ-chạy-một-function-khi-một-version-sẵn-sàng)
5. [Hành vi gửi event](#5-hành-vi-gửi-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda gửi một event tới Amazon EventBridge mỗi khi một Event Function version đổi state do hành động của khách hàng, như tạo, cập nhật, publish hoặc xóa function. Bạn có thể dùng các event này để biết khi nào một version mới sẵn sàng để gọi, khi nào một lần cập nhật code hoặc cấu hình hoàn tất, hoặc khi nào một thao tác tạo, publish hoặc cập nhật thất bại, mà không cần poll [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html).

Bạn không cần bật gì trong Lambda để nhận các event này, và không cần opt-in hay đổi permission. Event được gửi tới default event bus của AWS account sở hữu function, trong AWS Region của function. Dùng EventBridge rule để phản ứng với các event vòng đời. Rule có thể khớp trên các field như function ARN (có chứa version), `detail-type` hoặc `state`. Mỗi event khớp sau đó có thể đi tới các target như AWS Step Functions, AWS Lambda, Amazon Simple Notification Service hoặc Amazon Simple Queue Service. Lambda không tính phí cho các event này, và EventBridge không tính phí cho event gửi tới default bus. Để biết chi tiết về cách tạo rule bằng enhanced builder, xem [EventBridge rules](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-rules.html) trong Amazon EventBridge User Guide.

AWS account sở hữu function luôn nhận event, kể cả khi API call do một role từ account khác thực hiện. Để gửi event tới account khác, hoặc tới một account giám sát tập trung, tạo một rule trong account chủ sở hữu để chuyển tiếp chúng.

## 1. Các loại event

**📘 Theo docs AWS**

`detail-type` của mỗi event nêu tên chuyển đổi trạng thái. Mọi event được phát với `"source": "aws.lambda"`.

| **Detail Type** | **Khi nào được gửi** |
| --- | --- |
| Event Function Version Activating | State chuyển thành Pending sau [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) hoặc [PublishVersion](https://docs.aws.amazon.com/lambda/latest/api/API_PublishVersion.html). |
| Event Function Version Activated | State chuyển thành Active và version có thể được gọi. |
| Event Function Version Activation Failed | State chuyển thành Failed. |
| Event Function Version Active Non Invocable | Version $LATEST của một Lambda Managed Instances function chuyển thành ActiveNonInvocable. Publish một version để có version gọi được. |
| Event Function Version Updating | LastUpdateStatus chuyển thành InProgress. |
| Event Function Version Updated | LastUpdateStatus chuyển thành Successful. |
| Event Function Version Update Failed | LastUpdateStatus chuyển thành Failed. |
| Event Function Version Deactivating | State chuyển thành Deactivating. State này chỉ áp dụng cho Lambda Managed Instances, qua PutFunctionScalingConfig API. |
| Event Function Version Deactivated | State chuyển thành Deactivated. State này chỉ áp dụng cho Lambda Managed Instances, qua PutFunctionScalingConfig API. |
| Event Function Version Deleting | State chuyển thành Deleting. Chỉ gửi khi xóa bất đồng bộ (Lambda Managed Instances và durable function), lúc bắt đầu xóa cả function hoặc xóa một version đã publish. |
| Event Function Version Deleted | Việc xóa cả function hoặc xóa một version đã publish hoàn tất. Gửi cho cả xóa bất đồng bộ (sau event Deleting) lẫn xóa đồng bộ. |

Trong lúc cập nhật, `State` vẫn là `Active` và các invocation tiếp tục dùng code và cấu hình trước đó cho tới khi cập nhật hoàn tất. Nếu bạn chỉ kiểm tra `State`, một lần cập nhật thất bại trông giống như thành công. Dùng các event `Updated` và `Update Failed` để phân biệt.

## 2. Event khi xóa

**📘 Theo docs AWS**

Các event xóa mà Lambda gửi phụ thuộc vào việc function được xóa đồng bộ hay bất đồng bộ.

Lambda xóa on-demand function theo kiểu đồng bộ. Khi bạn gọi [DeleteFunction](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteFunction.html), việc xóa hoàn tất ngay trong call đó, nên Lambda chỉ gửi một event `Event Function Version Deleted`. Lambda xóa Lambda Managed Instances function và durable function theo kiểu bất đồng bộ. Với các function này, trước tiên Lambda gửi event `Event Function Version Deleting` khi bắt đầu xóa. Sau đó nó gửi event `Event Function Version Deleted` khi xóa xong.

Khi bạn xóa cả function theo tên hoặc unqualified ARN, Lambda gửi một event `Deleting` và một event `Deleted` cho function, mỗi event có unqualified function ARN trong `resources`. Lambda không gửi event riêng cho từng version đã publish. Khi bạn xóa một version cụ thể, các event mang qualified ARN của version đó.

> **Lưu ý**
>
> Mỗi event có `revisionId` riêng, trừ các event `Event Function Version Deleting` và `Event Function Version Deleted` của cùng một lần xóa, vốn dùng chung `revisionId`.

## 3. Event ví dụ

**📘 Theo docs AWS**

```json
{
  "version": "0",
  "id": "7bf73129-1428-4cd3-a780-95db273d1602",
  "detail-type": "Event Function Version Activated",
  "source": "aws.lambda",
  "account": "111122223333",
  "time": "2026-09-26T18:43:48Z",
  "region": "us-east-1",
  "resources": ["arn:aws:lambda:us-east-1:111122223333:function:my-fn:1"],
  "detail": {
    "action": "CreateFunction",
    "state": "Active",
    "lastUpdateStatus": "Successful",
    "revisionId": "8f3b1c2a-4e5d-4a6b-9c8d-1e2f3a4b5c6d"
  }
}
```

Field `resources` chứa qualified function ARN, có chứa version, nên bạn có thể lọc event của một version cụ thể. Khi bạn xóa cả function theo tên hoặc unqualified ARN, các event xóa mang unqualified function ARN, và Lambda không gửi event riêng cho từng version. Để biết chi tiết, xem [Event khi xóa](#2-event-khi-xóa).

Field `time` cho biết lúc state thay đổi, không phải lúc Lambda gửi event. Field `action` nêu tên API call đã bắt đầu thay đổi: `CreateFunction`, `PublishVersion`, `UpdateFunctionCode`, `UpdateFunctionConfiguration`, `DeleteFunction`, `PutRuntimeManagementConfig` hoặc `PutFunctionScalingConfig`. Các field `state`, `stateReason`, `stateReasonCode`, `lastUpdateStatus` và `lastUpdateStatusReasonCode` dùng cùng giá trị mà [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html) trả về. Lambda bỏ ra những field trong số này không có giá trị.

## 4. Ví dụ: chạy một function khi một version sẵn sàng

**📘 Theo docs AWS**

1. Tạo một rule khớp event `Event Function Version Activated`.

```bash
aws events put-rule --name lambda-fn-activated \
  --event-pattern '{"source":["aws.lambda"],"detail-type":["Event Function Version Activated"]}'
```

2. Cấp cho EventBridge permission gọi target function, để function có thể được gọi ngay khi bạn thêm nó làm target.

```bash
aws lambda add-permission --function-name on-fn-ready --statement-id eb-fn-activated \
  --action lambda:InvokeFunction --principal events.amazonaws.com \
  --source-arn arn:aws:events:us-east-1:111122223333:rule/lambda-fn-activated
```

3. Thêm function làm target của rule. Từ đó, các event khớp đi tới function.

```bash
aws events put-targets --rule lambda-fn-activated \
  --targets 'Id=1,Arn=arn:aws:lambda:us-east-1:111122223333:function:on-fn-ready'
```

## 5. Hành vi gửi event

**📘 Theo docs AWS**

Lambda gửi mỗi event tới EventBridge ít nhất một lần, nên bạn có thể nhận event trùng. Dùng `revisionId` để loại trùng trong cùng một `detail-type`. Event có thể tới không đúng thứ tự, kể cả với cùng một version. Hãy so sánh `time` của event, hoặc gọi [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html) khi bạn cần state hiện tại.

**💡 Giải thích thêm**

Muốn biết deploy xong hay chưa, chọn đúng event theo việc bạn vừa làm:

| Bạn vừa làm | Thành công | Thất bại |
| --- | --- | --- |
| Tạo function hoặc publish version | `Event Function Version Activated` | `Event Function Version Activation Failed` |
| Cập nhật code hoặc cấu hình | `Event Function Version Updated` | `Event Function Version Update Failed` |
