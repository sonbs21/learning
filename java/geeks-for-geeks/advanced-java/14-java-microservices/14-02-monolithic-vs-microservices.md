# Kiến trúc nguyên khối và kiến trúc microservices

> Nguồn: https://www.geeksforgeeks.org/software-engineering/monolithic-vs-microservices-architecture/

Kiến trúc nguyên khối (monolithic) và kiến trúc microservices là hai cách tiếp cận phổ biến để thiết kế ứng dụng phần mềm. Kiến trúc nguyên khối đóng gói các thành phần của ứng dụng thành một đơn vị triển khai duy nhất, còn kiến trúc microservices tổ chức ứng dụng thành các service có thể triển khai độc lập.

- Kiến trúc nguyên khối thường dễ phát triển và quản lý hơn lúc đầu, còn microservices đòi hỏi phối hợp vận hành nhiều hơn.
- Việc lựa chọn phụ thuộc vào quy mô ứng dụng, yêu cầu mở rộng, cấu trúc đội ngũ và nhu cầu bảo trì.

#### Kiến trúc nguyên khối

[Kiến trúc nguyên khối](https://www.geeksforgeeks.org/system-design/monolithic-architecture-system-design/) là cách tiếp cận thiết kế phần mềm trong đó các thành phần chính của ứng dụng, như giao diện người dùng, logic nghiệp vụ và tầng truy cập dữ liệu, được đóng gói và triển khai cùng nhau như một ứng dụng duy nhất.

![devops_9](https://media.geeksforgeeks.org/wp-content/uploads/20260120121708468357/devops_9.webp)

*Kiến trúc nguyên khối*

Sơ đồ minh họa cách các module của ứng dụng hoạt động trong một đơn vị triển khai. Các module này thường giao tiếp qua lời gọi hàm hoặc phương thức nội bộ và có thể dùng chung một cơ sở dữ liệu.

#### Kiến trúc microservices

[Kiến trúc microservices](https://www.geeksforgeeks.org/system-design/microservices/) chia ứng dụng thành các service nhỏ hơn, mỗi service chịu trách nhiệm một năng lực nghiệp vụ cụ thể. Các service này giao tiếp qua API, messaging hoặc sự kiện (event).

![frame_4118](https://media.geeksforgeeks.org/wp-content/uploads/20261015155215967368/frame_4118.webp)

*Kiến trúc microservices*

Sơ đồ cho thấy các service riêng biệt xử lý các chức năng khác nhau của ứng dụng. Mỗi service có thể được triển khai và mở rộng độc lập, dù vẫn phải quản lý việc giao tiếp và phụ thuộc giữa các service.

#### Nguyên khối và microservices

Bảng sau so sánh hai kiến trúc dựa trên cấu trúc, cách triển khai, khả năng mở rộng và yêu cầu vận hành.

| Khía cạnh | Kiến trúc nguyên khối | Kiến trúc microservices |
|---|---|---|
| Cấu trúc | Một ứng dụng triển khai duy nhất | Nhiều service triển khai độc lập |
| Triển khai | Toàn bộ ứng dụng được triển khai cùng lúc | Các service có thể triển khai riêng |
| Mở rộng | Thường mở rộng toàn bộ ứng dụng | Từng service có thể mở rộng độc lập |
| Giao tiếp | Chủ yếu dùng lời gọi phương thức nội bộ | Dùng API, messaging hoặc sự kiện |
| Độ phức tạp | Đơn giản hơn để phát triển và vận hành lúc đầu | Cần quản lý hệ thống phân tán |
| Quản lý dữ liệu | Thường dùng một cơ sở dữ liệu chung | Thường mỗi service sở hữu dữ liệu riêng |
| Cô lập lỗi | Một lỗi có thể ảnh hưởng toàn bộ ứng dụng | Lỗi có thể được cô lập trong từng service, nhưng vẫn có thể lan ra |
| Bảo trì | Thay đổi có thể đòi hỏi triển khai lại ứng dụng | Từng service có thể được cập nhật độc lập |
| Linh hoạt công nghệ | Thường dùng chung một bộ công nghệ | Các service khác nhau có thể dùng công nghệ khác nhau |

#### Khi nào nên dùng nguyên khối và khi nào nên dùng microservices

Việc chọn giữa kiến trúc nguyên khối và microservices phụ thuộc vào yêu cầu của ứng dụng, quy mô đội ngũ và nhu cầu triển khai, mở rộng độc lập.

![monolith_vs_microservices](https://media.geeksforgeeks.org/wp-content/uploads/20261116172108610689/monolith_vs_microservices.webp)

##### Khi nào dùng kiến trúc nguyên khối

- Ứng dụng nhỏ với chức năng hạn chế và yêu cầu đơn giản.
- Startup hoặc MVP cần phát triển nhanh ban đầu với đội ngũ nhỏ.
- Ứng dụng nghiệp vụ nội bộ với lưu lượng dễ dự đoán và nguồn lực vận hành hạn chế.

##### Khi nào dùng kiến trúc microservices

- Nền tảng thương mại điện tử lớn, nơi danh mục sản phẩm, đơn hàng và thanh toán cần mở rộng độc lập.
- Ứng dụng do nhiều đội phát triển, cần phát hành tính năng độc lập với nhau.
- Hệ thống có các loại tải khác nhau, hưởng lợi từ việc triển khai, mở rộng và cô lập lỗi riêng biệt.

Cả hai kiến trúc đều có thể phục vụ ứng dụng lớn. Kiến trúc nguyên khối thường giảm độ phức tạp ban đầu, còn microservices mang lại sự linh hoạt trong triển khai, đổi lại độ phức tạp vận hành tăng lên.
