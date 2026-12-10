package vn.iotstar.model;

import lombok.Data;

/**
 * Dữ liệu thêm/sửa Product (dùng chung cho REST và GraphQL input type ProductInput).
 * images = TÊN FILE đã upload; null/rỗng khi sửa = giữ ảnh cũ.
 */
@Data
public class ProductInput {

    private Long productId;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private Double discount;
    private String description;
    private Integer status;
    private Long categoryId;
    private String images;
}
