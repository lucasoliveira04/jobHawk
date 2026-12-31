package com.ijobhawk.jobhawk.service.mapper;

import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import dev.langchain4j.model.input.PromptTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PromptMapper {
    private static final String NAO_INFORMADO = "não informado";
    private final PromptTemplate promptTemplate;
    public String toPrompt(SearchJobRequestDto request, String texto, int minVagas, int maxVagas) {
        return promptTemplate.apply(Map.of(
                "cargo", valor(request.cargo()),
                "local", valor(request.location()),
                "experiencia", valor(request.experience()),
                "salario", valor(request.salary()),
                "tipo", valor(request.jobType()),
                "minVagas", minVagas,
                "maxVagas", maxVagas,
                "texto", texto
        )).text();
    }

    private static String valor(String campo) {
        return campo == null || campo.isBlank() ? NAO_INFORMADO : campo;
    }
}
