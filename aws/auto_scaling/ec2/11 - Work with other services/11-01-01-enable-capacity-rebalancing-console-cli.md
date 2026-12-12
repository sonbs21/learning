# Enable Capacity Rebalancing to proactively replace at-risk Spot Instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Enable Capacity Rebalancing to proactively replace at-risk Spot Instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/enable-capacity-rebalancing-console-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Capacity Rebalancing*, tên thiết lập trên console, lệnh CLI, file cấu hình JSON/YAML giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-01-00-ec2-auto-scaling-capacity-rebalancing.md](11-01-00-ec2-auto-scaling-capacity-rebalancing.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bật Capacity Rebalancing (console)](#1-bật-capacity-rebalancing-console)
2. [Bật Capacity Rebalancing (AWS CLI)](#2-bật-capacity-rebalancing-aws-cli)
   - [2.1 JSON](#21-json)
   - [2.2 YAML](#22-yaml)
   - [2.3 Group hiện có, kiểm tra và tắt](#23-group-hiện-có-kiểm-tra-và-tắt)
3. [Tài liệu liên quan](#3-tài-liệu-liên-quan)
4. [Giới hạn](#4-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng AWS Management Console hoặc AWS CLI để bật Capacity Rebalancing cho Auto Scaling group. Khi Capacity Rebalancing được bật, Amazon EC2 Auto Scaling cố gắng chủ động thay thế các Spot Instance trong group đã nhận EC2 instance rebalance recommendation.

---

## 1. Bật Capacity Rebalancing (console)

**📘 Theo docs AWS**

Bạn có thể bật hoặc tắt Capacity Rebalancing khi tạo hoặc cập nhật Auto Scaling group.

**Bật Capacity Rebalancing cho Auto Scaling group mới**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Chọn **Create Auto Scaling group**.
3. Ở **Step 1: Choose launch template or configuration**, nhập tên cho Auto Scaling group, chọn một launch template, rồi chọn **Next** để sang bước tiếp theo.
4. Ở **Step 2: Choose instance launch options**, tại **Instance type requirements**, chọn các thiết lập để tạo mixed instances group. Bao gồm các instance type mà group có thể launch, các tùy chọn mua instance (instance purchase options), và allocation strategy cho Spot và On-Demand Instance. Theo mặc định, các thiết lập này chưa được cấu hình. Để cấu hình, bạn phải chọn **Override launch template**. Để biết thêm thông tin về cách tạo mixed instances group, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).
5. Dưới **Network**, chọn các tùy chọn theo ý muốn. Xác minh rằng các subnet bạn muốn dùng nằm ở các Availability Zone khác nhau.
6. Dưới phần **Allocation strategies**, chọn một Spot allocation strategy. Bật hoặc tắt Capacity Rebalancing bằng cách chọn hoặc bỏ chọn ô dưới **Capacity Rebalancing**. Bạn chỉ thấy tùy chọn này khi yêu cầu một phần trăm của Auto Scaling group được launch dưới dạng Spot Instance trong phần **Instance purchase options**.
7. Tạo Auto Scaling group.
8. (Tùy chọn) Thêm lifecycle hook khi cần. Để biết thêm thông tin, xem [Add lifecycle hooks to your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-07-05-adding-lifecycle-hooks.md).

**Bật hoặc tắt Capacity Rebalancing cho Auto Scaling group hiện có**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** trong navigation pane.
2. Đánh dấu ô chọn bên cạnh Auto Scaling group của bạn. Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **Allocation strategies**, **Edit**.
4. Dưới phần **Allocation strategies**, bật hoặc tắt Capacity Rebalancing bằng cách chọn hoặc bỏ chọn ô dưới **Capacity Rebalancing**.
5. Chọn **Update**.

**💡 Giải thích thêm**

Ô **Capacity Rebalancing** chỉ hiện khi group có yêu cầu một phần trăm Spot Instance (mục **Instance purchase options**) — tức là cần mixed instances group qua **Override launch template**.

---

## 2. Bật Capacity Rebalancing (AWS CLI)

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách dùng AWS CLI để bật và tắt Capacity Rebalancing.

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) hoặc [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) với tham số sau:
- `--capacity-rebalance` / `--no-capacity-rebalance` – Giá trị Boolean cho biết Capacity Rebalancing có được bật hay không.

Trước khi gọi lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html), bạn cần tên của một launch template được cấu hình để dùng với Auto Scaling group. Để biết thêm thông tin, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

> **Lưu ý**
> Các quy trình sau cho thấy cách dùng file cấu hình định dạng JSON hoặc YAML. Nếu dùng AWS CLI version 1, bạn phải chỉ định file cấu hình định dạng JSON. Nếu dùng AWS CLI version 2, bạn có thể chỉ định file cấu hình định dạng YAML hoặc JSON.

### 2.1 JSON

**📘 Theo docs AWS**

**Tạo và cấu hình Auto Scaling group mới**
- Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group mới và bật Capacity Rebalancing. Lệnh này tham chiếu một file JSON làm tham số duy nhất cho Auto Scaling group.

  ```
  aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
  ```

  Nếu bạn chưa có file cấu hình CLI chỉ định một [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md), hãy tạo một file.

  Thêm dòng sau vào JSON object cấp cao nhất trong file cấu hình.

  ```json
  {
      "CapacityRebalance": true
  }
  ```

  Sau đây là ví dụ file `config.json`.

  ```json
  {
      "AutoScalingGroupName": "my-asg",
      "DesiredCapacity": 12,
      "MinSize": 12,
      "MaxSize": 15,
      "CapacityRebalance": true,
      "MixedInstancesPolicy": {
          "InstancesDistribution": {
              "OnDemandBaseCapacity": 0,
              "OnDemandPercentageAboveBaseCapacity": 25,
              "SpotAllocationStrategy": "price-capacity-optimized"
          },
          "LaunchTemplate": {
              "LaunchTemplateSpecification": {
                  "LaunchTemplateName": "my-launch-template",
                  "Version": "$Default"
              },
              "Overrides": [
                  {
                      "InstanceType": "c5.large"
                  },
                  {
                      "InstanceType": "c5a.large"
                  },
                  {
                      "InstanceType": "m5.large"
                  },
                  {
                      "InstanceType": "m5a.large"
                  },
                  {
                      "InstanceType": "c4.large"
                  },
                  {
                      "InstanceType": "m4.large"
                  },
                  {
                      "InstanceType": "c3.large"
                  },
                  {
                      "InstanceType": "m3.large"
                  }
              ]
          }
      },
      "TargetGroupARNs": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/my-alb-target-group/943f017f100becff",
      "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782"
  }
  ```

**💡 Giải thích thêm**

- Ví dụ: desired 12, max 15; On-Demand base 0, 25% On-Demand phía trên base (còn lại 75% Spot); Spot strategy `price-capacity-optimized`; 8 instance type override.
- Trong `config.json` của bản gốc, `TargetGroupARNs` là một chuỗi (string), trong khi ở `config.yaml` bên dưới nó là một danh sách (list). Bản dịch giữ nguyên như bản gốc.

### 2.2 YAML

**📘 Theo docs AWS**

**Tạo và cấu hình Auto Scaling group mới**
- Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) sau để tạo Auto Scaling group mới và bật Capacity Rebalancing. Lệnh này tham chiếu một file YAML làm tham số duy nhất cho Auto Scaling group.

  ```
  aws autoscaling create-auto-scaling-group --cli-input-yaml file://~/config.yaml
  ```

  Thêm dòng sau vào file cấu hình định dạng YAML.

  ```YAML
  CapacityRebalance: true
  ```

  Sau đây là ví dụ file `config.yaml`.

  ```YAML
  ---
  AutoScalingGroupName: my-asg
  DesiredCapacity: 12
  MinSize: 12
  MaxSize: 15
  CapacityRebalance: true
  MixedInstancesPolicy:
    InstancesDistribution:
      OnDemandBaseCapacity: 0
      OnDemandPercentageAboveBaseCapacity: 25
      SpotAllocationStrategy: price-capacity-optimized
    LaunchTemplate:
      LaunchTemplateSpecification:
        LaunchTemplateName: my-launch-template
        Version: $Default
      Overrides:
      - InstanceType: c5.large
      - InstanceType: c5a.large
      - InstanceType: m5.large
      - InstanceType: m5a.large
      - InstanceType: c4.large
      - InstanceType: m4.large
      - InstanceType: c3.large
      - InstanceType: m3.large
  TargetGroupARNs:
  - arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/my-alb-target-group/943f017f100becff
  VPCZoneIdentifier: subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782
  ```

### 2.3 Group hiện có, kiểm tra và tắt

**📘 Theo docs AWS**

**Bật Capacity Rebalancing cho Auto Scaling group hiện có**
- Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) sau để bật Capacity Rebalancing.

  ```
  aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
    --capacity-rebalance
  ```

**Xác minh Capacity Rebalancing đã được bật cho Auto Scaling group**
- Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) sau để xác minh Capacity Rebalancing đã được bật và xem chi tiết.

  ```
  aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
  ```

  Sau đây là ví dụ response.

  ```json
  {
      "AutoScalingGroups": [
          {
              "AutoScalingGroupName": "my-asg",
              "AutoScalingGroupARN": "arn",
              ...
              "CapacityRebalance": true
          }
      ]
  }
  ```

**Tắt Capacity Rebalancing**
Dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html) với tùy chọn `--no-capacity-rebalance` để tắt Capacity Rebalancing.

```
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --no-capacity-rebalance
```

**💡 Giải thích thêm**

| Việc | Lệnh |
|---|---|
| Group mới | `create-auto-scaling-group` với `"CapacityRebalance": true` trong file cấu hình |
| Bật cho group hiện có | `update-auto-scaling-group ... --capacity-rebalance` |
| Kiểm tra | `describe-auto-scaling-groups` → `"CapacityRebalance": true` |
| Tắt | `update-auto-scaling-group ... --no-capacity-rebalance` |

Lệnh kiểm tra trong bản gốc dùng `--auto-scaling-group-name` (số ít); các trang khác dùng `--auto-scaling-group-names` cho `describe-auto-scaling-groups` (vd. [10-01-04](../10%20-%20Monitor/10-01-04-set-up-a-custom-health-check.md#2-kiểm-tra-health-status)). Bản dịch giữ nguyên như bản gốc.

---

## 3. Tài liệu liên quan

**📘 Theo docs AWS**

Để biết thêm thông tin về Capacity Rebalancing, xem [Proactively manage Spot Instance lifecycle using the new Capacity Rebalancing feature for Amazon EC2 Auto Scaling](https://aws.amazon.com/blogs/compute/proactively-manage-spot-instance-lifecycle-using-the-new-capacity-rebalancing-feature-for-ec2-auto-scaling/) trên AWS Compute Blog.

Để biết thêm thông tin về EC2 instance rebalance recommendation, xem [EC2 instance rebalance recommendations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/rebalance-recommendations.html) trong *Amazon EC2 User Guide*.

Để tìm hiểu thêm về lifecycle hook, xem các tài liệu sau.
- [Tutorial: Configure a lifecycle hook that invokes a Lambda function](../07%20-%20Auto%20Scaling%20groups/07-07-08-tutorial-lifecycle-hook-lambda.md) (dùng EventBridge)
- [Tutorial: Use data script and instance metadata to retrieve lifecycle state](../07%20-%20Auto%20Scaling%20groups/07-07-07-tutorial-lifecycle-hook-instance-metadata.md)

---

## 4. Giới hạn

**📘 Theo docs AWS**

- Amazon EC2 Auto Scaling chỉ có thể thay thế instance nhận rebalance notification nếu instance đó không được bảo vệ khỏi scale in. Tuy nhiên, scale-in protection không ngăn việc terminate do Spot interruption. Để biết thêm thông tin, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).
- Hỗ trợ Capacity Rebalancing có sẵn ở tất cả các AWS Region thương mại nơi Amazon EC2 Auto Scaling khả dụng, ngoại trừ Region Middle East (UAE).

**💡 Giải thích thêm**

| Instance có scale-in protection | Kết quả |
|---|---|
| Nhận rebalance notification | Auto Scaling **không** thay |
| Bị Spot interrupt | Vẫn bị terminate (protection không ngăn được) |
