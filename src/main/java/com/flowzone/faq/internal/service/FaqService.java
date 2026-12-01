package com.flowzone.faq.internal.service;

import com.flowzone.faq.internal.dto.FaqDTO;
import com.flowzone.faq.internal.dto.FaqRatingRequest;
import com.flowzone.faq.internal.dto.FaqRequest;
import com.flowzone.faq.internal.enums.FaqType;

import java.util.List;

public interface FaqService {
    FaqDTO createFaq(FaqRequest request);
    FaqDTO updateFaq(String faqId, FaqRequest request);
    void deleteFaq(String faqId);
    FaqDTO getFaqById(String faqId, String userId);
    List<FaqDTO> getAllFaqs();
    List<FaqDTO> getFaqsByType(FaqType type);
    FaqDTO rateFaq(String faqId, String userId, FaqRatingRequest request);
}
