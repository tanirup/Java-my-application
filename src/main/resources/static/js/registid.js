"use strict";

document.addEventListener("DOMContentLoaded", () => {
    initializeRegistIdPage();
});

/* ========================================
   ユーザーIDエラー画面の初期化
======================================== */

function initializeRegistIdPage() {
    const errorCard = document.querySelector(
        ".result-card--error"
    );

    if (!errorCard) {
        return;
    }

    initializeErrorContents(errorCard);
    initializeBackButton(errorCard);
}

/* ========================================
   カード内部の表示演出
======================================== */

function initializeErrorContents(errorCard) {
    const animatedItems = [
        errorCard.querySelector(".result-icon"),
        errorCard.querySelector(".result-card__header"),
        errorCard.querySelector(".result-message"),
        errorCard.querySelector(".result-actions"),
        errorCard.querySelector(".result-note")
    ].filter(Boolean);

    if (animatedItems.length === 0) {
        return;
    }

    const prefersReducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches;

    if (prefersReducedMotion) {
        animatedItems.forEach((item) => {
            item.classList.add("is-visible");
        });

        return;
    }

    animatedItems.forEach((item, index) => {
        window.setTimeout(() => {
            item.classList.add("is-visible");
        }, 180 + index * 100);
    });
}

/* ========================================
   新規登録画面へ戻るボタン
======================================== */

function initializeBackButton(errorCard) {
    const backButton = errorCard.querySelector(
        '.result-actions a[href="/webshop/register"]'
    );

    if (!backButton) {
        return;
    }

    backButton.addEventListener("click", () => {
        if (backButton.classList.contains("is-loading")) {
            return;
        }

        backButton.classList.add("is-loading");
        backButton.setAttribute("aria-busy", "true");

        const buttonText = backButton.querySelector("span");

        if (buttonText) {
            buttonText.textContent = "戻っています...";
        }
    });
}

/* ========================================
   戻る・進む操作時の状態復元
======================================== */

window.addEventListener("pageshow", () => {
    const animatedItems = document.querySelectorAll(
        ".result-card--error " +
        ".result-icon, " +
        ".result-card--error " +
        ".result-card__header, " +
        ".result-card--error " +
        ".result-message, " +
        ".result-card--error " +
        ".result-actions, " +
        ".result-card--error " +
        ".result-note"
    );

    animatedItems.forEach((item) => {
        item.classList.add("is-visible");
    });

    const backButton = document.querySelector(
        '.result-card--error ' +
        '.result-actions a[href="/webshop/register"]'
    );

    if (!backButton) {
        return;
    }

    backButton.classList.remove("is-loading");
    backButton.removeAttribute("aria-busy");

    const buttonText = backButton.querySelector("span");

    if (buttonText) {
        buttonText.textContent =
            "新規登録画面へ戻る";
    }
});