package com.example.inquiry.model;

/**
 * 問い合わせ 1 件分のデータを表すクラスです。
 *
 * Excel の 1 行が、この Inquiry オブジェクト 1 個に対応します。
 */
public class Inquiry {

    private String id;
    private String customerName;
    private String email;
    private String title;
    private String content;
    private String status;
    private String createdAt;
    private String updatedAt;
    private String deletedAt;

    public Inquiry() {
    }

    public Inquiry(
            String id,
            String customerName,
            String email,
            String title,
            String content,
            String status,
            String createdAt,
            String updatedAt,
            String deletedAt
    ) {
        this.id = id;
        this.customerName = customerName;
        this.email = email;
        this.title = title;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    /**
     * deletedAt が入力されていれば、削除済みデータとして扱います。
     *
     * Excel の空セルは空文字になる想定ですが、
     * 念のため null でも落ちないようにしています。
     *
     * @return 削除済みなら true
     */
    public boolean isDeleted() {
        boolean hasDeletedAt = hasText(deletedAt);

        return hasDeletedAt;
    }

    private boolean hasText(String value) {
        boolean hasValue = value != null;

        if (!hasValue) {
            return false;
        }

        return !value.isBlank();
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

    public String getDeletedAt() {
        return deletedAt;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setDeletedAt(String deletedAt) {
        this.deletedAt = deletedAt;
    }
}
