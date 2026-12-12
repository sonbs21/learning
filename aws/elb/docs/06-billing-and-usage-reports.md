# Mã Elastic Load Balancing trong báo cáo billing và usage

> Nguồn: [Understand codes for Elastic Load Balancing in billing and usage reports](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-billing-usage-reports.html)

- Các **mã (code)** của ELB xuất hiện trong báo cáo billing và usage của AWS. Xem các mã này giúp bạn hiểu **chi phí** và **mẫu sử dụng**. Xem giá tại [Elastic Load Balancing pricing](https://aws.amazon.com/elasticloadbalancing/pricing/).
- Đơn vị tính là **giờ (Hours)** hoặc **LCU (Load balancer Capacity Unit)**. **Mỗi loại load balancer định nghĩa LCU khác nhau** — xem chi tiết trên trang pricing.
- `region` trong mã là mã billing của Region — xem [AWS Region billing codes](https://docs.aws.amazon.com/global-infrastructure/latest/regions/aws-region-billing-codes.html).

## Application Load Balancer

| Mã | Mô tả | Đơn vị |
|---|---|---|
| `region-LoadBalancerUsage` | Thời gian chạy. | Giờ |
| `region-LCUUsage` | Số LCU đã dùng. | LCU |
| `region-IdleProvisionedLBCapacity` | Số LCU đã đặt trước (reserved) nhưng không dùng. | LCU |
| `region-TS-LoadBalancerUsage` | Thời gian **trust store** được dùng bởi **Mutual TLS**. | Giờ |
| `region-Outposts-LoadBalancerUsage` | Thời gian chạy trên **Outposts**. | Giờ |
| `region-Outposts-LCUUsage` | Số LCU đã dùng trên Outposts. | LCU |
| `region-ReservedLCUUsage` | Số LCU đã đặt trước. | LCU |

## Network Load Balancer

| Mã | Mô tả | Đơn vị |
|---|---|---|
| `region-LoadBalancerUsage` | Thời gian chạy. | Giờ |
| `region-LCUUsage` | Số LCU đã dùng. | LCU |

## Gateway Load Balancer

| Mã | Mô tả | Đơn vị |
|---|---|---|
| `region-LoadBalancerUsage` | Thời gian chạy. | Giờ |
| `region-LCUUsage` | Số LCU đã dùng. | LCU |

## Classic Load Balancer

| Mã | Mô tả | Đơn vị |
|---|---|---|
| `region-LoadBalancerUsage` | Thời gian chạy. | Giờ |
| `region-DataProcessing-Bytes` | Lượng dữ liệu đã xử lý. | GB |
| `region-IdleProvisionedLBCapacity` | Số LCU đã đặt trước nhưng không dùng. | LCU |
