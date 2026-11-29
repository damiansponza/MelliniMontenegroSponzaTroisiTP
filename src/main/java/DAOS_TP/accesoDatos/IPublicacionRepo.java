package DAOS_TP.accesoDatos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import DAOS_TP.entidades.Publicacion;

public interface IPublicacionRepo extends JpaRepository<Publicacion, Long> {

    @Override
    @EntityGraph(attributePaths = "propiedad")
    List<Publicacion> findAll();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Publicacion> findPublicacionById(Long id);
}
