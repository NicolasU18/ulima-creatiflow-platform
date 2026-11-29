package pe.edu.ulima.creatiflow.crm.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.crm.domain.model.aggregates.Client;
import pe.edu.ulima.creatiflow.crm.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientTest {

    private static final FreelancerId OWNER = new FreelancerId(1L);

    @Test
    void clientWithNameAndOneContactIsValid() {
        var client = Client.register(OWNER, " Estudio Luna ", null, "Contacto@EstudioLuna.pe", "", null);

        assertThat(client.getNombre()).isEqualTo("Estudio Luna");
        assertThat(client.getCorreo()).isEqualTo("contacto@estudioluna.pe");
        assertThat(client.getEmpresa()).isEmpty();
    }

    @Test
    void clientNeedsAtLeastOneContact() {
        assertThatThrownBy(() -> Client.register(OWNER, "Sin contacto", "", "", "", ""))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("contacto", "Debe ingresar al menos un medio de contacto (correo o teléfono)."));
    }

    @Test
    void phoneMustLookLikeAPhone() {
        assertThatThrownBy(() -> Client.register(OWNER, "Luna", "", "", "abc", ""))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsKey("telefono"));
    }

    @Test
    void searchIgnoresCaseAndAccents() {
        var client = Client.register(OWNER, "Café Andino", "Andes SAC", "", "987654321", "");

        assertThat(client.matchesSearch("CAFE")).isTrue();
        assertThat(client.matchesSearch("andes")).isTrue();
        assertThat(client.matchesSearch("luna")).isFalse();
        assertThat(client.matchesSearch("")).isTrue();
    }
}
