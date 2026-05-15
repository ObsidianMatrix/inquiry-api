package com.example.inquiry.exception;

/**
 * 指定された問い合わせが見つからなかったときに使う例外です。
 */
public class InquiryNotFoundException extends RuntimeException {

    public InquiryNotFoundException(String id) {
        super("Inquiry not found. id=" + id);
    }
}
