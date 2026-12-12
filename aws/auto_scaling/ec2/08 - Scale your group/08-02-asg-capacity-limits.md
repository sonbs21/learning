# Set scaling limits for your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Set scaling limits for your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-capacity-limits.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Desired / minimum / maximum capacity và tên cột trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

1. [Desired, minimum và maximum capacity](#1-desired-minimum-và-maximum-capacity)
2. [Quản lý thiết lập trên console](#2-quản-lý-thiết-lập-trên-console)

---

## 1. Desired, minimum và maximum capacity

**📘 Theo docs AWS**

Scaling limit thể hiện kích thước group tối thiểu và tối đa bạn muốn cho Auto Scaling group. Bạn đặt limit riêng cho kích thước tối thiểu và tối đa.

Desired capacity của group có thể được đổi thành một số nằm trong khoảng giới hạn minimum và maximum size. Desired capacity phải lớn hơn hoặc bằng minimum group size, và nhỏ hơn hoặc bằng maximum group size.

- **Desired capacity**: Thể hiện capacity ban đầu của Auto Scaling group tại thời điểm tạo. Auto Scaling group cố duy trì desired capacity. Nó bắt đầu bằng việc launch số instance chỉ định cho desired capacity, và duy trì số instance này miễn là không có scaling policy hay scheduled action nào gắn với Auto Scaling group.
- **Minimum capacity**: Thể hiện kích thước group tối thiểu. Khi scaling policy được đặt, chúng không thể giảm desired capacity của group xuống dưới minimum capacity.
- **Maximum capacity**: Thể hiện kích thước group tối đa. Khi scaling policy được đặt, chúng không thể tăng desired capacity của group lên trên maximum capacity.

Giới hạn minimum và maximum size cũng áp dụng trong các tình huống sau:

- Khi bạn scale Auto Scaling group thủ công bằng cách cập nhật desired capacity.
- Khi scheduled action chạy và cập nhật desired capacity. Nếu một scheduled action chạy mà không chỉ định giới hạn minimum và maximum size mới cho group, thì giới hạn minimum và maximum size hiện tại của group được áp dụng.

Auto Scaling group luôn cố duy trì desired capacity. Trong trường hợp một instance bị terminate ngoài dự kiến (ví dụ do Spot Instance interruption, trượt health check, hoặc do con người), group tự động launch instance mới để duy trì desired capacity.

**💡 Giải thích thêm**

```
minimum ≤ desired ≤ maximum
```

| Giá trị | Ý nghĩa |
|---|---|
| Desired | Số instance group cố giữ (cũng là capacity ban đầu khi tạo) |
| Minimum | Scaling policy không giảm desired xuống dưới mức này |
| Maximum | Scaling policy không tăng desired lên trên mức này |

Giới hạn min/max áp dụng cho cả scaling policy, manual scaling, lẫn scheduled action (scheduled action không chỉ định min/max mới → dùng min/max hiện tại).

---

## 2. Quản lý thiết lập trên console

**📘 Theo docs AWS**

**Để quản lý các thiết lập này trên console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Ở navigation pane, dưới **Auto Scaling**, chọn **Auto Scaling Groups**.
3. Trên trang **Auto Scaling groups**, chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
4. Ở pane dưới, trong tab **Details**, xem hoặc đổi thiết lập hiện tại cho desired, minimum và maximum capacity của group. Để biết thêm, xem [Change the desired capacity of an existing Auto Scaling group](08-04-ec2-auto-scaling-scaling-manually.md#1-đổi-desired-capacity-của-auto-scaling-group-hiện-có).

Phía trên pane **Details**, bạn có thể thấy thông tin như số instance hiện tại trong Auto Scaling group, desired, minimum và maximum capacity, và một cột trạng thái. Nếu Auto Scaling group dùng instance weight, bạn cũng thấy số capacity unit đóng góp vào desired capacity.

Để thêm hoặc bỏ cột khỏi danh sách, chọn biểu tượng settings ở đầu trang. Sau đó, ở **Auto Scaling groups attributes**, bật hoặc tắt từng cột, và chọn **Confirm**.

**Để xác minh kích thước Auto Scaling group sau khi thay đổi**

Cột **Instances** cho biết số instance đang chạy. Trong khi một instance đang được launch hoặc terminate, cột **Status** hiển thị trạng thái *Updating capacity*, như trong hình sau.

![Đang cập nhật capacity của một Auto Scaling group.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/asg-console-updating-capacity.png)

Chờ vài phút, rồi làm mới để xem trạng thái mới nhất. Sau khi scaling activity hoàn tất, cột **Instances** hiển thị giá trị đã cập nhật.

Bạn có thể xem số instance và trạng thái của các instance đang chạy ở tab **Instance management**, dưới **Instances**.

**💡 Giải thích thêm**

| Muốn | Ở đâu |
|---|---|
| Xem/sửa desired, min, max | Tab **Details** của group |
| Thêm/bỏ cột trong danh sách group | Biểu tượng settings → **Auto Scaling groups attributes** |
| Biết group đang thay đổi capacity | Cột **Status** = *Updating capacity* |
| Số instance đang chạy | Cột **Instances**; chi tiết ở tab **Instance management** |
