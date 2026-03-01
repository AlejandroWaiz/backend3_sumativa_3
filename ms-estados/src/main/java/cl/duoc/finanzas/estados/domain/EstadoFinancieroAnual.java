package cl.duoc.finanzas.estados.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class EstadoFinancieroAnual {

    private Long cuentaId;
    private LocalDate fecha;
    private String transaccion;
    private BigDecimal monto;
    private String descripcion;
    private boolean anomalous;

    public EstadoFinancieroAnual(Long cuentaId, LocalDate fecha, String transaccion,
                                 BigDecimal monto, String descripcion, boolean anomalous) {
        this.cuentaId = cuentaId;
        this.fecha = fecha;
        this.transaccion = transaccion;
        this.monto = monto;
        this.descripcion = descripcion;
        this.anomalous = anomalous;
    }

    public Long getCuentaId() {
        return cuentaId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTransaccion() {
        return transaccion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isAnomalous() {
        return anomalous;
    }

    public void setCuentaId(Long cuentaId) {
        this.cuentaId = cuentaId;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setTransaccion(String transaccion) {
        this.transaccion = transaccion;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setAnomalous(boolean anomalous) {
        this.anomalous = anomalous;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadoFinancieroAnual that = (EstadoFinancieroAnual) o;
        return Objects.equals(cuentaId, that.cuentaId)
                && Objects.equals(fecha, that.fecha)
                && Objects.equals(transaccion, that.transaccion)
                && Objects.equals(monto, that.monto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cuentaId, fecha, transaccion, monto);
    }
}

