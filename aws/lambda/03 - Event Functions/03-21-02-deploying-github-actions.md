# Using GitHub Actions to deploy Event Functions

> Nguồn: **AWS Lambda Developer Guide — Using GitHub Actions to deploy Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/deploying-github-actions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Workflow ví dụ](#1-workflow-ví-dụ)
2. [Tài nguyên bổ sung](#2-tài-nguyên-bổ-sung)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng [GitHub Actions](https://github.com/features/actions) để tự động deploy Lambda Event Function khi bạn push code hoặc thay đổi cấu hình vào repository. Action [Deploy Lambda Function](https://github.com/aws-actions/aws-lambda-deploy) cung cấp một giao diện YAML khai báo, đơn giản, loại bỏ sự phức tạp của các bước deploy thủ công.

## 1. Workflow ví dụ

**📘 Theo docs AWS**

Để cấu hình deploy Lambda function tự động, tạo một file workflow trong thư mục `.github/workflows/` của repository:

**Ví dụ GitHub Actions workflow để deploy Lambda**

```yaml
name: Deploy AWS Lambda

on:
  push:
    branches: 
      - main

jobs:
  deploy:
    runs-on: ubuntu-latest
    permissions:
      id-token: write # Required for OIDC authentication
      contents: read  # Required to check out the repository
    steps:
      - uses: actions/checkout@v4
      
      - name: Configure AWS credentials
        uses: aws-actions/configure-aws-credentials@v4
        with:
          role-to-assume: arn:aws:iam::123456789012:role/GitHubActionRole
          aws-region: us-east-1
      
      - name: Deploy Lambda Function
        uses: aws-actions/aws-lambda-deploy@v1
        with:
          function-name: my-lambda-function
          code-artifacts-dir: ./dist
```

Workflow này chạy khi bạn push thay đổi vào nhánh `main`. Nó checkout repository, cấu hình AWS credential bằng OpenID Connect (OIDC), và deploy function bằng code trong thư mục `./dist`.

Để xem thêm các ví dụ gồm cập nhật cấu hình function, deploy qua S3 bucket và kiểm tra dry run, xem [Deploy Lambda Function README](https://github.com/aws-actions/aws-lambda-deploy).

**💡 Giải thích thêm**

- **OIDC** giúp workflow nhận credential tạm thời từ AWS, nên bạn không phải lưu access key trong GitHub. Role `GitHubActionRole` phải có trust policy chỉ cho phép đúng repository và nhánh của bạn.
- Workflow trên không có bước build. Với Java, thêm các bước sau vào giữa `checkout` và `Configure AWS credentials` để tạo thư mục `dist` gồm class ở gốc và các JAR trong `lib/`:

```yaml
      - uses: actions/setup-java@v4
        with:
          distribution: corretto
          java-version: '21'
          cache: maven
      - name: Build
        run: |
          mvn -B package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=dist/lib
          cp -r target/classes/. dist/
```

## 2. Tài nguyên bổ sung

**📘 Theo docs AWS**

- [Configure AWS Credentials GitHub Action](https://github.com/aws-actions/configure-aws-credentials)
- [Configuring OpenID Connect in AWS](https://docs.github.com/en/actions/security-for-github-actions/security-hardening-your-deployments/configuring-openid-connect-in-amazon-web-services)
