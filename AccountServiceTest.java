package com.example.demo.service;

import com.example.demo.dto.AccountRequest;
import com.example.demo.dto.AccountResponse;
import com.example.demo.entity.Account;
import com.example.demo.repository.AccountRepository;
import com.example.demo.service.impl.AccountServiceImpl;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Test class for Account registration feature.
 * Lớp Unit Test kiểm thử tính năng đăng ký mở tài khoản cơ bản.
 *
 * @author Senior QA Automation Engineer & Java Developer
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Validator validator;

    @BeforeEach
    public void setUp() {
        // Khởi tạo Validator của Jakarta Validation để kiểm tra DTO
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    /**
     * Group of tests verifying business logic inside the Service layer.
     * Nhóm các test case kiểm tra logic nghiệp vụ tại tầng Service.
     */
    @Nested
    @DisplayName("Service Business Logic Tests")
    class ServiceLogicTests {

        @Test
        @DisplayName("TC-01: Register account successfully with valid request")
        public void testRegisterBasicAccount_Success() {
            // GIVEN: Khởi tạo dữ liệu yêu cầu đăng ký mở tài khoản hợp lệ
            AccountRequest request = AccountRequest.builder()
                    .fullName("Nguyễn Văn Hùng")
                    .phone("0987654321")
                    .email("hung.nv@gmail.com")
                    .citizenId("037092123456")
                    .build();

            // Mock hành vi lưu trữ của AccountRepository
            // Khi lưu bất kỳ thực thể Account nào, trả về chính thực thể đó
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account accountToSave = invocation.getArgument(0);
                return accountToSave;
            });

            // WHEN: Thực hiện gọi hàm xử lý nghiệp vụ của Service
            AccountResponse response = accountService.registerBasicAccount(request);

            // THEN: Kiểm tra các kết quả trả về khớp với mong đợi nghiệp vụ
            assertNotNull(response, "Response không được null");
            assertNotNull(response.getAccountId(), "Mã định danh Account ID phải được tự động sinh");
            assertEquals("PENDING", response.getStatus(), "Trạng thái tài khoản mới tạo mặc định phải là PENDING");
            
            String accountNumber = response.getAccountNumber();
            assertNotNull(accountNumber, "Số tài khoản không được null");
            assertEquals(10, accountNumber.length(), "Số tài khoản được sinh ra phải có độ dài đúng 10 ký tự");
            assertTrue(accountNumber.matches("^\\d{10}$"), "Số tài khoản phải hoàn toàn là các ký tự số");

            // Xác nhận rằng repository đã thực hiện lưu trữ đúng 1 lần
            verify(accountRepository, times(1)).save(any(Account.class));
        }
    }

    /**
     * Group of tests verifying the validation annotations on AccountRequest.
     * Nhóm các test case kiểm tra tính chính xác của các Validation Annotations trên DTO AccountRequest.
     */
    @Nested
    @DisplayName("DTO Validation Annotation Tests")
    class DtoValidationTests {

        @Test
        @DisplayName("TC-02: AccountRequest with valid fields should pass validation")
        public void testAccountRequest_ValidData_NoViolations() {
            // GIVEN: Khởi tạo DTO với tất cả các thông tin hợp lệ
            AccountRequest request = AccountRequest.builder()
                    .fullName("Trần Thị Bình")
                    .phone("0912345678")
                    .email("binh.tt@yahoo.com")
                    .citizenId("002094000456")
                    .build();

            // WHEN: Thực hiện validate DTO bằng Validator
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi không có bất kỳ lỗi ràng buộc dữ liệu nào
            assertTrue(violations.isEmpty(), "Dữ liệu hợp lệ không được sinh ra lỗi Validation");
        }

        @Test
        @DisplayName("TC-03: AccountRequest with blank fullName should trigger violation")
        public void testAccountRequest_BlankFullName_Violation() {
            // GIVEN: Khởi tạo DTO thiếu họ tên
            AccountRequest request = AccountRequest.builder()
                    .fullName("") // Bị trống
                    .phone("0987654321")
                    .email("hung.nv@gmail.com")
                    .citizenId("037092123456")
                    .build();

            // WHEN: Thực hiện validate DTO
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi có ít nhất 1 lỗi vi phạm ràng buộc
            assertFalse(violations.isEmpty(), "Họ tên để trống phải kích hoạt lỗi Validation");
            
            // Kiểm tra thông điệp lỗi tương ứng
            boolean hasExpectedMessage = violations.stream()
                    .anyMatch(v -> v.getMessage().equals("Họ tên không được để trống"));
            assertTrue(hasExpectedMessage, "Thông báo lỗi họ tên không được để trống không đúng");
        }

        @Test
        @DisplayName("TC-10: AccountRequest with blank phone should trigger violation")
        public void testAccountRequest_BlankPhone_Violation() {
            // GIVEN: Khởi tạo DTO thiếu số điện thoại
            AccountRequest request = AccountRequest.builder()
                    .fullName("Nguyễn Văn Hùng")
                    .phone("   ") // Chỉ chứa khoảng trắng
                    .email("hung.nv@gmail.com")
                    .citizenId("037092123456")
                    .build();

            // WHEN: Thực hiện validate DTO
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi lỗi kiểm tra định dạng
            assertFalse(violations.isEmpty(), "Số điện thoại để trống phải kích hoạt lỗi Validation");
            boolean hasExpectedMessage = violations.stream()
                    .anyMatch(v -> v.getMessage().equals("Số điện thoại không được để trống"));
            assertTrue(hasExpectedMessage, "Thông báo lỗi số điện thoại không được để trống không đúng");
        }

        @Test
        @DisplayName("TC-16: AccountRequest with invalid email should trigger violation")
        public void testAccountRequest_InvalidEmail_Violation() {
            // GIVEN: Khởi tạo DTO với định dạng email sai
            AccountRequest request = AccountRequest.builder()
                    .fullName("Nguyễn Văn Hùng")
                    .phone("0987654321")
                    .email("hung.nv.gmail.com") // Thiếu ký tự '@'
                    .citizenId("037092123456")
                    .build();

            // WHEN: Thực hiện validate DTO
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi lỗi định dạng email
            assertFalse(violations.isEmpty(), "Email sai định dạng phải kích hoạt lỗi Validation");
            boolean hasExpectedMessage = violations.stream()
                    .anyMatch(v -> v.getMessage().equals("Email không đúng định dạng"));
            assertTrue(hasExpectedMessage, "Thông báo lỗi định dạng email không đúng");
        }

        @Test
        @DisplayName("TC-21: AccountRequest with citizenId containing letters should trigger violation")
        public void testAccountRequest_InvalidCitizenId_ContainsLetters_Violation() {
            // GIVEN: Khởi tạo DTO có số CCCD chứa chữ cái
            AccountRequest request = AccountRequest.builder()
                    .fullName("Nguyễn Văn Hùng")
                    .phone("0987654321")
                    .email("hung.nv@gmail.com")
                    .citizenId("03709212345a") // Ký tự cuối cùng là 'a'
                    .build();

            // WHEN: Thực hiện validate DTO
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi lỗi định dạng CCCD
            assertFalse(violations.isEmpty(), "Số CCCD chứa chữ cái phải kích hoạt lỗi Validation");
            boolean hasExpectedMessage = violations.stream()
                    .anyMatch(v -> v.getMessage().equals("Số CCCD phải là chuỗi 12 ký tự số"));
            assertTrue(hasExpectedMessage, "Thông báo lỗi định dạng CCCD không đúng");
        }

        @Test
        @DisplayName("TC-22: AccountRequest with citizenId length != 12 should trigger violation")
        public void testAccountRequest_InvalidCitizenId_WrongLength_Violation() {
            // GIVEN: Khởi tạo DTO có số CCCD gồm 13 số
            AccountRequest request = AccountRequest.builder()
                    .fullName("Nguyễn Văn Hùng")
                    .phone("0987654321")
                    .email("hung.nv@gmail.com")
                    .citizenId("0370921234567") // 13 số
                    .build();

            // WHEN: Thực hiện validate DTO
            Set<ConstraintViolation<AccountRequest>> violations = validator.validate(request);

            // THEN: Mong đợi lỗi định dạng độ dài CCCD
            assertFalse(violations.isEmpty(), "Số CCCD không đủ hoặc thừa số phải kích hoạt lỗi Validation");
            boolean hasExpectedMessage = violations.stream()
                    .anyMatch(v -> v.getMessage().equals("Số CCCD phải là chuỗi 12 ký tự số"));
            assertTrue(hasExpectedMessage, "Thông báo lỗi định dạng CCCD không đúng");
        }
    }
}
