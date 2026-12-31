package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;

import java.util.List;

public interface SearchJobService {
    List<SearchJobResponseDto> searchJob(SearchJobRequestDto searchJobRequestDto);
}
