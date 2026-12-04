"""只读校验资源和自有英文候选；不调用翻译服务、不修改应用、不提交代码。"""

import argparse
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FORMAT = re.compile(r"%(?:(\d+)\$)?([-#+0,(<]*)(\d*)(?:\.(\d+))?([a-zA-Z%])")


def format_signature(text):
    """只解析没有空白歧义的格式符；100% Solid等字面百分数不算参数。"""
    result, implicit = [], 0
    for match in FORMAT.finditer(text):
        index, _, _, _, kind = match.groups()
        if kind in ("%", "n"):
            continue
        if index is None:
            implicit += 1
            index = str(implicit)
        result.append((index, kind.lower()))
    return sorted(result)


def read_resources(paths):
    resources, errors = {}, []
    for path in paths:
        try:
            root = ET.parse(path).getroot()
        except ET.ParseError as error:
            errors.append(f"XML错误 {path}: {error}")
            continue
        for element in root:
            name = element.get("name")
            if not name or element.tag not in ("string", "plurals", "string-array"):
                continue
            key = (element.tag, name)
            if key in resources:
                errors.append(f"重复资源 {path}: {element.tag}/{name}")
            resources[key] = element
            if element.tag == "string" and element.get("formatted") != "false":
                text = "".join(element.itertext())
                if re.search(r"(?<!%)%\s+[A-Za-z]", text):
                    errors.append(f"字面百分号需标记formatted=false {path}: string/{name}")
    return resources, errors


def kotlin_strings(source):
    """枚举字符串范围和内容；跳过注释/字符，正确越过${表达式}内的引号。"""
    size = len(source)

    def quoted(start, raw=False):
        width = 3 if raw else 1
        cursor = start + width
        while cursor < size:
            if source.startswith('"' * width, cursor):
                return cursor + width
            if not raw and source[cursor] == "\\":
                cursor += 2
            elif source.startswith("${", cursor):
                cursor = expression(cursor + 2)
            else:
                cursor += 1
        return size

    def comment(start):
        depth, cursor = 1, start + 2
        while cursor < size and depth:
            if source.startswith("/*", cursor):
                depth += 1
                cursor += 2
            elif source.startswith("*/", cursor):
                depth -= 1
                cursor += 2
            else:
                cursor += 1
        return cursor

    def expression(cursor):
        depth = 1
        while cursor < size and depth:
            if source.startswith("//", cursor):
                end = source.find("\n", cursor)
                cursor = end if end >= 0 else size
            elif source.startswith("/*", cursor):
                cursor = comment(cursor)
            elif source.startswith('"""', cursor):
                cursor = quoted(cursor, True)
            elif source[cursor] == '"':
                cursor = quoted(cursor)
            elif source[cursor] == "'":
                cursor += 1
                while cursor < size:
                    if source[cursor] == "\\":
                        cursor += 2
                    elif source[cursor] == "'":
                        cursor += 1
                        break
                    else:
                        cursor += 1
            else:
                depth += (source[cursor] == "{") - (source[cursor] == "}")
                cursor += 1
        return cursor

    cursor = 0
    while cursor < size:
        if source.startswith("//", cursor):
            end = source.find("\n", cursor)
            cursor = end if end >= 0 else size
        elif source.startswith("/*", cursor):
            cursor = comment(cursor)
        elif source[cursor] == '"':
            raw = source.startswith('"""', cursor)
            end = quoted(cursor, raw)
            width = 3 if raw else 1
            yield cursor, end, source[cursor + width:end - width]
            cursor = end
        elif source[cursor] == "'":
            cursor += 1
            while cursor < size:
                if source[cursor] == "\\":
                    cursor += 2
                elif source[cursor] == "'":
                    cursor += 1
                    break
                else:
                    cursor += 1
        else:
            cursor += 1


def english_candidate(text):
    # 只去掉网址/包名/已确认品牌本身，混排中文或网址周围的自有英文仍须审核。
    text = re.sub(r"https?://[^\s\"<>]+", " ", text)
    text = re.sub(r"\b(?:android|com|java|vnd|org)\.[\w.$]+", " ", text)
    text = re.sub(r"\b(?:Wi-Fi|VPN|USB|GitHub|Shizuku|Material You|LMO Freeform)\b", " ", text)
    # 模板表达式中的代码名不是可见原文；含引号的表达式仍保留供审核。
    text = re.sub(r'\$\{[^{}"\']*\}', " ", text)
    return bool(re.search(r"\b[A-Z][a-z]+\b", text) or
                re.search(r"[A-Za-z][ ,:;!?]+[A-Za-z]", text) or
                re.fullmatch(r"\s*[A-Z]{3,}[.!]?\s*", text) or
                re.fullmatch(r"\s*(?:ok|cancel|close|open|retry|save|delete|copy|pause|resume|stop|start|reset|settings|unknown|none|active|loading|connected|disconnected|error|failed|done)\s*[.!]?\s*", text))


def anchor_fingerprint(context):
    """豁免绑定调用上下文；相同文案移到另一个显示位置时必须重新审核。"""
    return hashlib.sha256(" ".join(context.split()).encode("utf-8")).hexdigest()


def scan(root=ROOT):
    errors, candidates, locale_counts = [], [], {}
    res = root / "app/src/main/res"
    by_locale = {}
    for folder in sorted(res.glob("values*")):
        resources, issues = read_resources(sorted(folder.glob("*.xml")))
        errors.extend(issues)
        by_locale[folder.name] = resources
        locale_counts[folder.name] = len(resources)
    default, english = by_locale.get("values", {}), by_locale.get("values-en", {})
    for key in sorted(default.keys() ^ english.keys()):
        errors.append(f"中英文资源键不一致 {key}")
    for key in sorted(default.keys() & english.keys()):
        left, right = default[key], english[key]
        if key[0] == "string":
            if format_signature("".join(left.itertext())) != format_signature("".join(right.itertext())):
                errors.append(f"中英文格式参数不一致 {key}")
        elif key[0] == "string-array":
            if len(left) != len(right):
                errors.append(f"中英文数组长度不一致 {key}")
            for a, b in zip(left, right):
                if format_signature("".join(a.itertext())) != format_signature("".join(b.itertext())):
                    errors.append(f"中英文数组参数不一致 {key}")
        else:
            # 各语言复数类别可以不同，但每一分支的参数必须兼容英文对应/other分支。
            right_items = {e.get("quantity"): e for e in right}
            for item in left:
                other = right_items.get(item.get("quantity"))
                if other is None:
                    other = right_items.get("other")
                if other is None or format_signature("".join(item.itertext())) != format_signature("".join(other.itertext())):
                    errors.append(f"中英文复数参数不一致 {key}")
    allow_path = root / "scripts/localization_allowlist.json"
    allowed = json.loads(allow_path.read_text(encoding="utf-8")) if allow_path.exists() else []
    exemptions = {(item["file"], item["text"], item["anchor"]): item["reason"] for item in allowed}
    used = set()

    def candidate(relative, line, text, context, category):
        anchor = anchor_fingerprint(context)
        identity = (relative, text, anchor)
        reason = exemptions.get(identity)
        if reason:
            used.add(identity)
        candidates.append({"file": relative, "line": line, "text": text,
                           "anchor": anchor, "reason": reason, "category": category,
                           "context": context})

    for key, element in sorted(default.items()):
        for text in element.itertext():
            if english_candidate(text):
                # 资源以类型和键名定位；文件行号仅作展示，不参与豁免身份。
                context = f"{key[0]}/{key[1]}: " + ET.tostring(element, encoding="unicode")
                candidate("app/src/main/res/values/strings.xml", None, text, context, "默认中文资源")
    for path in sorted((root / "app/src/main/java").rglob("*.kt")):
        source = path.read_text(encoding="utf-8")
        relative = path.relative_to(root).as_posix()
        for match in re.finditer(r"(?<!android\.)R\.string\.([A-Za-z0-9_]+)", source):
            if ("string", match[1]) not in default:
                errors.append(f"不存在的资源 {relative}:{source.count(chr(10), 0, match.start()) + 1} {match[1]}")
        for match in re.finditer(r"(?:stringResource|getString)\(\s*R\.string\.([A-Za-z0-9_]+)\s*\)", source):
            element = default.get(("string", match[1]))
            if element is not None and format_signature("".join(element.itertext())):
                errors.append(f"模板未传参数 {relative}:{source.count(chr(10), 0, match.start()) + 1} {match[1]}")
        for start, end, text in kotlin_strings(source):
            if not english_candidate(text):
                continue
            line_start = source.rfind("\n", 0, start) + 1
            line_end = source.find("\n", end)
            context = source[line_start:line_end if line_end >= 0 else len(source)]
            candidate(relative, source.count("\n", 0, start) + 1, text, context, "Kotlin字符串")
    return {"errors": errors, "locales": locale_counts, "candidates": candidates,
            "unreviewed": [item for item in candidates if not item["reason"]],
            "stale_exemptions": [item for item in allowed if (item["file"], item["text"], item["anchor"]) not in used],
            "other_locale_missing": {locale: len(default.keys() - resources.keys())
                                     for locale, resources in by_locale.items() if locale not in ("values", "values-en")}}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--json", type=Path, help="可选：写入JSON检查报告，应用源文件始终只读")
    parser.add_argument("--show-candidates", action="store_true", help="输出待人工核对的英文候选")
    args = parser.parse_args()
    report = scan()
    if args.json:
        args.json.parent.mkdir(parents=True, exist_ok=True)
        args.json.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for issue in report["errors"]:
        print("错误：", issue)
    if args.show_candidates:
        for item in report["unreviewed"]:
            print(f'{item["file"]}:{item["line"]}: {item["text"]}')
    print(f'资源问题：{len(report["errors"])}；英文候选：{len(report["candidates"])}；待审核：{len(report["unreviewed"])}；失效豁免：{len(report["stale_exemptions"])}')
    print("其他语言缺失键（报告项）：", report["other_locale_missing"])
    return 1 if report["errors"] or report["unreviewed"] or report["stale_exemptions"] else 0


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    raise SystemExit(main())
