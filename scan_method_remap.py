import json, re, os, sys

ROOT = r"D:\IntelliJ IDEA 2026.1.4\TACZ-Arcana-26.2"
REFS = {
    "client": (os.path.join(ROOT, r"client\build\classes\java\main\taczexpands.client.refmap.json"), os.path.join(ROOT, r"client\src\main\java")),
    "common": (os.path.join(ROOT, r"0common\build\classes\java\main\taczexpands.common.refmap.json"), os.path.join(ROOT, r"0common\src\main\java")),
    "server": (os.path.join(ROOT, r"server\build\classes\java\main\taczexpands.server.refmap.json"), os.path.join(ROOT, r"server\src\main\java")),
}

INJ = re.compile(r'@(Inject|Redirect|WrapOperation|WrapWithCondition|ModifyVariable|ModifyArg|ModifyArgs|ModifyExpressionValue|ModifyConstant|ModifyReturnValue|Slice|At|Accessor|Invoker|Shadow)\b')

def read_refmap(path):
    if not os.path.exists(path):
        return {}
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    out = {}
    for cat, m in (data.get("data") or {}).items():
        for cls, entries in m.items():
            if isinstance(entries, dict):
                out.setdefault(cls, set()).update(entries.keys())
            else:
                out.setdefault(cls, set())
    return out

def find_annotations(text):
    """返回 (注解名, 括号内完整文本, 行号)"""
    res = []
    for m in INJ.finditer(text):
        start = m.end()
        # 跳过空白找 '('
        i = start
        while i < len(text) and text[i] in " \t\r\n":
            i += 1
        if i >= len(text) or text[i] != "(":
            continue
        depth = 0
        j = i
        in_str = False
        esc = False
        while j < len(text):
            c = text[j]
            if in_str:
                if esc:
                    esc = False
                elif c == "\\":
                    esc = True
                elif c == '"':
                    in_str = False
            else:
                if c == '"':
                    in_str = True
                elif c == '(':
                    depth += 1
                elif c == ')':
                    depth -= 1
                    if depth == 0:
                        break
            j += 1
        line = text.count("\n", 0, m.start()) + 1
        res.append((m.group(1), text[i+1:j], line))
    return res

def class_pkg(text):
    m = re.search(r'package\s+([\w.]+);', text)
    return m.group(1) if m else ""

issues = []
for side, (refpath, srcdir) in REFS.items():
    refmap = read_refmap(refpath)
    for dirpath, _, files in os.walk(srcdir):
        if "\\build\\" in dirpath:
            continue
        for fn in files:
            if not fn.endswith(".java"):
                continue
            fp = os.path.join(dirpath, fn)
            with open(fp, encoding="utf-8", errors="ignore") as f:
                text = f.read()
            if "@Mixin" not in text:
                continue
            pkg = class_pkg(text)
            clsname = fn[:-5]
            fq = (pkg + "." + clsname).replace(".", "/") if pkg else clsname
            mapped = refmap.get(fq, set())
            for name, inner, line in find_annotations(text):
                if name not in ("Inject", "Redirect", "WrapOperation", "WrapWithCondition",
                                "ModifyVariable", "ModifyArg", "ModifyArgs",
                                "ModifyExpressionValue", "ModifyConstant", "ModifyReturnValue"):
                    continue
                mm = re.search(r'method\s*=\s*(?:value\s*=\s*)?\{?([^,}\n]*(?:,|\})?)', inner)
                # 提取所有字符串字面量作为 method 候选
                for lit in re.findall(r'"((?:[^"\\]|\\.)*)"', inner):
                    pass
                # 更准确：找 method = "..." 或 method = {..}
                msec = re.search(r'\bmethod\s*=\s*(?:\{([^}]*)\}|"((?:[^"\\]|\\.)*)")', inner)
                if not msec:
                    continue
                cands = []
                if msec.group(1):
                    cands = re.findall(r'"((?:[^"\\]|\\.)*)"', msec.group(1))
                else:
                    cands = [msec.group(2)]
                for c in cands:
                    if "Lnet/minecraft/" not in c:
                        continue
                    if c in mapped:
                        continue
                    issues.append((side, os.path.relpath(fp, ROOT), line, name, c))

print(f"=== 发现 {len(issues)} 处 method 含 named MC 类型但 refmap 无映射 ===")
for side, fp, line, name, c in issues:
    print(f"[{side}] {fp}:{line}  @{name}")
    print(f"        method = {c}")