package ut4.lab4;
/**
 *
 * @author andre
 */
import java.util.List;

public class Lab4 {

    public static void main(String[] args) {
        HoloNetControl control = new HoloNetControl();

        try {
            // 1. Alta polimórfica
            Planeta yavin = control.buscarPlanetaPorId(2);
            CazaLigero nuevoCaza = new CazaLigero("Ala-A Verde", "RZ-1", "Estable", yavin, 95);
            control.registrarNuevaNave(nuevoCaza);
            System.out.println("1. Registrado: " + nuevoCaza);

            DestructorEstelar nuevoDestructor = new DestructorEstelar("Quimera", "Clase Imperial II", "Estable",
                    control.buscarPlanetaPorId(1), 12000);
            control.registrarNuevaNave(nuevoDestructor);
            System.out.println("1. Registrado: " + nuevoDestructor);

            // 2. Ciclo Detached con merge (modificamos el objeto fuera de sesión)
            nuevoCaza.setEstadoSistema("Mantenimiento");
            nuevoCaza.setPotencia_fuego(110);
            control.actualizarEstadoDesconectado(nuevoCaza);
            System.out.println("2. Actualizado tras merge: " + nuevoCaza);

            // 3. Consulta polimórfica HQL con JOIN FETCH (acceso a planetaOrigen fuera de sesión)
            System.out.println("\n3. Cazas con potencia >= 85:");
            List<CazaLigero> cazasPotentes = control.obtenerCazasPorPotenciaMinima(85);
            for (CazaLigero c : cazasPotentes) {
                System.out.println("   -> " + c + " | Origen: " + c.getPlanetaOrigen().getNombre());
            }

            // 4. Eliminación con find() + remove()
            boolean eliminado = control.darDeBajaNave(nuevoDestructor.getNaveId());
            System.out.println("\n4. Destructor dado de baja: " + eliminado);

        } finally {
            HibernateUtil.shutdown();
        }
        
        try {
            int totalImportadas = control.importarFlotaDesdeCSV("refuerzos_borde_exterior.csv");
            System.out.println("Despliegue masivo completado. Naves importadas: " + totalImportadas);

            System.out.println("\nCazas ligeros desplegados en HoloNet:");
            List<CazaLigero> cazas = control.obtenerCazasPorPotenciaMinima(0);
            for (CazaLigero c : cazas) {
                System.out.println(" -> " + c + " | Origen: " + c.getPlanetaOrigen().getNombre());
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
