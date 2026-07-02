plugins {
	kotlin("jvm") version "1.9.25"
	kotlin("plugin.spring") version "1.9.25"
	id("org.springframework.boot") version "3.5.14"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.ilkwon"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

extra["springAiVersion"] = "1.1.4" // 제인 안정적인 버전

dependencyManagement {
	imports {
		mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
	}
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	runtimeOnly("com.mysql:mysql-connector-j")
	runtimeOnly ("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	implementation ("org.springframework.ai:spring-ai-starter-model-anthropic")
	implementation ("org.springframework.ai:spring-ai-starter-model-google-genai")
	implementation ("org.springframework.ai:spring-ai-starter-model-google-genai-embedding")
	implementation("org.springframework.boot:spring-boot-starter-jdbc")
	implementation("org.springframework.ai:spring-ai-starter-mcp-server")
	implementation("org.springframework.ai:spring-ai-starter-mcp-server-webmvc")
	implementation("com.github.jsqlparser:jsqlparser:4.9")
	implementation("org.springframework.ai:spring-ai-starter-vector-store-pgvector")
	implementation("org.springframework.ai:spring-ai-advisors-vector-store")
	implementation("io.github.oshai:kotlin-logging-jvm:5.1.1")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}


tasks.withType<Test> {
	useJUnitPlatform()
	systemProperty("spring.profiles.active", "local")
}
tasks.bootRun {
	systemProperty("spring.profiles.active", "local")
}