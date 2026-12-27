# An toàn với Null (Null-safety)

> Nguồn: [Null-safety](https://docs.spring.io/spring-framework/reference/core/null-safety.html) (Spring Framework 7.1.0)

Dù Java chưa cho phép bạn biểu đạt các dấu hiệu null (nullness marker) bằng hệ thống kiểu của nó, codebase của Spring Framework được chú thích bằng các annotation [JSpecify](https://jspecify.dev/docs/start-here/) để khai báo khả năng null (nullability) của các API, field và các cách dùng kiểu liên quan. Rất nên đọc [hướng dẫn sử dụng JSpecify](https://jspecify.dev/docs/user-guide/) để làm quen với các annotation và ngữ nghĩa đó.

Mục tiêu chính của cơ chế null-safety này là ngăn `NullPointerException` bị ném ra lúc runtime thông qua kiểm tra lúc build, và dùng nullability tường minh như một cách biểu đạt khả năng vắng mặt của giá trị. Nó hữu ích trong Java bằng cách tận dụng các công cụ kiểm tra nullability như [NullAway](https://github.com/uber/NullAway) hoặc các IDE hỗ trợ annotation JSpecify như IntelliJ IDEA và Eclipse (Eclipse cần cấu hình thủ công). Trong Kotlin, các annotation JSpecify được tự động chuyển thành [null safety của Kotlin](https://kotlinlang.org/docs/null-safety.html).

[Spring API `Nullness`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/core/Nullness.html) có thể được dùng lúc runtime để phát hiện khả năng null của một cách dùng kiểu, một field, kiểu trả về của method, hoặc một tham số. Nó hỗ trợ đầy đủ các annotation JSpecify, null safety của Kotlin, và các kiểu nguyên thủy của Java, cũng như một phép kiểm tra thực dụng trên bất kỳ annotation `@Nullable` nào (bất kể package).

<a id="null-safety-libraries"></a>
## Chú thích thư viện bằng annotation JSpecify (Annotating libraries with JSpecify annotations)

Kể từ Spring Framework 7, codebase của Spring Framework tận dụng các annotation JSpecify để phơi bày các API null-safe và kiểm tra tính nhất quán của các khai báo nullability đó bằng [NullAway](https://github.com/uber/NullAway) như một phần của quá trình build. Khuyến nghị mỗi thư viện phụ thuộc vào Spring Framework và các dự án Spring portfolio, cũng như các thư viện khác liên quan tới hệ sinh thái Spring (Reactor, Micrometer, và các dự án cộng đồng Spring), làm tương tự.

<a id="null-safety-applications"></a>
## Tận dụng annotation JSpecify trong ứng dụng Spring (Leveraging JSpecify annotations in Spring applications)

Phát triển ứng dụng với các IDE hỗ trợ annotation nullness sẽ đưa ra cảnh báo trong Java và lỗi trong Kotlin khi các hợp đồng nullability không được tuân thủ, cho phép lập trình viên ứng dụng Spring tinh chỉnh việc xử lý null để ngăn `NullPointerException` bị ném ra lúc runtime.

Tùy chọn, lập trình viên ứng dụng Spring có thể chú thích codebase của mình và dùng các build plugin như [NullAway](https://github.com/uber/NullAway) để thực thi null-safety ở mức ứng dụng trong lúc build.

<a id="null-safety-guidelines"></a>
## Hướng dẫn (Guidelines)

Mục đích của phần này là chia sẻ một số hướng dẫn đề xuất để chỉ định tường minh nullability cho các thư viện hoặc ứng dụng liên quan tới Spring.

<a id="null-safety-guidelines-jspecify"></a>
### JSpecify

<a id="_defaults_to_non_null"></a>
#### Mặc định là non-null (Defaults to non-null)

Một điểm then chốt cần hiểu là khả năng null của các kiểu mặc định là không xác định trong Java, và cách dùng kiểu non-null phổ biến hơn rất nhiều so với cách dùng nullable. Để giữ codebase dễ đọc, ta thường muốn định nghĩa mặc định rằng cách dùng kiểu là non-null trừ khi được đánh dấu là nullable cho một phạm vi cụ thể. Đây chính xác là mục đích của [`@NullMarked`](https://jspecify.dev/docs/api/org/jspecify/annotations/NullMarked.html), thường được đặt trong các dự án Spring ở mức package qua một file `package-info.java`, ví dụ:

```java
@NullMarked
package org.springframework.core;

import org.jspecify.annotations.NullMarked;
```

<a id="_explicit_nullability"></a>
#### Nullability tường minh (Explicit nullability)

Trong code `@NullMarked`, cách dùng kiểu nullable được định nghĩa tường minh bằng [`@Nullable`](https://jspecify.dev/docs/api/org/jspecify/annotations/Nullable.html).

Một khác biệt then chốt giữa các annotation `@Nullable` / `@NonNull` của JSpecify và hầu hết các biến thể khác là các annotation JSpecify được meta-annotate bằng `@Target(ElementType.TYPE_USE)`, nên chúng chỉ áp dụng cho cách dùng kiểu (type usage). Điều này ảnh hưởng tới nơi các annotation đó nên được đặt, để tuân thủ [các đặc tả Java liên quan](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html#jls-9.7.4) hoặc để theo các thực hành tốt về code style. Về mặt style, khuyến nghị đón nhận bản chất type-use của các annotation này bằng cách đặt chúng trên cùng dòng và ngay trước kiểu được chú thích.

Ví dụ, cho một field:

```java
private @Nullable String fileEncoding;
```

Hoặc cho tham số method và kiểu trả về của method:

```java
public @Nullable String buildMessage(@Nullable String message,
                                     @Nullable Throwable cause) {
    // ...
}
```

> **Ghi chú (Note)**
>
> Khi override một method, các annotation JSpecify không được kế thừa từ method gốc. Điều đó có nghĩa là các annotation JSpecify nên được sao chép sang method override nếu bạn muốn override bản hiện thực và giữ cùng ngữ nghĩa nullability.

[`@NonNull`](https://jspecify.dev/docs/api/org/jspecify/annotations/NonNull.html) và [`@NullUnmarked`](https://jspecify.dev/docs/api/org/jspecify/annotations/NullUnmarked.html) hiếm khi cần thiết cho các trường hợp sử dụng điển hình.

<a id="_arrays_and_varargs"></a>
#### Mảng và varargs (Arrays and varargs)

Với mảng và varargs, bạn cần phân biệt được khả năng null của các phần tử với khả năng null của chính mảng. Hãy chú ý tới cú pháp [được định nghĩa bởi đặc tả Java](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html#jls-9.7.4), ban đầu có thể gây bất ngờ. Ví dụ, trong code `@NullMarked`:

* `@Nullable Object[] array` nghĩa là từng phần tử có thể là `null` nhưng bản thân mảng thì không.
* `Object @Nullable [] array` nghĩa là từng phần tử không thể là `null` nhưng bản thân mảng thì có thể.
* `@Nullable Object @Nullable [] array` nghĩa là cả từng phần tử lẫn mảng đều có thể là `null`.

<a id="_generics"></a>
#### Generic (Generics)

Các annotation JSpecify cũng áp dụng cho generic. Ví dụ, trong code `@NullMarked`:

* `List<String>` nghĩa là một list các phần tử non-null (tương đương `List<@NonNull String>`)
* `List<@Nullable String>` nghĩa là một list các phần tử nullable

Mọi thứ phức tạp hơn một chút khi bạn khai báo kiểu generic hoặc method generic. Xem [tài liệu JSpecify về generic](https://jspecify.dev/docs/user-guide/#generics) liên quan để biết thêm chi tiết.

> **Cảnh báo (Warning)**
>
> Nullability của kiểu generic và method generic [chưa được NullAway hỗ trợ đầy đủ](https://github.com/uber/NullAway/issues?q=is%3Aissue+is%3Aopen+label%3Ajspecify).

<a id="_nested_and_fully_qualified_types"></a>
#### Kiểu lồng nhau và kiểu tên đầy đủ (Nested and fully qualified types)

Đặc tả Java cũng bắt buộc rằng các annotation được định nghĩa với `@Target(ElementType.TYPE_USE)` – như annotation `@Nullable` của JSpecify – phải được khai báo sau dấu chấm (`.`) cuối cùng trong tên kiểu lồng nhau (inner) hoặc tên kiểu đầy đủ:

* `Cache.@Nullable ValueWrapper`
* `jakarta.validation.@Nullable Validator`

<a id="null-safety-guidelines-nullaway"></a>
### NullAway

<a id="_configuration"></a>
#### Cấu hình (Configuration)

Cấu hình được khuyến nghị là:

* `NullAway:OnlyNullMarked=true` để chỉ thực hiện kiểm tra nullability cho các package được chú thích bằng `@NullMarked`.
* `NullAway:CustomContractAnnotations=org.springframework.lang.Contract` để NullAway nhận biết annotation [@Contract](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/lang/Contract.html) trong package `org.springframework.lang`, có thể dùng để biểu đạt ngữ nghĩa bổ sung nhằm tránh các cảnh báo không liên quan trong codebase của bạn.

Một ví dụ hay về lợi ích của khai báo `@Contract` có thể thấy ở [`Assert.notNull()`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/util/Assert.html#notNull(java.lang.Object,java.lang.String)), được chú thích bằng `@Contract("null, _ -> fail")`. Với khai báo contract đó, NullAway sẽ hiểu rằng giá trị được truyền làm tham số không thể là null sau một lần gọi `Assert.notNull()` thành công.

Tùy chọn, có thể đặt `NullAway:JSpecifyMode=true` để bật [kiểm tra theo toàn bộ ngữ nghĩa JSpecify](https://github.com/uber/NullAway/wiki/JSpecify-Support), bao gồm annotation trên mảng, varargs và generic. Lưu ý rằng chế độ này [vẫn đang được phát triển](https://github.com/uber/NullAway/issues?q=is%3Aissue+is%3Aopen+label%3Ajspecify) và yêu cầu JDK 22 trở lên (thường kết hợp với cờ compiler Java `--release` để cấu hình baseline mong muốn). Khuyến nghị chỉ bật chế độ JSpecify ở bước thứ hai, sau khi đã đảm bảo codebase không sinh cảnh báo nào với cấu hình khuyến nghị đã đề cập trước đó trong mục này.

<a id="_warnings_suppression"></a>
#### Tắt cảnh báo (Warnings suppression)

Có một vài trường hợp sử dụng hợp lệ mà NullAway sẽ phát hiện sai các vấn đề nullability. Trong những trường hợp đó, khuyến nghị tắt các cảnh báo liên quan và ghi lại lý do:

* `@SuppressWarnings("NullAway.Init")` ở mức field, constructor hoặc class có thể dùng để tránh các cảnh báo không cần thiết do việc khởi tạo field trễ (lazy) – ví dụ, do một class implement [`InitializingBean`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/InitializingBean.html).
* `@SuppressWarnings("NullAway") // Dataflow analysis limitation` có thể dùng khi phân tích luồng dữ liệu (dataflow analysis) của NullAway không thể phát hiện rằng đường thực thi có vấn đề nullability sẽ không bao giờ xảy ra.
* `@SuppressWarnings("NullAway") // Lambda` có thể dùng khi NullAway không tính tới các assertion được thực hiện bên ngoài lambda cho đường code bên trong lambda.
* `@SuppressWarnings("NullAway") // Reflection` có thể dùng cho một số thao tác reflection được biết là trả về giá trị non-null ngay cả khi API không thể biểu đạt điều đó.
* `@SuppressWarnings("NullAway") // Well-known map keys` có thể dùng khi các lời gọi `Map#get` được thực hiện với key được biết là có mặt và khi các giá trị non-null liên quan đã được chèn trước đó.
* `@SuppressWarnings("NullAway") // Overridden method does not define nullability` có thể dùng khi superclass không định nghĩa nullability (thường khi superclass đến từ một phụ thuộc bên ngoài).
* `@SuppressWarnings("NullAway") // See https://github.com/uber/NullAway/issues/1075` có thể dùng khi NullAway không thể phát hiện nullness của biến kiểu (type variable) trong method generic.

<a id="null-safety-migrating"></a>
## Chuyển đổi từ annotation null-safety của Spring (Migrating from Spring null-safety annotations)

Các annotation null-safety của Spring [`@Nullable`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/lang/Nullable.html), [`@NonNull`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/lang/NonNull.html), [`@NonNullApi`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/lang/NonNullApi.html) và [`@NonNullFields`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/lang/NonNullFields.html) trong package `org.springframework.lang` được giới thiệu trong Spring Framework 5 khi JSpecify chưa tồn tại, và lựa chọn tốt nhất lúc đó là tận dụng meta-annotation từ JSR 305 (một JSR đã ngưng phát triển nhưng được dùng rộng rãi). Chúng bị deprecate kể từ Spring Framework 7 để nhường chỗ cho các annotation [JSpecify](https://jspecify.dev/docs/start-here/), vốn mang lại những cải tiến đáng kể như đặc tả được định nghĩa đúng đắn, một phụ thuộc chuẩn không có vấn đề split-package, công cụ tốt hơn, tích hợp Kotlin tốt hơn, và khả năng chỉ định nullability chính xác hơn cho nhiều trường hợp sử dụng hơn.

Một khác biệt then chốt là các annotation null-safety đã deprecate của Spring, theo ngữ nghĩa JSR 305, áp dụng cho field, tham số và giá trị trả về; còn annotation JSpecify áp dụng cho cách dùng kiểu. Khác biệt tinh tế này khá quan trọng trong thực tế, vì nó cho phép lập trình viên phân biệt giữa khả năng null của phần tử và khả năng null của mảng/varargs, cũng như định nghĩa khả năng null của kiểu generic.

Điều đó có nghĩa là các khai báo null-safety cho mảng và varargs phải được cập nhật để giữ cùng ngữ nghĩa. Ví dụ, `@Nullable Object[] array` với annotation của Spring cần được đổi thành `Object @Nullable [] array` với annotation JSpecify. Điều tương tự áp dụng cho varargs.

Cũng khuyến nghị di chuyển annotation của field và giá trị trả về lại gần kiểu hơn và trên cùng dòng, ví dụ:

* Với field, thay vì `@Nullable private String field` với annotation của Spring, hãy dùng `private @Nullable String field` với annotation JSpecify.
* Với kiểu trả về của method, thay vì `@Nullable public String method()` với annotation của Spring, hãy dùng `public @Nullable String method()` với annotation JSpecify.

Ngoài ra, với JSpecify, bạn không cần chỉ định `@NonNull` khi override một cách dùng kiểu được chú thích `@Nullable` trong super method để "hủy" khai báo nullable trong code null-marked. Chỉ cần khai báo nó không có annotation, và các giá trị mặc định null-marked sẽ được áp dụng (cách dùng kiểu được coi là non-null trừ khi được chú thích tường minh là nullable).
