# Spring Expression Language (SpEL)

> Nguồn: [Spring Expression Language (SpEL)](https://docs.spring.io/spring-framework/reference/core/expressions.html) (Spring Framework 7.1.0)

Spring Expression Language (viết tắt là "SpEL") là một ngôn ngữ biểu thức (expression language) mạnh mẽ, hỗ trợ truy vấn và thao tác với một đồ thị object (object graph) lúc runtime. Cú pháp của ngôn ngữ tương tự [Jakarta Expression Language](https://jakarta.ee/specifications/expression-language/) nhưng có thêm các tính năng bổ sung, nổi bật nhất là gọi method và chức năng template chuỗi cơ bản.

Dù có một số ngôn ngữ biểu thức Java khác — như OGNL, MVEL và JBoss EL — Spring Expression Language được tạo ra để cung cấp cho cộng đồng Spring một ngôn ngữ biểu thức duy nhất, được hỗ trợ tốt, có thể dùng xuyên suốt mọi sản phẩm trong danh mục Spring. Các tính năng của ngôn ngữ được định hướng bởi yêu cầu của các dự án trong danh mục Spring, bao gồm cả yêu cầu về công cụ cho việc gợi ý code (code completion) trong hỗ trợ IDE [Spring Tools](https://spring.io/tools). Dù vậy, SpEL dựa trên một API không phụ thuộc công nghệ, cho phép tích hợp các implementation ngôn ngữ biểu thức khác nếu cần.

Dù SpEL là nền tảng cho việc đánh giá biểu thức trong danh mục Spring, nó không gắn trực tiếp với Spring và có thể được dùng độc lập. Để tự đầy đủ, nhiều ví dụ trong chương này dùng SpEL như thể nó là một ngôn ngữ biểu thức độc lập. Điều này đòi hỏi tạo một vài class hạ tầng khởi động, như parser. Phần lớn người dùng Spring không cần đụng tới hạ tầng này mà chỉ cần viết các chuỗi biểu thức để đánh giá. Một ví dụ cho cách dùng điển hình này là tích hợp SpEL vào việc tạo bean definition dựa trên XML hoặc annotation, như trình bày trong [Hỗ trợ biểu thức khi định nghĩa bean definition](2%20-%20Expressions%20in%20Bean%20Definitions.md).

Chương này trình bày các tính năng của ngôn ngữ biểu thức, API và cú pháp của nó. Ở nhiều chỗ, các class `Inventor` và `Society` được dùng làm object đích cho việc đánh giá biểu thức. Khai báo của các class này và dữ liệu dùng để điền chúng được liệt kê ở cuối chương.

Ngôn ngữ biểu thức hỗ trợ các chức năng sau:

* Biểu thức literal
* Truy cập property, mảng, list và map
* Inline list
* Inline map
* Tạo mảng
* Toán tử quan hệ
* Biểu thức chính quy (regular expression)
* Toán tử logic
* Toán tử chuỗi
* Toán tử toán học
* Phép gán
* Biểu thức kiểu (type expression)
* Gọi method
* Gọi constructor
* Biến (variable)
* Hàm do người dùng định nghĩa
* Tham chiếu bean
* Toán tử ba ngôi (ternary), Elvis và safe-navigation
* Collection projection (phép chiếu collection)
* Collection selection (phép chọn collection)
* Biểu thức template

## Các bài trong chương

1. [Đánh giá biểu thức (Evaluation)](1%20-%20Evaluation.md)
2. [Biểu thức trong Bean Definition](2%20-%20Expressions%20in%20Bean%20Definitions.md)
3. [Tham khảo ngôn ngữ (Language Reference)](3%20-%20Language%20Reference/0%20-%20Language%20Reference.md)
4. [Các class dùng trong ví dụ](4%20-%20Classes%20Used%20in%20the%20Examples.md)
