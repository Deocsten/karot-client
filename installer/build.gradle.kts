plugins {
    java
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

group = "dev.karot"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.code.gson:gson:2.10.1")
}

// The installer bundles the client jar. Build the client first, then:
//   gradle -p installer shadowJar -PclientJar=../build/libs/KarotClient-1.0.0.jar
val clientJar = providers.gradleProperty("clientJar")
tasks.processResources {
    if (clientJar.isPresent) {
        from(file(clientJar.get())) {
            rename { "karot-client.bin" } // not ".jar": Shadow would unpack it
        }
    }
}

tasks.shadowJar {
    archiveBaseName.set("KarotInstaller")
    archiveClassifier.set("")
    manifest.attributes["Main-Class"] = "dev.karot.installer.Installer"
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}
