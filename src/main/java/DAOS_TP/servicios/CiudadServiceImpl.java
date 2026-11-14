
package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import DAOS_TP.accesoDatos.ICiudadRepo;
import DAOS_TP.entidades.Ciudad;
import DAOS_TP.entidades.Provincia;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.CiudadDTO;

@Service
public class CiudadServiceImpl implements CiudadService {

    @Autowired
    private Validator validator;

    @Autowired
    private ICiudadRepo repo;

    @Autowired
    private ProvinciaService provinciaService;

    @Override
    public List<Ciudad> getAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Ciudad> getById(Long idCiudad) throws Excepcion {
        return repo.findById(idCiudad);
    }

    @Override
    public void save(Ciudad c) throws Excepcion {

        boolean existeDuplicado =
            (c.getId() == null &&
             !repo.findByNombreAndIdProvincia(
                 c.getNombre(), c.getProvincia().getId()
             ).isEmpty())
            ||
            (c.getId() != null &&
             !repo.findByNombreAndIdProvinciaAndIdNot(
                 c.getNombre(), c.getProvincia().getId(), c.getId()
             ).isEmpty());

        if (existeDuplicado) {
            throw new Excepcion(
                "Nombre",
                "Existe otra ciudad con el mismo nombre para la misma provincia",
                400
            );
        }

        repo.save(c);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Long insert(CiudadDTO dto) throws Exception {

        Ciudad c = dto.toPojo();

        Optional<Provincia> p = provinciaService.getById(dto.getIdProvincia());

        if (p.isPresent()) {
            c.setProvincia(p.get());
        } else {
            throw new Excepcion(
                "IdProvincia",
                "La provincia asociada no se encuentra en la base de datos.",
                404
            );
        }

        // Validar las restricciones de la entidad.
        validarCiudad(c);

        // Guardar también verifica que no haya duplicados.
        save(c);

        return c.getId();
    }

    @Override
    public Ciudad update(CiudadDTO dto, Long id) throws Exception {

        Optional<Ciudad> c = repo.findById(id);

        if (c.isEmpty()) {
            throw new Excepcion(
                "",
                "No se encuentra la ciudad que desea modificar.",
                404
            );
        }

        Ciudad pojo = c.get();

        Optional<Provincia> p = provinciaService.getById(dto.getIdProvincia());

        if (p.isPresent()) {
            pojo.setProvincia(p.get());
        } else {
            throw new Excepcion(
                "idProvincia",
                "La provincia asociada no se encuentra en la base de datos.",
                404
            );
        }

        pojo.setNombre(dto.getNombre());

        // Validar la entidad antes de actualizar.
        validarCiudad(pojo);

        // Reutiliza la validación de duplicados.
        save(pojo);

        return pojo;
    }

    /**
     * Valida las restricciones declaradas en la entidad Ciudad.
     */
    private void validarCiudad(Ciudad c) throws Excepcion {

        Set<ConstraintViolation<Ciudad>> cv = validator.validate(c);

        if (!cv.isEmpty()) {

            StringBuilder err = new StringBuilder();

            for (ConstraintViolation<Ciudad> violation : cv) {
                err.append(violation.getPropertyPath())
                   .append(": ")
                   .append(violation.getMessage())
                   .append("\n");
            }

            throw new Excepcion("", err.toString(), 400);
        }
    }
}
