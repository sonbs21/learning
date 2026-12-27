# Create a scheduled action

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a scheduled action**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/scheduled-scaling-create-scheduled-action.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số và tên trường trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-05-00-ec2-auto-scaling-scheduled-scaling.md](08-05-00-ec2-auto-scaling-scheduled-scaling.md)

---

## Mục lục

1. [Console](#1-console)
2. [AWS CLI](#2-aws-cli)

---

**📘 Theo docs AWS**

Để tạo scheduled action cho Auto Scaling group, dùng một trong các cách sau:

## 1. Console

**📘 Theo docs AWS**

**Để tạo scheduled action**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, trong **Scheduled actions**, chọn **Create scheduled action**.
4. Nhập **Name** cho scheduled action.
5. Ở **Desired capacity**, **Min**, **Max**, chọn desired capacity mới của group và giới hạn minimum, maximum size mới. Desired capacity phải lớn hơn hoặc bằng minimum group size, và nhỏ hơn hoặc bằng maximum group size.
6. Ở **Recurrence**, chọn một trong các tùy chọn có sẵn.
   - Nếu muốn scale theo lịch lặp lại, chọn tần suất Amazon EC2 Auto Scaling chạy scheduled action.
     - Nếu chọn một tùy chọn bắt đầu bằng **Every**, cron expression được tạo sẵn cho bạn.
     - Nếu chọn **Cron**, nhập cron expression chỉ định khi nào thực hiện action.
   - Nếu chỉ muốn scale một lần, chọn **Once**.
7. Ở **Time zone**, chọn một time zone. Mặc định là `Etc/UTC`.

   Mọi time zone được liệt kê đều từ cơ sở dữ liệu IANA Time Zone. Để biết thêm, xem [https://en.wikipedia.org/wiki/List_of_tz_database_time_zones](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones).
8. Định nghĩa ngày giờ cho **Specific start time**.
   - Nếu chọn lịch lặp lại, start time định nghĩa khi nào scheduled action đầu tiên trong chuỗi lặp chạy.
   - Nếu chọn **Once** cho recurrence, start time định nghĩa ngày giờ scheduled action chạy.
9. (Tùy chọn) Với lịch lặp lại, bạn có thể chỉ định end time bằng cách chọn **Set End Time** rồi chọn ngày giờ cho **End by**.
10. Chọn **Create**. Console hiển thị các scheduled action của Auto Scaling group.

**💡 Giải thích thêm**

| **Recurrence** | Cron expression | **Specific start time** nghĩa là |
|---|---|---|
| **Every …** | Console tạo sẵn | Lần chạy đầu tiên của chuỗi |
| **Cron** | Bạn tự nhập | Lần chạy đầu tiên của chuỗi |
| **Once** | Không có | Thời điểm duy nhất action chạy |

**Time zone** mặc định `Etc/UTC`; **End by** chỉ áp dụng cho lịch lặp lại.

---

## 2. AWS CLI

**📘 Theo docs AWS**

Để tạo scheduled action, bạn có thể dùng một trong các lệnh mẫu sau. Thay mỗi giá trị mẫu bằng thông tin của bạn.

**Ví dụ: Scale chỉ một lần**

Dùng lệnh [put-scheduled-update-group-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scheduled-update-group-action.html) sau với các tùy chọn `--start-time "YYYY-MM-DDThh:mm:ssZ"` và `--desired-capacity`.

```bash
aws autoscaling put-scheduled-update-group-action --scheduled-action-name my-one-time-action \
  --auto-scaling-group-name my-asg --start-time "2021-03-31T08:00:00Z" --desired-capacity 3
```

**Ví dụ: Lên lịch scale theo lịch lặp lại**

Dùng lệnh [put-scheduled-update-group-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scheduled-update-group-action.html) sau với các tùy chọn `--recurrence "cron expression"` và `--desired-capacity`.

```bash
aws autoscaling put-scheduled-update-group-action --scheduled-action-name my-recurring-action \
  --auto-scaling-group-name my-asg --recurrence "0 9 * * *" --desired-capacity 3
```

Mặc định, Amazon EC2 Auto Scaling chạy lịch lặp lại đã chỉ định theo time zone UTC. Để chỉ định time zone khác, thêm tùy chọn `--time-zone` và tên IANA time zone, như ví dụ sau.

```bash
--time-zone "America/New_York"
```

Để biết thêm, xem [https://en.wikipedia.org/wiki/List_of_tz_database_time_zones](https://en.wikipedia.org/wiki/List_of_tz_database_time_zones).

**💡 Giải thích thêm**

| Loại | Tùy chọn chính của `put-scheduled-update-group-action` |
|---|---|
| Một lần | `--start-time "2021-03-31T08:00:00Z"` (UTC) + `--desired-capacity` |
| Lặp lại | `--recurrence "0 9 * * *"` (9:00 mỗi ngày) + `--desired-capacity`, thêm `--time-zone` nếu không dùng UTC |
