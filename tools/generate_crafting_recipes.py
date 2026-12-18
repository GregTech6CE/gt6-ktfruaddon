"""从上游方块注册的配方参数和额外 CR.shaped 声明生成工作台配方。"""
from collections import defaultdict
import json
import re

import extract_machine_recipes as source
import paths

BASE = source.SOURCE.parents[1]
TILES = BASE / "tile/tileEntityInit0.java"
RECIPES = paths.ROOT / "src/main/resources/data/gt6ktfruaddon/recipe"
REPORT = paths.ROOT / "build/crafting-recipe-report.txt"
GAPS = paths.ROOT / "tools/crafting_gaps.json"
TOOLS = {"w": "wrench", "h": "hammer", "c": "crowbar", "s": "saw", "f": "file", "d": "screwdriver", "x": "wire_cutter"}
KINETIC = ["Wood", "Bronze", "Steel", "Titanium", "Tungstensteel", "Iridium"]
PIPE_MATERIAL = {"Chromium": "chrome", "SteelGalvanized": "galvanized_steel", "Tungstensteel": "tungsten_steel"}
GT_IDS = {
    **source.GT_REGISTRY_ITEMS,
    10042: "transformer_mv_hv", 10043: "transformer_hv_ev",
    # 18002 和 18022 的旧翻译键不是 1.0.10 的物品注册名。
    18009: "steel_wall", 18022: "tank_wall_dense",
    18029: "dense_steel_wall", 18102: "distillation_tower_part",
    24802: "axle_wood_3", 24860: "axle_iritanium_1", 24861: "axle_iritanium_2",
    24862: "axle_iritanium_3", 24881: "axle_trinaquadalloy_2", 24900: "laser_fiber_wire",
}
PIPE_SIZES = ["tiny", "small", "medium", "large", "huge", "quadruple", "nonuple"]


def block_ids():
    aliases = source.generated.load_mappings()["block_aliases"]
    blocks = {n: aliases.get(name, name) for n, name in source.TILE_ITEMS.items()}
    blocks.update({
        1106: "research_table_identify", 9800: "water_mill",
        9810: "research_monitor", 9811: "research_table_circuit", 9812: "research_table_item",
        9813: "research_table_printer", 9814: "research_database_item", 9815: "research_database_online",
        9816: "research_table_compute", 9817: "research_table_current_control",
        10021: "manual_motor_wood", 10022: "manual_motor_bronze",
        10026: "manual_kinetic_motor_wood", 10027: "manual_kinetic_motor_bronze",
        10055: "artisan_tank_ceramic", 10056: "artisan_tank_chrome", 10057: "artisan_tank_iridium",
        27520: "miner_tin_alloy", 30004: "tiny_distillation_tower", 30005: "small_distillation_tower",
        30006: "distillation_tower", 30007: "sun_heater", 30013: "oil_miner", 30027: "fuel_deburn_factory",
        30028: "mantle_heater", 30029: "transform_battery_eu", 30030: "transform_battery_ru",
        30031: "transform_battery_lu", 30032: "electromagnet_crucible", 30033: "tidal_wave_generator",
        30041: "ore_processing_system", 30042: "research_assembler", 30043: "research_reactor",
        30052: "large_gas_turbine_trinaquadalloy", 30053: "large_steam_turbine_trinaquadalloy",
        30054: "dynamo_trinaquadalloy", 30100: "steel_compressed_gas_tank",
        30101: "stainless_compressed_gas_tank", 31001: "sun_heater_mirror",
        31005: "mask_aligner_platform_motor", 31006: "mask_aligner_wafer_platform",
        31007: "cnc_platform", 31008: "cnc_motor", 31009: "cnc_cutter_head",
        31010: "light_module_uv", 31011: "light_module_uv_plus", 31014: "oil_miner_drill",
        31020: "mask_aligner_io_uv", 31021: "mask_aligner_io_uv_plus",
        31043: "transform_battery_gear", 31044: "energy_crystal", 31504: "crucible_screen",
    })

    def series(start, pattern, suffixes):
        for index, suffix in enumerate(suffixes.split()):
            blocks[start + index] = pattern.format(suffix)

    series(10000, "gas_turbine_{}", "bronze steel invar titanium tungstensteel iridium chromium")
    series(10050, "{}_gas_drum", "steel stainless manasteel netherite tungstensteel")
    # 上游 if(isGregtechTFRU) 包围的两组机器和发动机零件已由本附属直接注册。
    diesel = "bronze arsenic_copper arsenic_bronze steel invar titanium tungstensteel iridium chromium"
    series(10100, "diesel_{}", diesel)
    series(10150, "turbo_diesel_{}", diesel + " osmium trinaquadalloy")
    series(20000, "fluid_heater_{}", "steel invar titanium tungsten_carbide")
    series(21000, "light_mixer_{}", "bronze steel titanium tungstensteel")
    series(21010, "void_hopper_{}", "wood bronze steel titanium")
    series(22000, "gas_compressor_{}", "bronze steel titanium tungstensteel adamantium")
    series(27521, "miner_{}", "lv mv hv")
    series(27542, "ultrasonic_mixer_{}", "hv ev iv")
    series(30016, "large_gas_turbine_{}", "magnalium trinitanium graphene vibramantium")
    series(30037, "dynamo_{}", "stainless titanium tungstensteel adamantium")
    series(30046, "expanded_motor_{}", "steel stainless titanium tungstensteel trinaquadalloy adamantium")
    series(30061, "biology_compute_t{}", "1 2 3 4")
    series(31034, "liquid_battery_wall_{}", "bronze steel plastic")
    for i, prefix in enumerate(("", "large_", "electric_", "large_electric_", "vacuum_", "large_vacuum_")):
        series(15000 + 10 * i, prefix + "flywheel_{}", "wood bronze steel titanium tungstensteel adamantium")
    for start, name in [(23010, "laser_cutter"), (27000, "heat_mixer"), (27030, "electronics_designer"),
                        (27040, "flaw_detector"), (27050, "electric_light_mixer"),
                        (27500, "wafer_tester"), (27510, "wafer_coater")]:
        series(start, name + "_{}", "lv mv hv ev iv")
    return blocks


def rows(text):
    number, mat = None, None
    for match in re.finditer(r"\bi\s*=\s*(\d+);|\baMat\s*=\s*([^;]+);|kRegistry0\.add\(|CR\.shaped\(", text):
        if match[1]:
            number = int(match[1])
            continue
        if match[2]:
            mat = match[2].strip()
            continue
        args = source.split_args(text[match.end():source.matching_paren(text, match.end() - 1)])
        extra = match[0].startswith("CR.")
        if extra:
            tile = re.fullmatch(r"kRegistry0\.getItem\((\d+)\)", args[0])[1]
            recipe = args[2:]
        else:
            tile = args[2]
            if tile == "i++":
                tile = str(number)
                number += 1
            recipe = args[9:]
        if not recipe:
            continue
        for j in range(6 if "+ j" in tile else 1):
            expanded = [re.sub(r"\bj\b", str(j), a.replace("aMat", mat or "")) for a in recipe]
            before = text[text.rfind("\n", 0, match.start()) + 1:match.start()]
            condition = re.search(r"if\s*\(\s*(\w+)\s*\)\s*$", before)
            yield (source.eval_int(tile.replace("j", str(j))), source.line_of(text, match.start()),
                   expanded, extra, condition[1] if condition else None)


class Ingredients:
    def __init__(self, world):
        self.world = world
        self.blocks = block_ids()
        self.computers = defaultdict(list)
        computers = (BASE / "item/items/random/itemComputer.java").read_text(encoding="utf-8")
        for item, groups in re.findall(r'ItemList\.(\w+).*?\.registerOre\(([^)]+)\)', source.strip_comments(computers)):
            if item in world.own_items:
                for group in re.findall(r'"(\w+)"', groups):
                    self.computers[group].append({"item": "gt6ktfruaddon:" + world.own_items[item]})
        self.ids = {**world.gt_electric, **GT_IDS}
        loader = (paths.GT6_REF / paths.GT6_REF_LOADER).read_text(encoding="utf-8")
        self.lenses = defaultdict(list)
        materials = paths.GT6_REF / "gregtech6/src/main/java/gregapi/data/MT.java"
        for symbol, color in re.findall(r"^\s*(\w+)\s*=.*?DYE_INDEX_(Blue|Red)\b",
                                        source.strip_comments(materials.read_text(encoding="utf-8")), re.M):
            name = world.symbols.get(symbol)
            info = world.props.get(name)
            if info and not info["hidden"] and {"LENSES", "lens"} & info["flags"]:
                lens = self.form("lens", "MT." + symbol)
                if lens not in self.lenses[color]:
                    self.lenses[color].append(lens)
        for base, symbol in re.findall(r"addFluidPipes\((\d+),.*?MT\.(\w+)\);", source.strip_comments(loader)):
            name = world.symbols.get(symbol)
            if name:
                for offset, size in enumerate(PIPE_SIZES):
                    self.ids[int(base) + offset] = f"pipe_{size}_{PIPE_MATERIAL.get(name, source.snake(name))}"

    def block(self, number):
        if number not in self.blocks:
            raise source.Skip(f"未纳入方块 {number}")
        return "gt6ktfruaddon:" + self.blocks[number]

    def gt(self, item):
        self.world.gt_item(item, 1)
        return {"item": "gt6ce:" + item}

    def form(self, prefix, expr):
        if expr == "MT.Cupronickel":
            expr = "MT.Constantan"  # GT6 MT.java 的同材别名。
        tier = re.fullmatch(r"MT\.DATA\.Kinetic_T\[(\d+)\]", expr)
        material = KINETIC[int(tier[1])] if tier else self.world.material_name(expr.replace("ANY.", "MT."))
        if prefix in source.CASING_PREFIX:
            return self.gt(f"casing_machine_{source.CASING_PREFIX[prefix]}{material.lower()}")
        if prefix.startswith("wireGt"):
            return self.gt(f"wire_{prefix[6:]}_{source.snake(material)}")
        if prefix.startswith("pipe"):
            return self.gt(f"pipe_{prefix[4:].lower()}_{PIPE_MATERIAL.get(material, source.snake(material))}")
        if prefix == "plate" and material == "Glass":
            return {"item": "minecraft:glass_pane"}
        if prefix == "dust" and material == "Glowstone":
            return {"item": "minecraft:glowstone_dust"}
        if prefix in {"plate", "plank"} and material == "WoodTreated":
            return self.gt("planks_treated")
        self.world.form_allowed({"blockGem": "gem", "blockPlate": "plate"}.get(prefix, prefix), material)
        namespace = "gt6ktfruaddon" if material in self.world.addon else "gt6ce"
        return {"item": f"{namespace}:{source.snake(prefix)}_{material.lower()}"}

    def resolve(self, value):
        expr = re.sub(r"\s+", "", value).replace("CS.", "").replace("net.minecraft.init.", "")
        if expr in ("Items.paper", "Items.redstone", "Blocks.hopper"):
            return {"item": "minecraft:" + expr.split(".")[1]}
        if expr == "OD.itemLubricant":
            return {"item": "gt6ce:lubricant_bottle"}
        if expr == "OD.itemLeather":
            return {"tag": "gt6ce:leathers"}
        if expr == "OD.craftingHardenedClay":
            return {"tag": "gt6ce:crafting_hardened_clay"}
        if lens := re.fullmatch(r"DYE_OREDICTS_LENS\[DYE_INDEX_(Blue|Red)\]", expr):
            if self.lenses[lens[1]]:
                return self.lenses[lens[1]]
            raise source.Skip("没有匹配的透镜 " + expr)
        if circuit := re.fullmatch(r"OD_CIRCUITS\[(\d+)\]", expr):
            return {"tag": f"gt6ce:circuits_tier_{circuit[1]}_plus"}
        if expr.strip('"') in self.computers:
            return self.computers[expr.strip('"')]
        if gt := re.fullmatch(r"(?:gRegistry|GTTileEntityRegistry.gregtech)\.getItem\((\d+)(?:,1)?\)", expr):
            return self.gt(self.ids.get(int(gt[1]), expr))
        if own := re.fullmatch(r"kRegistry0\.getItem\(([\d+]+)\)", expr):
            return {"item": self.block(source.eval_int(own[1]))}
        if form := re.fullmatch(r"OP\.(\w+)\.(?:dat|mat)\(([^,]+)(?:,1)?\)", expr):
            return self.form(*form.groups())
        if expr == "matList.PotassiumSodium.getDust(1)":
            return self.form("dust", "matList.PotassiumSodium.get()")
        if expr.startswith(("IL.", "ItemList.")):
            if ".get(" not in expr:
                expr += ".get(1)"
            if not expr.endswith(".get(1)"):
                raise source.Skip("单格多件 " + expr)
            if motor := re.fullmatch(r"IL\.(Electric_(?:Motor|Pump|Piston)_\w+)\.get\(1\)", expr):
                return self.gt("compact_" + motor[1].lower())
            (kind, item, _), _ = self.world.parse_item(expr)
            return {"item": ("gt6ce:" if kind == "gt" else "gt6ktfruaddon:") + item}
        raise source.Skip("原料 " + expr)


def convert(ingredients, origin, result, count, args):
    start = next(i for i, part in enumerate(args) if part.startswith("'"))
    shape = [json.loads(part) for part in args[:start]]
    values = {k[1]: v for k, v in zip(args[start::2], args[start+1::2], strict=True)}
    # 第 1106 号注册将图案中的 J 误写为键 K。它是唯一缺键和唯一闲置的键。
    if result == "gt6ktfruaddon:research_table_identify" and "K" in values and "J" not in values:
        values["J"] = values.pop("K")
    keys = {}
    for letter in sorted(set("".join(shape)) - {" "}):
        # GT6 CR.shaped 在原参数最后追加工具键，覆盖同名键，包括 #21011 的 h 和 #31202 的 s。
        if letter in TOOLS:
            keys[letter] = {"tag": "forge:tools/" + TOOLS[letter]}
        elif letter in values:
            keys[letter] = ingredients.resolve(values[letter])
        else:
            raise source.Skip("图案缺键 " + letter)
    return {
        "_source": f"kTFRUAddon {paths.UPSTREAM_COMMIT[:7]} {origin}",
        "type": "gt6ce:tool_shaped", "allow_mirror": False, "category": "misc",
        "pattern": shape, "key": keys, "result": {"id": result, "count": count},
    }


def component_rows():
    for file in ("Circuits.java", "CompactItem.java"):
        text = source.strip_comments((source.SOURCE / file).read_text(encoding="utf-8"))
        mat = None
        for match in re.finditer(r"\baMat\s*=\s*([^;]+);|CR\.shaped\(", text):
            if match[1]:
                mat = match[1].strip()
                continue
            args = source.split_args(text[match.end():source.matching_paren(text, match.end() - 1)])
            item, count = re.fullmatch(r"ItemList\.(\w+)\.get\((\d+)\)", args[0]).groups()
            if item == "CrucibleModelInnerLayer":  # TFC 坩埚模型
                continue
            line = source.line_of(text, match.start())
            yield item, int(count), f"{file}:{line}", [a.replace("aMat", mat or "") for a in args[2:]]


def collect(ingredients):
    recipes, signatures, skipped = {}, {}, []
    text = source.strip_comments(TILES.read_text(encoding="utf-8"))
    for number, line, args, extra, condition in rows(text):
        try:
            origin = f"{TILES.name}:{line} #{number}"
            recipe = convert(ingredients, origin, ingredients.block(number), 1, args)
            if condition:
                if condition != "isGregtechTFRU":
                    raise source.Skip("未移植的条件注册")
                recipe["_upstream_condition"] = condition
            signature = json.dumps([[recipe["key"].get(c) for c in row] for row in recipe["pattern"]])
            if signature in signatures:
                raise source.Skip(f"与 #{signatures[signature]} 同形同料")
            signatures[signature] = number
            name = ingredients.blocks[number] + ("_computer" if extra else "")
            if name in recipes:
                raise ValueError(f"重复配方路径 {name}")
            recipes[name] = recipe
        except source.Skip as exc:
            skipped.append({"source": origin, "condition": condition, "reason": exc.reason})
    for item, count, origin, args in component_rows():
        try:
            result = ingredients.resolve("ItemList." + item)["item"]
            name = result.split(":")[1]
            if any("MT.Plastic" in value for value in args):
                name += "_plastic"
            if name in recipes:
                raise ValueError(f"重复配方路径 {name}")
            recipes[name] = convert(ingredients, origin, result, count, args)
        except source.Skip as exc:
            skipped.append({"source": f"{origin} {item}", "condition": None, "reason": exc.reason})
    return recipes, skipped


def main():
    paths.require_inputs(upstream=True, gt6=True, gt6_ref=True, runtime_jar=True)
    recipes, skipped = collect(Ingredients(source.World()))
    RECIPES.mkdir(parents=True, exist_ok=True)
    for file in RECIPES.glob("*.json"):
        if file.stem not in recipes and json.loads(file.read_text(encoding="utf-8")).get("_source", "").startswith("kTFRUAddon "):
            file.unlink()
    for name, recipe in recipes.items():
        (RECIPES / f"{name}.json").write_text(json.dumps(recipe, indent=2) + "\n", encoding="utf-8", newline="\n")
    REPORT.parent.mkdir(exist_ok=True)
    GAPS.write_text(json.dumps({"upstream": paths.UPSTREAM_COMMIT, "skipped": skipped},
                               indent=2, ensure_ascii=False) + "\n", encoding="utf-8", newline="\n")
    lines = [f"已生成 {len(recipes)} 条，未生成 {len(skipped)} 条"]
    lines.extend(f"{row['source']} {row['condition'] or ''} {row['reason']}" for row in skipped)
    REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
