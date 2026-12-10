package vn.iotstar.entity;

import java.io.Serializable;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Categories")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;

    // nvarchar để lưu được tiếng Việt có dấu trong SQL Server
    @Column(length = 200, columnDefinition = "nvarchar(200)")
    private String categoryName;

    // Tên file icon (file thật nằm trong thư mục uploads/)
    private String icon;

    // @JsonIgnore: không trả danh sách products trong JSON (tránh lặp vô hạn Category <-> Product)
    // @ToString/@EqualsAndHashCode.Exclude: tránh StackOverflowError do Lombok @Data với quan hệ 2 chiều
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private Set<Product> products;
}
