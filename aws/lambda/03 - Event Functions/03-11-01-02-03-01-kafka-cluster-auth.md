# Configuring cluster authentication methods in Lambda

> Nguồn: **AWS Lambda Developer Guide — Configuring cluster authentication methods in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-cluster-auth.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [SASL/SCRAM authentication](#1-saslscram-authentication)
2. [Mutual TLS authentication](#2-mutual-tls-authentication)
3. [OAuth 2.0 authentication](#3-oauth-20-authentication)
4. [IAM authentication](#4-iam-authentication)
5. [IAM authentication với SASL/OAUTHBEARER](#5-iam-authentication-với-sasloauthbearer)
6. [Cấu hình client certificate secret](#6-cấu-hình-client-certificate-secret)
7. [Cấu hình server root CA certificate secret](#7-cấu-hình-server-root-ca-certificate-secret)
8. [Cấu hình OAuth secret](#8-cấu-hình-oauth-secret)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda hỗ trợ nhiều phương thức xác thực với self-managed Apache Kafka cluster. Đảm bảo bạn cấu hình Kafka cluster dùng một trong các phương thức xác thực được hỗ trợ này. Để biết thêm về bảo mật Kafka, xem phần [Security](http://kafka.apache.org/documentation.html#security) của tài liệu Kafka.

**💡 Giải thích thêm**

| Phương thức | `Type` trong source access configuration | Cần secret không |
| --- | --- | --- |
| SASL/SCRAM, SASL/PLAIN | Trang này không nêu tên `Type` | Có |
| mTLS | `CLIENT_CERTIFICATE_TLS_AUTH` | Có |
| OAuth 2.0 | `OAUTHBEARER_AUTH` | Có |
| IAM | `IAM_AUTH` | Không |
| IAM với SASL/OAUTHBEARER | `IAM_OAUTHBEARER_AUTH` | Không |

## 1. SASL/SCRAM authentication

**📘 Theo docs AWS**

Lambda hỗ trợ Simple Authentication and Security Layer/Salted Challenge Response Authentication Mechanism (SASL/SCRAM) authentication với mã hóa Transport Layer Security (TLS) (`SASL_SSL`). Lambda gửi credential đã mã hóa để xác thực với cluster. Lambda không hỗ trợ SASL/SCRAM với plaintext (`SASL_PLAINTEXT`). Để biết thêm về SASL/SCRAM authentication, xem [RFC 5802](https://tools.ietf.org/html/rfc5802).

Lambda cũng hỗ trợ SASL/PLAIN authentication. Vì cơ chế này dùng credential dạng văn bản rõ, kết nối tới server phải dùng mã hóa TLS để đảm bảo credential được bảo vệ.

Với SASL authentication, bạn lưu credential đăng nhập làm secret trong AWS Secrets Manager. Để biết thêm về cách dùng Secrets Manager, xem [Create an AWS Secrets Manager secret](https://docs.aws.amazon.com/secretsmanager/latest/userguide/create_secret.html) trong *AWS Secrets Manager User Guide*.

> **Quan trọng**
>
> Để dùng Secrets Manager cho việc xác thực, secret phải được lưu trong cùng AWS Region với Lambda Event Function.

## 2. Mutual TLS authentication

**📘 Theo docs AWS**

Mutual TLS (mTLS) cung cấp xác thực hai chiều giữa client và server. Client gửi một certificate cho server để server xác minh client, và server gửi một certificate cho client để client xác minh server.

Với self-managed Apache Kafka, Lambda đóng vai trò client. Bạn cấu hình một client certificate (làm secret trong Secrets Manager) để xác thực Lambda với các Kafka broker. Client certificate phải được ký bởi một CA có trong trust store của server.

Kafka cluster gửi một server certificate cho Lambda để xác thực các Kafka broker với Lambda. Server certificate có thể là public CA certificate hoặc private CA/self-signed certificate. Public CA certificate phải được ký bởi một certificate authority (CA) có trong Lambda trust store. Với private CA/self-signed certificate, bạn cấu hình server root CA certificate (làm secret trong Secrets Manager). Lambda dùng root certificate này để xác minh các Kafka broker.

Để biết thêm về mTLS, xem [Introducing mutual TLS authentication for Amazon MSK as an event source](https://aws.amazon.com/blogs/compute/introducing-mutual-tls-authentication-for-amazon-msk-as-an-event-source).

## 3. OAuth 2.0 authentication

**📘 Theo docs AWS**

Lambda hỗ trợ SASL/OAUTHBEARER authentication với mã hóa TLS (`SASL_SSL`). Lambda yêu cầu một access token từ OAuth 2.0 identity provider của bạn và đưa token đó cho các Kafka broker. Lambda làm mới token trước khi nó hết hạn. Hãy cấu hình broker để xác thực token từ cùng identity provider đó.

Để dùng phương thức này, chọn `OAUTHBEARER_AUTH` làm `Type` của một [SourceAccessConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_SourceAccessConfiguration.html) và cung cấp Secrets Manager ARN của OAuth secret trong field `URI`. Để biết nội dung của secret, xem [Cấu hình OAuth secret](#8-cấu-hình-oauth-secret).

Lambda hỗ trợ hai grant type. Các field bạn lưu trong secret quyết định Lambda dùng loại nào.

- **Client credentials** – Lambda gửi client ID và client secret tới token endpoint. Dùng grant type này khi identity provider cấp client secret.
- **JWT bearer** – Lambda ký một JSON Web Token (JWT) assertion bằng private key và gửi assertion đó tới token endpoint. Dùng grant type này khi identity provider yêu cầu một assertion đã ký thay vì client secret.

Nếu identity provider hoặc broker cần thêm giá trị, cung cấp mỗi giá trị thành một mục source access configuration riêng. Đặt giá trị trực tiếp vào field `URI` thay vì secret ARN.

- `OAUTHBEARER_SCOPE` – Scope mà Lambda yêu cầu khi xin token.
- `OAUTHBEARER_AUDIENCE` – Audience mà Lambda yêu cầu khi xin token.
- `OAUTHBEARER_LOGICAL_CLUSTER` – Logical cluster ID mà Lambda gửi tới broker dưới dạng SASL extension.
- `OAUTHBEARER_IDENTITY_POOL` – Identity pool ID mà Lambda gửi tới broker dưới dạng SASL extension.

> **Lưu ý**
>
> Bốn type này cần đi cùng một loại OAuth 2.0 authentication. Cung cấp chúng cùng `OAUTHBEARER_AUTH`, hoặc chỉ cung cấp `OAUTHBEARER_AUDIENCE` cùng `IAM_OAUTHBEARER_AUTH`. Nếu bạn cung cấp bất kỳ type nào trong số này mà không có một trong các loại authentication trên, Lambda trả về lỗi validation.

Nếu broker đưa ra certificate do private CA ký, hãy cung cấp thêm `SERVER_ROOT_CA_CERTIFICATE` để Lambda xác minh được chúng. Để biết thêm thông tin, xem [Cấu hình server root CA certificate secret](#7-cấu-hình-server-root-ca-certificate-secret).

## 4. IAM authentication

**📘 Theo docs AWS**

Nếu cluster của bạn là một Amazon MSK cluster mà bạn truy cập qua thiết lập mạng riêng của mình, bạn có thể đăng ký nó làm self-managed Kafka event source và xác thực bằng IAM. Thiết lập mạng tùy chỉnh bao gồm một custom domain name đứng trước các broker, hoặc một kết nối từ account khác. Lambda ký mỗi kết nối bằng credential của execution role của function, nên bạn không phải lưu credential nào trong Secrets Manager.

Để dùng phương thức này, bật IAM access control trên cluster. Sau đó chọn `IAM_AUTH` làm `Type` của một source access configuration và bỏ qua field `URI`. Execution role của function cần các cluster permission được mô tả trong [Configuring Lambda execution role permissions](03-11-01-02-02-with-kafka-permissions.md).

Nếu broker đưa ra certificate do private CA ký, hãy cung cấp thêm `SERVER_ROOT_CA_CERTIFICATE` để Lambda xác minh được chúng. Trường hợp có custom domain name đứng trước broker thường cần việc này.

## 5. IAM authentication với SASL/OAUTHBEARER

**📘 Theo docs AWS**

Nếu broker chấp nhận OAuth 2.0 token, bạn có thể dùng AWS làm identity provider. Lambda đưa một AWS web identity token cho các broker qua SASL/OAUTHBEARER. Lambda yêu cầu một token có thời hạn ngắn cho execution role của function bằng action `sts:GetWebIdentityToken`, nên bạn không phải lưu credential nào trong Secrets Manager. Lambda yêu cầu token mới trước khi token hiện tại hết hạn.

Để dùng phương thức này, chọn `IAM_OAUTHBEARER_AUTH` làm `Type` của một source access configuration và bỏ qua field `URI`. Bạn cũng phải cung cấp `OAUTHBEARER_AUDIENCE` với audience mà broker mong đợi. Execution role của function cần permission gọi `sts:GetWebIdentityToken`.

Cấu hình broker để tin cậy AWS làm OpenID Connect (OIDC) identity provider trước khi tạo event source mapping. Nếu broker không tin cậy issuer của AWS, chúng từ chối token và Lambda không đọc được từ các topic.

> **Lưu ý**
>
> `IAM_OAUTHBEARER_AUTH` chỉ hỗ trợ `OAUTHBEARER_AUDIENCE`. Nếu bạn cung cấp thêm `OAUTHBEARER_SCOPE`, `OAUTHBEARER_LOGICAL_CLUSTER` hoặc `OAUTHBEARER_IDENTITY_POOL`, Lambda trả về lỗi validation.

## 6. Cấu hình client certificate secret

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

Ví dụ sau cho thấy nội dung một secret dùng cho mTLS authentication với private key được mã hóa. Với private key được mã hóa, đưa mật khẩu của private key vào secret.

```
{"privateKeyPassword":"testpassword",
"certificate":"-----BEGIN CERTIFICATE-----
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
"privateKey":"-----BEGIN ENCRYPTED PRIVATE KEY-----
MIIFKzBVBgkqhkiG9w0BBQ0wSDAnBgkqhkiG9w0BBQwwGgQUiAFcK5hT/X7Kjmgp
...
QrSekqF+kWzmB6nAfSzgO9IaoAaytLvNgGTckWeUkWn/V0Ck+LdGUXzAC4RxZnoQ
zp2mwJn2NYB7AZ7+imp0azDZb+8YG2aUCiyqb6PnnA==
-----END ENCRYPTED PRIVATE KEY-----"
}
```

## 7. Cấu hình server root CA certificate secret

**📘 Theo docs AWS**

Bạn tạo secret này nếu Kafka broker dùng mã hóa TLS với certificate do private CA ký. Bạn có thể dùng mã hóa TLS cho VPC, SASL/SCRAM, SASL/PLAIN hoặc mTLS authentication.

Server root CA certificate secret cần một field chứa root CA certificate của Kafka broker ở định dạng PEM. Ví dụ sau cho thấy cấu trúc của secret.

```
{"certificate":"-----BEGIN CERTIFICATE-----
MIID7zCCAtegAwIBAgIBADANBgkqhkiG9w0BAQsFADCBmDELMAkGA1UEBhMCVVMx
EDAOBgNVBAgTB0FyaXpvbmExEzARBgNVBAcTClNjb3R0c2RhbGUxJTAjBgNVBAoT
HFN0YXJmaWVsZCBUZWNobm9sb2dpZXMsIEluYy4xOzA5BgNVBAMTMlN0YXJmaWVs
ZCBTZXJ2aWNlcyBSb290IENlcnRpZmljYXRlIEF1dG...
-----END CERTIFICATE-----"
}
```

## 8. Cấu hình OAuth secret

**📘 Theo docs AWS**

Bạn tạo secret này khi dùng `OAUTHBEARER_AUTH`. Secret là một tài liệu JSON. Mọi OAuth secret cần `oauthTokenEndpointUrl` và `oauthClientId`. Chỉ thêm các field cho một grant type. Nếu bạn cung cấp field của cả hai grant type, Lambda trả về lỗi validation.

| Field | Bắt buộc | Mô tả |
| --- | --- | --- |
| `oauthTokenEndpointUrl` | Y | Token endpoint của identity provider. Đây phải là một HTTPS URL. |
| `oauthClientId` | Y | Client ID mà identity provider đã cấp. |
| `oauthClientSecret` | Chỉ với client credentials | Client secret mà identity provider đã cấp. |
| `oauthClientEmail` | Chỉ với JWT bearer | Danh tính service account mà Lambda đặt trong JWT assertion. |
| `oauthPrivateKey` | Chỉ với JWT bearer | Private key mà Lambda dùng để ký JWT assertion, ở định dạng PEM. |
| `oauthTokenExpirationSeconds` | N | Thời gian sống của JWT assertion mà Lambda ký. Chỉ áp dụng cho grant type JWT bearer. |
| `oauthIdpCaCertificate` | N | Root CA certificate của identity provider, ở định dạng PEM. Cung cấp field này nếu identity provider đưa ra certificate do private CA ký. |

Ví dụ sau cho thấy một secret cho grant type client credentials.

```
{"oauthTokenEndpointUrl":"https://idp.example.com/oauth2/token",
"oauthClientId":"my-client-id",
"oauthClientSecret":"my-client-secret"}
```

Ví dụ sau cho thấy một secret cho grant type JWT bearer.

```
{"oauthTokenEndpointUrl":"https://idp.example.com/oauth2/token",
"oauthClientId":"my-client-id",
"oauthClientEmail":"my-service-account@example.com",
"oauthPrivateKey":"-----BEGIN PRIVATE KEY-----
<private key contents>
-----END PRIVATE KEY-----"}
```

> **Quan trọng**
>
> Lưu secret trong cùng AWS Region với Lambda function. Lambda đọc secret bằng execution role của function, nên role đó cần permission `secretsmanager:GetSecretValue` trên secret.

Bạn có thể rotate credential trong secret mà không cần tạo lại event source mapping. Lambda nhận các giá trị mới và yêu cầu token mới.
