package pe.edu.ulima.creatiflow;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Reglas de arquitectura como pruebas ejecutables (igual que en el repositorio de referencia).
 * Si alguien rompe el diseño, el build falla. Pruébalo: pon @Entity en Project o importa Client desde projects.
 */
@AnalyzeClasses(packages = "pe.edu.ulima.creatiflow", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** El dominio es Java puro: sin JPA y sin Spring. */
    @ArchTest
    static final ArchRule domainIsPure = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.springframework..");

    /** El dominio no conoce las capas que lo rodean. */
    @ArchTest
    static final ArchRule domainDoesNotDependOnOuterLayers = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..infrastructure..", "..interfaces..");

    /** Solo los adaptadores de repositorio tocan las entidades JPA. */
    @ArchTest
    static final ArchRule persistenceModelStaysInInfrastructure = noClasses()
            .that().resideOutsideOfPackages("..infrastructure..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.persistence.jpa.entities..");

    /** shared no tiene palabras de negocio: no conoce ningún contexto. */
    @ArchTest
    static final ArchRule sharedDoesNotKnowBusinessContexts = noClasses()
            .that().resideInAPackage("..creatiflow.shared..")
            .should().dependOnClassesThat().resideInAnyPackage("..creatiflow.iam..", "..creatiflow.crm..", "..creatiflow.projects..");

    /** crm y projects no conocen iam: reciben el id del usuario ya autenticado (AuthenticatedRequest). */
    @ArchTest
    static final ArchRule businessContextsDoNotKnowIam = noClasses()
            .that().resideInAnyPackage("..creatiflow.crm..", "..creatiflow.projects..")
            .should().dependOnClassesThat().resideInAPackage("..creatiflow.iam..");

    /** crm (upstream) no sabe que projects (downstream) existe. */
    @ArchTest
    static final ArchRule crmDoesNotKnowProjects = noClasses()
            .that().resideInAPackage("..creatiflow.crm..")
            .should().dependOnClassesThat().resideInAPackage("..creatiflow.projects..");

    /** projects solo habla con crm por su fachada (ACL), y solo desde ExternalCrmService. */
    @ArchTest
    static final ArchRule onlyTheAclTalksToCrm = noClasses()
            .that().resideInAPackage("..creatiflow.projects..")
            .and().resideOutsideOfPackage("..projects.application.internal.outboundservices.acl..")
            .should().dependOnClassesThat().resideInAPackage("..creatiflow.crm..");

    /** Y aun la ACL solo usa la fachada publicada de crm, nunca su dominio. */
    @ArchTest
    static final ArchRule projectsOnlyUseCrmFacade = noClasses()
            .that().resideInAPackage("..creatiflow.projects..")
            .should().dependOnClassesThat().resideInAnyPackage("..crm.domain..", "..crm.application..", "..crm.infrastructure..", "..crm.interfaces.rest..");
}
