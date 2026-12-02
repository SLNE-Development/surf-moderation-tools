import dev.slne.surf.api.gradle.util.registerRequired
import dev.slne.surf.api.gradle.util.withSurfApiBukkit

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin")
}

group = "dev.slne.surf.moderation.tools"
version = findProperty("version") as String


dependencies {
    // Bitmap API (dev.slne.surf.core.api.bitmap) comes with surf-core-api-common.
    compileOnly(libs.surf.core.api.paper)
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.moderation.tools.PaperMain")
    foliaSupported(true)
    generateLibraryLoader(false)

    withSurfRedis()

    authors.addAll("MikeyLLP", "Timonso", "red")

    serverDependencies {
        registerRequired("surf-core-paper")
    }

    runServer {
        withSurfApiBukkit()
    }
}
