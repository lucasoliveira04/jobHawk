package com.ijobhawk.jobhawk.service.prompt;

import com.ijobhawk.jobhawk.model.SearchJobRequestDto;
import com.ijobhawk.jobhawk.service.mapper.PromptMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromptServiceImpl implements PromptService {

    @Value("${max_char}")
    private int maxCharsPadrao;

    private final PromptMapper promptMapper;
    @Override
    public String gerarPrompt(SearchJobRequestDto request, String texto, int minVagas, int maxVagas) {
        int maxChars = request.maxChars() == null ? maxCharsPadrao : request.maxChars();
        String textoCortado = texto.substring(0, Math.min(texto.length(), maxChars));
        String prompt = promptMapper.toPrompt(request, textoCortado, minVagas, maxVagas);

        log.info("m=prompt gerado, tamanhoTexto={}, maxChars={}, tamanhoPrompt={}", texto.length(), maxChars, prompt.length());
        return prompt;
    }
}