
package DAOS_TP.presentacion.ciudades.propiedades;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import io.swagger.v3.oas.annotations.media.Schema;

import DAOS_TP.entidades.Propiedad;

/**
 * @author Damian Sponza
 */
public class PropiedadResponseDTO extends RepresentationModel<PropiedadResponseDTO> {

    private Long id;

    private String direccion;

    private String barrio;

    private Long idCiudad;

    private String nombreCiudad;

    private Long dniPropietario;

    private String nombrePropietario;

    private Propiedad.Tipo tipo;

    private Integer cantidadAmbientes;

    private BigDecimal metrosCuadrados;

    private String descripcion;

    private String comodidades;

    private List<String> fotos;

    private Propiedad.EstadoDisponibilidad estado;

    public PropiedadResponseDTO(Propiedad pojo) {

        super();

        this.id = pojo.getId();
        this.direccion = pojo.getDireccion();
        this.barrio = pojo.getBarrio();

        if (pojo.getCiudad() != null) {
            this.idCiudad = pojo.getCiudad().getId();
            this.nombreCiudad = pojo.getCiudad().getNombre();
        }

        if (pojo.getPropietario() != null) {
            this.dniPropietario = pojo.getPropietario().getDni();
            this.nombrePropietario = pojo.getPropietario().getNombres()
                    + " " + pojo.getPropietario().getApellido();
        }

        this.tipo = pojo.getTipo();
        this.cantidadAmbientes = pojo.getCantidadAmbientes();
        this.metrosCuadrados = pojo.getMetrosCuadrados();
        this.descripcion = pojo.getDescripcion();
        this.comodidades = pojo.getComodidades();

        this.fotos = pojo.getFotos() != null
                ? new ArrayList<>(pojo.getFotos())
                : new ArrayList<>();

        this.estado = pojo.getEstado();
    }

    public Long getId() {
        return id;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getBarrio() {
        return barrio;
    }

    public Long getIdCiudad() {
        return idCiudad;
    }

    public String getNombreCiudad() {
        return nombreCiudad;
    }

    public Long getDniPropietario() {
        return dniPropietario;
    }

    public String getNombrePropietario() {
        return nombrePropietario;
    }

    public Propiedad.Tipo getTipo() {
        return tipo;
    }

    public Integer getCantidadAmbientes() {
        return cantidadAmbientes;
    }

    public BigDecimal getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getComodidades() {
        return comodidades;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public Propiedad.EstadoDisponibilidad getEstado() {
        return estado;
    }

    @Schema(hidden = true)
    @Override
    public Links getLinks() {
        return super.getLinks();
    }
}
