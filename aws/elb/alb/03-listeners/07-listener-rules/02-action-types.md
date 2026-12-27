# Loại action của listener rule

> Nguồn: [Action types for listener rules](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-action-types.html)

**Action** quyết định cách load balancer xử lý request khi điều kiện của listener rule được thỏa. Mỗi rule phải có **ít nhất một action**. Mỗi action có một **type** và thông tin cấu hình.

## Các loại action

| Type | Mô tả |
|---|---|
| `authenticate-cognito` | [HTTPS listener] Dùng **Amazon Cognito** để xác thực người dùng. Xem [Xác thực người dùng](../09-user-authentication.md). |
| `authenticate-oidc` | [HTTPS listener] Dùng identity provider tuân thủ **OpenID Connect (OIDC)** để xác thực người dùng. Xem [Xác thực người dùng](../09-user-authentication.md). |
| `fixed-response` | Trả về **HTTP response tùy chỉnh**. Xem [Fixed-response action](#fixed-response-action). |
| `forward` | Chuyển request tới **target group** chỉ định. Xem [Forward action](#forward-action). |
| `jwt-validation` | Xác minh **JWT access token** trong request của client. Xem [JWT verification](../10-jwt-verification.md). |
| `redirect` | **Chuyển hướng** request từ URL này sang URL khác. Xem [Redirect action](#redirect-action). |

**Cơ bản về action:**
- Mỗi rule phải có **đúng một** routing action: `forward`, `redirect` hoặc `fixed-response`, và nó phải là action **thực hiện cuối cùng**.
- HTTPS listener có thể có rule gồm **một action xác thực người dùng** và **một routing action**.
- Khi có nhiều action, action có **priority thấp nhất** thực hiện trước.
- Nếu protocol version là **gRPC** hoặc **HTTP/2**, chỉ hỗ trợ action **`forward`**.

## Fixed-response action

- Action `fixed-response` **loại bỏ request** của client và trả về **HTTP response tùy chỉnh**.
- Dùng để trả mã **2XX, 4XX hoặc 5XX** kèm thông điệp tùy chọn.
- Khi action `fixed-response` được thực hiện, action và URL của redirect target được ghi vào access log. Xem [Access log](../../05-monitoring/03-access-logs/01-access-logs.md).
- Số lần `fixed-response` thành công được báo trong metric **`HTTP_Fixed_Response_Count`**. Xem [CloudWatch metric](../../05-monitoring/02-cloudwatch-metrics.md).

> Ghi chú người dịch: câu "URL của redirect target" có vẻ chép nhầm từ mục redirect trong trang gốc; với fixed-response chỉ có action được ghi.

### Ví dụ fixed response action

Chỉ định action khi tạo hoặc sửa rule — xem lệnh [`create-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-rule.html) và [`modify-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-rule.html). Action sau trả response cố định với status code và nội dung chỉ định:

```json
[
  {
      "Type": "fixed-response",
      "FixedResponseConfig": {
          "StatusCode": "200",
          "ContentType": "text/plain",
          "MessageBody": "Hello world"
      }
  }
]
```

## Forward action

- Action `forward` định tuyến request tới target group của nó.
- Trước khi thêm action `forward`, hãy **tạo target group** và thêm target. Xem [Tạo target group](../../04-target-groups/02-create-target-group.md).

### Phân phối traffic tới nhiều target group
- Nếu chỉ định **nhiều target group**, phải có **trọng số (weight)** cho từng cái. Weight là giá trị **0–999**.
- Request khớp rule có target group có trọng số được phân phối **theo trọng số**. Ví dụ: 2 target group cùng weight 10 → mỗi cái nhận **một nửa** request; weight 10 và 20 → cái weight 20 nhận **gấp đôi**.
- Nếu một target group **rỗng** hoặc **chỉ có target không khỏe**, load balancer **không tự động failover** sang target group có target khỏe.

### Sticky session và target group có trọng số
- Mặc định, phân phối giữa các target group có trọng số **không đảm bảo** sticky session được tôn trọng. Để đảm bảo, bật **target group stickiness** cho rule.
- Lần đầu định tuyến request tới một target group có trọng số, load balancer sinh cookie **`AWSALBTG`** mã hóa thông tin target group đã chọn, **mã hóa cookie**, và gửi kèm response. Client nên gửi lại cookie này trong các request sau.
- Khi nhận request khớp rule có bật target group stickiness và có cookie, request được định tuyến tới **target group ghi trong cookie**.
- ALB **không hỗ trợ** cookie value đã **URL encode**.
- Với request **CORS**, một số trình duyệt yêu cầu `SameSite=None; Secure` để bật stickiness. Khi đó ELB sinh cookie thứ hai **`AWSALBTGCORS`**, chứa cùng thông tin cộng attribute `SameSite`. Client nhận **cả hai cookie**.

### Ví dụ forward action với một target group

```json
[
  {
      "Type": "forward",
      "ForwardConfig": {
          "TargetGroups": [
              {
                  "TargetGroupArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/my-targets/73e2d6bc24d8a067"
              }
          ]
      }
  }
]
```

### Ví dụ forward action với target group có trọng số

```json
[
  {
      "Type": "forward",
      "ForwardConfig": {
          "TargetGroups": [
              {
                  "TargetGroupArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/blue-targets/73e2d6bc24d8a067",
                  "Weight": 10
              },
              {
                  "TargetGroupArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/green-targets/09966783158cda59",
                  "Weight": 20
              }
          ]
      }
  }
]
```

### Ví dụ forward action có bật stickiness

Nếu action forward có nhiều target group và một hoặc nhiều target group bật [sticky session](../../04-target-groups/04-edit-target-group-attributes.md), **phải bật target group stickiness**. Request không có cookie stickiness được định tuyến theo trọng số:

```json
[
  {
      "Type": "forward",
      "ForwardConfig": {
          "TargetGroups": [
              {
                  "TargetGroupArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/blue-targets/73e2d6bc24d8a067",
                  "Weight": 10
              },
              {
                  "TargetGroupArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/green-targets/09966783158cda59",
                  "Weight": 20
              }
          ],
          "TargetGroupStickinessConfig": {
              "Enabled": true,
              "DurationSeconds": 1000
          }
      }
  }
]
```

## Redirect action

- Action `redirect` chuyển hướng request từ URL này sang URL khác: **tạm thời (HTTP 302)** hoặc **vĩnh viễn (HTTP 301)**.
- URI gồm các thành phần:

```
protocol://hostname:port/path?query
```

- Phải **sửa ít nhất một** trong: protocol, hostname, port, path — để **tránh vòng lặp redirect**. Thành phần không sửa giữ nguyên giá trị gốc.

| Thành phần | Quy tắc |
|---|---|
| *protocol* | HTTP hoặc HTTPS. Redirect được HTTP→HTTP, HTTP→HTTPS, HTTPS→HTTPS. **Không** redirect HTTPS→HTTP. |
| *hostname* | Không phân biệt hoa thường, tối đa **128** ký tự; gồm chữ, số, wildcard (`*` và `?`), gạch nối (`-`). |
| *port* | **1–65535**. |
| *path* | Đường dẫn tuyệt đối, bắt đầu bằng `/`. Phân biệt hoa thường, tối đa **128** ký tự; gồm chữ, số, wildcard (`*`, `?`), `&` (viết `&amp;`), và ký tự đặc biệt `_-.$/~"'@:+`. |
| *query* | Query parameter, tối đa **128** ký tự. |

Có thể **dùng lại** thành phần URI gốc trong URL đích bằng các keyword:

| Keyword | Giữ lại | Dùng trong thành phần |
|---|---|---|
| `#{protocol}` | protocol | protocol, query |
| `#{host}` | domain | hostname, path, query |
| `#{port}` | port | port, path, query |
| `#{path}` | path | path, query |
| `#{query}` | query parameter | query |

- Khi action `redirect` được thực hiện, nó được ghi vào access log.
- Số lần redirect thành công được báo trong metric **`HTTP_Redirect_Count`**.

### Ví dụ redirect bằng Console

**Redirect sang HTTPS và port 40443** — rule redirect vĩnh viễn sang URL dùng HTTPS và port 40443, giữ nguyên hostname, path và query. Tương đương:

```
https://#{host}:40443/#{path}?#{query}
```

![Redirect sang HTTPS port 40443](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/images/redirect_https_port.png)

**Redirect với path đã sửa** — rule redirect vĩnh viễn, giữ nguyên protocol, port, hostname và query, dùng keyword `#{path}` để tạo path mới. Tương đương:

```
#{protocol}://#{host}:#{port}/new/#{path}?#{query}
```

![Redirect với path đã sửa](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/images/redirect_path.png)

### Ví dụ redirect bằng AWS CLI

Action sau redirect request HTTP sang HTTPS **port 443**, giữ nguyên host name, path và query string:

```bash
  --actions '[{
      "Type": "redirect",
      "RedirectConfig": {
          "Protocol": "HTTPS",
          "Port": "443",
          "Host": "#{host}",
          "Path": "/#{path}",
          "Query": "#{query}",
          "StatusCode": "HTTP_301"
      }
  }]'
```
