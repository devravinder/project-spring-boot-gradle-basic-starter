plugins {
    id("java")
    alias(libs.plugins.jacoco)
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.spotless) // for code quality & formatting
    alias(libs.plugins.ben.manes.versions) // to identify outdated dependencies, check for newer versions
    alias(libs.plugins.git.properties) // Produce git.properties for spring-boot-actuator

}

group = "com.learn"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {

//    implementation(libs.spring.boot.starter)
    implementation(libs.spring.boot.starter.webmvc)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testRuntimeOnly(libs.junit.platform.launcher)


//    DB
    implementation(libs.spring.boot.starter.data.jpa)
    testImplementation(libs.spring.boot.starter.data.jpa.test)
    implementation(libs.liquibase.starter) // starter is available in spring boot 4.x
    runtimeOnly(libs.h2)
    runtimeOnly(libs.h2console) // h2 console is separated in spring boot 4.x

//    Docs
    implementation(libs.spring.boot.starter.openapi)

//    Utilities

    implementation(libs.spring.boot.starter.validation)

    compileOnly(libs.spring.boot.configuration.processor)
    annotationProcessor(libs.spring.boot.configuration.processor)


    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    annotationProcessor(libs.lombok.mapstruct.binding)


//    Monitoring
    runtimeOnly(libs.spring.boot.starter.actuator)// should available at compile time...to get all APIs


}


spotless {
    java {
        // order matters -> sequential order
        target("src/**/*.java")
        cleanthat() // modifies code logic (not just formatting). be careful
        removeUnusedImports()
        importOrder()
        formatAnnotations()
        googleJavaFormat()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.named("compileJava") {
    dependsOn("spotlessApply")
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        showExceptions = true
        showCauses = true
        showStackTraces = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
//        xml.required = true
        html.required = true
    }
    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(
                    "**/StarterApp.class",
                    "**/dto/**",
                    "**/entity/**",
                    "**/mapper/*Impl.class",
                    "**/config/**"
                )
            }
        })
    )
}

tasks.register("jacocoReportPath") {
    dependsOn(tasks.jacocoTestReport)
    doLast {
        val reportFile = tasks.jacocoTestReport.get().reports.html.outputLocation.get().asFile.resolve("index.html")
        logger.lifecycle("\n📊 JaCoCo Coverage Report: file:///${reportFile.absolutePath.replace("\\", "/")}\n")
    }
}

tasks.withType<JacocoReport> {
    finalizedBy("jacocoReportPath")
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)
    violationRules {
        rule {
            limit {
                minimum = "0.75".toBigDecimal()
//                minimum = "0.75".toBigDecimal()
                // now ./gradlew build won't pass un till the criteria is met
            }
        }
    }
    classDirectories.setFrom(tasks.jacocoTestReport.get().classDirectories)
}

tasks.named("check") {
    dependsOn(tasks.jacocoTestCoverageVerification)
}
