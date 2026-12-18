"""Rebuild WP7 static inventories; no upstream checkout or game launch required."""
import argparse
import json
from pathlib import Path
import re
from collections import Counter

import paths

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/gt6ktfruaddon'
JAVA = ROOT / 'src/main/java/com/lombinaxmasson/gt6ktfruaddon'


def arguments(text, start):
    """Split a Java call at top-level commas, respecting strings and nested arrays/calls."""
    parts, begin, stack, quoted, escaped = [], start, [], False, False
    for i in range(start, len(text)):
        c = text[i]
        if quoted:
            if escaped:
                escaped = False
            elif c == '\\':
                escaped = True
            elif c == '"':
                quoted = False
        elif c == '"':
            quoted = True
        elif c in '({[':
            stack.append(c)
        elif c in ')}]':
            if not stack:
                parts.append(text[begin:i].strip())
                return parts
            stack.pop()
        elif c == ',' and not stack:
            parts.append(text[begin:i].strip())
            begin = i + 1
    raise ValueError('Unterminated Java call')


def ore_processing_report():
    catalog = (JAVA / 'generated/OreMaterials.java').read_text(encoding='utf-8-sig')
    materials = re.findall(r'^\s*"([^"]+)"', catalog, re.MULTILINE)
    if not materials or len(materials) != len(set(materials)):
        raise ValueError('Empty or duplicate OreMaterials.NAMES')
    code = (JAVA / 'registry/OreProcessingRows.java').read_text(encoding='utf-8-sig')
    compact = re.sub(r'\s+', '', code)
    # 监听器输出仅为粉和流体。若改成其他产物，需重新核实是否另有方块来源。
    required = [
        'for(Stringname:OreMaterials.NAMES)', 'OreProcessingMaterialHelper.rule(key).byproducts()',
        'AddonItems.stack("crushed",name,2)', 'AddonItems.stack("crushedTiny",name)',
        'outputs[0]=AddonItems.stack(tiny?"dustDiv72":"dust",ore.name(),tiny?12:3)',
        'outputs[i+1]=AddonItems.stack(tiny?"dustDiv72":"dustSmall",material.name())',
        'i<8;', 'intwater=tiny?200:3600;', '.itemOutputs(outputs)',
        '.fluidInputs(AddonFluids.still("Water",water)).fluidOutputs(AddonFluids.still("Sluice",water))',
        '.energyPerTick(128).duration(100)',
    ]
    for token in required:
        if token not in compact:
            raise ValueError('Review OreProcessingRows outputs in documentation_reports.py: ' + token)
    if compact.count('.itemOutputs(') != 1 or compact.count('outputs[') != 2:
        raise ValueError('Review additional OreProcessingRows outputs')
    return [
        '## 动态矿物处理配方', '',
        f'`registry/OreProcessingRows.java` 依照上游 `recipeOreProcess.java:34–48`，为 '
        f'`generated/OreMaterials.java` 中的 {len(materials)} 种候选材料分别尝试以下两种配方。'
        '运行时会跳过缺失原料、缺失产物或已有输入的行。候选数不代表注册成功数。', '',
        '| 原料 | 主产物 | 8 个副产物槽各输出 | 用水与洗矿废水 |',
        '| --- | --- | --- | --- |',
        '| 2 × `crushed` | 3 × `dust` | 1 × `dustSmall` | 各 3600 mB |',
        '| 1 × `crushedTiny` | 12 × `dustDiv72` | 1 × `dustDiv72` | 各 200 mB |', '',
        '两种配方都消耗 128 EU/t，持续 100 刻。副产物依次使用宿主材料规则，不足 8 项时按上游规则取原矿材料。'
        '这两类配方均无方块产物，因此不增加方块统计。', '',
    ]


def crafting_report(recipes):
    gaps = json.loads((ROOT / 'tools/crafting_gaps.json').read_text(encoding='utf-8'))
    if gaps['upstream'] != paths.UPSTREAM_COMMIT:
        raise ValueError('Stale crafting_gaps.json')
    conditional = [(path, r) for path, r in recipes if r.get('_upstream_condition')]
    outputs = Counter(r['result']['id'] for _, r in recipes)
    skipped = gaps['skipped']
    lines = [
        '## 工作台配方来源', '',
        f'上游版本 `{paths.UPSTREAM_COMMIT[:7]}`。工作台生成器写入 {len(recipes)} 条配方，'
        f'对应 {len(outputs)} 种产物，含 {len(conditional)} 条上游有条件注册的配方。'
        f'另有 {len(skipped)} 条未转换，详见下表。', '',
        '上游 `tileEntityInit0.java` 第 1106 号配方在图案中使用 J，却仅为 K 指定铁板。移植时把唯一未用的 K 绑定到 J。'
        '按 GT6 的 `CR.shaped` 处理小写工具键，即使有同名材料键，也以工具为准。'
        '配方使用 `gt6ce:tool_shaped`，由宿主处理工具耐久或电量。', '',
        '### 上游有条件注册的工作台配方', '',
        '上游通过 `isGregtechTFRU` 判断整合包环境。本附属已注册相应柴油机及其零件，'
        '在 GT6CE 中直接提供下列配方。数据中的 `_upstream_condition` 用于追溯来源，不参与运行时判断。', '',
        '| 工作台配方 | 上游条件 | 来源 |', '| --- | --- | --- |']
    for path, recipe in conditional:
        lines.append(f'| `{path.stem}` | `{recipe["_upstream_condition"]}` | `{recipe["_source"]}` |')
    lines.extend(['', '### 未转换的工作台配方', '',
                  '以下记录来自生成的 `tools/crafting_gaps.json`。表中仅列每条遇到的第一个缺口。'
                  '单格要求多件时保留缺口，避免减少所需材料。遇到同形同料的冲突时保留上游在先的注册。', '',
                  '| 上游位置 | 上游条件 | 缺口 |', '| --- | --- | --- |'])
    for gap in skipped:
        lines.append(f'| `{gap["source"]}` | {gap["condition"] or "—"} | {gap["reason"]} |')
    return lines


def reports():
    en = json.loads((ASSETS / 'lang/en_us.json').read_text(encoding='utf-8-sig'))
    zh = json.loads((ASSETS / 'lang/zh_cn.json').read_text(encoding='utf-8-sig'))
    same = sorted(k for k in en if zh.get(k) == en[k])
    missing = sorted(set(en) - set(zh))
    translation = ['# 中文待核对清单', '',
        '由 `python tools/documentation_reports.py` 生成。英文与中文相同只表示待人工核对；化学式、缩写等可能无需翻译。', '',
        f'英文键 {len(en)} 条；同文 {len(same)} 条；缺中文键 {len(missing)} 条。', '',
        '| 键 | 英文/当前中文 |', '| --- | --- |']
    for key in same + missing:
        value = en[key].replace('|', '\\|').replace('\n', '<br>')
        translation.append(f'| `{key}` | {value} |')

    inventory = ROOT / 'build/reports/documentation-block-ids.txt'
    if not inventory.exists():
        raise SystemExit('Run gradlew documentationInventory before generating documentation reports')
    blocks = sorted(inventory.read_text(encoding='utf-8-sig').splitlines())
    if not blocks or len(blocks) != len(set(blocks)):
        raise ValueError('Empty or duplicate registry block inventory')
    hits = {b: [] for b in blocks}
    aliases = json.loads((ROOT / 'tools/mappings.json').read_text())['block_aliases']
    source = (JAVA / 'generated/SourceRecipes.java').read_text(encoding='utf-8-sig')
    count = 0
    for match in re.finditer(r'^        add\("', source, re.MULTILINE):
        args = arguments(source, match.end() - 1)
        if len(args) < 7:
            raise ValueError('SourceRecipes.add signature changed')
        count += 1
        # add(source, map, timing, itemsIn, itemsOut, fluidsIn, fluidsOut, ...)
        for block in re.findall(r'\bblock\("([^"]+)"', args[4]):
            block = aliases.get(block, block)
            if block not in hits:
                raise ValueError(f'Unregistered block output {block} in {args[0]}')
            hits[block].append(args[0].strip('"'))
    crafting = []
    own = set(json.loads((ROOT / 'tools/own_items.json').read_text(encoding='utf-8')).values())
    for path in sorted((ROOT / 'src/main/resources/data').glob('*/recipe/**/*.json')):
        recipe = json.loads(path.read_text(encoding='utf-8-sig'))
        result = recipe.get('result', {})
        item = result.get('id', result.get('item', '')) if isinstance(result, dict) else result
        origin = recipe.get('_source', '')
        if origin:
            if not origin.startswith('kTFRUAddon ' + paths.UPSTREAM_COMMIT[:7] + ' '):
                raise ValueError(f'Stale recipe origin in {path}')
            if not item.startswith('gt6ktfruaddon:') or item.split(':', 1)[1] not in own | hits.keys():
                raise ValueError(f'Unregistered crafting result {item} in {path}')
            crafting.append((path, recipe))
        if item.startswith('gt6ktfruaddon:') and item.split(':', 1)[1] in hits:
            hits[item.split(':', 1)[1]].append(origin or path.relative_to(ROOT).as_posix())
    found = sum(bool(v) for v in hits.values())
    availability = ['# 方块生存配方产物清单', '',
        '先执行 `gradlew documentationInventory`，再由 `python tools/documentation_reports.py` 生成。方块全集由 `gradlew documentationInventory` 从 Features.blockIds() 导出；机器、零件、气罐和管道均包含（包括 GT6CE 动态生成资源的方块）。', '',
        f'共 {len(blocks)} 个方块，其中 {found} 个出现在配方产物，{len(blocks)-found} 个未发现。'
        f'扫描 {count} 行生成源配方及 `data/*/recipe/**/*.json`。工作台条件和动态矿物处理配方见表后说明。', '',
        '此表只统计直接产物。原料、能源、研究条件与整条生存链仍需验证。'
        '统计不包含 GT6CE 自动生成配方、数据包覆盖、掉落或玩家操作产物。', '',
        '| 方块 id（命名空间 gt6ktfruaddon） | 直接配方产物 | 来源 |', '| --- | --- | --- |']
    for block, refs in hits.items():
        availability.append(f'| `{block}` | {"有" if refs else "未发现"} | {"；".join(sorted(set(refs))) or "—"} |')
    availability.extend(['', *ore_processing_report(), *crafting_report(crafting)])
    return {'untranslated-zh-cn.md': '\n'.join(translation) + '\n',
            'survival-availability.md': '\n'.join(availability) + '\n'}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    for name, content in reports().items():
        path = ROOT / 'docs' / name
        if args.check:
            if not path.exists() or path.read_bytes() != content.encode('utf-8'):
                raise SystemExit(f'Stale documentation report: {path}')
        else:
            path.write_bytes(content.encode('utf-8'))
        print(f'{"Checked" if args.check else "Wrote"} {path.relative_to(ROOT)}')
