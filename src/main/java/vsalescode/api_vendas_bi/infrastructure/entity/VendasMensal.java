package vsalescode.api_vendas_bi.infrastructure.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import java.math.BigDecimal;

/**
 * Leitura da view vw_vendas_mensal, criada pelo schema.sql.
 *
 * O @Subselect impede que o Hibernate crie uma tabela com o nome da view no ddl-auto,
 * e o @Synchronize avisa que o resultado depende da tabela de vendas.
 */
@Entity
@Immutable
@Subselect("select * from vw_vendas_mensal")
@Synchronize("vendas")
@Getter
public class VendasMensal {

    @Id
    private Long idVenda;

    private Integer ano;
    private Integer mes;
    private Long totalVendas;
    private Long totalQuantidade;
    private BigDecimal totalFaturamento;
}
