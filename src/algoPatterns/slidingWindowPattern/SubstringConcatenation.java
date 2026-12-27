package algoPatterns.slidingWindowPattern;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubstringConcatenation {

    /**
     * Returns every start index in s where a substring is a concatenation of all
     * the words, each used exactly once, in any order. All words have the same length.
     * <p>
     * Time: O(n * wordCount * wordLength), where n is the length of s.
     * Space: O(total length of words).
     */
    public List<Integer> findSubstring(String s, List<String> words) {
        List<Integer> result = new ArrayList<>();
        if (s == null || words == null || words.isEmpty() || words.getFirst().isEmpty()) {
            return result;
        }

        int wordLength = words.getFirst().length();
        int wordCount = words.size();
        // Total characters present in list.
        int sizeL = wordLength * wordCount;

        Map<String, Integer> required = new HashMap<>();
        for (String word : words) {
            required.merge(word, 1, Integer::sum);
        }

        // Check every start index that leaves room for all the words.
        for (int start = 0; start <= s.length() - sizeL; start++) {
            Map<String, Integer> remaining = new HashMap<>(required);

            int end = start + wordLength, count = wordCount;
            while (end <= s.length()) {
                String word = s.substring(end - wordLength, end);
                if (!remaining.containsKey(word) || remaining.get(word) == 0) {
                    break;
                }

                end = end + wordLength;
                remaining.put(word, remaining.get(word) - 1);
                count--;
            }
            if (count == 0) {
                result.add(start);
            }
        }

        return result;
    }

    public static void main(String[] args) {
        SubstringConcatenation solution = new SubstringConcatenation();

        System.out.println(solution.findSubstring("barfoothefoobarman",
                List.of("foo", "bar"))); // [0, 9]
        System.out.println(solution.findSubstring("wordgoodgoodgoodbestword",
                List.of("word", "good", "best", "word"))); // []
        System.out.println(solution.findSubstring("barfoofoobarthefoobarman",
                List.of("bar", "foo", "the"))); // [6, 9, 12]
    }
}
