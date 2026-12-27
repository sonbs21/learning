# Spring AOP – Cấu hình AspectJ bằng XML

> Nguồn: https://www.geeksforgeeks.org/java/spring-aop-aspectj-xml-configuration/

Spring AOP với cấu hình AspectJ bằng XML cho phép lập trình viên định nghĩa aspect, pointcut và advice bằng XML thay vì annotation. Nó mang lại một cách khai báo để tách các mối quan tâm cắt ngang như ghi log và quản lý transaction khỏi logic nghiệp vụ. Cách tiếp cận này hữu ích trong các ứng dụng cũ (legacy) hoặc khi muốn tránh cấu hình dựa trên annotation.

- Dùng cấu hình XML (`<aop:config>`) để định nghĩa aspect, pointcut và advice.
- Không cần các annotation như `@Aspect`, phù hợp với các project cấu hình bằng XML.
- Hỗ trợ các loại advice khác nhau như before, after, around, after-returning và after-throwing.

#### Tại sao dùng AOP dựa trên XML?

- Giữ cấu hình tách biệt khỏi logic nghiệp vụ
- Không cần sửa mã nguồn
- Hữu ích cho các hệ thống lớn và hệ thống cũ

*Ghi chú của người dịch (áp dụng cho cả bài):*

- *Mọi file `applicationContext.xml` trong bài đều có namespace sai (dấu `/` thừa ở cuối `http://www.springframework.org/schema/beans/` và `http://www.springframework.org/schema/aop/`, `https` cho `xsi`, `beans//spring-beans-3.0.xsd`); Spring sẽ không đọc được. Phần đầu đúng là:*

```xml
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:aop="http://www.springframework.org/schema/aop"
       xsi:schemaLocation="http://www.springframework.org/schema/beans
       https://www.springframework.org/schema/beans/spring-beans.xsd
       http://www.springframework.org/schema/aop
       https://www.springframework.org/schema/aop/spring-aop.xsd">
```

- *`<aop:aspectj-autoproxy />` chỉ cần cho các aspect khai báo bằng annotation `@Aspect`; với `<aop:config>` thì không cần dòng này.*
- *Cấu trúc bài gốc khá lộn xộn (Bước 2 chứa luôn ví dụ A, B, C; Bước 3–8 lặp lại ở dạng tóm tắt); bản dịch giữ nguyên thứ tự đó.*

### Cài đặt từng bước cho mọi loại advice AOP

Phần này minh họa cách cấu hình và áp dụng các loại advice AOP khác nhau – before, after, after-returning, around và after-throwing – bằng cấu hình AspectJ XML trong một ứng dụng Spring.

#### Bước 1: Tạo project Java

- Tạo một project Spring (không phải Spring Boot) trong IDE.
- Thêm các dependency Spring Core + AOP cần thiết (`spring-context`, `spring-aop`, `aspectjweaver`).

![](https://media.geeksforgeeks.org/wp-content/uploads/20220322195956/21.png)

#### Bước 2: Tạo lớp nghiệp vụ

- Tạo một lớp chứa các phương thức logic nghiệp vụ.
- Các phương thức này sẽ đóng vai trò phương thức đích cho AOP.

`Operation.java`:

```java
public class Operation {
    public void msg() { System.out.println("msg() method invoked"); }
    public int m() { System.out.println("m() method invoked"); return 2; }
    public int k() { System.out.println("k() method invoked"); return 3; }
}
```

*Ghi chú của người dịch: lớp này thiếu `package com.Geeksforgeeks;` trong khi XML tham chiếu `com.Geeksforgeeks.Operation`.*

File `TrackOperation.java`:

```java
package com.Geeksforgeeks;

import org.aspectj.lang.JoinPoint;

public class TrackOperation{
    
    public void myadvice(JoinPoint jp)//it is advice
    {
        System.out.println("additional concern");
        //System.out.println("Method Signature: "  + jp.getSignature());
    }
}
```

File `applicationContext.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
    xmlns:aop="http://www.springframework.org/schema/aop/"
    xsi:schemaLocation="http://www.springframework.org/schema/beans/
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd 
    http://www.springframework.org/schema/aop/ 
    http://www.springframework.org/schema/aop//spring-aop-3.0.xsd ">

<aop:aspectj-autoproxy />

<bean id="opBean" class="com.Geeksforgeeks.Operation">    </bean>
    
<bean id="trackAspect" class="com.Geeksforgeeks.TrackOperation"></bean>
        
<aop:config>
  <aop:aspect id="myaspect" ref="trackAspect" >
     <!-- @Before -->
     <aop:pointcut id="pointCutBefore"    expression="execution(* com.Geeksforgeeks.Operation.*(..))" />
     <aop:before method="myadvice" pointcut-ref="pointCutBefore" />
  </aop:aspect>
</aop:config>
    
</beans>
```

File `Test.java`:

```java
// Java Program to Illustrate Application Class

package com.Geeksforgeeks;

// Importing required classes
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

// Class
public class Test {

    // Main driver method
    public static void main(String[] args)
    {

        // Creating object of ApplicationContext
        // and Operation Class
        ApplicationContext context
            = new ClassPathXmlApplicationContext(
                "applicationContext.xml");
        Operation e = (Operation)context.getBean("opBean");

        // Print statements and calling methods
        / as defined in other class above System.out.println
        ("calling msg...");
        e.msg();
        System.out.println("calling m...");
        e.m();
        System.out.println("calling k...");
        e.k();
    }
}
```

*Ghi chú của người dịch: dòng `/ as defined in other class above System.out.println` chỉ có **một** dấu `/`, nên nó không phải chú thích và code không biên dịch được. Cần sửa thành:*

```java
// as defined in other class above
System.out.println("calling msg...");
```

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20220322200537/211.jpg)

#### B. Ví dụ `aop:after`

AspectJ after advice được thực thi sau khi gọi các phương thức logic nghiệp vụ thật. Nó có thể được dùng để ghi log, bảo mật, gửi thông báo, … Ta giả định các file `Operation.java`, `TrackOperation.java` và `Test.java` giống hệt ví dụ `aop:before`.

Tạo file `applicationContext.xml` chứa các định nghĩa bean.

File `applicationContext.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>  
<beans xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"   
    xmlns:aop="http://www.springframework.org/schema/aop/"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/  
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd   
    http://www.springframework.org/schema/aop/   
    http://www.springframework.org/schema/aop//spring-aop-3.0.xsd ">  
  
<aop:aspectj-autoproxy />  
  
<bean id="opBean" class="com.Geeksforgeeks.Operation">   </bean>  
<bean id="trackAspect" class="com.Geeksforgeeks.TrackOperation"></bean>  
          
<aop:config>  
  <aop:aspect id="myaspect" ref="trackAspect" >  
     <!-- @After -->  
     <aop:pointcut id="pointCutAfter"    expression="execution(* com.Geeksforgeeks.Operation.*(..))" />  
     <aop:after method="myadvice" pointcut-ref="pointCutAfter" />  
  </aop:aspect>  
</aop:config>  
      
</beans>
```

**Kết quả:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20220322201126/212.jpg)

Ta thấy "additional concern" được in ra sau khi gọi các phương thức `msg()`, `m()` và `k()`.

#### C. Ví dụ `aop:after-returning`

![](https://media.geeksforgeeks.org/wp-content/uploads/20220322201421/22.png)

Bằng after returning advice, ta có thể nhận được kết quả trả về trong advice. Tạo một lớp chứa logic nghiệp vụ.

File `Operation.java`:

```java
package com.Geeksforgeeks;
public  class Operation{
    public int m(){System.out.println("m() method invoked");return 2;}
    public int k(){System.out.println("k() method invoked");return 3;}
}
```

*Ghi chú của người dịch: phiên bản `Operation` này không có phương thức `msg()`, nhưng lớp `Test` (cả ở Bước 2 lẫn Bước 7) vẫn gọi `e.msg()` / `op.msg()`; nếu dùng phiên bản này thì phải bỏ lời gọi đó.*

#### Bước 3: Tạo lớp aspect

- Tạo một lớp chứa các phương thức advice.
- Các phương thức sẽ được gọi dựa trên cấu hình AOP.

Cho Before / After – `TrackOperation.java`:

```java
public void myadvice(JoinPoint jp) {
    System.out.println("additional concern");
}
```

Cho AfterReturning:

```java
public void myadvice(JoinPoint jp, Object result) {
    System.out.println("Result: " + result);
}
```

Cho Around:

```java
public Object myadvice(ProceedingJoinPoint pjp) throws Throwable {
    System.out.println("Before method");
    Object obj = pjp.proceed();
    System.out.println("After method");
    return obj;
}
```

Cho AfterThrowing:

```java
public void myadvice(JoinPoint jp, Throwable error) {
    System.out.println("Exception: " + error);
}
```

*Ghi chú của người dịch: đây là bốn phiên bản khác nhau của cùng phương thức `myadvice`; mỗi lần chỉ đặt một phiên bản vào `TrackOperation` tùy loại advice đang thử (hoặc đặt tên khác nhau như `beforeAdvice`, `aroundAdvice`… rồi trỏ `method="..."` cho đúng). Tên tham số `result`/`error` phải trùng giá trị thuộc tính `returning`/`throwing` trong XML.*

#### Bước 4: Cấu hình `applicationContext.xml`

- Định nghĩa bean cho lớp đích và lớp aspect
- Bật AOP bằng `<aop:aspectj-autoproxy/>`
- Cấu hình pointcut và advice

File `applicationContext.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans/"
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
    xmlns:aop="http://www.springframework.org/schema/aop/"
    xsi:schemaLocation="http://www.springframework.org/schema/beans/
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd 
    http://www.springframework.org/schema/aop/ 
    http://www.springframework.org/schema/aop//spring-aop-3.0.xsd ">

<aop:aspectj-autoproxy />

<bean id="opBean" class="com.Geeksforgeeks.Operation">    </bean>
    
<bean id="trackAspect" class="com.Geeksforgeeks.TrackOperation"></bean>
        
<aop:config>
  <aop:aspect id="myaspect" ref="trackAspect" >
     <!-- @AfterReturning -->
     <aop:pointcut id="pointCutAfterReturning"    expression="execution(* com.Geeksforgeeks.Operation.*(..))" />
     <aop:after-returning method="myadvice" returning="result" pointcut-ref="pointCutAfterReturning" />
  </aop:aspect>
</aop:config>
    
</beans>
```

#### Bước 5: Cấu hình từng loại advice

**A. `aop:before`**

- Chạy trước khi phương thức thực thi

```xml
<aop:before method="myadvice" pointcut-ref="pointCutBefore"/>
```

**B. `aop:after`**

- Chạy sau khi phương thức thực thi (luôn luôn)

```xml
<aop:after method="myadvice" pointcut-ref="pointCutAfter"/>
```

**C. `aop:after-returning`**

- Chỉ chạy sau khi thực thi thành công

```xml
<aop:after-returning method="myadvice" returning="result"
    pointcut-ref="pointCutAfterReturning"/>
```

**D. `aop:around`**

- Chạy trước và sau khi phương thức thực thi

```xml
<aop:around method="myadvice" pointcut-ref="pointCutAround"/>
```

**E. `aop:after-throwing`**

- Chạy khi có exception xảy ra

```xml
<aop:after-throwing method="myadvice" throwing="error"
    pointcut-ref="pointCutAfterThrowing"/>
```

#### Bước 6: Định nghĩa biểu thức pointcut

- Pointcut dùng chung (XML):

```xml
<aop:pointcut id="pointCut"
    expression="execution(* com.geeksforgeeks.Operation.*(..))"/>
```

*Ghi chú của người dịch: ở đây package viết `com.geeksforgeeks` (chữ thường) trong khi các ví dụ trên dùng `com.Geeksforgeeks`. Tên package phân biệt hoa thường, nên pointcut này sẽ không khớp phương thức nào và advice không chạy. Hãy dùng thống nhất một cách viết (khuyến nghị toàn chữ thường theo quy ước Java).*

#### Bước 7: Tạo lớp main (`Test.java`)

- Nạp Spring container
- Lấy bean và gọi các phương thức

```java
ApplicationContext context =
    new ClassPathXmlApplicationContext("applicationContext.xml");

Operation op = (Operation) context.getBean("opBean");

op.msg();
op.m();
op.k();
```

#### Bước 8: Chạy ứng dụng

Chạy lớp main. Quan sát:

- Before advice -> chạy đầu tiên
- After advice -> chạy sau phương thức
- Around -> chạy trước và sau
- AfterReturning -> chạy khi thành công
- AfterThrowing -> chạy khi có exception

#### Kết quả:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220322204403/237-660x252.jpg)

*Ghi chú của người dịch: các phương thức của `Operation` không ném exception nào, nên trong ví dụ này after-throwing advice sẽ không bao giờ chạy.*
