package com.escuela.todo.controller;

import com.escuela.todo.dto.TareaRequestDTO;
import com.escuela.todo.dto.TareaResponseDTO;
import com.escuela.todo.dto.TareasResponseDTO;
import com.escuela.todo.service.TareaService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tareas")
public class TareaResource {

    private final TareaService tareaService;

    public TareaResource(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TareaResponseDTO> crear(@RequestBody TareaRequestDTO request) {
        return xmlResponse(tareaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping(produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TareasResponseDTO> listar() {
        return xmlResponse(new TareasResponseDTO(tareaService.listarTodas()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TareaResponseDTO> obtener(@PathVariable int id) {
        TareaResponseDTO tarea = tareaService.obtenerPorId(id);
        if (tarea == null) {
            return ResponseEntity.notFound().build();
        }
        return xmlResponse(tarea);
    }

    @GetMapping(value = "/pendientes", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TareasResponseDTO> pendientes() {
        return xmlResponse(new TareasResponseDTO(tareaService.listarPendientes()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<TareaResponseDTO> actualizar(@PathVariable int id, @RequestBody TareaRequestDTO request) {
        TareaResponseDTO tarea = tareaService.actualizar(id, request);
        if (tarea == null) {
            return ResponseEntity.notFound().build();
        }
        return xmlResponse(tarea);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        if (tareaService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private <T> ResponseEntity<T> xmlResponse(T body) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE)
                .body(body);
    }

    private <T> ResponseEntity<T> xmlResponse(T body, HttpStatus status) {
        return ResponseEntity.status(status.value())
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE)
                .body(body);
    }
}
