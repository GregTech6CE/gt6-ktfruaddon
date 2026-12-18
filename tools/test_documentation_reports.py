"""Guard the Java output-argument scanner against input/output confusion."""
import json
import re
import unittest
from documentation_reports import JAVA, ROOT, arguments


class FusionOutputsTest(unittest.TestCase):
    def test_only_documented_fusion_parts_and_controllers(self):
        # Fusion.java at 37c60c5. The shell parts in rows 152/161 yield two per batch.
        # 31019, 31024 and 31028 are registered blocks with no matching recipe output.
        expected = {
            133: ("laser_focusing_array", 1), 135: ("laser_target_injector", 1),
            137: ("laser_pulse_storage", 1), 139: ("laser_product_collector", 1),
            141: ("laser_fusion_experimental", 1), 143: ("laser_fusion_industrial", 1),
            148: ("tokamak_magnetic_conductor_exp", 2), 150: ("tokamak_magnetic_coil_exp", 1),
            152: ("tokamak_magnetic_wall_exp", 2), 154: ("fusion_tokamak_exp", 1),
            157: ("tokamak_magnetic_conductor_t1", 2), 159: ("tokamak_magnetic_coil_t1", 1),
            161: ("tokamak_magnetic_wall_t1", 2), 163: ("fusion_tokamak_t1", 1),
        }
        aliases = json.loads((ROOT / 'tools/mappings.json').read_text(encoding='utf-8'))['block_aliases']
        parts = {name for name, size in expected.values()}
        parts.update(('tokamak_plasma_pipe', 'tokamak_coolant_pump', 'tokamak_neutron_heator'))
        parts.update(aliases.get(name, name) for name in list(parts))
        java = (JAVA / 'generated/SourceRecipes.java').read_text(encoding='utf-8')
        generated = []
        for match in re.finditer(r'^        add\("', java, re.MULTILINE):
            args = arguments(java, match.end() - 1)
            for name, count in re.findall(r'block\("([^"]+)", (\d+)\)', args[4]):
                if name in parts:
                    generated.append((args[0].strip('"'), name, int(count)))
        self.assertCountEqual(generated, [(f'Fusion.java:{line}', name, count)
                                          for line, (name, count) in expected.items()])
        for path in (ROOT / 'src/main/resources/data').glob('*/recipe/**/*.json'):
            result = json.loads(path.read_text(encoding='utf-8')).get('result', {})
            item = result.get('id', '') if isinstance(result, dict) else result
            self.assertNotIn(item.split(':')[-1], parts, path)


class JavaArgumentsTest(unittest.TestCase):
    def test_nested_inputs_do_not_shift_output(self):
        text = '"Source:1", MAP, ticks(2).euPerTick(3), new ItemStack[] {block("input", 2), own("x", 1)}, new ItemStack[] {block("output", 1)}, NO_FLUIDS, NO_FLUIDS);'
        args = arguments(text, 0)
        self.assertEqual(7, len(args))
        self.assertIn('"output"', args[4])
        self.assertNotIn('"input"', args[4])

    def test_string_delimiters_are_not_syntax(self):
        self.assertEqual(['"a,b)"', 'call("x", new int[] {1, 2})'],
                         arguments('"a,b)", call("x", new int[] {1, 2}))', 0))

    def test_truncated_call_fails(self):
        with self.assertRaises(ValueError):
            arguments('"source", call(1)', 0)


if __name__ == '__main__':
    unittest.main()
