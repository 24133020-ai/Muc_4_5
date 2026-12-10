package vn.iotstar.model;

import lombok.Data;

/**
 * Dữ liệu thêm/sửa Category.
 * - GraphQL: là input type CategoryInput (xem graphql/category.graphqls), Spring tự gán vào các setter.
 * - REST: controller tự tạo từ các @RequestParam.
 * icon = TÊN FILE đã upload (không phải file); null/rỗng khi sửa = giữ icon cũ.
 */
@Data
public class CategoryInput {

    private Long categoryId;
    private String categoryName;
    private String icon;
}
