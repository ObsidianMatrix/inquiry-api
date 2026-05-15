package com.example.inquiry.dto;

/**
 * 問い合わせ更新 API で受け取る JSON の形です。
 *
 * PATCH では一部の項目だけ変更できるようにします。
 */
public class UpdateInquiryRequest {

    private String title;
    private String content;
    private String status;

    /**
     * title が変更対象として送られているかを判定します。
     *
     * @return title が入力されていれば true
     */
    public boolean hasTitle() {
        boolean hasTitle = hasText(title);

        return hasTitle;
    }

    /**
     * content が変更対象として送られているかを判定します。
     *
     * @return content が入力されていれば true
     */
    public boolean hasContent() {
        boolean hasContent = hasText(content);

        return hasContent;
    }

    /**
     * status が変更対象として送られているかを判定します。
     *
     * @return status が入力されていれば true
     */
    public boolean hasStatus() {
        boolean hasStatus = hasText(status);

        return hasStatus;
    }

    /**
     * 文字列が入力されているかを判定します。
     *
     * null 判定と空文字判定を 1 箇所にまとめることで、
     * 各 hasXxx メソッドの意図を読みやすくします。
     *
     * @param value 判定する文字列
     * @return 文字が入力されていれば true
     */
    private boolean hasText(String value) {
        boolean hasValue = value != null;

        if (!hasValue) {
            return false;
        }

        return !value.isBlank();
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

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
