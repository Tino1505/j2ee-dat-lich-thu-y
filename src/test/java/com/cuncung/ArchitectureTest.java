package com.cuncung;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
  private JavaClasses productionClasses() throws Exception {
    Path directory =
        Path.of(
            CunCungApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    return new ClassFileImporter().importPath(directory);
  }

  @Test
  void domainDoesNotDependOnApplicationOrDelivery() throws Exception {
    noClasses()
        .that()
        .resideInAPackage("..domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("..application..", "..presentation..", "..infrastructure..")
        .check(productionClasses());
  }

  @Test
  void applicationsDoNotDependOnControllers() throws Exception {
    noClasses()
        .that()
        .resideInAPackage("..application..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..presentation..")
        .check(productionClasses());
  }

  @Test
  void transactionBoundariesStayOutsideControllers() throws Exception {
    noClasses()
        .that()
        .resideInAPackage("..presentation..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("jakarta.persistence..", "org.springframework.transaction.annotation..")
        .check(productionClasses());
  }
}
