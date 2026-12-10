package vn.iotstar.model;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Kết quả phân trang dùng chung cho REST (JSON) và GraphQL (type CategoryPage / ProductPage).
 * page tính từ 0 (trang đầu = 0); giao diện hiển thị page + 1.
 */
@Data
@AllArgsConstructor
public class PageResult<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public static <T> PageResult<T> of(Page<T> p) {
        return new PageResult<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    /** Tạo Pageable an toàn: page >= 0, 1 <= size <= 100 */
    public static Pageable pageable(Integer page, Integer size, Sort sort) {
        int p = page == null ? 0 : Math.max(page, 0);
        int s = size == null ? 5 : Math.min(Math.max(size, 1), 100);
        return PageRequest.of(p, s, sort);
    }
}
