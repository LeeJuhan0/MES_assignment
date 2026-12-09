package com.minimes.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.minimes.core.domain.AggregateRoot;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaParameterizedType;
import com.tngtech.archunit.core.domain.JavaType;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import java.util.Set;
import org.springframework.data.repository.CrudRepository;

/** 애그리거트 루트 규칙 검사, 자식은 루트를 통해서만 저장 */
@AnalyzeClasses(packages = "com.minimes", importOptions = ImportOption.DoNotIncludeTests.class)
class AggregateRulesTest {

    private static final Set<String> STOCK_RECORD_REPOSITORIES =
            Set.of("StockHistoryRepository", "MaterialLotRepository");

    @ArchTest
    static final ArchRule 쓰기_리포지토리는_애그리거트_루트에만_둔다 =
            classes().that().areAssignableTo(CrudRepository.class).should(manageOnlyAggregateRoots());

    @ArchTest
    static final ArchRule 엔티티에_public_세터를_두지_않는다 = noMethods()
            .that()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(Entity.class)
            .and()
            .haveNameStartingWith("set")
            .should()
            .bePublic()
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 재고_쓰기는_StockLedger_만_한다 = noClasses()
            .that()
            .doNotHaveSimpleName("StockLedger")
            .and()
            .doNotHaveSimpleName("StockRepository")
            .should()
            .callMethodWhere(new DescribedPredicate<JavaMethodCall>("재고 쓰기 메서드") {
                @Override
                public boolean test(JavaMethodCall call) {
                    String owner = call.getTargetOwner().getSimpleName();
                    String name = call.getName();
                    boolean changesStock = owner.equals("StockRepository")
                            && (name.startsWith("increase") || name.startsWith("decrease"));
                    boolean savesRecord = STOCK_RECORD_REPOSITORIES.contains(owner)
                            && (name.startsWith("save") || name.startsWith("delete"));
                    return changesStock || savesRecord;
                }
            });

    private static ArchCondition<JavaClass> manageOnlyAggregateRoots() {
        return new ArchCondition<>("애그리거트 루트만 관리한다") {
            @Override
            public void check(JavaClass repository, ConditionEvents events) {
                for (JavaType type : repository.getInterfaces()) {
                    if (!(type instanceof JavaParameterizedType parameterized)) {
                        continue;
                    }
                    JavaClass entity =
                            parameterized.getActualTypeArguments().get(0).toErasure();
                    if (!entity.isAnnotatedWith(AggregateRoot.class)) {
                        events.add(SimpleConditionEvent.violated(
                                repository,
                                repository.getSimpleName() + " 가 루트가 아닌 " + entity.getSimpleName() + " 를 저장할 수 있다"));
                    }
                }
            }
        };
    }
}
