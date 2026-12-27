# Khai báo một Pointcut (Declaring a Pointcut)

> Nguồn: [Declaring a Pointcut](https://docs.spring.io/spring-framework/reference/core/aop/ataspectj/pointcuts.html) (Spring Framework 7.1.0)

Pointcut xác định các join point quan tâm và nhờ đó cho phép ta kiểm soát khi nào advice chạy. Spring AOP chỉ hỗ trợ join point là việc thực thi method của Spring bean, vì vậy bạn có thể coi pointcut là thứ khớp với việc thực thi method trên Spring bean. Một khai báo pointcut có hai phần: một chữ ký (signature) gồm tên và các tham số, và một biểu thức pointcut xác định chính xác những lần thực thi method nào ta quan tâm. Trong kiểu annotation @AspectJ của AOP, chữ ký pointcut được cung cấp bởi một định nghĩa method thông thường, và biểu thức pointcut được chỉ định bằng annotation `@Pointcut` (method đóng vai trò chữ ký pointcut phải có kiểu trả về `void`).

Một ví dụ có thể giúp làm rõ sự phân biệt giữa chữ ký pointcut và biểu thức pointcut. Ví dụ sau định nghĩa một pointcut tên `anyOldTransfer` khớp với việc thực thi bất kỳ method nào tên `transfer`:

**Java**

```java
@Pointcut("execution(* transfer(..))") // the pointcut expression
private void anyOldTransfer() {} // the pointcut signature
```

**Kotlin**

```kotlin
@Pointcut("execution(* transfer(..))") // the pointcut expression
private fun anyOldTransfer() {} // the pointcut signature
```

Biểu thức pointcut tạo nên giá trị của annotation `@Pointcut` là một biểu thức pointcut AspectJ thông thường. Để thảo luận đầy đủ về ngôn ngữ pointcut của AspectJ, xem [AspectJ Programming Guide](https://www.eclipse.org/aspectj/doc/released/progguide/index.html) (và, cho các phần mở rộng, [AspectJ 5 Developer's Notebook](https://www.eclipse.org/aspectj/doc/released/adk15notebook/index.html)) hoặc một trong các cuốn sách về AspectJ (như *Eclipse AspectJ* của Colyer và cộng sự, hoặc *AspectJ in Action* của Ramnivas Laddad).

<a id="aop-pointcuts-designators"></a>
## Các Pointcut Designator được hỗ trợ (Supported Pointcut Designators)

Spring AOP hỗ trợ các pointcut designator (PCD – bộ chỉ định pointcut) của AspectJ sau để dùng trong biểu thức pointcut:

* `execution`: Để khớp các join point thực thi method. Đây là pointcut designator chính khi làm việc với Spring AOP.
* `within`: Giới hạn việc khớp vào các join point bên trong một số kiểu nhất định (việc thực thi một method được khai báo trong một kiểu khớp khi dùng Spring AOP).
* `this`: Giới hạn việc khớp vào các join point (việc thực thi method khi dùng Spring AOP) mà tham chiếu bean (Spring AOP proxy) là instance của kiểu cho trước.
* `target`: Giới hạn việc khớp vào các join point (việc thực thi method khi dùng Spring AOP) mà object đích (object ứng dụng đang được proxy) là instance của kiểu cho trước.
* `args`: Giới hạn việc khớp vào các join point (việc thực thi method khi dùng Spring AOP) mà các đối số là instance của các kiểu cho trước.
* `@target`: Giới hạn việc khớp vào các join point (việc thực thi method khi dùng Spring AOP) mà class của object đang thực thi có annotation thuộc kiểu cho trước.
* `@args`: Giới hạn việc khớp vào các join point (việc thực thi method khi dùng Spring AOP) mà kiểu runtime của các đối số thực tế được truyền vào có annotation thuộc các kiểu cho trước.
* `@within`: Giới hạn việc khớp vào các join point bên trong các kiểu có annotation cho trước (việc thực thi các method được khai báo trong kiểu có annotation cho trước khi dùng Spring AOP).
* `@annotation`: Giới hạn việc khớp vào các join point mà chủ thể của join point (method đang chạy trong Spring AOP) có annotation cho trước.

> **Các loại pointcut khác (Other pointcut types)**
>
> Ngôn ngữ pointcut AspectJ đầy đủ hỗ trợ thêm các pointcut designator không được hỗ trợ trong Spring: `call`, `get`, `set`, `preinitialization`, `staticinitialization`, `initialization`, `handler`, `adviceexecution`, `withincode`, `cflow`, `cflowbelow`, `if`, `@this` và `@withincode`. Việc dùng các pointcut designator này trong biểu thức pointcut được Spring AOP diễn giải sẽ dẫn tới một `IllegalArgumentException` bị ném ra.
>
> Tập pointcut designator được Spring AOP hỗ trợ có thể được mở rộng trong các bản phát hành sau để hỗ trợ thêm các pointcut designator của AspectJ.

Vì Spring AOP giới hạn việc khớp chỉ vào các join point thực thi method, phần thảo luận về pointcut designator ở trên đưa ra định nghĩa hẹp hơn so với những gì bạn có thể thấy trong AspectJ programming guide. Ngoài ra, bản thân AspectJ có ngữ nghĩa dựa trên kiểu, và tại một join point thực thi, cả `this` và `target` đều tham chiếu tới cùng một object: object đang thực thi method. Spring AOP là một hệ thống dựa trên proxy và phân biệt giữa chính proxy object (được gắn với `this`) và object đích đằng sau proxy (được gắn với `target`).

> **Ghi chú (Note)**
>
> Do bản chất dựa trên proxy của AOP framework trong Spring, các lời gọi bên trong object đích, theo định nghĩa, không bị chặn. Với JDK proxy, chỉ các lời gọi method public của interface trên proxy mới có thể bị chặn. Với CGLIB, các lời gọi method public và protected trên proxy bị chặn (và thậm chí cả method có phạm vi package, nếu cần). Tuy nhiên, các tương tác thông thường qua proxy luôn nên được thiết kế qua các chữ ký public.
>
> Lưu ý rằng định nghĩa pointcut thường được khớp với mọi method bị chặn. Nếu một pointcut chỉ dành riêng cho method public, ngay cả trong kịch bản CGLIB proxy với các tương tác không public tiềm năng qua proxy, nó cần được định nghĩa tương ứng.
>
> Nếu việc chặn của bạn cần bao gồm các lời gọi method hoặc thậm chí constructor bên trong class đích, hãy cân nhắc dùng [native AspectJ weaving](../10%20-%20Using%20AspectJ%20with%20Spring%20Applications.md#aop-aj-ltw) do Spring điều khiển thay vì AOP framework dựa trên proxy của Spring. Đây là một chế độ sử dụng AOP khác với các đặc điểm khác, vì vậy hãy chắc chắn bạn đã làm quen với weaving trước khi đưa ra quyết định.

Spring AOP cũng hỗ trợ thêm một PCD tên `bean`. PCD này cho phép bạn giới hạn việc khớp join point vào một Spring bean có tên cụ thể hoặc một tập Spring bean có tên (khi dùng ký tự đại diện). PCD `bean` có dạng sau:

```text
bean(idOrNameOfBean)
```

Token `idOrNameOfBean` có thể là tên của bất kỳ Spring bean nào. Hỗ trợ ký tự đại diện giới hạn dùng ký tự `*` được cung cấp, vì vậy nếu bạn thiết lập một số quy ước đặt tên cho Spring bean, bạn có thể viết một biểu thức PCD `bean` để chọn chúng. Giống như các pointcut designator khác, PCD `bean` cũng có thể dùng với các toán tử `&&` (và), `||` (hoặc) và `!` (phủ định).

> **Ghi chú (Note)**
>
> PCD `bean` chỉ được hỗ trợ trong Spring AOP chứ không có trong native AspectJ weaving. Nó là một phần mở rộng đặc thù của Spring cho các PCD chuẩn mà AspectJ định nghĩa, và do đó không khả dụng cho các aspect khai báo trong mô hình `@Aspect`.
>
> PCD `bean` hoạt động ở mức instance (dựa trên khái niệm tên Spring bean) thay vì chỉ ở mức kiểu (mức mà AOP dựa trên weaving bị giới hạn). Các pointcut designator dựa trên instance là một khả năng đặc biệt của AOP framework dựa trên proxy của Spring và sự tích hợp chặt chẽ của nó với Spring bean factory, nơi việc xác định các bean cụ thể theo tên là tự nhiên và đơn giản.

<a id="aop-pointcuts-combining"></a>
## Kết hợp các biểu thức Pointcut (Combining Pointcut Expressions)

Bạn có thể kết hợp các biểu thức pointcut bằng `&&`, `||` và `!`. Bạn cũng có thể tham chiếu tới biểu thức pointcut theo tên. Ví dụ sau cho thấy ba biểu thức pointcut:

**Java**

```java
package com.xyz;

public class Pointcuts {

	@Pointcut("execution(public * *(..))")
	public void publicMethod() {} (1)

	@Pointcut("within(com.xyz.trading..*)")
	public void inTrading() {} (2)

	@Pointcut("publicMethod() && inTrading()")
	public void tradingOperation() {} (3)
}
```

1. `publicMethod` khớp nếu một join point thực thi method đại diện cho việc thực thi bất kỳ method public nào.
2. `inTrading` khớp nếu việc thực thi method nằm trong module trading.
3. `tradingOperation` khớp nếu việc thực thi method đại diện cho bất kỳ method public nào trong module trading.

**Kotlin**

```kotlin
package com.xyz

class Pointcuts {

	@Pointcut("execution(public * *(..))")
	fun publicMethod() {} (1)

	@Pointcut("within(com.xyz.trading..*)")
	fun inTrading() {} (2)

	@Pointcut("publicMethod() && inTrading()")
	fun tradingOperation() {} (3)
}
```

1. `publicMethod` khớp nếu một join point thực thi method đại diện cho việc thực thi bất kỳ method public nào.
2. `inTrading` khớp nếu việc thực thi method nằm trong module trading.
3. `tradingOperation` khớp nếu việc thực thi method đại diện cho bất kỳ method public nào trong module trading.

Thực hành tốt nhất là xây dựng các biểu thức pointcut phức tạp hơn từ các named pointcut nhỏ hơn, như ở trên. Khi tham chiếu pointcut theo tên, các quy tắc phạm vi truy cập (visibility) thông thường của Java được áp dụng (bạn có thể thấy pointcut `private` trong cùng kiểu, pointcut `protected` trong cây phân cấp, pointcut `public` ở bất kỳ đâu, v.v.). Phạm vi truy cập không ảnh hưởng tới việc khớp pointcut.

<a id="aop-common-pointcuts"></a>
## Chia sẻ định nghĩa Named Pointcut (Sharing Named Pointcut Definitions)

Khi làm việc với ứng dụng doanh nghiệp, lập trình viên thường cần tham chiếu tới các module của ứng dụng và các tập thao tác cụ thể từ nhiều aspect. Chúng tôi khuyến nghị định nghĩa một class chuyên dụng chứa các biểu thức named pointcut thường dùng cho mục đích này. Một class như vậy thường giống ví dụ `CommonPointcuts` sau (dù đặt tên class thế nào là tùy bạn):

**Java**

```java
package com.xyz;

import org.aspectj.lang.annotation.Pointcut;

public class CommonPointcuts {

	/**
	 * A join point is in the web layer if the method is defined
	 * in a type in the com.xyz.web package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.web..*)")
	public void inWebLayer() {}

	/**
	 * A join point is in the service layer if the method is defined
	 * in a type in the com.xyz.service package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.service..*)")
	public void inServiceLayer() {}

	/**
	 * A join point is in the data access layer if the method is defined
	 * in a type in the com.xyz.dao package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.dao..*)")
	public void inDataAccessLayer() {}

	/**
	 * A business service is the execution of any method defined on a service
	 * interface. This definition assumes that interfaces are placed in the
	 * "service" package, and that implementation types are in sub-packages.
	 *
	 * If you group service interfaces by functional area (for example,
	 * in packages com.xyz.abc.service and com.xyz.def.service) then
	 * the pointcut expression "execution(* com.xyz..service.*.*(..))"
	 * could be used instead.
	 *
	 * Alternatively, you can write the expression using the 'bean'
	 * PCD, like so "bean(*Service)". (This assumes that you have
	 * named your Spring service beans in a consistent fashion.)
	 */
	@Pointcut("execution(* com.xyz..service.*.*(..))")
	public void businessService() {}

	/**
	 * A data access operation is the execution of any method defined on a
	 * DAO interface. This definition assumes that interfaces are placed in the
	 * "dao" package, and that implementation types are in sub-packages.
	 */
	@Pointcut("execution(* com.xyz.dao.*.*(..))")
	public void dataAccessOperation() {}

}
```

**Kotlin**

```kotlin
package com.xyz

import org.aspectj.lang.annotation.Pointcut

class CommonPointcuts {

	/**
	 * A join point is in the web layer if the method is defined
	 * in a type in the com.xyz.web package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.web..*)")
	fun inWebLayer() {}

	/**
	 * A join point is in the service layer if the method is defined
	 * in a type in the com.xyz.service package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.service..*)")
	fun inServiceLayer() {}

	/**
	 * A join point is in the data access layer if the method is defined
	 * in a type in the com.xyz.dao package or any sub-package
	 * under that.
	 */
	@Pointcut("within(com.xyz.dao..*)")
	fun inDataAccessLayer() {}

	/**
	 * A business service is the execution of any method defined on a service
	 * interface. This definition assumes that interfaces are placed in the
	 * "service" package, and that implementation types are in sub-packages.
	 *
	 * If you group service interfaces by functional area (for example,
	 * in packages com.xyz.abc.service and com.xyz.def.service) then
	 * the pointcut expression "execution(* com.xyz..service.*.*(..))"
	 * could be used instead.
	 *
	 * Alternatively, you can write the expression using the 'bean'
	 * PCD, like so "bean(*Service)". (This assumes that you have
	 * named your Spring service beans in a consistent fashion.)
	 */
	@Pointcut("execution(* com.xyz..service.*.*(..))")
	fun businessService() {}

	/**
	 * A data access operation is the execution of any method defined on a
	 * DAO interface. This definition assumes that interfaces are placed in the
	 * "dao" package, and that implementation types are in sub-packages.
	 */
	@Pointcut("execution(* com.xyz.dao.*.*(..))")
	fun dataAccessOperation() {}

}
```

Bạn có thể tham chiếu tới các pointcut định nghĩa trong class như vậy ở bất kỳ đâu cần biểu thức pointcut, bằng cách tham chiếu tên đầy đủ của class kết hợp với tên của method `@Pointcut`. Ví dụ, để làm cho tầng service có transaction, bạn có thể viết như sau, tham chiếu tới named pointcut `com.xyz.CommonPointcuts.businessService()`:

```xml
<aop:config>
	<aop:advisor
		pointcut="com.xyz.CommonPointcuts.businessService()"
		advice-ref="tx-advice"/>
</aop:config>

<tx:advice id="tx-advice">
	<tx:attributes>
		<tx:method name="*" propagation="REQUIRED"/>
	</tx:attributes>
</tx:advice>
```

Các phần tử `<aop:config>` và `<aop:advisor>` được thảo luận trong [Hỗ trợ AOP dựa trên Schema](../5%20-%20Schema-based%20AOP%20Support.md). Các phần tử transaction được thảo luận trong [Quản lý Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction.html).

<a id="aop-pointcuts-examples"></a>
## Ví dụ (Examples)

Người dùng Spring AOP nhiều khả năng dùng pointcut designator `execution` thường xuyên nhất. Định dạng của một biểu thức execution như sau:

```text
execution(modifiers-pattern?
			ret-type-pattern
			declaring-type-pattern?name-pattern(param-pattern)
			throws-pattern?)
```

Mọi phần trừ mẫu kiểu trả về (`ret-type-pattern` trong đoạn trên), mẫu tên, và mẫu tham số đều là tùy chọn. Mẫu kiểu trả về xác định kiểu trả về của method phải là gì để join point được khớp. `*` thường được dùng nhất làm mẫu kiểu trả về. Nó khớp với mọi kiểu trả về. Một tên kiểu đầy đủ chỉ khớp khi method trả về kiểu đó. Mẫu tên khớp với tên method. Bạn có thể dùng ký tự đại diện `*` làm toàn bộ hoặc một phần của mẫu tên. Nếu bạn chỉ định mẫu kiểu khai báo (declaring type pattern), hãy thêm dấu `.` ở cuối để nối nó với thành phần mẫu tên. Mẫu tham số phức tạp hơn một chút: `()` khớp với method không nhận tham số, còn `(..)` khớp với số lượng tham số bất kỳ (không hoặc nhiều hơn). Mẫu `(*)` khớp với method nhận một tham số thuộc kiểu bất kỳ. `(*,String)` khớp với method nhận hai tham số. Tham số đầu có thể thuộc kiểu bất kỳ, còn tham số thứ hai phải là `String`. Tham khảo mục [Language Semantics](https://www.eclipse.org/aspectj/doc/released/progguide/semantics-pointcuts.html) của AspectJ Programming Guide để biết thêm.

Các ví dụ sau cho thấy một số biểu thức pointcut thường gặp:

* Việc thực thi bất kỳ method public nào:

  ```text
  execution(public * *(..))
  ```

* Việc thực thi bất kỳ method nào có tên bắt đầu bằng `set`:

  ```text
  execution(* set*(..))
  ```

* Việc thực thi bất kỳ method nào được định nghĩa bởi interface `AccountService`:

  ```text
  execution(* com.xyz.service.AccountService.*(..))
  ```

* Việc thực thi bất kỳ method nào được định nghĩa trong package `service`:

  ```text
  execution(* com.xyz.service.*.*(..))
  ```

* Việc thực thi bất kỳ method nào được định nghĩa trong package service hoặc một trong các package con của nó:

  ```text
  execution(* com.xyz.service..*.*(..))
  ```

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) bên trong package service:

  ```text
  within(com.xyz.service.*)
  ```

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) bên trong package service hoặc một trong các package con của nó:

  ```text
  within(com.xyz.service..*)
  ```

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) mà proxy implement interface `AccountService`:

  ```text
  this(com.xyz.service.AccountService)
  ```

  > **Ghi chú (Note)**
  >
  > `this` thường được dùng ở dạng binding hơn. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho proxy object khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) mà object đích implement interface `AccountService`:

  ```text
  target(com.xyz.service.AccountService)
  ```

  > **Ghi chú (Note)**
  >
  > `target` thường được dùng ở dạng binding hơn. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho object đích khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) nhận một tham số duy nhất và đối số được truyền vào lúc runtime là `Serializable`:

  ```text
  args(java.io.Serializable)
  ```

  > **Ghi chú (Note)**
  >
  > `args` thường được dùng ở dạng binding hơn. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho các đối số method khả dụng trong thân advice.

  Lưu ý rằng pointcut trong ví dụ này khác với `execution(* *(java.io.Serializable))`. Phiên bản args khớp nếu đối số được truyền lúc runtime là `Serializable`, còn phiên bản execution khớp nếu chữ ký method khai báo một tham số duy nhất kiểu `Serializable`.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) mà object đích có annotation `@Transactional`:

  ```text
  @target(org.springframework.transaction.annotation.Transactional)
  ```

  > **Ghi chú (Note)**
  >
  > Bạn cũng có thể dùng `@target` ở dạng binding. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho object annotation khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) mà kiểu khai báo của object đích có annotation `@Transactional`:

  ```text
  @within(org.springframework.transaction.annotation.Transactional)
  ```

  > **Ghi chú (Note)**
  >
  > Bạn cũng có thể dùng `@within` ở dạng binding. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho object annotation khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) mà method đang thực thi có annotation `@Transactional`:

  ```text
  @annotation(org.springframework.transaction.annotation.Transactional)
  ```

  > **Ghi chú (Note)**
  >
  > Bạn cũng có thể dùng `@annotation` ở dạng binding. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho object annotation khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) nhận một tham số duy nhất, và kiểu runtime của đối số được truyền vào có annotation `@Classified`:

  ```text
  @args(com.xyz.security.Classified)
  ```

  > **Ghi chú (Note)**
  >
  > Bạn cũng có thể dùng `@args` ở dạng binding. Xem mục [Khai báo Advice](4%20-%20Declaring%20Advice.md) để biết cách làm cho (các) object annotation khả dụng trong thân advice.

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) trên một Spring bean tên `tradeService`:

  ```text
  bean(tradeService)
  ```

* Bất kỳ join point nào (chỉ là thực thi method trong Spring AOP) trên các Spring bean có tên khớp với biểu thức đại diện `*Service`:

  ```text
  bean(*Service)
  ```

<a id="writing-good-pointcuts"></a>
## Viết Pointcut tốt (Writing Good Pointcuts)

Trong quá trình biên dịch, AspectJ xử lý pointcut để tối ưu hiệu năng khớp. Việc xem xét code và xác định mỗi join point có khớp (tĩnh hoặc động) với một pointcut cho trước hay không là một quá trình tốn kém. (Khớp động nghĩa là việc khớp không thể được xác định đầy đủ từ phân tích tĩnh, và một phép kiểm tra được đặt vào code để xác định có khớp thật hay không khi code đang chạy.) Khi gặp một khai báo pointcut lần đầu, AspectJ viết lại nó thành dạng tối ưu cho quá trình khớp. Điều này có nghĩa là gì? Về cơ bản, pointcut được viết lại ở dạng DNF (Disjunctive Normal Form – dạng chuẩn tắc tuyển) và các thành phần của pointcut được sắp xếp sao cho những thành phần rẻ hơn để đánh giá được kiểm tra trước. Điều này có nghĩa là bạn không phải lo lắng về việc hiểu hiệu năng của các pointcut designator khác nhau và có thể đưa chúng theo bất kỳ thứ tự nào trong khai báo pointcut.

Tuy nhiên, AspectJ chỉ có thể làm việc với những gì nó được cho biết. Để khớp đạt hiệu năng tối ưu, bạn nên nghĩ về điều mình muốn đạt được và thu hẹp không gian tìm kiếm khớp càng nhiều càng tốt trong định nghĩa. Các designator hiện có tự nhiên rơi vào một trong ba nhóm: kinded (theo loại), scoping (theo phạm vi), và contextual (theo ngữ cảnh):

* Kinded designator chọn một loại join point cụ thể: `execution`, `get`, `set`, `call` và `handler`.
* Scoping designator chọn một nhóm join point quan tâm (có thể thuộc nhiều loại): `within` và `withincode`
* Contextual designator khớp (và tùy chọn binding) dựa trên ngữ cảnh: `this`, `target` và `@annotation`

Một pointcut được viết tốt nên bao gồm ít nhất hai loại đầu (kinded và scoping). Bạn có thể thêm contextual designator để khớp dựa trên ngữ cảnh join point hoặc binding ngữ cảnh đó để dùng trong advice. Chỉ cung cấp kinded designator hoặc chỉ contextual designator vẫn hoạt động nhưng có thể ảnh hưởng tới hiệu năng weaving (thời gian và bộ nhớ sử dụng), do xử lý và phân tích thêm. Scoping designator khớp rất nhanh, và dùng chúng nghĩa là AspectJ có thể rất nhanh chóng loại bỏ các nhóm join point không cần xử lý thêm. Một pointcut tốt nên luôn bao gồm một scoping designator nếu có thể.
