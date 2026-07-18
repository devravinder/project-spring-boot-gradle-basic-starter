buildscript {
    dependencies {
        classpath(files("libs/gradle-pre-commit-git-hooks-2.1.20.jar"))
//        for plugin : org.danilopianini.gradle-pre-commit-git-hooks ( load from local jar file )
    }
}

apply(plugin = "org.danilopianini.gradle-pre-commit-git-hooks")

rootProject.name = "project-spring-boot-gradle-basic-starter"

configure<org.danilopianini.gradle.git.hooks.GitHooksExtension> {
    preCommit {
        tasks("spotlessCheck", "jacocoTestCoverageVerification")
    }
    commitMsg {
        conventionalCommits()
    }
    createHooks(overwriteExisting = true)
}