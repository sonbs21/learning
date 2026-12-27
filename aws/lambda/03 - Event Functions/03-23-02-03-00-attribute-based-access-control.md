# Using attribute-based access control in Lambda

> Nguồn: **AWS Lambda Developer Guide — Using attribute-based access control in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/attribute-based-access-control.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Với [attribute-based access control (ABAC)](https://docs.aws.amazon.com/IAM/latest/UserGuide/introduction_attribute-based-access-control.html), bạn có thể dùng tag để kiểm soát quyền truy cập tài nguyên Lambda. Bạn có thể gắn tag vào một số tài nguyên Lambda nhất định, gắn vào một số API request nhất định, hoặc gắn vào AWS Identity and Access Management (IAM) principal thực hiện request. Để biết thêm về cách AWS cấp quyền truy cập dựa trên thuộc tính, xem [Controlling access to AWS resources using tags](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_tags.html) trong *IAM User Guide*.

Bạn có thể dùng ABAC để [cấp least privilege](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html#grant-least-privilege) mà không cần chỉ định Amazon Resource Name (ARN) hoặc ARN pattern trong IAM policy. Thay vào đó, bạn có thể chỉ định một tag trong [phần tử condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) của một IAM policy để kiểm soát truy cập. Việc mở rộng dễ hơn với ABAC vì bạn không phải cập nhật IAM policy khi tạo tài nguyên mới. Thay vào đó, thêm tag vào các tài nguyên mới để kiểm soát truy cập.

Trong Lambda, tag hoạt động trên các tài nguyên sau:

- Function – Để biết thêm về việc gắn tag cho function, xem [Using tags on Lambda Event Functions](03-07-16-configuration-tags.md).
- Code signing configuration – Để biết thêm về việc gắn tag cho code signing configuration, xem [Using tags on code signing configurations](../06%20-%20Security/06-09-03-tags-csc.md).
- Event source mapping – Để biết thêm về việc gắn tag cho event source mapping, xem [Using tags on event source mappings](03-08-03-01-tags-esm.md).
- Layer – Bạn gắn tag vào layer. Bạn không thể gắn tag cho một layer version. Khi một policy có condition về tag, Lambda kiểm tra các tag trên layer đối với các action trên layer và trên từng layer version của nó. Để policy dựa trên tag hoạt động như mong muốn, hãy tạo layer trước. Để biết thêm về việc gắn tag cho layer và dùng tag để kiểm soát quyền truy cập layer và layer version, xem [Using tags to control access to layers](03-16-05-layers-permissions.md).

Bạn có thể dùng các condition key sau để viết quy tắc IAM policy dựa trên tag:

- [aws:ResourceTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-resourcetag): Kiểm soát truy cập dựa trên các tag được gắn vào một tài nguyên Lambda.
- [aws:RequestTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-requesttag): Yêu cầu tag phải có trong một request, chẳng hạn khi tạo một function mới.
- [aws:PrincipalTag/tag-key](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-principaltag): Kiểm soát IAM principal (người thực hiện request) được phép làm gì dựa trên các tag gắn vào IAM [user](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_tags_users.html) hoặc [role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_tags_roles.html) của họ.
- [aws:TagKeys](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_condition-keys.html#condition-keys-tagkeys): Kiểm soát việc các tag key cụ thể có thể được dùng trong một request hay không.

Bạn chỉ có thể chỉ định condition cho các action hỗ trợ chúng. Để xem danh sách các condition mà mỗi Lambda action hỗ trợ, xem [Actions, resources, and condition keys for AWS Lambda](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awslambda.html) trong Service Authorization Reference. Để biết hỗ trợ của **aws:ResourceTag/tag-key**, tham khảo "Resource types defined by AWS Lambda". Để biết hỗ trợ của **aws:RequestTag/tag-key** và **aws:TagKeys**, tham khảo "Actions defined by AWS Lambda".

**Các trang con**

- [Secure your functions by tag](03-23-02-03-01-attribute-based-access-control-example.md)

**💡 Giải thích thêm**

Ví dụ: công ty có 10 dự án. Thay vì viết 10 policy liệt kê ARN, bạn viết **một** policy: "được invoke function nếu tag `project` của function trùng tag `project` của bạn". Function mới chỉ cần gắn đúng tag.

| Condition key | Tag nằm ở đâu |
| --- | --- |
| `aws:ResourceTag` | Trên function đã có |
| `aws:RequestTag` | Trong request, ví dụ lúc tạo function |
| `aws:PrincipalTag` | Trên user hoặc role đang gọi |
| `aws:TagKeys` | Danh sách tên tag trong request |

Khi dùng ABAC, tag trở thành quyền truy cập. Ai được sửa tag (`lambda:TagResource`) thì cũng đổi được quyền, nên phải giới hạn cả action này.
