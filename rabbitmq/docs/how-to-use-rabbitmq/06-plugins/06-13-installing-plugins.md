# Cài thêm plugin (Installing Additional Plugins)

> Nguồn: <https://www.rabbitmq.com/docs/installing-plugins>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Hướng dẫn này mô tả cách cài plugin của bên thứ ba. Để có cái nhìn tổng quan về cơ chế plugin, cách kích hoạt plugin và danh sách plugin bậc 1 (lõi), xem [hướng dẫn chính về plugin](./06-00-plugins.md).

<a id="installing-custom-plugins"></a>
## Cài plugin của bên thứ ba (Installing 3rd Party Plugins)

Plugin nào không đi kèm server thì cần cài đặt. Plugin được phân phối dưới dạng file nén .ez (là file zip có metadata). Phải chép các file này vào một trong những thư mục plugin chỉ định bởi `$RABBITMQ_PLUGINS_DIR`.

Nếu plugin khai báo đúng phụ thuộc vào server RabbitMQ core và file của nó đã được chép vào đúng thư mục, nó sẽ xuất hiện trong `rabbitmq-plugins list` và có thể bật bằng `rabbitmq-plugins enable`. Điều này được trình bày trong [hướng dẫn về plugin](./06-00-plugins.md).

Vị trí thư mục plugin do biến môi trường `RABBITMQ_PLUGINS_DIR` quy định. [Vị trí mặc định](../../how-to-manage-rabbitmq/02-configuration/02-01-relocate.md) tùy cách cài RabbitMQ. Một số giá trị thường gặp:

| Cách cài đặt | Thư mục plugin |
| --- | --- |
| Gói Debian và RPM | `/usr/lib/rabbitmq/plugins` và `/usr/lib/rabbitmq/lib/rabbitmq_server-{version}/plugins`.<br><br>`/usr/lib/rabbitmq/plugins` là thư mục bổ sung, bản thân gói RabbitMQ không cài gì vào đó. Nhưng đây là đường dẫn cố định, không thay đổi, nơi có thể cài plugin bên ngoài từ gói Debian/RPM hoặc để công cụ cấp phát đặt plugin vào. |
| Windows | Thường là `C:\Program Files\RabbitMQ\rabbitmq_server-{version}\plugins` (tùy đường dẫn cài RabbitMQ) |
| Homebrew | `/usr/local/Cellar/rabbitmq/{version}/plugins` |
| Bản nhị phân chung (Generic Binary build) | `rabbitmq_server-{version}/plugins` (tùy đường dẫn cài RabbitMQ) |

<a id="upgrades"></a>
## Plugin và việc nâng cấp (Plugins and Upgrades)

Cấu hình plugin được bật vẫn giữ nguyên qua các lần nâng cấp, nên không cần bật lại plugin sau khi nâng cấp. Nhưng vì thư mục plugin thay đổi giữa các phiên bản, cần chép mọi plugin của bên thứ ba sang thư mục mới. Rất có thể do thay đổi API, các plugin không thuộc bậc 1 sẽ phải được nâng cấp để tương thích với phiên bản mới của server RabbitMQ.

<a id="building"></a>
## Tự build plugin (Building Plugins)

Có thể build plugin RabbitMQ từ mã nguồn. Mã nguồn của một phiên bản plugin được phân phối trong cùng file nén với broker của phiên bản đó. Mọi kho mã nguồn đều có trên [GitHub](https://github.com/rabbitmq).

Xem hướng dẫn [phát triển plugin](https://www.rabbitmq.com/plugin-development) để biết thêm về cách build plugin từ mã nguồn.

Lưu ý rằng bản phát hành của plugin có thể phụ thuộc vào một phiên bản server RabbitMQ cụ thể, hoặc ít nhất vào phần mới nhất của một nhánh cụ thể.

Ví dụ, nếu phiên bản RabbitMQ là `3.12.13`, hãy checkout mọi plugin ở Git tag `v3.12.13` hoặc nhánh `v3.12.x`.
