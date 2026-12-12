# Scheduled scaling for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Scheduled scaling for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-scheduled-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *scheduled action*, *cron expression*, *time zone*, tên process (`ScheduledActions`) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-00-scale-your-group.md](08-00-scale-your-group.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Scheduled scaling hoạt động thế nào](#1-scheduled-scaling-hoạt-động-thế-nào)
2. [Lịch lặp lại](#2-lịch-lặp-lại)
3. [Time zone](#3-time-zone)
4. [Lưu ý](#4-lưu-ý)
5. [Giới hạn](#5-giới-hạn)
6. [Các trang con](#6-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với scheduled scaling, bạn có thể thiết lập automatic scaling cho ứng dụng dựa trên các thay đổi tải có thể dự đoán được. Bạn tạo các scheduled action tăng hoặc giảm desired capacity của group vào những thời điểm cụ thể.

Ví dụ, bạn có một mẫu traffic đều đặn hàng tuần, trong đó tải tăng vào giữa tuần và giảm dần về cuối tuần. Bạn có thể cấu hình một lịch scaling trong Amazon EC2 Auto Scaling khớp với mẫu này:

- Sáng thứ Tư, một scheduled action tăng capacity bằng cách tăng desired capacity đã đặt trước đó của Auto Scaling group.
- Tối thứ Sáu, một scheduled action khác giảm capacity bằng cách giảm desired capacity đã đặt trước đó của Auto Scaling group.

Các scheduled scaling action này cho phép bạn tối ưu chi phí và hiệu năng. Ứng dụng có đủ capacity để xử lý đỉnh traffic giữa tuần, nhưng không over-provision capacity không cần thiết vào những lúc khác.

Bạn có thể dùng scheduled scaling và scaling policy cùng nhau để có lợi ích của cả hai cách scaling. Sau khi một scheduled scaling action chạy, scaling policy có thể tiếp tục ra quyết định có scale capacity thêm hay không. Việc này giúp bạn đảm bảo có đủ capacity để xử lý tải của ứng dụng. Trong khi ứng dụng scale để khớp nhu cầu, capacity hiện tại phải nằm trong minimum và maximum capacity mà scheduled action đã đặt.

**💡 Giải thích thêm**

Ví dụ của trang:

```
Sáng thứ Tư  → scheduled action: tăng desired capacity (đỉnh giữa tuần)
Tối thứ Sáu  → scheduled action: giảm desired capacity
Giữa hai lúc → scaling policy vẫn có thể scale thêm, nhưng trong [min, max] do scheduled action đặt
```

---

## 1. Scheduled scaling hoạt động thế nào

**📘 Theo docs AWS**

Để dùng scheduled scaling, hãy tạo các *scheduled action*, báo Amazon EC2 Auto Scaling thực hiện scaling activity vào những thời điểm cụ thể. Khi tạo scheduled action, bạn chỉ định Auto Scaling group, thời điểm scaling activity xảy ra, desired capacity mới, và tùy chọn minimum capacity mới cùng maximum capacity mới. Bạn có thể tạo scheduled action chỉ scale một lần hoặc scale theo lịch lặp lại.

Tại thời điểm chỉ định, Amazon EC2 Auto Scaling scale dựa trên các giá trị capacity mới, bằng cách so sánh capacity hiện tại với desired capacity được chỉ định.

- Nếu capacity hiện tại nhỏ hơn desired capacity được chỉ định, Amazon EC2 Auto Scaling scale out, tức thêm instance, tới desired capacity được chỉ định.
- Nếu capacity hiện tại lớn hơn desired capacity được chỉ định, Amazon EC2 Auto Scaling scale in, tức gỡ instance, tới desired capacity được chỉ định.

Một scheduled action đặt desired, minimum và maximum capacity của group vào ngày giờ chỉ định. Bạn có thể tạo scheduled action cho chỉ một trong các capacity này mỗi lần, ví dụ desired capacity. Tuy nhiên, có một số trường hợp bạn phải đưa vào minimum và maximum capacity để đảm bảo desired capacity chỉ định trong action không nằm ngoài các giới hạn này.

**💡 Giải thích thêm**

| Scheduled action gồm | Bắt buộc? |
|---|---|
| Auto Scaling group | Có |
| Thời điểm (một lần hoặc lặp lại) | Có |
| Desired capacity mới | Có (theo mô tả của trang) |
| Min / max mới | Tùy chọn; cần khi desired mới nằm ngoài min/max hiện tại |

Đến giờ: hiện tại < desired → scale out; hiện tại > desired → scale in.

---

## 2. Lịch lặp lại

**📘 Theo docs AWS**

Để tạo lịch lặp lại bằng AWS CLI hoặc SDK, chỉ định một cron expression và một time zone để mô tả khi nào scheduled action lặp lại. Bạn có thể tùy chọn chỉ định ngày giờ cho start time, end time, hoặc cả hai.

Để tạo lịch lặp lại bằng AWS Management Console, chỉ định mẫu lặp lại (recurrence pattern), time zone, start time và end time tùy chọn của scheduled action. Mọi tùy chọn recurrence pattern đều dựa trên cron expression. Ngoài ra, bạn có thể tự viết cron expression tùy chỉnh.

Định dạng cron expression được hỗ trợ gồm năm trường cách nhau bởi khoảng trắng: [Minute] [Hour] [Day_of_Month] [Month_of_Year] [Day_of_Week]. Ví dụ, cron expression `30 6 * * 2` cấu hình một scheduled action lặp lại vào mỗi thứ Ba lúc 6:30 sáng. Dấu sao được dùng làm wildcard để khớp mọi giá trị của một trường. Để xem thêm ví dụ cron expression, xem [https://crontab.guru/examples.html](https://crontab.guru/examples.html). Để biết cách tự viết cron expression theo định dạng này, xem [Crontab](http://crontab.org).

Hãy chọn start time và end time cẩn thận. Lưu ý những điều sau:

- Nếu bạn chỉ định start time, Amazon EC2 Auto Scaling thực hiện action vào thời điểm này, rồi thực hiện action theo lịch lặp lại đã chỉ định.
- Nếu bạn chỉ định end time, action ngừng lặp lại sau thời điểm này. Scheduled action không còn tồn tại trong account khi đã tới end time.
- Nếu một lần lặp trùng đúng end time, Amazon EC2 Auto Scaling sẽ không thực hiện scheduled action vào end time.
- Start time và end time phải được đặt theo UTC khi bạn dùng AWS CLI hoặc SDK.

**💡 Giải thích thêm**

Năm trường của cron expression, với ví dụ của trang `30 6 * * 2`:

| Trường | Minute | Hour | Day_of_Month | Month_of_Year | Day_of_Week |
|---|---|---|---|---|---|
| Giá trị | `30` | `6` | `*` | `*` | `2` |
| Nghĩa | phút 30 | 6 giờ | mọi ngày | mọi tháng | thứ Ba |

| Start/end time | Hành vi |
|---|---|
| Có start time | Chạy tại start time, rồi theo lịch lặp |
| Có end time | Ngừng lặp sau end time; action bị xóa khỏi account |
| Lần lặp trùng đúng end time | **Không** chạy |
| Qua CLI/SDK | Start/end time phải là UTC |

---

## 3. Time zone

**📘 Theo docs AWS**

Mặc định, các lịch lặp lại bạn đặt theo Coordinated Universal Time (UTC). Bạn có thể đổi time zone cho khớp với time zone địa phương hoặc time zone của một phần khác trong mạng của bạn. Khi bạn chỉ định một time zone có áp dụng Daylight Saving Time (DST), action tự động điều chỉnh theo DST.

Giá trị hợp lệ là tên chuẩn của time zone từ cơ sở dữ liệu Time Zone của Internet Assigned Numbers Authority (IANA). Ví dụ, giờ miền Đông Hoa Kỳ có tên chuẩn là `America/New_York`. Để biết thêm, xem [https://www.iana.org/time-zones](https://www.iana.org/time-zones).

Time zone theo địa điểm như `America/New_York` tự động điều chỉnh theo DST. Tuy nhiên, time zone dựa trên UTC như `Etc/UTC` là thời gian tuyệt đối và sẽ không điều chỉnh theo DST.

Ví dụ, bạn có một lịch lặp lại với time zone `America/New_York`. Scaling action đầu tiên xảy ra ở time zone `America/New_York` trước khi DST bắt đầu. Scaling action kế tiếp xảy ra ở time zone `America/New_York` sau khi DST bắt đầu. Action đầu bắt đầu lúc 8:00 sáng UTC-5 theo giờ địa phương, còn lần thứ hai bắt đầu lúc 8:00 sáng UTC-4 theo giờ địa phương.

Nếu bạn tạo scheduled action bằng AWS Management Console và chỉ định time zone có áp dụng DST, cả lịch lặp lại lẫn start time và end time đều tự động điều chỉnh theo DST.

**💡 Giải thích thêm**

| Time zone | Điều chỉnh DST? |
|---|---|
| Mặc định (UTC) / `Etc/UTC` | Không (thời gian tuyệt đối) |
| Theo địa điểm, ví dụ `America/New_York` | Có |

Ví dụ của trang: lịch 8:00 sáng `America/New_York` vẫn chạy lúc **8:00 giờ địa phương** cả trước (UTC-5) lẫn sau (UTC-4) khi DST bắt đầu.

---

## 4. Lưu ý

**📘 Theo docs AWS**

Khi tạo scheduled action, hãy nhớ những điều sau:

- Thứ tự thực thi scheduled action được đảm bảo trong cùng một group, nhưng không được đảm bảo giữa các group.
- Một scheduled action thường chạy trong vòng vài giây. Tuy nhiên, action có thể bị trễ tới hai phút so với start time đã lên lịch. Vì các scheduled action trong một Auto Scaling group được thực thi theo thứ tự chúng được chỉ định, các action có start time gần nhau có thể mất lâu hơn để thực thi.
- Bạn có thể tạm tắt scheduled scaling cho một Auto Scaling group bằng cách suspend process `ScheduledActions`. Việc này giúp bạn ngăn scheduled action hoạt động mà không phải xóa chúng. Sau đó bạn có thể resume scheduled scaling khi muốn dùng lại. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](08-09-00-as-suspend-resume-processes.md).
- Sau khi tạo scheduled action, bạn có thể cập nhật mọi thiết lập của nó trừ tên.
- Khi nhiều scheduled action trong cùng một Auto Scaling group có cron expression giống hệt nhau, thứ tự thực thi trở nên tùy ý và không xác định. Để đảm bảo hành vi dự đoán được, bạn có thể dùng start time riêng biệt cho từng scheduled action.

**💡 Giải thích thêm**

| Điểm | Ý chính |
|---|---|
| Thứ tự | Đảm bảo trong một group; không đảm bảo giữa các group |
| Độ trễ | Thường vài giây, có thể tới 2 phút |
| Tạm tắt | Suspend process `ScheduledActions` (không cần xóa) |
| Sửa | Sửa được mọi thứ trừ tên |
| Cron trùng nhau | Thứ tự không xác định → nên dùng start time khác nhau |

---

## 5. Giới hạn

**📘 Theo docs AWS**

- Tên scheduled action phải là duy nhất trong mỗi Auto Scaling group.
- Một scheduled action phải có giá trị thời gian duy nhất. Nếu bạn cố lên lịch một activity vào thời điểm đã có scaling activity khác được lên lịch, lời gọi bị từ chối và trả về lỗi cho biết đã tồn tại scheduled action với start time này.
- Bạn có thể tạo tối đa 125 scheduled action cho mỗi Auto Scaling group.

---

## 6. Các trang con

- [08-05-01 — Create a scheduled action](08-05-01-scheduled-scaling-create-scheduled-action.md)
- [08-05-02 — View scheduled action details](08-05-02-scheduled-scaling-view-scheduled-actions.md)
- [08-05-03 — Delete a scheduled action](08-05-03-scheduled-scaling-delete-scheduled-action.md)
