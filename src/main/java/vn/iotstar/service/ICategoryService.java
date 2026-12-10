package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;

public interface ICategoryService {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    /** Tìm theo tên (chứa từ khóa) + phân trang. page tính từ 0. */
    Page<Category> search(String name, Integer page, Integer size);

    Category create(CategoryInput input);

    Category update(CategoryInput input);

    /** Xóa; ném BusinessException nếu không tìm thấy hoặc Category còn sản phẩm. */
    Category remove(Long id);
}
