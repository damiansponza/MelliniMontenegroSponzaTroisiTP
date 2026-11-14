
package DAOS_TP.presentacion.ciudades.productos;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import DAOS_TP.entidades.Producto;
import DAOS_TP.excepciones.Excepcion;
import DAOS_TP.servicios.ProductoService;

@RestController
@RequestMapping("/productos")
@Tag(name = "Productos", description = "Productos")
public class ProductoRestController {

    @Autowired
    private ProductoService service;

    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE })
    @Operation(summary = "Obtiene una lista de productos según el nombre indicado")
    @ApiResponse(
        responseCode = "200",
        description = "Lista de productos",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ProductoResponseDTO.class)
        )
    )
    public ResponseEntity<List<ProductoResponseDTO>> getProductoByNombre(
            @RequestParam(name = "nombre", required = false) String nombre)
            throws Exception {

        List<Producto> prods = service.getProductosByNombre(nombre);
        List<ProductoResponseDTO> dtos = new ArrayList<>();

        for (Producto prod : prods) {
            dtos.add(buildResponseBody(prod));
        }

        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @GetMapping(value = "/{id}", produces = { MediaType.APPLICATION_JSON_VALUE })
    @Operation(summary = "Obtiene un producto a partir de su ID")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Producto encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProductoResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Producto no encontrado",
            content = @Content
        )
    })
    public ResponseEntity<ProductoResponseDTO> getProductoById(
            @PathVariable Long id) throws Exception {

        Optional<Producto> rta = service.getProductoById(id);

        if (rta.isPresent()) {

            Producto pojo = rta.get();

            return new ResponseEntity<>(
                    buildResponseBody(pojo),
                    HttpStatus.OK
            );

        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // Método auxiliar para construir el DTO con sus enlaces HATEOAS.
    private ProductoResponseDTO buildResponseBody(Producto pojo) throws Excepcion {

        try {

            ProductoResponseDTO dto = new ProductoResponseDTO(pojo);

            Link selfLink = WebMvcLinkBuilder.linkTo(ProductoRestController.class)
                    .slash(pojo.getId())
                    .withSelfRel();

            dto.add(selfLink);

            return dto;

        } catch (Exception e) {

            throw new Excepcion(
                    "Producto",
                    "Error al construir los enlaces HATEOAS: " + e.getMessage(),
                    500
            );
        }
    }
}

