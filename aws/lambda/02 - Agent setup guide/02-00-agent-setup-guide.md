# Agent setup guide

> Nguồn: **AWS Lambda Developer Guide — Agent setup guide**
> <https://docs.aws.amazon.com/lambda/latest/dg/agent-setup-guide.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các AI coding agent có thể đẩy nhanh việc phát triển serverless nhờ hỗ trợ thông minh cho việc dựng khung ứng dụng (scaffolding), cấu hình deployment, debug và sinh code infrastructure-as-code. Khi cấu hình agent với đúng bộ plugin và skill, bạn trang bị cho nó chuyên môn cần thiết để xây dựng và quản lý ứng dụng serverless.

> **Làm việc với coding agent của bạn**
>
> Để có một tài liệu tham khảo nhanh, bạn có thể đưa link này thẳng vào context của agent:

```
https://docs.aws.amazon.com/lambda/latest/dg/samples/aws-lambda-agent-setup.md
```

Hãy chọn cách cài đặt phù hợp với môi trường phát triển của bạn.

## 1. Điều kiện tiên quyết

**📘 Theo docs AWS**

Đảm bảo có sẵn các điều kiện sau để cài plugin aws-core:

- [uv](https://docs.astral.sh/uv/) đã được cài trên hệ thống của bạn.
- (Tùy chọn) Một tài khoản AWS với IAM credential đã được thiết lập trên máy local. Credential là bắt buộc với các tool thực thi lời gọi AWS API và chạy script, nhưng không cần cho việc tìm kiếm tài liệu hay khám phá skill. Nếu bạn chưa cấu hình credential, xem hướng dẫn chi tiết tại [Setting up the AWS MCP Server](https://docs.aws.amazon.com/agent-toolkit/latest/userguide/getting-started-aws-mcp-server.html).

## 2. Claude Code

**📘 Theo docs AWS**

Cài plugin aws-core, một phần của [Agent Toolkit for AWS](https://docs.aws.amazon.com/agent-toolkit/latest/userguide/what-is-agent-toolkit.html). Plugin này gói sẵn cấu hình AWS MCP Server và một bộ agent skill được tuyển chọn (gồm cả AWS serverless skill).

### Cài plugin aws-core từ Agent Toolkit for AWS

Chạy lệnh sau để cài plugin:

```
/plugin marketplace add aws/agent-toolkit-for-aws
/plugin install aws-core@agent-toolkit-for-aws
```

Lệnh này cài các agent skill (gồm cả AWS serverless skill), các agent hook và cấu hình AWS MCP Server chỉ trong một bước.

## 3. Codex

**📘 Theo docs AWS**

### Cài plugin aws-core từ Agent Toolkit for AWS

Chạy lệnh sau để cài plugin:

```
codex plugin marketplace add aws/agent-toolkit-for-aws
```

Sau đó mở Codex và chạy `/plugins` để duyệt và cài plugin aws-core.

## 4. Cursor

**📘 Theo docs AWS**

### Cài AWS serverless skill

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

## 5. Kiro

**📘 Theo docs AWS**

### Cài AWS serverless skill trong Kiro CLI

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

### Cài Kiro power (từ Kiro IDE)

Cài các Kiro power sau. Chúng cung cấp context và tool chuyên biệt cho Kiro agent khi cần:

- **Serverless Application Model (SAM)** – cài qua [link Kiro powers](https://kiro.dev/launch/powers/add/?name=aws-sam).
- **Lambda Managed Instances** – cài qua [link Kiro powers](https://kiro.dev/launch/powers/add/?name=aws-lambda-managed-instances).

## 6. GitHub Copilot

**📘 Theo docs AWS**

### Cài AWS serverless skill

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

## 7. Devin Desktop

**📘 Theo docs AWS**

### Cài AWS serverless skill

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

## 8. OpenCode

**📘 Theo docs AWS**

### Cài AWS serverless skill

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

## 9. Các agent khác tương thích với agent skills

**📘 Theo docs AWS**

Với bất kỳ agent nào khác hỗ trợ định dạng mã nguồn mở [agent skills](https://agentskills.io/specification), làm theo các bước sau:

### Cài AWS serverless skill

```
npx skills add https://github.com/aws/agent-toolkit-for-aws --skill aws-serverless --yes --global
```

## 10. Cài thêm các Lambda skill

**📘 Theo docs AWS**

Agent Toolkit for AWS có các serverless skill chuyên biệt, giúp AI agent của bạn hiểu biết về các khả năng của Lambda. Hãy cài các skill này bằng bất kỳ agent nào như Claude Code, Cursor, Kiro CLI, GitHub Copilot, Codex, Devin Desktop, OpenCode, hoặc agent khác tương thích với định dạng mã nguồn mở [agent skills](https://agentskills.io/specification). Nhờ đó agent có thể giúp bạn xây dựng, deploy và quản lý workload dùng Lambda Web Functions, Lambda MicroVMs, Lambda Managed Instances và Lambda durable functions.

1. **Lambda Web Functions skill** – Lambda Web Functions cho phép bạn chạy ứng dụng web và API backend dưới dạng HTTP server, trong đó code Node.js của bạn xử lý request trực tiếp bằng các framework như Express, Fastify hoặc Hono. Lambda cung cấp HTTPS endpoint, tự động scaling (kể cả về 0) và nhân bản đa Region.

```
npx skills add https://github.com/aws/agent-toolkit-for-aws/tree/main/skills/specialized-skills/serverless-skills/aws-lambda-web-functions --yes --global
```

2. **Lambda MicroVMs skill** – Lambda MicroVMs là một compute primitive serverless, cung cấp khả năng cô lập cấp độ VM, tốc độ launch và resume gần như tức thì, cùng khả năng giữ state, để thực thi code do user hoặc AI sinh ra trong các môi trường thực thi cô lập, có state.

```
npx skills add https://github.com/aws/agent-toolkit-for-aws/tree/main/skills/specialized-skills/serverless-skills/aws-lambda-microvms --yes --global
```

3. **Lambda Managed Instances skill** – Với Lambda Managed Instances, bạn có thể chạy Lambda function trên các Amazon EC2 instance của mình mà vẫn giữ được sự đơn giản khi vận hành của Lambda. Bạn được dùng các cấu hình compute chuyên biệt và tiết kiệm chi phí nhờ các ưu đãi giá của Amazon EC2, mà không phải quản lý hạ tầng.

```
npx skills add https://github.com/aws/agent-toolkit-for-aws/tree/main/skills/specialized-skills/serverless-skills/aws-lambda-managed-instances --yes --global
```

4. **Lambda durable functions skill** – Lambda durable functions cho phép bạn xây dựng các ứng dụng chạy dài, chịu lỗi tốt. Chúng có thể checkpoint tiến độ, tự động phục hồi sau lỗi, và tạm dừng thực thi tới một năm khi chờ các tác vụ dài như quy trình có con người tham gia (human-in-the-loop).

```
npx skills add https://github.com/aws/agent-toolkit-for-aws/tree/main/skills/specialized-skills/serverless-skills/aws-lambda-durable-functions --yes --global
```

**💡 Giải thích thêm**

- Trang này **không bắt buộc** để học Lambda. Nó chỉ hướng dẫn trang bị kiến thức AWS cho AI coding agent.
- Có hai cách cài: Claude Code và Codex dùng **plugin aws-core** (với Claude Code, plugin gồm skill, hook và cấu hình MCP Server). Các agent còn lại chỉ cài **skill aws-serverless**, đều bằng cùng một lệnh `npx skills add`.
- Tùy chọn `--global` xuất hiện trong mọi lệnh `npx skills add` của trang này.
