package com.example.demo.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.example.demo.dto.CartItem;
import com.example.demo.entity.Product;

/**
 * ログイン中のユーザーのショッピングカートを管理するサービス。
 *
 * <p>
 * {@link SessionScope}を指定しているため、
 * カートの内容はユーザーのHTTPセッションごとに保持される。
 * 別のユーザーとカート内容が共有されることはない。
 * </p>
 *
 * <p>
 * 現在はデータベースへ保存せず、セッションが終了するまで
 * カート情報を保持する方式を採用している。
 * </p>
 */
@Service
@SessionScope
public class CartService {

    /**
     * 1商品あたりカートへ登録できる最大数量。
     *
     * <p>
     * 実際に追加できる数量は、この値と商品の在庫数のうち
     * 小さい方までとなる。
     * </p>
     */
    private static final int MAX_QUANTITY_PER_ITEM = 99;

    private final ProductService productService;

    /**
     * 商品IDをキーとして、カート内の商品を保持する。
     *
     * <p>
     * LinkedHashMapを使用することで、
     * 商品を追加した順番を維持する。
     * </p>
     */
    private final Map<Long, CartItem> cartItems =
            new LinkedHashMap<>();

    /**
     * 商品サービスをコンストラクタインジェクションする。
     *
     * @param productService 商品情報を取得するサービス
     */
    public CartService(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 指定された商品をカートへ追加する。
     *
     * <p>
     * 同じ商品がすでにカート内に存在する場合は、
     * 新しい行を作らず既存商品の数量へ加算する。
     * </p>
     *
     * @param productId 商品ID
     * @param quantity  追加する数量
     * @throws IllegalArgumentException 商品が存在しない場合、
     *                                  在庫切れの場合、
     *                                  または数量が不正な場合
     */
    public void addProduct(Long productId, int quantity) {
        validateQuantity(quantity);

        Product product = findPurchasableProduct(productId);
        CartItem existingItem = cartItems.get(productId);

        if (existingItem == null) {
            validateStock(product, quantity);

            CartItem newItem = createCartItem(
                    product,
                    quantity
            );

            cartItems.put(productId, newItem);
            return;
        }

        int updatedQuantity = calculateUpdatedQuantity(
                existingItem.getQuantity(),
                quantity
        );

        validateQuantity(updatedQuantity);
        validateStock(product, updatedQuantity);

        existingItem.changeQuantity(updatedQuantity);
    }

    /**
     * カート内にある商品の数量を変更する。
     *
     * @param productId 商品ID
     * @param quantity  変更後の数量
     * @throws IllegalArgumentException 商品がカートに存在しない場合、
     *                                  在庫不足の場合、
     *                                  または数量が不正な場合
     */
    public void updateQuantity(
            Long productId,
            int quantity
    ) {
        validateQuantity(quantity);

        CartItem cartItem = getRequiredCartItem(productId);
        Product product = findPurchasableProduct(productId);

        validateStock(product, quantity);

        cartItem.changeQuantity(quantity);
    }

    /**
     * 指定された商品をカートから削除する。
     *
     * <p>
     * 対象の商品がカートに存在しない場合は、
     * 何も変更せずfalseを返す。
     * </p>
     *
     * @param productId 商品ID
     * @return 商品を削除した場合はtrue、存在しなかった場合はfalse
     */
    public boolean removeProduct(Long productId) {
        validateProductId(productId);

        return cartItems.remove(productId) != null;
    }

    /**
     * カート内の商品一覧を取得する。
     *
     * <p>
     * 外部からMapを直接変更されないように、
     *変更不可能なListとして返す。
     * </p>
     *
     * @return カート内の商品一覧
     */
    public List<CartItem> getItems() {
        return List.copyOf(cartItems.values());
    }

    /**
     * カート内の商品種類数を取得する。
     *
     * <p>
     * 同じ商品を複数個入れていても、1種類として数える。
     * </p>
     *
     * @return 商品の種類数
     */
    public int getDistinctItemCount() {
        return cartItems.size();
    }

    /**
     * カート内に入っている商品の合計数量を取得する。
     *
     * @return 全商品の数量合計
     */
    public int getTotalQuantity() {
        return cartItems.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * カート内商品の合計金額を計算する。
     *
     * @return カート全体の合計金額
     */
    public BigDecimal getTotalAmount() {
        return cartItems.values()
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * カートが空かどうかを判定する。
     *
     * @return カートが空の場合はtrue
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * カート内の商品をすべて削除する。
     */
    public void clear() {
        cartItems.clear();
    }

    /**
     * 商品Entityからカート用DTOを生成する。
     *
     * @param product  商品情報
     * @param quantity 数量
     * @return カート商品DTO
     */
    private CartItem createCartItem(
            Product product,
            int quantity
    ) {
        return new CartItem(
                product.getId(),
                product.getProductCode(),
                product.getName(),
                product.getPrice(),
                product.getImagePath(),
                quantity
        );
    }

    /**
     * 購入可能な商品を取得する。
     *
     * @param productId 商品ID
     * @return 購入可能な商品
     */
    private Product findPurchasableProduct(Long productId) {
        validateProductId(productId);

        Product product = productService
                .findActiveProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "指定された商品は存在しないか、現在販売されていません。"
                ));

        if (!product.isAvailable()) {
            throw new IllegalArgumentException(
                    "指定された商品は現在在庫切れです。"
            );
        }

        return product;
    }

    /**
     * カート内の商品を取得する。
     *
     * @param productId 商品ID
     * @return カート内の商品
     */
    private CartItem getRequiredCartItem(Long productId) {
        validateProductId(productId);

        CartItem cartItem = cartItems.get(productId);

        if (cartItem == null) {
            throw new IllegalArgumentException(
                    "指定された商品はカートに入っていません。"
            );
        }

        return cartItem;
    }

    /**
     * 現在の数量と追加数量から変更後の数量を計算する。
     *
     * @param currentQuantity    現在の数量
     * @param additionalQuantity 追加する数量
     * @return 変更後の数量
     */
    private int calculateUpdatedQuantity(
            int currentQuantity,
            int additionalQuantity
    ) {
        try {
            return Math.addExact(
                    currentQuantity,
                    additionalQuantity
            );

        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "指定された数量が大きすぎます。",
                    exception
            );
        }
    }

    /**
     * 商品IDを検証する。
     *
     * @param productId 商品ID
     */
    private void validateProductId(Long productId) {
        Objects.requireNonNull(
                productId,
                "商品IDは必須です。"
        );

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "商品IDは1以上で指定してください。"
            );
        }
    }

    /**
     * 数量を検証する。
     *
     * @param quantity 数量
     */
    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "数量は1以上で指定してください。"
            );
        }

        if (quantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "1商品につき追加できる数量は"
                    + MAX_QUANTITY_PER_ITEM
                    + "点までです。"
            );
        }
    }

    /**
     * 指定数量が在庫数を超えていないか検証する。
     *
     * @param product  商品
     * @param quantity 指定数量
     */
    private void validateStock(
            Product product,
            int quantity
    ) {
        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "在庫数を超える数量は指定できません。"
                    + "現在の在庫は"
                    + product.getStockQuantity()
                    + "点です。"
            );
        }
    }
}