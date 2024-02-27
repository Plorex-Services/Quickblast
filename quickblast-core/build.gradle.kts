plugins {
    alias(libs.plugins.shadow)
    alias(libs.plugins.nukkitPluginYAML)
}

nukkit {
    main = "it.bitrule.quickblast.PluginMain"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "Quickblast"

    softDepend = listOf("PlorexCrates")
}