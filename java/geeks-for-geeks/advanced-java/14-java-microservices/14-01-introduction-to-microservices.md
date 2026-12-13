# Kiến trúc microservice là gì và tại sao nên dùng?

> Nguồn: https://www.geeksforgeeks.org/system-design/what-is-microservice-architecture-and-why-to-use-them/

Kiến trúc microservice là một cách tiếp cận thiết kế phần mềm, trong đó ứng dụng được chia thành các service nhỏ, độc lập, cùng phối hợp hoạt động. Mỗi service đảm nhận một chức năng nghiệp vụ cụ thể và có thể được phát triển, triển khai và mở rộng một cách độc lập.

- Chia ứng dụng lớn thành các service nhỏ hơn, giúp việc phát triển, kiểm thử và gỡ lỗi dễ dàng hơn.
- Cải thiện khả năng mở rộng và bảo trì, vì mỗi service có thể được cập nhật hoặc triển khai mà không ảnh hưởng tới toàn bộ hệ thống.

**Ví dụ:** một ứng dụng thương mại điện tử có thể dùng các microservice riêng cho xác thực người dùng, danh mục sản phẩm, đơn hàng và thanh toán. Mỗi service hoạt động độc lập và giao tiếp với nhau qua API để mang lại trải nghiệm mua sắm hoàn chỉnh.

### Chia ứng dụng thành các module

Một tổ chức cần một hệ thống quản lý nhân viên và khách hàng để quản lý thông tin nhân viên và khách hàng một cách hiệu quả. Ứng dụng được thiết kế để hỗ trợ các thao tác thiết yếu như thêm, cập nhật và xóa bản ghi. Điều này giúp hợp lý hóa quy trình nghiệp vụ và cải thiện việc quản lý dữ liệu của tổ chức.

- Thêm nhân viên/khách hàng
- Xóa nhân viên/khách hàng
- Cập nhật nhân viên/khách hàng

Và bạn bắt đầu phát triển ứng dụng. Ban đầu, bạn cố gắng tìm ra các thành phần chính. Với yêu cầu này, các thành phần/module chính là:

- **Module Employees:** quản lý nhân viên của bạn
- **Module Customers:** quản lý khách hàng của bạn
- **Module Courses:** trong module này, bạn sẽ bán các khóa học, ai đó sẽ mua khóa học của bạn, …
- **Module Address:** trong module này, ta quản lý các loại địa chỉ khác nhau của nhân viên và khách hàng, như địa chỉ thanh toán hay địa chỉ giao hàng, …

Sau đó, bạn bắt đầu thiết kế các endpoint như:

- `/employees`, `/employees/id`
- `/customers`, `/customers/id`
- `/courses`, `/courses/id`
- `/address`, `/address/id`, …

![](https://media.geeksforgeeks.org/wp-content/uploads/20230327224929/1-Employee-Customer-Management.jpg)

Trong [kiến trúc nguyên khối (monolithic)](https://www.geeksforgeeks.org/system-design/microservices/), mọi module của ứng dụng như quản lý Employees, Customers, Courses và Address được gộp vào một đơn vị triển khai duy nhất và triển khai trên một server. Mọi module dùng chung ứng dụng và cơ sở dữ liệu, tạo thành một hệ thống gắn kết chặt (tightly coupled).

- Mọi controller, logic nghiệp vụ và module được đóng gói cùng nhau và triển khai như một ứng dụng duy nhất.
- Ứng dụng thường dùng một cơ sở dữ liệu chung chứa bảng của mọi module.
- Mọi lần cập nhật hay triển khai đều phải build lại và triển khai lại toàn bộ ứng dụng.

*Ghi chú của người dịch: link "Monolithic Architecture" trong bài gốc trỏ tới bài về microservices; bài so sánh hai kiến trúc là [14-02](14-02-monolithic-vs-microservices.md).*

![Wrapping up into a single zip file](https://media.geeksforgeeks.org/wp-content/uploads/20230327224932/2-Monolithic-Architecture.png)

Vậy những vấn đề và thách thức mà ta gặp phải với kiến trúc nguyên khối là gì, và tại sao thế giới đang chuyển sang microservices?

### Các thách thức của kiến trúc nguyên khối

#### Thách thức 1:

Một yêu cầu mới xuất hiện ở module Course, chẳng hạn thêm một tính năng, giao diện, nút bấm mới hoặc sửa một lỗi. Để cài đặt thay đổi này, phải sửa ứng dụng hiện có, dù cập nhật chỉ ảnh hưởng tới module Course.

![](https://media.geeksforgeeks.org/wp-content/uploads/20230327224931/3-Microservices-Architecture.jpg)

Một thay đổi ở một module của ứng dụng nguyên khối có thể vô tình ảnh hưởng tới các module khác, vì toàn bộ ứng dụng được đóng gói và triển khai như một đơn vị duy nhất. Ví dụ, sau khi thêm tính năng mới vào module Course và triển khai ứng dụng, tính năng đó có thể chạy đúng nhưng một module khác, như module Customer, lại ngừng hoạt động bình thường.

- Ngay cả thay đổi nhỏ cũng đòi hỏi build lại và triển khai lại toàn bộ ứng dụng.
- Sửa một module có thể bất ngờ ảnh hưởng tới các module không liên quan do gắn kết chặt.
- Mỗi thay đổi code đòi hỏi kiểm thử end-to-end toàn bộ ứng dụng, làm tăng công sức và thời gian kiểm thử.
- Lập trình viên thường không nắm hết mọi module, khiến việc gỡ lỗi, bảo trì và làm quen với dự án khó khăn hơn.
- Việc xác định nguyên nhân gốc của lỗi trở nên khó, vì lỗi có thể xuất hiện ở những module không hề bị sửa trực tiếp.

#### Thách thức 2:

Một chương trình khuyến mãi, chẳng hạn giảm 20% cho người dùng mới, có thể thu hút lượng lớn khách hàng vào ứng dụng. Khi nhiều người dùng đăng ký và đăng nhập cùng lúc, module Customer phải chịu lưu lượng lớn và trở thành điểm nghẽn.

- Lượng đăng ký tăng đột biến đặt tải nặng lên module Customer.
- Module này có thể chiếm phần lớn tài nguyên của ứng dụng, ảnh hưởng tới hiệu năng chung.
- Vì ứng dụng là nguyên khối, không thể chỉ mở rộng riêng module Customer.
- Lưu lượng tăng có thể làm chậm toàn bộ ứng dụng, kể cả khi các module khác ít được dùng.

![](https://media.geeksforgeeks.org/wp-content/uploads/20230327224933/4-Server.png)

Để xử lý lưu lượng tăng, có thể triển khai cùng một ứng dụng trên nhiều server cùng kết nối tới một cơ sở dữ liệu chung. Sau đó dùng một load balancer để phân phối request đến qua các server này, giúp cải thiện hiệu năng và giảm quá tải cho từng server.

- Cùng một code ứng dụng được triển khai trên nhiều server (ví dụ Server 1, Server 2 và Server 3).
- Mọi server kết nối tới cùng một cơ sở dữ liệu và phối hợp xử lý request của người dùng.
- Một load balancer phân phối lưu lượng đến qua các server đang có.
- Cách này cải thiện tính sẵn sàng, hiệu năng và khả năng chịu tải nhờ tránh để một server bị quá tải.

![](https://media.geeksforgeeks.org/wp-content/uploads/20230327224930/5-Load-Balancer.jpg)

Dù triển khai ứng dụng trên nhiều server với load balancer giúp phân phối lưu lượng, nó không giải quyết vấn đề cốt lõi của kiến trúc nguyên khối. Nếu chỉ module Customer có lưu lượng cao, toàn bộ ứng dụng, gồm cả các module Employee, Course và Address, vẫn phải được triển khai trên mọi server.

Điều này dẫn tới sử dụng tài nguyên kém hiệu quả, vì cả những module không cần thêm năng lực cũng bị nhân bản. Kết quả là tổ chức phải chịu chi phí hạ tầng không cần thiết và lãng phí tài nguyên server, vì không thể mở rộng riêng từng module.

### Kiến trúc microservice

Hãy xem kiến trúc dưới đây.

![ Microservice Architecture Example](https://media.geeksforgeeks.org/wp-content/uploads/20230327224928/6-Employee-Customer-Management.jpg)

Trong kiến trúc microservice, một ứng dụng lớn được chia thành nhiều service nhỏ và độc lập, mỗi service chịu trách nhiệm một chức năng nghiệp vụ cụ thể. Thay vì gộp mọi module vào một ứng dụng, các service như Employee, Customer, Course và Address được phát triển và triển khai riêng biệt.

- Mỗi service chạy như một ứng dụng độc lập (ví dụ các ứng dụng Spring Boot riêng biệt).
- Các service có thể giao tiếp nội bộ với nhau khi cần.
- Mỗi service có thể có cơ sở dữ liệu riêng, giúp cô lập và linh hoạt hơn.
- Cách tiếp cận này cho phép từng service được phát triển, triển khai và mở rộng độc lập.

![](https://media.geeksforgeeks.org/wp-content/uploads/20230327224931/7-Microservices-Architecture.jpg)

Trong kiến trúc microservice, mỗi service có ứng dụng, quy trình triển khai (deployment pipeline), server và cơ sở dữ liệu riêng. Ví dụ, Employee Service được build và triển khai độc lập và dùng một cơ sở dữ liệu Employee riêng, các service khác cũng theo cách tương tự.

#### Ưu điểm của kiến trúc microservice

- **Triển khai độc lập:** mỗi service có thể được build, triển khai và cập nhật mà không ảnh hưởng tới các service khác.
- **Kiểm thử độc lập:** các service có thể được kiểm thử riêng, giảm công sức kiểm thử và tăng độ tin cậy.
- **Giảm tác động của thay đổi:** thay đổi ở một service không đòi hỏi kiểm thử hay triển khai lại toàn bộ ứng dụng.
- **Năng suất lập trình viên tốt hơn:** lập trình viên có thể làm việc trên từng service mà không cần hiểu chi tiết toàn bộ hệ thống.
