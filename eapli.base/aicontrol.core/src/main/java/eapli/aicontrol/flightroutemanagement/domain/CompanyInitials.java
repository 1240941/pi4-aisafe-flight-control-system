package eapli.aicontrol.flightroutemanagement.domain;

/**
 * Derives the two-letter company initials used as the route name prefix (US073).
 */
public final class CompanyInitials {

    private CompanyInitials() {
    }

    public static String fromCompanyName(final String companyName) {
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("company name is required");
        }
        final String trimmed = companyName.trim();
        final String[] words = trimmed.split("\\s+");
        if (words.length >= 2) {
            final char first = firstLetter(words[0]);
            final char last = firstLetter(words[words.length - 1]);
            return ("" + first + last).toUpperCase();
        }
        final String letters = trimmed.replaceAll("[^A-Za-z]", "");
        if (letters.length() < 2) {
            throw new IllegalArgumentException("company name must yield at least two letters for initials");
        }
        return letters.substring(0, 2).toUpperCase();
    }

    private static char firstLetter(final String word) {
        for (int i = 0; i < word.length(); i++) {
            if (Character.isLetter(word.charAt(i))) {
                return Character.toUpperCase(word.charAt(i));
            }
        }
        throw new IllegalArgumentException("company name word has no letters");
    }
}
