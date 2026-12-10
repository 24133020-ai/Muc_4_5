package vn.iotstar.controllers.graphql;

import java.util.List;
import java.util.Optional;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.service.ICategoryService;

/**
 * GraphQL cho Category. Tên method = tên field trong graphql/schema.graphqls:
 * @QueryMapping -> type Query, @MutationMapping -> type Mutation. (Controller thường, không phải @RestController)
 */
@Controller
public class CategoryGraphQLController {

    private final ICategoryService categoryService;

    public CategoryGraphQLController(ICategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Optional<Category> categoryById(@Argument Long id) {
        return categoryService.findById(id);
    }

    // Tìm kiếm + phân trang
    @QueryMapping
    public PageResult<Category> categoriesSearch(@Argument String name, @Argument Integer page,
            @Argument Integer size) {
        return PageResult.of(categoryService.search(name, page, size));
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput category) {
        return categoryService.create(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument CategoryInput category) {
        return categoryService.update(category);
    }

    @MutationMapping
    public Category deleteCategoryById(@Argument Long id) {
        return categoryService.remove(id);
    }
}
