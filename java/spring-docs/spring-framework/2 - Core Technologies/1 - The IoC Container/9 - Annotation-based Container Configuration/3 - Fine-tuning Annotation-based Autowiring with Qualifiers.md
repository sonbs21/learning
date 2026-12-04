# Tinh chỉnh Autowiring dựa trên Annotation bằng Qualifier

> Nguồn: [Fine-tuning Annotation-based Autowiring with Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html) (Spring Framework 7.1.0)

`@Primary` và `@Fallback` là những cách hiệu quả để dùng autowiring theo kiểu với nhiều instance khi có thể xác định được một ứng viên primary (hoặc không phải fallback).

Khi bạn cần kiểm soát nhiều hơn quá trình lựa chọn, bạn có thể dùng annotation `@Qualifier` của Spring. Bạn có thể gắn giá trị qualifier (bộ định danh) với các tham số cụ thể, thu hẹp tập các kết quả khớp kiểu để một bean cụ thể được chọn cho mỗi tham số. Trong trường hợp đơn giản nhất, đây có thể là một giá trị mô tả thuần túy, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	@Autowired
	@Qualifier("main")
	private MovieCatalog movieCatalog;

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	@Qualifier("main")
	private lateinit var movieCatalog: MovieCatalog

	// ...
}
```

Bạn cũng có thể chỉ định annotation `@Qualifier` trên từng tham số constructor hoặc tham số method, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	private final MovieCatalog movieCatalog;

	private final CustomerPreferenceDao customerPreferenceDao;

	@Autowired
	public void prepare(@Qualifier("main") MovieCatalog movieCatalog,
			CustomerPreferenceDao customerPreferenceDao) {
		this.movieCatalog = movieCatalog;
		this.customerPreferenceDao = customerPreferenceDao;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	private lateinit var movieCatalog: MovieCatalog

	private lateinit var customerPreferenceDao: CustomerPreferenceDao

	@Autowired
	fun prepare(@Qualifier("main") movieCatalog: MovieCatalog,
				customerPreferenceDao: CustomerPreferenceDao) {
		this.movieCatalog = movieCatalog
		this.customerPreferenceDao = customerPreferenceDao
	}

	// ...
}
```

Ví dụ sau cho thấy các bean definition tương ứng.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:annotation-config/>

	<bean class="example.SimpleMovieCatalog">
		<qualifier value="main"/> (1)

		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<qualifier value="action"/> (2)

		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean id="movieRecommender" class="example.MovieRecommender"/>

</beans>
```

1. Bean có giá trị qualifier `main` được liên kết với tham số constructor được gắn qualifier cùng giá trị.
2. Bean có giá trị qualifier `action` được liên kết với tham số constructor được gắn qualifier cùng giá trị.

Với việc khớp dự phòng (fallback match), tên bean được coi là giá trị qualifier mặc định. Vì vậy, bạn có thể định nghĩa bean với `id` là `main` thay cho phần tử qualifier lồng bên trong, và nhận được cùng kết quả khớp. Tuy nhiên, mặc dù bạn có thể dùng quy ước này để tham chiếu tới các bean cụ thể theo tên, `@Autowired` về bản chất là tiêm theo kiểu với các qualifier ngữ nghĩa tùy chọn. Điều này có nghĩa là các giá trị qualifier, kể cả khi dự phòng bằng tên bean, luôn mang ngữ nghĩa thu hẹp trong tập các kết quả khớp kiểu. Chúng không thể hiện về mặt ngữ nghĩa một tham chiếu tới một `id` bean duy nhất. Các giá trị qualifier tốt là `main`, `EMEA` hoặc `persistent`, thể hiện đặc điểm của một component cụ thể, độc lập với `id` của bean — vốn có thể được sinh tự động trong trường hợp bean definition ẩn danh như ví dụ trên.

Qualifier cũng áp dụng cho các collection có kiểu, như đã bàn ở trên — ví dụ, cho `Set<MovieCatalog>`. Trong trường hợp này, tất cả bean khớp theo các qualifier đã khai báo được tiêm dưới dạng một collection. Điều này ngụ ý rằng qualifier không nhất thiết phải là duy nhất. Thay vào đó, chúng là tiêu chí lọc. Ví dụ, bạn có thể định nghĩa nhiều bean `MovieCatalog` có cùng giá trị qualifier "action", và tất cả chúng đều được tiêm vào một `Set<MovieCatalog>` gắn `@Qualifier("action")`.

> **Mẹo (Tip)**
>
> Việc để giá trị qualifier chọn theo tên bean đích, trong số các ứng viên khớp kiểu, không đòi hỏi annotation `@Qualifier` tại điểm tiêm. Nếu không có chỉ dấu phân giải nào khác (chẳng hạn qualifier, dấu primary hoặc dấu fallback), trong tình huống dependency không duy nhất, Spring sẽ khớp tên điểm tiêm (tức là tên field hoặc tên tham số) với tên các bean đích và chọn ứng viên cùng tên, nếu có (theo tên bean hoặc theo alias liên kết).
>
> Kể từ phiên bản 6.1, điều này đòi hỏi phải có cờ trình biên dịch Java `-parameters`. Kể từ 6.2, container áp dụng phân giải tắt nhanh (fast shortcut resolution) cho các trường hợp khớp tên bean, bỏ qua toàn bộ thuật toán khớp kiểu khi tên tham số khớp với tên bean và không có điều kiện kiểu, qualifier, primary hay fallback nào ghi đè việc khớp. Vì vậy, nên đặt tên tham số khớp với tên bean đích.
>
> Như một cách thay thế cho việc tiêm theo tên, hãy cân nhắc annotation JSR-250 `@Resource`, vốn được định nghĩa về ngữ nghĩa để xác định một component đích cụ thể theo tên duy nhất của nó, với kiểu khai báo không liên quan tới quá trình khớp. `@Autowired` có ngữ nghĩa khá khác: sau khi chọn các bean ứng viên theo kiểu, giá trị qualifier `String` được chỉ định chỉ được xem xét trong các ứng viên đã chọn theo kiểu đó (ví dụ, khớp qualifier `account` với các bean được đánh dấu cùng nhãn qualifier).
>
> Với các bean mà bản thân được định nghĩa là kiểu collection, `Map` hoặc mảng, `@Resource` là một giải pháp tốt, tham chiếu tới bean collection hoặc mảng cụ thể theo tên duy nhất. Dù vậy, bạn cũng có thể khớp các kiểu collection, `Map` và mảng thông qua thuật toán khớp kiểu `@Autowired` của Spring, miễn là thông tin kiểu phần tử được giữ lại trong chữ ký kiểu trả về của `@Bean` hoặc trong phân cấp kế thừa collection. Trong trường hợp này, bạn có thể dùng giá trị qualifier để chọn giữa các collection cùng kiểu, như đã nêu ở đoạn trước.
>
> `@Autowired` cũng xem xét các tự tham chiếu khi tiêm (tức là các tham chiếu ngược về chính bean đang được tiêm). Xem [Self Injection](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html#beans-autowired-annotation-self-injection) để biết chi tiết.
>
> `@Autowired` áp dụng cho field, constructor và method nhiều tham số, cho phép thu hẹp thông qua annotation qualifier ở cấp tham số. Ngược lại, `@Resource` chỉ được hỗ trợ cho field và setter method của bean property có một tham số. Hệ quả là, bạn nên dùng qualifier nếu đích tiêm là constructor hoặc method nhiều tham số.

Bạn có thể tạo các annotation qualifier tùy chỉnh của riêng mình. Để làm vậy, hãy định nghĩa một annotation và gắn annotation `@Qualifier` trong định nghĩa đó, như ví dụ sau:

**Java**

```java
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface Genre {

	String value();
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class Genre(val value: String)
```

Sau đó bạn có thể gắn qualifier tùy chỉnh lên các field và tham số được autowire, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	@Autowired
	@Genre("Action")
	private MovieCatalog actionCatalog;

	private MovieCatalog comedyCatalog;

	@Autowired
	public void setComedyCatalog(@Genre("Comedy") MovieCatalog comedyCatalog) {
		this.comedyCatalog = comedyCatalog;
	}

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	@Genre("Action")
	private lateinit var actionCatalog: MovieCatalog

	private lateinit var comedyCatalog: MovieCatalog

	@Autowired
	fun setComedyCatalog(@Genre("Comedy") comedyCatalog: MovieCatalog) {
		this.comedyCatalog = comedyCatalog
	}

	// ...
}
```

Tiếp theo, bạn có thể cung cấp thông tin cho các bean definition ứng viên. Bạn có thể thêm các thẻ `<qualifier/>` làm phần tử con của thẻ `<bean/>` rồi chỉ định `type` và `value` để khớp với các annotation qualifier tùy chỉnh. `type` được khớp với tên class đầy đủ (fully-qualified) của annotation. Ngoài ra, để tiện lợi nếu không có nguy cơ trùng tên, bạn có thể dùng tên class ngắn. Ví dụ sau minh họa cả hai cách:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:annotation-config/>

	<bean class="example.SimpleMovieCatalog">
		<qualifier type="Genre" value="Action"/>
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<qualifier type="example.Genre" value="Comedy"/>
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean id="movieRecommender" class="example.MovieRecommender"/>

</beans>
```

Trong [Classpath Scanning and Managed Components](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html), bạn có thể thấy một cách thay thế dựa trên annotation cho việc cung cấp metadata qualifier trong XML. Cụ thể, xem [Providing Qualifier Metadata with Annotations](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html#beans-scanning-qualifiers).

Trong một số trường hợp, dùng một annotation không có giá trị là đủ. Điều này hữu ích khi annotation phục vụ một mục đích chung hơn và có thể áp dụng cho nhiều kiểu dependency khác nhau. Ví dụ, bạn có thể cung cấp một catalog offline để tìm kiếm khi không có kết nối Internet. Trước tiên, hãy định nghĩa annotation đơn giản, như ví dụ sau:

**Java**

```java
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface Offline {
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class Offline
```

Sau đó thêm annotation vào field hoặc property cần autowire, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	@Autowired
	@Offline (1)
	private MovieCatalog offlineCatalog;

	// ...
}
```

1. Dòng này thêm annotation `@Offline`.

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	@Offline (1)
	private lateinit var offlineCatalog: MovieCatalog

	// ...
}
```

1. Dòng này thêm annotation `@Offline`.

Bây giờ bean definition chỉ cần một qualifier `type`, như ví dụ sau:

```xml
<bean class="example.SimpleMovieCatalog">
	<qualifier type="Offline"/> (1)
	<!-- inject any dependencies required by this bean -->
</bean>
```

1. Phần tử này chỉ định qualifier.

Bạn cũng có thể định nghĩa các annotation qualifier tùy chỉnh nhận các thuộc tính có tên, bổ sung hoặc thay thế cho thuộc tính `value` đơn giản. Nếu nhiều giá trị thuộc tính được chỉ định trên một field hoặc tham số cần autowire, một bean definition phải khớp tất cả các giá trị thuộc tính đó mới được coi là ứng viên autowire. Ví dụ, xét định nghĩa annotation sau:

**Java**

```java
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface MovieQualifier {

	String genre();

	Format format();
}
```

**Kotlin**

```kotlin
@Target(AnnotationTarget.FIELD, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class MovieQualifier(val genre: String, val format: Format)
```

Trong trường hợp này `Format` là một enum, được định nghĩa như sau:

**Java**

```java
public enum Format {
	VHS, DVD, BLURAY
}
```

**Kotlin**

```kotlin
enum class Format {
	VHS, DVD, BLURAY
}
```

Các field cần autowire được gắn qualifier tùy chỉnh và có giá trị cho cả hai thuộc tính `genre` và `format`, như ví dụ sau:

**Java**

```java
public class MovieRecommender {

	@Autowired
	@MovieQualifier(format=Format.VHS, genre="Action")
	private MovieCatalog actionVhsCatalog;

	@Autowired
	@MovieQualifier(format=Format.VHS, genre="Comedy")
	private MovieCatalog comedyVhsCatalog;

	@Autowired
	@MovieQualifier(format=Format.DVD, genre="Action")
	private MovieCatalog actionDvdCatalog;

	@Autowired
	@MovieQualifier(format=Format.BLURAY, genre="Comedy")
	private MovieCatalog comedyBluRayCatalog;

	// ...
}
```

**Kotlin**

```kotlin
class MovieRecommender {

	@Autowired
	@MovieQualifier(format = Format.VHS, genre = "Action")
	private lateinit var actionVhsCatalog: MovieCatalog

	@Autowired
	@MovieQualifier(format = Format.VHS, genre = "Comedy")
	private lateinit var comedyVhsCatalog: MovieCatalog

	@Autowired
	@MovieQualifier(format = Format.DVD, genre = "Action")
	private lateinit var actionDvdCatalog: MovieCatalog

	@Autowired
	@MovieQualifier(format = Format.BLURAY, genre = "Comedy")
	private lateinit var comedyBluRayCatalog: MovieCatalog

	// ...
}
```

Cuối cùng, các bean definition cần chứa giá trị qualifier khớp. Ví dụ này cũng minh họa rằng bạn có thể dùng các meta attribute của bean thay cho phần tử `<qualifier/>`. Nếu có, phần tử `<qualifier/>` và các thuộc tính của nó được ưu tiên, nhưng cơ chế autowiring sẽ quay về các giá trị trong thẻ `<meta/>` nếu không có qualifier như vậy, như trong hai bean definition cuối của ví dụ sau:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans
		https://www.springframework.org/schema/beans/spring-beans.xsd
		http://www.springframework.org/schema/context
		https://www.springframework.org/schema/context/spring-context.xsd">

	<context:annotation-config/>

	<bean class="example.SimpleMovieCatalog">
		<qualifier type="MovieQualifier">
			<attribute key="format" value="VHS"/>
			<attribute key="genre" value="Action"/>
		</qualifier>
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<qualifier type="MovieQualifier">
			<attribute key="format" value="VHS"/>
			<attribute key="genre" value="Comedy"/>
		</qualifier>
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<meta key="format" value="DVD"/>
		<meta key="genre" value="Action"/>
		<!-- inject any dependencies required by this bean -->
	</bean>

	<bean class="example.SimpleMovieCatalog">
		<meta key="format" value="BLURAY"/>
		<meta key="genre" value="Comedy"/>
		<!-- inject any dependencies required by this bean -->
	</bean>

</beans>
```
