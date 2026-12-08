package cl.duoc.fabricacionestome.model;

import java.time.LocalDate;

public class Venta {
    private int id;
    private Producto producto;
    private Cliente cliente;
    private LocalDate fecha;
    private int cantidad;
    private int valorUnitario;
    private String medioPago;
    private boolean factura;

    public Venta(Producto producto, Cliente cliente, LocalDate fecha, int cantidad, String medioPago, boolean factura) {
        this(producto, cliente, fecha, cantidad, producto == null ? 0 : producto.getPrecioUnitario(), medioPago, factura);
    }

    public Venta(Producto producto, Cliente cliente, LocalDate fecha, int cantidad, int valorUnitario, String medioPago, boolean factura) {
        setProducto(producto);
        setCliente(cliente);
        setFecha(fecha);
        setCantidad(cantidad);
        setValorUnitario(valorUnitario);
        setMedioPago(medioPago);
        this.factura = factura;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Selecciona el producto.");
        }
        this.producto = producto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Ingresa los datos del cliente.");
        }
        this.cliente = cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona la fecha de la venta.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la venta no puede ser futura.");
        }
        this.fecha = fecha;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad vendida debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public int getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(int valorUnitario) {
        if (valorUnitario <= 0) {
            throw new IllegalArgumentException("El valor por unidad debe ser mayor que cero.");
        }
        this.valorUnitario = valorUnitario;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(String medioPago) {
        if (medioPago == null || medioPago.isBlank()) {
            throw new IllegalArgumentException("Selecciona el medio de pago.");
        }
        this.medioPago = medioPago;
    }

    public boolean isFactura() {
        return factura;
    }

    public void setFactura(boolean factura) {
        this.factura = factura;
    }

    public int calcularTotal() {
        return cantidad * valorUnitario;
    }
}
