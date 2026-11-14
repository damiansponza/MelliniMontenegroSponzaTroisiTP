
package DAOS_TP.presentacion.ciudades.propiedades;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import DAOS_TP.entidades.Propiedad;

/**
 * @author Damian Sponza
 */
public class PropiedadDTO {

    @NotBlank
    @Size(max = 255)
    private String direccion;

    @Size(max = 255)
    private String barrio;

    @NotNull
    @Positive
    private Long idCiudad;

    @NotNull
    @Positive
    private Long dniPropietario;

    @NotNull
    private Propiedad.Tipo tipo;

    @Positive
    private Integer cantidadAmbientes;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal metrosCuadrados;

    private String descripcion;

    private String comodidades;

    private List<String> fotos = new ArrayList<>();

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public Long getIdCiudad() {
        return idCiudad;
    }

    public void setIdCiudad(Long idCiudad) {
        this.idCiudad = idCiudad;
    }

    public Long getDniPropietario() {
        return dniPropietario;
    }

    public void setDniPropietario(Long dniPropietario) {
        this.dniPropietario = dniPropietario;
    }

    public Propiedad.Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Propiedad.Tipo tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidadAmbientes() {
        return cantidadAmbientes;
    }

    public void setCantidadAmbientes(Integer cantidadAmbientes) {
        this.cantidadAmbientes = cantidadAmbientes;
    }

    public BigDecimal getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(BigDecimal metrosCuadrados) {
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getComodidades() {
        return comodidades;
    }

    public void setComodidades(String comodidades) {
        this.comodidades = comodidades;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }

    public Propiedad toPojo() {
        Propiedad propiedad = new Propiedad();

        propiedad.setDireccion(direccion);
        propiedad.setBarrio(barrio);
        propiedad.setTipo(tipo);
        propiedad.setCantidadAmbientes(cantidadAmbientes);
        propiedad.setMetrosCuadrados(metrosCuadrados);
        propiedad.setDescripcion(descripcion);
        propiedad.setComodidades(comodidades);
        propiedad.setFotos(fotos != null ? fotos : new ArrayList<>());

        return propiedad;
    }
}
