package league.jardda.backend.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;

public class RoleTransactionManager extends JpaTransactionManager {

    public RoleTransactionManager(EntityManagerFactory emf) {
        super(emf);
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        super.doBegin(transaction, definition);
        String role = definition.isReadOnly() ? "normal_user" : "admin";
        new JdbcTemplate(getDataSource()).execute("SET LOCAL ROLE " + role);
    }

    @Override
    public void afterPropertiesSet() {
        super.afterPropertiesSet();
        if (getDataSource() == null) {
            throw new IllegalStateException("DataSource não encontrado: impossível trocar a role do banco");
        }
    }
}
