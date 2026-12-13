package com.simap.prestamos;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
class ArquitecturaHexagonalTest {
  private final JavaClasses clases=new ClassFileImporter().importPackages("com.simap.prestamos");
  @Test void dominioNoDependeDeInfraestructuraNiFrameworks(){
    noClasses().that().resideInAPackage("..domain..")
      .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..","..application..","org.springframework..","jakarta.persistence..")
      .check(clases);
  }
  @Test void aplicacionNoDependeDeInfraestructuraNiFrameworks(){
    noClasses().that().resideInAPackage("..application..")
      .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..","org.springframework..","jakarta.persistence..")
      .check(clases);
  }
  @Test void restNoDependeDePersistenciaConcreta(){
    noClasses().that().resideInAPackage("..adapters.in.rest..")
      .should().dependOnClassesThat().resideInAnyPackage("..adapters.out.persistence..")
      .check(clases);
  }
}
