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

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

/** RESTful API cho Category (AJAX gọi bằng jQuery $.ajax). Lỗi nghiệp vụ -> GlobalExceptionHandler. */
@RestController
@RequestMapping(path = "/api/category")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    public CategoryAPIController(ICategoryService categoryService, IStorageService storageService) {
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    // GET /api/category  -> tất cả category
    @GetMapping
    public ResponseEntity<Response> getAllCategory() {
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    // GET /api/category/search?name=&page=0&size=5  -> tìm kiếm + phân trang (page từ 0)
    @GetMapping("/search")
    public ResponseEntity<Response> search(@RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        return ResponseEntity
                .ok(new Response(true, "Thành công", PageResult.of(categoryService.search(name, page, size))));
    }

    // POST /api/category/getCategory  (id)  -> 1 category
    @PostMapping(path = "/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return ResponseEntity.ok(new Response(true, "Thành công", category.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Response(false, "Không tìm thấy Category", null));
    }

    // POST /api/category/addCategory  (multipart: categoryName, icon)
    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addCategory(@RequestParam("categoryName") String categoryName,
            @RequestParam(name = "icon", required = false) MultipartFile icon) {

        String iconName = storageService.storeImage(icon); // null nếu không chọn file
        try {
            CategoryInput input = new CategoryInput();
            input.setCategoryName(categoryName);
            input.setIcon(iconName);
            Category category = categoryService.create(input);
            return ResponseEntity.ok(new Response(true, "Thêm thành công", category));
        } catch (RuntimeException e) {
            storageService.deleteQuietly(iconName); // thêm lỗi (vd trùng tên) -> bỏ file vừa upload
            throw e;
        }
    }

    // PUT /api/category/updateCategory  (multipart: categoryId, categoryName, icon - không bắt buộc)
    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateCategory(@RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(name = "icon", required = false) MultipartFile icon) {

        String iconName = storageService.storeImage(icon);
        try {
            CategoryInput input = new CategoryInput();
            input.setCategoryId(categoryId);
            input.setCategoryName(categoryName);
            input.setIcon(iconName);
            Category category = categoryService.update(input);
            return ResponseEntity.ok(new Response(true, "Cập nhật thành công", category));
        } catch (RuntimeException e) {
            storageService.deleteQuietly(iconName);
            throw e;
        }
    }

    // DELETE /api/category/deleteCategory?categoryId=1
    @DeleteMapping(path = "/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Category removed = categoryService.remove(categoryId);
        return ResponseEntity.ok(new Response(true, "Xóa thành công", removed));
    }
}
