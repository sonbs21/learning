# Vị trí file và thư mục (File and Directory Locations)

> Nguồn: <https://www.rabbitmq.com/docs/relocate>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

<a id="overview"></a>
## Tổng quan (Overview)

Mỗi node RabbitMQ dùng một số file và thư mục để nạp cấu hình, lưu dữ liệu, metadata, file log, v.v. Có thể thay đổi vị trí của chúng.

Hướng dẫn này trình bày:

  * Cách tùy chỉnh vị trí các thư mục và file mà node RabbitMQ dùng
  * Vị trí mặc định của các file và thư mục chính trên các hệ điều hành khác nhau
  * Các chủ đề khác liên quan tới vị trí file và thư mục

Hướng dẫn này bổ sung cho [hướng dẫn Cấu hình](./02-00-configure.md) chính.

<a id="locations"></a>
## Ghi đè vị trí (Overriding Locations)

Một số [biến môi trường](./02-00-configure.md) chỉ định RabbitMQ tìm những thứ nhất định ở đâu. Ở phần lớn môi trường, giá trị mặc định là đủ dùng.

<a id="directory-and-path-restrictions"></a>
### Hạn chế với tên đường dẫn và thư mục (Path and Directory Name Restrictions)

Một số biến môi trường cấu hình đường dẫn và vị trí (thư mục gốc hoặc thư mục dữ liệu của node, [thư mục nguồn và thư mục giải nén của plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), v.v.). Các đường dẫn đó không được chứa một số ký tự:

 * `*` và `?` (trên Linux, macOS, BSD và các hệ thống kiểu UNIX khác)
 * `^` và `!`
 * `[` và `]`
 * `{` và `}`

Các ký tự trên khiến node không khởi động được hoặc không hoạt động như mong đợi (ví dụ khi nạp module mã của plugin và các file khác).

<a id="file-permissions"></a>
### Quyền cần thiết với file và thư mục (Required File and Directory Permissions)

Khi thay đổi vị trí file hoặc thư mục, điều quan trọng là bảo đảm process hệ điều hành của node RabbitMQ có đủ quyền đọc và ghi. Tốt nhất nên giả định rằng phần lớn thư mục và file RabbitMQ dùng đều cần quyền đọc, ghi và tạo file.

Các gói [Debian](https://www.rabbitmq.com/docs/install-debian), [RPM](https://www.rabbitmq.com/docs/install-rpm), [Homebrew](https://www.rabbitmq.com/docs/install-homebrew) và [bộ cài Windows](https://www.rabbitmq.com/docs/install-windows) thiết lập quyền hệ thống file phù hợp với phần lớn môi trường. Tuy nhiên, khi toàn hệ thống dùng quyền mặc định nghiêm ngặt, có thể cần chạy thêm các bước cấu hình sau khi cài để bảo đảm file và thư mục của node RabbitMQ có đủ quyền.

<a id="environment-variables"></a>
## Biến môi trường (Environment Variables)

| Tên | Mô tả |
|---|---|
| RABBITMQ_BASE | **Lưu ý:** chỉ dành cho Windows. Thư mục gốc này chứa các thư mục con cho cơ sở dữ liệu và file log của server RabbitMQ. Thay vì ghi đè riêng **RABBITMQ_MNESIA_BASE** và **RABBITMQ_LOG_BASE**, có thể ghi đè thư mục gốc này sẽ dễ hơn. |
| RABBITMQ_CONFIG_FILE | Đường dẫn file cấu hình chính của RabbitMQ, ví dụ `/etc/rabbitmq/rabbitmq.conf`. File có đuôi `.config` (định dạng Erlang term cổ điển) cũng được chấp nhận. Xem [hướng dẫn Cấu hình](./02-00-configure.md) để biết thêm. |
| RABBITMQ_CONFIG_FILES | Đường dẫn tới thư mục chứa các file cấu hình RabbitMQ theo định dạng mới (.conf). Các file được nạp theo thứ tự bảng chữ cái. Thêm số vào đầu tên mỗi file là cách làm phổ biến. Xem [hướng dẫn Cấu hình](./02-00-configure.md) để biết thêm. |
| RABBITMQ_MNESIA_BASE | Thư mục gốc này chứa các thư mục con cho cơ sở dữ liệu node, message store và file trạng thái cluster của server RabbitMQ, mỗi node một thư mục, trừ khi **RABBITMQ_MNESIA_DIR** được đặt tường minh. Điều quan trọng là user có hiệu lực của RabbitMQ luôn có đủ quyền đọc, ghi, tạo file và thư mục con trong thư mục này. Biến này thường không được ghi đè; thường người ta ghi đè `RABBITMQ_MNESIA_DIR` thay thế. |
| RABBITMQ_MNESIA_DIR | Thư mục lưu dữ liệu của node RabbitMQ này, gồm cơ sở dữ liệu schema, message store, thông tin thành viên cluster và các trạng thái bền vững khác của node. |
| RABBITMQ_SCHEMA_DIR | Thư mục RabbitMQ giữ schema cấu hình dùng bởi [file cấu hình kiểu mới](./02-00-configure.md#configuration-files). |
| RABBITMQ_LOG_BASE | Thư mục gốc này chứa [file log](./02-02-logging.md) của server RabbitMQ, trừ khi **RABBITMQ_LOGS** được đặt. |
| RABBITMQ_LOGS | Đường dẫn file log Erlang của server RabbitMQ. Không thể ghi đè biến này trên Windows. |
| RABBITMQ_PLUGINS_DIR | Danh sách thư mục chứa các file nén của [plugin](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md), từ đó chúng được giải nén. Đây là biến kiểu `PATH`, các đường dẫn khác nhau được phân cách bằng ký tự tùy hệ điều hành (`:` cho Unix, `;` cho Windows). Có thể [cài](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#plugin-directories) plugin vào bất kỳ thư mục nào được liệt kê ở đây. |
| RABBITMQ_PLUGINS_EXPAND_DIR | Thư mục làm việc dùng để [giải nén các plugin được bật](../../how-to-use-rabbitmq/06-plugins/06-00-plugins.md#plugin-expansion) khi khởi động server. Điều quan trọng là user có hiệu lực của RabbitMQ có đủ quyền đọc, tạo file và thư mục con trong thư mục này. |
| RABBITMQ_ENABLED_PLUGINS_FILE | File này ghi lại các plugin được bật tường minh. Khi một plugin được bật hoặc tắt, file này được cập nhật. Điều quan trọng là user có hiệu lực của RabbitMQ luôn có đủ quyền đọc, ghi và tạo file này. |
| RABBITMQ_FEATURE_FLAGS_FILE | File này chứa danh sách mọi [feature flag](https://www.rabbitmq.com/docs/feature-flags) được bật. Khi một feature flag được bật, file này được cập nhật. Điều cực kỳ quan trọng là user có hiệu lực của RabbitMQ luôn có đủ quyền đọc, ghi và tạo file này. |
| RABBITMQ_PID_FILE | File chứa process id để `rabbitmqctl wait` dùng. |

<a id="unix"></a>
## Vị trí mặc định trên Linux, macOS, BSD (Default Locations on Linux, macOS, BSD)

Trong bảng sau, `${install_prefix}` được ghi ở đầu một số đường dẫn. Bản cài bằng gói Debian và RPM dùng `${install_prefix}` rỗng.

[Bản cài Homebrew](https://www.rabbitmq.com/docs/install-homebrew) dùng **installation-prefix** (Homebrew Cellar) khi cài. Theo mặc định, đó là `/opt/homebrew` trên máy Mac dùng Apple Silicon.

| Tên | Vị trí |
|---|---|
| RABBITMQ_BASE | (Không dùng, chỉ dành cho Windows) |
| RABBITMQ_CONFIG_FILE | `${install_prefix}/etc/rabbitmq/rabbitmq` |
| RABBITMQ_MNESIA_BASE | `${install_prefix}/var/lib/rabbitmq/mnesia` |
| RABBITMQ_MNESIA_DIR | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME` |
| RABBITMQ_LOG_BASE | `${install_prefix}/var/log/rabbitmq` |
| RABBITMQ_LOGS | `$RABBITMQ_LOG_BASE/$RABBITMQ_NODENAME.log` |
| RABBITMQ_PLUGINS_DIR | `/usr/lib/rabbitmq/plugins:$RABBITMQ_HOME/plugins`<br/>Lưu ý rằng `/usr/lib/rabbitmq/plugins` chỉ được dùng khi RabbitMQ được [cài](../../how-to-use-rabbitmq/06-plugins/06-13-installing-plugins.md) vào vị trí tiêu chuẩn (mặc định). |
| RABBITMQ_PLUGINS_EXPAND_DIR | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-plugins-expand` |
| RABBITMQ_ENABLED_PLUGINS_FILE | `${install_prefix}/etc/rabbitmq/enabled_plugins` |
| RABBITMQ_FEATURE_FLAGS_FILE | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-feature_flags` |
| RABBITMQ_PID_FILE | `$RABBITMQ_MNESIA_DIR.pid` |

<a id="windows"></a>
## Vị trí mặc định trên Windows (Default Locations on Windows)

| Tên | Vị trí |
|---|---|
| RABBITMQ_BASE | `%APPDATA%\RabbitMQ` |
| RABBITMQ_CONFIG_FILE | `%RABBITMQ_BASE%\rabbitmq` |
| RABBITMQ_MNESIA_BASE | `%RABBITMQ_BASE%\db` |
| RABBITMQ_MNESIA_DIR | `%RABBITMQ_MNESIA_BASE%\%RABBITMQ_NODENAME%-mnesia` |
| RABBITMQ_LOG_BASE | `%RABBITMQ_BASE%\log` |
| RABBITMQ_LOGS | `%RABBITMQ_LOG_BASE%\%RABBITMQ_NODENAME%.log` |
| RABBITMQ_PLUGINS_DIR | *Thư mục cài đặt*`/plugins` |
| RABBITMQ_PLUGINS_EXPAND_DIR | `%RABBITMQ_MNESIA_BASE%\%RABBITMQ_NODENAME%-plugins-expand` |
| RABBITMQ_ENABLED_PLUGINS_FILE | `%RABBITMQ_BASE%\enabled_plugins` |
| RABBITMQ_FEATURE_FLAGS_FILE | `%RABBITMQ_MNESIA_BASE%\%RABBITMQ_NODENAME%-feature_flags` |
| RABBITMQ_PID_FILE | (Hiện chưa được hỗ trợ) |

<a id="binary-build"></a>
## Giá trị mặc định của bản generic binary (Generic Binary Build Defaults)

Đây là các giá trị mặc định khi giải nén bản generic binary mà không sửa gì. Trong bảng này `$RABBITMQ_HOME` là thư mục được tạo ra khi giải nén.

Các đường dẫn này không áp dụng cho những cách cài dùng cùng loại gói nhưng tùy chỉnh nhiều, như [Homebrew formula](https://www.rabbitmq.com/docs/install-homebrew).

| Tên | Vị trí |
|---|---|
| RABBITMQ_BASE | (Không dùng) |
| RABBITMQ_CONFIG_FILE | `$RABBITMQ_HOME/etc/rabbitmq/rabbitmq` |
| RABBITMQ_MNESIA_BASE | `$RABBITMQ_HOME/var/lib/rabbitmq/mnesia` |
| RABBITMQ_MNESIA_DIR | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME` |
| RABBITMQ_LOG_BASE | `$RABBITMQ_HOME/var/log/rabbitmq` |
| RABBITMQ_LOGS | `$RABBITMQ_LOG_BASE/$RABBITMQ_NODENAME.log` |
| RABBITMQ_PLUGINS_DIR | `$RABBITMQ_HOME/plugins` |
| RABBITMQ_PLUGINS_EXPAND_DIR | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-plugins-expand` |
| RABBITMQ_FEATURE_FLAGS_FILE | `$RABBITMQ_MNESIA_BASE/$RABBITMQ_NODENAME-feature_flags` |
| RABBITMQ_PID_FILE | `$RABBITMQ_MNESIA_DIR.pid` |
