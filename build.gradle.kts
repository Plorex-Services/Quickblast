import it.bitrule.plorex.script.ASpotlessPlugin
import it.bitrule.plorex.script.CommonPlugin
import it.bitrule.plorex.script.PublishPlugin

plugins {
    id("java")
    id("maven-publish")
    alias(libs.plugins.shadow)
}

group = "it.bitrule.plorex"
// TODO: Revision = Year.Month:Day.ReleaseNumber
version = findProperty("release") as String? ?: "UNSTABLE"

subprojects {
    version = rootProject.version

    apply<ASpotlessPlugin>()
    apply<PublishPlugin>()
    apply<CommonPlugin>()
    apply(plugin = "java")

    repositories {
        mavenLocal()
        maven("https://repo.unnamed.team/repository/unnamed-public/")
    }

    dependencies {
        implementation(rootProject.libs.annotations.get())
        implementation(rootProject.libs.lombok.get())
        implementation("team.unnamed:inject:2.0.0")

        compileOnly(rootProject.libs.miwiklark.get())
        compileOnly(rootProject.libs.fenixEntities.get())
        compileOnly(rootProject.libs.plorexCrates.get())
        compileOnly(rootProject.libs.factionsApi.get())
        compileOnly(rootProject.libs.chorpi.get())

        compileOnly(rootProject.libs.stray.common.get())
        compileOnly(rootProject.libs.stray.server.get())

        compileOnly(files("lib/nukkit-MOT-0.0.4.jar"))

        annotationProcessor(rootProject.libs.lombok.get())
    }

    tasks {
        named("build") {
            dependsOn(named("spotlessApply"))
        }
    }
}