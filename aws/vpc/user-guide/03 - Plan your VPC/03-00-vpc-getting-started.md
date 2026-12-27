# Plan your VPC

> Nguồn: **Amazon VPC User Guide — Plan your VPC**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpc-getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đăng ký tài khoản AWS](#1-đăng-ký-tài-khoản-aws)
2. [Kiểm tra quyền](#2-kiểm-tra-quyền)
3. [Xác định dải địa chỉ IP](#3-xác-định-dải-địa-chỉ-ip)
4. [Chọn Availability Zone](#4-chọn-availability-zone)
5. [Lên kế hoạch kết nối internet](#5-lên-kế-hoạch-kết-nối-internet)
6. [Tạo VPC](#6-tạo-vpc)
7. [Triển khai ứng dụng](#7-triển-khai-ứng-dụng)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hoàn thành các việc sau để chuẩn bị tạo và kết nối các VPC. Khi làm xong, bạn sẽ sẵn sàng triển khai ứng dụng của mình trên AWS.

---

<a id="sign-up-for-aws"></a>

## 1. Đăng ký tài khoản AWS

**📘 Theo docs AWS**

Để bắt đầu với AWS, bạn cần một tài khoản AWS. Có hai cách đăng ký. Nếu bạn muốn toàn quyền kiểm soát cấu hình tài khoản và nơi lưu trữ nội dung, hoặc có các workload chịu quy định như HIPAA hay FedRAMP, hãy dùng [Sign up for AWS (advanced)](https://docs.aws.amazon.com/accounts/latest/reference/getting-started.html). Nếu bạn là người dùng mới, muốn dùng một tài khoản đăng nhập sẵn có để đăng nhập AWS và tạo một môi trường AWS với các mặc định được cấu hình trước trong một số [AWS Region](https://docs.aws.amazon.com/accounts/latest/reference/project-regions.html), hãy dùng [Sign up for AWS](https://docs.aws.amazon.com/accounts/latest/reference/sign-in-new.html).

---

<a id="vpc-verify-permissions"></a>

## 2. Kiểm tra quyền

**📘 Theo docs AWS**

Trước khi dùng Amazon VPC, bạn phải có các quyền cần thiết. Để biết thêm thông tin, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md) và [Amazon VPC policy examples](../09%20-%20Security/09-03-02-vpc-policy-examples.md).

---

<a id="plan-ip-addresses"></a>

## 3. Xác định dải địa chỉ IP

**📘 Theo docs AWS**

Các tài nguyên trong VPC giao tiếp với nhau và với các tài nguyên trên internet bằng địa chỉ IP. Khi tạo VPC và subnet, bạn có thể chọn dải địa chỉ IP cho chúng. Khi bạn triển khai tài nguyên trong một subnet, chẳng hạn EC2 instance, chúng nhận địa chỉ IP từ dải địa chỉ IP của subnet đó. Để biết thêm thông tin, xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).

Khi chọn kích thước cho VPC, hãy cân nhắc bạn sẽ cần bao nhiêu địa chỉ IP trên tất cả tài khoản AWS và VPC của mình. Đảm bảo dải địa chỉ IP của các VPC không chồng lấn với dải địa chỉ IP của mạng riêng của bạn. Nếu cần kết nối giữa nhiều VPC, bạn phải đảm bảo chúng không có địa chỉ IP nào chồng lấn.

IP Address Manager (IPAM) giúp việc lập kế hoạch, theo dõi và giám sát địa chỉ IP cho ứng dụng dễ dàng hơn. Để biết thêm thông tin, xem [IP Address Manager Guide](https://docs.aws.amazon.com/vpc/latest/ipam/).

**💡 Giải thích thêm**

- Hai điều cần kiểm tra trước khi chọn dải IP: **đủ lớn** cho nhu cầu, và **không chồng lấn** với mạng của bạn cũng như với các VPC sẽ cần kết nối tới.

---

<a id="select-azs"></a>

## 4. Chọn Availability Zone

**📘 Theo docs AWS**

AWS Region là một vị trí địa lý nơi AWS tập trung các data center thành cụm, gọi là Availability Zone. Mỗi Availability Zone có nguồn điện, hệ thống làm mát và an ninh vật lý độc lập, cùng với nguồn điện, mạng và kết nối dự phòng. Các Availability Zone trong một Region cách nhau một khoảng cách vật lý đáng kể, và được kết nối với nhau qua mạng băng thông cao, độ trễ thấp. Bạn có thể thiết kế ứng dụng chạy trên nhiều Availability Zone để đạt khả năng chịu lỗi cao hơn nữa.

**Môi trường production**

Với môi trường production, AWS khuyến nghị bạn chọn ít nhất hai Availability Zone và triển khai tài nguyên đồng đều trong mỗi Availability Zone đang hoạt động.

**Môi trường phát triển hoặc kiểm thử**

Với môi trường phát triển hoặc kiểm thử, bạn có thể chọn tiết kiệm chi phí bằng cách triển khai tài nguyên trong chỉ một Availability Zone.

---

<a id="plan-internet-connectivity"></a>

## 5. Lên kế hoạch kết nối internet

**📘 Theo docs AWS**

Hãy lên kế hoạch chia mỗi VPC thành các subnet dựa trên yêu cầu kết nối của bạn. Ví dụ:

- Nếu bạn có các web server sẽ nhận traffic từ client trên internet, hãy tạo một subnet cho các server này trong mỗi Availability Zone.
- Nếu bạn cũng có các server sẽ chỉ nhận traffic từ những server khác trong VPC, hãy tạo một subnet riêng cho các server này trong mỗi Availability Zone.
- Nếu bạn có các server sẽ chỉ nhận traffic qua kết nối VPN tới mạng của bạn, hãy tạo một subnet riêng cho các server này trong mỗi Availability Zone.

Nếu ứng dụng của bạn sẽ nhận traffic từ internet, VPC phải có internet gateway. Việc gắn internet gateway vào VPC không tự động làm cho các instance truy cập được từ internet. Ngoài việc gắn internet gateway, bạn phải cập nhật route table của subnet với một route tới internet gateway. Bạn cũng phải đảm bảo các instance có địa chỉ public IP và một security group liên kết cho phép traffic từ internet qua các port và giao thức cụ thể mà ứng dụng yêu cầu.

Một cách khác là đăng ký các instance với một load balancer hướng ra internet (internet-facing). Load balancer nhận traffic từ client và phân phối tới các instance đã đăng ký trong một hoặc nhiều Availability Zone. Để biết thêm thông tin, xem [Elastic Load Balancing](https://aws.amazon.com/elasticloadbalancing/). Để cho phép các instance trong private subnet truy cập internet (ví dụ để tải bản cập nhật) mà không cho phép các kết nối không mong muốn từ internet đi vào, hãy thêm một public NAT gateway trong mỗi Availability Zone đang hoạt động và cập nhật route table để gửi internet traffic tới NAT gateway. Để biết thêm thông tin, xem [Access the internet from a private subnet](../07%20-%20Connect%20your%20VPC/07-03-01-04-nat-gateway-scenarios.md#public-nat-internet-access).

**💡 Giải thích thêm**

Để một instance nhận được traffic trực tiếp từ internet, cần **đủ cả bốn** điều kiện:

1. VPC có gắn internet gateway.
2. Route table của subnet có route tới internet gateway.
3. Instance có địa chỉ public IP.
4. Security group cho phép traffic vào đúng port và giao thức.

---

<a id="create-configure-vpc"></a>

## 6. Tạo VPC

**📘 Theo docs AWS**

Sau khi đã xác định số lượng VPC và subnet cần có, CIDR block nào sẽ gán cho VPC và subnet, và cách kết nối VPC với internet, bạn đã sẵn sàng tạo VPC. Nếu bạn tạo VPC bằng AWS Management Console và đưa public subnet vào cấu hình, AWS tạo một route table cho subnet và thêm các route cần thiết để truy cập trực tiếp internet. Để biết thêm thông tin, xem [Create a VPC](../05%20-%20Virtual%20private%20clouds/05-04-create-vpc.md).

---

<a id="vpc-deploy-application"></a>

## 7. Triển khai ứng dụng

**📘 Theo docs AWS**

Sau khi tạo VPC, bạn có thể triển khai ứng dụng của mình.

**Môi trường production**

Với môi trường production, bạn có thể dùng một trong các dịch vụ sau để triển khai server trong nhiều Availability Zone, cấu hình scaling để duy trì số lượng server tối thiểu mà ứng dụng yêu cầu, và đăng ký server với load balancer để phân phối đều traffic giữa các server.

- [Amazon EC2 Auto Scaling](https://docs.aws.amazon.com/autoscaling/ec2/userguide/get-started-with-ec2-auto-scaling.html)
- [EC2 Fleet](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/Fleets.html)
- [Amazon Elastic Container Service (Amazon ECS)](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/)

**Môi trường phát triển hoặc kiểm thử**

Với môi trường phát triển hoặc kiểm thử, bạn có thể chọn khởi chạy một EC2 instance duy nhất. Để biết thêm thông tin, xem [Get started with Amazon EC2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/EC2_GetStarted.html) trong *Amazon EC2 User Guide*.
