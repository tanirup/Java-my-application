"use strict";

/*
 * JavaScriptが有効な場合に、html要素へ
 * 「js」クラスを追加します。
 *
 * CSS側で次のように使用できます。
 *
 * .js [data-animate] {
 *     opacity: 0;
 * }
 */
document.documentElement.classList.add("js");


/*
 * HTMLの読み込みが完了した後に、
 * 共通処理を開始します。
 */
document.addEventListener("DOMContentLoaded", () => {

    initializeCurrentYear();

    initializePasswordToggle();

    initializeCommonFormValidation();

    initializeEntryAnimation();

});


/* ========================================
   フッターの西暦を自動更新
======================================== */

/**
 * data-current-year属性を持つ要素へ、
 * 現在の西暦を自動的に表示します。
 *
 * HTML例：
 *
 * <span data-current-year>2026</span>
 */
function initializeCurrentYear() {

    const yearElements = document.querySelectorAll(
        "[data-current-year]"
    );

    if (yearElements.length === 0) {
        return;
    }

    const currentYear = new Date().getFullYear();

    yearElements.forEach((element) => {

        element.textContent = String(currentYear);

    });

}


/* ========================================
   パスワード表示・非表示
======================================== */

/**
 * パスワード表示ボタンを設定します。
 *
 * HTML例：
 *
 * <button
 *     type="button"
 *     data-password-toggle="password"
 * >
 * </button>
 */
function initializePasswordToggle() {

    const toggleButtons = document.querySelectorAll(
        "[data-password-toggle]"
    );

    if (toggleButtons.length === 0) {
        return;
    }

    toggleButtons.forEach((button) => {

        button.addEventListener("click", () => {

            const inputId = button.dataset.passwordToggle;

            if (!inputId) {
                return;
            }

            const passwordInput = document.getElementById(inputId);

            if (!passwordInput) {
                return;
            }

            const isCurrentlyVisible =
                passwordInput.type === "text";

            /*
             * 現在表示中ならpasswordへ戻し、
             * 非表示中ならtextへ変更します。
             */
            passwordInput.type =
                isCurrentlyVisible
                    ? "password"
                    : "text";

            /*
             * CSSで目のアイコンを切り替えるためのクラス
             */
            button.classList.toggle(
                "is-visible",
                !isCurrentlyVisible
            );

            button.setAttribute(
                "aria-pressed",
                String(!isCurrentlyVisible)
            );

            button.setAttribute(
                "aria-label",
                isCurrentlyVisible
                    ? "パスワードを表示する"
                    : "パスワードを非表示にする"
            );

        });

    });

}


/* ========================================
   共通フォームバリデーション
======================================== */

/**
 * data-form属性を持つフォームを取得して、
 * 共通入力チェックを設定します。
 *
 * 対象：
 *
 * data-form="login"
 * data-form="register"
 */
function initializeCommonFormValidation() {

    const forms = document.querySelectorAll(
        "form[data-form]"
    );

    if (forms.length === 0) {
        return;
    }

    forms.forEach((form) => {

        /*
         * 送信時の入力チェック
         */
        form.addEventListener("submit", (event) => {

            clearAllFormErrors(form);

            const isValid = validateRequiredFields(form);

            if (!isValid) {

                event.preventDefault();

                const firstInvalidField = form.querySelector(
                    ".is-invalid"
                );

                if (firstInvalidField) {
                    firstInvalidField.focus();
                }

            }

        });


        /*
         * 入力を始めたら、その項目の
         * エラー表示を解除します。
         */
        const inputElements = form.querySelectorAll(
            "input, textarea, select"
        );

        inputElements.forEach((input) => {

            const eventName =
                input.type === "checkbox"
                    ? "change"
                    : "input";

            input.addEventListener(eventName, () => {

                removeFieldError(input, form);

            });

        });

    });

}


/**
 * 必須項目・文字数・パターンを確認します。
 *
 * @param {HTMLFormElement} form
 * @returns {boolean}
 */
function validateRequiredFields(form) {

    let isValid = true;

    const fields = form.querySelectorAll(
        "input, textarea, select"
    );

    fields.forEach((field) => {

        /*
         * 無効化されている項目は検証しません。
         */
        if (field.disabled) {
            return;
        }

        /*
         * チェックボックス
         */
        if (field.type === "checkbox") {

            if (field.required && !field.checked) {

                setFieldError(
                    field,
                    "この項目への同意が必要です。",
                    form
                );

                isValid = false;

            }

            return;
        }

        /*
         * ラジオボタン
         */
        if (field.type === "radio") {

            if (!field.required) {
                return;
            }

            const radioGroup = form.querySelectorAll(
                `input[type="radio"][name="${escapeSelector(field.name)}"]`
            );

            const isChecked = Array.from(radioGroup).some(
                (radio) => radio.checked
            );

            if (!isChecked) {

                setFieldError(
                    field,
                    "いずれかを選択してください。",
                    form
                );

                isValid = false;

            }

            return;
        }

        const value = field.value.trim();

        /*
         * 必須入力
         */
        if (field.required && value === "") {

            setFieldError(
                field,
                "この項目を入力してください。",
                form
            );

            isValid = false;

            return;
        }

        /*
         * 未入力かつ必須でない場合は、
         * それ以降の検証を行いません。
         */
        if (value === "") {
            return;
        }

        /*
         * 最小文字数
         */
        if (
            field.minLength > 0 &&
            value.length < field.minLength
        ) {

            setFieldError(
                field,
                `${field.minLength}文字以上で入力してください。`,
                form
            );

            isValid = false;

            return;
        }

        /*
         * 最大文字数
         */
        if (
            field.maxLength > 0 &&
            value.length > field.maxLength
        ) {

            setFieldError(
                field,
                `${field.maxLength}文字以内で入力してください。`,
                form
            );

            isValid = false;

            return;
        }

        /*
         * pattern属性の確認
         */
        if (field.pattern) {

            const pattern = new RegExp(
                `^(?:${field.pattern})$`
            );

            if (!pattern.test(value)) {

                setFieldError(
                    field,
                    "入力できない文字が含まれています。",
                    form
                );

                isValid = false;

                return;
            }

        }

        /*
         * email形式の確認
         */
        if (
            field.type === "email" &&
            !field.validity.valid
        ) {

            setFieldError(
                field,
                "正しいメールアドレスを入力してください。",
                form
            );

            isValid = false;

        }

    });

    return isValid;

}


/**
 * 入力欄にエラーを表示します。
 *
 * @param {HTMLElement} field
 * @param {string} message
 * @param {HTMLFormElement} form
 */
function setFieldError(field, message, form) {

    field.classList.add("is-invalid");

    field.setAttribute("aria-invalid", "true");

    if (!field.id) {
        return;
    }

    const errorElement = form.querySelector(
        `[data-error-for="${escapeSelector(field.id)}"]`
    );

    if (!errorElement) {
        return;
    }

    errorElement.textContent = message;

}


/**
 * 1つの入力欄のエラーを解除します。
 *
 * @param {HTMLElement} field
 * @param {HTMLFormElement} form
 */
function removeFieldError(field, form) {

    field.classList.remove("is-invalid");

    field.removeAttribute("aria-invalid");

    if (!field.id) {
        return;
    }

    const errorElement = form.querySelector(
        `[data-error-for="${escapeSelector(field.id)}"]`
    );

    if (!errorElement) {
        return;
    }

    errorElement.textContent = "";

}


/**
 * フォーム内のすべてのエラー表示を消します。
 *
 * @param {HTMLFormElement} form
 */
function clearAllFormErrors(form) {

    const invalidFields = form.querySelectorAll(
        ".is-invalid"
    );

    invalidFields.forEach((field) => {

        field.classList.remove("is-invalid");

        field.removeAttribute("aria-invalid");

    });

    const errorElements = form.querySelectorAll(
        "[data-error-for]"
    );

    errorElements.forEach((element) => {

        element.textContent = "";

    });

}


/* ========================================
   ページ表示アニメーション
======================================== */

/**
 * data-animate属性を持つ要素へ
 * is-visibleクラスを追加します。
 *
 * HTML例：
 *
 * data-animate="fade-left"
 * data-animate="fade-right"
 * data-animate="fade-up"
 */
function initializeEntryAnimation() {

    const animatedElements = document.querySelectorAll(
        "[data-animate]"
    );

    if (animatedElements.length === 0) {
        return;
    }

    /*
     * 動きを減らす設定を使用している場合は、
     * 待ち時間なしで表示します。
     */
    const prefersReducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches;

    if (prefersReducedMotion) {

        animatedElements.forEach((element) => {

            element.classList.add("is-visible");

        });

        return;
    }

    requestAnimationFrame(() => {

        animatedElements.forEach((element, index) => {

            const delay = index * 120;

            window.setTimeout(() => {

                element.classList.add("is-visible");

            }, delay);

        });

    });

}


/* ========================================
   CSSセレクター用エスケープ
======================================== */

/**
 * IDやnameをquerySelector内で安全に扱います。
 *
 * @param {string} value
 * @returns {string}
 */
function escapeSelector(value) {

    if (
        typeof CSS !== "undefined" &&
        typeof CSS.escape === "function"
    ) {
        return CSS.escape(value);
    }

    return value.replace(
        /([!"#$%&'()*+,.\/:;<=>?@[\\\]^`{|}~])/g,
        "\\$1"
    );

}