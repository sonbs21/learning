# Hibernate – Ánh xạ kế thừa

> Nguồn: https://www.geeksforgeeks.org/java/hibernate-inheritance-mapping/

Ánh xạ kế thừa trong [Hibernate](05-01-introduction-to-hibernate.md) cho phép ánh xạ quan hệ kế thừa hướng đối tượng (các lớp Java) vào bảng của cơ sở dữ liệu quan hệ. Nó giúp biểu diễn quan hệ IS-A (là một) giữa các entity theo cách phù hợp với cơ sở dữ liệu.

- Hỗ trợ ánh xạ cây phân cấp lớp cha-con
- Cung cấp nhiều chiến lược để lưu quan hệ kế thừa trong cơ sở dữ liệu
- Giúp giữ thiết kế gọn gàng và dễ mở rộng

#### Các chiến lược kế thừa trong Hibernate

Hibernate cung cấp ba chiến lược:

- **Mỗi cây phân cấp một bảng** – Table Per Hierarchy (chiến lược Single Table)
- **Mỗi lớp con một bảng** – Table Per Subclass (chiến lược Joined)
- **Mỗi lớp cụ thể một bảng** – Table Per Concrete Class (chiến lược Union)

*Ghi chú của người dịch: bài này chỉ minh họa chiến lược Table Per Hierarchy, và dùng file ánh xạ XML (`.hbm.xml`) với Hibernate 5.4. Cách khai báo bằng annotation (`@Inheritance`, `@DiscriminatorColumn`, `@DiscriminatorValue`) có ở bài [Các kiểu ánh xạ](05-05-types-of-mapping.md).*

### Cài đặt project từng bước

#### Bước 1: Tạo project Maven

- Tạo một Maven Project trong Eclipse/IntelliJ.
- Thêm các dependency vào `pom.xml`

```xml
<project xmlns="https://maven.apache.org/POM/4.0.0"
         xmlns:xsi="https://www.w3.org/2001/XMLSchema-instance" 
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0
                             https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>Inheritance</groupId>
  <artifactId>Inheritance</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <build>
    <sourceDirectory>src</sourceDirectory>
    <resources>
      <resource>
        <directory>src</directory>
        <excludes>
          <exclude>**/*.java</exclude>
        </excludes>
      </resource>
    </resources>
    <plugins>
      <plugin>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>3.8.1</version>
        <configuration>
          <release>8</release>
        </configuration>
      </plugin>
    </plugins>
  </build>
  <dependencies>
        <dependency>
            <groupId>org.hibernate</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>5.4.15.Final</version>
        </dependency>
        <!-- As we are connecting with MySQL, this is needed -->
       <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.4.0</version>
      </dependency>
    </dependencies>
    <properties>
        <maven.compiler.source>1.8</maven.compiler.source>
        <maven.compiler.target>1.8</maven.compiler.target>
    </properties>
</project>
```

**Cấu trúc project:**

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20220602224239/projectstructure.gif)

#### Bước 2: Tạo bảng trong cơ sở dữ liệu

```sql
CREATE TABLE worker(
    workerId INT AUTO_INCREMENT,
    workerName VARCHAR(25),
    salary FLOAT,
    additionalBenefits INT,
    pricePerHour FLOAT,
    contractPeriod VARCHAR(25),
    type VARCHAR(20),
    PRIMARY KEY (workerId)
);
```

Trong đó:

- `workerId`, `workerName`: thuộc lớp cha (`Worker`)
- `salary`, `additionalBenefits`: thuộc lớp `RegularWorker`
- `pricePerHour`, `contractPeriod`: thuộc lớp `ContractWorker`
- `type`: dùng làm cột phân biệt (discriminator) để xác định loại lớp

#### Bước 3: Tạo file ánh xạ

Vì mọi cột đều nằm trong cùng một bảng, chúng phải được phân biệt bằng một cột discriminator. Cột này được khai báo trong file hbm.

`worker.hbm.xml`:

```xml
<?xml version='1.0' encoding='UTF-8'?>  
<!DOCTYPE hibernate-mapping PUBLIC  
          "-//Hibernate/Hibernate Mapping DTD 5.3//EN"  
          "https://hibernate.sourceforge.net/hibernate-mapping-5.3.dtd">  
  
<hibernate-mapping>  
   
      <!-- Referring to Worker bean -->
    <class name="com.gfg.hierarchy.Worker" table="worker" discriminator-value="worker">  
      <id name="workerId">  
          <generator class="increment"></generator>  
      </id>  

      <!-- As all columns are kept in the same table, we need to have
           a separate column named "type". It should inform about the 
           type of worker. Here it can be Worker/RegularWorker/ContractWorker -->
      <discriminator column="type" type="string"></discriminator>  
      <property name="workerName"></property>  

       <!-- RegularWorker is inherited from Worker and hence it should be denoted with subclass
            and its discriminator-value="regularworker" -->
      <subclass name="com.gfg.hierarchy.RegularWorker" discriminator-value="regularworker">  
        <property name="salary"></property>  
        <property name="additionalBenefits"></property>  
      </subclass> 

       <!-- ContractWorker is inherited from Worker and hence
            it should be denoted with subclass
            and its discriminator-value="contractworker" -->
      <subclass name="com.gfg.hierarchy.ContractWorker" discriminator-value="contractworker">  
        <property name="pricePerHour"></property>  
        <property name="contractPeriod"></property>  
      </subclass>  

    </class>  
            
</hibernate-mapping>
```

*Ghi chú của người dịch: Hibernate không có DTD ánh xạ "5.3"; DTD chuẩn là `-//Hibernate/Hibernate Mapping DTD 3.0//EN` với địa chỉ `http://www.hibernate.org/dtd/hibernate-mapping-3.0.dtd`. Generator `increment` tự tính id bằng `MAX(id)+1` trong bộ nhớ, không an toàn khi nhiều tiến trình cùng ghi; bảng đã có `AUTO_INCREMENT` nên dùng `identity` hoặc `native` thì hợp hơn.*

#### Bước 4: Tạo cấu hình Hibernate

Ta dùng MySQL, nên phải khai báo các cấu hình tương ứng trong `hibernate.cfg.xml`.

`hibernate.cfg.xml`:

```xml
<?xml version='1.0' encoding='UTF-8'?>  
<!DOCTYPE hibernate-configuration PUBLIC "-//Hibernate/Hibernate Configuration DTD 3.0//EN" "https://hibernate.sourceforge.net/hibernate-configuration-3.0.dtd">
<hibernate-configuration>
    <session-factory>
        <!--  As we are connecting mysql, those driver classes, 
              database name, username and password are specified
              Please change the information as per your requirement -->
        <property name="hbm2ddl.auto">update</property>  
        <property name="connection.driver_class">com.mysql.jdbc.Driver</property>
        <property name="connection.url">jdbc:mysql://localhost:3306/geeksforgeeks?serverTimezone=UTC</property>        
        <property name="connection.username">root</property>
        <property name="connection.password">admin</property>
        
          <!--  We are going to connect worker.hbm.xml which has 
              the table information about worker which is present in mysql -->
        <mapping resource="worker.hbm.xml" /> 
    </session-factory>
</hibernate-configuration>
```

*Ghi chú của người dịch: `com.mysql.jdbc.Driver` là tên lớp driver cũ (Connector/J 5); với `mysql-connector-j` 8.x tên đúng là `com.mysql.cj.jdbc.Driver`.*

#### Bước 5: Tạo các lớp entity

Hãy xem các lớp bean tương ứng.

`Worker.java`:

```java
public class Worker {
    
    // Only the columns required for Worker is specified
    // As RegularWorker and ContractWorker are extended 
    // from this, those required columns 
    // are specified in those tables
    
    private int workerId;
    private String workerName;

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }
}
```

`RegularWorker.java`:

```java
public class RegularWorker extends Worker {
    
    // We are specifying only the columns
    // required for RegularWorker
    // Hence salary and additionalBenefits
    // are specified here
    
    private float salary;
    private int additionalBenefits;

    public float getSalary() {
        return salary;
    }

    public void setSalary(float salary) {
        this.salary = salary;
    }

    public int getAdditionalBenefits() {
        return additionalBenefits;
    }

    public void setAdditionalBenefits(int additionalBenefits) {
        this.additionalBenefits = additionalBenefits;
    }

}
```

`ContractWorker.java`:

```java
public class ContractWorker extends Worker{ 
    
    // only the columns required for 
    // ContractWorker are specified here
    
    private float pricePerHour;  
    private String contractPeriod;
    public float getPricePerHour() {
        return pricePerHour;
    }
    public void setpricePerHour(float pricePerHour) {
        this.pricePerHour = pricePerHour;
    }
    public String getContractPeriod() {
        return contractPeriod;
    }
    public void setContractPeriod(String contractPeriod) {
        this.contractPeriod = contractPeriod;
    }   
}
```

*Ghi chú của người dịch: các lớp thiếu dòng `package com.gfg.hierarchy;` mà file ánh xạ yêu cầu. Setter `setpricePerHour` (chữ `p` thường) không theo quy ước JavaBean; nên đặt là `setPricePerHour`.*

File `worker.hbm.xml` là file then chốt, và với "Table per hierarchy", cột discriminator là thành phần không thể thiếu.

#### Bước 6: Tạo lớp main

- Tạo đối tượng của cả ba lớp
- Lưu chúng vào cơ sở dữ liệu

`TablePerHierarchyWayOfStoringData.java`:

```java
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;  
public class TablePerHierarchyWayOfStoringData {  
public static void main(String[] args) {  
    
    StandardServiceRegistry standardServiceRegistry = new StandardServiceRegistryBuilder().configure("hibernate.cfg.xml").build();
    Metadata metaData=new MetadataSources(standardServiceRegistry).getMetadataBuilder().build();
    
    SessionFactory factory=metaData.getSessionFactoryBuilder().build();
    Session session=factory.openSession();
  
    Transaction transaction=session.beginTransaction();  
     
    // This will indicate for  the Worker class 
    Worker worker=new Worker();  
    worker.setWorkerName("Rachel Green");  
      
    // This will indicate for  the RegularWorker class
    RegularWorker regularWorker=new RegularWorker();  
    regularWorker.setWorkerName("Ross");  
    regularWorker.setSalary(100000);  
    regularWorker.setAdditionalBenefits(50);  
      
    // This will indicate for  the ContractWorker class
    ContractWorker contractWorker=new ContractWorker();  
    contractWorker.setWorkerName("Joey Tribbiani");  
    contractWorker.setpricePerHour(5000);  
    contractWorker.setContractPeriod("25 hours");  
      
    session.persist(worker);  
    session.persist(regularWorker);  
    session.persist(contractWorker);  
      
    transaction.commit();  
    session.close();  
    System.out.println("success. We can see 3 records got inserted in worker table and type is the discriminator column");  
}  
}
```

**Chạy chương trình và kết quả**

![](https://media.geeksforgeeks.org/wp-content/uploads/20220602223811/inheritance.gif)

Có thể kiểm tra mọi bản ghi bằng cách truy vấn bảng `worker`. Vì dùng chiến lược Table Per Hierarchy, mọi dữ liệu được lưu trong một bảng duy nhất. Cột `type` đóng vai trò discriminator để xác định từng lớp con, và có 3 bản ghi được chèn tương ứng.

![](https://media.geeksforgeeks.org/wp-content/uploads/20220525173446/output.gif)

Ngoài ra, có thể xem quan hệ kế thừa qua chiến lược Table Per Concrete Class (mỗi lớp một bảng) và Table Per Subclass (mỗi lớp một bảng nhưng liên kết với nhau bằng khóa ngoại).
