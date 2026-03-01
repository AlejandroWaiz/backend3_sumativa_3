package cl.duoc.finanzas.movimientos.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Movimiento {

    private Long id;
    private LocalDate fecha;
    private BigDecimal monto;
    private String tipo;
    private boolean anomalous;

    public Movimiento(Long id, LocalDate fecha, BigDecimal monto, String tipo, boolean anomalous) {
        this.id = id;
        this.fecha = fecha;
        this.monto = monto;
        this.tipo = tipo;
        this.anomalous = anomalous;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getTipo() {
        return tipo;
    }

    public boolean isAnomalous() {
        return anomalous;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setAnomalous(boolean anomalous) {
        this.anomalous = anomalous;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Movimiento that = (Movimiento) o;
        return Objects.equals(id, that.id)
                && Objects.equals(fecha, that.fecha)
                && Objects.equals(monto, that.monto)
                && Objects.equals(tipo, that.tipo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fecha, monto, tipo);
    }
}

