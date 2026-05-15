package com.example.inquiry.repository;

import com.example.inquiry.model.Inquiry;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/**
 * Excel を読み書きするクラスです。
 *
 * この教材では、Excel の 1 行を Inquiry オブジェクト 1 個として扱います。
 */
@Repository
public class InquiryRepository {

    private static final int FIRST_DATA_ROW_INDEX = 1;

    private static final int ID_COLUMN_INDEX = 0;
    private static final int CUSTOMER_NAME_COLUMN_INDEX = 1;
    private static final int EMAIL_COLUMN_INDEX = 2;
    private static final int TITLE_COLUMN_INDEX = 3;
    private static final int CONTENT_COLUMN_INDEX = 4;
    private static final int STATUS_COLUMN_INDEX = 5;
    private static final int CREATED_AT_COLUMN_INDEX = 6;
    private static final int UPDATED_AT_COLUMN_INDEX = 7;
    private static final int DELETED_AT_COLUMN_INDEX = 8;

    private static final String EMPTY_VALUE = "";
    private static final String EXCEL_READ_ERROR_MESSAGE = "Failed to read Excel file.";
    private static final String EXCEL_WRITE_ERROR_MESSAGE = "Failed to write Excel file.";
    private static final String SHEET_NOT_FOUND_MESSAGE = "Excel sheet is not found: ";
    private static final String ROW_NOT_FOUND_MESSAGE = "Inquiry row not found.";

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path filePath;
    private final String sheetName;
    private final ReentrantLock lock = new ReentrantLock();
    private final DataFormatter dataFormatter = new DataFormatter();

    public InquiryRepository(
            @Value("${app.excel.file-path}") String filePath,
            @Value("${app.excel.sheet-name}") String sheetName
    ) {
        this.filePath = Path.of(filePath);
        this.sheetName = sheetName;
    }

    /**
     * 削除されていない問い合わせをすべて取得します。
     *
     * @return 問い合わせ一覧
     */
    public List<Inquiry> findAll() {
        lock.lock();

        try (XSSFWorkbook workbook = readWorkbook()) {
            Sheet sheet = getSheet(workbook);

            return readActiveInquiries(sheet);
        } catch (IOException exception) {
            throw new IllegalStateException(EXCEL_READ_ERROR_MESSAGE, exception);
        } finally {
            lock.unlock();
        }
    }

    /**
     * ID を指定して問い合わせを 1 件取得します。
     *
     * @param id 問い合わせ ID
     * @return 見つかった問い合わせ
     */
    public Optional<Inquiry> findById(String id) {
        return findAll().stream()
                .filter(inquiry -> inquiry.getId().equals(id))
                .findFirst();
    }

    /**
     * 新しい問い合わせを Excel に追加します。
     *
     * @param inquiry 追加する問い合わせ
     * @return 追加した問い合わせ
     */
    public Inquiry save(Inquiry inquiry) {
        lock.lock();

        try (XSSFWorkbook workbook = readWorkbook()) {
            Sheet sheet = getSheet(workbook);
            int nextRowIndex = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(nextRowIndex);

            writeInquiry(row, inquiry);
            writeWorkbook(workbook);

            return inquiry;
        } catch (IOException exception) {
            throw new IllegalStateException(EXCEL_WRITE_ERROR_MESSAGE, exception);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 既存の問い合わせを更新します。
     *
     * @param inquiry 更新後の問い合わせ
     * @return 更新した問い合わせ
     */
    public Inquiry update(Inquiry inquiry) {
        lock.lock();

        try (XSSFWorkbook workbook = readWorkbook()) {
            Sheet sheet = getSheet(workbook);
            Row row = findRowById(sheet, inquiry.getId())
                    .orElseThrow(() -> new IllegalArgumentException(ROW_NOT_FOUND_MESSAGE));

            writeInquiry(row, inquiry);
            writeWorkbook(workbook);

            return inquiry;
        } catch (IOException exception) {
            throw new IllegalStateException(EXCEL_WRITE_ERROR_MESSAGE, exception);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Excel シートから削除されていない問い合わせだけを読み取ります。
     *
     * @param sheet 読み取り対象のシート
     * @return 削除されていない問い合わせ一覧
     */
    private List<Inquiry> readActiveInquiries(Sheet sheet) {
        List<Inquiry> inquiries = new ArrayList<>();
        int lastRowNumber = sheet.getLastRowNum();

        for (int rowIndex = FIRST_DATA_ROW_INDEX; rowIndex <= lastRowNumber; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            boolean hasRow = row != null;

            if (!hasRow) {
                continue;
            }

            Inquiry inquiry = toInquiry(row);
            boolean isDeleted = inquiry.isDeleted();

            if (!isDeleted) {
                inquiries.add(inquiry);
            }
        }

        return inquiries;
    }

    /**
     * Excel の中から、指定された ID の行を探します。
     *
     * @param sheet 検索対象のシート
     * @param id 問い合わせ ID
     * @return 見つかった行
     */
    private Optional<Row> findRowById(Sheet sheet, String id) {
        int lastRowNumber = sheet.getLastRowNum();

        for (int rowIndex = FIRST_DATA_ROW_INDEX; rowIndex <= lastRowNumber; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            boolean hasRow = row != null;

            if (!hasRow) {
                continue;
            }

            String rowId = readTextCell(row, ID_COLUMN_INDEX);
            boolean isTargetRow = rowId.equals(id);

            if (isTargetRow) {
                return Optional.of(row);
            }
        }

        return Optional.empty();
    }

    /**
     * Excel の 1 行を Inquiry オブジェクトに変換します。
     *
     * 日時列は Excel 内部のシリアル値になることがあるため、
     * readDateTimeCell で ISO 形式の文字列にそろえます。
     *
     * @param row Excel の 1 行
     * @return 問い合わせデータ
     */
    private Inquiry toInquiry(Row row) {
        return new Inquiry(
                readTextCell(row, ID_COLUMN_INDEX),
                readTextCell(row, CUSTOMER_NAME_COLUMN_INDEX),
                readTextCell(row, EMAIL_COLUMN_INDEX),
                readTextCell(row, TITLE_COLUMN_INDEX),
                readTextCell(row, CONTENT_COLUMN_INDEX),
                readTextCell(row, STATUS_COLUMN_INDEX),
                readDateTimeCell(row, CREATED_AT_COLUMN_INDEX),
                readDateTimeCell(row, UPDATED_AT_COLUMN_INDEX),
                readDateTimeCell(row, DELETED_AT_COLUMN_INDEX)
        );
    }

    /**
     * Inquiry オブジェクトを Excel の 1 行に書き込みます。
     *
     * 教材として読みやすくするため、日時も文字列として保存します。
     *
     * @param row 書き込み先の行
     * @param inquiry 書き込む問い合わせデータ
     */
    private void writeInquiry(Row row, Inquiry inquiry) {
        writeCell(row, ID_COLUMN_INDEX, inquiry.getId());
        writeCell(row, CUSTOMER_NAME_COLUMN_INDEX, inquiry.getCustomerName());
        writeCell(row, EMAIL_COLUMN_INDEX, inquiry.getEmail());
        writeCell(row, TITLE_COLUMN_INDEX, inquiry.getTitle());
        writeCell(row, CONTENT_COLUMN_INDEX, inquiry.getContent());
        writeCell(row, STATUS_COLUMN_INDEX, inquiry.getStatus());
        writeCell(row, CREATED_AT_COLUMN_INDEX, inquiry.getCreatedAt());
        writeCell(row, UPDATED_AT_COLUMN_INDEX, inquiry.getUpdatedAt());
        writeCell(row, DELETED_AT_COLUMN_INDEX, inquiry.getDeletedAt());
    }

    /**
     * 通常の文字列セルを読み取ります。
     *
     * @param row 読み取り対象の行
     * @param columnIndex 読み取り対象の列番号
     * @return セルの文字列
     */
    private String readTextCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        boolean hasCell = cell != null;

        if (!hasCell) {
            return EMPTY_VALUE;
        }

        return dataFormatter.formatCellValue(cell);
    }

    /**
     * 日時セルを読み取ります。
     *
     * Excel は日時を 46157.04167 のような数値として持つことがあります。
     * 数値セルの場合は、日時として扱えるかを確認してから変換します。
     *
     * @param row 読み取り対象の行
     * @param columnIndex 読み取り対象の列番号
     * @return 日時文字列
     */
    private String readDateTimeCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        boolean hasCell = cell != null;

        if (!hasCell) {
            return EMPTY_VALUE;
        }

        boolean isNumericCell = cell.getCellType() == CellType.NUMERIC;

        if (!isNumericCell) {
            return dataFormatter.formatCellValue(cell);
        }

        double numericValue = cell.getNumericCellValue();
        boolean isExcelDate = DateUtil.isValidExcelDate(numericValue);

        if (!isExcelDate) {
            return dataFormatter.formatCellValue(cell);
        }

        return DateUtil.getLocalDateTime(numericValue).format(DATE_TIME_FORMATTER);
    }

    /**
     * Excel のセルに文字列を書き込みます。
     *
     * セルが存在しない場合は、新しく作ってから値を入れます。
     *
     * @param row 書き込み対象の行
     * @param columnIndex 書き込み対象の列番号
     * @param value 書き込む値
     */
    private void writeCell(Row row, int columnIndex, String value) {
        Cell cell = row.getCell(columnIndex);
        boolean hasCell = cell != null;

        if (!hasCell) {
            cell = row.createCell(columnIndex);
        }

        cell.setCellValue(value);
    }

    /**
     * 指定されたシート名のシートを取得します。
     *
     * @param workbook Excel ブック
     * @return Excel シート
     */
    private Sheet getSheet(XSSFWorkbook workbook) {
        Sheet sheet = workbook.getSheet(sheetName);
        boolean hasSheet = sheet != null;

        if (!hasSheet) {
            throw new IllegalStateException(SHEET_NOT_FOUND_MESSAGE + sheetName);
        }

        return sheet;
    }

    /**
     * Excel ファイルを読み込みます。
     *
     * Files.readAllBytes で一度バイト配列にしてから開くことで、
     * ファイル読み込みと workbook の扱いを分けています。
     *
     * @return Excel ブック
     * @throws IOException Excel 読み込みに失敗した場合
     */
    private XSSFWorkbook readWorkbook() throws IOException {
        byte[] workbookBytes = Files.readAllBytes(filePath);

        try (InputStream inputStream = new ByteArrayInputStream(workbookBytes)) {
            return new XSSFWorkbook(inputStream);
        }
    }

    /**
     * Excel ファイルに変更内容を書き込みます。
     *
     * @param workbook 書き込み対象の Excel ブック
     * @throws IOException Excel 書き込みに失敗した場合
     */
    private void writeWorkbook(XSSFWorkbook workbook) throws IOException {
        Path parentPath = filePath.getParent();
        boolean hasParentPath = parentPath != null;

        if (hasParentPath) {
            Files.createDirectories(parentPath);
        }

        try (OutputStream outputStream = Files.newOutputStream(filePath)) {
            workbook.write(outputStream);
        }
    }
}
