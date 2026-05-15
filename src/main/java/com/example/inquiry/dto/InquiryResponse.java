package com.example.inquiry.dto;

import com.example.inquiry.model.Inquiry;

/**
 * API で返す問い合わせデータの形です。
 *
 * deletedAt は通常のレスポンスでは返しません。
 */
public class InquiryResponse {

    private final String id;
    private final String customerName;
    private final String email;
    private final String title;
    private final String content;
    private final String status;
    private final String createdAt;
    private final String updatedAt;

    public InquiryResponse(
            String id,
            String customerName,
            String email,
            String title,
            String content,
            String status,
            String createdAt,
            String updatedAt
    ) {
        this.id = id;
        this.customerName = customerName;
        this.email = email;
        this.title = title;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * アプリ内部の Inquiry を、API で返す InquiryResponse に変換します。
     *
     * @param inquiry 問い合わせデータ
     * @return API レスポンス用の問い合わせデータ
     */
    public static InquiryResponse from(Inquiry inquiry) {
        return new InquiryResponse(
                inquiry.getId(),
                inquiry.getCustomerName(),
                inquiry.getEmail(),
                inquiry.getTitle(),
                inquiry.getContent(),
                inquiry.getStatus(),
                inquiry.getCreatedAt(),
                inquiry.getUpdatedAt()
        );
    }

    public String getId() {
        return id;
    }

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

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
