


package DAOS_TP.servicios;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Validator;

import DAOS_TP.accesoDatos.IContratoRepo;
import DAOS_TP.accesoDatos.IPersonaRepo;
import DAOS_TP.accesoDatos.IPropiedadRepo;
import DAOS_TP.entidades.Contrato;
import DAOS_TP.entidades.Persona;
import DAOS_TP.entidades.Propiedad;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.presentacion.ciudades.contratos.ContratoDTO;

/**
 * @author Damian Sponza
 */
@Service
public class ContratoServiceImpl implements ContratoService {

    @Autowired
    private IContratoRepo repo;

    @Autowired
    private Validator validator;

    @Autowired
    private IPersonaRepo personaRepo;

    @Autowired
    private IPropiedadRepo propiedadRepo;

    @Override
    public List<Contrato> getAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Contrato> getById(Long numero) {
        return repo.findById(numero);
    }

    private Contrato preparar(ContratoDTO dto) throws Excepcion {

        var errores = validator.validate(dto);

        if (!errores.isEmpty()) {
            var error = errores.iterator().next();

            throw new Excepcion(
                error.getPropertyPath().toString(),
                error.getMessage(),
                400
            );
        }

        Persona inquilino = personaRepo.findById(dto.getDniInquilino())
            .orElseThrow(() ->
                new Excepcion(
                    "dniInquilino",
                    "El inquilino no existe.",
                    404
                )
            );

        Persona propietario = personaRepo.findById(dto.getDniPropietario())
            .orElseThrow(() ->
                new Excepcion(
                    "dniPropietario",
                    "El propietario no existe.",
                    404
                )
            );

        Propiedad propiedad = propiedadRepo.findById(dto.getIdPropiedad())
            .orElseThrow(() ->
                new Excepcion(
                    "idPropiedad",
                    "La propiedad no existe.",
                    404
                )
            );

        if (propiedad.getPropietario() == null ||
                !propiedad.getPropietario().getDni()
                    .equals(propietario.getDni())) {

            throw new Excepcion(
                "dniPropietario",
                "El propietario del contrato debe coincidir con el propietario de la propiedad.",
                400
            );
        }

        if (propiedad.getEstado() != Propiedad.EstadoDisponibilidad.DISPONIBLE) {

            throw new Excepcion(
                "idPropiedad",
                "La propiedad no está disponible para un nuevo contrato.",
                409
            );
        }

        Contrato pojo = dto.toPojo();

        pojo.setInquilino(inquilino);
        pojo.setPropietario(propietario);
        pojo.setPropiedad(propiedad);
        pojo.setEstado(Contrato.Estado.BORRADOR);
        pojo.setEliminado(false);

        return pojo;
    }

    @Override
    @Transactional
    public Long insert(ContratoDTO dto) throws Excepcion {

        Contrato pojo = preparar(dto);

        if (repo.existsById(pojo.getNumero())) {
            throw new Excepcion(
                "numero",
                "Ya existe un registro con ese numero.",
                409
            );
        }

        return repo.save(pojo).getNumero();
    }

    @Override
    @Transactional
    public Contrato update(ContratoDTO dto, Long numero) throws Excepcion {

        Contrato existente = repo.findById(numero)
            .orElseThrow(() ->
                new Excepcion(
                    "numero",
                    "No se encuentra el registro que desea modificar.",
                    404
                )
            );

        if (existente.isEliminado() ||
                existente.getEstado() != Contrato.Estado.BORRADOR) {

            throw new Excepcion(
                "estado",
                "Solamente se pueden modificar contratos en estado BORRADOR.",
                409
            );
        }

        if (!numero.equals(dto.getNumero())) {
            throw new Excepcion(
                "numero",
                "El identificador del cuerpo debe coincidir con el de la URL.",
                400
            );
        }

        Contrato pojo = preparar(dto);

        return repo.save(pojo);
    }

    @Override
    @Transactional
    public Contrato activar(Long numero) throws Excepcion {

        Contrato contrato = repo.findById(numero)
            .orElseThrow(() ->
                new Excepcion(
                    "numero",
                    "El contrato no existe.",
                    404
                )
            );

        if (contrato.isEliminado()) {
            throw new Excepcion(
                "numero",
                "No se puede activar un contrato eliminado.",
                409
            );
        }

        if (contrato.getEstado() != Contrato.Estado.BORRADOR) {
            throw new Excepcion(
                "estado",
                "Solamente se pueden activar contratos en estado BORRADOR.",
                409
            );
        }

        if (contrato.getFechaInicio() == null) {
            throw new Excepcion(
                "fecha",
                "El contrato debe tener una fecha de inicio.",
                400
            );
        }

        if (contrato.getDuracionMeses() == null ||
                contrato.getDuracionMeses() <= 0) {
            throw new Excepcion(
                "duracionMeses",
                "La duración debe ser mayor que cero.",
                400
            );
        }

        if (contrato.getImporteMensual() == null ||
                contrato.getImporteMensual().compareTo(BigDecimal.ZERO) <= 0) {
            throw new Excepcion(
                "importeMensual",
                "El importe mensual debe ser mayor que cero.",
                400
            );
        }

        if (contrato.getDiaVencimiento() == null ||
                contrato.getDiaVencimiento() < 1 ||
                contrato.getDiaVencimiento() > 31) {
            throw new Excepcion(
                "diaVencimiento",
                "El día de vencimiento debe estar entre 1 y 31.",
                400
            );
        }

        if (contrato.getInquilino() == null ||
                contrato.getPropietario() == null) {
            throw new Excepcion(
                "personas",
                "El contrato debe tener inquilino y propietario.",
                400
            );
        }

        Propiedad propiedad = contrato.getPropiedad();

        if (propiedad == null) {
            throw new Excepcion(
                "propiedad",
                "El contrato debe tener una propiedad asociada.",
                400
            );
        }

        if (propiedad.getPropietario() == null ||
                !propiedad.getPropietario().getDni()
                    .equals(contrato.getPropietario().getDni())) {

            throw new Excepcion(
                "propietario",
                "El propietario del contrato no coincide con el de la propiedad.",
                400
            );
        }

        if (propiedad.getEstado() != Propiedad.EstadoDisponibilidad.DISPONIBLE) {
            throw new Excepcion(
                "propiedad",
                "La propiedad ya no está disponible.",
                409
            );
        }

        if (repo.existsByPropiedad_IdAndEstadoAndEliminadoFalse(
                propiedad.getId(),
                Contrato.Estado.ACTIVO)) {

            throw new Excepcion(
                "propiedad",
                "La propiedad ya tiene otro contrato activo.",
                409
            );
        }

        contrato.setEstado(Contrato.Estado.ACTIVO);
        propiedad.setEstado(Propiedad.EstadoDisponibilidad.ALQUILADA);

        propiedadRepo.save(propiedad);

        return repo.save(contrato);
    }

    @Override
    @Transactional
    public void delete(Long numero) throws Excepcion {

        if (!repo.existsById(numero)) {
            throw new Excepcion(
                "numero",
                "No se encuentra el registro que desea eliminar.",
                404
            );
        }

        repo.deleteById(numero);
    }
}
