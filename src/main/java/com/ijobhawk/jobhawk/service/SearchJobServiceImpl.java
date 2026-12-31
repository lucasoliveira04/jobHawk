package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.config.scraper.JobPageScraper;
import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import dev.langchain4j.model.input.PromptTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchJobServiceImpl implements SearchJobService {

    @Value("${max_char}")
    private int maxChar;

    private final JobPageScraper jobPageScraper;
    private final JobExtractor jobExtractor;
    private final PromptTemplate promptTemplate;
    @Override
    public List<SearchJobResponseDto> searchJob(SearchJobRequestDto searchJobRequestDto) {
        int min = searchJobRequestDto.minVagas() == null ? 0 : searchJobRequestDto.minVagas();
        int max = searchJobRequestDto.maxVagas() == null ? 50 : searchJobRequestDto.maxVagas();
        if (min > max) {
            throw new IllegalArgumentException("minVagas não pode ser maior que maxVagas");
        }


        log.info("m=scrapeando texto do site, link={}", searchJobRequestDto.siteSearchJobDto().link());
        String texto = jobPageScraper.scrape(searchJobRequestDto.siteSearchJobDto(), searchJobRequestDto.browserConfigDto());
        texto = texto.substring(0, Math.min(texto.length(), maxChar));
        log.info("m=texto scrapeado, texto={}", texto);

        log.info("m=gerando prompt para o modelo de linguagem");
        String prompt = promptTemplate.apply(Map.of(
                "cargo", valor(searchJobRequestDto.cargo()),
                "local", valor(searchJobRequestDto.location()),
                "experiencia", valor(searchJobRequestDto.experience()),
                "salario", valor(searchJobRequestDto.salary()),
                "tipo", valor(searchJobRequestDto.jobType()),
                "texto", texto,
                "minVagas", min,
                "maxVagas", max
        )).text();
        log.info("m=prompt gerado, prompt={}", prompt);

        return jobExtractor.extract(prompt).stream()
                .limit(max)
                .toList();
    }

    private static String valor(String valor) {
        return valor == null || valor.isBlank() ? "não informado" : valor;
    }
}
