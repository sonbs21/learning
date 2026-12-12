# Create a custom termination policy with Lambda

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a custom termination policy with Lambda**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/lambda-custom-termination-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Custom termination policy*, *input data*, *response data*, *resource-based policy*, *service-linked role*, *qualified/unqualified ARN*, tên trường JSON và tên thiết lập trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-08-00-as-instance-termination.md](08-08-00-as-instance-termination.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Input data](#1-input-data)
2. [Response data](#2-response-data)
3. [Lưu ý](#3-lưu-ý)
4. [Tạo Lambda function](#4-tạo-lambda-function)
5. [Giới hạn](#5-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng termination policy để ưu tiên instance nào bị terminate trước khi giảm kích thước Auto Scaling group (gọi là *scale in*). Auto Scaling group dùng một default termination policy, nhưng bạn có thể tùy chọn chọn hoặc tạo termination policy của riêng mình. Để biết thêm về việc chọn termination policy định sẵn, xem [Configure termination policies for Amazon EC2 Auto Scaling](08-08-01-00-ec2-auto-scaling-termination-policies.md).

Trong chủ đề này, bạn học cách tạo custom termination policy bằng một AWS Lambda function mà Amazon EC2 Auto Scaling gọi để phản ứng với một số sự kiện. Lambda function bạn tạo xử lý thông tin trong input data do Amazon EC2 Auto Scaling gửi và trả về danh sách instance sẵn sàng để terminate.

Custom termination policy cho bạn kiểm soát tốt hơn về instance nào bị terminate, và khi nào. Ví dụ, khi Auto Scaling group scale in, Amazon EC2 Auto Scaling không thể xác định có workload nào đang chạy không nên bị gián đoạn hay không. Với một Lambda function, bạn có thể xác thực yêu cầu terminate và chờ tới khi workload xong rồi mới trả instance ID về cho Amazon EC2 Auto Scaling để terminate.

**💡 Giải thích thêm**

```
Auto Scaling cần terminate → gọi Lambda với input data (gợi ý instance)
   → Lambda kiểm tra workload → trả InstanceIDs sẵn sàng (hoặc rỗng nếu chưa)
   → Auto Scaling terminate theo danh sách đó
```

---

## 1. Input data

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling tạo một JSON payload cho các scale in event, và cũng làm vậy khi instance sắp bị terminate do tính năng maximum instance lifetime hoặc instance refresh. Nó cũng tạo JSON payload cho các scale in event mà nó có thể khởi động khi cân bằng lại group giữa các Availability Zone.

Payload này chứa thông tin về capacity Amazon EC2 Auto Scaling cần terminate, danh sách instance nó gợi ý terminate, và sự kiện đã khởi động việc terminate.

Sau đây là payload mẫu:

```json
{
  "AutoScalingGroupARN": "arn:aws:autoscaling:us-east-1:<account-id>:autoScalingGroup:d4738357-2d40-4038-ae7e-b00ae0227003:autoScalingGroupName/my-asg",
  "AutoScalingGroupName": "my-asg",
  "CapacityToTerminate": [
    {
      "AvailabilityZone": "us-east-1b",
      "Capacity": 2,
      "InstanceMarketOption": "on-demand"
    },
    {
      "AvailabilityZone": "us-east-1b",
      "Capacity": 1,
      "InstanceMarketOption": "spot"
    },
    {
      "AvailabilityZone": "us-east-1c",
      "Capacity": 3,
      "InstanceMarketOption": "on-demand"
    }
  ],
  "Instances": [
    {
      "AvailabilityZone": "us-east-1b",
      "InstanceId": "i-0056faf8da3e1f75d",
      "InstanceType": "t2.nano",
      "InstanceMarketOption": "on-demand"
    },
    {
      "AvailabilityZone": "us-east-1c",
      "InstanceId": "i-02e1c69383a3ed501",
      "InstanceType": "t2.nano",
      "InstanceMarketOption": "on-demand"
    },
    {
      "AvailabilityZone": "us-east-1c",
      "InstanceId": "i-036bc44b6092c01c7",
      "InstanceType": "t2.nano",
      "InstanceMarketOption": "on-demand"
    },
    ...
  ],
  "Cause": "SCALE_IN"
}
```

Payload gồm tên Auto Scaling group, Amazon Resource Name (ARN) của nó, và các phần tử sau:

- `CapacityToTerminate` mô tả bao nhiêu Spot hoặc On-Demand capacity được đặt để terminate ở một Availability Zone nhất định.
- `Instances` thể hiện các instance mà Amazon EC2 Auto Scaling gợi ý terminate dựa trên thông tin trong `CapacityToTerminate`.
- `Cause` mô tả sự kiện gây ra việc terminate: `SCALE_IN`, `INSTANCE_REFRESH`, `MAX_INSTANCE_LIFETIME`, hoặc `REBALANCE`.

Thông tin sau phác thảo các yếu tố quan trọng nhất trong cách Amazon EC2 Auto Scaling tạo `Instances` trong input data:

- Duy trì cân bằng giữa các Availability Zone được ưu tiên khi instance bị terminate do scale in event và do instance refresh. Do đó, nếu một Availability Zone có nhiều instance hơn các Availability Zone khác mà group dùng, input data chỉ chứa các instance đủ điều kiện terminate từ Availability Zone mất cân bằng đó. Nếu các Availability Zone mà group dùng đã cân bằng, input data chứa instance từ mọi Availability Zone của group.
- Khi dùng [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md), việc duy trì cân bằng Spot và On-Demand capacity theo phần trăm mong muốn cho mỗi purchase option cũng được ưu tiên. AWS trước tiên xác định loại nào trong hai loại (Spot hay On-Demand) nên bị terminate. Sau đó AWS xác định instance nào (trong purchase option đã xác định) ở Availability Zone nào có thể terminate để các Availability Zone cân bằng nhất.

**💡 Giải thích thêm**

| Trường | Ý nghĩa | Trong ví dụ |
|---|---|---|
| `CapacityToTerminate` | Cần terminate bao nhiêu, ở zone nào, Spot hay On-Demand | 1b: 2 on-demand + 1 spot; 1c: 3 on-demand |
| `Instances` | Instance được **gợi ý** | Danh sách các `t2.nano` |
| `Cause` | Lý do | `SCALE_IN` (khác: `INSTANCE_REFRESH`, `MAX_INSTANCE_LIFETIME`, `REBALANCE`) |

---

## 2. Response data

**📘 Theo docs AWS**

Input data và response data cùng phối hợp để thu hẹp danh sách instance cần terminate.

Với input đã cho, response từ Lambda function nên giống ví dụ sau:

```json
{
  "InstanceIDs": [
    "i-02e1c69383a3ed501",
    "i-036bc44b6092c01c7",
    ...
  ]
}
```

`InstanceIDs` trong response thể hiện các instance sẵn sàng để terminate.

Ngoài ra, bạn có thể trả về một tập instance khác sẵn sàng để terminate, ghi đè các instance trong input data. Nếu không có instance nào sẵn sàng để terminate khi Lambda function được gọi, bạn cũng có thể chọn không trả về instance nào.

Khi không có instance nào sẵn sàng để terminate, response từ Lambda function nên giống ví dụ sau:

```json
{
  "InstanceIDs": [ ]
}
```

**💡 Giải thích thêm**

| Response | Nghĩa |
|---|---|
| `InstanceIDs` lấy từ input | Đồng ý với gợi ý |
| `InstanceIDs` khác input | Ghi đè gợi ý |
| `"InstanceIDs": [ ]` | Chưa có instance nào sẵn sàng |

---

## 3. Lưu ý

**📘 Theo docs AWS**

Lưu ý những điều sau khi dùng custom termination policy:

- Trả về một instance đầu tiên trong response data không đảm bảo nó bị terminate. Nếu Lambda function trả về nhiều instance hơn số cần thiết khi được gọi, Amazon EC2 Auto Scaling đánh giá từng instance theo các termination policy khác bạn đã chỉ định cho Auto Scaling group. Khi có nhiều termination policy, nó cố áp termination policy kế tiếp trong danh sách, và nếu vẫn còn nhiều instance hơn số cần terminate, nó chuyển sang termination policy kế tiếp, cứ thế. Nếu không chỉ định termination policy nào khác, default termination policy được dùng để xác định instance nào bị terminate.
- Nếu không có instance nào được trả về hoặc Lambda function bị timeout, Amazon EC2 Auto Scaling chờ một thời gian ngắn rồi gọi lại function. Với bất kỳ scale in event nào, nó tiếp tục thử chừng nào desired capacity của group còn nhỏ hơn current capacity. Với việc terminate do instance refresh, nó tiếp tục thử trong một giờ. Sau đó, nếu vẫn không terminate được instance nào, thao tác instance refresh thất bại. Với maximum instance lifetime, Amazon EC2 Auto Scaling tiếp tục thử terminate instance được xác định là vượt quá maximum lifetime.
- Vì function được thử lại liên tục, hãy đảm bảo kiểm thử và sửa mọi lỗi cố định trong code trước khi dùng Lambda function làm custom termination policy.
- Nếu bạn ghi đè input data bằng danh sách instance riêng cần terminate, và việc terminate các instance này làm các Availability Zone mất cân bằng, Amazon EC2 Auto Scaling dần cân bằng lại phân bố capacity giữa các Availability Zone. Trước tiên, nó gọi Lambda function để xem có instance nào sẵn sàng terminate không, để xác định có bắt đầu cân bằng lại hay không. Nếu có instance sẵn sàng terminate, nó launch instance mới trước. Khi các instance launch xong, nó phát hiện current capacity của group cao hơn desired capacity và khởi động một scale in event.
- Custom termination policy không ảnh hưởng tới khả năng bạn dùng thêm scale in protection để bảo vệ một số instance khỏi bị terminate. Để biết thêm, xem [Use instance scale-in protection to control instance termination](08-08-03-ec2-auto-scaling-instance-protection.md).
- Nếu Lambda function không trả về instance nào, điều này không tự động ngăn mọi việc terminate. Amazon EC2 Auto Scaling vẫn sẽ terminate các instance bị Auto Scaling health check xem là unhealthy, bất kể termination policy.

**💡 Giải thích thêm**

Khi Lambda trả rỗng hoặc timeout, Auto Scaling thử lại:

| `Cause` | Thử lại tới khi |
|---|---|
| Scale in | Desired capacity không còn < current capacity |
| Instance refresh | 1 giờ, sau đó instance refresh **thất bại** |
| Maximum instance lifetime | Tiếp tục thử với instance vượt lifetime |

- Trả nhiều hơn số cần → các termination policy tiếp theo trong danh sách (hoặc `Default`) chọn tiếp.
- Instance unhealthy vẫn bị terminate dù Lambda trả rỗng.
- Lỗi cố định trong code sẽ bị gọi lặp mãi → kiểm thử kỹ trước.

---

## 4. Tạo Lambda function

**📘 Theo docs AWS**

Bắt đầu bằng việc tạo Lambda function, để bạn có thể chỉ định Amazon Resource Name (ARN) của nó trong termination policy của Auto Scaling group.

**Để tạo Lambda function (console)**

1. Mở [trang Functions](https://console.aws.amazon.com/lambda/home#/functions) trên Lambda console.
2. Trên navigation bar ở đầu màn hình, chọn cùng Region bạn đã dùng khi tạo Auto Scaling group.
3. Chọn **Create function**, **Author from scratch**.
4. Dưới **Basic information**, ở **Function name**, nhập tên function.
5. Chọn **Create function**. Bạn được đưa về phần code và cấu hình của function.
6. Khi function vẫn đang mở trên console, dưới **Function code**, dán code của bạn vào editor.
7. Chọn **Deploy**.
8. Tùy chọn, tạo một published version của Lambda function bằng cách chọn tab **Versions** rồi **Publish new version**. Để tìm hiểu thêm về versioning trong Lambda, xem [Lambda function versions](https://docs.aws.amazon.com/lambda/latest/dg/configuration-versions.html) trong *AWS Lambda Developer Guide*.
9. Nếu bạn đã chọn publish một version, chọn tab **Aliases** nếu muốn gắn một alias với version này của Lambda function. Để tìm hiểu thêm về alias trong Lambda, xem [Lambda function aliases](https://docs.aws.amazon.com/lambda/latest/dg/configuration-aliases.html) trong *AWS Lambda Developer Guide*.
10. Tiếp theo, chọn tab **Configuration** rồi **Permissions**.
11. Cuộn xuống **Resource-based policy** rồi chọn **Add permissions**. Resource-based policy được dùng để cấp quyền gọi function cho principal được chỉ định trong policy. Trong trường hợp này, principal sẽ là [Amazon EC2 Auto Scaling service-linked role](../12%20-%20Security/12-04-04-autoscaling-service-linked-role.md) gắn với Auto Scaling group.
12. Trong phần **Policy statement**, cấu hình permission:
    1. Chọn **AWS account**.
    2. Ở **Principal**, nhập ARN của service-linked role gọi function, ví dụ **arn:aws:iam::<aws-account-id>:role/aws-service-role/autoscaling.amazonaws.com/AWSServiceRoleForAutoScaling**.
    3. Ở **Action**, chọn **lambda:InvokeFunction**.
    4. Ở **Statement ID**, nhập một statement ID duy nhất, như **AllowInvokeByAutoScaling**.
    5. Chọn **Save**.
13. Sau khi làm theo các hướng dẫn này, tiếp tục bước tiếp theo là chỉ định ARN của function trong termination policy của Auto Scaling group. Để biết thêm, xem [Change the termination policy for an Auto Scaling group](08-08-01-01-custom-termination-policy.md).

> **Lưu ý**
> Để xem các ví dụ có thể dùng làm tham chiếu khi phát triển Lambda function, xem [GitHub repository](https://github.com/aws-samples/amazon-ec2-auto-scaling-group-examples) của Amazon EC2 Auto Scaling.

**💡 Giải thích thêm**

```
1. Tạo function (cùng Region với group) → dán code → Deploy
2. (tùy chọn) Publish version → gắn alias
3. Resource-based policy: Principal = AWSServiceRoleForAutoScaling, Action = lambda:InvokeFunction
4. Gắn ARN function vào termination policy của group (đứng đầu danh sách)
```

---

## 5. Giới hạn

**📘 Theo docs AWS**

- Bạn chỉ có thể chỉ định **một** Lambda function trong termination policy của một Auto Scaling group. Nếu có nhiều termination policy được chỉ định, Lambda function phải được chỉ định đầu tiên.
- Bạn có thể tham chiếu Lambda function bằng unqualified ARN (không có hậu tố) hoặc qualified ARN có hậu tố là version hoặc alias. Nếu dùng unqualified ARN (ví dụ `function:my-function`), resource-based policy phải được tạo trên version chưa publish của function. Nếu dùng qualified ARN (ví dụ `function:my-function:1` hoặc `function:my-function:prod`), resource-based policy phải được tạo trên đúng published version đó của function.
- Bạn không thể dùng qualified ARN có hậu tố `$LATEST`. Nếu bạn cố thêm custom termination policy tham chiếu qualified ARN có hậu tố `$LATEST`, sẽ gây ra lỗi.
- Số instance cung cấp trong input data bị giới hạn ở 30.000 instance. Nếu có hơn 30.000 instance có thể bị terminate, input data gồm `"HasMoreInstances": true` để cho biết số instance tối đa đã được trả về.
- Thời gian chạy tối đa của Lambda function là hai giây (2000 mili giây). Theo best practice, bạn nên đặt giá trị timeout của Lambda function dựa trên thời gian chạy dự kiến. Lambda function có timeout mặc định ba giây, nhưng có thể giảm.
- Nếu thời gian chạy vượt giới hạn 2 giây, mọi scale in action sẽ bị tạm giữ cho tới khi thời gian chạy xuống dưới ngưỡng này. Với Lambda function luôn có thời gian chạy dài hơn, hãy tìm cách giảm thời gian chạy, như cache kết quả để có thể lấy lại trong các lần gọi Lambda tiếp theo.
- Không hỗ trợ Lambda function khác account. Lambda function dùng làm custom termination policy phải nằm trong cùng AWS account với Auto Scaling group. Hướng dẫn thiết lập trên trang này tập trung cụ thể vào cấu hình cùng account.
- Custom termination policy không áp dụng cho instance unhealthy. Instance unhealthy luôn được xem là đủ điều kiện terminate, và Lambda function chỉ đánh giá thứ tự terminate cho các instance còn lại.

**💡 Giải thích thêm**

| Giới hạn | Giá trị |
|---|---|
| Số Lambda function mỗi group | 1, đứng đầu danh sách |
| ARN | Unqualified, hoặc qualified bằng version/alias — **không** `$LATEST` |
| Resource-based policy | Đặt trên đúng version mà ARN trỏ tới |
| Instance trong input data | Tối đa 30.000 (`"HasMoreInstances": true` nếu nhiều hơn) |
| Thời gian chạy | Tối đa 2 giây; vượt → scale in bị tạm giữ |
| Cross-account | Không hỗ trợ |
