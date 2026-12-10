package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductInput;

public interface IProductService {

    List<Product> findAll();

    Optional<Product> findById(Long id);

    /** Trang home: tất cả product, giá từ thấp đến cao */
    List<Product> findAllOrderByPriceAsc();

    /** Trang home: tất cả product của 1 category, giá từ thấp đến cao */
    List<Product> findByCategoryOrderByPriceAsc(Long categoryId);

    /** Tìm theo tên (+ lọc theo category nếu categoryId != null) + phân trang. page tính từ 0. */
    Page<Product> search(String name, Long categoryId, Integer page, Integer size);

    Product create(ProductInput input);

    Product update(ProductInput input);

    Product remove(Long id);
}
