# Security policy cho ALB

> Nguồn: [Security policies for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/describe-ssl-policies.html)

- ELB dùng một cấu hình thương lượng SSL gọi là **security policy** để thương lượng kết nối SSL giữa client và load balancer.
- Security policy là tổ hợp **protocol** và **cipher**. Protocol thiết lập kết nối an toàn và giữ dữ liệu client↔load balancer riêng tư. Cipher là thuật toán mã hóa dùng key để tạo thông điệp mã hóa.
- Khi thương lượng, client và load balancer trình danh sách cipher và protocol hỗ trợ **theo thứ tự ưu tiên**. Mặc định, cipher **đầu tiên trong danh sách của server** khớp với bất kỳ cipher nào của client được chọn.

> Ghi chú người dịch: trang gốc có các ma trận rất lớn (policy × protocol, policy × cipher, cipher × policy, key exchange group). Bài này gộp lại theo **nhóm policy có cùng cipher**; danh sách đầy đủ từng ô xem trang gốc hoặc dùng lệnh `describe-ssl-policies` bên dưới.

## Lưu ý

1. **Policy mặc định** của HTTPS listener (nếu không chỉ định khi tạo):
   - Tạo bằng **Console**: `ELBSecurityPolicy-TLS13-1-2-Res-PQ-2025-09`
   - Tạo bằng cách khác (**AWS CLI, CloudFormation, CDK**…): `ELBSecurityPolicy-2016-08`
2. **Log:** để xem phiên bản TLS (trường vị trí 5) và key exchange (trường vị trí 13), bật **connection log**. Xem [Connection log](../05-monitoring/04-connection-logs/01-connection-logs.md).
3. **Policy PQ:** policy có **PQ** trong tên cung cấp **hybrid post-quantum key exchange**, hỗ trợ cả key exchange cổ điển và **ML-KEM**. Các nhóm hybrid PQ hỗ trợ: `X25519MLKEM768`, `SecP256r1MLKEM768`, `SecP384r1MLKEM1024`. Client phải hỗ trợ ML-KEM để dùng hybrid PQ TLS. Hybrid PQ key exchange **chỉ có ở TLS 1.3**; client dùng policy PQ qua TLS 1.2 sẽ dùng key exchange cổ điển. Xem [Post-quantum cryptography](https://aws.amazon.com/security/post-quantum-cryptography/).
4. **Key exchange ở TLS 1.2 và 1.3:** ở TLS 1.2, key exchange là **một phần của cipher suite** — cipher bắt đầu bằng `ECDHE` dùng ECDH ephemeral; cipher không có prefix `ECDHE` (ví dụ `AES128-GCM-SHA256`) dùng **RSA key exchange**. Ở TLS 1.3, cipher suite **không chứa** key exchange — key exchange được thương lượng riêng từ các group mà policy cho phép.
5. **Policy PQ khuyến nghị:** `ELBSecurityPolicy-TLS13-1-2-Res-PQ-2025-09` hoặc `ELBSecurityPolicy-TLS13-1-2-Res-FIPS-PQ-2025-09` — hỗ trợ client hybrid PQ-TLS, client chỉ TLS 1.3 và client chỉ TLS 1.2, giảm gián đoạn trong giai đoạn chuyển sang PQC. Chuyển sang policy chặt hơn khi client có khả năng PQ-TLS.
6. **Policy RFC 9151:** giúp tuân thủ [RFC 9151](https://datatracker.ietf.org/doc/html/rfc9151) — yêu cầu TLS cho bộ **CNSA 1.0** của NSA Mỹ. Có hai loại: **strict** (tuân thủ đầy đủ) và **interop** (tên chứa `INTEROP`, chấp nhận cả cipher tuân thủ lẫn không tuân thủ trong giai đoạn chuyển đổi). Điểm bắt đầu khuyến nghị: `ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP4-FIPS-2023-07`. Giám sát bằng các trường `tls_protocol`, `tls_cipher`, `tls_keyexchange` của connection log.
7. **Policy CNSA 2.0:** hỗ trợ chuyển sang **CNSA 2.0**, yêu cầu **ML-KEM-1024** (FIPS 203) cho key exchange. Policy interop cung cấp ML-KEM-1024 và giữ thuật toán RFC 9151 làm dự phòng. Nếu listener chưa dùng policy RFC 9151, hãy chuyển sang policy RFC 9151 interop trước, kiểm tra client, rồi mới chuyển sang CNSA 2.0 interop.
8. **Policy TLS (`ELBSecurityPolicy-TLS-`):** dùng khi tiêu chuẩn yêu cầu **tắt một số phiên bản TLS**, hoặc để hỗ trợ client cũ cần cipher đã lỗi thời. Để xem phiên bản TLS của request, bật [access log](../05-monitoring/03-access-logs/01-access-logs.md).
9. **Giới hạn qua IAM/SCP:** có thể giới hạn policy được dùng trên các account và AWS Organizations bằng **condition key của ELB** trong IAM policy và SCP. Xem [How ELB works with IAM](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/security_iam_service-with-iam.html) và [SCPs](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html).
10. **Forward secrecy (FS):** policy **chỉ TLS 1.3** đều có FS. Policy mà **mọi cipher là ECDHE hoặc TLS 1.3** cũng có FS. Policy có cipher RSA key exchange **không** có FS cho các kết nối thương lượng cipher đó.
11. **Session resumption:** ALB hỗ trợ TLS resumption bằng **PSK** (TLS 1.3) và **session ID / session ticket** (TLS 1.2 trở xuống). Resumption chỉ hoạt động trên kết nối tới **cùng IP** của ALB. **Không** hỗ trợ 0-RTT data và extension `early_data`.
12. ALB **không hỗ trợ security policy tùy chỉnh**.
13. ALB chỉ hỗ trợ **SSL renegotiation cho kết nối tới target**.

## Kết nối backend

Bạn chỉ chọn security policy cho **kết nối front-end**. Policy cho kết nối backend phụ thuộc policy của listener:

| Policy của listener | Policy backend |
|---|---|
| CNSA 2.0 interop | `ELBSecurityPolicy-TLS13-1-2-CNSA2-INTEROP3-FIPS-PQ-2026-07` |
| RFC 9151 (kể cả interop) | `ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP4-FIPS-2023-07` |
| FIPS post-quantum | `ELBSecurityPolicy-TLS13-1-0-FIPS-PQ-2025-09` |
| FIPS | `ELBSecurityPolicy-TLS13-1-0-FIPS-2023-04` |
| Post-quantum | `ELBSecurityPolicy-TLS13-1-0-PQ-2025-09` |
| TLS 1.3 | `ELBSecurityPolicy-TLS13-1-0-2021-06` |
| Policy TLS khác | `ELBSecurityPolicy-2016-08` |

> **Lưu ý:** `ELBSecurityPolicy-TLS13-1-2-CNSA2-INTEROP3-FIPS-PQ-2026-07` **chỉ dùng cho backend**, không chọn được cho listener. Nó là `...RFC9151-INTEROP4-FIPS-2023-07` cộng thêm key exchange **ML-KEM-1024** (`MLKEM1024`). Target không hỗ trợ ML-KEM-1024 dùng `secp384r1`, `secp256r1` hoặc `secp521r1`.

## Ví dụ lệnh describe-ssl-policies

Lệnh [`describe-ssl-policies`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-ssl-policies.html) trả về protocol và cipher của từng policy (**không** trả về key exchange group).

Mô tả một policy:
```bash
aws elbv2 describe-ssl-policies \
    --names "ELBSecurityPolicy-TLS13-1-2-Res-2021-06"
```

Liệt kê policy có chuỗi chỉ định trong tên:
```bash
aws elbv2 describe-ssl-policies \
    --query "SslPolicies[?contains(Name,'FIPS')].Name"
```

Liệt kê policy hỗ trợ một protocol:
```bash
aws elbv2 describe-ssl-policies \
    --query "SslPolicies[?contains(SslProtocols,'TLSv1.3')].Name"
```

Liệt kê policy hỗ trợ một cipher:
```bash
aws elbv2 describe-ssl-policies \
    --query "SslPolicies[?Ciphers[?contains(Name,'TLS_AES_128_GCM_SHA256')]].Name"
```

Liệt kê policy **không** hỗ trợ một cipher:
```bash
aws elbv2 describe-ssl-policies \
    --query 'SslPolicies[?length(Ciphers[?starts_with(Name,`AES128-GCM-SHA256`)]) == `0`].Name'
```

## Bảng cipher tham chiếu

| Cipher (OpenSSL / IANA) | Suite ID | Key exchange |
|---|---|---|
| TLS_AES_128_GCM_SHA256 | 1301 | Thương lượng riêng (TLS 1.3) |
| TLS_AES_256_GCM_SHA384 | 1302 | Thương lượng riêng (TLS 1.3) |
| TLS_CHACHA20_POLY1305_SHA256 | 1303 | Thương lượng riêng (TLS 1.3) |
| ECDHE-ECDSA-AES128-GCM-SHA256 | c02b | ECDHE |
| ECDHE-RSA-AES128-GCM-SHA256 | c02f | ECDHE |
| ECDHE-ECDSA-AES128-SHA256 | c023 | ECDHE |
| ECDHE-RSA-AES128-SHA256 | c027 | ECDHE |
| ECDHE-ECDSA-AES128-SHA | c009 | ECDHE |
| ECDHE-RSA-AES128-SHA | c013 | ECDHE |
| ECDHE-ECDSA-AES256-GCM-SHA384 | c02c | ECDHE |
| ECDHE-RSA-AES256-GCM-SHA384 | c030 | ECDHE |
| ECDHE-ECDSA-AES256-SHA384 | c024 | ECDHE |
| ECDHE-RSA-AES256-SHA384 | c028 | ECDHE |
| ECDHE-ECDSA-AES256-SHA | c00a | ECDHE |
| ECDHE-RSA-AES256-SHA | c014 | ECDHE |
| AES128-GCM-SHA256 | 9c | RSA |
| AES128-SHA256 | 3c | RSA |
| AES128-SHA | 2f | RSA |
| AES256-GCM-SHA384 | 9d | RSA |
| AES256-SHA256 | 3d | RSA |
| AES256-SHA | 35 | RSA |

Để gọn, các bảng dưới dùng ký hiệu nhóm cipher:
- **T3** = 3 cipher TLS 1.3 (`TLS_AES_128_GCM_SHA256`, `TLS_AES_256_GCM_SHA384`, `TLS_CHACHA20_POLY1305_SHA256`). **T3F** = 2 cipher TLS 1.3 không có ChaCha20 (dùng cho FIPS).
- **E-GCM** = 4 cipher ECDHE-GCM (ECDSA/RSA × AES128-GCM-SHA256/AES256-GCM-SHA384).
- **E-SHA2** = 4 cipher ECDHE-SHA256/SHA384 không GCM (ECDSA/RSA × AES128-SHA256/AES256-SHA384).
- **E-SHA1** = 4 cipher ECDHE-SHA (ECDSA/RSA × AES128-SHA/AES256-SHA).
- **R-GCM-SHA2** = 4 cipher RSA: `AES128-GCM-SHA256`, `AES128-SHA256`, `AES256-GCM-SHA384`, `AES256-SHA256`. **R-SHA1** = `AES128-SHA`, `AES256-SHA`.

## TLS security policy

| Policy | TLS 1.3 | 1.2 | 1.1 | 1.0 | Cipher |
|---|---|---|---|---|---|
| ELBSecurityPolicy-TLS13-1-3-2021-06 / -TLS13-1-3-PQ-2025-09 | ✔ | | | | T3 |
| ELBSecurityPolicy-TLS13-1-2-2021-06 / -TLS13-1-2-PQ-2025-09 | ✔ | ✔ | | | T3 + E-GCM + E-SHA2 (11) |
| ELBSecurityPolicy-TLS13-1-2-Res-2021-06 / -TLS13-1-2-Res-PQ-2025-09 | ✔ | ✔ | | | T3 + E-GCM (7) |
| ELBSecurityPolicy-TLS13-1-2-Ext2-2021-06 / -Ext2-PQ-2025-09 | ✔ | ✔ | | | T3 + E-GCM + E-SHA2 + E-SHA1 + R-GCM-SHA2 + R-SHA1 (21) |
| ELBSecurityPolicy-TLS13-1-2-Ext1-2021-06 / -Ext1-PQ-2025-09 | ✔ | ✔ | | | T3 + E-GCM + E-SHA2 + R-GCM-SHA2 (15) |
| ELBSecurityPolicy-TLS13-1-1-2021-06 | ✔ | ✔ | ✔ | | như Ext2 (21) |
| ELBSecurityPolicy-TLS13-1-0-2021-06 / -TLS13-1-0-PQ-2025-09 | ✔ | ✔ | ✔ | ✔ | như Ext2 (21) |
| ELBSecurityPolicy-TLS-1-2-Ext-2018-06 | | ✔ | | | E-GCM + E-SHA2 + E-SHA1 + R-GCM-SHA2 + R-SHA1 (18) |
| ELBSecurityPolicy-TLS-1-2-2017-01 | | ✔ | | | E-GCM + E-SHA2 + R-GCM-SHA2 (12) |
| ELBSecurityPolicy-TLS-1-1-2017-01 | | ✔ | ✔ | | như TLS-1-2-Ext-2018-06 (18) |
| ELBSecurityPolicy-2016-08 | | ✔ | ✔ | ✔ | như TLS-1-2-Ext-2018-06 (18) |

**Key exchange group:**
- Policy TLS 1.3 **không PQ**: `x25519`, `secp256r1`, `secp384r1`, `secp521r1`.
- Policy TLS 1.3 **PQ**: `X25519MLKEM768`, `SecP256r1MLKEM768`, `SecP384r1MLKEM1024` + 4 group trên.
- Policy cũ (`TLS-1-2-Ext-2018-06`, `TLS-1-2-2017-01`, `TLS-1-1-2017-01`, `2016-08`): `secp256r1`, `secp384r1`, `secp521r1`.

## FIPS security policy

**FIPS** là tiêu chuẩn của Mỹ và Canada cho module mật mã — xem [FIPS](https://aws.amazon.com/compliance/fips/). Mọi policy FIPS dùng module **AWS-LC** đã được xác nhận FIPS — xem [NIST CMVP](https://csrc.nist.gov/projects/cryptographic-module-validation-program/certificate/4631).

> **Quan trọng:** `ELBSecurityPolicy-TLS13-1-1-FIPS-2023-04` và `ELBSecurityPolicy-TLS13-1-0-FIPS-2023-04` chỉ để **tương thích ngược**. Chúng dùng mật mã FIPS nhưng có thể **không tuân theo hướng dẫn TLS mới nhất của NIST**.

| Policy (mỗi dòng gồm bản `-FIPS-2023-04` và `-FIPS-PQ-2025-09`, trừ khi ghi khác) | TLS 1.3 | 1.2 | 1.1 | 1.0 | Cipher |
|---|---|---|---|---|---|
| ELBSecurityPolicy-TLS13-1-3-FIPS | ✔ | | | | T3F (2) |
| ELBSecurityPolicy-TLS13-1-2-FIPS | ✔ | ✔ | | | T3F + E-GCM + E-SHA2 (10) |
| ELBSecurityPolicy-TLS13-1-2-Res-FIPS | ✔ | ✔ | | | T3F + E-GCM (6) |
| ELBSecurityPolicy-TLS13-1-2-Ext2-FIPS | ✔ | ✔ | | | T3F + E-GCM + E-SHA2 + E-SHA1 + R-GCM-SHA2 + R-SHA1 (20) |
| ELBSecurityPolicy-TLS13-1-2-Ext1-FIPS | ✔ | ✔ | | | T3F + E-GCM + E-SHA2 + R-GCM-SHA2 (14) |
| ELBSecurityPolicy-TLS13-1-2-Ext0-FIPS | ✔ | ✔ | | | T3F + E-GCM + E-SHA2 + E-SHA1 (14) |
| ELBSecurityPolicy-TLS13-1-1-FIPS-2023-04 (chỉ bản này) | ✔ | ✔ | ✔ | | như Ext2 (20) |
| ELBSecurityPolicy-TLS13-1-0-FIPS | ✔ | ✔ | ✔ | ✔ | như Ext2 (20) |

**Key exchange group:**
- FIPS **không PQ**: `secp256r1`, `secp384r1`, `secp521r1` (**không có x25519**).
- FIPS **PQ**: `X25519MLKEM768`, `SecP256r1MLKEM768`, `SecP384r1MLKEM1024` + 3 group trên. PQ key exchange chỉ áp dụng cho kết nối TLS 1.3.

## RFC 9151 (CNSA 1.0) security policy

RFC 9151 định nghĩa yêu cầu TLS cho bộ CNSA 1.0 của NSA, cho TLS 1.2 và 1.3.
- **Strict:** thực thi đầy đủ yêu cầu cipher và signature scheme của RFC 9151 — dùng khi **mọi client** hỗ trợ RFC 9151.
- **Interop** (tên chứa `INTEROP`): hỗ trợ cả cipher/signature scheme tuân thủ và không tuân thủ, để chuyển đổi dần.

Khuyến nghị: `ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP4-FIPS-2023-07`.

> **Quan trọng:** Chọn policy RFC 9151 cho listener → load balancer dùng `...RFC9151-INTEROP4-FIPS-2023-07` cho **kết nối backend**. Load balancer **không đảm bảo** tuân thủ RFC 9151 cho kết nối đi ra (tới target và dịch vụ ngoài như IdP bên thứ ba). Bạn phải đảm bảo target và dịch vụ ngoài hỗ trợ protocol/cipher của policy backend, target có certificate và cipher tuân thủ RFC 9151 nếu cần tuân thủ chặt, và nâng cấp target chỉ hỗ trợ TLS 1.0/1.1 (các kết nối đó sẽ thất bại).

Mọi policy RFC 9151 dưới đây có hậu tố `-FIPS-2023-07`:

| Policy | TLS 1.3 | 1.2 | Cipher | Key exchange |
|---|---|---|---|---|
| ELBSecurityPolicy-TLS13-1-3-RFC9151 | ✔ | | `TLS_AES_256_GCM_SHA384` | secp384r1 |
| ELBSecurityPolicy-TLS13-1-2-RFC9151 | ✔ | ✔ | `TLS_AES_256_GCM_SHA384`, `ECDHE-ECDSA-AES256-GCM-SHA384`, `ECDHE-RSA-AES256-GCM-SHA384` | secp384r1 |
| ELBSecurityPolicy-TLS13-1-2-Ext0-RFC9151 | ✔ | ✔ | 3 cipher trên + `AES256-GCM-SHA384` | secp384r1 |
| ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP1 | ✔ | ✔ | T3F + E-GCM (6) | secp384r1, secp256r1, secp521r1 |
| ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP2 | ✔ | ✔ | INTEROP1 + E-SHA2 (10) | như trên |
| ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP3 | ✔ | ✔ | INTEROP2 + E-SHA1 (14) | như trên |
| ELBSecurityPolicy-TLS13-1-2-RFC9151-INTEROP4 | ✔ | ✔ | INTEROP3 + R-GCM-SHA2 + R-SHA1 (20) | như trên |

Policy RFC 9151 **không hỗ trợ** hybrid PQ key exchange group.

## CNSA 2.0 security policy

- **CNSA 2.0** là bộ thuật toán post-quantum NSA yêu cầu, bắt buộc **ML-KEM-1024** (FIPS 203) cho key exchange.
- Policy interop cung cấp ML-KEM-1024 và giữ thuật toán RFC 9151 (CNSA 1.0) làm dự phòng: client hỗ trợ PQ thương lượng ML-KEM-1024; client chỉ cổ điển quay về bộ RFC 9151.
- Policy CNSA 2.0 **không** dùng nhóm hybrid như `X25519MLKEM768` — dùng **ML-KEM-1024 thuần**. ML-KEM-1024 chỉ có ở TLS 1.3; client TLS 1.2 hoặc không hỗ trợ ML-KEM-1024 dùng `secp384r1`.

> **Quan trọng:** Nếu listener chưa dùng policy RFC 9151, hãy chuyển sang policy **RFC 9151 interop** trước và kiểm tra tương thích client để tránh lỗi TLS, rồi mới chuyển sang **CNSA 2.0 interop**. Theo dõi bằng các trường `tls_protocol`, `tls_cipher`, `tls_keyexchange` của [connection log](../05-monitoring/04-connection-logs/01-connection-logs.md).

> **Quan trọng:** Chọn policy CNSA 2.0 interop cho listener → backend dùng `ELBSecurityPolicy-TLS13-1-2-CNSA2-INTEROP3-FIPS-PQ-2026-07`. Không đảm bảo tuân thủ cho kết nối đi ra; target chỉ hỗ trợ TLS 1.0/1.1 sẽ thất bại.

| Policy | TLS 1.3 | 1.2 | Cipher | Key exchange |
|---|---|---|---|---|
| ELBSecurityPolicy-TLS13-1-3-CNSA2-INTEROP1-FIPS-PQ-2026-07 | ✔ | | `TLS_AES_256_GCM_SHA384` | MLKEM1024, secp384r1 |
| ELBSecurityPolicy-TLS13-1-2-CNSA2-INTEROP2-FIPS-PQ-2026-07 | ✔ | ✔ | `TLS_AES_256_GCM_SHA384`, `ECDHE-ECDSA-AES256-GCM-SHA384`, `ECDHE-RSA-AES256-GCM-SHA384` | MLKEM1024, secp384r1 |

## FS supported policy

**Forward secrecy (FS)** bảo vệ dữ liệu mã hóa khỏi nghe lén bằng **session key ngẫu nhiên duy nhất**: dữ liệu bị bắt không giải mã được kể cả khi long-term key bị lộ.

Mục này nói về policy có **FS** trong tên — nhưng **không phải** là các policy duy nhất có FS: policy chỉ TLS 1.3, và policy TLS 1.3 + 1.2 chỉ có cipher `TLS_*` và `ECDHE_*`, cũng có FS.

| Policy | TLS 1.2 | 1.1 | 1.0 | Cipher (đều ECDHE) |
|---|---|---|---|---|
| ELBSecurityPolicy-FS-1-2-Res-2020-10 | ✔ | | | E-GCM (4) |
| ELBSecurityPolicy-FS-1-2-Res-2019-08 | ✔ | | | E-GCM + E-SHA2 (8) |
| ELBSecurityPolicy-FS-1-2-2019-08 | ✔ | | | E-GCM + E-SHA2 + E-SHA1 (12) |
| ELBSecurityPolicy-FS-1-1-2019-08 | ✔ | ✔ | | như trên (12) |
| ELBSecurityPolicy-FS-2018-06 | ✔ | ✔ | ✔ | như trên (12) |

Mọi policy FS hỗ trợ key exchange group `secp256r1`, `secp384r1`, `secp521r1`; **không hỗ trợ** hybrid PQ group. Không policy FS nào hỗ trợ TLS 1.3.
