package com.minimes.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import org.springframework.web.bind.annotation.RestController;

/** 코드 아키텍처 문서의 계층 규칙 검사 */
@AnalyzeClasses(packages = "com.minimes", importOptions = ImportOption.DoNotIncludeTests.class)
class LayerArchitectureTest {

    @ArchTest
    static final ArchRule DTO_는_controller_와_service_만_참조한다 = classes()
            .that()
            .resideInAPackage("..dto..")
            .should()
            .onlyHaveDependentClassesThat()
            .resideInAnyPackage("..controller..", "..service..", "..dto..");

    @ArchTest
    static final ArchRule repository_는_service_만_호출한다 = classes()
            .that()
            .resideInAPackage("..repository..")
            .should()
            .onlyHaveDependentClassesThat()
            .resideInAnyPackage("..service..", "..repository..");

    @ArchTest
    static final ArchRule controller_는_repository_를_호출하지_않는다 = noClasses()
            .that()
            .resideInAPackage("..controller..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..repository..");

    @ArchTest
    static final ArchRule domain_은_service_와_repository_를_모른다 = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..service..", "..repository..", "..controller..");

    @ArchTest
    static final ArchRule service_끼리는_호출하지_않는다 = noClasses()
            .that()
            .resideInAPackage("..service..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..service..");

    @ArchTest
    static final ArchRule service_는_웹_타입을_쓰지_않는다 = noClasses()
            .that()
            .resideInAnyPackage("..service..", "..domain..", "..repository..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework.web..", "jakarta.servlet..");

    @ArchTest
    static final ArchRule controller_패키지에는_Controller_만_둔다 = classes()
            .that()
            .resideInAPackage("..controller..")
            .should()
            .haveSimpleNameEndingWith("Controller")
            .andShould()
            .beAnnotatedWith(RestController.class);

    @ArchTest
    static final ArchRule 엔티티는_domain_패키지에_두고_Entity_로_끝낸다 = classes()
            .that()
            .areAnnotatedWith(Entity.class)
            .should()
            .resideInAPackage("..domain..")
            .andShould()
            .haveSimpleNameEndingWith("Entity");

    @ArchTest
    static final ArchRule domain_패키지의_enum_은_Enum_으로_끝낸다 = classes()
            .that()
            .resideInAPackage("..domain..")
            .and()
            .areEnums()
            .should()
            .haveSimpleNameEndingWith("Enum");

    @ArchTest
    static final ArchRule Impl_접미사를_쓰지_않는다 = noClasses().should().haveSimpleNameEndingWith("Impl");

    @ArchTest
    static final ArchRule controller_는_service_를_하나만_주입받는다 = classes()
            .that()
            .resideInAPackage("..controller..")
            .should(new ArchCondition<>("service 타입 필드가 하나") {
                @Override
                public void check(JavaClass controller, ConditionEvents events) {
                    long services = controller.getFields().stream()
                            .filter(field -> field.getRawType().getPackageName().contains(".service"))
                            .count();
                    events.add(new SimpleConditionEvent(
                            controller, services == 1, controller.getSimpleName() + " 의 service 필드 " + services + "개"));
                }
            });
}
