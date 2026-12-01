package com.flowzone.transaction.internal.service;

import com.flowzone.shared.exception.AppException;
import com.flowzone.shared.exception.StatusCode;
import com.flowzone.shared.response.SearchPageResponse;
import com.flowzone.transaction.internal.dto.FinTransactionDTO;
import com.flowzone.transaction.internal.dto.FinTransactionRequest;
import com.flowzone.transaction.internal.entity.FinProduct;
import com.flowzone.transaction.internal.entity.FinTransaction;
import com.flowzone.transaction.internal.entity.FinTransactionType;
import com.flowzone.transaction.internal.mapper.FinMapper;
import com.flowzone.transaction.internal.repository.FinProductRepository;
import com.flowzone.transaction.internal.repository.FinTransactionRepository;
import com.flowzone.user.api.UserApi;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FinTransactionServiceImpl implements FinTransactionService {

    static final int MAX_PAGE_SIZE = 100;

    FinTransactionRepository finTransactionRepository;
    FinProductRepository finProductRepository;
    FinWalletService finWalletService;
    UserApi userApi;
    FinMapper finMapper;

    @Override
    @Transactional
    public FinTransactionDTO create(String userId, FinTransactionRequest request) {


        FinTransaction transaction = new FinTransaction();


        finMapper.update(transaction, request);
        transaction.setFinProduct(resolveProduct(userId, request.getFinProductId()));
        transaction.setUser(userApi.findById(userId));

        FinTransaction saved = finTransactionRepository.save(transaction);
        finWalletService.record(userId, saved.getType(), saved.getAmount());
        return finMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public FinTransactionDTO update(String userId, String id, FinTransactionRequest request) {
        FinTransaction transaction = findOwnedOrThrow(userId, id);
        // Lấy type/amount cũ trước khi mapper ghi đè để hoàn tác đúng số đã ghi vào ví.
        FinTransactionType oldType = transaction.getType();
        BigDecimal oldAmount = transaction.getAmount();

        finMapper.update(transaction, request);
        transaction.setFinProduct(resolveProduct(userId, request.getFinProductId()));
        transaction.setUpdatedAt(LocalDateTime.now());
        FinTransaction saved = finTransactionRepository.save(transaction);

        finWalletService.undo(userId, oldType, oldAmount);
        finWalletService.record(userId, saved.getType(), saved.getAmount());
        return finMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public void delete(String userId, String id) {
        FinTransaction transaction = findOwnedOrThrow(userId, id);
        finTransactionRepository.delete(transaction);
        finWalletService.undo(userId, transaction.getType(), transaction.getAmount());
    }

    @Override
    @Transactional(readOnly = true)
    public FinTransactionDTO getById(String userId, String id) {
        return finMapper.toDTO(findOwnedOrThrow(userId, id));
    }

    @Override
    @Transactional(readOnly = true)
    public SearchPageResponse<FinTransactionDTO> getMyTransactions(String userId, FinTransactionType type,
                                                                   int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<FinTransaction> result = type == null
                ? finTransactionRepository.findByUserId(userId, pageable)
                : finTransactionRepository.findByUserIdAndType(userId, type, pageable);

        return new SearchPageResponse<>(
                result.getContent().stream().map(finMapper::toDTO).toList(),
                safePage, safeSize, result.hasNext());
    }

    /** Chỉ trả giao dịch của chính user — giao dịch của người khác coi như không tồn tại. */
    private FinTransaction findOwnedOrThrow(String userId, String id) {
        return finTransactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(StatusCode.FIN_TRANSACTION_NOT_FOUND));
    }

    /** null/rỗng = chưa phân loại; còn lại phải là product của chính user. */
    private FinProduct resolveProduct(String userId, String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return finProductRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(StatusCode.FIN_PRODUCT_NOT_FOUND));
    }
}
