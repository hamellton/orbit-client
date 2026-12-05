plugins { application }

dependencies {
    implementation(project(":game"))
    implementation(project(":bot"))
    implementation(project(":sniffer"))
    implementation(libs.flatlaf)
    implementation(libs.logback.classic)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

application {
    mainClass.set("orbit.app.OrbitMain")
    applicationName = "orbit"
    // the sniffer jar has its own logback.xml; the app's configuration (with secret masking) wins
    // Java2D's Metal pipeline (JDK 21, macOS) leaks graphics memory drawing the map: about 300 MB a minute,
    // never freed, until the Mac runs out of memory; OpenGL holds steady
    applicationDefaultJvmArgs = listOf("-Dlogback.configurationFile=orbit/app/logback-app.xml",
            "-Dsun.java2d.metal=false")
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
    standardInput = System.`in`
}

tasks.named<Test>("test") {
    // -Porbit.recordings=<dir> runs the recording checks on another set of sessions
    systemProperty("orbit.recordings", providers.gradleProperty("orbit.recordings")
        .getOrElse(rootProject.layout.projectDirectory.dir("recordings").asFile.absolutePath))
    // the manager's look and Deck's choices written by tests go to the build folder, never to local/
    systemProperty("orbit.view.file", layout.buildDirectory.file("tmp/test-ui-view.properties").get().asFile.absolutePath)
    // the account view's settings (the light mode among them) written by tests go to the build folder too
    systemProperty("orbit.ui.file", layout.buildDirectory.file("tmp/test-ui.properties").get().asFile.absolutePath)
    // the accounts' factions written by tests go to the build folder, never to local/
    systemProperty("orbit.factions.file", layout.buildDirectory.file("tmp/test-factions.properties").get().asFile.absolutePath)
}
