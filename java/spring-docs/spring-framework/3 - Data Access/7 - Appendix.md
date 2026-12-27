# Phụ lục (Appendix)

> Nguồn: [Appendix](https://docs.spring.io/spring-framework/reference/data-access/appendix.html) (Spring Framework 7.1.0)

<a id="xsd-schemas"></a>
## XML Schema (XML Schemas)

Phần này của phụ lục liệt kê các XML schema cho truy cập dữ liệu, bao gồm:

* [Schema `tx`](#xsd-schemas-tx)
* [Schema `jdbc`](#xsd-schemas-jdbc)

<a id="xsd-schemas-tx"></a>
### Schema `tx` (The `tx` Schema)

Các thẻ `tx` xử lý việc cấu hình mọi bean trong hỗ trợ transaction toàn diện của Spring. Các thẻ này được trình bày trong chương [Quản lý Transaction](1%20-%20Transaction%20Management/0%20-%20Transaction%20Management.md).

> **Mẹo (Tip)**
>
> Chúng tôi đặc biệt khuyến khích bạn xem file `'spring-tx.xsd'` đi kèm bản phân phối Spring. File này chứa XML Schema cho cấu hình transaction của Spring và bao quát mọi phần tử khác nhau trong namespace `tx`, bao gồm giá trị mặc định của thuộc tính và thông tin tương tự. File này được tài liệu hóa ngay bên trong, do đó thông tin không được lặp lại ở đây để tuân thủ nguyên tắc DRY (Don't Repeat Yourself).

Để đầy đủ, để dùng các phần tử trong schema `tx`, bạn cần có phần mở đầu sau ở đầu file cấu hình XML Spring. Văn bản trong đoạn sau tham chiếu schema đúng để các thẻ trong namespace `tx` có sẵn cho bạn:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:tx="http://www.springframework.org/schema/tx" (1)
	xmlns:aop="http://www.springframework.org/schema/aop"
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/tx
		https://www.springframework.org/schema/tx/spring-tx.xsd (2)
		http://www.springframework.org/schema/aop
		https://www.springframework.org/schema/aop/spring-aop.xsd">

	<!-- bean definitions here -->

</beans>
```

1. Khai báo việc dùng namespace `tx`.
2. Chỉ định vị trí (cùng các vị trí schema khác).

> **Ghi chú (Note)**
>
> Thường thì khi dùng các phần tử trong namespace `tx`, bạn cũng dùng các phần tử từ namespace `aop` (vì hỗ trợ transaction khai báo trong Spring được hiện thực bằng AOP). Đoạn XML trên chứa các dòng liên quan cần thiết để tham chiếu schema `aop` để các phần tử trong namespace `aop` có sẵn cho bạn.

<a id="xsd-schemas-jdbc"></a>
### Schema `jdbc` (The `jdbc` Schema)

Các phần tử `jdbc` cho phép bạn nhanh chóng cấu hình một cơ sở dữ liệu nhúng hoặc khởi tạo một data source hiện có. Các phần tử này được tài liệu hóa lần lượt trong [Hỗ trợ cơ sở dữ liệu nhúng](3%20-%20Data%20Access%20with%20JDBC/9%20-%20Embedded%20Database%20Support.md) và [Khởi tạo một DataSource](3%20-%20Data%20Access%20with%20JDBC/10%20-%20Initializing%20a%20DataSource.md).

Để dùng các phần tử trong schema `jdbc`, bạn cần có phần mở đầu sau ở đầu file cấu hình XML Spring. Văn bản trong đoạn sau tham chiếu schema đúng để các phần tử trong namespace `jdbc` có sẵn cho bạn:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:jdbc="http://www.springframework.org/schema/jdbc" (1)
	xsi:schemaLocation="
		http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/jdbc
		https://www.springframework.org/schema/jdbc/spring-jdbc.xsd"> (2)

	<!-- bean definitions here -->

</beans>
```

1. Khai báo việc dùng namespace `jdbc`.
2. Chỉ định vị trí (cùng các vị trí schema khác).
