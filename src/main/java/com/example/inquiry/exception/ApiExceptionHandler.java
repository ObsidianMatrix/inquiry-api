package com.example.inquiry.exception;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * API のエラーをまとめて処理するクラスです。
 *
 * Controller や Service で例外が発生したときに、
 * 利用者に分かりやすい JSON 形式でエラーを返します。
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String DEFAULT_VALIDATION_MESSAGE = "Invalid request.";
    private static final String UNEXPECTED_ERROR_MESSAGE = "Unexpected error occurred.";

    /**
     * 問い合わせが見つからない場合は、404 Not Found を返します。
     *
     * @param exception 見つからないことを表す例外
     * @return API エラーレスポンス
     */
    @ExceptionHandler(InquiryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleInquiryNotFound(InquiryNotFoundException exception) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * 入力値や状態値が不正な場合は、400 Bad Request を返します。
     *
     * @param exception 不正な引数を表す例外
     * @return API エラーレスポンス
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * @Valid の入力チェックでエラーになった場合は、400 Bad Request を返します。
     *
     * @param exception 入力チェックの例外
     * @return API エラーレスポンス
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        boolean hasFieldError = fieldError != null;

        if (!hasFieldError) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, DEFAULT_VALIDATION_MESSAGE);
        }

        String message = fieldError.getDefaultMessage();
        boolean hasMessage = hasText(message);

        if (!hasMessage) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, DEFAULT_VALIDATION_MESSAGE);
        }

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * 想定外のエラーは、500 Internal Server Error を返します。
     *
     * @param exception 想定外の例外
     * @return API エラーレスポンス
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR_MESSAGE);
    }

    /**
     * HTTP ステータスとメッセージから、共通のエラーレスポンスを作ります。
     *
     * Map ではなく型を持つ record を使うことで、
     * レスポンスの形が読み取りやすくなります。
     *
     * @param status HTTP ステータス
     * @param message エラーメッセージ
     * @return API エラーレスポンス
     */
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus status, String message) {
        ApiErrorResponse body = new ApiErrorResponse(
                OffsetDateTime.now(ZoneOffset.UTC).toString(),
                status.value(),
                status.getReasonPhrase(),
                message
        );

        return ResponseEntity.status(status).body(body);
    }

    /**
     * 文字列が入力されているかを判定します。
     *
     * null と空文字の扱いを 1 箇所にまとめることで、
     * if 文の条件を読みやすくします。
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

    /**
     * API エラー時に返す JSON の形です。
     *
     * @param timestamp エラー発生時刻
     * @param status HTTP ステータスコード
     * @param error HTTP ステータス名
     * @param message エラーメッセージ
     */
    private record ApiErrorResponse(
            String timestamp,
            int status,
            String error,
            String message
    ) {
    }
}
