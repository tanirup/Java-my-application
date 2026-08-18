package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * 注文に含まれる商品明細を表すEntity。
 *
 * <p>
 * 注文、商品、購入時の商品名・単価・数量・小計を保持し、
 * {@code order_items}テーブルへ保存する。
 * </p>
 *
 * <p>
 * 商品名や価格はProductだけを参照するのではなく、
 * 注文時点の情報をスナップショットとして保存する。
 * そのため、商品情報が後から変更されても、
 * 過去の注文内容は変更されない。
 * </p>
 */
@Entity
@Table(
    name = "order_items",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_order_items_order_product",
            columnNames = {
                "order_id",
                "product_id"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_order_items_order_id",
            columnList = "order_id"
        ),
        @Index(
            name = "idx_order_items_product_id",
            columnList = "product_id"
        )
    }
)
public class OrderItem {

    /**
     * 注文明細を識別する内部ID。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * この明細が所属する注文。
     *
     * <p>
     * 注文情報は必要になるまで取得しないよう、
     * LAZY読み込みを使用する。
     * </p>
     */
    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "order_id",
        nullable = false,
        updatable = false
    )
    private Order order;

    /**
     * 注文された商品。
     *
     * <p>
     * 商品との関連を保持しつつ、商品名や価格は
     * 注文時点の値を別カラムにも保存する。
     * </p>
     */
    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "product_id",
        nullable = false,
        updatable = false
    )
    private Product product;

    /**
     * 注文時点の商品コード。
     */
    @Column(
        name = "product_code",
        nullable = false,
        length = 50,
        updatable = false
    )
    private String productCode;

    /**
     * 注文時点の商品名。
     */
    @Column(
        name = "product_name",
        nullable = false,
        length = 150,
        updatable = false
    )
    private String productName;

    /**
     * 注文時点の商品単価。
     */
    @Column(
        name = "unit_price",
        nullable = false,
        precision = 12,
        scale = 2,
        updatable = false
    )
    private BigDecimal unitPrice;

    /**
     * 購入数量。
     */
    @Column(
        name = "quantity",
        nullable = false,
        updatable = false
    )
    private int quantity;

    /**
     * 商品単価と数量から計算した小計。
     */
    @Column(
        name = "subtotal",
        nullable = false,
        precision = 12,
        scale = 2,
        updatable = false
    )
    private BigDecimal subtotal;

    /**
     * 注文明細の作成日時。
     */
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    /**
     * JPAがEntityを生成するためのコンストラクタ。
     */
    protected OrderItem() {
    }

    /**
     * 注文明細を生成する。
     *
     * <p>
     * 商品コード、商品名、商品単価は、
     * 注文時点の商品情報から自動的に取得する。
     * 小計も単価と数量から自動的に計算する。
     * </p>
     *
     * @param order    所属する注文
     * @param product  注文された商品
     * @param quantity 購入数量
     */
    public OrderItem(
            Order order,
            Product product,
            int quantity
    ) {
        this.order = Objects.requireNonNull(
                order,
                "注文情報は必須です。"
        );

        this.product = Objects.requireNonNull(
                product,
                "商品情報は必須です。"
        );

        this.productCode = requireText(
                product.getProductCode(),
                "商品コード"
        );

        this.productName = requireText(
                product.getName(),
                "商品名"
        );

        this.unitPrice = validateUnitPrice(
                product.getPrice()
        );

        this.quantity = validateQuantity(
                quantity
        );

        this.subtotal = calculateSubtotal(
                this.unitPrice,
                this.quantity
        );
    }

    /**
     * Entityを初めて保存する直前に作成日時を設定する。
     */
    @PrePersist
    private void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 商品単価と数量から小計を計算する。
     *
     * @param unitPrice 商品単価
     * @param quantity  購入数量
     * @return 商品小計
     */
    private static BigDecimal calculateSubtotal(
            BigDecimal unitPrice,
            int quantity
    ) {
        return unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );
    }

    /**
     * 必須文字列を検証し、前後の空白を取り除く。
     *
     * @param value     検証対象
     * @param fieldName 項目名
     * @return 整形済みの文字列
     */
    private static String requireText(
            String value,
            String fieldName
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + "は必須です。"
            );
        }

        return value.trim();
    }

    /**
     * 商品単価を検証する。
     *
     * @param unitPrice 商品単価
     * @return 検証済みの商品単価
     */
    private static BigDecimal validateUnitPrice(
            BigDecimal unitPrice
    ) {
        Objects.requireNonNull(
                unitPrice,
                "商品単価は必須です。"
        );

        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException(
                    "商品単価は0円以上で指定してください。"
            );
        }

        return unitPrice;
    }

    /**
     * 購入数量を検証する。
     *
     * @param quantity 購入数量
     * @return 検証済みの購入数量
     */
    private static int validateQuantity(
            int quantity
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "購入数量は1以上で指定してください。"
            );
        }

        return quantity;
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}