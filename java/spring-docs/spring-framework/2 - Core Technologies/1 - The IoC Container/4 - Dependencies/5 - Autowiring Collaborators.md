# Autowiring các Collaborator

> Nguồn: [Autowiring Collaborators](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-autowire.html) (Spring Framework 7.1.0)

Spring container có thể tự động liên kết (autowire) các mối quan hệ giữa các bean cộng tác. Bạn có thể để Spring tự động phân giải các collaborator (các bean khác) cho bean của bạn bằng cách xem xét nội dung của `ApplicationContext`. Autowiring có những ưu điểm sau:

* Autowiring có thể giảm đáng kể nhu cầu chỉ định property hoặc tham số constructor. (Các cơ chế khác, chẳng hạn bean template [được bàn ở chỗ khác trong chương này](https://docs.spring.io/spring-framework/reference/core/beans/child-bean-definitions.html), cũng có giá trị về mặt này.)
* Autowiring có thể cập nhật cấu hình khi các object của bạn thay đổi. Ví dụ, nếu bạn cần thêm một dependency vào một class, dependency đó có thể được đáp ứng tự động mà bạn không cần sửa cấu hình. Vì vậy autowiring có thể đặc biệt hữu ích trong quá trình phát triển, mà không loại bỏ lựa chọn chuyển sang liên kết tường minh (explicit wiring) khi codebase đã ổn định hơn.

Khi dùng configuration metadata dạng XML (xem [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)), bạn có thể chỉ định chế độ autowire cho một bean definition bằng thuộc tính `autowire` của phần tử `<bean/>`. Chức năng autowiring có bốn chế độ. Bạn chỉ định autowiring cho từng bean và do đó có thể chọn bean nào được autowire. Bảng sau mô tả bốn chế độ autowiring:

*Bảng 1. Các chế độ autowiring*

| Chế độ | Giải thích |
|---|---|
| `no` | (Mặc định) Không autowiring. Tham chiếu bean phải được định nghĩa bằng các phần tử `ref`. Không khuyến khích thay đổi thiết lập mặc định cho các hệ thống lớn, vì chỉ định collaborator tường minh mang lại khả năng kiểm soát và sự rõ ràng cao hơn. Ở một mức độ nào đó, nó còn đóng vai trò tài liệu hóa cấu trúc của hệ thống. |
| `byName` | Autowiring theo tên property. Spring tìm một bean có cùng tên với property cần được autowire. Ví dụ, nếu một bean definition được đặt autowire theo tên và nó có property `master` (tức là có method `setMaster(..)`), Spring sẽ tìm bean definition tên `master` và dùng nó để gán cho property. |
| `byType` | Cho phép một property được autowire nếu trong container tồn tại đúng một bean có kiểu của property đó. Nếu có nhiều hơn một, một exception nghiêm trọng (fatal) sẽ được ném ra, cho biết bạn không thể dùng autowiring `byType` cho bean đó. Nếu không có bean nào khớp, không có gì xảy ra (property không được gán). |
| `constructor` | Tương tự `byType` nhưng áp dụng cho tham số constructor. Nếu trong container không có đúng một bean có kiểu của tham số constructor, một lỗi nghiêm trọng sẽ được phát sinh. |

Với chế độ autowiring `byType` hoặc `constructor`, bạn có thể liên kết mảng (array) và collection có kiểu. Trong những trường hợp đó, tất cả các ứng viên autowire trong container khớp với kiểu mong đợi đều được cung cấp để đáp ứng dependency. Bạn có thể autowire các instance `Map` kiểu mạnh nếu kiểu key mong đợi là `String`. Giá trị của một instance `Map` được autowire gồm tất cả các instance bean khớp với kiểu mong đợi, và key của instance `Map` chứa tên bean tương ứng.

<a id="beans-autowired-exceptions"></a>
## Giới hạn và nhược điểm của Autowiring

Autowiring hoạt động tốt nhất khi được dùng nhất quán trong toàn bộ dự án. Nếu autowiring không được dùng phổ biến, việc chỉ dùng nó để liên kết một hoặc hai bean definition có thể gây khó hiểu cho các lập trình viên.

Hãy cân nhắc các giới hạn và nhược điểm của autowiring:

* Các dependency tường minh trong thiết lập `property` và `constructor-arg` luôn ghi đè autowiring. Bạn không thể autowire các property đơn giản như primitive, `Strings` và `Classes` (cũng như mảng của các property đơn giản đó). Giới hạn này là do thiết kế.
* Autowiring kém chính xác hơn liên kết tường minh. Mặc dù vậy, như đã nói trong bảng trên, Spring cẩn thận tránh việc đoán khi có sự mơ hồ có thể dẫn tới kết quả không mong muốn. Mối quan hệ giữa các object do Spring quản lý không còn được tài liệu hóa một cách tường minh.
* Thông tin liên kết có thể không có sẵn cho các công cụ sinh tài liệu từ Spring container.
* Nhiều bean definition trong container có thể khớp với kiểu được chỉ định bởi setter method hoặc tham số constructor cần autowire. Với mảng, collection hoặc instance `Map`, điều này không nhất thiết là vấn đề. Tuy nhiên, với các dependency mong đợi một giá trị duy nhất, sự mơ hồ này không được giải quyết một cách tùy tiện. Nếu không có bean definition duy nhất nào, một exception sẽ được ném ra.

Trong tình huống sau cùng, bạn có một số lựa chọn:

* Bỏ autowiring, chuyển sang liên kết tường minh.
* Tránh autowiring cho một bean definition bằng cách đặt thuộc tính `autowire-candidate` của nó thành `false`, như mô tả trong [phần tiếp theo](#beans-factory-autowire-candidate).
* Chỉ định một bean definition duy nhất làm ứng viên chính (primary) bằng cách đặt thuộc tính `primary` của phần tử `<bean/>` của nó thành `true`.
* Dùng cách kiểm soát chi tiết hơn có sẵn trong cấu hình dựa trên annotation, như mô tả trong [Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html).

<a id="beans-factory-autowire-candidate"></a>
## Loại một Bean khỏi Autowiring

Bạn có thể loại một bean khỏi autowiring theo từng bean. Trong định dạng XML của Spring, đặt thuộc tính `autowire-candidate` của phần tử `<bean/>` thành `false`; với annotation `@Bean`, thuộc tính này có tên `autowireCandidate`. Container sẽ khiến bean definition cụ thể đó không khả dụng với hạ tầng autowiring, bao gồm cả các điểm tiêm dựa trên annotation như [`@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).

> **Ghi chú (Note)**
>
> Thuộc tính `autowire-candidate` được thiết kế để chỉ ảnh hưởng tới autowiring dựa trên kiểu. Nó không ảnh hưởng tới các tham chiếu tường minh theo tên, những tham chiếu này vẫn được phân giải ngay cả khi bean được chỉ định không được đánh dấu là ứng viên autowire. Hệ quả là autowiring theo tên vẫn tiêm bean nếu tên khớp.

Bạn cũng có thể giới hạn các ứng viên autowire dựa trên việc so khớp mẫu (pattern-matching) với tên bean. Phần tử `<beans/>` cấp cao nhất chấp nhận một hoặc nhiều mẫu trong thuộc tính `default-autowire-candidates`. Ví dụ, để giới hạn trạng thái ứng viên autowire cho bất kỳ bean nào có tên kết thúc bằng `Repository`, hãy cung cấp giá trị `*Repository`. Để cung cấp nhiều mẫu, hãy định nghĩa chúng trong một danh sách phân tách bằng dấu phẩy. Một giá trị tường minh `true` hoặc `false` cho thuộc tính `autowire-candidate` của bean definition luôn được ưu tiên. Với những bean như vậy, các quy tắc so khớp mẫu không áp dụng.

Các kỹ thuật này hữu ích cho những bean mà bạn không bao giờ muốn được tiêm vào bean khác qua autowiring. Điều đó không có nghĩa là bản thân bean bị loại trừ không thể được cấu hình bằng autowiring. Đúng hơn, bản thân bean đó không phải là ứng viên để autowire vào các bean khác.

> **Ghi chú (Note)**
>
> Kể từ 6.2, các method `@Bean` hỗ trợ hai biến thể của cờ ứng viên autowire: `autowireCandidate` và `defaultCandidate`.
>
> Khi dùng [qualifier](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html), một bean được đánh dấu `defaultCandidate=false` chỉ khả dụng cho các điểm tiêm có thêm chỉ dẫn qualifier. Điều này hữu ích cho các delegate bị giới hạn, vốn được dự định để có thể tiêm ở một số khu vực nhất định nhưng không được phép cản trở các bean cùng kiểu ở những nơi khác. Một bean như vậy sẽ không bao giờ được tiêm chỉ dựa trên kiểu khai báo đơn thuần, mà phải dựa trên kiểu cộng với qualifier cụ thể.
>
> Ngược lại, `autowireCandidate=false` hoạt động giống hệt thuộc tính `autowire-candidate` như đã giải thích ở trên: một bean như vậy sẽ không bao giờ được tiêm theo kiểu.
