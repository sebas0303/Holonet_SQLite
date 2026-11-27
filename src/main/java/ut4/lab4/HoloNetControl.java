package ut4.lab4;
/**
 *
 * @author andre
 */
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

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
}