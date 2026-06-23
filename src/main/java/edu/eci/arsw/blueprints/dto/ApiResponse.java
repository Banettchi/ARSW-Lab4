package edu.eci.arsw.blueprints.dto;

/**
 * Wrapper uniforme para todas las respuestas de la API.
 * Siguiendo las buenas prácticas REST del laboratorio.
 *
 * @param <T> tipo del dato encapsulado
 */
public record ApiResponse<T>(int code, String message, T data) {

    /** Factoría: respuesta exitosa con datos */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, "execute ok", data);
    }

    /** Factoría: recurso creado */
    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(201, "created", data);
    }

    /** Factoría: actualización aceptada */
    public static <T> ApiResponse<T> accepted(T data) {
        return new ApiResponse<>(202, "accepted", data);
    }

    /** Factoría: error con código y mensaje custom */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
