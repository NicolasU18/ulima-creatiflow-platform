package pe.edu.ulima.creatiflow.projects.domain;

import org.junit.jupiter.api.Test;
import pe.edu.ulima.creatiflow.projects.domain.model.aggregates.Project;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ClientId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.FreelancerId;
import pe.edu.ulima.creatiflow.projects.domain.model.valueobjects.ProjectStatus;
import pe.edu.ulima.creatiflow.shared.domain.exceptions.InvalidFieldsException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** HU-12: reglas del cambio de estado, sin base de datos. */
class ProjectStatusTest {

    private static Project projectIn(ProjectStatus estado) {
        return Project.restore(7L, new FreelancerId(1L), new ClientId(2L), "Identidad visual", "",
                LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 30), estado);
    }

    @Test
    void statusMovesForwardOneStep() {
        var project = projectIn(ProjectStatus.PENDIENTE);

        project.changeStatus(ProjectStatus.EN_CURSO, 0);
        project.changeStatus(ProjectStatus.FINALIZADO, 0);

        assertThat(project.getEstado()).isEqualTo(ProjectStatus.FINALIZADO);
    }

    @Test
    void cannotSkipOrGoBack() {
        assertThatThrownBy(() -> projectIn(ProjectStatus.PENDIENTE).changeStatus(ProjectStatus.FINALIZADO, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No se puede pasar de Pendiente a Finalizado.");
        assertThatThrownBy(() -> projectIn(ProjectStatus.FINALIZADO).changeStatus(ProjectStatus.EN_CURSO, 0))
                .hasMessage("No se puede pasar de Finalizado a En curso.");
    }

    @Test
    void cannotFinishWithPendingDeliverables() {
        var project = projectIn(ProjectStatus.EN_CURSO);

        assertThatThrownBy(() -> project.changeStatus(ProjectStatus.FINALIZADO, 2))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No se puede finalizar: el proyecto tiene 2 entregable(s) pendiente(s).");
        assertThat(project.getEstado()).isEqualTo(ProjectStatus.EN_CURSO);
    }

    @Test
    void onlyCatalogStatusesAreAccepted() {
        assertThat(ProjectStatus.fromCatalog("EN_CURSO")).isEqualTo(ProjectStatus.EN_CURSO);
        assertThatThrownBy(() -> ProjectStatus.fromCatalog("CANCELADO"))
                .isInstanceOfSatisfying(InvalidFieldsException.class, ex -> assertThat(ex.getErrors())
                        .containsEntry("estado", "El estado debe ser Pendiente, En curso o Finalizado."));
    }
}
