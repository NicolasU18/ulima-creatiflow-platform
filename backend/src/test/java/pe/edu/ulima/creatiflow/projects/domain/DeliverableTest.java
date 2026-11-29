package pe.edu.ulima.creatiflow.projects.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ClientId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.DeliverableStatus;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatus;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliverableTest {

    private static final Project IDENTIDAD_VISUAL = Project.restore(7L, new FreelancerId(1L), new ClientId(2L),
            "Identidad visual", "", LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 30), ProjectStatus.PENDIENTE);

    @Test
    void newDeliverableStartsPendingInsideItsProject() {
        var deliverable = IDENTIDAD_VISUAL.registerDeliverable("Manual de marca", LocalDate.of(2026, 10, 30));

        assertThat(deliverable.getEstado()).isEqualTo(DeliverableStatus.PENDIENTE);
        assertThat(deliverable.getProjectId().value()).isEqualTo(7L);
        assertThat(deliverable.isPending()).isTrue();
    }

    @Test
    void dateCannotBeBeforeTheProjectStart() {
        assertThatThrownBy(() -> IDENTIDAD_VISUAL.registerDeliverable("Manual de marca", LocalDate.of(2026, 10, 1)))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("fechaEntrega", "La fecha no puede ser anterior al inicio del proyecto."));
    }

    @Test
    void titleAndDateAreRequired() {
        assertThatThrownBy(() -> IDENTIDAD_VISUAL.registerDeliverable("", null))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("titulo", "El título es obligatorio.")
                        .containsEntry("fechaEntrega", "La fecha de entrega es obligatoria."));
    }
}
