# Delete a scheduled action

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Delete a scheduled action**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scheduled-scaling-delete-scheduled-action.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI và tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-05-00-ec2-auto-scaling-scheduled-scaling.md](08-05-00-ec2-auto-scaling-scheduled-scaling.md)

---

## 1. Xóa scheduled action

**📘 Theo docs AWS**

Để xóa scheduled action, dùng một trong các cách sau:

**Console — Để xóa scheduled action**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn Auto Scaling group.
3. Trên tab **Automatic scaling**, trong **Scheduled actions**, chọn một scheduled action.
4. Chọn **Actions**, **Delete**.
5. Khi được hỏi xác nhận, chọn **Yes, Delete**.

**AWS CLI**

Dùng lệnh [delete-scheduled-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-scheduled-action.html) sau.

```bash
aws autoscaling delete-scheduled-action --auto-scaling-group-name my-asg \
  --scheduled-action-name my-recurring-action
```

**💡 Giải thích thêm**

Muốn tạm dừng chứ không xóa: suspend process `ScheduledActions`, như đã nêu ở phần [Lưu ý](08-05-00-ec2-auto-scaling-scheduled-scaling.md#4-lưu-ý) của trang Scheduled scaling.
