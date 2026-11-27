package ut4.lab4;

import jakarta.persistence.*;

@Entity
@Table(name = "planetas") // Vincula la clase con la tabla exacta de la BD
public class Planeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "planeta_id")
    private Integer planetaID;  
    
    @Column(name = "nombre", length = 100, nullable = false, unique = true)
    private String nombre;
    
    @Column(name = "clima")
    private String clima;
    
    @Column(name = "afiliacion", length = 50)
    private String afiliacion = "Neutral";

    //Constructor vacio
    public Planeta() {}

    //Constructor parametrizado
    public Planeta(String nombre, String clima, String afiliacion) {
        this.nombre = nombre;
        this.clima = clima;
        this.afiliacion = afiliacion;
    }

    // Getters y Setters...

    public Integer getPlanetaID() {
        return planetaID;
    }

    public void setPlanetaID(Integer planetaID) {
        this.planetaID = planetaID;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getClima() {
        return clima;
    }

    public void setClima(String clima) {
        this.clima = clima;
    }
    
    public String getAfiliacion() {
        return afiliacion;
    }

    public void setAfiliacion(String afiliacion) {
        this.afiliacion = afiliacion;
    }

    @Override
    public String toString() {
        return "Planeta{" + "planetaID=" + planetaID + ", nombre=" + nombre + ", afiliacion=" + afiliacion + '}';
    }
}