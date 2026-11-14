package DAOS_TP.servicios;

import java.util.List;
import java.util.Optional;

import DAOS_TP.entidades.Producto;

public interface ProductoService {

	List<Producto> getAll();

	/**
	 * Permite obtener un producto determinado 
	 * @param id identificador del producto buscado
	 * @return producto encontrado o null si no encontró
	 * @throws Exception ante un error
	 */
	Optional<Producto> getProductoById(Long id) throws Exception;

	List<Producto> getProductosByNombre(String nombre);
}