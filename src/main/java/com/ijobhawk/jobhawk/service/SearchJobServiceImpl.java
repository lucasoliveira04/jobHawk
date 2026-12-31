package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.config.scraper.JobPageScraper;
import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import com.ijobhawk.jobhawk.service.prompt.PromptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchJobServiceImpl implements SearchJobService {
    private static final int MIN_VAGAS_PADRAO = 0;
    private static final int MAX_VAGAS_PADRAO = 50;

    private final PromptService promptService;
    private final JobPageScraper jobPageScraper;
    private final JobExtractor jobExtractor;
    @Override
    public List<SearchJobResponseDto> searchJob(SearchJobRequestDto searchJobRequestDto) {
        int min = valorOuPadrao(searchJobRequestDto.minVagas(), MIN_VAGAS_PADRAO);
        int max = valorOuPadrao(searchJobRequestDto.maxVagas(), MAX_VAGAS_PADRAO);
        validarLimites(min, max);

        log.info("m=scrapeando texto do site, link={}", searchJobRequestDto.siteSearchJobDto().link());
        String texto = jobPageScraper.scrape(searchJobRequestDto.siteSearchJobDto(), searchJobRequestDto.browserConfigDto());

        String prompt = promptService.gerarPrompt(searchJobRequestDto, texto, min, max);

        return jobExtractor.extract(prompt).stream()
                .limit(max)
                .toList();
    } 
    private static int valorOuPadrao(Integer valor, int padrao) {
        return valor == null ? padrao : valor;
    }

    private static void validarLimites(int min, int max) {
        if (min > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minVagas não pode ser maior que maxVagas");
        }
    }
}
