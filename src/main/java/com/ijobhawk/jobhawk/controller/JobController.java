package com.ijobhawk.jobhawk.controller;

import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import com.ijobhawk.jobhawk.service.SearchJobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final SearchJobService searchJobService;

    @PostMapping("/search-job")
    public ResponseEntity<List<SearchJobResponseDto>> searchJobs(@Valid @RequestBody SearchJobRequestDto request) {
        return ResponseEntity.ok(searchJobService.searchJob(request));
    }
}
