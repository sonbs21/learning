# Các khái niệm AOP (AOP Concepts)

> Nguồn: [AOP Concepts](https://docs.spring.io/spring-framework/reference/core/aop/introduction-defn.html) (Spring Framework 7.1.0)

Hãy bắt đầu bằng việc định nghĩa một số khái niệm và thuật ngữ AOP trung tâm. Các thuật ngữ này không riêng gì Spring. Đáng tiếc là thuật ngữ AOP không thật sự trực quan. Tuy nhiên, sẽ còn khó hiểu hơn nếu Spring dùng thuật ngữ riêng của mình.

* **Aspect** (khía cạnh): Sự mô-đun hóa của một mối quan tâm (concern) trải rộng qua nhiều class. Quản lý transaction là một ví dụ điển hình về mối quan tâm cắt ngang (crosscutting concern) trong các ứng dụng Java doanh nghiệp. Trong Spring AOP, aspect được hiện thực bằng các class thông thường ([cách tiếp cận dựa trên schema](5%20-%20Schema-based%20AOP%20Support.md)) hoặc các class thông thường được chú thích bằng annotation `@Aspect` ([kiểu @AspectJ](4%20-%20@AspectJ%20support/0%20-%20@AspectJ%20support.md)).
* **Join point** (điểm nối): Một điểm trong quá trình thực thi chương trình, như việc thực thi một method hoặc việc xử lý một exception. Trong Spring AOP, một join point luôn đại diện cho việc thực thi một method.
* **Advice** (lời khuyên/hành động): Hành động mà một aspect thực hiện tại một join point cụ thể. Các loại advice gồm advice "around", "before" và "after". (Các loại advice sẽ được thảo luận sau.) Nhiều AOP framework, kể cả Spring, mô hình hóa advice như một interceptor và duy trì một chuỗi interceptor bao quanh join point.
* **Pointcut** (điểm cắt): Một vị từ (predicate) khớp với các join point. Advice được gắn với một biểu thức pointcut và chạy tại bất kỳ join point nào khớp với pointcut (ví dụ, việc thực thi một method có tên nhất định). Khái niệm join point được khớp bởi biểu thức pointcut là trung tâm của AOP, và Spring mặc định dùng ngôn ngữ biểu thức pointcut của AspectJ.
* **Introduction** (giới thiệu): Khai báo thêm method hoặc field thay mặt cho một kiểu. Spring AOP cho phép bạn giới thiệu interface mới (cùng một implementation tương ứng) cho bất kỳ object nào được advise. Ví dụ, bạn có thể dùng introduction để làm cho một bean implement interface `IsModified`, nhằm đơn giản hóa việc caching. (Introduction được gọi là inter-type declaration trong cộng đồng AspectJ.)
* **Target object** (object đích): Object đang được advise bởi một hoặc nhiều aspect. Còn được gọi là "advised object". Vì Spring AOP được hiện thực bằng proxy lúc runtime, object này luôn là một object được proxy.
* **AOP proxy**: Object được AOP framework tạo ra để hiện thực các hợp đồng của aspect (thực thi method advice, v.v.). Trong Spring Framework, một AOP proxy là một JDK dynamic proxy hoặc một CGLIB proxy.
* **Weaving** (đan xen): Liên kết aspect với các kiểu hoặc object khác của ứng dụng để tạo ra một advised object. Việc này có thể thực hiện lúc biên dịch (ví dụ dùng AspectJ compiler), lúc nạp class (load time), hoặc lúc runtime. Spring AOP, giống các AOP framework thuần Java khác, thực hiện weaving lúc runtime.

Spring AOP bao gồm các loại advice sau:

* **Before advice**: Advice chạy trước một join point nhưng không có khả năng ngăn luồng thực thi tiến tới join point (trừ khi nó ném exception).
* **After returning advice**: Advice chạy sau khi một join point hoàn tất bình thường (ví dụ, nếu method trả về mà không ném exception).
* **After throwing advice**: Advice chạy nếu method kết thúc bằng việc ném exception.
* **After (finally) advice**: Advice chạy bất kể join point kết thúc theo cách nào (trả về bình thường hay do exception).
* **Around advice**: Advice bao quanh một join point như một lời gọi method. Đây là loại advice mạnh nhất. Around advice có thể thực hiện hành vi tùy chỉnh trước và sau lời gọi method. Nó cũng chịu trách nhiệm chọn có tiến tới join point hay không, hoặc "đi tắt" việc thực thi method được advise bằng cách trả về giá trị riêng của nó hoặc ném exception.

Around advice là loại advice tổng quát nhất. Vì Spring AOP, giống AspectJ, cung cấp đầy đủ các loại advice, chúng tôi khuyến nghị bạn dùng loại advice ít mạnh nhất mà vẫn hiện thực được hành vi cần thiết. Ví dụ, nếu bạn chỉ cần cập nhật cache bằng giá trị trả về của một method, tốt hơn nên hiện thực một after returning advice thay vì around advice, dù around advice cũng làm được điều đó. Dùng loại advice cụ thể nhất mang lại mô hình lập trình đơn giản hơn, ít khả năng lỗi hơn. Ví dụ, bạn không cần gọi method `proceed()` trên `JoinPoint` dùng cho around advice, và do đó bạn không thể quên gọi nó.

Mọi tham số của advice đều có kiểu tĩnh, nên bạn làm việc với tham số advice có kiểu phù hợp (ví dụ, kiểu của giá trị trả về từ việc thực thi method) thay vì mảng `Object`.

Khái niệm join point được khớp bởi pointcut là chìa khóa của AOP, phân biệt nó với các công nghệ cũ hơn chỉ cung cấp khả năng chặn (interception). Pointcut cho phép advice được nhắm tới một cách độc lập với cây phân cấp hướng đối tượng. Ví dụ, bạn có thể áp dụng một around advice cung cấp quản lý transaction dạng khai báo cho một tập method trải rộng qua nhiều object (chẳng hạn như mọi thao tác nghiệp vụ trong tầng service).
