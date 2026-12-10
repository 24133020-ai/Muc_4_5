package vn.iotstar.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.exception.BusinessException;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

/** Dùng chung cho REST controller và GraphQL controller. */
@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final IStorageService storageService;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository,
            IStorageService storageService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.storageService = storageService;
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "productId"));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> findAllOrderByPriceAsc() {
        return productRepository.findAll(Sort.by(Sort.Order.asc("unitPrice"), Sort.Order.asc("productId")));
    }

    @Override
    public List<Product> findByCategoryOrderByPriceAsc(Long categoryId) {
        return productRepository.findByCategoryOrderByPriceAsc(categoryId);
    }

    @Override
    public Page<Product> search(String name, Long categoryId, Integer page, Integer size) {
        String keyword = name == null ? "" : name.trim();
        Pageable pageable = PageResult.pageable(page, size, Sort.by(Sort.Direction.DESC, "productId"));
        if (categoryId == null) {
            return productRepository.findByProductNameContaining(keyword, pageable);
        }
        return productRepository.findByProductNameContainingAndCategory_CategoryId(keyword, categoryId, pageable);
    }

    @Override
    @Transactional
    public Product create(ProductInput input) {
        String name = validName(input.getProductName());
        if (productRepository.existsByProductName(name)) {
            throw new BusinessException("Sản phẩm này đã tồn tại trong hệ thống");
        }
        Product product = new Product();
        apply(product, input, name);
        product.setImages(StringUtils.hasText(input.getImages()) ? input.getImages() : null);
        product.setCreateDate(new Date());
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product update(ProductInput input) {
        if (input.getProductId() == null) {
            throw new BusinessException("Thiếu productId");
        }
        Product product = productRepository.findById(input.getProductId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy Product"));

        String name = validName(input.getProductName());
        if (productRepository.existsByProductNameAndProductIdNot(name, product.getProductId())) {
            throw new BusinessException("Đã có sản phẩm khác trùng tên này");
        }
        apply(product, input, name);

        // Có ảnh mới -> thay ảnh và xóa file cũ; không có -> giữ ảnh cũ
        String oldImage = product.getImages();
        if (StringUtils.hasText(input.getImages()) && !input.getImages().equals(oldImage)) {
            product.setImages(input.getImages());
            storageService.deleteQuietly(oldImage);
        }
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product remove(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy Product"));
        productRepository.delete(product);
        storageService.deleteQuietly(product.getImages());
        return product;
    }

    /** Kiểm tra dữ liệu và gán vào entity (trừ ảnh và ngày tạo). */
    private void apply(Product product, ProductInput in, String name) {
        if (in.getUnitPrice() == null || in.getUnitPrice() < 0) {
            throw new BusinessException("Đơn giá phải là số >= 0");
        }
        double discount = in.getDiscount() == null ? 0 : in.getDiscount();
        if (discount < 0) {
            throw new BusinessException("Giảm giá phải >= 0");
        }
        int quantity = in.getQuantity() == null ? 0 : in.getQuantity();
        if (quantity < 0) {
            throw new BusinessException("Số lượng phải >= 0");
        }
        int status = in.getStatus() == null ? 1 : in.getStatus();
        if (status != 0 && status != 1) {
            throw new BusinessException("Trạng thái chỉ nhận 1 (đang bán) hoặc 0 (ngừng bán)");
        }
        String description = in.getDescription() == null ? "" : in.getDescription().trim();
        if (description.length() > 500) {
            throw new BusinessException("Mô tả tối đa 500 ký tự");
        }
        if (in.getCategoryId() == null) {
            throw new BusinessException("Vui lòng chọn Category");
        }
        Category category = categoryRepository.findById(in.getCategoryId())
                .orElseThrow(() -> new BusinessException("Category không tồn tại"));

        product.setProductName(name);
        product.setUnitPrice(in.getUnitPrice());
        product.setDiscount(discount);
        product.setQuantity(quantity);
        product.setStatus((short) status);
        product.setDescription(description);
        product.setCategory(category);
    }

    private String validName(String raw) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty()) {
            throw new BusinessException("Tên sản phẩm không được để trống");
        }
        if (name.length() > 500) {
            throw new BusinessException("Tên sản phẩm tối đa 500 ký tự");
        }
        return name;
    }
}
