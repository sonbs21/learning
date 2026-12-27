# Chọn kiểu khai báo AOP nào (Choosing which AOP Declaration Style to Use)

> Nguồn: [Choosing which AOP Declaration Style to Use](https://docs.spring.io/spring-framework/reference/core/aop/choosing.html) (Spring Framework 7.1.0)

Khi đã quyết định rằng một aspect là cách tiếp cận tốt nhất để hiện thực một yêu cầu cho trước, bạn quyết định thế nào giữa việc dùng Spring AOP hay AspectJ, và giữa kiểu ngôn ngữ Aspect (code), kiểu annotation @AspectJ, hay kiểu XML của Spring? Các quyết định này bị ảnh hưởng bởi nhiều yếu tố, bao gồm yêu cầu của ứng dụng, công cụ phát triển, và mức độ quen thuộc của đội với AOP.

<a id="aop-spring-or-aspectj"></a>
## Spring AOP hay AspectJ đầy đủ? (Spring AOP or Full AspectJ?)

Hãy dùng thứ đơn giản nhất có thể hoạt động. Spring AOP đơn giản hơn việc dùng AspectJ đầy đủ, vì không cần đưa AspectJ compiler / weaver vào quy trình phát triển và build. Nếu bạn chỉ cần advise việc thực thi các thao tác trên Spring bean, Spring AOP là lựa chọn đúng. Nếu bạn cần advise các object không được Spring container quản lý (thường là domain object), bạn cần dùng AspectJ. Bạn cũng cần dùng AspectJ nếu muốn advise các join point khác ngoài việc thực thi method đơn giản (ví dụ, join point đọc hoặc ghi field, v.v.).

Khi dùng AspectJ, bạn có thể chọn cú pháp ngôn ngữ AspectJ (còn gọi là "code style") hoặc kiểu annotation @AspectJ. Nếu aspect đóng vai trò lớn trong thiết kế của bạn, và bạn có thể dùng plugin [AspectJ Development Tools (AJDT)](https://www.eclipse.org/ajdt/) cho Eclipse, cú pháp ngôn ngữ AspectJ là lựa chọn được ưu tiên. Nó gọn gàng và đơn giản hơn vì ngôn ngữ này được thiết kế có chủ đích để viết aspect. Nếu bạn không dùng Eclipse hoặc chỉ có vài aspect không đóng vai trò lớn trong ứng dụng, bạn có thể cân nhắc dùng kiểu @AspectJ, giữ nguyên việc biên dịch Java thông thường trong IDE, và thêm một giai đoạn weaving aspect vào build script.

<a id="aop-ataspectj-or-xml"></a>
## @AspectJ hay XML cho Spring AOP? (@AspectJ or XML for Spring AOP?)

Nếu đã chọn dùng Spring AOP, bạn có thể chọn kiểu @AspectJ hoặc XML. Có nhiều sự đánh đổi cần cân nhắc.

Kiểu XML có thể quen thuộc nhất với người dùng Spring hiện tại, và nó được hậu thuẫn bởi các POJO thực thụ. Khi dùng AOP như một công cụ để cấu hình các dịch vụ doanh nghiệp, XML có thể là lựa chọn tốt (một phép thử tốt là liệu bạn có coi biểu thức pointcut là một phần cấu hình mà bạn có thể muốn thay đổi độc lập hay không). Với kiểu XML, có thể nói rằng nhìn vào cấu hình sẽ rõ hơn những aspect nào đang có trong hệ thống.

Kiểu XML có hai nhược điểm. Thứ nhất, nó không đóng gói trọn vẹn phần hiện thực của yêu cầu mà nó giải quyết vào một chỗ duy nhất. Nguyên tắc DRY nói rằng mỗi mẩu kiến thức trong một hệ thống nên có một biểu diễn duy nhất, rõ ràng, có thẩm quyền. Khi dùng kiểu XML, kiến thức về cách một yêu cầu được hiện thực bị chia ra giữa khai báo bean class hậu thuẫn và XML trong file cấu hình. Khi dùng kiểu @AspectJ, thông tin này được đóng gói trong một module duy nhất: aspect. Thứ hai, kiểu XML hơi hạn chế hơn kiểu @AspectJ về những gì nó có thể diễn đạt: Chỉ mô hình khởi tạo aspect "singleton" được hỗ trợ, và không thể kết hợp các named pointcut khai báo trong XML. Ví dụ, với kiểu @AspectJ bạn có thể viết như sau:

**Java**

```java
@Pointcut("execution(* get*())")
public void propertyAccess() {}

@Pointcut("execution(com.xyz.Account+ *(..))")
public void operationReturningAnAccount() {}

@Pointcut("propertyAccess() && operationReturningAnAccount()")
public void accountPropertyAccess() {}
```

**Kotlin**

```kotlin
@Pointcut("execution(* get*())")
fun propertyAccess() {}

@Pointcut("execution(com.xyz.Account+ *(..))")
fun operationReturningAnAccount() {}

@Pointcut("propertyAccess() && operationReturningAnAccount()")
fun accountPropertyAccess() {}
```

Với kiểu XML, bạn có thể khai báo hai pointcut đầu:

```xml
<aop:pointcut id="propertyAccess"
		expression="execution(* get*())"/>

<aop:pointcut id="operationReturningAnAccount"
		expression="execution(com.xyz.Account+ *(..))"/>
```

Nhược điểm của cách tiếp cận XML là bạn không thể định nghĩa pointcut `accountPropertyAccess` bằng cách kết hợp các định nghĩa này.

Kiểu @AspectJ hỗ trợ thêm các mô hình khởi tạo và khả năng kết hợp pointcut phong phú hơn. Nó có ưu điểm giữ aspect như một đơn vị mô-đun. Nó cũng có ưu điểm là các aspect @AspectJ có thể được hiểu (và do đó sử dụng) bởi cả Spring AOP lẫn AspectJ. Vì vậy, nếu sau này bạn quyết định cần các khả năng của AspectJ để hiện thực thêm yêu cầu, bạn có thể dễ dàng chuyển sang một thiết lập AspectJ cổ điển. Nhìn chung, đội ngũ Spring ưu tiên kiểu @AspectJ cho các aspect tùy chỉnh vượt ra ngoài việc cấu hình đơn giản các dịch vụ doanh nghiệp.
