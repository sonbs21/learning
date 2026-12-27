# Using Lambda with Kubernetes

> Nguồn: **AWS Lambda Developer Guide — Using Lambda with Kubernetes**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-kubernetes.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [AWS Controllers for Kubernetes (ACK)](#1-aws-controllers-for-kubernetes-ack)
2. [Crossplane](#2-crossplane)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể deploy và quản lý Lambda Event Function bằng Kubernetes API, dùng [AWS Controllers for Kubernetes (ACK)](https://aws-controllers-k8s.github.io/community/docs/community/overview/) hoặc [Crossplane](https://docs.crossplane.io/latest/packages/providers/).

## 1. AWS Controllers for Kubernetes (ACK)

**📘 Theo docs AWS**

Bạn có thể dùng ACK để deploy và quản lý AWS resource từ Kubernetes API. Qua ACK, AWS cung cấp các custom controller mã nguồn mở cho những AWS service như Lambda, Amazon Elastic Container Registry (Amazon ECR), Amazon Simple Storage Service (Amazon S3) và Amazon SageMaker AI. Mỗi AWS service được hỗ trợ có custom controller riêng. Trong Kubernetes cluster, cài một controller cho mỗi AWS service bạn muốn dùng. Sau đó, tạo một [Custom Resource Definition (CRD)](https://kubernetes.io/docs/tasks/extend-kubernetes/custom-resources/custom-resource-definitions/) để định nghĩa các AWS resource.

Chúng tôi khuyến nghị bạn dùng [Helm 3.8 trở lên](https://helm.sh/docs/intro/install/) để cài các ACK controller. Mỗi ACK controller đi kèm Helm chart riêng, chart này cài controller, các CRD và các Kubernetes RBAC rule. Để biết thêm thông tin, xem [Install an ACK Controller](https://aws-controllers-k8s.github.io/community/docs/user-docs/install/) trong tài liệu ACK.

Sau khi tạo ACK custom resource, bạn có thể dùng nó như mọi Kubernetes object có sẵn khác. Ví dụ, bạn có thể deploy và quản lý Lambda Event Function bằng các Kubernetes toolchain bạn thích, gồm cả [kubectl](https://kubernetes.io/docs/reference/kubectl/).

Dưới đây là một số use case ví dụ cho việc cấp phát Lambda Event Function qua ACK:

- Tổ chức của bạn dùng [role-based access control (RBAC)](https://kubernetes.io/docs/reference/access-authn-authz/rbac/) và [IAM roles for service accounts](https://docs.aws.amazon.com/eks/latest/userguide/iam-roles-for-service-accounts.html) để tạo permissions boundary. Với ACK, bạn có thể dùng lại mô hình bảo mật này cho Lambda mà không phải tạo user và policy mới.
- Tổ chức của bạn có quy trình DevOps để deploy resource vào một Amazon Elastic Kubernetes Service (Amazon EKS) cluster bằng Kubernetes manifest. Với ACK, bạn có thể dùng một manifest để cấp phát Lambda Event Function mà không phải tạo các infrastructure as code template riêng.

Để biết thêm thông tin về cách dùng ACK, xem [Lambda tutorial trong tài liệu ACK](https://aws-controllers-k8s.github.io/community/docs/tutorials/lambda-oci-example/).

## 2. Crossplane

**📘 Theo docs AWS**

[Crossplane](https://docs.crossplane.io/latest/packages/providers/) là một dự án mã nguồn mở của Cloud Native Computing Foundation (CNCF), dùng Kubernetes để quản lý các resource hạ tầng cloud. Với Crossplane, developer có thể yêu cầu hạ tầng mà không cần hiểu sự phức tạp của nó. Platform team vẫn kiểm soát cách hạ tầng được cấp phát và quản lý.

Dùng Crossplane, bạn có thể deploy và quản lý Lambda Event Function bằng các Kubernetes toolchain bạn thích như [kubectl](https://kubernetes.io/docs/reference/kubectl/), và bất kỳ CI/CD pipeline nào deploy được manifest lên Kubernetes. Dưới đây là một số use case ví dụ cho việc cấp phát Lambda Event Function qua Crossplane:

- Tổ chức của bạn muốn đảm bảo tuân thủ bằng cách bắt buộc Lambda Event Function có đúng [tag](03-07-16-configuration-tags.md). Platform team có thể dùng [Crossplane Compositions](https://docs.crossplane.io/latest/get-started/get-started-with-composition/) để định nghĩa policy này qua các API abstraction. Developer sau đó dùng các abstraction này để deploy Lambda Event Function có tag.
- Project của bạn dùng GitOps với Kubernetes. Trong mô hình này, Kubernetes liên tục đối chiếu git repository (trạng thái mong muốn) với các resource đang chạy trong cluster (trạng thái hiện tại). Nếu có khác biệt, quy trình GitOps tự động thay đổi cluster. Bạn có thể dùng GitOps với Kubernetes để deploy và quản lý Lambda Event Function qua Crossplane, bằng các công cụ và khái niệm Kubernetes quen thuộc như [CRD](https://kubernetes.io/docs/tasks/extend-kubernetes/custom-resources/custom-resource-definitions/) và [Controller](https://kubernetes.io/docs/concepts/architecture/controller/).

Để tìm hiểu thêm về cách dùng Crossplane với Lambda, xem:

- [AWS Blueprints for Crossplane](https://github.com/awslabs/crossplane-on-eks/blob/main/examples/upbound-aws-provider/README.md#deploy-the-examples): Repository này có các ví dụ về cách dùng Crossplane để deploy AWS resource, gồm cả Lambda Event Function.

  > **Lưu ý**
  >
  > AWS Blueprints for Crossplane đang được phát triển tích cực và không nên dùng trong production.

- [Deploying Lambda with Amazon EKS and Crossplane](https://www.youtube.com/watch?v=m-9KLq29K4k): Video này trình bày một ví dụ nâng cao về việc deploy một kiến trúc AWS serverless bằng Crossplane, xem xét thiết kế từ cả góc nhìn của developer lẫn platform.

**💡 Giải thích thêm**

ACK và Crossplane chỉ thay đổi **cách quản lý** function: bạn khai báo function bằng manifest và dùng `kubectl`. Cả hai đều là lớp quản lý AWS resource từ Kubernetes.

| | ACK | Crossplane |
| --- | --- | --- |
| Nguồn gốc | AWS cung cấp | Dự án CNCF |
| Cần cài | Một controller cho mỗi AWS service | Crossplane |
| Use case trong trang | Dùng lại RBAC và IAM role có sẵn, deploy bằng manifest | Platform team đặt chuẩn (như tag) qua Composition, GitOps |
