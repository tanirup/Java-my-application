"use strict";

document.addEventListener("DOMContentLoaded", () => {
    initializeLoginForm();
});

/**
 * ログイン画面専用処理
 */
function initializeLoginForm() {
    const loginForm = document.querySelector(
        'form[data-form="login"]'
    );

    if (!loginForm) {
        return;
    }

    const userIdInput =
        loginForm.querySelector("#userid");

    const passwordInput =
        loginForm.querySelector("#password");

    const submitButton =
        loginForm.querySelector('button[type="submit"]');

    if (!userIdInput || !passwordInput || !submitButton) {
        return;
    }

    initializeLoginButtonState(
        userIdInput,
        passwordInput,
        submitButton
    );

    initializeLoginSubmission(
        loginForm,
        userIdInput,
        submitButton
    );
}

/**
 * 入力状況に応じてログインボタンの状態を更新します。
 */
function initializeLoginButtonState(
    userIdInput,
    passwordInput,
    submitButton
) {
    const updateButtonState = () => {
        const hasUserId =
            userIdInput.value.trim().length > 0;

        const hasPassword =
            passwordInput.value.length > 0;

        submitButton.classList.toggle(
            "is-ready",
            hasUserId && hasPassword
        );
    };

    userIdInput.addEventListener(
        "input",
        updateButtonState
    );

    passwordInput.addEventListener(
        "input",
        updateButtonState
    );

    updateButtonState();
}

/**
 * ログイン送信時の処理です。
 */
function initializeLoginSubmission(
    loginForm,
    userIdInput,
    submitButton
) {
    loginForm.addEventListener("submit", (event) => {
        /*
         * common.jsの入力チェックでエラーになった場合は、
         * 送信中表示へ切り替えません。
         */
        window.setTimeout(() => {
            if (event.defaultPrevented) {
                return;
            }

            /*
             * ユーザーIDの前後の空白を削除します。
             */
            userIdInput.value =
                userIdInput.value.trim();

            setLoginButtonLoading(submitButton);
        }, 0);
    });
}

/**
 * ログインボタンを送信中表示へ変更します。
 */
function setLoginButtonLoading(submitButton) {
    if (submitButton.disabled) {
        return;
    }

    submitButton.disabled = true;
    submitButton.classList.add("is-loading");
    submitButton.setAttribute("aria-busy", "true");

    const buttonText =
        submitButton.querySelector("span");

    if (buttonText) {
        buttonText.textContent = "ログイン中...";
    }
}

window.addEventListener("pageshow", () => {
    const submitButton = document.querySelector(
        'form[data-form="login"] button[type="submit"]'
    );

    if (!submitButton) {
        return;
    }

    submitButton.disabled = false;
    submitButton.classList.remove("is-loading");
    submitButton.removeAttribute("aria-busy");

    const buttonText =
        submitButton.querySelector("span");

    if (buttonText) {
        buttonText.textContent = "ログイン";
    }
});