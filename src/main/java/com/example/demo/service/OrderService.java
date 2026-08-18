package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.example.demo.dto.CartItem;
import com.example.demo.dto.CheckoutForm;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

/**
 * 注文確定に関する業務処理を担当するサービス。
 *
 * <p>
 * 注文確定時に、ユーザー・商品・在庫を再確認したうえで、
 * 注文情報と注文明細をデータベースへ保存する。
 * </p>
 *
 * <p>
 * 注文保存、注文明細保存、在庫減算は一つのトランザクションとして
 * 処理される。途中でエラーが発生した場合は、すべてロールバックされる。
 * </p>
 */
@Service
public class OrderService {

    /**
     * 1商品あたり注文できる最大数量。
     */
    private static final int MAX_QUANTITY_PER_ITEM = 99;

    /**
     * 現段階では送料を無料とする。
     *
     * <p>
     * 送料ルールを追加するときは、
     * {@link #calculateShippingFee(BigDecimal)}を変更する。
     * </p>
     */
    private static final BigDecimal CURRENT_SHIPPING_FEE =
            BigDecimal.ZERO;

    /**
     * 注文番号に使用する日時形式。
     */
    private static final DateTimeFormatter
            ORDER_NUMBER_DATE_TIME_FORMAT =
                    DateTimeFormatter.ofPattern(
                            "yyyyMMddHHmmss"
                    );

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    /**
     * 必要なRepositoryとServiceを
     * コンストラクタインジェクションする。
     *
     * @param orderRepository     注文Repository
     * @param orderItemRepository 注文明細Repository
     * @param productRepository   商品Repository
     * @param userRepository      ユーザーRepository
     * @param cartService         セッションカートService
     */
    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CartService cartService
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
    }

    /**
     * カート内容と注文フォームから注文を確定する。
     *
     * <p>
     * 主な処理は次のとおり。
     * </p>
     *
     * <ol>
     *   <li>ログインユーザーを取得する</li>
     *   <li>カート内容を一時的に固定する</li>
     *   <li>商品の販売状態と在庫数を確認する</li>
     *   <li>注文と注文明細を保存する</li>
     *   <li>商品の在庫数を減らす</li>
     *   <li>保存成功後にカートを空にする</li>
     * </ol>
     *
     * @param userId       ログイン中のユーザーID
     * @param checkoutForm 注文手続き画面の入力内容
     * @return 保存された注文
     * @throws IllegalArgumentException 入力、商品、在庫などに
     *                                  問題がある場合
     */
    @Transactional
    public Order placeOrder(
            String userId,
            CheckoutForm checkoutForm
    ) {
        String normalizedUserId = requireText(
                userId,
                "ユーザーID"
        );

        if (checkoutForm == null) {
            throw new IllegalArgumentException(
                    "注文情報が送信されていません。"
            );
        }

        List<CartLineSnapshot> cartSnapshot =
                createCartSnapshot();

        if (cartSnapshot.isEmpty()) {
            throw new IllegalArgumentException(
                    "カートに商品が入っていません。"
            );
        }

        User user = findRequiredUser(normalizedUserId);

        /*
         * カート内の商品IDをもとに、
         * データベースから最新の商品情報を取得する。
         */
        List<ResolvedOrderLine> orderLines =
                cartSnapshot.stream()
                        .map(this::resolveOrderLine)
                        .toList();

        BigDecimal subtotal =
                calculateSubtotal(orderLines);

        BigDecimal shippingFee =
                calculateShippingFee(subtotal);

        Order order = createOrder(
                user,
                checkoutForm,
                subtotal,
                shippingFee
        );

        /*
         * 注文明細でorder_idを使用するため、
         * 先に注文本体を保存する。
         */
        Order savedOrder =
                orderRepository.saveAndFlush(order);

        List<OrderItem> orderItems =
                createOrderItems(
                        savedOrder,
                        orderLines
                );

        orderItemRepository.saveAllAndFlush(orderItems);

        decreaseProductStocks(orderLines);

        /*
         * 在庫更新をこの時点でDBへ反映し、
         * 制約エラーなどをトランザクション内で検出する。
         */
        productRepository.flush();

        /*
         * DB保存が正常にコミットされた後だけ
         * セッションカートを空にする。
         */
        clearCartAfterCommit();

        return savedOrder;
    }

    /**
     * 現在のカート内容を注文処理用の不変データへ変換する。
     *
     * <p>
     * 注文処理の途中でカート内容が変更されても、
     * 処理開始時点の数量を使用できるようにする。
     * </p>
     *
     * @return カート内容のスナップショット
     */
    private List<CartLineSnapshot> createCartSnapshot() {
        return cartService.getItems()
                .stream()
                .map(this::createCartLineSnapshot)
                .toList();
    }

    /**
     * カート商品からスナップショットを生成する。
     *
     * @param cartItem カート商品
     * @return 商品IDと数量を固定したデータ
     */
    private CartLineSnapshot createCartLineSnapshot(
            CartItem cartItem
    ) {
        return new CartLineSnapshot(
                cartItem.getProductId(),
                cartItem.getQuantity()
        );
    }

    /**
     * ログイン中のユーザーを取得する。
     *
     * @param userId ユーザーID
     * @return ユーザーEntity
     */
    private User findRequiredUser(String userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "ログインユーザーが見つかりません。"
                        )
                );
    }

    /**
     * 最新の商品情報を取得し、注文可能か検証する。
     *
     * @param cartLine カート商品のスナップショット
     * @return 検証済みの商品と数量
     */
    private ResolvedOrderLine resolveOrderLine(
            CartLineSnapshot cartLine
    ) {
        validateProductId(cartLine.productId());
        validateQuantity(cartLine.quantity());

        Product product = productRepository
                .findByIdAndActiveTrue(cartLine.productId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "カート内の商品が存在しないか、"
                                + "現在販売されていません。"
                        )
                );

        if (!product.isAvailable()) {
            throw new IllegalArgumentException(
                    product.getName()
                    + "は現在在庫切れです。"
            );
        }

        if (cartLine.quantity()
                > product.getStockQuantity()) {

            throw new IllegalArgumentException(
                    product.getName()
                    + "の在庫が不足しています。"
                    + "現在の在庫は"
                    + product.getStockQuantity()
                    + "点です。"
            );
        }

        return new ResolvedOrderLine(
                product,
                cartLine.quantity()
        );
    }

    /**
     * 注文対象商品の小計を合計する。
     *
     * <p>
     * 画面から送信された金額ではなく、
     * データベースに保存されている最新の商品価格を使用する。
     * </p>
     *
     * @param orderLines 検証済みの注文商品
     * @return 商品合計
     */
    private BigDecimal calculateSubtotal(
            List<ResolvedOrderLine> orderLines
    ) {
        return orderLines.stream()
                .map(this::calculateLineSubtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * 商品1種類分の小計を計算する。
     *
     * @param orderLine 商品と数量
     * @return 単価 × 数量
     */
    private BigDecimal calculateLineSubtotal(
            ResolvedOrderLine orderLine
    ) {
        return orderLine.product()
                .getPrice()
                .multiply(
                        BigDecimal.valueOf(
                                orderLine.quantity()
                        )
                );
    }

    /**
     * 配送料を計算する。
     *
     * <p>
     * 現段階では送料無料としている。
     * 将来的に注文金額や配送地域に応じた送料計算を
     * このメソッドへ追加できる。
     * </p>
     *
     * @param subtotal 商品合計
     * @return 配送料
     */
    private BigDecimal calculateShippingFee(
            BigDecimal subtotal
    ) {
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException(
                    "商品合計が不正です。"
            );
        }

        return CURRENT_SHIPPING_FEE;
    }

    /**
     * 注文フォームから注文Entityを生成する。
     *
     * @param user         注文ユーザー
     * @param form         注文フォーム
     * @param subtotal     商品合計
     * @param shippingFee  配送料
     * @return 注文Entity
     */
    private Order createOrder(
            User user,
            CheckoutForm form,
            BigDecimal subtotal,
            BigDecimal shippingFee
    ) {
        return new Order(
                generateOrderNumber(),
                user,
                form.getRecipientName(),
                form.getEmailAddress(),
                form.getPhoneNumber(),
                form.getPostalCode(),
                form.getPrefecture(),
                form.getCity(),
                form.getAddressLine1(),
                form.getAddressLine2(),
                form.getPaymentMethod(),
                subtotal,
                shippingFee,
                form.getDeliveryNote()
        );
    }

    /**
     * 注文明細Entityの一覧を生成する。
     *
     * @param order      保存済みの注文
     * @param orderLines 商品と数量
     * @return 注文明細一覧
     */
    private List<OrderItem> createOrderItems(
            Order order,
            List<ResolvedOrderLine> orderLines
    ) {
        return orderLines.stream()
                .map(orderLine ->
                        new OrderItem(
                                order,
                                orderLine.product(),
                                orderLine.quantity()
                        )
                )
                .toList();
    }

    /**
     * 注文された数量だけ商品在庫を減らす。
     *
     * @param orderLines 注文商品
     */
    private void decreaseProductStocks(
            List<ResolvedOrderLine> orderLines
    ) {
        for (ResolvedOrderLine orderLine : orderLines) {
            Product product = orderLine.product();

            int remainingStock =
                    product.getStockQuantity()
                    - orderLine.quantity();

            if (remainingStock < 0) {
                throw new IllegalStateException(
                        product.getName()
                        + "の在庫数が不正になりました。"
                );
            }

            product.setStockQuantity(remainingStock);
        }
    }

    /**
     * 注文番号を生成する。
     *
     * <p>
     * 日時とUUIDの一部を組み合わせることで、
     * 推測されにくく重複しにくい注文番号を生成する。
     * </p>
     *
     * @return 注文番号
     */
    private String generateOrderNumber() {
        String dateTimePart =
                LocalDateTime.now()
                        .format(
                                ORDER_NUMBER_DATE_TIME_FORMAT
                        );

        String randomPart =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 10)
                        .toUpperCase(Locale.ROOT);

        return "WS-"
                + dateTimePart
                + "-"
                + randomPart;
    }

    /**
     * 注文トランザクションのコミット成功後に
     * セッションカートを空にする。
     *
     * <p>
     * 注文保存に失敗した場合にカート内容まで消えることを防ぐ。
     * </p>
     */
    private void clearCartAfterCommit() {
        if (!TransactionSynchronizationManager
                .isSynchronizationActive()) {

            cartService.clear();
            return;
        }

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {
                                cartService.clear();
                            }
                        }
                );
    }

    /**
     * 商品IDを検証する。
     *
     * @param productId 商品ID
     */
    private void validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "商品IDが不正です。"
            );
        }
    }

    /**
     * 注文数量を検証する。
     *
     * @param quantity 注文数量
     */
    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "注文数量は1以上で指定してください。"
            );
        }

        if (quantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "1商品につき注文できる数量は"
                    + MAX_QUANTITY_PER_ITEM
                    + "点までです。"
            );
        }
    }

    /**
     * 必須文字列を検証して前後の空白を除去する。
     *
     * @param value     検証対象
     * @param fieldName 項目名
     * @return 整形した文字列
     */
    private String requireText(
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
     * 注文開始時点のカート商品情報。
     *
     * @param productId 商品ID
     * @param quantity  購入数量
     */
    private record CartLineSnapshot(
            Long productId,
            int quantity
    ) {
    }

    /**
     * データベースから取得・検証した注文商品情報。
     *
     * @param product  最新の商品Entity
     * @param quantity 購入数量
     */
    private record ResolvedOrderLine(
            Product product,
            int quantity
    ) {
    }
}