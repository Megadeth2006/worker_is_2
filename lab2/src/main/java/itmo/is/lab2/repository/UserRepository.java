package itmo.is.lab2.repository;

import itmo.is.lab2.model.AppUser;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class UserRepository {
    @PersistenceContext(unitName = "WorkerPU")
    private EntityManager em;

    public AppUser findById(Long id) { return em.find(AppUser.class, id); }

    public AppUser findByUsername(String username) {
        List<AppUser> list = em.createQuery("SELECT u FROM AppUser u WHERE u.username = :u", AppUser.class)
                .setParameter("u", username)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    public AppUser save(AppUser u) { em.persist(u); return u; }
    public AppUser update(AppUser u) { return em.merge(u); }
}