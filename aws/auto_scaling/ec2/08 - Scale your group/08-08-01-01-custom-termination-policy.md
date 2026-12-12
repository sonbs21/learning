# Change the termination policy for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Change the termination policy for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/custom-termination-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên policy, tên thiết lập trên console và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-08-01-00-ec2-auto-scaling-termination-policies.md](08-08-01-00-ec2-auto-scaling-termination-policies.md)

---

## Mục lục

1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

**📘 Theo docs AWS**

Để đổi termination policy của Auto Scaling group, dùng một trong các cách sau.

## 1. Console

**📘 Theo docs AWS**

Bạn không thể đổi termination policy khi tạo Auto Scaling group lần đầu trên Amazon EC2 Auto Scaling console. Default termination policy được dùng tự động. Sau khi Auto Scaling group được tạo, bạn có thể thay default policy bằng một termination policy khác, hoặc nhiều termination policy liệt kê theo thứ tự chúng nên được áp dụng.

**Để đổi termination policy của Auto Scaling group**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Details**, chọn **Advanced configurations**, **Edit**.
4. Ở **Termination policies**, chọn một hoặc nhiều termination policy. Nếu chọn nhiều policy, đặt chúng theo thứ tự bạn muốn chúng được đánh giá.

   Bạn có thể tùy chọn chọn **Custom termination policy** rồi chọn một Lambda function đáp ứng nhu cầu. Nếu bạn đã tạo version và alias cho Lambda function, bạn có thể chọn một version hoặc alias từ dropdown **Version/Alias**. Để dùng version chưa publish của Lambda function, giữ **Version/Alias** ở giá trị mặc định. Để biết thêm, xem [Create a custom termination policy with Lambda](08-08-02-lambda-custom-termination-policy.md).

   > **Lưu ý**
   > Khi dùng nhiều policy, thứ tự của chúng phải được đặt đúng:
   > - Nếu bạn dùng policy **Default**, nó phải là policy **cuối cùng** trong danh sách.
   > - Nếu bạn dùng **Custom termination policy**, nó phải là policy **đầu tiên** trong danh sách.
5. Chọn **Update**.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Default termination policy được dùng tự động trừ khi chỉ định một policy khác.

**Để đổi termination policy của Auto Scaling group**

Dùng một trong các lệnh sau:

- [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html)
- [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html)

Bạn có thể dùng termination policy riêng lẻ, hoặc kết hợp chúng thành một danh sách policy. Ví dụ, dùng lệnh sau để cập nhật Auto Scaling group dùng policy `OldestLaunchConfiguration` trước rồi dùng policy `ClosestToNextInstanceHour`.

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-asg --termination-policies "OldestLaunchConfiguration" "ClosestToNextInstanceHour"
```

Nếu bạn dùng termination policy `Default`, hãy đặt nó cuối cùng trong danh sách termination policy. Ví dụ, `--termination-policies "OldestLaunchConfiguration" "Default"`.

Để dùng custom termination policy, trước tiên bạn phải tạo termination policy bằng AWS Lambda. Để chỉ định Lambda function dùng làm termination policy, đặt nó đầu tiên trong danh sách termination policy. Ví dụ, `--termination-policies "arn:aws:lambda:us-west-2:123456789012:function:HelloFunction:prod" "OldestLaunchConfiguration"`. Để biết thêm, xem [Create a custom termination policy with Lambda](08-08-02-lambda-custom-termination-policy.md).

**💡 Giải thích thêm**

| | Console | CLI |
|---|---|---|
| Đặt lúc tạo group | Không (tự dùng `Default`) | Có (`create-auto-scaling-group --termination-policies`) |
| Đổi sau | **Details** → **Advanced configurations** → **Edit** | `update-auto-scaling-group --termination-policies` |

Quy tắc thứ tự trong danh sách:

```
[Lambda ARN (custom, nếu có)]  →  [các policy định sẵn khác]  →  [Default (nếu có)]
        luôn đầu tiên                                              luôn cuối cùng
```
