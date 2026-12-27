# Spring Boot – Quản lý dependency

> Nguồn: https://www.geeksforgeeks.org/springboot/spring-boot-dependency-management/

Quản lý dependency (Dependency Management) trong Spring Boot là tính năng giúp đơn giản hóa việc quản lý các dependency của project và phiên bản của chúng. Thay vì phải tự chỉ định phiên bản tương thích cho từng thư viện, Spring Boot cung cấp sẵn các cấu hình dependency thông qua các gói starter và cơ chế dependency management của nó.

- Quản lý mọi dependency của project từ một nơi tập trung.
- Tự động xử lý các phiên bản dependency tương thích.
- Giảm xung đột phiên bản giữa các thư viện.

## Vòng đời của Dependency Management

Sơ đồ dưới đây minh họa các kiểu Dependency Management

![Dependency-Management](https://media.geeksforgeeks.org/wp-content/uploads/20250312160622555937/Dependency-Management.webp)
*Vòng đời*

### Cách Dependency Management hoạt động trong Spring Boot

- Dependency chẳng qua là một "thư viện" cung cấp chức năng cụ thể mà ta có thể dùng trong ứng dụng.
- Trong Spring Boot, Dependency Management và Auto-Configuration hoạt động song song.
- Chính auto-configuration khiến việc quản lý dependency trở nên cực kỳ dễ dàng cho ta.
- Ta phải thêm các dependency vào file `pom.xml`/`build.gradle`.
- Các dependency được thêm sau đó sẽ được tải về từ Maven Central.
- Các dependency đã tải sẽ được lưu vào thư mục `.m2` trên hệ thống file cục bộ.
- Ứng dụng Spring Boot có thể truy cập các dependency này từ `.m2` và các thư mục con của nó.
- Ví dụ - (`.m2 -> repository -> org`, v.v.)

![MVNRepository](https://media.geeksforgeeks.org/wp-content/uploads/20250312145914400660/MVNRepository.png)

### Các hệ thống build của project

- Spring Boot hỗ trợ hai hệ thống build chính là Maven và Gradle.
- **Maven:** dependency được quản lý trong file `pom.xml`.
- **Gradle:** dependency được quản lý trong file `build.gradle`.
- Maven và Gradle dùng cú pháp khác nhau để quản lý dependency.
- Ngoài ra, ta không cần ghi phiên bản của dependency, vì Spring Boot tự động cấu hình chúng. Dù vậy ta vẫn có thể ghi phiên bản hoặc ghi đè.
- Danh sách tuyển chọn (curated list) được công bố chứa mọi module Spring và thư viện bên thứ ba mà bạn có thể dùng với Spring Boot.

### Các đặc điểm chính khi build bằng Maven

- Dùng trình biên dịch Java mặc định.
- Có mã hóa nguồn UTF-8.
- Tính năng hữu ích là không cần ghi thông tin phiên bản của dependency được kế thừa từ POM (`spring-boot-dependencies`).
- Lọc tài nguyên (resource filtering) và cấu hình plugin.
- Resource filtering cũng áp dụng cho `application.properties` và `application.yml`.

## Spring Boot Starters

Spring Boot Starters là tập hợp các bộ mô tả dependency (dependency descriptor) tiện lợi do Spring Boot cung cấp, giúp đơn giản hóa việc thiết lập ứng dụng bằng cách gom các thư viện và cấu hình thường dùng vào một module duy nhất, tái sử dụng được.

**Ví dụ:** `spring-boot-starter-jdbc`

### Các loại starter

**1. Application Starters**

Application Starters dùng để phát triển các loại ứng dụng cụ thể như ứng dụng web, REST hoặc batch. Chúng gói mọi thư viện cần cho loại ứng dụng đó.

- Dùng để xây dựng ứng dụng hoàn chỉnh.
- Tự động bao gồm các dependency thường cần.
- Giảm cấu hình thủ công.

**2. Technical Starters**

Technical Starters hỗ trợ các tính năng kỹ thuật như bảo mật, logging, truy cập dữ liệu, messaging và kết nối cơ sở dữ liệu.

- Thêm khả năng kỹ thuật cho ứng dụng.
- Đơn giản hóa việc tích hợp với hệ thống bên ngoài.
- Cung cấp các framework và thư viện thường dùng.

**3. Production-Ready Starters**

Production-Ready Starters giúp giám sát, quản lý và bảo trì ứng dụng trong môi trường production.

- Cung cấp tính năng giám sát và kiểm tra sức khỏe.
- Giúp theo dõi hiệu năng ứng dụng.
- Cung cấp các endpoint vận hành.

Xem chi tiết ở bài [Spring Boot Starters](08-07-starters.md).

## Thêm dependency trong Spring Boot

### 1. Dùng Maven (pom.xml)

Trong STS, tạo một project Spring Boot bằng cách chọn File > New > Spring Starter Project, thêm các dependency cần thiết và nhấn Finish.

![AddingDependencies](https://media.geeksforgeeks.org/wp-content/uploads/20250312151646195965/AddingDependencies.png)
*Dependency của New Spring Starter Project*

Để thêm dependency cho project đang làm:

1. Chuột phải vào project
2. Chọn Spring -> Add Starters
3. Tìm các dependency cần thiết và thêm chúng
4. Next
5. Chọn `pom.xml`/`HELP.md` hoặc cả hai
6. Finish

![AddingDependenciesForCurrentWorkingProject](https://media.geeksforgeeks.org/wp-content/uploads/20250315162147622106/AddingDependenciesForCurrentWorkingProject.jpg)

Nếu đã biết dependency, ta có thể đặt trực tiếp chúng vào file `pom.xml`. Ví dụ, để thêm template engine Thymeleaf vào project, có thể thêm dependency sau vào thẻ `<dependencies></dependencies>`.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

**pom.xml:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="https://maven.apache.org/POM/4.0.0" xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.3</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    
    <groupId>sia</groupId>
    <artifactId>GFG</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>GFG</name>
    <description>GFG Application</description>
    
    <properties>
        <java.version>17</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starter Web for building web applications -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring Boot Starter Thymeleaf for rendering views -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        
        <!-- Lombok for reducing boilerplate code -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Spring Boot Starter Test for unit testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- Spring Boot DevTools for enhanced development experience -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Spring Boot Maven Plugin for packaging the application -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <!-- Exclude Lombok from the packaged application -->
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

> *Ghi chú của người dịch: namespace POM phải là `http://maven.apache.org/POM/4.0.0` và `xmlns:xsi` là `http://www.w3.org/2001/XMLSchema-instance` (http, không phải https) — file do Spring Initializr sinh ra dùng http.*

**Hiểu/cấu hình các dependency**

**Starter Parent:** để tận dụng các giá trị mặc định "hợp lý" được tự động cấu hình, ta nên thêm Starter Parent vào project.

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>___</version>
</parent>
```

Với cấu hình mặc định như trên, ta có thể ghi đè dependency tương ứng bằng cách ghi đè một "property".

```xml
<properties>
    <slf4j.version>___</slf4j.version>
</properties>
This will make sure that the mentioned version of a SLF4j library will be used.
```

> *Ghi chú của người dịch: dòng cuối trong khối code trên là câu giải thích bị lẫn vào code ("Điều này đảm bảo phiên bản SLF4J được ghi sẽ được dùng"), không phải XML.*

Ta cũng có thể quản lý thay cho "[Starter Parent](https://www.geeksforgeeks.org/java/spring-boot-starter-parent/)" tự động cấu hình và tạo một POM tùy chỉnh mà không cần chỉ định parent đó, nhờ artifact `spring-boot-dependencies` với `scope=import`.

```xml
 <dependencyManagement>
     <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>___</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Sau đó, ta có thể thêm dependency bình thường như đã nói ở trên. Nhưng để ghi đè một dependency riêng lẻ, ta cần thêm một mục tương ứng trước mục `spring-boot-dependencies`.

```xml
<dependencyManagement>
    <dependencies>
        
        <!-- Override SLF4J provided by Spring Boot -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>___</version>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>___</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    
    </dependencies>
</dependencyManagement>
```

Nhưng ta phải tự cấu hình plugin management bằng cách thêm `spring-boot-maven-plugin` một cách tường minh. Quản lý Maven plugin rất cần thiết vì nó đóng gói ứng dụng Spring Boot thành file JAR thực thi được.

```xml
Maven -> pom.xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

**Phiên bản Java:** ta cũng có thể đổi phiên bản Java như sau:

```xml
<properties>
    <java.version>___</java.version>
</properties>
```

**Developer Tools:** một bộ công cụ chuyên biệt giúp quá trình phát triển ứng dụng dễ dàng hơn nhiều. Nó nằm trong module `spring-boot-devtools`.

```xml
Maven -> pom.xml
<dependency>
     <groupId>org.springframework.boot</groupId>
     <artifactId>spring-boot-devtools</artifactId>
     <optional>true</optional>
</dependency>
```

### 2. Dùng Gradle

Không giống "Starter Parent" trong Maven, ở đây không có "Super Parent" để tận dụng một số cấu hình tự động. Để thêm dependency trong Gradle, hãy thêm chúng vào phần `dependencies { }`. Để tạo file JAR thực thi được, ta có thể thêm vào phần dependencies

```
'spring-boot-gradle-plugin'
```

**build.gradle:**

```groovy
buildscript {
    repositories {
        mavenCentral() // Use Maven Central instead of jcenter (jcenter is deprecated)
    }
    dependencies {
        classpath("org.springframework.boot:spring-boot-gradle-plugin:3.4.4") 
    }
}
apply plugin: 'java'
apply plugin: 'org.springframework.boot' 
repositories {
    mavenCentral() // Use Maven Central for dependencies
}
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web") 
    testImplementation("org.springframework.boot:spring-boot-starter-test") 
}
```

> *Ghi chú của người dịch: với cấu hình này, các dependency không ghi phiên bản sẽ chỉ được quản lý phiên bản nếu áp dụng thêm plugin `io.spring.dependency-management` (hoặc dùng `implementation platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)`); chỉ áp dụng plugin `org.springframework.boot` thì Gradle sẽ báo thiếu phiên bản. Cách hiện đại là dùng khối `plugins { id 'org.springframework.boot' version '...'; id 'io.spring.dependency-management' version '...' }`.*

Để thêm "Developer tools", thêm dòng sau vào khối `dependencies`

```groovy
Gradle -> build.gradle

developmentOnly("org.springframework.boot:spring-boot-devtools")
```

> **Lưu ý:** mỗi bản phát hành Spring Boot gắn với một phiên bản Spring Framework nền tảng, nên rất khuyến nghị không tự chỉ định phiên bản của nó.
