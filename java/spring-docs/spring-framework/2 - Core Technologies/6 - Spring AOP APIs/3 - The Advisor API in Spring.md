# Advisor API trong Spring (The Advisor API in Spring)

> Nguồn: [The Advisor API in Spring](https://docs.spring.io/spring-framework/reference/core/aop-api/advisor.html) (Spring Framework 7.1.0)

Trong Spring, một Advisor là một aspect chỉ chứa một object advice duy nhất gắn với một biểu thức pointcut.

Ngoại trừ trường hợp đặc biệt của introduction, bất kỳ advisor nào cũng có thể dùng với bất kỳ advice nào. `org.springframework.aop.support.DefaultPointcutAdvisor` là class advisor được dùng phổ biến nhất. Nó có thể dùng với `MethodInterceptor`, `BeforeAdvice` hoặc `ThrowsAdvice`.

Có thể trộn lẫn các loại advisor và advice trong Spring trong cùng một AOP proxy. Ví dụ, bạn có thể dùng một interception around advice, throws advice và before advice trong cùng một cấu hình proxy. Spring tự động tạo chuỗi interceptor cần thiết.
