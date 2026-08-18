package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * 確定した注文情報を表すEntity。
 *
 * <p>
 * 注文者、配送先、支払い方法、注文金額、注文状態を保持し、
 * {@code orders}テーブルへ保存する。
 * </p>
 *
 * <p>
 * 配送先情報はユーザー情報とは別に注文時点の内容を保存する。
 * そのため、ユーザーが後から住所を変更しても、
 * 過去の注文に記録された配送先は変更されない。
 * </p>
 */
@Entity
@Table(
    name = "orders",
    indexes = {
        @Index(
            name = "idx_orders_user_id",
            columnList = "user_id"
        ),
        @Index(
            name = "idx_orders_created_at",
            columnList = "created_at"
        )
    }
)
public class Order {

    /**
     * 注文を識別する内部ID。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 画面や問い合わせ時に使用する注文番号。
     *
     * <p>
     * データベースの連番IDを利用者へ直接公開しないため、
     * OrderService側で別の注文番号を生成する。
     * </p>
     */
    @Column(
        name = "order_number",
        nullable = false,
        unique = true,
        length = 40,
        updatable = false
    )
    private String orderNumber;

    /**
     * 注文したユーザー。
     *
     * <p>
     * User情報は必要になるまで取得しないよう、
     * LAZY読み込みを使用する。
     * </p>
     */
    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "user_id",
        nullable = false,
        updatable = false
    )
    private User user;

    /**
     * 配送先の宛名。
     */
    @Column(
        name = "recipient_name",
        nullable = false,
        length = 100
    )
    private String recipientName;

    /**
     * 注文に関する連絡先メールアドレス。
     */
    @Column(
        name = "email_address",
        nullable = false,
        length = 254
    )
    private String emailAddress;

    /**
     * 配送先の電話番号。
     */
    @Column(
        name = "phone_number",
        nullable = false,
        length = 20
    )
    private String phoneNumber;

    /**
     * 配送先の郵便番号。
     */
    @Column(
        name = "postal_code",
        nullable = false,
        length = 8
    )
    private String postalCode;

    /**
     * 配送先の都道府県。
     */
    @Column(
        name = "prefecture",
        nullable = false,
        length = 10
    )
    private String prefecture;

    /**
     * 配送先の市区町村。
     */
    @Column(
        name = "city",
        nullable = false,
        length = 100
    )
    private String city;

    /**
     * 配送先の町名・番地。
     */
    @Column(
        name = "address_line1",
        nullable = false,
        length = 150
    )
    private String addressLine1;

    /**
     * 配送先の建物名・部屋番号。
     *
     * <p>
     * 入力されていない場合はnullを保存する。
     * </p>
     */
    @Column(
        name = "address_line2",
        length = 150
    )
    private String addressLine2;

    /**
     * 注文時に選択された支払い方法。
     */
    @Enumerated(EnumType.STRING)
    @Column(
        name = "payment_method",
        nullable = false,
        length = 30
    )
    private PaymentMethod paymentMethod;

    /**
     * 注文の処理状態。
     */
    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        nullable = false,
        length = 30
    )
    private OrderStatus status;

    /**
     * 商品金額の合計。
     */
    @Column(
        name = "subtotal",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal subtotal;

    /**
     * 配送料。
     */
    @Column(
        name = "shipping_fee",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal shippingFee;

    /**
     * 商品合計と配送料を含む注文合計金額。
     */
    @Column(
        name = "total_amount",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal totalAmount;

    /**
     * 配送に関する備考。
     */
    @Column(
        name = "delivery_note",
        length = 500
    )
    private String deliveryNote;

    /**
     * 注文作成日時。
     */
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    /**
     * 最終更新日時。
     */
    @Column(
        name = "updated_at",
        nullable = false
    )
    private LocalDateTime updatedAt;

    /**
     * JPAがEntityを生成するためのコンストラクタ。
     */
    protected Order() {
    }

    /**
     * 注文情報を生成する。
     *
     * <p>
     * 注文状態は自動的に{@link OrderStatus#RECEIVED}となり、
     * 合計金額は商品合計と配送料から計算する。
     * </p>
     *
     * @param orderNumber   注文番号
     * @param user          注文したユーザー
     * @param recipientName 配送先の宛名
     * @param emailAddress  メールアドレス
     * @param phoneNumber   電話番号
     * @param postalCode    郵便番号
     * @param prefecture    都道府県
     * @param city          市区町村
     * @param addressLine1  町名・番地
     * @param addressLine2  建物名・部屋番号
     * @param paymentMethod 支払い方法
     * @param subtotal      商品合計
     * @param shippingFee   配送料
     * @param deliveryNote  配送に関する備考
     */
    public Order(
            String orderNumber,
            User user,
            String recipientName,
            String emailAddress,
            String phoneNumber,
            String postalCode,
            String prefecture,
            String city,
            String addressLine1,
            String addressLine2,
            PaymentMethod paymentMethod,
            BigDecimal subtotal,
            BigDecimal shippingFee,
            String deliveryNote
    ) {
        this.orderNumber = requireText(
                orderNumber,
                "注文番号"
        );

        this.user = Objects.requireNonNull(
                user,
                "注文ユーザーは必須です。"
        );

        this.recipientName = requireText(
                recipientName,
                "宛名"
        );

        this.emailAddress = requireText(
                emailAddress,
                "メールアドレス"
        );

        this.phoneNumber = requireText(
                phoneNumber,
                "電話番号"
        );

        this.postalCode = requireText(
                postalCode,
                "郵便番号"
        );

        this.prefecture = requireText(
                prefecture,
                "都道府県"
        );

        this.city = requireText(
                city,
                "市区町村"
        );

        this.addressLine1 = requireText(
                addressLine1,
                "町名・番地"
        );

        this.addressLine2 = normalizeOptionalText(
                addressLine2
        );

        this.paymentMethod = Objects.requireNonNull(
                paymentMethod,
                "支払い方法は必須です。"
        );

        this.subtotal = validateAmount(
                subtotal,
                "商品合計"
        );

        this.shippingFee = validateAmount(
                shippingFee,
                "配送料"
        );

        this.totalAmount = this.subtotal.add(
                this.shippingFee
        );

        this.deliveryNote = normalizeOptionalText(
                deliveryNote
        );

        this.status = OrderStatus.RECEIVED;
    }

    /**
     * 注文状態を変更する。
     *
     * @param newStatus 変更後の注文状態
     */
    public void changeStatus(OrderStatus newStatus) {
        this.status = Objects.requireNonNull(
                newStatus,
                "注文状態は必須です。"
        );
    }

    /**
     * Entityを初めて保存する直前に日時と初期値を設定する。
     */
    @PrePersist
    private void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (status == null) {
            status = OrderStatus.RECEIVED;
        }

        createdAt = now;
        updatedAt = now;
    }

    /**
     * Entityを更新する直前に更新日時を変更する。
     */
    @PreUpdate
    private void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 必須文字列を検証し、前後の空白を取り除く。
     *
     * @param value     検証対象
     * @param fieldName 項目名
     * @return 整形後の文字列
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
     * 任意文字列を整形する。
     *
     * @param value 整形対象
     * @return 空の場合はnull、それ以外は前後を除去した文字列
     */
    private static String normalizeOptionalText(
            String value
    ) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    /**
     * 金額が0円以上であることを検証する。
     *
     * @param amount    金額
     * @param fieldName 項目名
     * @return 検証済みの金額
     */
    private static BigDecimal validateAmount(
            BigDecimal amount,
            String fieldName
    ) {
        Objects.requireNonNull(
                amount,
                fieldName + "は必須です。"
        );

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + "は0円以上で指定してください。"
            );
        }

        return amount;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public User getUser() {
        return user;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getPrefecture() {
        return prefecture;
    }

    public String getCity() {
        return city;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getDeliveryNote() {
        return deliveryNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}