# Định dạng field trong Spring (Spring Field Formatting)

> Nguồn: [Spring Field Formatting](https://docs.spring.io/spring-framework/reference/core/validation/format.html) (Spring Framework 7.1.0)

Như đã bàn ở phần trước, [`core.convert`](https://docs.spring.io/spring-framework/reference/core/validation/convert.html) là một hệ thống chuyển đổi kiểu đa dụng. Nó cung cấp một API `ConversionService` thống nhất cùng một SPI `Converter` có kiểu chặt chẽ để implement logic chuyển đổi từ kiểu này sang kiểu khác. Spring container dùng hệ thống này để gắn giá trị bean property. Ngoài ra, cả Spring Expression Language (SpEL) và `DataBinder` đều dùng hệ thống này để gắn giá trị field. Ví dụ, khi SpEL cần ép một `Short` thành `Long` để hoàn tất một lần thử `expression.setValue(Object bean, Object value)`, hệ thống `core.convert` thực hiện việc ép kiểu đó.

Giờ hãy xét các yêu cầu chuyển đổi kiểu của một môi trường client điển hình, như một ứng dụng web hoặc desktop. Trong những môi trường như vậy, bạn thường chuyển từ `String` để hỗ trợ quá trình client gửi dữ liệu lên (postback), cũng như chuyển ngược về `String` để hỗ trợ quá trình render view. Ngoài ra, bạn thường cần bản địa hóa các giá trị `String`. SPI `Converter` tổng quát hơn của `core.convert` không giải quyết trực tiếp các yêu cầu định dạng như vậy. Để giải quyết trực tiếp, Spring cung cấp một SPI `Formatter` tiện lợi, mang lại lựa chọn đơn giản và mạnh mẽ thay cho các implementation `PropertyEditor` trong môi trường client.

Nhìn chung, bạn có thể dùng SPI `Converter` khi cần implement logic chuyển đổi kiểu đa dụng — ví dụ, để chuyển giữa `java.util.Date` và `Long`. Bạn có thể dùng SPI `Formatter` khi làm việc trong môi trường client (như một ứng dụng web) và cần phân tích (parse) và in (print) các giá trị field đã bản địa hóa. `ConversionService` cung cấp một API chuyển đổi kiểu thống nhất cho cả hai SPI.

<a id="format-Formatter-SPI"></a>
## SPI `Formatter` (The `Formatter` SPI)

SPI `Formatter` để implement logic định dạng field rất đơn giản và có kiểu chặt chẽ. Đoạn sau cho thấy định nghĩa interface `Formatter`:

```java
package org.springframework.format;

public interface Formatter<T> extends Printer<T>, Parser<T> {
}
```

`Formatter` kế thừa từ các interface nền tảng `Printer` và `Parser`. Đoạn sau cho thấy định nghĩa của hai interface đó:

```java
public interface Printer<T> {

	String print(T fieldValue, Locale locale);
}
```

```java
import java.text.ParseException;

public interface Parser<T> {

	T parse(String clientValue, Locale locale) throws ParseException;
}
```

Để tạo `Formatter` của riêng bạn, hãy implement interface `Formatter` ở trên. Tham số hóa `T` là kiểu object bạn muốn định dạng — ví dụ `java.util.Date`. Implement thao tác `print()` để in một instance `T` cho hiển thị theo locale của client. Implement thao tác `parse()` để phân tích một instance `T` từ biểu diễn đã định dạng trả về từ locale của client. `Formatter` của bạn nên ném `ParseException` hoặc `IllegalArgumentException` nếu một lần thử parse thất bại. Hãy cẩn thận đảm bảo implementation `Formatter` của bạn là thread-safe.

Các subpackage của `format` cung cấp sẵn một số implementation `Formatter` cho tiện. Package `number` cung cấp `NumberStyleFormatter`, `CurrencyStyleFormatter` và `PercentStyleFormatter` để định dạng các object `Number` dùng `java.text.NumberFormat`. Package `datetime` cung cấp một `DateFormatter` để định dạng object `java.util.Date` bằng `java.text.DateFormat`, cũng như một `DurationFormatter` để định dạng object `Duration` theo các kiểu khác nhau định nghĩa trong enum `@DurationFormat.Style` (xem [API Format Annotation](#format-annotations-api)).

`DateFormatter` sau là một ví dụ implementation `Formatter`:

**Java**

```java
package org.springframework.format.datetime;

public final class DateFormatter implements Formatter<Date> {

	private String pattern;

	public DateFormatter(String pattern) {
		this.pattern = pattern;
	}

	public String print(Date date, Locale locale) {
		if (date == null) {
			return "";
		}
		return getDateFormat(locale).format(date);
	}

	public Date parse(String formatted, Locale locale) throws ParseException {
		if (formatted.length() == 0) {
			return null;
		}
		return getDateFormat(locale).parse(formatted);
	}

	protected DateFormat getDateFormat(Locale locale) {
		DateFormat dateFormat = new SimpleDateFormat(this.pattern, locale);
		dateFormat.setLenient(false);
		return dateFormat;
	}
}
```

**Kotlin**

```kotlin
class DateFormatter(private val pattern: String) : Formatter<Date> {

	override fun print(date: Date, locale: Locale)
			= getDateFormat(locale).format(date)

	@Throws(ParseException::class)
	override fun parse(formatted: String, locale: Locale)
			= getDateFormat(locale).parse(formatted)

	protected fun getDateFormat(locale: Locale): DateFormat {
		val dateFormat = SimpleDateFormat(this.pattern, locale)
		dateFormat.isLenient = false
		return dateFormat
	}
}
```

Đội ngũ Spring hoan nghênh các đóng góp `Formatter` từ cộng đồng. Xem [GitHub Issues](https://github.com/spring-projects/spring-framework/issues) để đóng góp.

<a id="format-CustomFormatAnnotations"></a>
## Định dạng dựa trên annotation (Annotation-driven Formatting)

Việc định dạng field có thể được cấu hình theo kiểu field hoặc theo annotation. Để gắn một annotation với một `Formatter`, hãy implement `AnnotationFormatterFactory`. Đoạn sau cho thấy định nghĩa interface `AnnotationFormatterFactory`:

```java
package org.springframework.format;

public interface AnnotationFormatterFactory<A extends Annotation> {

	Set<Class<?>> getFieldTypes();

	Printer<?> getPrinter(A annotation, Class<?> fieldType);

	Parser<?> getParser(A annotation, Class<?> fieldType);
}
```

Để tạo một implementation:

* Tham số hóa `A` là `annotationType` của field mà bạn muốn gắn logic định dạng — ví dụ `org.springframework.format.annotation.DateTimeFormat`.
* Cho `getFieldTypes()` trả về các kiểu field có thể dùng annotation đó.
* Cho `getPrinter()` trả về một `Printer` để in giá trị của field có annotation.
* Cho `getParser()` trả về một `Parser` để phân tích một `clientValue` cho field có annotation.

Implementation `AnnotationFormatterFactory` mẫu sau gắn annotation `@NumberFormat` với một formatter để cho phép chỉ định kiểu số hoặc pattern:

**Java**

```java
public final class NumberFormatAnnotationFormatterFactory
		implements AnnotationFormatterFactory<NumberFormat> {

	private static final Set<Class<?>> FIELD_TYPES = Set.of(Short.class,
			Integer.class, Long.class, Float.class, Double.class,
			BigDecimal.class, BigInteger.class);

	public Set<Class<?>> getFieldTypes() {
		return FIELD_TYPES;
	}

	public Printer<Number> getPrinter(NumberFormat annotation, Class<?> fieldType) {
		return configureFormatterFrom(annotation, fieldType);
	}

	public Parser<Number> getParser(NumberFormat annotation, Class<?> fieldType) {
		return configureFormatterFrom(annotation, fieldType);
	}

	private Formatter<Number> configureFormatterFrom(NumberFormat annotation, Class<?> fieldType) {
		if (!annotation.pattern().isEmpty()) {
			return new NumberStyleFormatter(annotation.pattern());
		}
		// else
		return switch(annotation.style()) {
			case Style.PERCENT -> new PercentStyleFormatter();
			case Style.CURRENCY -> new CurrencyStyleFormatter();
			default -> new NumberStyleFormatter();
		};
	}
}
```

**Kotlin**

```kotlin
class NumberFormatAnnotationFormatterFactory : AnnotationFormatterFactory<NumberFormat> {

	override fun getFieldTypes(): Set<Class<*>> {
		return setOf(Short::class.java, Int::class.java, Long::class.java, Float::class.java, Double::class.java, BigDecimal::class.java, BigInteger::class.java)
	}

	override fun getPrinter(annotation: NumberFormat, fieldType: Class<*>): Printer<Number> {
		return configureFormatterFrom(annotation, fieldType)
	}

	override fun getParser(annotation: NumberFormat, fieldType: Class<*>): Parser<Number> {
		return configureFormatterFrom(annotation, fieldType)
	}

	private fun configureFormatterFrom(annotation: NumberFormat, fieldType: Class<*>): Formatter<Number> {
		return if (annotation.pattern.isNotEmpty()) {
			NumberStyleFormatter(annotation.pattern)
		} else {
			val style = annotation.style
			when {
				style === NumberFormat.Style.PERCENT -> PercentStyleFormatter()
				style === NumberFormat.Style.CURRENCY -> CurrencyStyleFormatter()
				else -> NumberStyleFormatter()
			}
		}
	}
}
```

Để kích hoạt việc định dạng, bạn có thể gắn `@NumberFormat` cho các field, như ví dụ sau:

**Java**

```java
public class MyModel {

	@NumberFormat(style=Style.CURRENCY)
	private BigDecimal decimal;
}
```

**Kotlin**

```kotlin
class MyModel(
	@field:NumberFormat(style = Style.CURRENCY) private val decimal: BigDecimal
)
```

<a id="format-annotations-api"></a>
### API Format Annotation (Format Annotation API)

Một API annotation định dạng khả chuyển có trong package `org.springframework.format.annotation`. Bạn có thể dùng `@NumberFormat` để định dạng các field `Number` như `Double` và `Long`, `@DurationFormat` để định dạng các field `Duration` theo kiểu ISO-8601 và kiểu đơn giản hóa, và `@DateTimeFormat` để định dạng các field như `java.util.Date`, `java.util.Calendar` và `Long` (cho timestamp tính bằng mili giây) cũng như các kiểu `java.time` của JSR-310.

Ví dụ sau dùng `@DateTimeFormat` để định dạng một `java.util.Date` thành ngày ISO (yyyy-MM-dd):

**Java**

```java
public class MyModel {

	@DateTimeFormat(iso=ISO.DATE)
	private Date date;
}
```

**Kotlin**

```kotlin
class MyModel(
	@DateTimeFormat(iso=ISO.DATE) private val date: Date
)
```

Để biết thêm chi tiết, xem javadoc của [`@DateTimeFormat`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/format/annotation/DateTimeFormat.html), [`@DurationFormat`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/format/annotation/DurationFormat.html) và [`@NumberFormat`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/format/annotation/NumberFormat.html).

> **Cảnh báo (Warning)**
>
> Việc định dạng và phân tích theo kiểu (style-based) dựa vào các pattern nhạy cảm với locale, có thể thay đổi tùy theo Java runtime. Cụ thể, các ứng dụng dựa vào việc phân tích và định dạng ngày, giờ hoặc số có thể gặp thay đổi hành vi không tương thích khi chạy trên JDK 20 trở lên.
>
> Dùng định dạng chuẩn hóa ISO hoặc một pattern cụ thể do bạn kiểm soát cho phép phân tích và định dạng giá trị ngày, giờ và số một cách tin cậy, độc lập với hệ thống và locale.
>
> Với `@DateTimeFormat`, việc dùng các pattern dự phòng (fallback pattern) cũng có thể giúp giải quyết vấn đề tương thích.
>
> Để biết thêm chi tiết, xem trang [Date and Time Formatting with JDK 20 and higher](https://github.com/spring-projects/spring-framework/wiki/Date-and-Time-Formatting-with-JDK-20-and-higher) trên wiki của Spring Framework.

<a id="format-FormatterRegistry-SPI"></a>
## SPI `FormatterRegistry` (The `FormatterRegistry` SPI)

`FormatterRegistry` là một SPI để đăng ký formatter và converter. `FormattingConversionService` là một implementation của `FormatterRegistry` phù hợp với hầu hết môi trường. Bạn có thể cấu hình biến thể này làm Spring bean bằng code hoặc theo cách khai báo, ví dụ bằng `FormattingConversionServiceFactoryBean`. Vì implementation này cũng implement `ConversionService`, bạn có thể cấu hình trực tiếp nó để dùng với `DataBinder` của Spring và Spring Expression Language (SpEL).

Đoạn sau cho thấy SPI `FormatterRegistry`:

```java
package org.springframework.format;

public interface FormatterRegistry extends ConverterRegistry {

	void addPrinter(Printer<?> printer);

	void addParser(Parser<?> parser);

	void addFormatter(Formatter<?> formatter);

	void addFormatterForFieldType(Class<?> fieldType, Formatter<?> formatter);

	void addFormatterForFieldType(Class<?> fieldType, Printer<?> printer, Parser<?> parser);

	void addFormatterForFieldAnnotation(AnnotationFormatterFactory<? extends Annotation> annotationFormatterFactory);
}
```

Như đoạn trên cho thấy, bạn có thể đăng ký formatter theo kiểu field hoặc theo annotation.

SPI `FormatterRegistry` cho phép bạn cấu hình các quy tắc định dạng một cách tập trung, thay vì lặp lại cấu hình đó ở khắp các controller. Ví dụ, bạn có thể muốn buộc mọi field ngày tháng được định dạng theo một cách nhất định, hoặc các field có một annotation cụ thể được định dạng theo một cách nhất định. Với một `FormatterRegistry` dùng chung, bạn định nghĩa các quy tắc này một lần, và chúng được áp dụng bất cứ khi nào cần định dạng.

<a id="format-FormatterRegistrar-SPI"></a>
## SPI `FormatterRegistrar` (The `FormatterRegistrar` SPI)

`FormatterRegistrar` là một SPI để đăng ký formatter và converter thông qua FormatterRegistry. Đoạn sau cho thấy định nghĩa interface của nó:

```java
package org.springframework.format;

public interface FormatterRegistrar {

	void registerFormatters(FormatterRegistry registry);
}
```

Một `FormatterRegistrar` hữu ích khi đăng ký nhiều converter và formatter liên quan cho một nhóm định dạng cụ thể, như định dạng ngày tháng. Nó cũng hữu ích khi việc đăng ký theo cách khai báo là chưa đủ — ví dụ, khi một formatter cần được đánh chỉ mục dưới một kiểu field cụ thể khác với `<T>` của chính nó, hoặc khi đăng ký một cặp `Printer`/`Parser`. Phần tiếp theo cung cấp thêm thông tin về việc đăng ký converter và formatter.

<a id="format-configuring-formatting-mvc"></a>
## Cấu hình định dạng trong Spring MVC (Configuring Formatting in Spring MVC)

Xem [Conversion and Formatting](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-config/conversion.html) trong chương Spring MVC.
