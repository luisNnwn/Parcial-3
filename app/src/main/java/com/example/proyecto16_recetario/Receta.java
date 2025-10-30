package com.example.proyecto16_recetario;

public class Receta {
    private long id;
    private String nombre;
    private String categoria;
    private String imagen;
    private String ingredientes;
    private String pasos;
    private int favorito; // 0 = no favorito, 1 = favorito

    public Receta() {}

    public Receta(long id, String nombre, String categoria, String imagen,
                  String ingredientes, String pasos, int favorito) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.imagen = imagen;
        this.ingredientes = ingredientes;
        this.pasos = pasos;
        this.favorito = favorito;
    }

    // Getters y Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public String getPasos() { return pasos; }
    public void setPasos(String pasos) { this.pasos = pasos; }
    public int getFavorito() { return favorito; }
    public void setFavorito(int favorito) { this.favorito = favorito; }
}
