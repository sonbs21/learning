# Get started with AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Get started with AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: Tạo VPC có các subnet](#1-bước-1-tạo-vpc-có-các-subnet)
2. [Bước 2: Khởi chạy các instance](#2-bước-2-khởi-chạy-các-instance)
3. [Bước 3: Kiểm tra truy cập CloudWatch](#3-bước-3-kiểm-tra-truy-cập-cloudwatch)
4. [Bước 4: Tạo VPC endpoint để truy cập CloudWatch](#4-bước-4-tạo-vpc-endpoint-để-truy-cập-cloudwatch)
5. [Bước 5: Kiểm tra VPC endpoint](#5-bước-5-kiểm-tra-vpc-endpoint)
6. [Bước 6: Dọn dẹp](#6-bước-6-dọn-dẹp)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tutorial này minh họa cách gửi một request từ EC2 instance trong private subnet tới Amazon CloudWatch bằng AWS PrivateLink.

Sơ đồ sau cho cái nhìn tổng quan về kịch bản này. Để kết nối từ máy tính của bạn tới instance trong private subnet, trước hết bạn kết nối tới một bastion host trong public subnet. Cả bastion host và instance phải dùng cùng một key pair. Vì file `.pem` của private key nằm trên máy tính của bạn chứ không nằm trên bastion host, bạn sẽ dùng SSH key forwarding. Khi đó, bạn có thể kết nối tới instance từ bastion host mà không cần chỉ định file `.pem` trong lệnh **ssh**. Sau khi bạn thiết lập VPC endpoint cho CloudWatch, lưu lượng từ instance đi tới CloudWatch được phân giải tới endpoint network interface rồi được gửi tới CloudWatch qua VPC endpoint.

![Một instance trong private subnet truy cập CloudWatch bằng VPC endpoint.](https://docs.aws.amazon.com/vpc/latest/privatelink/images/getting-started.png)

Để thử nghiệm, bạn có thể dùng một Availability Zone duy nhất. Trong production, AWS khuyến nghị dùng ít nhất hai Availability Zone để có độ trễ thấp và tính sẵn sàng cao.

---

<a id="create-vpc-subnets"></a>

## 1. Bước 1: Tạo VPC có các subnet

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC có một public subnet và một private subnet.

**Để tạo VPC**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Chọn **Create VPC**.
1. Với **Resources to create**, chọn **VPC and more**.
1. Với **Name tag auto-generation**, nhập tên cho VPC.
1. Để cấu hình các subnet, làm như sau:
   1. Với **Number of Availability Zones**, chọn **1** hoặc **2**, tùy nhu cầu.
   1. Với **Number of public subnets**, đảm bảo có một public subnet cho mỗi Availability Zone.
   1. Với **Number of private subnets**, đảm bảo có một private subnet cho mỗi Availability Zone.
1. Chọn **Create VPC**.

---

<a id="launch-instances"></a>

## 2. Bước 2: Khởi chạy các instance

**📘 Theo docs AWS**

Dùng VPC đã tạo ở bước trước, khởi chạy bastion host trong public subnet và instance trong private subnet.

**Điều kiện cần có**

- Tạo một key pair dùng định dạng **.pem**. Bạn phải chọn key pair này khi khởi chạy cả bastion host và instance.
- Tạo một security group cho bastion host, cho phép lưu lượng SSH đi vào từ CIDR block của máy tính bạn.
- Tạo một security group cho instance, cho phép lưu lượng SSH đi vào từ security group của bastion host.
- Tạo một IAM instance profile và gắn policy **CloudWatchReadOnlyAccess**.

**Để khởi chạy bastion host**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Chọn **Launch instance**.
1. Với **Name**, nhập tên cho bastion host.
1. Giữ nguyên image và instance type mặc định.
1. Với **Key pair**, chọn key pair của bạn.
1. Với **Network settings**, làm như sau:
   1. Với **VPC**, chọn VPC của bạn.
   1. Với **Subnet**, chọn public subnet.
   1. Với **Auto-assign public IP**, chọn **Enable**.
   1. Với **Firewall**, chọn **Select existing security group** rồi chọn security group của bastion host.
1. Chọn **Launch instance**.

**Để khởi chạy instance**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Chọn **Launch instance**.
1. Với **Name**, nhập tên cho instance.
1. Giữ nguyên image và instance type mặc định.
1. Với **Key pair**, chọn key pair của bạn.
1. Với **Network settings**, làm như sau:
   1. Với **VPC**, chọn VPC của bạn.
   1. Với **Subnet**, chọn private subnet.
   1. Với **Auto-assign public IP**, chọn **Disable**.
   1. Với **Firewall**, chọn **Select existing security group** rồi chọn security group của instance.
1. Mở rộng **Advanced details**. Với **IAM instance profile**, chọn IAM instance profile của bạn.
1. Chọn **Launch instance**.

---

<a id="test-cloudwatch-access"></a>

## 3. Bước 3: Kiểm tra truy cập CloudWatch

**📘 Theo docs AWS**

Dùng quy trình sau để xác nhận rằng instance không truy cập được CloudWatch. Bạn sẽ làm việc này bằng một lệnh AWS CLI chỉ đọc của CloudWatch.

**Để kiểm tra truy cập CloudWatch**

1. Từ máy tính của bạn, thêm key pair vào SSH agent bằng lệnh sau, trong đó *key.pem* là tên file .pem của bạn.

   ```
   ssh-add ./key.pem
   ```

   Nếu gặp lỗi báo quyền của key pair quá mở, chạy lệnh sau rồi thử lại lệnh trước đó.

   ```
   chmod 400 ./key.pem
   ```

1. Kết nối tới bastion host từ máy tính của bạn. Bạn phải chỉ định tùy chọn `-A`, user name của instance (ví dụ, `ec2-user`) và địa chỉ IP public của bastion host.

   ```
   ssh -A ec2-user@bastion-public-ip-address
   ```

1. Kết nối tới instance từ bastion host. Bạn phải chỉ định user name của instance (ví dụ, `ec2-user`) và địa chỉ IP private của instance.

   ```
   ssh ec2-user@instance-private-ip-address
   ```

1. Chạy lệnh [list-metrics](https://docs.aws.amazon.com/cli/latest/reference/cloudwatch/list-metrics.html) của CloudWatch trên instance như sau. Với tùy chọn `--region`, chỉ định Region nơi bạn đã tạo VPC.

   ```
   aws cloudwatch list-metrics --namespace AWS/EC2 --region us-east-1
   ```

1. Sau vài phút, lệnh hết thời gian chờ (time out). Điều này cho thấy bạn không truy cập được CloudWatch từ instance với cấu hình VPC hiện tại.

   ```
   Connect timeout on endpoint URL: https://monitoring.us-east-1.amazonaws.com/
   ```

1. Giữ kết nối tới instance. Sau khi tạo VPC endpoint, bạn sẽ thử lại lệnh **list-metrics** này.

**💡 Giải thích thêm**

- Lệnh **thất bại ở bước này là kết quả đúng**. Instance nằm trong private subnet, chưa có đường nào tới CloudWatch. Bước 4 tạo ra đường đó.

---

<a id="create-vpc-endpoint-cloudwatch"></a>

## 4. Bước 4: Tạo VPC endpoint để truy cập CloudWatch

**📘 Theo docs AWS**

Dùng quy trình sau để tạo một VPC endpoint kết nối tới CloudWatch.

**Điều kiện cần có**

Tạo một security group cho VPC endpoint, cho phép lưu lượng tới CloudWatch. Ví dụ, thêm một quy tắc cho phép lưu lượng HTTPS từ VPC CIDR block.

**Để tạo VPC endpoint cho CloudWatch**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn **Create endpoint**.
1. Với **Name tag**, nhập tên cho endpoint.
1. Với **Service category**, chọn **AWS services**.
1. Với **Service**, chọn **com.amazonaws.*region*.monitoring**.
1. Với **VPC**, chọn VPC của bạn.
1. Với **Subnets**, chọn Availability Zone rồi chọn private subnet.
1. Với **Security group**, chọn security group của VPC endpoint.
1. Với **Policy**, chọn **Full access** để cho phép mọi thao tác của mọi principal trên mọi tài nguyên qua VPC endpoint.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create endpoint**. Trạng thái ban đầu là **Pending**. Trước khi sang bước tiếp theo, hãy đợi tới khi trạng thái là **Available**. Việc này có thể mất vài phút.

---

<a id="test-vpc-endpoint"></a>

## 5. Bước 5: Kiểm tra VPC endpoint

**📘 Theo docs AWS**

Xác minh rằng VPC endpoint đang gửi request từ instance của bạn tới CloudWatch.

**Để kiểm tra VPC endpoint**

Chạy lệnh sau trên instance. Với tùy chọn `--region`, chỉ định Region nơi bạn đã tạo VPC endpoint.

```
aws cloudwatch list-metrics --namespace AWS/EC2 --region us-east-1
```

Nếu nhận được phản hồi, kể cả phản hồi có kết quả rỗng, thì bạn đã kết nối tới CloudWatch bằng AWS PrivateLink.

Nếu gặp lỗi `UnauthorizedOperation`, đảm bảo instance có một IAM role cho phép truy cập CloudWatch.

Nếu request hết thời gian chờ, kiểm tra những điểm sau:

- Security group của endpoint cho phép lưu lượng tới CloudWatch.
- Tùy chọn `--region` chỉ định đúng Region nơi bạn đã tạo VPC endpoint.

**💡 Giải thích thêm**

- Phân biệt hai kiểu lỗi: **time out** là vấn đề đường mạng (security group, Region), còn **`UnauthorizedOperation`** nghĩa là mạng đã thông nhưng thiếu quyền IAM.

---

<a id="clean-up"></a>

## 6. Bước 6: Dọn dẹp

**📘 Theo docs AWS**

Nếu không còn cần bastion host và instance đã tạo cho tutorial này, bạn có thể terminate chúng.

**Để terminate các instance**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Trong navigation pane, chọn **Instances**.
1. Chọn cả hai instance thử nghiệm rồi chọn **Instance state**, **Terminate instance**.
1. Khi được yêu cầu xác nhận, chọn **Terminate**.

Nếu không còn cần VPC endpoint, bạn có thể xóa nó.

**Để xóa VPC endpoint**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn VPC endpoint.
1. Chọn **Actions**, **Delete VPC endpoints**.
1. Khi được yêu cầu xác nhận, nhập **delete** rồi chọn **Delete**.
