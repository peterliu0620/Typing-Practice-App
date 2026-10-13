package com.typing.content.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 代码补全（挖空）服务。
 *
 * <p>把一整段代码自动切分为「可见骨架」与「待输入空位」两类片段，
 * 模拟真实写代码时"照着结构补全细节"的过程，而不是机械地抄整段。</p>
 *
 * <p>挖空策略（按优先级）：
 * <ol>
 *   <li>字符串字面量 —— 引号内容</li>
 *   <li>组合运算符 —— == != >= <= &amp;&amp; || ++ += -&gt; :: 等</li>
 *   <li>方法调用签名 —— 形如 {@code xxx(...)} 的标识符部分</li>
 *   <li>数字字面量</li>
 *   <li>语言关键字</li>
 * </ol>
 * 其余部分（缩进、纯标识符变量名）保留为可见提示。</p>
 */
@Service
public class ClozeService {

    /** 待输入的片段类型 */
    public static final String BLANK = "blank";
    /** 可见提示的片段类型 */
    public static final String VISIBLE = "visible";

    private static final Pattern STRING_LITERAL = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'");
    private static final Pattern MULTI_OPERATOR = Pattern.compile(
            "===|!==|==|!=|>=|<=|&&|\\|\\||\\+\\+|--|\\+=|-=|\\*=|/=|->|::|<<|>>|>>>|\\?\\s*:|:=");
    private static final Pattern METHOD_CALL = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*(?=\\()");
    private static final Pattern NUMBER = Pattern.compile("\\b\\d+(?:\\.\\d+)?[LfFdD]?\\b");
    private static final Pattern KEYWORD = Pattern.compile(
            "\\b(public|private|protected|static|final|void|class|interface|enum|extends|implements|"
                    + "new|return|if|else|for|while|do|switch|case|break|continue|try|catch|finally|"
                    + "throw|throws|this|super|import|package|instanceof|null|true|false|"
                    + "def|lambda|import|from|as|with|in|is|not|and|or|elif|None|True|False|"
                    + "yield|global|nonlocal|pass|assert|del|raise|class)\\b");

    /**
     * 把代码切分为片段列表。每个片段带 type：blank（待输入）/ visible（提示）。
     *
     * @param code   原始代码
     * @param ratio  挖空比例目标（0.2 ~ 0.8），用于控制难度
     */
    public List<Segment> analyze(String code, double ratio) {
        List<Segment> segments = new ArrayList<>();
        if (code == null || code.isEmpty()) {
            return segments;
        }
        // 1. 先按"可挖空单元"切分：识别所有候选挖空区间
        List<int[]> blanks = new ArrayList<>();
        collectBlanks(code, STRING_LITERAL, blanks, 100);
        collectBlanks(code, MULTI_OPERATOR, blanks, 80);
        collectBlanks(code, METHOD_CALL, blanks, 50);
        collectBlanks(code, NUMBER, blanks, 40);
        collectBlanks(code, KEYWORD, blanks, 60);

        // 2. 合并重叠区间（保留更长的那个）
        blanks.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(b[1], a[1]));
        List<int[]> merged = new ArrayList<>();
        for (int[] cur : blanks) {
            if (merged.isEmpty()) {
                merged.add(cur);
                continue;
            }
            int[] last = merged.get(merged.size() - 1);
            if (cur[0] < last[1]) {
                // 重叠：扩展右边界
                last[1] = Math.max(last[1], cur[1]);
            } else {
                merged.add(cur);
            }
        }

        // 3. 按比例裁剪：若挖空总占比过高，跳过部分空格
        double totalBlank = merged.stream().mapToInt(r -> r[1] - r[0]).sum();
        double target = code.length() * ratio;
        boolean needShrink = totalBlank > target && ratio > 0;

        int i = 0;
        int keptBlank = 0;
        StringBuilder pendingVisible = new StringBuilder();
        for (int[] r : merged) {
            // 先输出区间前的可见文本
            if (r[0] > i) {
                pendingVisible.append(code, i, r[0]);
            }
            boolean makeBlank = true;
            if (needShrink) {
                // 稀疏化：按顺序隔一个挖一个，直到接近目标
                makeBlank = (keptBlank % 2 == 0);
            }
            if (makeBlank) {
                flushVisible(segments, pendingVisible);
                segments.add(new Segment(BLANK, code.substring(r[0], r[1])));
                keptBlank++;
            } else {
                pendingVisible.append(code, r[0], r[1]);
            }
            i = r[1];
        }
        if (i < code.length()) {
            pendingVisible.append(code, i, code.length());
        }
        flushVisible(segments, pendingVisible);
        return segments;
    }

    private void collectBlanks(String code, Pattern p, List<int[]> out, int priority) {
        Matcher m = p.matcher(code);
        while (m.find()) {
            out.add(new int[]{m.start(), m.end()});
        }
    }

    private void flushVisible(List<Segment> segments, StringBuilder sb) {
        if (sb.length() == 0) {
            return;
        }
        String text = sb.toString();
        // 合并到上一个可见片段，减少片段数量
        if (!segments.isEmpty() && VISIBLE.equals(segments.get(segments.size() - 1).type)) {
            Segment last = segments.remove(segments.size() - 1);
            segments.add(new Segment(VISIBLE, last.text + text));
        } else {
            segments.add(new Segment(VISIBLE, text));
        }
        sb.setLength(0);
    }

    /** 代码片段 */
    public record Segment(String type, String text) {
    }
}
