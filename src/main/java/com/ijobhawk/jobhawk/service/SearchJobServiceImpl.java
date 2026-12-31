package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.config.scraper.JobPageScraper;
import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import com.ijobhawk.jobhawk.service.prompt.PromptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchJobServiceImpl implements SearchJobService {

    private final PromptService promptService;
    private final JobPageScraper jobPageScraper;
    private final JobExtractor jobExtractor;
    @Override
    public List<SearchJobResponseDto> searchJob(SearchJobRequestDto searchJobRequestDto) {
        int min = searchJobRequestDto.minVagas() == null ? 0 : searchJobRequestDto.minVagas();
        int max = searchJobRequestDto.maxVagas() == null ? 50 : searchJobRequestDto.maxVagas();
        if (min > max) {
            throw new IllegalArgumentException("minVagas não pode ser maior que maxVagas");
        }

        log.info("m=scrapeando texto do site, link={}", searchJobRequestDto.siteSearchJobDto().link());
        String texto = jobPageScraper.scrape(searchJobRequestDto.siteSearchJobDto(), searchJobRequestDto.browserConfigDto());

        String prompt = promptService.gerarPrompt(searchJobRequestDto, texto, min, max);

        return jobExtractor.extract(prompt).stream()
                .limit(max)
                .toList();
    } 
}
