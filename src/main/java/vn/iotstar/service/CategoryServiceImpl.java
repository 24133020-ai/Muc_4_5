package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.exception.BusinessException;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

/** Dùng chung cho REST controller và GraphQL controller: 2 API khác nhau nhưng cùng 1 logic. */
@Service
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final IStorageService storageService;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository,
            IStorageService storageService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.storageService = storageService;
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryName"));
    }

    @Override
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public Page<Category> search(String name, Integer page, Integer size) {
        String keyword = name == null ? "" : name.trim();
        // mới thêm hiện ở đầu danh sách -> sắp xếp theo id giảm dần
        return categoryRepository.findByCategoryNameContaining(keyword,
                PageResult.pageable(page, size, Sort.by(Sort.Direction.DESC, "categoryId")));
    }

    @Override
    @Transactional
    public Category create(CategoryInput input) {
        String name = validName(input.getCategoryName());
        if (categoryRepository.existsByCategoryName(name)) {
            throw new BusinessException("Category đã tồn tại trong hệ thống");
        }
        Category category = new Category();
        category.setCategoryName(name);
        category.setIcon(StringUtils.hasText(input.getIcon()) ? input.getIcon() : null);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category update(CategoryInput input) {
        if (input.getCategoryId() == null) {
            throw new BusinessException("Thiếu categoryId");
        }
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy Category"));

        String name = validName(input.getCategoryName());
        if (categoryRepository.existsByCategoryNameAndCategoryIdNot(name, category.getCategoryId())) {
            throw new BusinessException("Đã có Category khác trùng tên này");
        }
        category.setCategoryName(name);

        // Có icon mới -> thay icon và xóa file cũ; không có -> giữ icon cũ
        String oldIcon = category.getIcon();
        if (StringUtils.hasText(input.getIcon()) && !input.getIcon().equals(oldIcon)) {
            category.setIcon(input.getIcon());
            storageService.deleteQuietly(oldIcon);
        }
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Category remove(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy Category"));

        // Category.products có cascade ALL -> nếu xóa thẳng sẽ xóa luôn mọi sản phẩm. Chặn để tránh mất dữ liệu.
        long count = productRepository.countByCategory_CategoryId(id);
        if (count > 0) {
            throw new BusinessException("Không thể xóa: Category đang có " + count
                    + " sản phẩm. Hãy xóa hoặc chuyển các sản phẩm sang Category khác trước.");
        }
        categoryRepository.delete(category);
        storageService.deleteQuietly(category.getIcon());
        return category;
    }

    private String validName(String raw) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty()) {
            throw new BusinessException("Tên Category không được để trống");
        }
        if (name.length() > 200) {
            throw new BusinessException("Tên Category tối đa 200 ký tự");
        }
        return name;
    }
}
