package sena.adso.model;

import java.io.Serializable;
import java.sql.Date;
import java.time.LocalDateTime;
import sena.adso.dao.*;

public class CountryRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String codigoRegistro;
    private String nombrePais;
    private String codigoPais;
    private String capital;
    private String region;
    private Long poblacion;
    private String area;
    private String idiomas;
    private String moneda;
    private String banderaUrl;
    private Double latitud;
    private String nombreViajero;
    private String emailViajero;
    private Date fechaVisita;
    private Integer duracionEstadia;
    private String proposito;
    private Integer calificacion;
    private String experiencia;
    private Boolean recomendado;
    private Date fechaRegistro;

    public CountryRecord() {
    }

    public CountryRecord(Integer id, String codigoRegistro, String nombrePais, String codigoPais, String capital, String region, Long poblacion, String area, String idiomas, String moneda, String banderaUrl, Double latitud, String nombreViajero, String emailViajero, Date fechaVisita, Integer duracionEstadia, String proposito, Integer calificacion, String experiencia, Boolean recomendado, Date fechaRegistro) {
        this.id = id;
        this.codigoRegistro = codigoRegistro;
        this.nombrePais = nombrePais;
        this.codigoPais = codigoPais;
        this.capital = capital;
        this.region = region;
        this.poblacion = poblacion;
        this.area = area;
        this.idiomas = idiomas;
        this.moneda = moneda;
        this.banderaUrl = banderaUrl;
        this.latitud = latitud;
        this.nombreViajero = nombreViajero;
        this.emailViajero = emailViajero;
        this.fechaVisita = fechaVisita;
        this.duracionEstadia = duracionEstadia;
        this.proposito = proposito;
        this.calificacion = calificacion;
        this.experiencia = experiencia;
        this.recomendado = recomendado;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigoRegistro() {
        return codigoRegistro;
    }

    public void setCodigoRegistro(String codigoRegistro) {
        this.codigoRegistro = codigoRegistro;
    }

    public String getNombrePais() {
        return nombrePais;
    }

    public void setNombrePais(String nombrePais) {
        this.nombrePais = nombrePais;
    }

    public String getCodigoPais() {
        return codigoPais;
    }

    public void setCodigoPais(String codigoPais) {
        this.codigoPais = codigoPais;
    }

    public String getCapital() {
        return capital;
    }

    public void setCapital(String capital) {
        this.capital = capital;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Long getPoblacion() {
        return poblacion;
    }

    public void setPoblacion(Long poblacion) {
        this.poblacion = poblacion;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getIdiomas() {
        return idiomas;
    }

    public void setIdiomas(String idiomas) {
        this.idiomas = idiomas;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getBanderaUrl() {
        return banderaUrl;
    }

    public void setBanderaUrl(String banderaUrl) {
        this.banderaUrl = banderaUrl;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public String getNombreViajero() {
        return nombreViajero;
    }

    public void setNombreViajero(String nombreViajero) {
        this.nombreViajero = nombreViajero;
    }

    public String getEmailViajero() {
        return emailViajero;
    }

    public void setEmailViajero(String emailViajero) {
        this.emailViajero = emailViajero;
    }

    public Date getFechaVisita() {
        return fechaVisita;
    }

    public void setFechaVisita(Date fechaVisita) {
        this.fechaVisita = fechaVisita;
    }

    public Integer getDuracionEstadia() {
        return duracionEstadia;
    }

    public void setDuracionEstadia(Integer duracionEstadia) {
        this.duracionEstadia = duracionEstadia;
    }

    public String getProposito() {
        return proposito;
    }

    public void setProposito(String proposito) {
        this.proposito = proposito;
    }

    public Integer getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }

    public String getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(String experiencia) {
        this.experiencia = experiencia;
    }

    public Boolean getRecomendado() {
        return recomendado;
    }

    public void setRecomendado(Boolean recomendado) {
        this.recomendado = recomendado;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "CountryRecord{" + "id=" + id + ", codigoRegistro=" + codigoRegistro + ", nombrePais=" + nombrePais + ", codigoPais=" + codigoPais + ", capital=" + capital + ", region=" + region + ", poblacion=" + poblacion + ", area=" + area + ", idiomas=" + idiomas + ", moneda=" + moneda + ", banderaUrl=" + banderaUrl + ", latitud=" + latitud + ", nombreViajero=" + nombreViajero + ", emailViajero=" + emailViajero + ", fechaVisita=" + fechaVisita + ", duracionEstadia=" + duracionEstadia + ", proposito=" + proposito + ", calificacion=" + calificacion + ", experiencia=" + experiencia + ", recomendado=" + recomendado + ", fechaRegistro=" + fechaRegistro + '}';
    }

}
