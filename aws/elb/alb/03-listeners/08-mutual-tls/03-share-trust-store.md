# Share trust store của ELB cho ALB

> Nguồn: [Share your Elastic Load Balancing trust store for Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/trust-store-sharing.html)

- ELB tích hợp với **AWS Resource Access Manager (AWS RAM)** để **share trust store** an toàn giữa các AWS account, trong organization hoặc OU. Có nhiều account → tạo trust store **một lần**, dùng AWS RAM cho account khác dùng. Nếu account được AWS Organizations quản lý, có thể share với mọi account trong organization hoặc chỉ các account trong OU chỉ định.
- Với AWS RAM, bạn share resource mình sở hữu bằng cách tạo **resource share** — chỉ định resource cần share và **consumer** được share. Account sở hữu trust store (**owner**) share cho account khác (**consumer**). Consumer gắn trust store được share vào listener ALB của họ **giống như** trust store trong account mình.

Owner có thể share trust store với:
- Account AWS cụ thể, trong hoặc ngoài organization
- Một OU trong organization
- Toàn bộ organization

## Điều kiện tiên quyết

- Phải tạo **resource share** bằng AWS RAM. Xem [Create a resource share](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-create).
- Phải **sở hữu** trust store trong account. **Không share lại** được trust store được share cho bạn.
- Để share với organization hoặc OU, phải **bật sharing với AWS Organizations**. Xem [Enable Sharing with AWS Organizations](https://docs.aws.amazon.com/ram/latest/userguide/getting-started-sharing.html#getting-started-sharing-orgs).

## Quyền với trust store được share

### Owner
- Tạo trust store.
- Dùng trust store với load balancer trong cùng account.
- Share trust store với account khác hoặc AWS Organizations.
- Ngừng share với bất kỳ account hoặc AWS Organizations nào.
- **Không ngăn được** load balancer trong cùng account dùng trust store.
- Liệt kê mọi ALB đang dùng trust store được share.
- Xóa trust store nếu **không còn liên kết nào**.
- Xóa liên kết với trust store được share.
- Nhận **CloudTrail log** khi trust store được share được dùng.

### Consumer
- Xem trust store được share.
- Tạo/sửa listener dùng trust store trong cùng account.
- Tạo/sửa listener dùng trust store được share.
- **Không** tạo được listener dùng trust store **không còn được share**.
- **Không** sửa được trust store được share.
- Xem ARN của trust store được share khi nó gắn với listener.
- Nhận CloudTrail log khi tạo/sửa listener dùng trust store được share.

### Managed permission

Khi share trust store, resource share dùng **managed permission** để kiểm soát hành động consumer được làm. Dùng managed permission mặc định **`AWSRAMPermissionElasticLoadBalancingTrustStore`** (gồm mọi quyền), hoặc tạo customer managed permission riêng. Các quyền `DescribeTrustStores`, `DescribeTrustStoreRevocations`, `DescribeTrustStoreAssociations` **luôn bật** và không gỡ được.

| Quyền | Cho phép |
|---|---|
| `elasticloadbalancing:CreateListener` | Gắn trust store được share vào **listener mới**. |
| `elasticloadbalancing:ModifyListener` | Gắn trust store được share vào **listener có sẵn**. |
| `elasticloadbalancing:GetTrustStoreCaCertificatesBundle` | Tải CA certificate bundle của trust store được share. |
| `elasticloadbalancing:GetTrustStoreRevocationContent` | Tải file revocation của trust store được share. |
| `elasticloadbalancing:DescribeTrustStores` (mặc định) | Liệt kê mọi trust store sở hữu và được share cho account. |
| `elasticloadbalancing:DescribeTrustStoreRevocations` (mặc định) | Liệt kê mọi revocation content của một trust store ARN. |
| `elasticloadbalancing:DescribeTrustStoreAssociations` (mặc định) | Liệt kê mọi resource trong account consumer gắn với trust store được share. |

## Share trust store

- Để share, thêm trust store vào **resource share** (resource AWS RAM chỉ định resource, consumer và hành động được phép). Khi share bằng Amazon EC2 console, bạn thêm vào resource share **có sẵn**; muốn dùng resource share mới, tạo trước bằng [AWS RAM console](https://console.aws.amazon.com/ram).
- Share trust store cho account khác → các account đó **gắn được listener ALB** của họ với trust store trong account bạn.
- Nếu thuộc organization và đã bật sharing trong organization, consumer trong organization **tự động được truy cập**. Nếu không, consumer nhận **lời mời** tham gia resource share và được truy cập sau khi chấp nhận.

**Bằng Amazon EC2 console:**
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Trust Stores**.
3. Chọn tên trust store để mở trang chi tiết.
4. Ở tab **Sharing**, chọn **Share trust store**.
5. Ở **Resource shares**, chọn resource share sẽ share trust store.
6. (Tùy chọn) Cần resource share mới → chọn link **Create a resource share in RAM console**.
7. Chọn **Share trust store**.

**Bằng AWS RAM console:** xem [Creating a Resource Share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing-create.html).

**Bằng AWS CLI:** dùng lệnh [`create-resource-share`](https://docs.aws.amazon.com/cli/latest/reference/ram/create-resource-share.html).

## Ngừng share trust store

- Để ngừng share, **gỡ trust store khỏi resource share**. Liên kết hiện có **vẫn giữ**, nhưng **không cho tạo liên kết mới** tới trust store đã ngừng share.
- Khi owner hoặc consumer xóa một liên kết, nó bị xóa **ở cả hai account**.
- Consumer muốn rời resource share phải nhờ **owner** gỡ account của mình.

**Xóa liên kết:**
- Owner có thể **cưỡng chế xóa** liên kết trust store hiện có bằng [DeleteTrustStoreAssociation](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/API_DeleteSharedTrustStoreAssociation.html).
- Khi liên kết bị xóa, mọi listener dùng trust store **không xác minh được client certificate** và sẽ **thất bại TLS handshake**.

**Bằng Amazon EC2 console:**
1. Mở Amazon EC2 console, ở **Load Balancing** chọn **Trust Stores**.
2. Chọn tên trust store.
3. Ở tab **Sharing**, mục **Resource sharing**, chọn resource share cần ngừng.
4. Chọn **Remove**.

**Bằng AWS RAM console:** xem [Updating a Resource Share](https://docs.aws.amazon.com/ram/latest/userguide/working-with-sharing-update.html).

**Bằng AWS CLI:** dùng lệnh [`disassociate-resource-share`](https://docs.aws.amazon.com/cli/latest/reference/ram/disassociate-resource-share.html).

## Tính phí

Trust store được share bị tính **cùng mức phí** trust store tiêu chuẩn, **theo giờ**, **cho mỗi liên kết trust store với một ALB**. Xem [Elastic Load Balancing pricing](https://aws.amazon.com/elasticloadbalancing/pricing/).
