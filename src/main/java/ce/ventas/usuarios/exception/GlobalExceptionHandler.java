package ce.ventas.usuarios.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Comparator;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Comparator<ErrorCampo> POR_CAMPO_Y_MENSAJE =
            Comparator.comparing(ErrorCampo::campo, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(ErrorCampo::mensaje, Comparator.nullsLast(Comparator.naturalOrder()));

    @ExceptionHandler(UsuarioNotFoundException.class)
    public ProblemDetail handleUsuarioNotFound(UsuarioNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Usuario no encontrado");
        return problem;
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ProblemDetail handleCredencialesInvalidas(CredencialesInvalidasException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problem.setTitle("Credenciales inválidas");
        return problem;
    }

    @ExceptionHandler(CorreoDuplicadoException.class)
    public ProblemDetail handleCorreoDuplicado(CorreoDuplicadoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Correo duplicado");
        return problem;
    }

    /** Validación del cuerpo de la petición (@Valid @RequestBody). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        List<ErrorCampo> errores = ex.getBindingResult().getAllErrors().stream()
                .map(e -> new ErrorCampo(
                        e instanceof FieldError f ? f.getField() : e.getObjectName(),
                        e.getDefaultMessage()))
                .toList();
        return problemaDeValidacion(errores);
    }

    /** Validación del servicio o del dominio (@Valid en un método de servicio). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<ErrorCampo> errores = ex.getConstraintViolations().stream()
                .map(v -> {
                    String ruta = v.getPropertyPath().toString();
                    return new ErrorCampo(ruta.substring(ruta.lastIndexOf('.') + 1), v.getMessage());
                })
                .toList();
        return problemaDeValidacion(errores);
    }

    /** Restricciones sobre parámetros (@RequestParam @NotBlank, etc.). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleParametroInvalido(HandlerMethodValidationException ex) {
        List<ErrorCampo> errores = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> new ErrorCampo(r.getMethodParameter().getParameterName(), e.getDefaultMessage())))
                .toList();
        return problemaDeValidacion(errores);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleParametroFaltante(MissingServletRequestParameterException ex) {
        return problemaDeValidacion(List.of(
                new ErrorCampo(ex.getParameterName(), "es un parámetro obligatorio")));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTipoIncorrecto(MethodArgumentTypeMismatchException ex) {
        return problemaDeValidacion(List.of(
                new ErrorCampo(ex.getName(), "el valor '" + ex.getValue() + "' no tiene el formato esperado")));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleCuerpoIlegible(HttpMessageNotReadableException ex) {
        return problemaDeValidacion(List.of(
                new ErrorCampo("cuerpo", "el cuerpo de la petición falta o no es un JSON válido")));
    }

    /**
     * Construye el 400 con todos los errores juntos, ordenados por campo, para que quien consume
     * la API vea de una vez todo lo que debe corregir.
     */
    private ProblemDetail problemaDeValidacion(List<ErrorCampo> errores) {
        List<ErrorCampo> ordenados = errores.stream().sorted(POR_CAMPO_Y_MENSAJE).toList();
        String detalle = ordenados.size() == 1
                ? "La solicitud tiene 1 error"
                : "La solicitud tiene " + ordenados.size() + " errores";
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
        problem.setTitle("Error de validación");
        problem.setProperty("errores", ordenados);
        return problem;
    }
}
