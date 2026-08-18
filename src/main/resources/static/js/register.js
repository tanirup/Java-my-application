"use strict";

document.addEventListener("DOMContentLoaded", () => {
    initializeRegisterForm();
});

/* ========================================
   新規登録画面の初期化
======================================== */

function initializeRegisterForm() {
    const registerForm = document.querySelector(
        'form[data-form="register"]'
    );

    if (!registerForm) {
        return;
    }

    const nameInput =
        registerForm.querySelector("#name");

    const userIdInput =
        registerForm.querySelector("#userid");

    const passwordInput =
        registerForm.querySelector("#password");

    const passwordConfirmInput =
        registerForm.querySelector("#passwordConfirm");

    const termsInput =
        registerForm.querySelector("#terms");

    const submitButton =
        registerForm.querySelector('button[type="submit"]');

    initializePasswordStrength(passwordInput);

    initializePasswordConfirmation(
        passwordInput,
        passwordConfirmInput,
        registerForm
    );

    initializeRegisterButtonState(
        nameInput,
        userIdInput,
        passwordInput,
        passwordConfirmInput,
        termsInput,
        submitButton
    );

    initializeRegisterSubmission(
        registerForm,
        nameInput,
        userIdInput,
        passwordInput,
        passwordConfirmInput,
        termsInput,
        submitButton
    );
}

/* ========================================
   パスワード強度
======================================== */

function initializePasswordStrength(passwordInput) {
    if (!passwordInput) {
        return;
    }

    const strengthBar = document.querySelector(
        "[data-strength-bar]"
    );

    const strengthText = document.querySelector(
        "[data-strength-text]"
    );

    if (!strengthBar || !strengthText) {
        return;
    }

    const updateStrength = () => {
        const result = calculatePasswordStrength(
            passwordInput.value
        );

        strengthBar.style.width =
            `${result.percentage}%`;

        strengthBar.dataset.level = result.level;

        strengthText.textContent = result.label;

        strengthText.dataset.level = result.level;
    };

    passwordInput.addEventListener(
        "input",
        updateStrength
    );

    updateStrength();
}

function calculatePasswordStrength(password) {
    if (password.length === 0) {
        return {
            percentage: 0,
            label: "パスワード強度",
            level: "empty"
        };
    }

    let score = 0;

    if (password.length >= 8) {
        score += 1;
    }

    if (password.length >= 12) {
        score += 1;
    }

    if (/[a-z]/.test(password)) {
        score += 1;
    }

    if (/[A-Z]/.test(password)) {
        score += 1;
    }

    if (/[0-9]/.test(password)) {
        score += 1;
    }

    if (/[^a-zA-Z0-9]/.test(password)) {
        score += 1;
    }

    if (score <= 2) {
        return {
            percentage: 30,
            label: "弱い",
            level: "weak"
        };
    }

    if (score <= 4) {
        return {
            percentage: 65,
            label: "普通",
            level: "medium"
        };
    }

    return {
        percentage: 100,
        label: "強い",
        level: "strong"
    };
}

/* ========================================
   パスワード一致確認
======================================== */

function initializePasswordConfirmation(
    passwordInput,
    passwordConfirmInput,
    registerForm
) {
    if (!passwordInput || !passwordConfirmInput) {
        return;
    }

    const checkPasswordMatch = () => {
        if (passwordConfirmInput.value.length === 0) {
            clearRegisterFieldError(
                passwordConfirmInput,
                registerForm
            );

            return true;
        }

        if (
            passwordInput.value !==
            passwordConfirmInput.value
        ) {
            showRegisterFieldError(
                passwordConfirmInput,
                "パスワードが一致していません。",
                registerForm
            );

            return false;
        }

        clearRegisterFieldError(
            passwordConfirmInput,
            registerForm
        );

        return true;
    };

    passwordInput.addEventListener(
        "input",
        checkPasswordMatch
    );

    passwordConfirmInput.addEventListener(
        "input",
        checkPasswordMatch
    );
}

/* ========================================
   登録ボタンの状態
======================================== */

function initializeRegisterButtonState(
    nameInput,
    userIdInput,
    passwordInput,
    passwordConfirmInput,
    termsInput,
    submitButton
) {
    if (!submitButton) {
        return;
    }

    const updateButtonState = () => {
        const hasName =
            nameInput?.value.trim().length > 0;

        const hasUserId =
            userIdInput?.value.trim().length > 0;

        const hasPassword =
            passwordInput?.value.length > 0;

        const passwordsMatch =
            passwordInput?.value ===
            passwordConfirmInput?.value;

        const hasAcceptedTerms =
            termsInput?.checked === true;

        const isReady =
            hasName &&
            hasUserId &&
            hasPassword &&
            passwordsMatch &&
            hasAcceptedTerms;

        submitButton.classList.toggle(
            "is-ready",
            Boolean(isReady)
        );
    };

    const inputs = [
        nameInput,
        userIdInput,
        passwordInput,
        passwordConfirmInput
    ];

    inputs.forEach((input) => {
        input?.addEventListener(
            "input",
            updateButtonState
        );
    });

    termsInput?.addEventListener(
        "change",
        updateButtonState
    );

    updateButtonState();
}

/* ========================================
   登録送信処理
======================================== */

function initializeRegisterSubmission(
    registerForm,
    nameInput,
    userIdInput,
    passwordInput,
    passwordConfirmInput,
    termsInput,
    submitButton
) {
    registerForm.addEventListener("submit", (event) => {
        const isRegisterValid =
            validateRegisterForm(
                registerForm,
                nameInput,
                userIdInput,
                passwordInput,
                passwordConfirmInput,
                termsInput
            );

        if (!isRegisterValid) {
            event.preventDefault();

            const firstInvalidField =
                registerForm.querySelector(
                    ".is-invalid"
                );

            firstInvalidField?.focus();

            return;
        }

        if (nameInput) {
            nameInput.value =
                nameInput.value.trim();
        }

        if (userIdInput) {
            userIdInput.value =
                userIdInput.value.trim();
        }

        setRegisterButtonLoading(
            submitButton
        );
    });
}

function validateRegisterForm(
    registerForm,
    nameInput,
    userIdInput,
    passwordInput,
    passwordConfirmInput,
    termsInput
) {
    let isValid = true;

    if (
        nameInput &&
        nameInput.value.trim().length === 0
    ) {
        showRegisterFieldError(
            nameInput,
            "お名前を入力してください。",
            registerForm
        );

        isValid = false;
    }

    if (
        userIdInput &&
        userIdInput.value.trim().length < 4
    ) {
        showRegisterFieldError(
            userIdInput,
            "ユーザーIDは4文字以上で入力してください。",
            registerForm
        );

        isValid = false;
    }

    if (
        passwordInput &&
        passwordInput.value.length < 8
    ) {
        showRegisterFieldError(
            passwordInput,
            "パスワードは8文字以上で入力してください。",
            registerForm
        );

        isValid = false;
    }

    if (
        passwordInput &&
        passwordConfirmInput &&
        passwordInput.value !==
        passwordConfirmInput.value
    ) {
        showRegisterFieldError(
            passwordConfirmInput,
            "パスワードが一致していません。",
            registerForm
        );

        isValid = false;
    }

    if (termsInput && !termsInput.checked) {
        showRegisterFieldError(
            termsInput,
            "利用規約への同意が必要です。",
            registerForm
        );

        isValid = false;
    }

    return isValid;
}

/* ========================================
   登録画面専用エラー表示
======================================== */

function showRegisterFieldError(
    field,
    message,
    registerForm
) {
    if (!field) {
        return;
    }

    field.classList.add("is-invalid");
    field.setAttribute("aria-invalid", "true");

    if (!field.id) {
        return;
    }

    const errorElement = registerForm.querySelector(
        `[data-error-for="${field.id}"]`
    );

    if (errorElement) {
        errorElement.textContent = message;
    }
}

function clearRegisterFieldError(
    field,
    registerForm
) {
    if (!field) {
        return;
    }

    field.classList.remove("is-invalid");
    field.removeAttribute("aria-invalid");

    if (!field.id) {
        return;
    }

    const errorElement = registerForm.querySelector(
        `[data-error-for="${field.id}"]`
    );

    if (errorElement) {
        errorElement.textContent = "";
    }
}

/* ========================================
   送信中表示
======================================== */

function setRegisterButtonLoading(
    submitButton
) {
    if (!submitButton || submitButton.disabled) {
        return;
    }

    submitButton.disabled = true;
    submitButton.classList.add("is-loading");
    submitButton.setAttribute(
        "aria-busy",
        "true"
    );

    const buttonText =
        submitButton.querySelector("span");

    if (buttonText) {
        buttonText.textContent =
            "アカウント作成中...";
    }
}

/* ========================================
   戻る操作時の復元
======================================== */

window.addEventListener("pageshow", () => {
    const submitButton = document.querySelector(
        'form[data-form="register"] button[type="submit"]'
    );

    if (!submitButton) {
        return;
    }

    submitButton.disabled = false;

    submitButton.classList.remove(
        "is-loading"
    );

    submitButton.removeAttribute(
        "aria-busy"
    );

    const buttonText =
        submitButton.querySelector("span");

    if (buttonText) {
        buttonText.textContent =
            "アカウントを作成";
    }
});