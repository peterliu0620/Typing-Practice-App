# -*- coding: utf-8 -*-
"""生成 Python 代码片段题库 python-snippets.json"""
import json
import os

PYTHON_SNIPPETS = [
    # ---------------- basic 基础语法 ----------------
    {"title": "第一个 Python 程序", "category": "basic", "difficulty": 1,
     "description": "Python 用缩进表示代码块，print() 是最常用的输出函数。",
     "keyPoints": "print()|缩进即语法|# 注释",
     "code": """# 第一个 Python 程序
print("Hello, World!")

name = "typing-app"
print("欢迎使用", name)"""},
    {"title": "变量与数据类型", "category": "basic", "difficulty": 1,
     "description": "Python 变量无需声明类型，动态类型让代码更简洁。",
     "keyPoints": "动态类型|int str float bool list dict|type() 查看类型",
     "code": """age = 20
height = 1.75
name = "小明"
is_student = True

print(type(age))
print(f"{name} 今年 {age} 岁")
print("姓名: %s, 身高: %.2f" % (name, height))"""},
    {"title": "if-elif-else 分支", "category": "basic", "difficulty": 1,
     "description": "Python 用 elif 表示 else if，条件后必须加冒号。",
     "keyPoints": "if elif else|冒号|缩进",
     "code": """score = 85

if score >= 90:
    level = "优秀"
elif score >= 60:
    level = "及格"
else:
    level = "不及格"

print(f"成绩 {score} 分，等级: {level}")"""},
    {"title": "for 循环遍历", "category": "basic", "difficulty": 1,
     "description": "for-in 直接遍历可迭代对象，range() 生成数字序列。",
     "keyPoints": "for in|range()|enumerate()",
     "code": """for i in range(1, 6):
    print(f"第 {i} 次循环")

fruits = ["苹果", "香蕉", "橙子"]
for index, fruit in enumerate(fruits):
    print(index, fruit)"""},
    {"title": "while 循环与 break", "category": "basic", "difficulty": 1,
     "description": "while 适合次数不确定的循环，break 立即跳出，continue 跳过本次。",
     "keyPoints": "while|break|continue",
     "code": """count = 0
while True:
    count += 1
    if count == 3:
        continue
    if count > 5:
        break
    print("count =", count)"""},
    {"title": "列表切片操作", "category": "basic", "difficulty": 2,
     "description": "切片语法 [start:end:step] 是 Python 的精髓，支持负索引。",
     "keyPoints": "切片|负索引|步长",
     "code": """numbers = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]

print(numbers[2:5])
print(numbers[:3])
print(numbers[-3:])
print(numbers[::2])
print(numbers[::-1])"""},
    {"title": "函数定义与默认参数", "category": "basic", "difficulty": 1,
     "description": "def 定义函数，默认参数让调用更灵活，*args 收集多余位置参数。",
     "keyPoints": "def|默认参数|*args|return",
     "code": """def greet(name, greeting="你好"):
    return f"{greeting}, {name}!"

def total(*args):
    return sum(args)

print(greet("小明"))
print(greet("小红", greeting="嗨"))
print(total(1, 2, 3, 4))"""},
    {"title": "推导式：列表与字典", "category": "basic", "difficulty": 2,
     "description": "推导式用一行生成集合，比普通循环更简洁高效。",
     "keyPoints": "列表推导式|字典推导式|条件筛选",
     "code": """squares = [x * x for x in range(1, 6)]
print(squares)

evens = [x for x in range(10) if x % 2 == 0]
print(evens)

word_lengths = {word: len(word) for word in ["java", "python", "go"]}
print(word_lengths)"""},
    # ---------------- oop 面向对象 ----------------
    {"title": "类与对象基础", "category": "oop", "difficulty": 1,
     "description": "class 定义类，__init__ 是构造器，self 指向实例本身。",
     "keyPoints": "class|__init__|self|实例化",
     "code": """class Animal:
    def __init__(self, name):
        self.name = name

    def speak(self):
        print(f"{self.name} makes a sound")

cat = Animal("小猫")
cat.speak()"""},
    {"title": "继承与方法重写", "category": "oop", "difficulty": 2,
     "description": "子类继承父类并用 super() 调用父类方法，重写改变行为。",
     "keyPoints": "继承|super()|方法重写|isinstance",
     "code": """class Dog(Animal):
    def __init__(self, name):
        super().__init__(name)

    def speak(self):
        print(f"{self.name} says: 汪汪汪")

dog = Dog("旺财")
dog.speak()
print(isinstance(dog, Animal))"""},
    {"title": "魔术方法 __str__ 与 __repr__", "category": "oop", "difficulty": 2,
     "description": "魔术方法让对象支持 print()、len()、比较等内置行为。",
     "keyPoints": "__str__|__repr__|__len__|运算符重载",
     "code": """class Point:
    def __init__(self, x, y):
        self.x = x
        self.y = y

    def __str__(self):
        return f"Point({self.x}, {self.y})"

    def __add__(self, other):
        return Point(self.x + other.x, self.y + other.y)

p = Point(1, 2) + Point(3, 4)
print(p)"""},
    {"title": "属性装饰器 @property", "category": "oop", "difficulty": 2,
     "description": "@property 把方法变成属性访问，@setter 控制赋值校验。",
     "keyPoints": "@property|@setter|封装",
     "code": """class Circle:
    def __init__(self, radius):
        self._radius = radius

    @property
    def radius(self):
        return self._radius

    @radius.setter
    def radius(self, value):
        if value < 0:
            raise ValueError("半径不能为负")
        self._radius = value

    @property
    def area(self):
        return 3.14159 * self._radius ** 2"""},
    {"title": "类属性与静态方法", "category": "oop", "difficulty": 2,
     "description": "类属性被所有实例共享，@staticmethod 不依赖实例状态。",
     "keyPoints": "类属性|@staticmethod|@classmethod",
     "code": """class Counter:
    count = 0

    def __init__(self):
        Counter.count += 1

    @staticmethod
    def description():
        return "这是一个计数器类"

    @classmethod
    def create(cls):
        return cls()

c1 = Counter()
c2 = Counter()
print(Counter.count)
print(Counter.description())"""},
    {"title": "鸭子类型与多态", "category": "oop", "difficulty": 3,
     "description": "Python 不关心对象类型，只关心有没有对应方法，这就是鸭子类型。",
     "keyPoints": "鸭子类型|多态|协议",
     "code": """class Car:
    def run(self):
        print("汽车行驶中")

class Boat:
    def run(self):
        print("船航行中")

def start(vehicle):
    vehicle.run()

start(Car())
start(Boat())"""},
    {"title": "抽象基类 ABC", "category": "oop", "difficulty": 3,
     "description": "abc 模块定义接口规范，子类必须实现所有抽象方法。",
     "keyPoints": "ABC|abstractmethod|强制实现",
     "code": """from abc import ABC, abstractmethod

class Shape(ABC):
    @abstractmethod
    def area(self):
        pass

class Rectangle(Shape):
    def __init__(self, w, h):
        self.w = w
        self.h = h

    def area(self):
        return self.w * self.h

print(Rectangle(3, 4).area())"""},
    {"title": "数据类 dataclass", "category": "oop", "difficulty": 2,
     "description": "@dataclass 自动生成 __init__、__repr__、__eq__，专为数据载体设计。",
     "keyPoints": "@dataclass|类型注解|field 默认值",
     "code": """from dataclasses import dataclass, field

@dataclass
class Student:
    name: str
    age: int
    scores: list = field(default_factory=list)

    def average(self):
        return sum(self.scores) / len(self.scores)

s = Student("小明", 20, [90, 85, 92])
print(s)
print(s.average())"""},
    # ---------------- collection 集合 ----------------
    {"title": "列表常用操作", "category": "collection", "difficulty": 1,
     "description": "append 追加、insert 插入、sort 排序、切片删除，注意深浅拷贝。",
     "keyPoints": "append|sort|切片|copy 模块",
     "code": """fruits = ["苹果", "香蕉"]
fruits.append("橙子")
fruits.insert(1, "葡萄")
fruits.sort()

print(fruits)
print(fruits[1:3])
print(len(fruits))

import copy
deep = copy.deepcopy(fruits)"""},
    {"title": "字典操作与遍历", "category": "collection", "difficulty": 1,
     "description": "字典是键值对容器，items() 同时遍历键和值，get() 安全取值。",
     "keyPoints": "dict|items()|get()|setdefault",
     "code": """scores = {"语文": 90, "数学": 85, "英语": 78}

for subject, score in scores.items():
    print(f"{subject}: {score}")

print(scores.get("体育", 0))

scores.setdefault("体育", 88)
print(scores["体育"])"""},
    {"title": "集合运算", "category": "collection", "difficulty": 2,
     "description": "set 支持交集、并集、差集运算，自动去重，成员判断 O(1)。",
     "keyPoints": "set|交集并集差集|去重",
     "code": """a = {1, 2, 3, 4}
b = {3, 4, 5, 6}

print("交集:", a & b)
print("并集:", a | b)
print("差集:", a - b)

nums = [1, 1, 2, 3, 3]
print("去重:", set(nums))"""},
    {"title": "元组解包与交换变量", "category": "collection", "difficulty": 2,
     "description": "元组不可变，解包让多返回值、变量交换一行搞定。",
     "keyPoints": "元组|解包|交换变量|* 收集",
     "code": """point = (3, 4)
x, y = point
print(x, y)

a, b = 1, 2
a, b = b, a
print(a, b)

first, *rest = [1, 2, 3, 4]
print(first, rest)"""},
    {"title": "字典推导式与计数", "category": "collection", "difficulty": 2,
     "description": "Counter 一行统计频率，推导式转换数据结构。",
     "keyPoints": "collections.Counter|most_common|推导式",
     "code": """from collections import Counter

words = ["java", "python", "java", "go", "java"]
counter = Counter(words)
print(counter)
print(counter.most_common(2))

squared = {k: v ** 2 for k, v in {"a": 1, "b": 2}.items()}
print(squared)"""},
    {"title": "sorted 与 lambda 排序", "category": "collection", "difficulty": 2,
     "description": "sorted 返回新列表，key 指定排序依据，reverse 降序。",
     "keyPoints": "sorted|key lambda|reverse|itemgetter",
     "code": """students = [
    {"name": "小明", "score": 85},
    {"name": "小红", "score": 92},
    {"name": "小刚", "score": 78},
]

by_score = sorted(students, key=lambda s: s["score"], reverse=True)
for s in by_score:
    print(s["name"], s["score"])"""},
    {"title": "zip 与 enumerate", "category": "collection", "difficulty": 2,
     "description": "zip 并行遍历多个序列，enumerate 带索引遍历。",
     "keyPoints": "zip|enumerate|解包遍历",
     "code": """names = ["Java", "Python", "Go"]
years = [1995, 1991, 2009]

for name, year in zip(names, years):
    print(f"{name} 诞生于 {year}")

for index, name in enumerate(names, start=1):
    print(f"排名 {index}: {name}")"""},
    {"title": "双端队列 deque", "category": "collection", "difficulty": 2,
     "description": "deque 两端增删都是 O(1)，可做队列和栈。",
     "keyPoints": "collections.deque|appendleft|popleft",
     "code": """from collections import deque

queue = deque(["一号", "二号"])
queue.append("三号")
queue.appendleft("VIP")

print(queue.popleft())
print(queue.pop())
print(queue)"""},
    # ---------------- file_io 文件与异常 ----------------
    {"title": "文件读写基础", "category": "file_io", "difficulty": 2,
     "description": "with 语句自动关闭文件，encoding 指定编码避免乱码。",
     "keyPoints": "open|with|read write|encoding",
     "code": """with open("notes.txt", "w", encoding="utf-8") as f:
    f.write("第一行笔记\\n")
    f.write("第二行笔记\\n")

with open("notes.txt", "r", encoding="utf-8") as f:
    for line in f:
        print(line.strip())"""},
    {"title": "异常处理 try-except", "category": "file_io", "difficulty": 1,
     "description": "try 捕获异常，except 指定类型，finally 兜底清理，else 无异常时执行。",
     "keyPoints": "try except else finally|as e|异常类型",
     "code": """try:
    result = 10 / int(input("请输入除数: "))
except ValueError:
    print("输入不是数字")
except ZeroDivisionError:
    print("除数不能为 0")
else:
    print(f"结果是 {result}")
finally:
    print("计算结束")"""},
    {"title": "JSON 序列化与反序列化", "category": "file_io", "difficulty": 2,
     "description": "json 模块在 Python 对象与 JSON 文本间转换，ensure_ascii 保留中文。",
     "keyPoints": "json.dump|json.load|ensure_ascii|indent",
     "code": """import json

data = {"name": "小明", "skills": ["Java", "Python"]}

with open("profile.json", "w", encoding="utf-8") as f:
    json.dump(data, f, ensure_ascii=False, indent=2)

with open("profile.json", "r", encoding="utf-8") as f:
    loaded = json.load(f)
print(loaded["name"])"""},
    {"title": "自定义异常", "category": "file_io", "difficulty": 2,
     "description": "继承 Exception 定义业务异常，raise 主动抛出。",
     "keyPoints": "class Exception|raise|异常链",
     "code": """class AgeError(Exception):
    def __init__(self, age, message="年龄必须在 0-150 之间"):
        self.age = age
        super().__init__(message)

def check_age(age):
    if not 0 <= age <= 150:
        raise AgeError(age)
    return age

try:
    check_age(200)
except AgeError as e:
    print(f"错误: {e}, 输入: {e.age}")"""},
    {"title": "路径操作 pathlib", "category": "file_io", "difficulty": 2,
     "description": "pathlib 用面向对象方式操作路径，跨平台更安全。",
     "keyPoints": "Path|exists|mkdir|glob|read_text",
     "code": """from pathlib import Path

base = Path("./data")
base.mkdir(exist_ok=True)

config = base / "config.txt"
config.write_text("debug=true", encoding="utf-8")

print(config.exists())
print(config.read_text(encoding="utf-8"))
for txt in base.glob("*.txt"):
    print(txt.name)"""},
    {"title": "csv 文件处理", "category": "file_io", "difficulty": 2,
     "description": "csv 模块读写表格数据，DictReader 让每行变成字典。",
     "keyPoints": "csv.writer|DictReader|newline",
     "code": """import csv

rows = [
    {"name": "Java", "year": 1995},
    {"name": "Python", "year": 1991},
]

with open("langs.csv", "w", newline="", encoding="utf-8") as f:
    writer = csv.DictWriter(f, fieldnames=["name", "year"])
    writer.writeheader()
    writer.writerows(rows)"""},
    {"title": "上下文管理器", "category": "file_io", "difficulty": 3,
     "description": "__enter__ 和 __exit__ 让自定义类支持 with 语句，资源管理利器。",
     "keyPoints": "__enter__|__exit__|with|contextmanager",
     "code": """class Timer:
    def __enter__(self):
        import time
        self.start = time.time()
        return self

    def __exit__(self, exc_type, exc_val, exc_tb):
        import time
        print(f"耗时: {time.time() - self.start:.2f} 秒")

with Timer():
    total = sum(range(1000000))
    print(total)"""},
    {"title": "生成器 yield", "category": "file_io", "difficulty": 3,
     "description": "生成器惰性求值，用 yield 逐个产出，内存友好，适合大数据流。",
     "keyPoints": "yield|生成器表达式|next()|惰性计算",
     "code": """def fib(n):
    a, b = 0, 1
    for _ in range(n):
        yield a
        a, b = b, a + b

print(list(fib(10)))

gen = (x * x for x in range(5))
print(next(gen))
print(next(gen))"""},
    # ---------------- common 常用 API ----------------
    {"title": "f-string 格式化", "category": "common", "difficulty": 1,
     "description": "f-string 是 Python 3.6+ 的格式化方案，支持表达式与格式说明符。",
     "keyPoints": "f-string|格式说明符|:.2f|对齐",
     "code": """name = "小明"
score = 92.567

print(f"姓名: {name}")
print(f"成绩: {score:.2f}")
print(f"成绩: {score:>10.1f}")
print(f"姓名长度: {len(name)}")"""},
    {"title": "函数式编程三件套", "category": "common", "difficulty": 2,
     "description": "map/filter/reduce 是函数式编程基础，配合 lambda 使用。",
     "keyPoints": "map|filter|reduce|lambda",
     "code": """from functools import reduce

nums = [1, 2, 3, 4, 5]

doubled = list(map(lambda x: x * 2, nums))
evens = list(filter(lambda x: x % 2 == 0, nums))
total = reduce(lambda a, b: a + b, nums)

print(doubled)
print(evens)
print(total)"""},
    {"title": "解压与合并字典", "category": "common", "difficulty": 2,
     "description": "** 解包字典，| 运算符合并字典（3.9+），非常实用。",
     "keyPoints": "** 解包|字典合并|默认参数",
     "code": """default = {"host": "localhost", "port": 8080}
custom = {"port": 9090}

config = default | custom
print(config)

def connect(**options):
    print(options)

connect(**config, timeout=30)"""},
    {"title": "正则表达式入门", "category": "common", "difficulty": 2,
     "description": "re 模块匹配文本模式，findall 找全部，sub 替换。",
     "keyPoints": "re.findall|re.sub|re.match|分组",
     "code": """import re

text = "联系: 138-1234-5678, 备用: 159-8765-4321"

phones = re.findall(r"\\d{3}-\\d{4}-\\d{4}", text)
print(phones)

masked = re.sub(r"(\\d{3})-\\d{4}-(\\d{4})", r"\\1-****-\\2", text)
print(masked)"""},
]

out_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "python-snippets.json")
with open(out_path, "w", encoding="utf-8") as f:
    json.dump(PYTHON_SNIPPETS, f, ensure_ascii=False, indent=1)
print("生成", out_path, "共", len(PYTHON_SNIPPETS), "条")
