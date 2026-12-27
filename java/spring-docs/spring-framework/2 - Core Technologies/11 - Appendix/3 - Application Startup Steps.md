# Các bước khởi động ứng dụng (Application Startup Steps)

> Nguồn: [Application Startup Steps](https://docs.spring.io/spring-framework/reference/core/appendix/application-startup-steps.html) (Spring Framework 7.1.0)

Phần này của phụ lục liệt kê các `StartupSteps` hiện có mà core container được gắn instrumentation.

> **Cảnh báo (Warning)**
>
> Tên và thông tin chi tiết của từng startup step không thuộc hợp đồng công khai và có thể thay đổi; đây được coi là chi tiết hiện thực của core container và sẽ thay đổi theo hành vi của nó.

**Bảng 1. Các bước khởi động ứng dụng được định nghĩa trong core container**

| Tên | Mô tả | Tag |
|---|---|---|
| `spring.beans.instantiate` | Khởi tạo một bean và các phụ thuộc của nó. | `beanName` tên của bean, `beanType` kiểu được yêu cầu tại injection point. |
| `spring.beans.smart-initialize` | Khởi tạo các bean `SmartInitializingSingleton`. | `beanName` tên của bean. |
| `spring.context.base-packages.scan` | Quét các base package. | `packages` mảng các base package để quét. |
| `spring.context.beans.post-process` | Giai đoạn hậu xử lý bean. | |
| `spring.context.bean-factory.post-process` | Gọi các bean `BeanFactoryPostProcessor`. | `postProcessor` post-processor hiện tại. |
| `spring.context.beandef-registry.post-process` | Gọi các bean `BeanDefinitionRegistryPostProcessor`. | `postProcessor` post-processor hiện tại. |
| `spring.context.component-classes.register` | Đăng ký các component class thông qua `AnnotationConfigApplicationContext#register`. | `classes` mảng các class được cung cấp để đăng ký. |
| `spring.context.config-classes.enhance` | Tăng cường (enhance) các configuration class bằng CGLIB proxy. | `classCount` số lượng class được tăng cường. |
| `spring.context.config-classes.parse` | Giai đoạn parse configuration class với `ConfigurationClassPostProcessor`. | `classCount` số lượng class được xử lý. |
| `spring.context.refresh` | Giai đoạn refresh application context. | |
