# -*- coding: utf-8 -*-
"""生成 Java 代码片段题库 java-snippets.json"""
import json
import os

JAVA_SNIPPETS = [
    # ---------------- basic 基础语法 ----------------
    {"title": "第一个 Java 程序 Hello World", "category": "basic", "difficulty": 1,
     "description": "每一个 Java 程序都从 main 方法开始执行，这是所有 Java 学习者的起点。",
     "keyPoints": "public static void main|System.out.println|类名与文件名一致",
     "code": """public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}"""},
    {"title": "变量与基本数据类型", "category": "basic", "difficulty": 1,
     "description": "Java 是强类型语言，声明变量必须指定类型。注意 long 和 float 需要后缀。",
     "keyPoints": "int long float double char boolean|变量命名规范",
     "code": """public class Variables {
    public static void main(String[] args) {
        int age = 20;
        long population = 1400000000L;
        double price = 9.99;
        char grade = 'A';
        boolean isJavaFun = true;
        String name = "typing-app";
        System.out.println(name + " is " + age + " years old");
    }
}"""},
    {"title": "if-else 条件判断", "category": "basic", "difficulty": 1,
     "description": "if-else 是最常用的分支结构，注意条件必须放在圆括号中。",
     "keyPoints": "if else if else|关系运算符|代码块花括号",
     "code": """public class ScoreLevel {
    public static void main(String[] args) {
        int score = 85;
        if (score >= 90) {
            System.out.println("优秀");
        } else if (score >= 60) {
            System.out.println("及格");
        } else {
            System.out.println("不及格，需要努力");
        }
    }
}"""},
    {"title": "for 循环累加求和", "category": "basic", "difficulty": 1,
     "description": "for 循环三段式：初始化、条件判断、迭代。计算 1 到 100 的和。",
     "keyPoints": "for 循环|累加器|i++ 与 ++i",
     "code": """public class SumOneToHundred {
    public static void main(String[] args) {
        int sum = 0;
        for (int i = 1; i <= 100; i++) {
            sum += i;
        }
        System.out.println("1 到 100 的和为: " + sum);
    }
}"""},
    {"title": "while 循环猜数字", "category": "basic", "difficulty": 2,
     "description": "while 循环在条件满足时重复执行，适合次数不确定的场景。",
     "keyPoints": "while 循环|Random 随机数|break 跳出",
     "code": """import java.util.Random;

public class GuessNumber {
    public static void main(String[] args) {
        Random random = new Random();
        int target = random.nextInt(100) + 1;
        int guess = 50;
        while (guess != target) {
            if (guess < target) {
                guess++;
            } else {
                guess--;
            }
        }
        System.out.println("猜到了: " + guess);
    }
}"""},
    {"title": "数组遍历与最大值", "category": "basic", "difficulty": 1,
     "description": "数组是固定长度的同类型容器，通过下标访问，下标从 0 开始。",
     "keyPoints": "数组声明|for-each 遍历|length 属性",
     "code": """public class ArrayMax {
    public static void main(String[] args) {
        int[] scores = {88, 92, 76, 95, 81};
        int max = scores[0];
        for (int score : scores) {
            if (score > max) {
                max = score;
            }
        }
        System.out.println("最高分: " + max);
    }
}"""},
    {"title": "switch 星期判断", "category": "basic", "difficulty": 2,
     "description": "switch 适合多分支等值判断，不要忘记 break，否则会贯穿执行。",
     "keyPoints": "switch case break|default|case 贯穿",
     "code": """public class WeekDay {
    public static void main(String[] args) {
        int day = 3;
        switch (day) {
            case 1:
                System.out.println("星期一");
                break;
            case 3:
                System.out.println("星期三");
                break;
            default:
                System.out.println("其他日子");
        }
    }
}"""},
    {"title": "方法定义与调用", "category": "basic", "difficulty": 1,
     "description": "方法封装可复用的逻辑，返回值类型与 return 匹配，void 表示无返回值。",
     "keyPoints": "方法签名|参数传递|return 返回值",
     "code": """public class Calculator {
    static int add(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        int result = add(3, 5);
        System.out.println("3 + 5 = " + result);
    }
}"""},
    # ---------------- oop 面向对象 ----------------
    {"title": "类与对象基础", "category": "oop", "difficulty": 1,
     "description": "类是对象的模板，new 关键字创建对象实例，点号访问成员。",
     "keyPoints": "class 定义|new 实例化|构造器|this 关键字",
     "code": """public class Animal {
    String name;

    public Animal(String name) {
        this.name = name;
    }

    void speak() {
        System.out.println(name + " makes a sound");
    }

    public static void main(String[] args) {
        Animal cat = new Animal("小猫");
        cat.speak();
    }
}"""},
    {"title": "继承：Dog 继承 Animal", "category": "oop", "difficulty": 2,
     "description": "继承使用 extends，子类获得父类成员并可通过 super 调用父类构造器。",
     "keyPoints": "extends 继承|super()|方法重写 @Override",
     "code": """public class Dog extends Animal {
    public Dog(String name) {
        super(name);
    }

    @Override
    void speak() {
        System.out.println(name + " says: 汪汪汪");
    }

    public static void main(String[] args) {
        Dog dog = new Dog("旺财");
        dog.speak();
    }
}"""},
    {"title": "接口与实现", "category": "oop", "difficulty": 2,
     "description": "接口定义行为契约，implements 实现接口必须实现全部抽象方法。",
     "keyPoints": "interface 接口|implements 实现|多接口",
     "code": """interface Flyable {
    void fly();
}

class Bird implements Flyable {
    public void fly() {
        System.out.println("小鸟展翅高飞");
    }
}

public class InterfaceDemo {
    public static void main(String[] args) {
        Flyable bird = new Bird();
        bird.fly();
    }
}"""},
    {"title": "抽象类：图形面积", "category": "oop", "difficulty": 2,
     "description": "抽象类不能实例化，抽象方法由子类实现，适合统一算法骨架。",
     "keyPoints": "abstract 抽象类|抽象方法|子类实现",
     "code": """abstract class Shape {
    abstract double area();
}

class Circle extends Shape {
    double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    double area() {
        return Math.PI * radius * radius;
    }
}

public class AbstractDemo {
    public static void main(String[] args) {
        Shape circle = new Circle(2.0);
        System.out.println("圆面积: " + circle.area());
    }
}"""},
    {"title": "多态：父类引用指向子类", "category": "oop", "difficulty": 2,
     "description": "多态让同一方法调用在不同对象上表现不同行为，是面向对象的核心。",
     "keyPoints": "向上转型|动态绑定|@Override 重写",
     "code": """class Cat extends Animal {
    public Cat(String name) {
        super(name);
    }

    void speak() {
        System.out.println(name + " says: 喵喵喵");
    }
}

public class PolymorphismDemo {
    public static void main(String[] args) {
        Animal[] animals = {new Dog("旺财"), new Cat("咪咪")};
        for (Animal animal : animals) {
            animal.speak();
        }
    }
}"""},
    {"title": "封装：私有属性与 getter/setter", "category": "oop", "difficulty": 1,
     "description": "封装隐藏内部细节，通过 public 方法控制访问，保护数据安全。",
     "keyPoints": "private 私有|getter/setter|数据校验",
     "code": """public class Student {
    private String name;
    private int score;

    public String getName() {
        return name;
    }

    public void setScore(int score) {
        if (score >= 0 && score <= 100) {
            this.score = score;
        }
    }

    public int getScore() {
        return score;
    }
}"""},
    {"title": "静态成员与工具类", "category": "oop", "difficulty": 2,
     "description": "static 成员属于类而非实例，工具类通常将构造器私有化。",
     "keyPoints": "static 修饰|类名调用|私有构造器",
     "code": """public class MathUtils {
    private MathUtils() {
    }

    public static int max(int a, int b) {
        return a > b ? a : b;
    }

    public static void main(String[] args) {
        System.out.println(MathUtils.max(10, 20));
    }
}"""},
    {"title": "record 记录类（Java 17）", "category": "oop", "difficulty": 3,
     "description": "record 用一行声明不可变数据类，自动生成构造器、getter、equals 等。",
     "keyPoints": "record 声明|不可变|自动生成方法",
     "code": """public record Point(int x, int y) {
    public double distanceTo(Point other) {
        int dx = this.x - other.x();
        int dy = this.y - other.y();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static void main(String[] args) {
        Point p1 = new Point(0, 0);
        Point p2 = new Point(3, 4);
        System.out.println(p1.distanceTo(p2));
    }
}"""},
    # ---------------- collection 集合 ----------------
    {"title": "ArrayList 增删遍历", "category": "collection", "difficulty": 1,
     "description": "ArrayList 是动态数组，查询快、增删慢，最常用的 List 实现。",
     "keyPoints": "add get remove|size|for-each",
     "code": """import java.util.ArrayList;
import java.util.List;

public class ListDemo {
    public static void main(String[] args) {
        List<String> fruits = new ArrayList<>();
        fruits.add("苹果");
        fruits.add("香蕉");
        fruits.add("橙子");
        fruits.remove("香蕉");
        for (String fruit : fruits) {
            System.out.println(fruit);
        }
    }
}"""},
    {"title": "HashMap 词频统计", "category": "collection", "difficulty": 2,
     "description": "HashMap 按键值对存储，getOrDefault 一行实现词频统计。",
     "keyPoints": "HashMap put get|getOrDefault|Map.Entry",
     "code": """import java.util.HashMap;
import java.util.Map;

public class WordCount {
    public static void main(String[] args) {
        String[] words = {"java", "python", "java", "go", "java"};
        Map<String, Integer> count = new HashMap<>();
        for (String word : words) {
            count.put(word, count.getOrDefault(word, 0) + 1);
        }
        System.out.println(count);
    }
}"""},
    {"title": "HashSet 去重", "category": "collection", "difficulty": 1,
     "description": "HashSet 基于哈希表，元素不重复，没有下标概念。",
     "keyPoints": "HashSet add|去重|无序性",
     "code": """import java.util.HashSet;
import java.util.Set;

public class SetDemo {
    public static void main(String[] args) {
        Set<Integer> numbers = new HashSet<>();
        numbers.add(1);
        numbers.add(2);
        numbers.add(1);
        System.out.println("元素个数: " + numbers.size());
    }
}"""},
    {"title": "Lambda 与 forEach 遍历", "category": "collection", "difficulty": 2,
     "description": "Java 8 引入 Lambda，让函数式编程更简洁，forEach 替代传统循环。",
     "keyPoints": "Lambda 表达式|forEach|方法引用",
     "code": """import java.util.List;

public class LambdaDemo {
    public static void main(String[] args) {
        List<String> languages = List.of("Java", "Python", "Go");
        languages.forEach(lang -> System.out.println("学习: " + lang));
    }
}"""},
    {"title": "Collections.sort 排序", "category": "collection", "difficulty": 2,
     "description": "Collections 工具类提供排序等静态方法，Comparator 定制比较规则。",
     "keyPoints": "Collections.sort|Comparator|lambda 比较器",
     "code": """import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SortDemo {
    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(List.of(3, 1, 4, 1, 5));
        Collections.sort(nums);
        Collections.sort(nums, (a, b) -> b - a);
        System.out.println(nums);
    }
}"""},
    {"title": "HashMap 遍历两种方式", "category": "collection", "difficulty": 2,
     "description": "entrySet 同时拿到键和值效率更高，keySet 适合只需要键的场景。",
     "keyPoints": "entrySet|keySet|泛型",
     "code": """import java.util.Map;

public class MapIterate {
    public static void main(String[] args) {
        Map<String, Integer> scores = Map.of("语文", 90, "数学", 85);
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}"""},
    {"title": "数组与 List 互转", "category": "collection", "difficulty": 2,
     "description": "Arrays.asList 返回固定大小 List，Stream 可收集为可变 List。",
     "keyPoints": "Arrays.asList|Stream toList|toArray",
     "code": """import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ArrayConvert {
    public static void main(String[] args) {
        String[] array = {"a", "b", "c"};
        List<String> list = Arrays.asList(array);
        String[] back = list.toArray(new String[0]);
        System.out.println(back.length);
    }
}"""},
    {"title": "Queue 队列先进先出", "category": "collection", "difficulty": 2,
     "description": "LinkedList 实现 Queue，offer 入队、poll 出队，模拟排队场景。",
     "keyPoints": "Queue offer poll peek|FIFO",
     "code": """import java.util.LinkedList;
import java.util.Queue;

public class QueueDemo {
    public static void main(String[] args) {
        Queue<String> queue = new LinkedList<>();
        queue.offer("一号");
        queue.offer("二号");
        System.out.println(queue.poll());
        System.out.println(queue.peek());
    }
}"""},
    # ---------------- exception 异常 ----------------
    {"title": "try-catch 捕获异常", "category": "exception", "difficulty": 1,
     "description": "try 中放可能出错的代码，catch 捕获指定异常并处理，程序不会崩溃。",
     "keyPoints": "try catch|ArithmeticException|异常类型",
     "code": """public class TryCatchDemo {
    public static void main(String[] args) {
        try {
            int result = 10 / 0;
            System.out.println(result);
        } catch (ArithmeticException e) {
            System.out.println("除数不能为 0");
        }
    }
}"""},
    {"title": "try-with-resources 自动关流", "category": "exception", "difficulty": 2,
     "description": "实现了 AutoCloseable 的资源会自动关闭，无需手动 finally。",
     "keyPoints": "try-with-resources|AutoCloseable|Scanner",
     "code": """import java.util.Scanner;

public class ResourceDemo {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("请输入: ");
            String line = scanner.nextLine();
            System.out.println("你输入了: " + line);
        }
    }
}"""},
    {"title": "自定义业务异常", "category": "exception", "difficulty": 2,
     "description": "继承 Exception 定义业务异常，让错误信息更贴合业务语义。",
     "keyPoints": "extends Exception|throw 抛出|throws 声明",
     "code": """class BalanceException extends Exception {
    public BalanceException(String message) {
        super(message);
    }
}

public class WithdrawDemo {
    static void withdraw(double balance, double amount) throws BalanceException {
        if (amount > balance) {
            throw new BalanceException("余额不足");
        }
    }
}"""},
    {"title": "finally 与多重 catch", "category": "exception", "difficulty": 2,
     "description": "finally 无论是否异常都会执行；多 catch 按具体到通用排列。",
     "keyPoints": "finally|多重 catch|异常顺序",
     "code": """public class FinallyDemo {
    public static void main(String[] args) {
        try {
            int[] arr = new int[3];
            arr[5] = 1;
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("数组越界");
        } catch (Exception e) {
            System.out.println("其他异常");
        } finally {
            System.out.println("清理完成");
        }
    }
}"""},
    # ---------------- common 常用 API ----------------
    {"title": "字符串常用操作", "category": "common", "difficulty": 1,
     "description": "String 是不可变对象，split 分割、trim 去空格、replace 替换最常用。",
     "keyPoints": "String 不可变|split|trim|replace",
     "code": """public class StringDemo {
    public static void main(String[] args) {
        String text = " Java, Python, Go ";
        String[] parts = text.trim().split(", ");
        for (String part : parts) {
            System.out.println(part);
        }
    }
}"""},
    {"title": "Stream 过滤与映射", "category": "common", "difficulty": 2,
     "description": "Stream 流式处理集合：filter 过滤、map 转换、collect 收集。",
     "keyPoints": "stream filter map collect|方法链",
     "code": """import java.util.List;
import java.util.stream.Collectors;

public class StreamDemo {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6);
        List<Integer> evens = nums.stream()
                .filter(n -> n % 2 == 0)
                .map(n -> n * n)
                .collect(Collectors.toList());
        System.out.println(evens);
    }
}"""},
    {"title": "Stream 统计与归约", "category": "common", "difficulty": 2,
     "description": "reduce 归约求和，mapToInt 避免装箱开销，max/min 求极值。",
     "keyPoints": "reduce|mapToInt|orElse 默认值",
     "code": """import java.util.List;

public class StreamSum {
    public static void main(String[] args) {
        List<Integer> scores = List.of(90, 85, 78, 92);
        int total = scores.stream().mapToInt(Integer::intValue).sum();
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        System.out.println("总分: " + total + ", 最高: " + max);
    }
}"""},
    {"title": "LocalDateTime 日期时间", "category": "common", "difficulty": 2,
     "description": "Java 8 新时间 API 不可变且线程安全，替代旧的 Date 与 Calendar。",
     "keyPoints": "LocalDateTime|DateTimeFormatter|now()",
     "code": """import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeDemo {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println(now.format(formatter));
    }
}"""},
]

out_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "java-snippets.json")
with open(out_path, "w", encoding="utf-8") as f:
    json.dump(JAVA_SNIPPETS, f, ensure_ascii=False, indent=1)
print("生成", out_path, "共", len(JAVA_SNIPPETS), "条")
