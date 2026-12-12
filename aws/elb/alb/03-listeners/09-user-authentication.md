# Xác thực người dùng bằng ALB

> Nguồn: [Authenticate users using an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/listener-authenticate-users.html)

ALB có thể **xác thực người dùng** khi họ truy cập ứng dụng — load balancer lo phần xác thực để ứng dụng tập trung vào business logic. Các trường hợp hỗ trợ:
- Xác thực qua **identity provider (IdP) tuân thủ OpenID Connect (OIDC)**.
- Xác thực qua IdP mạng xã hội (**Amazon, Facebook, Google**) thông qua **Amazon Cognito user pool**.
- Xác thực qua danh tính doanh nghiệp dùng **SAML, OIDC hoặc OAuth** thông qua Amazon Cognito user pool.

## Chuẩn bị dùng IdP tuân thủ OIDC

- Tạo **OIDC app** mới trong IdP. DNS của IdP phải **phân giải được công khai**.
- Cấu hình **client ID** và **client secret**.
- IdP phải công bố các endpoint **authorization**, **token**, **user info** (tìm trong config của IdP).
- Certificate của các endpoint IdP nên do **CA công khai tin cậy** cấp.
- Bản ghi DNS của endpoint phải phân giải được công khai, kể cả khi chúng phân giải ra IP private.
- Cho phép một trong các **redirect URL** sau trong IdP app (DNS = domain name của load balancer; CNAME = DNS alias của ứng dụng):
  - `https://DNS/oauth2/idpresponse`
  - `https://CNAME/oauth2/idpresponse`

## Chuẩn bị dùng Amazon Cognito

**Region hỗ trợ** tích hợp Cognito với ALB (29 Region): US East (N. Virginia), US East (Ohio), US West (N. California), US West (Oregon), Canada (Central), Canada West (Calgary), Europe (Stockholm), Europe (Milan), Europe (Frankfurt), Europe (Zurich), Europe (Ireland), Europe (London), Europe (Paris), Europe (Spain), South America (São Paulo), Asia Pacific (Hong Kong), Asia Pacific (Tokyo), Asia Pacific (Seoul), Asia Pacific (Osaka), Asia Pacific (Mumbai), Asia Pacific (Hyderabad), Asia Pacific (Singapore), Asia Pacific (Sydney), Asia Pacific (Jakarta), Asia Pacific (Melbourne), Middle East (UAE), Middle East (Bahrain), Africa (Cape Town), Israel (Tel Aviv).

Nếu dùng Cognito user pool với ALB:
- Tạo **user pool** — xem [Amazon Cognito user pools](https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools.html).
- Tạo **user pool client**, cấu hình **sinh client secret**, dùng **code grant flow**, và hỗ trợ **cùng OAuth scope** với load balancer — xem [Configuring a user pool app client](https://docs.aws.amazon.com/cognito/latest/developerguide/user-pool-settings-client-apps.html).
- Tạo **user pool domain** — xem [Configure a user pool domain](https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-assign-domain.html).
- Xác nhận scope yêu cầu **trả về ID token**. Ví dụ scope mặc định `openid` trả về ID token, còn `aws.cognito.signin.user.admin` thì **không**.
- Để federate với IdP mạng xã hội hoặc doanh nghiệp, bật IdP trong mục federation — xem [User pool sign-in with a third party identity provider](https://docs.aws.amazon.com/cognito/latest/developerguide/cognito-user-pools-identity-federation.html).
- Cho phép các redirect URL sau trong trường **callback URL** của Cognito:
  - `https://DNS/oauth2/idpresponse`
  - `https://CNAME/oauth2/idpresponse`
- Cho phép **user pool domain** trong callback URL của IdP app, theo định dạng của IdP, ví dụ:
  - `https://domain-prefix.auth.region.amazoncognito.com/saml2/idpresponse`
  - `https://user-pool-domain/saml2/idpresponse`

Lưu ý:
- Callback URL trong app client settings phải viết **toàn chữ thường**.
- Để user cấu hình load balancer dùng Cognito, user phải có quyền gọi action **`cognito-idp:DescribeUserPoolClient`**.

## Chuẩn bị dùng Amazon CloudFront

Nếu có CloudFront distribution đứng trước ALB, bật:
- **Forward request headers (all)** — để CloudFront **không cache** response của request đã xác thực, tránh phục vụ từ cache sau khi session hết hạn. Hoặc, khi bật cache, owner của distribution đặt **TTL hết hạn trước** cookie xác thực.
- **Query string forwarding and caching (all)** — để load balancer có đủ query string parameter cần cho xác thực với IdP.
- **Cookie forwarding (all)** — để CloudFront chuyển mọi cookie xác thực tới load balancer.
- Khi dùng OIDC với CloudFront, dùng **HTTPS port 443 nhất quán** trên toàn bộ đường kết nối. Nếu không, xác thực có thể thất bại vì redirect URL OIDC của client không khớp port của URI gốc.

## Cấu hình xác thực người dùng

- Cấu hình bằng cách tạo **authenticate action** cho một hoặc nhiều listener rule.
- Action `authenticate-cognito` và `authenticate-oidc` **chỉ hỗ trợ với HTTPS listener**.
- Mô tả các trường: xem [AuthenticateCognitoActionConfig](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/API_AuthenticateCognitoActionConfig.html) và [AuthenticateOidcActionConfig](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/API_AuthenticateOidcActionConfig.html).
- Load balancer gửi **session cookie** để duy trì trạng thái xác thực. Cookie **luôn có attribute `secure`** (vì xác thực yêu cầu HTTPS listener), và có `SameSite=None` với request CORS.
- Nhiều ứng dụng cần xác thực client **độc lập** → mỗi listener rule có authenticate action nên dùng **tên cookie riêng**, để client được xác thực với IdP trước khi được định tuyến tới target group của rule.
- ALB **không hỗ trợ** cookie value **URL encode**.
- `SessionTimeout` mặc định **7 ngày**; đặt ngắn hơn được, tối thiểu **1 giây**. Xem [Session timeout](#session-timeout).
- Đặt `OnUnauthenticatedRequest` phù hợp ứng dụng:
  - **`authenticate`** (mặc định) — ứng dụng yêu cầu đăng nhập bằng danh tính xã hội/doanh nghiệp. User chưa đăng nhập → load balancer **redirect tới authorization endpoint** của IdP để đăng nhập.
  - **`allow`** — ứng dụng hiển thị **giao diện cá nhân hóa** cho user đã đăng nhập, **giao diện chung** cho user chưa đăng nhập. User đã đăng nhập nhận user claim; user chưa đăng nhập được chuyển tiếp **không kèm claim**.
  - **`deny`** — **single-page app** dùng JavaScript polling vài giây một lần. Load balancer trả **HTTP 401 Unauthorized** cho các AJAX call không có thông tin xác thực. Nếu user có thông tin xác thực **đã hết hạn**, client được redirect tới authorization endpoint của IdP.
- Load balancer phải giao tiếp được với **`TokenEndpoint`** và **`UserInfoEndpoint`** của IdP:
  - ALB chỉ hỗ trợ **IPv4** cho các endpoint này.
  - IdP dùng IP public → security group của load balancer và network ACL của VPC phải cho phép truy cập endpoint.
  - Load balancer **internal** hoặc loại IP `dualstack-without-public-ipv4` → dùng **NAT gateway** để giao tiếp với endpoint. Xem [NAT gateway basics](https://docs.aws.amazon.com/vpc/latest/userguide/nat-gateway-basics.html).

Dùng lệnh [`create-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-rule.html) để cấu hình xác thực:

```bash
aws elbv2 create-rule \
    --listener-arn listener-arn \
    --priority 10 \
    --conditions Field=path-pattern,Values="/login" \
    --actions file://actions.json
```

Ví dụ `actions.json` gồm action `authenticate-oidc` và action `forward`. `AuthenticationRequestExtraParams` truyền thêm tham số cho IdP khi xác thực — xem tài liệu IdP để biết các trường hỗ trợ:

```json
[{
    "Type": "authenticate-oidc",
    "AuthenticateOidcConfig": {
        "Issuer": "https://idp-issuer.com",
        "AuthorizationEndpoint": "https://authorization-endpoint.com",
        "TokenEndpoint": "https://token-endpoint.com",
        "UserInfoEndpoint": "https://user-info-endpoint.com",
        "ClientId": "abcdefghijklmnopqrstuvwxyz123456789",
        "ClientSecret": "123456789012345678901234567890",
        "SessionCookieName": "my-cookie",
        "SessionTimeout": 3600,
        "Scope": "email",
        "AuthenticationRequestExtraParams": {
            "display": "page",
            "prompt": "login"
        },
        "OnUnauthenticatedRequest": "deny"
    },
    "Order": 1
},
{
    "Type": "forward",
    "TargetGroupArn": "arn:aws:elasticloadbalancing:region-code:account-id:targetgroup/target-group-name/target-group-id",
    "Order": 2
}]
```

Ví dụ `actions.json` gồm action `authenticate-cognito` và action `forward`:

```json
[{
    "Type": "authenticate-cognito",
    "AuthenticateCognitoConfig": {
        "UserPoolArn": "arn:aws:cognito-idp:region-code:account-id:userpool/user-pool-id",
        "UserPoolClientId": "abcdefghijklmnopqrstuvwxyz123456789",
        "UserPoolDomain": "userPoolDomain1",
        "SessionCookieName": "my-cookie",
        "SessionTimeout": 3600,
        "Scope": "email",
        "AuthenticationRequestExtraParams": {
            "display": "page",
            "prompt": "login"
        },
        "OnUnauthenticatedRequest": "deny"
    },
    "Order": 1
},
{
    "Type": "forward",
    "TargetGroupArn": "arn:aws:elasticloadbalancing:region-code:account-id:targetgroup/target-group-name/target-group-id",
    "Order": 2
}]
```

Xem thêm [Listener rule](07-listener-rules/01-listener-rules.md).

## Luồng xác thực

Sơ đồ mô tả cách ALB dùng OIDC để xác thực người dùng:

![ALB xác thực người dùng qua OIDC](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/images/alb-user-auth-flow.png)

1. User gửi **request HTTPS** tới site sau ALB. Khi condition của rule có authenticate action khớp, load balancer kiểm tra request header có **session cookie xác thực** không.
2. **Không có cookie** → load balancer **redirect user tới authorization endpoint** của IdP.
3. Sau khi xác thực, IdP gửi user về load balancer kèm **authorization grant code**.
4. Load balancer trình grant code cho **token endpoint** của IdP.
5. Grant code hợp lệ → IdP trả **ID token** và **access token** cho ALB.
6. ALB gửi access token tới **user info endpoint**.
7. User info endpoint đổi access token lấy **user claim**.
8. ALB redirect user kèm cookie session xác thực **`AWSELB`** về URI gốc.
   - Trình duyệt giới hạn cookie khoảng **4K**, nên cookie lớn hơn 4K được **chia (shard)** thành nhiều cookie.
   - Nếu tổng user claim và access token từ IdP vượt **11K byte**, load balancer trả **HTTP 500** cho client và tăng metric **`ELBAuthUserClaimsSizeExceeded`**.
9. ALB xác minh cookie và chuyển thông tin user tới target trong các header **`X-AMZN-OIDC-*`**. Xem [Mã hóa user claim](#mã-hóa-user-claim-và-xác-minh-chữ-ký).
10. Target trả response cho ALB.
11. ALB gửi response cuối cùng cho user.

- Mỗi request **mới** đi qua bước 1–11. Các request **tiếp theo** (khi cookie chưa hết hạn) bắt đầu từ **bước 9** (9–11).
- Cookie **`AWSALBAuthNonce`** được thêm vào request header sau khi user xác thực ở IdP. Việc này không đổi cách ALB xử lý redirect từ IdP.
- Nếu IdP cung cấp **refresh token** hợp lệ trong ID token, load balancer lưu lại và dùng để **làm mới user claim** mỗi khi access token hết hạn — cho tới khi session timeout hoặc refresh từ IdP thất bại. Nếu user **logout**, refresh thất bại và load balancer redirect user tới authorization endpoint của IdP — nhờ vậy load balancer loại bỏ được session sau khi user logout. Xem [Session timeout](#session-timeout).

> **Lưu ý:** **Thời hạn cookie** khác **thời hạn session xác thực**. Thời hạn cookie là attribute của cookie, đặt **7 ngày**. Độ dài thực của session xác thực do **session timeout** cấu hình trên ALB quyết định. Session timeout nằm trong giá trị cookie Auth, cũng được mã hóa.

## Mã hóa user claim và xác minh chữ ký

Sau khi xác thực thành công, ALB gửi **user claim** từ IdP tới target, và **ký** claim để ứng dụng xác minh claim đến từ load balancer.

Các header được thêm:
- **`x-amzn-oidc-data`** — user claim, định dạng **JWT**.

**Yêu cầu bảo mật:** xác minh chữ ký của `x-amzn-oidc-data` và xác nhận trường **`signer`** trong JWT header **khớp ARN của ALB**. Để định danh user an toàn, xác minh chữ ký rồi lấy claim **`sub`** từ payload JWT đã xác minh.

Header cũ **không ký**:
- **`x-amzn-oidc-accesstoken`** — access token từ token endpoint, dạng plain text. Không ký; ứng dụng không tự xác minh được.
- **`x-amzn-oidc-identity`** — trường `sub` từ user info endpoint, dạng plain text. Không ký; ứng dụng không tự xác minh được.

> **Lưu ý:** ALB **chỉ ký `x-amzn-oidc-data`**. `x-amzn-oidc-accesstoken` và `x-amzn-oidc-identity` là header plaintext không ký, giữ lại để **tương thích ngược**.

- **Access token và user claim khác ID token**. Access token và claim chỉ cấp quyền truy cập resource server; ID token mang thêm thông tin để xác thực user. ALB tạo **access token mới** khi xác thực user và chỉ chuyển **access token và claim** tới backend — **không** chuyển thông tin ID token.
- Các token này theo định dạng JWT nhưng **không phải ID token**. JWT gồm **header, payload, signature**, mỗi phần **base64 URL encode** có ký tự padding ở cuối.
- ALB dùng **ES256** (ECDSA với P-256 và SHA256) để ký JWT.

JWT header:

```json
{
   "alg": "algorithm",
   "kid": "12345678-1234-1234-1234-123456789012",
   "signer": "arn:aws:elasticloadbalancing:region-code:account-id:loadbalancer/app/load-balancer-name/load-balancer-id", 
   "iss": "url",
   "client": "client-id",
   "exp": "expiration"
}
```

JWT payload — object JSON chứa user claim từ user info endpoint của IdP:

```json
{
   "sub": "1234567890",
   "name": "name",
   "email": "alias@example.com",
   ...
}
```

- Muốn load balancer **mã hóa** user claim, target group phải dùng **HTTPS**.
- **Best practice:** giới hạn target **chỉ nhận traffic từ ALB**, ví dụ cấu hình security group của target tham chiếu **security group ID của load balancer**.
- **Xác minh chữ ký** trước khi phân quyền dựa trên claim, và kiểm tra trường `signer` chứa đúng ARN ALB mong đợi.
- Lấy **public key**: lấy key ID từ JWT header, tra public key tại endpoint của Region:

```
https://public-keys.auth.elb.region.amazonaws.com/key-id
```

AWS GovCloud (US):

```
https://s3-us-gov-west-1.amazonaws.com/aws-elb-public-keys-prod-us-gov-west-1/key-id
https://s3-us-gov-east-1.amazonaws.com/aws-elb-public-keys-prod-us-gov-east-1/key-id
```

AWS cung cấp thư viện xác minh JWT do Amazon Cognito, ALB và IdP tương thích OIDC ký: [AWS JWT Verify](https://github.com/awslabs/aws-jwt-verify?tab=readme-ov-file).

## Timeout

### Session timeout

Refresh token và session timeout tương tác như sau:
- **Session timeout ngắn hơn** thời hạn access token → load balancer theo session timeout. Nếu user còn session ở IdP, có thể không bị yêu cầu đăng nhập lại; nếu không, bị redirect để đăng nhập.
  - Session timeout của IdP **dài hơn** của ALB → user **không phải** nhập lại credential; IdP redirect về ALB kèm **grant code mới**. Grant code chỉ dùng **một lần**, kể cả khi không đăng nhập lại.
  - Session timeout của IdP **bằng hoặc ngắn hơn** của ALB → user **phải** nhập lại credential; sau đó IdP redirect về ALB kèm grant code mới và luồng tiếp tục tới backend.
- **Session timeout dài hơn** thời hạn access token và IdP **không hỗ trợ refresh token** → load balancer giữ session tới khi timeout, rồi bắt user đăng nhập lại.
- **Session timeout dài hơn** thời hạn access token và IdP **hỗ trợ refresh token** → load balancer **làm mới session** mỗi khi access token hết hạn. User chỉ phải đăng nhập lại khi session xác thực timeout hoặc luồng refresh thất bại.

### Client login timeout

- Client phải **bắt đầu và hoàn tất** xác thực trong **15 phút**, nếu không nhận **HTTP 401** từ load balancer. Timeout này **không đổi hay bỏ được**.
- Ví dụ: user mở trang đăng nhập qua ALB thì phải đăng nhập xong trong 15 phút. Chờ quá 15 phút rồi mới đăng nhập → nhận HTTP 401, phải **tải lại trang** và thử lại.

## Logout

Để logout user đã xác thực, ứng dụng nên:
- Đặt thời hạn của cookie session xác thực là **-1**.
- Redirect client tới **logout endpoint** của IdP (nếu IdP có).

Chi tiết:
- Để tránh cookie đã xóa bị dùng lại, đặt thời hạn access token **ngắn nhất có thể**. Nếu client gửi session cookie có access token hết hạn kèm refresh token khác NULL, load balancer liên hệ IdP để kiểm tra user còn đăng nhập không.
- Trang landing sau logout **không cần xác thực**, nên **không** được đặt sau rule yêu cầu xác thực.
- Khi request tới target, ứng dụng phải đặt thời hạn **-1 cho mọi cookie xác thực**. ALB hỗ trợ cookie tới **16K** và tạo được tối đa **4 shard** gửi cho client.
  - IdP có logout endpoint → ứng dụng redirect tới đó, ví dụ [LOGOUT Endpoint](https://docs.aws.amazon.com/cognito/latest/developerguide/logout-endpoint.html) của Cognito.
  - IdP không có logout endpoint → request quay về trang landing logout của client, và quá trình đăng nhập bắt đầu lại.
- Nếu IdP có logout endpoint, IdP phải **hủy access token và refresh token**, rồi redirect user về trang landing logout của client.
- Các request sau đó đi theo luồng xác thực ban đầu.
