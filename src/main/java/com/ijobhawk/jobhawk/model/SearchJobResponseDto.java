package com.ijobhawk.jobhawk.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchJobResponseDto(
        String url,
        String title,
        String company,
        String location,
        String salary,
        String jobType,
        String description
) {

    private static final String NAO_MOSTRADO = "Não mostrado na vaga";

    public SearchJobResponseDto preencherAusentes() {
        return new SearchJobResponseDto(url,
                escolher(title, NAO_MOSTRADO), escolher(company, NAO_MOSTRADO),
                escolher(location, NAO_MOSTRADO), escolher(salary, NAO_MOSTRADO),
                escolher(jobType, NAO_MOSTRADO), escolher(description, NAO_MOSTRADO));
    }

    public SearchJobResponseDto comUrl(String novaUrl) {
        return new SearchJobResponseDto(vazio(url) ? novaUrl : url,
                title, company, location, salary, jobType, description);
    }

    public boolean incompleta() {
        return vazio(title) || vazio(company) || vazio(location)
                || vazio(salary) || vazio(jobType) || vazio(description);
    }

    public SearchJobResponseDto completarCom(SearchJobResponseDto d) {
        return new SearchJobResponseDto(url,
                escolher(title, d.title), escolher(company, d.company),
                escolher(location, d.location), escolher(salary, d.salary),
                escolher(jobType, d.jobType), escolher(description, d.description));
    }

    private static String escolher(String atual, String novo) {
        return vazio(atual) ? novo : atual;
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank() || s.equalsIgnoreCase("não informado");
    }
}
