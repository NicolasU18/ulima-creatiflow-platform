package pe.edu.ulima.creatiflow.projects.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatus;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatusFilter;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectTest {

    private static final FreelancerId OWNER = new FreelancerId(1L);
    private static final LocalDate OCT_12 = LocalDate.of(2026, 10, 12);
    private static final LocalDate OCT_30 = LocalDate.of(2026, 10, 30);

    @Test
    void newProjectStartsPending() {
        var project = Project.create(OWNER, 5L, "Identidad visual", null, OCT_12, OCT_30);

        assertThat(project.getEstado()).isEqualTo(ProjectStatus.PENDIENTE);
        assertThat(project.getClientId().value()).isEqualTo(5L);
        assertThat(project.getDescripcion()).isEmpty();
    }

    @Test
    void endBeforeStartIsRejected() {
        assertThatThrownBy(() -> Project.create(OWNER, 5L, "Identidad visual", "", OCT_30, OCT_12))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("fechaFin", "La fecha de fin no puede ser anterior a la de inicio."));
    }

    @Test
    void sameStartAndEndIsAllowed() {
        assertThat(Project.create(OWNER, 5L, "Express", "", OCT_30, OCT_30).getFechaFin()).isEqualTo(OCT_30);
    }

    @Test
    void requiredFieldsAreReportedTogether() {
        assertThatThrownBy(() -> Project.create(OWNER, null, " ", "", null, null))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("nombre", "El nombre es obligatorio.")
                        .containsEntry("clienteId", "El cliente es obligatorio.")
                        .containsEntry("fechaInicio", "La fecha de inicio es obligatoria.")
                        .containsEntry("fechaFin", "La fecha estimada de fin es obligatoria."));
    }

    @Test
    void statusFilterAcceptsOnlyTheCatalog() {
        assertThat(new ProjectStatusFilter(null).accepts(ProjectStatus.FINALIZADO)).isTrue();
        assertThat(new ProjectStatusFilter("EN_CURSO").accepts(ProjectStatus.EN_CURSO)).isTrue();
        assertThat(new ProjectStatusFilter("EN_CURSO").accepts(ProjectStatus.PENDIENTE)).isFalse();
        assertThatThrownBy(() -> new ProjectStatusFilter("CANCELADO"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El estado indicado no es válido.");
    }
}
