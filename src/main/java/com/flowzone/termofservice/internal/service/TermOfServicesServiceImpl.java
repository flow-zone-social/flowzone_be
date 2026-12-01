package com.flowzone.termofservice.internal.service;

import com.flowzone.termofservice.api.TermOfServiceApi;
import com.flowzone.termofservice.api.TermSummary;
import com.flowzone.termofservice.internal.dto.TermOfServiceDTO;
import com.flowzone.termofservice.internal.entity.TermOfServices;
import com.flowzone.shared.exception.AppException;
import com.flowzone.shared.exception.StatusCode;
import com.flowzone.termofservice.internal.mapper.TermOfServiceMapper;
import com.flowzone.termofservice.internal.repository.TermRepository;
import com.flowzone.termofservice.internal.service.TermOfServicesService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor()
public class TermOfServicesServiceImpl implements TermOfServicesService, TermOfServiceApi {

    TermRepository termRepository;
    TermOfServiceMapper termOfServiceMapper;

    @Override
    public List<TermOfServiceDTO> getTermOfServices() {

        List<TermOfServices> res = termRepository.findAll();

        return termOfServiceMapper.toListDTO(res);
    }

    @Override
    public TermOfServiceDTO addTermOfService(TermOfServiceDTO termOfService) {
        return termOfServiceMapper.toDTO(termRepository.save(termOfServiceMapper.toEntity(termOfService)));
    }

    @Override
    public TermOfServiceDTO updateTermOfService(TermOfServiceDTO termOfService) {

        TermOfServices findById = termRepository.findById(termOfService.getId()).orElseThrow(() -> new AppException("Policy not found", StatusCode.TERM_OF_SERVICE_NOT_FOUND));

        findById.setName(termOfService.getName());

        return termOfServiceMapper.toDTO(termRepository.save(findById));
    }

    @Override
    public String deleteTermOfService(String termOfServiceId) {
         termRepository.deleteById(termOfServiceId);
        return "Policy deleted successfully";
    }

    @Override
    public TermSummary findSummaryById(String id) {
        TermOfServices term = termRepository.findById(id).orElseThrow(
                () -> new AppException("Policy not found", StatusCode.TERM_OF_SERVICE_NOT_FOUND));
        return TermSummary.builder()
                .id(term.getId())
                .name(term.getName())
                .build();
    }

}
