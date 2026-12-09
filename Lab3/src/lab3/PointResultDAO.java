package lab3;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

@Stateless
public class PointResultDAO {
    @PersistenceContext(unitName = "WebLabPU")
    private EntityManager em;
    
    public void save(PointResult result) {
        em.persist(result);
    }

    public List<PointResult> getAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<PointResult> cq = cb.createQuery(PointResult.class);
        Root<PointResult> root = cq.from(PointResult.class);
        cq.select(root);
        return em.createQuery(cq).getResultList();
    }
}
