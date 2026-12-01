package com.minimes.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;

/** 코드 아키텍처 문서의 도메인 의존 방향 검사 */
@AnalyzeClasses(packages = "com.minimes", importOptions = ImportOption.DoNotIncludeTests.class)
class DomainDependencyTest {

    private static final String[] DOMAINS = {
        "com.minimes.master..",
        "com.minimes.inventory..",
        "com.minimes.lot..",
        "com.minimes.workorder..",
        "com.minimes.equipment..",
        "com.minimes.report..",
        "com.minimes.notification..",
        "com.minimes.assistant..",
        "com.minimes.user.."
    };

    @ArchTest
    static final ArchRule core_는_도메인을_모른다 = noClasses()
            .that()
            .resideInAPackage("com.minimes.core..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(DOMAINS);

    @ArchTest
    static final ArchRule master_는_다른_도메인에_의존하지_않는다 = noClasses()
            .that()
            .resideInAPackage("com.minimes.master..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "com.minimes.inventory..",
                    "com.minimes.lot..",
                    "com.minimes.workorder..",
                    "com.minimes.equipment..");

    @ArchTest
    static final ArchRule inventory_는_lot_과_workorder_에_의존하지_않는다 = noClasses()
            .that()
            .resideInAPackage("com.minimes.inventory..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.minimes.lot..", "com.minimes.workorder..");

    @ArchTest
    static final ArchRule lot_은_workorder_에_의존하지_않는다 = noClasses()
            .that()
            .resideInAPackage("com.minimes.lot..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.minimes.workorder..")
            .allowEmptyShould(true);

    /** 다른 도메인에서는 repository, domain, policy 만 쓰고 controller, service, dto 는 참조하지 않는다 */
    @ArchTest
    static void 다른_도메인의_내부_계층을_참조하지_않는다(JavaClasses classes) {
        for (String domain : List.of("master", "inventory", "lot", "workorder", "demo")) {
            classes()
                    .that()
                    .resideInAnyPackage(
                            "com.minimes." + domain + ".controller..",
                            "com.minimes." + domain + ".service..",
                            "com.minimes." + domain + ".dto..")
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAPackage("com.minimes." + domain + "..")
                    .allowEmptyShould(true)
                    .check(classes);
        }
    }
}
