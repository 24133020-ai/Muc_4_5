# springboot3-ajax-graphql

CRUD **Product** và **Category** bằng **RESTful API + AJAX** và bằng **GraphQL + AJAX**, hiển thị trên **Thymeleaf** (Layout Dialect).
Công nghệ: Spring Boot 3.5.0, Java 17+, Spring Data JPA, SQL Server, Spring for GraphQL, jQuery 3.6, Bootstrap 5.

## 1. Chuẩn bị

- JDK 17 trở lên, Maven 3.9, SQL Server (đang chạy ở `localhost:1433`, bật SQL Authentication, tài khoản `sa`).
- Tạo database: chạy file `sql/create-database.sql` trong SSMS (tạo database `cosmetic_api`). Nếu bạn đã tạo database này ở bài Category API trước thì dùng lại luôn, không cần tạo lại. Các bảng do Hibernate tự tạo/cập nhật.
- Mật khẩu SQL: sửa trong `src/main/resources/application.properties` (giá trị sau dấu `:` của `DB_PASSWORD`), **hoặc** tạo file `config/application.properties` (nằm cạnh `pom.xml`) chứa:
  ```
  spring.datasource.password=MAT_KHAU_THAT
  ```
  File `config/` đã nằm trong `.gitignore`, nên mật khẩu thật không bị đẩy lên GitHub.
- Nếu database còn trống, ứng dụng tự thêm 3 Category và 9 Product mẫu để trang chủ có dữ liệu.

## 2. Chạy

```
mvn clean spring-boot:run
```
hoặc trong VS Code: mở `AjaxGraphqlApplication.java` rồi bấm Run. Cổng: **8083**.

| Trang | Địa chỉ | Dùng |
|---|---|---|
| Trang chủ | http://localhost:8083/ | GraphQL + AJAX |
| Category (REST) | http://localhost:8083/admin/rest/categories | REST + AJAX |
| Product (REST) | http://localhost:8083/admin/rest/products | REST + AJAX |
| Category (GraphQL) | http://localhost:8083/admin/graphql/categories | GraphQL + AJAX |
| Product (GraphQL) | http://localhost:8083/admin/graphql/products | GraphQL + AJAX |
| GraphiQL (thử query) | http://localhost:8083/graphiql?path=/apis/graphql | công cụ thử GraphQL |

## 3. Yêu cầu bài giảng và chỗ thực hiện

| Yêu cầu | Thực hiện |
|---|---|
| Viết API REST cho CRUD Product, Category | `controllers/api/CategoryAPIController`, `ProductAPIController` |
| Render lên AJAX (CRUD) | `static/js/category-admin.js`, `product-admin.js` (chế độ `rest`) |
| Viết API GraphQL | `resources/graphql/*.graphqls`, `controllers/graphql/*` |
| Trang home: tất cả product giá thấp → cao | query `productsByPriceAsc` (`home.js`) |
| Trang home: tất cả product của 1 category | query `productsByCategory(categoryId)` (`home.js`) |
| CRUD, tìm kiếm, phân trang Product/Category bằng GraphQL | `categoriesSearch`, `productsSearch`, các mutation (cùng JS, chế độ `graphql`) |

## 4. REST API

Mọi response có dạng `{ "status": true/false, "message": "...", "body": ... }`. `page` tính từ 0.

| Method | URL | Tham số |
|---|---|---|
| GET | `/api/category` | |
| GET | `/api/category/search` | `name`, `page`, `size` |
| POST | `/api/category/getCategory` | `id` |
| POST | `/api/category/addCategory` | multipart: `categoryName`, `icon` (không bắt buộc) |
| PUT | `/api/category/updateCategory` | multipart: `categoryId`, `categoryName`, `icon` (không bắt buộc) |
| DELETE | `/api/category/deleteCategory` | `categoryId` |
| GET | `/api/product` | |
| GET | `/api/product/search` | `name`, `categoryId`, `page`, `size` |
| POST | `/api/product/getProduct` | `id` |
| POST | `/api/product/addProduct` | multipart: `productName`, `unitPrice`, `categoryId`, `discount`, `quantity`, `status`, `description`, `imageFile` |
| PUT | `/api/product/updateProduct` | như trên + `productId` |
| DELETE | `/api/product/deleteProduct` | `productId` |
| POST | `/api/upload` | multipart: `file` (trả về tên file, dùng cho GraphQL) |

## 5. GraphQL

Endpoint duy nhất: `POST /apis/graphql`. Ví dụ (dán vào GraphiQL):

```graphql
# Trang home: tất cả product, giá thấp -> cao
{ productsByPriceAsc { productId productName unitPrice category { categoryName } } }

# Product của 1 category
{ productsByCategory(categoryId: 1) { productId productName unitPrice } }

# Tìm kiếm + phân trang
{ productsSearch(name: "son", page: 0, size: 5) { content { productId productName } totalPages totalElements } }

# Thêm Category
mutation { createCategory(category: { categoryName: "Phấn mắt" }) { categoryId categoryName } }
```

GraphQL không nhận file, nên khi thêm/sửa có ảnh, JavaScript upload ảnh trước qua `/api/upload` rồi gửi **tên file** trong mutation (giống `"images": "trung.jpg"` trong bài giảng).

## 6. Lưu ý

- Không xóa được Category còn sản phẩm (có thông báo rõ ràng) để tránh xóa nhầm hàng loạt.
- Ảnh upload lưu trong thư mục `uploads/` (đã nằm trong `.gitignore`), xem qua `/images/{tên file}`.
- Cả 2 cách (REST và GraphQL) dùng chung tầng service nên hành vi và thông báo lỗi giống hệt nhau.
- Chạy lại sau khi sửa file tĩnh (js/css): `mvn clean spring-boot:run` rồi Ctrl+F5 trên trình duyệt.

## 7. Đẩy lên GitHub

```
git init
git config user.name "24133020-ai"
git config user.email "24133020@student.hcmute.edu.vn"
git add .
git status
git commit -m "AJAX REST + GraphQL: CRUD Product, Category"
git branch -M main
git remote add origin https://github.com/24133020-ai/TEN_REPO.git
git push -u origin main
```
Trước khi `git commit`, kiểm tra `git status` không có `config/`, `target/`, `uploads/`.
