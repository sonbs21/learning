# Clear the previously set instance warmup for a scaling policy

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Clear the previously set instance warmup for a scaling policy**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/clearing-the-previously-set-instance-warmup.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tham số, API và tên nút trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-03-00-ec2-auto-scaling-default-instance-warmup.md](08-03-00-ec2-auto-scaling-default-instance-warmup.md)

---

## 1. Xóa thời gian warmup đã đặt trước cho scaling policy

**📘 Theo docs AWS**

Sau khi bật default instance warmup, hãy cập nhật mọi scaling policy vẫn còn thời gian warmup riêng để xóa giá trị đã đặt trước đó. Nếu không, nó sẽ ghi đè default instance warmup.

Bạn có thể cập nhật scaling policy bằng console, AWS CLI hoặc AWS SDK. Phần này trình bày các bước cho console. Nếu dùng AWS CLI hoặc AWS SDK, hãy đảm bảo giữ nguyên cấu hình policy hiện có, nhưng bỏ thuộc tính `EstimatedInstanceWarmup`. Khi bạn cập nhật một scaling policy hiện có, policy sẽ bị thay bằng đúng những gì bạn chỉ định khi gọi [PutScalingPolicy](https://docs.aws.amazon.com/autoscaling/ec2/APIReference/API_PutScalingPolicy.html) bằng code. Các giá trị ban đầu **không** được giữ lại.

**Để xóa instance warmup đã đặt trước cho scaling policy (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, trong **Dynamic scaling policies**, chọn policy bạn quan tâm, rồi chọn **Actions**, **Edit**.
4. Ở **Instance warmup**, xóa giá trị instance warmup để dùng giá trị default instance warmup thay thế.
5. Chọn **Update**.

**💡 Giải thích thêm**

- `EstimatedInstanceWarmup` của policy **ghi đè** default instance warmup → cần xóa sau khi bật default instance warmup.
- Qua CLI/SDK: `PutScalingPolicy` **thay toàn bộ** policy, nên phải gửi lại đủ cấu hình cũ, chỉ bỏ `EstimatedInstanceWarmup`.

Bốn trang con của default instance warmup ghép thành một quy trình:

```
08-03-01 bật default instance warmup
08-03-02 xác minh DefaultInstanceWarmup
08-03-03 tìm policy còn EstimatedInstanceWarmup
08-03-04 xóa EstimatedInstanceWarmup khỏi các policy đó
```
