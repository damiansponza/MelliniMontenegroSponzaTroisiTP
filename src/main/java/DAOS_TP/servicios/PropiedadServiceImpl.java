
package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;

import DAOS_TP.accesoDatos.IContratoRepo;
import DAOS_TP.accesoDatos.IPropiedadRepo;
import DAOS_TP.entidades.Ciudad;
import DAOS_TP.entidades.Contrato;
import DAOS_TP.entidades.Persona;
import DAOS_TP.entidades.Propiedad;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.propiedades.PropiedadDTO;

/**
 * @author Damian Sponza
 */
@Service
public class PropiedadServiceImpl implements PropiedadService {

    @Autowired
    private IPropiedadRepo repo;

    @Autowired
    private Validator validator;

    @Autowired
    private PersonaService personaService;

    @Autowired
    private CiudadService ciudadService;

    @Autowired
    private IContratoRepo contratoRepo;

    @Override
    public List<Propiedad> getAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Propiedad> getById(Long id) {
        return repo.findById(id);
    }

    private Propiedad preparar(PropiedadDTO dto) throws Excepcion {

        var errores = validator.validate(dto);

        if (!errores.isEmpty()) {
            var error = errores.iterator().next();

            throw new Excepcion(
                error.getPropertyPath().toString(),
                error.getMessage(),
                400
            );
        }

        Propiedad pojo = dto.toPojo();

        Ciudad ciudad = ciudadService.getById(dto.getIdCiudad())
            .orElseThrow(() ->
                new Excepcion(
                    "idCiudad",
                    "La ciudad indicada no existe.",
                    404
                )
            );

        Persona propietario = personaService.getById(dto.getDniPropietario())
            .orElseThrow(() ->
                new Excepcion(
                    "dniPropietario",
                    "El propietario indicado no existe.",
                    404
                )
            );

        pojo.setCiudad(ciudad);
        pojo.setPropietario(propietario);
        pojo.setEstado(Propiedad.EstadoDisponibilidad.DISPONIBLE);

        return pojo;
    }

    @Override
    @Transactional
    public Long insert(PropiedadDTO dto) throws Excepcion {

        Propiedad pojo = preparar(dto);

        return repo.save(pojo).getId();
    }

    @Override
    @Transactional
    public Propiedad cambiarEstado(
            Long id,
            Propiedad.EstadoDisponibilidad estado) throws Excepcion {

        if (estado == null) {
            throw new Excepcion(
                "estado",
                "Debe indicar el estado de la propiedad.",
                400
            );
        }

        Propiedad propiedad = repo.findById(id)
            .orElseThrow(() ->
                new Excepcion(
                    "id",
                    "No se encuentra la propiedad indicada.",
                    404
                )
            );

        if (estado == Propiedad.EstadoDisponibilidad.INACTIVA &&
                contratoRepo.existsByPropiedad_IdAndEstado(
                    id, Contrato.Estado.ACTIVO)) {

            throw new Excepcion(
                "estado",
                "No se puede dar de baja una propiedad con un contrato activo.",
                409
            );
        }

        propiedad.setEstado(estado);

        return repo.save(propiedad);
    }
}
