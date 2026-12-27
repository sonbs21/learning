# Ví dụ Spring AOP (AOP kiểu cũ của Spring 1.2)

> Nguồn: https://www.geeksforgeeks.org/java/spring-aop-example-spring1-2-old-style-aop/

Spring AOP cho phép thêm chức năng phụ (như ghi log, bảo mật, …) vào code có sẵn mà không phải sửa code đó. AOP kiểu cũ của Spring 1.2 vẫn được hỗ trợ nhưng có nhiều hạn chế, nên khuyến nghị dùng AspectJ cùng Spring AOP để linh hoạt hơn.

- Thêm hành vi mà không phải thay đổi code có sẵn
- Giúp tách các mối quan tâm cắt ngang
- AspectJ cung cấp các tính năng AOP mạnh hơn

*Ghi chú của người dịch: "kiểu cũ" ở đây là cách cài đặt advice bằng các interface của Spring (`MethodBeforeAdvice`, `AfterReturningAdvice`, `ThrowsAdvice`, `MethodInterceptor`) rồi tạo proxy thủ công bằng `ProxyFactoryBean` trong XML. Cách hiện đại dùng annotation AspectJ (`@Aspect`, `@Before`…), xem bài [AspectJ annotation](12-04-aspectj-annotation.md).*

#### Advice trong AOP

Advice là hành động mà một aspect thực hiện tại một join point cụ thể trong chương trình. Nó định nghĩa khi nào và bằng cách nào hành vi bổ sung được áp dụng cho một phương thức.

- **Before Advice:** chạy trước khi phương thức thực thi
- **After Advice:** chạy sau khi phương thức thực thi
- **Around Advice:** chạy trước và sau phương thức
- **Throws Advice:** chạy khi có exception xảy ra

Kiến trúc của advice trong Spring AOP như sau:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220505122809/SpringAOPAdviceArchitectureredesign.jpg)

*Kiến trúc của Spring AOP*

### Các loại advice trong Spring AOP – cài đặt từng bước

Trong Spring AOP, advice định nghĩa hành động nào sẽ được thực hiện và thực hiện khi nào. Dưới đây là các loại advice chính cùng phần cài đặt từng bước rõ ràng.

*Ghi chú của người dịch (áp dụng cho cả bài):*

- *Các file `application-context.xml` trong bài đều có namespace sai (dấu `/` thừa ở cuối, `https` thay cho `http`, `beans//spring-beans-3.0.xsd`), nên Spring sẽ không đọc được. Cần dùng `xmlns="http://www.springframework.org/schema/beans"`, `xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"`, `xsi:schemaLocation="http://www.springframework.org/schema/beans https://www.springframework.org/schema/beans/spring-beans.xsd"`.*
- *Các lớp Java không có dòng `package`, trong khi XML tham chiếu `com.geeksforgeeks.Geeks`, `com.geeksforgeeks.BeforeAdvisor`…; cần thêm `package com.geeksforgeeks;` vào mỗi lớp.*
- *`XmlBeanFactory` đã bị deprecated từ Spring 3.1 và bị gỡ bỏ ở Spring 6. Cách thay thế là `new ClassPathXmlApplicationContext("application-context.xml")`. Dòng `import java.util.ResourceBundle;` trong các lớp `Test` là thừa.*

#### 1. MethodBeforeAdvice (Before Advice)

Advice này chạy trước khi phương thức nghiệp vụ thật sự được thực thi.

#### Bước 1: Tạo lớp chứa logic nghiệp vụ

Lớp này chứa phương thức thực hiện logic thật sự.

```java
public class Geeks {

    // Business logic method
    public void message() {
        System.out.println("Welcome to GeeksforGeeks!!");
    }
}
```

#### Bước 2: Tạo lớp Advisor

Ở bước này, ta tạo một lớp Advisor đặt tên là `BeforeAdvisor`; lưu ý lớp này cài đặt interface `MethodBeforeAdvice`.

```java
import java.lang.reflect.Method;
import org.springframework.aop.MethodBeforeAdvice;

// Class
public class BeforeAdvisor implements MethodBeforeAdvice {

    // Method
    // Executes before actual business logic call
    public void before(Method arg0, Object[] arg1,
                       Object arg2) throws Throwable
    {

        // Print statement
        System.out.println(
            "This is called before the actual call..");
    }
}
```

#### Bước 3: Cấu hình `application-context.xml`

Ở bước này, ta tạo các bean trong file context cho các lớp `Geeks`, Advisor và `ProxyFactoryBean`.

**Lưu ý:** bạn cần ghi đúng classpath và package của mình khi khai báo bean.

#### File `application-context.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans  
    xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"  
    xmlns:p="http://www.springframework.org/schema/p"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/   
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd">  
  
    <bean id="geeksObj" class="com.geeksforgeeks.Geeks"></bean>  
    <bean id="beforeAdvisorObj" class="com.geeksforgeeks.BeforeAdvisor"></bean>  
      
    <bean id="proxyObj" class="org.springframework.aop.framework.ProxyFactoryBean"> 
        <property name="target" ref="geeksObj"></property>  
        <property name="interceptorNames">  
            <list>  
            <value>beforeAdvisorObj</value>  
            </list>  
        </property>  
    </bean>  
  
</beans>
```

#### Bước 4: Thêm dependency

Ở đây, ta thêm các dependency cần thiết vào file `pom.xml`.

File `pom.xml`:

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.geeksforgeeks</groupId>
  <artifactId>SpringAOP</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  
<dependencies>

    <dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-context</artifactId>
    <version>5.1.3.RELEASE</version>
    </dependency>
    
    <!-- <a href="https://mvnrepository.com/artifact/aspectj/aspectjrt">https://mvnrepository.com/artifact/aspectj/aspectjrt</a> -->
    <dependency>
    <groupId>aspectj</groupId>
    <artifactId>aspectjrt</artifactId>
    <version>1.5.4</version>
    </dependency>
    
    <!-- <a href="https://mvnrepository.com/artifact/org.aspectj/aspectjweaver">https://mvnrepository.com/artifact/org.aspectj/aspectjweaver</a> -->
    <dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjweaver</artifactId>
    <version>1.9.2</version>
    </dependency>
    
    <!-- <a href="https://mvnrepository.com/artifact/org.aspectj/aspectjtools">https://mvnrepository.com/artifact/org.aspectj/aspectjtools</a> -->
    <dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjtools</artifactId>
    <version>1.9.2</version>
    </dependency>
    
    <!-- <a href="https://mvnrepository.com/artifact/org.ow2.asm/asm">https://mvnrepository.com/artifact/org.ow2.asm/asm</a> -->
    <dependency>
    <groupId>org.ow2.asm</groupId>
    <artifactId>asm</artifactId>
    <version>7.0</version>
    </dependency>
    
    <!-- <a href="https://mvnrepository.com/artifact/org.springframework/spring-aspects">https://mvnrepository.com/artifact/org.springframework/spring-aspects</a> -->
    <dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-aspects</artifactId>
    <version>5.1.3.RELEASE</version>
    </dependency>

  </dependencies>
</project>
```

*Ghi chú của người dịch: với AOP kiểu cũ này, chỉ cần `spring-context` (đã kéo theo `spring-aop`). Các dependency AspectJ, `asm` và `spring-aspects` không được dùng tới; riêng `aspectj:aspectjrt:1.5.4` là một artifact rất cũ (groupId cũ `aspectj`) và trùng chức năng với `aspectjweaver`.*

#### Bước 5: Tạo lớp main

Ở bước này, ta tạo lớp `Test.java`, khởi tạo các bean và gọi phương thức `message()` của lớp `Geeks.java`.

`Test.java`:

```java
import java.util.ResourceBundle;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.xml.XmlBeanFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

// Main class
public class Test {

    // Main driver method
    public static void main(String[] args)
    {
        // Reading the application-context file using
        // class path of spring context xml file
        Resource context = new ClassPathResource(
            "application-context.xml");
      
        BeanFactory beanFactory
            = new XmlBeanFactory(context);

        // Initializing geeks bean using bean factory
        Geeks geeks
            = beanFactory.getBean("proxyObj", Geeks.class);

        // Calling the message() method
        // inside main() method
        geeks.message();
    }
}
```

*Ghi chú của người dịch: phải lấy bean `proxyObj` (proxy), không phải `geeksObj` (đối tượng gốc); gọi trực tiếp trên đối tượng gốc thì advice không chạy. Vì `Geeks` không cài đặt interface nào, `ProxyFactoryBean` tạo proxy kiểu CGLIB (lớp con của `Geeks`), nhờ vậy mới ép kiểu được về `Geeks`.*

#### Kết quả

Ta chạy ứng dụng và nhận được kết quả.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220421123725/Fig90-660x383.jpg)

*Hình 2 – Kết quả*

#### 2. AfterReturningAdvice

Chạy sau khi phương thức thực thi xong một cách thành công.

#### Bước 1: Tạo lớp chứa logic nghiệp vụ

Ta dùng lại lớp `Geeks.java` ở trên cho logic nghiệp vụ.

#### Bước 2: Tạo After Advisor

Ở bước này, ta tạo một lớp tên `AfterAdvisor.java`, cài đặt interface `AfterReturningAdvice` và phương thức `afterReturning()` của nó.

```java
import java.lang.reflect.Method;
import org.springframework.aop.AfterReturningAdvice;

// Class 
public class AfterAdvisor
implements AfterReturningAdvice 
{
    // Method  
    // Executes after the actual business logic call
    public void afterReturning(Object returnValue, Method method, Object[] args, Object target) 
    throws Throwable 
    {    
        System.out.println("This is called after returning advice..");    
    }
}
```

#### Bước 3: Cập nhật cấu hình XML

Ở đây ta cập nhật file `application-context.xml` theo lớp `AfterAdvisor` và interface `AfterReturningAdvice`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans  
    xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"  
    xmlns:p="http://www.springframework.org/schema/p"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/   
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd">  
  
    <bean id="geeksObj" class="com.geeksforgeeks.Geeks"></bean>  
    <bean id="afterAdvisorObj" class="com.geeksforgeeks.AfterAdvisor"></bean>  
      
    <bean id="proxyObj" class="org.springframework.aop.framework.ProxyFactoryBean"> 
        <property name="target" ref="geeksObj"></property>  
        <property name="interceptorNames">  
            <list>  
            <value>afterAdvisorObj</value>  
            </list>  
        </property>  
    </bean>  
  
</beans>
```

#### Kết quả

Ta chạy ứng dụng.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220421160936/Fig91-660x402.jpg)

*Hình 3 – Kết quả*

#### 3. ThrowsAdvice

Chạy khi có exception được ném ra.

#### Bước 1: Sửa lớp nghiệp vụ

Ở đây ta cập nhật lớp logic nghiệp vụ `Geeks.java`. Dưới đây là code của lớp `Geeks.java`.

```java
public class Geeks {

    // For actual business logic class we will
    // define a public method to print some random text
    public void message(String str) {

        // Checking if string is equal or not
        if (str.equals("geeksforgeeks.org"))

            // Print statement as string is equal
            System.out.println("Welcome to GeeksforGeeks!!");
        else

            // Do throw exception
            throw new IllegalArgumentException("Invalid String");
    }
}
```

#### Bước 2: Tạo Throws Advisor

Ở bước này, ta tạo một lớp tên `ThrowsAdvisor.java`, cài đặt interface `ThrowsAdvice` và phương thức `afterThrowing()`. Tại đây ta đặt những xử lý cần chạy cả khi exception đã xảy ra.

```java
import org.springframework.aop.ThrowsAdvice;

// Class
public class ThrowsAdvisor implements ThrowsAdvice {

    // Method
    public void afterThrowing(Exception e)
    {
        // Print statement
        System.out.println(
            "This will be called if exception occurs..");
    }
}
```

*Ghi chú của người dịch: `ThrowsAdvice` là một interface "đánh dấu", không khai báo phương thức nào. Spring tìm phương thức theo quy ước tên `afterThrowing(...)` bằng reflection, nên trình biên dịch không kiểm tra được chữ ký. Advice này không chặn exception: exception vẫn tiếp tục được ném cho bên gọi (đó là lý do `Test` ở Bước 4 cần `try/catch`).*

#### Bước 3: Sửa file `application-context.xml`

Ở bước này, ta cập nhật file `application-context.xml` theo `ThrowsAdvisor`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans  
    xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"  
    xmlns:p="http://www.springframework.org/schema/p"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/   
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd">  
  
    <bean id="geeksObj" class="com.geeksforgeeks.Geeks"></bean>  
    <bean id="throwsAdvisorObj" class="com.geeksforgeeks.ThrowsAdvisor"></bean>  
      
    <bean id="proxyObj" class="org.springframework.aop.framework.ProxyFactoryBean"> 
        <property name="target" ref="geeksObj"></property>  
        <property name="interceptorNames">  
            <list>  
            <value>throwsAdvisorObj</value>  
            </list>  
        </property>  
    </bean>  
  
</beans>
```

#### Bước 4: Tạo lớp `Test.java`

Ở bước này, ta tạo một lớp mới tên `Test.java`. Trong lớp này, ta khởi tạo các bean và gọi phương thức `message(String str)` của lớp nghiệp vụ `Geeks.java`. Ta truyền vào một chuỗi không hợp lệ để ứng dụng ném exception và vẫn gọi tới `ThrowsAdvice`.

`Test.java`:

```java
import java.util.ResourceBundle;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.xml.XmlBeanFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

// Main class
// Application Class
public class Test {

    // Main driver method
    public static void main(String[] args)
    {
        // Reading the application-context file
        // using class path of spring context xml file
        Resource context = new ClassPathResource(
            "application-context.xml");

        BeanFactory beanFactory
            = new XmlBeanFactory(context);

        // Initializing geeks bean
        // using bean factory
        Geeks geeks
            = beanFactory.getBean("proxyObj", Geeks.class);

        // Calling the message() method
        // inside main() method

        // Try block to check for exceptions
        try {
            geeks.message("gfg");
        }

        // Catch block to handle exceptions
        catch (Exception e) {

            // Display exceptions using line number
            // using printStackTrace() method
            e.printStackTrace();
        }
    }
}
```

**Bước 5:** chạy ứng dụng.

#### Kết quả:

![](https://media.geeksforgeeks.org/wp-content/uploads/20220421213915/Fig92-660x267.jpg)

*Hình 4 – Kết quả*

#### 4. MethodInterceptor (Around Advice)

Cài đặt từng bước như sau:

#### Bước 1: Tạo lớp chứa logic nghiệp vụ

Ở bước này, ta cập nhật lớp logic nghiệp vụ `Geeks.java`. Dưới đây là code của lớp `Geeks.java`.

```java
public class Geeks {

    // Method
    // Define a public method to print some random text
    // for actual business logic class we will
    public void message()
    {

        // Print statement
        System.out.println("This is around advice..");
    }
}
```

#### Bước 2: Tạo lớp AroundAdvice

Ở bước này, ta tạo một lớp mới tên `AroundAdvice`; lớp này cài đặt interface `MethodInterceptor` và định nghĩa phương thức `invoke()`.

```java
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

// Class
public class AroundAdvice implements MethodInterceptor {

    // Method
    public Object invoke(MethodInvocation invocation)
        throws Throwable
    {
        Object obj;

        System.out.println(
            "This will be run before actual business logic...");
        obj = invocation.proceed();

        // Print statement
        System.out.println(
            "This will be run after actual business logic...");

        return obj;
    }
}
```

#### Bước 3: Cập nhật file `application-context.xml`

Bây giờ ta sửa file `application-context.xml` theo `AroundAdvice`.

`application-context.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans  
    xmlns="http://www.springframework.org/schema/beans/"  
    xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"  
    xmlns:p="http://www.springframework.org/schema/p"  
    xsi:schemaLocation="http://www.springframework.org/schema/beans/   
    http://www.springframework.org/schema/beans//spring-beans-3.0.xsd">  
  
    <bean id="geeksObj" class="com.geeksforgeeks.Geeks"></bean>  
    <bean id="aroundAdvisorObj" class="com.geeksforgeeks.AroundAdvice"></bean>  
      
    <bean id="proxyObj" class="org.springframework.aop.framework.ProxyFactoryBean"> 
        <property name="target" ref="geeksObj"></property>  
        <property name="interceptorNames">  
            <list>  
            <value>aroundAdvisorObj</value>  
            </list>  
        </property>  
    </bean> 
</beans>
```

#### Bước 4: Tạo file `Test.java`

Ở bước này, ta dùng lại `Test.java` trước đó và cập nhật theo yêu cầu nghiệp vụ.

`Test.java`:

```java
import java.util.ResourceBundle;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.xml.XmlBeanFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

// Class
public class Test {

    // Main driver method
    public static void main(String[] args)
    {
        // Reading the application-context file using
        // class path of spring context xml file
        Resource context = new ClassPathResource(
            "application-context.xml");

        BeanFactory beanFactory
            = new XmlBeanFactory(context);

        // Initializing geeks bean using bean factory
        Geeks geeks
            = beanFactory.getBean("proxyObj", Geeks.class);

        // Calling message() method
        // inside() main() method
        geeks.message();
    }
}
```

#### Kết quả

Ở bước này, ta chạy ứng dụng.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220423110224/Fig93.jpg)

*Hình 5 – Kết quả*
