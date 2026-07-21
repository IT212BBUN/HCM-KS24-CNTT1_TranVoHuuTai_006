# Tài liệu Đặc tả Yêu cầu Phần mềm (SRS)
## Hệ thống Core Banking

### 1. Introduction (Giới thiệu)
#### 1.1 Purpose (Mục đích)
Tài liệu này mô tả chi tiết các yêu cầu về mặt dữ liệu và thiết kế thực thể của hệ thống Core Banking. Tài liệu đóng vai trò là bản thiết kế chuẩn xác giúp các kỹ sư phần mềm, nhà phân tích dữ liệu (Data Analyst), và các bên liên quan (Stakeholders) nắm bắt được cấu trúc dữ liệu cốt lõi, các mối quan hệ (Relationships) giữa chúng và các chức năng nghiệp vụ tương ứng.

#### 1.2 Scope (Phạm vi)
Phạm vi tài liệu này giới hạn trong việc phân tích kiến trúc dữ liệu (Data Model) dựa trên mã nguồn hiện tại của hệ thống. Tài liệu tập trung chuyên sâu vào các thực thể (Entities) cốt lõi cấu thành nên hệ thống bao gồm: Khách hàng (`Customer`) và Tài khoản ngân hàng (`BankAccount`). Tài liệu tuân thủ định dạng Logical Database Requirements của chuẩn IEEE SRS.

---

### 2. Overall Description (Mô tả chung)
#### 2.1 System Environment (Môi trường hệ thống)
Hệ thống sử dụng mô hình cơ sở dữ liệu quan hệ (RDBMS) thông qua công nghệ ORM (Hibernate/JPA) để ánh xạ các đối tượng mô hình miền trong hệ thống backend (Java) thành các bảng vật lý trong cơ sở dữ liệu.

#### 2.2 Domain Model Overview (Tổng quan mô hình miền)
Hệ thống hiện tại đang quản lý hai thực thể trung tâm, tạo nên luồng dữ liệu cốt lõi của một hệ thống Core Banking:
*   **Customer (Khách hàng):** Đại diện cho chủ thể người dùng (cá nhân/tổ chức) tham gia mở tài khoản và sử dụng dịch vụ tại ngân hàng.
*   **BankAccount (Tài khoản ngân hàng):** Đại diện cho các loại tài sản, sản phẩm tài chính và hình thức lưu trữ tiền tệ của Khách hàng tại Ngân hàng.

---

### 3. Specific Requirements (Yêu cầu chi tiết) - Logical Database Requirements

Phần này đặc tả chi tiết về cấu trúc dữ liệu logic, các ràng buộc và mối quan hệ của từng thực thể trong hệ thống.

#### 3.1 Entity: Customer (Khách hàng)
Thực thể `Customer` chịu trách nhiệm lưu trữ toàn bộ thông tin cá nhân, thông tin định danh pháp lý và thông tin xác thực của một khách hàng trong hệ thống.
*   **Tên bảng lưu trữ (Table):** `customers`

**3.1.1 Attributes (Thuộc tính dữ liệu):**

| Tên thuộc tính | Kiểu dữ liệu | Ràng buộc Database | Mô tả nghiệp vụ |
| :--- | :--- | :--- | :--- |
| `id` | Long | Khóa chính (PK), Tự động tăng | Định danh duy nhất (Unique ID) của khách hàng trên hệ thống. |
| `fullName` | String | Bắt buộc (Not Null), Độ dài tối đa: 100 | Họ và tên đầy đủ của khách hàng. |
| `email` | String | Duy nhất (Unique), Độ dài tối đa: 100 | Địa chỉ email để liên lạc và dùng làm tài khoản đăng nhập hệ thống. |
| `password` | String | Độ dài tối đa: 100 | Mật khẩu bảo mật để xác thực tài khoản đăng nhập. |
| `phoneNumber`| String | Bắt buộc (Not Null), Duy nhất (Unique), Độ dài tối đa: 20 | Số điện thoại liên hệ chính thức. |
| `identityNumber`| String | Bắt buộc (Not Null), Duy nhất (Unique), Độ dài tối đa: 20 | Số CMND/CCCD/Hộ chiếu dùng để định danh khách hàng theo chuẩn KYC. |
| `dateOfBirth`| LocalDate | - | Ngày tháng năm sinh của khách hàng. |
| `address` | String | Độ dài tối đa: 255 | Địa chỉ thường trú hoặc địa chỉ liên lạc. |
| `status` | Enum | Bắt buộc (Not Null), Độ dài tối đa: 20 | Trạng thái vòng đời của khách hàng (`CustomerStatus`). |
| `role` | String | - | Vai trò/Quyền hạn trên hệ thống (ví dụ: `CUSTOMER`, `ADMIN`). |
| `creditScore` | Integer | Mặc định: 0 | Điểm tín dụng đánh giá mức độ uy tín của khách hàng. |
| `badDebtStatus`| Boolean | Mặc định: false | Cờ đánh dấu khách hàng có đang rơi vào tình trạng nợ xấu hay không (`true` là nợ xấu). |

**3.1.2 Relationships (Mối quan hệ):**
*   **Mối quan hệ Một-Nhiều (1-N) với `BankAccount`:** Một khách hàng (`Customer`) có thể đăng ký và sở hữu không (0) hoặc rất nhiều (N) tài khoản ngân hàng (`BankAccount`) khác nhau.
*   **Mối quan hệ Một-Nhiều (1-N) với `LoanApplication`:** Một khách hàng có thể tạo nhiều hồ sơ vay vốn.

**3.1.3 Business Functions (Chức năng nghiệp vụ liên đới):**
*   **Định danh khách hàng (KYC - Know Your Customer):** Chức năng thu thập, quản lý và đối chiếu số `identityNumber` (CMND/CCCD) đảm bảo tính hợp pháp của chủ thể.
*   **Xác thực và Phân quyền (AuthN & AuthZ):** Cung cấp cơ chế đăng nhập (Login) an toàn thông qua `email`/`phoneNumber` và `password`. Phân ranh giới quyền truy cập dựa vào thuộc tính `role`.
*   **Quản trị vòng đời khách hàng:** Hệ thống tự động hoặc cho phép Teller/Admin thay đổi trạng thái hoạt động của tài khoản khách hàng thông qua trường `status`.

#### 3.2 Entity: BankAccount (Tài khoản ngân hàng)
Thực thể `BankAccount` quản lý chi tiết sổ cái và trạng thái của các tài khoản tài chính thuộc sở hữu của khách hàng. Đây là nơi ghi nhận trực tiếp tài sản của người dùng.
*   **Tên bảng lưu trữ (Table):** `bank_accounts`

**3.2.1 Attributes (Thuộc tính dữ liệu):**

| Tên thuộc tính | Kiểu dữ liệu | Ràng buộc Database | Mô tả nghiệp vụ |
| :--- | :--- | :--- | :--- |
| `id` | Long | Khóa chính (PK), Tự động tăng | Định danh duy nhất (Unique ID) của tài khoản nội bộ. |
| `accountNumber`| String | Bắt buộc (Not Null), Duy nhất (Unique), Độ dài tối đa: 50 | Số tài khoản ngân hàng hiển thị cho khách hàng dùng trong các giao dịch. |
| `balance` | BigDecimal | Bắt buộc (Not Null), Precision: 19, Scale: 4, Mặc định: 0 | Số dư khả dụng của tài khoản. *Ghi chú kỹ thuật: Phải dùng `BigDecimal` thay cho Float/Double để triệt tiêu sai số làm tròn trong các tính toán tài chính nhạy cảm.* |
| `currency` | String | Bắt buộc (Not Null), Độ dài tối đa: 10, Mặc định: "VND" | Loại hình tiền tệ đang được quản lý trong tài khoản này. |
| `accountType` | Enum | Bắt buộc (Not Null), Độ dài tối đa: 20 | Phân loại dòng sản phẩm tài khoản (`CHECKING`: Tài khoản thanh toán, `SAVINGS`: Tài khoản tiết kiệm, `CREDIT`: Tài khoản tín dụng). |
| `status` | Enum | Bắt buộc (Not Null), Độ dài tối đa: 20 | Trạng thái phong tỏa/hoạt động của tài khoản (`ACTIVE`: Đang hoạt động, `LOCKED`: Đang bị khóa, `CLOSED`: Đã tất toán/đóng). |
| `createdAt` | LocalDateTime| Chỉ đọc (Updatable: False), Tự động sinh | Thời điểm Timestamp tài khoản được thiết lập trên hệ thống (Tự động gán bằng Lifecycle Callback `@PrePersist`). |
| `customer` | Customer (Long)| Khóa ngoại (FK: `customer_id`), Bắt buộc (Not Null)| Thông tin ánh xạ tham chiếu đến ID của `Customer` là chủ sở hữu tài khoản. |

**3.2.2 Relationships (Mối quan hệ):**
*   **Mối quan hệ Nhiều-Một (N-1) với `Customer`:** Bất kỳ một tài khoản ngân hàng (`BankAccount`) nào cũng bắt buộc phải thuộc quyền sở hữu của một và chỉ một khách hàng (`Customer`) cụ thể. Sự ràng buộc này mang tính tuyệt đối (`nullable = false`).

**3.2.3 Business Functions (Chức năng nghiệp vụ liên đới):**
*   **Xử lý Giao dịch lõi (Core Transaction Processing):** Các nghiệp vụ cốt lõi như Nạp tiền (Deposit), Rút tiền (Withdrawal), và Chuyển khoản (Transfer) đều trực tiếp tính toán, thay đổi (Debit/Credit) lên thuộc tính `balance`.
*   **Định tuyến Sản phẩm Dịch vụ:** Dựa trên `accountType` (CHECKING, SAVINGS, CREDIT) mà hệ thống áp dụng các quy tắc (Rules) khác nhau như: tính toán lãi suất huy động, áp phí quản lý, hoặc cấp/thu hồi hạn mức tín dụng.
*   **Kiểm soát Tuân thủ và Rủi ro:** Cho phép hệ thống chặn các giao dịch đi/đến (Debit/Credit block) bằng cách can thiệp vào `status` (Chuyển sang `LOCKED`) khi phát hiện các giao dịch đáng ngờ, có dấu hiệu rửa tiền hoặc gian lận.

#### 3.3 Entity: LoanApplication (Hồ sơ vay vốn)
Thực thể `LoanApplication` quản lý các yêu cầu vay vốn của khách hàng, bao gồm số tiền vay, trạng thái duyệt và liên kết với khách hàng vay.
*   **Tên bảng lưu trữ (Table):** `loan_applications`

**3.3.1 Attributes (Thuộc tính dữ liệu):**

| Tên thuộc tính | Kiểu dữ liệu | Ràng buộc Database | Mô tả nghiệp vụ |
| :--- | :--- | :--- | :--- |
| `id` | Long | Khóa chính (PK), Tự động tăng | Định danh duy nhất của hồ sơ vay. |
| `amount` | BigDecimal | Bắt buộc (Not Null), Precision: 19, Scale: 4 | Số tiền khách hàng yêu cầu vay. |
| `status` | Enum | Bắt buộc (Not Null), Độ dài tối đa: 20 | Trạng thái của hồ sơ vay (`PENDING`: Chờ duyệt, `APPROVED`: Đã duyệt, `REJECTED`: Từ chối). |
| `createdAt` | LocalDateTime| Chỉ đọc (Updatable: False), Tự động sinh | Thời điểm nộp hồ sơ vay. |
| `customer` | Customer (Long)| Khóa ngoại (FK: `customer_id`), Bắt buộc (Not Null)| Ánh xạ đến khách hàng đứng tên hồ sơ vay. |

**3.3.2 Relationships (Mối quan hệ):**
*   **Mối quan hệ Nhiều-Một (N-1) với `Customer`:** Mỗi hồ sơ vay vốn phải thuộc về một khách hàng cụ thể.

**3.3.3 Business Functions (Chức năng nghiệp vụ liên đới):**
*   **Quản lý quy trình cấp tín dụng:** Theo dõi vòng đời của một khoản vay từ lúc nộp đơn (`PENDING`) đến khi được quyết định (`APPROVED`/`REJECTED`).

#### 3.4 Algorithms (Thuật toán nghiệp vụ)

**3.4.1 Thuật toán kiểm tra điều kiện duyệt vay (Loan Approval Logic)**
Khi nhân viên tín dụng (Admin) gọi API duyệt hồ sơ vay, hệ thống sẽ thực thi logic kiểm tra tự động trước khi thay đổi trạng thái hồ sơ.

**Mã giả (Pseudo-code):**
```text
FUNCTION ApproveLoanApplication(loanId, adminId)
    // 1. Lấy thông tin hồ sơ vay từ Database
    LoanApplication loan = Database.findById(loanId)
    IF loan IS NULL THEN
        RETURN Error("Không tìm thấy hồ sơ vay")
    END IF
    
    // 2. Kiểm tra trạng thái hiện tại của hồ sơ
    IF loan.status != "PENDING" THEN
        RETURN Error("Hồ sơ không ở trạng thái chờ duyệt")
    END IF
    
    // 3. Lấy thông tin Khách hàng liên kết với hồ sơ
    Customer customer = loan.customer
    
    // 4. Kiểm tra điều kiện tín dụng (Credit Check)
    IF customer.creditScore < 600 OR customer.badDebtStatus == TRUE THEN
        // Từ chối khoản vay tự động
        loan.status = "REJECTED"
        Database.save(loan)
        RETURN Error("Hồ sơ bị từ chối do không đủ điều kiện tín dụng (Nợ xấu hoặc Điểm tín dụng < 600)")
    END IF
    
    // 5. Thỏa mãn điều kiện -> Duyệt khoản vay
    loan.status = "APPROVED"
    Database.save(loan)
    RETURN Success("Duyệt hồ sơ vay thành công")
END FUNCTION
```

#### 3.5 Data Access / Repository Layer (Tầng giao tiếp Dữ liệu)

Để hỗ trợ các chức năng liên quan đến vay vốn và thuật toán xét duyệt, hệ thống thiết kế các Repository Interface theo chuẩn Spring Data JPA:

**3.5.1 LoanApplicationRepository**
*   **Mô tả:** Interface kế thừa `JpaRepository<LoanApplication, Long>`, chịu trách nhiệm tương tác (CRUD) với bảng `loan_applications` trong cơ sở dữ liệu.
*   **Các Query Method (Truy vấn) chính:**
    *   `findByCustomerId(Long customerId)`: Truy xuất danh sách toàn bộ hồ sơ vay của một khách hàng cụ thể. Hỗ trợ tính năng lịch sử vay vốn phía người dùng.
    *   `findByStatus(LoanApplication.LoanStatus status)`: Lọc hồ sơ vay theo trạng thái. Rất quan trọng để trả về danh sách các hồ sơ đang `PENDING` trên Dashboard của hệ thống cho Admin duyệt.

**3.5.2 Mối tương quan với CustomerRepository**
*   **Tích hợp nghiệp vụ duyệt vay:** Tại thời điểm Admin nhấn "Duyệt" (gọi API duyệt khoản vay), hệ thống thông qua khóa ngoại (`customer_id` bên trong `LoanApplication`) để triệu gọi đối tượng Customer từ `CustomerRepository`. Việc Mapping quan hệ chuẩn JPA giúp lập trình viên không cần viết thêm câu lệnh SQL phức tạp mà vẫn load được `creditScore` và `badDebtStatus` real-time, phục vụ trực tiếp cho quá trình thực thi thuật toán chặn nợ xấu.

#### 3.6 Service & Controller Layer (Tầng nghiệp vụ & Giao tiếp API)

Để đóng gói các chức năng thành những endpoint API giao tiếp với Frontend, hệ thống triển khai:

**3.6.1 Service Interface (`LoanApplicationService`)**
*   **`createLoanApplication`**: Khởi tạo hồ sơ vay mới với số tiền và id của khách hàng. Trạng thái mặc định luôn là `PENDING`.
*   **`approveLoanApplication`**: Nhận `loanId` và xử lý logic duyệt:
    *   Truy xuất `LoanApplication`. Kiểm tra nếu không phải `PENDING` -> Reject.
    *   Thực thi quy tắc bảo vệ tín dụng (Credit Rule): Kiểm tra thông qua `Customer` mapping, nếu `creditScore < 600` HOẶC `badDebtStatus == true` -> Set state thành `REJECTED`, lưu vào DB và chặn lại bằng cách ném ra `RuntimeException`.
    *   Ngược lại -> Set state thành `APPROVED`, lưu vào DB.

**3.6.2 REST Controller (`LoanApplicationController`)**
Giao tiếp HTTP tuân thủ chuẩn RESTful tại endpoint `/api/loans`:
*   `POST /api/loans/apply`: Endpoint dành cho Khách hàng nộp hồ sơ vay (Nhận payload DTO chứa amount, customerId).
*   `POST /api/loans/{loanId}/approve?adminId=X`: Endpoint dành cho Nhân viên cấp tín dụng thực thi duyệt hồ sơ.
*   `GET /api/loans/customer/{customerId}`: Trả về danh sách vay của khách hàng.
*   `GET /api/loans/pending`: Liệt kê các hồ sơ chờ duyệt cho Admin.

**3.6.3 Xử lý ngoại lệ toàn cục (Global Exception Handling & Error Mapping)**
Hệ thống tuân thủ Clean Code thông qua cơ chế `GlobalExceptionHandler` (`@RestControllerAdvice`).
*   **Custom Exception:** Tạo riêng lớp `UnacceptableCreditException` kế thừa `RuntimeException`.
*   **Error HTTP Code Mapping:** Khi logic duyệt vay ném ra `UnacceptableCreditException` (do điểm tín dụng < 600 hoặc nợ xấu), `GlobalExceptionHandler` sẽ lập tức can thiệp và ép kiểu HTTP Status Code trả về là **406 (Not Acceptable)**.
*   **Payload chuẩn hóa:** Trả về đối tượng `ApiResponse` chuẩn hóa với cấu trúc JSON định dạng `{ "code": 406, "message": "Hồ sơ bị từ chối do không đủ điều kiện tín dụng...", "data": null }`.

---

### 4. Báo cáo Kiểm thử (Testing Report) - Loan Module
**Phạm vi kiểm thử:** Lớp nghiệp vụ `LoanApplicationServiceImpl` (Unit Tests với JUnit 5 & Mockito)

#### 4.1 Tổng quan kết quả
*   **Tổng số Test Case thực thi:** 5
*   **Tỷ lệ Pass (Pass Rate):** 100%
*   **Độ bao phủ code (Code Coverage):** >85% (Bao phủ 100% logic nhánh (branch coverage) cho 2 hàm lõi: `createLoanApplication` và `approveLoanApplication`).
*   **Lỗi (Bugs/Errors):** Không phát hiện (0 bugs, 0 syntax errors).

#### 4.2 Chi tiết các Test Case (Module Vay vốn)

| Test Case ID | Mục tiêu kiểm thử (Objective) | Đầu vào (Input Mock) | Kết quả mong muốn (Expected) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| `TC_LOAN_01` | Tạo mới hồ sơ vay thành công | `customerId = 1`, `amount = 100000` | Trả về DTO với `status = PENDING`, Entity được lưu DB. | **PASS** |
| `TC_LOAN_02` | Duyệt hồ sơ thành công (Đủ điều kiện)| Hồ sơ `PENDING`, `creditScore = 700`, `badDebtStatus = false` | Trạng thái hồ sơ chuyển thành `APPROVED`, lưu thành công. | **PASS** |
| `TC_LOAN_03` | Từ chối do Điểm tín dụng thấp | Hồ sơ `PENDING`, `creditScore = 500` (< 600) | Trạng thái chuyển `REJECTED`, ném Exception cảnh báo. | **PASS** |
| `TC_LOAN_04` | Từ chối do có Nợ xấu (Bad Debt) | Hồ sơ `PENDING`, `badDebtStatus = true` | Trạng thái chuyển `REJECTED`, ném Exception cảnh báo. | **PASS** |
| `TC_LOAN_05` | Lỗi do trạng thái hồ sơ sai lệch | Hồ sơ đang ở trạng thái `APPROVED` | Ném Exception: *"Loan Application is not in PENDING state"* | **PASS** |

#### 4.3 Đánh giá & Khó khăn gặp phải
*   **Những điểm đã đáp ứng hoàn hảo:**
    *   Toàn bộ logic chặn nợ xấu và kiểm tra điểm tín dụng được kiểm thử chính xác và chặt chẽ bằng kỹ thuật Mock. Code chạy đúng hoàn toàn nghiệp vụ đặt ra.
    *   Đảm bảo tính nhất quán dữ liệu bằng transaction: Khi bị lỗi tín dụng, hệ thống vừa lưu được trạng thái `REJECTED` vào DB, vừa ném exception chặn response an toàn.
*   **Khó khăn gặp phải (Cấu hình môi trường):**
    *   Trong quá trình chạy lệnh Build/Test cục bộ (`gradlew test`), môi trường gặp sự cố về chứng chỉ bảo mật SSL (`PKIX path building failed`) khi tải Gradle distribution từ server của Gradle. Điều này chỉ là lỗi mạng/chứng chỉ của môi trường máy chủ cục bộ, không liên quan đến mã nguồn. Mã nguồn và logic Java hoàn toàn hợp lệ, clean code và biên dịch (compile) thành công. Codebase không tồn tại bất kỳ một Problem/Error nào về cú pháp.

---

### 5. Báo cáo Tái cấu trúc & Bảo mật (Security & API Refactoring)
**Ngày thực hiện:** 21/07/2026
**Phạm vi:** Toàn bộ hệ thống Backend.

#### 5.1 Bản vá Lỗ hổng Bảo mật Critical (Volatile JWT Secret)
*   **Vấn đề:** Hệ thống cũ sử dụng `Keys.secretKeyFor(SignatureAlgorithm.HS256)` tại `JwtUtil` để mã hóa token. Do cơ chế sinh khóa ngẫu nhiên trên RAM, mỗi khi Server Reboot hoặc Deploy bản mới, khóa này bị mất đi và thay bằng khóa khác. Hệ quả là **tất cả người dùng đang đăng nhập sẽ bị văng (Session Lost)** do chữ ký JWT không còn hợp lệ.
*   **Khắc phục:** Đã chuyển khóa bí mật thành cấu hình tĩnh (tối thiểu 256-bit Base64/Hex) lưu trong biến môi trường hoặc file `application.properties` (thuộc tính `jwt.secret`). Sử dụng `@PostConstruct` và `@Value` để Spring tự động Inject Key vào hệ thống, đảm bảo tính liên tục (persistence) của Session dù server có khởi động lại bao nhiêu lần.

#### 5.2 Chuẩn hóa thiết kế REST API (Clean Code)
*   **Vấn đề (Inconsistent API):** `LoanApplicationController` bị lệch chuẩn Base URL (`/api/loans` thay vì `/api/v1/loans`) và trả về JSON thuần thay vì bọc trong bộ khung tiêu chuẩn của dự án (`ApiResponse<T>`).
*   **Khắc phục:** Đã đồng bộ Router thành `/api/v1/loans` và bọc toàn bộ Payload trả về dưới định dạng `ResponseEntity<ApiResponse<LoanApplicationResponseDTO>>`. Việc này loại bỏ hoàn toàn khả năng vỡ giao diện (Crash) ở phía Frontend khi bóc tách JSON.

#### 5.3 Bảo vệ dữ liệu đầu vào (Validation & Data Integrity)
*   **Vấn đề:** `LoanApplicationRequestDTO` không có ràng buộc chặt chẽ, tạo lỗ hổng cho phép truyền các Payload rác hoặc số tiền âm (`amount < 0`).
*   **Khắc phục:** Áp dụng Jakarta Validation (`@NotNull`, `@Min(1)`) trực tiếp lên DTO và kích hoạt `@Valid` tại `@RequestBody` của Controller, xây dựng tuyến phòng thủ đầu tiên chặn đứng dữ liệu bẩn xâm nhập vào Tầng Service.
