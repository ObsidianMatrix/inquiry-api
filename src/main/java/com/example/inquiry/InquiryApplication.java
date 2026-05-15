package com.example.inquiry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot アプリの起動クラスです。
 *
 * この main メソッドを実行すると、問い合わせ管理 API が起動します。
 */
@SpringBootApplication
public class InquiryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InquiryApplication.class, args);
    }
}
