package DAOS_TP.servicios;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import DAOS_TP.entidades.Publicacion;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.publicaciones.PublicacionDTO;

public interface PublicacionService {

    Publicacion registrar(@NotNull @Valid PublicacionDTO dto) throws Excepcion;

    List<Publicacion> getAll();

    Publicacion getById(Long id) throws Excepcion;

    Publicacion cambiarEstado(Long id, @NotNull Publicacion.Estado estado) throws Excepcion;
}
