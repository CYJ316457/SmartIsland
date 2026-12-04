"""本地化检查器与真实资源的回归测试；无需Android设备或翻译服务。"""

import importlib.util
import tempfile
import subprocess
import sys
import unittest
import xml.etree.ElementTree as ET
from unittest import mock
from types import SimpleNamespace
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]


def checker():
    path = ROOT / "scripts" / "check_localization.py"
    if not path.exists():
        raise AssertionError("缺少只读本地化检查器")
    spec = importlib.util.spec_from_file_location("check_localization", path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class ResourceRegressionTest(unittest.TestCase):
    def test_default_and_english_have_no_duplicate_keys(self):
        for locale in ("values", "values-en"):
            names = [element.get("name") for element in ET.parse(
                ROOT / "app/src/main/res" / locale / "strings.xml"
            ).getroot()]
            self.assertEqual(len(names), len(set(names)), locale)

    def test_relative_time_uses_a_complete_template_in_both_languages(self):
        for locale in ("values", "values-en"):
            root = ET.parse(ROOT / "app/src/main/res" / locale / "strings.xml").getroot()
            value = next(e.text for e in root if e.get("name") == "ui_in_relative")
            self.assertIn("%1$s", value)
        source = (ROOT / "app/src/main/java/com/agupta07505/smartisland/ui/IdleWidgets.kt").read_text(encoding="utf-8")
        self.assertNotIn("stringResource(R.string.ui_in_relative) +", source)


class CheckerTest(unittest.TestCase):
    def test_mixed_language_and_url_do_not_hide_english(self):
        module = checker()
        self.assertTrue(module.english_candidate("已连接 Connected"))
        self.assertTrue(module.english_candidate("Cannot open https://example.com"))
        self.assertFalse(module.english_candidate("https://example.com"))
        self.assertFalse(module.english_candidate("连接 Wi-Fi"))
        self.assertTrue(module.english_candidate("cancel"))
        self.assertTrue(module.english_candidate("PAUSE"))

    def test_exemptions_expire_when_a_literal_moves_to_ui(self):
        import json
        module = checker()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            source = root / "app/src/main/java/Example.kt"
            source.parent.mkdir(parents=True)
            original = 'Log.d(TAG, "Connected")'
            source.write_text(original, encoding="utf-8")
            script_dir = root / "scripts"
            script_dir.mkdir()
            (script_dir / "localization_allowlist.json").write_text(json.dumps([{
                "file": "app/src/main/java/Example.kt", "text": "Connected",
                "anchor": module.anchor_fingerprint(original), "reason": "技术日志"
            }]), encoding="utf-8")
            self.assertFalse(module.scan(root)["unreviewed"])
            source.write_text('Text("Connected")', encoding="utf-8")
            report = module.scan(root)
            self.assertEqual(1, len(report["unreviewed"]))
            self.assertEqual(1, len(report["stale_exemptions"]))

    def test_short_distance_and_interpolated_status_are_candidates(self):
        module = checker()
        self.assertTrue(module.english_candidate("In 200 m"))
        self.assertTrue(module.english_candidate("Captured ${lines.size} lines."))
        self.assertFalse(module.english_candidate("widgetIslandBody"))

    def test_format_signatures_ignore_literal_percentages_and_escaped_percent(self):
        module = checker()
        self.assertEqual([], module.format_signature("100% Solid; 85% Dark; 100% strict offline"))
        self.assertEqual([("1", "d"), ("2", "s")], module.format_signature("%1$d%% / %2$s"))
        self.assertEqual([("1", "s")], module.format_signature("%s"))

    def test_resource_reader_reports_duplicates_before_deduplication(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "strings.xml"
            path.write_text('<resources><string name="same">甲</string><string name="same">乙</string></resources>', encoding="utf-8")
            _, errors = checker().read_resources([path])
            self.assertTrue(any("重复" in e for e in errors))

    def test_literal_percentages_are_explicitly_non_formatting(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "strings.xml"
            path.write_text('<resources><string name="opacity">100% Solid</string></resources>', encoding="utf-8")
            _, errors = checker().read_resources([path])
            self.assertTrue(any("formatted=false" in e for e in errors))
            path.write_text('<resources><string name="opacity" formatted="false">100% Solid</string></resources>', encoding="utf-8")
            self.assertFalse(checker().read_resources([path])[1])

    def test_kotlin_scanner_ignores_comments_but_keeps_interpolation(self):
        source = '// Text("Comment")\nval url = "https://example.com"\nText("Hello ${name}")\n/* "Hidden" */\nText("""Long text""")'
        values = [token[2] for token in checker().kotlin_strings(source)]
        self.assertNotIn("Comment", values)
        self.assertNotIn("Hidden", values)
        self.assertIn("Hello ${name}", values)
        self.assertIn("Long text", values)


class TranslationToolTest(unittest.TestCase):
    def test_lost_placeholders_report_failure_without_network(self):
        spec = importlib.util.spec_from_file_location("translate_strings", ROOT / "scripts/translate_strings.py")
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        response = SimpleNamespace(raise_for_status=lambda: None, json=lambda: {"translatedText": "失去了占位符"})
        fake_requests = SimpleNamespace(post=mock.Mock(return_value=response), RequestException=RuntimeError)
        with mock.patch.dict(sys.modules, {"requests": fake_requests}):
            self.assertIsNone(module.translate("Value %1$d", "ja"))
        fake_requests.post.assert_called_once()

    def test_dry_run_uses_english_source_without_network_or_writes(self):
        result = subprocess.run(
            [sys.executable, str(ROOT / "scripts/translate_strings.py"), "--dry-run"],
            cwd=ROOT, capture_output=True, text=True, encoding="utf-8", timeout=15,
        )
        self.assertEqual(0, result.returncode, result.stdout + result.stderr)
        self.assertIn("values-en/strings.xml", result.stdout.replace("\\", "/"))
        self.assertIn("默认中文由人工维护", result.stdout)


if __name__ == "__main__":
    unittest.main()
