# Create a resource configuration in VPC Lattice

> Nguồn: **AWS PrivateLink Guide — Create a resource configuration in VPC Lattice**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/create-resource-configuration.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Tạo một resource configuration.

**AWS Management Console**

**Để tạo resource configuration bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, dưới **PrivateLink and Lattice**, chọn **Resource configurations**.
1. Chọn **Create resource configuration**.
1. Nhập một tên duy nhất trong tài khoản AWS của bạn. Bạn không thể đổi tên này sau khi resource configuration được tạo.
1. Với **Configuration type**, chọn **Resource** cho một single hoặc child resource, hoặc **Resource group** cho một nhóm child resource.
1. Chọn một resource gateway bạn đã tạo trước đó hoặc tạo một cái ngay bây giờ.
1. (Tùy chọn) Để nhập tên miền tùy chỉnh, làm một trong các việc sau:
   - Nếu có resource configuration loại single, bạn có thể nhập một tên miền tùy chỉnh. Resource consumer có thể dùng tên miền này để truy cập resource configuration của bạn.
   - Nếu có resource configuration loại group và child, trước hết bạn phải chỉ định một group domain trên group resource configuration. Tiếp theo, các child resource configuration có thể có domain tùy chỉnh là subdomain của group domain.
1. (Tùy chọn) Nhập verification ID.

   Cung cấp verification ID nếu bạn muốn tên miền của mình được xác minh. Điều này cho resource consumer biết bạn sở hữu tên miền.
1. Chọn định danh (identifier) của tài nguyên mà bạn muốn resource configuration này đại diện.
1. Chọn các port range mà qua đó bạn muốn share tài nguyên.
1. Với **Association settings**, chỉ định resource configuration này có thể liên kết với các service network share được hay không.
1. Với **Share resource configuration**, chọn các resource share xác định những principal được truy cập tài nguyên này.
1. (Tùy chọn) Với **Monitoring**, bật **Resource access logs** và đích phân phối nếu bạn muốn giám sát các request và response tới và từ resource configuration.
1. (Tùy chọn) Để thêm tag, chọn **Add new tag** rồi nhập tag key và tag value.
1. Chọn **Create resource configuration**.

**AWS CLI**

Lệnh [create-resource-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/vpc-lattice/create-resource-configuration.html) sau tạo một single resource configuration và liên kết nó với tên miền tùy chỉnh `example.com`.

```
aws vpc-lattice create-resource-configuration \
    --name my-resource-config \
    --type SINGLE \
    --resource-gateway-identifier rgw-0bba03f3d56060135 \
    --resource-configuration-definition 'ipResource={ipAddress=10.0.14.85}' \
    --custom-domain-name example.com \
    --verification-id dv-aaaa0000000111111
```

Lệnh [create-resource-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/vpc-lattice/create-resource-configuration.html) sau tạo một group resource configuration và liên kết nó với tên miền tùy chỉnh `example.com`.

```
aws vpc-lattice-custom-dns create-resource-configuration \
  --name my-custom-dns-resource-config-group \
  --type GROUP \
  --resource-gateway-identifier rgw-0bba03f3d56060135 \
  --domain-verification-identifier dv-aaaa0000000111111
```

Lệnh [create-resource-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/vpc-lattice/create-resource-configuration.html) sau tạo một child resource configuration và liên kết nó với tên miền tùy chỉnh `child.example.com`.

```
aws vpc-lattice-custom-dns create-resource-configuration \
  --name my-custom-dns-resource-config-child \
  --type CHILD \
  --resource-configuration-definition 'dnsResource={domainName=my-alb-123456789.us-west-2.elb.amazonaws.com,ipAddressType=IPV4}' \
  --resource-configuration-group-identifier rcfg-07129f3acded87626 \
  --custom-domain-name child.example.com
```

**💡 Giải thích thêm**

- Ví dụ đầu dùng `aws vpc-lattice`, còn hai ví dụ sau trong trang gốc lại ghi `aws vpc-lattice-custom-dns`. Trang không giải thích khác biệt này, trong khi cả ba link đều trỏ tới lệnh của `vpc-lattice`. Hãy kiểm tra tài liệu CLI trước khi chạy hai lệnh sau.
- Ví dụ thứ hai nói liên kết với `example.com`, nhưng trong lệnh không có tham số nào chứa tên miền này, chỉ có verification ID.
