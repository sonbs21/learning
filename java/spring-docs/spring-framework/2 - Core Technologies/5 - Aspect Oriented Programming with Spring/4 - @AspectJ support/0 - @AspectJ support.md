# Hỗ trợ @AspectJ (@AspectJ support)

> Nguồn: [@AspectJ support](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj.html) (Spring Framework 7.1.0)

@AspectJ chỉ một kiểu khai báo aspect dưới dạng các class Java thông thường được chú thích bằng annotation. Kiểu @AspectJ được [dự án AspectJ](https://www.eclipse.org/aspectj) giới thiệu như một phần của bản phát hành AspectJ 5. Spring diễn giải cùng các annotation như AspectJ 5, dùng một thư viện do AspectJ cung cấp để parse và khớp pointcut. Tuy nhiên, AOP runtime vẫn là Spring AOP thuần, và không có phụ thuộc nào vào AspectJ compiler hay weaver.

> **Ghi chú (Note)**
>
> Dùng AspectJ compiler và weaver cho phép dùng toàn bộ ngôn ngữ AspectJ và được thảo luận trong [Dùng AspectJ với ứng dụng Spring](../10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md).

## Các bài trong chương

1. [Enabling @AspectJ Support](1%20-%20Enabling%20@AspectJ%20Support.md)
2. [Declaring an Aspect](2%20-%20Declaring%20an%20Aspect.md)
3. [Declaring a Pointcut](3%20-%20Declaring%20a%20Pointcut.md)
4. [Declaring Advice](4%20-%20Declaring%20Advice.md)
5. [Introductions](5%20-%20Introductions.md)
6. [Aspect Instantiation Models](6%20-%20Aspect%20Instantiation%20Models.md)
7. [An AOP Example](7%20-%20An%20AOP%20Example.md)
