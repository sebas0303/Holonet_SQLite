package ut4.lab4;
/**
 *
 * @author andre
 */
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class HoloNetControl {

    // Operación 1: Alta Polimórfica (inserta en 'naves' y en su tabla hija correspondiente)
    public void registrarNuevaNave(Nave nave) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(nave);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    // Operación 2: Sincronización de entidad Detached mediante merge()
    public void actualizarEstadoDesconectado(Nave naveModificada) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(naveModificada);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    // Operación 3: Consulta Polimórfica con HQL y JOIN FETCH hacia planetaOrigen
    public List<CazaLigero> obtenerCazasPorPotenciaMinima(int potenciaMinima) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c FROM CazaLigero c JOIN FETCH c.planetaOrigen WHERE c.potenciaFuego >= :minPotencia";
            Query<CazaLigero> query = session.createQuery(hql, CazaLigero.class);
            query.setParameter("minPotencia", potenciaMinima);
            return query.getResultList();
        }
    }

    // Operación 4: Búsqueda con find() y eliminación polimórfica con remove()
    public boolean darDeBajaNave(int idNave) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Nave nave = session.find(Nave.class, idNave);
            if (nave == null) {
                tx.rollback();
                return false;
            }
            session.remove(nave);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    // Método auxiliar para recuperar un Planeta existente por ID
    public Planeta buscarPlanetaPorId(int idPlaneta) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Planeta.class, idPlaneta);
        }
    }
    // Operación 5: Despliegue masivo atómico desde fichero CSV en el classpath
    public int importarFlotaDesdeCSV(String rutaRecurso) {
        String rutaNormalizada = rutaRecurso.startsWith("/") ? rutaRecurso.substring(1) : rutaRecurso;
        Transaction tx = null;
        int registrosImportados = 0;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            InputStream is = getClass().getClassLoader().getResourceAsStream(rutaNormalizada);
            if (is == null) {
                throw new IllegalArgumentException("No se encontró el fichero en resources: " + rutaRecurso);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                // Descartar la primera línea (cabecera)
                String linea = br.readLine();
                int numLinea = 1;

                while ((linea = br.readLine()) != null) {
                    numLinea++;
                    if (linea.isBlank()) {
                        continue;
                    }

                    String[] campos = linea.split(";");
                    if (campos.length != 6) {
                        throw new IllegalArgumentException(
                                "Formato inválido en línea " + numLinea + ": se esperaban 6 columnas.");
                    }

                    String tipo = campos[0].trim().toUpperCase();
                    String nombre = campos[1].trim();
                    String modelo = campos[2].trim();
                    String estado = campos[3].trim();
                    int idPlaneta = Integer.parseInt(campos[4].trim());
                    int atributoEspecifico = Integer.parseInt(campos[5].trim());

                    // Proxy ligero sin lanzar un SELECT adicional por cada fila
                    Planeta planetaOrigen = session.getReference(Planeta.class, idPlaneta);

                    Nave nave;
                    switch (tipo) {
                        case "CAZA" -> nave = new CazaLigero(nombre, modelo, estado, planetaOrigen, atributoEspecifico);
                        case "DESTRUCTOR" -> nave = new DestructorEstelar(nombre, modelo, estado, planetaOrigen, atributoEspecifico);
                        default -> throw new IllegalArgumentException(
                                    "Tipo de nave desconocido en línea " + numLinea + ": " + tipo);
                    }

                    session.persist(nave);
                    registrosImportados++;
                }
            }

            tx.commit();
            return registrosImportados;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error durante la importación masiva desde CSV. Se ejecutó rollback.", e);
        }
    }
}