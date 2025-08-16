package foro.hub.api.topico;
import jakarta.validation.constraints.NotBlank;

public record DatosRegistroTopico(
        //@NotNull no se debe poner porque ya tiene this.id = null en topico
        //el id se actualiza automatico en esta aplicacion al registrarse
        Long id,
        @NotBlank String titulo,
        @NotBlank String mensaje,
        @NotBlank String autor,
        @NotBlank String fechaDeCreacion,
        @NotBlank String curso
) {
}
