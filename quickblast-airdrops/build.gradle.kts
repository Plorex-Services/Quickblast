plugins {
    alias(libs.plugins.shadow)
    alias(libs.plugins.nukkitPluginYAML)
}

nukkit {
    main = "it.bitrule.quickblast.airdrops.PluginMain"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "QuickBlast-AirDrops"

    softDepend = listOf("PlorexCrates")
}