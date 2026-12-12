# Kiểm tra sức khỏe target của ALB

> Nguồn: [Check the health of your Application Load Balancer targets](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/check-target-health.html)

- Có thể kiểm tra trạng thái sức khỏe của các target đăng ký với target group.
- Xử lý sự cố: xem [Target đã đăng ký không in service](../../06-troubleshooting.md#target-đã-đăng-ký-không-in-service).
- Có thể bật [health check log](../../05-monitoring/05-health-check-logs/01-health-check-logs.md) để ghi chi tiết health check vào S3.

## Console

**Kiểm tra sức khỏe target:**
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, ở **Load Balancing**, chọn **Target Groups**.
3. Chọn tên target group để mở trang chi tiết.
4. Tab **Details** hiển thị **tổng số target** và **số target theo từng trạng thái**.
5. Ở tab **Targets**, cột **Status** cho biết trạng thái từng target.
6. Nếu trạng thái khác `Healthy`, cột **Status details** có thêm thông tin.

**Nhận email khi có target không khỏe:** dùng **CloudWatch alarm** kích hoạt **Lambda function** gửi chi tiết target không khỏe. Hướng dẫn từng bước: xem blog [Identifying unhealthy targets of your load balancer](https://aws.amazon.com/blogs/networking-and-content-delivery/identifying-unhealthy-targets-of-elastic-load-balancer/).

## AWS CLI

Dùng lệnh [`describe-target-health`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-target-health.html). Ví dụ lọc output chỉ hiện target **không khỏe**, kèm reason code:

```bash
aws elbv2 describe-target-health \
    --target-group-arn target-group-arn \
    --query "TargetHealthDescriptions[?TargetHealth.State!='healthy'].[Target.Id,TargetHealth.State,TargetHealth.Reason]" \
    --output table
```

Ví dụ output:

```
----------------------------------------------
|            DescribeTargetHealth            |
+--------------+---------+-------------------+
|  172.31.0.57 |  unused |  Target.NotInUse  |
|  172.31.0.50 |  unused |  Target.NotInUse  |
+--------------+---------+-------------------+
```

## Trạng thái target và reason code

**Healthy** — không có reason code.

**Initial**
- `Elb.RegistrationInProgress` — target đang được đăng ký với load balancer.
- `Elb.InitialHealthChecking` — load balancer vẫn đang gửi **số health check tối thiểu** cần để xác định trạng thái.

**Unhealthy**
- `Target.ResponseCodeMismatch` — health check không trả về mã HTTP mong đợi.
- `Target.Timeout` — health check request hết thời gian chờ.
- `Target.FailedHealthChecks` — load balancer gặp lỗi khi thiết lập kết nối tới target, hoặc response của target **sai định dạng**.
- `Elb.InternalError` — health check thất bại do lỗi nội bộ.

**Unused**
- `Target.NotRegistered` — target chưa đăng ký với target group.
- `Target.NotInUse` — target group không được load balancer nào dùng, hoặc target ở AZ chưa bật cho load balancer.
- `Target.InvalidState` — target ở trạng thái stopped hoặc terminated.
- `Target.IpUnusable` — IP của target được **dành riêng cho load balancer**.

**Draining**
- `Target.DeregistrationInProgress` — target đang deregister và **deregistration delay** chưa hết.

**Unavailable**
- `Target.HealthCheckDisabled` — health check bị tắt cho target group.
