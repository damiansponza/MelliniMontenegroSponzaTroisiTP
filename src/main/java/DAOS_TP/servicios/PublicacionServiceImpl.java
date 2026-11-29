package DAOS_TP.servicios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import DAOS_TP.accesoDatos.IPublicacionRepo;
import DAOS_TP.entidades.Propiedad;
import DAOS_TP.entidades.Publicacion;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.publicaciones.PublicacionDTO;

@Service
@Validated
@Transactional(readOnly = true)
public class PublicacionServiceImpl implements PublicacionService {

    private final IPublicacionRepo repo;
    private final PropiedadService propiedadService;

    public PublicacionServiceImpl(IPublicacionRepo repo, PropiedadService propiedadService) {
        this.repo = repo;
        this.propiedadService = propiedadService;
    }

    @Override
    @Transactional(rollbackFor = Excepcion.class)
    public Publicacion registrar(PublicacionDTO dto) throws Excepcion {
        Propiedad propiedad = propiedadService.getById(dto.getIdPropiedad())
                .orElseThrow(() -> new Excepcion(
                        "idPropiedad", "No se encuentra la propiedad indicada.", 404));

        Publicacion publicacion = new Publicacion(
                propiedad, dto.getPrecioMensual(), dto.getCondiciones(), LocalDate.now());
        return repo.save(publicacion);
    }

    @Override
    public List<Publicacion> getAll() {
        return repo.findAll();
    }

    @Override
    public Publicacion getById(Long id) throws Excepcion {
        return repo.findById(id).orElseThrow(this::publicacionNoEncontrada);
    }

    @Override
    @Transactional(rollbackFor = Excepcion.class)
    public Publicacion cambiarEstado(Long id, Publicacion.Estado estado) throws Excepcion {
        Publicacion publicacion = repo.findPublicacionById(id)
                .orElseThrow(this::publicacionNoEncontrada);

        if (publicacion.getEstado() == Publicacion.Estado.FINALIZADA
                && estado != Publicacion.Estado.FINALIZADA) {
            throw new Excepcion("estado", "Una publicación finalizada no puede reactivarse ni pausarse.", 409);
        }

        publicacion.setEstado(estado);
        return publicacion;
    }

    private Excepcion publicacionNoEncontrada() {
        return new Excepcion("id", "No se encuentra la publicación indicada.", 404);
    }
}
