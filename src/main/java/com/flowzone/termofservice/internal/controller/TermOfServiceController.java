package com.flowzone.termofservice.internal.controller;

import com.flowzone.shared.response.ApiResponse;
import com.flowzone.termofservice.internal.dto.TermOfServiceDTO;
import com.flowzone.termofservice.internal.service.TermOfServicesService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/term_of_service")
public class TermOfServiceController {

    TermOfServicesService termOfServicesService;

    @PostMapping
    public ApiResponse<TermOfServiceDTO> addTermOfSerivce(@RequestBody TermOfServiceDTO termOfServiceDTO) {
        TermOfServiceDTO termOfService = termOfServicesService.addTermOfService(termOfServiceDTO);
        return ApiResponse.<TermOfServiceDTO>builder()
                .message("Policy created successfully")
                .data(termOfService)
                .build();
    }

    @PutMapping
    public ApiResponse<TermOfServiceDTO> updateTermOfSerivce(@RequestBody TermOfServiceDTO termOfServiceDTO) {
        TermOfServiceDTO termOfService = termOfServicesService.updateTermOfService(termOfServiceDTO);
        return ApiResponse.<TermOfServiceDTO>builder()
                .message("Policy updated successfully")
                .data(termOfService)
                .build();
    }

    @DeleteMapping
    public ApiResponse<String> deleteTermOfSerivce(@RequestParam("term_id") String termId) {

        return ApiResponse.<String>builder()
                .message("Policy deleted successfully")
                .data(termOfServicesService.deleteTermOfService(termId))
                .build();
    }


    @GetMapping
    public ApiResponse<List<TermOfServiceDTO>> getTermOfService() {

        List<TermOfServiceDTO> res =termOfServicesService.getTermOfServices();

        return ApiResponse.<List<TermOfServiceDTO>>builder()
                .data(res)
                .message("Policies retrieved successfully")
                .build();
    }
}
