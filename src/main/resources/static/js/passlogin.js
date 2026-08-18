"use strict";

document.addEventListener("DOMContentLoaded", () => {
    initializeSuccessPage();
});


/* ========================================
   ログイン成功画面の初期化
======================================== */

function initializeSuccessPage() {

    const successCard = document.querySelector(
        ".result-card--success"
    );

    if (!successCard) {
        return;
    }

    initializeSuccessIcon(successCard);
    initializeWelcomeMessage(successCard);
    initializePrimaryAction(successCard);

}


/* ========================================
   成功アイコンの演出
======================================== */

function initializeSuccessIcon(successCard) {

    const successIcon = successCard.querySelector(
        ".result-icon--success"
    );

    if (!successIcon) {
        return;
    }

    const prefersReducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches;

    if (prefersReducedMotion) {
        successIcon.classList.add("is-visible");
        return;
    }

    window.setTimeout(() => {
        successIcon.classList.add("is-visible");
    }, 180);

}


/* ========================================
   ユーザー名・歓迎メッセージの演出
======================================== */

function initializeWelcomeMessage(successCard) {

    const welcomeMessage = successCard.querySelector(
        ".welcome-message"
    );

    const userName = successCard.querySelector(
        ".user-name"
    );

    if (!welcomeMessage) {
        return;
    }

    const prefersReducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches;

    if (prefersReducedMotion) {
        welcomeMessage.classList.add("is-visible");

        if (userName) {
            userName.classList.add("is-visible");
        }

        return;
    }

    window.setTimeout(() => {
        welcomeMessage.classList.add("is-visible");
    }, 320);

    if (userName) {
        window.setTimeout(() => {
            userName.classList.add("is-visible");
        }, 460);
    }

}


/* ========================================
   商品を見るボタンの演出
======================================== */

function initializePrimaryAction(successCard) {

    const primaryButton = successCard.querySelector(
        ".button--primary"
    );

    if (!primaryButton) {
        return;
    }

    const prefersReducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches;

    if (prefersReducedMotion) {
        primaryButton.classList.add("is-ready");
        return;
    }

    window.setTimeout(() => {
        primaryButton.classList.add("is-ready");
    }, 620);

}


/* ========================================
   ブラウザ戻る・進む時の状態復元
======================================== */

window.addEventListener("pageshow", () => {

    const successIcon = document.querySelector(
        ".result-icon--success"
    );

    const welcomeMessage = document.querySelector(
        ".welcome-message"
    );

    const userName = document.querySelector(
        ".user-name"
    );

    const primaryButton = document.querySelector(
        ".result-card--success .button--primary"
    );

    successIcon?.classList.add("is-visible");
    welcomeMessage?.classList.add("is-visible");
    userName?.classList.add("is-visible");
    primaryButton?.classList.add("is-ready");

});