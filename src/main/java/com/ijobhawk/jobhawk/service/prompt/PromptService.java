package com.ijobhawk.jobhawk.service.prompt;

import com.ijobhawk.jobhawk.model.SearchJobRequestDto;

public interface PromptService {
    String gerarPrompt(SearchJobRequestDto request, String texto, int minVagas, int maxVagas);
}
