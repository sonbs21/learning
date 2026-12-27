# Configuring Amazon MSK cluster authentication methods in Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring Amazon MSK cluster authentication methods in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/msk-cluster-auth.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Truy cập không xác thực](#1-truy-cập-không-xác-thực)
2. [SASL/SCRAM authentication](#2-saslscram-authentication)
3. [Mutual TLS authentication](#3-mutual-tls-authentication)
   - [3.1. Cấu hình mTLS secret](#31-cấu-hình-mtls-secret)
4. [IAM authentication](#4-iam-authentication)
5. [Cách Lambda chọn bootstrap broker](#5-cách-lambda-chọn-bootstrap-broker)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda cần permission để truy cập Amazon MSK cluster, lấy record và thực hiện các tác vụ khác. Amazon MSK hỗ trợ nhiều cách xác thực với MSK cluster.

## 1. Truy cập không xác thực

**📘 Theo docs AWS**

Nếu không có client nào truy cập cluster qua internet, bạn có thể dùng truy cập không xác thực (unauthenticated access).

## 2. SASL/SCRAM authentication

**📘 Theo docs AWS**

Lambda hỗ trợ [Simple Authentication and Security Layer/Salted Challenge Response Authentication Mechanism (SASL/SCRAM)](https://docs.aws.amazon.com/msk/latest/developerguide/msk-password-tutorial.html) authentication, với hàm băm SHA-512 và mã hóa Transport Layer Security (TLS). Để Lambda kết nối được tới cluster, hãy lưu authentication credential (username và password) trong một Secrets Manager secret, và tham chiếu secret này khi cấu hình event source mapping.

Để biết thêm về cách dùng Secrets Manager, xem [Sign-in credentials authentication with Secrets Manager](https://docs.aws.amazon.com/msk/latest/developerguide/msk-password.html) trong *Amazon Managed Streaming for Apache Kafka Developer Guide*.

> **Lưu ý**
>
> Amazon MSK không hỗ trợ SASL/PLAIN authentication.

## 3. Mutual TLS authentication

**📘 Theo docs AWS**

Mutual TLS (mTLS) cung cấp xác thực hai chiều giữa client và server. Client gửi một certificate cho server để server xác minh client. Server cũng gửi một certificate cho client để client xác minh server.

Khi tích hợp Amazon MSK với Lambda, MSK cluster đóng vai trò server, còn Lambda đóng vai trò client.

- Để Lambda xác minh MSK cluster của bạn, bạn cấu hình một client certificate làm secret trong Secrets Manager, và tham chiếu certificate này trong cấu hình event source mapping. Client certificate phải được ký bởi một certificate authority (CA) có trong trust store của server.
- MSK cluster cũng gửi một server certificate cho Lambda. Server certificate phải được ký bởi một certificate authority (CA) có trong AWS trust store.

Amazon MSK không hỗ trợ server certificate tự ký (self-signed). Mọi broker trong Amazon MSK dùng [public certificate](https://docs.aws.amazon.com/msk/latest/developerguide/msk-encryption.html) được ký bởi [Amazon Trust Services CA](https://www.amazontrust.com/repository/), mà Lambda tin cậy theo mặc định.

### 3.1. Cấu hình mTLS secret

**📘 Theo docs AWS**

Secret CLIENT\_CERTIFICATE\_TLS\_AUTH cần một field certificate và một field private key. Với private key được mã hóa, secret cần thêm mật khẩu của private key. Cả certificate và private key phải ở định dạng PEM.

> **Lưu ý**
>
> Lambda hỗ trợ các thuật toán mã hóa private key [PBES1](https://datatracker.ietf.org/doc/html/rfc2898/#section-6.1) (nhưng không hỗ trợ PBES2).

Field certificate phải chứa một danh sách certificate, bắt đầu bằng client certificate, tiếp theo là các intermediate certificate, và kết thúc bằng root certificate. Mỗi certificate phải bắt đầu ở một dòng mới với cấu trúc sau:

```
-----BEGIN CERTIFICATE-----  
        <certificate contents>
-----END CERTIFICATE-----
```

Secrets Manager hỗ trợ secret tối đa 65.536 byte, đủ chỗ cho các certificate chain dài.

Private key phải ở định dạng [PKCS \#8](https://datatracker.ietf.org/doc/html/rfc5208), với cấu trúc sau:

```
-----BEGIN PRIVATE KEY-----  
         <private key contents>
-----END PRIVATE KEY-----
```

Với private key được mã hóa, dùng cấu trúc sau:

```
-----BEGIN ENCRYPTED PRIVATE KEY-----  
          <private key contents>
-----END ENCRYPTED PRIVATE KEY-----
```

Ví dụ sau cho thấy nội dung một secret dùng cho mTLS authentication với private key được mã hóa. Với private key được mã hóa, bạn đưa mật khẩu của private key vào secret.

```
{
 "privateKeyPassword": "testpassword",
 "certificate": "-----BEGIN CERTIFICATE-----
MIIE5DCCAsygAwIBAgIRAPJdwaFaNRrytHBto0j5BA0wDQYJKoZIhvcNAQELBQAw
...
j0Lh4/+1HfgyE2KlmII36dg4IMzNjAFEBZiCRoPimO40s1cRqtFHXoal0QQbIlxk
cmUuiAii9R0=
-----END CERTIFICATE-----
-----BEGIN CERTIFICATE-----
MIIFgjCCA2qgAwIBAgIQdjNZd6uFf9hbNC5RdfmHrzANBgkqhkiG9w0BAQsFADBb
...
rQoiowbbk5wXCheYSANQIfTZ6weQTgiCHCCbuuMKNVS95FkXm0vqVD/YpXKwA/no
c8PH3PSoAaRwMMgOSA2ALJvbRz8mpg==
-----END CERTIFICATE-----",
 "privateKey": "-----BEGIN ENCRYPTED PRIVATE KEY-----
MIIFKzBVBgkqhkiG9w0BBQ0wSDAnBgkqhkiG9w0BBQwwGgQUiAFcK5hT/X7Kjmgp
...
QrSekqF+kWzmB6nAfSzgO9IaoAaytLvNgGTckWeUkWn/V0Ck+LdGUXzAC4RxZnoQ
zp2mwJn2NYB7AZ7+imp0azDZb+8YG2aUCiyqb6PnnA==
-----END ENCRYPTED PRIVATE KEY-----"
}
```

Để biết thêm về mTLS cho Amazon MSK và hướng dẫn tạo client certificate, xem [Mutual TLS client authentication for Amazon MSK](https://docs.aws.amazon.com/msk/latest/developerguide/msk-authentication.html) trong *Amazon Managed Streaming for Apache Kafka Developer Guide*.

**💡 Giải thích thêm**

| Certificate | Ai gửi | Phải được ký bởi |
| --- | --- | --- |
| Client certificate | Lambda gửi cho MSK | CA trong trust store của server |
| Server certificate | MSK gửi cho Lambda | CA trong AWS trust store |

Bản gốc viết client certificate là "để Lambda xác minh MSK cluster". Theo chính định nghĩa ở đầu mục 3 thì ngược lại: client gửi certificate để server xác minh client, tức MSK cluster dùng nó để xác minh Lambda.

## 4. IAM authentication

**📘 Theo docs AWS**

Bạn có thể dùng AWS Identity and Access Management (IAM) để xác thực danh tính của các client kết nối tới MSK cluster. Với IAM auth, Lambda dựa vào các permission trong [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function để kết nối tới cluster, lấy record và thực hiện các action cần thiết khác. Để xem một policy mẫu chứa các permission cần thiết, xem [Create authorization policies for the IAM role](https://docs.aws.amazon.com/msk/latest/developerguide/create-iam-access-control-policies.html) trong *Amazon Managed Streaming for Apache Kafka Developer Guide*.

Nếu IAM auth đang bật trên MSK cluster và bạn không cung cấp secret, Lambda tự động mặc định dùng IAM auth.

Để biết thêm về IAM authentication trong Amazon MSK, xem [IAM access control](https://docs.aws.amazon.com/msk/latest/developerguide/iam-access-control.html).

## 5. Cách Lambda chọn bootstrap broker

**📘 Theo docs AWS**

Lambda chọn một [bootstrap broker](https://docs.aws.amazon.com/msk/latest/developerguide/msk-get-bootstrap-brokers.html) dựa trên các phương thức xác thực có trên cluster và việc bạn có cung cấp secret để xác thực hay không. Nếu bạn cung cấp secret cho mTLS hoặc SASL/SCRAM, Lambda tự động chọn phương thức auth đó. Nếu bạn không cung cấp secret, Lambda chọn phương thức auth mạnh nhất đang bật trên cluster. Sau đây là thứ tự ưu tiên khi Lambda chọn broker, từ auth mạnh nhất tới yếu nhất:

- mTLS (có cung cấp secret cho mTLS)
- SASL/SCRAM (có cung cấp secret cho SASL/SCRAM)
- SASL IAM (không cung cấp secret, và IAM auth đang bật)
- Unauthenticated TLS (không cung cấp secret, và IAM auth không bật)
- Plaintext (không cung cấp secret, và cả IAM auth lẫn unauthenticated TLS đều không bật)

> **Lưu ý**
>
> Nếu Lambda không kết nối được tới loại broker an toàn nhất, Lambda không thử kết nối tới một loại broker khác (yếu hơn). Nếu bạn muốn Lambda chọn một loại broker yếu hơn, hãy tắt tất cả các phương thức auth mạnh hơn trên cluster.
