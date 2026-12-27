# Set an instance maintenance policy

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set an instance maintenance policy**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/set-instance-maintenance-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số (`--instance-maintenance-policy`, `MinHealthyPercentage`…) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-06-02-00-set-instance-maintenance-policy-on-group.md](07-06-02-00-set-instance-maintenance-policy-on-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đặt policy trên group mới](#1-đặt-policy-trên-group-mới)
2. [Đặt policy trên group đang có](#2-đặt-policy-trên-group-đang-có)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Lưu ý**
> Để áp dụng hành vi thay thế tương đương (minimum healthy percentage 100 và maximum 110) cho toàn bộ account mà không cần đặt policy trên từng group, hãy bật account setting `launchBeforeTerminate`. Để biết thêm, xem [Launch replacement instances before terminating old ones](07-06-02-03-ec2-auto-scaling-launch-before-terminate-account-setting.md).

Để đặt instance maintenance policy trên Auto Scaling group, dùng một trong các phương pháp sau.

---

## 1. Đặt policy trên group mới

### 1.1 Console

**📘 Theo docs AWS**

**Để đặt instance maintenance policy trên group mới (console)**

1. Làm theo hướng dẫn trong [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md) và hoàn thành từng bước trong quy trình, tới bước 11.
2. Ở trang **Configure group size and scaling policies**, với **Desired capacity**, nhập số instance ban đầu cần launch.
3. Ở phần **Scaling**, dưới **Scaling limits**, nếu giá trị mới của **Desired capacity** lớn hơn **Min desired capacity** và **Max desired capacity**, thì **Max desired capacity** tự động được tăng lên bằng giá trị desired capacity mới. Bạn có thể thay đổi các giới hạn này khi cần.
4. Với **Automatic scaling**, chọn có muốn tạo target tracking scaling policy hay không. Bạn cũng có thể tạo policy này sau khi tạo Auto Scaling group.

   Nếu chọn **Target tracking scaling policy**, làm theo hướng dẫn trong [Create a target tracking scaling policy](../08%20-%20Scale%20your%20group/08-06-01-01-policy_creating.md) để tạo policy.
5. Ở phần **Instance maintenance policy**, chọn một trong các tùy chọn có sẵn:
   - **Launch before terminating**: Một instance mới phải được provision trước, rồi instance đang có mới được terminate. Đây là lựa chọn tốt cho ứng dụng ưu tiên availability hơn tiết kiệm chi phí.
   - **Terminate and launch**: Instance mới được provision cùng lúc với việc terminate instance đang có. Đây là lựa chọn tốt cho ứng dụng ưu tiên tiết kiệm chi phí hơn availability. Nó cũng là lựa chọn tốt cho ứng dụng không nên launch nhiều capacity hơn mức hiện có.
   - **Custom policy**: Tùy chọn này cho phép bạn thiết lập policy với khoảng minimum và maximum tùy chỉnh cho lượng capacity bạn muốn có khi thay instance. Điều này giúp bạn đạt sự cân bằng phù hợp giữa chi phí và availability.
6. Ở **Set healthy percentage**, nhập giá trị cho một hoặc cả hai trường sau. Trường nào được bật tùy theo tùy chọn bạn chọn ở bước trước.
   - **Min**: Đặt minimum healthy percentage cần có để tiếp tục thay instance.
   - **Max**: Đặt maximum healthy percentage có thể đạt tới khi thay instance.
7. Mở rộng phần **View capacity during replacements based on your desired capacity** để xác nhận các giá trị **Min** và **Max** áp dụng cho group như thế nào. Giá trị chính xác được dùng phụ thuộc vào desired capacity, giá trị này sẽ thay đổi nếu group scale.
8. Tiếp tục các bước trong [Create an Auto Scaling group using a launch template](07-01-01-create-asg-launch-template.md).

### 1.2 AWS CLI

**📘 Theo docs AWS**

**Để đặt instance maintenance policy trên group mới (AWS CLI)**

Thêm tùy chọn `--instance-maintenance-policy` vào lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html). Ví dụ sau đặt instance maintenance policy trên một Auto Scaling group mới tên `my-asg`.

```bash
aws autoscaling create-auto-scaling-group \
  --launch-template LaunchTemplateName=my-launch-template,Version='1' \
  --auto-scaling-group-name my-asg \
  --min-size 1 \
  --max-size 10 \
  --desired-capacity 5 \
  --default-instance-warmup 20 \
  --instance-maintenance-policy '{
      "MinHealthyPercentage": 90,
      "MaxHealthyPercentage": 120
    }' \
  --vpc-zone-identifier "subnet-5e6example,subnet-613example,subnet-c93example"
```

---

## 2. Đặt policy trên group đang có

### 2.1 Console

**📘 Theo docs AWS**

**Để đặt instance maintenance policy trên group đang có (console)**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Trên navigation bar ở đầu màn hình, chọn AWS Region nơi bạn đã tạo Auto Scaling group.
3. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Ở tab **Details**, chọn **Instance maintenance policy**, **Edit**.
5. Để đặt instance maintenance policy trên group, chọn một trong các tùy chọn có sẵn:
   - **Launch before terminating**: Một instance mới phải được provision trước, rồi instance đang có mới được terminate. Đây là lựa chọn tốt cho ứng dụng ưu tiên availability hơn tiết kiệm chi phí.
   - **Terminate and launch**: Instance mới được provision cùng lúc với việc terminate instance đang có. Đây là lựa chọn tốt cho ứng dụng ưu tiên tiết kiệm chi phí hơn availability. Nó cũng là lựa chọn tốt cho ứng dụng không nên launch nhiều capacity hơn mức hiện có.
   - **Custom policy**: Tùy chọn này cho phép bạn thiết lập policy với khoảng minimum và maximum tùy chỉnh cho lượng capacity bạn muốn có khi thay instance. Điều này giúp bạn đạt sự cân bằng phù hợp giữa chi phí và availability.
6. Ở **Set healthy percentage**, nhập giá trị cho một hoặc cả hai trường sau. Trường nào được bật tùy theo tùy chọn bạn chọn ở bước trước.
   - **Min**: Đặt minimum healthy percentage cần có để tiếp tục thay instance.
   - **Max**: Đặt maximum healthy percentage có thể đạt tới khi thay instance.
7. Mở rộng phần **View capacity during replacements based on your desired capacity** để xác nhận các giá trị **Min** và **Max** áp dụng cho group như thế nào. Giá trị chính xác được dùng phụ thuộc vào desired capacity, giá trị này sẽ thay đổi nếu group scale.
8. Chọn **Update**.

### 2.2 AWS CLI

**📘 Theo docs AWS**

**Để đặt instance maintenance policy trên group đang có (AWS CLI)**

Thêm tùy chọn `--instance-maintenance-policy` vào lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html). Ví dụ sau đặt instance maintenance policy trên Auto Scaling group được chỉ định.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg \
  --instance-maintenance-policy '{
      "MinHealthyPercentage": 90,
      "MaxHealthyPercentage": 120
    }'
```

**💡 Giải thích thêm**

| Group | Console | CLI |
|---|---|---|
| Mới | Trang **Configure group size and scaling policies** → phần **Instance maintenance policy** | `create-auto-scaling-group --instance-maintenance-policy '{…}'` |
| Đang có | **Details** → **Instance maintenance policy** → **Edit** → **Update** | `update-auto-scaling-group --instance-maintenance-policy '{…}'` |

- Trên console, chọn tùy chọn nào thì ô **Min**/**Max** tương ứng mới được bật để nhập.
- Phần **View capacity during replacements…** cho xem trước số instance thực tế. Con số này đổi theo desired capacity.
- Trên CLI, policy là một JSON gồm hai trường `MinHealthyPercentage` và `MaxHealthyPercentage`.
- Lưu ý đầu trang: nếu muốn hành vi 100/110 cho **mọi** group trong account, bật account setting `launchBeforeTerminate` thay vì đặt từng group.
