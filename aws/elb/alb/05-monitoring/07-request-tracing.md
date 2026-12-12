# Request tracing cho ALB

> Nguồn: [Request tracing for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-request-tracing.html)

- Khi ALB nhận request từ client, nó **thêm hoặc cập nhật** header **`X-Amzn-Trace-Id`** trước khi gửi request tới target. Mọi dịch vụ hay ứng dụng giữa load balancer và target cũng có thể thêm/cập nhật header này.
- Dùng request tracing để **theo dõi HTTP request** từ client tới target hoặc dịch vụ khác.
- Nếu bật [access log](03-access-logs/01-access-logs.md), nội dung header `X-Amzn-Trace-Id` được **ghi vào log** (trường `trace_id`).

## Cú pháp

Header gồm các trường dạng:

```
Field=version-time-id
```

- **Field** — tên trường. Giá trị hỗ trợ: **`Root`** và **`Self`**. Ứng dụng có thể thêm **trường tùy ý** cho mục đích riêng; load balancer **giữ nguyên** nhưng **không dùng** chúng.
- **version** — phiên bản, luôn là **1**.
- **time** — epoch time tính bằng giây, **8 chữ số hex**.
- **id** — trace identifier, **24 chữ số hex**.

## Ví dụ

Header **không có** trong request → load balancer sinh header với trường **`Root`** và chuyển request đi:

```
X-Amzn-Trace-Id: Root=1-67891233-abcdef012345678912345678
```

Header **đã có trường `Root`** → load balancer chèn thêm trường **`Self`**:

```
X-Amzn-Trace-Id: Self=1-67891233-12456789abcdef012345678;Root=1-67891233-abcdef012345678912345678
```

Ứng dụng thêm **trường tùy chỉnh** → load balancer giữ cả trường đó và `Root`, chèn trường `Self`:

```
X-Amzn-Trace-Id: Self=1-67891233-12456789abcdef012345678;Root=1-67891233-abcdef012345678912345678;CalledFrom=app
```

Header đã có trường **`Self`** → load balancer **cập nhật giá trị** của `Self`.

> Ghi chú người dịch: giá trị `Self` trong 2 ví dụ trên chỉ có 23 chữ số hex (cú pháp yêu cầu 24) — có lẽ là lỗi gõ trong trang gốc, giữ nguyên.

## Giới hạn

- Load balancer cập nhật header khi **nhận request**, **không** phải khi nhận response.
- Nếu HTTP header **lớn hơn 7 KB**, load balancer viết lại header `X-Amzn-Trace-Id` **chỉ với trường `Root`**.
- Với **WebSocket**, chỉ theo dõi được **tới khi upgrade request thành công**.
