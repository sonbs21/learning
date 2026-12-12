# Migrate AWS CloudFormation stacks to launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Migrate AWS CloudFormation stacks to launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/migrate-launch-configurations-with-cloudformation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên property CloudFormation, lệnh CLI giữ nguyên tiếng Anh; code block giữ nguyên (placeholder như `REGION` là chỗ bạn thay giá trị của mình).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tìm Auto Scaling group đang dùng launch configuration](#1-tìm-auto-scaling-group-đang-dùng-launch-configuration)
2. [Cập nhật stack để dùng launch template](#2-cập-nhật-stack-để-dùng-launch-template)
3. [Hiểu hành vi cập nhật của tài nguyên trong stack](#3-hiểu-hành-vi-cập-nhật-của-tài-nguyên-trong-stack)
4. [Theo dõi quá trình migrate](#4-theo-dõi-quá-trình-migrate)
5. [Bảng ánh xạ launch configuration](#5-bảng-ánh-xạ-launch-configuration)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể migrate các CloudFormation stack template hiện có từ launch configuration sang launch template. Để làm vậy, thêm trực tiếp một launch template vào stack template hiện có, rồi liên kết launch template với Auto Scaling group trong stack template. Sau đó, dùng template đã sửa để cập nhật stack.

Khi migrate sang launch template, chủ đề này giúp bạn tiết kiệm thời gian bằng cách đưa ra hướng dẫn viết lại các launch configuration trong CloudFormation stack template thành launch template. Để biết thêm về việc migrate launch configuration sang launch template, xem [Migrate your Auto Scaling groups to launch templates](05-03-migrate-to-launch-templates.md).

---

## 1. Tìm Auto Scaling group đang dùng launch configuration

**📘 Theo docs AWS**

**Để tìm Auto Scaling group đang dùng launch configuration**

- Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để liệt kê tên các Auto Scaling group đang dùng launch configuration ở Region đã chỉ định. Thêm tùy chọn `--filters` để thu hẹp kết quả về các group gắn với một CloudFormation stack (bằng cách lọc theo tag key `aws:cloudformation:stack-name`).

  ```
  aws autoscaling describe-auto-scaling-groups --region REGION \
    --filters Name=tag-key,Values=aws:cloudformation:stack-name \
    --query 'AutoScalingGroups[?LaunchConfigurationName!=`null`].AutoScalingGroupName'
  ```

  Sau đây là output ví dụ.

  ```json
  [
      "{stack-name}-group-1",
      "{stack-name}-group-2",
      "{stack-name}-group-3"
  ]
  ```

  Bạn có thể tìm thêm các lệnh AWS CLI hữu ích để tìm Auto Scaling group cần migrate và lọc output trong [Migrate your Auto Scaling groups to launch templates](05-03-migrate-to-launch-templates.md).

> **Quan trọng**
> Nếu tài nguyên trong stack có `AWSEB` trong tên, nghĩa là chúng được tạo qua AWS Elastic Beanstalk. Trong trường hợp này, bạn phải cập nhật môi trường Beanstalk để chỉ thị Elastic Beanstalk gỡ launch configuration và thay bằng launch template.

---

## 2. Cập nhật stack để dùng launch template

**📘 Theo docs AWS**

Làm theo các bước trong phần này để:

- Viết lại launch configuration thành launch template bằng các property tương đương của launch template.
- Liên kết launch template mới với Auto Scaling group.
- Triển khai các cập nhật này.

**Để sửa stack template và cập nhật stack**

1. Làm theo các quy trình chung để sửa stack template mô tả trong [Modifying a stack template](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/using-cfn-updating-stacks-get-template.html) trong *AWS CloudFormation User Guide*.
2. Viết lại launch configuration thành launch template. Xem ví dụ sau:

   **Ví dụ: Một launch configuration đơn giản**

   ```yaml
   ---
   Resources:
     myLaunchConfig: 
       Type: AWS::AutoScaling::LaunchConfiguration
       Properties: 
         ImageId: ami-02354e95b3example
         InstanceType: t3.micro
         SecurityGroups:
           - !Ref EC2SecurityGroup
         KeyName: MyKeyPair
         BlockDeviceMappings: 
           - DeviceName: /dev/xvda
             Ebs: 
               VolumeSize: 150
               DeleteOnTermination: true
         UserData: 
           Fn::Base64: !Sub |
             #!/bin/bash -xe
             yum install -y aws-cfn-bootstrap
             /opt/aws/bin/cfn-signal -e $? --stack ${AWS::StackName} --resource myASG --region ${AWS::Region}
   ```

   **Ví dụ: Launch template tương đương**

   ```yaml
   ---
   Resources:
     myLaunchTemplate:
       Type: AWS::EC2::LaunchTemplate
       Properties:
         LaunchTemplateName: !Sub ${AWS::StackName}-launch-template
         LaunchTemplateData:
           ImageId: ami-02354e95b3example
           InstanceType: t3.micro
           SecurityGroupIds:
             - Ref! EC2SecurityGroup
           KeyName: MyKeyPair
           BlockDeviceMappings: 
             - DeviceName: /dev/xvda
               Ebs: 
                 VolumeSize: 150
                 DeleteOnTermination: true
           UserData: 
             Fn::Base64: !Sub |
               #!/bin/bash -x
               yum install -y aws-cfn-bootstrap
               /opt/aws/bin/cfn-signal -e $? --stack ${AWS::StackName} --resource myASG --region ${AWS::Region}
   ```

   Thông tin tham khảo về mọi property mà Amazon EC2 hỗ trợ, xem [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html) trong *AWS CloudFormation User Guide*.

   Lưu ý launch template có property `LaunchTemplateName` với giá trị `!Sub ${AWS::StackName}-launch-template`. Property này là bắt buộc nếu bạn muốn tên launch template chứa tên stack.

3. Nếu launch configuration có property `IamInstanceProfile`, bạn phải chuyển nó thành một structure và chỉ định tên hoặc ARN của instance profile. Ví dụ, xem [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html).
4. Nếu launch configuration có các property `AssociatePublicIpAddress`, `InstanceMonitoring` hoặc `PlacementTenancy`, bạn phải chuyển chúng thành structure. Ví dụ, xem [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html).

   Ngoại lệ là khi giá trị property `MapPublicIpOnLaunch` trên các subnet dùng cho Auto Scaling group khớp với giá trị property `AssociatePublicIpAddress` trong launch configuration. Khi đó, bạn có thể bỏ qua property `AssociatePublicIpAddress`. Property `AssociatePublicIpAddress` chỉ được dùng để override property `MapPublicIpOnLaunch`, nhằm thay đổi việc instance có nhận địa chỉ IPv4 public lúc launch hay không.

5. Bạn có thể copy security group từ property `SecurityGroups` sang một trong hai chỗ trong launch template. Thông thường, bạn copy security group sang property `SecurityGroupIds`. Tuy nhiên, nếu bạn tạo một structure `NetworkInterfaces` trong launch template để chỉ định property `AssociatePublicIpAddress`, thì bạn phải copy security group sang property `Groups` của network interface thay vào đó.
6. Nếu launch configuration có structure `BlockDeviceMapping` nào với `NoDevice` đặt là `true`, bạn phải chỉ định chuỗi rỗng cho `NoDevice` trong launch template để Amazon EC2 bỏ qua device đó.
7. Nếu launch configuration có property `SpotPrice`, chúng tôi khuyên bạn bỏ nó khỏi launch template. Spot Instance của bạn sẽ launch theo giá Spot hiện tại. Giá này sẽ không bao giờ vượt giá On-Demand.

   Để yêu cầu Spot Instance, bạn có hai lựa chọn loại trừ lẫn nhau:
   - Thứ nhất là dùng structure `InstanceMarketOptions` trong launch template (không khuyến nghị). Để biết thêm, xem [AWS::EC2::LaunchTemplate InstanceMarketOptions](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-ec2-launchtemplate-instancemarketoptions.html) trong *AWS CloudFormation User Guide*.
   - Thứ hai là thêm structure `MixedInstancesPolicy` vào Auto Scaling group. Cách này cho bạn nhiều lựa chọn hơn về cách đưa ra request. Spot Instance request trong launch template không hỗ trợ chọn nhiều hơn một instance type cho mỗi Auto Scaling group. Tuy nhiên, mixed instances policy có hỗ trợ chọn nhiều hơn một instance type cho mỗi Auto Scaling group. Spot Instance request có lợi khi có nhiều instance type để chọn. Để biết thêm, xem [AWS::AutoScaling::AutoScalingGroup MixedInstancesPolicy](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-autoscaling-autoscalinggroup-mixedinstancespolicy.html) trong *AWS CloudFormation User Guide*.

8. Gỡ property `LaunchConfigurationName` khỏi tài nguyên [AWS::AutoScaling::AutoScalingGroup](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-autoscaling-autoscalinggroup.html). Thêm launch template vào thay thế.

   Trong các ví dụ sau, intrinsic function [Ref](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/intrinsic-function-reference-ref.html) lấy ID của tài nguyên [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html) có logical ID `myLaunchTemplate`. Hàm [GetAtt](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/intrinsic-function-reference-getatt.html) lấy số version mới nhất (ví dụ `1`) của launch template cho property `Version`.

   **Ví dụ: Không có mixed instances policy**

   ```yaml
   ---
   Resources:
     myASG:
       Type: AWS::AutoScaling::AutoScalingGroup
       Properties:
         LaunchTemplate:
           LaunchTemplateId: !Ref myLaunchTemplate
           Version: !GetAtt myLaunchTemplate.LatestVersionNumber
         ...
   ```

   **Ví dụ: Có mixed instances policy**

   ```yaml
   ---
   Resources:
     myASG:
       Type: AWS::AutoScaling::AutoScalingGroup
       Properties:        
         MixedInstancesPolicy:
           LaunchTemplate:
             LaunchTemplateSpecification:
               LaunchTemplateId: !Ref myLaunchTemplate
               Version: !GetAtt myLaunchTemplate.LatestVersionNumber
         ...
   ```

   Thông tin tham khảo về mọi property mà Amazon EC2 Auto Scaling hỗ trợ, xem [AWS::AutoScaling::AutoScalingGroup](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-autoscaling-autoscalinggroup.html) trong *AWS CloudFormation User Guide*.

9. Khi sẵn sàng triển khai các cập nhật này, làm theo quy trình CloudFormation để cập nhật stack bằng stack template đã sửa. Để biết thêm, xem [Modifying a stack template](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/using-cfn-updating-stacks-get-template.html) trong *AWS CloudFormation User Guide*.

**💡 Giải thích thêm**

So sánh hai ví dụ YAML ở bước 2, những chỗ thay đổi là:

| Launch configuration | Launch template |
|---|---|
| `Type: AWS::AutoScaling::LaunchConfiguration` | `Type: AWS::EC2::LaunchTemplate` |
| Các property nằm thẳng dưới `Properties` | Nằm dưới `Properties.LaunchTemplateData` |
| `SecurityGroups` | `SecurityGroupIds` |
| — | Thêm `LaunchTemplateName: !Sub ${AWS::StackName}-launch-template` |

Trong ví dụ launch template, bản gốc của AWS ghi `- Ref! EC2SecurityGroup`, khác với cách viết `!Ref` ở ví dụ launch configuration ngay trên. Bản dịch giữ nguyên như bản gốc.

Ở bước 8, phía Auto Scaling group: bỏ `LaunchConfigurationName`, thay bằng `LaunchTemplate` (hoặc `MixedInstancesPolicy.LaunchTemplate.LaunchTemplateSpecification`), dùng `!Ref` cho ID và `!GetAtt …LatestVersionNumber` cho version.

---

## 3. Hiểu hành vi cập nhật của tài nguyên trong stack

**📘 Theo docs AWS**

CloudFormation cập nhật tài nguyên của stack bằng cách so sánh thay đổi giữa template đã cập nhật mà bạn cung cấp với cấu hình tài nguyên bạn đã mô tả ở version trước của stack template. Các cấu hình tài nguyên không thay đổi sẽ không bị ảnh hưởng trong quá trình cập nhật.

CloudFormation hỗ trợ thuộc tính [UpdatePolicy](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-attribute-updatepolicy.html) cho Auto Scaling group. Để thay các instance hiện có sau khi hoàn tất quy trình này, thêm thuộc tính `UpdatePolicy` vào stack. Đặt update policy là `AutoScalingInstanceRefresh`. Để biết thêm, xem [AutoScalingInstanceRefresh policy](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-attribute-updatepolicy.html#cfn-attributes-updatepolicy-instancerefresh) trong *AWS CloudFormation User Guide*.

Nếu bạn không chỉ định thuộc tính `UpdatePolicy` cho Auto Scaling group, launch template sẽ được kiểm tra tính đúng đắn, nhưng CloudFormation **không triển khai** thay đổi nào lên các instance trong Auto Scaling group. Mọi instance mới sẽ dùng launch template của bạn, nhưng instance hiện có tiếp tục chạy với launch configuration mà chúng được launch ban đầu (dù launch configuration đó không còn tồn tại). Ngoại lệ là khi bạn thay đổi purchase option, ví dụ bằng cách thêm mixed instances policy. Khi đó, Auto Scaling group sẽ dần dần thay instance hiện có bằng instance mới để khớp với purchase option mới.

Nếu phải rollback thay đổi chuyển từ launch configuration sang launch template, hãy đảm bảo kiểm thử thao tác rollback.

**💡 Giải thích thêm**

| Có `UpdatePolicy: AutoScalingInstanceRefresh`? | Instance hiện có |
|---|---|
| Có | Được thay qua instance refresh |
| Không | Giữ nguyên (vẫn theo launch configuration cũ); chỉ instance mới dùng launch template — trừ khi đổi purchase option thì group thay dần |

---

## 4. Theo dõi quá trình migrate

**📘 Theo docs AWS**

**Để theo dõi quá trình migrate**

1. Trong [CloudFormation console](https://console.aws.amazon.com/cloudformation), chọn stack bạn đã cập nhật rồi chọn tab **Events** để xem các event của stack.
2. Để cập nhật danh sách event với các event mới nhất, chọn nút refresh trong CloudFormation console.
3. Trong khi stack đang cập nhật, bạn sẽ thấy nhiều event cho mỗi lần cập nhật tài nguyên. Nếu bạn thấy exception trong cột **Status reason** cho biết có vấn đề khi tạo launch template, xem [Troubleshoot Amazon EC2 Auto Scaling: Launch templates](../16%20-%20Troubleshoot/16-04-ts-as-launch-template.md) để biết các nguyên nhân có thể.
4. (Tùy chọn) Tùy cách bạn dùng thuộc tính `UpdatePolicy`, bạn có thể theo dõi tiến trình của Auto Scaling group từ [trang Auto Scaling groups](https://console.aws.amazon.com/ec2/v2/home?#AutoScalingGroups) của Amazon EC2 console. Chọn Auto Scaling group. Trên tab **Activity**, dưới **Activity history**, cột **Status** cho biết Auto Scaling group đã launch hoặc terminate instance thành công chưa, hay scaling activity vẫn đang diễn ra.
5. Khi việc cập nhật stack hoàn tất, CloudFormation phát ra stack event `UPDATE_COMPLETE`. Để biết thêm, xem [Monitoring the progress of a stack update](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/using-cfn-updating-stacks-monitor-stack.html) trong *AWS CloudFormation User Guide*.
6. Sau khi cập nhật stack hoàn tất, mở [trang Launch templates](https://console.aws.amazon.com/ec2/v2/#LaunchTemplates) và [trang Launch configurations](https://console.aws.amazon.com/ec2/v2/home?#LaunchConfigurations) của Amazon EC2 console. Bạn sẽ thấy một launch template mới được tạo, và launch configuration đã bị xóa.

---

## 5. Bảng ánh xạ launch configuration

**📘 Theo docs AWS**

Để tham khảo, bảng sau liệt kê mọi property cấp cao nhất của tài nguyên [AWS::AutoScaling::LaunchConfiguration](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-autoscaling-launchconfiguration.html) cùng property tương ứng trong tài nguyên [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html).

| Property nguồn trong launch configuration | Property đích trong launch template |
|---|---|
| AssociatePublicIpAddress | NetworkInterfaces.AssociatePublicIpAddress |
| BlockDeviceMappings | BlockDeviceMappings |
| ClassicLinkVPCId | Không có¹ |
| ClassicLinkVPCSecurityGroups | Không có¹ |
| EbsOptimized | EbsOptimized |
| IamInstanceProfile | IamInstanceProfile.Arn hoặc IamInstanceProfile.Name, không dùng cả hai |
| ImageId | ImageId |
| InstanceId | InstanceId |
| InstanceMonitoring | Monitoring.Enabled |
| InstanceType | InstanceType |
| KernelId | KernelId |
| KeyName | KeyName |
| LaunchConfigurationName | LaunchTemplateName |
| MetadataOptions | MetadataOptions |
| PlacementTenancy | Placement.Tenancy |
| RamDiskId | RamDiskId |
| SecurityGroups | SecurityGroupIds hoặc NetworkInterfaces.Groups, không dùng cả hai |
| SpotPrice | InstanceMarketOptions.SpotOptions.MaxPrice |
| UserData | UserData |

¹ Các property `ClassicLinkVPCId` và `ClassicLinkVPCSecurityGroups` không dùng được trong launch template vì EC2-Classic không còn tồn tại.
