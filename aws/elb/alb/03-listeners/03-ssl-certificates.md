# SSL certificate cho ALB

> Nguồn: [SSL certificates for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/https-listener-certificates.html)

- Khi tạo **secure listener**, phải triển khai **ít nhất một certificate** trên load balancer. Load balancer cần **certificate X.509** (SSL/TLS server certificate).
- **Certificate** là dạng định danh số do **certificate authority (CA)** cấp. Nó chứa thông tin định danh, thời hạn hiệu lực, public key, serial number và chữ ký số của bên cấp.
- Khi tạo certificate, phải chỉ định **domain name**. Domain trên certificate phải **khớp hostname mà client yêu cầu**, để client xác minh certificate trong TLS handshake. Không khớp → client không xác minh được → **kết nối thất bại**. Load balancer **không** phục vụ traffic không mã hóa.

**Quy tắc domain name:**
- Phải chỉ định **FQDN**, như `www.example.com`, hoặc **apex domain** như `example.com`.
- Có thể dùng dấu sao `*` làm **wildcard** để bảo vệ nhiều tên site trong cùng domain. Dấu `*` phải ở **vị trí trái nhất** và chỉ bảo vệ **một cấp subdomain**. Ví dụ `*.example.com` bảo vệ `corp.example.com`, `images.example.com`, nhưng **không** bảo vệ `test.login.example.com`.
- `*.example.com` chỉ bảo vệ **subdomain** của `example.com`, **không** bảo vệ apex domain `example.com`.
- Tên wildcard xuất hiện trong trường **Subject** và extension **Subject Alternative Name** của certificate.
- Xem [Request a public certificate](https://docs.aws.amazon.com/acm/latest/userguide/acm-public-certificates.html).

**Khuyến nghị** tạo certificate bằng [AWS Certificate Manager (ACM)](https://aws.amazon.com/certificate-manager/). ACM hỗ trợ certificate **RSA 2048, 3072, 4096 bit**, và **mọi certificate ECDSA**. ACM tích hợp với ELB để triển khai certificate lên load balancer. Xem [AWS Certificate Manager User Guide](https://docs.aws.amazon.com/acm/latest/userguide/).

Hoặc: dùng công cụ SSL/TLS tạo **CSR**, nhờ CA ký để có certificate, rồi **import vào ACM** hoặc **upload lên IAM**. Xem [Importing certificates](https://docs.aws.amazon.com/acm/latest/userguide/import-certificate.html) và [Working with server certificates](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_server-certs.html).

## Default certificate

- Khi tạo HTTPS listener, phải chỉ định **đúng một certificate** — gọi là **default certificate**. Có thể thay nó sau. Xem [Thay default certificate](06-update-https-listener.md#thay-default-certificate).
- Nếu có thêm certificate trong [certificate list](#certificate-list), default certificate **chỉ được dùng** khi client kết nối **không dùng SNI** (Server Name Indication) để chỉ định hostname, hoặc khi **không có certificate nào** trong list có CN/SAN khớp hostname đó.
- Khi có một hoặc nhiều certificate khớp, load balancer **chỉ chọn trong số certificate khớp**. Nếu không cái nào tương thích với client, handshake **thất bại** — load balancer **không** quay lại dùng default certificate.
- Nếu không có thêm certificate nhưng cần host nhiều ứng dụng secure qua một load balancer, dùng **wildcard certificate** hoặc thêm **SAN** cho từng domain vào certificate.

## Certificate list

- Sau khi tạo HTTPS listener, có thể thêm certificate vào **certificate list**. Nếu tạo listener bằng Console, default certificate **được thêm sẵn** vào list; nếu không, list **rỗng**.
- Certificate list cho phép load balancer hỗ trợ **nhiều domain trên cùng port**, mỗi domain một certificate riêng. Xem [Thêm certificate vào certificate list](06-update-https-listener.md#thêm-certificate-vào-certificate-list).

> **Lưu ý:** Default certificate chỉ tham gia **lựa chọn SNI** nếu được thêm **tường minh** vào certificate list bằng API [AddListenerCertificates](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/API_AddListenerCertificates.html). Nếu không, nó được dùng như mô tả ở mục [Default certificate](#default-certificate).

Load balancer dùng **thuật toán chọn certificate thông minh** có hỗ trợ SNI:
- Hostname khớp **một** certificate trong list → chọn certificate đó.
- Hostname khớp **nhiều** certificate → chọn certificate **tốt nhất mà client hỗ trợ**, theo các tiêu chí theo thứ tự:
  1. Thuật toán public key (ưu tiên **ECDSA** hơn RSA)
  2. Hạn dùng (ưu tiên **chưa hết hạn**)
  3. Thuật toán hash (ưu tiên **SHA** hơn MD5; nhiều SHA thì ưu tiên số SHA **cao nhất**)
  4. Độ dài key (ưu tiên **dài nhất**)
  5. Thời hạn hiệu lực

Access log ghi lại **hostname client chỉ định** và **certificate trình cho client**. Xem [Access log](../05-monitoring/03-access-logs/01-access-logs.md).

## Gia hạn certificate

- Mỗi certificate có **thời hạn hiệu lực**. Phải **gia hạn hoặc thay** mọi certificate của load balancer — cả default certificate lẫn certificate trong list — **trước khi hết hạn**.
- Gia hạn/thay certificate **không ảnh hưởng** request đang xử lý (đã tới node load balancer và đang chờ định tuyến tới target khỏe). Sau khi gia hạn, request mới dùng certificate đã gia hạn; sau khi thay, request mới dùng certificate mới.

Cách quản lý:
- Certificate do **ACM cấp** và triển khai trên load balancer có thể được **gia hạn tự động** — ACM thử gia hạn trước khi hết hạn. Xem [Managed renewal](https://docs.aws.amazon.com/acm/latest/userguide/managed-renewal.html).
- Certificate **import vào ACM** → bạn phải **tự theo dõi** ngày hết hạn và gia hạn. Xem [Importing certificates](https://docs.aws.amazon.com/acm/latest/userguide/import-certificate.html).
- Certificate **import vào IAM** → phải tạo certificate mới, import vào ACM hoặc IAM, thêm vào load balancer, rồi **gỡ certificate hết hạn**.
