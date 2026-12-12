# Start an instance refresh using the AWS Management Console or AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Start an instance refresh using the AWS Management Console or AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/start-instance-refresh.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên thiết lập trên console (**Instance replacement method**, **Desired configuration**…), tên tham số JSON và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bắt đầu instance refresh (console)](#1-bắt-đầu-instance-refresh-console)
   - [1.1 Quy trình cơ bản](#11-quy-trình-cơ-bản)
   - [1.2 Mixed instances group](#12-mixed-instances-group)
2. [Bắt đầu instance refresh (AWS CLI)](#2-bắt-đầu-instance-refresh-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

> **Quan trọng**
> Bạn có thể rollback một instance refresh đang diễn ra để hoàn tác mọi thay đổi. Để việc này hoạt động, Auto Scaling group phải đáp ứng các điều kiện tiên quyết để dùng rollback **trước khi** bắt đầu instance refresh. Để biết thêm, xem [Undo changes with a manual or auto rollback](09-01-07-instance-refresh-rollback.md).

Các quy trình sau giúp bạn bắt đầu instance refresh bằng AWS Management Console hoặc AWS CLI.

---

## 1. Bắt đầu instance refresh (console)

**📘 Theo docs AWS**

Nếu đây là lần đầu bạn bắt đầu instance refresh, dùng console sẽ giúp bạn hiểu các tính năng và tùy chọn có sẵn.

### 1.1 Quy trình cơ bản

**📘 Theo docs AWS**

Dùng quy trình sau nếu bạn chưa định nghĩa [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md) cho Auto Scaling group. Nếu đã định nghĩa mixed instances policy, xem [Start an instance refresh in the console (mixed instances group)](#12-mixed-instances-group) để bắt đầu instance refresh.

**Để bắt đầu instance refresh**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Start instance refresh**.
4. Ở **Availability settings**, làm như sau:
   1. Ở **Instance replacement method**:
      - Nếu bạn *chưa* đặt instance maintenance policy cho Auto Scaling group, thiết lập mặc định của **Instance replacement method** là **Terminate and launch**. Đây là hành vi mặc định kiểu cũ (legacy) của instance refresh.
      - Nếu bạn đã đặt instance maintenance policy cho Auto Scaling group, policy đó cung cấp giá trị mặc định cho **Instance replacement method**. Để ghi đè instance maintenance policy, chọn **Override**. Việc ghi đè chỉ áp dụng cho instance refresh hiện tại. Lần sau khi bạn bắt đầu instance refresh, các giá trị này được đặt lại về mặc định của instance maintenance policy.

      Quy trình sau giải thích cách cập nhật instance replacement method.

      1. Chọn một trong các instance replacement method sau:
         - **Launch before terminating**: Một instance mới phải được cấp phát trước rồi mới terminate được một instance hiện có. Đây là lựa chọn tốt cho ứng dụng ưu tiên tính khả dụng hơn tiết kiệm chi phí.
         - **Terminate and launch**: Instance mới được cấp phát cùng lúc instance hiện có bị terminate. Đây là lựa chọn tốt cho ứng dụng ưu tiên tiết kiệm chi phí hơn tính khả dụng. Đây cũng là lựa chọn tốt cho ứng dụng không nên launch nhiều capacity hơn mức hiện có.
         - **Custom behavior**: Tùy chọn này cho phép bạn đặt khoảng minimum và maximum tùy chỉnh cho lượng capacity bạn muốn có khi thay instance. Việc này giúp bạn đạt cân bằng phù hợp giữa chi phí và tính khả dụng.
      2. Ở **Set healthy percentage**, nhập giá trị cho một hoặc cả hai trường sau. Các trường được bật thay đổi tùy lựa chọn của bạn ở **Instance replacement method**.
         - **Min**: Đặt minimum healthy percentage cần có để tiếp tục instance refresh.
         - **Max**: Đặt maximum healthy percentage có thể có trong instance refresh.
      3. Mở rộng phần **View estimated temporary capacity during replacements based on current group size** để xác nhận các giá trị **Min** và **Max** áp dụng cho group của bạn thế nào. Giá trị chính xác được dùng phụ thuộc vào giá trị desired capacity, giá trị này sẽ thay đổi nếu group scale.
      4. Mở rộng phần **Set fallback behavior for invalid replacement sizes**, rồi chọn **Violate max healthy percentage** để ưu tiên tính khả dụng, hoặc **Violate min healthy percentage**.

         Giữ tùy chọn mặc định **Violate min healthy percentage** không được khuyến nghị cho group rất nhỏ. Nếu Auto Scaling group chỉ có một instance, bắt đầu instance refresh có thể gây gián đoạn dịch vụ (outage).

         Bước này cấu hình fallback behavior nếu bạn dùng Auto Scaling group chưa có instance maintenance policy. Tùy chọn này không có và không xuất hiện khi group có instance maintenance policy. Tùy chọn này cũng chỉ có cho replacement method **Terminate and launch**. Các replacement method khác sẽ vi phạm maximum healthy percentage để ưu tiên tính khả dụng.
   2. Ở **Instance warmup**, nhập số giây từ khi trạng thái của instance mới đổi thành `InService` tới khi nó khởi tạo xong. Amazon EC2 Auto Scaling chờ khoảng thời gian này trước khi chuyển sang thay instance tiếp theo.

      Trong khi warm up, instance mới launch cũng không được tính vào các instance metric tổng hợp của Auto Scaling group (như `CPUUtilization`, `NetworkIn`, và `NetworkOut`). Nếu bạn đã thêm scaling policy vào Auto Scaling group, các scaling activity chạy song song. Nếu bạn đặt khoảng warmup period dài cho instance refresh, instance mới launch sẽ mất nhiều thời gian hơn để xuất hiện trong metric. Do đó, một warmup period phù hợp giúp Amazon EC2 Auto Scaling không scale dựa trên dữ liệu metric cũ.

      Nếu bạn đã định nghĩa đúng default instance warmup cho Auto Scaling group, bạn không cần đổi instance warmup. Tuy nhiên, nếu muốn ghi đè giá trị mặc định, bạn có thể đặt giá trị cho tùy chọn này. Để biết thêm về việc đặt default instance warmup, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).
5. Ở **Refresh settings**, làm như sau:
   1. (Tùy chọn) Ở **Checkpoints**, chọn **Enable checkpoints** để thay instance theo cách tăng dần hoặc theo giai đoạn. Việc này cho thêm thời gian kiểm tra giữa các đợt thay thế. Nếu bạn chọn không bật checkpoint, instance được thay trong một thao tác gần như liên tục.

      Nếu bạn bật checkpoint, xem [Enable checkpoints (console)](09-01-09-01-enable-checkpoints-console-cli.md#1-bật-checkpoint-console) để biết các bước bổ sung.
   1. (Tùy chọn) Ở **Bake time**, chỉ định khoảng thời gian chờ ở cuối instance refresh trước khi instance refresh được xem là hoàn tất.
   1. Bật hoặc tắt **Skip matching**:
      - Để bỏ qua việc thay các instance đã khớp launch template, giữ check box **Enable skip matching** được chọn.
      - Nếu bạn tắt skip matching bằng cách bỏ chọn check box này, mọi instance đều có thể được thay.

      Khi bật skip matching, bạn có thể đặt một launch template mới hoặc một version mới của launch template thay vì dùng cái hiện có. Làm việc này trong phần **Desired configuration** của trang **Start instance refresh**.

      > **Lưu ý**
      > Để dùng tính năng skip matching cập nhật một Auto Scaling group hiện đang dùng launch configuration, bạn phải chọn một launch template trong **Desired configuration**. Không hỗ trợ skip matching với launch configuration.
   1. Ở **Standby instances**, chọn **Ignore**, **Terminate**, hoặc **Wait**. Lựa chọn này quyết định điều gì xảy ra nếu phát hiện instance ở trạng thái `Standby`. Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).

      Nếu chọn **Wait**, bạn phải làm thêm các bước để đưa các instance này trở lại phục vụ. Nếu không, instance refresh thay mọi instance `InService` rồi chờ một giờ. Sau đó, nếu vẫn còn instance `Standby`, instance refresh thất bại. Để tránh tình huống này, hãy chọn **Ignore** hoặc **Terminate** các instance này.
   1. Ở **Scale-in protected instances**, chọn **Ignore**, **Replace**, hoặc **Wait**. Lựa chọn này quyết định điều gì xảy ra nếu phát hiện instance được bảo vệ khỏi scale in. Để biết thêm, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).

      Nếu chọn **Wait**, bạn phải làm thêm các bước để gỡ scale-in protection khỏi các instance này. Nếu không, instance refresh thay mọi instance không được bảo vệ rồi chờ một giờ. Sau đó, nếu vẫn còn instance được bảo vệ khỏi scale in, instance refresh thất bại. Để tránh tình huống này, hãy chọn **Ignore** hoặc **Replace** các instance này.
6. (Tùy chọn) Ở **CloudWatch alarm**, chọn **Enable CloudWatch alarms**, rồi chọn một hoặc nhiều alarm. CloudWatch alarm có thể dùng để phát hiện vấn đề và làm thao tác thất bại nếu một alarm chuyển sang trạng thái `ALARM`. Để biết thêm, xem [Start an instance refresh with auto rollback](09-01-07-instance-refresh-rollback.md#3-bắt-đầu-instance-refresh-với-auto-rollback).
7. (Tùy chọn) Mở rộng phần **Desired configuration** để chỉ định các cập nhật bạn muốn thực hiện cho Auto Scaling group.

   Ở bước này, bạn có thể chọn dùng cú pháp JSON hoặc YAML để sửa giá trị tham số thay vì chọn trên giao diện console. Để làm vậy, chọn **Use code editor** thay vì **Use console interface**. Quy trình sau giải thích cách chọn bằng giao diện console.

   1. Ở **Update launch template**:
      - Nếu bạn *chưa* tạo launch template mới hoặc version launch template mới cho Auto Scaling group, đừng chọn check box này.
      - Nếu bạn đã tạo launch template mới hoặc version launch template mới, chọn check box này. Khi bạn chọn tùy chọn này, Amazon EC2 Auto Scaling hiển thị launch template hiện tại và version launch template hiện tại. Nó cũng liệt kê các version khả dụng khác. Chọn launch template rồi chọn version.

        Sau khi chọn version, bạn có thể xem thông tin version. Đây là version launch template sẽ được dùng khi thay instance trong instance refresh. Nếu instance refresh thành công, version launch template này cũng sẽ được dùng mỗi khi instance mới launch, như khi group scale.
   1. Ở **Choose a set of instance types and purchase options to override the instance type in the launch template**:
      - Đừng chọn check box này nếu bạn muốn dùng instance type và purchase option đã chỉ định trong launch template.
      - Chọn check box này nếu bạn muốn ghi đè instance type trong launch template hoặc chạy Spot Instance. Bạn có thể thêm thủ công từng instance type hoặc chọn một instance type chính và tùy chọn gợi ý để lấy thêm các instance type phù hợp cho bạn. Nếu định launch Spot Instance, AWS khuyến nghị thêm vài instance type khác nhau. Bằng cách này, Amazon EC2 Auto Scaling có thể launch instance type khác nếu không đủ instance capacity ở các Availability Zone bạn chọn. Để biết thêm, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

        > **Cảnh báo**
        > Đừng dùng Spot Instance với ứng dụng không xử lý được Spot Instance interruption. Interruption có thể xảy ra nếu dịch vụ Amazon EC2 Spot cần thu hồi capacity.

      Nếu chọn check box này, hãy đảm bảo launch template chưa yêu cầu Spot Instance. Bạn không thể dùng một launch template yêu cầu Spot Instance để tạo Auto Scaling group dùng nhiều instance type và launch cả Spot lẫn On-Demand Instance.

      > **Lưu ý**
      > Để cấu hình các tùy chọn này trên Auto Scaling group hiện đang dùng launch configuration, bạn phải chọn một launch template trong **Update launch template**. Không hỗ trợ ghi đè instance type trong launch configuration.
8. (Tùy chọn) Ở **Rollback settings**, chọn **Enable auto rollback** để tự động rollback instance refresh nếu nó thất bại.

   Thiết lập này chỉ bật được khi Auto Scaling group đáp ứng các điều kiện tiên quyết để dùng rollback.

   Để biết thêm, xem [Undo changes with a manual or auto rollback](09-01-07-instance-refresh-rollback.md).
9. Xem lại mọi lựa chọn để xác nhận mọi thứ được thiết lập đúng.

   Lúc này, nên kiểm tra rằng các khác biệt giữa thay đổi hiện tại và đề xuất sẽ không ảnh hưởng tới ứng dụng theo cách bất ngờ hoặc không mong muốn. Để xác nhận instance type tương thích với launch template, xem [Instance type compatibility](09-01-01-instance-refresh-overview.md#4-tương-thích-instance-type).
10. Khi đã hài lòng với các lựa chọn cho instance refresh, chọn **Start instance refresh**.

### 1.2 Mixed instances group

**📘 Theo docs AWS**

Dùng quy trình sau nếu bạn đã tạo Auto Scaling group với một [mixed instances policy](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md). Nếu chưa định nghĩa mixed instances policy cho group, xem [Start an instance refresh in the console (basic procedure)](#11-quy-trình-cơ-bản) để bắt đầu instance refresh.

**Để bắt đầu instance refresh**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Start instance refresh**.
4. Ở **Availability settings**, làm như sau:
   1. Ở **Instance replacement method**:
      - Nếu bạn *chưa* đặt instance maintenance policy cho Auto Scaling group, thiết lập mặc định của **Instance replacement method** là **Terminate and launch**. Đây là hành vi mặc định kiểu cũ (legacy) của instance refresh.
      - Nếu bạn đã đặt instance maintenance policy cho Auto Scaling group, policy đó cung cấp giá trị mặc định cho **Instance replacement method**. Để ghi đè instance maintenance policy, chọn **Override**. Việc ghi đè chỉ áp dụng cho instance refresh hiện tại. Lần sau khi bạn bắt đầu instance refresh, các giá trị này được đặt lại về mặc định của instance maintenance policy.

      Quy trình sau giải thích cách cập nhật instance replacement method.

      1. Chọn một trong các instance replacement method sau:
         - **Launch before terminating**: Một instance mới phải được cấp phát trước rồi mới terminate được một instance hiện có. Đây là lựa chọn tốt cho ứng dụng ưu tiên tính khả dụng hơn tiết kiệm chi phí.
         - **Terminate and launch**: Instance mới được cấp phát cùng lúc instance hiện có bị terminate. Đây là lựa chọn tốt cho ứng dụng ưu tiên tiết kiệm chi phí hơn tính khả dụng. Đây cũng là lựa chọn tốt cho ứng dụng không nên launch nhiều capacity hơn mức hiện có.
         - **Custom behavior**: Tùy chọn này cho phép bạn đặt khoảng minimum và maximum tùy chỉnh cho lượng capacity bạn muốn có khi thay instance. Việc này giúp bạn đạt cân bằng phù hợp giữa chi phí và tính khả dụng.
      2. Ở **Set healthy percentage**, nhập giá trị cho một hoặc cả hai trường sau. Các trường được bật thay đổi tùy lựa chọn của bạn ở **Instance replacement method**.
         - **Min**: Đặt minimum healthy percentage cần có để tiếp tục instance refresh.
         - **Max**: Đặt maximum healthy percentage có thể có trong instance refresh.
      3. Mở rộng phần **View estimated temporary capacity during replacements based on current group size** để xác nhận các giá trị **Min** và **Max** áp dụng cho group của bạn thế nào. Giá trị chính xác được dùng phụ thuộc vào giá trị desired capacity, giá trị này sẽ thay đổi nếu group scale.
      4. Mở rộng phần **Set fallback behavior for invalid replacement sizes**, rồi chọn **Violate max healthy percentage** để ưu tiên tính khả dụng, hoặc **Violate min healthy percentage**.

         Giữ tùy chọn mặc định **Violate min healthy percentage** không được khuyến nghị cho group rất nhỏ. Nếu Auto Scaling group chỉ có một instance, bắt đầu instance refresh có thể gây gián đoạn dịch vụ (outage).

         Bước này cấu hình fallback behavior nếu bạn dùng Auto Scaling group chưa có instance maintenance policy. Tùy chọn này không có và không xuất hiện khi group có instance maintenance policy. Tùy chọn này cũng chỉ có cho replacement method **Terminate and launch**. Các replacement method khác sẽ vi phạm maximum healthy percentage để ưu tiên tính khả dụng.
   2. Ở **Instance warmup**, nhập số giây từ khi trạng thái của instance mới đổi thành `InService` tới khi nó khởi tạo xong. Amazon EC2 Auto Scaling chờ khoảng thời gian này trước khi chuyển sang thay instance tiếp theo.

      Trong khi warm up, instance mới launch cũng không được tính vào các instance metric tổng hợp của Auto Scaling group (như `CPUUtilization`, `NetworkIn`, và `NetworkOut`). Nếu bạn đã thêm scaling policy vào Auto Scaling group, các scaling activity chạy song song. Nếu bạn đặt khoảng warmup period dài cho instance refresh, instance mới launch sẽ mất nhiều thời gian hơn để xuất hiện trong metric. Do đó, một warmup period phù hợp giúp Amazon EC2 Auto Scaling không scale dựa trên dữ liệu metric cũ.

      Nếu bạn đã định nghĩa đúng default instance warmup cho Auto Scaling group, bạn không cần đổi instance warmup. Tuy nhiên, nếu muốn ghi đè giá trị mặc định, bạn có thể đặt giá trị cho tùy chọn này. Để biết thêm về việc đặt default instance warmup, xem [Set the default instance warmup for an Auto Scaling group](../08%20-%20Scale%20your%20group/08-03-00-ec2-auto-scaling-default-instance-warmup.md).
5. Ở **Refresh settings**, làm như sau:
   1. (Tùy chọn) Ở **Checkpoints**, chọn **Enable checkpoints** để thay instance theo cách tăng dần hoặc theo giai đoạn. Việc này cho thêm thời gian kiểm tra giữa các đợt thay thế. Nếu bạn chọn không bật checkpoint, instance được thay trong một thao tác gần như liên tục.

      Nếu bạn bật checkpoint, xem [Enable checkpoints (console)](09-01-09-01-enable-checkpoints-console-cli.md#1-bật-checkpoint-console) để biết các bước bổ sung.
   1. Bật hoặc tắt **Skip matching**:
      - Để bỏ qua việc thay các instance đã khớp launch template và mọi instance type override, giữ check box **Enable skip matching** được chọn.
      - Nếu bạn chọn tắt skip matching bằng cách bỏ chọn check box này, mọi instance đều có thể được thay.

      Khi bật skip matching, bạn có thể đặt một launch template mới hoặc một version mới của launch template thay vì dùng cái hiện có. Làm việc này trong phần **Desired configuration** của trang **Start instance refresh**. Bạn cũng có thể cập nhật instance type override trong **Desired configuration**.
   1. Ở **Standby instances**, chọn **Ignore**, **Terminate**, hoặc **Wait**. Lựa chọn này quyết định điều gì xảy ra nếu phát hiện instance ở trạng thái `Standby`. Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).

      Nếu chọn **Wait**, bạn phải làm thêm các bước để đưa các instance này trở lại phục vụ. Nếu không, instance refresh thay mọi instance `InService` rồi chờ một giờ. Sau đó, nếu vẫn còn instance `Standby`, instance refresh thất bại. Để tránh tình huống này, hãy chọn **Ignore** hoặc **Terminate** các instance này.
   1. Ở **Scale-in protected instances**, chọn **Ignore**, **Replace**, hoặc **Wait**. Lựa chọn này quyết định điều gì xảy ra nếu phát hiện instance được bảo vệ khỏi scale in. Để biết thêm, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).

      Nếu chọn **Wait**, bạn phải làm thêm các bước để gỡ scale-in protection khỏi các instance này. Nếu không, instance refresh thay mọi instance không được bảo vệ rồi chờ một giờ. Sau đó, nếu vẫn còn instance được bảo vệ khỏi scale in, instance refresh thất bại. Để tránh tình huống này, hãy chọn **Ignore** hoặc **Replace** các instance này.
6. (Tùy chọn) Ở **CloudWatch alarm**, chọn **Enable CloudWatch alarms**, rồi chọn một hoặc nhiều alarm. CloudWatch alarm có thể dùng để phát hiện vấn đề và làm thao tác thất bại nếu một alarm chuyển sang trạng thái `ALARM`. Để biết thêm, xem [Start an instance refresh with auto rollback](09-01-07-instance-refresh-rollback.md#3-bắt-đầu-instance-refresh-với-auto-rollback).
7. Trong phần **Desired configuration**, làm như sau.

   Ở bước này, bạn có thể chọn dùng cú pháp JSON hoặc YAML để sửa giá trị tham số thay vì chọn trên giao diện console. Để làm vậy, chọn **Use code editor** thay vì **Use console interface**. Quy trình sau giải thích cách chọn bằng giao diện console.

   1. Ở **Update launch template**:
      - Nếu bạn *chưa* tạo launch template mới hoặc version launch template mới cho Auto Scaling group, đừng chọn check box này.
      - Nếu bạn đã tạo launch template mới hoặc version launch template mới, chọn check box này. Khi bạn chọn tùy chọn này, Amazon EC2 Auto Scaling hiển thị launch template hiện tại và version launch template hiện tại. Nó cũng liệt kê các version khả dụng khác. Chọn launch template rồi chọn version.

        Sau khi chọn version, bạn có thể xem thông tin version. Đây là version launch template sẽ được dùng khi thay instance trong instance refresh. Nếu instance refresh thành công, version launch template này cũng sẽ được dùng mỗi khi instance mới launch, như khi group scale.
   1. Ở **Use these settings to override the instance type and purchase option defined in the launch template**:

      Mặc định, check box này được chọn. Amazon EC2 Auto Scaling điền mỗi tham số bằng giá trị hiện đang đặt trong *mixed instances policy* của Auto Scaling group. Chỉ cập nhật giá trị của các tham số bạn muốn đổi. Để được hướng dẫn về các thiết lập này, xem [Auto Scaling groups with multiple instance types and purchase options](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

      > **Cảnh báo**
      > AWS khuyến nghị bạn không bỏ chọn check box này. Chỉ bỏ chọn nếu bạn muốn ngừng dùng mixed instances policy. Sau khi instance refresh thành công, Amazon EC2 Auto Scaling cập nhật group cho khớp **Desired configuration**. Nếu nó không còn chứa mixed instances policy, Amazon EC2 Auto Scaling dần terminate mọi Spot Instance đang chạy và thay bằng On-Demand Instance. Hoặc, nếu launch template của bạn yêu cầu Spot Instance, Amazon EC2 Auto Scaling dần terminate mọi On-Demand Instance đang chạy và thay bằng Spot Instance.
8. (Tùy chọn) Ở **Rollback settings**, chọn **Enable auto rollback** để tự động rollback instance refresh nếu nó thất bại vì bất kỳ lý do gì.

   Thiết lập này chỉ bật được khi Auto Scaling group đáp ứng các điều kiện tiên quyết để dùng rollback.

   Để biết thêm, xem [Undo changes with a manual or auto rollback](09-01-07-instance-refresh-rollback.md).
9. Xem lại mọi lựa chọn để xác nhận mọi thứ được thiết lập đúng.

   Lúc này, nên kiểm tra rằng các khác biệt giữa thay đổi hiện tại và đề xuất sẽ không ảnh hưởng tới ứng dụng theo cách bất ngờ hoặc không mong muốn. Để xác nhận instance type tương thích với launch template, xem [Instance type compatibility](09-01-01-instance-refresh-overview.md#4-tương-thích-instance-type).

   Khi đã hài lòng với các lựa chọn cho instance refresh, chọn **Start instance refresh**.

**💡 Giải thích thêm**

| Instance replacement method | Ưu tiên | Ghi chú của trang |
|---|---|---|
| **Launch before terminating** | Tính khả dụng | Instance mới có trước, rồi mới terminate cũ |
| **Terminate and launch** | Chi phí | Mặc định khi chưa có instance maintenance policy; không launch quá capacity hiện có |
| **Custom behavior** | Tự cân bằng | Tự đặt Min/Max |

Khác biệt giữa 1.1 và 1.2:

| | 1.1 Cơ bản | 1.2 Mixed instances group |
|---|---|---|
| **Bake time** | Có bước này | Không có bước này |
| Skip matching so khớp | Launch template | Launch template + instance type override |
| Override instance type | Check box **không** chọn sẵn | Check box chọn sẵn, điền từ mixed instances policy — đừng bỏ chọn |

Group chỉ có 1 instance + giữ **Violate min healthy percentage** → có thể outage.

---

## 2. Bắt đầu instance refresh (AWS CLI)

**📘 Theo docs AWS**

**Để bắt đầu instance refresh**

Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) sau để bắt đầu instance refresh từ AWS CLI. Bạn có thể chỉ định mọi preference muốn đổi trong một file cấu hình JSON. Khi tham chiếu file cấu hình, cung cấp đường dẫn và tên file như ví dụ sau.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`:

```json
{
    "AutoScalingGroupName": "my-asg",
    "Preferences": {
      "InstanceWarmup": 60,
      "MinHealthyPercentage": 50,
      "AutoRollback": true,
      "ScaleInProtectedInstances": Ignore,
      "StandbyInstances": Terminate
    }
}
```

Nếu không cung cấp preference, giá trị mặc định được dùng. Để biết thêm, xem [Understand the default values for an instance refresh](09-01-02-understand-instance-refresh-default-values.md).

Output mẫu:

```json
{
    "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
}
```

**💡 Giải thích thêm**

- Preference nào không có trong file → dùng giá trị mặc định (09-01-02).
- Lỗi của trang gốc: `Ignore` và `Terminate` trong `config.json` không có dấu ngoặc kép nên JSON không hợp lệ; giá trị chuỗi phải là `"Ignore"` và `"Terminate"`. Bản dịch giữ nguyên như trang gốc.
- Output chỉ trả `InstanceRefreshId` — dùng để theo dõi hoặc hủy refresh.
