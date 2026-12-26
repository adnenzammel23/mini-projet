package tn.iit.stages.web.api;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.TypeMismatchException;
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
import tn.iit.stages.service.exception.AccesRefuse;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

/** Erreurs de l’API au format ProblemDetail (RFC 9457). Limité à web.api : web.mvc garde ses pages HTML. */
@RestControllerAdvice(basePackages = "tn.iit.stages.web.api")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RessourceIntrouvable.class)
    public ProblemDetail introuvable(RessourceIntrouvable e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegleMetierViolee.class)
    public ProblemDetail regleViolee(RegleMetierViolee e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(AccesRefuse.class)
    public ProblemDetail accesRefuse(AccesRefuse e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
    }

    /** Ajoute {@code erreurs: {champ: message}} pour afficher chaque message sous son champ. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> erreurs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        ProblemDetail corps = ProblemDetail.forStatusAndDetail(status, "Certains champs sont invalides");
        corps.setProperty("erreurs", erreurs);
        return handleExceptionInternal(e, corps, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(e, ProblemDetail.forStatusAndDetail(status, "Corps JSON absent ou illisible"),
                headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(e, ProblemDetail.forStatusAndDetail(status,
                "Valeur invalide pour « " + e.getPropertyName() + " »"), headers, status, request);
    }
}
