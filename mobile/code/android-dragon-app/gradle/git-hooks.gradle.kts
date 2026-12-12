import java.io.File

private val configDirName = "config/hooks"
private val hookDirName = ".git/hooks"

val installGitHooks by tasks.registering(Copy::class) {
    println("🔧 Configuring Git hooks...")

    from(File(rootProject.projectDir, configDirName))
    into(File(rootProject.projectDir, hookDirName))
    fileMode = 0x1ED

    println("✅ installGitHooks successfully")
}

tasks.named("preBuild") {
    dependsOn(installGitHooks)
}
