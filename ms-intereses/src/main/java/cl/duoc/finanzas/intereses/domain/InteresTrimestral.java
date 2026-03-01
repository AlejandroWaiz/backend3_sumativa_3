package cl.duoc.finanzas.intereses.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class InteresTrimestral {

    private Long cuentaId;
    private String nombre;
    private BigDecimal saldo;
    private Integer edad;
    private String tipo;
    private boolean anomalous;

    public InteresTrimestral(Long cuentaId, String nombre, BigDecimal saldo,
                             Integer edad, String tipo, boolean anomalous) {
        this.cuentaId = cuentaId;
        this.nombre = nombre;
        this.saldo = saldo;
        this.edad = edad;
        this.tipo = tipo;
        this.anomalous = anomalous;
    }

    public Long getCuentaId() {
        return cuentaId;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public Integer getEdad() {
        return edad;
    }

    public String getTipo() {
        return tipo;
    }

    public boolean isAnomalous() {
        return anomalous;
    }

    public void setCuentaId(Long cuentaId) {
        this.cuentaId = cuentaId;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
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
        InteresTrimestral that = (InteresTrimestral) o;
        return Objects.equals(cuentaId, that.cuentaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cuentaId);
    }
}

