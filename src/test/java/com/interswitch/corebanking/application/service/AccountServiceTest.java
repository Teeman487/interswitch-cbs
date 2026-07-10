package com.interswitch.corebanking.application.service;

import com.interswitch.corebanking.application.dto.request.CreateAccountRequest;
import com.interswitch.corebanking.application.dto.response.AccountResponse;
import com.interswitch.corebanking.application.exception.DuplicateAccountNumberException;
import com.interswitch.corebanking.domain.entity.Account;
import com.interswitch.corebanking.domain.enums.AccountStatus;
import com.interswitch.corebanking.domain.repository.AccountRepository;
import com.interswitch.corebanking.domain.repository.HoldRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private HoldRepository holdRepository;

    @InjectMocks
    private AccountService accountService;

    private CreateAccountRequest createRequest;

    @BeforeEach
    void setUp() {
        createRequest = CreateAccountRequest.builder()
                .ownerId("user-001")
                .accountNumber("0123456789")
                .currency("NGN")
                .overdraftLimit(BigDecimal.ZERO)
                .build();
    }

    @Test
    void createAccount_happyPath_returnsCorrectResponse() {
        // Given
        when(accountRepository.existsByAccountNumber(any())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId("acc-uuid-001");
            return account;
        });

        // When
        AccountResponse response = accountService.createAccount(createRequest);

        // Then
        assertNotNull(response);
        assertEquals("acc-uuid-001", response.getAccountId());
        assertEquals("0123456789", response.getAccountNumber());
        assertEquals("user-001", response.getOwnerId());
        assertEquals("NGN", response.getCurrency());
        assertEquals(BigDecimal.ZERO, response.getLedgerBalance());
        assertEquals(BigDecimal.ZERO, response.getOverdraftLimit());
        assertEquals("ACTIVE", response.getStatus());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void createAccount_duplicateNumber_throws409() {
        // Given
        when(accountRepository.existsByAccountNumber("0123456789")).thenReturn(true);

        // When/Then
        assertThrows(DuplicateAccountNumberException.class, () -> {
            accountService.createAccount(createRequest);
        });

        verify(accountRepository, never()).save(any());
    }

    @Test
    void computeAvailableBalance_withHolds_returnsCorrectValue() {
        // Given
        BigDecimal balance = new BigDecimal("10000.00");
        BigDecimal overdraftLimit = new BigDecimal("5000.00");
        BigDecimal totalActiveHolds = new BigDecimal("3000.00");

        // When
        BigDecimal available = accountService.computeAvailableBalance(balance, overdraftLimit, totalActiveHolds);

        // Then
        // Formula: balance + overdraftLimit - totalActiveHolds = 10000 + 5000 - 3000 = 12000
        assertEquals(new BigDecimal("12000.00"), available);
    }

    @Test
    void computeAvailableBalance_withOverdraft_includesOverdraftInCalc() {
        // Given
        BigDecimal balance = new BigDecimal("0.00");
        BigDecimal overdraftLimit = new BigDecimal("5000.00");
        BigDecimal totalActiveHolds = new BigDecimal("0.00");

        // When
        BigDecimal available = accountService.computeAvailableBalance(balance, overdraftLimit, totalActiveHolds);

        // Then
        assertEquals(new BigDecimal("5000.00"), available);
    }

    @Test
    void getBalance_happyPath_returnsCorrectAvailableBalance() {
        // Given
        String accountId = "acc-uuid-001";
        Account account = Account.builder()
                .id(accountId)
                .accountNumber("0123456789")
                .ownerId("user-001")
                .currency("NGN")
                .balance(new BigDecimal("50000.00"))
                .overdraftLimit(new BigDecimal("0.00"))
                .status(AccountStatus.ACTIVE)
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(holdRepository.sumActiveHoldsByAccountId(accountId)).thenReturn(new BigDecimal("5000.00"));
        when(holdRepository.countByAccountIdAndStatus(any(), any())).thenReturn(1L);

        // When
        AccountResponse response = accountService.getBalance(accountId);

        // Then
        assertNotNull(response);
        assertEquals(new BigDecimal("50000.00"), response.getLedgerBalance());
        assertEquals(new BigDecimal("5000.00"), response.getTotalActiveHolds());
        // availableBalance = 50000 + 0 - 5000 = 45000
        assertEquals(new BigDecimal("45000.00"), response.getAvailableBalance());
    }
}
