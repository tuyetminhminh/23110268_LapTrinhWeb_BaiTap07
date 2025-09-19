package vn.org.com.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "products", indexes = @Index(name = "idx_products_category", columnList = "category_id"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "category")
public class Product implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	@Column(name = "product_id")
	private Long productId;

	@Column(name = "product_code", length = 50, unique = true)
	private String productCode;

	@NotBlank
	@Column(name = "product_name", nullable = false, columnDefinition = "NVARCHAR(255)")
	private String productName;

	@Column(name = "description", columnDefinition = "NVARCHAR(1000)")
	private String description;

	@DecimalMin("0.0")
	@Digits(integer = 13, fraction = 2)
	@Column(name = "unit_price", precision = 15, scale = 2)
	private BigDecimal unitPrice;

	@Column(name = "image", length = 255)
	private String image;

	@Builder.Default
	@Column(name = "active", nullable = false)
	private Boolean active = true;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_products_category"), nullable = false)
	private Category category;

	@PrePersist
	void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
		if (active == null)
			active = true;
	}

	@PreUpdate
	void preUpdate() {
		updatedAt = LocalDateTime.now();
	}
}
