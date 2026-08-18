package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.example.demo.entity.PaymentMethod;

/**
 * 注文手続き画面から送信される入力情報を受け取るフォームDTO。
 *
 * <p>
 * 配送先、連絡先、支払い方法など、注文確定前に必要となる
 * 入力情報を保持する。
 * </p>
 *
 * <p>
 * このクラスはデータベースへ直接保存するEntityではない。
 * Controllerで入力を受け取り、Serviceで注文データへ変換して使用する。
 * </p>
 */
public class CheckoutForm {

    /**
     * 配送先の宛名。
     */
    @NotBlank(message = "お名前を入力してください。")
    @Size(
        max = 100,
        message = "お名前は100文字以内で入力してください。"
    )
    private String recipientName;

    /**
     * 注文確認などの連絡に使用するメールアドレス。
     */
    @NotBlank(message = "メールアドレスを入力してください。")
    @Email(message = "正しい形式のメールアドレスを入力してください。")
    @Size(
        max = 254,
        message = "メールアドレスは254文字以内で入力してください。"
    )
    private String emailAddress;

    /**
     * 配送先の電話番号。
     *
     * <p>
     * ハイフンあり・なしの両方を受け付ける。
     * </p>
     */
    @NotBlank(message = "電話番号を入力してください。")
    @Pattern(
        regexp = "^0\\d{1,4}-?\\d{1,4}-?\\d{3,4}$",
        message = "正しい形式の電話番号を入力してください。"
    )
    private String phoneNumber;

    /**
     * 配送先の郵便番号。
     *
     * <p>
     * 例：600-8000、6008000
     * </p>
     */
    @NotBlank(message = "郵便番号を入力してください。")
    @Pattern(
        regexp = "^\\d{3}-?\\d{4}$",
        message = "郵便番号は7桁の数字で入力してください。"
    )
    private String postalCode;

    /**
     * 配送先の都道府県。
     */
    @NotBlank(message = "都道府県を入力してください。")
    @Size(
        max = 10,
        message = "都道府県は10文字以内で入力してください。"
    )
    private String prefecture;

    /**
     * 配送先の市区町村。
     */
    @NotBlank(message = "市区町村を入力してください。")
    @Size(
        max = 100,
        message = "市区町村は100文字以内で入力してください。"
    )
    private String city;

    /**
     * 配送先の町名、番地。
     */
    @NotBlank(message = "町名・番地を入力してください。")
    @Size(
        max = 150,
        message = "町名・番地は150文字以内で入力してください。"
    )
    private String addressLine1;

    /**
     * 建物名、部屋番号。
     *
     * <p>
     * 一戸建てなどで不要な場合は未入力でもよい。
     * </p>
     */
    @Size(
        max = 150,
        message = "建物名・部屋番号は150文字以内で入力してください。"
    )
    private String addressLine2;

    /**
     * 注文時に選択された支払い方法。
     *
     * <p>
     * クレジットカード番号などの機密情報は、
     * このフォームやデータベースへ直接保存しない。
     * </p>
     */
    @NotNull(message = "支払い方法を選択してください。")
    private PaymentMethod paymentMethod;

    /**
     * 配送に関する任意の備考。
     */
    @Size(
        max = 500,
        message = "備考は500文字以内で入力してください。"
    )
    private String deliveryNote;

    /**
     * Spring MVCがフォームオブジェクトを生成するための
     * 引数なしコンストラクタ。
     */
    public CheckoutForm() {
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPrefecture() {
        return prefecture;
    }

    public void setPrefecture(String prefecture) {
        this.prefecture = prefecture;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDeliveryNote() {
        return deliveryNote;
    }

    public void setDeliveryNote(String deliveryNote) {
        this.deliveryNote = deliveryNote;
    }
}