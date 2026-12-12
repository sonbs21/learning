# Mutual TLS authentication trong ALB

> Nguồn: [Mutual authentication with TLS in Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/mutual-authentication.html)

- **Mutual TLS (mTLS)** là biến thể của TLS. TLS truyền thống chỉ yêu cầu **server** chứng minh danh tính với client. Với mutual TLS, load balancer thương lượng **xác thực hai chiều** giữa client và server trong quá trình thương lượng TLS. Dùng mTLS với ALB giúp đơn giản hóa quản lý xác thực và giảm tải cho ứng dụng.
- Load balancer quản lý **xác thực client**, đảm bảo chỉ client tin cậy giao tiếp với backend. Nó xác thực client bằng certificate từ **CA bên thứ ba** hoặc **AWS Private Certificate Authority (PCA)**, tùy chọn có **kiểm tra thu hồi (revocation)**. Thông tin client certificate được chuyển tới backend qua **HTTP header**, ứng dụng dùng để phân quyền.

ALB có hai tùy chọn xác minh client certificate X.509v3:
- **Mutual TLS passthrough:** load balancer gửi **toàn bộ chuỗi client certificate** tới target **mà không xác minh**. Target nên tự xác minh chuỗi certificate; bạn hiện thực logic xác thực/phân quyền trong ứng dụng.
- **Mutual TLS verify:** load balancer tự thực hiện **xác thực client certificate X.509** khi thương lượng kết nối TLS.

Dùng passthrough: chỉ cần cấu hình listener **chấp nhận certificate từ client**. Dùng verify: xem [Cấu hình mutual TLS](02-configure-mtls.md).

## Trước khi cấu hình mutual TLS

- **Quota:** ALB có giới hạn về số **trust store**, **CA certificate** và **certificate revocation list** trong account. Xem [Quota](../../07-quotas.md).
- **Yêu cầu certificate:**
  - Certificate: **X.509v3**
  - Public key: **RSA 2K–8K** hoặc **ECDSA** secp256r1, secp384r1, secp521r1
  - Thuật toán chữ ký: SHA256/384/512 với RSA; SHA256/384/512 với EC; hash SHA256/384/512 với RSASSA-PSS với MGF1
- **CA certificate bundle:** ALB upload mỗi CA certificate bundle **theo lô (batch)**; **không** hỗ trợ upload từng certificate riêng. Cần thêm certificate mới → upload lại **file bundle**. Thay bundle bằng API [ModifyTrustStore](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/API_ModifyTrustStore.html).
- **Thứ tự certificate ở passthrough:** ALB chèn header trình chuỗi certificate của client cho target, theo thứ tự **từ leaf tới root**.
- **Session resumption:** **không hỗ trợ** khi dùng mTLS passthrough hoặc verify.
- **HTTP header:** ALB dùng các header **`X-Amzn-Mtls`** để gửi thông tin certificate. Xem [HTTP header và mutual TLS](#http-header-và-mutual-tls).
- **File CA certificate** phải:
  - Dùng định dạng **PEM** (Privacy Enhanced Mail).
  - Nội dung certificate nằm giữa `-----BEGIN CERTIFICATE-----` và `-----END CERTIFICATE-----`.
  - Comment phải bắt đầu bằng `#` và **không chứa** ký tự `-`.
  - **Không có dòng trống**.

Ví dụ certificate **không được chấp nhận** (có dòng trống và phần text mô tả):

```
# comments

Certificate:
    Data:
        Version: 3 (0x2)
        Serial Number: 01
    Signature Algorithm: ecdsa-with-SHA384
        Issuer: C=US, O=EXAMPLE, OU=EXAMPLE, CN=EXAMPLE
        Validity
            Not Before: Jan 11 23:57:57 2024 GMT
            Not After : Jan 10 00:57:57 2029 GMT
        Subject: C=US, O=EXAMPLE, OU=EXAMPLE, CN=EXAMPLE
        Subject Public Key Info:
            Public Key Algorithm: id-ecPublicKey
                Public-Key: (384 bit)
                pub: 
                    00:01:02:03:04:05:06:07:08
                ASN1 OID: secp384r1
                NIST CURVE: P-384
        X509v3 extensions:
            X509v3 Key Usage: critical
                Digital Signature, Key Encipherment, Certificate Sign, CRL Sign
            X509v3 Basic Constraints: critical
                CA:TRUE
            X509v3 Subject Key Identifier: 
                00:01:02:03:04:05:06:07:08
            X509v3 Subject Alternative Name: 
                URI:EXAMPLE.COM
    Signature Algorithm: ecdsa-with-SHA384
         00:01:02:03:04:05:06:07:08
-----BEGIN CERTIFICATE-----
Base64–encoded certificate
-----END CERTIFICATE-----
```

Ví dụ **hợp lệ** — một certificate (PEM):

```
# comments
-----BEGIN CERTIFICATE-----
Base64–encoded certificate
-----END CERTIFICATE-----
```

Ví dụ **hợp lệ** — nhiều certificate (PEM):

```
# comments
-----BEGIN CERTIFICATE-----
Base64–encoded certificate
-----END CERTIFICATE-----
# comments
-----BEGIN CERTIFICATE-----
Base64–encoded certificate
-----END CERTIFICATE-----
-----BEGIN CERTIFICATE-----
Base64–encoded certificate
-----END CERTIFICATE-----
```

## HTTP header và mutual TLS

ALB dùng các header `X-Amzn-Mtls` khác nhau tùy mode passthrough hay verify. Các HTTP header khác: xem [X-Forwarded header](../11-x-forwarded-headers.md).

### Header ở mode passthrough

**`X-Amzn-Mtls-Clientcert`** — chứa **toàn bộ chuỗi client certificate** đã trình trong kết nối, định dạng PEM **URL-encode**, với `+=/` là ký tự an toàn:

```
X-Amzn-Mtls-Clientcert: -----BEGIN%20CERTIFICATE-----%0AMIID<...reduced...>do0g%3D%3D%0A-----END%20CERTIFICATE-----%0A-----BEGIN%20CERTIFICATE-----%0AMIID1<...reduced...>3eZlyKA%3D%3D%0A-----END%20CERTIFICATE-----%0A
```

### Header ở mode verify

| Header | Nội dung | Ví dụ |
|---|---|---|
| `X-Amzn-Mtls-Clientcert-Serial-Number` | Serial number của leaf certificate (hex) | `03A5B1` |
| `X-Amzn-Mtls-Clientcert-Issuer` | DN của issuer (chuỗi RFC2253) | `CN=rootcamtls.com,OU=rootCA,O=mTLS,L=Seattle,ST=Washington,C=US` |
| `X-Amzn-Mtls-Clientcert-Subject` | DN của subject (chuỗi RFC2253) | `CN=client_.com,OU=client-3,O=mTLS,ST=Washington,C=US` |
| `X-Amzn-Mtls-Clientcert-Validity` | `notBefore` và `notAfter` (ISO8601) | `NotBefore=2023-09-21T01:50:17Z;NotAfter=2024-09-20T01:50:17Z` |
| `X-Amzn-Mtls-Clientcert-Leaf` | Leaf certificate dạng PEM URL-encode (`+=/` an toàn) | `-----BEGIN%20CERTIFICATE-----%0AMIIG<...reduced...>NmrUlw%0A-----END%20CERTIFICATE-----%0A` |

## Advertise CA subject name

- Quảng bá **CA subject name** giúp client biết certificate nào sẽ được chấp nhận trong xác thực mTLS.
- Khi bật **Advertise CA subject names**, ALB quảng bá danh sách **subject name của các CA** mà nó tin cậy, dựa trên trust store đã gắn.
- Trong TLS handshake, khi yêu cầu client certificate, ALB đưa danh sách **CA Distinguished Name (DN)** tin cậy vào thông điệp **Certificate Request**. Client chọn được certificate hợp lệ khớp CA đã quảng bá → giảm lỗi kết nối.
- Bật được trên listener mới và listener có sẵn. Xem [Thêm HTTPS listener](../05-create-https-listener.md).

## Connection log

ELB cung cấp **connection log** ghi các thuộc tính của request gửi tới ALB: IP và port client, **thông tin client certificate**, kết quả kết nối, TLS cipher đang dùng. Dùng để xem xét mẫu request và xu hướng. Xem [Connection log](../../05-monitoring/04-connection-logs/01-connection-logs.md).
