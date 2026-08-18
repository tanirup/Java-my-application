package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * WebShopで販売する商品を表すEntity。
 *
 * <p>このクラスはMySQLのproductsテーブルと対応する。</p>
 */
@Entity
@Table(name = "products")
public class Product {

    /**
     * 商品カテゴリー。
     */
    public enum Category {
        DIGITAL,
        FASHION,
        LIFESTYLE
    }

    /**
     * 商品を一意に識別する内部ID。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商品コード。
     *
     * 例：DIGITAL-001
     */
    @Column(
        name = "product_code",
        nullable = false,
        unique = true,
        length = 50
    )
    private String productCode;

    /**
     * 商品名。
     */
    @Column(
        nullable = false,
        length = 120
    )
    private String name;

    /**
     * 商品説明。
     */
    @Column(
        nullable = false,
        length = 1000
    )
    private String description;

    /**
     * 販売価格。
     *
     * 金額計算では誤差を避けるため、
     * doubleではなくBigDecimalを使用する。
     */
    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal price;

    /**
     * 商品カテゴリー。
     *
     * DBにはDIGITALなどの文字列で保存する。
     */
    @Enumerated(EnumType.STRING)
    @Column(
        nullable = false,
        length = 30
    )
    private Category category;

    /**
     * 在庫数。
     */
    @Column(
        name = "stock_quantity",
        nullable = false
    )
    private int stockQuantity;

    /**
     * 商品画像のパス。
     *
     * 例：/images/products/headphones.jpg
     */
    @Column(
        name = "image_path",
        length = 255
    )
    private String imagePath;

    /**
     * 商品を販売画面へ表示するかどうか。
     */
    @Column(
        nullable = false
    )
    private boolean active = true;

    /**
     * 登録日時。
     */
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    /**
     * 更新日時。
     */
    @Column(
        name = "updated_at",
        nullable = false
    )
    private LocalDateTime updatedAt;

    /**
     * JPAが使用するデフォルトコンストラクタ。
     */
    protected Product() {
    }

    /**
     * 商品を新規作成する。
     *
     * @param productCode  商品コード
     * @param name         商品名
     * @param description  商品説明
     * @param price        販売価格
     * @param category     商品カテゴリー
     * @param stockQuantity 在庫数
     * @param imagePath    商品画像のパス
     */
    public Product(
            String productCode,
            String name,
            String description,
            BigDecimal price,
            Category category,
            int stockQuantity,
            String imagePath
    ) {
        this.productCode = productCode;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.imagePath = imagePath;
        this.active = true;
    }

    /**
     * 初回保存時に登録日時と更新日時を設定する。
     */
    @PrePersist
    private void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * 更新時に更新日時を設定する。
     */
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 商品が購入可能か判定する。
     *
     * @return 販売中かつ在庫が1個以上ならtrue
     */
    public boolean isAvailable() {
        return active && stockQuantity > 0;
    }

    public Long getId() {
        return id;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}