# Spring Cloud – Khác biệt giữa Load Balancer phía client và phía server

> Nguồn: https://www.geeksforgeeks.org/advance-java/spring-cloud-difference-between-client-side-and-server-side-load-balancer/

Spring Cloud có sẵn hỗ trợ cài đặt cân bằng tải trong kiến trúc microservices, giúp phân phối request hiệu quả qua nhiều instance của service. Nó hỗ trợ cả hai cách tiếp cận cân bằng tải phía client và phía server; mỗi cách đưa ra một hướng khác nhau để quản lý lưu lượng và cải thiện khả năng mở rộng của hệ thống.

- Cân bằng tải phía client phân phối request bằng logic nằm trong client (ví dụ Spring Cloud LoadBalancer).
- Cân bằng tải phía server dùng một server hoặc proxy tập trung (ví dụ NGINX, AWS Elastic Load Balancer) để định tuyến request.
- Giúp cải thiện hiệu năng, khả năng chịu lỗi và sử dụng tài nguyên hiệu quả trong hệ thống microservices.

### Load Balancer trong Spring Cloud

Load balancer trong Spring Cloud phân phối các request đến qua nhiều instance của service để đảm bảo hiệu năng, độ tin cậy và tính sẵn sàng tốt hơn. Nó giúp tránh quá tải server và đảm bảo xử lý lưu lượng trơn tru trong kiến trúc microservices.

- Phân phối request bằng các thuật toán như round-robin (xoay vòng) và least connections (ít kết nối nhất).
- Cải thiện khả năng mở rộng bằng cách cho phép mở rộng theo chiều ngang (thêm instance).
- Tăng khả năng chịu lỗi bằng cách chuyển lưu lượng khỏi các instance bị lỗi.
- Hỗ trợ health check để chỉ gửi lưu lượng tới các service khỏe mạnh.
- Làm việc với các công cụ như Spring Cloud LoadBalancer để cân bằng tải phía client.

*Ghi chú của người dịch: Spring Cloud LoadBalancer có sẵn các thuật toán round-robin (mặc định) và random, chứ không có least connections; least connections là thuật toán thường thấy ở các load balancer phía server như NGINX, HAProxy.*

![](https://media.geeksforgeeks.org/wp-content/uploads/20230424231946/Load-Balacer-2.png)

### Các loại Load Balancer

Có hai cách để cân bằng tải cho request.

#### 1. Load balancer phía client

Cân bằng tải phía client là cơ chế trong đó trách nhiệm phân phối request thuộc về chính client. Client giữ danh sách các instance service đang có và quyết định gọi instance nào bằng một thuật toán cân bằng tải.

- Logic cân bằng tải nằm bên trong ứng dụng client.
- Giữ danh sách các instance service (thường lấy qua service discovery).
- Dùng các thuật toán như round-robin để chọn instance đích.
- Giảm phụ thuộc vào load balancer bên ngoài, tăng tính linh hoạt.

![Client-Side Load Balancer](https://media.geeksforgeeks.org/wp-content/uploads/20230425202146/Client-Side-Load-Balacer.png)

#### 2. Load balancer phía server

Cân bằng tải phía server là cơ chế trong đó một load balancer tập trung đảm nhận việc phân phối request đến qua nhiều instance service. Client gửi request tới load balancer, rồi load balancer chuyển tiếp nó tới server backend phù hợp dựa trên một thuật toán định tuyến.

- Một load balancer chuyên dụng đứng giữa client và các service backend.
- Mọi request đều tới load balancer trước, rồi được định tuyến tới các server đang sẵn sàng.
- Dùng các thuật toán như round-robin, least connections, … để phân phối lưu lượng.
- Đơn giản hóa logic phía client vì client không phải quản lý các instance service.

![Server-Side Load Balancer](https://media.geeksforgeeks.org/wp-content/uploads/20230425203752/Server-Side-Load-Balacer.png)

### Load balancer phía client và phía server

| Đặc điểm | Load balancer phía client | Load balancer phía server |
|---|---|---|
| Định nghĩa | Logic cân bằng tải do chính client xử lý | Cân bằng tải do một server/proxy tập trung xử lý |
| Luồng request | Client tự chọn và gọi trực tiếp một instance service | Client gửi request tới load balancer, load balancer chuyển tiếp tới một server |
| Vị trí của logic | Bên trong ứng dụng client | Một thành phần bên ngoài, chuyên dụng, nằm giữa client và các service |
| Service discovery | Client lấy và giữ danh sách các instance service | Load balancer quản lý danh sách instance service |
| Phụ thuộc | Không phụ thuộc vào load balancer bên ngoài | Cần một thành phần load balancer riêng |
| Khả năng mở rộng | Mở rộng tốt với microservices nhưng làm client phức tạp hơn | Mở rộng rất tốt và dễ quản lý tập trung hơn |
| Khả năng chịu lỗi | Client xử lý logic thử lại (retry) và chuyển dự phòng (failover) | Load balancer xử lý failover và định tuyến |
| Độ trễ | Thấp hơn (giao tiếp trực tiếp) | Cao hơn một chút do thêm một bước mạng |
| Độ phức tạp | Logic phía client phức tạp hơn | Client đơn giản, độ phức tạp nằm ở server |
| Tính linh hoạt | Linh hoạt hơn (logic tùy biến theo từng client) | Kém linh hoạt hơn, cấu hình tập trung |
| Bảo trì | Khó bảo trì hơn khi có nhiều client | Dễ quản lý tập trung hơn |
| Ví dụ | Spring Cloud LoadBalancer, Netflix Ribbon | NGINX, HAProxy, AWS Elastic Load Balancer |

*Ghi chú của người dịch: Netflix Ribbon đã bị gỡ khỏi Spring Cloud từ 2020.0; với project mới chỉ còn Spring Cloud LoadBalancer.*
