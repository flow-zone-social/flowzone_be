package com.flowzone.complaint.internal.service;

import com.flowzone.complaint.internal.dto.ComplaintDTO;
import com.flowzone.complaint.internal.dto.ComplaintDTOResponse;
import com.flowzone.complaint.internal.dto.ComplaintStatisticsDTO;
import com.flowzone.complaint.internal.dto.ComplaintStatisticsLongDayDTO;

import java.util.List;

public interface ComplaintService {
    ComplaintDTOResponse addComplaint(ComplaintDTO complaint, String userId);
    ComplaintDTO readComplaint(String complaintId);

    // Methods from timelineService
    List<ComplaintDTOResponse> getComplaints();
    ComplaintDTOResponse getComplaintById(String complaintId);
    List<ComplaintStatisticsDTO> countStatisticsComplainToday(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<ComplaintStatisticsLongDayDTO> countStatisticsComplainLongDay(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}
