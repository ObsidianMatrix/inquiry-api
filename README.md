# inquiry-api

Java の基本を学ぶための問い合わせ管理 API サンプルです。

Excel の `data/inquiries.xlsx` を簡易 DB として扱い、Spring Boot の REST API から問い合わせデータを操作します。

## 前提

- JDK 21
- インターネット接続

Maven 本体の事前インストールは不要です。  
`mvnw.cmd` が Apache Maven を `.mvn` フォルダへ自動ダウンロードします。

## 起動方法

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

## 動作確認

ブラウザで開きます。

```txt
http://localhost:8080/api/inquiries
```

curl の例です。

```bash
curl http://localhost:8080/api/inquiries
```

## API 一覧

| 機能 | メソッド | URL |
|---|---:|---|
| 一覧取得 | GET | `/api/inquiries` |
| 1 件取得 | GET | `/api/inquiries/{id}` |
| 登録 | POST | `/api/inquiries` |
| 変更 | PATCH | `/api/inquiries/{id}` |
| 削除 | DELETE | `/api/inquiries/{id}` |

## 学習時に読む順番

1. `controller/InquiryController.java`
2. `service/InquiryService.java`
3. `repository/InquiryRepository.java`
4. `model/Inquiry.java`
5. `dto` 配下の request / response
6. `exception` 配下のエラー処理

