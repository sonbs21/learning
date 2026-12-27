# Hệ thống quản lý kho sách (Book Inventory System) bằng Spring Boot

> Nguồn: https://www.geeksforgeeks.org/advance-java/book-inventory-system-using-spring-boot/

Book Inventory System trong Spring Boot đóng vai trò quan trọng trong business logic. Phần lớn các hệ thống quản lý kho sách trực tuyến được phát triển với business logic cần thiết. Ở đây ta tạo một ứng dụng Spring Boot đơn giản cho Book Inventory System. Ứng dụng này cung cấp các chức năng cơ bản để hiểu về hệ thống quản lý kho sách: thêm thông tin sách mới, tìm kiếm thông tin sách, xóa thông tin sách, lấy thông tin về các sách hiện có, và một số tính năng khác. Với ứng dụng này, ta dùng Spring MVC cùng thư viện Java Thymeleaf.

### Chức năng của ứng dụng

Trong ứng dụng Book Inventory System này, ta cung cấp các chức năng cơ bản để hiểu về hệ thống quản lý kho sách.

- **Thêm sách (Add Book):** trong chức năng này, ta thu thập thông tin liên quan tới sách bằng form trong HTML với sự hỗ trợ của Thymeleaf. Dưới đây là những thông tin được thu thập về sách.
  - id
  - bookid
  - title
  - author
  - publisher
  - publicationYear
  - price
  - quantity
  - language
  - total
  - totalauthor
  - totalprice
- **Xóa sách (Delete Book):** trong chức năng này, ta có thể xóa thông tin sách không cần thiết bằng `bookid`; logic liên quan cùng kết quả được trình bày bên dưới.
- **Tìm sách (Search Book):** trong chức năng này, ta có thể tìm thông tin sách bằng `bookid`; logic liên quan cùng kết quả được trình bày bên dưới.
- **Thông tin sách (Book Info):** đây là chức năng đặc biệt của ứng dụng, nó hiển thị chi tiết sách cùng tình trạng còn hàng.

### Yêu cầu trước

- Spring Boot Framework
- Thymeleaf
- MongoDB
- Mô hình Spring MVC
- Bootstrap Framework
- Kiểu project là Gradle
- Spring Tool Suite IDE (STS)

### Các dependency Gradle

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb'
    implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    compileOnly 'org.projectlombok:lombok'
    developmentOnly 'org.springframework.boot:spring-boot-devtools'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### Thư mục project

![Project Structure](https://media.geeksforgeeks.org/wp-content/uploads/20240511153707/book-folder.png)

## Project Book Inventory System trong Spring Boot

### Spring Initializr

Dùng Spring Initializr, ta sẽ tạo cấu trúc project.

- Ở đây ta chọn kiểu project là Gradle.
- Sau đó điền Metadata của project gồm: Group Id, Artifact Id, Name, Description, Java version.
- Đồng thời, ta thêm mọi dependency Gradle cần thiết, có thể thấy trong file `build.gradle`.

![Project Metadata](https://media.geeksforgeeks.org/wp-content/uploads/20240514184257/Screenshot-(7)-(1).png)

> *Ghi chú của người dịch: bài gốc không trình bày `application.properties`. Nếu không cấu hình gì, Spring Boot kết nối tới MongoDB ở `localhost:27017`, database `test`; có thể đổi bằng ví dụ `spring.data.mongodb.uri=mongodb://localhost:27017/bookinventory`.*

## Tầng Model

Ở đây ta tạo một class POJO để xử lý thao tác cơ sở dữ liệu cùng với interface repository. Class POJO tên là `Book`, và ta dùng một dependency là Lombok, có sẵn trong Spring Boot. Nó được dùng để sinh constructor có tham số và không tham số, thông qua `@Data`, `@AllArgsConstructor`, `@NoArgsConstructor`, `@Document`.

**Book.java:**

```java
package com.book.inventory.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a book entity stored in the database.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "bookdata")
public class Book {
    @Id
    private String id;
    
    private String bookid;
    private String title;
    private String author;
    private String publisher;
    private String publicationYear;
    private double price;
    private String quantity;
    private String language;
    
    // Transient fields are not persisted in the database
    @Transient
    private String total;
    @Transient
    private String totalauthor;
    @Transient
    private double totalprice;
}
```

## Tầng View

Trong tầng này, ta tạo view bằng HTML, CSS và Bootstrap 5. Ta dùng framework Java Thymeleaf để kết nối tầng view và tầng controller với sự hỗ trợ của tầng model. Thymeleaf cung cấp khả năng render động cho ứng dụng: mọi thay đổi ở tầng controller được phản ánh lên tầng view. Trong tầng này ta tạo nhiều file HTML khác nhau cho các mục đích khác nhau. Dưới đây là thông tin chi tiết để bạn tham khảo.

**index.html:**

```html
<!DOCTYPE html>
<html>

<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.css">
    <link rel="shortcut icon" href="https://cdn-icons-png.flaticon.com/512/7078/7078214.png">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
    <meta charset="UTF-8">
    <title>Book Inventory</title>
</head>

<style>
    @import url('https://fonts.googleapis.com/css2?family=Poetsen+One&display=swap');

    .navbar-brand {
        font-weight: bold;
        color: white !important;
    }

    .nav-link {
        color: white !important;
        text-decoration: none;
        font-weight: 500;
        margin-left: 2rem;
    }

    #left-column {
        background-image: url('https://cdn.pixabay.com/photo/2016/12/27/19/30/book-1934675_1280.jpg');
        background-color: #f5f5f5;
        height: 90vh;
        padding: 20px;
        overflow-y: auto;
        background-size: cover;
        background-position: center;
    }

    #right-column {
        padding: 20px;
        background-color: white;
        height: 90vh;
        overflow-y: auto;
    }

    #book_text {
        margin-top: 2rem;
        font-size: 29px;
        font-family: "Poetsen One", sans-serif;
        font-weight: 200;
        font-style: normal;
        color: green;
    }

    .progress-bar-divider {
        display: flex;
    }

    .progress-bar-divider > div {
        padding: 10px;
        text-align: center;
    }

    .progress-bar-divider > div:not(:last-child) {
        border-right: 3px solid #000;
    }
</style>

<body>
    <nav class="navbar navbar-expand-sm navbar-light bg-success p-3">
        <div class="container">
            <a class="navbar-brand" href="#"><i class="fa fa-book" aria-hidden="true"></i> Book Inventory</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#collapsibleNavId"
                aria-controls="collapsibleNavId" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="collapsibleNavId">
                <ul class="navbar-nav m-auto mt-2 mt-lg-2 ">

                    <li class="nav-item">
                        <a class="nav-link active" href="/"><i class="fa fa-home" aria-hidden="true"></i> Home
                            <span class="visually-hidden">(current)</span></a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/addBook"><i class="fa fa-plus" aria-hidden="true"></i> Add Book</a>
                    </li>

                    
                    <li class="nav-item">
                        <a class="nav-link" href="/search"><i class="fa fa-search" aria-hidden="true"></i> Search
                            Book</a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/deleteBook"><i class="fa fa-trash" aria-hidden="true"></i> Delete
                            Book</a>
                    </li>
                    
                    <li class="nav-item">
                        <a class="nav-link" href="/info"><i class="fa fa-info" aria-hidden="true"></i> Other Info</a>
                    </li>

                </ul>
            </div>
        </div>
    </nav>

    <main class="container-fluid">
        <div class="row">
            <div class="col-md-6 p-0" id="left-column">
            </div>
            <div class="col-md-6" id="right-column">
                <div class="p-5 text text-center">
                    <p class="text" id="book_text">When I look back, I am so impressed again with the life-giving power
                        of literature. If I were a young person today, trying to gain a sense of myself in the world, I
                        would do that again by reading, just as I did when I was young.</p>
                    <br><br><br>
                    <div class="row p-3 mt-5 progress-bar-divider">
                        <div class="col-sm-4">
                            <h4 class="text text-success">Book</h4>
                        </div>
                        <div class="col-sm-4">
                            <h4 class="text text-success">Read</h4>
                        </div>
                        <div class="col-sm-4">
                            <h4 class="text text-success">Knowledge</h4>
                        </div>
                    </div>

                </div>
            </div>
        </div>
    </main>

</body>

</html>
```

**Kết quả:**

Dưới đây là trang index của project.

![Index Page](https://media.geeksforgeeks.org/wp-content/uploads/20240511152703/book.jpg)

**addbook.html:**

Giờ ta sẽ viết code cho tính năng thêm sách.

```html
<!DOCTYPE html>
<html>

<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.css">
    <link rel="shortcut icon" href="https://cdn-icons-png.flaticon.com/512/7078/7078214.png">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
    <meta charset="UTF-8">
    <title>Add New Book</title>
</head>

<style>
    .navbar-brand {
        font-weight: bold;
        color: white !important;
    }

    .nav-link {
        color: white !important;
        text-decoration: none;
        font-weight: 500;
        margin-left: 2rem;
    }

    form {
        height: auto;
        box-shadow: rgba(9, 30, 66, 0.25) 0px 4px 8px -2px, rgba(9, 30, 66, 0.08) 0px 0px 0px 1px;
    }

    #addbook {
        font-weight: 600;
        font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
    }

    label {
        font-weight: 600;
        font-size: 18px;
        color: black;
        margin-bottom: 4px;
    }
</style>

<body>

    <script>
        function generateRandomId(length) {
            const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
            let result = '';
            for (let i = 0; i < length; i++) {
                result += chars.charAt(Math.floor(Math.random() * chars.length));
            }
            return result;
        }

        document.addEventListener('DOMContentLoaded', function () {
            const bookIdInput = document.getElementById('bookid');
            bookIdInput.value = generateRandomId(8); // Set the length of the random bookid as needed
        });
    </script>

    <nav class="navbar navbar-expand-sm navbar-light bg-success p-3">
        <div class="container">
            <a class="navbar-brand" href="#"><i class="fa fa-book" aria-hidden="true"></i> Book Inventory</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#collapsibleNavId"
                aria-controls="collapsibleNavId" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="collapsibleNavId">
                <ul class="navbar-nav m-auto mt-2 mt-lg-2 ">

                    <li class="nav-item">
                        <a class="nav-link active" href="/"><i class="fa fa-home" aria-hidden="true"></i> Home
                            <span class="visually-hidden">(current)</span></a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/addBook"><i class="fa fa-plus" aria-hidden="true"></i> Add Book</a>
                    </li>

                    
                    <li class="nav-item">
                        <a class="nav-link" href="/search"><i class="fa fa-search" aria-hidden="true"></i> Search
                            Book</a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/deleteBook"><i class="fa fa-trash" aria-hidden="true"></i> Delete
                            Book</a>
                    </li>

                </ul>
            </div>
        </div>
    </nav>

    <main>
        <div class="container mt-5">

            <div th:if="${message}" class="alert alert-success mt-3 alert-dismissible fade show" role="alert">
                <span th:text="${message}"></span>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>    
            </div>

            <div th:if="${error}" class="alert alert-danger mt-3 alert-dismissible fade show" role="alert">
                <span th:text="${error}"></span>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>    
            </div>

            <form th:action="@{/addBook}" method="post" class="form-control p-3">
                <h2 class="text text-success text-center p-3 mb-5" id="addbook"><strong>Add New Book</strong></h2>
                <div class="row p-4">
                    <div class="col-sm-6">
                        <div class="mb-3">
                            <label>Book Id</label>
                            <input type="text" class="form-control" id="bookid" name="bookid" th:value="${book.bookid}" readonly required/>
                        </div>
                        <div class="mb-3">
                            <label>Book Title</label>
                            <input type="text" class="form-control" id="title" name="title" th:value="${book.title}" required/>
                        </div>
                        <div class="mb-3">
                            <label>Author Name</label>
                            <input type="text" class="form-control" id="author" name="author"
                                th:value="${book.author}" required/>
                        </div>
                        <div class="mb-3">
                            <label>Publisher</label>
                            <input type="text" class="form-control" id="publisher" name="publisher"
                                th:value="${book.publisher}" required/>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="mb-3">
                            <label>Publication Year</label>
                            <input type="text" class="form-control" id="publicationYear" name="publicationYear"
                                th:value="${book.publicationYear}" required/>
                        </div>
                        <div class="mb-3">
                            <label>Book Price</label>
                            <input type="text" class="form-control" id="price" name="price" th:value="${book.price}" required/>
                        </div>
                        <div class="mb-3">
                            <label>Book Quantity</label>
                            <input type="text" class="form-control" id="quantity" name="quantity"
                                th:value="${book.quantity}" required/>
                        </div>
                        <div class="mb-3">
                            <label>Language</label>
                            <input type="text" class="form-control" id="language" name="language"
                                th:value="${book.language}" required/>
                        </div>
                    </div>
                </div>
                <button class="btn btn-success text text-light text-bold mb-2" type="submit"
                    style="margin-left: 1.6rem; font-weight: bolder; font-size: 20px;">Add Book</button>
            </form>

        </div>
    </main>
</body>

</html>
```

**Kết quả:**

Dưới đây là hình tính năng Add New Book của project.

![Add New Book](https://media.geeksforgeeks.org/wp-content/uploads/20240511152853/book-add.png)

**search.html:**

Giờ ta sẽ viết code cho tính năng tìm kiếm của project.

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.css">
    <link rel="shortcut icon" href="https://cdn-icons-png.flaticon.com/512/7078/7078214.png">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
    <meta charset="UTF-8">
    <title>Search Book Details</title>
</head>

<style>
    .navbar-brand {
        font-weight: bold;
        color: white !important;
    }

    .nav-link {
        color: white !important;
        text-decoration: none;
        font-weight: 500;
        margin-left: 2rem;
    }
    label{
        font-size: 15px;
        color: black;
        font-weight: 600;
    }
    th{
        text-transform: capitalize !important;
        color: white;
    }
</style>

<body>
    <nav class="navbar navbar-expand-sm navbar-light bg-success p-3">
        <div class="container">
            <a class="navbar-brand" href="#"><i class="fa fa-book" aria-hidden="true"></i> Book Inventory</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#collapsibleNavId"
                aria-controls="collapsibleNavId" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="collapsibleNavId">
                <ul class="navbar-nav m-auto mt-2 mt-lg-2 ">

                    <li class="nav-item">
                        <a class="nav-link active" href="/"><i class="fa fa-home" aria-hidden="true"></i> Home
                            <span class="visually-hidden">(current)</span></a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/addBook"><i class="fa fa-plus" aria-hidden="true"></i> Add Book</a>
                    </li>

                   
                    <li class="nav-item">
                        <a class="nav-link" href="/search"><i class="fa fa-search" aria-hidden="true"></i> Search
                            Book</a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/deleteBook"><i class="fa fa-trash" aria-hidden="true"></i> Delete
                            Book</a>
                    </li>

                </ul>
            </div>
        </div>
    </nav>
    
    <main>
        <div class="container mt-5">
            <div class="search_data mt-5">
                <h5 class="text text-success mt-4 mb-2">Search Book Information</h5>
                <form th:action="@{/search}" method="post" class="form-control mt-5 mb-4 mb-3">
                    <div class="row p-3">
                        <label for="bookId" class="p-2">Book Id</label>
                        <input type="text" id="bookId" name="bookid" class="form-control" required placeholder="Enter Book Id">
                    </div>
                    <button type="submit" class="btn btn-primary mt-2 mb-3">Search Book</button>
                </form>
            </div>
            <div th:if="${book != null}" class="table-responsive">
                <table id="bookTable" class="table table-bordered">
                    <thead class="bg-success">
                    
                        <th>book id</th>
                        <th>title</th>
                        <th>author</th>
                        <th>publisher</th>
                        <th>publicationYear</th>
                        <th>price</th>
                        <th>quantity</th>
                        <th>language</th>
                    </thead>
                    <tbody>
                        <tr>                  
                            <td th:text="${book.bookid}"></td>
                            <td th:text="${book.title}"></td>
                            <td th:text="${book.author}"></td>
                            <td th:text="${book.publisher}"></td>
                            <td th:text="${book.publicationYear}"></td>
                            <td th:text="${book.price}"></td>
                            <td th:text="${book.quantity}"></td>
                            <td th:text="${book.language}"></td>
                        </tr>
                    </tbody>
                </table>
            </div>
            <div class="alert alert-danger mt-3 alert-dismissible fade show" role="alert" th:if="${errorMessage}">
                <span th:text="${errorMessage}"></span>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>    
            </div>
        </div>
    </main>
</body>
</html>
```

**Kết quả:**

Dưới đây là màn hình tìm kiếm thông tin sách.

![Search Book Information](https://media.geeksforgeeks.org/wp-content/uploads/20240511153034/book-search.png)

**deletebook.html:**

Giờ ta sẽ viết code để xóa sách.

```html
<!DOCTYPE html>
<html>
<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.css">
    <link rel="shortcut icon" href="https://cdn-icons-png.flaticon.com/512/7078/7078214.png">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
<meta charset="UTF-8">
<title>Delete Book</title>
</head>

<style>
    .navbar-brand {
        font-weight: bold;
        color: white !important;
    }

    .nav-link {
        color: white !important;
        text-decoration: none;
        font-weight: 500;
        margin-left: 2rem;
    }
    label{
        font-size: 15px;
        color: black;
        font-weight: 600;
    }
</style>
<body>
    <nav class="navbar navbar-expand-sm navbar-light bg-success p-3">
        <div class="container">
            <a class="navbar-brand" href="#"><i class="fa fa-book" aria-hidden="true"></i> Book Inventory</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#collapsibleNavId"
                aria-controls="collapsibleNavId" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="collapsibleNavId">
                <ul class="navbar-nav m-auto mt-2 mt-lg-2 ">

                    <li class="nav-item">
                        <a class="nav-link active" href="/"><i class="fa fa-home" aria-hidden="true"></i> Home
                            <span class="visually-hidden">(current)</span></a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/addBook"><i class="fa fa-plus" aria-hidden="true"></i> Add Book</a>
                    </li>

                    
                    <li class="nav-item">
                        <a class="nav-link" href="/search"><i class="fa fa-search" aria-hidden="true"></i> Search
                            Book</a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/deleteBook"><i class="fa fa-trash" aria-hidden="true"></i> Delete
                            Book</a>
                    </li>
                    
                    
                </ul>
            </div>
        </div>
    </nav>
    
    <main>
        <div class="container mt-5">
            <div class="search_data mt-5">
                <h5 class="text text-success mt-4 mb-2">Search Book Information & Delete</h5>
                <form th:action="@{/deleteBook}" method="post" class="form-control p-3 mt-4 mb-3">
                    <div class="row p-3">
                        <label for="" class="p-2">Book Id</label>
                        <input type="text" name="bookid" id="" class="form-control" required placeholder="Enter Book Id">
                    </div>
                    <button class="btn btn-danger mt-2 mb-3">Delete Book</button>
                </form>
            </div>
            
            <div class="alert alert-success mt-3 alert-dismissible fade show" role="alert" th:if="${successMessage}">
                <span th:text="${successMessage}"></span>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>    
            </div>
            
            <div class="alert alert-danger mt-3 alert-dismissible fade show" role="alert" th:if="${errorMessage}">
                <span th:text="${errorMessage}"></span>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>    
            </div>
        </div>
    </main>
</body>
</html>
```

**Kết quả:**

Dưới đây là màn hình xóa sách theo Id.

![Delete Book](https://media.geeksforgeeks.org/wp-content/uploads/20240511153153/book-delete.png)

**info.html:**

Giờ ta sẽ viết code cho thông tin sách.

```html
<!DOCTYPE html>
<html>
<head>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.css">
    <link rel="shortcut icon" href="https://cdn-icons-png.flaticon.com/512/7078/7078214.png">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>

<style>
    .navbar-brand {
        font-weight: bold;
        color: white !important;
    }

    .nav-link {
        color: white !important;
        text-decoration: none;
        font-weight: 500;
        margin-left: 2rem;
    }
</style>

<body>
    <nav class="navbar navbar-expand-sm navbar-light bg-success p-3">
        <div class="container">
            <a class="navbar-brand" href="#"><i class="fa fa-book" aria-hidden="true"></i> Book Inventory</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#collapsibleNavId"
                aria-controls="collapsibleNavId" aria-expanded="false" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="collapsibleNavId">
                <ul class="navbar-nav m-auto mt-2 mt-lg-2 ">

                    <li class="nav-item">
                        <a class="nav-link active" href="/"><i class="fa fa-home" aria-hidden="true"></i> Home
                            <span class="visually-hidden">(current)</span></a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/addBook"><i class="fa fa-plus" aria-hidden="true"></i> Add Book</a>
                    </li>

                    
                    <li class="nav-item">
                        <a class="nav-link" href="/search"><i class="fa fa-search" aria-hidden="true"></i> Search
                            Book</a>
                    </li>

                    <li class="nav-item">
                        <a class="nav-link" href="/deleteBook"><i class="fa fa-trash" aria-hidden="true"></i> Delete
                            Book</a>
                    </li>
                    
                    <li class="nav-item">
                        <a class="nav-link" href="/info"><i class="fa fa-info" aria-hidden="true"></i> Other Info</a>
                    </li>

                </ul>
            </div>
        </div>
    </nav>
    
    <main>
        <div class="container p-5 mt-5" style="background-color: rgb(223, 255, 233);">
            <div class="row">
                <div class="col-sm-4 p-4 mt-2 mb-2 text-center">
                   <h3 class="text text-success"> Total Books</h3>
                   <h1 th:text="${totalBooks}"></h1>
                </div>
                <div class="col-sm-4 p-4 mt-2 mb-2 text-center">
                    <h3 class="text text-success"> Total Books Price</h3>
                    <h1 th:text="${totalBooksPrice}"></h1>
                </div>
                <div class="col-sm-4 p-4 mt-2 mb-2 text-center">
                    <h3 class="text text-success"> Total Authors</h3>
                    <h1 th:text="${totalAuthors}"></h1>
                </div>
            </div>
        </div>

        <div class="container mt-5">
            <div class="table-responsive ">
                <table class="table mt-4 table-bordered">
                    <thead class="bg-success">
                        <tr>
                            <th>Book ID</th>
                            <th>Title</th>
                            <th>Author</th>
                            <th>Publisher</th>
                            <th>Publication Year</th>
                            <th>Price</th>
                            <th>Quantity</th>
                            <th>Language</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr th:each="book : ${books}">
                            <td th:text="${book.bookid}"></td>
                            <td th:text="${book.title}"></td>
                            <td th:text="${book.author}"></td>
                            <td th:text="${book.publisher}"></td>
                            <td th:text="${book.publicationYear}"></td>
                            <td th:text="${book.price}"></td>
                            <td th:text="${book.quantity}"></td>
                            <td th:text="${book.language}"></td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</body>
</html>
```

**Kết quả:**

Dưới đây là màn hình tổng số sách, tổng giá và tổng số tác giả.

![All book Information](https://media.geeksforgeeks.org/wp-content/uploads/20240511153314/info.png)

## Tầng Controller

Trong Book Inventory System, ta tạo một class Controller tên `BookController` bằng annotation `@Controller` của Spring. Class này dùng để định nghĩa các endpoint API để gọi API qua trình duyệt web. Ở đây mỗi API có kiểu request khác nhau như GET, POST. Nó chứa toàn bộ business logic và hiển thị kết quả lên trang web bằng framework Thymeleaf.

**BookRepo.java:**

```java
package com.book.inventory.app.repo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.book.inventory.app.domain.Book;

@Repository
public interface BookRepo extends MongoRepository<Book, String> {
    Book findByBookid(String bookid);

    void deleteByBookid(String bookid);
}
```

**BookController.java:**

```java
package com.book.inventory.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.book.inventory.app.domain.Book;
import com.book.inventory.app.repo.BookRepo;

/**
 * Controller class responsible for handling HTTP requests related to books.
 */
@Controller
public class BookController {
    
    @Autowired
    private BookRepo repo;
    
    /**
     * Displays the index page.
     */
    @GetMapping("/")
    public String showIndex(Model model) {
        model.addAttribute("book", new Book());
        return "index";
    }
    
    /**
     * Displays the page for adding a new book.
     */
    @GetMapping("/addBook")
    public String showaddBook(Model model) {
        model.addAttribute("book", new Book());
        return "addbook";
    }
    
    /**
     * Displays the page for updating a book.
     */
    @GetMapping("/updateBook")
    public String showupdateBook(Model model) {
        model.addAttribute("book", new Book());
        return "updatebook";
    }
    
    /**
     * Displays the page for deleting a book.
     */
    @GetMapping("/deleteBook")
    public String showdeleteBook(Model model) {
        model.addAttribute("book", new Book());
        return "deletebook";
    }
    
    /**
     * Displays the page for searching a book.
     */
    @GetMapping("/search")
    public String searchBook(Model model) {
        model.addAttribute("book", new Book());
        return "search";
    }
    
    /**
     * Displays information about the books.
     */
    @GetMapping("/info")
    public String getInfo(Model model) {
        long totalBooks = repo.count();
        double totalBooksPrice = repo.findAll().stream().mapToDouble(Book::getPrice).sum();
        long totalAuthors = repo.findAll().stream().map(Book::getAuthor).distinct().count();
        
        // Fetch all books from the repository
        List<Book> books = repo.findAll();
        
        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("totalBooksPrice", totalBooksPrice);
        model.addAttribute("totalAuthors", totalAuthors);
        model.addAttribute("books", books); 
        
        return "info";
    }
    
    /**
     * Saves a new book to the database.
     */
    @PostMapping("/addBook")
    public String saveBook(@ModelAttribute Book book, Model model) {
        try {
            repo.save(book);
            model.addAttribute("message", "Book added successfully.");
        } catch (Exception e) {
            model.addAttribute("error", "Failed to add book: " + e.getMessage());
        }
        return "addBook";
    }
    
    /**
     * Searches for a book in the database.
     */
    @PostMapping("/search")
    public String searchBook(@ModelAttribute Book book, Model model) {
        Book foundBook = repo.findByBookid(book.getBookid());

        if (foundBook != null) {
            model.addAttribute("book", foundBook);
            model.addAttribute("errorMessage", null);
        } else {
            model.addAttribute("book", null);
            model.addAttribute("errorMessage", "Book not found!");
        }

        return "search";
    }
    
    /**
     * Deletes a book from the database.
     */
    @PostMapping("/deleteBook")
    public String deleteBook(@ModelAttribute Book book, Model model) {
        String bookId = book.getBookid();
        Book deleteBook = repo.findByBookid(bookId);

        if (deleteBook != null) {
            repo.delete(deleteBook);
            model.addAttribute("book", deleteBook);
            model.addAttribute("successMessage", "Book Deleted Successfully");
        } else {
            model.addAttribute("book", null);
            model.addAttribute("errorMessage", "Book not found!");
        }
        return "deletebook";
    }
}
```

> *Ghi chú của người dịch:*
>
> - *`saveBook()` trả về view `"addBook"` nhưng file template là `addbook.html`. Trên Windows (khi chạy trong IDE) điều này có thể vẫn chạy, nhưng trên Linux/macOS hoặc khi chạy từ file jar thì tên phân biệt hoa thường và sẽ báo lỗi không tìm thấy template. Nên trả về `"addbook"`.*
> - *`/updateBook` trả về view `updatebook`, nhưng bài không cung cấp file `updatebook.html`.*
> - *`getInfo()` gọi `repo.findAll()` ba lần; có thể gọi một lần rồi tính các tổng từ danh sách đó.*
> - *`price` của `Book` là `double`; nếu người dùng nhập ký tự không phải số vào ô giá, việc binding sẽ lỗi (400).*

Trong class Controller ở trên, ta có các endpoint API khác nhau cho các mục đích khác nhau trong project. Dưới đây là thông tin chi tiết về các API đó.

### Thông tin các API

Trong ứng dụng này, ta dùng nhiều loại API với các mapping khác nhau cho các mục đích khác nhau. Dưới đây là thông tin chi tiết từng API cùng kết quả liên quan để hiểu rõ hơn.

#### 1. @GetMapping("/")

API này dùng để hiển thị trang chủ mặc định cho người dùng khi họ truy cập URL này qua trình duyệt. Kiểu mapping là GET Mapping, nhờ đó người dùng có thể xem trang HTML.

Endpoint API để hiển thị trang index:

```
http://localhost:8080/
```

```java
@GetMapping("/")
    public String showIndex(Model model) {
        model.addAttribute("book", new Book());
        return "index";
    }
```

#### 2. @GetMapping("/addBook")

API này dùng để hiển thị trang Add New Book cho người dùng khi họ truy cập URL này qua trình duyệt. Kiểu mapping là GET Mapping, nhờ đó người dùng có thể xem trang HTML.

Endpoint API để hiển thị trang thêm sách mới:

```
http://localhost:8080/addBook
```

```java
@GetMapping("/addBook")
    public String showaddBook(Model model) {
        model.addAttribute("book", new Book());
        return "addbook";
    }
```

#### 3. @GetMapping("/deleteBook")

API này dùng để hiển thị trang Delete Book cho người dùng khi họ truy cập URL này qua trình duyệt. Kiểu mapping là GET Mapping, nhờ đó người dùng có thể xem trang HTML.

Endpoint API để hiển thị trang xóa sách:

```
http://localhost:8080/deleteBook
```

```java
,@GetMapping("/deleteBook")
    public String showdeleteBook(Model model) {
        model.addAttribute("book", new Book());
        return "deletebook";
    }
```

> *Ghi chú của người dịch: dấu phẩy ở đầu `,@GetMapping` là lỗi gõ trong bài gốc; trong `BookController.java` đầy đủ ở trên không có dấu này.*

#### 4. @GetMapping("/search")

API này dùng để hiển thị trang Search Book cho người dùng khi họ truy cập URL này qua trình duyệt. Kiểu mapping là GET Mapping, nhờ đó người dùng có thể xem trang HTML.

Endpoint API để hiển thị trang tìm sách:

```
http://localhost:8080/search
```

```java
    @GetMapping("/search")
    public String searchBook(Model model) {
        model.addAttribute("book", new Book());
        return "search";
    }
```

#### 5. @GetMapping("/info")

API này dùng để hiển thị thông tin liên quan tới sách cho người dùng khi họ truy cập URL này qua trình duyệt. Kiểu mapping là GET Mapping, nhờ đó người dùng có thể xem trang HTML.

Endpoint API của toàn bộ thông tin sách:

```
http://localhost:8080/info
```

```java
    @GetMapping("/info")
    public String getInfo(Model model) {
        long totalBooks = repo.count();
        double totalBooksPrice = repo.findAll().stream().mapToDouble(Book::getPrice).sum();
        long totalAuthors = repo.findAll().stream().map(Book::getAuthor).distinct().count();
        
        // Fetch all books from the repository
        List<Book> books = repo.findAll();
        
        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("totalBooksPrice", totalBooksPrice);
        model.addAttribute("totalAuthors", totalAuthors);
        model.addAttribute("books", books); 
        
        return "info";
    }
```

Toàn bộ thông tin sách:

![info](https://media.geeksforgeeks.org/wp-content/uploads/20240511163243/info.jpg)

#### 6. @PostMapping("/addBook")

API này dùng để lưu thông tin sách vào cơ sở dữ liệu khi người dùng gửi request tới URL này qua trình duyệt. Kiểu mapping là POST Mapping. Khi dữ liệu được lưu thành công vào MongoDB, ta nhận được thông báo xác nhận. Bạn có thể quan sát trong hình kết quả bên dưới.

Endpoint API để thêm sách mới:

```
http://localhost:8080/addBook
```

```java
    @PostMapping("/addBook")
    public String saveBook(@ModelAttribute Book book, Model model) {
        try {
            repo.save(book);
            model.addAttribute("message", "Book added successfully.");
        } catch (Exception e) {
            model.addAttribute("error", "Failed to add book: " + e.getMessage());
        }
        return "addBook";
    }
```

Thêm sách mới:

![Add New Book](https://media.geeksforgeeks.org/wp-content/uploads/20240511163825/book-add.png)

#### 7. @PostMapping("/search")

API này dùng để tìm thông tin sách trong cơ sở dữ liệu theo Book ID khi người dùng gửi request tới URL này qua trình duyệt. Kiểu mapping là POST Mapping. Khi Book Id tồn tại, thông tin sách được hiển thị trong bảng; ngược lại hiển thị thông báo lỗi.

Endpoint API để tìm sách:

```
http://localhost:8080/search
```

```java
    @PostMapping("/search")
    public String searchBook(@ModelAttribute Book book, Model model) {
        Book foundBook = repo.findByBookid(book.getBookid());

        if (foundBook != null) {
            model.addAttribute("book", foundBook);
            model.addAttribute("errorMessage", null);
        } else {
            model.addAttribute("book", null);
            model.addAttribute("errorMessage", "Book not found!");
        }

        return "search";
    }
```

Sau khi tìm với Book Id đúng, thông tin sách được tìm thấy.

![Book Found](https://media.geeksforgeeks.org/wp-content/uploads/20240511164338/search1.png)

Sau khi tìm sách theo Id, không tìm thấy sách:

![Book Not Found](https://media.geeksforgeeks.org/wp-content/uploads/20240511164414/search2.png)

#### 8. @PostMapping("/deleteBook")

API này dùng để xóa thông tin sách trong cơ sở dữ liệu theo Book ID khi người dùng gửi request tới URL này qua trình duyệt. Kiểu mapping là POST Mapping. Khi Book Id tồn tại, thông tin sách bị xóa khỏi bảng; ngược lại hiển thị thông báo lỗi.

Endpoint API để xóa sách:

```
http://localhost:8080/deleteBook
```

```java
    @PostMapping("/deleteBook")
    public String deleteBook(@ModelAttribute Book book, Model model) {
        String bookId = book.getBookid();
        Book deleteBook = repo.findByBookid(bookId);

        if (deleteBook != null) {
            repo.delete(deleteBook);
            model.addAttribute("book", deleteBook);
            model.addAttribute("successMessage", "Book Deleted Successfully");
        } else {
            model.addAttribute("book", null);
            model.addAttribute("errorMessage", "Book not found!");
        }
        return "deletebook";
    }
```

Xóa sách thành công:

![Book Deleted](https://media.geeksforgeeks.org/wp-content/uploads/20240511164851/delete.png)
