package vn.iotstar.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Tìm kiếm theo tên + phân trang
    Page<Product> findByProductNameContaining(String name, Pageable pageable);

    // Tìm kiếm theo tên trong 1 Category + phân trang
    Page<Product> findByProductNameContainingAndCategory_CategoryId(String name, Long categoryId, Pageable pageable);

    boolean existsByProductName(String name);

    boolean existsByProductNameAndProductIdNot(String name, Long productId);

    long countByCategory_CategoryId(Long categoryId);

    // Trang home: tất cả product của 1 category, giá từ thấp đến cao
    @Query("select p from Product p where p.category.categoryId = :categoryId order by p.unitPrice asc, p.productId asc")
    List<Product> findByCategoryOrderByPriceAsc(@Param("categoryId") Long categoryId);
}
