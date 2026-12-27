# Trộn lẫn các loại Aspect (Mixing Aspect Types)

> Nguồn: [Mixing Aspect Types](https://docs.spring.io/spring-framework/reference/core/aop/mixing-styles.html) (Spring Framework 7.1.0)

Hoàn toàn có thể trộn lẫn trong cùng một cấu hình các aspect kiểu @AspectJ (dùng hỗ trợ auto-proxying), các aspect `<aop:aspect>` định nghĩa bằng schema, các advisor khai báo bằng `<aop:advisor>`, và thậm chí cả proxy và interceptor theo các kiểu khác. Tất cả đều được hiện thực bằng cùng một cơ chế hỗ trợ bên dưới và có thể cùng tồn tại mà không gặp khó khăn gì.
