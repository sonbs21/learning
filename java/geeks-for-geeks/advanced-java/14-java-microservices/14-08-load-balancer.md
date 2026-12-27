# Load Balancer là gì và cách nó hoạt động

> Nguồn: https://www.geeksforgeeks.org/system-design/what-is-load-balancer-system-design/

Load balancer (bộ cân bằng tải) là một thành phần mạng hoặc dịch vụ phần mềm phân phối lưu lượng đến qua nhiều server backend. Nó giúp tránh quá tải server và cải thiện hiệu năng, tính sẵn sàng của ứng dụng.

- Phân phối request bằng các thuật toán như Round Robin và Least Connections.
- Hỗ trợ mở rộng theo chiều ngang và tính sẵn sàng của dịch vụ nhờ health check và dư thừa (redundancy).

Ví dụ, một ứng dụng thương mại điện tử có thể dùng NGINX, HAProxy hoặc AWS Elastic Load Balancing để phân phối request của người dùng qua nhiều server ứng dụng.

![load_balancer](https://media.geeksforgeeks.org/wp-content/uploads/20260112182015615865/load_balancer.webp)

#### Tại sao cần load balancer?

Không có cân bằng tải, lưu lượng đến có thể dồn vào một server duy nhất, gây phản hồi chậm và gián đoạn dịch vụ.

![without-load-balancing](https://media.geeksforgeeks.org/wp-content/uploads/20241103190358904939/without-load-balancing.webp)

*Không có load balancer*

Các vấn đề thường gặp gồm:

- **Quá tải server:** quá nhiều request tới một server làm tăng thời gian phản hồi và có thể gây lỗi.
- **Điểm lỗi duy nhất:** phụ thuộc vào một server ứng dụng khiến dịch vụ không dùng được khi server đó lỗi.
- **Sử dụng tài nguyên không đồng đều:** một số server có thể quá tải trong khi số khác lại ít được dùng.
- **Khả năng mở rộng hạn chế:** khó xử lý lưu lượng tăng nếu không phân phối tải qua nhiều server.

#### Cách load balancer hoạt động

Load balancer nhận request từ client và chuyển tiếp chúng tới các server backend khỏe mạnh bằng một [thuật toán cân bằng tải](https://www.geeksforgeeks.org/system-design/load-balancing-algorithms/) đã cấu hình.

![how_load_balancer_works_](https://media.geeksforgeeks.org/wp-content/uploads/20260112155147179226/how_load_balancer_works_.webp)

Quy trình xử lý request gồm các bước:

- **Nhận request:** client gửi request tới load balancer.
- **Chọn server:** load balancer chọn một server backend đang sẵn sàng bằng thuật toán như Round Robin hoặc Least Connections.
- **Chuyển tiếp request:** request hoặc kết nối được chuyển tới server đã chọn.
- **Xử lý request:** server backend xử lý request.
- **Trả response:** response tới client qua đường mạng đã cấu hình.

#### Cân bằng tải ở tầng 4 và tầng 7

*Ghi chú của người dịch: bài gốc có một câu thừa ở đây ("Add a routing granularity row to explicitly address the user's concern about connection-level routing."), có vẻ là ghi chú biên tập bị sót lại; người dịch không dịch câu này.*

| Đặc điểm | Tầng 4 (L4) | Tầng 7 (L7) |
|---|---|---|
| Tầng OSI | Tầng giao vận (Transport) | Tầng ứng dụng (Application) |
| Tiêu chí định tuyến | Địa chỉ IP và cổng | URL, header và cookie |
| Giao thức | TCP, UDP | HTTP, HTTPS |
| Chi phí xử lý | Thường thấp hơn | Thường cao hơn |
| Trường hợp dùng | Phân phối lưu lượng ở mức mạng | Định tuyến request theo nội dung |

#### Các năng lực chính của load balancer

Ngoài việc phân phối lưu lượng, load balancer còn có thêm các năng lực tùy theo cách cài đặt.

- **SSL/TLS termination:** xử lý việc mã hóa và giải mã HTTPS ngay tại load balancer.
- **Session persistence (giữ phiên):** chuyển các request của cùng một client tới một server backend cụ thể. Tuy nhiên, lưu dữ liệu phiên cục bộ có thể hạn chế việc mở rộng theo chiều ngang. Dùng service không trạng thái (stateless) hoặc kho phiên dùng chung như Redis giúp khắc phục hạn chế này.
- **Định tuyến ở mức ứng dụng:** chuyển request HTTP dựa trên đường dẫn URL, hostname, header hoặc cookie.

#### Giám sát sức khỏe server và tự động chuyển đổi dự phòng

Load balancer giám sát các server backend để phát hiện lỗi và duy trì tính sẵn sàng của dịch vụ.

![frame_1000002528](https://media.geeksforgeeks.org/wp-content/uploads/20261120142014613520/frame_1000002528.webp)

- **Health check chủ động:** định kỳ gửi request thử, như `GET /health`, để kiểm tra server còn sẵn sàng không.
- **Health check thụ động:** phát hiện lỗi bằng cách theo dõi lỗi kết nối, timeout và response không thành công.
- **Tự động chuyển đổi dự phòng (failover):** ngừng gửi request mới tới server không khỏe và chuyển lưu lượng sang các instance khỏe.
- **Phục hồi:** tiếp tục kiểm tra các server lỗi và đưa chúng trở lại nhóm server sẵn sàng khi health check thành công.

#### Tính sẵn sàng cao cho load balancer

Một load balancer duy nhất có thể trở thành điểm lỗi duy nhất. Triển khai dư thừa giúp duy trì tính sẵn sàng của dịch vụ.

- **Active-Passive:** một load balancer dự phòng tiếp quản khi health check phát hiện load balancer chính bị lỗi.
- **Active-Active:** nhiều load balancer cùng xử lý lưu lượng. Nếu một cái lỗi, các instance khỏe vẫn tiếp tục phục vụ.
- **Chuyển đổi dự phòng dựa trên DNS:** cập nhật bản ghi DNS để hướng lưu lượng tới các endpoint khỏe khi phát hiện lỗi. Bộ nhớ đệm DNS có thể làm chậm việc chuyển đổi.

#### Khi nào dùng load balancer

Cân bằng tải hữu ích khi ứng dụng cần xử lý lưu lượng ngày càng tăng qua nhiều tài nguyên backend.

- **Ứng dụng lưu lượng cao:** xử lý khối lượng request lớn qua nhiều server.
- **Kiến trúc microservices:** phân phối request giữa các instance của một service.
- **Triển khai dư thừa:** duy trì truy cập ứng dụng khi từng instance backend bị lỗi.
- **Hệ thống nhiều zone hoặc nhiều region:** định tuyến lưu lượng qua các vị trí triển khai khác nhau khi được hỗ trợ.

#### Hạn chế của load balancer

Dù load balancer cải thiện độ tin cậy của hệ thống và quản lý lưu lượng, nó cũng kéo theo một số thách thức.

- **Điểm nghẽn hiệu năng:** lưu lượng lớn có thể làm quá tải một load balancer không đủ năng lực.
- **Chi phí hạ tầng tăng thêm:** triển khai dư thừa, giám sát và dịch vụ được quản lý làm tăng chi phí.
- **Độ phức tạp cấu hình:** quy tắc định tuyến, health check hoặc thiết lập giữ phiên sai có thể ảnh hưởng tới tính sẵn sàng của ứng dụng.

**Bài viết liên quan:**

- [Types of Load Balancer](https://www.geeksforgeeks.org/system-design/types-of-load-balancer/)
- [Load Balancing Algorithms](https://www.geeksforgeeks.org/system-design/load-balancing-algorithms/)
- [Load Balancing vs Failover](https://www.geeksforgeeks.org/system-design/load-balancing-vs-failover/)
