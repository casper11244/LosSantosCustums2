package com.lossantos.workshopmanager.model;
import java.time.LocalDateTime;
class Autenticacion {
    private int idAutenticacion;
    private String email;
    private String idRol;
    public Autenticacion(int idAutenticacion, String email, String idRol) {
        this.idAutenticacion = idAutenticacion;
        this.email = email;
        this.idRol = idRol;
    }
    public int getIdAutenticacion() { return idAutenticacion; }
    public String getEmail() { return email; }
    public String getIdRol() { return idRol; }
}
class Cliente {
    private int idCliente;
    private String nombre, apellidoP, apellidoM, rfc, telefono, correo;
    private int idDireccion, idAutenticacion;
    public Cliente(int id, String nom, String ap, String am, String r, String tel, String cor, int dir, int auth) {
        this.idCliente = id;
        this.nombre = nom;
        this.apellidoP = ap;
        this.apellidoM = am;
        this.rfc = r;
        this.telefono = tel;
        this.correo = cor;
        this.idDireccion = dir;
        this.idAutenticacion = auth;
    }
    public int getIdCliente() { return idCliente; }
    public String getNombre() { return nombre; }
    public String getNombreCompleto() { return nombre + " " + apellidoP + " " + apellidoM; }
}
class Vehiculo {
    private int id, idCliente, idVersion, anio, km;
    private String placas, color;
    public Vehiculo(int id, int idC, int idV, String pl, int a, String col, int k) {
        this.id = id; this.idCliente = idC; this.idVersion = idV; this.placas = pl;
        this.anio = a; this.color = col; this.km = k;
    }
    public int getId() { return id; }
    public String getPlacas() { return placas; }
}
class Servicio {
    private int id, idCita, idTipo, idMecanico, idEstado, idTaller;
    private double precio;
    private LocalDateTime fechaReg, fechaEntrega;
    private String obs;
    public Servicio(int id, int idC, int idT, int idM, int idE, double p, LocalDateTime fr, LocalDateTime fe, String o, int idT2) {
        this.id = id; this.idCita = idC; this.idTipo = idT; this.idMecanico = idM;
        this.idEstado = idE; this.precio = p; this.fechaReg = fr; this.fechaEntrega = fe;
        this.obs = o; this.idTaller = idT2;
    }
    public int getId() { return id; }
    public double getPrecio() { return precio; }
}
class Catalogo {
    private int id;
    private String nombre;
    public Catalogo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    @Override
    public String toString() { return nombre; }
}
