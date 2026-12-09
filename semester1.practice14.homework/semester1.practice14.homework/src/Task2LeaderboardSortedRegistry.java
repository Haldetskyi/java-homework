
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

class LeaderboardRegistry {
    private final Map<String, Integer> playerScores = new HashMap<>();
    private final NavigableMap<Integer, String> rankedPlayers = new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {
        if (nickname == null || nickname.isEmpty()) {
            throw new IllegalArgumentException("Нікнейм не може бути порожнім");
        }
        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore);
            System.out.println("  ⬆️ Оновлено рахунок гравця '" + nickname + "': " + oldScore + " -> " + newScore
                    + " (старий ключ " + oldScore + " видалено з TreeMap)");
        }
        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public int size() {
        return playerScores.size();
    }

    public void printTopPlayers(int limit) {
        int place = 1;
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (place > limit) {
                break;
            }
            System.out.println(String.format("    #%d | %-10s — %d балів", place, entry.getValue(), entry.getKey()));
            place++;
        }
    }

    public List<String> getTopPlayers(int limit) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : rankedPlayers.entrySet()) {
            if (result.size() >= limit) {
                break;
            }
            result.add(entry.getValue() + "=" + entry.getKey());
        }
        return result;
    }

    public Map.Entry<Integer, String> getLeader() {
        return rankedPlayers.firstEntry();
    }

    public Map.Entry<Integer, String> getLast() {
        return rankedPlayers.lastEntry();
    }

    public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {
        return new LinkedHashMap<>(rankedPlayers.subMap(maxScore, true, minScore, true));
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }
}

public class Task2LeaderboardSortedRegistry {
    public static void main(String[] args) {
        LeaderboardRegistry registry = new LeaderboardRegistry();

        System.out.println("================ РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ (HASHMAP + TREEMAP) ================");
        System.out.println("[1. РЕЄСТРАЦІЯ 6 ГРАВЦІВ ТА ОНОВЛЕННЯ РАХУНКУ]:");
        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);
        System.out.println("  Додано 6 гравців у HashMap (O(1)) та TreeMap з reverseOrder (O(log n)).");
        registry.registerOrUpdatePlayer("ByteNinja", 2220);

        System.out.println();
        System.out.println("[2. МИТТЄВИЙ ПОШУК БАЛІВ ЗА НІКНЕЙМОМ (HASHMAP, O(1))]:");
        System.out.println("  Бали гравця 'NovaStar':    " + registry.getScore("NovaStar"));
        int ghost = registry.getScore("GhostPlayer");
        System.out.println("  Бали гравця 'GhostPlayer': " + ghost + " (гравця не знайдено)");

        System.out.println();
        System.out.println("[3. ВІДСОРТОВАНИЙ РЕЙТИНГ ТА НАВІГАЦІЯ (TREEMAP, O(log n))]:");
        System.out.println("  Повний рейтинг за спаданням (" + registry.size() + " гравців):");
        registry.printTopPlayers(registry.size());
        Map.Entry<Integer, String> first = registry.getLeader();
        Map.Entry<Integer, String> last = registry.getLast();
        System.out.println("  🏆 Лідер турніру (firstEntry):    " + first.getValue() + " (" + first.getKey() + ")");
        System.out.println("  📉 Останнє місце (lastEntry):     " + last.getValue() + " (" + last.getKey() + ")");
        System.out.println("  🎯 ТОП-3 гравців:                 [" + String.join(", ", registry.getTopPlayers(3)) + "]");
        Map<Integer, String> range = registry.getPlayersInScoreRange(2300, 1800);
        System.out.println("  📊 Діапазон балів [2300 .. 1800] (subMap): " + range + " (" + range.size() + " гравці)");

        System.out.println();
        System.out.println("[4. ПЕРЕВІРКА NULL-КЛЮЧА В TREEMAP ТА ЗАХИСНОЇ КОПІЇ]:");
        try {
            TreeMap<Integer, String> treeMap = new TreeMap<>(Collections.reverseOrder());
            treeMap.put(null, "Test");
        } catch (NullPointerException e) {
            System.out.println("  ⚡ Спроба treeMap.put(null, \"Test\") перехоплена -> NullPointerException!");
        }

        System.out.println("  🛡️ Спроба злому через getScoresSnapshot().put(\"HACKER\", 99999)...");
        Map<String, Integer> snapshot = registry.getScoresSnapshot();
        snapshot.put("HACKER", 99999);
        System.out.println("  Чи з'явився 'HACKER' у реєстрі? getScore(\"HACKER\") = " + registry.getScore("HACKER")
                + " | Реальний розмір реєстру: " + registry.size() + " (Захисна копія працює!)");
        System.out.println("================================================================================");
    }
}