package com.example.inquiry.service;

import com.example.inquiry.dto.CreateInquiryRequest;
import com.example.inquiry.dto.InquiryResponse;
import com.example.inquiry.dto.UpdateInquiryRequest;
import com.example.inquiry.exception.InquiryNotFoundException;
import com.example.inquiry.model.Inquiry;
import com.example.inquiry.repository.InquiryRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * 問い合わせに関する業務処理を書くクラスです。
 *
 * Controller は API の入口だけを担当し、
 * Service が「何をどう処理するか」を担当します。
 */
@Service
public class InquiryService {

    private static final String EMPTY_VALUE = "";

    private static final String ID_PREFIX = "inquiry-";

    private static final String STATUS_OPEN = "open";
    private static final String STATUS_IN_PROGRESS = "in-progress";
    private static final String STATUS_CLOSED = "closed";
    private static final String STATUS_ERROR_MESSAGE = "status must be open, in-progress, or closed.";

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            STATUS_OPEN,
            STATUS_IN_PROGRESS,
            STATUS_CLOSED
    );

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final InquiryRepository inquiryRepository;

    public InquiryService(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    /**
     * 問い合わせ一覧を取得します。
     *
     * @return API レスポンス用の問い合わせ一覧
     */
    public List<InquiryResponse> findAll() {
        List<Inquiry> inquiries = inquiryRepository.findAll();

        return inquiries.stream()
                .map(InquiryResponse::from)
                .toList();
    }

    /**
     * ID を指定して問い合わせを 1 件取得します。
     *
     * @param id 問い合わせ ID
     * @return API レスポンス用の問い合わせ
     */
    public InquiryResponse findById(String id) {
        Inquiry inquiry = findExistingInquiry(id);

        return InquiryResponse.from(inquiry);
    }

    /**
     * 問い合わせを新規登録します。
     *
     * @param request 登録リクエスト
     * @return 登録した問い合わせ
     */
    public InquiryResponse create(CreateInquiryRequest request) {
        String now = nowAsText();

        Inquiry inquiry = new Inquiry(
                createInquiryId(),
                request.getCustomerName(),
                request.getEmail(),
                request.getTitle(),
                request.getContent(),
                STATUS_OPEN,
                now,
                now,
                EMPTY_VALUE
        );

        Inquiry savedInquiry = inquiryRepository.save(inquiry);

        return InquiryResponse.from(savedInquiry);
    }

    /**
     * 問い合わせを更新します。
     *
     * @param id 問い合わせ ID
     * @param request 更新リクエスト
     * @return 更新した問い合わせ
     */
    public InquiryResponse update(String id, UpdateInquiryRequest request) {
        Inquiry inquiry = findExistingInquiry(id);

        applyTitleIfNeeded(inquiry, request);
        applyContentIfNeeded(inquiry, request);
        applyStatusIfNeeded(inquiry, request);

        inquiry.setUpdatedAt(nowAsText());

        Inquiry updatedInquiry = inquiryRepository.update(inquiry);

        return InquiryResponse.from(updatedInquiry);
    }

    /**
     * 問い合わせを削除扱いにします。
     *
     * @param id 問い合わせ ID
     */
    public void delete(String id) {
        Inquiry inquiry = findExistingInquiry(id);
        String now = nowAsText();

        inquiry.setDeletedAt(now);
        inquiry.setUpdatedAt(now);

        inquiryRepository.update(inquiry);
    }

    /**
     * 更新リクエストに title があれば、問い合わせタイトルを更新します。
     *
     * @param inquiry 更新対象の問い合わせ
     * @param request 更新リクエスト
     */
    private void applyTitleIfNeeded(Inquiry inquiry, UpdateInquiryRequest request) {
        boolean hasTitle = request.hasTitle();

        if (!hasTitle) {
            return;
        }

        inquiry.setTitle(request.getTitle());
    }

    /**
     * 更新リクエストに content があれば、問い合わせ内容を更新します。
     *
     * @param inquiry 更新対象の問い合わせ
     * @param request 更新リクエスト
     */
    private void applyContentIfNeeded(Inquiry inquiry, UpdateInquiryRequest request) {
        boolean hasContent = request.hasContent();

        if (!hasContent) {
            return;
        }

        inquiry.setContent(request.getContent());
    }

    /**
     * 更新リクエストに status があれば、許可された値か確認してから更新します。
     *
     * @param inquiry 更新対象の問い合わせ
     * @param request 更新リクエスト
     */
    private void applyStatusIfNeeded(Inquiry inquiry, UpdateInquiryRequest request) {
        boolean hasStatus = request.hasStatus();

        if (!hasStatus) {
            return;
        }

        validateStatus(request.getStatus());
        inquiry.setStatus(request.getStatus());
    }

    /**
     * 削除されていない問い合わせを ID で探します。
     *
     * @param id 問い合わせ ID
     * @return 見つかった問い合わせ
     */
    private Inquiry findExistingInquiry(String id) {
        return inquiryRepository.findById(id)
                .orElseThrow(() -> new InquiryNotFoundException(id));
    }

    /**
     * status が許可された値か確認します。
     *
     * @param status 対応状況
     */
    private void validateStatus(String status) {
        boolean isAllowedStatus = ALLOWED_STATUSES.contains(status);

        if (!isAllowedStatus) {
            throw new IllegalArgumentException(STATUS_ERROR_MESSAGE);
        }
    }

    /**
     * 問い合わせ ID を作ります。
     *
     * @return 問い合わせ ID
     */
    private String createInquiryId() {
        return ID_PREFIX + UUID.randomUUID();
    }

    /**
     * 現在日時を API と Excel で扱いやすい文字列に変換します。
     *
     * OffsetDateTime ではなく LocalDateTime にしているのは、
     * Excel の初期データと同じ形式で揃えるためです。
     *
     * @return 現在日時の文字列
     */
    private String nowAsText() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }
}
