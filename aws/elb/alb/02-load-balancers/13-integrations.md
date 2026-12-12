# Tích hợp cho ALB

> Nguồn: [Integrations for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-integrations.html)

Có thể tối ưu kiến trúc ALB bằng cách tích hợp với các dịch vụ AWS khác để tăng hiệu năng, bảo mật và tính sẵn sàng của ứng dụng.

**Nội dung:**
- [Amazon Application Recovery Controller (ARC)](#amazon-application-recovery-controller-arc)
- [Amazon CloudFront + AWS WAF](#amazon-cloudfront--aws-waf)
- [AWS Global Accelerator](#aws-global-accelerator)
- [AWS Config](#aws-config)
- [AWS WAF](#aws-waf)

## Amazon Application Recovery Controller (ARC)

ARC giúp **chuyển traffic** của load balancer khỏi một AZ bị suy giảm sang AZ khỏe trong cùng Region. Dùng **zonal shift** giảm thời gian và mức độ ảnh hưởng mà sự cố điện, phần cứng hay phần mềm trong một AZ gây ra cho ứng dụng. Xem [Zonal shift](11-zonal-shift/01-zonal-shift.md).

## Amazon CloudFront + AWS WAF

- **Amazon CloudFront** giúp cải thiện hiệu năng, tính sẵn sàng và bảo mật cho ứng dụng. CloudFront đóng vai trò **điểm vào duy nhất, phân tán** cho ứng dụng web dùng ALB. Nó mở rộng tầm với của ALB **ra toàn cầu**, phục vụ người dùng từ **edge location** gần nhất, giảm độ trễ. **Cache tự động** ở edge giảm tải đáng kể cho ALB, cải thiện hiệu năng và khả năng mở rộng.
- Tích hợp **một cú nhấp** trong ELB console tạo một **CloudFront distribution** kèm các **bảo vệ AWS WAF khuyến nghị**, và gắn nó với ALB. Bảo vệ AWS WAF chặn các khai thác web phổ biến **trước khi tới load balancer**. Truy cập distribution và security dashboard từ tab **Integrations** của load balancer. Xem [Manage AWS WAF security protections in the CloudFront security dashboard](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/security-dashboard.html) và [Introducing CloudFront Security Dashboard](https://aws.amazon.com/blogs/networking-and-content-delivery/introducing-cloudfront-security-dashboard-a-unified-cdn-and-security-experience/).
- **Best practice bảo mật:** cấu hình security group của ALB internet-facing **chỉ cho phép inbound từ AWS-managed prefix list của CloudFront**, và xóa mọi rule inbound khác. Xem [Use the CloudFront managed prefix list](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/LocationsOfEdgeServers.html), [Configure CloudFront to add a custom HTTP header to requests](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/restrict-access-to-load-balancer.html#restrict-alb-add-custom-header) và [Configure an Application Load Balancer to only forward requests that contain a specific header](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/restrict-access-to-load-balancer.html#restrict-alb-route-based-on-header).

> **Lưu ý:** CloudFront chỉ hỗ trợ ACM certificate ở Region **US East (N. Virginia) `us-east-1`**. Nếu HTTPS listener của ALB dùng ACM certificate ở Region khác `us-east-1`, bạn phải **đổi kết nối origin của CloudFront từ HTTPS sang HTTP**, hoặc **cấp ACM certificate ở `us-east-1`** và gắn vào CloudFront distribution.

## AWS Global Accelerator

Để tối ưu tính sẵn sàng, hiệu năng và bảo mật, tạo **accelerator** cho load balancer. Accelerator dẫn traffic qua **mạng toàn cầu của AWS** tới các **IP tĩnh** đóng vai trò endpoint cố định ở Region gần client nhất. Global Accelerator được bảo vệ bởi **Shield Standard**, giảm downtime và độ trễ do tấn công DDoS. Xem [Adding an accelerator when you create a load balancer](https://docs.aws.amazon.com/global-accelerator/latest/dg/about-accelerators.alb-accelerator.html).

## AWS Config

Để tối ưu giám sát và tuân thủ, thiết lập **AWS Config**. AWS Config cho cái nhìn chi tiết về cấu hình resource AWS trong account — gồm quan hệ giữa các resource và cấu hình trong quá khứ, để thấy cấu hình và quan hệ thay đổi theo thời gian. AWS Config đơn giản hóa kiểm toán, tuân thủ và xử lý sự cố. Xem [AWS Config Developer Guide](https://docs.aws.amazon.com/config/latest/developerguide/).

## AWS WAF

- Dùng **AWS WAF** với ALB để **cho phép hoặc chặn** request dựa trên rule trong **web ACL**.
- **Mặc định**, nếu load balancer **không nhận được response từ AWS WAF**, nó trả **HTTP 500** và **không chuyển tiếp** request. Nếu cần chuyển tiếp request tới target dù không liên lạc được AWS WAF, bật **AWS WAF fail open** (attribute `waf.fail_open.enabled`).

### Web ACL định sẵn

Khi bật tích hợp AWS WAF, có thể chọn **tự động tạo web ACL mới với rule định sẵn**. Web ACL định sẵn gồm **3 AWS managed rule** chống các mối đe dọa phổ biến nhất:
- **`AWSManagedRulesAmazonIpReputationList`** — chặn IP thường gắn với bot hoặc mối đe dọa khác. Xem [Amazon IP reputation list managed rule group](https://docs.aws.amazon.com/waf/latest/developerguide/aws-managed-rule-groups-ip-rep.html#aws-managed-rule-groups-ip-rep-amazon).
- **`AWSManagedRulesCommonRuleSet`** — **core rule set (CRS)**, bảo vệ trước nhiều lỗ hổng, gồm các lỗ hổng rủi ro cao và phổ biến trong [OWASP Top 10](https://owasp.org/www-project-top-ten/). Xem [Core rule set (CRS) managed rule group](https://docs.aws.amazon.com/waf/latest/developerguide/aws-managed-rule-groups-baseline.html#aws-managed-rule-groups-baseline-crs).
- **`AWSManagedRulesKnownBadInputsRuleSet`** — chặn các mẫu request **đã biết là không hợp lệ**, gắn với khai thác hoặc dò tìm lỗ hổng. Xem [Known bad inputs managed rule group](https://docs.aws.amazon.com/waf/latest/developerguide/aws-managed-rule-groups-baseline.html#aws-managed-rule-groups-baseline-known-bad-inputs).

Xem thêm [Using web ACLs in AWS WAF](https://docs.aws.amazon.com/waf/latest/developerguide/web-acl.html).

> **Lưu ý:** Xem lại cài đặt **WAF HTTP/2 traffic inspection behavior** — điều khiển **khi nào** AWS WAF kiểm tra body của request HTTP/2 cho ALB. Thời điểm kiểm tra ảnh hưởng cả phạm vi bảo mật lẫn khả năng tương thích với các kiểu giao tiếp của ứng dụng. Cấu hình ở trang **Edit target group attributes** của target group, mục **WAF HTTP/2 traffic inspection behavior**.
