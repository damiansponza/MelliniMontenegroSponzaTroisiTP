package DAOS_TP.presentacion.ciudades.incidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import DAOS_TP.entidades.Incidente;

public class IncidenteDTO {

    @NotNull(message = "El número de contrato es obligatorio.")
    @Positive(message = "El número de contrato debe ser positivo.")
    private Long numeroContrato;

    @NotBlank(message = "El título del incidente es obligatorio.")
    private String titulo;

    @NotBlank(message = "La descripción del incidente es obligatoria.")
    private String descripcion;

    @NotNull(message = "La categoría del incidente es obligatoria.")
    private Incidente.Categoria categoria;

    @NotNull(message = "La prioridad del incidente es obligatoria.")
    private Incidente.Prioridad prioridad;

    public Long getNumeroContrato() {
        return numeroContrato;
    }

    public void setNumeroContrato(Long numeroContrato) {
        this.numeroContrato = numeroContrato;
    }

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

    public Incidente.Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Incidente.Categoria categoria) {
        this.categoria = categoria;
    }

    public Incidente.Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Incidente.Prioridad prioridad) {
        this.prioridad = prioridad;
    }
}