plugins {
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.zxing:core:3.6.0")

    testImplementation("org.junit.jupiter:junit-jupiter:5.14.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "dev.jeka.demo.qrcode.QrCode"
}

tasks.withType<JavaCompile> {
    options.release = 21
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

// A single JAR, runnable with 'java -jar'
tasks.jar {
    manifest {
        attributes("Main-Class" to application.mainClass)
    }
    from(configurations.runtimeClasspath.map { classpath -> classpath.map { zipTree(it) } })
    exclude("META-INF/maven/**")
}
