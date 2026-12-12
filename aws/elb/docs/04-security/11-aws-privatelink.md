# Truy cập Elastic Load Balancing qua interface endpoint (AWS PrivateLink)

> Nguồn: [Access Elastic Load Balancing using an interface endpoint (AWS PrivateLink)](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/load-balancer-vpc-endpoints.html)

- Bạn có thể tạo kết nối **private** giữa VPC và **ELB API** bằng **interface VPC endpoint**. Khi đó gọi ELB API từ VPC **không cần** internet gateway, NAT instance hay kết nối VPN.
- Endpoint hỗ trợ ELB **API version 2015-12-01** và **2012-06-01** — dùng để tạo và quản lý load balancer.
- Interface VPC endpoint chạy trên nền [AWS PrivateLink](https://aws.amazon.com/privatelink/), cho phép truy cập dịch vụ AWS bằng **IP private**.

> **Giới hạn:** AWS PrivateLink **không hỗ trợ Network Load Balancer có hơn 50 listener**.

## Tạo interface endpoint cho ELB

Tạo endpoint với **tên dịch vụ** sau:

```
com.amazonaws.region.elasticloadbalancing
```

Xem [Create an interface endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html) trong AWS PrivateLink Guide.

## Tạo VPC endpoint policy cho ELB

Bạn có thể gắn **policy** vào VPC endpoint để kiểm soát truy cập ELB API. Policy quy định:

- **Principal** được thực hiện hành động.
- **Hành động** được thực hiện.
- **Tài nguyên** mà hành động áp dụng.

Ví dụ: **cấm mọi người tạo load balancer** qua endpoint, nhưng **cho phép mọi hành động khác**:

```json
{
   "Statement": [
        {
            "Action": "*",
            "Effect": "Allow",
            "Resource": "*",
            "Principal": "*"
        },
        {
            "Action": "elasticloadbalancing:CreateLoadBalancer",
            "Effect": "Deny",
            "Resource": "*",
            "Principal": "*"
        }
    ]
}
```

Xem [Control access to services using endpoint policies](https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-access.html) trong AWS PrivateLink Guide.
