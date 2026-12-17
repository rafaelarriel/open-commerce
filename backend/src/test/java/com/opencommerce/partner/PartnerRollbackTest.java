package com.opencommerce.partner;

import com.opencommerce.partner.services.PartnerService;
import com.opencommerce.partner.dto.PartnerRequest;
import com.opencommerce.partner.entities.Partner;

import java.util.Set;
import com.opencommerce.contact.ContactApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PartnerRollbackTest {
    @Autowired PartnerService partners;
    @Autowired JdbcTemplate jdbc;

    @Test void rollsBackContactWhenPartnerInsertFails() {
        int before = jdbc.queryForObject("select count(*) from contacts", Integer.class);
        var request = new PartnerRequest("x".repeat(256), null, Partner.PersonType.INDIVIDUAL,
                Set.of(Partner.Kind.BUYER), null, new ContactApi.Input("rollback@example.com", null));
        assertThatThrownBy(() -> partners.create(request)).isInstanceOf(RuntimeException.class);
        assertThat(jdbc.queryForObject("select count(*) from contacts", Integer.class)).isEqualTo(before);
    }
}
