import dev.slne.surf.api.gradle.util.withSurfApiBukkit

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin")
}

group = "dev.slne.surf.moderation.tools"
version = findProperty("version") as String

// surf-api's withCore…() adds surf-core-api-* as "+"; pin the restructured 3.0 API.
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "dev.slne.surf.core" && requested.name.startsWith("surf-core-api-")) {
            useVersion("3.0.0")
            because("surf-core 3.0.0 restructured the API (dev.slne.surf.core.api.*)")
        }
    }
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.moderation.tools.PaperMain")
    foliaSupported(true)
    generateLibraryLoader(false)

    // Bitmap API (dev.slne.surf.core.api.bitmap); registers surf-core-paper as required dependency.
    withCorePaper()
    withSurfRedis()

    authors.addAll("MikeyLLP", "Timonso", "red")

    runServer {
        withSurfApiBukkit()
    }
}
