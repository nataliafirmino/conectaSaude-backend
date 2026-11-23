package com.conectasaude.conectaSaudePe.exception;

import com.conectasaude.conectaSaudePe.dto.ApiErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(MethodArgumentNotValidException e, HttpServletRequest request) {
        List<String> errosCampos = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        ApiErrorDTO errorDTO = new ApiErrorDTO();
        errorDTO.setStatus(HttpStatus.BAD_REQUEST.value());
        errorDTO.setPath(request.getRequestURI());
        errorDTO.setTimestamp(new Date());
        errorDTO.setMessage("Dados inválidos na requisição.");
        errorDTO.setErrors(errosCampos);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDTO);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiErrorDTO> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        String mensagem = e.getMessage() != null ? e.getMessage() : "Erro na operação.";
        HttpStatus status = mensagem.toLowerCase().contains("não encontrado")
                ? HttpStatus.NOT_FOUND
                : HttpStatus.BAD_REQUEST;

        ApiErrorDTO errorDTO = new ApiErrorDTO();
        errorDTO.setStatus(status.value());
        errorDTO.setPath(request.getRequestURI());
        errorDTO.setTimestamp(new Date());
        errorDTO.setMessage(mensagem);

        return ResponseEntity.status(status).body(errorDTO);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleException(Exception e, HttpServletRequest request) {
        ApiErrorDTO errorDTO = new ApiErrorDTO();
        errorDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorDTO.setPath(request.getRequestURI());
        errorDTO.setTimestamp(new Date());
        errorDTO.setMessage(e.getMessage() != null ? e.getMessage() : "Erro interno no servidor.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDTO);
    }
}