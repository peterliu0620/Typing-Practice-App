# -*- coding: utf-8 -*-
"""生成编程符号/模式专项练习题库 symbols.json

设计目标：针对编程打字的真实痛点，而不是抄整段代码。
- 括号配对：编程最易出错的符号，涉及 Shift 组合键
- 运算符：=> -> :: === != 等组合符号，需要协调多键
- 标点符号：; : . , " ' # 等高频但手位生僻的键
- 关键字模式：public static void / def __init__ 等固定代码骨架
- 复合结构：if (...) { } 等真实语法结构

字段：lang / category / difficulty / text（练习内容）/ hint（指法/要点提示）
"""
import json, os

# category: bracket 括号配对 / operator 运算符 / punct 标点 / keyword 关键字 / structure 代码结构

SYMBOLS = [
    # ============ Java ============
    # ---- 括号配对 ----
    {"lang": "java", "category": "bracket", "difficulty": 1, "text": "()", "hint": "Shift+9 / Shift+0"},
    {"lang": "java", "category": "bracket", "difficulty": 1, "text": "{}", "hint": "Shift+[ / Shift+]"},
    {"lang": "java", "category": "bracket", "difficulty": 1, "text": "[]", "hint": "右手小指/无名指，方括号"},
    {"lang": "java", "category": "bracket", "difficulty": 1, "text": "(){}[]", "hint": "三种括号连续配对"},
    {"lang": "java", "category": "bracket", "difficulty": 2, "text": "({[]})", "hint": "嵌套括号，由内向外闭合"},
    {"lang": "java", "category": "bracket", "difficulty": 2, "text": "f(g(x))", "hint": "函数嵌套调用"},
    {"lang": "java", "category": "bracket", "difficulty": 2, "text": "arr[i]", "hint": "数组下标，方括号成对"},
    {"lang": "java", "category": "bracket", "difficulty": 2, "text": "list.get(i)", "hint": "方法调用 + 下标"},
    {"lang": "java", "category": "bracket", "difficulty": 2, "text": "map.put(k, v)", "hint": "多参数方法调用，逗号后加空格"},
    {"lang": "java", "category": "bracket", "difficulty": 3, "text": "new int[]{1, 2, 3}", "hint": "数组初始化，注意 [] 与 {} 并存"},

    # ---- 运算符 ----
    {"lang": "java", "category": "operator", "difficulty": 1, "text": "=", "hint": "右手小指，等号"},
    {"lang": "java", "category": "operator", "difficulty": 1, "text": "==", "hint": "Shift+= 两次，判断相等"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "!=", "hint": "Shift+1 与 =，不等"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": ">=", "hint": "Shift+. 与 =，大于等于"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "<=", "hint": "Shift+, 与 =，小于等于"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "&&", "hint": "Shift+7 两次，逻辑与"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "||", "hint": "Shift+\\ 两次，逻辑或"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "++", "hint": "两次加号，自增"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "--", "hint": "两次减号，自减"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "+=", "hint": "加号与等号连续"},
    {"lang": "java", "category": "operator", "difficulty": 2, "text": "->", "hint": "减号与大于号，Lambda 箭头"},
    {"lang": "java", "category": "operator", "difficulty": 3, "text": "::", "hint": "Shift+; 两次，方法引用"},
    {"lang": "java", "category": "operator", "difficulty": 3, "text": "?", "hint": "Shift+/，三元与泛型通配"},
    {"lang": "java", "category": "operator", "difficulty": 3, "text": "? :", "hint": "三元运算符"},
    {"lang": "java", "category": "operator", "difficulty": 3, "text": "<<", "hint": "Shift+, 两次，左移"},
    {"lang": "java", "category": "operator", "difficulty": 3, "text": ">>>", "hint": "三个大于号，无符号右移"},

    # ---- 标点 ----
    {"lang": "java", "category": "punct", "difficulty": 1, "text": ";", "hint": "右手小指，分号结尾"},
    {"lang": "java", "category": "punct", "difficulty": 1, "text": ",", "hint": "右手中指偏右，逗号"},
    {"lang": "java", "category": "punct", "difficulty": 1, "text": ".", "hint": "右手无名指，点号"},
    {"lang": "java", "category": "punct", "difficulty": 2, "text": ":", "hint": "Shift+;，冒号"},
    {"lang": "java", "category": "punct", "difficulty": 2, "text": "\"\"", "hint": "Shift+' 两次，字符串引号"},
    {"lang": "java", "category": "punct", "difficulty": 2, "text": "\"hello\"", "hint": "双引号包裹字符串"},
    {"lang": "java", "category": "punct", "difficulty": 3, "text": "\\n", "hint": "反斜杠转义，注意反斜杠位置"},
    {"lang": "java", "category": "punct", "difficulty": 3, "text": "\\\"", "hint": "转义双引号"},
    {"lang": "java", "category": "punct", "difficulty": 2, "text": ";};", "hint": "分号与大括号混合"},
    {"lang": "java", "category": "punct", "difficulty": 3, "text": "a.b.c()", "hint": "链式调用，点号与小括号"},

    # ---- 关键字 ----
    {"lang": "java", "category": "keyword", "difficulty": 1, "text": "int", "hint": "整型关键字"},
    {"lang": "java", "category": "keyword", "difficulty": 1, "text": "void", "hint": "无返回值"},
    {"lang": "java", "category": "keyword", "difficulty": 2, "text": "public static void", "hint": "方法声明三件套"},
    {"lang": "java", "category": "keyword", "difficulty": 2, "text": "private String", "hint": "私有字段声明"},
    {"lang": "java", "category": "keyword", "difficulty": 2, "text": "new String()", "hint": "创建对象"},
    {"lang": "java", "category": "keyword", "difficulty": 3, "text": "public static void main", "hint": "主方法完整签名"},
    {"lang": "java", "category": "keyword", "difficulty": 3, "text": "extends implements", "hint": "继承与实现"},

    # ---- 代码结构 ----
    {"lang": "java", "category": "structure", "difficulty": 2, "text": "if (x > 0) {}", "hint": "条件语句骨架"},
    {"lang": "java", "category": "structure", "difficulty": 2, "text": "for (int i = 0; i < n; i++) {}", "hint": "for 循环标准写法"},
    {"lang": "java", "category": "structure", "difficulty": 2, "text": "while (true) {}", "hint": "while 循环骨架"},
    {"lang": "java", "category": "structure", "difficulty": 3, "text": "for (String s : list) {}", "hint": "增强 for 循环"},
    {"lang": "java", "category": "structure", "difficulty": 3, "text": "try { } catch (Exception e) { }", "hint": "异常捕获结构"},
    {"lang": "java", "category": "structure", "difficulty": 3, "text": "public class Main { }", "hint": "类声明结构"},
    {"lang": "java", "category": "structure", "difficulty": 3, "text": "@Override", "hint": "注解，Shift+2 与 @ 符号"},
    {"lang": "java", "category": "structure", "difficulty": 3, "text": "System.out.println();", "hint": "标准输出的完整调用"},

    # ============ Python ============
    # ---- 括号配对 ----
    {"lang": "python", "category": "bracket", "difficulty": 1, "text": "()", "hint": "Shift+9 / Shift+0"},
    {"lang": "python", "category": "bracket", "difficulty": 1, "text": "[]", "hint": "方括号，列表/索引"},
    {"lang": "python", "category": "bracket", "difficulty": 1, "text": "{}", "hint": "花括号，字典/集合"},
    {"lang": "python", "category": "bracket", "difficulty": 1, "text": "()[]{}", "hint": "三种括号连续配对"},
    {"lang": "python", "category": "bracket", "difficulty": 2, "text": "{[()]}", "hint": "嵌套括号由内向外"},
    {"lang": "python", "category": "bracket", "difficulty": 2, "text": "d['key']", "hint": "字典取值，引号夹在方括号内"},
    {"lang": "python", "category": "bracket", "difficulty": 2, "text": "data[1:5]", "hint": "切片语法，冒号分隔"},
    {"lang": "python", "category": "bracket", "difficulty": 2, "text": "f(a, b=2)", "hint": "带默认值的参数"},
    {"lang": "python", "category": "bracket", "difficulty": 3, "text": "{k: v for k, v in d.items()}", "hint": "字典推导式"},

    # ---- 运算符 ----
    {"lang": "python", "category": "operator", "difficulty": 1, "text": "=", "hint": "赋值等号"},
    {"lang": "python", "category": "operator", "difficulty": 1, "text": "==", "hint": "判断相等"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": "!=", "hint": "不等于"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": ">=", "hint": "大于等于"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": "<=", "hint": "小于等于"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": "//", "hint": "整除，两个斜杠"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": "**", "hint": "幂运算，Shift+8 两次"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": "+=", "hint": "累加赋值"},
    {"lang": "python", "category": "operator", "difficulty": 2, "text": ":=", "hint": "海象运算符，冒号与等号"},
    {"lang": "python", "category": "operator", "difficulty": 3, "text": "->", "hint": "函数返回值类型注解"},
    {"lang": "python", "category": "operator", "difficulty": 3, "text": "and or not", "hint": "Python 逻辑运算符"},
    {"lang": "python", "category": "operator", "difficulty": 3, "text": "lambda x: x", "hint": "匿名函数"},

    # ---- 标点 ----
    {"lang": "python", "category": "punct", "difficulty": 1, "text": ":", "hint": "Shift+;，语句块冒号"},
    {"lang": "python", "category": "punct", "difficulty": 1, "text": ",", "hint": "逗号分隔"},
    {"lang": "python", "category": "punct", "difficulty": 1, "text": ".", "hint": "属性访问点号"},
    {"lang": "python", "category": "punct", "difficulty": 2, "text": "#", "hint": "Shift+3，注释符"},
    {"lang": "python", "category": "punct", "difficulty": 2, "text": "# 注释", "hint": "井号加空格再写注释"},
    {"lang": "python", "category": "punct", "difficulty": 2, "text": "''", "hint": "单引号两次"},
    {"lang": "python", "category": "punct", "difficulty": 2, "text": "\"\"", "hint": "双引号两次"},
    {"lang": "python", "category": "punct", "difficulty": 3, "text": "\"\"\"", "hint": "三引号，文档字符串"},
    {"lang": "python", "category": "punct", "difficulty": 3, "text": "'''", "hint": "三个单引号"},
    {"lang": "python", "category": "punct", "difficulty": 3, "text": ".py", "hint": "文件扩展名"},

    # ---- 关键字 ----
    {"lang": "python", "category": "keyword", "difficulty": 1, "text": "def", "hint": "定义函数"},
    {"lang": "python", "category": "keyword", "difficulty": 1, "text": "return", "hint": "返回值"},
    {"lang": "python", "category": "keyword", "difficulty": 2, "text": "import", "hint": "导入模块"},
    {"lang": "python", "category": "keyword", "difficulty": 2, "text": "from import", "hint": "从模块导入"},
    {"lang": "python", "category": "keyword", "difficulty": 2, "text": "if elif else", "hint": "分支关键字"},
    {"lang": "python", "category": "keyword", "difficulty": 3, "text": "def __init__(self):", "hint": "构造方法，两条下划线"},
    {"lang": "python", "category": "keyword", "difficulty": 3, "text": "if __name__ == \"__main__\":", "hint": "主程序入口"},
    {"lang": "python", "category": "keyword", "difficulty": 3, "text": "with open() as f:", "hint": "上下文管理器"},

    # ---- 代码结构 ----
    {"lang": "python", "category": "structure", "difficulty": 2, "text": "for i in range(10):", "hint": "for 循环骨架"},
    {"lang": "python", "category": "structure", "difficulty": 2, "text": "if x > 0:", "hint": "条件语句骨架"},
    {"lang": "python", "category": "structure", "difficulty": 2, "text": "while True:", "hint": "while 循环骨架"},
    {"lang": "python", "category": "structure", "difficulty": 3, "text": "print(f\"{name}\")", "hint": "f-string 格式化"},
    {"lang": "python", "category": "structure", "difficulty": 3, "text": "try: except Exception as e:", "hint": "异常捕获结构"},
    {"lang": "python", "category": "structure", "difficulty": 3, "text": "class Dog(Animal):", "hint": "类定义与继承"},
    {"lang": "python", "category": "structure", "difficulty": 3, "text": "[x for x in range(5)]", "hint": "列表推导式"},
    {"lang": "python", "category": "structure", "difficulty": 3, "text": "sorted(d.items(), key=lambda x: x[1])", "hint": "排序结合 lambda"},
]

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'symbols.json')
json.dump(SYMBOLS, open(out, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

# 统计
import collections
print(f'共 {len(SYMBOLS)} 条')
for lang in ['java', 'python']:
    sub = [s for s in SYMBOLS if s['lang'] == lang]
    print(f'  {lang}: {len(sub)} 条')
    c = collections.Counter(s['category'] for s in sub)
    print(f'    {dict(c)}')
print(f'输出: {out} ({os.path.getsize(out)} bytes)')
