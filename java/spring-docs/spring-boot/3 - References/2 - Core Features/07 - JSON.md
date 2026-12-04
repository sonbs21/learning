# JSON

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/json.html>

Spring Boot cung cấp tích hợp với các thư viện ánh xạ JSON (JSON mapping) sau:

- Jackson 3
- Jackson 2
- Gson
- JSON-B
- Kotlin Serialization

Jackson 3 là thư viện được ưu tiên và là mặc định.

Hỗ trợ cho Jackson 2 đã bị deprecated (không còn được khuyến khích) và sẽ bị loại bỏ trong một bản phát hành Spring Boot 4.x tương lai. Nó được cung cấp hoàn toàn chỉ để giúp việc chuyển đổi (migration) từ Jackson 2 sang Jackson 3 dễ dàng hơn, và không nên dựa vào nó về lâu dài.

## Jackson 3

Spring Boot cung cấp auto-configuration cho Jackson 3, và Jackson là một phần của `spring-boot-starter-json`. Khi Jackson có trên classpath, một bean [`JsonMapper`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/json/JsonMapper.html) sẽ được cấu hình tự động. Có sẵn một số configuration property để [tùy chỉnh cấu hình của `JsonMapper`](https://docs.spring.io/spring-boot/how-to/spring-mvc.html#howto.spring-mvc.customize-jackson-jsonmapper).

### Serializer và deserializer tùy chỉnh (Custom Serializers and Deserializers)

Nếu bạn dùng Jackson để serialize và deserialize dữ liệu JSON, bạn có thể muốn tự viết các class [`ValueSerializer`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/ValueSerializer.html) và [`ValueDeserializer`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/ValueDeserializer.html) của riêng mình. Serializer tùy chỉnh thường được [đăng ký với Jackson thông qua một module](https://github.com/FasterXML/jackson-docs/wiki/JacksonHowToCustomSerializers), nhưng Spring Boot cung cấp một cách thay thế là annotation [`@JacksonComponent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonComponent.html), giúp đăng ký trực tiếp các Spring Bean dễ dàng hơn.

Bạn có thể dùng annotation [`@JacksonComponent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonComponent.html) trực tiếp trên các implementation của [`ValueSerializer`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/ValueSerializer.html), [`ValueDeserializer`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/ValueDeserializer.html) hoặc [`KeyDeserializer`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/KeyDeserializer.html). Bạn cũng có thể dùng nó trên các class chứa serializer/deserializer dưới dạng inner class, như ví dụ sau:

**Java**

```java
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

import org.springframework.boot.jackson.JacksonComponent;

@JacksonComponent
public class MyJacksonComponent {

	public static class Serializer extends ValueSerializer<MyObject> {

		@Override
		public void serialize(MyObject value, JsonGenerator jgen, SerializationContext context) {
			jgen.writeStartObject();
			jgen.writeStringProperty("name", value.getName());
			jgen.writeNumberProperty("age", value.getAge());
			jgen.writeEndObject();
		}

	}

	public static class Deserializer extends ValueDeserializer<MyObject> {

		@Override
		public MyObject deserialize(JsonParser jsonParser, DeserializationContext ctxt) {
			JsonNode tree = jsonParser.readValueAsTree();
			String name = tree.get("name").stringValue();
			int age = tree.get("age").intValue();
			return new MyObject(name, age);
		}

	}

}
```

**Kotlin**

```kotlin
import tools.jackson.core.JsonGenerator
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JsonNode
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.ValueSerializer

import org.springframework.boot.jackson.JacksonComponent

@JacksonComponent
class MyJacksonComponent {

	class Serializer : ValueSerializer<MyObject>() {
		override fun serialize(value: MyObject, jgen: JsonGenerator, serializers: SerializationContext) {
			jgen.writeStartObject()
			jgen.writeStringProperty("name", value.name)
			jgen.writeNumberProperty("age", value.age)
			jgen.writeEndObject()
		}
	}

	class Deserializer : ValueDeserializer<MyObject>() {
		override fun deserialize(jsonParser: JsonParser, ctxt: DeserializationContext): MyObject {
			val tree = jsonParser.readValueAsTree<JsonNode>()
			val name = tree["name"].stringValue()
			val age = tree["age"].intValue()
			return MyObject(name, age)
		}
	}

}
```

Mọi bean [`@JacksonComponent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonComponent.html) trong [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/ApplicationContext.html) đều được tự động đăng ký với Jackson. Vì [`@JacksonComponent`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonComponent.html) được meta-annotate bằng [`@Component`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/stereotype/Component.html), các quy tắc component scanning thông thường được áp dụng.

Spring Boot cũng cung cấp các base class [`ObjectValueSerializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueSerializer.html) và [`ObjectValueDeserializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueDeserializer.html), là những lựa chọn thay thế hữu ích cho các phiên bản chuẩn của Jackson khi serialize object. Xem [`ObjectValueSerializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueSerializer.html) và [`ObjectValueDeserializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueDeserializer.html) trong tài liệu API để biết chi tiết.

Ví dụ trên có thể được viết lại dùng [`ObjectValueSerializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueSerializer.html) và [`ObjectValueDeserializer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/ObjectValueDeserializer.html) như sau:

**Java**

```java
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.boot.jackson.ObjectValueDeserializer;
import org.springframework.boot.jackson.ObjectValueSerializer;

@JacksonComponent
public class MyJacksonComponent {

	public static class Serializer extends ObjectValueSerializer<MyObject> {

		@Override
		protected void serializeObject(MyObject value, JsonGenerator jgen, SerializationContext context) {
			jgen.writeStringProperty("name", value.getName());
			jgen.writeNumberProperty("age", value.getAge());
		}

	}

	public static class Deserializer extends ObjectValueDeserializer<MyObject> {

		@Override
		protected MyObject deserializeObject(JsonParser jsonParser, DeserializationContext context, JsonNode tree) {
			String name = nullSafeValue(tree.get("name"), String.class);
			int age = nullSafeValue(tree.get("age"), Integer.class);
			return new MyObject(name, age);
		}

	}

}
```

**Kotlin**

```kotlin
import tools.jackson.core.JsonGenerator
import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JsonNode
import tools.jackson.databind.SerializationContext

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.boot.jackson.ObjectValueDeserializer
import org.springframework.boot.jackson.ObjectValueSerializer

@JacksonComponent
class MyJacksonComponent {

	class Serializer : ObjectValueSerializer<MyObject>() {
		override fun serializeObject(value: MyObject, jgen: JsonGenerator, context: SerializationContext) {
			jgen.writeStringProperty("name", value.name)
			jgen.writeNumberProperty("age", value.age)
		}
	}

	class Deserializer : ObjectValueDeserializer<MyObject>() {
		override fun deserializeObject(jsonParser: JsonParser, context: DeserializationContext,
				tree: JsonNode): MyObject {
			val name = nullSafeValue(tree["name"], String::class.java) ?: throw IllegalStateException("name is null")
			val age = nullSafeValue(tree["age"], Int::class.java) ?: throw IllegalStateException("age is null")
			return MyObject(name, age)
		}
	}

}
```

### Mixin (Mixins)

Jackson hỗ trợ mixin, có thể dùng để "trộn" (mix) thêm annotation vào những annotation đã được khai báo trên một class đích. Auto-configuration Jackson của Spring Boot sẽ quét các package của ứng dụng để tìm các class được đánh dấu [`@JacksonMixin`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonMixin.html) và đăng ký chúng với [`JsonMapper`](https://javadoc.io/doc/tools.jackson.core/jackson-databind/3.1.8/tools.jackson.databind/tools/jackson/databind/json/JsonMapper.html) được auto-configure. Việc đăng ký được thực hiện bởi [`JacksonMixinModule`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson/JacksonMixinModule.html) của Spring Boot.

## Jackson 2

Auto-configuration (đã deprecated) cho Jackson 2 được cung cấp bởi module `spring-boot-jackson2`. Khi module này có trên classpath, một bean [`ObjectMapper`](https://javadoc.io/doc/com.fasterxml.jackson.core/jackson-databind/2.21.8/com/fasterxml/jackson/databind/ObjectMapper.html) sẽ được cấu hình tự động. Có sẵn một số configuration property `spring.jackson2.*` để tùy chỉnh cấu hình. Để kiểm soát nhiều hơn, hãy định nghĩa một hoặc nhiều bean [`Jackson2ObjectMapperBuilderCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/jackson2/autoconfigure/Jackson2ObjectMapperBuilderCustomizer.html).

Khi có cả Jackson 3 lẫn Jackson 2, có thể dùng nhiều configuration property khác nhau để chỉ ra rằng Jackson 2 được ưu tiên:

- `spring.graphql.rsocket.preferred-json-mapper`
- `spring.http.codecs.preferred-json-mapper` (được dùng bởi Spring WebFlux và các HTTP client reactive)
- `spring.http.converters.preferred-json-mapper` (được dùng bởi Spring MVC và các HTTP client imperative)
- `spring.rsocket.preferred-mapper`
- `spring.websocket.messaging.preferred-json-mapper`

Trong mỗi trường hợp, hãy đặt property tương ứng thành `jackson2` để chỉ ra rằng Jackson 2 được ưu tiên.

## Gson

Spring Boot cung cấp auto-configuration cho Gson. Khi Gson có trên classpath, một bean [`Gson`](https://javadoc.io/doc/com.google.code.gson/gson/2.14.0/com/google/gson/Gson.html) sẽ được cấu hình tự động. Có sẵn một số configuration property `spring.gson.*` để tùy chỉnh cấu hình. Để kiểm soát nhiều hơn, có thể dùng một hoặc nhiều bean [`GsonBuilderCustomizer`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/gson/autoconfigure/GsonBuilderCustomizer.html).

## JSON-B

Spring Boot cung cấp auto-configuration cho JSON-B. Khi JSON-B API và một implementation có trên classpath, một bean [`Jsonb`](https://jakarta.ee/specifications/jsonb/3.0/apidocs/jakarta.json.bind/jakarta/json/bind/Jsonb.html) sẽ được cấu hình tự động. Implementation JSON-B được ưu tiên là Eclipse Yasson, đã có sẵn dependency management.

## Kotlin Serialization

Spring Boot cung cấp auto-configuration cho Kotlin Serialization. Khi `kotlinx-serialization-json` có trên classpath, một bean [Json](https://kotlinlang.org/api/kotlinx.serialization/kotlinx-serialization-json/kotlinx.serialization.json/-json/) sẽ được cấu hình tự động. Có sẵn một số configuration property `spring.kotlinx.serialization.json.*` để tùy chỉnh cấu hình.
