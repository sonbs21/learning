# Create a launch template for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a launch template for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-launch-template.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút, tên field trên console giữ nguyên tiếng Anh (in đậm) để bạn dò đúng trên màn hình.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [05-00-launch-templates.md](05-00-launch-templates.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo launch template (console)](#1-tạo-launch-template-console)
2. [Thay đổi thiết lập network interface mặc định (console)](#2-thay-đổi-thiết-lập-network-interface-mặc-định-console)
3. [Sửa cấu hình storage (console)](#3-sửa-cấu-hình-storage-console)
4. [Tạo launch template từ một instance có sẵn (console)](#4-tạo-launch-template-từ-một-instance-có-sẵn-console)
5. [Tài nguyên liên quan](#5-tài-nguyên-liên-quan)
6. [Giới hạn](#6-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi có thể tạo Auto Scaling group bằng launch template, bạn phải tạo một launch template chứa thông tin cấu hình để launch instance, bao gồm ID của Amazon Machine Image (AMI).

Để tạo launch template mới, dùng các quy trình sau.

> **Quan trọng**
> Các tham số của launch template **không được kiểm tra (validate) đầy đủ** khi bạn tạo launch template. Nếu bạn chỉ định giá trị sai cho tham số, hoặc không dùng các tổ hợp tham số được hỗ trợ, sẽ **không instance nào** launch được bằng launch template này. Hãy đảm bảo chỉ định đúng giá trị cho tham số và dùng các tổ hợp tham số được hỗ trợ. Ví dụ, để launch instance với AMI AWS Graviton hoặc Graviton2 chạy trên kiến trúc Arm, bạn phải chỉ định một instance type tương thích Arm. Để biết thêm, xem [Launch template restrictions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/launch-template-restrictions.html) trong *Amazon EC2 User Guide*.

---

## 1. Tạo launch template (console)

**📘 Theo docs AWS**

Các bước sau mô tả cách cấu hình một launch template cơ bản:

- Chỉ định Amazon Machine Image (AMI) dùng để launch instance.
- Chọn một instance type tương thích với AMI bạn chỉ định.
- Chỉ định key pair dùng khi kết nối tới instance, ví dụ qua SSH.
- Thêm một hoặc nhiều security group để cho phép truy cập mạng tới instance.
- Chỉ định có attach thêm volume vào mỗi instance hay không.
- Thêm tag tùy chỉnh (cặp key-value) cho instance và volume.

**Để tạo launch template**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong navigation pane, dưới **Instances**, chọn **Launch Templates**.
3. Chọn **Create launch template**. Nhập tên và mô tả cho version đầu tiên của launch template.
4. (Tùy chọn) Dưới **Auto Scaling guidance**, tick check box để Amazon EC2 đưa ra hướng dẫn giúp tạo template dùng được với Amazon EC2 Auto Scaling.
5. Dưới **Launch template contents**, điền mọi field bắt buộc và các field tùy chọn khi cần.
   1. **Application and OS Images (Amazon Machine Image)**: (Bắt buộc) Chọn ID của AMI cho instance. Bạn có thể tìm trong mọi AMI có sẵn, hoặc chọn AMI từ danh sách **Recents** hoặc **Quick Start**. Nếu không thấy AMI cần dùng, chọn **Browse more AMIs** để duyệt toàn bộ danh mục AMI.

      Để chọn custom AMI, trước tiên bạn phải tạo AMI từ một instance đã được tùy biến. Để biết thêm, xem [Create an Amazon EBS-backed AMI](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/creating-an-ami-ebs.html) trong *Amazon EC2 User Guide*.

   2. Ở **Instance type**, chọn **một** instance type tương thích với AMI bạn đã chỉ định.

      Hoặc, để dùng **attribute-based instance type selection** (chọn instance type theo thuộc tính), chọn **Advanced**, **Specify instance type attributes**, rồi chỉ định các tùy chọn sau:
      - **Number of vCPUs**: Nhập số vCPU tối thiểu và tối đa. Để biểu thị không giới hạn, nhập tối thiểu là 0 và để trống tối đa.
      - **Amount of memory (MiB)**: Nhập lượng bộ nhớ tối thiểu và tối đa, tính bằng MiB. Để biểu thị không giới hạn, nhập tối thiểu là 0 và để trống tối đa.
      - Mở rộng **Optional instance type attributes** và chọn **Add attribute** để giới hạn thêm các loại instance có thể dùng để đáp ứng desired capacity. Thông tin về từng thuộc tính, xem [InstanceRequirementsRequest](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_InstanceRequirementsRequest.html) trong *Amazon EC2 API Reference*.
      - **Resulting instance types**: Bạn có thể xem các instance type khớp với yêu cầu tính toán đã chỉ định, như vCPU, bộ nhớ và storage.
      - Để loại trừ instance type, chọn **Add attribute**. Từ danh sách **Attribute**, chọn **Excluded instance types**. Từ danh sách **Attribute value**, chọn các instance type cần loại trừ.

   3. **Key pair (login)**: Ở **Key pair name**, chọn một key pair có sẵn, hoặc chọn **Create new key pair** để tạo mới. Để biết thêm, xem [Amazon EC2 key pairs and Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-key-pairs.html) trong *Amazon EC2 User Guide*.

   4. **Network settings**: Ở **Firewall (security groups)**, dùng một hoặc nhiều security group, hoặc để trống và cấu hình một hoặc nhiều security group như một phần của network interface. Để biết thêm, xem [Amazon EC2 security groups for Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-security-groups.html) trong *Amazon EC2 User Guide*.

      Nếu bạn không chỉ định security group nào trong launch template, Amazon EC2 dùng default security group của VPC mà Auto Scaling group sẽ launch instance vào. Mặc định, security group này **không cho phép** traffic inbound từ mạng bên ngoài. Để biết thêm, xem [Default security groups for your VPCs](https://docs.aws.amazon.com/vpc/latest/userguide/default-security-group.html) trong *Amazon VPC User Guide*.

   5. Làm một trong hai việc sau:
      - Thay đổi thiết lập network interface mặc định. Ví dụ, bạn có thể bật hoặc tắt tính năng gán địa chỉ IPv4 public, tính năng này override thiết lập tự động gán địa chỉ IPv4 public của subnet. Để biết thêm, xem [Thay đổi thiết lập network interface mặc định (console)](#2-thay-đổi-thiết-lập-network-interface-mặc-định-console).
      - Bỏ qua bước này để giữ thiết lập network interface mặc định.

   6. Làm một trong hai việc sau:
      - Sửa cấu hình storage. Để biết thêm, xem [Sửa cấu hình storage (console)](#3-sửa-cấu-hình-storage-console).
      - Bỏ qua bước này để giữ cấu hình storage mặc định.

   7. Ở **Resource tags**, chỉ định tag bằng các cặp key và value. Nếu bạn chỉ định tag cho instance trong launch template và sau đó chọn propagate (lan truyền) tag của Auto Scaling group xuống instance, tất cả tag sẽ được gộp lại. Nếu cùng một tag key được chỉ định ở cả launch template lẫn Auto Scaling group, thì **giá trị tag của group được ưu tiên**.
6. (Tùy chọn) Cấu hình các thiết lập nâng cao. Ví dụ, bạn có thể chọn một IAM role mà ứng dụng dùng khi truy cập tài nguyên AWS khác, hoặc chỉ định instance user data dùng để thực hiện các tác vụ cấu hình tự động phổ biến sau khi instance khởi động. Để biết thêm, xem [Create a launch template using advanced settings](05-02-00-advanced-settings-for-launch-template.md).
7. Khi sẵn sàng tạo launch template, chọn **Create launch template**.
8. Để tạo Auto Scaling group, chọn **Create Auto Scaling group** từ trang xác nhận.

**💡 Giải thích thêm**

| Field | Bắt buộc? | Ghi chú theo trang này |
|---|---|---|
| AMI | **Có** | Custom AMI phải tạo trước từ instance đã tùy biến |
| Instance type | — | Chọn một type, hoặc chọn theo thuộc tính (vCPU, memory, …) |
| Key pair | — | Dùng khi kết nối, ví dụ SSH |
| Security group | — | Bỏ trống → dùng default SG của VPC (mặc định chặn inbound từ ngoài) |
| Resource tags | — | Trùng key với tag của group → **giá trị của group thắng** |

---

## 2. Thay đổi thiết lập network interface mặc định (console)

**📘 Theo docs AWS**

Network interface cung cấp kết nối tới các tài nguyên khác trong VPC và tới internet. Để biết thêm, xem [Provide network connectivity for your Auto Scaling instances using Amazon VPC](../11%20-%20Work%20with%20other%20services/11-09-asg-in-vpc.md).

Phần này hướng dẫn cách thay đổi thiết lập network interface mặc định. Ví dụ, bạn có thể quy định có gán địa chỉ IPv4 public cho mỗi instance hay không, thay vì dùng mặc định theo thiết lập tự động gán địa chỉ IPv4 public của subnet.

**Các lưu ý và giới hạn**

Khi thay đổi thiết lập network interface mặc định, hãy nhớ các lưu ý và giới hạn sau:

- Bạn phải cấu hình security group như một phần của network interface, không phải trong phần **Security groups** của template. Bạn không thể chỉ định security group ở cả hai nơi.
- Nếu bạn chỉ định bất kỳ network interface ID có sẵn nào, bạn chỉ có thể launch **một** instance. Lý do là một network interface chỉ có thể attach vào một instance tại một thời điểm. Để làm điều này, bạn phải dùng AWS CLI hoặc một SDK để tạo Auto Scaling group. Khi tạo group, chỉ định một Availability Zone duy nhất, nhưng không chỉ định subnet ID.

  Bạn phải đưa vào một network interface có sẵn với device index là 0. Bạn có thể tùy chọn thêm các network interface phụ có sẵn. Số network interface tối đa phụ thuộc vào instance type. Mọi network interface được chỉ định phải nằm trong Availability Zone mà bạn cấu hình cho Auto Scaling group. Các interface có thể ở các subnet khác nhau, miễn là mỗi subnet nằm trong Availability Zone đó.
- Bạn không thể tự động gán địa chỉ IPv4 public nếu chỉ định nhiều hơn một network interface. Bạn cũng không thể chỉ định device index trùng nhau giữa các network interface. Cả network interface chính và phụ đều nằm trong cùng subnet.
- Khi instance launch, một địa chỉ private được tự động cấp cho mỗi network interface. Địa chỉ này lấy từ dải CIDR của subnet mà instance được launch vào. Thông tin về việc chỉ định CIDR block (hay dải địa chỉ IP) cho VPC hoặc subnet, xem [Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/).

**Để thay đổi thiết lập network interface mặc định**

1. Dưới **Network settings**, mở rộng **Advanced network configuration**.
2. Chọn **Add network interface** để cấu hình network interface chính, chú ý các field sau:
   1. **Device index**: Giữ giá trị mặc định, 0, để áp dụng thay đổi cho network interface chính (eth0).
   2. **Network interface**: Giữ giá trị mặc định, **New interface**, để Amazon EC2 Auto Scaling tự động tạo network interface mới khi instance được launch. Hoặc, bạn có thể chọn một network interface có sẵn, đang rảnh, với device index là 0, nhưng điều này giới hạn Auto Scaling group của bạn ở **một** instance.
   3. **Description**: (Tùy chọn) Nhập tên mô tả.
   4. **Subnet**: Giữ thiết lập mặc định **Don't include in launch template**.

      Nếu AMI chỉ định subnet cho network interface, điều này sẽ gây lỗi. Chúng tôi khuyên tắt **Auto Scaling guidance** như một cách xử lý tạm. Sau khi thay đổi này, bạn sẽ không nhận thông báo lỗi. Tuy nhiên, bất kể subnet được chỉ định ở đâu, thiết lập subnet của Auto Scaling group luôn được ưu tiên và không thể bị override.
   5. **Auto-assign public IP**: Thay đổi việc network interface có device index 0 có nhận địa chỉ IPv4 public hay không. Mặc định, instance trong default subnet nhận địa chỉ IPv4 public, còn instance trong nondefault subnet thì không. Chọn **Enable** hoặc **Disable** để override thiết lập mặc định của subnet.
   6. **Security groups**: Chọn một hoặc nhiều security group cho network interface. Mỗi security group phải được cấu hình cho VPC mà Auto Scaling group sẽ launch instance vào. Để biết thêm, xem [Amazon EC2 security groups for Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-security-groups.html) trong *Amazon EC2 User Guide*.
   7. **Delete on termination**: Chọn **Yes** để xóa network interface khi instance bị terminate, hoặc **No** để giữ network interface.
   8. **Elastic Fabric Adapter**: Để hỗ trợ các trường hợp tính toán hiệu năng cao (HPC) và machine learning, chuyển network interface thành network interface Elastic Fabric Adapter. Để biết thêm, xem [Elastic Fabric Adapter](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/efa.html) trong *Amazon EC2 User Guide*.
   9. **Network card index**: Chọn **0** để attach network interface chính vào network card có device index 0. Nếu tùy chọn này không có, giữ giá trị mặc định **Don't include in launch template**. Việc attach network interface vào một network card cụ thể chỉ có với các instance type được hỗ trợ. Để biết thêm, xem [Network cards](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html#network-cards) trong *Amazon EC2 User Guide*.
   10. **ENA Express**: Với các instance type hỗ trợ ENA Express, chọn **Enable** để bật ENA Express hoặc **Disable** để tắt. Để biết thêm, xem [Improve network performance with ENA Express on Linux instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ena-express.html) trong *Amazon EC2 User Guide*.
   11. **ENA Express UDP**: Nếu bạn bật **ENA Express**, bạn có thể tùy chọn dùng nó cho traffic UDP. Chọn **Enable** để bật ENA Express UDP hoặc **Disable** để tắt.
3. Để thêm network interface phụ, chọn **Add network interface**.

**💡 Giải thích thêm**

Những điểm dễ vấp theo trang này:

| Tình huống | Hệ quả |
|---|---|
| Đặt security group trong network interface | Không được đặt thêm ở phần **Security groups** của template |
| Dùng network interface **có sẵn** (thay vì **New interface**) | Group chỉ launch được **1** instance; phải tạo group bằng CLI/SDK, chỉ định 1 AZ, không chỉ định subnet ID |
| Nhiều hơn một network interface | Không auto-assign IPv4 public được |
| Subnet trong launch template / AMI | Subnet của Auto Scaling group luôn thắng |

---

## 3. Sửa cấu hình storage (console)

**📘 Theo docs AWS**

Bạn có thể sửa cấu hình storage cho instance được launch từ AMI Amazon EBS-backed hoặc AMI instance store-backed. Bạn cũng có thể chỉ định thêm EBS volume để attach vào instance. AMI gồm một hoặc nhiều volume storage, trong đó có root volume (**Volume 1 (AMI Root)**).

**Để sửa cấu hình storage**

1. Trong **Configure storage**, sửa kích thước hoặc loại volume.

   Nếu giá trị kích thước volume bạn chỉ định nằm ngoài giới hạn của loại volume, hoặc nhỏ hơn kích thước snapshot, một thông báo lỗi sẽ hiện ra. Để giúp bạn xử lý, thông báo này cho biết giá trị tối thiểu hoặc tối đa mà field chấp nhận.

   Chỉ các volume gắn với AMI Amazon EBS-backed mới hiển thị. Để hiển thị thông tin cấu hình storage của instance launch từ AMI instance store-backed, chọn **Show details** từ phần **Instance store volumes**.

   Để chỉ định mọi tham số của EBS volume, chuyển sang chế độ xem **Advanced** ở góc trên bên phải.

2. Với các tùy chọn nâng cao, mở rộng volume bạn muốn sửa và cấu hình volume như sau:
   1. **Storage type**: Loại volume (EBS hoặc ephemeral) để gắn với instance. Loại volume instance store (ephemeral) chỉ có nếu bạn chọn instance type hỗ trợ nó. Để biết thêm, xem [Amazon EBS volumes](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-volumes.html) trong *Amazon EBS User Guide* và [Amazon EC2 instance store](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/InstanceStorage.html) trong *Amazon EC2 User Guide*.
   2. **Device name**: Chọn từ danh sách device name có sẵn cho volume.
   3. **Snapshot**: Chọn snapshot để tạo volume từ đó. Bạn có thể tìm các snapshot shared và public có sẵn bằng cách gõ text vào field **Snapshot**.
   4. **Size (GiB)**: Với EBS volume, bạn có thể chỉ định kích thước storage. Nếu bạn đã chọn AMI và instance đủ điều kiện free tier, lưu ý rằng để nằm trong free tier, tổng storage phải dưới 30 GiB. Để biết thêm, xem [Constraints on the size and configuration of an EBS volume](https://docs.aws.amazon.com/ebs/latest/userguide/volume_constraints.html) trong *Amazon EBS User Guide*.
   5. **Volume type**: Với EBS volume, chọn loại volume. Để biết thêm, xem [Amazon EBS volume types](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-volume-types.html) trong *Amazon EBS User Guide*.
   6. **IOPS**: Nếu bạn đã chọn loại volume Provisioned IOPS SSD (`io1` và `io2`) hoặc General Purpose SSD (`gp3`), bạn có thể nhập số thao tác I/O mỗi giây (IOPS) mà volume hỗ trợ. Field này bắt buộc với volume io1, io2 và gp3. Nó không được hỗ trợ cho volume gp2, st1, sc1 hoặc standard.
   7. **Delete on termination**: Với EBS volume, chọn **Yes** để xóa volume khi instance bị terminate, hoặc **No** để giữ volume.
   8. **Encrypted**: Nếu instance type hỗ trợ EBS encryption, bạn có thể chọn **Yes** để bật mã hóa cho volume. Nếu bạn đã bật encryption by default ở Region này, mã hóa sẽ được bật sẵn cho bạn. Để biết thêm, xem [Amazon EBS encryption](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-encryption.html) và [Enable Amazon EBS encryption by default](https://docs.aws.amazon.com/ebs/latest/userguide/encryption-by-default.html) trong *Amazon EBS User Guide*.

      Tác động mặc định của việc đặt tham số này thay đổi theo nguồn của volume, như mô tả trong bảng sau. Trong mọi trường hợp, bạn phải có quyền dùng AWS KMS key được chỉ định.

      **Kết quả mã hóa**

      | Nếu tham số `Encrypted` đặt là… | Và nguồn của volume là… | Thì trạng thái mã hóa mặc định là… | Ghi chú |
      |---|---|---|---|
      | No | Volume mới (rỗng) | Không mã hóa* | N/A |
      | No | Snapshot không mã hóa mà bạn sở hữu | Không mã hóa* | N/A |
      | No | Snapshot đã mã hóa mà bạn sở hữu | Mã hóa bằng cùng key | N/A |
      | No | Snapshot không mã hóa được share với bạn | Không mã hóa* | N/A |
      | No | Snapshot đã mã hóa được share với bạn | Mã hóa bằng default KMS key | N/A |
      | Yes | Volume mới | Mã hóa bằng default KMS key | Để dùng KMS key không mặc định, chỉ định giá trị cho tham số **KMS key**. |
      | Yes | Snapshot không mã hóa mà bạn sở hữu | Mã hóa bằng default KMS key | (như trên) |
      | Yes | Snapshot đã mã hóa mà bạn sở hữu | Mã hóa bằng cùng key | (như trên) |
      | Yes | Snapshot không mã hóa được share với bạn | Mã hóa bằng default KMS key | (như trên) |
      | Yes | Snapshot đã mã hóa được share với bạn | Mã hóa bằng default KMS key | (như trên) |

      \* Nếu encryption by default đang bật, mọi volume mới tạo (dù tham số **Encrypted** có đặt là **Yes** hay không) đều được mã hóa bằng default KMS key. Nếu bạn đặt cả hai tham số **Encrypted** và **KMS key**, bạn có thể chỉ định một KMS key không mặc định.

   9. **KMS key**: Nếu bạn chọn **Yes** cho **Encrypted**, bạn phải chọn một customer managed key để mã hóa volume. Nếu bạn đã bật encryption by default ở Region này, default customer managed key sẽ được chọn sẵn. Bạn có thể chọn key khác hoặc chỉ định ARN của bất kỳ customer managed key nào bạn đã tạo trước đó bằng AWS Key Management Service.
3. Để chỉ định thêm volume attach vào các instance được launch bởi launch template này, chọn **Add new volume**.

**💡 Giải thích thêm**

Đọc bảng mã hóa theo quy tắc rút ra từ chính bảng:

- Snapshot **đã mã hóa mà bạn sở hữu** → luôn giữ **cùng key**, dù `Encrypted` là Yes hay No.
- Snapshot **đã mã hóa được share** → luôn mã hóa lại bằng **default KMS key**.
- Các trường hợp còn lại: `Encrypted = No` → không mã hóa (trừ khi bật encryption by default); `Encrypted = Yes` → default KMS key (hoặc key bạn chọn ở **KMS key**).

---

## 4. Tạo launch template từ một instance có sẵn (console)

**📘 Theo docs AWS**

**Để tạo launch template từ một instance có sẵn**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong navigation pane, dưới **Instances**, chọn **Instances**.
3. Chọn instance và chọn **Actions**, **Image and templates**, **Create template from instance**.
4. Nhập tên và mô tả.
5. Dưới **Auto Scaling guidance**, tick check box.
6. Điều chỉnh các thiết lập khi cần, rồi chọn **Create launch template**.
7. Để tạo Auto Scaling group, chọn **Create Auto Scaling group** từ trang xác nhận.

---

## 5. Tài nguyên liên quan

**📘 Theo docs AWS**

Chúng tôi cung cấp một vài đoạn template JSON và YAML để bạn hiểu cách khai báo launch template trong CloudFormation stack template. Để biết thêm, xem các phần [AWS::EC2::LaunchTemplate](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-launchtemplate.html) và [Create launch templates with CloudFormation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/quickref-ec2-launch-templates.html) trong *AWS CloudFormation User Guide*.

Để biết thêm về launch template, xem [Launching an instance from a launch template](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-launch-templates.html) trong *Amazon EC2 User Guide*.

---

## 6. Giới hạn

**📘 Theo docs AWS**

- Mặc dù bạn có thể chỉ định subnet trong launch template, việc này không cần thiết nếu bạn chỉ dùng launch template để tạo Auto Scaling group. Bạn **không thể** chỉ định subnet cho Auto Scaling group bằng cách chỉ định subnet trong launch template. Subnet của Auto Scaling group được lấy từ định nghĩa tài nguyên của chính Auto Scaling group.
- Với các giới hạn khác về network interface do người dùng định nghĩa, xem [Thay đổi thiết lập network interface mặc định (console)](#2-thay-đổi-thiết-lập-network-interface-mặc-định-console).
