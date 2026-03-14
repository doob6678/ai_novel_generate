package cn.feizhu.aimarket.ai.json;

import cn.feizhu.aimarket.ai.utils.JsonFixer;
import cn.feizhu.aimarket.ai.utils.JsonToObjectValidator;
import cn.feizhu.aimarket.model.dto.ai.outline.NovelOutlineResponse;
import org.junit.jupiter.api.Assertions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 专门测试Fail.json修复功能的类
 */
public class FailJsonTest {

    public static void main(String[] args) {
        try {
            // 读取Fail.json文件
            String failJsonPath = "src/test/java/cn/feizhu/aimarket/ai/json/tmp/Fail2.json";
            String failJsonContent = readFile(failJsonPath);

            boolean could1 = JsonToObjectValidator.canConvertToObject(failJsonContent, NovelOutlineResponse.class);
            if(could1) {
                System.out.println("原始JSON已能成功转换为NovelOutlineResponse对象，测试无需进行修复");
                return;
            } else {
                System.out.println("原始JSON无法转换为NovelOutlineResponse对象，开始修复测试");
            }
            System.out.println("\n=== 开始修复过程 ===");
//            String fixedJson = fixFailJson(failJsonContent);
            NovelOutlineResponse fixedJson = JsonFixer.smartJsonFixer(failJsonContent, NovelOutlineResponse.class);
            Assertions.assertNotNull(fixedJson);
            System.out.println("\n=== 修复效果验证 ===");

        } catch (Exception e) {
            System.err.println("测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 读取文件内容
     */
    private static String readFile(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)), "UTF-8");
    }



    /**
     * 修复Fail.json
     */
    private static String fixFailJson(String json) {
        System.out.println("步骤1: 预处理JSON字符串");
        String cleaned = preprocessJson(json);

        System.out.println("步骤2: 修复数组类型字段");
        String arrayFixed = fixArrayFields(cleaned);

        System.out.println("步骤3: 修复章节数量不一致");
        String chapterFixed = fixChapterCount(arrayFixed);

        System.out.println("步骤4: 最终格式化");
        return formatJson(chapterFixed);
    }

    /**
     * JSON预处理
     */
    private static String preprocessJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "{}";
        }

        String cleaned = json.trim();

        // 移除可能的markdown标记
        cleaned = cleaned.replaceAll("^```json\\s*", "").replaceAll("\\s*```$", "");
        cleaned = cleaned.replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");

        // 修复括号问题
        cleaned = fixBrackets(cleaned);

        // 移除多余的逗号
        cleaned = removeExtraCommas(cleaned);

        return cleaned;
    }

    /**
     * 修复括号匹配
     */
    private static String fixBrackets(String json) {
        Stack<Character> stack = new Stack<>();
        StringBuilder result = new StringBuilder();

        for (char c : json.toCharArray()) {
            if (c == '{' || c == '[') {
                stack.push(c);
                result.append(c);
            } else if (c == '}' || c == ']') {
                if (!stack.isEmpty()) {
                    char expected = (c == '}') ? '{' : '[';
                    if (stack.peek() == expected) {
                        stack.pop();
                        result.append(c);
                    } else {
                        // 括号不匹配，尝试修复
                        while (!stack.isEmpty() && stack.peek() != expected) {
                            char missing = (stack.pop() == '{') ? '}' : ']';
                            result.append(missing);
                        }
                        if (!stack.isEmpty()) {
                            stack.pop();
                        }
                        result.append(c);
                    }
                }
            } else {
                result.append(c);
            }
        }

        // 补充缺失的右括号
        while (!stack.isEmpty()) {
            char missing = (stack.pop() == '{') ? '}' : ']';
            result.append(missing);
        }

        return result.toString();
    }

    /**
     * 移除多余的逗号
     */
    private static String removeExtraCommas(String json) {
        // 移除对象或数组结束前的多余逗号
        json = json.replaceAll(",\\s*([}\\]])", "$1");
        // 移除连续的逗号
        json = json.replaceAll(",\\s*,", ",");
        return json;
    }

    /**
     * 修复数组类型字段
     */
    private static String fixArrayFields(String json) {
        // 修复newRulesOrClues字段从数组转为字符串
        Pattern arrayPattern = Pattern.compile(
            "\"newRulesOrClues\"\\s*:\\s*\\[([^\\]]+)\\]",
            Pattern.DOTALL
        );

        Matcher matcher = arrayPattern.matcher(json);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String arrayContent = matcher.group(1);

            // 提取数组中的字符串元素
            Pattern stringPattern = Pattern.compile("\"([^\"]+)\"");
            Matcher stringMatcher = stringPattern.matcher(arrayContent);

            List<String> items = new ArrayList<>();
            while (stringMatcher.find()) {
                items.add(stringMatcher.group(1));
            }

            // 合并为单个字符串
            String combinedString = String.join("; ", items);

            // 替换原数组
            matcher.appendReplacement(sb, "\"newRulesOrClues\": \"" + combinedString + "\"");
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

    /**
     * 修复章节数量不一致
     */
    private static String fixChapterCount(String json) {
        // 计算实际章节数
        Pattern chapterPattern = Pattern.compile("\"chapterNumber\"\\s*:\\s*\\d+");
        Matcher chapterMatcher = chapterPattern.matcher(json);
        int actualChapters = 0;
        while (chapterMatcher.find()) {
            actualChapters++;
        }

        // 更新totalChapters
        Pattern totalPattern = Pattern.compile("\"totalChapters\"\\s*:\\s*\\d+");
        Matcher totalMatcher = totalPattern.matcher(json);

        if (totalMatcher.find()) {
            return totalMatcher.replaceFirst("\"totalChapters\": " + actualChapters);
        }

        return json;
    }

    /**
     * 格式化JSON
     */
    private static String formatJson(String json) {
        // 简单的格式化，添加适当的换行和缩进
        return json.replaceAll(",", ",\n  ")
                  .replaceAll("\\{", "{\n  ")
                  .replaceAll("\\}", "\n}")
                  .replaceAll("\\[", "[\n    ")
                  .replaceAll("\\]", "\n  ]");
    }

    /**
     * 验证修复后的JSON
     */
    private static void validateFixedJson(String json) {
        System.out.println("1. 验证数组字段修复:");
        boolean hasArrayFormat = json.contains("\"newRulesOrClues\": [");
        boolean hasStringFormat = json.contains("\"newRulesOrClues\": \"");
        System.out.println("   - 仍包含数组格式: " + hasArrayFormat);
        System.out.println("   - 包含字符串格式: " + hasStringFormat);
        System.out.println("   - 数组修复成功: " + (!hasArrayFormat && hasStringFormat));

        System.out.println("2. 验证章节数量一致性:");
        Pattern totalPattern = Pattern.compile("\"totalChapters\"\\s*:\\s*(\\d+)");
        Matcher totalMatcher = totalPattern.matcher(json);
        int totalChapters = 0;
        if (totalMatcher.find()) {
            totalChapters = Integer.parseInt(totalMatcher.group(1));
        }

        Pattern chapterPattern = Pattern.compile("\"chapterNumber\"\\s*:\\s*\\d+");
        Matcher chapterMatcher = chapterPattern.matcher(json);
        int actualChapters = 0;
        while (chapterMatcher.find()) {
            actualChapters++;
        }

        System.out.println("   - 修复后totalChapters: " + totalChapters);
        System.out.println("   - 实际章节数: " + actualChapters);
        System.out.println("   - 数量一致性修复成功: " + (totalChapters == actualChapters));

        System.out.println("3. 验证JSON结构完整性:");
        try {
            // 简单的JSON结构验证
            int openBrace = 0, closeBrace = 0;
            int openBracket = 0, closeBracket = 0;

            for (char c : json.toCharArray()) {
                if (c == '{') openBrace++;
                else if (c == '}') closeBrace++;
                else if (c == '[') openBracket++;
                else if (c == ']') closeBracket++;
            }

            boolean structureValid = (openBrace == closeBrace) && (openBracket == closeBracket);
            System.out.println("   - 括号匹配: " + structureValid);
            System.out.println("   - 大括号: " + openBrace + "/" + closeBrace);
            System.out.println("   - 中括号: " + openBracket + "/" + closeBracket);

        } catch (Exception e) {
            System.out.println("   - JSON结构验证失败: " + e.getMessage());
        }
    }
}
