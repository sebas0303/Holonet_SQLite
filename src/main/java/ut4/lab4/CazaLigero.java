package ut4.lab4;

import jakarta.persistence.*;

@Entity 
@Table(name = "cazas_ligeros") // Vincula la clase con la tabla exacta de la BD
@PrimaryKeyJoinColumn(name = "caza_id")
/**
 *
 * @author andre
 */
public class CazaLigero extends Nave{
    
    @Column(name = "potencia_fuego, nullable = false")
    private Integer potenciaFuego;
    
    // === REQUISITO MANDATORIO JPA: Constructor vacío (por defecto) ===

    public CazaLigero() {
    }
    
    // Constructor parametrizado para facilitar las inserciones en los laboratorios

    public CazaLigero(String nombre, String modelo, String estadoSistema, Planeta planetaOrigen, Integer potenciaFuego) {
        super(nombre, modelo, estadoSistema, planetaOrigen);
        this.potenciaFuego = potenciaFuego;
    }

    // === Métodos de acceso públicos (Getters y Setters) ===
    public Integer getPotencia_fuego() {
        return potenciaFuego;
    }

    public void setPotencia_fuego(Integer potenciaFuego) {
        this.potenciaFuego = potenciaFuego;
    }
    
    @Override
    public String toString() {
        return "CazaLigero{" + super.toString() + ", potenciaFuego=" + potenciaFuego + "}";
    }
    
}
