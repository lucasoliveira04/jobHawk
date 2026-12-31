package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.config.scraper.JobPageScraper;
import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import com.ijobhawk.jobhawk.service.prompt.PromptService;
import dev.langchain4j.exception.LangChain4jException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchJobServiceImpl implements SearchJobService {
    private static final int MIN_VAGAS_PADRAO = 0;
    private static final int MAX_VAGAS_PADRAO = 50;
    private static final int MAX_DETALHES = 5;
    private static final int MAX_CHARS_DETALHE = 6_000;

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

        List<SearchJobResponseDto> vagas = jobExtractor.extract(prompt).stream()
                .limit(max)
                .toList();

        return completar(vagas, searchJobRequestDto).stream()
                .map(SearchJobResponseDto::preencherAusentes)
                .toList();
    }

    private List<SearchJobResponseDto> completar(List<SearchJobResponseDto> vagas, SearchJobRequestDto request) {
        // títulos repetidos ficam de fora: o clique poderia abrir a vaga errada
        List<String> titulos = vagas.stream()
                .filter(v -> v.title() != null)
                .filter(v -> vagas.stream().filter(o -> v.title().equals(o.title())).count() == 1)
                .filter(SearchJobResponseDto::incompleta)
                .map(SearchJobResponseDto::title)
                .limit(MAX_DETALHES)
                .toList();
        log.info("m=vagas para completar, total={}", titulos.size());
        if (titulos.isEmpty()) {
            return vagas;
        }

        Map<String, JobPageScraper.DetalheVaga> detalhes = jobPageScraper.scrapeDetalhes(
                request.siteSearchJobDto(), request.browserConfigDto(), titulos);

        return vagas.stream().map(vaga -> {
            JobPageScraper.DetalheVaga detalhe = detalhes.get(vaga.title());
            if (detalhe == null) {
                return vaga;
            }
            SearchJobResponseDto comLink = vaga.comUrl(detalhe.url());
            try {
                return comLink.completarCom(jobExtractor.extractDetails(recortar(detalhe.texto())));
            } catch (LangChain4jException e) {
                log.warn("m=falha ao completar vaga, titulo={}", vaga.title(), e);
                return comLink;
            }
        }).toList();
    }

    // o texto começa pela lista de vagas; recorta a partir dos detalhes da vaga aberta
    private static String recortar(String texto) {
        int marca = Math.max(texto.indexOf("About the job"), texto.indexOf("Sobre a vaga"));
        int inicio = Math.max(0, marca - 500);
        return texto.substring(inicio, Math.min(texto.length(), inicio + MAX_CHARS_DETALHE));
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
