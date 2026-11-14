package DAOS_TP.presentacion.ciudades.contratos;

import java.util.Date;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.Links;

import io.swagger.v3.oas.annotations.media.Schema;
import DAOS_TP.entidades.Contrato;

public class ContratoResponseDTO extends RepresentationModel<ContratoResponseDTO> {

    private Long numero;
    private Date fecha;
    private Long dniInquilino;
    private Long dniPropietario;

    public ContratoResponseDTO(Contrato pojo) {
        this.numero = pojo.getNumero();
        this.fecha = pojo.getFecha();
        this.dniInquilino = pojo.getInquilino().getDni();
        this.dniPropietario = pojo.getPropietario().getDni();
    }

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Long getDniInquilino() {
        return dniInquilino;
    }

    public void setDniInquilino(Long dniInquilino) {
        this.dniInquilino = dniInquilino;
    }

    public Long getDniPropietario() {
        return dniPropietario;
    }

    public void setDniPropietario(Long dniPropietario) {
        this.dniPropietario = dniPropietario;
    }

    // Oculta los links en los ejemplos de Swagger.
    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}