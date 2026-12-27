# Validation, Data Binding và Type Conversion (Validation, Data Binding, and Type Conversion)

> Nguồn: [Validation, Data Binding, and Type Conversion](https://docs.spring.io/spring-framework/reference/core/validation.html) (Spring Framework 7.1.0)

Có cả ưu lẫn nhược điểm khi coi validation (kiểm tra tính hợp lệ) là business logic, và Spring đưa ra một thiết kế cho validation và data binding (gắn dữ liệu) không loại trừ cách nào. Cụ thể, validation không nên bị gắn với tầng web, nên dễ bản địa hóa, và nên có thể cắm vào bất kỳ validator nào sẵn có. Xét đến những mối quan tâm này, Spring cung cấp một contract `Validator` vừa cơ bản vừa rất dễ dùng ở mọi tầng của ứng dụng.

Data binding hữu ích để cho phép dữ liệu người dùng nhập được gắn động vào domain model của ứng dụng (hoặc bất kỳ object nào bạn dùng để xử lý dữ liệu người dùng nhập). Spring cung cấp `DataBinder` với cái tên rất đúng để làm chính việc đó. `Validator` và `DataBinder` tạo nên package `validation`, chủ yếu được dùng ở tầng web nhưng không giới hạn ở đó.

`BeanWrapper` là một khái niệm nền tảng trong Spring Framework và được dùng ở rất nhiều nơi. Tuy nhiên, có lẽ bạn không cần dùng trực tiếp `BeanWrapper`. Dù vậy, vì đây là tài liệu tham khảo, chúng tôi cho rằng nên có đôi chút giải thích. Chúng tôi giải thích `BeanWrapper` trong chương này, vì nếu bạn có dùng nó, nhiều khả năng bạn sẽ dùng khi cố gắn dữ liệu vào object.

`DataBinder` của Spring và `BeanWrapper` ở cấp thấp hơn đều dùng các implementation `PropertyEditorSupport` để phân tích (parse) và định dạng (format) giá trị property. Các kiểu `PropertyEditor` và `PropertyEditorSupport` là một phần của đặc tả JavaBeans và cũng được giải thích trong chương này. Package `core.convert` của Spring cung cấp một tiện ích chuyển đổi kiểu tổng quát, cùng với package `format` ở cấp cao hơn để định dạng giá trị field trên UI. Bạn có thể dùng các package này làm lựa chọn đơn giản hơn thay cho các implementation `PropertyEditorSupport`. Chúng cũng được bàn trong chương này.

Spring hỗ trợ Java Bean Validation thông qua hạ tầng thiết lập và một adapter tới contract `Validator` riêng của Spring. Ứng dụng có thể bật Bean Validation một lần ở phạm vi toàn cục, như mô tả trong [Java Bean Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html), và dùng nó độc quyền cho mọi nhu cầu validation. Ở tầng web, ứng dụng có thể đăng ký thêm các instance `Validator` của Spring cục bộ cho controller theo từng `DataBinder`, như mô tả trong [Cấu hình một `DataBinder`](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html#validation-binder), điều này hữu ích để cắm vào logic validation tùy chỉnh.

## Các bài trong chương

1. [Validation dùng interface Validator của Spring](1%20-%20Validation%20Using%20Spring's%20Validator%20Interface.md)
2. [Data Binding](2%20-%20Data%20Binding.md)
3. [Phân giải mã lỗi thành thông báo lỗi](3%20-%20Resolving%20Error%20Codes%20to%20Error%20Messages.md)
4. [Spring Type Conversion](4%20-%20Spring%20Type%20Conversion.md)
5. [Spring Field Formatting](5%20-%20Spring%20Field%20Formatting.md)
6. [Cấu hình định dạng Date và Time toàn cục](6%20-%20Configuring%20a%20Global%20Date%20and%20Time%20Format.md)
7. [Java Bean Validation](7%20-%20Java%20Bean%20Validation.md)
