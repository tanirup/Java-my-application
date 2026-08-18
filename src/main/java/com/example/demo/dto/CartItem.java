package com.example.demo.dto;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * ショッピングカート内の商品情報を表すDTO。
 *
 * <p>
 * 商品ID、商品名、単価、数量など、カート画面の表示や
 * 小計計算に必要な情報を保持する。
 * </p>
 *
 * <p>
 * このクラスはHTTPセッションに保存するため、
 * {@link Serializable}を実装している。
 * </p>
 */
public final class CartItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long productId;
    private final String productCode;
    private final String productName;
    private final BigDecimal unitPrice;
    private final String imagePath;

    private int quantity;

    /**
     * カート商品を生成する。
     *
     * @param productId   商品ID
     * @param productCode 商品コード
     * @param productName 商品名
     * @param unitPrice   商品単価
     * @param imagePath   商品画像のパス。未登録の場合はnull
     * @param quantity    購入数量
     */
    public CartItem(
            Long productId,
            String productCode,
            String productName,
            BigDecimal unitPrice,
            String imagePath,
            int quantity
    ) {
        this.productId = validateProductId(productId);
        this.productCode = validateRequiredText(
                productCode,
                "商品コード"
        );
        this.productName = validateRequiredText(
                productName,
                "商品名"
        );
        this.unitPrice = validateUnitPrice(unitPrice);
        this.imagePath = normalizeImagePath(imagePath);

        changeQuantity(quantity);
    }

    /**
     * カート内の商品数量を変更する。
     *
     * <p>
     * 在庫数を超えていないかどうかの判定は、
     * 最新の商品情報を取得できるCartService側で行う。
     * </p>
     *
     * @param quantity 新しい数量
     */
    public void changeQuantity(int quantity) {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    /**
     * 現在の数量へ指定数を追加する。
     *
     * @param additionalQuantity 追加する数量
     */
    public void increaseQuantity(int additionalQuantity) {
        validateQuantity(additionalQuantity);

        int updatedQuantity = Math.addExact(
                this.quantity,
                additionalQuantity
        );

        changeQuantity(updatedQuantity);
    }

    /**
     * 商品の小計を計算する。
     *
     * @return 商品単価 × 数量
     */
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );
    }

    /**
     * 商品画像が登録されているか判定する。
     *
     * @return 商品画像が存在する場合はtrue
     */
    public boolean hasImage() {
        return imagePath != null;
    }

    public Long getProductId() {
        return productId;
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

    public String getImagePath() {
        return imagePath;
    }

    public int getQuantity() {
        return quantity;
    }

    private static Long validateProductId(Long productId) {
        Objects.requireNonNull(
                productId,
                "商品IDは必須です。"
        );

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "商品IDは1以上で指定してください。"
            );
        }

        return productId;
    }

    private static String validateRequiredText(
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

    private static String normalizeImagePath(
            String imagePath
    ) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }

        return imagePath.trim();
    }

    private static void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "数量は1以上で指定してください。"
            );
        }
    }
}