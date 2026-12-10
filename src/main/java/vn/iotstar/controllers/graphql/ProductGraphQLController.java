package vn.iotstar.controllers.graphql;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.entity.Product;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.service.IProductService;

/** GraphQL cho Product (xem graphql/schema.graphqls và graphql/product.graphqls). */
@Controller
public class ProductGraphQLController {

    private final IProductService productService;

    public ProductGraphQLController(IProductService productService) {
        this.productService = productService;
    }

    // ---------- Trang home ----------

    // Tất cả product, giá từ thấp đến cao
    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productService.findAllOrderByPriceAsc();
    }

    // Tất cả product của 1 category (cũng giá thấp -> cao)
    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategoryOrderByPriceAsc(categoryId);
    }

    // ---------- CRUD + tìm kiếm phân trang ----------

    @QueryMapping
    public List<Product> products() {
        return productService.findAll();
    }

    @QueryMapping
    public Optional<Product> productById(@Argument Long id) {
        return productService.findById(id);
    }

    @QueryMapping
    public PageResult<Product> productsSearch(@Argument String name, @Argument Long categoryId,
            @Argument Integer page, @Argument Integer size) {
        return PageResult.of(productService.search(name, categoryId, page, size));
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput product) {
        return productService.create(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument ProductInput product) {
        return productService.update(product);
    }

    @MutationMapping
    public Product deleteProductById(@Argument Long id) {
        return productService.remove(id);
    }

    // Field createDate trong schema là String (ISO, giờ máy chủ): Date -> "2026-12-09T18:00:00"
    @SchemaMapping(typeName = "Product", field = "createDate")
    public String createDate(Product product) {
        if (product.getCreateDate() == null) {
            return null;
        }
        return product.getCreateDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().toString();
    }
}
