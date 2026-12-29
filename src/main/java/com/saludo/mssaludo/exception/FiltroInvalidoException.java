package com.saludo.mssaludo.exception;

/** Filtros de búsqueda incoherentes (por ejemplo, un mínimo mayor que el máximo). */
public class FiltroInvalidoException extends RuntimeException {

    public FiltroInvalidoException(String mensaje) {
        super(mensaje);
    }
}
