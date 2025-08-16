package foro.hub.api.controller;

import foro.hub.api.topico.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository repository;

    @Transactional
    @PostMapping
    public ResponseEntity registrar(@RequestBody @Valid DatosRegistroTopico datos, UriComponentsBuilder uriComponentsBuilder) {
        var topico = new Topico(datos);
        repository.save(topico);

        var uri = uriComponentsBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();

        return ResponseEntity.created(uri).body(new DatosRespuestaTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<Topico>> listar(@PageableDefault(size = 10,sort = {"fechaDeCreacion"}) Pageable paginacion) {
        var page = repository.findAll(paginacion);

        return ResponseEntity.ok(page);
    }

//    @Transactional
//    @PutMapping("/{id}")
//    public void actualizar(@PathVariable Long id,@RequestBody @Valid DatosActualizarTopico datos) {
//        Optional<Topico> topicoOptional = repository.findById(id);
//        if (topicoOptional.isPresent()) {
//            Topico topico = topicoOptional.orElseThrow();
//
//            topico.actualizarInformaciones(datos);
//        }
//    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<DatosRespuestaTopico> actulizar(
            @PathVariable Long id,
            @RequestBody @Valid
            DatosActualizarTopico datos) {

        Optional<Topico> topicoOptional = repository.findById(id);

        if (topicoOptional.isPresent()) {
            Topico topico = topicoOptional.get();

            topico.actualizarInformaciones(datos);

            repository.save(topico);

            return ResponseEntity.ok(new DatosRespuestaTopico(topico));
        }else {
            return ResponseEntity.notFound().build();
        }
    }

//    @Transactional
//    @DeleteMapping("/{id}")
//    public void  eliminar(@PathVariable Long id) {
//        repository.deleteById(id);
//    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        Optional<Topico> topicoOptional = repository.findById(id);

        if (topicoOptional.isPresent()) {
            Topico topico = topicoOptional.get();

            repository.delete(topico);

            return ResponseEntity.noContent().build();
        }else {
            return ResponseEntity.notFound().build();
        }

    }

    @GetMapping("/{id}")
    public ResponseEntity detallar(@PathVariable Long id) {

        Optional<Topico> topicoOptional = repository.findById(id);

        if (topicoOptional.isPresent()) {
            Topico topico = topicoOptional.get();

            return ResponseEntity.ok(new DatosRespuestaTopico(topico));
        }else {
            return ResponseEntity.notFound().build();
            //return ResponseEntity.internalServerError().build();
        }
    }



}




//        var topico = repository.getReferenceById(id);
//        topico.actualizarInformaciones(datos);


/*
import org.springframework.http.ResponseEntity; // Importante para devolver respuestas HTTP
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

// ... otras importaciones

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    // ... tu método POST para registrar

    @PutMapping("/{id}") // 1. Endpoint PUT con variable de ruta
    @Transactional // 2. Para que los cambios se guarden en la BD al final del método
    public ResponseEntity<DatosRespuestaTopico> actualizarTopico(
            @PathVariable Long id, // 3. Captura el ID de la URL
            @RequestBody @Valid DatosActualizarTopico datosActualizarTopico)
            { // 4. Recibe y valida los nuevos datos

        // 5. Busca el tópico y obtén la "caja" Optional
        Optional<Topico> optionalTopico = topicoRepository.findById(id);

        // 6. Usa isPresent() para verificar si la caja tiene algo adentro
        if (optionalTopico.isPresent()) {
            // 7. Si hay algo, saca el tópico de la caja
            Topico topico = optionalTopico.get();

            // 8. Actualiza los datos del tópico con la nueva información
            topico.actualizarDatos(datosActualizarTopico);

            // 9. Devuelve una respuesta 200 OK con los datos actualizados
            return ResponseEntity.ok(new DatosRespuestaTopico(topico));
        }

        // 10. Si la caja estaba vacía, devuelve un error 404 Not Found
        return ResponseEntity.notFound().build();
    }
}
 */


/*
@RestController
@RequestMapping("/tópicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    // ... (tu método POST para registrar existe aquí) ...

    // --- ¡NUESTRO NUEVO MÉTODO DE ACTUALIZACIÓN! ---
    @PutMapping("/{id}") // 1. Mapea a peticiones PUT con un ID en la URL
    @Transactional // 2. Le dice a Spring que maneje la transacción con la BD
    public ResponseEntity actualizarTopico(@PathVariable Long id, @RequestBody @Valid DatosActualizarTopico datosActualizar) {
        // 3. @PathVariable captura el ID de la URL.
        // 4. @RequestBody toma los datos del cuerpo de la petición.
        // 5. @Valid valida esos datos usando las reglas del DTO.

        // 6. Buscamos el tópico en la base de datos.
        Optional<Topico> topicoOptional = topicoRepository.findById(id);

        // 7. Verificamos si el tópico existe usando el Optional.
        if (topicoOptional.isEmpty()) {
            // Si la caja está vacía, devolvemos un error 404 Not Found.
            return ResponseEntity.notFound().build();
        }

        // 8. Si existe, lo sacamos de la caja "Optional".
        Topico topico = topicoOptional.get();

        // 9. Usamos el método que creamos en la entidad para actualizar sus datos.
        topico.actualizarDatos(datosActualizar);

        // 10. @Transactional hace que JPA guarde los cambios automáticamente al final del método.
        // No es necesario llamar a repository.save(topico) explícitamente.

        // 11. Devolvemos una respuesta 200 OK con los datos del tópico ya actualizado.
        // (Asumiendo que tienes un DTO 'DatosDetalleTopico' para mostrar la respuesta)
        return ResponseEntity.ok(new DatosDetalleTopico(topico));
    }
}

*/
