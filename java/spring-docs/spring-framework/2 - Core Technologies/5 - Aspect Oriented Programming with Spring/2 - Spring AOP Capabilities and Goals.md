# Khả năng và mục tiêu của Spring AOP (Spring AOP Capabilities and Goals)

> Nguồn: [Spring AOP Capabilities and Goals](https://docs.spring.io/spring-framework/reference/core/aop/introduction-spring-defn.html) (Spring Framework 7.1.0)

Spring AOP được hiện thực bằng Java thuần. Không cần một quy trình biên dịch đặc biệt nào. Spring AOP không cần kiểm soát cây phân cấp class loader, và vì thế phù hợp để dùng trong servlet container hoặc application server.

Spring AOP hiện chỉ hỗ trợ join point là việc thực thi method (advise việc thực thi method trên Spring bean). Việc chặn truy cập field (field interception) chưa được hiện thực, dù hỗ trợ field interception có thể được thêm vào mà không phá vỡ các API cốt lõi của Spring AOP. Nếu bạn cần advise các join point truy cập và cập nhật field, hãy cân nhắc một ngôn ngữ như AspectJ.

Cách tiếp cận AOP của Spring AOP khác với hầu hết các AOP framework khác. Mục tiêu không phải là cung cấp bản hiện thực AOP đầy đủ nhất (dù Spring AOP khá mạnh). Thay vào đó, mục tiêu là tích hợp chặt chẽ giữa hiện thực AOP và Spring IoC, để giúp giải quyết các vấn đề thường gặp trong ứng dụng doanh nghiệp.

Vì vậy, ví dụ, chức năng AOP của Spring Framework thường được dùng kết hợp với Spring IoC container. Aspect được cấu hình bằng cú pháp bean definition thông thường (dù điều này cho phép các khả năng "auto-proxying" mạnh mẽ). Đây là một khác biệt then chốt so với các hiện thực AOP khác. Có những việc bạn không thể làm dễ dàng hoặc hiệu quả với Spring AOP, như advise các object rất chi tiết (thường là domain object). AspectJ là lựa chọn tốt nhất trong những trường hợp đó. Tuy nhiên, kinh nghiệm của chúng tôi là Spring AOP cung cấp giải pháp xuất sắc cho hầu hết các vấn đề trong ứng dụng Java doanh nghiệp có thể giải quyết bằng AOP.

Spring AOP không bao giờ cố cạnh tranh với AspectJ để cung cấp một giải pháp AOP toàn diện. Chúng tôi tin rằng cả các framework dựa trên proxy như Spring AOP lẫn các framework đầy đủ như AspectJ đều có giá trị và chúng bổ sung cho nhau, chứ không cạnh tranh. Spring tích hợp liền mạch Spring AOP và IoC với AspectJ, để cho phép mọi cách dùng AOP trong một kiến trúc ứng dụng nhất quán dựa trên Spring. Sự tích hợp này không ảnh hưởng tới Spring AOP API hay AOP Alliance API. Spring AOP vẫn tương thích ngược. Xem [chương tiếp theo](https://docs.spring.io/spring-framework/reference/core/aop-api.html) để thảo luận về các Spring AOP API.

> **Ghi chú (Note)**
>
> Một trong những nguyên lý trung tâm của Spring Framework là tính không xâm lấn (non-invasiveness). Đây là ý tưởng rằng bạn không nên bị buộc phải đưa các class và interface đặc thù của framework vào business hoặc domain model của mình. Tuy nhiên, ở một số nơi, Spring Framework cho bạn tùy chọn đưa các phụ thuộc đặc thù của Spring Framework vào codebase. Lý do đưa ra các tùy chọn như vậy là vì trong một số kịch bản, đọc hoặc viết một phần chức năng cụ thể theo cách đó đơn giản là dễ hơn. Tuy nhiên, Spring Framework (hầu như) luôn cho bạn lựa chọn: Bạn có quyền tự do đưa ra quyết định có hiểu biết về tùy chọn nào phù hợp nhất với trường hợp sử dụng hoặc kịch bản cụ thể của bạn.
>
> Một lựa chọn liên quan tới chương này là chọn AOP framework nào (và kiểu AOP nào). Bạn có thể chọn AspectJ, Spring AOP, hoặc cả hai. Bạn cũng có thể chọn cách tiếp cận kiểu annotation @AspectJ hoặc cách tiếp cận kiểu cấu hình XML của Spring. Việc chương này giới thiệu cách tiếp cận kiểu @AspectJ trước không nên được hiểu là đội ngũ Spring ưu tiên kiểu annotation @AspectJ hơn kiểu cấu hình XML của Spring.
>
> Xem [Chọn kiểu khai báo AOP nào](6%20-%20Choosing%20which%20AOP%20Declaration%20Style%20to%20Use.md) để thảo luận đầy đủ hơn về ưu nhược điểm của mỗi kiểu.
