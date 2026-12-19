package org.dromara.system.domain.bo;

import jakarta.validation.Validation;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SysClientBoTest {

    @Test
    void onlyPasswordGrantIsValidForCreateAndUpdate() {
        try (var factory = Validation.byDefaultProvider().configure()
            .messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
            var validator = factory.getValidator();
            var client = new SysClientBo();
            client.setId(1L);
            client.setClientKey("test");
            client.setClientSecret("test");
            for (var group : List.of(AddGroup.class, EditGroup.class)) {
                client.setGrantTypeList(List.of("password"));
                assertTrue(validator.validate(client, group).isEmpty());
                for (String grant : List.of("social", "xcx", "email", "sms")) {
                    client.setGrantTypeList(List.of(grant));
                    assertFalse(validator.validate(client, group).isEmpty(), grant);
                }
                client.setGrantTypeList(List.of("password", "sms"));
                assertFalse(validator.validate(client, group).isEmpty());
                client.setGrantTypeList(List.of());
                assertFalse(validator.validate(client, group).isEmpty());
            }
        }
    }
}
