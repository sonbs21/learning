# Add checkpoints to an instance refresh

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Add checkpoints to an instance refresh**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-adding-checkpoints-instance-refresh.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Checkpoint*, *checkpoint percentage*, *checkpoint delay*, *minimum healthy percentage*, *instance warmup*, *partial refresh* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách hoạt động](#1-cách-hoạt-động)
2. [Lưu ý](#2-lưu-ý)
3. [Trang con](#3-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi dùng instance refresh, bạn có thể chọn thay instance theo giai đoạn, để có thể kiểm tra instance trong quá trình thực hiện. Để thay theo giai đoạn, bạn thêm checkpoint, là các thời điểm instance refresh tạm dừng. Dùng checkpoint cho bạn kiểm soát tốt hơn cách cập nhật Auto Scaling group. Nó giúp bạn xác nhận ứng dụng sẽ hoạt động theo cách tin cậy, dự đoán được.

---

## 1. Cách hoạt động

**📘 Theo docs AWS**

Khi bắt đầu instance refresh, bạn chỉ định checkpoint dưới dạng phần trăm trên tổng số instance trong Auto Scaling group. Các checkpoint này cho biết phần trăm tối thiểu instance trong Auto Scaling group phải là instance mới trước khi checkpoint được xem là đã đạt. Ví dụ, nếu checkpoint là `[20, 50, 100]`, checkpoint đầu đạt khi 20 phần trăm instance là mới, checkpoint thứ hai khi 50 phần trăm là mới, và checkpoint cuối khi mọi instance đều mới.

Amazon EC2 Auto Scaling điều tốc độ thay instance để tôn trọng các checkpoint percentage đã chỉ định trong khi vẫn duy trì minimum healthy percentage của group. Để đạt một checkpoint percentage, Amazon EC2 Auto Scaling đôi khi sẽ thay ít hơn, nhưng không bao giờ nhiều hơn mức minimum healthy percentage cho phép.

Hãy xem Auto Scaling group sau có 10 instance. Checkpoint percentage là `[20,50,100]`, minimum healthy percentage là 80 phần trăm, và maximum healthy percentage là 100 phần trăm. Để duy trì minimum healthy percentage, mỗi lần chỉ thay được hai instance. Sơ đồ sau tóm tắt quá trình thay instance trước khi đạt một checkpoint.

![Sơ đồ cho thấy checkpoint ảnh hưởng tới luồng của instance refresh thế nào.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/checkpoints-instance-refresh.png)

Trong ví dụ trên, có một instance warmup period cho mỗi instance mới khởi động. Bạn cũng có thể có một lifecycle hook đưa instance vào wait state rồi thực hiện hành động tùy chỉnh khi nó đang launch hoặc terminate.

Amazon EC2 Auto Scaling phát event cho mỗi checkpoint **trừ** checkpoint hoàn tất 100 phần trăm. Bạn có thể thêm một EventBridge rule để gửi event tới một target như Amazon SNS. Bằng cách này, bạn được thông báo khi có thể chạy các bước kiểm tra cần thiết. Để biết thêm, xem [Create EventBridge rules for instance refresh events](../11%20-%20Work%20with%20other%20services/11-08-04-01-monitor-events-eventbridge-sns.md).

**💡 Giải thích thêm**

Ví dụ của trang: 10 instance, checkpoint `[20,50,100]`, min healthy 80%, max 100% → mỗi lần thay tối đa 2 instance (giữ ≥ 8 healthy).

| Checkpoint | Instance mới cần có | Event |
|---|---|---|
| 20 | 2 / 10 | Có |
| 50 | 5 / 10 | Có |
| 100 | 10 / 10 | **Không** |

---

## 2. Lưu ý

**📘 Theo docs AWS**

Nhớ các lưu ý sau khi dùng checkpoint:

- Vì checkpoint dựa trên phần trăm, số instance cần thay thay đổi theo kích thước group. Khi có scale-out activity và kích thước group tăng, một thao tác đang diễn ra có thể đạt lại một checkpoint. Nếu điều đó xảy ra, Amazon EC2 Auto Scaling gửi thêm một thông báo và lặp lại thời gian chờ giữa các checkpoint trước khi tiếp tục.
- Có thể bỏ qua một checkpoint trong một số trường hợp. Ví dụ, giả sử Auto Scaling group có hai instance và checkpoint percentage là `[10,40,100]`. Sau khi instance đầu tiên được thay, Amazon EC2 Auto Scaling tính được 50 phần trăm group đã được thay. Vì 50 phần trăm cao hơn hai checkpoint đầu, nó bỏ qua checkpoint đầu (`10`) và gửi thông báo cho checkpoint thứ hai (`40`).
- Hủy thao tác dừng mọi lần thay thế tiếp theo. Nếu bạn hủy thao tác hoặc nó thất bại trước khi đạt checkpoint cuối, các instance đã được thay **không** được rollback về cấu hình trước.
- Với partial refresh, khi bạn chạy lại thao tác, Amazon EC2 Auto Scaling không khởi động lại từ điểm của checkpoint cuối, cũng không dừng khi chỉ các instance cũ được thay. Tuy nhiên, nó nhắm thay các instance cũ trước, rồi mới nhắm tới instance mới.
- Phần trăm hoàn tất thực tế có thể cao hơn phần trăm của checkpoint khi phần trăm của checkpoint quá thấp so với số instance trong group. Ví dụ, giả sử phần trăm của checkpoint là 20 phần trăm và group có bốn instance. Nếu Amazon EC2 Auto Scaling thay một trong bốn instance, phần trăm thực tế đã thay (25 phần trăm) sẽ cao hơn phần trăm của checkpoint (20 phần trăm).
- Sau khi đạt một checkpoint, phần trăm hoàn tất tổng hiển thị không cập nhật cho tới khi các instance warm up xong. Ví dụ, checkpoint percentage của bạn là `[20,50]` với checkpoint delay 15 phút và minimum healthy percentage 80 phần trăm. Auto Scaling group có 10 instance và thực hiện các lần thay sau:
  - 0:00: Hai instance cũ được thay bằng instance mới.
  - 0:10: Hai instance mới warm up xong.
  - 0:25: Hai instance cũ được thay bằng instance mới. (Để duy trì minimum healthy percentage, chỉ hai instance được thay.)
  - 0:35: Hai instance mới warm up xong.
  - 0:35: Một instance cũ được thay bằng instance mới.
  - 0:45: Một instance mới warm up xong.

  Lúc 0:35, thao tác ngừng launch instance mới. Phần trăm hoàn tất chưa phản ánh chính xác số lần thay đã hoàn tất (50 phần trăm), vì instance mới chưa warm up xong. Sau khi instance mới hoàn tất warmup period lúc 0:45, phần trăm hoàn tất hiển thị 50 phần trăm.
- Nếu bật nhiều checkpoint, checkpoint của instance refresh phải đặt tới 100% để đảm bảo thay hoàn toàn mọi instance. Nếu bạn đặt checkpoint cuối ở phần trăm nhỏ hơn 100% (ví dụ 50%), instance refresh sẽ ngừng thay instance sau khi đạt phần trăm checkpoint đó và không tự động tiếp tục tới 100%.

**💡 Giải thích thêm**

Dòng thời gian trong ví dụ của trang (10 instance, `[20,50]`, delay 15 phút, min healthy 80%):

| Thời điểm | Việc | Đã thay (warm xong) |
|---|---|---|
| 0:00 | Thay 2 | 0 |
| 0:10 | 2 warm xong → đạt 20% → chờ 15 phút | 2 |
| 0:25 | Thay 2 | 2 |
| 0:35 | 2 warm xong; thay thêm 1 | 4 |
| 0:45 | 1 warm xong → hiển thị 50% | 5 |

| Tình huống | Kết quả |
|---|---|
| Group scale out giữa chừng | Có thể đạt lại checkpoint, thông báo + chờ lại |
| Group nhỏ (2 instance, `[10,40,100]`) | Bỏ qua checkpoint 10, báo checkpoint 40 |
| Hủy / thất bại trước checkpoint cuối | Không rollback instance đã thay |
| Checkpoint cuối < 100 | Dừng ở đó (partial refresh) |

---

## 3. Trang con

- [09-01-09-01 — Enable checkpoints](09-01-09-01-enable-checkpoints-console-cli.md)
