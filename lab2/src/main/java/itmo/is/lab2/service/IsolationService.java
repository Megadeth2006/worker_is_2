package itmo.is.lab2.service;

import org.hibernate.Session;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.sql.Statement;

@Stateless
public class IsolationService {

    @PersistenceContext(unitName = "WorkerPU")
    private EntityManager em;

    @Inject
    private IsolationConfig config;

    public void applyCurrentIsolation() {
        applyIsolation(config.getCurrentLevel());
    }

    public void applyIsolation(IsolationLevel level) {
        em.unwrap(Session.class).doWork(conn -> {
            try (Statement st = conn.createStatement()) {
                st.execute("SET LOCAL TRANSACTION ISOLATION LEVEL " + level.getSql());
            }
        });
    }
}