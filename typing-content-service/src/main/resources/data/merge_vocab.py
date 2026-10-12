# -*- coding: utf-8 -*-
"""合并词库批次文件为最终 cet6.json / kaoyan.json（去重、按字母排序）"""
import json, os

here = os.path.dirname(os.path.abspath(__file__))


def merge(parts, out_name):
    seen = {}
    for p in parts:
        path = os.path.join(here, p)
        if not os.path.exists(path):
            continue
        with open(path, encoding="utf-8") as f:
            for item in json.load(f):
                w = item["word"].strip().lower()
                if not w or w in seen:
                    continue
                if not item.get("translation"):
                    continue
                seen[w] = {
                    "word": item["word"].strip(),
                    "phonetic": item.get("phonetic", ""),
                    "translation": item["translation"].strip(),
                    "example": item.get("example", "").strip(),
                }
    out = sorted(seen.values(), key=lambda x: x["word"])
    out_path = os.path.join(here, out_name)
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=1)
    print(out_name, "->", len(out), "词")


merge(["vocab_cet6_part1.json", "vocab_cet6_part2.json"], "cet6.json")
merge(["vocab_kaoyan_part1.json", "vocab_kaoyan_part2.json"], "kaoyan.json")

# 校验最终文件
for name in ["cet6.json", "kaoyan.json"]:
    with open(os.path.join(here, name), encoding="utf-8") as f:
        d = json.load(f)
    assert all(x["word"] and x["translation"] for x in d), "存在空字段"
    print("校验通过:", name, len(d), "词, 示例:", d[0]["word"], "-", d[0]["translation"])
