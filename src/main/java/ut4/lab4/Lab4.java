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
            // --- Operaciones 1 a 4 ---
            Planeta yavin = control.buscarPlanetaPorId(2);
            CazaLigero nuevoCaza = new CazaLigero("Ala-A Verde", "RZ-1", "Estable", yavin, 95);
            control.registrarNuevaNave(nuevoCaza);

            DestructorEstelar nuevoDestructor = new DestructorEstelar("Quimera", "Clase Imperial II", "Estable",
                    control.buscarPlanetaPorId(1), 12000);
            control.registrarNuevaNave(nuevoDestructor);

            nuevoCaza.setEstadoSistema("Mantenimiento");
            nuevoCaza.setPotencia_fuego(110);
            control.actualizarEstadoDesconectado(nuevoCaza);

            List<CazaLigero> cazasPotentes = control.obtenerCazasPorPotenciaMinima(85);
            for (CazaLigero c : cazasPotentes) {
                System.out.println("   -> " + c + " | Origen: " + c.getPlanetaOrigen().getNombre());
            }

            boolean eliminado = control.darDeBajaNave(nuevoDestructor.getNaveId());
            System.out.println("4. Destructor dado de baja: " + eliminado);

            // --- Operación 5: DEBE ir antes del finally ---
            int importadas = control.importarFlotaDesdeCSV("refuerzos_borde_exterior.csv");
            System.out.println("5. Naves importadas desde CSV: " + importadas);

        } finally {
            // Se ejecuta siempre al terminar TODAS las operaciones
            HibernateUtil.shutdown();
        }
    }
}
