package com.escuela.todo.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "tareasResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class TareasResponseDTO {

    @XmlElement(name = "tarea")
    private List<TareaResponseDTO> tareas = new ArrayList<>();

    public TareasResponseDTO() {
    }

    public TareasResponseDTO(List<TareaResponseDTO> tareas) {
        this.tareas = tareas;
    }

    public List<TareaResponseDTO> getTareas() {
        return tareas;
    }

    public void setTareas(List<TareaResponseDTO> tareas) {
        this.tareas = tareas;
    }
}
