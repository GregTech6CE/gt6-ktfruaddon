"""Compile upstream ResearchTrees declarations, retaining unsupported requirements as locked tasks."""
import json
import re

import paths
from extract_machine_recipes import World, Skip, strip_comments, matching_paren, split_args

OUTPUT = "src/main/resources/data/gt6ktfruaddon/research/projects.json"
SOURCE = "src/main/java/cn/kuzuanpa/ktfruaddon/research/ResearchTrees.java"


def gregtech_unlocks():
    # GregTech and kTFRUAddon have independent numeric registries. In particular,
    # GT 22004 is an autoclave, while the addon's 22004 is a gas compressor.
    # IDs below are Loader_MultiTileEntities registrations. Registry paths follow
    # GT6CE BasicMachineCatalog.id, SourceBlockProperties and ChemicalBatterySpec.
    ids = {9200: "reactor_core_2x2", 17199: "largemassfab_lead",
           20423: "scannermolecular_osmium", 22004: "autoclave_stainless_steel"}
    electric = ("galvanized_steel", "aluminium", "stainless_steel", "chromium", "titanium")
    heat = ("steel", "invar", "titanium", "tungsten_carbide")
    quantum = ("osmium", "osmiridium_t2", "osmiridium_t3", "osmiridium_t4", "osmiridium_t5")
    voltage = ("lv", "mv", "hv", "ev", "iv")
    for first, name, tiers in (
            (10031, "electromagnet", voltage),
            (10111, "electric_dynamo", voltage[:4]),
            (10161, "electric_cooler", voltage),
            (14000, "battery_lead_acid", ("ulv", *voltage[:4])),
            (20251, "crystallisationcrucible", heat),
            (20321, "laserengraver", electric),
            (20411, "massfab", quantum),
            (20431, "replicator", quantum),
            (20501, "lightning", electric[:4])):
        ids.update({first + i: f"{name}_{tier}" for i, tier in enumerate(tiers)})
    return ids


GT_UNLOCKS = gregtech_unlocks()
GT_TILE = re.compile(r"GTTileEntityRegistry\.gregtech\.getItem\((\d+)\)")


def calls(text, expression):
    for match in re.finditer(expression + r"\(", text):
        yield match, split_args(text[match.end():matching_paren(text, match.end() - 1)])


def item(world, raw):
    vanilla = re.fullmatch(r"ST\.make\((?:Blocks\.glass_pane|Items\.paper),\s*(\d+),\s*0\)", raw)
    if vanilla:
        return ("minecraft:paper" if "Items.paper" in raw else "minecraft:glass_pane"), int(vanilla[1])
    try:
        if tile := GT_TILE.fullmatch(raw):
            path = GT_UNLOCKS.get(int(tile[1]))
            if path not in world.gt_items:
                raise Skip(raw)
            return "gt6ce:" + path, 1
        # MT.java:1303 and :1755 name PTFE / Cupronickel as aliases.
        expression = raw.replace("MT.PTFE,", "MT.Teflon,").replace("MT.Cupronickel,", "MT.Constantan,")
        # LoaderOreDictReRegistrations.java:416,435 re-registers these two particular
        # GT gears under the generic gear prefix used by ResearchTrees.java.
        expression = re.sub(r"^OP\.gear\.mat\((?=MT\.(Steel|Titanium),)", "OP.gearGt.mat(", expression)
        stack, _ = world.parse_item(expression)
        kind, *fields, count = stack
        if kind == "item":
            return "/".join(fields), count
        if kind in ("own", "block"):
            path = world_alias(fields[0]) if kind == "block" else fields[0]
            return "gt6ktfruaddon:" + path, count
        if kind == "gt":
            return "gt6ce:" + fields[0], count
        raise ValueError(stack)
    except Skip:
        # Keep a requirement that the host cannot supply. Never drop the task or substitute another item.
        amount = re.search(r",\s*(\d+)\)$", raw)
        if "MD.GC_ADV_ROCKETRY" in raw:
            amount = re.search(r',\s*(\d+),3\)', raw)
        return "?" + raw, int(amount[1]) if amount else 1


def world_alias(name):
    import generated
    return generated.load_mappings()["block_aliases"].get(name, name)


def requirement(world, kind, args):
    subject, count, minimum = "", 0, 0
    if kind.startswith("ItemConsume"):
        subject, count = item(world, args[0])
        if len(args) > 1:
            count = int(args[1])
    elif kind in ("EnergyTask", "ComputeTask"):
        subject = args[0].split(".")[-1]
        count = int(args[1].rstrip("L"))
        if len(args) == 3:
            minimum = int(args[2].rstrip("L"))
    elif kind == "FluidConsumeTaskSimple":
        subject = "GenMolten_Silicon" if args[0] == "MT.Si.mLiquid.getFluid()" else args[0].split(".")[1]
        count = int(args[1])
    else:
        count = int(args[0])
    if count < 1:
        raise ValueError(args)
    return dict(kind=kind, subject=subject, required=count, minimum=minimum)


def main():
    paths.require_inputs(upstream=True, gt6=True, gt6_ref=True, runtime_jar=True)
    text = strip_comments((paths.UPSTREAM / SOURCE).read_text("utf8"))
    world = World()
    referenced = {int(n) for n in GT_TILE.findall(text)}
    if referenced != GT_UNLOCKS.keys() or not set(GT_UNLOCKS.values()) <= world.gt_items:
        raise ValueError("Review upstream GT6 tile unlocks and host registry IDs")
    result, ids = [], {}
    for match, args in calls(text, r"(\w+)\s*=\s*new ResearchProject"):
        num = int(args[-1])
        ids[match[1]] = num
        body = text[match.start():text.index(";", matching_paren(text, match.end()-1))]
        needs = [ids[key.split(".")[-1]] for _, keys in calls(body, r"\.addPrerequisite") for key in keys]
        tasks = [requirement(world, m[1], a) for m, a in calls(body, r"\.addTask\(new (\w+)")]
        unlocks = [item(world, a[0])[0] for _, a in calls(body, r"\.addUnlockItem\(new ItemType")]
        result.append(dict(id=num, key=match[1], name=json.loads(args[1]), line=text.count("\n", 0, match.start()) + 1,
                           prerequisites=needs, tasks=tasks, unlocks=unlocks))
    if (sorted(ids.values()) != list(range(74)) or sum(len(p["tasks"]) for p in result) != 383
            or sum(len(p["unlocks"]) for p in result) != 160):
        raise ValueError("Review upstream research graph changes")
    target = paths.ROOT / OUTPUT
    target.parent.mkdir(parents=True, exist_ok=True)
    catalog = dict(source=SOURCE, upstream=paths.UPSTREAM_COMMIT, projects=result)
    target.write_text(json.dumps(catalog, ensure_ascii=False, indent=2) + "\n", encoding="utf8", newline="\n")


if __name__ == "__main__":
    main()
