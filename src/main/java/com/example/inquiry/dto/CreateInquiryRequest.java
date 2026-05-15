package com.example.inquiry.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 問い合わせ登録 API で受け取る JSON の形です。
 *
 * id や createdAt は API 側で作るため、リクエストには含めません。
 */
public class CreateInquiryRequest {

    @NotBlank(message = "customerName is required.")
    private String customerName;

    @NotBlank(message = "email is required.")
    private String email;

    @NotBlank(message = "title is required.")
    private String title;

    @NotBlank(message = "content is required.")
    private String content;

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
