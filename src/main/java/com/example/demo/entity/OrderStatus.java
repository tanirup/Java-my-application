package com.example.demo.entity;

/**
 * 注文の処理状態を表す列挙型。
 *
 * <p>
 * データベースには英字の列挙名を保存し、
 * 画面では日本語の表示名を使用する。
 * </p>
 */
public enum OrderStatus {

    /**
     * 注文を受け付けた直後の状態。
     */
    RECEIVED("注文受付"),

    /**
     * 店舗側で注文内容を確認し、準備している状態。
     */
    PROCESSING("処理中"),

    /**
     * 商品を発送した状態。
     */
    SHIPPED("発送済み"),

    /**
     * 配送を含む注文処理が完了した状態。
     */
    COMPLETED("完了"),

    /**
     * 注文がキャンセルされた状態。
     */
    CANCELLED("キャンセル");

    private final String displayName;

    /**
     * 注文状態を生成する。
     *
     * @param displayName 画面表示用の名称
     */
    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 画面表示用の注文状態名を取得する。
     *
     * @return 日本語の注文状態名
     */
    public String getDisplayName() {
        return displayName;
    }
}