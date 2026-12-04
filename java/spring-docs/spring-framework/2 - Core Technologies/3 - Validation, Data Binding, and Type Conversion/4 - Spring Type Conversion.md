# Chuyển đổi kiểu trong Spring (Spring Type Conversion)

> Nguồn: [Spring Type Conversion](https://docs.spring.io/spring-framework/reference/core/validation/convert.html) (Spring Framework 7.1.0)

Package `core.convert` cung cấp một hệ thống chuyển đổi kiểu (type conversion) tổng quát. Hệ thống định nghĩa một SPI để implement logic chuyển đổi kiểu và một API để thực hiện chuyển đổi kiểu lúc runtime. Bên trong một Spring container, bạn có thể dùng hệ thống này thay cho các implementation `PropertyEditor` để chuyển các chuỗi giá trị bean property được đưa ra ngoài (externalized) sang kiểu property cần thiết. Bạn cũng có thể dùng API public này ở bất kỳ đâu trong ứng dụng cần chuyển đổi kiểu.

<a id="core-convert-Converter-API"></a>
## Converter SPI

SPI để implement logic chuyển đổi kiểu rất đơn giản và có kiểu chặt chẽ (strongly typed), như định nghĩa interface sau cho thấy:

```java
package org.springframework.core.convert.converter;

public interface Converter<S, T> {

	T convert(S source);
}
```

Để tạo converter của riêng bạn, hãy implement interface `Converter` và tham số hóa `S` là kiểu bạn chuyển từ đó và `T` là kiểu bạn chuyển sang. Bạn cũng có thể áp dụng trong suốt một converter như vậy nếu một collection hoặc mảng `S` cần được chuyển thành một mảng hoặc collection `T`, với điều kiện một converter ủy quyền cho mảng hoặc collection cũng đã được đăng ký (điều mà `DefaultConversionService` làm theo mặc định).

Với mỗi lời gọi `convert(S)`, đối số nguồn được đảm bảo không null. `Converter` của bạn có thể ném bất kỳ unchecked exception nào nếu chuyển đổi thất bại. Cụ thể, nó nên ném `IllegalArgumentException` để báo một giá trị nguồn không hợp lệ. Hãy cẩn thận đảm bảo implementation `Converter` của bạn là thread-safe.

Một số implementation converter được cung cấp sẵn trong package `core.convert.support` cho tiện. Chúng bao gồm các converter từ chuỗi sang số và các kiểu thông dụng khác. Đoạn sau cho thấy class `StringToInteger`, một implementation `Converter` điển hình:

```java
package org.springframework.core.convert.support;

final class StringToInteger implements Converter<String, Integer> {

	public Integer convert(String source) {
		return Integer.valueOf(source);
	}
}
```

<a id="core-convert-ConverterFactory-SPI"></a>
## Sử dụng `ConverterFactory`

Khi bạn cần tập trung logic chuyển đổi cho cả một phân cấp class (ví dụ, khi chuyển từ `String` sang các object `Enum`), bạn có thể implement `ConverterFactory`, như ví dụ sau:

```java
package org.springframework.core.convert.converter;

public interface ConverterFactory<S, R> {

	<T extends R> Converter<S, T> getConverter(Class<T> targetType);
}
```

Tham số hóa `S` là kiểu bạn chuyển từ đó và `R` là kiểu cơ sở xác định phạm vi các class bạn có thể chuyển sang. Sau đó implement `getConverter(Class<T>)`, trong đó `T` là một subclass của `R`.

Xét `StringToEnumConverterFactory` làm ví dụ:

```java
package org.springframework.core.convert.support;

final class StringToEnumConverterFactory implements ConverterFactory<String, Enum> {

	public <T extends Enum> Converter<String, T> getConverter(Class<T> targetType) {
		return new StringToEnumConverter(targetType);
	}

	private final class StringToEnumConverter<T extends Enum> implements Converter<String, T> {

		private Class<T> enumType;

		public StringToEnumConverter(Class<T> enumType) {
			this.enumType = enumType;
		}

		public T convert(String source) {
			return (T) Enum.valueOf(this.enumType, source.trim());
		}
	}
}
```

<a id="core-convert-GenericConverter-SPI"></a>
## Sử dụng `GenericConverter`

Khi bạn cần một implementation `Converter` phức tạp hơn, hãy cân nhắc dùng interface `GenericConverter`. Với chữ ký linh hoạt hơn nhưng kiểu kém chặt chẽ hơn `Converter`, một `GenericConverter` hỗ trợ chuyển đổi giữa nhiều kiểu nguồn và đích. Ngoài ra, `GenericConverter` được cung cấp các type descriptor của nguồn và đích mà bạn có thể dùng khi implement logic chuyển đổi. Các type descriptor như vậy cho phép việc chuyển đổi kiểu được điều khiển bởi một annotation trên nguồn của descriptor (như một field hoặc method) hoặc bởi thông tin generic khai báo trong chữ ký field, chữ ký method, v.v. Đoạn sau cho thấy định nghĩa interface `GenericConverter`:

```java
package org.springframework.core.convert.converter;

public interface GenericConverter {

	public Set<ConvertiblePair> getConvertibleTypes();

	Object convert(Object source, TypeDescriptor sourceType, TypeDescriptor targetType);
}
```

Để implement một `GenericConverter`, hãy cho `getConvertibleTypes()` trả về các cặp kiểu nguồn → đích được hỗ trợ. Sau đó implement `convert(Object, TypeDescriptor, TypeDescriptor)` để chứa logic chuyển đổi. `TypeDescriptor` nguồn cho phép truy cập field hoặc method nguồn chứa giá trị đang được chuyển đổi. `TypeDescriptor` đích cho phép truy cập field hoặc method đích nơi giá trị đã chuyển đổi sẽ được đặt vào.

Một ví dụ tốt về `GenericConverter` là converter chuyển đổi giữa mảng Java và collection. Một `ArrayToCollectionConverter` như vậy xem xét (introspect) field hoặc method khai báo kiểu collection đích để phân giải kiểu phần tử của collection. Điều này cho phép mỗi phần tử trong mảng nguồn được chuyển sang kiểu phần tử collection trước khi collection được đặt vào field đích hoặc truyền cho method hay constructor đích.

> **Ghi chú (Note)**
>
> Vì `GenericConverter` là một SPI interface phức tạp hơn, bạn chỉ nên dùng nó khi cần. Hãy ưu tiên `Converter` hoặc `ConverterFactory` cho các nhu cầu chuyển đổi kiểu cơ bản.

<a id="core-convert-ConditionalGenericConverter-SPI"></a>
### Sử dụng `ConditionalGenericConverter`

Đôi khi, bạn muốn một `Converter` chỉ chạy nếu một điều kiện cụ thể đúng. Ví dụ, bạn có thể muốn chỉ chạy một `Converter` nếu có một annotation cụ thể trên field hoặc method đích, hoặc bạn có thể muốn chỉ chạy một `Converter` nếu một method cụ thể (như method `static valueOf`) được định nghĩa trên kiểu đích. `ConditionalGenericConverter` là hợp của các interface `GenericConverter` và `ConditionalConverter`, cho phép bạn định nghĩa các tiêu chí khớp tùy chỉnh như vậy:

```java
public interface ConditionalConverter {

	boolean matches(TypeDescriptor sourceType, TypeDescriptor targetType);
}

public interface ConditionalGenericConverter extends GenericConverter, ConditionalConverter {
}
```

Một ví dụ tốt về `ConditionalGenericConverter` là một `IdToEntityConverter` chuyển đổi giữa định danh của một persistent entity và một tham chiếu entity. Một `IdToEntityConverter` như vậy có thể chỉ khớp nếu kiểu entity đích khai báo một static finder method (ví dụ, `findAccount(Long)`). Bạn có thể thực hiện việc kiểm tra finder method như vậy trong implementation của `matches(TypeDescriptor, TypeDescriptor)`.

<a id="core-convert-ConversionService-API"></a>
## API `ConversionService` (The `ConversionService` API)

`ConversionService` định nghĩa một API thống nhất để thực thi logic chuyển đổi kiểu lúc runtime. Các converter thường được chạy phía sau facade interface sau:

```java
package org.springframework.core.convert;

public interface ConversionService {

	boolean canConvert(Class<?> sourceType, Class<?> targetType);

	<T> T convert(Object source, Class<T> targetType);

	boolean canConvert(TypeDescriptor sourceType, TypeDescriptor targetType);

	Object convert(Object source, TypeDescriptor sourceType, TypeDescriptor targetType);
}
```

Hầu hết các implementation `ConversionService` cũng implement `ConverterRegistry`, cung cấp một SPI để đăng ký converter. Bên trong, một implementation `ConversionService` ủy quyền cho các converter đã đăng ký để thực hiện logic chuyển đổi kiểu.

Một implementation `ConversionService` mạnh mẽ được cung cấp trong package `core.convert.support`. `GenericConversionService` là implementation đa dụng, phù hợp dùng trong hầu hết môi trường. `ConversionServiceFactory` cung cấp một factory tiện lợi để tạo các cấu hình `ConversionService` thông dụng.

<a id="core-convert-Spring-config"></a>
## Cấu hình một `ConversionService` (Configuring a `ConversionService`)

`ConversionService` là một object không trạng thái (stateless), được thiết kế để khởi tạo khi ứng dụng khởi động rồi được chia sẻ giữa nhiều thread. Trong một ứng dụng Spring, bạn thường cấu hình một instance `ConversionService` cho mỗi Spring container (hoặc `ApplicationContext`). Spring nhận `ConversionService` đó và dùng nó bất cứ khi nào framework cần thực hiện chuyển đổi kiểu. Bạn cũng có thể tiêm `ConversionService` này vào bất kỳ bean nào của bạn và gọi trực tiếp.

> **Ghi chú (Note)**
>
> Nếu không có `ConversionService` nào được đăng ký với Spring, hệ thống dựa trên `PropertyEditor` ban đầu sẽ được dùng.

Để đăng ký một `ConversionService` mặc định với Spring, hãy thêm bean definition sau với `id` là `conversionService`:

```xml
<bean id="conversionService"
	class="org.springframework.context.support.ConversionServiceFactoryBean"/>
```

Một `ConversionService` mặc định có thể chuyển đổi giữa chuỗi, số, enum, collection, map và các kiểu thông dụng khác. Để bổ sung hoặc ghi đè các converter mặc định bằng converter tùy chỉnh của riêng bạn, hãy đặt property `converters`. Các giá trị property có thể implement bất kỳ interface nào trong `Converter`, `ConverterFactory` hoặc `GenericConverter`.

```xml
<bean id="conversionService"
		class="org.springframework.context.support.ConversionServiceFactoryBean">
	<property name="converters">
		<set>
			<bean class="example.MyCustomConverter"/>
		</set>
	</property>
</bean>
```

Việc dùng `ConversionService` trong một ứng dụng Spring MVC cũng phổ biến. Xem [Conversion and Formatting](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-config/conversion.html) trong chương Spring MVC.

Trong một số tình huống, bạn có thể muốn áp dụng định dạng (formatting) trong lúc chuyển đổi. Xem [SPI `FormatterRegistry`](https://docs.spring.io/spring-framework/reference/core/validation/format.html#format-FormatterRegistry-SPI) để biết chi tiết về cách dùng `FormattingConversionServiceFactoryBean`.

<a id="core-convert-programmatic-usage"></a>
## Sử dụng `ConversionService` bằng code (Using a `ConversionService` Programmatically)

Để làm việc với một instance `ConversionService` bằng code, bạn có thể tiêm tham chiếu tới nó như với mọi bean khác. Ví dụ sau cho thấy cách làm:

**Java**

```java
@Service
public class MyService {

	private final ConversionService conversionService;

	public MyService(ConversionService conversionService) {
		this.conversionService = conversionService;
	}

	public void doIt() {
		this.conversionService.convert(...)
	}
}
```

**Kotlin**

```kotlin
@Service
class MyService(private val conversionService: ConversionService) {

	fun doIt() {
		conversionService.convert(...)
	}
}
```

Với hầu hết các trường hợp, bạn có thể dùng method `convert` có chỉ định `targetType`, nhưng nó không hoạt động với các kiểu phức tạp hơn, như một collection có phần tử được tham số hóa. Ví dụ, nếu bạn muốn chuyển một `List` `Integer` thành một `List` `String` bằng code, bạn cần cung cấp định nghĩa chính thức của kiểu nguồn và kiểu đích.

May mắn thay, `TypeDescriptor` cung cấp nhiều tùy chọn giúp việc này trở nên đơn giản, như ví dụ sau:

**Java**

```java
DefaultConversionService cs = new DefaultConversionService();

List<Integer> input = ...
cs.convert(input,
	TypeDescriptor.collection(List.class, TypeDescriptor.valueOf(Integer.class)), (1)
	TypeDescriptor.collection(List.class, TypeDescriptor.valueOf(String.class))); (2)
```

1. Type descriptor của `List<Integer>`
2. Type descriptor của `List<String>`

**Kotlin**

```kotlin
val cs = DefaultConversionService()

val input: List<Integer> = ...
cs.convert(input,
	TypeDescriptor.collection(List::class.java, TypeDescriptor.valueOf(Integer::class.java)), (1)
	TypeDescriptor.collection(List::class.java, TypeDescriptor.valueOf(String::class.java))) (2)
```

1. Type descriptor của `List<Integer>`
2. Type descriptor của `List<String>`

Lưu ý rằng `DefaultConversionService` tự động đăng ký các converter phù hợp với hầu hết môi trường. Chúng bao gồm converter cho collection, converter cho kiểu vô hướng (scalar), và các converter cơ bản từ `Object` sang `String`. Bạn có thể đăng ký cùng các converter đó với bất kỳ `ConverterRegistry` nào bằng method static `addDefaultConverters` trên class `DefaultConversionService`.

Converter cho các kiểu giá trị được tái sử dụng cho mảng và collection, nên không cần tạo converter riêng để chuyển từ một `Collection` `S` sang một `Collection` `T`, giả sử cách xử lý collection chuẩn là phù hợp.
