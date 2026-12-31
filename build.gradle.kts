plugins {
    java
    id("org.teavm") version "0.16.0-SNAPSHOT"
}

repositories {
    mavenLocal()
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// Logisim-evolution derlenmis siniflari + kaynaklari
val logisimClasses = file("./logisim-evolution-5.1.0/build/classes/java/main")
val logisimResources = file("./logisim-evolution-5.1.0/src/main/resources")

// TeaVM'in JDK-kayiplerinde olmayan AWT/Swing/prefs/concurrent siniflarini veren ilk hali hazirligi.
// --release 8 ile derlenir (JDK 21 modül kuralı java.awt paketini yasaklar).
val compileJdkStubs = tasks.register<JavaCompile>("compileJdkStubs") {
    source = fileTree("src/stub/java")
    include("**/*.java")
    classpath = files()
    options.release.set(8)
    options.compilerArgs.add("-Xlint:-options")
    destinationDirectory.set(layout.buildDirectory.dir("classes/jdk-stubs"))
}

val stubClassesProvider = layout.buildDirectory.dir("classes/jdk-stubs")

// Logisim'in agir GUI statik-init ormanini kesen shim seti (Builtin/IconsUtil/BoardList/FpgaBoards).
// Logisim siniflarindan ONCE gelir; TeaVM ayni FQN'lu sinifi buradan cozer.
val compileLogisimShims = tasks.register<JavaCompile>("compileLogisimShims") {
    source = fileTree("src/shim/java")
    include("**/*.java")
    dependsOn(compileJdkStubs)
    classpath = files(
        stubClassesProvider,
        logisimClasses,
    )
    options.release.set(8)
    options.compilerArgs.add("-Xlint:-options")
    destinationDirectory.set(layout.buildDirectory.dir("classes/logisim-shims"))
}

val shimClassesProvider = layout.buildDirectory.dir("classes/logisim-shims")

// TeaVM duplicate-FQN cozumunden emin olmak icin Logisim classpath'inden shim'lenen siniflari
// fiziksel olarak cikarilmis bir kopya hazirlanir (shadowed siniflarin TEK saglayan kaynagi shim'dir).
val shadowedClasses = listOf(
    "com/cburch/logisim/std/Builtin",
    "com/cburch/logisim/util/IconsUtil",
    "com/cburch/logisim/fpga/settings/BoardList",
    "com/cburch/logisim/prefs/FpgaBoards",
    "com/cburch/logisim/soc/data/SocSimulationManager",
    "com/cburch/logisim/file/LogisimFile\$AutosaveThread",
    "com/cburch/logisim/util/LocaleManager",
)

val prepareLogisimCore = tasks.register<Sync>("prepareLogisimCore") {
    from(logisimClasses)
    into(layout.buildDirectory.dir("classes/logisim-core-filtered"))
    exclude(shadowedClasses.map { "$it.class" })
    exclude(shadowedClasses.map { "$it\$.class" })
    exclude(shadowedClasses.map { "$it\$*.class" })
}

val logisimCoreProvider = layout.buildDirectory.dir("classes/logisim-core-filtered")

dependencies {
    // JVM derlemesi icin Logisim siniflari (compileOnly: TeaVM classpath'ine SIZMAZ)
    compileOnly(files(logisimClasses))

    // TeaVM derlemesi icin: jdk-stubs, filtrelenmis Logisim cekirdegi, kaynaklar, shims (sonda)
    teavm(files(stubClassesProvider))
    teavm(files(logisimCoreProvider))
    teavm(files(logisimResources))
    teavm(files(shimClassesProvider))

    // TeaVM JS export anotasyonu
    implementation("org.teavm:teavm-jso-apis:0.16.0-SNAPSHOT")

    // Logisim'in derleme bagimliliklari (reachable yol icin; runtime'a konmaz)
    implementation("org.slf4j:slf4j-api:2.0.20")
    teavm("org.slf4j:slf4j-api:2.0.20")
    // TeaVM'in slf4j köprüsü: LoggerFactory cagrilarini JS konsoluna yönlendirir
    teavm("org.teavm:teavm-extras-slf4j:0.16.0-SNAPSHOT")
}

teavm {
    js {
        mainClass = "logisimweb.LogisimCore"
        // OLÇÜM NOTU: BALANCED (varsayılan) en küçük çıktıyı verir.
        //   BALANCED  : 684.917 B ham / 229.680 B gzip
        //   AGGRESSIVE: 1.001.442 B ham / 295.033 B gzip  (daha büyük!)
        optimization = org.teavm.gradle.api.OptimizationLevel.BALANCED
    }
    wasmGC {
        mainClass = "logisimweb.LogisimCore"
    }
}

// Tüm TeaVM görevleri stub+shim+filter hazirliğina bağli kalsin
tasks.withType<org.teavm.gradle.tasks.TeaVMTask>().configureEach {
    dependsOn(compileJdkStubs, compileLogisimShims, prepareLogisimCore)
}

// compileJava'ya da sipariş garantisi (Gradle implicit-dependency uyarısı için)
tasks.named<JavaCompile>("compileJava") {
    dependsOn(compileJdkStubs, compileLogisimShims, prepareLogisimCore)
}

// JVM'de ayni mantigi dogrulamak icin calistirilabilir gorev: gercek logisim siniflari ACIK secilir.
tasks.register<JavaExec>("runJava") {
    group = "verification"
    dependsOn(compileJdkStubs)
    classpath = sourceSets.main.get().runtimeClasspath + files(logisimClasses) + files(logisimResources)
    mainClass.set("logisimweb.LogisimCore")
}

// Tesekkür: teavm classpath'inde gercekte ne var
tasks.register("printTeavmClasspath") {
    dependsOn(compileJdkStubs, compileLogisimShims)
    doLast {
        configurations.getByName("teavm").forEach {
            println("teavm-cp: " + it.absolutePath)
        }
    }
}