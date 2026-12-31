package com.ijobhawk.jobhawk.exception;

import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import dev.langchain4j.exception.LangChain4jException;
import dev.langchain4j.exception.RateLimitException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 400: falha nas anotações de validação (@NotBlank, @Max...)
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.put(e.getField(), e.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Há campos inválidos na requisição");
        problema.setProperty("campos", campos);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    // 400: JSON malformado ou com tipo errado
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "O corpo da requisição não é um JSON válido");
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @ExceptionHandler(TimeoutError.class)
    public ProblemDetail timeoutDoSite(TimeoutError ex) {
        log.warn("Timeout ao acessar o site", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT, "O site de vagas demorou demais para responder");
    }

    @ExceptionHandler(PlaywrightException.class)
    public ProblemDetail falhaNoScraping(PlaywrightException ex) {
        log.error("Falha no scraping", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Não foi possível acessar o site de vagas");
    }

    @ExceptionHandler(RateLimitException.class)
    public ProblemDetail limiteDaIa(RateLimitException ex) {
        log.warn("Limite de uso da IA atingido", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, "Limite de uso da IA atingido, tente novamente em instantes");
    }

    @ExceptionHandler(LangChain4jException.class)
    public ProblemDetail falhaNaIa(LangChain4jException ex) {
        log.error("Falha na chamada da IA", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Falha ao processar as vagas com a IA");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno inesperado");
    }
}
