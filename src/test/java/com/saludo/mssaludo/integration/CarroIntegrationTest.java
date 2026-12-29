package com.saludo.mssaludo.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración: controlador + servicio + repositorio + base de datos H2 en memoria.
 * Cada prueba se revierte al terminar (@Transactional), así no se afectan entre sí.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CarroIntegrationTest {

    private static final String URL = "/api/carros";

    @Autowired
    private MockMvc mvc;

    private String json(String placa, int kilometraje) {
        return """
                {"marca":"Toyota","modelo":"Corolla","anio":2022,"color":"Blanco",
                 "placa":"%s","precio":95000000,"kilometraje":%d}
                """.formatted(placa, kilometraje);
    }

    private int crear(String placa) throws Exception {
        String respuesta = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(placa, 25000)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.id");
    }

    @Test
    void cicloCompletoCrearConsultarActualizarEliminar() throws Exception {
        int id = crear("ABC123");

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marca").value("Toyota"))
                .andExpect(jsonPath("$.placa").value("ABC123"));

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

        mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(json("ABC123", 30000)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kilometraje").value(30000));

        mvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isNotFound());
    }

    private void crear(String marca, int anio, String color, String placa, long precio, int km) throws Exception {
        String cuerpo = """
                {"marca":"%s","modelo":"M","anio":%d,"color":"%s",
                 "placa":"%s","precio":%d,"kilometraje":%d}
                """.formatted(marca, anio, color, placa, precio, km);
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated());
    }

    @Test
    void filtrarCarrosPorTextoYRangos() throws Exception {
        crear("Toyota", 2022, "Blanco", "FT0001", 95000000, 25000);
        crear("Toyota", 2018, "Negro", "FT0002", 45000000, 90000);
        crear("Mazda", 2023, "Blanco", "FT0003", 135000000, 12000);

        // Texto parcial y sin distinguir mayúsculas
        mvc.perform(get(URL).param("marca", "toYO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.placa == 'FT0001')]").exists())
                .andExpect(jsonPath("$[?(@.placa == 'FT0002')]").exists())
                .andExpect(jsonPath("$[?(@.placa == 'FT0003')]").doesNotExist());

        // Varios filtros a la vez: marca + año mínimo + precio máximo
        mvc.perform(get(URL).param("marca", "toyota").param("anioMin", "2020").param("precioMax", "100000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.placa =~ /FT.*/)].placa").value(org.hamcrest.Matchers.contains("FT0001")));

        // Color y kilometraje máximo
        mvc.perform(get(URL).param("color", "blanco").param("kilometrajeMax", "20000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.placa =~ /FT.*/)].placa").value(org.hamcrest.Matchers.contains("FT0003")));

        // Mínimo mayor que máximo
        mvc.perform(get(URL).param("anioMin", "2024").param("anioMax", "2020"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearConDatosInvalidosResponde400() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("", -5)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void placaRepetidaResponde409() throws Exception {
        crear("XYZ999");

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("XYZ999", 100)))
                .andExpect(status().isConflict());
    }

    @Test
    void actualizarOEliminarUnIdInexistenteResponde404() throws Exception {
        mvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON).content(json("QWE111", 1)))
                .andExpect(status().isNotFound());

        mvc.perform(delete(URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}
