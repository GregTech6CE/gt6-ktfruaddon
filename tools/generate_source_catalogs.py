"""Catalog inputs to source listeners. Keep GT form groups separate from runtime prefix availability."""
import json
import generated
import paths
from extract_machine_recipes import load_materials

ROOT = paths.ROOT / "src/main/java/com/lombinaxmasson/gt6ktfruaddon/generated"


def main():
    paths.require_inputs(upstream=True, gt6=True)
    source = paths.UPSTREAM / "src/main/java/cn/kuzuanpa/ktfruaddon/recipe/recipe"
    if "OP.crushed.addListener(new recipeOreProcess.OneStepOreProcess())" not in (source / "OreProcessing.java").read_text("utf8"):
        raise ValueError("Review upstream ore listener registration")
    names = sorted(name for name, props in load_materials()[1].items() if "ORES" in props["flags"])
    lines = [generated.header("generate_source_catalogs.py"),
             "package com.lombinaxmasson.gt6ktfruaddon.generated;", "",
             "/** OneStepOreProcess restricts crushed registrations to the ORES group. */",
             "public final class OreMaterials {", "    private OreMaterials() {}",
             "    public static final java.util.List<String> NAMES = java.util.List.of(",
             ",\n".join("            " + json.dumps(name) for name in names) + ");", "}", ""]
    (ROOT / "OreMaterials.java").write_text("\n".join(lines), encoding="utf8", newline="\n")


if __name__ == "__main__":
    main()
