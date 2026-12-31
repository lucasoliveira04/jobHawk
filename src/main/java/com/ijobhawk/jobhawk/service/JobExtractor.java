package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

import java.util.List;

// implementado pelo LangChain4j: envia o prompt e converte o JSON da IA na lista
public interface JobExtractor {

    @UserMessage("{{prompt}}")
    List<SearchJobResponseDto> extract(@V("prompt") String prompt);
}
