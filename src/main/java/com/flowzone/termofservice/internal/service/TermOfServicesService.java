package com.flowzone.termofservice.internal.service;

import com.flowzone.termofservice.internal.dto.TermOfServiceDTO;

import java.util.List;

public interface TermOfServicesService {
    TermOfServiceDTO addTermOfService(TermOfServiceDTO termOfServiceDTO);
    TermOfServiceDTO updateTermOfService(TermOfServiceDTO termOfService);
    String deleteTermOfService(String termOfServiceId);
    List<TermOfServiceDTO> getTermOfServices();
}
