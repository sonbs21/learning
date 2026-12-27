# Lambda SnapStart runtime hooks for Java

> Nguồn: **AWS Lambda Developer Guide — Lambda SnapStart runtime hooks for Java**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-runtime-hooks-java.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Đăng ký và thực thi runtime hook](#1-đăng-ký-và-thực-thi-runtime-hook)
2. [Bước 1: Cập nhật cấu hình build](#2-bước-1-cập-nhật-cấu-hình-build)
3. [Bước 2: Cập nhật Lambda handler](#3-bước-2-cập-nhật-lambda-handler)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng runtime hook để hiện thực code chạy trước khi Lambda tạo snapshot hoặc sau khi Lambda khôi phục một Event Function từ snapshot. Runtime hook có sẵn như một phần của dự án mã nguồn mở Coordinated Restore at Checkpoint (CRaC). CRaC đang được phát triển cho [Open Java Development Kit (OpenJDK)](https://wiki.openjdk.org/display/crac). Để xem ví dụ về cách dùng CRaC với một ứng dụng tham khảo, xem repository [CRaC](https://github.com/CRaC/docs/blob/master/STEP-BY-STEP.md) trên GitHub. CRaC dùng ba thành phần chính:

- `Resource` – Một interface có hai method, `beforeCheckpoint()` và `afterRestore()`. Dùng các method này để hiện thực code bạn muốn chạy trước khi chụp snapshot và sau khi khôi phục.
- `Context <R extends Resource>` – Để nhận thông báo về checkpoint và khôi phục, một `Resource` phải được đăng ký với một `Context`.
- `Core` – Dịch vụ điều phối, cung cấp `Context` toàn cục mặc định thông qua static method `Core.getGlobalContext()`.

Để biết thêm về `Context` và `Resource`, xem [Package org.crac](https://javadoc.io/doc/io.github.crac/org-crac/latest/index.html) trong tài liệu CRaC.

Dùng các bước sau để hiện thực runtime hook với [package org.crac](https://github.com/CRaC/org.crac). Lambda runtime có một bản hiện thực CRaC context tùy chỉnh, gọi các runtime hook của bạn trước khi checkpoint và sau khi khôi phục.

**💡 Giải thích thêm**

Hai class cùng tên `Context` dễ bị nhầm: `com.amazonaws.services.lambda.runtime.Context` là context của Lambda handler, còn `org.crac.Context` là nơi đăng ký hook. Khi dùng cả hai trong một file, phải ghi đầy đủ tên của một trong hai.

## 1. Đăng ký và thực thi runtime hook

**📘 Theo docs AWS**

Thứ tự Lambda thực thi các runtime hook được quyết định bởi thứ tự đăng ký. Thứ tự đăng ký theo thứ tự import, định nghĩa hoặc thực thi trong code của bạn.

- `beforeCheckpoint()`: Được thực thi theo thứ tự ngược với thứ tự đăng ký
- `afterRestore()`: Được thực thi theo thứ tự đăng ký

Hãy đảm bảo mọi hook đã đăng ký được import đúng và nằm trong code của function. Nếu bạn đăng ký runtime hook trong một file hoặc module riêng, bạn phải đảm bảo module đó được import, trực tiếp hoặc như một phần của package lớn hơn, trong file handler của function. Nếu file hoặc module không được import trong function handler, Lambda bỏ qua các runtime hook.

> **Lưu ý**
>
> Khi Lambda tạo snapshot, code khởi tạo của bạn có thể chạy tới 15 phút. Giới hạn thời gian là 130 giây hoặc [function timeout đã cấu hình](03-07-07-configuration-timeout.md) (tối đa 900 giây, kể cả khi function timeout dài hơn), tùy giá trị nào lớn hơn. Các runtime hook `beforeCheckpoint()` của bạn được tính vào giới hạn thời gian của code khởi tạo. Khi Lambda khôi phục một snapshot, runtime phải nạp xong và các runtime hook `afterRestore()` phải hoàn thành trong giới hạn timeout (10 giây). Nếu không, bạn sẽ nhận SnapStartTimeoutException.

**💡 Giải thích thêm**

Ví dụ đăng ký A rồi B (B dùng tới A):

| Hook | Thứ tự chạy | Ý nghĩa |
| --- | --- | --- |
| `beforeCheckpoint()` | B, rồi A | Đóng thứ phụ thuộc trước |
| `afterRestore()` | A, rồi B | Mở lại thứ nền tảng trước |

Với Java, "được import" nghĩa là class đăng ký hook phải thực sự được nạp và khởi tạo; chỉ viết dòng `import` mà không dùng tới class thì hook không được đăng ký.

## 2. Bước 1: Cập nhật cấu hình build

**📘 Theo docs AWS**

Thêm dependency `org.crac` vào cấu hình build. Ví dụ sau dùng Gradle. Để xem ví dụ cho các build system khác, xem [tài liệu Apache Maven](https://search.maven.org/artifact/io.github.crac/org-crac/0.1.3/jar).

```java
dependencies {
    compile group: 'com.amazonaws', name: 'aws-lambda-java-core', version: '1.2.1'
    # All other project dependecies go here:
    # ...
    # Then, add the org.crac dependency:
 implementation group: 'org.crac', name: 'crac', version: '1.4.0'
}
```

**💡 Giải thích thêm**

Mẫu Gradle trên có hai lỗi: `#` không phải cú pháp comment của Gradle (dùng `//`), và cấu hình `compile` đã bị gỡ từ Gradle 7 (dùng `implementation`). Bản sửa (chưa chạy thử bằng Gradle):

```groovy
dependencies {
    implementation 'com.amazonaws:aws-lambda-java-core:1.2.1'
    // All other project dependencies go here
    implementation 'org.crac:crac:1.4.0'
}
```

Với Maven:

```xml
<dependency>
    <groupId>org.crac</groupId>
    <artifactId>crac</artifactId>
    <version>1.4.0</version>
</dependency>
```

Link Maven ở trên trỏ tới tọa độ khác, `io.github.crac:org-crac:0.1.3`, là bản cũ hơn. Cả hai đều dùng package `org.crac`; chỉ thêm một trong hai.

## 3. Bước 2: Cập nhật Lambda handler

**📘 Theo docs AWS**

*Handler* của Lambda Event Function là method trong code function xử lý event. Khi function của bạn được invoke, Lambda chạy method handler. Function của bạn chạy cho tới khi handler trả về response, thoát hoặc timeout.

Để biết thêm thông tin, xem [Define Lambda Event Function handler in Java](03-04-05-01-java-handler.md).

Handler ví dụ sau cho thấy cách chạy code trước khi checkpoint (`beforeCheckpoint()`) và sau khi khôi phục (`afterRestore()`). Handler này cũng đăng ký `Resource` với `Context` toàn cục do runtime quản lý.

> **Lưu ý**
>
> Khi Lambda tạo snapshot, code khởi tạo của bạn có thể chạy tới 15 phút. Giới hạn thời gian là 130 giây hoặc [function timeout đã cấu hình](03-07-07-configuration-timeout.md) (tối đa 900 giây, kể cả khi function timeout dài hơn), tùy giá trị nào lớn hơn. Các runtime hook `beforeCheckpoint()` của bạn được tính vào giới hạn thời gian của code khởi tạo. Khi Lambda khôi phục một snapshot, runtime (JVM) phải nạp xong và các runtime hook `afterRestore()` phải hoàn thành trong giới hạn timeout (10 giây). Nếu không, bạn sẽ nhận SnapStartTimeoutException.

```java
...
  import org.crac.Resource;
  import org.crac.Core;
  ... 
public class CRaCDemo implements RequestStreamHandler, Resource {
    public CRaCDemo() {
      Core.getGlobalContext().register(this);
    }
    public String handleRequest(String name, Context context) throws IOException {
      System.out.println("Handler execution");
      return "Hello " + name;
    }
    @Override
    public void beforeCheckpoint(org.crac.Context<? extends Resource> context)
        throws Exception {
      System.out.println("Before checkpoint");
    }
    @Override
    public void afterRestore(org.crac.Context<? extends Resource> context)
        throws Exception {
      System.out.println("After restore");
```

`Context` chỉ giữ một [`WeakReference`](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/lang/ref/WeakReference.html) tới đối tượng đã đăng ký. Nếu một [`Resource`](https://javadoc.io/static/io.github.crac/org-crac/0.1.3/org/crac/Resource.html) bị garbage collect, các runtime hook không chạy. Code của bạn phải giữ một strong reference tới `Resource` để đảm bảo runtime hook chạy.

Dưới đây là hai ví dụ về các pattern cần tránh:

**Ví dụ – Đối tượng không có strong reference**

```
Core.getGlobalContext().register( new MyResource() );
```

**Ví dụ – Đối tượng của anonymous class**

```
Core.getGlobalContext().register( new Resource() {
   
   @Override
   public void afterRestore(Context<? extends Resource> context) throws Exception {
    // ...
   }
   
   @Override
   public void beforeCheckpoint(Context<? extends Resource> context) throws Exception {
    // ...
   }

} );
```

Thay vào đó, hãy giữ một strong reference. Trong ví dụ sau, resource đã đăng ký không bị garbage collect và các runtime hook chạy ổn định.

**Ví dụ – Đối tượng có strong reference**

```java
Resource myResource = new MyResource(); // This reference must be maintained to prevent the registered resource from being garbage collected
Core.getGlobalContext().register( myResource );
```

**💡 Giải thích thêm**

**Mẫu `CRaCDemo` ở trên không biên dịch được:** nó thiếu hai dấu `}` cuối, và khai báo `RequestStreamHandler` nhưng lại viết `handleRequest(String, Context)`, vốn là dạng của `RequestHandler<String, String>`. Bản sửa (đã biên dịch với `org.crac:crac` 1.4.0):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import org.crac.Core;
import org.crac.Resource;

public class CRaCDemo implements RequestHandler<String, String>, Resource {

    public CRaCDemo() {
        Core.getGlobalContext().register(this);
    }

    @Override
    public String handleRequest(String name, Context context) {
        System.out.println("Handler execution");
        return "Hello " + name;
    }

    @Override
    public void beforeCheckpoint(org.crac.Context<? extends Resource> context) throws Exception {
        System.out.println("Before checkpoint");
    }

    @Override
    public void afterRestore(org.crac.Context<? extends Resource> context) throws Exception {
        System.out.println("After restore");
    }
}
```

- Đăng ký `this` ở đây an toàn vì Lambda runtime giữ reference tới handler.
- Với resource riêng (vd quản lý kết nối database), hãy giữ nó trong một **field** của handler. Biến cục bộ trong constructor hay method không đủ, vì reference mất khi method kết thúc.
