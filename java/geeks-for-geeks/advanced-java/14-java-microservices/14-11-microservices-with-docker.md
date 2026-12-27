# Cách thiết kế kiến trúc microservices với Docker container

> Nguồn: https://www.geeksforgeeks.org/system-design/how-to-design-a-microservices-architecture-with-docker-containers/

Kiến trúc microservices với Docker dùng các container gọn nhẹ để đóng gói và chạy các service độc lập. Nó đơn giản hóa việc triển khai, cải thiện khả năng mở rộng và đảm bảo ứng dụng hoạt động nhất quán trên các môi trường khác nhau.

- **Triển khai service độc lập:** mỗi microservice chạy trong container Docker riêng, cho phép các service được phát triển, triển khai và cập nhật độc lập.
- **Cải thiện khả năng mở rộng và độ tin cậy:** Docker giúp dễ dàng mở rộng từng service và cung cấp môi trường chạy nhất quán, tăng khả năng phục hồi và hiệu quả của hệ thống.

*Ghi chú của người dịch: mục lục GfG gọi mục này là "Packaging and Deploying Microservices (Docker Basics)", nhưng bài chỉ trình bày ở mức khái niệm, không có Dockerfile hay lệnh cụ thể cho một ứng dụng Spring Boot.*

### Tầm quan trọng của container hóa

- **Tính nhất quán:** container đóng gói ứng dụng cùng mọi dependency cần thiết, đảm bảo cùng một môi trường từ phát triển, kiểm thử tới production. Điều này loại bỏ vấn đề quen thuộc "máy tôi chạy được mà".
- **Tính di động:** ứng dụng đã container hóa có thể dễ dàng chuyển giữa các môi trường và hạ tầng khác nhau. Điều này đơn giản hóa việc triển khai và hỗ trợ mở rộng nhanh hơn.
- **Hiệu quả tài nguyên:** các container dùng chung kernel của hệ điều hành host, nên nhẹ hơn máy ảo. Điều này giảm chi phí hạ tầng đồng thời cải thiện hiệu năng.
- **Cô lập và bảo mật:** container cô lập các ứng dụng chạy trên cùng một host, tránh xung đột giữa các service. Việc đóng gói ứng dụng cùng dependency cũng giảm bề mặt tấn công và đơn giản hóa việc quản lý.
- **Mở rộng và điều phối:** các công cụ như Kubernetes tự động hóa việc triển khai, mở rộng và quản lý container. Điều này cải thiện tính sẵn sàng, đơn giản hóa vận hành và cho phép mở rộng động theo tải.

### Các bước thiết lập môi trường cho Docker

Làm theo các bước sau để cài Docker và chuẩn bị môi trường để build và chạy ứng dụng container hóa.

- **Bước 1: Cài Docker:** cài Docker Engine trên hệ điều hành của bạn (Windows, macOS hoặc Linux) bằng gói cài đặt và hướng dẫn chính thức.
- **Bước 2: Kiểm tra cài đặt:** chạy `docker --version` trong terminal để xác nhận Docker đã được cài và dùng được.
- **Bước 3: Tạo Dockerfile:** tạo một Dockerfile định nghĩa môi trường ứng dụng, các dependency, cấu hình và chỉ dẫn khi chạy.
- **Bước 4: Build Docker image:** dùng lệnh `docker build` để tạo một Docker image chứa ứng dụng và mọi dependency cần thiết.
- **Bước 5: Chạy Docker container:** khởi chạy container bằng lệnh `docker run` và cấu hình cổng, volume, biến môi trường khi cần.
- **Bước 6: Dùng Docker Compose (tùy chọn):** với ứng dụng nhiều container, dùng Docker Compose để định nghĩa và quản lý service, network và volume qua một file `docker-compose.yml` duy nhất.
- **Bước 7: Khám phá Docker Hub:** dùng Docker Hub để tải image có sẵn, tìm base image hoặc chia sẻ image của bạn với người khác.
- **Bước 8: Giám sát và quản lý container:** dùng các lệnh như `docker ps` và `docker logs` để giám sát container. Với triển khai quy mô lớn, có thể dùng các công cụ như Docker Swarm hoặc Kubernetes để điều phối và mở rộng.

### Xây dựng microservices với Docker

![Microservices-with-Docker-Containers](https://media.geeksforgeeks.org/wp-content/uploads/20240715174859/Microservices-with-Docker-Containers.webp)

*Microservices với Docker container*

Dùng Docker để tạo microservices nghĩa là chia ứng dụng thành các thành phần nhỏ hơn có thể triển khai riêng. Mỗi microservice được đặt trong một container Docker riêng, cùng mọi dependency cần thiết để container chạy được.

- Nên dùng Dockerfile để mô tả cách tạo một microservice và môi trường phù hợp của nó cho phát triển, kiểm thử và triển khai.
- BMC hoặc các công cụ điều phối như Kubernetes được dùng để quản lý nhiều container microservice, triển khai chúng cùng lúc, mở rộng service và phát hiện service mới.
- Cách tiếp cận này giúp đạt được tính co giãn, tính module và tính bền vững tốt hơn, vì nó hỗ trợ quy trình CI/CD, tối ưu việc sử dụng tài nguyên và cô lập các service để tăng độ tin cậy.

*Ghi chú của người dịch: "BMC" trong câu trên không rõ nghĩa trong ngữ cảnh này (có thể là lỗi biên tập); người dịch giữ nguyên.*

### Ví dụ thực tế

Nhiều công ty công nghệ hàng đầu dùng các chiến lược triển khai để đảm bảo phát hành tin cậy, ít thời gian ngừng hoạt động và trải nghiệm người dùng tốt hơn.

*Ghi chú của người dịch: các ví dụ dưới đây nói về chiến lược triển khai, được giải thích ở mục "Các chiến lược triển khai" cuối bài.*

#### Netflix

Netflix kết hợp Blue-Green Deployment và Canary Release để đưa tính năng mới và bản cập nhật vào một cách an toàn.

- Tính năng mới được phát hành trước cho một nhóm người dùng giới hạn, trong khi các chỉ số sức khỏe hệ thống như tỷ lệ lỗi và hoạt động của người dùng được theo dõi chặt chẽ.
- Cách này giảm rủi ro, bảo vệ trải nghiệm người dùng và cho phép Netflix xác nhận các thay đổi trước khi phát hành toàn bộ.

#### Amazon

Amazon dựa nhiều vào Rolling Deployment để phát hành bản cập nhật trên hạ tầng quy mô lớn của mình.

- Bản cập nhật được triển khai dần tới các microservice trên các server thay vì cập nhật tất cả cùng lúc.
- Điều này đảm bảo tính sẵn sàng cao, ít thời gian ngừng hoạt động và dịch vụ trơn tru cho hàng triệu khách hàng.

#### Spotify

Spotify dùng Feature Toggle (Feature Flag) để hỗ trợ triển khai liên tục và A/B testing.

- Tính năng mới được triển khai lên production nhưng vẫn ẩn cho tới khi được bật qua feature flag.
- Điều này cho phép Spotify thử nghiệm tính năng với người dùng cụ thể, thu thập phản hồi và ra quyết định dựa trên dữ liệu trước khi phát hành rộng hơn.

#### Etsy

Etsy theo cách tiếp cận Continuous Deployment, được hỗ trợ bởi tự động hóa và kiểm thử rộng rãi.

- Thay đổi code được tự động kiểm thử và triển khai nhiều lần mỗi ngày khi vượt qua mọi bước kiểm tra.
- Điều này cho phép đưa cải tiến tới người dùng nhanh chóng mà vẫn giữ chất lượng và độ tin cậy của ứng dụng.

#### Uber

Uber kết hợp Canary Release với chiến lược rollback để quản lý bản cập nhật trên nền tảng toàn cầu.

- Phiên bản microservice mới được phát hành trước cho một nhóm nhỏ người dùng, trong khi công cụ giám sát theo dõi hiệu năng và phát hiện sự cố.
- Nếu phát hiện vấn đề, Uber nhanh chóng quay về phiên bản ổn định trước đó, đảm bảo dịch vụ ổn định và vận hành không gián đoạn.

### Chọn giao thức giao tiếp phù hợp

Chọn đúng giao thức giao tiếp là quan trọng để đảm bảo giao tiếp giữa các service hiệu quả, có khả năng mở rộng và tin cậy.

- **RESTful API:** tốt nhất cho giao tiếp đơn giản, không trạng thái, dùng các phương thức HTTP chuẩn (GET, POST, PUT, DELETE). Dễ hiểu, được hỗ trợ rộng rãi và phù hợp cho nhiều ứng dụng.
- **Hàng đợi thông điệp (AMQP, MQTT):** lý tưởng cho giao tiếp bất đồng bộ và hệ thống hướng sự kiện. Chúng cải thiện độ tin cậy và khả năng mở rộng bằng cách đảm bảo thông điệp được chuyển giữa các service.
- **gRPC:** phù hợp cho ứng dụng hiệu năng cao cần độ trễ thấp và giao tiếp hiệu quả. Nó dùng HTTP/2 và Protocol Buffers, lý tưởng cho giao tiếp nội bộ giữa các microservice.
- **GraphQL:** cho phép client chỉ yêu cầu dữ liệu cần thiết, giảm lấy thừa hoặc thiếu dữ liệu. Điều này tăng tính linh hoạt và hiệu quả trong tương tác client-server.
- **Kiến trúc hướng sự kiện:** các công nghệ như Kafka và RabbitMQ hỗ trợ giao tiếp publish-subscribe. Chúng cho phép xử lý sự kiện thời gian thực, có khả năng mở rộng, trong khi giữ các service gắn kết lỏng.
- **Giao thức tùy biến:** dùng cho yêu cầu đặc thù khi giao thức chuẩn không đáp ứng được. Chúng linh hoạt nhưng tăng công sức phát triển và bảo trì.

### Kỹ thuật quản lý dữ liệu

Chọn đúng cách quản lý dữ liệu là thiết yếu để duy trì khả năng mở rộng, tính nhất quán và độ tin cậy trong kiến trúc microservices.

- **Mỗi service một cơ sở dữ liệu:** mỗi microservice có cơ sở dữ liệu riêng, đảm bảo cô lập dữ liệu và giảm phụ thuộc giữa các service. Cách này cũng hỗ trợ polyglot persistence, cho phép mỗi service dùng công nghệ cơ sở dữ liệu phù hợp nhất.
- **Cơ sở dữ liệu dùng chung:** nhiều microservice truy cập một cơ sở dữ liệu chung khi cần dữ liệu dùng chung giữa các service. Thiết kế schema và kiểm soát truy cập đúng đắn là quan trọng để giữ toàn vẹn dữ liệu và tránh gắn kết chặt.
- **Event Sourcing và CQRS:** Event Sourcing lưu mọi thay đổi trạng thái dưới dạng sự kiện, cho phép kiểm toán và dựng lại trạng thái. CQRS tách thao tác command và query, cải thiện hiệu năng, khả năng mở rộng và độ tin cậy của hệ thống.

### Kỹ thuật cân bằng tải

Cân bằng tải giúp phân phối lưu lượng hiệu quả giữa các instance service, cải thiện hiệu năng, tính sẵn sàng và khả năng mở rộng trong kiến trúc microservices.

- **Cân bằng tải phía client:** client phân phối request giữa các instance service bằng các phương pháp như round-robin hoặc theo trọng số. Điều này giảm trách nhiệm cân bằng tải ở phía server.
- **Cân bằng tải phía server:** các load balancer chuyên dụng định tuyến lưu lượng đến qua các instance service backend. Các thuật toán phổ biến gồm round-robin, least connections và cân bằng tải thích ứng.
- **Service mesh:** các công cụ như Istio và Linkerd dùng sidecar proxy để quản lý lưu lượng, service discovery và cân bằng tải. Điều này cải thiện khả năng quan sát và kiểm soát giao tiếp giữa các service.
- **Mở rộng động:** cơ chế tự động mở rộng điều chỉnh số instance service dựa trên các chỉ số như mức dùng CPU hoặc lượng request. Điều này giúp xử lý hiệu quả tải thay đổi.
- **Cân bằng tải toàn cầu:** lưu lượng được phân phối qua các instance service phân bố theo địa lý để giảm độ trễ và cải thiện tính sẵn sàng. CDN và load balancer toàn cầu thường được dùng cho mục đích này.

### Kỹ thuật điều phối (orchestration)

Các kỹ thuật điều phối tự động hóa việc triển khai, mở rộng và quản lý microservices, đảm bảo độ tin cậy và sử dụng tài nguyên hiệu quả.

- **Công cụ điều phối container:** các công cụ như Kubernetes, Docker Swarm và Nomad tự động hóa việc triển khai, mở rộng, service discovery, cân bằng tải, health check và rolling update.
- **Triển khai service:** các nền tảng điều phối hỗ trợ triển khai kiểu khai báo bằng manifest YAML hoặc JSON. Điều này đảm bảo cấu hình nhất quán giữa các môi trường và đơn giản hóa việc triển khai ứng dụng.
- **Mở rộng và tự động mở rộng:** số instance service được tự động tăng hoặc giảm dựa trên các chỉ số như mức dùng CPU, bộ nhớ hoặc tốc độ request, giúp duy trì hiệu năng tối ưu.
- **Tính sẵn sàng cao:** công cụ điều phối phân bố các bản sao service qua nhiều node hoặc region. Chúng cung cấp khả năng chịu lỗi qua cơ chế tự phục hồi (self-healing) và tự động chuyển lưu lượng sang các instance khỏe.

### Kỹ thuật quản lý

Các kỹ thuật quản lý giúp giám sát, bảo mật, triển khai và tối ưu microservices trong môi trường production.

- **Giám sát và ghi log:** các công cụ như Prometheus, Grafana và ELK Stack thu thập metric và log để giám sát sức khỏe, hiệu năng service và xử lý sự cố.
- **Bảo mật và kiểm soát truy cập:** các giải pháp quản lý định danh và truy cập, cùng với mã hóa và áp dụng chính sách, giúp bảo mật microservices và bảo vệ dữ liệu nhạy cảm khi giao tiếp.
- **Tích hợp CI/CD:** các pipeline Continuous Integration và Continuous Deployment tự động hóa việc build, kiểm thử, tạo container image, triển khai và rolling update qua các môi trường.
- **Service discovery:** service registry cho phép các microservice tự động tìm và giao tiếp với nhau, tăng tính linh hoạt và khả năng phục hồi.
- **Quản lý chi phí:** các công cụ quản lý cung cấp thông tin về việc sử dụng tài nguyên, hạn mức và chi phí hạ tầng, giúp tổ chức tối ưu phân bổ tài nguyên và giảm chi phí.

### Các chiến lược triển khai

Chiến lược triển khai định nghĩa cách phát hành phiên bản ứng dụng mới trong khi vẫn đảm bảo độ tin cậy và ít gián đoạn.

#### Blue-Green Deployment

Dùng hai môi trường giống hệt nhau để cập nhật ứng dụng an toàn và liền mạch.

- Duy trì hai môi trường riêng Blue (hiện tại) và Green (đã cập nhật), cho phép cập nhật mà không ảnh hưởng người dùng đang dùng.
- Lưu lượng được chuyển sang môi trường Green sau khi kiểm thử, và có thể nhanh chóng quay lại nếu có sự cố.

#### Canary Deployment

Phát hành bản cập nhật dần dần cho một nhóm nhỏ người dùng trước khi phát hành toàn bộ.

- Triển khai phiên bản mới cho một nhóm người dùng giới hạn để kiểm tra hiệu năng và độ ổn định.
- Giảm rủi ro triển khai nhờ phát hiện sự cố trước khi tới mọi người dùng.

#### Rolling Deployment

Cập nhật các instance ứng dụng dần dần thay vì tất cả cùng lúc.

- Thay các instance cũ bằng instance mới theo từng đợt trong khi service vẫn sẵn sàng.
- Giảm thiểu thời gian ngừng hoạt động và tác động của triển khai lỗi.

#### Feature Toggle (Feature Flag)

Cho phép bật hoặc tắt tính năng mà không phải triển khai lại ứng dụng.

- Tách việc phát hành tính năng khỏi việc triển khai code, mang lại linh hoạt cao hơn.
- Hữu ích cho A/B testing, phát hành dần và nhanh chóng tắt các tính năng có vấn đề.

#### Chiến lược rollback

Cung cấp cách khôi phục phiên bản ổn định trước đó khi triển khai gặp sự cố.

- Dùng các bản phát hành có đánh phiên bản để nhanh chóng hoàn tác thay đổi khi phát hiện vấn đề.
- Giúp duy trì độ ổn định hệ thống và giảm gián đoạn dịch vụ.
