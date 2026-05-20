package com.gestion.proyectos.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "pedidos")
public class Pedido {

    // ── Estados ───────────────────────────────────────────────────────────────
    public static final String PENDIENTE  = "PENDIENTE";   // orden creada, no pagada (carrito abandonado)
    public static final String CONFIRMADO = "CONFIRMADO";  // pago completado
    public static final String ENVIADO    = "ENVIADO";
    public static final String ENTREGADO  = "ENTREGADO";
    public static final String CANCELADO  = "CANCELADO";

    @Id
    private String id;
    private String idCliente;
    private LocalDateTime fecha;
    private String estado;
    private BigDecimal total;
    private List<LineaPedido> lineas = new ArrayList<>();
    private Pago  pago;
    private Envio envio;

    public String getId()                   { return id; }
    public void   setId(String id)          { this.id = id; }

    public String getIdCliente()                    { return idCliente; }
    public void   setIdCliente(String idCliente)    { this.idCliente = idCliente; }

    public LocalDateTime getFecha()                 { return fecha; }
    public void          setFecha(LocalDateTime f)  { this.fecha = f; }

    public String getEstado()               { return estado; }
    public void   setEstado(String estado)  { this.estado = estado; }

    public BigDecimal getTotal()                    { return total; }
    public void       setTotal(BigDecimal total)    { this.total = total; }

    public List<LineaPedido> getLineas()                        { return lineas; }
    public void              setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas != null ? lineas : new ArrayList<>();
    }

    public Pago  getPago()             { return pago; }
    public void  setPago(Pago pago)    { this.pago = pago; }

    public Envio getEnvio()             { return envio; }
    public void  setEnvio(Envio envio)  { this.envio = envio; }
}
