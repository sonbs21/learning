# Hibernate – Tạo file cấu hình Hibernate bằng plugin

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-create-hibernate-configuration-file-with-the-help-of-plugin/

File cấu hình [Hibernate](05-01-introduction-to-hibernate.md) (`hibernate.cfg.xml`) lưu thông tin kết nối cơ sở dữ liệu và các thuộc tính Hibernate cần để khởi tạo một ứng dụng Hibernate. Hibernate Tools cung cấp một wizard trong Eclipse để tạo file này với ít cấu hình thủ công nhất.

- Lưu thông tin kết nối cơ sở dữ liệu, dialect và thông tin ánh xạ entity.
- Đơn giản hóa việc tạo file cấu hình qua một wizard trong IDE.

**Lưu ý:** JBoss Tools đã ngừng hỗ trợ (end of life) từ ngày 1/8/2025. Bản ổn định cuối cùng là 4.29.1.Final cho Eclipse 2023-09. Công cụ Hibernate cho Eclipse cũng đã ngừng phát triển. Các bước dưới đây mô tả quy trình cũ và có thể không hoạt động với các phiên bản IDE mới hơn.

*Ghi chú của người dịch: vì công cụ đã ngừng hỗ trợ, cách thực tế hơn là tự viết `hibernate.cfg.xml`; xem file mẫu đầy đủ ở Bước 4 bài [Giới thiệu Hibernate](05-01-introduction-to-hibernate.md).*

#### Các bước tạo file cấu hình Hibernate bằng Hibernate Tools

Các bước sau minh họa cách tạo file cấu hình Hibernate trong Eclipse hoặc Spring Tool Suite (STS) bằng Hibernate Tools.

##### Bước 1: Mở Eclipse Marketplace

- Mở Eclipse hoặc Spring Tool Suite (STS).
- Vào **Help -> Eclipse Marketplace**.
- Dùng Marketplace để tìm và cài thêm các plugin cho IDE.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230637/Hibernate-Plugin-1.png)

##### Bước 2: Tìm plugin JBoss Tools

- Gõ **JBoss Tools** vào ô tìm kiếm.
- Tìm một bản JBoss Tools tương thích.
- Chọn tùy chọn cài đặt có sẵn.

Bản ổn định cuối cùng là JBoss Tools 4.29.1.Final, được phát hành cho Eclipse 2023-09. Đừng mặc định cho rằng nó tương thích với các phiên bản Eclipse hoặc STS mới hơn.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230633/Hibernate-Plugin-2.png)

##### Bước 3: Chọn Hibernate Tools

- Nếu trình cài đặt hiển thị danh sách các thành phần, chọn **Hibernate Tools**.
- Bỏ chọn các thành phần không liên quan nếu không cần.
- Bấm **Confirm** hoặc chuyển sang màn hình cài đặt tiếp theo.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230635/Hibernate-Plugin-3.png)

##### Bước 4: Chấp nhận điều khoản và hoàn tất cài đặt

- Đọc thỏa thuận giấy phép.
- Chấp nhận các điều khoản và điều kiện.
- Bấm **Finish** để hoàn tất cài đặt.
- Khởi động lại IDE nếu được yêu cầu.

Sau khi cài đặt, Hibernate Tools cung cấp một wizard để tạo file cấu hình Hibernate.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230631/Hibernate-Plugin-4.png)

##### Bước 5: Tạo hoặc mở một project Java/Maven

- Vào **File -> New -> Maven Project**.
- Tạo một project Maven mới hoặc mở một project có sẵn.
- Đảm bảo project có các dependency Hibernate và JDBC driver cần thiết.

##### Bước 6: Mở wizard tạo file cấu hình Hibernate

- Vào thư mục `src/main/resources`.
- Chuột phải vào thư mục và chọn **New -> Other**.
- Tìm **Hibernate** trong wizard.
- Chọn **Hibernate Configuration File (cfg.xml)**.
- Bấm **Next**.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230630/Hibernate-Plugin-5.png)

##### Bước 7: Cấu hình file Hibernate mới

Sau khi chọn wizard Hibernate Configuration File, một hộp thoại mới xuất hiện.

- Xem lại các tùy chọn tạo file cấu hình.
- Xác nhận project và thiết lập file đã chọn.
- Bấm **Next** để sang phần thiết lập vị trí file.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230628/Hibernate-Plugin-6.png)

##### Bước 8: Chọn vị trí file cấu hình

- Chọn thư mục đích, thường là `src/main/resources`.
- Nhập `hibernate.cfg.xml` làm tên file.
- Bấm **Next** để cấu hình kết nối cơ sở dữ liệu.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230626/Hibernate-Plugin-7.png)

##### Bước 9: Cấu hình kết nối cơ sở dữ liệu

Điền các thông tin kết nối cơ sở dữ liệu sau trong wizard cấu hình Hibernate:

- **Database Dialect:** chọn dialect tương ứng với cơ sở dữ liệu của bạn.
- **Driver Class:** chỉ định lớp JDBC driver, như `com.mysql.cj.jdbc.Driver` cho MySQL.
- **Connection URL:** nhập URL cơ sở dữ liệu, như `jdbc:mysql://localhost:3306/student_info`.
- **Username và Password:** điền thông tin đăng nhập MySQL của bạn.
- **Console Configuration:** tùy chọn tích ô này để tạo một Hibernate Console Configuration.

Bấm **Finish** để tạo file cấu hình.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230624/Hibernate-Plugin-8.png)

##### Bước 10: Kiểm tra file cấu hình được tạo

Sau khi hoàn tất wizard, Eclipse tạo file `hibernate.cfg.xml` ở vị trí đã chọn.

- Mở file vừa được tạo.
- Kiểm tra các thuộc tính kết nối cơ sở dữ liệu và dialect Hibernate.
- Kiểm tra xem các ánh xạ entity cần thiết đã được cấu hình chưa.
- Tự thêm các mục `mapping` còn thiếu nếu cần.

![](https://media.geeksforgeeks.org/wp-content/cdn-uploads/20220124230622/Hibernate-Plugin-9.png)

File cấu hình được tạo giờ có thể dùng để khởi tạo một ứng dụng Hibernate, sau khi đã kiểm tra các thiết lập cơ sở dữ liệu và ánh xạ entity.
