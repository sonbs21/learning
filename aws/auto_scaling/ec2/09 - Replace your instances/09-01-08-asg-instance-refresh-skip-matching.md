# Use an instance refresh with skip matching

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use an instance refresh with skip matching**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-instance-refresh-skip-matching.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Skip matching*, *desired configuration*, *mixed instances policy*, *override*, tham số JSON và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Skip matching (quy trình cơ bản)](#1-skip-matching-quy-trình-cơ-bản)
2. [Skip matching (mixed instances group)](#2-skip-matching-mixed-instances-group)
   - [2.1 Với launch template mới](#21-với-launch-template-mới)
   - [2.2 Với tập instance type đã cập nhật](#22-với-tập-instance-type-đã-cập-nhật)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Skip matching bảo Amazon EC2 Auto Scaling bỏ qua các instance đã có bản cập nhật mới nhất. Bằng cách này, bạn không thay nhiều instance hơn mức cần. Việc này hữu ích khi bạn muốn đảm bảo Auto Scaling group dùng một version cụ thể của launch template và chỉ thay những instance dùng version khác.

Các lưu ý sau áp dụng cho skip matching:

- Nếu bạn bắt đầu instance refresh với cả skip matching và một *desired configuration*, Amazon EC2 Auto Scaling kiểm tra xem có instance nào khớp desired configuration không. Sau đó, nó chỉ thay các instance không khớp desired configuration. Sau khi instance refresh thành công, Amazon EC2 Auto Scaling cập nhật group để phản ánh desired configuration.
- Nếu bạn bắt đầu instance refresh với skip matching nhưng không chỉ định desired configuration, Amazon EC2 Auto Scaling kiểm tra xem có instance nào khớp cấu hình bạn lưu lần cuối trên Auto Scaling group không. Sau đó, nó chỉ thay các instance không khớp cấu hình đã lưu lần cuối.
- Bạn có thể dùng skip matching với một launch template mới, một version mới của launch template, hoặc một tập instance type. Nếu bạn bật skip matching nhưng không có thứ nào trong số này thay đổi, instance refresh sẽ thành công ngay mà không thay instance nào. Nếu bạn đã thay đổi gì khác trong desired configuration (như đổi Spot allocation strategy), Amazon EC2 Auto Scaling chờ instance refresh thành công. Sau đó, nó cập nhật thiết lập Auto Scaling group để phản ánh desired configuration mới.
- Bạn không thể dùng skip matching với một launch configuration mới.
- Khi bạn bắt đầu instance refresh và cung cấp desired configuration, Amazon EC2 Auto Scaling đảm bảo mọi instance dùng desired configuration của bạn. Do đó, khi bạn chỉ định `$Default` hoặc `$Latest` làm version mong muốn cho launch template rồi tạo một version mới của launch template trong khi instance refresh đang diễn ra, mọi instance đã được thay sẽ bị thay lại.
- Skip matching không biết user data script trong launch template có kéo code cập nhật và cài lên instance mới hay không. Kết quả là skip matching có thể bỏ qua việc thay các instance có cài code cũ. Trong trường hợp này, bạn nên tắt skip matching để đảm bảo mọi instance nhận code mới nhất, ngay cả khi không có cập nhật version launch template.

Phần này gồm hướng dẫn AWS CLI để bắt đầu instance refresh có bật skip matching. Để xem hướng dẫn dùng console, xem [Start an instance refresh (console)](09-01-03-start-instance-refresh.md#1-bắt-đầu-instance-refresh-console).

**💡 Giải thích thêm**

| Tình huống | Skip matching so với |
|---|---|
| Có desired configuration | Desired configuration |
| Không có desired configuration | Cấu hình lưu lần cuối trên group |

| Lưu ý | Hệ quả |
|---|---|
| Launch template / version / instance type không đổi | Refresh thành công ngay, không thay gì |
| Launch configuration mới | Không dùng được skip matching |
| Version `$Default`/`$Latest` + tạo version mới giữa chừng | Instance đã thay bị thay lại |
| Code kéo qua user data | Skip matching không thấy → tắt skip matching |

---

## 1. Skip matching (quy trình cơ bản)

**📘 Theo docs AWS**

Làm theo các bước trong phần này để dùng AWS CLI thực hiện những việc sau:

- Tạo launch template bạn muốn áp dụng cho instance.
- Bắt đầu instance refresh để áp dụng launch template cho Auto Scaling group. Nếu bạn không bật skip matching, mọi instance sẽ bị thay. Điều này đúng ngay cả khi launch template dùng để cấp phát instance giống với cái bạn chỉ định trong desired configuration.

**Để dùng skip matching với launch template mới**

1. Dùng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) để tạo launch template mới cho Auto Scaling group. Kèm tùy chọn `--launch-template-data` và JSON input định nghĩa chi tiết các instance được tạo cho Auto Scaling group.

   Ví dụ, dùng lệnh sau để tạo một launch template cơ bản với AMI ID `ami-0123456789abcdef0` và instance type `t2.micro`.

   ```bash
   aws ec2 create-launch-template --launch-template-name my-template-for-auto-scaling --version-description version1 \
     --launch-template-data '{"ImageId":"ami-0123456789abcdef0","InstanceType":"t2.micro"}'
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
      "LaunchTemplate": {
        "LaunchTemplateId": "lt-068f72b729example",
        "LaunchTemplateName": "my-template-for-auto-scaling",
        "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
        "CreateTime": "2023-01-30T18:16:06.000Z",
        "DefaultVersionNumber": 1,
        "LatestVersionNumber": 1
     }
   }
   ```

   Để biết thêm, xem [Examples for creating and managing launch templates with the AWS CLI](../05%20-%20Launch%20templates/05-05-examples-launch-templates-aws-cli.md).
2. Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) để khởi động quy trình thay instance và áp dụng launch template mới có ID `lt-068f72b729example`. Vì launch template mới, nó chỉ có một version. Nghĩa là version `1` của launch template là đích của instance refresh này. Nếu có scale-out event trong instance refresh, và Amazon EC2 Auto Scaling cấp phát instance mới bằng version `1` của launch template này, chúng sẽ không bị thay. Khi thao tác hoàn tất thành công, launch template mới được áp dụng thành công cho Auto Scaling group.

   ```bash
   aws autoscaling start-instance-refresh --cli-input-json file://config.json
   ```

   Nội dung `config.json`.

   ```json
   {
       "AutoScalingGroupName": "my-asg",
       "DesiredConfiguration": {
         "LaunchTemplate": {
             "LaunchTemplateId": "lt-068f72b729example",
             "Version": "$Default"
          }
       },
       "Preferences": {
         "SkipMatching": true
       }
   }
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
     "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
   }
   ```

**💡 Giải thích thêm**

```
create-launch-template (version 1)
  → start-instance-refresh: DesiredConfiguration.LaunchTemplate + "SkipMatching": true
  → instance đã dùng version 1 (kể cả instance mới do scale out) → không bị thay
```

---

## 2. Skip matching (mixed instances group)

**📘 Theo docs AWS**

Nếu bạn có Auto Scaling group với [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md), làm theo các bước trong phần này để dùng AWS CLI bắt đầu instance refresh có skip matching. Bạn có các tùy chọn sau:

- Cung cấp một launch template mới để áp dụng cho mọi instance type được chỉ định trong policy.
- Cung cấp một tập instance type đã cập nhật, có hoặc không đổi launch template trong policy. Ví dụ, bạn có thể muốn chuyển khỏi các instance type không mong muốn. Bạn sẽ dùng launch template như hiện có, không đổi AMI, security group, hay các chi tiết khác của instance bị thay.

Làm theo các bước ở một trong các phần sau, tùy tùy chọn nào phù hợp nhu cầu.

### 2.1 Với launch template mới

**📘 Theo docs AWS**

**Để dùng skip matching với launch template mới**

1. Dùng lệnh [create-launch-template](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-launch-template.html) để tạo launch template mới cho Auto Scaling group. Kèm tùy chọn `--launch-template-data` và JSON input định nghĩa chi tiết các instance được tạo cho Auto Scaling group.

   Ví dụ, dùng lệnh sau để tạo một launch template với AMI ID `ami-0123456789abcdef0`.

   ```bash
   aws ec2 create-launch-template --launch-template-name my-new-template --version-description version1 \
     --launch-template-data '{"ImageId":"ami-0123456789abcdef0"}'
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
      "LaunchTemplate": {
        "LaunchTemplateId": "lt-04d5cc9b88example",
        "LaunchTemplateName": "my-new-template",
        "CreatedBy": "arn:aws:iam::123456789012:user/Bob",
        "CreateTime": "2023-01-31T15:56:02.000Z",
        "DefaultVersionNumber": 1,
        "LatestVersionNumber": 1
     }
   }
   ```

   Để biết thêm, xem [Examples for creating and managing launch templates with the AWS CLI](../05%20-%20Launch%20templates/05-05-examples-launch-templates-aws-cli.md).
2. Để xem mixed instances policy hiện có của Auto Scaling group, chạy lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html). Bạn sẽ cần thông tin này ở bước tiếp theo, khi bắt đầu instance refresh.

   Lệnh mẫu sau trả về mixed instances policy được cấu hình cho Auto Scaling group tên `my-asg`.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
     "AutoScalingGroups":[
       {
         "AutoScalingGroupName":"my-asg",
         "AutoScalingGroupARN":"arn",
         "MixedInstancesPolicy":{
           "LaunchTemplate":{
             "LaunchTemplateSpecification":{
               "LaunchTemplateId":"lt-073693ed27example",
               "LaunchTemplateName":"my-old-template",
               "Version":"$Default"
             },
             "Overrides":[
               {
                 "InstanceType":"c5.large"
               },
               {
                 "InstanceType":"c5a.large"
               },
               {
                 "InstanceType":"m5.large"
               },
               {
                 "InstanceType":"m5a.large"
               }
             ]
           },
           "InstancesDistribution":{
             "OnDemandAllocationStrategy":"prioritized",
             "OnDemandBaseCapacity":1,
             "OnDemandPercentageAboveBaseCapacity":50,
             "SpotAllocationStrategy":"price-capacity-optimized"
           }
         },
         "MinSize":1,
         "MaxSize":5,
         "DesiredCapacity":4,
         ...
       }
     ]
   }
   ```
3. Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) để khởi động quy trình thay instance và áp dụng launch template mới có ID `lt-04d5cc9b88example`. Vì launch template mới, nó chỉ có một version. Nghĩa là version `1` của launch template là đích của instance refresh này. Nếu có scale-out event trong instance refresh, và Amazon EC2 Auto Scaling cấp phát instance mới bằng version `1` của launch template này, chúng sẽ không bị thay. Khi thao tác hoàn tất thành công, mixed instances policy đã cập nhật được áp dụng thành công cho Auto Scaling group.

   ```bash
   aws autoscaling start-instance-refresh --cli-input-json file://config.json
   ```

   Nội dung `config.json`.

   ```json
   {
     "AutoScalingGroupName":"my-asg",
     "DesiredConfiguration":{
       "MixedInstancesPolicy":{
         "LaunchTemplate":{
           "LaunchTemplateSpecification":{
             "LaunchTemplateId":"lt-04d5cc9b88example",
             "Version":"$Default"
           },
           "Overrides":[
             {
               "InstanceType":"c5.large"
             },
             {
               "InstanceType":"c5a.large"
             },
             {
               "InstanceType":"m5.large"
             },
             {
               "InstanceType":"m5a.large"
             }
           ]
         },
         "InstancesDistribution":{
           "OnDemandAllocationStrategy":"prioritized",
           "OnDemandBaseCapacity":1,
           "OnDemandPercentageAboveBaseCapacity":50,
           "SpotAllocationStrategy":"price-capacity-optimized"
           }
         }
       }
     },
     "Preferences":{
       "SkipMatching":true
     }
   }
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
     "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
   }
   ```

**💡 Giải thích thêm**

- `config.json` giữ nguyên `Overrides` và `InstancesDistribution` lấy từ output `describe-auto-scaling-groups`, chỉ đổi `LaunchTemplateId` từ `lt-073693ed27example` sang `lt-04d5cc9b88example`.
- Lỗi của trang gốc: cuối `config.json` có **thừa một dấu `}`** (sau `InstancesDistribution` có bốn dấu đóng `}` thay vì ba trước `"Preferences"`), nên JSON không hợp lệ. Bản dịch giữ nguyên như trang gốc.

### 2.2 Với tập instance type đã cập nhật

**📘 Theo docs AWS**

Trong quy trình tiếp theo này, bạn cung cấp một tập instance type đã cập nhật mà không đổi launch template.

**Để dùng skip matching với tập instance type đã cập nhật**

1. Để xem mixed instances policy hiện có của Auto Scaling group, chạy lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html). Bạn sẽ cần thông tin này ở bước tiếp theo, khi bắt đầu instance refresh.

   Lệnh mẫu sau trả về mixed instances policy được cấu hình cho Auto Scaling group tên `my-asg`.

   ```bash
   aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
   ```

   Nếu thành công, lệnh trả về output tương tự như sau.

   ```json
   {
     "AutoScalingGroups":[
       {
         "AutoScalingGroupName":"my-asg",
         "AutoScalingGroupARN":"arn",
         "MixedInstancesPolicy":{
           "LaunchTemplate":{
             "LaunchTemplateSpecification":{
               "LaunchTemplateId":"lt-073693ed27example",
               "LaunchTemplateName":"my-template-for-auto-scaling",
               "Version":"$Default"
             },
             "Overrides":[
               {
                 "InstanceType":"c5.large"
               },
               {
                 "InstanceType":"c5a.large"
               },
               {
                 "InstanceType":"m5.large"
               },
               {
                 "InstanceType":"m5a.large"
               }
             ]
           },
           "InstancesDistribution":{
             "OnDemandAllocationStrategy":"prioritized",
             "OnDemandBaseCapacity":1,
             "OnDemandPercentageAboveBaseCapacity":50,
             "SpotAllocationStrategy":"price-capacity-optimized"
           }
         },
         "MinSize":1,
         "MaxSize":5,
         "DesiredCapacity":4,
         ...
       }
     ]
   }
   ```
2. Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) để khởi động quy trình thay instance và áp dụng cập nhật. Nếu bạn muốn thay các instance dùng instance type cụ thể, desired configuration phải chỉ định mixed instance policy chỉ với các instance type bạn muốn. Bạn có thể chọn có thêm instance type mới thay vào chỗ đó hay không.

   Lệnh mẫu sau bắt đầu một instance refresh không có instance type không mong muốn `m5a.large`. Khi một instance type trong group không khớp với một trong ba instance type còn lại, các instance đó bị thay. (Lưu ý rằng instance refresh không chọn instance type để cấp phát instance mới; thay vào đó, [allocation strategy](../07%20-%20Auto%20Scaling%20groups/07-01-03-02-allocation-strategies.md) làm việc đó.) Khi thao tác hoàn tất thành công, mixed instances policy đã cập nhật được áp dụng thành công cho Auto Scaling group.

   ```bash
   aws autoscaling start-instance-refresh --cli-input-json file://config.json
   ```

   Nội dung `config.json`

   ```json
   {
     "AutoScalingGroupName":"my-asg",
     "DesiredConfiguration":{
       "MixedInstancesPolicy":{
         "LaunchTemplate":{
           "LaunchTemplateSpecification":{
             "LaunchTemplateId":"lt-073693ed27example",
             "Version":"$Default"
           },
           "Overrides":[
             {
               "InstanceType":"c5.large"
             },
             {
               "InstanceType":"c5a.large"
             },
             {
               "InstanceType":"m5.large"
             }
           ]
         },
         "InstancesDistribution":{
           "OnDemandAllocationStrategy":"prioritized",
           "OnDemandBaseCapacity":1,
           "OnDemandPercentageAboveBaseCapacity":50,
           "SpotAllocationStrategy":"price-capacity-optimized"
           }
         }
       }
     },
     "Preferences":{
       "SkipMatching":true
     }
   }
   ```

**💡 Giải thích thêm**

| | 2.1 Launch template mới | 2.2 Bỏ instance type |
|---|---|---|
| `LaunchTemplateId` | Đổi sang `lt-04d5cc9b88example` | Giữ `lt-073693ed27example` |
| `Overrides` | Giữ 4 type | Bỏ `m5a.large`, còn 3 |
| Instance bị thay | Instance không dùng launch template mới | Instance thuộc type `m5a.large` |
| Type của instance thay thế | — | Do allocation strategy chọn, không phải instance refresh |

- Trang gốc không đưa output mẫu cho bước 2 ở mục 2.2.
- `config.json` ở mục 2.2 cũng thừa một dấu `}` như mục 2.1. Bản dịch giữ nguyên như trang gốc.
