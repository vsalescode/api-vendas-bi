package vsalescode.api_vendas_bi;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import vsalescode.api_vendas_bi.infrastructure.entity.VendasMensal;
import vsalescode.api_vendas_bi.service.DashboardService;

@SpringBootTest
@Testcontainers
class ApiVendasBiApplicationTests {

	@Container
	@ServiceConnection
	static final PostgreSQLContainer POSTGRESQL = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));

	@Autowired
	private DashboardService dashboardService;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void consolidadoMensalTemUmaLinhaPorMesComOsTotaisDasVendas() {
		List<VendasMensal> meses = dashboardService.listarMensal();

		Map<String, Object> esperado = jdbc.queryForMap("""
				select count(distinct date_trunc('month', data)) as meses,
				       count(*) as vendas,
				       sum(valor_total) as faturamento
				from vendas
				""");

		assertThat(meses).hasSize(((Number) esperado.get("meses")).intValue());
		assertThat(meses.stream().mapToLong(VendasMensal::getTotalVendas).sum())
				.isEqualTo(((Number) esperado.get("vendas")).longValue());
		assertThat(meses.stream().map(VendasMensal::getTotalFaturamento).reduce(java.math.BigDecimal.ZERO,
				java.math.BigDecimal::add))
				.isEqualByComparingTo(esperado.get("faturamento").toString());
		assertThat(meses).extracting(mes -> mes.getAno() * 100 + mes.getMes()).doesNotHaveDuplicates();
	}

}
