# Transform của listener rule

> Nguồn: [Transforms for listener rules](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-transforms.html)

- **Rule transform** viết lại (rewrite) request đến **trước khi** định tuyến tới target. Việc viết lại **không thay đổi quyết định định tuyến** đã đưa ra khi đánh giá condition.
- Hữu ích khi client gửi URL hoặc header Host **khác** với cái target mong đợi.
- Transform chuyển trách nhiệm sửa path, query string và host header sang **load balancer**, không cần logic sửa trong code ứng dụng hay proxy bên thứ ba.

ALB hỗ trợ các transform:
- **`host-header-rewrite`** — viết lại header Host: dùng regex để khớp mẫu trong header Host và thay bằng chuỗi thay thế.
- **`url-rewrite`** — viết lại URL của request: dùng regex để khớp mẫu trong URL và thay bằng chuỗi thay thế.

**Cơ bản về transform:**
- Mỗi rule có tối đa **một** host header rewrite và **một** URL rewrite.
- **Không** thêm transform vào **default rule**.
- **Không khớp mẫu** → request gốc được gửi tới target.
- **Khớp mẫu nhưng transform thất bại** → load balancer trả **HTTP 500**.
- Regex trong transform **không hỗ trợ**: lookahead, lookbehind, backreference, atomic group, possessive quantifier, subroutine, recursion, Unicode character class (như `\p{L}`).

## Host header rewrite

Sửa domain name trong header Host. Chỉ định transform khi tạo/sửa rule — xem lệnh [`create-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-rule.html) và [`modify-rule`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-rule.html).

Ví dụ: chuyển header Host sang một endpoint nội bộ:

```json
[
  {
      "Type": "host-header-rewrite",
      "HostHeaderRewriteConfig": {
          "Rewrites": [
              {
                  "Regex": "^mywebsite-(.+).com$",
                  "Replace": "internal.dev.$1.myweb.com"
              }
          ]
      }
  }
]
```

Transform này viết lại `https://mywebsite-example.com/project-a` thành `https://internal.dev.example.myweb.com/project-a`.

## URL rewrite

- Sửa **path** hoặc **query string** của URL.
- Viết lại URL ở load balancer giúp URL phía frontend **nhất quán** với người dùng và công cụ tìm kiếm kể cả khi backend thay đổi.
- Cũng giúp **đơn giản hóa query string** phức tạp để khách hàng dễ gõ.
- **Không** sửa được **protocol hoặc port** — chỉ path và query string.

Ví dụ: chuyển cấu trúc thư mục thành query string:

```json
[
  {
      "Type": "url-rewrite",
      "UrlRewriteConfig": {
          "Rewrites": [
              {
                  "Regex": "^/dp/([A-Za-z0-9]+)/?$",
                  "Replace": "/product.php?id=$1"
              }
          ]
      }
  }
]
```

Transform này viết lại `https://www.example.com/dp/B09G3HRMW` thành `https://www.example.com/product.php?id=B09G3HRMW`.

## URL rewrite khác URL redirect như thế nào

| Đặc điểm | URL redirect | URL rewrite |
|---|---|---|
| Hiển thị URL | **Thay đổi** trên thanh địa chỉ trình duyệt | **Không đổi** trên thanh địa chỉ |
| Status code | Dùng **301** (vĩnh viễn) hoặc **302** (tạm thời) | Không đổi status code |
| Xử lý | Phía **trình duyệt** | Phía **server** |
| Dùng phổ biến | Đổi domain, gộp website, sửa link hỏng | URL sạch cho SEO, ẩn cấu trúc phức tạp, ánh xạ URL cũ |
