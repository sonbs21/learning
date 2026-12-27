# Ứng dụng ngân hàng mini bằng Java

> Nguồn: https://www.geeksforgeeks.org/java/mini-banking-application-in-java/

Ứng dụng ngân hàng mini bằng Java là một project chạy trên console, minh họa cách ứng dụng Java làm việc với cơ sở dữ liệu MySQL qua JDBC (Java Database Connectivity). Nó thực hiện các thao tác ngân hàng cơ bản và dùng transaction cơ sở dữ liệu để giữ dữ liệu nhất quán khi chuyển tiền.

- Cho phép người dùng tạo tài khoản và đăng nhập.
- Cho phép người dùng xem số dư hiện tại.
- Hỗ trợ chuyển tiền giữa các tài khoản khách hàng.
- Dùng cơ chế quản lý transaction của JDBC với `commit()` và `rollback()` để đảm bảo giao dịch tin cậy.

*Ghi chú của người dịch (đọc trước): đây là ví dụ học tập, **không** an toàn để dùng thật. Hàm chuyển tiền có các lỗi làm sai số dư (ghi chú chi tiết ở Bước 4); mật khẩu là một số nguyên lưu dạng văn bản thô (plaintext) trong cơ sở dữ liệu; ứng dụng dùng một kết nối tĩnh duy nhất và không đóng `PreparedStatement`/`ResultSet` nào.*

#### Điều kiện tiên quyết

- [MySQL](https://www.geeksforgeeks.org/mysql/how-to-install-mysql-in-windows/)
- [Eclipse](https://www.geeksforgeeks.org/techtips/how-to-download-and-install-eclipse-on-windows/)
- [MySQL JDBC Connector (JAR)](02-02-connecting-to-mysql.md)
- Java Development Kit (JDK 17 trở lên)

### Cài đặt từng bước

#### Bước 1: Thiết lập project Eclipse

**1. Tạo Java Project:**

1. Mở Eclipse.
2. **File -> New -> Java Project** -> đặt tên `MiniBankingApp`.

**2. Tạo package**

- Chuột phải vào `src` -> **New -> Package** -> đặt tên: `banking`.

**3. Tạo các lớp Java**

Trong package `banking`, tạo:

- `Bank.java`
- `BankManagement.java`
- `DatabaseConnection.java`

**Cấu trúc project:**

![](https://media.geeksforgeeks.org/wp-content/uploads/20211020050221/Screenshot31.png)

**4. Thêm MySQL JDBC Connector**

1. Tải file `.jar` MySQL JDBC Connector.
2. Tạo thư mục `lib` trong project.
3. Chép file `.jar` vào `lib`.
4. Chuột phải vào project -> **Build Path -> Configure Build Path -> Libraries -> Add External JARs** -> chọn connector.

#### Bước 2: Thiết lập cơ sở dữ liệu (MySQL)

Tạo cơ sở dữ liệu tên `bank`:

```sql
CREATE DATABASE BANK;
```

Tạo bảng tên `customer`:

```sql
CREATE DATABASE BANK;

USE BANK;

CREATE TABLE customer (
    ac_no INT NOT NULL AUTO_INCREMENT,
    cname VARCHAR(45) UNIQUE NOT NULL,
    balance INT DEFAULT 1000,
    pass_code INT NOT NULL,
    PRIMARY KEY (ac_no)
);
```

*Ghi chú của người dịch: khối SQL thứ hai lại bắt đầu bằng `CREATE DATABASE BANK;`; nếu đã chạy lệnh ở trên thì lệnh này sẽ báo lỗi "database exists". Chỉ cần chạy một lần.*

![out](https://media.geeksforgeeks.org/wp-content/uploads/20250918101942363615/out.png)

*Kết quả*

#### Bước 3: Tạo lớp kết nối cơ sở dữ liệu

Lớp này dùng để nạp JDBC driver và thiết lập kết nối cơ sở dữ liệu. Nó dùng `DriverManager.getConnection()` với thông tin đăng nhập MySQL.

`DatabaseConnection.java`:

```java
package banking;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    private static Connection con;

    public static Connection getConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/BANK";
            String user = "root";
            String pass = "your_mysql_password";

            con = DriverManager.getConnection(url, user, pass);
        }
        catch (Exception e) {
            System.out.println(
                "Connection Failed! " + e.getMessage()
            );
        }

        return con;
    }
}
```

#### Bước 4: Lớp logic nghiệp vụ

Lớp này xử lý các thao tác cốt lõi như tạo tài khoản và chuyển tiền. Dùng `PreparedStatement` cho các truy vấn an toàn, có tham số.

`BankManagement.java`:

```java
package banking;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.*;

public class BankManagement {

    private static final int NULL = 0;
    static Connection con
        = DatabaseConnection.getConnection();
    // Create Account
    public static boolean createAccount(String name,
                                        int passCode)
    {
        if (name.isEmpty() || passCode == NULL) {
            System.out.println("All fields are required!");
            return false;
        }

        try {
            String sql
                = "INSERT INTO customer(cname, balance, pass_code) VALUES (?, 1000, ?)";
            PreparedStatement ps
                = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, passCode);

            int rows = ps.executeUpdate();
            if (rows == 1) {
                System.out.println(
                    "Account created successfully! You can now login.");
                return true;
            }
        }
        catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(
                "Username already exists! Try another one.");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Login Account
    public static boolean loginAccount(String name,
                                       int passCode)
    {
        if (name.isEmpty() || passCode == NULL) {
            System.out.println("All fields are required!");
            return false;
        }

        try {
            String sql
                = "SELECT * FROM customer WHERE cname = ? AND pass_code = ?";
            PreparedStatement ps
                = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, passCode);
            ResultSet rs = ps.executeQuery();

            BufferedReader sc = new BufferedReader(
                new InputStreamReader(System.in));

            if (rs.next()) {
                int senderAc = rs.getInt("ac_no");
                int ch;

                while (true) {
                    System.out.println(
                        "\n Hello, " + rs.getString("cname")
                        + "! What would you like to do?");
                    System.out.println("1) Transfer Money");
                    System.out.println("2) View Balance");
                    System.out.println("3) Logout");
                    System.out.print("Enter Choice: ");
                    ch = Integer.parseInt(sc.readLine());

                    if (ch == 1) {
                        System.out.print(
                            "Enter Receiver A/c No: ");
                        int receiverAc = Integer.parseInt(
                            sc.readLine());
                        System.out.print("Enter Amount: ");
                        int amt = Integer.parseInt(
                            sc.readLine());

                        if (transferMoney(senderAc,
                                          receiverAc,
                                          amt)) {
                            System.out.println(
                                "Transaction successful!");
                        }
                        else {
                            System.out.println(
                                "Transaction failed! Please try again.");
                        }
                    }
                    else if (ch == 2) {
                        getBalance(senderAc);
                    }
                    else if (ch == 3) {
                        System.out.println(
                            "Logged out successfully. Returning to main menu.");
                        break;
                    }
                    else {
                        System.out.println(
                            "Invalid choice! Try again.");
                    }
                }
                return true;
            }
            else {
                System.out.println(
                    "Invalid username or password!");
                return false;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get Balance
    public static void getBalance(int acNo)
    {
        try {
            String sql
                = "SELECT * FROM customer WHERE ac_no = ?";
            PreparedStatement ps
                = con.prepareStatement(sql);
            ps.setInt(1, acNo);
            ResultSet rs = ps.executeQuery();

            System.out.println(
                "\n-------------------------------------------------");
            System.out.printf("%12s %15s %10s\n",
                              "Account No", "Customer Name",
                              "Balance");

            while (rs.next()) {
                System.out.printf("%12d %15s %10d.00\n",
                                  rs.getInt("ac_no"),
                                  rs.getString("cname"),
                                  rs.getInt("balance"));
            }
            System.out.println(
                "-------------------------------------------------");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Transfer Money
    public static boolean transferMoney(int sender_ac,
                                        int receiver_ac,
                                        int amount)
    {
        if (receiver_ac == NULL || amount == NULL) {
            System.out.println("All fields are required!");
            return false;
        }

        try {
            con.setAutoCommit(false);

            String checkBalance
                = "SELECT balance FROM customer WHERE ac_no = ?";
            PreparedStatement ps
                = con.prepareStatement(checkBalance);
            ps.setInt(1, sender_ac);
            ResultSet rs = ps.executeQuery();

            if (rs.next()
                && rs.getInt("balance") < amount) {
                System.out.println("Insufficient Balance!");
                return false;
            }

            String debit
                = "UPDATE customer SET balance = balance - ? WHERE ac_no = ?";
            PreparedStatement psDebit
                = con.prepareStatement(debit);
            psDebit.setInt(1, amount);
            psDebit.setInt(2, sender_ac);
            psDebit.executeUpdate();

            String credit
                = "UPDATE customer SET balance = balance + ? WHERE ac_no = ?";
            PreparedStatement psCredit
                = con.prepareStatement(credit);
            psCredit.setInt(1, amount);
            psCredit.setInt(2, receiver_ac);
            psCredit.executeUpdate();

            con.commit();
            return true;
        }
        catch (Exception e) {
            try {
                con.rollback();
            }
            catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }
        return false;
    }
}
```

*Ghi chú của người dịch: `transferMoney` có nhiều lỗi nghiêm trọng:*

- ***Tiền có thể biến mất:** số tài khoản người nhận không được kiểm tra. Nếu `receiver_ac` không tồn tại, lệnh cộng tiền cập nhật 0 dòng mà không báo lỗi, nhưng lệnh trừ tiền vẫn được commit. Cần kiểm tra `executeUpdate()` của cả hai lệnh trả về 1, nếu không thì rollback (như bài [Transaction](02-05-transactions.md)).*
- ***Chuyển số âm:** không kiểm tra `amount > 0`; nhập số âm sẽ "chuyển" tiền ngược từ người nhận về người gửi.*
- ***Auto-commit không được bật lại:** hàm gọi `setAutoCommit(false)` trên kết nối tĩnh dùng chung mà không bao giờ đặt lại `true`. Nhánh "Insufficient Balance!" còn `return false` mà không rollback. Sau lần chuyển tiền đầu tiên, các thao tác sau đó (ví dụ `createAccount`) chạy trong một transaction không bao giờ được commit, và sẽ mất khi chương trình thoát.*
- ***Tranh chấp đồng thời:** số dư được kiểm tra bằng một câu SELECT rồi mới trừ, không khóa dòng; hai giao dịch chạy cùng lúc có thể cùng vượt qua bước kiểm tra. Nên dùng `SELECT ... FOR UPDATE` hoặc `UPDATE ... SET balance = balance - ? WHERE ac_no = ? AND balance >= ?` rồi kiểm tra số dòng bị ảnh hưởng.*
- *Nếu tài khoản người gửi không tồn tại (`rs.next()` là `false`), hàm vẫn tiếp tục chạy. Hằng `NULL = 0` cũng khiến mật khẩu `0` bị coi là "bỏ trống".*

#### Bước 5: Lớp giao diện người dùng

Lớp này cung cấp một menu dạng văn bản, thân thiện với người dùng để thực hiện các thao tác ngân hàng.

Các tùy chọn gồm:

- Tạo tài khoản.
- Đăng nhập.
- Xem số dư.
- Chuyển tiền.

`Bank.java`:

```java
package banking;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Bank {
    public static void main(String[] args) {

        BufferedReader sc = new BufferedReader(new InputStreamReader(System.in));
        String name;
        int pass_code;
        int ch;

        while (true) {
            System.out.println("\n===============================");
            System.out.println(" Welcome to InBank ");
            System.out.println("===============================");
            System.out.println("1) Create Account");
            System.out.println("2) Login Account");
            System.out.println("3) Exit");

            try {
                System.out.print("\nEnter Choice: ");
                ch = Integer.parseInt(sc.readLine());

                switch (ch) {
                    case 1 -> {
                        System.out.print("Enter Unique Username: ");
                        name = sc.readLine();
                        System.out.print("Enter Password: ");
                        pass_code = Integer.parseInt(sc.readLine());

                        if (BankManagement.createAccount(name, pass_code)) {
                            System.out.println("You can now login from the main menu.");
                        }
                    }
                    case 2 -> {
                        System.out.print("Enter Username: ");
                        name = sc.readLine();
                        System.out.print("Enter Password: ");
                        pass_code = Integer.parseInt(sc.readLine());

                        if (!BankManagement.loginAccount(name, pass_code)) {
                            System.out.println("Login failed. Try again.");
                        }
                    }
                    case 3 -> {
                        System.out.println("Thank you for using InBank! Goodbye.");
                        System.exit(0);
                    }
                    default -> System.out.println("Invalid input! Please try again.");
                }

            } catch (Exception e) {
                System.out.println("Please enter a valid input!");
            }
        }
    }
}
```

*Ghi chú của người dịch: bài gốc ghi tên file là `bankManagement.java` và `bank.java` (chữ thường), nhưng lớp public là `BankManagement` và `Bank` nên tên file phải viết hoa giống tên lớp, như danh sách ở Bước 1. Cú pháp `case 1 -> { ... }` (switch dạng mũi tên) cần Java 14 trở lên.*

#### Bước 6: Chạy ứng dụng

Chạy `Bank.java` từ Eclipse để mở giao diện dạng menu. Thử các tính năng như tạo tài khoản và chuyển tiền.

```
===============================
 Welcome to InBank
===============================
1) Create Account
2) Login Account
3) Exit

Enter Choice: 2
Enter Username: pritesh
Enter Password: 123

Hello, pritesh! What would you like to do?
1) Transfer Money
2) View Balance
3) Logout
Enter Choice: 2

-------------------------------------------------
  Account No   Customer Name    Balance
         112         pritesh    1000.00
-------------------------------------------------
Enter Choice: 1
Enter Receiver A/c No: 110
Enter Amount: 5000
Insufficient Balance!
Transaction failed! Please try again.
Enter Choice: 3
Logged out successfully.
Returning to main menu.
```

![out1](https://media.geeksforgeeks.org/wp-content/uploads/20250918175805561239/out1.png)

![out2](https://media.geeksforgeeks.org/wp-content/uploads/20250918175832030372/out2.png)
