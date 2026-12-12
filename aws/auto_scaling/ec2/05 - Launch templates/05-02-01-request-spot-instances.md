# Request Spot Instances for fault-tolerant and flexible applications

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Request Spot Instances for fault-tolerant and flexible applications**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/launch-template-spot-instances.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên khái niệm (Spot Instance, On-Demand, maximum price…) giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-02-00-advanced-settings-for-launch-template.md](05-02-00-advanced-settings-for-launch-template.md)

---

## Phần mở đầu

**📘 Theo docs AWS**

Trong launch template, bạn có thể tùy chọn yêu cầu Spot Instance không có ngày kết thúc hay thời hạn. Amazon EC2 Spot Instance là capacity dư thừa được bán với mức chiết khấu sâu so với giá EC2 On-Demand. Spot Instance là lựa chọn tiết kiệm chi phí nếu bạn linh hoạt được về thời điểm ứng dụng chạy và nếu ứng dụng có thể bị gián đoạn. Để biết thêm về việc tạo launch template yêu cầu Spot Instance, xem [Create a launch template using advanced settings](05-02-00-advanced-settings-for-launch-template.md).

> **Quan trọng**
> Spot Instance thường được dùng để **bổ sung** cho On-Demand Instance. Với kịch bản này, bạn có thể chỉ định cùng các thiết lập dùng để launch Spot Instance như một phần thiết lập của Auto Scaling group. Khi chỉ định các thiết lập này trong Auto Scaling group, bạn có thể yêu cầu chỉ launch Spot Instance sau khi đã launch một số lượng On-Demand Instance nhất định, rồi tiếp tục launch một tổ hợp On-Demand Instance và Spot Instance khi group scale. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

Chủ đề này mô tả cách **chỉ** launch Spot Instance trong Auto Scaling group bằng cách chỉ định thiết lập trong launch template, thay vì trong chính Auto Scaling group. Thông tin trong chủ đề này cũng áp dụng cho Auto Scaling group yêu cầu Spot Instance bằng [launch configuration](../06%20-%20Launch%20configurations/06-01-create-launch-config.md). Điểm khác là launch configuration **bắt buộc** có maximum price, còn với launch template thì maximum price là **tùy chọn**.

Khi tạo launch template để chỉ launch Spot Instance, hãy nhớ các lưu ý sau:

- **Giá Spot.** Bạn chỉ trả giá Spot hiện tại cho các Spot Instance bạn launch. Giá này thay đổi chậm theo thời gian dựa trên xu hướng cung cầu dài hạn. Để biết thêm, xem [Spot Instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-spot-instances.html) và [Pricing and savings](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-spot-instances.html#spot-pricing) trong *Amazon EC2 User Guide*.
- **Đặt maximum price.** Bạn có thể tùy chọn đưa vào launch template một mức giá tối đa mỗi giờ cho Spot Instance. Nếu maximum price của bạn cao hơn giá Spot hiện tại, dịch vụ Amazon EC2 Spot sẽ đáp ứng request ngay lập tức nếu còn capacity. Nếu giá Spot Instance tăng vượt maximum price của bạn đối với một instance đang chạy trong Auto Scaling group, instance đó sẽ bị terminate.

  > **Cảnh báo**
  > Ứng dụng của bạn có thể không chạy nếu bạn không nhận được Spot Instance nào, chẳng hạn khi maximum price quá thấp. Để tận dụng các Spot Instance có sẵn lâu nhất có thể, hãy đặt maximum price gần với giá On-Demand.

- **Cân bằng giữa các Availability Zone.** Nếu bạn chỉ định nhiều Availability Zone, Amazon EC2 Auto Scaling phân bố các Spot request qua các zone đã chỉ định. Nếu maximum price quá thấp ở một Availability Zone đến mức không request nào được đáp ứng, Amazon EC2 Auto Scaling kiểm tra xem request có được đáp ứng ở các zone khác không. Nếu có, Amazon EC2 Auto Scaling hủy các request thất bại và phân bố lại chúng qua các Availability Zone đã có request được đáp ứng. Nếu giá ở Availability Zone chưa có request nào được đáp ứng giảm đủ để các request sau thành công, Amazon EC2 Auto Scaling sẽ rebalance qua tất cả Availability Zone.
- **Spot Instance bị terminate.** Spot Instance có thể bị terminate bất kỳ lúc nào. Dịch vụ Amazon EC2 Spot có thể terminate Spot Instance trong Auto Scaling group khi tính sẵn có hoặc giá của Spot Instance thay đổi. Khi scale hoặc chạy health check, Amazon EC2 Auto Scaling cũng có thể terminate Spot Instance giống như cách nó terminate On-Demand Instance. Khi instance bị terminate, mọi storage đều bị xóa.
- **Duy trì desired capacity.** Khi một Spot Instance bị terminate, Amazon EC2 Auto Scaling cố launch một Spot Instance khác để duy trì desired capacity của group. Nếu giá Spot hiện tại thấp hơn maximum price của bạn, nó sẽ launch một Spot Instance. Nếu request Spot Instance không thành công, nó tiếp tục thử.
- **Thay đổi maximum price.** Để thay đổi maximum price, tạo launch template mới hoặc cập nhật launch template hiện có với maximum price mới, rồi liên kết nó với Auto Scaling group. Các Spot Instance hiện có tiếp tục chạy miễn là maximum price chỉ định trong launch template dùng cho các instance đó còn cao hơn giá Spot hiện tại. Nếu bạn không đặt maximum price, maximum price mặc định là giá On-Demand.

**💡 Giải thích thêm**

| | Chỉ Spot qua launch template (trang này) | Spot trong mixed instances group |
|---|---|---|
| Đặt thiết lập Spot ở đâu | Launch template | Auto Scaling group |
| Trộn On-Demand + Spot | Không (chỉ Spot) | Có (ví dụ: một số On-Demand trước, rồi trộn) |
| AWS mô tả là | Cách chỉ launch Spot | Cách thường dùng (Spot bổ sung On-Demand) |

Về maximum price:

| Tình huống | Kết quả |
|---|---|
| Không đặt (launch template) | Mặc định = giá On-Demand |
| Launch configuration | **Bắt buộc** phải đặt |
| Giá Spot vượt maximum price khi instance đang chạy | Instance bị terminate |
| Đặt quá thấp | Có thể không nhận được Spot Instance nào |
