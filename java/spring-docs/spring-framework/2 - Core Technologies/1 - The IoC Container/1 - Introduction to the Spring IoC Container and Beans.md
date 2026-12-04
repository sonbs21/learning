# Giới thiệu về Spring IoC Container và Bean

> Nguồn: [Introduction to the Spring IoC Container and Beans](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html) (Spring Framework 7.1.0)

Chương này trình bày cách Spring Framework hiện thực nguyên lý **Inversion of Control (IoC — Đảo ngược điều khiển)**. **Dependency injection (DI — Tiêm phụ thuộc)** là một dạng chuyên biệt của IoC, trong đó các object chỉ khai báo các dependency của chúng (tức là các object khác mà chúng làm việc cùng) thông qua tham số của constructor, tham số của một factory method, hoặc các property được gán vào instance của object sau khi nó được tạo ra hay được trả về từ một factory method. Sau đó, IoC container sẽ tiêm (inject) các dependency đó vào khi nó tạo bean. Quá trình này về cơ bản là sự đảo ngược (vì thế mới có tên Inversion of Control) so với việc chính bean tự kiểm soát việc khởi tạo hay tìm kiếm các dependency của mình, bằng cách trực tiếp khởi tạo class hoặc dùng một cơ chế như pattern Service Locator.

Hai package `org.springframework.beans` và `org.springframework.context` là nền tảng cho IoC container của Spring Framework. Interface [`BeanFactory`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/beans/factory/BeanFactory.html) cung cấp một cơ chế cấu hình nâng cao, có khả năng quản lý bất kỳ loại object nào. [`ApplicationContext`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/context/ApplicationContext.html) là một sub-interface của `BeanFactory`. Nó bổ sung thêm:

* Tích hợp dễ dàng hơn với các tính năng AOP của Spring
* Xử lý message resource (dùng cho quốc tế hóa — internationalization)
* Phát hành event (event publication)
* Các context chuyên biệt cho tầng ứng dụng, chẳng hạn `WebApplicationContext` dùng trong các ứng dụng web.

Tóm lại, `BeanFactory` cung cấp framework cấu hình và các chức năng cơ bản, còn `ApplicationContext` bổ sung thêm các chức năng hướng doanh nghiệp (enterprise). `ApplicationContext` là một tập cha (superset) hoàn chỉnh của `BeanFactory` và được dùng xuyên suốt chương này khi mô tả IoC container của Spring. Để biết thêm thông tin về việc dùng `BeanFactory` thay cho `ApplicationContext`, xem phần nói về [`BeanFactory` API](https://docs.spring.io/spring-framework/reference/core/beans/beanfactory.html).

Trong Spring, các object tạo nên xương sống của ứng dụng và được Spring IoC container quản lý được gọi là **bean**. Một bean là một object được khởi tạo, lắp ráp (assemble) và quản lý bởi một Spring IoC container. Ngoài điều đó ra, bean chỉ đơn giản là một trong rất nhiều object trong ứng dụng của bạn. Các bean, cùng với các dependency giữa chúng, được phản ánh trong **configuration metadata** (siêu dữ liệu cấu hình) mà container sử dụng.
