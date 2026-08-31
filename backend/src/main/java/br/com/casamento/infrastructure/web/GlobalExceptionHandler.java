package br.com.casamento.infrastructure.web;

import br.com.casamento.domain.exception.EventoJaExisteException;
import br.com.casamento.domain.exception.EventoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        ErroResponse corpo = new ErroResponse(HttpStatus.BAD_REQUEST.value(), "Dados inválidos", erros, Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarIllegalArgument(IllegalArgumentException ex) {
        ErroResponse corpo = new ErroResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), List.of(ex.getMessage()), Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    @ExceptionHandler(EventoJaExisteException.class)
    public ResponseEntity<ErroResponse> tratarEventoJaExiste(EventoJaExisteException ex) {
        ErroResponse corpo = new ErroResponse(HttpStatus.CONFLICT.value(), ex.getMessage(), List.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    @ExceptionHandler(EventoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarEventoNaoEncontrado(EventoNaoEncontradoException ex) {
        ErroResponse corpo = new ErroResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(), List.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoIlegivel(HttpMessageNotReadableException ex) {
        ErroResponse corpo = new ErroResponse(HttpStatus.BAD_REQUEST.value(), "Corpo da requisição inválido ou malformado", List.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String mensagem = "Parâmetro '" + ex.getName() + "' com valor inválido";
        ErroResponse corpo = new ErroResponse(HttpStatus.BAD_REQUEST.value(), mensagem, List.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex) {
        ErroResponse corpo = new ErroResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno inesperado", List.of(), Instant.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(corpo);
    }

    public record ErroResponse(int status, String mensagem, List<String> erros, Instant timestamp) {
    }
}
