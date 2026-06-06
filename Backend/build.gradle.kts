plugins {
    java
    id("org.springframework.boot") version "4.0.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.sonarqube") version "7.3.1.8318"
    id("jacoco")
}

val mapstructVersion = "1.5.5.Final" // MapStruct version
val minIOVersion = "8.6.0" // MinIO version
val testContainersVersion = "1.21.3" // TestContainers version
val swaggerOpenAPIVersion = "2.8.5" // Swagger OpenAPI version
val slugifyVersion = "3.0.7" // Slugify version
val zxingVersion = "3.5.4" // Zxing version
val dotEnvVersion ="5.1.0" // DotEnv version

group = "br.com.maranatha"
version = "1.0.0"
description = "Api do site da igreja Batista-Maranatha"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // SPRING BOOT, SECURITY, WebClient, FLYWAY, HIBERNATE, MAPSTRUCT (Core), MinIO, TestContainers, Swagger, Slugify, Zxing
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springframework.boot:spring-boot-starter-webclient")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${swaggerOpenAPIVersion}")
    implementation("org.mapstruct:mapstruct:${mapstructVersion}")
    implementation("io.minio:minio:${minIOVersion}")
    implementation("com.github.slugify:slugify:${slugifyVersion}")
    implementation("com.google.zxing:core:${zxingVersion}")
    implementation("com.google.zxing:javase:${zxingVersion}")
    implementation(platform("me.paulschwarz:spring-dotenv-bom:${dotEnvVersion}"))

    // Dev Tools, DotEnv
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    developmentOnly("me.paulschwarz:springboot4-dotenv:${dotEnvVersion}")

    // Driver Postgres
    runtimeOnly("org.postgresql:postgresql")

    // Annotation Processor (mapstruct)
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")

    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation(platform("org.testcontainers:testcontainers-bom:${testContainersVersion}"))
    testImplementation("org.testcontainers:testcontainers")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:minio")
    testImplementation("org.testcontainers:jdbc")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

val exclusionList = listOf(
    "**/adapter/out/persistence/**",
    "**/adapter/out/storage/**",
    "**/adapter/out/security/**",
    "**/application/port/**",
    "**/application/**/dto/**",
    "**/application/mapper/**",
    "**/domain/model/**",
    "**/infrastructure/**",
    "**/*Application*",
    "src/main/resources/templates/**/*.html"
)

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(exclusionList)
            }
        })
    )
}

jacoco {
    toolVersion = "0.8.13"
}

tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)

    classDirectories.setFrom(
        files(classDirectories.files.map {
            fileTree(it) {
                exclude(exclusionList)
            }
        })
    )

    violationRules {
        rule {
            limit {
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.named<Jar>("jar") {
     enabled = false
}

sonarqube {
    properties {
        property("sonar.coverage.exclusions", exclusionList.joinToString(","))
        property("sonar.exclusions", "**/*.html")
    }
}