package com.flowzone.faq.internal.repository;

import com.flowzone.faq.internal.entity.Faq;
import com.flowzone.faq.internal.enums.FaqType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaqRepository extends JpaRepository<Faq, String> {
    List<Faq> findByType(FaqType type);
}
