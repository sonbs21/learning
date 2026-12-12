# Quota của ALB

> Nguồn: [Quotas for your Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-limits.html)

- AWS account có **quota mặc định** (trước đây gọi là **limit**) cho mỗi dịch vụ. Trừ khi ghi khác, quota tính **theo Region**. Một số quota **tăng được**.
- Xem quota: mở **Service Quotas console** → **AWS services** → **Elastic Load Balancing**. Hoặc dùng lệnh [`describe-account-limits`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/describe-account-limits.html).
- Yêu cầu tăng: dùng Service Quotas console; với quota chưa có trong Service Quotas → mở **support case**.

## Load balancer

| Tên | Mặc định | Tăng được |
|---|---|---|
| ALB mỗi Region | 50 | Có |
| Certificate mỗi ALB (không tính default certificate) | 25 | Có |
| Listener mỗi ALB | 50 | Có |
| Target group mỗi action mỗi ALB | 5 | Không |
| Target group mỗi ALB | 100 | Không |
| Target mỗi ALB | 1.000 | Có |

## Target group

| Tên | Mặc định | Tăng được |
|---|---|---|
| Target group mỗi Region | 3.000 * | Có |
| Target mỗi target group mỗi Region (instance hoặc IP) | 1.000 | Có |
| Target mỗi target group mỗi Region (Lambda function) | 1 | Không |
| Load balancer mỗi target group | 1 | Không |

\* Quota này **dùng chung** giữa ALB và Network Load Balancer.

## Rule

| Tên | Mặc định | Tăng được |
|---|---|---|
| Rule mỗi ALB (không tính default rule) | 100 | Có |
| Condition value mỗi rule | 5 | Không |
| Condition wildcard mỗi rule | 6 | Không |
| Match evaluation mỗi rule | 5 | Không |

> Ghi chú người dịch: bảng quota ghi **6** wildcard mỗi rule, trong khi bài [Loại condition](03-listeners/07-listener-rules/03-condition-types.md) ghi **5** — hai trang gốc không khớp; kiểm tra bằng Service Quotas khi cần.

## Trust store

| Tên | Mặc định | Tăng được |
|---|---|---|
| Trust store mỗi account | 20 | Có |
| Số listener dùng mTLS ở mode verify, mỗi load balancer | 2 | Không |

## Certificate

Áp dụng cho certificate, kể cả quảng bá tên CA certificate và CRL:

| Tên | Mặc định | Tăng được |
|---|---|---|
| Kích thước CA certificate | 16 KB | Không |
| CA certificate mỗi trust store | 25 | Có |
| Kích thước subject của CA certificate mỗi trust store | 10.000 | Có |
| Độ sâu tối đa của chuỗi certificate | 4 | Không |
| Revocation entry mỗi trust store | 500.000 | Có |
| Kích thước file revocation list | 50 MB | Không |
| Revocation list mỗi trust store | 30 | Có |
| Kích thước TLS message | 64 K | Không |

## HTTP header

| Tên | Mặc định | Tăng được |
|---|---|---|
| Request line | 16 K | Không |
| Một header | 16 K | Không |
| Toàn bộ response header | 32 K | Không |
| Toàn bộ request header | 64 K | Không |

## Load Balancer Capacity Unit (LCU)

| Tên | Mặc định | Tăng được |
|---|---|---|
| LCU reserved mỗi ALB | 15.000 | Có |
| LCU reserved mỗi Region | 0 | Có |

Xem [LCU reservation](02-load-balancers/12-lcu-reservations/01-lcu-reservations.md).
