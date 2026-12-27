# Listener rule cho ALB

> Nguồn: [Listener rules for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/listener-rules.html)

- **Listener rule** quyết định cách ALB định tuyến request tới target.
- Khi nhận request, listener đánh giá request với **từng rule theo thứ tự ưu tiên**, bắt đầu từ rule có **số nhỏ nhất**.
- Mỗi rule gồm **điều kiện** cần thỏa và **hành động** thực hiện khi điều kiện thỏa.
- Cơ chế định tuyến linh hoạt này cho phép triển khai các mẫu phân phối traffic phức tạp, hỗ trợ nhiều ứng dụng/microservice sau một load balancer, và tùy biến xử lý request theo yêu cầu riêng của ứng dụng.

## Cơ bản về rule

- Mỗi rule gồm: **priority**, **action**, **condition**, và **transform** (tùy chọn).
- Mỗi **action** có một type và thông tin cần để thực hiện.
- Mỗi **condition** có một type và thông tin cần để đánh giá.
- Mỗi **transform** có một regular expression để so khớp và một chuỗi thay thế.
- Regex dùng trong condition và transform **không hỗ trợ**: lookahead, lookbehind, backreference, atomic group, possessive quantifier, subroutine, recursion, và Unicode character class (như `\p{L}`).
- Khi tạo listener, bạn định nghĩa action cho **default rule**. Default rule **không có condition hay transform**. Nếu không rule nào khác thỏa điều kiện, action của default rule được thực hiện.
- Rule được đánh giá theo thứ tự priority **từ thấp đến cao**. Default rule đánh giá **cuối cùng**; **không đổi được** priority của default rule.
- Mỗi rule phải có **đúng một** trong các action: `forward`, `redirect`, `fixed-response`, và nó phải là **action thực hiện cuối cùng**.
- Mỗi rule (trừ default) có thể có tùy chọn **một** trong mỗi condition: `host-header`, `http-request-method`, `path-pattern`, `source-ip`; và có thể có **một hoặc cả hai** condition `http-header` và `query-string`.
- Mỗi rule (trừ default) có thể có tùy chọn **một transform host header rewrite** và **một transform URL rewrite**.
- Chỉ định được tối đa **3 chuỗi so sánh mỗi condition** và **5 mỗi rule**.

**Nội dung:**
- [Loại action](02-action-types.md)
- [Loại condition](03-condition-types.md)
- [Transform](04-transforms.md)
- [Thêm rule](05-add-rule.md)
- [Sửa rule](06-edit-rule.md)
- [Xóa rule](07-delete-rule.md)
