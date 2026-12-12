# Loại condition của listener rule

> Nguồn: [Condition types for listener rules](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-condition-types.html)

**Condition** định nghĩa tiêu chí mà request đến phải thỏa để listener rule có hiệu lực. Nếu request khớp condition, nó được xử lý theo action của rule. Mỗi condition có một **type** và thông tin cấu hình.

## Các loại condition

| Type | Định tuyến dựa trên |
|---|---|
| `host-header` | **Host name** của request. Xem [Host condition](#host-condition). |
| `http-header` | **HTTP header** của request. Xem [HTTP header condition](#http-header-condition). |
| `http-request-method` | **HTTP method** của request. Xem [HTTP request method condition](#http-request-method-condition). |
| `path-pattern` | **Path pattern** trong URL. Xem [Path condition](#path-condition). |
| `query-string` | Cặp key/value hoặc value trong **query string**. Xem [Query string condition](#query-string-condition). |
| `source-ip` | **IP nguồn** của request. Xem [Source IP condition](#source-ip-condition). |

**Cơ bản về condition:**
- Mỗi rule có thể có **0 hoặc 1** condition mỗi loại: `host-header`, `http-request-method`, `path-pattern`, `source-ip`.
- Mỗi rule có thể có **0 hoặc nhiều** condition mỗi loại: `http-header`, `query-string`.
- Với `host-header`, `http-header`, `path-pattern`: dùng được **value matching** hoặc **regex matching**.
- Tối đa **3 match evaluation mỗi condition**. Ví dụ với mỗi `http-header` condition, chỉ định tới 3 chuỗi để so với giá trị header — condition thỏa nếu **một** chuỗi khớp. Để yêu cầu **tất cả** khớp, tạo **mỗi match evaluation một condition**.
- Tối đa **5 match evaluation mỗi rule** (ví dụ 5 condition, mỗi cái 1 match evaluation).
- Dùng được **wildcard** trong match evaluation của `http-header`, `host-header`, `path-pattern`, `query-string`. Giới hạn **5 wildcard mỗi rule**.
- Rule chỉ áp dụng cho **ký tự ASCII hiển thị được**; loại trừ ký tự điều khiển (0x00–0x1f và 0x7f).
- Regex trong condition **không hỗ trợ**: lookahead, lookbehind, backreference, atomic group, possessive quantifier, subroutine, recursion, Unicode character class (như `\p{L}`).

**Demo:** xem [Advanced request routing](https://exampleloadbalancer.com/advanced_request_routing_demo.html).

## Host condition

- Định tuyến dựa trên **host name** trong header Host (gọi là **host-based routing**) — giúp hỗ trợ nhiều subdomain và nhiều top-level domain bằng **một load balancer**.
- Hostname **không phân biệt hoa thường**, tối đa **128** ký tự, gồm:
  - A–Z, a–z, 0–9
  - `-` và `.`
  - `*` (khớp 0 hoặc nhiều ký tự)
  - `?` (khớp đúng 1 ký tự)
- Phải có **ít nhất một** dấu `.`; sau dấu `.` cuối cùng chỉ được có **chữ cái**.

Ví dụ: `example.com`, `test.example.com`, `*.example.com`. Rule `*.example.com` khớp `test.example.com` nhưng **không** khớp `example.com`.

Ví dụ host header condition (chỉ định khi tạo/sửa rule bằng `create-rule` / `modify-rule`):

```json
[
  {
      "Field": "host-header",
      "HostHeaderConfig": {
          "Values": ["*.example.com"]
      }
  }
]
```

```json
[
  {
      "Field": "host-header",
      "HostHeaderConfig": {
          "RegexValues": ["^(.*)\\.example\\.com$"]
      }
  }
]
```

## HTTP header condition

- Định tuyến dựa trên **HTTP header** của request. Chỉ định được tên header **chuẩn hoặc tùy chỉnh**.
- Tên header và match evaluation **không phân biệt hoa thường**.
- Wildcard hỗ trợ trong chuỗi so sánh: `*` (0 hoặc nhiều ký tự), `?` (đúng 1 ký tự). **Không** hỗ trợ wildcard trong **tên header**.
- Khi attribute ALB `routing.http.drop_invalid_header_fields` bật, nó loại bỏ tên header không khớp regex (`A-Z,a-z,0-9`). Tên header không khớp regex cũng có thể được thêm vào.

Ví dụ: condition thỏa với request có header `User-Agent` khớp một trong các chuỗi:

```json
[
  {
      "Field": "http-header",
      "HttpHeaderConfig": {
          "HttpHeaderName": "User-Agent",
          "Values": ["*Chrome*", "*Safari*"]
      }
  }
]
```

```json
[
  {
      "Field": "http-header",
      "HttpHeaderConfig": {
          "HttpHeaderName": "User-Agent",
          "RegexValues": [".+"]
      }
  }
]
```

## HTTP request method condition

- Định tuyến dựa trên **HTTP method**. Chỉ định được method chuẩn hoặc tùy chỉnh.
- Match evaluation **phân biệt hoa thường**.
- **Không** hỗ trợ wildcard — tên method phải **khớp chính xác**.
- **Khuyến nghị** định tuyến **GET và HEAD giống nhau**, vì response của HEAD có thể bị cache.

```json
[
  {
      "Field": "http-request-method",
      "HttpRequestMethodConfig": {
          "Values": ["CUSTOM-METHOD"]
      }
  }
]
```

## Path condition

- Định tuyến dựa trên **URL** của request (gọi là **path-based routing**).
- Path pattern chỉ áp dụng cho **path** của URL, **không** cho query parameter; chỉ áp dụng cho ký tự ASCII hiển thị được (loại trừ 0x00–0x1f và 0x7f).
- Rule được đánh giá **sau khi URI được chuẩn hóa (normalization)**.
- Path pattern **phân biệt hoa thường**, tối đa **128** ký tự, gồm:
  - A–Z, a–z, 0–9
  - `_ - . $ / ~ " ' @ : +`
  - `&` (viết `&amp;`)
  - `*` (0 hoặc nhiều ký tự), `?` (đúng 1 ký tự)
- Nếu protocol version là **gRPC**, condition có thể cụ thể cho **package, service hoặc method**.

Ví dụ path pattern HTTP: `/img/*`, `/img/*/pics`
Ví dụ path pattern gRPC: `/package`, `/package.service`, `/package.service/method`

Path pattern dùng để **định tuyến** nhưng **không sửa** request. Ví dụ rule có path pattern `/img/*` chuyển request `/img/picture.jpg` tới target group **vẫn là** `/img/picture.jpg`.

```json
[
  {
      "Field": "path-pattern",
      "PathPatternConfig": {
          "Values": ["/img/*"]
      }
  }
]
```

```json
[
  {
      "Field": "path-pattern",
      "PathPatternConfig": {
          "RegexValues": ["^\\/api\\/(.*)$"]
      }
  }
]
```

## Query string condition

- Định tuyến dựa trên cặp **key/value** hoặc **value** trong query string.
- Match evaluation **không phân biệt hoa thường**.
- Wildcard: `*` (0 hoặc nhiều ký tự), `?` (đúng 1 ký tự).

Ví dụ: condition thỏa với request có query string chứa cặp `version=v1` **hoặc** bất kỳ key nào có value chứa `example`:

```json
[
  {
      "Field": "query-string",
      "QueryStringConfig": {
          "Values": [
            {
                "Key": "version", 
                "Value": "v1"
            },
            {
                "Value": "*example*"
            }
          ]
      }
  }
]
```

## Source IP condition

- Định tuyến dựa trên **IP nguồn** của request, chỉ định ở **định dạng CIDR**. Hỗ trợ cả IPv4 và IPv6.
- **Không** hỗ trợ wildcard. **Không** chỉ định được CIDR `255.255.255.255/32`.
- Nếu client đứng sau **proxy**, đây là IP của **proxy**, không phải của client.
- Condition này **không** xét địa chỉ trong header `X-Forwarded-For`. Muốn xét, dùng condition `http-header`.

```json
[
  {
      "Field": "source-ip",
      "SourceIpConfig": {
          "Values": ["192.0.2.0/24", "198.51.100.10/32"]
      }
  }
]
```
