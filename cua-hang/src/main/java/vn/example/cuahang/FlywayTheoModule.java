package vn.example.cuahang;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.*;
@Configuration
class FlywayTheoModule {
    @Bean(initMethod = "migrate")
    Flyway flywayDonHang(DataSource ds) {
        return Flyway.configure().dataSource(ds)
            .schemas("donhang")
            .locations("classpath:db/migration/donhang")
            .load();
    }

    @Bean(initMethod = "migrate")
    Flyway flywayKho(DataSource ds) {
        return Flyway.configure().dataSource(ds)
            .schemas("kho")
            .locations("classpath:db/migration/kho")
            .load();
    }

    @Bean(initMethod = "migrate")
    Flyway flywayTichDiem(DataSource ds) {
        return Flyway.configure().dataSource(ds)
            .schemas("tichdiem")
            .locations("classpath:db/migration/tichdiem")
            .load();
    }
}
