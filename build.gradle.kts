subprojects {
    apply(plugin = "java")

    group = "orbit"
    version = "0.1.0"

    repositories { mavenCentral() }

    extensions.configure<JavaPluginExtension> {
        toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-serial"))
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // the tests check the Russian texts (the translation keys, docs/I18N.md): they run in Russian on any machine
        systemProperty("ibot.lang", "ru")
    }
}
