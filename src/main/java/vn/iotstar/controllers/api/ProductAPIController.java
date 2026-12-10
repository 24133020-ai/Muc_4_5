package vn.iotstar.controllers.api;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Product;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.model.Response;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

/** RESTful API cho Product (AJAX gọi bằng jQuery $.ajax). Tên tham số theo bài giảng: imageFile, unitPrice, discount... */
@RestController
@RequestMapping(path = "/api/product")
public class ProductAPIController {

    private final IProductService productService;
    private final IStorageService storageService;

    public ProductAPIController(IProductService productService, IStorageService storageService) {
        this.productService = productService;
        this.storageService = storageService;
    }

    // GET /api/product  -> tất cả product
    @GetMapping
    public ResponseEntity<Response> getAllProduct() {
        return ResponseEntity.ok(new Response(true, "Thành công", productService.findAll()));
    }

    // GET /api/product/search?name=&categoryId=&page=0&size=5  -> tìm kiếm + phân trang (page từ 0)
    @GetMapping("/search")
    public ResponseEntity<Response> search(@RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        return ResponseEntity.ok(new Response(true, "Thành công",
                PageResult.of(productService.search(name, categoryId, page, size))));
    }

    // POST /api/product/getProduct  (id)  -> 1 product
    @PostMapping("/getProduct")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", product.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Response(false, "Không tìm thấy Product", null));
    }

    // POST /api/product/addProduct  (multipart)
    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addProduct(@RequestParam("productName") String productName,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(name = "discount", defaultValue = "0") Double discount,
            @RequestParam(name = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(name = "quantity", defaultValue = "0") Integer quantity,
            @RequestParam(name = "status", defaultValue = "1") Integer status) {

        String imageName = storageService.storeImage(imageFile);
        try {
            ProductInput input = build(null, productName, unitPrice, discount, description, categoryId, quantity,
                    status, imageName);
            return ResponseEntity.ok(new Response(true, "Thêm thành công", productService.create(input)));
        } catch (RuntimeException e) {
            storageService.deleteQuietly(imageName); // thêm lỗi -> bỏ file vừa upload
            throw e;
        }
    }

    // PUT /api/product/updateProduct  (multipart, imageFile không bắt buộc)
    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateProduct(@RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(name = "discount", defaultValue = "0") Double discount,
            @RequestParam(name = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(name = "quantity", defaultValue = "0") Integer quantity,
            @RequestParam(name = "status", defaultValue = "1") Integer status) {

        String imageName = storageService.storeImage(imageFile);
        try {
            ProductInput input = build(productId, productName, unitPrice, discount, description, categoryId,
                    quantity, status, imageName);
            return ResponseEntity.ok(new Response(true, "Cập nhật thành công", productService.update(input)));
        } catch (RuntimeException e) {
            storageService.deleteQuietly(imageName);
            throw e;
        }
    }

    // DELETE /api/product/deleteProduct?productId=1
    @DeleteMapping("/deleteProduct")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        return ResponseEntity.ok(new Response(true, "Xóa thành công", productService.remove(productId)));
    }

    private ProductInput build(Long productId, String name, Double unitPrice, Double discount, String description,
            Long categoryId, Integer quantity, Integer status, String images) {
        ProductInput in = new ProductInput();
        in.setProductId(productId);
        in.setProductName(name);
        in.setUnitPrice(unitPrice);
        in.setDiscount(discount);
        in.setDescription(description);
        in.setCategoryId(categoryId);
        in.setQuantity(quantity);
        in.setStatus(status);
        in.setImages(images);
        return in;
    }
}
