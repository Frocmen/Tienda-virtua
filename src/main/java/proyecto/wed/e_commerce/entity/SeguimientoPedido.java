package proyecto.wed.e_commerce.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "SEGUIMIENTO_PEDIDO")
public class SeguimientoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SEGUIMIENTO")
    private Long idSeguimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_PEDIDO", nullable = false)
    private Pedido pedido;

    @Column(name = "ESTADO", nullable = false, length = 30)
    private String estado;

    @Column(name = "DESCRIPCION", length = 300)
    private String descripcion;

    @Column(name = "FECHA", nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    public SeguimientoPedido() {
    }

    public SeguimientoPedido(Pedido pedido, String estado, String descripcion) {
        this.pedido = pedido;
        this.estado = estado;
        this.descripcion = descripcion;
        this.fecha = LocalDateTime.now();
    }

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public void setIdSeguimiento(Long idSeguimiento) {
        this.idSeguimiento = idSeguimiento;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
