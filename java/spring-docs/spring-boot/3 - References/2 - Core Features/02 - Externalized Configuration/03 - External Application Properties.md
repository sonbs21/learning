# Application properties bên ngoài (External Application Properties)

> Nguồn: <https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files>

Spring Boot sẽ tự động tìm và load các file `application.properties` và `application.yaml` từ các vị trí sau khi ứng dụng khởi động:

1. Từ classpath
   1. Thư mục gốc của classpath
   2. Package `/config` trên classpath
2. Từ thư mục hiện tại
   1. Thư mục hiện tại
   2. Thư mục con `config/` trong thư mục hiện tại
   3. Các thư mục con trực tiếp của thư mục con `config/`

Danh sách được sắp xếp theo độ ưu tiên (giá trị từ các mục ở dưới sẽ ghi đè các mục ở trên). Các document từ những file được load sẽ được thêm vào Spring [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) dưới dạng các instance [`PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/PropertySource.html).

Nếu bạn không thích dùng `application` làm tên file cấu hình, bạn có thể đổi sang tên file khác bằng cách chỉ định environment property `spring.config.name`. Ví dụ, để tìm các file `myproject.properties` và `myproject.yaml`, bạn có thể chạy ứng dụng như sau:

```shell
$ java -jar myproject.jar --spring.config.name=myproject
```

Bạn cũng có thể chỉ rõ một vị trí cụ thể bằng environment property `spring.config.location`. Property này nhận một danh sách gồm một hoặc nhiều vị trí cần kiểm tra, phân tách bằng dấu phẩy.

Ví dụ sau cho thấy cách chỉ định hai file riêng biệt:

```shell
$ java -jar myproject.jar --spring.config.location=\
	optional:classpath:/default.properties,\
	optional:classpath:/override.properties
```

> **TIP:** Dùng tiền tố `optional:` nếu [các vị trí đó là tùy chọn](#các-vị-trí-tùy-chọn-optional-locations) và bạn không quan tâm việc chúng có tồn tại hay không.

> **WARNING:** `spring.config.name`, `spring.config.location` và `spring.config.additional-location` được dùng từ rất sớm để xác định những file nào cần được load. Chúng phải được định nghĩa dưới dạng environment property (thường là biến môi trường của hệ điều hành, system property, hoặc tham số dòng lệnh).

Nếu `spring.config.location` chứa thư mục (chứ không phải file), các thư mục đó nên kết thúc bằng `/`. Lúc chạy, chúng sẽ được nối thêm các tên được sinh ra từ `spring.config.name` trước khi được load. Các file được chỉ định trong `spring.config.location` thì được import trực tiếp.

> **NOTE:** Cả giá trị vị trí dạng thư mục lẫn dạng file đều được mở rộng để kiểm tra thêm [các file theo profile](#các-file-theo-profile-profile-specific-files). Ví dụ, nếu bạn có `spring.config.location` là `classpath:myconfig.properties`, bạn cũng sẽ thấy các file `classpath:myconfig-<profile>.properties` tương ứng được load.

Trong hầu hết trường hợp, mỗi mục `spring.config.location` bạn thêm vào sẽ tham chiếu tới một file hoặc một thư mục duy nhất. Các vị trí được xử lý theo thứ tự được định nghĩa, và vị trí đứng sau có thể ghi đè giá trị của vị trí đứng trước.

Nếu bạn có một thiết lập vị trí phức tạp và dùng các file cấu hình theo profile, bạn có thể cần cung cấp thêm gợi ý để Spring Boot biết chúng nên được nhóm như thế nào. Một location group (nhóm vị trí) là tập hợp các vị trí được xét ở cùng một cấp. Ví dụ, bạn có thể muốn nhóm tất cả vị trí trên classpath, rồi đến tất cả vị trí bên ngoài. Các mục trong một location group nên được phân tách bằng `;`. Xem ví dụ trong mục [Profile Specific Files](#các-file-theo-profile-profile-specific-files) để biết thêm chi tiết.

Các vị trí được cấu hình bằng `spring.config.location` sẽ thay thế các vị trí mặc định. Ví dụ, nếu `spring.config.location` được cấu hình với giá trị `optional:classpath:/custom-config/,optional:file:./custom-config/`, tập vị trí đầy đủ được xét là:

1. `optional:classpath:custom-config/`
2. `optional:file:./custom-config/`

Nếu bạn muốn thêm vị trí, thay vì thay thế chúng, bạn có thể dùng `spring.config.additional-location`. Property được load từ các vị trí bổ sung có thể ghi đè property ở các vị trí mặc định. Ví dụ, nếu `spring.config.additional-location` được cấu hình với giá trị `optional:classpath:/custom-config/,optional:file:./custom-config/`, tập vị trí đầy đủ được xét là:

1. `optional:classpath:/;optional:classpath:/config/`
2. `optional:file:./;optional:file:./config/;optional:file:./config/*/`
3. `optional:classpath:custom-config/`
4. `optional:file:./custom-config/`

Thứ tự tìm kiếm này cho phép bạn chỉ định giá trị mặc định trong một file cấu hình, rồi ghi đè có chọn lọc các giá trị đó trong một file khác. Bạn có thể cung cấp giá trị mặc định cho ứng dụng trong `application.properties` (hoặc bất kỳ tên gốc nào khác bạn chọn bằng `spring.config.name`) ở một trong các vị trí mặc định. Những giá trị mặc định này sau đó có thể được ghi đè lúc chạy bằng một file khác nằm ở một trong các vị trí tùy chỉnh.

## Các vị trí tùy chọn (Optional Locations)

Mặc định, khi một vị trí config data được chỉ định không tồn tại, Spring Boot sẽ ném ra [`ConfigDataLocationNotFoundException`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/config/ConfigDataLocationNotFoundException.html) và ứng dụng sẽ không khởi động.

Nếu bạn muốn chỉ định một vị trí nhưng không quan tâm việc nó có luôn tồn tại hay không, bạn có thể dùng tiền tố `optional:`. Bạn có thể dùng tiền tố này với các property `spring.config.location` và `spring.config.additional-location`, cũng như với các khai báo [`spring.config.import`](#import-thêm-dữ-liệu-importing-additional-data).

Ví dụ, giá trị `spring.config.import` là `optional:file:./myconfig.properties` cho phép ứng dụng khởi động, kể cả khi thiếu file `myconfig.properties`.

Nếu bạn muốn bỏ qua mọi lỗi [`ConfigDataLocationNotFoundException`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/config/ConfigDataLocationNotFoundException.html) và luôn tiếp tục khởi động ứng dụng, bạn có thể dùng property `spring.config.on-not-found`. Đặt giá trị thành `ignore` bằng `SpringApplication.setDefaultProperties(…)` hoặc bằng một biến system/environment.

## Vị trí dùng wildcard (Wildcard Locations)

Nếu một vị trí file cấu hình chứa ký tự `*` ở đoạn cuối của đường dẫn, nó được coi là một wildcard location. Wildcard được mở rộng khi cấu hình được load, để các thư mục con trực tiếp cũng được kiểm tra. Wildcard location đặc biệt hữu ích trong môi trường như Kubernetes, khi có nhiều nguồn config property.

Ví dụ, nếu bạn có một ít cấu hình Redis và một ít cấu hình MySQL, bạn có thể muốn tách riêng hai phần cấu hình đó, nhưng vẫn yêu cầu cả hai phải có mặt trong một file `application.properties`. Điều này có thể dẫn đến hai file `application.properties` riêng biệt được mount ở các vị trí khác nhau, như `/config/redis/application.properties` và `/config/mysql/application.properties`. Trong trường hợp đó, dùng wildcard location `config/*/` sẽ khiến cả hai file đều được xử lý.

Mặc định, Spring Boot có `config/*/` trong các vị trí tìm kiếm mặc định. Điều này có nghĩa là mọi thư mục con của thư mục `/config` bên ngoài jar đều sẽ được tìm.

Bạn có thể tự dùng wildcard location với các property `spring.config.location` và `spring.config.additional-location`.

> **NOTE:** Một wildcard location chỉ được chứa đúng một `*` và phải kết thúc bằng `*/` đối với vị trí tìm kiếm là thư mục, hoặc `*/<filename>` đối với vị trí tìm kiếm là file. Các vị trí có wildcard được sắp xếp theo thứ tự bảng chữ cái dựa trên đường dẫn tuyệt đối của tên file.

> **TIP:** Wildcard location chỉ hoạt động với thư mục bên ngoài. Bạn không thể dùng wildcard trong một vị trí `classpath:`.

## Các file theo profile (Profile Specific Files)

Ngoài các file property `application`, Spring Boot cũng sẽ cố gắng load các file theo profile với quy ước đặt tên `application-{profile}`. Ví dụ, nếu ứng dụng của bạn kích hoạt một profile tên `prod` và dùng file YAML, thì cả `application.yaml` lẫn `application-prod.yaml` đều sẽ được xét.

Property theo profile được load từ cùng các vị trí với `application.properties` chuẩn, và file theo profile luôn ghi đè file không theo profile. Nếu có nhiều profile được chỉ định, chiến lược "cái sau thắng" (last-wins) được áp dụng. Ví dụ, nếu các profile `prod,live` được chỉ định bằng property `spring.profiles.active`, các giá trị trong `application-prod.properties` có thể bị ghi đè bởi các giá trị trong `application-live.properties`.

> **NOTE:** Chiến lược last-wins áp dụng ở cấp [location group](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.files.location-groups). Một `spring.config.location` là `classpath:/cfg/,classpath:/ext/` sẽ không có cùng quy tắc ghi đè với `classpath:/cfg/;classpath:/ext/`.
>
> Ví dụ, tiếp tục ví dụ `prod,live` ở trên, ta có thể có các file sau:
>
> ```
> /cfg
>   application-live.properties
> /ext
>   application-live.properties
>   application-prod.properties
> ```
>
> Khi `spring.config.location` là `classpath:/cfg/,classpath:/ext/`, ta xử lý tất cả file trong `/cfg` trước tất cả file trong `/ext`:
>
> 1. `/cfg/application-live.properties`
> 2. `/ext/application-prod.properties`
> 3. `/ext/application-live.properties`
>
> Khi thay vào đó là `classpath:/cfg/;classpath:/ext/` (với dấu phân cách `;`), ta xử lý `/cfg` và `/ext` ở cùng một cấp:
>
> 1. `/ext/application-prod.properties`
> 2. `/cfg/application-live.properties`
> 3. `/ext/application-live.properties`

[`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) có một tập các default profile (mặc định là `[default]`), được dùng khi không có profile nào được active. Nói cách khác, nếu không có profile nào được kích hoạt rõ ràng, thì các property từ `application-default` sẽ được xét.

> **NOTE:** File properties chỉ được load đúng một lần. Nếu bạn đã [import](#import-thêm-dữ-liệu-importing-additional-data) trực tiếp một file property theo profile thì nó sẽ không được import lần thứ hai.

## Import thêm dữ liệu (Importing Additional Data)

Application properties có thể import thêm config data từ các vị trí khác bằng property `spring.config.import`. Các import được xử lý ngay khi được phát hiện, và được coi như các document bổ sung được chèn ngay bên dưới document khai báo import đó.

Ví dụ, bạn có thể có nội dung sau trong file `application.properties` trên classpath:

**Properties**

```properties
spring.application.name=myapp
spring.config.import=optional:file:./dev.properties
```

**YAML**

```yaml
spring:
  application:
    name: "myapp"
  config:
    import: "optional:file:./dev.properties"
```

Việc này sẽ kích hoạt import file `dev.properties` trong thư mục hiện tại (nếu file đó tồn tại). Giá trị từ `dev.properties` được import sẽ được ưu tiên hơn file đã kích hoạt việc import. Trong ví dụ trên, `dev.properties` có thể định nghĩa lại `spring.application.name` thành một giá trị khác.

> **NOTE:** Một import chỉ được import đúng một lần, bất kể nó được khai báo bao nhiêu lần.

Mặc định, file properties được import bằng charset ISO-8859-1. Để thay đổi điều đó, bạn có thể dùng thuộc tính encoding:

**Properties**

```properties
spring.config.import=classpath:import.properties[encoding=utf-8]
```

**YAML**

```yaml
spring:
  config:
    import: "classpath:import.properties[encoding=utf-8]"
```

Bây giờ file `import.properties` sẽ được đọc với encoding UTF-8.

### Sử dụng vị trí "cố định" và "tương đối theo import" (Using "Fixed" and "Import Relative" Locations)

Import có thể được chỉ định dưới dạng vị trí *cố định* (fixed) hoặc *tương đối theo import* (import relative). Một vị trí cố định luôn resolve tới cùng một resource bên dưới, bất kể property `spring.config.import` được khai báo ở đâu. Một vị trí tương đối theo import thì được resolve tương đối so với file khai báo property `spring.config.import`.

Một vị trí bắt đầu bằng dấu gạch chéo (`/`) hoặc một tiền tố kiểu URL (`file:`, `classpath:`, v.v.) được coi là cố định. Mọi vị trí khác được coi là tương đối theo import.

> **NOTE:** Tiền tố `optional:` không được tính đến khi xác định một vị trí là cố định hay tương đối theo import.

Ví dụ, giả sử ta có một thư mục `/demo` chứa file `application.jar`. Ta có thể thêm file `/demo/application.properties` với nội dung sau:

```properties
spring.config.import=optional:core/core.properties
```

Đây là một vị trí tương đối theo import, nên nó sẽ cố gắng load file `/demo/core/core.properties` nếu file đó tồn tại.

Nếu `/demo/core/core.properties` có nội dung sau:

```properties
spring.config.import=optional:extra/extra.properties
```

Nó sẽ cố gắng load `/demo/core/extra/extra.properties`. `optional:extra/extra.properties` là tương đối so với `/demo/core/core.properties`, nên thư mục đầy đủ là `/demo/core/` + `extra/extra.properties`.

### Thứ tự property (Property Ordering)

Thứ tự định nghĩa một import bên trong một document của file properties/yaml không quan trọng. Ví dụ, hai ví dụ dưới đây cho cùng một kết quả:

**Properties**

```properties
spring.config.import=my.properties
my.property=value
```

**YAML**

```yaml
spring:
  config:
    import: "my.properties"
my:
  property: "value"
```

**Properties**

```properties
my.property=value
spring.config.import=my.properties
```

**YAML**

```yaml
my:
  property: "value"
spring:
  config:
    import: "my.properties"
```

Trong cả hai ví dụ trên, giá trị từ file `my.properties` sẽ được ưu tiên hơn file đã kích hoạt việc import nó.

Có thể chỉ định nhiều vị trí dưới một key `spring.config.import` duy nhất. Các vị trí sẽ được xử lý theo thứ tự được định nghĩa, import đứng sau được ưu tiên hơn.

> **NOTE:** Khi phù hợp, [các biến thể theo profile](#các-file-theo-profile-profile-specific-files) cũng được xét để import. Ví dụ trên sẽ import cả `my.properties` lẫn mọi biến thể `my-<profile>.properties`.

> **TIP:** Spring Boot có một API dạng plug-in cho phép hỗ trợ nhiều kiểu địa chỉ vị trí khác nhau. Mặc định bạn có thể import Java Properties, YAML và [configuration tree](#sử-dụng-configuration-tree-using-configuration-trees).
>
> Các jar bên thứ ba có thể hỗ trợ thêm các công nghệ khác (không yêu cầu file phải nằm ở local). Ví dụ, bạn có thể hình dung config data đến từ các kho lưu trữ bên ngoài như Consul, Apache ZooKeeper hoặc Netflix Archaius.
>
> Nếu bạn muốn hỗ trợ các vị trí của riêng mình, hãy xem các class [`ConfigDataLocationResolver`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/config/ConfigDataLocationResolver.html) và [`ConfigDataLoader`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/config/ConfigDataLoader.html) trong package `org.springframework.boot.context.config`.

## Import file không có phần mở rộng (Importing Extensionless Files)

Một số nền tảng cloud không thể thêm phần mở rộng (extension) cho các file được mount qua volume. Để import các file không có phần mở rộng này, bạn cần gợi ý cho Spring Boot để nó biết cách load chúng. Bạn có thể làm vậy bằng cách đặt gợi ý phần mở rộng trong dấu ngoặc vuông.

Ví dụ, giả sử bạn có file `/etc/config/myconfig` và muốn import nó dưới dạng yaml. Bạn có thể import nó từ `application.properties` như sau:

**Properties**

```properties
spring.config.import=file:/etc/config/myconfig[.yaml]
```

**YAML**

```yaml
spring:
  config:
    import: "file:/etc/config/myconfig[.yaml]"
```

Đây là cách viết tắt của:

**Properties**

```properties
spring.config.import=file:/etc/config/myconfig[extension=.yaml]
```

**YAML**

```yaml
spring:
  config:
    import: "file:/etc/config/myconfig[extension=.yaml]"
```

## Thuộc tính của file (File attributes)

Configuration property `spring.config.import` hỗ trợ các thuộc tính file, như đã thấy khi chỉ định [encoding](#import-thêm-dữ-liệu-importing-additional-data) hoặc [extension](#import-file-không-có-phần-mở-rộng-importing-extensionless-files).

Nếu bạn cần chỉ định nhiều thuộc tính, bạn có thể dùng cú pháp sau:

**Properties**

```properties
spring.config.import=file:/etc/config/myconfig[extension=.yaml][encoding=utf-8]
```

**YAML**

```yaml
spring:
  config:
    import: "file:/etc/config/myconfig[extension=.yaml][encoding=utf-8]"
```

> **NOTE:** Thuộc tính file phải được chỉ định ở cuối vị trí. Dấu ngoặc vuông ở bất kỳ chỗ nào khác được coi là một phần của đường dẫn. Ví dụ, `file:/etc/config[prod]/myconfig[.yaml]` sẽ import `/etc/config[prod]/myconfig` dưới dạng yaml.

## Sử dụng biến môi trường (Using Environment Variables)

Khi chạy ứng dụng trên một nền tảng cloud (như Kubernetes), bạn thường cần đọc các giá trị cấu hình do nền tảng cung cấp. Bạn có thể dùng biến môi trường cho mục đích này, hoặc dùng [configuration tree](#sử-dụng-configuration-tree-using-configuration-trees).

Bạn thậm chí có thể lưu toàn bộ cấu hình ở định dạng properties hoặc yaml trong các biến môi trường (nhiều dòng) và load chúng bằng tiền tố `env:`. Giả sử có một biến môi trường tên `MY_CONFIGURATION` với nội dung sau:

```properties
my.name=Service1
my.cluster=Cluster1
```

Dùng tiền tố `env:`, có thể import mọi property từ biến này:

**Properties**

```properties
spring.config.import=env:MY_CONFIGURATION
```

**YAML**

```yaml
spring:
  config:
    import: "env:MY_CONFIGURATION"
```

> **TIP:** Tính năng này cũng hỗ trợ [chỉ định phần mở rộng](#import-file-không-có-phần-mở-rộng-importing-extensionless-files). Phần mở rộng mặc định là `.properties`.

## Sử dụng configuration tree (Using Configuration Trees)

Lưu giá trị cấu hình trong biến môi trường có những nhược điểm, đặc biệt nếu giá trị đó cần được giữ bí mật.

Thay cho biến môi trường, nhiều nền tảng cloud hiện nay cho phép bạn ánh xạ cấu hình vào các data volume được mount. Ví dụ, Kubernetes có thể mount qua volume cả [`ConfigMaps`](https://kubernetes.io/docs/tasks/configure-pod-container/configure-pod-configmap/#populate-a-volume-with-data-stored-in-a-configmap) lẫn [`Secrets`](https://kubernetes.io/docs/concepts/configuration/secret/#using-secrets-as-files-from-a-pod).

Có hai kiểu mount volume phổ biến có thể dùng:

1. Một file duy nhất chứa toàn bộ tập property (thường được viết bằng YAML).
2. Nhiều file được ghi vào một cây thư mục, trong đó tên file trở thành 'key' và nội dung file trở thành 'value'.

Với trường hợp thứ nhất, bạn có thể import trực tiếp file YAML hoặc Properties bằng `spring.config.import` như đã mô tả [ở trên](#import-thêm-dữ-liệu-importing-additional-data). Với trường hợp thứ hai, bạn cần dùng tiền tố `configtree:` để Spring Boot biết rằng nó cần expose tất cả các file dưới dạng property.

Ví dụ, hãy hình dung Kubernetes đã mount volume sau:

```
etc/
  config/
    myapp/
      username
      password
```

Nội dung file `username` sẽ là một giá trị cấu hình, còn nội dung của `password` sẽ là một secret.

Để import các property này, bạn có thể thêm nội dung sau vào file `application.properties` hoặc `application.yaml`:

**Properties**

```properties
spring.config.import=optional:configtree:/etc/config/
```

**YAML**

```yaml
spring:
  config:
    import: "optional:configtree:/etc/config/"
```

Sau đó bạn có thể truy cập hoặc inject các property `myapp.username` và `myapp.password` từ [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) theo cách thông thường.

> **TIP:** Tên của các thư mục và file bên dưới config tree tạo thành tên property. Trong ví dụ trên, để truy cập các property dưới tên `username` và `password`, bạn có thể đặt `spring.config.import` thành `optional:configtree:/etc/config/myapp`.

> **NOTE:** Tên file có dấu chấm cũng được ánh xạ đúng. Ví dụ, trong ví dụ trên, một file tên `myapp.username` trong `/etc/config` sẽ tạo ra property `myapp.username` trong [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html).

> **TIP:** Giá trị của configuration tree có thể được bind vào cả kiểu [`String`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html) lẫn `byte[]`, tùy vào nội dung mong đợi.

Nếu bạn có nhiều config tree cần import từ cùng một thư mục cha, bạn có thể dùng cách viết tắt wildcard. Bất kỳ vị trí `configtree:` nào kết thúc bằng `/*/` sẽ import tất cả các thư mục con trực tiếp dưới dạng config tree. Giống như import không dùng wildcard, tên của các thư mục và file bên dưới mỗi config tree tạo thành tên property.

Ví dụ, với volume sau:

```
etc/
  config/
    dbconfig/
      db/
        username
        password
    mqconfig/
      mq/
        username
        password
```

Bạn có thể dùng `configtree:/etc/config/*/` làm vị trí import:

**Properties**

```properties
spring.config.import=optional:configtree:/etc/config/*/
```

**YAML**

```yaml
spring:
  config:
    import: "optional:configtree:/etc/config/*/"
```

Việc này sẽ thêm các property `db.username`, `db.password`, `mq.username` và `mq.password`.

> **NOTE:** Các thư mục được load bằng wildcard được sắp xếp theo thứ tự bảng chữ cái. Nếu bạn cần một thứ tự khác, bạn nên liệt kê mỗi vị trí thành một import riêng.

Configuration tree cũng có thể được dùng cho Docker secret. Khi một Docker swarm service được cấp quyền truy cập một secret, secret đó sẽ được mount vào container. Ví dụ, nếu một secret tên `db.password` được mount tại vị trí `/run/secrets/`, bạn có thể đưa `db.password` vào Spring environment như sau:

**Properties**

```properties
spring.config.import=optional:configtree:/run/secrets/
```

**YAML**

```yaml
spring:
  config:
    import: "optional:configtree:/run/secrets/"
```

## Property placeholder (Property Placeholders)

Các giá trị trong `application.properties` và `application.yaml` được lọc qua [`Environment`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/core/env/Environment.html) hiện có khi chúng được sử dụng, nên bạn có thể tham chiếu lại các giá trị đã được định nghĩa trước đó (ví dụ từ System properties hoặc biến môi trường). Cú pháp property-placeholder chuẩn `${name}` có thể được dùng ở bất kỳ đâu trong một giá trị. Property placeholder cũng có thể chỉ định giá trị mặc định, dùng dấu `:` để tách giá trị mặc định khỏi tên property, ví dụ `${name:default}`.

Việc dùng placeholder có và không có giá trị mặc định được thể hiện trong ví dụ sau:

**Properties**

```properties
app.name=MyApp
app.description=${app.name} is a Spring Boot application written by ${username:Unknown}
```

**YAML**

```yaml
app:
  name: "MyApp"
  description: "${app.name} is a Spring Boot application written by ${username:Unknown}"
```

Giả sử property `username` chưa được đặt ở đâu khác, `app.description` sẽ có giá trị `MyApp is a Spring Boot application written by Unknown`.

> **NOTE:** Bạn nên luôn tham chiếu tới tên property trong placeholder bằng dạng chuẩn (canonical form) của nó (kebab-case, chỉ dùng chữ thường). Điều này cho phép Spring Boot dùng cùng logic như khi nó [relaxed binding](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties.relaxed-binding) cho [`@ConfigurationProperties`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html).
>
> Ví dụ, `${demo.item-price}` sẽ nhận cả dạng `demo.item-price` lẫn `demo.itemPrice` từ file `application.properties`, cũng như `DEMO_ITEMPRICE` từ biến môi trường hệ thống. Nếu bạn dùng `${demo.itemPrice}` thay vào đó, nó sẽ nhận dạng `demo.itemPrice` từ file `application.properties`, cũng như `DEMO_ITEMPRICE` từ biến môi trường hệ thống, nhưng `demo.item-price` sẽ không được xét.

> **TIP:** Bạn cũng có thể dùng kỹ thuật này để tạo các biến thể "ngắn" của các property Spring Boot hiện có. Xem mục [Use 'Short' Command Line Arguments](https://docs.spring.io/spring-boot/how-to/properties-and-configuration.html#howto.properties-and-configuration.short-command-line-arguments) trong "How-to Guides" để biết chi tiết.

## Làm việc với file nhiều document (Working With Multi-Document Files)

Spring Boot cho phép bạn chia một file vật lý thành nhiều document logic, mỗi document được thêm vào một cách độc lập. Các document được xử lý theo thứ tự, từ trên xuống dưới. Document đứng sau có thể ghi đè property đã được định nghĩa ở document đứng trước.

Với file `application.yaml`, cú pháp multi-document chuẩn của YAML được sử dụng. Ba dấu gạch ngang liên tiếp đánh dấu kết thúc một document và bắt đầu document tiếp theo.

Ví dụ, file sau có hai document logic:

```yaml
spring:
  application:
    name: "MyApp"
---
spring:
  application:
    name: "MyCloudApp"
  config:
    activate:
      on-cloud-platform: "kubernetes"
```

Với file `application.properties`, một comment đặc biệt `#---` hoặc `!---` được dùng để đánh dấu chỗ chia document:

```properties
spring.application.name=MyApp
#---
spring.application.name=MyCloudApp
spring.config.activate.on-cloud-platform=kubernetes
```

> **NOTE:** Dấu phân cách trong file property không được có khoảng trắng ở đầu và phải có đúng ba ký tự gạch ngang. Các dòng ngay trước và ngay sau dấu phân cách không được có cùng tiền tố comment.

> **TIP:** File property nhiều document thường được dùng kết hợp với các activation property như `spring.config.activate.on-profile`. Xem [mục tiếp theo](#các-property-kích-hoạt-activation-properties) để biết chi tiết.

> **WARNING:** File property nhiều document không thể được load bằng các annotation [`@PropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/context/annotation/PropertySource.html) hoặc [`@TestPropertySource`](https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/test/context/TestPropertySource.html).

## Các property kích hoạt (Activation Properties)

Đôi khi sẽ hữu ích nếu chỉ kích hoạt một tập property khi thỏa mãn một số điều kiện nhất định. Ví dụ, bạn có thể có những property chỉ liên quan khi một profile cụ thể đang active.

Bạn có thể kích hoạt có điều kiện một document property bằng `spring.config.activate.*`.

Các activation property sau đang có sẵn:

**Bảng 1. Các activation property**

| Property | Ghi chú |
|---|---|
| `on-profile` | Một biểu thức profile phải khớp thì document mới active, hoặc một danh sách biểu thức profile mà ít nhất một biểu thức phải khớp thì document mới active. |
| `on-cloud-platform` | [`CloudPlatform`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/cloud/CloudPlatform.html) phải được phát hiện thì document mới active. |

Ví dụ, đoạn sau chỉ định rằng document thứ hai chỉ active khi chạy trên Kubernetes, và chỉ khi profile "prod" hoặc "staging" đang active:

**Properties**

```properties
myprop=always-set
#---
spring.config.activate.on-cloud-platform=kubernetes
spring.config.activate.on-profile=prod | staging
myotherprop=sometimes-set
```

**YAML**

```yaml
myprop:
  "always-set"
---
spring:
  config:
    activate:
      on-cloud-platform: "kubernetes"
      on-profile: "prod | staging"
myotherprop: "sometimes-set"
```
