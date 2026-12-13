# API Gateway là gì?

> Nguồn: https://www.geeksforgeeks.org/system-design/what-is-api-gateway-system-design/

API Gateway là một điểm vào duy nhất, nhận request từ client và chuyển tiếp chúng tới các service backend phù hợp. Nó đơn giản hóa việc giao tiếp giữa client và server, đồng thời cung cấp khả năng kiểm soát tập trung đối với lưu lượng API.

- Cung cấp một giao diện thống nhất để truy cập các API backend.
- Hỗ trợ xác thực, giới hạn tần suất (rate limiting), ghi log và biến đổi request.

**Ví dụ:** trong một ứng dụng thương mại điện tử, API Gateway chuyển request về sản phẩm tới Product Service, request về đơn hàng tới Order Service, và request thanh toán tới Payment Service.

#### Kiến trúc API Gateway

Kiến trúc API Gateway gồm client, gateway và các service backend. Gateway quản lý request đến và chuyển tiếp chúng tới đích phù hợp.

![frame_1000002586](https://media.geeksforgeeks.org/wp-content/uploads/20261123160234719813/frame_1000002586.webp)

##### Luồng request

- Client gửi một request HTTPS tới API Gateway.
- Gateway kiểm tra request và áp dụng các chính sách đã cấu hình, như xác thực và giới hạn tần suất.
- Nó chọn service backend phù hợp dựa trên các quy tắc định tuyến.
- Service backend xử lý request và trả về response.
- Gateway gửi response lại cho client.

#### Các năng lực chính của API Gateway

API Gateway cung cấp các năng lực quản lý giao tiếp, bảo mật và lưu lượng giữa client và các service backend.

- **Định tuyến request:** chuyển request tới service backend dựa trên đường dẫn, phương thức, header hoặc các quy tắc định tuyến khác.
- **Xác thực và phân quyền:** kiểm tra API key, JWT hoặc token OAuth và áp dụng các chính sách truy cập đã cấu hình.
- **Giới hạn tần suất:** hạn chế tốc độ gửi request để ngăn lạm dụng và bảo vệ các service backend.
- **Chuyển đổi giao thức:** chuyển đổi giữa các giao thức giao tiếp được hỗ trợ, như HTTP/JSON và gRPC.
- **Gộp request:** kết hợp response từ nhiều service thành một response duy nhất cho client.
- **Caching:** lưu các response API phù hợp để giảm xử lý lặp lại ở backend.
- **Giám sát và ghi log:** ghi lại độ trễ request, tỷ lệ lỗi, mã response và các chỉ số lưu lượng.
- **Phân phối tải:** phân phối request qua các instance backend hoặc tích hợp với load balancer.

#### API Gateway trong kiến trúc microservices

Trong kiến trúc microservices, API Gateway cung cấp một giao diện chung để truy cập nhiều service độc lập. Client không cần biết địa chỉ nội bộ hay chi tiết triển khai của từng service.

**Ví dụ:** một ứng dụng thương mại điện tử dùng các service riêng cho người dùng, sản phẩm, giỏ hàng và đơn hàng. API Gateway cung cấp các service này qua một API thống nhất.

![frame_1000002587](https://media.geeksforgeeks.org/wp-content/uploads/20261123160401203092/frame_1000002587.webp)

Gateway che giấu vị trí nội bộ của các service và cho phép các service backend được triển khai hoặc mở rộng độc lập. Khi cần, nó cũng có thể cung cấp API riêng cho từng loại client bằng cách gộp response.

*Ghi chú của người dịch: cài đặt API Gateway bằng Spring có ở bài [Spring Cloud Gateway](../13-spring-cloud/13-09-spring-cloud-gateway.md).*

#### API Gateway với kiến trúc nguyên khối

API Gateway cũng có thể dùng với một [ứng dụng nguyên khối](https://www.geeksforgeeks.org/software-engineering/monolithic-application/), nơi nhiều tính năng được cài đặt trong cùng một ứng dụng. Khác với microservices, nơi request được định tuyến tới các service độc lập, kiến trúc nguyên khối thường định tuyến request tới các API endpoint của chính ứng dụng đó.

Ví dụ, một ứng dụng thương mại điện tử nguyên khối có thể cung cấp `/api/products` và `/api/orders` qua một gateway. Tuy nhiên, gateway có thể không cần thiết với những ứng dụng có yêu cầu API đơn giản.

Gateway có thể:

- Xác thực các request đến.
- Áp dụng giới hạn tần suất.
- Biến đổi request.
- Định tuyến `/api/products` hoặc `/api/orders` tới API công khai của ứng dụng nguyên khối.
- Trả response của ứng dụng về cho client.

#### Best practice cho API Gateway

Làm theo các best practice sau giúp duy trì một API Gateway tin cậy và có khả năng mở rộng.

- **Tách riêng logic nghiệp vụ:** đặt các thao tác nghiệp vụ ở service backend, không đặt ở gateway.
- **Thiết kế cho tính sẵn sàng cao:** triển khai nhiều instance gateway sau một load balancer để tránh điểm lỗi duy nhất.
- **Dùng kết nối an toàn:** bật HTTPS và bảo vệ các kết nối nội bộ khi cần.
- **Tránh gộp quá mức:** hạn chế các lời gọi backend không cần thiết để giảm độ trễ response.
- **Quản lý phiên bản API:** đánh phiên bản khi có thay đổi API không tương thích ngược.
- **Chuẩn hóa response lỗi:** dùng mã trạng thái HTTP và định dạng lỗi nhất quán.
- **Kiểm thử thay đổi cấu hình:** kiểm tra quy tắc định tuyến, chính sách xác thực và việc triển khai trước khi phát hành bản cập nhật.

#### Các giải pháp API Gateway phổ biến

Nhiều công cụ cung cấp năng lực API Gateway cho các yêu cầu ứng dụng khác nhau.

- **Amazon API Gateway:** dịch vụ do AWS quản lý, hỗ trợ REST, HTTP và WebSocket API.
- **Apigee:** nền tảng quản lý API của Google, có bảo mật, phân tích và quản lý vòng đời.
- **Kong Gateway:** gateway cung cấp định tuyến, xác thực, giới hạn tần suất và mở rộng bằng plugin.
- **Azure API Management:** nền tảng được quản lý của Microsoft để phát hành và quản lý API.
- **Apache APISIX:** gateway mã nguồn mở hỗ trợ định tuyến động, quản lý lưu lượng và khả năng quan sát.

#### Các thách thức của API Gateway

API Gateway đơn giản hóa việc quản lý API nhưng cũng kéo theo các thách thức về vận hành và hiệu năng.

- **Điểm nghẽn tiềm ẩn:** mọi request từ bên ngoài có thể đi qua gateway, khiến nó trở thành giới hạn thông lượng khi lưu lượng lớn. Mở rộng theo chiều ngang, kiểm thử tải và giám sát hiệu năng giúp kiểm soát rủi ro này.
- **Điểm lỗi duy nhất:** khi một instance gateway duy nhất bị lỗi, việc truy cập các service backend có thể bị gián đoạn. Nhiều bản sao gateway, health check và chuyển đổi dự phòng tự động giúp cải thiện tính sẵn sàng.
- **Thêm độ trễ:** kiểm tra bảo mật, biến đổi request và gộp response làm tăng thời gian xử lý. Hãy giảm thiểu xử lý không cần thiết và giám sát độ trễ của gateway.
- **Độ phức tạp cấu hình:** quản lý quy tắc định tuyến và chính sách bảo mật khó hơn khi số API tăng. Dùng cấu hình có quản lý phiên bản, kiểm tra tự động và triển khai theo từng giai đoạn.
- **Rủi ro bảo mật:** quy tắc truy cập sai có thể làm lộ các endpoint được bảo vệ. Áp dụng nguyên tắc quyền tối thiểu, mặc định an toàn và rà soát cấu hình định kỳ.
- **Chi phí vận hành:** gateway cần được triển khai, mở rộng, nâng cấp và xử lý sự cố. Triển khai tự động, ghi log tập trung, cảnh báo và giám sát năng lực giúp giảm công sức bảo trì.
