# AOP Proxy (AOP Proxies)

> Nguồn: [AOP Proxies](https://docs.spring.io/spring-framework/reference/core/aop/introduction-proxies.html) (Spring Framework 7.1.0)

Spring AOP mặc định dùng JDK dynamic proxy chuẩn cho AOP proxy. Điều này cho phép proxy bất kỳ interface (hoặc tập interface) nào.

Spring AOP cũng có thể dùng CGLIB proxy. Điều này cần thiết để proxy class thay vì interface. Mặc định, CGLIB được dùng nếu một business object không implement interface nào. Vì lập trình theo interface thay vì class là một thực hành tốt, các business class thường implement một hoặc nhiều business interface. Có thể [buộc dùng CGLIB](8%20-%20Proxying%20Mechanisms.md), trong những trường hợp (hy vọng là hiếm) khi bạn cần advise một method không được khai báo trên interface, hoặc khi bạn cần truyền một object được proxy vào một method dưới dạng kiểu cụ thể.

Điều quan trọng là nắm được thực tế rằng Spring AOP dựa trên proxy. Xem [Hiểu về AOP Proxy](8%20-%20Proxying%20Mechanisms.md#aop-understanding-aop-proxies) để xem xét kỹ lưỡng chi tiết hiện thực này thực sự có ý nghĩa gì.
