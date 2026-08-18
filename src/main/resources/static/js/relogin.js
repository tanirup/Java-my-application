"use strict";

document.addEventListener("DOMContentLoaded", () => {
    initializeReloginPage();
});


/* ========================================
   ログイン失敗画面の初期化
======================================== */

function initializeReloginPage() {

    const errorCard = document.querySelector(
        ".result-card--error"
    );

    if (!errorCard) {
        return;
    }

    initializeErrorContents(errorCard);
    initializeLoginButton(errorCard);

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
   ログイン画面へ戻るボタン
======================================== */

function initializeLoginButton(errorCard) {

    const loginButton = errorCard.querySelector(
        '.result-actions a[href="/webshop"]'
    );


    if (!loginButton) {
        return;
    }


    loginButton.addEventListener("click", () => {

        if (
            loginButton.classList.contains(
                "is-loading"
            )
        ) {
            return;
        }

        loginButton.classList.add("is-loading");

        loginButton.setAttribute(
            "aria-busy",
            "true"
        );


        const buttonText =
            loginButton.querySelector("span");


        if (buttonText) {

            buttonText.textContent =
                "ログイン画面へ移動中...";

        }

    });

}


/* ========================================
   戻る・進む操作時の状態復元
======================================== */

window.addEventListener("pageshow", () => {

    const animatedItems = document.querySelectorAll(
        ".result-card--error .result-icon, " +
        ".result-card--error .result-card__header, " +
        ".result-card--error .result-message, " +
        ".result-card--error .result-actions, " +
        ".result-card--error .result-note"
    );


    animatedItems.forEach((item) => {

        item.classList.add("is-visible");

    });


    const loginButton = document.querySelector(
        '.result-card--error .result-actions a[href="/webshop"]'
    );


    if (!loginButton) {
        return;
    }


    loginButton.classList.remove("is-loading");

    loginButton.removeAttribute(
        "aria-busy"
    );


    const buttonText =
        loginButton.querySelector("span");


    if (buttonText) {

        buttonText.textContent =
            "もう一度ログイン";

    }

});