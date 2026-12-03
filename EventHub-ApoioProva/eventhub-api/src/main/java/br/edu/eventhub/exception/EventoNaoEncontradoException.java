package br.edu.eventhub.exception;
//Tratamento de erros de evento nao encontrado
public class EventoNaoEncontradoException extends RuntimeException {
    public EventoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}