package br.edu.eventhub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//Classe para coonverter os erros de requisicao que viriam em 500 para 404
@RestControllerAdvice
public class ApiExceptionHandler {
    //Tratamento pro Get (so copiar e trocar oq esta no parenteses do ExceptionHandler)
    @ExceptionHandler(EventoNaoEncontradoException.class)
    public ResponseEntity<String> tratarEventoNaoEncontrado(
            EventoNaoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    //Tratamento pra regra de inscricao
    @ExceptionHandler(RegraInscricaoException.class)
    public ResponseEntity<String> tratarRegraInscricao(
            RegraInscricaoException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }

}