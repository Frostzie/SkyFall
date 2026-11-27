stonecutter active "26.3"

stonecutter parameters {
    swaps["mod_version"] = "\"${properties["mod.version"]}\";"
    swaps["minecraft"] = "\"${current.version}\";"
    targets["fpai"] = properties["deps.fabric_api"]
}