package DAOS_TP.presentacion.ciudades.incidentes;

import java.time.LocalDateTime;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.Incidente;

public class IncidenteResponseDTO extends RepresentationModel<IncidenteResponseDTO> {

    private Long id;
    private Long numeroContrato;
    private String titulo;
    private String descripcion;
    private Incidente.Categoria categoria;
    private LocalDateTime fechaHoraAlta;
    private Incidente.Prioridad prioridad;
    private Incidente.Estado estado;

    public IncidenteResponseDTO(Incidente pojo) {
        super();
        this.id = pojo.getId();
        this.numeroContrato = pojo.getContrato().getNumero();
        this.titulo = pojo.getTitulo();
        this.descripcion = pojo.getDescripcion();
        this.categoria = pojo.getCategoria();
        this.fechaHoraAlta = pojo.getFechaHoraAlta();
        this.prioridad = pojo.getPrioridad();
        this.estado = pojo.getEstado();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getFechaHoraAlta() {
        return fechaHoraAlta;
    }

    public void setFechaHoraAlta(LocalDateTime fechaHoraAlta) {
        this.fechaHoraAlta = fechaHoraAlta;
    }

    public Incidente.Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Incidente.Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public Incidente.Estado getEstado() {
        return estado;
    }

    public void setEstado(Incidente.Estado estado) {
        this.estado = estado;
    }

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}