package DAOS_TP;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import DAOS_TP.accesoDatos.ICiudadRepo;
import DAOS_TP.accesoDatos.IContratoRepo;
import DAOS_TP.accesoDatos.IFacturaRepo;
import DAOS_TP.accesoDatos.IPagoRepo;
import DAOS_TP.accesoDatos.IPersonaRepo;
import DAOS_TP.accesoDatos.IPropiedadRepo;
import DAOS_TP.accesoDatos.IProvinciaRepo;
import DAOS_TP.entidades.Ciudad;
import DAOS_TP.entidades.Contrato;
import DAOS_TP.entidades.Factura;
import DAOS_TP.entidades.Persona;
import DAOS_TP.entidades.Propiedad;
import DAOS_TP.entidades.Provincia;

/**
 * Pruebas integrales reproducibles para S02 - Pagos y recorrido S01 + S02.
 * Usa @Transactional para revertir los datos de prueba al finalizar cada test
 * sin alterar los datos precargados en la base de datos.
 * @author Elián Montenegro
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagoIntegracionTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IPagoRepo pagoRepo;

    @Autowired
    private IFacturaRepo facturaRepo;

    @Autowired
    private IContratoRepo contratoRepo;

    @Autowired
    private IPropiedadRepo propiedadRepo;

    @Autowired
    private IPersonaRepo personaRepo;

    @Autowired
    private ICiudadRepo ciudadRepo;

    @Autowired
    private IProvinciaRepo provinciaRepo;

    private Contrato contratoActivo;

    @BeforeEach
    void prepararDatosBase() {
        Provincia prov = new Provincia();
        prov.setNombre("Santa Fe Test");
        prov = provinciaRepo.save(prov);

        Ciudad ciudad = new Ciudad();
        ciudad.setNombre("Santa Fe Capital Test");
        ciudad.setProvincia(prov);
        ciudad = ciudadRepo.save(ciudad);

        Persona propietario = new Persona();
        propietario.setDni(99111222L);
        propietario.setApellido("Gomez");
        propietario.setNombres("Carlos");
        propietario.setEmail("carlos.test@hogarya.com");
        propietario.setCiudad(ciudad);
        propietario = personaRepo.save(propietario);

        Persona inquilino = new Persona();
        inquilino.setDni(99333444L);
        inquilino.setApellido("Montenegro");
        inquilino.setNombres("Elian");
        inquilino.setEmail("elian.test@hogarya.com");
        inquilino.setCiudad(ciudad);
        inquilino = personaRepo.save(inquilino);

        Propiedad prop = new Propiedad();
        prop.setDireccion("Bv. Galvez 1550 Test");
        prop.setBarrio("Candioti Sur");
        prop.setCiudad(ciudad);
        prop.setPropietario(propietario);
        prop.setTipo(Propiedad.Tipo.DEPARTAMENTO);
        prop.setCantidadAmbientes(2);
        prop.setMetrosCuadrados(new BigDecimal("58.00"));
        prop.setDescripcion("Departamento luminoso con balcon");
        prop.setComodidades("Balcon, aire acondicionado");
        prop.setEstado(Propiedad.EstadoDisponibilidad.ALQUILADA);
        prop = propiedadRepo.save(prop);

        Contrato contrato = new Contrato();
        contrato.setNumero(99001L);
        LocalDate inicio = LocalDate.now().minusMonths(2).withDayOfMonth(1);
        contrato.setFechaInicio(Date.from(inicio.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        contrato.setDuracionMeses(24);
        contrato.setPropiedad(prop);
        contrato.setInquilino(inquilino);
        contrato.setPropietario(propietario);
        contrato.setImporteMensual(new BigDecimal("350000.00"));
        contrato.setDiaVencimiento(10);
        contrato.setDescripcion("Contrato alquiler vivienda test");
        contrato.setEstado(Contrato.Estado.ACTIVO);
        contrato.setEliminado(false);
        contratoActivo = contratoRepo.save(contrato);
    }

    @Test
    void recorridoCompletoFacturacionYPago_ySegundoPagoRechazado() throws Exception {
        String proximoPeriodo = LocalDate.now().plusMonths(1).toString().substring(0, 7);

        // 1. Emitir factura mensual (S01)
        String bodyFactura = """
            {
                "numeroContrato": %d,
                "periodo": "%s",
                "concepto": "Alquiler mensual"
            }
            """.formatted(contratoActivo.getNumero(), proximoPeriodo);

        MvcResult resFactura = mockMvc.perform(post("/facturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyFactura))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.contrato.href").exists())
                .andExpect(jsonPath("$._links.pago").doesNotExist())
                .andReturn();

        JsonNode jsonFactura = objectMapper.readTree(resFactura.getResponse().getContentAsString());
        long facturaId = jsonFactura.get("id").asLong();

        // 2. Registrar su pago con interes (S02 - Caso 1: operacion principal exitosa)
        String bodyPago = """
            {
                "facturaId": %d,
                "medioPago": "TRANSFERENCIA",
                "importePagado": 365000.00,
                "interes": 15000.00
            }
            """.formatted(facturaId);

        MvcResult resPago = mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyPago))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.facturaId").value(facturaId))
                .andExpect(jsonPath("$.medioPago").value("TRANSFERENCIA"))
                .andExpect(jsonPath("$.importePagado").value(365000.00))
                .andExpect(jsonPath("$.interes").value(15000.00))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.factura.href").exists())
                .andReturn();

        JsonNode jsonPago = objectMapper.readTree(resPago.getResponse().getContentAsString());
        long pagoId = jsonPago.get("id").asLong();

        // 3. Consultar la factura pagada y verificar enlace HATEOAS hacia el pago
        MvcResult resFacturaPagada = mockMvc.perform(get("/facturas/{id}", facturaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andExpect(jsonPath("$._links.pago.href").exists())
                .andReturn();

        String pagoHref = objectMapper.readTree(resFacturaPagada.getResponse().getContentAsString())
                .path("_links").path("pago").path("href").asText();
        assertThat(pagoHref).endsWith("/pagos/" + pagoId);

        // 4. Acceder al pago mediante el link HATEOAS / identificador (Caso 2)
        mockMvc.perform(get("/pagos/{id}", pagoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pagoId))
                .andExpect(jsonPath("$.facturaId").value(facturaId))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.factura.href").exists());

        // 5. Listar filtrando por facturaId y medioPago (Caso 3)
        mockMvc.perform(get("/pagos")
                        .param("facturaId", String.valueOf(facturaId))
                        .param("medioPago", "transferencia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(pagoId));

        // 6. Comprobar que un segundo pago sea rechazado con 409 Conflict (Caso 6)
        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyPago))
                .andExpect(status().isConflict());

        assertThat(pagoRepo.findByFactura_Id(facturaId)).isPresent();
    }

    @Test
    void pagoDeFacturaVencidaConInteres_transicionaAPagada() throws Exception {
        Factura vencida = new Factura();
        vencida.setContrato(contratoActivo);
        vencida.setPeriodo("2026-10");
        vencida.setConcepto("Alquiler Octubre vencido");
        vencida.setFechaEmision(LocalDate.now().minusDays(25));
        vencida.setFechaVencimiento(LocalDate.now().minusDays(10));
        vencida.setImporte(new BigDecimal("350000.00"));
        vencida.setFacturacionMensual(true);
        vencida.setEstado(Factura.Estado.PENDIENTE);
        vencida = facturaRepo.save(vencida);

        // Verificar que S01 la informa como VENCIDA antes del pago
        mockMvc.perform(get("/facturas/{id}", vencida.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("VENCIDA"));

        // Pagar factura vencida con interes por mora
        String bodyPagoMora = """
            {
                "facturaId": %d,
                "medioPago": "debito",
                "importePagado": 385000.00,
                "interes": 35000.00
            }
            """.formatted(vencida.getId());

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyPagoMora))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.medioPago").value("DEBITO"))
                .andExpect(jsonPath("$.importePagado").value(385000.00))
                .andExpect(jsonPath("$.interes").value(35000.00));

        mockMvc.perform(get("/facturas/{id}", vencida.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andExpect(jsonPath("$._links.pago.href").exists());
    }

    @Test
    void rechazosPorDatosInvalidosInexistenciaYConflictos_sinRegistrosParciales() throws Exception {
        Factura factura = new Factura();
        factura.setContrato(contratoActivo);
        factura.setPeriodo("2026-10");
        factura.setConcepto("Alquiler Octubre");
        factura.setFechaEmision(LocalDate.now().minusDays(5));
        factura.setFechaVencimiento(LocalDate.now().plusDays(5));
        factura.setImporte(new BigDecimal("350000.00"));
        factura.setFacturacionMensual(true);
        factura.setEstado(Factura.Estado.PENDIENTE);
        factura = facturaRepo.save(factura);

        // Rechazo 400: Pago parcial (importePagado < importe + interes) -> verifica que factura sigue PENDIENTE
        String pagoParcial = """
            {
                "facturaId": %d,
                "medioPago": "EFECTIVO",
                "importePagado": 200000.00,
                "interes": 0.00
            }
            """.formatted(factura.getId());

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoParcial))
                .andExpect(status().isBadRequest());

        assertThat(pagoRepo.findByFactura_Id(factura.getId())).isEmpty();
        assertThat(facturaRepo.findById(factura.getId()).orElseThrow().getEstado())
                .isEqualTo(Factura.Estado.PENDIENTE);

        // Rechazo 400: Fecha futura
        String pagoFechaFutura = """
            {
                "facturaId": %d,
                "fechaPago": "%s",
                "medioPago": "DEBITO",
                "importePagado": 350000.00,
                "interes": 0.00
            }
            """.formatted(factura.getId(), LocalDate.now().plusDays(2));

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoFechaFutura))
                .andExpect(status().isBadRequest());

        // Rechazo 400: Fecha anterior a emision de factura
        String pagoAntesEmision = """
            {
                "facturaId": %d,
                "fechaPago": "%s",
                "medioPago": "DEBITO",
                "importePagado": 350000.00,
                "interes": 0.00
            }
            """.formatted(factura.getId(), LocalDate.now().minusDays(10));

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoAntesEmision))
                .andExpect(status().isBadRequest());

        // Rechazo 400: Interes negativo (Bean Validation)
        String pagoInteresNegativo = """
            {
                "facturaId": %d,
                "medioPago": "CREDITO",
                "importePagado": 350000.00,
                "interes": -10.00
            }
            """.formatted(factura.getId());

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoInteresNegativo))
                .andExpect(status().isBadRequest());

        // Rechazo 404: Factura inexistente y Pago inexistente
        String pagoFacturaInexistente = """
            {
                "facturaId": 999999,
                "medioPago": "TRANSFERENCIA",
                "importePagado": 350000.00,
                "interes": 0.00
            }
            """;

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoFacturaInexistente))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/pagos/999999"))
                .andExpect(status().isNotFound());

        // Rechazo 409: Factura anulada no admite pago
        mockMvc.perform(patch("/facturas/{id}/estado", factura.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADA"));

        String pagoFacturaAnulada = """
            {
                "facturaId": %d,
                "medioPago": "EFECTIVO",
                "importePagado": 350000.00,
                "interes": 0.00
            }
            """.formatted(factura.getId());

        mockMvc.perform(post("/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoFacturaAnulada))
                .andExpect(status().isConflict());

        assertThat(pagoRepo.findByFactura_Id(factura.getId())).isEmpty();
    }
}
