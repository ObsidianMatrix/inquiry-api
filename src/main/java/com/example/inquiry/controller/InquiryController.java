package com.example.inquiry.controller;

import com.example.inquiry.dto.CreateInquiryRequest;
import com.example.inquiry.dto.InquiryResponse;
import com.example.inquiry.dto.UpdateInquiryRequest;
import com.example.inquiry.service.InquiryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 問い合わせ API の入口です。
 *
 * URL と Java のメソッドを対応させる役割を持ちます。
 */
@RestController
public class InquiryController {

    private static final String INQUIRIES_PATH = "/api/inquiries";
    private static final String INQUIRY_PATH = INQUIRIES_PATH + "/{id}";

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    /**
     * 問い合わせ一覧を取得します。
     *
     * GET /api/inquiries
     *
     * @return 問い合わせ一覧
     */
    @GetMapping(INQUIRIES_PATH)
    public List<InquiryResponse> getInquiries() {
        return inquiryService.findAll();
    }

    /**
     * 問い合わせを 1 件取得します。
     *
     * GET /api/inquiries/{id}
     *
     * @param id 問い合わせ ID
     * @return 問い合わせ
     */
    @GetMapping(INQUIRY_PATH)
    public InquiryResponse getInquiry(@PathVariable String id) {
        return inquiryService.findById(id);
    }

    /**
     * 問い合わせを登録します。
     *
     * POST /api/inquiries
     *
     * @param request 登録リクエスト
     * @return 登録した問い合わせ
     */
    @PostMapping(INQUIRIES_PATH)
    @ResponseStatus(HttpStatus.CREATED)
    public InquiryResponse createInquiry(@Valid @RequestBody CreateInquiryRequest request) {
        return inquiryService.create(request);
    }

    /**
     * 問い合わせを更新します。
     *
     * PATCH /api/inquiries/{id}
     *
     * @param id 問い合わせ ID
     * @param request 更新リクエスト
     * @return 更新した問い合わせ
     */
    @PatchMapping(INQUIRY_PATH)
    public InquiryResponse updateInquiry(
            @PathVariable String id,
            @RequestBody UpdateInquiryRequest request
    ) {
        return inquiryService.update(id, request);
    }

    /**
     * 問い合わせを削除扱いにします。
     *
     * DELETE /api/inquiries/{id}
     *
     * @param id 問い合わせ ID
     */
    @DeleteMapping(INQUIRY_PATH)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInquiry(@PathVariable String id) {
        inquiryService.delete(id);
    }
}
