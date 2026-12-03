package com.louaraya.catalogo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "eventos_mapa")
public class EventoMapa {

    @Id
    private Integer id;
    private String nombre;
    private String tipo;
    private String fecha;
    private String lugar;
    private String etiquetasCsv;
    private double latitud;
    private double longitud;
    private String imagenUrl;

    public EventoMapa() {
    }

    public EventoMapa(
        Integer id,
        String nombre,
        String tipo,
        String fecha,
        String lugar,
        String etiquetasCsv,
        double latitud,
        double longitud,
        String imagenUrl
    ) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.fecha = fecha;
        this.lugar = lugar;
        this.etiquetasCsv = etiquetasCsv != null ? etiquetasCsv : "";
        this.latitud = latitud;
        this.longitud = longitud;
        this.imagenUrl = imagenUrl != null ? imagenUrl : "";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getEtiquetasCsv() { return etiquetasCsv; }
    public void setEtiquetasCsv(String etiquetasCsv) { this.etiquetasCsv = etiquetasCsv != null ? etiquetasCsv : ""; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl != null ? imagenUrl : ""; }
}
