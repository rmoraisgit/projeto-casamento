package br.com.casamento;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Trava as fronteiras da arquitetura hexagonal. Sem isto, as regras existem apenas
 * como convenção e o próximo commit pode furá-las sem que nada acuse.
 *
 * <p>Limitação conhecida: o ArchUnit analisa bytecode, então um {@code import} não utilizado
 * não é detectado — só o uso efetivo do tipo deixa rastro no {@code .class}. Na prática isso
 * basta, porque um import ocioso não cria acoplamento real.
 */
class ArquiteturaHexagonalTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importarClassesDeProducao() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("br.com.casamento");
    }

    @Test
    @DisplayName("domain e application não dependem de nenhum framework")
    void nucleoLivreDeFramework() {
        noClasses()
                .that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "com.fasterxml..")
                .check(classes);
    }

    @Test
    @DisplayName("domain não conhece application nem infrastructure")
    void dominioNaoDependeDasCamadasExternas() {
        noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..application..", "..infrastructure..")
                .check(classes);
    }

    @Test
    @DisplayName("application não conhece infrastructure")
    void aplicacaoNaoDependeDeInfrastructure() {
        noClasses()
                .that().resideInAPackage("..application..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure..")
                .check(classes);
    }

    @Test
    @DisplayName("UseCaseConfig é o único que referencia implementações de caso de uso")
    void apenasUseCaseConfigConheceAsImplementacoes() {
        noClasses()
                .that().resideOutsideOfPackage("..application.usecase..")
                .and().haveSimpleNameNotEndingWith("UseCaseConfig")
                .should().dependOnClassesThat()
                .haveSimpleNameEndingWith("UseCaseImpl")
                .check(classes);
    }

    @Test
    @DisplayName("toda implementação de caso de uso implementa sua porta de entrada")
    void implementacoesCumpremAPortaDeEntrada() {
        classes()
                .that().resideInAPackage("..application.usecase..")
                .and().haveSimpleNameEndingWith("UseCaseImpl")
                .should().implement(
                        com.tngtech.archunit.base.DescribedPredicate.describe(
                                "uma porta de entrada em application.port.in",
                                javaClass -> javaClass.getPackageName().equals("br.com.casamento.application.port.in")))
                .check(classes);
    }

    @Test
    @DisplayName("a persistência é acessada apenas pela porta de saída")
    void acessoAoBancoSomentePelaPorta() {
        noClasses()
                .that().resideInAnyPackage("..domain..", "..application..", "..infrastructure.web..")
                .should().dependOnClassesThat()
                .resideInAPackage("..infrastructure.persistence..")
                .check(classes);
    }
}
