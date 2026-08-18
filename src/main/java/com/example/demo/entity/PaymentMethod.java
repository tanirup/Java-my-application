package com.example.demo.entity;

/**
 * 注文時に選択できる支払い方法を表す列挙型。
 *
 * <p>
 * データベースへは列挙型の名前を保存し、
 * 画面上では日本語の表示名を使用する。
 * </p>
 */
public enum PaymentMethod {

    CREDIT_CARD("クレジットカード"),
    BANK_TRANSFER("銀行振込"),
    CASH_ON_DELIVERY("代金引換");

    private final String displayName;

    /**
     * 支払い方法を生成する。
     *
     * @param displayName 画面に表示する名称
     */
    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 画面表示用の名称を取得する。
     *
     * @return 日本語の支払い方法名
     */
    public String getDisplayName() {
        return displayName;
    }
}