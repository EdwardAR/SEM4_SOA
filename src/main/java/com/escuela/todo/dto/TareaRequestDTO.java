package com.escuela.todo.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "tareaRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class TareaRequestDTO {

    @XmlElement(name = "titulo")
    private String titulo;

    @XmlElement(name = "descripcion")
    private String descripcion;

    @XmlElement(name = "completada")
    private Boolean completada;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getCompletada() {
        return completada;
    }

    public void setCompletada(Boolean completada) {
        this.completada = completada;
    }
}
