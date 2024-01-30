plugins {
    alias(libs.plugins.shadow)
    alias(libs.plugins.nukkitPluginYAML)
}

nukkit {
    main = "it.bitrule.quickblast.mysterybox.PluginMain"
    api = listOf("1.0.0")
    version = "${project.version}"
    authors = listOf("bitrule")
    description = "${findProperty("plugin-description")}"
    name = "MysteryBox"

    softDepend = listOf("PlorexCrates")
}