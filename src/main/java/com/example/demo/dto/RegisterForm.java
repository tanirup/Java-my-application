package com.example.demo.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterForm {

    @NotBlank(message = "ユーザーIDを入力してください。")
    @Size(min = 4, max = 30,
          message = "ユーザーIDは4文字以上30文字以内で入力してください。")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "ユーザーIDは半角英数字とアンダースコアのみ使用できます。"
    )
    private String userId;

    @NotBlank(message = "パスワードを入力してください。")
    @Size(min = 8, max = 64,
          message = "パスワードは8文字以上64文字以内で入力してください。")
    private String password;

    @NotBlank(message = "確認用パスワードを入力してください。")
    private String passwordConfirm;

    @NotBlank(message = "名前を入力してください。")
    @Size(max = 100,
          message = "名前は100文字以内で入力してください。")
    private String name;

    @AssertTrue(message = "利用規約への同意が必要です。")
    private boolean terms;

    public RegisterForm() {
    }

    @AssertTrue(message = "パスワードが一致していません。")
    public boolean isPasswordConfirmed() {

        if (password == null || passwordConfirm == null) {
            return false;
        }

        return password.equals(passwordConfirm);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isTerms() {
        return terms;
    }

    public void setTerms(boolean terms) {
        this.terms = terms;
    }
}