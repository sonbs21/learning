# Các thiết lập `<tx:advice/>` (`<tx:advice/>` Settings)

> Nguồn: [<tx:advice/> Settings](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/txadvice-settings.html) (Spring Framework 7.1.0)

Mục này tóm tắt các thiết lập transaction khác nhau mà bạn có thể chỉ định bằng thẻ `<tx:advice/>`. Các thiết lập `<tx:advice/>` mặc định là:

* [Thiết lập propagation](7%20-%20Transaction%20Propagation.md) là `REQUIRED.`
* Mức isolation là `DEFAULT.`
* Transaction là read-write.
* Timeout của transaction mặc định là timeout mặc định của hệ thống transaction bên dưới, hoặc không có nếu timeout không được hỗ trợ.
* Mọi `RuntimeException` đều kích hoạt rollback, còn mọi `Exception` checked thì không.

Bạn có thể thay đổi các thiết lập mặc định này. Bảng sau tóm tắt các thuộc tính khác nhau của các thẻ `<tx:method/>` được lồng trong các thẻ `<tx:advice/>` và `<tx:attributes/>`:

**Bảng 1. Các thiết lập `<tx:method/>`**

| Thuộc tính | Bắt buộc? | Mặc định | Mô tả |
|---|---|---|---|
| `name` | Có | | Tên các method mà thuộc tính transaction sẽ được gắn vào. Ký tự wildcard (*) có thể được dùng để gắn cùng thiết lập thuộc tính transaction cho nhiều method (ví dụ, `get*`, `handle*`, `on*Event`, v.v.). |
| `propagation` | Không | `REQUIRED` | Hành vi lan truyền transaction. |
| `isolation` | Không | `DEFAULT` | Mức cô lập transaction. Chỉ áp dụng cho các thiết lập propagation `REQUIRED` hoặc `REQUIRES_NEW`. |
| `timeout` | Không | -1 | Timeout của transaction (giây). Chỉ áp dụng cho propagation `REQUIRED` hoặc `REQUIRES_NEW`. |
| `read-only` | Không | false | Transaction read-write hay read-only. Chỉ áp dụng cho `REQUIRED` hoặc `REQUIRES_NEW`. |
| `rollback-for` | Không | | Danh sách các instance `Exception` kích hoạt rollback, phân tách bằng dấu phẩy. Ví dụ, `com.foo.MyBusinessException,ServletException`. |
| `no-rollback-for` | Không | | Danh sách các instance `Exception` không kích hoạt rollback, phân tách bằng dấu phẩy. Ví dụ, `com.foo.MyBusinessException,ServletException`. |
