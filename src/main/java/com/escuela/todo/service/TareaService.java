package com.escuela.todo.service;

import com.escuela.todo.dto.TareaRequestDTO;
import com.escuela.todo.dto.TareaResponseDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TareaService {

    private static final DateTimeFormatter CREATION_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<TareaResponseDTO> tareas = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public TareaResponseDTO crear(TareaRequestDTO request) {
        TareaResponseDTO tarea = new TareaResponseDTO();
        tarea.setId(idCounter.getAndIncrement());
        tarea.setTitulo(request.getTitulo());
        tarea.setDescripcion(request.getDescripcion());
        tarea.setCompletada(false);
        tarea.setFechaCreacion(LocalDateTime.now().format(CREATION_FORMATTER));

        tareas.add(tarea);
        return tarea;
    }

    public List<TareaResponseDTO> listarTodas() {
        return tareas.stream()
                .sorted(Comparator.comparingInt(TareaResponseDTO::getId))
                .toList();
    }

    public TareaResponseDTO obtenerPorId(int id) {
        return tareas.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<TareaResponseDTO> listarPendientes() {
        return tareas.stream()
                .filter(t -> !t.isCompletada())
                .sorted(Comparator.comparingInt(TareaResponseDTO::getId))
                .toList();
    }

    public TareaResponseDTO actualizar(int id, TareaRequestDTO request) {
        TareaResponseDTO tarea = obtenerPorId(id);
        if (tarea == null) {
            return null;
        }

        tarea.setTitulo(request.getTitulo());
        tarea.setDescripcion(request.getDescripcion());
        if (request.getCompletada() != null) {
            tarea.setCompletada(request.getCompletada());
        }
        return tarea;
    }

    public boolean eliminar(int id) {
        return tareas.removeIf(t -> t.getId() == id);
    }
}
