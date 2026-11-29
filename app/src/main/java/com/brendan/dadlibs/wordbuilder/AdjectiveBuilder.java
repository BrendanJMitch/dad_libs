package com.brendan.dadlibs.wordbuilder;

import static com.brendan.dadlibs.wordbuilder.CharUtil.isConsonant;
import static com.brendan.dadlibs.wordbuilder.CharUtil.isVowel;
import static com.brendan.dadlibs.wordbuilder.CharUtil.matchCase;

import com.brendan.dadlibs.engine.Inflection;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdjectiveBuilder implements WordBuilder{

    private static final Set<String> ONE_SYLLABLE_MORE_MOST = Set.of(
            "right", "wrong", "real", "just", "lost", "worn", "torn", "spent", "stuck", "bent",
            "burnt", "sworn");
    private static final Pattern VOWEL_GROUP = Pattern.compile("[aeiouy]+");

    private final UnimorphDao dao;

    public AdjectiveBuilder(UnimorphDao dao){
        this.dao = dao;
    }

    @Override
    public String getInflectedForm(String adjectiveString, Inflection type) {
        if (adjectiveString.length() < 2)
            return "";
        if (type != Inflection.COMPARATIVE && type != Inflection.SUPERLATIVE)
            return adjectiveString;

        String[] words = adjectiveString.trim().split("\\s+");
        String first = words[0];
        boolean inflectFirstWord = takesSuffix(first) && (words.length == 1 || isAdjective(first));
        if (!inflectFirstWord)
            return (type == Inflection.COMPARATIVE ? "more " : "most ") + adjectiveString.trim();

        words[0] = getSuffixForm(first, type);
        return String.join(" ", words);
    }

    private boolean isAdjective(String word){
        return dao.getInflectedForms(word, Inflection.ABSOLUTE.getUnimorphModifiers()).length > 0;
    }

    /** Whether the adjective conventionally takes -er/-est rather than more/most. */
    private boolean takesSuffix(String adjective){
        String word = adjective.toLowerCase(Locale.ROOT);
        if (word.contains("-"))
            return false;
        if (word.length() >= 5 && (word.endsWith("ed") || word.endsWith("ing")))
            return false;
        if (word.startsWith("un") && word.length() > 4) {
            String rest = word.substring(2);
            if (isAdjective(rest) && takesSuffix(rest))
                return true;
        }
        switch (countSyllables(word)) {
            case 1:
                return !ONE_SYLLABLE_MORE_MOST.contains(word);
            case 2:
                return word.endsWith("y") || word.endsWith("ow")
                        || (word.endsWith("le") && isConsonant(word.charAt(word.length() - 3)));
            default:
                return false;
        }
    }

    // Approximates syllables as vowel groups, discounting a silent final "e" ("nice", but not
    // "simple"), a silent "-ed" ("bored", but not "wanted") and the "e" in "-ely" ("lovely").
    private static int countSyllables(String word){
        String w = word.replace("qu", "q");
        Matcher matcher = VOWEL_GROUP.matcher(w);
        int groups = 0;
        while (matcher.find())
            groups++;
        int len = w.length();
        if (groups > 1 && len >= 3) {
            char beforeLast = w.charAt(len - 2);
            char twoBeforeLast = w.charAt(len - 3);
            if (w.endsWith("e") && !(w.endsWith("le") && isConsonant(twoBeforeLast) && twoBeforeLast != 'y'))
                groups--;
            else if (w.endsWith("ed") && twoBeforeLast != 't' && twoBeforeLast != 'd')
                groups--;
            else if (len >= 4 && w.endsWith("ely") && isConsonant(w.charAt(len - 4)) && w.charAt(len - 4) != 'y')
                groups--;
        }
        return Math.max(groups, 1);
    }

    private String getSuffixForm(String adjective, Inflection type){
        String[] forms = dao.getInflectedForms(adjective, type.getUnimorphModifiers());
        if (forms.length > 0)
            return matchCase(adjective, forms[0]);
        if (adjective.equalsIgnoreCase("far"))
            return matchCase(adjective, type == Inflection.COMPARATIVE ? "farther" : "farthest");
        return addSuffix(adjective, type == Inflection.COMPARATIVE ? "er" : "est");
    }

    private static String addSuffix(String adjective, String suffix){
        int len = adjective.length();
        char last = adjective.charAt(len - 1);
        if (last == 'e' || last == 'E')
            return adjective + suffix.substring(1);
        if ((last == 'y' || last == 'Y') && isConsonant(adjective.charAt(len - 2)))
            return adjective.substring(0, len - 1) + "i" + suffix;
        if (endsWithSingleVowelAndConsonant(adjective) && countSyllables(adjective.toLowerCase(Locale.ROOT)) == 1)
            return adjective + last + suffix;
        return adjective + suffix;
    }

    private static boolean endsWithSingleVowelAndConsonant(String word){
        int len = word.length();
        if (len < 3)
            return false;
        char last = Character.toLowerCase(word.charAt(len - 1));
        return isConsonant(last) && last != 'w' && last != 'x' && last != 'y'
                && isVowel(word.charAt(len - 2))
                && !isVowel(word.charAt(len - 3));
    }
}
