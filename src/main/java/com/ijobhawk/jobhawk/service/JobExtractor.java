package com.ijobhawk.jobhawk.service;

import com.ijobhawk.jobhawk.model.SearchJobResponseDto;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

import java.util.List;

// implementado pelo LangChain4j: envia o prompt e converte o JSON da IA na lista
public interface JobExtractor {

    @UserMessage("{{prompt}}")
    List<SearchJobResponseDto> extract(@V("prompt") String prompt);

    @UserMessage("""
            Extraia os dados da vaga principal desta página.
            Não invente: deixe nulo o que não estiver no texto.
            Na descrição, resuma em até 3 frases.
            Escreva a descrição e o tipo da vaga em português do Brasil, mesmo que o anúncio esteja em outro idioma.

            {{texto}}
            """)
    SearchJobResponseDto extractDetails(@V("texto") String texto);
}
