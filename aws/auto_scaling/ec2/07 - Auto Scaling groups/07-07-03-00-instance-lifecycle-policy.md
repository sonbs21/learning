# Control instance retention with instance lifecycle policies

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Control instance retention with instance lifecycle policies**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/instance-lifecycle-policy.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *instance lifecycle policy*, *retained state*, tên trigger (`TerminateHookAbandon`) và kết quả (`CONTINUE`, `ABANDON`) giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng instance lifecycle policy](#1-khi-nào-dùng-instance-lifecycle-policy)
2. [Instance lifecycle policy hoạt động cùng termination lifecycle hook ra sao](#2-instance-lifecycle-policy-hoạt-động-cùng-termination-lifecycle-hook-ra-sao)
3. [Các trang con](#3-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Instance lifecycle policy bảo vệ instance khỏi việc bị Amazon EC2 Auto Scaling terminate khi một termination lifecycle action bị abandon. Khác với việc chỉ dùng lifecycle hook, instance lifecycle policy được thiết kế để đảm bảo instance chuyển sang **trạng thái giữ lại (retained state)** khi quy trình tắt êm (graceful shutdown) không hoàn tất thành công.

**💡 Giải thích thêm**

Không có policy này, termination hook bị abandon thì instance vẫn bị terminate. Có policy, abandon thì instance được **giữ lại** thay vì bị terminate.

---

## 1. Khi nào dùng instance lifecycle policy

**📘 Theo docs AWS**

Dùng instance lifecycle policy khi việc tắt êm ứng dụng không phải tùy chọn mà là **bắt buộc**, và các lần tắt thất bại cần con người can thiệp. Các use case phổ biến gồm:

- Ứng dụng stateful phải hoàn tất việc lưu dữ liệu trước khi terminate.
- Ứng dụng cần khoảng thời gian draining dài, có thể vượt timeout tối đa 48 giờ của lifecycle hook.
- Workload xử lý dữ liệu nhạy cảm, nơi việc dọn dẹp thất bại hoặc không trọn vẹn có thể gây mất hoặc hỏng dữ liệu.
- Dịch vụ mission-critical, nơi việc tắt đột ngột ảnh hưởng tới availability.

Để biết thêm về cách xử lý êm việc terminate instance, xem [Design your applications to gracefully handle instance termination](../08%20-%20Scale%20your%20group/08-08-04-gracefully-handle-instance-termination.md).

---

## 2. Instance lifecycle policy hoạt động cùng termination lifecycle hook ra sao

**📘 Theo docs AWS**

Instance lifecycle policy hoạt động **kết hợp** với termination lifecycle hook, không thay thế nó. Quy trình đi qua các giai đoạn sau:

1. **Termination lifecycle action được thực thi.** Khi Amazon EC2 Auto Scaling chọn một instance để terminate, các termination lifecycle hook được gọi và instance vào trạng thái `Terminating:Wait` để bắt đầu thực thi termination lifecycle action.
2. **Bắt đầu cố gắng tắt êm.** Ứng dụng của bạn, chạy trên instance hoặc qua một control plane, nhận thông báo termination lifecycle action và bắt đầu quy trình tắt êm như drain kết nối, hoàn tất công việc đang làm dở, hoặc chuyển dữ liệu.
3. **Termination lifecycle action hoàn tất.** Một termination lifecycle action có thể hoàn tất với kết quả `CONTINUE` hoặc `ABANDON`.
4. **Instance lifecycle policy đánh giá tình huống.** Nếu **không** cấu hình instance lifecycle policy, instance đi tới terminate ngay, kể cả khi termination lifecycle action hoàn tất với kết quả `ABANDON`. Nếu cấu hình instance lifecycle policy để giữ lại instance khi `TerminateHookAbandon`, instance chuyển sang retained state nếu termination lifecycle action hoàn tất với kết quả `ABANDON`.
5. **Instance được giữ lại chờ thao tác thủ công.** Instance ở retained state vẫn tiếp tục bị tính phí Amazon EC2 tiêu chuẩn. Các instance này **không** được tính vào desired capacity của Auto Scaling group, nên Auto Scaling launch instance thay thế để duy trì kích thước mong muốn. Các tính năng của Auto Scaling như instance refresh và max instance lifetime cũng bỏ qua instance được giữ lại. Điều này cho phép bạn hoàn tất thủ công quy trình dọn dẹp, khôi phục dữ liệu, hoặc điều tra vì sao việc tắt tự động thất bại, trước khi terminate instance thủ công.
6. **Terminate thủ công.** Sau khi hoàn tất các hành động cần thiết trên instance được giữ lại, bạn gọi API `TerminateInstanceInAutoScalingGroup`. Lời gọi này bắt đầu một lần terminate mới, gọi lại các termination lifecycle hook, nên instance chỉ terminate sau khi bạn hoàn tất lifecycle action mới với kết quả `CONTINUE`. Để biết thêm, xem [Terminate retained instances](07-07-03-02-manage-retained-instances.md#3-terminate-instance-được-giữ-lại).

**💡 Giải thích thêm**

| Kết quả termination hook | Không có instance lifecycle policy | Có policy `TerminateHookAbandon` = retain |
|---|---|---|
| `CONTINUE` | Terminate | Terminate |
| `ABANDON` | Terminate **ngay** | Chuyển sang **retained state** |

Instance ở retained state:

- **Vẫn tính phí** EC2.
- **Không** tính vào desired capacity → group launch instance thay thế.
- Bị instance refresh và max instance lifetime **bỏ qua**.
- Chỉ bị terminate khi bạn gọi `TerminateInstanceInAutoScalingGroup`. Lần này hook chạy lại, và phải hoàn tất bằng `CONTINUE`.

---

## 3. Các trang con

- [Configure instance retention](07-07-03-01-configure-instance-retention.md)
- [Manage retained instances](07-07-03-02-manage-retained-instances.md)
