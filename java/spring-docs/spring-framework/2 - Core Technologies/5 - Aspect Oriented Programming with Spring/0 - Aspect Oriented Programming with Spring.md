# Lập trình hướng khía cạnh với Spring (Aspect Oriented Programming with Spring)

> Nguồn: [Aspect Oriented Programming with Spring](https://docs.spring.io/spring-framework/reference/core/aop.html) (Spring Framework 7.1.0)

Lập trình hướng khía cạnh (Aspect-oriented Programming – AOP) bổ sung cho Lập trình hướng đối tượng (Object-oriented Programming – OOP) bằng cách đưa ra một cách nghĩ khác về cấu trúc chương trình. Đơn vị mô-đun hóa chính trong OOP là class, còn trong AOP đơn vị mô-đun hóa là aspect (khía cạnh). Aspect cho phép mô-đun hóa các mối quan tâm (concern) (chẳng hạn như quản lý transaction) trải rộng qua nhiều kiểu và object. (Những mối quan tâm như vậy thường được gọi là các mối quan tâm "cắt ngang" (crosscutting) trong tài liệu về AOP.)

Một trong những thành phần then chốt của Spring là AOP framework. Dù Spring IoC container không phụ thuộc vào AOP (nghĩa là bạn không cần dùng AOP nếu không muốn), AOP bổ sung cho Spring IoC để tạo nên một giải pháp middleware rất mạnh.

> **Spring AOP với AspectJ pointcut (Spring AOP with AspectJ pointcuts)**
>
> Spring cung cấp các cách đơn giản và mạnh mẽ để viết aspect tùy chỉnh, dùng [cách tiếp cận dựa trên schema](5%20-%20Schema-based%20AOP%20Support.md) hoặc [kiểu annotation @AspectJ](4%20-%20@AspectJ%20support/0%20-%20@AspectJ%20support.md). Cả hai kiểu này đều cung cấp advice có kiểu đầy đủ (fully typed) và dùng ngôn ngữ pointcut của AspectJ, trong khi vẫn dùng Spring AOP để weaving (đan xen).
>
> Chương này thảo luận về hỗ trợ AOP dựa trên schema và @AspectJ. Hỗ trợ AOP ở tầng thấp hơn được thảo luận trong [chương tiếp theo](https://docs.spring.io/spring-framework/reference/core/aop-api.html).

AOP được dùng trong Spring Framework để:

* Cung cấp các dịch vụ doanh nghiệp dạng khai báo (declarative). Dịch vụ quan trọng nhất trong số đó là [quản lý transaction dạng khai báo](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html).
* Cho phép người dùng hiện thực các aspect tùy chỉnh, bổ sung việc dùng OOP bằng AOP.

> **Ghi chú (Note)**
>
> Nếu bạn chỉ quan tâm tới các dịch vụ khai báo chung hoặc các dịch vụ middleware khai báo đóng gói sẵn khác như pooling, bạn không cần làm việc trực tiếp với Spring AOP và có thể bỏ qua phần lớn chương này.

## Các bài trong chương

1. [AOP Concepts](1%20-%20AOP%20Concepts.md)
2. [Spring AOP Capabilities and Goals](2%20-%20Spring%20AOP%20Capabilities%20and%20Goals.md)
3. [AOP Proxies](3%20-%20AOP%20Proxies.md)
4. [@AspectJ support](4%20-%20@AspectJ%20support/0%20-%20@AspectJ%20support.md)
5. [Schema-based AOP Support](5%20-%20Schema-based%20AOP%20Support.md)
6. [Choosing which AOP Declaration Style to Use](6%20-%20Choosing%20which%20AOP%20Declaration%20Style%20to%20Use.md)
7. [Mixing Aspect Types](7%20-%20Mixing%20Aspect%20Types.md)
8. [Proxying Mechanisms](8%20-%20Proxying%20Mechanisms.md)
9. [Programmatic Creation of @AspectJ Proxies](9%20-%20Programmatic%20Creation%20of%20@AspectJ%20Proxies.md)
10. [Using AspectJ with Spring Applications](10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md)
11. [Further Resources](11%20-%20Further%20Resources.md)
