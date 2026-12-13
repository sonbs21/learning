# Servlet: Request, Response và Session

> Nguồn: https://www.geeksforgeeks.org/advance-java/servlet-request-response-and-session/

Servlet là một công nghệ phía server chạy trên web server. Servlet được dùng để xử lý request của client nhận được từ web server, xử lý request đó, tạo response rồi gửi response trở lại web server.

Trách nhiệm của Servlet như sau:

- Servlet hoạt động ở phía server
- Dùng để xử lý request của client và tạo response tương ứng.
- Quản lý việc điều phối request (request dispatching) (ví dụ: chuyển tiếp request đó sang một servlet khác).

### Kiến trúc Servlet

![http_request](https://media.geeksforgeeks.org/wp-content/uploads/20250624121353345894/http_request.webp)
*Cách Servlet hoạt động*

**Quá trình thực thi Servlet:**

- Client gửi một HTTP request bằng một HTTP method.
- Web server nhận request và xử lý request đó.
- Web server chuyển request tới servlet tương ứng.
- Servlet xử lý request và tạo response tương ứng dưới dạng output.
- Servlet container gửi response đã tạo về web server.
- Và web server trả response về cho client.

## 1. HttpServletRequest

`HttpServletRequest` là một interface kế thừa interface `ServletRequest`. Nó được dùng để xử lý request của client, và dùng để truy cập, quản lý dữ liệu form.

**Ví dụ:**

```java
public void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException  {
String sname = req.getParameter("name"); 
String spass= req.getParameter("pass");
//These lines extract the values of the input fields with names like name and pass from the form.
}
```

### Các method của HttpServletRequest

**1. getParameter():** method `getParameter()` dùng để lấy dữ liệu form được gửi lên server bằng các HTTP request method như GET và POST.

```java
String user = request.getParameter("username");
String pass = request.getParameter("password");
```

**2. getRequestDispatcher():** method này dùng để điều phối (dispatch) một request từ servlet này sang servlet khác.

```java
RequestDispatcher rd = request.getRequestDispatcher("nextservlet");
rd.forward(request, response);
```

**3. getMethod():** method này thuộc interface `HttpServletRequest`, dùng để biết client đã dùng HTTP method nào cho một request.

```java
String m1= request.getMethod();
if (m1.equals("post")) {
 // handle form submission
} else if (m1.equals("GET")) {
// handle page display
}
```

**4. getRequestURI():** là một method của interface `HttpServletRequest`, dùng để lấy phần URL biểu diễn đường dẫn của tài nguyên được yêu cầu, không bao gồm query string.

```java
String uri = request.getRequestURI();
System.out.println(uri);
```

## 2. HttpServletResponse

`HttpServletResponse` là một interface dùng để gửi response từ server về client. Các trách nhiệm chính của nó gồm:

- Ghi dữ liệu response (HTML, JSON, file, …)
- Đặt response header và status code
- Xác định content type của response (ví dụ: `text/html`, `application/json`)

**Ví dụ:**

```java
public void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
  resp.setContentType("text/html"); // it is html file.  
 String name = req.getParameter("name"); 
 }
```

### Các method của HttpServletResponse

**1. setContentType(String type):** method này đặt content type cho response gửi về client.

```java
response.setContentType("text/html");
```

**2. setStatus(int statusCode):** dùng để đặt HTTP status code.

```java
public void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException { 
resp.setStatus(302); 
}
```

**3. sendRedirect(String location):** method `sendRedirect` dùng để chuyển request sang một tài nguyên khác như servlet hoặc trang JSP.

```java
response.sendRedirect("anotherServlet"); // Redirects to anotherservlet
response.sendRedirect("https://www.facebook.com/"); // Redirects to an external URL
```

**4. addCookie():** method `addCookie()` dùng để gửi một cookie từ web server tới client.

```java
Cookie userCookie = new Cookie("username", "vishnu");
response.addCookie(userCookie); // Adds the cookie to the response object
```

## 3. HttpSession

`HttpSession` là một interface cho phép server lưu dữ liệu riêng của từng người dùng và duy trì trạng thái qua nhiều HTTP request.

**Cách dùng HttpSession:**

```java
HttpSession session = request.getSession();//it return the current session.
session.setAttribute("user", username);
```

### Các method của HttpSession

**1. getSession():** method này dùng để lấy đối tượng `HttpSession`. Nếu request chưa có session thì một đối tượng session mới sẽ được tạo.

```java
HttpSession s = request.getSession(); // used to Gets or creates a session
s.setAttribute("username", "vishnu"); // it Stores the data in the session object
```

**2. setAttribute(String name, Object value):** dùng để đặt/lưu một attribute trong phạm vi (scope) session của một servlet.

```java
HttpSession session = request.getSession();
session.setAttribute("user", "vishnu"); // Stores user in session
```

**3. getAttribute(String name):** dùng để lấy một attribute từ phạm vi session.

```java
HttpSession session = request.getSession();
String name = (String) session.getAttribute("name");
```

**4. invalidate():** dùng để kết thúc đối tượng session.

```java
HttpSession session = request.getSession();
session.invalidate(); // Ends the session
```
