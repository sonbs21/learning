# Launch replacement instances before terminating old ones

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Launch replacement instances before terminating old ones**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-launch-before-terminate-account-setting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên account setting (`launchBeforeTerminate`), tham số và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-06-02-00-set-instance-maintenance-policy-on-group.md](07-06-02-00-set-instance-maintenance-policy-on-group.md)

---

## Mục lục

0. [Launch before terminate là gì](#0-launch-before-terminate-là-gì)
1. [Cân nhắc](#1-cân-nhắc)
2. [Khi launch instance thay thế thất bại](#2-khi-launch-instance-thay-thế-thất-bại)
3. [Khuyến nghị cho Capacity Reservation](#3-khuyến-nghị-cho-capacity-reservation)
4. [Bật và xem trạng thái](#4-bật-và-xem-trạng-thái)

---

## 0. Launch before terminate là gì

**📘 Theo docs AWS**

*Launch before terminate* là một tính năng của Amazon EC2 Auto Scaling, thay đổi cách Auto Scaling group thay thế instance. Với launch before terminate, Amazon EC2 Auto Scaling launch instance thay thế và chờ chúng qua health check rồi mới terminate các instance bị thay, nhờ vậy ưu tiên availability trong lúc thay thế.

Bạn có thể bật launch before terminate cho từng Auto Scaling group bằng cách đặt instance maintenance policy trên group, hoặc cho từng lần instance refresh bằng cách đặt preference minimum và maximum healthy percentage. Một cách để biến launch before terminate thành mặc định cho **mọi** Auto Scaling group của bạn là bật account setting `launchBeforeTerminate`. Để biết thêm về instance maintenance policy, xem [Set an instance maintenance policy](07-06-02-01-set-instance-maintenance-policy.md).

Hãy bật launch before terminate khi bạn muốn Auto Scaling group giữ đủ capacity trong lúc thay instance, để group không xuống dưới desired capacity trong khi đang thay thế. Điều này hữu ích khi instance refresh, và trong các sự kiện vòng đời khác như thay thế do health check, thay thế do maximum instance lifetime, và rebalancing giữa các Availability Zone.

Khi account setting được bật, Amazon EC2 Auto Scaling mặc định dùng minimum healthy percentage **100** và maximum healthy percentage **110**. Mặc định này áp dụng cho các group không có instance maintenance policy hoặc không đặt preference cho instance refresh. Nếu bạn cấu hình instance maintenance policy trên một group, policy đó được ưu tiên.

Tương tự, nếu bạn bắt đầu một [instance refresh](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md) với preference minimum và maximum healthy percentage, các preference đó được ưu tiên. Một instance refresh được bắt đầu mà không có các preference đó sẽ dùng mặc định **100** và **110** nếu không có instance maintenance policy.

**💡 Giải thích thêm**

Ba chỗ bật launch before terminate, theo phạm vi:

| Bật ở đâu | Phạm vi |
|---|---|
| Preference min/max của instance refresh | Một lần instance refresh |
| Instance maintenance policy | Một Auto Scaling group |
| Account setting `launchBeforeTerminate` | Mặc định cho mọi group trong account (100% / 110%) |

Thứ tự ưu tiên khi instance refresh, theo trang:

```
preference của instance refresh  >  instance maintenance policy của group  >  account setting (100/110)
```

---

## 1. Cân nhắc

**📘 Theo docs AWS**

Trước khi bật launch before terminate, hãy xem xét những điểm sau:

- **Capacity headroom** – Setting này chạy thêm **một** instance trong thời gian ngắn ở mỗi lần thay thế.
- **Chi phí** – Vì setting chạy thêm một instance trong suốt mỗi lần thay thế, bạn trả tiền cho instance thêm đó trong thời gian ngắn.

---

## 2. Khi launch instance thay thế thất bại

**📘 Theo docs AWS**

Launch before terminate phải launch được instance thay thế rồi mới terminate instance bị thay. Nếu Amazon EC2 Auto Scaling không lấy được capacity cho instance thay thế, nó **giữ instance gốc** tiếp tục in service và retry, nên group không mất capacity. Instance thay thế có thể launch thất bại khi không đủ On-Demand capacity cho các instance type và Availability Zone của group, hoặc khi một Capacity Reservation đã đầy. Để giảm khả năng instance thay thế không launch được, hãy làm một hoặc nhiều việc sau:

- Reserve nhiều capacity hơn desired capacity của group, để có chỗ cho instance thêm trong lúc thay thế.
- Đảm bảo group có thể dùng On-Demand capacity, để instance thay thế launch được kể cả khi Capacity Reservation đã đầy.
- Cho group nhiều instance type và nhiều Availability Zone hơn để chọn, để Amazon EC2 Auto Scaling có nhiều lựa chọn hơn khi tìm capacity.

**💡 Giải thích thêm**

- Không lấy được capacity → instance cũ **vẫn chạy**, Auto Scaling retry, nên group không bị hụt capacity.
- Hai nguyên nhân trang nêu: thiếu On-Demand capacity, hoặc Capacity Reservation đầy. Ba cách giảm rủi ro ở trên đều nhằm có **chỗ cho instance chạy thêm** trong lúc thay.

---

## 3. Khuyến nghị cho Capacity Reservation

**📘 Theo docs AWS**

Khi bạn bật launch before terminate, một targeted On-Demand Capacity Reservation mà bạn tham chiếu bằng một Capacity Reservation ID cụ thể có thể để lại một instance thay thế chạy dưới dạng On-Demand capacity thông thường. Để giữ instance thay thế nằm trong reservation, hãy tham chiếu Capacity Reservation qua một Capacity Reservation resource group bằng tham số `CapacityReservationResourceGroupArns`, hoặc dùng open On-Demand Capacity Reservation. Để biết thêm, xem [Use Capacity Reservations in your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-02-00-use-ec2-capacity-reservations.md).

### 3.1 Ví dụ: launch before terminate với Capacity Reservation

**📘 Theo docs AWS**

Giả sử Auto Scaling group của bạn chạy 10 instance, bạn có một On-Demand Capacity Reservation cho 10 instance, và group dùng cả 10 slot đã reserve (reservation được dùng hết). Group được cấu hình dùng Capacity Reservation trước.

Khi Amazon EC2 Auto Scaling thay một instance, launch before terminate launch instance thay thế trước khi terminate instance cũ. Trong chốc lát, group cần capacity cho 11 instance, nhưng reservation chỉ giữ 10 và instance cũ vẫn đang chiếm slot đã reserve của nó. Do đó instance thay thế được launch dưới dạng On-Demand capacity thông thường. Sau khi instance cũ terminate, slot đã reserve của nó được giải phóng.

Điều gì xảy ra với instance On-Demand đang chạy đó phụ thuộc vào cách reservation được cấu hình:

- Nếu bạn dùng open Capacity Reservation, hoặc tham chiếu reservation qua một Capacity Reservation resource group, slot được giải phóng sẽ **tự động nhận lại** instance On-Demand. Reservation được phủ đầy trở lại.
- Nếu bạn dùng targeted Capacity Reservation tham chiếu bằng một Capacity Reservation ID cụ thể, slot được giải phóng **không** nhận lại instance. Một instance tiếp tục chạy dưới dạng On-Demand capacity trong khi một slot đã reserve vẫn bỏ trống.

Để giữ instance thay thế nằm trong reservation, hãy dùng open Capacity Reservation, hoặc tham chiếu targeted Capacity Reservation qua một Capacity Reservation resource group.

Nếu reservation có nhiều capacity hơn mức group dùng (ví dụ reservation cho 11 instance với group 10 instance), instance thay thế được launch thẳng vào một slot đã reserve còn trống. Khi đó không có instance On-Demand nào và không có slot nào bị bỏ trống.

**💡 Giải thích thêm**

Diễn biến của ví dụ (reservation 10 slot, group 10 instance, đã dùng hết):

1. Launch instance thay thế → cần slot thứ 11 → không còn slot → chạy **On-Demand thường**.
2. Terminate instance cũ → **1 slot reserve trống**.
3. Kết quả phụ thuộc cách tham chiếu reservation:

| Cách tham chiếu reservation | Slot trống có nhận lại instance On-Demand? | Kết quả |
|---|---|---|
| Open Capacity Reservation | Có | Phủ đầy lại |
| Qua Capacity Reservation resource group (`CapacityReservationResourceGroupArns`) | Có | Phủ đầy lại |
| Targeted, bằng Capacity Reservation ID cụ thể | **Không** | 1 instance chạy On-Demand + 1 slot reserve bỏ trống |

Nếu reservation dư sẵn 1 slot (11 cho group 10), vấn đề trên không xảy ra.

---

## 4. Bật và xem trạng thái

**📘 Theo docs AWS**

**Để bật launch before terminate**

Dùng lệnh [put-account-setting](https://docs.aws.amazon.com/cli/latest/reference/autoscaling/put-account-setting.html) để đặt `launchBeforeTerminate` thành `enabled`.

```bash
aws autoscaling put-account-setting \
    --name launchBeforeTerminate \
    --value enabled
```

**Để xem trạng thái launch before terminate hiện tại**

Dùng lệnh [describe-account-settings](https://docs.aws.amazon.com/cli/latest/reference/autoscaling/describe-account-settings.html).

```bash
aws autoscaling describe-account-settings \
    --name launchBeforeTerminate
```

Để biết thêm, xem [Amazon EC2 Auto Scaling account settings](../04%20-%20Account%20settings/04-00-account-settings.md).
