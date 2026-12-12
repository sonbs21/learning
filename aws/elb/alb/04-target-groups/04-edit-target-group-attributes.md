# Sửa attribute của target group ALB

> Nguồn: [Edit target group attributes for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/edit-target-group-attributes.html)

Sau khi tạo target group cho ALB, có thể sửa các attribute của nó. Danh sách attribute: xem [Attribute của target group](01-target-groups.md#attribute-của-target-group).

**Nội dung:**
- [Deregistration delay](#deregistration-delay)
- [Thuật toán định tuyến](#thuật-toán-định-tuyến)
- [Slow start mode](#slow-start-mode)
- [Health settings](#health-settings)
- [Cross-zone load balancing](#cross-zone-load-balancing)
- [Automatic Target Weights (ATW)](#automatic-target-weights-atw)
- [Sticky session](#sticky-session)
- [Hành vi kiểm tra traffic HTTP/2 của WAF](#hành-vi-kiểm-tra-traffic-http2-của-waf)
- [Chuyển tiếp lỗi HTTP/2 RST_STREAM](#chuyển-tiếp-lỗi-http2-rst_stream)

> Các bước Console bên dưới đều bắt đầu giống nhau: mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/) → **Load Balancing** > **Target Groups** → chọn tên target group để mở trang chi tiết → tab **Attributes** → **Edit**. Mục con chỉ ghi phần khác nhau.

## Deregistration delay

- ELB **ngừng gửi request** tới target đang deregister.
- Mặc định chờ **300 giây** trước khi hoàn tất deregister, để request đang xử lý kịp xong. Có thể đổi giá trị này.
- Trạng thái ban đầu của target đang deregister là **`draining`**. Hết delay → deregister hoàn tất, trạng thái **`unused`**. Nếu target thuộc **Auto Scaling group**, có thể bị terminate và thay thế.
- Nếu target đang deregister **không có request đang xử lý và không có kết nối active**, ELB hoàn tất **ngay**, không chờ hết delay. Tuy vậy, trạng thái vẫn hiện `draining` tới khi hết delay, rồi mới thành `unused`.
- Nếu target đang deregister **đóng kết nối trước khi hết delay**, client nhận **lỗi 500-level**.

**Console:** ở pane **Target deregistration management**, nhập giá trị mới cho **Deregistration delay** → **Save changes**.

**AWS CLI** — lệnh [`modify-target-group-attributes`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/modify-target-group-attributes.html) với attribute `deregistration_delay.timeout_seconds`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=deregistration_delay.timeout_seconds,Value=60"
```

**CloudFormation** — cập nhật [`AWS::ElasticLoadBalancingV2::TargetGroup`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-targetgroup.html):

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "deregistration_delay.timeout_seconds"
          Value: "60"
```

## Thuật toán định tuyến

- **Routing algorithm** là cách load balancer chọn target nhận request.
- Mặc định **round robin**; có thêm **least outstanding requests** và **weighted random**.
- Mỗi target group chỉ có **một thuật toán active**, nhưng đổi được bất kỳ lúc nào.
- Bật **sticky session** → thuật toán chỉ chọn **target ban đầu**; request sau của cùng client đi tới cùng target, **bỏ qua** thuật toán.
- Bật **target optimizer** → chỉ dùng được **round robin**.

**Round robin**
- Phân phối request **đều** cho các target khỏe, **theo thứ tự tuần tự**.
- Dùng khi request **tương tự nhau về độ phức tạp**, target có **capacity tương đương**, hoặc muốn chia đều.

**Least outstanding requests**
- Gửi request tới target có **ít request đang xử lý nhất**.
- Dùng khi độ phức tạp request **khác nhau** hoặc capacity target **khác nhau**.
- HTTP/2 tới target HTTP/1.1: load balancer chuyển mỗi request HTTP/2 thành **nhiều request HTTP/1.1**; thuật toán coi mỗi cái là **một request riêng**.
- WebSocket: target được chọn bằng thuật toán này; sau đó mọi message đi qua **kết nối đó**.
- **Không** dùng chung với **slow start mode**.

**Weighted random**
- Phân phối request đều cho target khỏe, **theo thứ tự ngẫu nhiên**.
- Hỗ trợ **ATW anomaly mitigation**.
- **Không** dùng chung với **slow start mode**, **không** dùng chung với **sticky session**.

**Console:** ở pane **Traffic configuration**, mục **Load balancing algorithm**, chọn **Round robin**, **Least outstanding requests** hoặc **Weighted random** → **Save changes**.

**AWS CLI** — attribute `load_balancing.algorithm.type`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=load_balancing.algorithm.type,Value=least_outstanding_requests"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "load_balancing.algorithm.type"
          Value: "least_outstanding_requests"
```

## Slow start mode

- Mặc định target nhận **đủ phần request** ngay khi đăng ký và qua health check ban đầu.
- **Slow start** cho target thời gian **warm up**: load balancer **tăng tuyến tính** số request gửi tới target.
- Target vào slow start khi được target group coi là **khỏe**; thoát khi **hết thời gian slow start** hoặc trở nên **không khỏe**. Thoát xong → nhận đủ phần.

**Lưu ý:**
- Bật slow start **không** đưa các target **đã khỏe** vào slow start.
- Bật slow start trên target group **rỗng** rồi đăng ký target bằng **một thao tác** → các target đó **không** vào slow start. Target mới chỉ vào slow start khi có **ít nhất một target khỏe không ở slow start**.
- Deregister target đang slow start → target **thoát** slow start. Đăng ký lại → vào lại slow start khi khỏe.
- Target đang slow start trở nên không khỏe → thoát slow start; khỏe lại → vào lại slow start.
- **Không** bật slow start với **least outstanding requests** hoặc **weighted random**.

**Console:** ở pane **Traffic configuration**, nhập giá trị mới cho **Slow start duration** (nhập **0** để tắt) → **Save changes**.

**AWS CLI** — attribute `slow_start.duration_seconds`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=slow_start.duration_seconds,Value=30"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "slow_start.duration_seconds"
          Value: "30"
```

## Health settings

- Mặc định ALB giám sát sức khỏe target và định tuyến tới target khỏe.
- Khi **không đủ target khỏe**, load balancer gửi traffic tới **mọi target đã đăng ký** — gọi là **fail open**.
- Health settings của target group định nghĩa **ngưỡng** cho **DNS failover** và **routing failover**. Xem [Sức khỏe target group](01-target-groups.md#sức-khỏe-target-group).

**Console:**
1. Mở trang chi tiết target group → tab **Attributes** → **Edit**.
2. Kiểm tra **cross-zone load balancing** đang bật hay tắt; cập nhật nếu cần để đủ capacity khi một zone hỏng.
3. Mở **Target group health requirements**.
4. Ở **Configuration type**, khuyến nghị chọn **Unified configuration** (cùng ngưỡng cho cả hai hành động).
5. Ở **Healthy state requirements**, chọn một:
   - **Minimum healthy target count** — nhập số từ **1** tới số target tối đa trong target group.
   - **Minimum healthy target percentage** — nhập số **1–100**.
6. Chọn **Save changes**.

**AWS CLI** — ví dụ đặt ngưỡng khỏe **50%** cho cả hai hành động:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes \
        "Key=target_group_health.dns_failover.minimum_healthy_targets.percentage,Value=50" \
        "Key=target_group_health.unhealthy_state_routing.minimum_healthy_targets.percentage,Value=50"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "target_group_health.dns_failover.minimum_healthy_targets.percentage"
          Value: "50"
        - Key: "target_group_health.unhealthy_state_routing.minimum_healthy_targets.percentage"
          Value: "50"
```

## Cross-zone load balancing

- Các node của load balancer phân phối request tới target đã đăng ký.
- **Bật cross-zone** → mỗi node phân phối traffic tới target ở **mọi AZ** đã đăng ký.
- **Tắt cross-zone** → mỗi node chỉ phân phối tới target ở **AZ của nó**. Lý do tắt: muốn **failure domain theo zone** thay vì theo Region, để zone khỏe không bị ảnh hưởng bởi zone hỏng, hoặc cải thiện **latency**.
- Với ALB, cross-zone **luôn bật ở mức load balancer** và **không tắt được** ở đó.
- Ở mức target group, mặc định **theo thiết lập load balancer**; có thể **ghi đè** bằng cách **tắt** cross-zone ở mức target group.

**Lưu ý:**
- **Target stickiness không hỗ trợ** khi tắt cross-zone.
- **Lambda làm target không hỗ trợ** khi tắt cross-zone.
- Tắt cross-zone bằng API `ModifyTargetGroupAttributes` **báo lỗi** nếu có target đặt `AvailabilityZone` là `all`.
- Khi đăng ký target, tham số `AvailabilityZone` là bắt buộc. Giá trị AZ cụ thể chỉ được phép khi **tắt** cross-zone; nếu không, tham số bị bỏ qua và coi là `all`.

**Best practice:**
- Lên kế hoạch **đủ capacity** ở mọi AZ dự kiến dùng, **cho từng target group**. Không làm được → **giữ cross-zone bật**.
- Nhiều target group → đảm bảo tất cả **tham gia cùng các AZ** trong Region. Một AZ **rỗng** khi tắt cross-zone gây **lỗi 503** cho mọi request HTTP vào AZ đó.
- Tránh **subnet rỗng**: ALB vẫn công bố IP zone qua DNS cho subnet rỗng, gây **lỗi 503**.
- Target group tắt cross-zone có đủ capacity mỗi AZ, nhưng mọi target ở một AZ trở nên không khỏe: khi ít nhất một target group có mọi target không khỏe, **IP của node load balancer bị gỡ khỏi DNS**. Khi target group có lại ít nhất một target khỏe, IP được **khôi phục**.

### Tắt cross-zone load balancing
Tắt được bất kỳ lúc nào.

**Console:** ở pane **Target selection configuration**, chọn **Off** cho **Cross-zone load balancing** → **Save changes**.

**AWS CLI** — attribute `load_balancing.cross_zone.enabled` = `false`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=load_balancing.cross_zone.enabled,Value=false"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "load_balancing.cross_zone.enabled"
          Value: "false"
```

### Bật cross-zone load balancing
Bật được bất kỳ lúc nào. Thiết lập ở **target group ghi đè** thiết lập ở load balancer.

**Console:** ở pane **Target selection configuration**, chọn **On** cho **Cross-zone load balancing** → **Save changes**.

> Ghi chú người dịch: trang gốc đặt tiêu đề thủ tục này là "To turn off cross-zone load balancing" (chép nhầm); các bước thực chất là **bật**.

**AWS CLI** — `load_balancing.cross_zone.enabled` = `true`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=load_balancing.cross_zone.enabled,Value=true"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "load_balancing.cross_zone.enabled"
          Value: "true"
```

## Automatic Target Weights (ATW)

- **ATW** liên tục giám sát target, phát hiện **sai lệch hiệu năng đáng kể** (gọi là **anomaly**), và điều chỉnh traffic động bằng **phát hiện bất thường theo thời gian thực**.
- ATW chạy **anomaly detection** cho **mọi ALB** trong account một cách tự động.
- **Anomaly mitigation** giảm traffic tới target bất thường để chúng hồi phục.
- Mục tiêu: **tối đa** tỉ lệ thành công từng target, **tối thiểu** tỉ lệ lỗi của target group.

**Lưu ý:**
- Anomaly detection giám sát **response HTTP 5xx** từ target và **lỗi kết nối** tới target. **Luôn bật**, **không tắt được**.
- ATW **không hỗ trợ** target Lambda.

### Anomaly detection
- So sánh **tỉ lệ lỗi** (lỗi kết nối và mã lỗi HTTP) của từng target với các target **cùng target group**. Target có tỉ lệ lỗi cao hơn đáng kể bị coi là **anomalous**.
- Cần **ít nhất 3 target khỏe** trong target group.
- Target phải qua health check trước khi nhận traffic; khi đã nhận traffic, ATW giám sát và **công bố kết quả liên tục**.
- Giá trị: **`normal`** (không có bất thường), **`anomalous`** (có bất thường).
- Kết quả ATW **độc lập** với health check: target có thể qua mọi health check mà vẫn **anomalous**. Bị anomalous **không** đổi trạng thái health check.

**Console — xem kết quả:** trang chi tiết target group → tab **Targets** → bảng **Registered targets**, cột **Anomaly detection result**.

**AWS CLI** — lệnh [`describe-target-health`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-target-health.html) với `--include AnomalyDetection`:

```bash
aws elbv2 describe-target-health \
    --target-group-arn target-group-arn \
    --include AnomalyDetection
```

### Anomaly mitigation
- Tự động **chuyển traffic ra khỏi** target bất thường để chúng hồi phục.
- **Yêu cầu:** chỉ có với thuật toán **Weighted random**.
- Trong quá trình mitigation:
  - ATW điều chỉnh traffic tới target bất thường **định kỳ mỗi 5 giây**.
  - Giảm traffic tới target bất thường tới **mức tối thiểu** cần cho mitigation.
  - Target không còn bị đánh dấu bất thường được **tăng dần** traffic tới khi **ngang bằng** target bình thường.

**Console — bật:**
1. Mở trang chi tiết target group → tab **Attributes** → **Edit**.
2. Ở pane **Traffic configuration**, đảm bảo **Load balancing algorithm** là **Weighted random**. Khi chọn weighted random lần đầu, anomaly mitigation **bật mặc định**.
3. Ở **Anomaly mitigation**, đảm bảo đã chọn **Turn on anomaly mitigation**.
4. Chọn **Save changes**.

**AWS CLI** — dùng `modify-target-group-attributes` với attribute `load_balancing.algorithm.anomaly_mitigation`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=load_balancing.algorithm.type,Value=weighted_random" \
                 "Key=load_balancing.algorithm.anomaly_mitigation,Value=on"
```

> Ghi chú người dịch: code block CLI ở trang gốc bị cắt (chỉ có `aws elbv2`). Lệnh trên do người dịch dựng lại từ tên attribute trong trang và [bảng attribute](01-target-groups.md#attribute-của-target-group) — **chưa kiểm tra chạy thực**.

**Trạng thái mitigation:** `yes` (đang mitigation), `no` (không).
- **Console:** trang chi tiết target group → tab **Targets** → bảng **Registered targets**, cột **Mitigation in effect**.
- **AWS CLI:** cùng lệnh `describe-target-health --include AnomalyDetection` như trên.

## Sticky session

- Mặc định ALB định tuyến **từng request độc lập** theo thuật toán.
- **Sticky session** (còn gọi **session affinity**) **gắn session của user với một target cụ thể**, để mọi request trong session đi tới cùng target. Hữu ích với server **giữ state** để phục vụ client liên tục.
- Client phải **hỗ trợ cookie**.
- Hai loại cookie: **duration-based** (cookie `AWSALB` do load balancer sinh) và **application-based** (cookie của ứng dụng).
- Stickiness cấu hình **theo target group**; có thể kết hợp các loại (và "không sticky") giữa các target group.
- Chọn theo thời gian user cần gắn với một target:
  - Ứng dụng **có session cookie riêng** → dùng **application-based**; cookie load balancer tôn trọng thời hạn cookie ứng dụng.
  - **Không có** → dùng **duration-based**, tự đặt thời hạn.
- Nội dung cookie do load balancer sinh được **mã hóa bằng key xoay vòng** — **không giải mã hay sửa được**.
- Với cả hai loại, ALB **reset thời hạn cookie sau mỗi request**. Cookie hết hạn → session không còn sticky; client nên xóa cookie khỏi kho cookie.

**Yêu cầu:**
- Load balancer HTTP/HTTPS.
- Ít nhất một instance khỏe ở **mỗi AZ**.

**Lưu ý:**
- **Không hỗ trợ** khi **tắt cross-zone**. Bật stickiness khi cross-zone tắt sẽ **thất bại**.
- Cookie application-based: tên cookie đặt **riêng cho từng target group**. Cookie duration-based: tên **luôn là `AWSALB`** trên mọi target group.
- **Nhiều lớp ALB:** cookie application-based bật được stickiness ở **mọi lớp**; cookie duration-based chỉ ở **một lớp** (vì chỉ có tên `AWSALB`).
- ALB nhận **cả** cookie `AWSALBCORS` và `AWSALB` → giá trị `AWSALBCORS` **được ưu tiên**.
- Application-based stickiness **không hoạt động** với **weighted target group**.
- Action **forward** có nhiều target group mà một trong số đó bật stickiness → **phải bật stickiness ở mức target group** (xem [Forward action](../03-listeners/07-listener-rules/02-action-types.md#forward-action)).
- **WebSocket** vốn đã sticky: target trả **HTTP 101** để chấp nhận upgrade được dùng cho cả kết nối WebSocket; sau upgrade, cookie stickiness **không dùng**.
- ALB dùng attribute **`Expires`** trong header cookie, **không** dùng `Max-Age`.
- ALB **không hỗ trợ** cookie value **URL encode**.
- Request mới tới khi target đang **draining** do deregister → request được chuyển tới **target khỏe**.
- **Không hỗ trợ** khi bật **target optimizer**.

### Duration-based stickiness
- Dùng cookie **`AWSALB`** do load balancer sinh để gắn session với target.
- Request đầu tiên: load balancer chọn target bằng thuật toán, tạo cookie `AWSALB` mã hóa thông tin target, **mã hóa cookie** và gửi trong response.
- Thời hạn cookie `AWSALB` là **7 ngày**, **không cấu hình được**.
- Request sau có cookie → đi tới cùng target.
- Cookie **không giải mã được**, hoặc trỏ tới target **đã deregister** hoặc **không khỏe** → load balancer chọn target mới và **cập nhật cookie**.
- **CORS:** một số trình duyệt cần `SameSite=None; Secure` để bật stickiness. Load balancer **luôn sinh thêm** cookie **`AWSALBCORS`** (cùng thông tin + attribute `SameSite`). Client nhận **cả hai** cookie, kể cả với request không phải CORS.

**Console:** ở **Target selection configuration**: chọn **Turn on stickiness** → **Stickiness type** = **Load balancer generated cookie** → **Stickiness duration** từ **1 giây tới 7 ngày** → **Save changes**.

**AWS CLI** — attribute `stickiness.enabled` và `stickiness.lb_cookie.duration_seconds`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes \
        "Key=stickiness.enabled,Value=true" \
        "Key=stickiness.lb_cookie.duration_seconds,Value=300"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "stickiness.enabled"
          Value: "true" 
        - Key: "stickiness.lb_cookie.duration_seconds"
          Value: "300"
```

### Application-based stickiness
- Cho phép **tự định nghĩa** tiêu chí stickiness.
- Request đầu tiên được định tuyến bằng thuật toán. Target phải **đặt cookie ứng dụng tùy chỉnh** có tên **khớp** tên cấu hình trên load balancer. Cookie có thể có attribute bất kỳ ứng dụng cần.
- ALB thấy cookie tùy chỉnh → tự sinh **cookie ứng dụng mã hóa** để lưu thông tin stickiness — **mỗi target group** bật application-based stickiness có một cookie như vậy.
- Cookie của load balancer **không sao chép** attribute của cookie tùy chỉnh; thời hạn **7 ngày**, **không cấu hình được**.
- ALB **chỉ kiểm tra tên** cookie khớp; **không** kiểm tra value hay thời hạn của cookie tùy chỉnh. Tên khớp → gửi **cả hai** cookie (tùy chỉnh và do load balancer sinh) cho client.
- Request sau phải gửi **cả hai** cookie. Load balancer giải mã cookie của nó, kiểm tra **stickiness duration** còn hiệu lực, rồi định tuyến tới cùng target. Cookie tùy chỉnh được chuyển tới target **nguyên vẹn**.
- Mỗi response **reset** thời hạn cookie load balancer và stickiness duration. Stickiness chỉ giữ được khi chúng **chưa hết hạn**.
- Target **hỏng** hoặc **không khỏe** → load balancer chọn target khỏe mới bằng thuật toán; session **gắn với target mới**, kể cả khi target cũ hồi phục.
- **CORS:** load balancer thêm `SameSite=None; Secure` vào cookie ứng dụng của load balancer **chỉ với user agent Chromium 80 trở lên**.
- **Giới hạn kích thước:** trình duyệt thường giới hạn cookie **4K**. Cookie ứng dụng > 4K được **chia shard**. ALB hỗ trợ cookie tới **16K** → tối đa **4 shard**. Tên shard bắt đầu bằng `AWSALBAPP-` + số mảnh: cookie 0–4K → `AWSALBAPP-0`; 4–8K → `AWSALBAPP-0`, `AWSALBAPP-1`; v.v.

**Console:** ở **Target selection configuration**: **Turn on stickiness** → **Stickiness type** = **Application-based cookie** → **Stickiness duration** 1 giây – 7 ngày → **App cookie name** (không dùng `AWSALB`, `AWSALBAPP`, `AWSALBTG` — dành cho load balancer) → **Save changes**.

**AWS CLI** — các attribute `stickiness.enabled`, `stickiness.type`, `stickiness.app_cookie.cookie_name`, `stickiness.app_cookie.duration_seconds`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes \
        "Key=stickiness.enabled,Value=true" \
        "Key=stickiness.type,Value=app_cookie" \
        "Key=stickiness.app_cookie.cookie_name,Value=my-cookie-name" \
        "Key=stickiness.app_cookie.duration_seconds,Value=300"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes: 
        - Key: "stickiness.enabled"
          Value: "true" 
        - Key: "stickiness.type"
          Value: "app_cookie" 
        - Key: "stickiness.app_cookie.cookie_name"
          Value: "my-cookie-name" 
        - Key: "stickiness.app_cookie.duration_seconds"
          Value: "300"
```

**Cân bằng lại thủ công:** khi scale up thêm nhiều target, stickiness có thể làm tải **không đều**. Hai cách:
- Đặt thời hạn cookie ứng dụng về **thời điểm trước hiện tại** → client không gửi cookie nữa, stickiness được thiết lập lại.
- Đặt application-based stickiness duration **rất ngắn** trên load balancer (ví dụ **1 giây**) → ALB buộc thiết lập lại stickiness dù cookie của target chưa hết hạn.

## Hành vi kiểm tra traffic HTTP/2 của WAF

- **Mặc định**, khi ALB tích hợp **AWS WAF**, WAF kiểm tra request HTTP/2 **ngay lập tức** với dữ liệu đang có. Hỗ trợ **bidirectional streaming** (server phải phản hồi trước khi client gửi xong) và tránh timeout cho ứng dụng real-time.
- **Tùy chọn:** ALB **gom các HTTP/2 data frame** trước khi WAF kiểm tra. Giúp chống bypass kiểu kẻ tấn công **chia payload độc hại qua nhiều data frame**. Dùng cho ứng dụng request-response thông thường (client gửi xong request mới chờ response), để WAF kiểm tra **toàn bộ payload**.

**Console:** ở **WAF HTTP/2 traffic inspection behavior**, chọn mode kiểm tra → **Save changes**.

**AWS CLI** — attribute `waf.http2.traffic_inspection_behavior`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=waf.http2.traffic_inspection_behavior,Value=inspect_after_sufficient_data"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      ProtocolVersion: HTTP2
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes:
        - Key: "waf.http2.traffic_inspection_behavior"
          Value: "inspect_after_sufficient_data"
```

## Chuyển tiếp lỗi HTTP/2 RST_STREAM

- **Mặc định**, khi target HTTP/2 hoặc gRPC kết thúc stream bằng lỗi **`RST_STREAM`**, load balancer trả **HTTP 502 (Bad Gateway)** cho client — **che** lỗi thật của target.
- **Bật** → load balancer chuyển mã lỗi `RST_STREAM` của target tới client với các mã: **`REFUSED_STREAM`**, **`CANCEL`**, **`ENHANCE_YOUR_CALM`**, **`INTERNAL_ERROR`**. Client gRPC/HTTP/2 thấy đúng lỗi và xử lý phù hợp.
- Chỉ áp dụng cho target group protocol version **`HTTP2`** hoặc **`GRPC`**. **Tắt mặc định**.

**Console:** ở **HTTP/2 RST_STREAM error forwarding**, bật hoặc tắt → **Save changes**.

**AWS CLI** — attribute `routing.http2.rst_stream_error_forwarding.enabled`:

```bash
aws elbv2 modify-target-group-attributes \
    --target-group-arn target-group-arn \
    --attributes "Key=routing.http2.rst_stream_error_forwarding.enabled,Value=true"
```

**CloudFormation:**

```yaml
Resources:
  myTargetGroup:
    Type: 'AWS::ElasticLoadBalancingV2::TargetGroup'
    Properties:
      Name: my-target-group
      Protocol: HTTP
      ProtocolVersion: HTTP2
      Port: 80
      TargetType: ip
      VpcId: !Ref myVPC
      TargetGroupAttributes:
        - Key: "routing.http2.rst_stream_error_forwarding.enabled"
          Value: "true"
```
