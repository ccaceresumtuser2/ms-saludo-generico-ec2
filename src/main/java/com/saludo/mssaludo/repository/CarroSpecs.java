package com.saludo.mssaludo.repository;

import com.saludo.mssaludo.dto.CarroFiltro;
import com.saludo.mssaludo.model.Carro;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Convierte un CarroFiltro en una consulta: solo se agregan las condiciones con valor. */
public final class CarroSpecs {

    private CarroSpecs() {
    }

    public static Specification<Carro> con(CarroFiltro f) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            contiene(cb, root.get("marca"), f.marca(), condiciones);
            contiene(cb, root.get("modelo"), f.modelo(), condiciones);
            contiene(cb, root.get("color"), f.color(), condiciones);
            if (f.anioMin() != null) condiciones.add(cb.greaterThanOrEqualTo(root.get("anio"), f.anioMin()));
            if (f.anioMax() != null) condiciones.add(cb.lessThanOrEqualTo(root.get("anio"), f.anioMax()));
            if (f.precioMin() != null) condiciones.add(cb.greaterThanOrEqualTo(root.get("precio"), f.precioMin()));
            if (f.precioMax() != null) condiciones.add(cb.lessThanOrEqualTo(root.get("precio"), f.precioMax()));
            if (f.kilometrajeMax() != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.get("kilometraje"), f.kilometrajeMax()));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }

    /** Coincidencia parcial sin distinguir mayúsculas; los textos vacíos no filtran. */
    private static void contiene(CriteriaBuilder cb, Expression<String> campo, String valor, List<Predicate> condiciones) {
        if (valor == null || valor.isBlank()) {
            return;
        }
        String patron = "%" + valor.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        condiciones.add(cb.like(cb.lower(campo), patron, '\\'));
    }
}
