# Xác minh JWT bằng ALB

> Nguồn: [Verify JWTs using an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/listener-verify-jwt.html)

- ALB có thể **xác minh JSON Web Token (JWT)** do client gửi, cho giao tiếp **service-to-service (S2S)** hoặc **machine-to-machine (M2M)** an toàn — bất kể token được cấp thế nào, và **không cần con người tương tác**.
- ALB xác minh **chữ ký** của token và yêu cầu **2 claim bắt buộc**:
  - `iss` (issuer)
  - `exp` (expiration)
- Nếu có trong token, ALB cũng xác minh:
  - `nbf` (not before)
  - `iat` (issued at time)
- Cấu hình được thêm **tối đa 10 claim** để xác minh, với 3 định dạng:
  - **Single-string** — một giá trị text.
  - **Space-separated values** — nhiều giá trị cách nhau bằng dấu cách (**tối đa 10**).
  - **String-array** — mảng giá trị text (**tối đa 10**).
- Token hợp lệ → load balancer chuyển request **kèm nguyên token** tới target. Không hợp lệ → **từ chối** request.

## Chuẩn bị dùng JWT verification

1. Đăng ký service với **IdP** → IdP cấp **client ID** và **client secret**.
2. Gọi riêng tới IdP để xin quyền truy cập service. IdP trả về **access token**, thường là **JWT do IdP ký**.
3. Thiết lập **JSON Web Key Sets (JWKS) endpoint**. Load balancer lấy **public key** mà IdP công bố ở một vị trí well-known bạn cấu hình.
4. Đưa JWT vào **request header** và gửi tới ALB trong **mọi request**.

> **Chỉ hỗ trợ thuật toán RS256.**

## Giới hạn xác minh JWT

JWKS endpoint phải đáp ứng:
- **Kích thước response tối đa:** 150 KB
- **Số key tối đa:** 10 key

Nếu response JWKS vượt **một trong hai** giới hạn, ALB **không chuyển** request tới target. Nếu JWKS endpoint của IdP vượt giới hạn, hãy **xác minh JWT trong code ứng dụng**, hoặc dùng IdP có key set nhỏ hơn.

## Cấu hình JWT verification bằng Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Load Balancers**.
3. Chọn ALB, chọn tab **Listeners**.
4. Chọn **HTTPS listener** và chọn **Manage rules**.
5. Chọn **Add rule**.
6. (Tùy chọn) Đặt tên rule: mở **Name and tags** và nhập tên; thêm tag bằng **Add additional tags**.
7. Ở **Conditions**, định nghĩa **1–5 giá trị condition**.
8. (Tùy chọn) Thêm transform: **Add transform**, chọn loại, nhập regex và chuỗi thay thế.
9. Ở **Actions, Pre-routing action**, chọn **Validate token**:
   1. **JWKS endpoint:** URL của JWKS endpoint. Phải **truy cập công khai** được và trả về public key dùng để xác minh chữ ký JWT.
   2. **Issuer:** giá trị mong đợi của claim `iss`.
   3. (Tùy chọn) Xác minh thêm claim: chọn **Additional claim**.
      1. **Claim name:** tên claim cần xác minh.
      2. **Format:** cách diễn giải giá trị claim:
         - **Single string** — claim phải khớp **đúng một** giá trị chỉ định.
         - **String array** — claim phải khớp **một trong các** giá trị trong mảng.
         - **Space separated values** — claim chứa các giá trị cách nhau bằng dấu cách, phải **bao gồm** các giá trị chỉ định.
      3. **Values:** nhập giá trị mong đợi.
      4. Lặp lại cho claim khác (**tối đa 10 claim**).
10. Ở **Actions, Routing action**, chọn action chính (**Forward to**, **Redirect to** hoặc **Return fixed response**) thực hiện sau khi xác minh token thành công.
11. Cấu hình action chính.
12. Chọn **Save**.

## Cấu hình JWT verification bằng CLI

Dùng lệnh [`create-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-rule.html) để tạo listener rule có action xác minh JWT. Listener phải là **HTTPS**.

> **Lưu ý:** Đảm bảo response của JWKS endpoint **không quá 150 KB** và **không quá 10 key**; vượt giới hạn sẽ ngăn request tới target.

```bash
aws elbv2 create-rule \
    --listener-arn listener-arn \
    --priority 10 \
    --conditions Field=path-pattern,Values="/login" \
    --actions file://actions.json
```

Ví dụ action `jwt-validation` và action `forward` (xem tài liệu IdP để biết các trường hỗ trợ):

```bash
--actions '[
    {
        "Type":"jwt-validation",
        "JwtValidationConfig":{
            "JwksEndpoint":"https://issuer.example.com/.well-known/jwks.json",
            "Issuer":"https://issuer.com"
        },
        "Order":1
    },
    {
        "Type":"forward",
        "TargetGroupArn":"target-group-arn",
        "Order":2
    }
]'
```

Ví dụ thêm claim cần xác minh:

```bash
--actions '[
    {
        "Type":"jwt-validation",
        "JwtValidationConfig":{
            "JwksEndpoint":"https://issuer.example.com/.well-known/jwks.json",
            "Issuer":"https://issuer.com",
            "AdditionalClaims":[
              {
                  "Format":"string-array",
                  "Name":"claim_name",
                  "Values":["value1","value2"]
              }
            ]
        },
        "Order":1
    },
    {
        "Type":"forward",
        "TargetGroupArn":"target-group-arn",
        "Order":2
    }
]'
```

> Ghi chú người dịch: ví dụ thứ hai ở trang gốc có dấu phẩy thừa sau mảng `AdditionalClaims` (JSON không hợp lệ); đã bỏ.

Xem thêm [Listener rule](07-listener-rules/01-listener-rules.md).
