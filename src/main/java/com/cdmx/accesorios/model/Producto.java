package com.cdmx.accesorios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String descripcion;

    @NotNull(message = "El costo de mayoreo es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "costo_mayoreo")
    private BigDecimal costoMayoreo;

    @NotNull(message = "El precio al publico es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "precio_publico")
    private BigDecimal precioPublico;

    @NotNull
    @Min(0)
    @Column(name = "stock_disponible")
    private Integer stockDisponible = 0;

    @NotNull
    @Column(name = "es_sobre_pedido")
    private Boolean esSobrePedido = true;

    @NotBlank(message = "La categoría es obligatoria")
    @Column(name = "categoria")
    private String categoria;

    @Column(name = "imagen_url", length = 5000)
    private String imagenUrl; // Almacenará la cadena Base64 (ej. data:image/png;base64,...)

    public Producto() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getCostoMayoreo() {
        return costoMayoreo;
    }

    public void setCostoMayoreo(BigDecimal costoMayoreo) {
        this.costoMayoreo = costoMayoreo;
    }

    public BigDecimal getPrecioPublico() {
        return precioPublico;
    }

    public void setPrecioPublico(BigDecimal precioPublico) {
        this.precioPublico = precioPublico;
    }

    public Integer getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(Integer stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    public Boolean getEsSobrePedido() {
        return esSobrePedido;
    }

    public void setEsSobrePedido(Boolean esSobrePedido) {
        this.esSobrePedido = esSobrePedido;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}