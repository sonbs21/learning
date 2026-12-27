# Cấu hình giá trị ngẫu nhiên (Configuring Random Values)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.random-values>

[`RandomValuePropertySource`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/env/RandomValuePropertySource.html) hữu ích để inject các giá trị ngẫu nhiên (ví dụ vào secret hoặc test case). Nó có thể sinh ra số nguyên (integer), long, uuid hoặc string, như ví dụ sau:

**Properties**

```properties
my.secret=${random.value}
my.number=${random.int}
my.bignumber=${random.long}
my.uuid=${random.uuid}
my.number-less-than-ten=${random.int(10)}
my.number-in-range=${random.int[1024,65536]}
```

**YAML**

```yaml
my:
  secret: "${random.value}"
  number: "${random.int}"
  bignumber: "${random.long}"
  uuid: "${random.uuid}"
  number-less-than-ten: "${random.int(10)}"
  number-in-range: "${random.int[1024,65536]}"
```

Cú pháp `random.int*` là `OPEN value (,max) CLOSE`, trong đó `OPEN,CLOSE` là ký tự bất kỳ, còn `value,max` là số nguyên. Nếu có `max`, thì `value` là giá trị nhỏ nhất và `max` là giá trị lớn nhất (không bao gồm `max`).
