# 5 thách thức lớn và giải pháp trong kiến trúc microservices

> Nguồn: https://www.geeksforgeeks.org/system-design/challenges-and-solutions-of-microservices-architecture/

Xây dựng một ứng dụng là làm cho nó hiệu quả và hữu hiệu. Có nhiều cách để một ứng dụng chạy trơn tru. Lý do chính giúp ứng dụng hoạt động tốt là sự ra đời của [**kiến trúc microservice**](14-01-introduction-to-microservices.md). Kiến trúc microservice giúp bạn chia các thành phần lớn thành các thành phần con, nhờ đó gỡ lỗi dễ hơn và giúp website hoạt động mà không gặp rắc rối.

![5 Major Challenges and Solutions of Microservices Architecture](https://media.geeksforgeeks.org/wp-content/uploads/20230501180508/5-Major-Challenges-and-its-Solution-in-Microservices-Architecture.webp)

Dùng kiến trúc microservice giúp bạn xây dựng ứng dụng hiệu quả hơn. Nhưng có một số thách thức lớn bạn có thể gặp trong kiến trúc microservice. Vì vậy trong bài này, ta sẽ bàn về **5 thách thức lớn bạn có thể gặp trong kiến trúc microservice**. Hãy cùng xem các thách thức đó và tìm hiểu sâu hơn về kiến trúc microservice.

### Các thách thức khi phát triển microservices

Viết microservice thì đơn giản nhưng bảo trì chúng thì không đơn giản như vậy. Dưới đây là một số thách thức ta gặp khi phát triển microservices.

#### Thách thức #1:

Hãy tưởng tượng bạn có một ứng dụng tên Employee-Customer-Management, trong đó có các module như Address, Course, Employee, Customer, … Và đây chỉ là một **ứng dụng nguyên khối**.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194353/1-(1).webp)

Bây giờ công ty bạn muốn áp dụng kiến trúc microservices. Vì vậy bạn tách ứng dụng thành nhiều service: từ một ứng dụng chứa nhiều module, bạn sẽ chuyển mỗi module thành một service, một ứng dụng riêng. Hãy hình dung việc tạo các ứng dụng **Spring Boot** riêng như sau.

![](https://media.geeksforgeeks.org/wp-content/uploads/20230413194413/2-(1).webp)

Bây giờ bạn có các ứng dụng riêng như address service cho module address, course service cho module course, … Và như bạn biết, trong Spring Boot ta có thể cấu hình các ứng dụng này bằng [file application.properties hoặc application.yaml](../08-spring-boot/08-05-configuration-properties-yaml.md). Giờ hãy tưởng tượng trong mọi ứng dụng, file properties đều có thuộc tính này:

```properties
company.name = geeksforgeeks
```

Đây là một thuộc tính chung có trong file `application.properties` của mọi project. Giả sử một ngày yêu cầu thay đổi theo ý khách hàng. Khách hàng nói: "Bạn đang phát triển ứng dụng cho chúng tôi, vậy hãy đổi giá trị tên công ty từ "**geeksforgeeks**" thành "**gfg**"."

```properties
company.name = gfg
```

Bạn có thể làm được nếu chỉ có 5–10 microservice. Nhưng hãy tưởng tượng bạn có 1000 microservice. Bạn sẽ làm thế nào? Chẳng lẽ vào từng ứng dụng, mở file `application.properties` và sửa giá trị `company.name` ngay tại đó? Đó sẽ là một thách thức khó. Ta giải quyết vấn đề này thế nào?

#### Thách thức #2:

Bây giờ hãy bàn một vấn đề/thách thức khác. Hãy tưởng tượng bạn đang viết microservices. Công ty bạn đã áp dụng kiến trúc microservices, bạn có Address Service, Employee Service, Course Service, Student Service, … Bạn có nhiều ứng dụng Spring Boot, tất cả đã được triển khai lên nhiều server khác nhau, và bạn có thể có hàng nghìn ứng dụng. Giả sử Course Service muốn kết nối tới Address Service, Student Service muốn kết nối tới Course Service để lấy dữ liệu liên quan tới khóa học; vậy các server này giao tiếp với nhau thế nào? Ta chỉ cần thực hiện một lời gọi [**REST**](https://www.geeksforgeeks.org/node-js/rest-api-introduction/), và các server sẽ giao tiếp với nhau qua REST API. Nhưng phần thật sự khó là: khi một server muốn kết nối tới server khác, trước khi kết nối nó cần biết [**địa chỉ IP**](https://www.geeksforgeeks.org/computer-science-fundamentals/what-is-an-ip-address/) và [**số cổng**](https://www.geeksforgeeks.org/computer-networks/difference-between-ip-address-and-port-number/) nơi ứng dụng kia đang chạy.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194432/3-(1).webp)

Quản lý chuyện này sẽ không đơn giản khi bạn có hàng nghìn ứng dụng. Bạn quản lý IP của server thế nào? Bạn duy trì số cổng của chúng ra sao? Vì mỗi khi một server muốn lấy dữ liệu từ server khác, nó cần kết nối tới server đó, và muốn kết nối thì phải biết IP và địa chỉ server. Xử lý tất cả IP và cổng sẽ là một công việc rất hệ trọng khi bạn có hàng nghìn server, khi bạn đã tách một ứng dụng thành hàng nghìn module khác nhau và triển khai lên các server khác nhau. Bạn không nghĩ việc quản lý **IP** và **URL** của server sẽ rất quan trọng sao? Với [ứng dụng nguyên khối](14-02-monolithic-vs-microservices.md), ta chỉ có một server nên dễ nhớ IP và cổng, nhưng giờ ứng dụng nguyên khối đã bị tách thành hàng nghìn ứng dụng thì bạn xử lý thế nào?

#### Thách thức #3:

Bây giờ hãy tưởng tượng ta có một Course Service đã được triển khai lên một server. Giả sử sắp có một dịp đặc biệt, ví dụ Diwali hay Giáng sinh, và ta chạy chương trình khuyến mãi như giảm 50% khóa học này, mời mọi người xem thử. Lúc này rất nhiều người vào server và gửi rất nhiều request. Server không thể xử lý hết các request đồng thời đến từ client, hoặc nhiều người với nhiều máy tính khác nhau liên tục gửi request, và server không chịu nổi tải.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194454/4.webp)

Trong microservices, điều ta có thể làm là tạo ba bản sao của Course Service và triển khai chúng lên ba server khác nhau; khi request đến từ client, ta chỉ việc phân phối request giữa nhiều server để cân bằng tải.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194513/5.webp)

Ta sẽ không làm nghẽn một server bằng cách dồn quá nhiều request vào nó.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194528/6.webp)

Thay vào đó, ta muốn request đi tới các server khác nhau, và để làm vậy ta đưa vào một [**Load Balancer**](https://www.geeksforgeeks.org/system-design/load-balancer-system-design-interview-question/). Mỗi khi có nhiều request đến, ta đảm bảo chúng tới Load Balancer trước, rồi Load Balancer luân chuyển các request này tới các server khác nhau, phân phối chúng một cách cân bằng để không server nào bị dồn quá nhiều request.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194542/7.webp)

Nhưng bây giờ thách thức là làm sao viết một Load Balancer. Đó là việc khó. Đừng lo, Load Balancer có sẵn miễn phí trong Spring Cloud.

#### Thách thức #4:

Bây giờ hãy bàn một thách thức khác. Hãy tưởng tượng bạn có cùng Course Service đã được triển khai lên một server, và lúc này có một client, nhưng đây không phải client tử tế mà là một hacker.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194557/8.webp)

Hắn biết endpoint của microservice của bạn và gửi rất nhiều request tới server. Nếu hacker có một script được viết để gửi thật nhiều request, cuối cùng server sẽ sập vì không xử lý nổi lượng request đó. Vậy bạn xử lý chuyện này thế nào? Trong trường hợp ai đó cố ý dồn rất nhiều request vào server, không phải để dùng ứng dụng mà chỉ muốn server sập để làm hại việc kinh doanh của bạn, khiến ứng dụng không tới được khách hàng mục tiêu và khách hàng gặp rắc rối vì server sập, thì bạn giới hạn những request đó thế nào?

#### Thách thức #5:

Bây giờ hãy bàn thách thức cuối cùng. Hãy tưởng tượng bạn có một server triển khai Student Service, và một server khác triển khai Course Service.

![Microservices Development Challenges](https://media.geeksforgeeks.org/wp-content/uploads/20230413194618/9.webp)

Giả sử server Student Service muốn lấy dữ liệu khóa học, nên nó thực hiện một lời gọi REST tới endpoint `/courses`. Mỗi khi Student Service cần dữ liệu từ Course Service, nhưng nếu server kia sập thì sao? Khi gọi từ server này sang server khác, hoàn toàn có khả năng server kia bị sập, đang bận, hoặc chậm và không nhận và xử lý được request. Có vô số lý do khiến server không hoạt động tốt. Ưu tiên của ta là nó hoạt động tốt, nhưng hãy nghĩ tới tình huống xấu: nếu server chạy ứng dụng kia chậm, sập hoặc không nhận/xử lý được request, thì request sẽ lỗi; vì lỗi đó mà Student Service cũng không hoạt động tốt, và server này có thể gặp nhiều vấn đề do các request nó gửi sang server khác đều thất bại. Vậy làm sao xử lý các tình huống như thế?

### Spring Cloud là giải pháp

Và cho mọi thách thức trên, xin chào **Spring Cloud**. Spring Cloud là một project chứa rất nhiều project con, là một kho báu thực sự. Dùng các project con này, bạn có thể giải quyết mọi vấn đề trên.

- Thách thức số 1: **Spring Cloud Config Server**
- Thách thức số 2: **đăng ký và tìm kiếm service bằng Eureka**
- Thách thức số 3: **Spring Cloud LoadBalancer**
- Thách thức số 4: **resilience4j-ratelimiter**
- Thách thức số 5: **mẫu Circuit Breaker**

Và tất cả những thứ này được Spring Boot cung cấp miễn phí qua project Spring Cloud. Spring Cloud có tất cả các project con này, giúp bạn xây dựng các microservice hiệu quả cao mà không tốn chi phí; dù chưa có nhiều kinh nghiệm tạo microservices, bạn vẫn có thể tạo chúng ngay.

*Ghi chú của người dịch:*

- *Xem các bài tương ứng ở phần Spring Cloud: [Config Server](../13-spring-cloud/13-10-spring-cloud-config-server.md), [Eureka](../13-spring-cloud/13-03-eureka-server.md), [LoadBalancer](../13-spring-cloud/13-07-spring-cloud-loadbalancer.md).*
- *Với thách thức 1, Config Server không tự đẩy giá trị mới xuống các service đang chạy: mỗi service phải khởi động lại, hoặc gọi `/actuator/refresh` (cho các bean `@RefreshScope`), hoặc dùng Spring Cloud Bus để làm mới hàng loạt.*
- *Với thách thức 4, việc chặn lưu lượng từ bên ngoài thường đặt ở API Gateway (ví dụ bộ lọc `RequestRateLimiter` của Spring Cloud Gateway) hoặc ở hạ tầng mạng; Resilience4j RateLimiter giới hạn số lời gọi trong một ứng dụng, không chống được tấn công DDoS ở tầng mạng.*
